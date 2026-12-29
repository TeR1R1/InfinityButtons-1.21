package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Deeper and Darker interactive sculk mechanisms.
 */
public final class DeeperDarkerBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<DeeperDarkerBlockEntity>> DEEPER_DARKER_BUTTON =
            BLOCK_ENTITIES.register("deeperdarker_button", DeeperDarkerBlockEntities::createButtonType);

    private DeeperDarkerBlockEntities() {
    }

    private static BlockEntityType<DeeperDarkerBlockEntity> createButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                DeeperDarkerBlockEntity::new,
                DeeperDarkerBlocks.SCULK_JAW_BUTTON.get(),
                DeeperDarkerBlocks.SCULK_TRANSMITTER_BUTTON.get(),
                DeeperDarkerBlocks.POROUS_SCULK_GLEAM_BUTTON.get(),
                DeeperDarkerBlocks.ANCIENT_VASE_BUTTON.get()
        );
    }
}
