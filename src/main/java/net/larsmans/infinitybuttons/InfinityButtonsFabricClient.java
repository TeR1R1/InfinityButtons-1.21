package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesClientCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.AlarmPayload;
import net.larsmans.infinitybuttons.network.ClientPayloadHandler;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.larsmans.infinitybuttons.network.OpenLetterScreenPayload;
import net.larsmans.infinitybuttons.particle.DiamondSparkleParticle;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class InfinityButtonsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerClientNetworking();
        registerParticleFactories();
        registerBlockRenderLayers();
        registerBlockEntityRenderers();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                InfinityButtonsConfig.clearSyncedServerConfig()
        );
    }

    private static void registerBlockEntityRenderers() {
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            BlockEntityRenderers.register(
                    FarmersDelightBlockEntities.KITCHEN_BUTTON.get(),
                    FarmersDelightKitchenBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesClientCompat.registerBlockEntityRenderers();
        }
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
