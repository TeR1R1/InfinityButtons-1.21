package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * World-stage client renderer for active button animations.
 * Uses zero {@code BlockEntity} instances, skips idle frames in O(1), supports pluggable
 * {@link ArticulatedButtonRenderer} delegates, and silently falls back to static {@code BlockState}
 * chunk rendering whenever animations are disabled or complete.
 */
public final class ClientButtonAnimationRenderer {

    public static final double MAX_RENDER_DISTANCE_SQ = 64.0d * 64.0d;
    public static final float SIMPLE_BUTTON_PRESS_DISPLACEMENT = 1.0f / 16.0f;
    public static final float SIMPLE_BUTTON_SCALE_COMPRESSION = 0.06f;

    private static final List<ArticulatedButtonRenderer> ARTICULATED_RENDERERS = new CopyOnWriteArrayList<>();

    static {
        registerArticulatedRenderer(new SafeEmergencyButtonArticulatedRenderer());
        registerArticulatedRenderer(new LanternButtonArticulatedRenderer());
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
     * Advances client animation state on each client tick, cleans up previous dimension state on dimension
     * transitions or when {@code level == null}, and immediately clears state if disabled via config.
     */
    public static void onClientTick(@Nullable ClientLevel level) {
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            if (ClientButtonAnimationManager.INSTANCE.activeCount() > 0) {
                ClientButtonAnimationManager.INSTANCE.clearAll();
            }
            ClientButtonAnimationManager.INSTANCE.onActiveDimensionObserved(level == null ? null : level.dimension());
            return;
        }
        if (level == null) {
            ClientButtonAnimationManager.INSTANCE.onActiveDimensionObserved((ResourceKey<Level>) null);
            return;
        }
        ClientButtonAnimationManager.INSTANCE.tickActiveDimension(level.dimension(), level.getGameTime());
    }

    /**
     * Renders all active button animations for the current client level during the world render stage.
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
        if (!ClientButtonAnimationManager.INSTANCE.hasActiveAnimations(level.dimension())) {
            return;
        }

        Collection<ClientButtonAnimationManager.AnimationEntry> entries =
                ClientButtonAnimationManager.INSTANCE.snapshotEntries(level.dimension());
        if (entries.isEmpty()) {
            return;
        }

        Vec3 cameraPos = camera.getPosition();
        long gameTime = level.getGameTime();

        for (ClientButtonAnimationManager.AnimationEntry entry : entries) {
            BlockPos pos = entry.pos();
            double dx = (pos.getX() + 0.5d) - cameraPos.x;
            double dy = (pos.getY() + 0.5d) - cameraPos.y;
            double dz = (pos.getZ() + 0.5d) - cameraPos.z;
            if ((dx * dx + dy * dy + dz * dz) > MAX_RENDER_DISTANCE_SQ) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!ClientButtonAnimationObserver.isTrackedAnimatedBlock(state.getBlock())) {
                ClientButtonAnimationManager.INSTANCE.onBlockRemoved(level.dimension(), pos);
                continue;
            }

            float eased = entry.easedProgress(gameTime, partialTick);
            float interpolated = entry.interpolatedValue(gameTime, partialTick);
            int packedLight = LevelRenderer.getLightColor(level, pos);

            poseStack.pushPose();
            poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);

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
