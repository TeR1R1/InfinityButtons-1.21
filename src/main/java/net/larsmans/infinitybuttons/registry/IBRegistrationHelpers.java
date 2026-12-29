package net.larsmans.infinitybuttons.registry;

//? if fabric {
/*import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
*///?}
//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
//? if >=1.21.5 {
/*import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if >=1.21.5 {
/*import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
*///?}
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

//? if >=1.21.5 {
/*import java.util.ArrayList;
import java.util.List;
*///?}
import java.util.Objects;
//? if neoforge && >=1.21.4 {
/*import java.util.Set;
*///?}
//? if >=1.21.5 {
/*import java.util.function.Consumer;
*///?}
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public final class IBRegistrationHelpers {

    private IBRegistrationHelpers() {
    }

    public static RegistryEntry<Block> registerBlock(IBRegistry<Block> registry, String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, Block> factory) {
        return registry.register(name, () -> {
            BlockBehaviour.Properties props = properties.get();
            //? if >=1.21.4 {
            /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
            *///?}
            return factory.apply(props);
        });
    }

    public static Block blockById(String path) {
        return blockById(ResourceLocation.withDefaultNamespace(path));
    }

    public static Block blockById(String namespace, String path) {
        return blockById(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static Block blockById(ResourceLocation id) {
        //? if >=1.21.4 {
        /*return BuiltInRegistries.BLOCK.getValue(id);
        *///?} else {
        return BuiltInRegistries.BLOCK.get(id);
        //?}
    }

    public static Supplier<Block> lazyBlockById(String namespace, String path) {
        return lazyBlockById(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static Supplier<Block> lazyBlockById(ResourceLocation id) {
        return () -> blockById(id);
    }

    public static BlockBehaviour.Properties torchProperties(int light) {
        return torchProperties(state -> light);
    }

    public static BlockBehaviour.Properties torchProperties(ToIntFunction<BlockState> light) {
        return BlockBehaviour.Properties.of().noCollission().noOcclusion().instabreak().pushReaction(PushReaction.DESTROY).lightLevel(light).sound(SoundType.WOOD);
    }

    public static BlockBehaviour.Properties wallTorchProperties(int light, RegistryEntry<Block> standingTorch) {
        return wallTorchProperties(state -> light, standingTorch);
    }

    public static BlockBehaviour.Properties wallTorchProperties(ToIntFunction<BlockState> light, RegistryEntry<Block> standingTorch) {
        //? if >=1.21.4 {
        /*Block standing = standingTorch.get();
        return torchProperties(light).overrideLootTable(standing.getLootTable()).overrideDescription(standing.getDescriptionId());
        *///?}
        //? if neoforge && <1.21.4 {
        return torchProperties(light).lootFrom(standingTorch);
        //?}
        //? if fabric && <1.21.4 {
        /*return torchProperties(light).dropsLike(standingTorch.get());
        *///?}
    }

    public static Item.Properties blockItemProperties(String name) {
        Item.Properties props = new Item.Properties();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        props.useBlockDescriptionPrefix();
        *///?}
        return props;
    }

    public static BlockItem createBlockItem(Block block, Item.Properties properties) {
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(properties, "properties");
        //? if >=1.21.5 {
        /*if (block instanceof HoverTextBlock) {
            return new HoverTextBlockItem(block, properties);
        }
        *///?}
        return new BlockItem(block, properties);
    }

    public static RegistryEntry<Item> registerBlockItem(
            IBRegistry<Item> registry,
            String name,
            RegistryEntry<? extends Block> block
    ) {
        Objects.requireNonNull(registry, "registry");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(block, "block");
        return registry.register(name, () -> createBlockItem(block.get(), blockItemProperties(name)));
    }

    //? if >=1.21.5 {
    /*public static void appendBlockHoverText(
            Block block,
            ItemStack stack,
            Item.TooltipContext context,
            Consumer<Component> tooltipAdder,
            TooltipFlag flag
    ) {
        if (block instanceof HoverTextBlock hoverTextBlock) {
            List<Component> lines = new ArrayList<>();
            hoverTextBlock.appendHoverText(stack, context, lines, flag);
            lines.forEach(tooltipAdder);
        }
    }

    public static final class HoverTextBlockItem extends BlockItem {
        private HoverTextBlockItem(Block block, Item.Properties properties) {
            super(block, properties);
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                Item.TooltipContext context,
                TooltipDisplay tooltipDisplay,
                Consumer<Component> tooltipAdder,
                TooltipFlag flag
        ) {
            super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
            appendBlockHoverText(this.getBlock(), stack, context, tooltipAdder, flag);
        }
    }
    *///?}

    public static RegistryEntry<Item> registerStandingAndWallTorchItem(IBRegistry<Item> registry, String name, RegistryEntry<Block> standing, RegistryEntry<Block> wall) {
        //? if >=1.21.4 {
        /*return registry.register(name, () -> new StandingAndWallBlockItem(standing.get(), wall.get(), Direction.DOWN, blockItemProperties(name)));
        *///?} else {
        return registry.register(name, () -> new StandingAndWallBlockItem(standing.get(), wall.get(), blockItemProperties(name), Direction.DOWN));
        //?}
    }

    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockPos pos, BlockState state);
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BlockEntityFactory<T> factory, Block... validBlocks) {
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(factory::create, validBlocks).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(factory::create, Set.of(validBlocks));
        *///?} else {
        return BlockEntityType.Builder.of(factory::create, validBlocks).build(null);
        //?}
    }
}
