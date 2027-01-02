package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlockEntities;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlockEntities;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlockEntities;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlockEntities;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntities;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlockEntities;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlockEntities;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlockEntities;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlockEntities;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Shared client-only registration helper for all optional compat
 * {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Dispatches loader-neutral callbacks for both NeoForge and Fabric client entrypoints.
 */
public final class CompatBlockEntityRendererRegistry {

    @FunctionalInterface
    public interface RendererRegistrar {
        <T extends BlockEntity> void register(
                BlockEntityType<? extends T> type,
                BlockEntityRendererProvider<T> provider
        );
    }

    @FunctionalInterface
    interface EntryRegistrar {
        <T extends BlockEntity> void register(
                RegistryEntry<BlockEntityType<T>> typeEntry,
                BlockEntityRendererProvider<T> provider
        );
    }

    private CompatBlockEntityRendererRegistry() {
    }

    public static void registerAll(RendererRegistrar registrar) {
        registerAll(IBServices.PLATFORM::isModLoaded, registrar);
    }

    public static void registerAll(Predicate<String> modLoadedPredicate, RendererRegistrar registrar) {
        Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
        Objects.requireNonNull(registrar, "registrar");
        registerAllEntries(
                modLoadedPredicate,
                new EntryRegistrar() {
                    @Override
                    public <T extends BlockEntity> void register(
                            RegistryEntry<BlockEntityType<T>> typeEntry,
                            BlockEntityRendererProvider<T> provider
                    ) {
                        registrar.register(typeEntry.get(), provider);
                    }
                }
        );
    }

    static void registerAllEntries(Predicate<String> modLoadedPredicate, EntryRegistrar registrar) {
        Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
        Objects.requireNonNull(registrar, "registrar");

        if (modLoadedPredicate.test(BopCompat.BOP_MOD_ID)) {
            registrar.register(
                    BopBlockEntities.FANTASY_BUTTON,
                    BopFantasyBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            registrar.register(
                    FarmersDelightBlockEntities.KITCHEN_BUTTON,
                    FarmersDelightKitchenBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            registrar.register(
                    SupplementariesBlockEntities.MECHANISM_BUTTON,
                    SupplementariesMechanismBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(WaystonesCompat.WAYSTONES_MOD_ID)) {
            registrar.register(
                    WaystonesBlockEntities.RUNIC_BUTTON,
                    WaystonesRunicBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            registrar.register(
                    AnotherFurnitureBlockEntities.MECHANISM_BUTTON,
                    AnotherFurnitureMechanismBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            registrar.register(
                    DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON,
                    DeeperDarkerBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(ExposureCompat.EXPOSURE_MOD_ID)) {
            registrar.register(
                    ExposureBlockEntities.OPTICAL_BUTTON,
                    ExposureOpticalBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(AetherCompat.AETHER_MOD_ID)) {
            registrar.register(
                    AetherBlockEntities.CELESTIAL_BUTTON,
                    AetherCelestialBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            registrar.register(
                    FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON,
                    CopperRodBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            registrar.register(
                    AdAstraBlockEntities.AD_ASTRA_BUTTON,
                    AdAstraButtonBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            registrar.register(
                    EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON,
                    EternalStarlightBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            registrar.register(
                    RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON,
                    RegionsUnexploredBiomeBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(BwgCompat.BWG_MOD_ID)) {
            registrar.register(
                    BwgBlockEntities.BWG_ARCANE_BUTTON,
                    BwgArcaneBlockEntityRenderer::new
            );
        }
        if (modLoadedPredicate.test(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            registrar.register(
                    BumblezoneBlockEntities.BUMBLEZONE_BUTTON,
                    BumblezoneBlockEntityRenderer::new
            );
        }
    }
}
