package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;

public final class AnotherFurnitureBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> SERVICE_BELL_BUTTON = registerMechanism(
            "service_bell_button",
            () -> CompatBlockFactory.secretProperties(MapColor.GOLD, SoundType.METAL, false, 1.0f, 3.0f),
            props -> new ServiceBellButton(props, FACTORY.lazyModBlock("service_bell"))
    );

    public static final RegistryEntry<Block> GRANDFATHER_CLOCK_BUTTON = registerMechanism(
            "grandfather_clock_button",
            () -> CompatBlockFactory.secretProperties(MapColor.WOOD, SoundType.WOOD, false, 2.0f, 3.0f),
            props -> new GrandfatherClockButton(props, FACTORY.lazyModBlock("oak_grandfather_clock"))
    );

    public static final RegistryEntry<Block> LAMP_PULL_BUTTON = registerMechanism(
            "lamp_pull_button",
            () -> CompatBlockFactory.secretProperties(MapColor.WOOL, SoundType.WOOD, false, 0.8f, 2.0f)
                    .lightLevel(state -> state.getValue(AnotherFurnitureMechanismButton.PRESSED) ? 14 : 4),
            props -> new LampPullButton(props, FACTORY.lazyModBlock("white_lamp"))
    );

    public static final RegistryEntry<Block> CURTAIN_BUTTON = registerMechanism(
            "curtain_button",
            () -> CompatBlockFactory.secretProperties(MapColor.WOOL, SoundType.WOOL, false, 0.8f, 1.0f),
            props -> new CurtainButton(props, FACTORY.lazyModBlock("white_curtain"))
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
