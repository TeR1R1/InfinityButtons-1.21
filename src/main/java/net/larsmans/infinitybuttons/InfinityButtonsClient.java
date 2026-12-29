package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlockEntities;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureClientCompat;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlockEntities;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlockEntities;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntities;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureClientCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlockEntities;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlockEntities;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesClientCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightForestClientCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.particle.DiamondSparkleParticle;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.Set;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID, value = Dist.CLIENT)
public class InfinityButtonsClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ClientParticleHelper.registerParticleScaler();
        ClientButtonAnimationRenderer.registerChunkSectionSync();
        event.enqueueWork(() -> {
            BlockRenderLayerHelper.forEachRenderLayerBlock(InfinityButtonsClient::setRenderLayer);
            if (IBServices.PLATFORM.isModLoaded(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
                TwilightForestClientCompat.registerArticulatedRenderers();
            }
        });
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        if (IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    BopBlockEntities.FANTASY_BUTTON.get(),
                    BopFantasyBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    FarmersDelightBlockEntities.KITCHEN_BUTTON.get(),
                    FarmersDelightKitchenBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesClientCompat.registerBlockEntityRenderers(event);
        }
        if (IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    WaystonesBlockEntities.RUNIC_BUTTON.get(),
                    WaystonesRunicBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            AnotherFurnitureClientCompat.registerBlockEntityRenderers(event);
        }
        if (IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.get(),
                    DeeperDarkerBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            ExposureClientCompat.registerBlockEntityRenderers(event);
        }
        if (IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    AetherBlockEntities.CELESTIAL_BUTTON.get(),
                    AetherCelestialBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON.get(),
                    CopperRodBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    AdAstraBlockEntities.AD_ASTRA_BUTTON.get(),
                    AdAstraButtonBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON.get(),
                    EternalStarlightBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON.get(),
                    RegionsUnexploredBiomeBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(BwgCompat.BWG_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    BwgBlockEntities.BWG_ARCANE_BUTTON.get(),
                    BwgArcaneBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    BumblezoneBlockEntities.BUMBLEZONE_BUTTON.get(),
                    BumblezoneBlockEntityRenderer::new
            );
        }
    }

    // ItemBlockRenderTypes.setRenderLayer is deprecated in NeoForge 1.21.x in favor of model-level render_type,
    // but is still required for blocks whose blockstates directly reference vanilla or external mod models.
    @SuppressWarnings("deprecation")
    private static void setRenderLayer(Block block, BlockRenderLayerHelper.RenderLayer layer) {
        RenderType renderType = layer == BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                ? RenderType.translucent()
                : RenderType.cutout();
        ItemBlockRenderTypes.setRenderLayer(block, renderType);
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(
                InfinityButtonsParticleTypes.DIAMOND_SPARKLE.get(),
                DiamondSparkleParticle.Factory::new
        );
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientButtonAnimationRenderer.onClientTick(Minecraft.getInstance().level);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        boolean opaquePass;
        if (stage == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            opaquePass = true;
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            opaquePass = false;
        } else {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Set<RenderType> usedRenderTypes = opaquePass
                ? ClientButtonAnimationRenderer.renderOpaque(
                        level, event.getPoseStack(), bufferSource, event.getCamera(), partialTick)
                : ClientButtonAnimationRenderer.renderTranslucent(
                        level, event.getPoseStack(), bufferSource, event.getCamera(), partialTick);
        flushUsedRenderTypes(bufferSource, usedRenderTypes);
    }

    public static void flushUsedRenderTypes(
            MultiBufferSource.BufferSource bufferSource,
            Set<RenderType> usedRenderTypes
    ) {
        ClientButtonAnimationRenderer.flushUsedRenderTypes(bufferSource, usedRenderTypes);
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel clientLevel) {
            ChunkPos chunkPos = event.getChunk().getPos();
            ClientButtonAnimationManager.INSTANCE.onChunkUnload(clientLevel.dimension(), chunkPos.x, chunkPos.z);
            ClientAlarmPulseManager.INSTANCE.onChunkUnload(clientLevel.dimension(), chunkPos.x, chunkPos.z);
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel clientLevel) {
            ClientButtonAnimationManager.INSTANCE.clearDimension(clientLevel.dimension());
            ClientAlarmPulseManager.INSTANCE.clearDimension(clientLevel.dimension());
        }
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        InfinityButtonsConfig.clearSyncedServerConfig();
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientAlarmPulseManager.INSTANCE.clearAll();
    }
}
//?}
