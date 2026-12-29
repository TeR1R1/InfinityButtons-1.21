package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class BumblezoneBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(BumblezoneCompat.BUMBLEZONE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final ButtonFeedbackProfile BUMBLEZONE_ANCIENT_WAX_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            BumblezoneSoundHelper::resolveHoneyCrystalChime,
            0.22f,
            0.20f,
            0.06f,
            () -> ParticleTypes.WAX_ON,
            4,
            0.025,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    );

    public static final RegistryEntry<Block> GLISTERING_HONEY_CRYSTAL_BUTTON =
            registerAnimatedButton(BumblezoneAnimatedButton.Variant.GLISTERING_HONEY_CRYSTAL);
    public static final RegistryEntry<Block> ROYAL_JELLY_BUTTON =
            registerAnimatedButton(BumblezoneAnimatedButton.Variant.ROYAL_JELLY);
    public static final RegistryEntry<Block> LUMINESCENT_WAX_BUTTON =
            registerAnimatedButton(BumblezoneAnimatedButton.Variant.LUMINESCENT_WAX);

    public static final RegistryEntry<Block> ANCIENT_WAX_BRICKS_SECRET_BUTTON =
            registerAncientWaxSecretButton(
                    "ancient_wax_bricks_secret_button",
                    "ancient_wax_bricks",
                    MapColor.TERRACOTTA_YELLOW
            );
    public static final RegistryEntry<Block> ANCIENT_WAX_COMPOUND_EYES_SECRET_BUTTON =
            registerAncientWaxSecretButton(
                    "ancient_wax_compound_eyes_secret_button",
                    "ancient_wax_compound_eyes",
                    MapColor.TERRACOTTA_ORANGE
            );
    public static final RegistryEntry<Block> ANCIENT_WAX_DIAMOND_SECRET_BUTTON =
            registerAncientWaxSecretButton(
                    "ancient_wax_diamond_secret_button",
                    "ancient_wax_diamond",
                    MapColor.GOLD
            );

    private BumblezoneBlocks() {
    }

    private static RegistryEntry<Block> registerAnimatedButton(BumblezoneAnimatedButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BumblezoneAnimatedButton.createProperties(variant),
                props -> new BumblezoneAnimatedButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerAncientWaxSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, SoundType.WOOD, false, 1.5f, 6.0f),
                props -> CompatSecretButtonStyle.BIG_BRICK.create(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath),
                        BUMBLEZONE_ANCIENT_WAX_SECRET_PROFILE
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
