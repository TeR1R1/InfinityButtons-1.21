package net.larsmans.infinitybuttons.compat.mynethersdelight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.Supplier;

public final class MyNethersDelightBlocks {

    public static final IBRegistry<Block> BLOCKS = IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID);

    public static final RegistryEntry<Block> POWDERY_TORCH_BUTTON = registerBlock(
            "powdery_torch_button",
            () -> IBRegistrationHelpers.torchProperties(14),
            props -> new TorchButton(props, ParticleTypes.FLAME, false, byModBlock("powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_WALL_TORCH_BUTTON = registerBlock(
            "powdery_wall_torch_button",
            () -> wallTorchSettings(14, POWDERY_TORCH_BUTTON),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, false, byModBlock("wall_powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_TORCH_LEVER = registerBlock(
            "powdery_torch_lever",
            () -> IBRegistrationHelpers.torchProperties(14),
            props -> new TorchButton(props, ParticleTypes.FLAME, true, byModBlock("powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_WALL_TORCH_LEVER = registerBlock(
            "powdery_wall_torch_lever",
            () -> wallTorchSettings(14, POWDERY_TORCH_LEVER),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, true, byModBlock("wall_powdery_torch"))
    );
    public static final RegistryEntry<Block> HOGLIN_TROPHY_BUTTON = registerBlock(
            "hoglin_trophy_button",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.5f).sound(SoundType.WOOD),
            HoglinTrophyButton::new
    );
    public static final RegistryEntry<Block> ZOGLIN_TROPHY_BUTTON = registerBlock(
            "zoglin_trophy_button",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.5f).sound(SoundType.NETHER_WOOD),
            props -> new NetherTrophyButton(props, NetherTrophyButton.Variant.ZOGLIN)
    );
    public static final RegistryEntry<Block> SKOGLIN_TROPHY_BUTTON = registerBlock(
            "skoglin_trophy_button",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.5f).sound(SoundType.BONE_BLOCK),
            props -> new NetherTrophyButton(props, NetherTrophyButton.Variant.SKOGLIN)
    );
    public static final RegistryEntry<Block> GOLDEN_TROPHY_BUTTON = registerBlock(
            "golden_trophy_button",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.6f).sound(SoundType.METAL),
            props -> new NetherTrophyButton(props, NetherTrophyButton.Variant.GOLDEN)
    );
    public static final RegistryEntry<Block> BLAZIER_BUTTON = registerBlock(
            "blazier_button",
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .strength(0.8f)
                    .sound(SoundType.BASALT)
                    .lightLevel(state -> state.getValue(AbstractHorizontalButton.PRESSED) ? 15 : 4),
            props -> new NetherPropButton(props, NetherPropButton.Style.BLAZIER)
    );
    public static final RegistryEntry<Block> POTTED_BULLET_PEPPER_BUTTON = registerBlock(
            "potted_bullet_pepper_button",
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .strength(0.3f)
                    .sound(SoundType.DECORATED_POT),
            props -> new NetherPropButton(props, NetherPropButton.Style.POTTED_BULLET_PEPPER)
    );
    public static final RegistryEntry<Block> NETHER_STOVE_SECRET_BUTTON = registerBlock(
            "nether_stove_secret_button",
            () -> CompatBlockFactory.secretProperties(MapColor.NETHER, SoundType.NETHER_BRICKS, true, 2.0f, 6.0f)
                    .lightLevel(state -> state.getValue(AbstractHorizontalButton.PRESSED) ? 13 : 0),
            props -> new NetherStoveSecretButton(props, byModBlock("nether_stove"))
    );
    public static final RegistryEntry<Block> BULLET_PEPPER_CRATE_SECRET_BUTTON = registerBlock(
            "bullet_pepper_crate_secret_button",
            () -> CompatBlockFactory.secretProperties(MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD, false, 2.0f, 3.0f),
            props -> new PlankSecretButton(props, byModBlock("bullet_pepper_crate"))
    );

    private MyNethersDelightBlocks() {
    }

    private static BlockBehaviour.Properties wallTorchSettings(int light, RegistryEntry<Block> standingTorch) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }

    private static Supplier<Block> byModBlock(String blockPath) {
        return IBRegistrationHelpers.lazyBlockById(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, blockPath);
    }

    private static RegistryEntry<Block> registerBlock(String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, Block> factory) {
        return IBRegistrationHelpers.registerBlock(BLOCKS, name, properties, factory);
    }
}
