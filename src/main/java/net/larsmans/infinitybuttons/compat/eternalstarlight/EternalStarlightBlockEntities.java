package net.larsmans.infinitybuttons.compat.eternalstarlight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Eternal Starlight animated buttons.
 */
public final class EternalStarlightBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<EternalStarlightBlockEntity>> ETERNAL_STARLIGHT_BUTTON =
            BLOCK_ENTITIES.register(
                    "eternal_starlight_button",
                    EternalStarlightBlockEntities::createEternalStarlightButtonType
            );

    private EternalStarlightBlockEntities() {
    }

    private static BlockEntityType<EternalStarlightBlockEntity> createEternalStarlightButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                EternalStarlightBlockEntity::new,
                EternalStarlightBlocks.BLUE_STARLIGHT_CRYSTAL_BUTTON.get(),
                EternalStarlightBlocks.RED_STARLIGHT_CRYSTAL_BUTTON.get(),
                EternalStarlightBlocks.ECLIPSE_CORE_BUTTON.get(),
                EternalStarlightBlocks.BLAZING_STARCORE_BUTTON.get()
        );
    }
}
