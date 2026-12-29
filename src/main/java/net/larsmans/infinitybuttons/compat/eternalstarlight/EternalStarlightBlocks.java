package net.larsmans.infinitybuttons.compat.eternalstarlight;

import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import java.util.function.ToIntFunction;

public final class EternalStarlightBlocks {

    public static final CompatBlockFactory FACTORY =
            CompatBlockFactory.create(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final ButtonFeedbackProfile STARLIGHT_SECRET_PROFILE = new ButtonFeedbackProfile(
            () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF,
            EternalStarlightSoundHelper::resolveEtherTransformSound,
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

    public static final RegistryEntry<Block> BLUE_STARLIGHT_CRYSTAL_BUTTON =
            registerAnimatedButton(EternalStarlightButton.Variant.BLUE_STARLIGHT_CRYSTAL);
    public static final RegistryEntry<Block> RED_STARLIGHT_CRYSTAL_BUTTON =
            registerAnimatedButton(EternalStarlightButton.Variant.RED_STARLIGHT_CRYSTAL);
    public static final RegistryEntry<Block> ECLIPSE_CORE_BUTTON =
            registerAnimatedButton(EternalStarlightButton.Variant.ECLIPSE_CORE);
    public static final RegistryEntry<Block> BLAZING_STARCORE_BUTTON =
            registerAnimatedButton(EternalStarlightButton.Variant.BLAZING_STARCORE);

    public static final RegistryEntry<Block> DOOMED_TORCH_BUTTON = FACTORY.registerBlock(
            "doomed_torch_button",
            () -> IBRegistrationHelpers.torchProperties(14),
            props -> new TorchButton(props, ParticleTypes.FLAME, false, FACTORY.lazyModBlock("doomed_torch"))
    );
    public static final RegistryEntry<Block> DOOMED_WALL_TORCH_BUTTON = FACTORY.registerBlock(
            "doomed_wall_torch_button",
            () -> wallTorchSettings(14, DOOMED_TORCH_BUTTON),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, false, FACTORY.lazyModBlock("doomed_wall_torch"))
    );
    public static final RegistryEntry<Block> DOOMED_REDSTONE_TORCH_BUTTON = FACTORY.registerBlock(
            "doomed_redstone_torch_button",
            () -> IBRegistrationHelpers.torchProperties(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0),
            props -> new RedstoneTorchButton(props, false, FACTORY.lazyModBlock("doomed_redstone_torch"))
    );
    public static final RegistryEntry<Block> DOOMED_REDSTONE_WALL_TORCH_BUTTON = FACTORY.registerBlock(
            "doomed_redstone_wall_torch_button",
            () -> wallTorchSettings(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0, DOOMED_REDSTONE_TORCH_BUTTON),
            props -> new RedstoneWallTorchButton(props, false, FACTORY.lazyModBlock("doomed_redstone_wall_torch"))
    );

    public static final RegistryEntry<Block> CHISELED_GRIMSTONE_SECRET_BUTTON = registerSecretButton(
            "chiseled_grimstone_secret_button",
            "chiseled_grimstone",
            MapColor.DEEPSLATE,
            SoundType.DEEPSLATE,
            3.0f,
            6.0f
    );
    public static final RegistryEntry<Block> CHISELED_VOIDSTONE_SECRET_BUTTON = registerSecretButton(
            "chiseled_voidstone_secret_button",
            "chiseled_voidstone",
            MapColor.COLOR_BLACK,
            SoundType.DEEPSLATE,
            3.0f,
            6.0f
    );
    public static final RegistryEntry<Block> CHISELED_GOLEM_STEEL_SECRET_BUTTON = registerSecretButton(
            "chiseled_golem_steel_secret_button",
            "chiseled_golem_steel_block",
            MapColor.METAL,
            SoundType.METAL,
            3.5f,
            6.0f
    );

    private EternalStarlightBlocks() {
    }

    private static RegistryEntry<Block> registerAnimatedButton(EternalStarlightButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> EternalStarlightButton.createProperties(variant),
                props -> new EternalStarlightButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, true, destroyTime, explosionResistance),
                props -> CompatSecretButtonStyle.BIG_BRICK.create(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath),
                        STARLIGHT_SECRET_PROFILE
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static BlockBehaviour.Properties wallTorchSettings(int light, RegistryEntry<Block> standingTorch) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }

    private static BlockBehaviour.Properties wallTorchSettings(
            ToIntFunction<BlockState> light,
            RegistryEntry<Block> standingTorch
    ) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }
}
