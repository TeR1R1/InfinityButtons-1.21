package net.larsmans.infinitybuttons.compat.twilightforest.client;

//? if neoforge {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.client.animation.ArticulatedButtonRenderer;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightBossTrophyButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handcrafted zero-{@code BlockEntity} {@link ArticulatedButtonRenderer} for Twilight Forest's
 * 12 interactive mechanisms:
 * <ul>
 *     <li>{@link TwilightBossTrophyButton}: upward boss-roar head tilt, wall plaque recoil,
 *     damped spring micro-tremor, and squash-and-stretch overshoot;</li>
 *     <li>{@link CarminiteReactorButton}: arcane energy pulse scaling, axial core kick,
 *     and high-frequency micro-tremor;</li>
 *     <li>{@link TwilightJarButton}: bottom-anchored cork/jar compression, elastic glass wiggle,
 *     and gentle release hop.</li>
 * </ul>
 * Strictly isolated under {@code compat/twilightforest/client/} and guarded with {@code //? if neoforge}
 * so dedicated servers and Fabric builds never load or reference client classes.
 */
public final class TwilightMechanismArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float BOSS_MAX_WALL_RECOIL = 1.35f / 16.0f;
    public static final float BOSS_MAX_TILT_UP_DEGREES = 14.5f;
    public static final float BOSS_MAX_TREMOR_YAW_DEGREES = 7.0f;
    public static final float BOSS_MAX_TREMOR_ROLL_DEGREES = 4.2f;
    public static final float BOSS_MAX_DEPTH_SQUASH = 0.085f;
    public static final float BOSS_MAX_LATERAL_BULGE = 0.045f;

    public static final float REACTOR_MAX_PULSE_SCALE = 0.065f;
    public static final float REACTOR_MAX_AXIAL_KICK = 0.45f / 16.0f;
    public static final float REACTOR_MAX_TWIST_DEGREES = 3.2f;

    public static final float JAR_MAX_CORK_SQUASH_Y = 0.12f;
    public static final float JAR_MAX_RADIAL_BULGE = 0.06f;
    public static final float JAR_MAX_WIGGLE_DEGREES = 7.5f;
    public static final float JAR_MAX_RELEASE_HOP = 0.50f / 16.0f;

    public record BossTrophyKinematicPose(
            float recoilOffset,
            float tiltUpDegrees,
            float tremorYawDegrees,
            float tremorRollDegrees,
            float scaleWidth,
            float scaleHeight,
            float scaleDepth
    ) {
        public static final BossTrophyKinematicPose REST =
                new BossTrophyKinematicPose(0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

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
        return block instanceof TwilightBossTrophyButton
                || block instanceof CarminiteReactorButton
                || block instanceof TwilightJarButton;
    }

    /**
     * Computes nonlinear easing pose for {@link TwilightBossTrophyButton} using {@link EasingCurves}.
     * Pressing tilts the boss head upward with {@code easeOutBack} overshoot and damped spring roar tremor;
     * releasing settles smoothly back to neutral.
     */
    public static BossTrophyKinematicPose computeBossTrophyPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float envelope = 1.0f - clampedRaw;
        boolean pressing = entry.targetValue() >= entry.startValue();
        float backCurve = EasingCurves.easeOutBack(clampedRaw, 1.85f);
        float springCurve = EasingCurves.spring(clampedRaw, 5.5f, (float) (3.25d * Math.PI));
        float signedValue = pressing ? backCurve : (1.0f - EasingCurves.easeOutCubic(clampedRaw));
        float blendedValue = 0.5f * interpolatedValue + 0.5f * signedValue;
        float tremorImpulse = (springCurve - clampedRaw) * (0.45f + 0.55f * envelope)
                + (easedProgress - clampedRaw) * 0.35f * envelope;

        float recoilOffset = BOSS_MAX_WALL_RECOIL * blendedValue;
        float tiltUpDegrees = BOSS_MAX_TILT_UP_DEGREES * blendedValue + tremorImpulse * 6.0f;
        float tremorYawDegrees = tremorImpulse * BOSS_MAX_TREMOR_YAW_DEGREES;
        float tremorRollDegrees = -tremorImpulse * BOSS_MAX_TREMOR_ROLL_DEGREES;

        float impactBell = (float) Math.sin(Math.PI * clampedRaw) * envelope;
        float compression = Math.max(-0.4f, Math.min(1.45f, blendedValue)) * 0.5f + impactBell * 0.5f;
        float scaleDepth = 1.0f - BOSS_MAX_DEPTH_SQUASH * compression;
        float scaleLateral = 1.0f + BOSS_MAX_LATERAL_BULGE * compression;

        return new BossTrophyKinematicPose(
                recoilOffset,
                tiltUpDegrees,
                tremorYawDegrees,
                tremorRollDegrees,
                scaleLateral,
                scaleLateral,
                scaleDepth
        );
    }

    /**
     * Computes nonlinear energy-pulse scaling and core micro-tremor pose for {@link CarminiteReactorButton}.
     */
    public static CarminiteReactorKinematicPose computeCarminiteReactorPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float envelope = 1.0f - clampedRaw;
        boolean pressing = entry.targetValue() >= entry.startValue();
        float pulseWave = (float) Math.sin(Math.PI * clampedRaw);
        float springOsc = (EasingCurves.spring(clampedRaw, 5.0f, (float) (4.0d * Math.PI)) - clampedRaw) * envelope;

        float activeScale = pressing
                ? EasingCurves.easeOutBack(clampedRaw, 1.95f) * 0.35f + pulseWave * 0.65f
                : (1.0f - EasingCurves.easeOutCubic(clampedRaw)) * 0.45f;
        float scaleLateral = 1.0f + REACTOR_MAX_PULSE_SCALE * activeScale + springOsc * 0.03f;
        float scaleDepth = 1.0f + REACTOR_MAX_PULSE_SCALE * (0.6f * activeScale + 0.4f * pulseWave)
                - springOsc * 0.025f;
        float axialOffset = REACTOR_MAX_AXIAL_KICK * (0.5f * interpolatedValue + 0.5f * pulseWave * (pressing ? 1.0f : -0.4f));
        float twistDegrees = (springOsc * 1.4f + (easedProgress - clampedRaw) * 0.4f * envelope) * REACTOR_MAX_TWIST_DEGREES;

        return new CarminiteReactorKinematicPose(axialOffset, scaleLateral, scaleDepth, twistDegrees);
    }

    /**
     * Computes bottom-anchored cork depression squash and elastic jar wiggle pose for {@link TwilightJarButton}.
     */
    public static JarKinematicPose computeJarPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float envelope = 1.0f - clampedRaw;
        boolean releasing = entry.startValue() > entry.targetValue();
        float backPress = releasing
                ? (1.0f - EasingCurves.easeOutCubic(clampedRaw))
                : EasingCurves.easeOutBack(clampedRaw, 1.85f);
        float springWiggle = (EasingCurves.spring(clampedRaw, 5.2f, (float) (3.5d * Math.PI)) - clampedRaw)
                * (0.5f + 0.5f * envelope);
        float combinedOsc = springWiggle + (easedProgress - clampedRaw) * 0.35f * envelope;

        float squashFactor = 0.55f * interpolatedValue + 0.45f * backPress;
        float scaleY = 1.0f - JAR_MAX_CORK_SQUASH_Y * squashFactor + combinedOsc * 0.055f;
        float scaleXZ = 1.0f + JAR_MAX_RADIAL_BULGE * squashFactor - combinedOsc * 0.03f;

        float hopBell = releasing ? (float) Math.sin(Math.PI * clampedRaw) * envelope : 0.0f;
        float verticalOffset = Math.max(
                0.0f,
                hopBell * JAR_MAX_RELEASE_HOP + (releasing ? Math.max(0.0f, combinedOsc) * 0.28f / 16.0f : 0.0f)
        );

        float wiggleXDegrees = combinedOsc * JAR_MAX_WIGGLE_DEGREES;
        float wiggleZDegrees = -combinedOsc * JAR_MAX_WIGGLE_DEGREES * 0.72f;

        return new JarKinematicPose(verticalOffset, scaleY, scaleXZ, wiggleXDegrees, wiggleZDegrees);
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        BlockState state = context.state();
        Block block = state.getBlock();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        long gameTime = context.level().getGameTime();
        float rawProgress = entry.rawProgress(gameTime, context.partialTick());

        if (block instanceof TwilightBossTrophyButton) {
            renderBossTrophy(context, rawProgress);
        } else if (block instanceof CarminiteReactorButton) {
            renderCarminiteReactor(context, rawProgress);
        } else if (block instanceof TwilightJarButton) {
            renderJar(context, rawProgress);
        }
    }

    private static void renderBossTrophy(ArticulatedRenderContext context, float rawProgress) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        BossTrophyKinematicPose pose = computeBossTrophyPose(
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

        // Pivot at rear wall plaque (local Z = -0.45); negative X rotation tilts boss head upward
        poseStack.translate(0.0d, 0.0d, -0.45d - pose.recoilOffset());
        poseStack.mulPose(Axis.XP.rotationDegrees(-pose.tiltUpDegrees()));
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.tremorYawDegrees()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tremorRollDegrees()));
        poseStack.scale(pose.scaleWidth(), pose.scaleHeight(), pose.scaleDepth());
        poseStack.translate(0.0d, 0.0d, 0.45d);

        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5d, -0.5d, -0.5d);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
        poseStack.popPose();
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

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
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

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
        poseStack.popPose();
    }
}
//?}
