package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Oh The Biomes We've Gone animated buttons.
 */
public final class BwgBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<BwgArcaneBlockEntity>> BWG_ARCANE_BUTTON =
            BLOCK_ENTITIES.register(
                    "bwg_arcane_button",
                    BwgBlockEntities::createBwgArcaneButtonType
            );

    private BwgBlockEntities() {
    }

    private static BlockEntityType<BwgArcaneBlockEntity> createBwgArcaneButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                BwgArcaneBlockEntity::new,
                BwgBlocks.BLUE_ENCHANTED_IMBUED_BUTTON.get(),
                BwgBlocks.GREEN_ENCHANTED_IMBUED_BUTTON.get(),
                BwgBlocks.FROSTED_AMBER_BUTTON.get()
        );
    }
}
