package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.Supplier;

public final class AnotherFurnitureBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> SERVICE_BELL_BUTTON = registerMechanism(
            "service_bell_button",
            () -> CompatBlockFactory.secretProperties(MapColor.GOLD, SoundType.METAL, false, 1.0f, 3.0f)
                    .pushReaction(PushReaction.DESTROY),
            props -> new ServiceBellButton(props, FACTORY.lazyModBlock("service_bell"))
    );

    private AnotherFurnitureBlocks() {
    }

    private static RegistryEntry<Block> registerMechanism(
            String blockId,
            Supplier<BlockBehaviour.Properties> propertiesSupplier,
            Function<BlockBehaviour.Properties, Block> factory
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(blockId, propertiesSupplier, factory);
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
