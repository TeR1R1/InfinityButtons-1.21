package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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

/**
 * World-stage client renderer for active button animations and emergency alarm glow pulses.
 * Uses zero {@code BlockEntity} instances, skips idle frames in O(1), supports pluggable
 * {@link ArticulatedButtonRenderer} delegates, and silently falls back to static {@code BlockState}
 * chunk rendering whenever animations are disabled or complete.
 */
public final class ClientButtonAnimationRenderer {

    public static final double MAX_RENDER_DISTANCE = 64.0d;
    public static final double MAX_RENDER_DISTANCE_SQ = MAX_RENDER_DISTANCE * MAX_RENDER_DISTANCE;
    public static final float SIMPLE_BUTTON_PRESS_DISPLACEMENT = 1.0f / 16.0f;
    public static final float SIMPLE_BUTTON_SCALE_COMPRESSION = 0.06f;

    private static final List<ArticulatedButtonRenderer> ARTICULATED_RENDERERS = new CopyOnWriteArrayList<>();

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

    public static List<ArticulatedButtonRenderer> getArticulatedRenderers() {
        return List.copyOf(ARTICULATED_RENDERERS);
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
            float eased = entry.easedProgress(gameTime, partialTick);
            float interpolated = entry.interpolatedValue(gameTime, partialTick);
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
                renderSimplePressButton(state, interpolated, poseStack, bufferSource, packedLight);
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

    private static void renderSimplePressButton(
            BlockState state,
            float interpolatedValue,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        Direction pressDir = resolvePressDirection(state);
        float displacement = SIMPLE_BUTTON_PRESS_DISPLACEMENT * interpolatedValue;
        float scaleAlongAxis = 1.0f - SIMPLE_BUTTON_SCALE_COMPRESSION * interpolatedValue;

        poseStack.pushPose();
        poseStack.translate(
                pressDir.getStepX() * displacement,
                pressDir.getStepY() * displacement,
                pressDir.getStepZ() * displacement
        );
        poseStack.translate(0.5d, 0.5d, 0.5d);
        poseStack.scale(
                pressDir.getAxis() == Direction.Axis.X ? scaleAlongAxis : 1.0f,
                pressDir.getAxis() == Direction.Axis.Y ? scaleAlongAxis : 1.0f,
                pressDir.getAxis() == Direction.Axis.Z ? scaleAlongAxis : 1.0f
        );
        poseStack.translate(-0.5d, -0.5d, -0.5d);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                bufferSource,
                packedLight,
                OverlayTexture.NO_OVERLAY
        );
        poseStack.popPose();
    }

    private static Direction resolvePressDirection(BlockState state) {
        if (state.getBlock() instanceof AbstractButton
                && state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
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
