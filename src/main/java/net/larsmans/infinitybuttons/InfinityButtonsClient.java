package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.CompatBlockEntityRendererRegistry;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightForestClientCompat;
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
        CompatBlockEntityRendererRegistry.registerAll(event::registerBlockEntityRenderer);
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
