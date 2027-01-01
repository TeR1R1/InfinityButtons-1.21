package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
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
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.InfinityButtonsItemGroup;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.network.IBNetwork;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.nio.file.Path;

public class InfinityButtonsFabric implements ModInitializer {

    public static final ResourceLocation CROUCH_CLICK_OVERRIDE_PHASE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "crouch_click_override");

    @Override
    public void onInitialize() {
        InfinityButtonsBlocks.BLOCKS.register();
        InfinityButtonsItems.ITEMS.register();
        if (IBServices.PLATFORM.isModLoaded(CreateCompat.CREATE_MOD_ID)) {
            CreateCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)) {
            MyNethersDelightCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            BopCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            FarmersDelightCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            HandcraftedCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            WaystonesCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            AnotherFurnitureCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            DeeperDarkerCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            ExposureCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            AetherCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(TomsStorageCompat.TOMS_STORAGE_MOD_ID)) {
            TomsStorageCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(LootrCompat.LOOTR_MOD_ID)) {
            LootrCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            FriendsAndFoesCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(McwLightsCompat.MCW_LIGHTS_MOD_ID)) {
            McwLightsCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(GalosphereCompat.GALOSPHERE_MOD_ID)) {
            GalosphereCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(CobblemonCompat.COBBLEMON_MOD_ID)) {
            CobblemonCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(VineryCompat.VINERY_MOD_ID)) {
            VineryCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            AdAstraCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            EternalStarlightCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            RegionsUnexploredCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(BwgCompat.BWG_MOD_ID)) {
            BwgCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            BumblezoneCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            CookingForBlockheadsCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(McwFurnituresCompat.MCW_FURNITURES_MOD_ID)) {
            McwFurnituresCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID)) {
            StorageDrawersCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID)) {
            FishOfThievesCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(PfmCompat.PFM_MOD_ID)) {
            PfmCompat.register();
        }
        if (IBServices.PLATFORM.isModLoaded(ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID)) {
            ToughAsNailsCompat.register();
        }
        InfinityButtonsSounds.SOUNDS.register();
        InfinityButtonsParticleTypes.PARTICLES.register();
        InfinityButtonsTriggers.TRIGGERS.register();
        // Force the creative tab class to load so its tab entry is added to CREATIVE_TABS.
        InfinityButtonsItemGroup.INFINITYBUTTONS.getId();
        InfinityButtonsItems.CREATIVE_TABS.register();

        InfinityButtons.registerDispenserBehaviors();
        IBNetwork.registerPayloads();

        Path configDir = IBServices.PLATFORM.getConfigDir();
        if (IBServices.PLATFORM.isClient()) {
            InfinityButtonsConfig.loadClient(configDir);
        }
        InfinityButtonsConfig.loadServer(configDir);

        ServerLifecycleEvents.SERVER_STARTING.register(server ->
                InfinityButtonsConfig.loadServer(IBServices.PLATFORM.getConfigDir())
        );

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                IBNetwork.sendConfigSync(handler.player)
        );

        registerUseBlockCallback(UseBlockCallback.EVENT);
    }

    static void registerUseBlockCallback(Event<UseBlockCallback> event) {
        event.addPhaseOrdering(Event.DEFAULT_PHASE, CROUCH_CLICK_OVERRIDE_PHASE);
        event.register(CROUCH_CLICK_OVERRIDE_PHASE, InfinityButtonsFabric::onUseBlock);
    }

    public static InteractionResult onUseBlock(
            Player player,
            Level world,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (player.isSpectator() || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (IBEvents.shouldBypassCrouchClickOverride(player.getItemInHand(hand))) {
            return InteractionResult.PASS;
        }
        BlockState state = world.getBlockState(hitResult.getBlockPos());
        if (InfinityButtonsUtil.crouchClickOverrides(state.getBlock())) {
            return state.useWithoutItem(world, player, hitResult);
        }
        return InteractionResult.PASS;
    }
}
*///?}
