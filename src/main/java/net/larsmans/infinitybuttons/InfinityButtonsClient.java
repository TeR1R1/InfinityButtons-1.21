package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesClientCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.particle.DiamondSparkleParticle;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID, value = Dist.CLIENT)
public class InfinityButtonsClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> BlockRenderLayerHelper.forEachRenderLayerBlock(InfinityButtonsClient::setRenderLayer));
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        if (IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            event.registerBlockEntityRenderer(
                    FarmersDelightBlockEntities.KITCHEN_BUTTON.get(),
                    FarmersDelightKitchenBlockEntityRenderer::new
            );
        }
        if (IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            SupplementariesClientCompat.registerBlockEntityRenderers(event);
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
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        InfinityButtonsConfig.clearSyncedServerConfig();
    }
}
//?}
