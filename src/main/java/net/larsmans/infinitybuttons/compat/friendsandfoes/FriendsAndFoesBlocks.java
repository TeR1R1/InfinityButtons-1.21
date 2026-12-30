package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class FriendsAndFoesBlocks {

    public static final CompatBlockFactory FACTORY =
            CompatBlockFactory.create(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    // 3 Oxidized Lightning Rod Buttons (Copper Golem compatible)
    public static final RegistryEntry<Block> EXPOSED_LIGHTNING_ROD_BUTTON =
            registerCopperRodButton(CopperRodButton.Variant.EXPOSED);
    public static final RegistryEntry<Block> WEATHERED_LIGHTNING_ROD_BUTTON =
            registerCopperRodButton(CopperRodButton.Variant.WEATHERED);
    public static final RegistryEntry<Block> OXIDIZED_LIGHTNING_ROD_BUTTON =
            registerCopperRodButton(CopperRodButton.Variant.OXIDIZED);

    // 10 Wooden Beehive Secret Buttons
    public static final RegistryEntry<Block> ACACIA_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("acacia", MapColor.COLOR_ORANGE, SoundType.WOOD);
    public static final RegistryEntry<Block> BAMBOO_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("bamboo", MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD);
    public static final RegistryEntry<Block> BIRCH_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("birch", MapColor.SAND, SoundType.WOOD);
    public static final RegistryEntry<Block> CHERRY_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("cherry", MapColor.TERRACOTTA_WHITE, SoundType.CHERRY_WOOD);
    public static final RegistryEntry<Block> CRIMSON_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("crimson", MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD);
    public static final RegistryEntry<Block> DARK_OAK_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("dark_oak", MapColor.COLOR_BROWN, SoundType.WOOD);
    public static final RegistryEntry<Block> JUNGLE_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("jungle", MapColor.DIRT, SoundType.WOOD);
    public static final RegistryEntry<Block> MANGROVE_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("mangrove", MapColor.COLOR_RED, SoundType.WOOD);
    public static final RegistryEntry<Block> SPRUCE_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("spruce", MapColor.PODZOL, SoundType.WOOD);
    public static final RegistryEntry<Block> WARPED_BEEHIVE_SECRET_BUTTON =
            registerBeehiveSecretButton("warped", MapColor.WARPED_STEM, SoundType.NETHER_WOOD);

    // 1 Crab Egg Safe Emergency Button
    public static final RegistryEntry<Block> CRAB_EGG_SAFE_EMERGENCY_BUTTON =
            registerCrabEggSafeEmergencyButton();

    private FriendsAndFoesBlocks() {
    }

    private static RegistryEntry<Block> registerCopperRodButton(CopperRodButton.Variant variant) {
        String id = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                id,
                () -> CopperRodButton.createVariantProperties(variant),
                props -> new CopperRodButton(variant, props)
        );
        FACTORY.registerBlockItem(id, block);
        return block;
    }

    private static RegistryEntry<Block> registerBeehiveSecretButton(
            String woodName,
            MapColor mapColor,
            SoundType soundType
    ) {
        String id = woodName + "_beehive_secret_button";
        String targetBlockPath = woodName + "_beehive";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                id,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, false, 0.6f, 0.6f),
                props -> CompatSecretButtonStyle.PLANK.create(props, FACTORY.lazyModBlock(targetBlockPath))
        );
        FACTORY.registerBlockItem(id, block);
        return block;
    }

    private static RegistryEntry<Block> registerCrabEggSafeEmergencyButton() {
        String id = "crab_egg_safe_emergency_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                id,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_RED)
                        .strength(0.5f)
                        .noCollission()
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .sound(SoundType.METAL)
                        .lightLevel(state -> state.getValue(SafeEmergencyButton.STATE) == SEBStateEnum.PRESSED
                                ? InfinityButtonsBlocks.EMERGENCY_PRESSED_LIGHT_LEVEL
                                : 0),
                CrabEggSafeEmergencyButton::new
        );
        FACTORY.itemRegistry().register(id, () -> {
            Item.Properties props = IBRegistrationHelpers.blockItemProperties(id);
            return new SafeEmergencyButtonItem(block.get(), props);
        });
        return block;
    }
}
