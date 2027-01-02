package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.CompatBlockEntityRendererRegistry;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.AlarmPayload;
import net.larsmans.infinitybuttons.network.ClientPayloadHandler;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.larsmans.infinitybuttons.network.OpenLetterScreenPayload;
import net.larsmans.infinitybuttons.particle.DiamondSparkleParticle;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.ChunkPos;

import java.util.Set;

public class InfinityButtonsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerClientNetworking();
        registerParticleFactories();
        registerBlockRenderLayers();
        registerBlockEntityRenderers();
        ClientParticleHelper.registerParticleScaler();
        registerAnimationLifecycle();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            InfinityButtonsConfig.clearSyncedServerConfig();
            ClientButtonAnimationManager.INSTANCE.clearAll();
            ClientAlarmPulseManager.INSTANCE.clearAll();
        });
    }

    private static void registerAnimationLifecycle() {
        ClientButtonAnimationRenderer.registerChunkSectionSync();
        ClientTickEvents.END_CLIENT_TICK.register(client ->
                ClientButtonAnimationRenderer.onClientTick(client.level)
        );
        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
            ChunkPos chunkPos = chunk.getPos();
            ClientButtonAnimationManager.INSTANCE.onChunkUnload(world.dimension(), chunkPos.x, chunkPos.z);
            ClientAlarmPulseManager.INSTANCE.onChunkUnload(world.dimension(), chunkPos.x, chunkPos.z);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
            Set<RenderType> usedRenderTypes = ClientButtonAnimationRenderer.renderOpaque(
                    context.world(),
                    context.matrixStack(),
                    context.consumers(),
                    context.camera(),
                    partialTick
            );
            ClientButtonAnimationRenderer.flushUsedRenderTypes(context.consumers(), usedRenderTypes);
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
            Set<RenderType> usedRenderTypes = ClientButtonAnimationRenderer.renderTranslucent(
                    context.world(),
                    context.matrixStack(),
                    context.consumers(),
                    context.camera(),
                    partialTick
            );
            ClientButtonAnimationRenderer.flushUsedRenderTypes(context.consumers(), usedRenderTypes);
        });
    }

    private static void registerBlockEntityRenderers() {
        CompatBlockEntityRendererRegistry.registerAll(BlockEntityRenderers::register);
    }

    private static void registerClientNetworking() {
        ClientPlayNetworking.registerGlobalReceiver(OpenLetterScreenPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientPayloadHandler.handleOpenLetterScreen(payload))
        );
        ClientPlayNetworking.registerGlobalReceiver(AlarmPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientPayloadHandler.handleAlarm(payload))
        );
        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientPayloadHandler.handleConfigSync(payload))
        );
    }

    private static void registerParticleFactories() {
        ParticleFactoryRegistry.getInstance().register(
                InfinityButtonsParticleTypes.DIAMOND_SPARKLE.get(),
                DiamondSparkleParticle.Factory::new
        );
    }

    private static void registerBlockRenderLayers() {
        BlockRenderLayerHelper.forEachRenderLayerBlock((block, layer) -> {
            RenderType renderType = layer == BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                    ? RenderType.translucent()
                    : RenderType.cutout();
            BlockRenderLayerMap.INSTANCE.putBlock(block, renderType);
        });
    }
}
*///?}
