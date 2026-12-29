package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Regions Unexplored animated biome buttons.
 */
public final class RegionsUnexploredBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<RegionsUnexploredBiomeBlockEntity>> REGIONS_UNEXPLORED_BIOME_BUTTON =
            BLOCK_ENTITIES.register(
                    "regions_unexplored_biome_button",
                    RegionsUnexploredBlockEntities::createBiomeButtonType
            );

    private RegionsUnexploredBlockEntities() {
    }

    private static BlockEntityType<RegionsUnexploredBiomeBlockEntity> createBiomeButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                RegionsUnexploredBiomeBlockEntity::new,
                RegionsUnexploredBlocks.ASH_VENT_BUTTON.get(),
                RegionsUnexploredBlocks.BRIMWOOD_MAGMA_BUTTON.get(),
                RegionsUnexploredBlocks.GLOWING_BLUE_BIOSHROOM_BUTTON.get(),
                RegionsUnexploredBlocks.GLOWING_GREEN_BIOSHROOM_BUTTON.get(),
                RegionsUnexploredBlocks.GLOWING_PINK_BIOSHROOM_BUTTON.get(),
                RegionsUnexploredBlocks.GLOWING_YELLOW_BIOSHROOM_BUTTON.get()
        );
    }
}
