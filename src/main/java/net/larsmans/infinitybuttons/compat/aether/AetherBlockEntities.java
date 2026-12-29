package net.larsmans.infinitybuttons.compat.aether;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for The Aether celestial animated buttons.
 */
public final class AetherBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<AetherCelestialBlockEntity>> CELESTIAL_BUTTON =
            BLOCK_ENTITIES.register("aether_celestial_button", AetherBlockEntities::createCelestialButtonType);

    private AetherBlockEntities() {
    }

    private static BlockEntityType<AetherCelestialBlockEntity> createCelestialButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                AetherCelestialBlockEntity::new,
                AetherBlocks.BLUE_AERCLOUD_BUTTON.get(),
                AetherBlocks.AETHER_ALTAR_BUTTON.get(),
                AetherBlocks.CHEST_MIMIC_BUTTON.get()
        );
    }
}
