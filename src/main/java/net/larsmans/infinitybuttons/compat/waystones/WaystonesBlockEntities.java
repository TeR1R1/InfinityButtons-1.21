package net.larsmans.infinitybuttons.compat.waystones;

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
 * Conditional BlockEntityType registrations for Waystones arcane runic buttons.
 */
public final class WaystonesBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<WaystonesRunicBlockEntity>> RUNIC_BUTTON =
            BLOCK_ENTITIES.register("waystones_runic_button", WaystonesBlockEntities::createRunicButtonType);

    private WaystonesBlockEntities() {
    }

    private static BlockEntityType<WaystonesRunicBlockEntity> createRunicButtonType() {
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(
                WaystonesRunicBlockEntity::new,
                WaystonesBlocks.WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.DEEPSLATE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.BLACKSTONE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.END_STONE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.WARP_PLATE_LOCK_BUTTON.get(),
                WaystonesBlocks.SHARESTONE_RESONANCE_BUTTON.get(),
                WaystonesBlocks.PORTSTONE_RESONANCE_BUTTON.get()
        ).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(
                WaystonesRunicBlockEntity::new,
                Set.of(
                        WaystonesBlocks.WAYSTONE_RUNIC_BUTTON.get(),
                        WaystonesBlocks.DEEPSLATE_WAYSTONE_RUNIC_BUTTON.get(),
                        WaystonesBlocks.BLACKSTONE_WAYSTONE_RUNIC_BUTTON.get(),
                        WaystonesBlocks.END_STONE_WAYSTONE_RUNIC_BUTTON.get(),
                        WaystonesBlocks.WARP_PLATE_LOCK_BUTTON.get(),
                        WaystonesBlocks.SHARESTONE_RESONANCE_BUTTON.get(),
                        WaystonesBlocks.PORTSTONE_RESONANCE_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                WaystonesRunicBlockEntity::new,
                WaystonesBlocks.WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.DEEPSLATE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.BLACKSTONE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.END_STONE_WAYSTONE_RUNIC_BUTTON.get(),
                WaystonesBlocks.WARP_PLATE_LOCK_BUTTON.get(),
                WaystonesBlocks.SHARESTONE_RESONANCE_BUTTON.get(),
                WaystonesBlocks.PORTSTONE_RESONANCE_BUTTON.get()
        ).build(null);
        //?}
    }
}
