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
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsSecretButton;
import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesSecretButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchSecretButton;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresSecretButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmSecretButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersSecretButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterSecretButton;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsSecretButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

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
        if (block instanceof BwgArcaneButton arcaneButton) {
            return arcaneButton.isTranslucent() ? RenderLayer.TRANSLUCENT : RenderLayer.CUTOUT;
        }
        if (block instanceof BumblezoneAnimatedButton bumblezoneButton) {
            return bumblezoneButton.isTranslucent() ? RenderLayer.TRANSLUCENT : RenderLayer.CUTOUT;
        }
        if (block instanceof GalosphereSecretButton galosphereButton) {
            return galosphereButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof VinerySecretButton vineryButton) {
            return vineryButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof CookingForBlockheadsSecretButton cfbButton) {
            return cfbButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof McwFurnituresSecretButton mcwFurnituresButton) {
            if (mcwFurnituresButton.isTranslucent()) {
                return RenderLayer.TRANSLUCENT;
            }
            return mcwFurnituresButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof StorageDrawersSecretButton storageDrawersButton) {
            return storageDrawersButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof FishOfThievesSecretButton fishOfThievesButton) {
            return fishOfThievesButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof PfmSecretButton pfmButton) {
            return pfmButton.isCutout() ? RenderLayer.CUTOUT : null;
        }
        if (block instanceof ToughAsNailsSecretButton tanButton) {
            if (tanButton.isTranslucent()) {
                return RenderLayer.TRANSLUCENT;
            }
            return tanButton.isCutout() ? RenderLayer.CUTOUT : null;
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
                || BopFantasyButton.class.isAssignableFrom(blockClass)
                || AbstractMechanismCompatButton.class.isAssignableFrom(blockClass)
                || FarmersDelightKitchenButton.class.isAssignableFrom(blockClass)
                || WaystonesRunicButton.class.isAssignableFrom(blockClass)
                || DeeperDarkerButton.class.isAssignableFrom(blockClass)
                || ExposureOpticalButton.class.isAssignableFrom(blockClass)
                || AetherCelestialButton.class.isAssignableFrom(blockClass)
                || AdAstraButton.class.isAssignableFrom(blockClass)
                || EternalStarlightButton.class.isAssignableFrom(blockClass)
                || RegionsUnexploredBiomeButton.class.isAssignableFrom(blockClass)
                || BwgArcaneButton.class.isAssignableFrom(blockClass)
                || BumblezoneAnimatedButton.class.isAssignableFrom(blockClass)
                || CopperRodButton.class.isAssignableFrom(blockClass)
                || HandcraftedTrophyButton.class.isAssignableFrom(blockClass)
                || McwLightsSecretButton.class.isAssignableFrom(blockClass)
                || CobblemonSecretButton.class.isAssignableFrom(blockClass)
                || FishOfThievesSecretButton.class.isAssignableFrom(blockClass)
                || PfmSecretButton.class.isAssignableFrom(blockClass)
                || MagnumTorchSecretButton.class.isAssignableFrom(blockClass)
                || TorchMasterSecretButton.class.isAssignableFrom(blockClass)
                //? if neoforge {
                || CarminiteReactorButton.class.isAssignableFrom(blockClass)
                || TwilightJarButton.class.isAssignableFrom(blockClass)
                //?}
                );
    }

    public static void forEachRenderLayerBlock(BiConsumer<Block, RenderLayer> registrar) {
        forEachRenderLayerBlock(IBServices.PLATFORM::isModLoaded, registrar);
    }

    public static void forEachRenderLayerBlock(
            Predicate<String> modLoadedPredicate,
            BiConsumer<Block, RenderLayer> registrar
    ) {
        forEachRenderLayerBlock(modLoadedPredicate, RegistryEntry::get, registrar);
    }

    public static void forEachRenderLayerBlock(
            Predicate<String> modLoadedPredicate,
            Function<RegistryEntry<? extends Block>, Block> blockResolver,
            BiConsumer<Block, RenderLayer> registrar
    ) {
        Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
        Objects.requireNonNull(blockResolver, "blockResolver");
        Objects.requireNonNull(registrar, "registrar");

        registerEntries(InfinityButtonsBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        if (modLoadedPredicate.test(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)) {
            registerEntries(MyNethersDelightBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            registerEntries(HandcraftedBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(CreateCompat.CREATE_MOD_ID)) {
            registerEntries(CreateBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(BopCompat.BOP_MOD_ID)) {
            registerEntries(BopBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            registerEntries(SupplementariesBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            registerEntries(FarmersDelightBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(WaystonesCompat.WAYSTONES_MOD_ID)) {
            registerEntries(WaystonesBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            registerEntries(AnotherFurnitureBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            registerEntries(DeeperDarkerBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(ExposureCompat.EXPOSURE_MOD_ID)) {
            registerEntries(ExposureBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(AetherCompat.AETHER_MOD_ID)) {
            registerEntries(AetherBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(TomsStorageCompat.TOMS_STORAGE_MOD_ID)) {
            registerEntries(TomsStorageBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(LootrCompat.LOOTR_MOD_ID)) {
            registerEntries(LootrBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            registerEntries(FriendsAndFoesBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(McwLightsCompat.MCW_LIGHTS_MOD_ID)) {
            registerEntries(McwLightsBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(GalosphereCompat.GALOSPHERE_MOD_ID)) {
            registerEntries(GalosphereBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(CobblemonCompat.COBBLEMON_MOD_ID)) {
            registerEntries(CobblemonBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(VineryCompat.VINERY_MOD_ID)) {
            registerEntries(VineryBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            registerEntries(AdAstraBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            registerEntries(EternalStarlightBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            registerEntries(RegionsUnexploredBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(BwgCompat.BWG_MOD_ID)) {
            registerEntries(BwgBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            registerEntries(BumblezoneBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            registerEntries(CookingForBlockheadsBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(McwFurnituresCompat.MCW_FURNITURES_MOD_ID)) {
            registerEntries(McwFurnituresBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID)) {
            registerEntries(StorageDrawersBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID)) {
            registerEntries(FishOfThievesBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(PfmCompat.PFM_MOD_ID)) {
            registerEntries(PfmCompatBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID)) {
            registerEntries(ToughAsNailsCompatBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(MagnumTorchCompat.MAGNUM_TORCH_MOD_ID)) {
            registerEntries(MagnumTorchBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        if (modLoadedPredicate.test(TorchMasterCompat.TORCHMASTER_MOD_ID)) {
            registerEntries(TorchMasterBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        //? if neoforge {
        if (modLoadedPredicate.test(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            registerEntries(TwilightForestBlocks.BLOCKS.getEntries(), blockResolver, registrar);
        }
        //?}
    }

    private static void registerEntries(
            Iterable<RegistryEntry<? extends Block>> entries,
            Function<RegistryEntry<? extends Block>, Block> blockResolver,
            BiConsumer<Block, RenderLayer> registrar
    ) {
        for (RegistryEntry<? extends Block> entry : entries) {
            Block block = blockResolver.apply(entry);
            RenderLayer layer = classify(block);
            if (layer != null) {
                registrar.accept(block, layer);
            }
        }
    }
}
