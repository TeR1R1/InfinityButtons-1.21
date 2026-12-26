package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.AlarmPayload;
import net.larsmans.infinitybuttons.network.ClientPayloadHandler;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.larsmans.infinitybuttons.network.OpenLetterScreenPayload;
import net.larsmans.infinitybuttons.particle.DiamondSparkleParticle;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

public class InfinityButtonsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerClientNetworking();
        registerParticleFactories();
        registerBlockRenderLayers();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                InfinityButtonsConfig.clearSyncedServerConfig()
        );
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
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (block instanceof SafeEmergencyButton) {
                BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
            } else if (isCutoutBlock(block)) {
                BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
            }
        }
        if (IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)) {
            for (RegistryEntry<? extends Block> entry : MyNethersDelightBlocks.BLOCKS.getEntries()) {
                Block block = entry.get();
                if (isCutoutBlock(block)) {
                    BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
                }
            }
        }
    }

    private static boolean isCutoutBlock(Block block) {
        return block instanceof EmergencyButton
                || block instanceof ConsoleButton
                || block instanceof LampButton
                || block instanceof LetterButton
                || block instanceof LanternButton
                || block instanceof TorchButton
                || block instanceof RedstoneTorchButton
                || block instanceof DoorbellButton;
    }
}
*///?}
