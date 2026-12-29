package net.larsmans.infinitybuttons.compat.aether;

import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class AetherBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(AetherCompat.AETHER_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final ButtonFeedbackProfile AETHER_DUNGEON_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            () -> CompatSoundHelper.resolve(
                    AetherSoundHelper.SOUND_DUNGEON_TRAP_TRIGGER,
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

    public static final RegistryEntry<Block> BLUE_AERCLOUD_BUTTON =
            registerCelestialButton(AetherCelestialButton.Variant.BLUE_AERCLOUD);
    public static final RegistryEntry<Block> AETHER_ALTAR_BUTTON =
            registerCelestialButton(AetherCelestialButton.Variant.AETHER_ALTAR);
    public static final RegistryEntry<Block> CHEST_MIMIC_BUTTON =
            registerCelestialButton(AetherCelestialButton.Variant.CHEST_MIMIC);

    public static final RegistryEntry<Block> CARVED_STONE_SECRET_BUTTON =
            registerDungeonSecretButton("carved_stone_secret_button", "carved_stone", MapColor.STONE);
    public static final RegistryEntry<Block> ANGELIC_STONE_SECRET_BUTTON =
            registerDungeonSecretButton("angelic_stone_secret_button", "angelic_stone", MapColor.QUARTZ);
    public static final RegistryEntry<Block> HELLFIRE_STONE_SECRET_BUTTON =
            registerDungeonSecretButton("hellfire_stone_secret_button", "hellfire_stone", MapColor.NETHER);

    public static final RegistryEntry<Block> AMBROSIUM_TORCH_BUTTON = FACTORY.registerBlock(
            "ambrosium_torch_button",
            () -> IBRegistrationHelpers.torchProperties(15),
            props -> new TorchButton(props, ParticleTypes.FLAME, false, FACTORY.lazyModBlock("ambrosium_torch"))
    );
    public static final RegistryEntry<Block> AMBROSIUM_WALL_TORCH_BUTTON = FACTORY.registerBlock(
            "ambrosium_wall_torch_button",
            () -> wallTorchSettings(15, AMBROSIUM_TORCH_BUTTON),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, false, FACTORY.lazyModBlock("ambrosium_wall_torch"))
    );

    private AetherBlocks() {
    }

    private static RegistryEntry<Block> registerCelestialButton(AetherCelestialButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> AetherCelestialButton.createProperties(variant),
                props -> new AetherCelestialButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerDungeonSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, SoundType.STONE, true, 1.5f, 6.0f),
                props -> CompatSecretButtonStyle.BIG_BRICK.create(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath),
                        AETHER_DUNGEON_SECRET_PROFILE
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static BlockBehaviour.Properties wallTorchSettings(int light, RegistryEntry<Block> standingTorch) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }
}
