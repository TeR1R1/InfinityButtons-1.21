package net.larsmans.infinitybuttons.compat.fishofthieves;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class FishOfThievesBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> FISHOFTHIEVES_IRON_FRAME_OAK_FISH_PLAQUE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.IRON_FRAME_OAK_FISH_PLAQUE,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> FISHOFTHIEVES_GOLDEN_FRAME_OAK_FISH_PLAQUE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.GOLDEN_FRAME_OAK_FISH_PLAQUE,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> FISHOFTHIEVES_GILDED_OAK_FISH_PLAQUE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.GILDED_OAK_FISH_PLAQUE,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> FISHOFTHIEVES_RIPE_PINEAPPLE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.RIPE_PINEAPPLE,
            MapColor.COLOR_YELLOW,
            SoundType.WOOD,
            1.0f,
            false
    );

    public static final RegistryEntry<Block> FISHOFTHIEVES_FISH_BONE_SECRET_BUTTON = registerSecretButton(
            FishOfThievesSecretButton.Variant.FISH_BONE,
            MapColor.SAND,
            SoundType.BONE_BLOCK,
            1.5f,
            true
    );

    private FishOfThievesBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            FishOfThievesSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            boolean requiresCorrectToolForDrops
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(strength)
                            .sound(soundType)
                            .noOcclusion();
                    if (requiresCorrectToolForDrops) {
                        props.requiresCorrectToolForDrops();
                    }
                    return props;
                },
                props -> new FishOfThievesSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
