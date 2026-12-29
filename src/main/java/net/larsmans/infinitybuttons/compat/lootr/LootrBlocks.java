package net.larsmans.infinitybuttons.compat.lootr;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class LootrBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(LootrCompat.LOOTR_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> LOOTR_TROPHY_BUTTON = registerTrophyButton();

    public static final RegistryEntry<Block> LOOTR_BARREL_SECRET_BUTTON = registerSecretButton(
            LootrSecretButton.Variant.BARREL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f
    );

    public static final RegistryEntry<Block> LOOTR_OPENED_BARREL_SECRET_BUTTON = registerSecretButton(
            LootrSecretButton.Variant.OPENED_BARREL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f
    );

    private LootrBlocks() {
    }

    private static RegistryEntry<Block> registerTrophyButton() {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                LootrTrophyButton.BLOCK_ID,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.GOLD)
                        .strength(3.0f)
                        .sound(SoundType.METAL)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY),
                props -> new LootrTrophyButton(
                        props,
                        FACTORY.lazyModBlock(LootrTrophyButton.DISGUISE_TARGET_PATH)
                )
        );
        FACTORY.registerBlockItem(LootrTrophyButton.BLOCK_ID, block);
        return block;
    }

    private static RegistryEntry<Block> registerSecretButton(
            LootrSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(strength)
                        .sound(soundType),
                props -> new LootrSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
