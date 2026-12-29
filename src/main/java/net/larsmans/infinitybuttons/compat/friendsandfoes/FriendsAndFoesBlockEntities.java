package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Friends&amp;Foes oxidized lightning rod buttons.
 */
public final class FriendsAndFoesBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<CopperRodBlockEntity>> COPPER_ROD_BUTTON =
            BLOCK_ENTITIES.register("friendsandfoes_copper_rod_button", FriendsAndFoesBlockEntities::createCopperRodButtonType);

    private FriendsAndFoesBlockEntities() {
    }

    private static BlockEntityType<CopperRodBlockEntity> createCopperRodButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                CopperRodBlockEntity::new,
                FriendsAndFoesBlocks.EXPOSED_LIGHTNING_ROD_BUTTON.get(),
                FriendsAndFoesBlocks.WEATHERED_LIGHTNING_ROD_BUTTON.get(),
                FriendsAndFoesBlocks.OXIDIZED_LIGHTNING_ROD_BUTTON.get()
        );
    }
}
