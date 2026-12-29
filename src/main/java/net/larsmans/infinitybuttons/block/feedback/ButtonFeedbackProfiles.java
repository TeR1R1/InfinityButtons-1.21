package net.larsmans.infinitybuttons.block.feedback;

import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;

/**
 * Shared immutable {@link ButtonFeedbackProfile} presets for specialized feature buttons,
 * trophy buttons, and mod-compatibility material families.
 * Uses only vanilla {@link SoundEvents}/{@link ParticleTypes} and registered InfinityButtons
 * sounds/particles so optional compat mods never introduce missing resources.
 */
public final class ButtonFeedbackProfiles {

    private ButtonFeedbackProfiles() {
    }

    // --- Core feature buttons ---

    public static final ButtonFeedbackProfile DOORBELL = new ButtonFeedbackProfile(
            () -> InfinityButtonsSounds.DOORBELL.get(),
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.NOTE_BLOCK_CHIME.value(),
            0.16f,
            0.22f,
            0.05f,
            () -> ParticleTypes.NOTE,
            4,
            0.04,
            () -> ParticleTypes.SMOKE,
            2,
            0.015,
            false
    );

    public static final ButtonFeedbackProfile LAMP = new ButtonFeedbackProfile(
            () -> SoundEvents.COPPER_BULB_TURN_ON,
            () -> SoundEvents.COPPER_BULB_TURN_OFF,
            () -> SoundEvents.GLASS_HIT,
            0.16f,
            0.25f,
            0.06f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            5,
            0.035,
            () -> ParticleTypes.GLOW,
            3,
            0.02
    );

