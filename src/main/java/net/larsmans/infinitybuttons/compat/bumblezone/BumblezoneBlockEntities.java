package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for The Bumblezone animated buttons.
 */
public final class BumblezoneBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<BumblezoneAnimatedBlockEntity>> BUMBLEZONE_BUTTON =
            BLOCK_ENTITIES.register("bumblezone_animated_button", BumblezoneBlockEntities::createButtonType);

    private BumblezoneBlockEntities() {
    }

    private static BlockEntityType<BumblezoneAnimatedBlockEntity> createButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                BumblezoneAnimatedBlockEntity::new,
                BumblezoneBlocks.GLISTERING_HONEY_CRYSTAL_BUTTON.get(),
                BumblezoneBlocks.ROYAL_JELLY_BUTTON.get(),
                BumblezoneBlocks.LUMINESCENT_WAX_BUTTON.get()
        );
    }
}
