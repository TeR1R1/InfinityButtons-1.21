package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.mixin.client.RenderChunkRegionAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.ModelBlockRenderer;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * World-stage client renderer for active button animations and emergency alarm glow pulses.
 * Uses zero {@code BlockEntity} instances, skips idle frames in O(1), supports pluggable
 * {@link ArticulatedButtonRenderer} delegates, and silently falls back to static {@code BlockState}
 * chunk rendering whenever animations are disabled or complete.
 */
public final class ClientButtonAnimationRenderer {

    public static final double MAX_RENDER_DISTANCE = 64.0d;
    public static final float SIMPLE_BUTTON_PRESS_DISPLACEMENT = 1.0f / 16.0f;
    public static final float SIMPLE_BUTTON_SCALE_COMPRESSION = 0.06f;

    public static final float MIN_SURFACE_AXIS_SCALE = 0.55f;
    public static final float MAX_SURFACE_AXIS_SCALE = 1.60f;

    public static final PressAnimationProfile WOOD_OR_SOFT_PROFILE = new PressAnimationProfile(0.45f, 0.38f, 0.035f);
    public static final PressAnimationProfile STANDARD_RIGID_PROFILE = new PressAnimationProfile(0.40f, 0.34f, 0.025f);
    public static final PressAnimationProfile CONSOLE_PROFILE = new PressAnimationProfile(0.38f, 0.32f, 0.02f);
    public static final PressAnimationProfile DOORBELL_PROFILE = new PressAnimationProfile(0.36f, 0.32f, 0.02f);
    public static final PressAnimationProfile LETTER_PROFILE = new PressAnimationProfile(0.40f, 0.34f, 0.025f);
    public static final PressAnimationProfile EMERGENCY_PROFILE = new PressAnimationProfile(0.24f, 0.22f, 0.025f);
    public static final PressAnimationProfile LAMP_PROFILE = new PressAnimationProfile(0.22f, 0.20f, 0.025f);

    private static final List<ArticulatedButtonRenderer> ARTICULATED_RENDERERS = new CopyOnWriteArrayList<>();
    private static final AtomicBoolean CHUNK_SYNC_REGISTERED = new AtomicBoolean(false);

    /**
     * World render stage partitioning for dynamic button animations so solid/cutout geometry sorts
     * properly behind translucent blocks (stained glass, water) and shader pipelines (Iris/Oculus).
     */
    public enum RenderPass {
        /** Renders solid and cutout animated button models during {@code AFTER_ENTITIES}. */
        OPAQUE,
        /** Renders translucent animated button models and alarm glow pulses during {@code AFTER_TRANSLUCENT}. */
        TRANSLUCENT
    }

    /**
     * Category-tuned surface-anchored press and rebound parameters.
     */
    public record PressAnimationProfile(
            float pressStartStretch,
            float releaseStartCompression,
            float lateralSquash
    ) {
    }

    /**
     * Pure mathematical surface-anchored scaling transform around {@code (anchorX, anchorY, anchorZ)}.
     * Because all scaling pivots strictly on the mounting face with strictly positive axis scales,
     * vertices resting on the support face stay locked in place and never float or clip into the support block.
     */
    public record SurfaceAnchoredPressTransform(
            float anchorX,
            float anchorY,
            float anchorZ,
            float scaleX,
            float scaleY,
            float scaleZ
    ) {
        public static final SurfaceAnchoredPressTransform IDENTITY =
                new SurfaceAnchoredPressTransform(0.5f, 0.5f, 0.5f, 1.0f, 1.0f, 1.0f);

        public float transformX(float x) {
            return this.anchorX + (x - this.anchorX) * this.scaleX;
        }

        public float transformY(float y) {
            return this.anchorY + (y - this.anchorY) * this.scaleY;
        }

        public float transformZ(float z) {
            return this.anchorZ + (z - this.anchorZ) * this.scaleZ;
        }
    }

