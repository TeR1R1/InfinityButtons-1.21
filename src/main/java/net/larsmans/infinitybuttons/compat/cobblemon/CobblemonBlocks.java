package net.larsmans.infinitybuttons.compat.cobblemon;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class CobblemonBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(CobblemonCompat.COBBLEMON_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> COBBLEMON_HEALING_MACHINE_SECRET_BUTTON = FACTORY.registerSecretButton(
            CobblemonSecretButton.Variant.HEALING_MACHINE,
            MapColor.METAL,
            SoundType.METAL,
            2.5f,
            CobblemonSecretButton::new
    );

    public static final RegistryEntry<Block> COBBLEMON_FOSSIL_ANALYZER_SECRET_BUTTON = FACTORY.registerSecretButton(
            CobblemonSecretButton.Variant.FOSSIL_ANALYZER,
            MapColor.METAL,
            SoundType.METAL,
            2.5f,
            CobblemonSecretButton::new
    );

    public static final RegistryEntry<Block> COBBLEMON_MONITOR_SECRET_BUTTON = FACTORY.registerSecretButton(
            CobblemonSecretButton.Variant.MONITOR,
            MapColor.METAL,
            SoundType.METAL,
            2.0f,
            CobblemonSecretButton::new
    );

    public static final RegistryEntry<Block> COBBLEMON_DISPLAY_CASE_SECRET_BUTTON = FACTORY.registerSecretButton(
            CobblemonSecretButton.Variant.DISPLAY_CASE,
            MapColor.STONE,
            SoundType.GLASS,
            2.0f,
            CobblemonSecretButton::new
    );

    public static final RegistryEntry<Block> COBBLEMON_GILDED_CHEST_SECRET_BUTTON = FACTORY.registerSecretButton(
            CobblemonSecretButton.Variant.GILDED_CHEST,
            MapColor.GOLD,
            SoundType.METAL,
            2.5f,
            CobblemonSecretButton::new
    );

    private CobblemonBlocks() {
    }
}
