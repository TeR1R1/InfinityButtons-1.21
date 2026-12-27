package net.larsmans.infinitybuttons.compat.anotherfurniture;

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
 * Registers the {@link BlockEntityType} shared by Another Furniture interactive mechanism buttons
 * ({@link ServiceBellButton}, {@link GrandfatherClockButton}, {@link LampPullButton}, and {@link CurtainButton}).
 */
public final class AnotherFurnitureBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<AnotherFurnitureMechanismBlockEntity>> MECHANISM_BUTTON =
            BLOCK_ENTITIES.register(
                    "another_furniture_mechanism_button",
                    AnotherFurnitureBlockEntities::createMechanismBlockEntityType
            );

    private AnotherFurnitureBlockEntities() {
    }

    private static BlockEntityType<AnotherFurnitureMechanismBlockEntity> createMechanismBlockEntityType() {
        Block[] validBlocks = new Block[]{
            AnotherFurnitureBlocks.SERVICE_BELL_BUTTON.get(),
            AnotherFurnitureBlocks.GRANDFATHER_CLOCK_BUTTON.get(),
            AnotherFurnitureBlocks.LAMP_PULL_BUTTON.get(),
            AnotherFurnitureBlocks.CURTAIN_BUTTON.get()
        };
        //? if fabric {
        /*return FabricBlockEntityTypeBuilder.create(AnotherFurnitureMechanismBlockEntity::new, validBlocks).build();
        *///?} else if >=1.21.4 {
        /*return new BlockEntityType<>(AnotherFurnitureMechanismBlockEntity::new, Set.of(validBlocks));
        *///?} else {
        return BlockEntityType.Builder.of(AnotherFurnitureMechanismBlockEntity::new, validBlocks).build(null);
        //?}
    }
}