    static {
        registerArticulatedRenderer(new SafeEmergencyButtonArticulatedRenderer());
        registerArticulatedRenderer(new LanternButtonArticulatedRenderer());
        registerArticulatedRenderer(new TorchButtonArticulatedRenderer());
        registerArticulatedRenderer(new SecretButtonArticulatedRenderer());
        registerArticulatedRenderer(new TrophyButtonArticulatedRenderer());
        registerArticulatedRenderer(new DecorativePropArticulatedRenderer());
    }

    private ClientButtonAnimationRenderer() {
    }

    /**
     * Registers the client chunk-section dirtying listener on {@link ClientButtonAnimationManager#INSTANCE}
     * exactly once so starting or finishing an animation immediately hides or restores the static chunk model.
     */
    public static void registerChunkSectionSync() {
        if (CHUNK_SYNC_REGISTERED.compareAndSet(false, true)) {
            ClientButtonAnimationManager.INSTANCE.addLifecycleListener(
                    (dimensionId, pos, active) -> markSectionDirtyForAnimation(dimensionId, pos, active)
            );
            ClientButtonAnimationManager.INSTANCE.setPendingHideExpiredListener(
                    ClientRenderPipelineCompat::onPendingHideExpiredWithoutConfirmation
            );
        }
    }

    /**
     * Returns {@code true} if {@code pos} is non-null and lies within the 16x16x16 block bounds of {@code sectionPos}.
     */
    public static boolean isPosWithinSection(@Nullable SectionPos sectionPos, @Nullable BlockPos pos) {
        if (sectionPos == null || pos == null) {
            return false;
        }
        return (pos.getX() >> 4) == sectionPos.x()
                && (pos.getY() >> 4) == sectionPos.y()
                && (pos.getZ() >> 4) == sectionPos.z();
    }

    /**
     * Returns {@code true} when static chunk-mesh baking should skip {@code state} at {@code pos}
     * because an active dynamic animation is currently rendering it.
     */
    public static boolean shouldHideStaticBlockModel(
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos,
            @Nullable BlockState state
    ) {
        return shouldHideStaticBlockModel(level, null, pos, state);
    }

