package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Exposure optical-mechanical buttons.
 */
public final class ExposureBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<ExposureOpticalBlockEntity>> OPTICAL_BUTTON =
            BLOCK_ENTITIES.register("exposure_optical_button", ExposureBlockEntities::createOpticalButtonType);

    private ExposureBlockEntities() {
    }

    private static BlockEntityType<ExposureOpticalBlockEntity> createOpticalButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                ExposureOpticalBlockEntity::new,
                ExposureBlocks.LIGHTROOM_PRINT_BUTTON.get()
        );
    }
}
