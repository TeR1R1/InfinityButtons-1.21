package net.larsmans.infinitybuttons.compat.chipped;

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
 * Conditional BlockEntityType registrations for Chipped interactive workbench buttons.
 */
public final class ChippedBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<ChippedWorkbenchBlockEntity>> WORKBENCH_BUTTON =
            BLOCK_ENTITIES.register("chipped_workbench_button", ChippedBlockEntities::createWorkbenchButtonType);

    private ChippedBlockEntities() {
    }

    private static BlockEntityType<ChippedWorkbenchBlockEntity> createWorkbenchButtonType() {
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(
                ChippedWorkbenchBlockEntity::new,
                ChippedBlocks.ALCHEMY_BENCH_BUTTON.get(),
                ChippedBlocks.BOTANIST_WORKBENCH_BUTTON.get(),
                ChippedBlocks.CARPENTERS_TABLE_BUTTON.get(),
                ChippedBlocks.GLASSBLOWER_BUTTON.get(),
                ChippedBlocks.LOOM_TABLE_BUTTON.get(),
                ChippedBlocks.MASON_TABLE_BUTTON.get(),
                ChippedBlocks.TINKERING_TABLE_BUTTON.get()
        ).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(
                ChippedWorkbenchBlockEntity::new,
                Set.of(
                        ChippedBlocks.ALCHEMY_BENCH_BUTTON.get(),
                        ChippedBlocks.BOTANIST_WORKBENCH_BUTTON.get(),
                        ChippedBlocks.CARPENTERS_TABLE_BUTTON.get(),
                        ChippedBlocks.GLASSBLOWER_BUTTON.get(),
                        ChippedBlocks.LOOM_TABLE_BUTTON.get(),
                        ChippedBlocks.MASON_TABLE_BUTTON.get(),
                        ChippedBlocks.TINKERING_TABLE_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                ChippedWorkbenchBlockEntity::new,
                ChippedBlocks.ALCHEMY_BENCH_BUTTON.get(),
                ChippedBlocks.BOTANIST_WORKBENCH_BUTTON.get(),
                ChippedBlocks.CARPENTERS_TABLE_BUTTON.get(),
                ChippedBlocks.GLASSBLOWER_BUTTON.get(),
                ChippedBlocks.LOOM_TABLE_BUTTON.get(),
                ChippedBlocks.MASON_TABLE_BUTTON.get(),
                ChippedBlocks.TINKERING_TABLE_BUTTON.get()
        ).build(null);
        //?}
    }
}
