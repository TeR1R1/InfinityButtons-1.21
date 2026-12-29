package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

public final class FarmersDelightBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> TATAMI_SECRET_BUTTON = registerSecret(
            "tatami_secret_button",
            "tatami",
            CompatSecretButtonStyle.PLANK,
            MapColor.SAND,
            SoundType.WOOL,
            0.5f,
            0.5f,
            ButtonFeedbackProfiles.SECRET_WOOL
    );
    public static final RegistryEntry<Block> STRAW_BALE_SECRET_BUTTON = registerSecret(
            "straw_bale_secret_button",
            "straw_bale",
            CompatSecretButtonStyle.FULL_BLOCK_BRICK,
            MapColor.COLOR_YELLOW,
            SoundType.GRASS,
            0.5f,
            0.5f,
            ButtonFeedbackProfiles.SECRET_HAY
    );
    public static final RegistryEntry<Block> RICE_BALE_SECRET_BUTTON = registerSecret(
            "rice_bale_secret_button",
            "rice_bale",
            CompatSecretButtonStyle.FULL_BLOCK_BRICK,
            MapColor.COLOR_YELLOW,
            SoundType.GRASS,
            0.5f,
            0.5f,
            ButtonFeedbackProfiles.SECRET_HAY
    );
    public static final RegistryEntry<Block> CARROT_CRATE_SECRET_BUTTON = registerCrate("carrot_crate");
    public static final RegistryEntry<Block> POTATO_CRATE_SECRET_BUTTON = registerCrate("potato_crate");
    public static final RegistryEntry<Block> BEETROOT_CRATE_SECRET_BUTTON = registerCrate("beetroot_crate");
    public static final RegistryEntry<Block> CABBAGE_CRATE_SECRET_BUTTON = registerCrate("cabbage_crate");
    public static final RegistryEntry<Block> TOMATO_CRATE_SECRET_BUTTON = registerCrate("tomato_crate");
    public static final RegistryEntry<Block> ONION_CRATE_SECRET_BUTTON = registerCrate("onion_crate");
    public static final RegistryEntry<Block> CUTTING_BOARD_BUTTON = registerKitchenUtensil(
            "cutting_board_button",
            FarmersDelightKitchenButton.KitchenUtensilType.CUTTING_BOARD,
            MapColor.WOOD,
            SoundType.WOOD,
            false,
            1.0f,
            1.0f
    );
    public static final RegistryEntry<Block> SKILLET_BUTTON = registerKitchenUtensil(
            "skillet_button",
            FarmersDelightKitchenButton.KitchenUtensilType.SKILLET,
            MapColor.METAL,
            SoundType.LANTERN,
            true,
            0.5f,
            6.0f
    );
    public static final RegistryEntry<Block> COOKING_POT_BUTTON = registerKitchenUtensil(
            "cooking_pot_button",
            FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT,
            MapColor.METAL,
            SoundType.LANTERN,
            true,
            0.5f,
            6.0f
    );

    private FarmersDelightBlocks() {
    }

    private static RegistryEntry<Block> registerKitchenUtensil(
            String blockId,
            FarmersDelightKitchenButton.KitchenUtensilType utensilType,
            MapColor mapColor,
            SoundType soundType,
            boolean requiresCorrectTool,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, requiresCorrectTool, destroyTime, explosionResistance)
                        .pushReaction(PushReaction.DESTROY),
                props -> new FarmersDelightKitchenButton(props, utensilType)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerCrate(String cratePath) {
        return registerSecret(
                cratePath + "_secret_button",
                cratePath,
                CompatSecretButtonStyle.PLANK,
                MapColor.WOOD,
                SoundType.WOOD,
                2.0f,
                3.0f,
                ButtonFeedbackProfiles.SECRET_WOOD
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static RegistryEntry<Block> registerSecret(
            String blockId,
            String upstreamBlockPath,
            CompatSecretButtonStyle style,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, false, destroyTime, explosionResistance),
                props -> style.create(props, FACTORY.lazyModBlock(upstreamBlockPath), feedbackProfile)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
