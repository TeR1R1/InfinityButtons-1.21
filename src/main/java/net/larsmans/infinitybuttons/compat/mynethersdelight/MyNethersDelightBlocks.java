package net.larsmans.infinitybuttons.compat.mynethersdelight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;

public final class MyNethersDelightBlocks {

    public static final IBRegistry<Block> BLOCKS = IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID);

    public static final RegistryEntry<Block> POWDERY_TORCH_BUTTON = registerBlock(
            "powdery_torch_button",
            () -> InfinityButtonsBlocks.torchSettings(14),
            props -> new TorchButton(props, ParticleTypes.FLAME, false, byModBlock("powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_WALL_TORCH_BUTTON = registerBlock(
            "powdery_wall_torch_button",
            () -> wallTorchSettings(14, POWDERY_TORCH_BUTTON),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, false, byModBlock("wall_powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_TORCH_LEVER = registerBlock(
            "powdery_torch_lever",
            () -> InfinityButtonsBlocks.torchSettings(14),
            props -> new TorchButton(props, ParticleTypes.FLAME, true, byModBlock("powdery_torch"))
    );
    public static final RegistryEntry<Block> POWDERY_WALL_TORCH_LEVER = registerBlock(
            "powdery_wall_torch_lever",
            () -> wallTorchSettings(14, POWDERY_TORCH_LEVER),
            props -> new WallTorchButton(props, ParticleTypes.FLAME, true, byModBlock("wall_powdery_torch"))
    );
    public static final RegistryEntry<Block> HOGLIN_TROPHY_BUTTON = registerBlock(
            "hoglin_trophy_button",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noOcclusion().strength(0.5f).sound(SoundType.WOOD),
            HoglinTrophyButton::new
    );

    private MyNethersDelightBlocks() {
    }

    private static BlockBehaviour.Properties wallTorchSettings(int light, RegistryEntry<Block> standingTorch) {
        //? if >=1.21.4 {
        /*Block standing = standingTorch.get();
        return InfinityButtonsBlocks.torchSettings(light).overrideLootTable(standing.getLootTable()).overrideDescription(standing.getDescriptionId());
        *///?}
        //? if neoforge && <1.21.4 {
        return InfinityButtonsBlocks.torchSettings(light).lootFrom(standingTorch);
        //?}
        //? if fabric && <1.21.4 {
        /*return InfinityButtonsBlocks.torchSettings(light).dropsLike(standingTorch.get());
        *///?}
    }

    private static Block byModBlock(String blockPath) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, blockPath);
        //? if >=1.21.4 {
        /*return BuiltInRegistries.BLOCK.getValue(id);
        *///?} else {
        return BuiltInRegistries.BLOCK.get(id);
        //?}
    }

    private static RegistryEntry<Block> registerBlock(String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, Block> factory) {
        return BLOCKS.register(name, () -> {
            BlockBehaviour.Properties props = properties.get();
            //? if >=1.21.4 {
            /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
            *///?}
            return factory.apply(props);
        });
    }
}
