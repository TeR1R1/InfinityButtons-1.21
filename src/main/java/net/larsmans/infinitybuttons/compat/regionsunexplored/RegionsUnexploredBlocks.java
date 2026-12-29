package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialSet;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class RegionsUnexploredBlocks {

    public static final CompatBlockFactory FACTORY =
            CompatBlockFactory.create(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final ButtonFeedbackProfile BAOBAB_WOOD_PROFILE = new ButtonFeedbackProfile(
            () -> RegionsUnexploredSoundHelper.resolveBaobabClickSound(true),
            () -> RegionsUnexploredSoundHelper.resolveBaobabClickSound(false),
            () -> SoundEvents.WOOD_HIT,
            0.22f,
            0.05f,
            0.05f,
            () -> ParticleTypes.CRIT,
            2,
            0.02,
            () -> ParticleTypes.SMOKE,
            1,
            0.01
    );

    public static final ButtonFeedbackProfile BAOBAB_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> RegionsUnexploredSoundHelper.resolveBaobabClickSound(true),
            () -> RegionsUnexploredSoundHelper.resolveBaobabClickSound(false),
            () -> InfinityButtonsSounds.WOOD_SCRAPE.get(),
            0.26f,
            0.04f,
            0.05f,
            () -> ParticleTypes.SMOKE,
            2,
            0.015,
            () -> ParticleTypes.SMOKE,
            1,
            0.01
    );

    public static final ButtonFeedbackProfile REDWOOD_WOOD_PROFILE = new ButtonFeedbackProfile(
            () -> RegionsUnexploredSoundHelper.resolveRedwoodClickSound(true),
            () -> RegionsUnexploredSoundHelper.resolveRedwoodClickSound(false),
            () -> SoundEvents.WOOD_HIT,
            0.22f,
            0.05f,
            0.05f,
            () -> ParticleTypes.CRIT,
            2,
            0.02,
            () -> ParticleTypes.SMOKE,
            1,
            0.01
    );

    public static final ButtonFeedbackProfile REDWOOD_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> RegionsUnexploredSoundHelper.resolveRedwoodClickSound(true),
            () -> RegionsUnexploredSoundHelper.resolveRedwoodClickSound(false),
            () -> InfinityButtonsSounds.WOOD_SCRAPE.get(),
            0.26f,
            0.04f,
            0.05f,
            () -> ParticleTypes.SMOKE,
            2,
            0.015,
            () -> ParticleTypes.SMOKE,
            1,
            0.01
    );

    // 6 animated BER biome buttons
    public static final RegistryEntry<Block> ASH_VENT_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.ASH_VENT);
    public static final RegistryEntry<Block> BRIMWOOD_MAGMA_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.BRIMWOOD_MAGMA);
    public static final RegistryEntry<Block> GLOWING_BLUE_BIOSHROOM_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.GLOWING_BLUE_BIOSHROOM);
    public static final RegistryEntry<Block> GLOWING_GREEN_BIOSHROOM_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.GLOWING_GREEN_BIOSHROOM);
    public static final RegistryEntry<Block> GLOWING_PINK_BIOSHROOM_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.GLOWING_PINK_BIOSHROOM);
    public static final RegistryEntry<Block> GLOWING_YELLOW_BIOSHROOM_BUTTON =
            registerBiomeButton(RegionsUnexploredBiomeButton.Variant.GLOWING_YELLOW_BIOSHROOM);

    // Alpha plank secret button
    public static final CompatMaterialSet ALPHA = FACTORY.registerWoodFamily(
            "alpha",
            MapColor.WOOD,
            SoundType.WOOD,
            "alpha_planks",
            false,
            false,
            true
    );
    public static final RegistryEntry<Block> ALPHA_PLANK_SECRET_BUTTON = ALPHA.secretButton().orElseThrow();

    // Native-sound featured wood families (ru_redwood_* avoids colliding with Biomes O' Plenty redwood_*)
    public static final CompatMaterialSet BAOBAB = FACTORY.registerWoodFamily(
            "baobab",
            MapColor.TERRACOTTA_RED,
            SoundType.WOOD,
            "baobab_planks",
            false,
            true,
            true,
            BAOBAB_WOOD_PROFILE,
            BAOBAB_SECRET_PROFILE
    );
    public static final RegistryEntry<Block> BAOBAB_LARGE_BUTTON = BAOBAB.largeButton().orElseThrow();
    public static final RegistryEntry<Block> BAOBAB_PLANK_SECRET_BUTTON = BAOBAB.secretButton().orElseThrow();

    public static final CompatMaterialSet RU_REDWOOD = FACTORY.registerWoodFamily(
            "ru_redwood",
            MapColor.TERRACOTTA_ORANGE,
            SoundType.WOOD,
            "redwood_planks",
            false,
            true,
            true,
            REDWOOD_WOOD_PROFILE,
            REDWOOD_SECRET_PROFILE
    );
    public static final RegistryEntry<Block> RU_REDWOOD_LARGE_BUTTON = RU_REDWOOD.largeButton().orElseThrow();
    public static final RegistryEntry<Block> RU_REDWOOD_PLANK_SECRET_BUTTON = RU_REDWOOD.secretButton().orElseThrow();

    private RegionsUnexploredBlocks() {
    }

    private static RegistryEntry<Block> registerBiomeButton(RegionsUnexploredBiomeButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> RegionsUnexploredBiomeButton.createProperties(variant),
                props -> new RegionsUnexploredBiomeButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
