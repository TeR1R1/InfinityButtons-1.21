package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.core.CompatModuleRegistrar;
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
        CompatModuleRegistrar.registerAll();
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
