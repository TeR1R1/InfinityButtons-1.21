package net.larsmans.infinitybuttons.compat.twilightforest.client;

//? if neoforge {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.client.animation.ArticulatedButtonRenderer;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handcrafted zero-{@code BlockEntity} {@link ArticulatedButtonRenderer} for Twilight Forest's
 * 3 interactive mechanisms:
 * <ul>
 *     <li>{@link CarminiteReactorButton}: arcane energy pulse scaling, axial core kick,
 *     and high-frequency micro-tremor;</li>
 *     <li>{@link TwilightJarButton}: bottom-anchored cork/jar compression, elastic glass wiggle,
 *     and gentle release hop.</li>
 * </ul>
 * Strictly isolated under {@code compat/twilightforest/client/} and guarded with {@code //? if neoforge}
 * so dedicated servers and Fabric builds never load or reference client classes.
 */
public final class TwilightMechanismArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float REACTOR_MAX_PULSE_SCALE = 0.065f;
    public static final float REACTOR_MAX_AXIAL_KICK = 0.45f / 16.0f;
    public static final float REACTOR_MAX_TWIST_DEGREES = 3.2f;

    public static final float JAR_MAX_CORK_SQUASH_Y = 0.12f;
    public static final float JAR_MAX_RADIAL_BULGE = 0.06f;
    public static final float JAR_MAX_WIGGLE_DEGREES = 7.5f;
    public static final float JAR_MAX_RELEASE_HOP = 0.50f / 16.0f;
    /** Half-extent of the Twilight Jar base footprint ({@code [3, 0, 3] -> [13, 14, 13]} px = {@code 5 / 16}). */
    public static final float JAR_BASE_HALF_EXTENT_BLOCKS = 5.0f / 16.0f;

    public record CarminiteReactorKinematicPose(
            float axialOffset,
            float scaleLateral,
            float scaleDepth,
            float twistDegrees
    ) {
        public static final CarminiteReactorKinematicPose REST =
                new CarminiteReactorKinematicPose(0.0f, 1.0f, 1.0f, 0.0f);
    }

    public record JarKinematicPose(
            float verticalOffset,
            float scaleY,
            float scaleXZ,
            float wiggleXDegrees,
            float wiggleZDegrees
    ) {
        public static final JarKinematicPose REST =
                new JarKinematicPose(0.0f, 1.0f, 1.0f, 0.0f, 0.0f);
    }

    @Override
    public boolean supports(BlockState state) {
        Block block = state.getBlock();
        return block instanceof CarminiteReactorButton
                || block instanceof TwilightJarButton;
    }

    /**
     * Computes nonlinear energy-pulse scaling and core micro-tremor pose for {@link CarminiteReactorButton}.
     * Strictly converges to {@link CarminiteReactorKinematicPose#REST} at {@code rawProgress == 0} and {@code 1}.
     */
    public static CarminiteReactorKinematicPose computeCarminiteReactorPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        if (clampedRaw == 0.0f || clampedRaw == 1.0f) {
            return CarminiteReactorKinematicPose.REST;
        }
        float envelope = 1.0f - clampedRaw;
        boolean pressing = entry.targetValue() >= entry.startValue();
        float pulseWave = (float) Math.sin(Math.PI * clampedRaw);
        float springOsc = (EasingCurves.spring(clampedRaw, 5.0f, (float) (4.0d * Math.PI)) - clampedRaw) * pulseWave;

        float activeScale = pressing
                ? pulseWave * (0.75f + 0.35f * EasingCurves.easeOutBack(clampedRaw, 1.95f))
                : pulseWave * envelope * 0.65f;
        float scaleLateral = 1.0f + REACTOR_MAX_PULSE_SCALE * activeScale + springOsc * 0.03f;
        float scaleDepth = 1.0f + REACTOR_MAX_PULSE_SCALE * (0.6f * activeScale + 0.4f * pulseWave)
                - springOsc * 0.025f;
        float axialOffset = REACTOR_MAX_AXIAL_KICK * pulseWave * (pressing ? 1.0f : -0.45f * envelope);
        float twistDegrees = (springOsc * 1.4f + (easedProgress - clampedRaw) * 0.4f * pulseWave)
                * REACTOR_MAX_TWIST_DEGREES;

        return new CarminiteReactorKinematicPose(axialOffset, scaleLateral, scaleDepth, twistDegrees);
    }

    /**
     * Computes bottom-anchored cork depression squash and elastic jar wiggle pose for {@link TwilightJarButton}.
     * Strictly converges to {@link JarKinematicPose#REST} at {@code rawProgress == 0} and {@code 1}.
     */
    public static JarKinematicPose computeJarPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        if (clampedRaw == 0.0f || clampedRaw == 1.0f) {
            return JarKinematicPose.REST;
        }
        float envelope = 1.0f - clampedRaw;
        boolean releasing = entry.startValue() > entry.targetValue();
        float pulseWave = (float) Math.sin(Math.PI * clampedRaw);
        float springWiggle = (EasingCurves.spring(clampedRaw, 5.2f, (float) (3.5d * Math.PI)) - clampedRaw)
                * pulseWave;
        float combinedOsc = springWiggle + (easedProgress - clampedRaw) * 0.35f * pulseWave;

        float squashFactor = releasing
                ? -pulseWave * envelope * 0.45f
                : pulseWave * (0.75f + 0.35f * EasingCurves.easeOutBack(clampedRaw, 1.85f));
        float scaleY = 1.0f - JAR_MAX_CORK_SQUASH_Y * squashFactor + combinedOsc * 0.055f;
        float scaleXZ = 1.0f + JAR_MAX_RADIAL_BULGE * squashFactor - combinedOsc * 0.03f;

        float wiggleXDegrees = combinedOsc * JAR_MAX_WIGGLE_DEGREES;
        float wiggleZDegrees = -combinedOsc * JAR_MAX_WIGGLE_DEGREES * 0.72f;
        float tiltLift = AnimationMath.computeTiltLiftCompensation(
                JAR_BASE_HALF_EXTENT_BLOCKS,
                JAR_BASE_HALF_EXTENT_BLOCKS,
                wiggleXDegrees,
                wiggleZDegrees,
                scaleXZ
        );

        float hopBell = releasing ? pulseWave * envelope : 0.0f;
        float releaseHop = hopBell * JAR_MAX_RELEASE_HOP
                + (releasing ? Math.max(0.0f, combinedOsc) * 0.28f / 16.0f : 0.0f);
        float verticalOffset = Math.max(tiltLift, Math.max(0.0f, releaseHop));

        return new JarKinematicPose(verticalOffset, scaleY, scaleXZ, wiggleXDegrees, wiggleZDegrees);
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        BlockState state = context.state();
        Block block = state.getBlock();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        long gameTime = context.level().getGameTime();
        float rawProgress = entry.rawProgress(gameTime, context.partialTick());

        if (block instanceof CarminiteReactorButton) {
            renderCarminiteReactor(context, rawProgress);
        } else if (block instanceof TwilightJarButton) {
            renderJar(context, rawProgress);
        }
    }

    private static void renderCarminiteReactor(ArticulatedRenderContext context, float rawProgress) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        CarminiteReactorKinematicPose pose = computeCarminiteReactorPose(
                context.entry(),
                context.interpolatedValue(),
                context.easedProgress(),
                rawProgress
        );

        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING)
                : Direction.NORTH;
        float yRot = facing.toYRot();

        poseStack.pushPose();
        poseStack.translate(0.5d, 0.5d, 0.5d);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.translate(0.0d, 0.0d, pose.axialOffset());
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.twistDegrees()));
        poseStack.scale(pose.scaleLateral(), pose.scaleLateral(), pose.scaleDepth());
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5d, -0.5d, -0.5d);

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }

    private static void renderJar(ArticulatedRenderContext context, float rawProgress) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        JarKinematicPose pose = computeJarPose(
                context.entry(),
                context.interpolatedValue(),
                context.easedProgress(),
                rawProgress
        );

        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING)
                : Direction.NORTH;
        float yRot = facing.toYRot();

        poseStack.pushPose();
        // Anchor strictly at bottom center (0.5, 0.0, 0.5) so the jar compresses and wiggles without sinking
        poseStack.translate(0.5d, pose.verticalOffset(), 0.5d);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.wiggleXDegrees()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.wiggleZDegrees()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5d, 0.0d, -0.5d);

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }
}
//?}
