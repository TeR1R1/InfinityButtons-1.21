package net.larsmans.infinitybuttons.compat.exposure;

//? if fabric {
/*import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
*///?}
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

//? if neoforge && >=1.21.4 {
/*import java.util.Set;
*///?}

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
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(
                ExposureOpticalBlockEntity::new,
                ExposureBlocks.CAMERA_SHUTTER_BUTTON.get(),
                ExposureBlocks.LIGHTROOM_PRINT_BUTTON.get(),
                ExposureBlocks.PHOTOGRAPH_FRAME_SECRET_BUTTON.get()
        ).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(
                ExposureOpticalBlockEntity::new,
                Set.of(
                        ExposureBlocks.CAMERA_SHUTTER_BUTTON.get(),
                        ExposureBlocks.LIGHTROOM_PRINT_BUTTON.get(),
                        ExposureBlocks.PHOTOGRAPH_FRAME_SECRET_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                ExposureOpticalBlockEntity::new,
                ExposureBlocks.CAMERA_SHUTTER_BUTTON.get(),
                ExposureBlocks.LIGHTROOM_PRINT_BUTTON.get(),
                ExposureBlocks.PHOTOGRAPH_FRAME_SECRET_BUTTON.get()
        ).build(null);
        //?}
    }
}
