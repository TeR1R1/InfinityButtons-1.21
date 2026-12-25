package net.larsmans.infinitybuttons;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
//? if >=1.21.5 {
/*import net.minecraft.util.TriState;
*///?} else {
import net.neoforged.neoforge.common.util.TriState;
//?}
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class IBEvents {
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

    public static boolean shouldBypassCrouchClickOverride(ItemStack stack) {
        return stack.is(Tags.Items.TOOLS_WRENCH) || stack.is(Items.DEBUG_STICK);
    }
}
