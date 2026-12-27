package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Farmer's Delight interactive kitchenware buttons.
 */
public final class FarmersDelightBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<FarmersDelightKitchenBlockEntity>> KITCHEN_BUTTON =
            BLOCK_ENTITIES.register("farmersdelight_kitchen_button", FarmersDelightBlockEntities::createKitchenButtonType);

    private FarmersDelightBlockEntities() {
    }

    private static BlockEntityType<FarmersDelightKitchenBlockEntity> createKitchenButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                FarmersDelightKitchenBlockEntity::new,
                FarmersDelightBlocks.CUTTING_BOARD_BUTTON.get(),
                FarmersDelightBlocks.SKILLET_BUTTON.get(),
                FarmersDelightBlocks.COOKING_POT_BUTTON.get()
        );
    }
}
