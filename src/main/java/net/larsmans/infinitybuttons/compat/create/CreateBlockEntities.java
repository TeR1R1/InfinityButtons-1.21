package net.larsmans.infinitybuttons.compat.create;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Create mechanical interactive buttons.
 */
public final class CreateBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<CreateMechanicalBlockEntity>> MECHANICAL_BUTTON =
            BLOCK_ENTITIES.register("create_mechanical_button", CreateBlockEntities::createMechanicalButtonType);

    private CreateBlockEntities() {
    }

    private static BlockEntityType<CreateMechanicalBlockEntity> createMechanicalButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                CreateMechanicalBlockEntity::new,
                CreateBlocks.BRASS_VALVE_BUTTON.get(),
                CreateBlocks.COPPER_PRESSURE_VALVE_BUTTON.get(),
                CreateBlocks.ANDESITE_MECHANICAL_BUTTON.get()
        );
    }
}
