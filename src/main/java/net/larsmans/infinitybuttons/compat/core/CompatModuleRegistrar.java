package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
//?}
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

import java.util.List;

/**
 * Shared registration dispatcher for optional mod compatibility modules across NeoForge and Fabric.
 * Guards every {@code *Compat.register(...)} invocation behind {@link IBServices#PLATFORM} mod-loaded
 * checks so unloaded optional mods never trigger classloading of their blocks, items, or block entities.
 */
public final class CompatModuleRegistrar {

    private static final List<CompatModuleEntry> SHARED_MODULES = List.of(
            new CompatModuleEntry(CreateCompat.CREATE_MOD_ID, CreateCompat::register),
            new CompatModuleEntry(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, MyNethersDelightCompat::register),
            new CompatModuleEntry(BopCompat.BOP_MOD_ID, BopCompat::register),
            new CompatModuleEntry(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, SupplementariesCompat::register),
            new CompatModuleEntry(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, FarmersDelightCompat::register),
            new CompatModuleEntry(HandcraftedCompat.HANDCRAFTED_MOD_ID, HandcraftedCompat::register),
            new CompatModuleEntry(WaystonesCompat.WAYSTONES_MOD_ID, WaystonesCompat::register),
            new CompatModuleEntry(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, AnotherFurnitureCompat::register),
            new CompatModuleEntry(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, DeeperDarkerCompat::register),
            new CompatModuleEntry(ExposureCompat.EXPOSURE_MOD_ID, ExposureCompat::register),
            new CompatModuleEntry(AetherCompat.AETHER_MOD_ID, AetherCompat::register),
            new CompatModuleEntry(TomsStorageCompat.TOMS_STORAGE_MOD_ID, TomsStorageCompat::register),
            new CompatModuleEntry(LootrCompat.LOOTR_MOD_ID, LootrCompat::register),
            new CompatModuleEntry(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, FriendsAndFoesCompat::register),
            new CompatModuleEntry(McwLightsCompat.MCW_LIGHTS_MOD_ID, McwLightsCompat::register),
            new CompatModuleEntry(GalosphereCompat.GALOSPHERE_MOD_ID, GalosphereCompat::register),
            new CompatModuleEntry(CobblemonCompat.COBBLEMON_MOD_ID, CobblemonCompat::register),
            new CompatModuleEntry(VineryCompat.VINERY_MOD_ID, VineryCompat::register),
            new CompatModuleEntry(AdAstraCompat.AD_ASTRA_MOD_ID, AdAstraCompat::register),
            new CompatModuleEntry(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, EternalStarlightCompat::register),
            new CompatModuleEntry(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, RegionsUnexploredCompat::register),
            new CompatModuleEntry(BwgCompat.BWG_MOD_ID, BwgCompat::register),
            new CompatModuleEntry(BumblezoneCompat.BUMBLEZONE_MOD_ID, BumblezoneCompat::register),
            new CompatModuleEntry(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID,
                    CookingForBlockheadsCompat::register),
            new CompatModuleEntry(McwFurnituresCompat.MCW_FURNITURES_MOD_ID, McwFurnituresCompat::register),
            new CompatModuleEntry(StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID, StorageDrawersCompat::register),
            new CompatModuleEntry(FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID, FishOfThievesCompat::register),
            new CompatModuleEntry(PfmCompat.PFM_MOD_ID, PfmCompat::register),
            new CompatModuleEntry(ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID, ToughAsNailsCompat::register),
            new CompatModuleEntry(MagnumTorchCompat.MAGNUM_TORCH_MOD_ID, MagnumTorchCompat::register),
            new CompatModuleEntry(TorchMasterCompat.TORCHMASTER_MOD_ID, TorchMasterCompat::register)
    );

    private CompatModuleRegistrar() {
    }

    //? if neoforge {
    public static void registerAll(IEventBus modBus) {
        for (CompatModuleEntry entry : SHARED_MODULES) {
            if (IBServices.PLATFORM.isModLoaded(entry.modId())) {
                entry.registrar().register(modBus);
            }
        }
        if (IBServices.PLATFORM.isModLoaded(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            TwilightForestCompat.register(modBus);
        }
    }
    //?}

    //? if fabric {
    /*public static void registerAll() {
        for (CompatModuleEntry entry : SHARED_MODULES) {
            if (IBServices.PLATFORM.isModLoaded(entry.modId())) {
                entry.registrar().register();
            }
        }
    }
    *///?}

    @FunctionalInterface
    private interface ModuleRegistrar {
        //? if neoforge {
        void register(IEventBus modBus);
        //?}
        //? if fabric {
        /*void register();
        *///?}
    }

    private record CompatModuleEntry(String modId, ModuleRegistrar registrar) {
    }
}
