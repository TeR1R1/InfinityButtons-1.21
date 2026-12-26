package net.larsmans.infinitybuttons.compat.supplementaries;

//? if fabric {
/*import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
*///?}
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

//? if neoforge && >=1.21.4 {
/*import java.util.Set;
*///?}

/**
 * Registers the {@link BlockEntityType} shared by Supplementaries decorative mechanism buttons
 * ({@link FaucetButton}, {@link CrankButton}, and {@link HourglassButton}).
 */
public final class SupplementariesBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<SupplementariesMechanismBlockEntity>> MECHANISM_BUTTON =
            BLOCK_ENTITIES.register(
                    "supplementaries_mechanism_button",
                    SupplementariesBlockEntities::createMechanismBlockEntityType
            );

    private SupplementariesBlockEntities() {
    }

    private static BlockEntityType<SupplementariesMechanismBlockEntity> createMechanismBlockEntityType() {
        Block[] validBlocks = new Block[]{
            SupplementariesBlocks.FAUCET_BUTTON.get(),
            SupplementariesBlocks.CRANK_BUTTON.get(),
            SupplementariesBlocks.HOURGLASS_BUTTON.get()
        };
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(SupplementariesMechanismBlockEntity::new, validBlocks).build();
        *///?} else if >=1.21.4 {
        /*return new BlockEntityType<>(SupplementariesMechanismBlockEntity::new, Set.of(validBlocks));
        *///?} else {
        return BlockEntityType.Builder.of(SupplementariesMechanismBlockEntity::new, validBlocks).build(null);
        //?}
    }
}
