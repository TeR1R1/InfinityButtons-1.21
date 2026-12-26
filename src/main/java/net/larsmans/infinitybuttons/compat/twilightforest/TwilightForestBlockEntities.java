package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
//? if >=1.21.4 {
/*import java.util.Set;
*///?}

/**
 * Conditional {@link BlockEntityType} registration for animated Twilight Forest
 * Boss Trophy, Carminite Reactor, and Firefly/Cicada Jar buttons.
 */
public final class TwilightForestBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<TwilightMechanismBlockEntity>> MECHANISM_BUTTON =
            BLOCK_ENTITIES.register("twilightforest_mechanism_button", TwilightForestBlockEntities::createMechanismType);

    private TwilightForestBlockEntities() {
    }

    private static BlockEntityType<TwilightMechanismBlockEntity> createMechanismType() {
        //? if >=1.21.4 {
        /*return new BlockEntityType<>(
                TwilightMechanismBlockEntity::new,
                Set.of(
                        TwilightForestBlocks.NAGA_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.LICH_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.MINOSHROOM_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.HYDRA_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.KNIGHT_PHANTOM_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.UR_GHAST_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.ALPHA_YETI_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.SNOW_QUEEN_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.QUEST_RAM_TROPHY_BUTTON.get(),
                        TwilightForestBlocks.CARMINITE_REACTOR_BUTTON.get(),
                        TwilightForestBlocks.FIREFLY_JAR_BUTTON.get(),
                        TwilightForestBlocks.CICADA_JAR_BUTTON.get()
                )
        );
        *///?} else {
        return BlockEntityType.Builder.of(
                TwilightMechanismBlockEntity::new,
                TwilightForestBlocks.NAGA_TROPHY_BUTTON.get(),
                TwilightForestBlocks.LICH_TROPHY_BUTTON.get(),
                TwilightForestBlocks.MINOSHROOM_TROPHY_BUTTON.get(),
                TwilightForestBlocks.HYDRA_TROPHY_BUTTON.get(),
                TwilightForestBlocks.KNIGHT_PHANTOM_TROPHY_BUTTON.get(),
                TwilightForestBlocks.UR_GHAST_TROPHY_BUTTON.get(),
                TwilightForestBlocks.ALPHA_YETI_TROPHY_BUTTON.get(),
                TwilightForestBlocks.SNOW_QUEEN_TROPHY_BUTTON.get(),
                TwilightForestBlocks.QUEST_RAM_TROPHY_BUTTON.get(),
                TwilightForestBlocks.CARMINITE_REACTOR_BUTTON.get(),
                TwilightForestBlocks.FIREFLY_JAR_BUTTON.get(),
                TwilightForestBlocks.CICADA_JAR_BUTTON.get()
        ).build(null);
        //?}
    }
}
//?}
