package net.larsmans.infinitybuttons.block.feedback;

import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;

/**
 * Eight unified material categories for button interaction sound layering, pitch randomization,
 * and particle feedback.
 */
public enum MaterialFeedbackType {
    WOOD(new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.WOOD_HIT,
            0.16f,
            0.15f,
            0.06f,
            () -> ParticleTypes.CRIT,
            3,
            0.03,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    )),
    STONE(new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.STONE_HIT,
            0.15f,
            0.10f,
            0.05f,
            () -> ParticleTypes.SMOKE,
            3,
            0.02,
            () -> ParticleTypes.SMOKE,
            2,
            0.01
    )),
    METAL(new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.CHAIN_HIT,
            0.18f,
            0.25f,
            0.07f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            4,
            0.03,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    )),
    REDSTONE(new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.LEVER_CLICK,
            0.15f,
            0.20f,
            0.06f,
            () -> DustParticleOptions.REDSTONE,
            4,
            0.02,
            () -> DustParticleOptions.REDSTONE,
            2,
            0.01
    )),
    CRYSTAL(new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.AMETHYST_BLOCK_CHIME,
            0.20f,
            0.35f,
            0.08f,
            () -> InfinityButtonsParticleTypes.DIAMOND_SPARKLE.get(),
            4,
            0.02,
            () -> InfinityButtonsParticleTypes.DIAMOND_SPARKLE.get(),
            2,
            0.01
    )),
    FLAME(new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.FLINTANDSTEEL_USE,
            0.14f,
            0.20f,
            0.07f,
            () -> ParticleTypes.SMALL_FLAME,
            3,
            0.02,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    )),
    SECRET(new ButtonFeedbackProfile(
            () -> InfinityButtonsSounds.STONE_SCRAPE.get(),
            () -> InfinityButtonsSounds.STONE_SCRAPE.get(),
            () -> SoundEvents.STONE_STEP,
            0.14f,
            -0.05f,
            0.06f,
            () -> ParticleTypes.SMOKE,
            4,
            0.02,
            () -> ParticleTypes.SMOKE,
            2,
            0.01
    )),
    WATER(new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
            0.20f,
            0.18f,
            0.07f,
            () -> ParticleTypes.SPLASH,
            5,
            0.03,
            () -> ParticleTypes.BUBBLE_POP,
            2,
            0.015
    ));

    private final ButtonFeedbackProfile profile;

    MaterialFeedbackType(ButtonFeedbackProfile profile) {
        this.profile = profile;
    }

    public ButtonFeedbackProfile profile() {
        return this.profile;
    }
}
