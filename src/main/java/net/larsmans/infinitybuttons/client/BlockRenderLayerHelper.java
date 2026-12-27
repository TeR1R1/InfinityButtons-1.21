package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.chipped.ChippedBlocks;
import net.larsmans.infinitybuttons.compat.chipped.ChippedCompat;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public final class BlockRenderLayerHelper {

    public enum RenderLayer {
        CUTOUT,
        TRANSLUCENT
    }

    private BlockRenderLayerHelper() {
    }

    @Nullable
    public static RenderLayer classifyPropRenderLayer(@Nullable DecorativePropButton.PropRenderLayer propRenderLayer) {
        if (propRenderLayer == null) {
            return null;
        }
        return switch (propRenderLayer) {
            case CUTOUT -> RenderLayer.CUTOUT;
            case TRANSLUCENT -> RenderLayer.TRANSLUCENT;
            case SOLID -> null;
        };
    }

    @Nullable
    public static RenderLayer classify(Block block) {
        if (block == null) {
            return null;
        }
        if (block instanceof DecorativePropButton propButton) {
            return classifyPropRenderLayer(propButton.getPropRenderLayer());
        }
        if (block instanceof BopFantasyButton fantasyButton) {
            return fantasyButton.isTranslucent() ? RenderLayer.TRANSLUCENT : RenderLayer.CUTOUT;
        }
        if (block instanceof AetherCelestialButton celestialButton) {
            return celestialButton.isTranslucent() ? RenderLayer.TRANSLUCENT : RenderLayer.CUTOUT;
        }
        return classifyType(block.getClass());
    }

    @Nullable
    public static RenderLayer classifyType(@Nullable Class<?> blockClass) {
        if (blockClass == null) {
            return null;
        }
        if (SafeEmergencyButton.class.isAssignableFrom(blockClass)) {
            return RenderLayer.TRANSLUCENT;
        }
        if (isCutoutBlockType(blockClass)) {
            return RenderLayer.CUTOUT;
        }
        return null;
    }

    public static boolean isCutoutBlock(Block block) {
        return classify(block) == RenderLayer.CUTOUT;
    }

    public static boolean isCutoutBlockType(@Nullable Class<?> blockClass) {
        return blockClass != null && (EmergencyButton.class.isAssignableFrom(blockClass)
                || ConsoleButton.class.isAssignableFrom(blockClass)
                || LampButton.class.isAssignableFrom(blockClass)
                || LetterButton.class.isAssignableFrom(blockClass)
                || LanternButton.class.isAssignableFrom(blockClass)
                || TorchButton.class.isAssignableFrom(blockClass)
                || RedstoneTorchButton.class.isAssignableFrom(blockClass)
                || DoorbellButton.class.isAssignableFrom(blockClass)
                || CreateMechanicalButton.class.isAssignableFrom(blockClass)
                || BopFantasyButton.class.isAssignableFrom(blockClass)
                || SupplementariesMechanismButton.class.isAssignableFrom(blockClass)
                || FarmersDelightKitchenButton.class.isAssignableFrom(blockClass)
                || ChippedWorkbenchButton.class.isAssignableFrom(blockClass)
                || WaystonesRunicButton.class.isAssignableFrom(blockClass)
                || AnotherFurnitureMechanismButton.class.isAssignableFrom(blockClass)
                || DeeperDarkerButton.class.isAssignableFrom(blockClass)
                || ExposureOpticalButton.class.isAssignableFrom(blockClass)
                || AetherCelestialButton.class.isAssignableFrom(blockClass)
                || HandcraftedTrophyButton.class.isAssignableFrom(blockClass)
                //? if neoforge {
                || CarminiteReactorButton.class.isAssignableFrom(blockClass)
                || TwilightJarButton.class.isAssignableFrom(blockClass)
                //?}
                );
    }

    public static void forEachRenderLayerBlock(BiConsumer<Block, RenderLayer> registrar) {
        registerEntries(InfinityButtonsBlocks.BLOCKS.getEntries(), registrar);
        if (IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)) {
            registerEntries(MyNethersDelightBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            registerEntries(HandcraftedBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(CreateCompat.CREATE_MOD_ID)) {
            registerEntries(CreateBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            registerEntries(BopBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            registerEntries(SupplementariesBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            registerEntries(FarmersDelightBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            registerEntries(WaystonesBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(ChippedCompat.CHIPPED_MOD_ID)) {
            registerEntries(ChippedBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            registerEntries(AnotherFurnitureBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            registerEntries(DeeperDarkerBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            registerEntries(ExposureBlocks.BLOCKS.getEntries(), registrar);
        }
        if (IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            registerEntries(AetherBlocks.BLOCKS.getEntries(), registrar);
        }
        //? if neoforge {
        if (IBServices.PLATFORM.isModLoaded(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            registerEntries(TwilightForestBlocks.BLOCKS.getEntries(), registrar);
        }
        //?}
    }

    private static void registerEntries(Iterable<RegistryEntry<? extends Block>> entries, BiConsumer<Block, RenderLayer> registrar) {
        for (RegistryEntry<? extends Block> entry : entries) {
            Block block = entry.get();
            RenderLayer layer = classify(block);
            if (layer != null) {
                registrar.accept(block, layer);
            }
        }
    }
}
