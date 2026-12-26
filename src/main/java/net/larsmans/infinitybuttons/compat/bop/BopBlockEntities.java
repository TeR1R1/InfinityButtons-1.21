package net.larsmans.infinitybuttons.compat.bop;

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
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(
                BopFantasyBlockEntity::new,
                BopBlocks.GLOWSHROOM_BUTTON.get(),
                BopBlocks.ROSE_QUARTZ_BUTTON.get(),
                BopBlocks.FLESH_BUTTON.get(),
                BopBlocks.BRIMSTONE_FUMAROLE_BUTTON.get()
        ).build();
        *///?} elif >=1.21.4 {
        /*return new BlockEntityType<>(
                BopFantasyBlockEntity::new,
                Set.of(
                        BopBlocks.GLOWSHROOM_BUTTON.get(),
                        BopBlocks.ROSE_QUARTZ_BUTTON.get(),
                        BopBlocks.FLESH_BUTTON.get(),
                        BopBlocks.BRIMSTONE_FUMAROLE_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                BopFantasyBlockEntity::new,
                BopBlocks.GLOWSHROOM_BUTTON.get(),
                BopBlocks.ROSE_QUARTZ_BUTTON.get(),
                BopBlocks.FLESH_BUTTON.get(),
                BopBlocks.BRIMSTONE_FUMAROLE_BUTTON.get()
        ).build(null);
        //?}
    }
}
