package net.larsmans.infinitybuttons.item;

import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
//? if >=1.21.4 {
/*import net.minecraft.core.component.DataComponents;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
//? if >=1.21.4 {
/*import net.minecraft.world.item.equipment.Equippable;
*///?} else {
import net.minecraft.world.item.Equipable;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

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

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer serverPlayer && serverPlayer.getItemBySlot(EquipmentSlot.HEAD).is(this)) {
            InfinityButtonsTriggers.SAFETY_TRIGGER.get().trigger(serverPlayer);
        }
    }
}
