package net.larsmans.infinitybuttons.item;

import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
//? if >=1.21.5 {
/*import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
*///?}
//? if >=1.21.4 {
/*import net.minecraft.core.component.DataComponents;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
//? if >=1.21.5 {
/*import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
*///?}
//? if >=1.21.4 {
/*import net.minecraft.world.item.equipment.Equippable;
*///?} else {
import net.minecraft.world.item.Equipable;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if <1.21.5 {
import net.minecraft.world.level.Level;
//?}
import net.minecraft.world.level.block.Block;
//? if >=1.21.5 {
/*import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
*///?}

//? if >=1.21.4 {
/*public class SafeEmergencyButtonItem extends BlockItem {
    public SafeEmergencyButtonItem(Block block, Item.Properties properties) {
        super(block, properties.component(
                DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD).setSwappable(false).build()
        ));
    }
*///?} else {
public class SafeEmergencyButtonItem extends BlockItem implements Equipable {
    public SafeEmergencyButtonItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }
//?}

    //? if >=1.21.5 {
    /*@Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (entity instanceof ServerPlayer serverPlayer && serverPlayer.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            InfinityButtonsTriggers.SAFETY_TRIGGER.get().trigger(serverPlayer);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        if (this.getBlock() instanceof HoverTextBlock hoverTextBlock) {
            List<Component> lines = new ArrayList<>();
            hoverTextBlock.appendHoverText(stack, context, lines, flag);
            lines.forEach(tooltipAdder);
        }
    }
    *///?} else {
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer serverPlayer && serverPlayer.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            InfinityButtonsTriggers.SAFETY_TRIGGER.get().trigger(serverPlayer);
        }
    }
    //?}
}