    public static final ButtonFeedbackProfile CONSOLE = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.LEVER_CLICK,
            0.16f,
            0.24f,
            0.06f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            4,
            0.025,
            () -> DustParticleOptions.REDSTONE,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile LETTER = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.LEVER_CLICK,
            0.15f,
            0.28f,
            0.06f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            3,
            0.025,
            () -> ParticleTypes.SMOKE,
            2,
            0.012
    );

    public static final ButtonFeedbackProfile PRISMARINE_WATERLOGGED = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
            0.22f,
            0.18f,
            0.07f,
            () -> ParticleTypes.BUBBLE_POP,
            6,
            0.04,
            () -> ParticleTypes.BUBBLE,
            3,
            0.02
    );

    public static final ButtonFeedbackProfile PRISMARINE_DRY = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.STONE_HIT,
            0.15f,
            0.14f,
            0.05f,
            () -> ParticleTypes.SMOKE,
            3,
            0.02,
            () -> ParticleTypes.SMOKE,
            2,
            0.01
    );

    public static final ButtonFeedbackProfile EMERALD = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> SoundEvents.AMETHYST_BLOCK_CHIME,
            0.20f,
            0.30f,
            0.05f,
            () -> ParticleTypes.HAPPY_VILLAGER,
            5,
            0.025,
            () -> ParticleTypes.HAPPY_VILLAGER,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile FALLING_GRAVEL = new ButtonFeedbackProfile(
            () -> SoundEvents.GRAVEL_BREAK,
            () -> SoundEvents.GRAVEL_BREAK,
            () -> SoundEvents.GRAVEL_STEP,
            0.18f,
            -0.08f,
            0.07f,
            () -> new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.GRAVEL.defaultBlockState()),
            6,
            0.025,
            () -> new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.GRAVEL.defaultBlockState()),
            4,
            0.02
    );

    public static final ButtonFeedbackProfile FALLING_SAND = new ButtonFeedbackProfile(
            () -> SoundEvents.SAND_BREAK,
            () -> SoundEvents.SAND_BREAK,
            () -> SoundEvents.SAND_STEP,
            0.18f,
            -0.06f,
            0.07f,
            () -> new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
            6,
            0.025,
            () -> new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
            4,
            0.02
    );

    public static final ButtonFeedbackProfile STICKY_COPPER = new ButtonFeedbackProfile(
            () -> SoundEvents.COPPER_BREAK,
            () -> SoundEvents.COPPER_BREAK,
            () -> SoundEvents.HONEY_BLOCK_SLIDE,
            0.20f,
            -0.12f,
            0.06f,
            () -> ParticleTypes.DRIPPING_HONEY,
            5,
            0.025,
            () -> ParticleTypes.LANDING_HONEY,
            3,
            0.015
    );

    // --- Mob-themed trophy buttons ---

    public static final ButtonFeedbackProfile TROPHY_BEAR = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.POLAR_BEAR_AMBIENT,
            0.16f,
            0.05f,
            0.06f,
            () -> ParticleTypes.CRIT,
            4,
            0.03,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile TROPHY_BLAZE = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.BLAZE_AMBIENT,
            0.16f,
            0.10f,
            0.07f,
            () -> ParticleTypes.FLAME,
            5,
            0.03,
            () -> ParticleTypes.SMALL_FLAME,
            3,
            0.02
    );

    public static final ButtonFeedbackProfile TROPHY_FOX = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.FOX_AMBIENT,
            0.18f,
            0.15f,
            0.06f,
            () -> ParticleTypes.CRIT,
            4,
            0.03,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile TROPHY_GOAT = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.GOAT_AMBIENT,
            0.16f,
            0.12f,
            0.07f,
            () -> ParticleTypes.CLOUD,
            4,
            0.025,
            () -> ParticleTypes.CRIT,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile TROPHY_WITHER_SKELETON = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.WITHER_SKELETON_AMBIENT,
            0.16f,
            -0.08f,
            0.06f,
            () -> ParticleTypes.LARGE_SMOKE,
            4,
            0.025,
            () -> ParticleTypes.ASH,
            3,
            0.02
    );

    public static final ButtonFeedbackProfile TROPHY_WOLF = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.WOLF_SHAKE,
            0.18f,
            0.10f,
            0.06f,
            () -> ParticleTypes.CRIT,
            4,
            0.03,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    );

    public static final ButtonFeedbackProfile TROPHY_HOGLIN = new ButtonFeedbackProfile(
            () -> SoundEvents.WOODEN_BUTTON_CLICK_ON,
            () -> SoundEvents.WOODEN_BUTTON_CLICK_OFF,
            () -> SoundEvents.HOGLIN_AMBIENT,
            0.18f,
            -0.05f,
            0.06f,
            () -> ParticleTypes.CRIMSON_SPORE,
            5,
            0.03,
            () -> ParticleTypes.SMOKE,
            3,
            0.02
    );

    // --- Compat & secret button profiles ---

    public static final ButtonFeedbackProfile COMPAT_METAL = new ButtonFeedbackProfile(
            () -> SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            () -> SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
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
    );

    public static final ButtonFeedbackProfile SECRET_WOOD = new ButtonFeedbackProfile(
            () -> InfinityButtonsSounds.WOOD_SCRAPE.get(),
            () -> InfinityButtonsSounds.WOOD_SCRAPE.get(),
            () -> SoundEvents.WOOD_STEP,
            0.15f,
            0.05f,
            0.06f,
            () -> ParticleTypes.CRIT,
            3,
            0.025,
            () -> ParticleTypes.SMOKE,
            2,
            0.012
    );

    public static final ButtonFeedbackProfile SECRET_METAL = new ButtonFeedbackProfile(
            () -> SoundEvents.IRON_TRAPDOOR_OPEN,
            () -> SoundEvents.IRON_TRAPDOOR_CLOSE,
            () -> SoundEvents.CHAIN_HIT,
            0.16f,
            0.20f,
            0.06f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            4,
            0.025,
            () -> ParticleTypes.SMOKE,
            2,
            0.012
    );

    public static final ButtonFeedbackProfile SECRET_STONE = new ButtonFeedbackProfile(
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
    );

    public static final ButtonFeedbackProfile SECRET_CRYSTAL = new ButtonFeedbackProfile(
            () -> InfinityButtonsSounds.STONE_SCRAPE.get(),
            () -> InfinityButtonsSounds.STONE_SCRAPE.get(),
            () -> SoundEvents.AMETHYST_BLOCK_CHIME,
            0.18f,
            0.30f,
            0.07f,
            () -> ParticleTypes.ELECTRIC_SPARK,
            4,
            0.02,
            () -> ParticleTypes.SMOKE,
            2,
            0.012
    );

    public static final ButtonFeedbackProfile SECRET_HAY = new ButtonFeedbackProfile(
            () -> SoundEvents.GRASS_STEP,
            () -> SoundEvents.GRASS_STEP,
            () -> SoundEvents.GRASS_HIT,
            0.16f,
            0.08f,
            0.07f,
            () -> new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState()),
            5,
            0.025,
            () -> ParticleTypes.COMPOSTER,
            3,
            0.015
    );

    public static final ButtonFeedbackProfile SECRET_WOOL = new ButtonFeedbackProfile(
            () -> SoundEvents.WOOL_STEP,
            () -> SoundEvents.WOOL_STEP,
            () -> SoundEvents.WOOL_HIT,
            0.16f,
            0.05f,
            0.06f,
            () -> ParticleTypes.WHITE_ASH,
            4,
            0.02,
            () -> ParticleTypes.CLOUD,
            2,
            0.01
    );

    public static final ButtonFeedbackProfile SECRET_BOOKSHELF = new ButtonFeedbackProfile(
            () -> SoundEvents.BAMBOO_PLACE,
            () -> SoundEvents.BAMBOO_PLACE,
            () -> SoundEvents.BOOK_PAGE_TURN,
            0.18f,
            0.10f,
            0.06f,
            () -> ParticleTypes.ENCHANT,
            4,
            0.025,
            () -> ParticleTypes.CRIT,
            2,
            0.015
    );
}