    /**
     * Section-bounds-validated overload called by {@code SectionCompilerAnimationMixin} so local
     * variable or neighbor lookup mismatches can never hide blocks outside the compiling section.
     */
    public static boolean shouldHideStaticBlockModel(
            @Nullable BlockAndTintGetter level,
            @Nullable SectionPos sectionPos,
            @Nullable BlockPos pos,
            @Nullable BlockState state
    ) {
        if (pos == null || state == null) {
            return false;
        }
        if (sectionPos != null && !isPosWithinSection(sectionPos, pos)) {
            return false;
        }
        StaticBlockHidingBackend backend = ClientRenderPipelineCompat.getActiveBackend();
        if (!backend.shouldHideInVanillaSectionCompiler(level, sectionPos, pos, state)) {
            return false;
        }
        if (!ClientButtonAnimationManager.INSTANCE.hasAnyActiveAnimations()) {
            return false;
        }
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            return false;
        }
        if (!ClientButtonAnimationObserver.isTrackedAnimatedBlock(state.getBlock())) {
            return false;
        }
        ResourceKey<Level> dimension = resolveDimension(level);
        return dimension != null && ClientButtonAnimationManager.INSTANCE.onSectionCompilerCheck(dimension, pos);
    }

    @Nullable
    private static ResourceKey<Level> resolveDimension(@Nullable BlockAndTintGetter level) {
        if (level instanceof Level world) {
            return world.dimension();
        }
        if (level instanceof RenderChunkRegionAccessor regionAccessor) {
            Level regionLevel = regionAccessor.infinitybuttons$getLevel();
            if (regionLevel != null) {
                return regionLevel.dimension();
            }
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.level != null) {
            return minecraft.level.dimension();
        }
        return null;
    }

    static boolean markSectionDirtyForAnimation(String dimensionId, BlockPos pos) {
        return markSectionDirtyForAnimation(dimensionId, pos, true);
    }

    static boolean markSectionDirtyForAnimation(String dimensionId, BlockPos pos, boolean active) {
        if (dimensionId == null || pos == null) {
            return false;
        }
        return ClientRenderPipelineCompat.getActiveBackend()
                .requestBlockVisibilityUpdate(dimensionId, pos, active);
    }

    static boolean scheduleVanillaSetBlocksDirty(String dimensionId, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return false;
        }
        Runnable dirtyTask = () -> {
            ClientLevel level = minecraft.level;
            if (level == null || minecraft.levelRenderer == null) {
                return;
            }
            if (!ClientButtonAnimationManager.dimensionKey(level.dimension()).equals(dimensionId)) {
                return;
            }
            // Use setBlocksDirty so LevelRenderer marks the section with playerChanged=true,
            // enabling synchronous main-thread compilation in the same frame and eliminating async ghosting.
            minecraft.levelRenderer.setBlocksDirty(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX(), pos.getY(), pos.getZ()
            );
        };
        if (minecraft.isSameThread()) {
            dirtyTask.run();
        } else {
            minecraft.execute(dirtyTask);
        }
        return true;
    }

    public static void registerArticulatedRenderer(ArticulatedButtonRenderer renderer) {
        ARTICULATED_RENDERERS.add(Objects.requireNonNull(renderer, "renderer"));
    }

    public static void registerPriorityArticulatedRenderer(ArticulatedButtonRenderer renderer) {
        ArticulatedButtonRenderer nonNull = Objects.requireNonNull(renderer, "renderer");
        for (ArticulatedButtonRenderer existing : ARTICULATED_RENDERERS) {
            if (existing.getClass().equals(nonNull.getClass())) {
                return;
            }
        }
        ARTICULATED_RENDERERS.add(0, nonNull);
    }

    @Nullable
    public static ArticulatedButtonRenderer findArticulatedRenderer(BlockState state) {
        for (ArticulatedButtonRenderer renderer : ARTICULATED_RENDERERS) {
            if (renderer.supports(state)) {
                return renderer;
            }
        }
        return null;
    }

    public static boolean matchesRenderPass(@Nullable BlockRenderLayerHelper.RenderLayer layer, RenderPass pass) {
        Objects.requireNonNull(pass, "pass");
        boolean translucent = layer == BlockRenderLayerHelper.RenderLayer.TRANSLUCENT;
        return pass == RenderPass.TRANSLUCENT ? translucent : !translucent;
    }

    public static boolean matchesRenderPass(@Nullable RenderType layerRenderType, RenderPass pass) {
        Objects.requireNonNull(pass, "pass");
        boolean translucent = layerRenderType == RenderType.translucent();
        return pass == RenderPass.TRANSLUCENT ? translucent : !translucent;
    }

    public static RenderType resolveRenderType(BlockState state, @Nullable ArticulatedButtonRenderer articulated) {
        BlockRenderLayerHelper.RenderLayer layer = articulated != null
                ? articulated.resolveRenderLayer(state)
                : BlockRenderLayerHelper.classify(state.getBlock());
        if (layer == BlockRenderLayerHelper.RenderLayer.TRANSLUCENT) {
            return RenderType.translucent();
        }
        if (layer == BlockRenderLayerHelper.RenderLayer.CUTOUT) {
            return RenderType.cutout();
        }
        return RenderType.solid();
    }

    /**
     * Maps a chunk-layer {@link RenderType} ({@code solid}/{@code cutout}/{@code translucent})
     * to the corresponding block-atlas {@link Sheets} {@link RenderType} for immediate dynamic rendering.
     */
    public static RenderType resolveBlockSheetRenderType(@Nullable RenderType layerRenderType) {
        if (layerRenderType == RenderType.translucent()) {
            return Sheets.translucentItemSheet();
        }
        if (layerRenderType == RenderType.cutout() || layerRenderType == RenderType.cutoutMipped()) {
            return Sheets.cutoutBlockSheet();
        }
        return Sheets.solidBlockSheet();
    }

    /**
     * Renders an articulated animated block state using its resolved block-atlas {@link RenderType}
     * and live world-position {@code BlockColors} tint across 1.21.1 / 1.21.4 / 1.21.5 × NeoForge / Fabric.
     */
    public static void renderAnimatedBlockState(ArticulatedButtonRenderer.ArticulatedRenderContext context) {
        renderAnimatedBlockState(
                context.level(),
                context.pos(),
                context.state(),
                context.poseStack(),
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay(),
                context.renderType()
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderAnimatedBlockState(
            ClientLevel level,
            BlockPos pos,
            BlockState state,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            @Nullable RenderType layerRenderType
    ) {
        if (state.getRenderShape() != RenderShape.MODEL) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        BlockRenderDispatcher blockRenderer = minecraft.getBlockRenderer();
        int tint = minecraft.getBlockColors().getColor(state, level, pos, 0);
        float red = (tint >> 16 & 255) / 255.0f;
        float green = (tint >> 8 & 255) / 255.0f;
        float blue = (tint & 255) / 255.0f;
        RenderType sheetType = resolveBlockSheetRenderType(layerRenderType);
        VertexConsumer consumer = bufferSource.getBuffer(sheetType);
        //? if >=1.21.5 {
        /*ModelBlockRenderer.renderModel(
                poseStack.last(),
                consumer,
                blockRenderer.getBlockModel(state),
                red,
                green,
                blue,
                packedLight,
                packedOverlay
        );
        *///?} else {
        blockRenderer.getModelRenderer().renderModel(
                poseStack.last(),
                consumer,
                state,
                blockRenderer.getBlockModel(state),
                red,
                green,
                blue,
                packedLight,
                packedOverlay
        );
        //?}
    }

    /**
     * Advances client animation and alarm pulse lifecycles on each client tick, cleans up previous
     * dimension state on dimension transitions or when {@code level == null}, and immediately clears
     * state if disabled via config.
     */
    public static void onClientTick(@Nullable ClientLevel level) {
        ResourceKey<Level> currentDimension = level == null ? null : level.dimension();
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            if (ClientButtonAnimationManager.INSTANCE.activeCount() > 0) {
                ClientButtonAnimationManager.INSTANCE.clearAll();
            }
            if (ClientAlarmPulseManager.INSTANCE.activeCount() > 0) {
                ClientAlarmPulseManager.INSTANCE.clearAll();
            }
            ClientButtonAnimationManager.INSTANCE.onActiveDimensionObserved(currentDimension);
            ClientAlarmPulseManager.INSTANCE.onActiveDimensionObserved(currentDimension);
            return;
        }
        if (level == null) {
            ClientButtonAnimationManager.INSTANCE.onActiveDimensionObserved((ResourceKey<Level>) null);
            ClientAlarmPulseManager.INSTANCE.onActiveDimensionObserved((ResourceKey<Level>) null);
            return;
        }
        long gameTime = level.getGameTime();
        ClientButtonAnimationManager.INSTANCE.tickActiveDimension(currentDimension, gameTime);
        ClientAlarmPulseManager.INSTANCE.tickActiveDimension(currentDimension, gameTime);
    }

    /**
     * Renders opaque ({@code SOLID} and {@code CUTOUT}) animated button models during {@code AFTER_ENTITIES}.
     * Returns the set of {@link RenderType}s actually written this frame, or an empty set on idle frames
     * with zero heap allocations.
     */
    public static Set<RenderType> renderOpaque(
            @Nullable ClientLevel level,
            @Nullable PoseStack poseStack,
            @Nullable MultiBufferSource bufferSource,
            @Nullable Camera camera,
            float partialTick
    ) {
        return renderPass(RenderPass.OPAQUE, level, poseStack, bufferSource, camera, partialTick);
    }

    /**
     * Renders translucent ({@code TRANSLUCENT}) animated button models and emergency alarm glow pulses
     * during {@code AFTER_TRANSLUCENT}. Returns the set of {@link RenderType}s actually written this frame,
     * or an empty set on idle frames with zero heap allocations.
     */
    public static Set<RenderType> renderTranslucent(
            @Nullable ClientLevel level,
            @Nullable PoseStack poseStack,
            @Nullable MultiBufferSource bufferSource,
            @Nullable Camera camera,
            float partialTick
    ) {
        return renderPass(RenderPass.TRANSLUCENT, level, poseStack, bufferSource, camera, partialTick);
    }

    /**
     * Renders all active button animations and alarm glow pulses for the current client level
     * across both opaque and translucent passes.
     */
    public static void render(
            @Nullable ClientLevel level,
            @Nullable PoseStack poseStack,
            @Nullable MultiBufferSource bufferSource,
            @Nullable Camera camera,
            float partialTick
    ) {
        renderOpaque(level, poseStack, bufferSource, camera, partialTick);
        renderTranslucent(level, poseStack, bufferSource, camera, partialTick);
    }

    /**
     * Flushes only the {@link RenderType} batches actually written during a dynamic animation or alarm-pulse pass.
     * No-ops safely on {@code null}/empty sets or non-{@link MultiBufferSource.BufferSource} wrappers,
     * preserving Iris shader stage boundaries and Fabulous transparency targets without global {@code endBatch()}.
     */
    public static void flushUsedRenderTypes(
            @Nullable MultiBufferSource bufferSource,
            @Nullable Set<RenderType> usedRenderTypes
    ) {
        if (usedRenderTypes == null || usedRenderTypes.isEmpty()
                || !(bufferSource instanceof MultiBufferSource.BufferSource batchBufferSource)) {
            return;
        }
        for (RenderType renderType : usedRenderTypes) {
            batchBufferSource.endBatch(renderType);
        }
    }

    public static Set<RenderType> renderPass(
            RenderPass pass,
            @Nullable ClientLevel level,
            @Nullable PoseStack poseStack,
            @Nullable MultiBufferSource bufferSource,
            @Nullable Camera camera,
            float partialTick
    ) {
        Objects.requireNonNull(pass, "pass");
        if (level == null || poseStack == null || bufferSource == null || camera == null) {
            return Collections.emptySet();
        }
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            return Collections.emptySet();
        }

        boolean hasAnimations = ClientButtonAnimationManager.INSTANCE.hasActiveAnimations(level.dimension());
        boolean hasPulses = pass == RenderPass.TRANSLUCENT
                && ClientAlarmPulseManager.INSTANCE.hasActivePulses(level.dimension());
        if (!hasAnimations && !hasPulses) {
            return Collections.emptySet();
        }

        Vec3 cameraPos = camera.getPosition();
        long gameTime = level.getGameTime();
        Set<RenderType> usedRenderTypes = null;

        if (hasAnimations) {
            usedRenderTypes = renderActiveAnimations(
                    pass, level, poseStack, bufferSource, cameraPos, gameTime, partialTick, null
            );
        }
        if (hasPulses) {
            boolean renderedPulses = renderActiveAlarmPulses(
                    level, poseStack, bufferSource, cameraPos, gameTime, partialTick
            );
            if (renderedPulses) {
                if (usedRenderTypes == null) {
                    usedRenderTypes = new LinkedHashSet<>(2);
                }
                usedRenderTypes.add(RenderType.debugQuads());
            }
        }
        return usedRenderTypes == null ? Collections.emptySet() : usedRenderTypes;
    }

    @Nullable
    private static Set<RenderType> renderActiveAnimations(
            RenderPass pass,
            ClientLevel level,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 cameraPos,
            long gameTime,
            float partialTick,
            @Nullable Set<RenderType> usedRenderTypes
    ) {
        Collection<ClientButtonAnimationManager.AnimationEntry> entries =
                ClientButtonAnimationManager.INSTANCE.snapshotEntries(level.dimension());
        if (entries.isEmpty()) {
            return usedRenderTypes;
        }

        Set<RenderType> writtenTypes = usedRenderTypes;
        for (ClientButtonAnimationManager.AnimationEntry entry : entries) {
            BlockPos pos = entry.pos();
            if (!ClientButtonAnimationManager.INSTANCE.shouldRenderDynamicModel(level.dimension(), pos)) {
                continue;
            }
            Vec3 blockCenter = Vec3.atCenterOf(pos);
            if (SableCompat.distanceWithSubLevels(level, cameraPos, blockCenter) > MAX_RENDER_DISTANCE) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!ClientButtonAnimationObserver.isTrackedAnimatedBlock(state.getBlock())) {
                ClientButtonAnimationManager.INSTANCE.onBlockRemoved(level.dimension(), pos);
                continue;
            }

            ArticulatedButtonRenderer articulated = findArticulatedRenderer(state);
            RenderType renderType = resolveRenderType(state, articulated);
            boolean matchesPass = articulated != null
                    ? articulated.supportsRenderPass(state, pass)
                    : matchesRenderPass(renderType, pass);
            if (!matchesPass) {
                continue;
            }

            boolean pendingRestore = ClientButtonAnimationManager.INSTANCE.isPendingRestore(level.dimension(), pos);
            float rawProgress = pendingRestore ? 1.0f : entry.rawProgress(gameTime, partialTick);
            float eased = pendingRestore ? 1.0f : entry.easedProgress(gameTime, partialTick);
            float interpolated = pendingRestore ? entry.targetValue() : entry.interpolatedValue(gameTime, partialTick);
            int packedLight = resolveAnimatedBlockLight(level, pos, state);

            poseStack.pushPose();
            applySubLevelBlockTransform(level, pos, cameraPos, partialTick, poseStack);

            if (writtenTypes == null) {
                writtenTypes = new LinkedHashSet<>(4);
            }
            if (articulated != null) {
                articulated.renderForPass(
                        new ArticulatedButtonRenderer.ArticulatedRenderContext(
                                level,
                                pos,
                                state,
                                entry,
                                interpolated,
                                eased,
                                partialTick,
                                poseStack,
                                bufferSource,
                                packedLight,
                                OverlayTexture.NO_OVERLAY,
                                renderType
                        ),
                        pass,
                        writtenTypes
                );
            } else {
                renderSimplePressButton(
                        level, pos, state, entry, eased, rawProgress, poseStack, bufferSource, packedLight, renderType
                );
                writtenTypes.add(resolveBlockSheetRenderType(renderType));
            }

            poseStack.popPose();
        }
        if (writtenTypes == null || writtenTypes.isEmpty()) {
            return null;
        }
        return orderUsedRenderTypesForFlush(writtenTypes);
    }

    /**
     * Merges two packed light values by taking the per-channel maximum of block light and sky light.
     */
    public static int mergePackedLightMax(int primaryPackedLight, int secondaryPackedLight) {
        int blockLight = Math.max(LightTexture.block(primaryPackedLight), LightTexture.block(secondaryPackedLight));
        int skyLight = Math.max(LightTexture.sky(primaryPackedLight), LightTexture.sky(secondaryPackedLight));
        return LightTexture.pack(blockLight, skyLight);
    }

    /**
     * Resolves packed light for an animated block. Standard blocks sample {@code pos} directly,
     * while wall-embedded {@link AbstractSecretButton} blocks combine {@code pos} with the exposed
     * front neighbor {@code pos.relative(FACING)} to prevent darkening and start/stop flicker.
     */
    public static int resolveAnimatedBlockLight(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        int selfLight = LevelRenderer.getLightColor(level, pos);
        if (state.getBlock() instanceof AbstractSecretButton) {
            return SecretButtonArticulatedRenderer.resolveExposedFaceLight(level, pos, state, selfLight);
        }
        return selfLight;
    }

    /**
     * Applies camera-relative translation plus any Sable sub-level rotation and scale matrix to
     * {@code poseStack}, keeping both vertex positions and surface normals aligned with moving ships.
     */
    public static void applySubLevelBlockTransform(
            @Nullable Level level,
            BlockPos pos,
            Vec3 cameraPos,
            float partialTick,
            PoseStack poseStack
    ) {
        SableCompat.SubLevelBlockTransform transform =
                SableCompat.resolveSubLevelBlockTransform(level, pos, partialTick);
        applySubLevelBlockTransform(transform, cameraPos, poseStack);
    }

    public static void applySubLevelBlockTransform(
            SableCompat.SubLevelBlockTransform transform,
            Vec3 cameraPos,
            PoseStack poseStack
    ) {
        Vec3 worldOrigin = transform.worldOrigin();
        poseStack.translate(
                worldOrigin.x - cameraPos.x,
                worldOrigin.y - cameraPos.y,
                worldOrigin.z - cameraPos.z
        );
        Matrix4f linearTransform = transform.localLinearTransform();
        if (linearTransform != null) {
            poseStack.mulPose(linearTransform);
        }
    }

    @Nullable
    static Set<RenderType> orderUsedRenderTypesForFlush(@Nullable Set<RenderType> usedRenderTypes) {
        if (usedRenderTypes == null || usedRenderTypes.size() <= 1) {
            return usedRenderTypes;
        }
        RenderType translucentSheet = Sheets.translucentItemSheet();
        if (usedRenderTypes.remove(translucentSheet)) {
            usedRenderTypes.add(translucentSheet);
        }
        return usedRenderTypes;
    }

    private static boolean renderActiveAlarmPulses(
            ClientLevel level,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 cameraPos,
            long gameTime,
            float partialTick
    ) {
        Collection<ClientAlarmPulseManager.PulseEntry> pulses =
                ClientAlarmPulseManager.INSTANCE.snapshotEntries(level.dimension());
        if (pulses.isEmpty()) {
            return false;
        }

        VertexConsumer consumer = null;
        for (ClientAlarmPulseManager.PulseEntry pulse : pulses) {
            BlockPos pos = pulse.pos();
            Vec3 blockCenter = Vec3.atCenterOf(pos);
            if (SableCompat.distanceWithSubLevels(level, cameraPos, blockCenter) > MAX_RENDER_DISTANCE) {
                continue;
            }
            float intensity = pulse.pulseIntensity(gameTime, partialTick);
            if (intensity <= 0.01f) {
                continue;
            }

            if (consumer == null) {
                consumer = bufferSource.getBuffer(RenderType.debugQuads());
            }

            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getShape(level, pos);
            AABB bounds = shape.isEmpty()
                    ? new AABB(0.25d, 0.25d, 0.25d, 0.75d, 0.75d, 0.75d)
                    : shape.bounds();
            double inflate = 0.04d + 0.08d * intensity;
            AABB glowBox = bounds.inflate(inflate);

            poseStack.pushPose();
            applySubLevelBlockTransform(level, pos, cameraPos, partialTick, poseStack);
            Matrix4f matrix = poseStack.last().pose();
            float alpha = 0.36f * intensity;
            emitColoredBox(
                    consumer,
                    matrix,
                    (float) glowBox.minX,
                    (float) glowBox.minY,
                    (float) glowBox.minZ,
                    (float) glowBox.maxX,
                    (float) glowBox.maxY,
                    (float) glowBox.maxZ,
                    1.0f,
                    0.12f,
                    0.12f,
                    alpha
            );
            poseStack.popPose();
        }
        return consumer != null;
    }

    static void emitColoredBox(
            VertexConsumer consumer,
            Matrix4f matrix,
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ,
            float r,
            float g,
            float b,
            float a
    ) {
        // North (-Z)
        emitQuad(consumer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);
        // South (+Z)
        emitQuad(consumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, r, g, b, a);
        // West (-X)
        emitQuad(consumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, a);
        // East (+X)
        emitQuad(consumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
        // Down (-Y)
        emitQuad(consumer, matrix, minX, minY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        // Up (+Y)
        emitQuad(consumer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
    }

    private static void emitQuad(
            VertexConsumer consumer,
            Matrix4f matrix,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float x3,
            float y3,
            float z3,
            float r,
            float g,
            float b,
            float a
    ) {
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a);
    }

    public static PressAnimationProfile resolvePressAnimationProfile(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof LampButton) {
            return LAMP_PROFILE;
        }
        if (block instanceof ConsoleButton) {
            return CONSOLE_PROFILE;
        }
        if (block instanceof DoorbellButton) {
            return DOORBELL_PROFILE;
        }
        if (block instanceof LetterButton) {
            return LETTER_PROFILE;
        }
        return ButtonAnimationCategory.classify(block).profile().toPressAnimationProfile();
    }

    /**
     * Computes a surface-anchored scaling transform for simple press buttons.
     * Pivots strictly on the mounting face ({@code y = 0} for {@code FLOOR}, {@code y = 1} for {@code CEILING},
     * {@code 0} or {@code 1} along the wall normal for {@code WALL}) and settles cleanly to {@code (1, 1, 1)}
     * at animation completion so the handoff back to static chunk rendering has zero pop or clipping.
     */
    public static SurfaceAnchoredPressTransform computeSurfaceAnchoredPressTransform(
            BlockState state,
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress,
            float rawProgress
    ) {
        return computeSurfaceAnchoredPressTransform(
                resolvePressDirection(state),
                resolvePressAnimationProfile(state),
                entry,
                easedProgress,
                rawProgress
        );
    }

    public static SurfaceAnchoredPressTransform computeSurfaceAnchoredPressTransform(
            Direction pressDir,
            PressAnimationProfile profile,
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float remaining = 1.0f - easedProgress;
        boolean pressing = entry.targetValue() >= entry.startValue();

        float rawAxisScale = pressing
                ? 1.0f + profile.pressStartStretch() * remaining
                : 1.0f - profile.releaseStartCompression() * remaining;
        float scaleAlongAxis = Math.max(MIN_SURFACE_AXIS_SCALE, Math.min(MAX_SURFACE_AXIS_SCALE, rawAxisScale));

        float impactBell = (float) Math.sin(Math.PI * clampedRaw);
        float rawLateralScale = pressing
                ? 1.0f + profile.lateralSquash() * impactBell
                : 1.0f - profile.lateralSquash() * 0.5f * impactBell;
        float scaleLateral = Math.max(0.95f, Math.min(1.06f, rawLateralScale));

        float anchorX = pressDir.getAxis() == Direction.Axis.X ? (pressDir.getStepX() > 0 ? 1.0f : 0.0f) : 0.5f;
        float anchorY = pressDir.getAxis() == Direction.Axis.Y ? (pressDir.getStepY() > 0 ? 1.0f : 0.0f) : 0.5f;
        float anchorZ = pressDir.getAxis() == Direction.Axis.Z ? (pressDir.getStepZ() > 0 ? 1.0f : 0.0f) : 0.5f;

        float scaleX = pressDir.getAxis() == Direction.Axis.X ? scaleAlongAxis : scaleLateral;
        float scaleY = pressDir.getAxis() == Direction.Axis.Y ? scaleAlongAxis : scaleLateral;
        float scaleZ = pressDir.getAxis() == Direction.Axis.Z ? scaleAlongAxis : scaleLateral;

        return new SurfaceAnchoredPressTransform(anchorX, anchorY, anchorZ, scaleX, scaleY, scaleZ);
    }

    public static void applySurfaceAnchoredPressTransform(
            PoseStack poseStack,
            SurfaceAnchoredPressTransform transform
    ) {
        poseStack.translate(transform.anchorX(), transform.anchorY(), transform.anchorZ());
        poseStack.scale(transform.scaleX(), transform.scaleY(), transform.scaleZ());
        poseStack.translate(-transform.anchorX(), -transform.anchorY(), -transform.anchorZ());
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderSimplePressButton(
            ClientLevel level,
            BlockPos pos,
            BlockState state,
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress,
            float rawProgress,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            RenderType renderType
    ) {
        SurfaceAnchoredPressTransform transform =
                computeSurfaceAnchoredPressTransform(state, entry, easedProgress, rawProgress);

        poseStack.pushPose();
        applySurfaceAnchoredPressTransform(poseStack, transform);

        renderAnimatedBlockState(
                level,
                pos,
                state,
                poseStack,
                bufferSource,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                renderType
        );
        poseStack.popPose();
    }

    public static Direction resolvePressDirection(BlockState state) {
        if (state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                && state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)) {
            AttachFace face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
            Direction facing = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING);
            return switch (face) {
                case FLOOR -> Direction.DOWN;
                case CEILING -> Direction.UP;
                case WALL -> facing.getOpposite();
            };
        }
        if (state.getBlock() instanceof AbstractHorizontalButton
                && state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        }
        return Direction.DOWN;
    }
}
