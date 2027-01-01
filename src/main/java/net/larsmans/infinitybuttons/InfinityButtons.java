package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.InfinityButtonsItemGroup;
//?}
//? if neoforge || <1.21.4 {
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.platform.IBServices;
//?}
//? if <1.21.4 {
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
//?}
//? if neoforge {
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
//?}
//? if <1.21.4 {
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
//?}
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
//?}
//? if neoforge && <1.21.4 {
import net.larsmans.infinitybuttons.compat.top.TopCompat;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
//?}
//? if neoforge {
import java.nio.file.Path;
//?}

//? if neoforge {
@Mod(InfinityButtons.MOD_ID)
//?}
public class InfinityButtons {
    public static final String MOD_ID = "infinitybuttons";

    //? if neoforge {
    public InfinityButtons(IEventBus modBus) {
        InfinityButtonsBlocks.BLOCKS.register(modBus);
        InfinityButtonsItems.ITEMS.register(modBus);
        if (IBServices.PLATFORM.isModLoaded("create")) {
            CreateCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded("mynethersdelight")) {
            MyNethersDelightCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            BopCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            FarmersDelightCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            HandcraftedCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            TwilightForestCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            WaystonesCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            AnotherFurnitureCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            DeeperDarkerCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            ExposureCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            AetherCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(TomsStorageCompat.TOMS_STORAGE_MOD_ID)) {
            TomsStorageCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(LootrCompat.LOOTR_MOD_ID)) {
            LootrCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            FriendsAndFoesCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(McwLightsCompat.MCW_LIGHTS_MOD_ID)) {
            McwLightsCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(GalosphereCompat.GALOSPHERE_MOD_ID)) {
            GalosphereCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(CobblemonCompat.COBBLEMON_MOD_ID)) {
            CobblemonCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(VineryCompat.VINERY_MOD_ID)) {
            VineryCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            AdAstraCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            EternalStarlightCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            RegionsUnexploredCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(BwgCompat.BWG_MOD_ID)) {
            BwgCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            BumblezoneCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            CookingForBlockheadsCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(McwFurnituresCompat.MCW_FURNITURES_MOD_ID)) {
            McwFurnituresCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID)) {
            StorageDrawersCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID)) {
            FishOfThievesCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(PfmCompat.PFM_MOD_ID)) {
            PfmCompat.register(modBus);
        }
        if (IBServices.PLATFORM.isModLoaded(ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID)) {
            ToughAsNailsCompat.register(modBus);
        }
        InfinityButtonsSounds.SOUNDS.register(modBus);
        InfinityButtonsParticleTypes.PARTICLES.register(modBus);
        InfinityButtonsTriggers.TRIGGERS.register(modBus);
        // Force the creative tab class to load so its tab entry is added to CREATIVE_TABS.
        InfinityButtonsItemGroup.INFINITYBUTTONS.getId();
        InfinityButtonsItems.CREATIVE_TABS.register(modBus);

        //? if <1.21.4 {
        modBus.addListener(this::commonSetup);
        modBus.addListener(TopCompat::enqueueImc);
        //?}
        NeoForge.EVENT_BUS.register(IBEvents.class);

        Path configDir = IBServices.PLATFORM.getConfigDir();
        if (IBServices.PLATFORM.isClient()) {
            InfinityButtonsConfig.loadClient(configDir);
        }
        InfinityButtonsConfig.loadServer(configDir);
    }
    //?}

    //? if neoforge && <1.21.4 {
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            registerDispenserBehaviors();
            if (IBServices.PLATFORM.isModLoaded("create")) {
                CreateCompat.commonSetup();
            }
        });
    }
    //?}

    public static void registerDispenserBehaviors() {
        //? if <1.21.4 {
        for (RegistryEntry<? extends Item> holder : InfinityButtonsItems.ITEMS.getEntries()) {
            if (holder.get() instanceof SafeEmergencyButtonItem item) {
                DispenserBlock.registerBehavior(item, new OptionalDispenseItemBehavior() {
                    @Override
                    protected ItemStack execute(BlockSource source, ItemStack stack) {
                        this.setSuccess(ArmorItem.dispenseArmor(source, stack));
                        return stack;
                    }
                });
            }
        }
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            for (RegistryEntry<? extends Item> holder : FriendsAndFoesItems.ITEMS.getEntries()) {
                if (holder.get() instanceof SafeEmergencyButtonItem item) {
                    DispenserBlock.registerBehavior(item, new OptionalDispenseItemBehavior() {
                        @Override
                        protected ItemStack execute(BlockSource source, ItemStack stack) {
                            this.setSuccess(ArmorItem.dispenseArmor(source, stack));
                            return stack;
                        }
                    });
                }
            }
        }
        //?}
    }
}
