package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Biomes O' Plenty fantasy biome buttons.
 */
public final class BopBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<BopFantasyBlockEntity>> FANTASY_BUTTON =
            BLOCK_ENTITIES.register("bop_fantasy_button", BopBlockEntities::createFantasyButtonType);

    private BopBlockEntities() {
    }

    private static BlockEntityType<BopFantasyBlockEntity> createFantasyButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                BopFantasyBlockEntity::new,
                BopBlocks.GLOWSHROOM_BUTTON.get(),
                BopBlocks.ROSE_QUARTZ_BUTTON.get(),
                BopBlocks.FLESH_BUTTON.get(),
                BopBlocks.BRIMSTONE_FUMAROLE_BUTTON.get()
        );
    }
}
