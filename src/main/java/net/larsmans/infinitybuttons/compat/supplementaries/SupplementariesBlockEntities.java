package net.larsmans.infinitybuttons.compat.supplementaries;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Registers the {@link BlockEntityType} shared by Supplementaries decorative mechanism buttons
 * ({@link FaucetButton}, {@link CrankButton}, and {@link HourglassButton}).
 */
public final class SupplementariesBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<SupplementariesMechanismBlockEntity>> MECHANISM_BUTTON =
            BLOCK_ENTITIES.register(
                    "supplementaries_mechanism_button",
                    SupplementariesBlockEntities::createMechanismBlockEntityType
            );

    private SupplementariesBlockEntities() {
    }

    private static BlockEntityType<SupplementariesMechanismBlockEntity> createMechanismBlockEntityType() {
        return IBRegistrationHelpers.createBlockEntityType(
                SupplementariesMechanismBlockEntity::new,
                SupplementariesBlocks.FAUCET_BUTTON.get(),
                SupplementariesBlocks.CRANK_BUTTON.get(),
                SupplementariesBlocks.HOURGLASS_BUTTON.get()
        );
    }
}
