package net.larsmans.infinitybuttons.compat.ad_astra;

import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class AdAstraBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(AdAstraCompat.AD_ASTRA_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final ButtonFeedbackProfile AD_ASTRA_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> CompatSoundHelper.resolve(
                    AdAstraSoundHelper.SOUND_SLIDING_DOOR_OPEN,
                    SoundEvents.DEEPSLATE_BRICKS_STEP
            ),
            0.22f,
            0.20f,
            0.06f,
            () -> ParticleTypes.END_ROD,
            4,
            0.025,
            () -> ParticleTypes.SMOKE,
            2,
            0.015
    );

    public static final RegistryEntry<Block> DESH_AIRLOCK_CONSOLE_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.DESH_AIRLOCK_CONSOLE);
    public static final RegistryEntry<Block> OSTRUM_AIRLOCK_CONSOLE_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.OSTRUM_AIRLOCK_CONSOLE);
    public static final RegistryEntry<Block> CALORITE_AIRLOCK_CONSOLE_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.CALORITE_AIRLOCK_CONSOLE);
    public static final RegistryEntry<Block> IRON_AIRLOCK_CONSOLE_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.IRON_AIRLOCK_CONSOLE);

    public static final RegistryEntry<Block> GLOWING_DESH_PILLAR_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.GLOWING_DESH_PILLAR);
    public static final RegistryEntry<Block> GLOWING_OSTRUM_PILLAR_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.GLOWING_OSTRUM_PILLAR);
    public static final RegistryEntry<Block> GLOWING_CALORITE_PILLAR_BUTTON =
            registerAnimatedButton(AdAstraButton.Variant.GLOWING_CALORITE_PILLAR);

    public static final RegistryEntry<Block> CHISELED_MOON_STONE_BRICK_SECRET_BUTTON =
            registerPlanetChiseledSecretButton(
                    "chiseled_moon_stone_brick_secret_button",
                    "chiseled_moon_stone_bricks",
                    MapColor.COLOR_LIGHT_GRAY
            );
    public static final RegistryEntry<Block> CHISELED_MARS_STONE_BRICK_SECRET_BUTTON =
            registerPlanetChiseledSecretButton(
                    "chiseled_mars_stone_brick_secret_button",
                    "chiseled_mars_stone_bricks",
                    MapColor.TERRACOTTA_ORANGE
            );
    public static final RegistryEntry<Block> CHISELED_VENUS_STONE_BRICK_SECRET_BUTTON =
            registerPlanetChiseledSecretButton(
                    "chiseled_venus_stone_brick_secret_button",
                    "chiseled_venus_stone_bricks",
                    MapColor.SAND
            );
    public static final RegistryEntry<Block> CHISELED_GLACIO_STONE_BRICK_SECRET_BUTTON =
            registerPlanetChiseledSecretButton(
                    "chiseled_glacio_stone_brick_secret_button",
                    "chiseled_glacio_stone_bricks",
                    MapColor.ICE
            );

    private AdAstraBlocks() {
    }

    private static RegistryEntry<Block> registerAnimatedButton(AdAstraButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> AdAstraButton.createProperties(variant),
                props -> new AdAstraButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerPlanetChiseledSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, SoundType.STONE, true, 1.5f, 6.0f),
                props -> new ChiseledStoneBrickSecretButton(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath),
                        AD_ASTRA_SECRET_PROFILE
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
