package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.IBNetwork;
//?}
import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.minecraft.server.level.ServerPlayer;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if neoforge {
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
//?}
//? if neoforge && >=1.21.5 {
/*import net.minecraft.util.TriState;
*///?}
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.common.util.TriState;
//?}
//? if neoforge {
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
//?}

public class IBEvents {
    //? if neoforge {
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown()) {
            return;
        }
        if (shouldBypassCrouchClickOverride(event.getItemStack())) {
            return;
        }
        Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if (InfinityButtonsUtil.crouchClickOverrides(block)) {
            event.setUseBlock(TriState.TRUE);
            event.setUseItem(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        InfinityButtonsConfig.loadServer(IBServices.PLATFORM.getConfigDir());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            IBNetwork.sendConfigSync(player);
        }
    }
    //?}

    public static boolean shouldBypassCrouchClickOverride(ItemStack stack) {
        return IBServices.PLATFORM.isWrench(stack) || stack.is(Items.DEBUG_STICK);
    }
}
