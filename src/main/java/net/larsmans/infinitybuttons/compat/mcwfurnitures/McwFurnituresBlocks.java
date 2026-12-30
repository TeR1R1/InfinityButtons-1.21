package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class McwFurnituresBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            McwFurnituresCompat.MCW_FURNITURES_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_KITCHEN_SINK
    );

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_KITCHEN_CABINET_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_KITCHEN_CABINET
    );

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_GLASS_KITCHEN_CABINET_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_GLASS_KITCHEN_CABINET
    );

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_DRAWER_COUNTER_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_DRAWER_COUNTER
    );

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_BOOKSHELF_DRAWER_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_BOOKSHELF_DRAWER
    );

    public static final RegistryEntry<Block> MCWFURNITURES_OAK_TRIPLE_DRAWER_SECRET_BUTTON = registerSecretButton(
            McwFurnituresSecretButton.Variant.OAK_TRIPLE_DRAWER
    );

    private McwFurnituresBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(McwFurnituresSecretButton.Variant variant) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(2.0f)
                        .sound(SoundType.WOOD)
                        .noOcclusion(),
                props -> new McwFurnituresSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
