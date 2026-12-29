package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.4 {
/*import net.minecraft.core.component.DataComponents;
*///?}
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
//? if >=1.21.4 {
/*import net.minecraft.world.item.equipment.Equippable;
*///?} else {
import net.minecraft.world.item.Equipable;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class SafeEmergencyButtonGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void safeEmergencyButtonEquipSlotAndInventory(GameTestHelper helper) {
        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        int safeButtonCount = 0;

        for (RegistryEntry<? extends Item> holder : InfinityButtonsItems.ITEMS.getEntries()) {
            if (holder.get() instanceof SafeEmergencyButtonItem item) {
                safeButtonCount++;
                ItemStack stack = new ItemStack(item, 4);
                //? if >=1.21.4 {
                /*Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
                if (equippable == null || equippable.slot() != EquipmentSlot.HEAD) {
                    fail(helper, "Expected Equippable HEAD slot for " + holder.getId());
                    return;
                }
                *///?} else {
                Equipable equipable = Equipable.get(stack);
                if (equipable == null || equipable.getEquipmentSlot() != EquipmentSlot.HEAD) {
                    fail(helper, "Expected Equipable HEAD slot for " + holder.getId());
                    return;
                }
                //?}
                if (player.getEquipmentSlotForItem(stack) != EquipmentSlot.HEAD) {
                    fail(helper, "Expected LivingEntity.getEquipmentSlotForItem == HEAD for " + holder.getId());
                    return;
                }
                //? if neoforge {
                if (!stack.canEquip(EquipmentSlot.HEAD, player)) {
                    fail(helper, "Expected canEquip(HEAD) == true for " + holder.getId());
                    return;
                }
                if (stack.canEquip(EquipmentSlot.CHEST, player)) {
                    fail(helper, "Expected canEquip(CHEST) == false for " + holder.getId());
                    return;
                }
                //?}
            }
        }

        if (safeButtonCount == 0) {
            fail(helper, "No SafeEmergencyButtonItem variants were registered");
            return;
        }

        Slot headSlot = player.inventoryMenu.getSlot(InventoryMenu.ARMOR_SLOT_START);
        ItemStack stackedButton = new ItemStack(InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get(), 4);
        if (!headSlot.mayPlace(stackedButton)) {
            fail(helper, "Player inventory head slot rejected SafeEmergencyButtonItem");
            return;
        }
        if (headSlot.getMaxStackSize() != 1) {
            fail(helper, "Expected player inventory head slot max stack size 1, got " + headSlot.getMaxStackSize());
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void safeEmergencyButtonDispenseEquip(GameTestHelper helper) {
        BlockPos dispenserPos = new BlockPos(1, 1, 2);
        BlockPos targetPos = new BlockPos(1, 1, 1);
        BlockPos powerPos = new BlockPos(2, 1, 2);

        helper.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.NORTH));
        //? if >=1.21.5 {
        /*DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos, DispenserBlockEntity.class);
        *///?} else {
        DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos);
        //?}
        Item safeButtonItem = InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().asItem();
        dispenser.setItem(0, new ItemStack(safeButtonItem, 2));

        ArmorStand armorStand = helper.spawn(EntityType.ARMOR_STAND, targetPos);
        helper.setBlock(powerPos, Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(5, () -> {
            ItemStack headStack = armorStand.getItemBySlot(EquipmentSlot.HEAD);
            if (!headStack.is(safeButtonItem) || headStack.getCount() != 1) {
                fail(helper, "Expected ArmorStand to wear 1 SafeEmergencyButtonItem on head, got " + headStack);
                return;
            }
            ItemStack remaining = dispenser.getItem(0);
            if (!remaining.is(safeButtonItem) || remaining.getCount() != 1) {
                fail(helper, "Expected dispenser to retain 1 SafeEmergencyButtonItem after splitting stack, got " + remaining);
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void safeEmergencyButtonDispenseDoesNotOverwriteOccupiedHeadSlot(GameTestHelper helper) {
        BlockPos dispenserPos = new BlockPos(1, 1, 2);
        BlockPos targetPos = new BlockPos(1, 1, 1);
        BlockPos powerPos = new BlockPos(2, 1, 2);

        helper.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.NORTH));
        //? if >=1.21.5 {
        /*DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos, DispenserBlockEntity.class);
        *///?} else {
        DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos);
        //?}
        Item safeButtonItem = InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().asItem();
        dispenser.setItem(0, new ItemStack(safeButtonItem, 1));

        ArmorStand armorStand = helper.spawn(EntityType.ARMOR_STAND, targetPos);
        armorStand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        helper.setBlock(powerPos, Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(5, () -> {
            ItemStack headStack = armorStand.getItemBySlot(EquipmentSlot.HEAD);
            if (!headStack.is(Items.IRON_HELMET)) {
                fail(helper, "Expected ArmorStand occupied head slot (IRON_HELMET) not to be overwritten, got " + headStack);
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void safeEmergencyButtonAdvancementUnlock(GameTestHelper helper) {
        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "safety_button");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }

        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement should not be granted before equipping SafeEmergencyButtonItem");
            return;
        }

        ItemStack headButton = new ItemStack(InfinityButtonsBlocks.FANCY_SAFE_EMERGENCY_BUTTON.get());
        player.setItemSlot(EquipmentSlot.HEAD, headButton);
        //? if >=1.21.5 {
        /*headButton.inventoryTick(helper.getLevel(), player, EquipmentSlot.HEAD);
        *///?} else {
        headButton.inventoryTick(helper.getLevel(), player, EquipmentSlot.HEAD.getIndex(), false);
        //?}

        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected SAFETY_TRIGGER to grant advancement " + advancementId);
            return;
        }

        helper.succeed();
    }

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
