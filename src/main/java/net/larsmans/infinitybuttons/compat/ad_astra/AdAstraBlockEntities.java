package net.larsmans.infinitybuttons.compat.ad_astra;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Conditional BlockEntityType registrations for Ad Astra animated airlock console and glowing pillar buttons.
 */
public final class AdAstraBlockEntities {

    public static final IBRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            IBRegistry.create(Registries.BLOCK_ENTITY_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<BlockEntityType<AdAstraButtonBlockEntity>> AD_ASTRA_BUTTON =
            BLOCK_ENTITIES.register("ad_astra_button", AdAstraBlockEntities::createButtonType);

    private AdAstraBlockEntities() {
    }

    private static BlockEntityType<AdAstraButtonBlockEntity> createButtonType() {
        return IBRegistrationHelpers.createBlockEntityType(
                AdAstraButtonBlockEntity::new,
                AdAstraBlocks.DESH_AIRLOCK_CONSOLE_BUTTON.get(),
                AdAstraBlocks.OSTRUM_AIRLOCK_CONSOLE_BUTTON.get(),
                AdAstraBlocks.CALORITE_AIRLOCK_CONSOLE_BUTTON.get(),
                AdAstraBlocks.IRON_AIRLOCK_CONSOLE_BUTTON.get(),
                AdAstraBlocks.GLOWING_DESH_PILLAR_BUTTON.get(),
                AdAstraBlocks.GLOWING_OSTRUM_PILLAR_BUTTON.get(),
                AdAstraBlocks.GLOWING_CALORITE_PILLAR_BUTTON.get()
        );
    }
}
