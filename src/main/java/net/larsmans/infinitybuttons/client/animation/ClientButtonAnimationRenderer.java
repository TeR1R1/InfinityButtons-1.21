package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.mixin.client.RenderChunkRegionAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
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
import java.util.List;
import java.util.Objects;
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
                    (dimensionId, pos, active) -> markSectionDirtyForAnimation(dimensionId, pos)
            );
        }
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
        if (pos == null || state == null) {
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

    private static void markSectionDirtyForAnimation(String dimensionId, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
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
     * Renders all active button animations and alarm glow pulses for the current client level
     * during the world render stage.
     */
    public static void render(
            @Nullable ClientLevel level,
            @Nullable PoseStack poseStack,
            @Nullable MultiBufferSource bufferSource,
            @Nullable Camera camera,
            float partialTick
    ) {
        if (level == null || poseStack == null || bufferSource == null || camera == null) {
            return;
        }
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            return;
        }

        boolean hasAnimations = ClientButtonAnimationManager.INSTANCE.hasActiveAnimations(level.dimension());
        boolean hasPulses = ClientAlarmPulseManager.INSTANCE.hasActivePulses(level.dimension());
        if (!hasAnimations && !hasPulses) {
            return;
        }

        Vec3 cameraPos = camera.getPosition();
        long gameTime = level.getGameTime();

        if (hasAnimations) {
            renderActiveAnimations(level, poseStack, bufferSource, cameraPos, gameTime, partialTick);
        }
        if (hasPulses) {
            renderActiveAlarmPulses(level, poseStack, bufferSource, cameraPos, gameTime, partialTick);
        }
    }

    private static void renderActiveAnimations(
            ClientLevel level,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 cameraPos,
            long gameTime,
            float partialTick
    ) {
        Collection<ClientButtonAnimationManager.AnimationEntry> entries =
                ClientButtonAnimationManager.INSTANCE.snapshotEntries(level.dimension());
        if (entries.isEmpty()) {
            return;
        }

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

            Vec3 projectedOrigin = SableCompat.projectOutOfSubLevel(level, Vec3.atLowerCornerOf(pos));
            boolean pendingRestore = ClientButtonAnimationManager.INSTANCE.isPendingRestore(level.dimension(), pos);
            float rawProgress = pendingRestore ? 1.0f : entry.rawProgress(gameTime, partialTick);
            float eased = pendingRestore ? 1.0f : entry.easedProgress(gameTime, partialTick);
            float interpolated = pendingRestore ? entry.targetValue() : entry.interpolatedValue(gameTime, partialTick);
            int packedLight = LevelRenderer.getLightColor(level, pos);

            poseStack.pushPose();
            poseStack.translate(
                    projectedOrigin.x - cameraPos.x,
                    projectedOrigin.y - cameraPos.y,
                    projectedOrigin.z - cameraPos.z
            );

            ArticulatedButtonRenderer articulated = findArticulatedRenderer(state);
            RenderType renderType = resolveRenderType(state, articulated);
            if (articulated != null) {
                articulated.render(new ArticulatedButtonRenderer.ArticulatedRenderContext(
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
                ));
            } else {
                renderSimplePressButton(
                        level, pos, state, entry, eased, rawProgress, poseStack, bufferSource, packedLight, renderType
                );
            }

            poseStack.popPose();
        }
    }

    private static void renderActiveAlarmPulses(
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
            return;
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

            Vec3 projectedOrigin = SableCompat.projectOutOfSubLevel(level, Vec3.atLowerCornerOf(pos));
            poseStack.pushPose();
            poseStack.translate(
                    projectedOrigin.x - cameraPos.x,
                    projectedOrigin.y - cameraPos.y,
                    projectedOrigin.z - cameraPos.z
            );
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
        if (block instanceof EmergencyButton || block instanceof SafeEmergencyButton) {
            return EMERGENCY_PROFILE;
        }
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
        if (block instanceof WoodenButton || block instanceof FallingButton) {
            return WOOD_OR_SOFT_PROFILE;
        }
        return STANDARD_RIGID_PROFILE;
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
