package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Six physically differentiated button animation categories covering all core InfinityButtons
 * blocks and retained mod-compatibility mechanisms.
 */
public enum ButtonAnimationCategory {

    /**
     * Wooden / bamboo buttons: brisk press with a restrained underdamped spring rebound overshoot.
     */
    WOODEN(
            4,
            7,
            EasingCurves.EasingType.EASE_OUT_CUBIC,
            EasingCurves.EasingType.WOOD_SPRING_REBOUND,
            0.48f,
            0.40f,
            0.040f,
            true
    ),

    /**
     * Stone, mineral, prismarine, emerald, and diamond buttons: heavy inertial press and
     * critically-damped monotonic settle with zero rebound overshoot.
     */
    STONE_MINERAL(
            6,
            10,
            EasingCurves.EasingType.HEAVY_STONE_PRESS,
            EasingCurves.EasingType.HEAVY_STONE_SETTLE,
            0.36f,
            0.30f,
            0.015f,
            false
    ),

    /**
     * Copper, iron, gold, console, letter, doorbell, and lamp buttons/levers: crisp two-stage
     * mechanical detent with a tactile contact pause and snappy bounce-free mechanical return.
     */
    METAL_PRECISION(
            5,
            6,
            EasingCurves.EasingType.TWO_STAGE_DETENT,
            EasingCurves.EasingType.METAL_DETENT_RELEASE,
            0.42f,
            0.34f,
            0.022f,
            false
    ),

    /**
     * Emergency and safe emergency buttons: heavy slam-down press with steady damped recovery
     * (paired with hinged damped cover rotation on {@link SafeEmergencyButton}).
     */
    EMERGENCY_SAFETY(
            5,
            11,
            EasingCurves.EasingType.EMERGENCY_SLAM,
            EasingCurves.EasingType.HEAVY_STONE_SETTLE,
            0.28f,
            0.24f,
            0.030f,
            false
    ),

    /**
     * Secret camouflaged blocks and granular falling buttons (sand/gravel/concrete powder):
     * restrained high-damped smooth slide with zero bounce or clipping.
     */
    SECRET_SLIDE(
            7,
            10,
            EasingCurves.EasingType.SECRET_SMOOTH_SLIDE,
            EasingCurves.EasingType.SECRET_SMOOTH_SLIDE,
            0.22f,
            0.20f,
            0.010f,
            false
    ),

    /**
     * Articulated core mechanisms (torches, lanterns, trophies, decorative props) and
     * retained compat BER/articulated mechanisms with dedicated physical kinematics.
     */
    ARTICULATED_MECHANISM(
            6,
            12,
            EasingCurves.EasingType.EASE_OUT_BACK,
            EasingCurves.EasingType.SPRING,
            0.38f,
            0.32f,
            0.028f,
            true
    );

    private final ButtonAnimationProfile profile;

    @SuppressWarnings("checkstyle:ParameterNumber")
    ButtonAnimationCategory(
            int pressDurationTicks,
            int releaseDurationTicks,
            EasingCurves.EasingType pressEasing,
            EasingCurves.EasingType releaseEasing,
            float pressStartStretch,
            float releaseStartCompression,
            float lateralSquash,
            boolean allowReleaseOvershoot
    ) {
        this.profile = new ButtonAnimationProfile(
                this,
                pressDurationTicks,
                releaseDurationTicks,
                pressEasing,
                releaseEasing,
                pressStartStretch,
                releaseStartCompression,
                lateralSquash,
                allowReleaseOvershoot
        );
    }

    public ButtonAnimationProfile profile() {
        return this.profile;
    }

    public static ButtonAnimationCategory classify(@Nullable BlockState state) {
        return state == null ? STONE_MINERAL : classify(state.getBlock());
    }

    public static ButtonAnimationCategory classify(@Nullable Block block) {
        return block == null ? STONE_MINERAL : classifyType(block.getClass());
    }

    public static ButtonAnimationCategory classifyType(@Nullable Class<?> blockClass) {
        if (blockClass == null) {
            return STONE_MINERAL;
        }
        // 1. Articulated & BER-driven mechanisms take precedence because some extend secret/horizontal/small bases.
        if (EntityBlock.class.isAssignableFrom(blockClass)
                || TorchButton.class.isAssignableFrom(blockClass)
                || RedstoneTorchButton.class.isAssignableFrom(blockClass)
                || LanternButton.class.isAssignableFrom(blockClass)
                || TrophyButton.class.isAssignableFrom(blockClass)
                || DecorativePropButton.class.isAssignableFrom(blockClass)) {
            return ARTICULATED_MECHANISM;
        }
        //? if neoforge {
        if (CarminiteReactorButton.class.isAssignableFrom(blockClass)
                || TwilightJarButton.class.isAssignableFrom(blockClass)) {
            return ARTICULATED_MECHANISM;
        }
        //?}

        // 2. Emergency & safe emergency buttons
        if (SafeEmergencyButton.class.isAssignableFrom(blockClass)
                || EmergencyButton.class.isAssignableFrom(blockClass)) {
            return EMERGENCY_SAFETY;
        }

        // 3. Secret camouflaged buttons & granular falling buttons
        if (AbstractSecretButton.class.isAssignableFrom(blockClass)
                || FallingButton.class.isAssignableFrom(blockClass)) {
            return SECRET_SLIDE;
        }

        // 4. Wooden buttons (core + compat wood families)
        if (WoodenButton.class.isAssignableFrom(blockClass)) {
            return WOODEN;
        }

        // 5. Metal & precision mechanical buttons
        if (CopperButton.class.isAssignableFrom(blockClass)
                || WaxedCopperButton.class.isAssignableFrom(blockClass)
                || StickyCopperButton.class.isAssignableFrom(blockClass)
                || ArrowButton.class.isAssignableFrom(blockClass)
                || ConsoleButton.class.isAssignableFrom(blockClass)
                || LetterButton.class.isAssignableFrom(blockClass)
                || DoorbellButton.class.isAssignableFrom(blockClass)
                || LampButton.class.isAssignableFrom(blockClass)) {
            return METAL_PRECISION;
        }

        // 6. Stone & mineral buttons (core + compat stone families)
        if (StoneButton.class.isAssignableFrom(blockClass)
                || PrismarineButton.class.isAssignableFrom(blockClass)
                || EmeraldButton.class.isAssignableFrom(blockClass)
                || DiamondButton.class.isAssignableFrom(blockClass)) {
            return STONE_MINERAL;
        }

        return STONE_MINERAL;
    }
}
