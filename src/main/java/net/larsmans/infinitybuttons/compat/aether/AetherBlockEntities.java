package net.larsmans.infinitybuttons.compat.aether;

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
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(
                AetherCelestialBlockEntity::new,
                AetherBlocks.BLUE_AERCLOUD_BUTTON.get(),
                AetherBlocks.AETHER_ALTAR_BUTTON.get(),
                AetherBlocks.CHEST_MIMIC_BUTTON.get()
        ).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(
                AetherCelestialBlockEntity::new,
                Set.of(
                        AetherBlocks.BLUE_AERCLOUD_BUTTON.get(),
                        AetherBlocks.AETHER_ALTAR_BUTTON.get(),
                        AetherBlocks.CHEST_MIMIC_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                AetherCelestialBlockEntity::new,
                AetherBlocks.BLUE_AERCLOUD_BUTTON.get(),
                AetherBlocks.AETHER_ALTAR_BUTTON.get(),
                AetherBlocks.CHEST_MIMIC_BUTTON.get()
        ).build(null);
        //?}
    }
}
