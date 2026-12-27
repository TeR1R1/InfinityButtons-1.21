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
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureClientCompat;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.chipped.ChippedBlockEntities;
import net.larsmans.infinitybuttons.compat.chipped.ChippedCompat;
import net.larsmans.infinitybuttons.compat.chipped.client.ChippedWorkbenchBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.client.CreateClientCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureClientCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesClientCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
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
import net.minecraft.world.level.ChunkPos;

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
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
            ClientButtonAnimationRenderer.render(
                    context.world(),
                    context.matrixStack(),
                    context.consumers(),
                    context.camera(),
                    partialTick
            );
        });
    }

    private static void registerBlockEntityRenderers() {
        if (IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            BlockEntityRenderers.register(
                    BopBlockEntities.FANTASY_BUTTON.get(),
                    BopFantasyBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(CreateCompat.CREATE_MOD_ID)) {
            CreateClientCompat.registerBlockEntityRenderers();
        }
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            BlockEntityRenderers.register(
                    FarmersDelightBlockEntities.KITCHEN_BUTTON.get(),
                    FarmersDelightKitchenBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesClientCompat.registerBlockEntityRenderers();
        }
        if (IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            BlockEntityRenderers.register(
                    WaystonesBlockEntities.RUNIC_BUTTON.get(),
                    WaystonesRunicBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(ChippedCompat.CHIPPED_MOD_ID)) {
            BlockEntityRenderers.register(
                    ChippedBlockEntities.WORKBENCH_BUTTON.get(),
                    ChippedWorkbenchBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            AnotherFurnitureClientCompat.registerBlockEntityRenderers();
        }
        if (IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            BlockEntityRenderers.register(
                    DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.get(),
                    DeeperDarkerBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            ExposureClientCompat.registerBlockEntityRenderers();
        }
        if (IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            BlockEntityRenderers.register(
                    AetherBlockEntities.CELESTIAL_BUTTON.get(),
                    AetherCelestialBlockEntityRenderer::new
            );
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
