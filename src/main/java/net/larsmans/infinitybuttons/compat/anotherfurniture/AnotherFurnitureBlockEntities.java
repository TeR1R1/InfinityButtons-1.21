package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Registers the {@link BlockEntityType} used by the Another Furniture interactive mechanism button
 * ({@link ServiceBellButton}).
 */
public final class AnotherFurnitureBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<AnotherFurnitureMechanismBlockEntity>> MECHANISM_BUTTON =
            BLOCK_ENTITIES.register(
                    "another_furniture_mechanism_button",
                    AnotherFurnitureBlockEntities::createMechanismBlockEntityType
            );

    private AnotherFurnitureBlockEntities() {
    }

    private static BlockEntityType<AnotherFurnitureMechanismBlockEntity> createMechanismBlockEntityType() {
        return IBRegistrationHelpers.createBlockEntityType(
                AnotherFurnitureMechanismBlockEntity::new,
                AnotherFurnitureBlocks.SERVICE_BELL_BUTTON.get()
        );
    }
}
