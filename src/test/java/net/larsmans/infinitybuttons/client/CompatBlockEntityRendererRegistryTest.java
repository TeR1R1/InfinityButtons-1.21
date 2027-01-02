package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlockEntities;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlockEntities;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlockEntities;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlockEntities;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntities;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlockEntities;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlockEntities;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlockEntities;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlockEntities;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompatBlockEntityRendererRegistryTest {

    private static Map<String, RegistryEntry<? extends BlockEntityType<?>>> expectedOrderedEntries() {
        Map<String, RegistryEntry<? extends BlockEntityType<?>>> ordered = new LinkedHashMap<>();
        ordered.put(BopCompat.BOP_MOD_ID, BopBlockEntities.FANTASY_BUTTON);
        ordered.put(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, FarmersDelightBlockEntities.KITCHEN_BUTTON);
        ordered.put(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, SupplementariesBlockEntities.MECHANISM_BUTTON);
        ordered.put(WaystonesCompat.WAYSTONES_MOD_ID, WaystonesBlockEntities.RUNIC_BUTTON);
        ordered.put(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, AnotherFurnitureBlockEntities.MECHANISM_BUTTON);
        ordered.put(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON);
        ordered.put(ExposureCompat.EXPOSURE_MOD_ID, ExposureBlockEntities.OPTICAL_BUTTON);
        ordered.put(AetherCompat.AETHER_MOD_ID, AetherBlockEntities.CELESTIAL_BUTTON);
        ordered.put(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON);
        ordered.put(AdAstraCompat.AD_ASTRA_MOD_ID, AdAstraBlockEntities.AD_ASTRA_BUTTON);
        ordered.put(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON);
        ordered.put(
                RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID,
                RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON
        );
        ordered.put(BwgCompat.BWG_MOD_ID, BwgBlockEntities.BWG_ARCANE_BUTTON);
        ordered.put(BumblezoneCompat.BUMBLEZONE_MOD_ID, BumblezoneBlockEntities.BUMBLEZONE_BUTTON);
        return ordered;
    }

    @Test
    void testRegistersNothingWhenNoCompatModsAreLoaded() {
        Map<String, RegistryEntry<? extends BlockEntityType<?>>> expected = expectedOrderedEntries();
        List<String> queriedModIds = new ArrayList<>();
        AtomicInteger registeredCount = new AtomicInteger();

        CompatBlockEntityRendererRegistry.RendererRegistrar registrar = new CompatBlockEntityRendererRegistry.RendererRegistrar() {
            @Override
            public <T extends BlockEntity> void register(
                    BlockEntityType<? extends T> type,
                    BlockEntityRendererProvider<T> provider
            ) {
                registeredCount.incrementAndGet();
            }
        };

        CompatBlockEntityRendererRegistry.registerAll(modId -> {
            queriedModIds.add(modId);
            return false;
        }, registrar);

        assertEquals(0, registeredCount.get(), "Expected zero BER registrations when no optional mods are loaded");
        assertEquals(
                new ArrayList<>(expected.keySet()),
                queriedModIds,
                "Expected all 14 compat mod IDs to be checked in exact order"
        );

        CompatBlockEntityRendererRegistry.registerAll(registrar);
        assertEquals(0, registeredCount.get(), "Expected default platform check to register zero BERs in unit tests");
    }

    @Test
    void testRegistersOnlyMatchingModWhenSingleModIsLoaded() {
        Map<String, RegistryEntry<? extends BlockEntityType<?>>> expected = expectedOrderedEntries();
        assertEquals(14, expected.size(), "Expected exactly 14 compat BER entries");

        for (Map.Entry<String, RegistryEntry<? extends BlockEntityType<?>>> target : expected.entrySet()) {
            String targetModId = target.getKey();
            RegistryEntry<? extends BlockEntityType<?>> expectedEntry = target.getValue();

            List<RegistryEntry<? extends BlockEntityType<?>>> recordedEntries = new ArrayList<>();
            List<BlockEntityRendererProvider<?>> recordedProviders = new ArrayList<>();

            CompatBlockEntityRendererRegistry.registerAllEntries(
                    targetModId::equals,
                    new CompatBlockEntityRendererRegistry.EntryRegistrar() {
                        @Override
                        public <T extends BlockEntity> void register(
                                RegistryEntry<BlockEntityType<T>> typeEntry,
                                BlockEntityRendererProvider<T> provider
                        ) {
                            recordedEntries.add(typeEntry);
                            recordedProviders.add(provider);
                        }
                    }
            );

            assertEquals(1, recordedEntries.size(), () -> "Expected exactly 1 BER registration for " + targetModId);
            assertSame(expectedEntry, recordedEntries.get(0), () -> "Unexpected BlockEntityType entry for " + targetModId);
            assertNotNull(recordedProviders.get(0), () -> "Expected non-null renderer provider for " + targetModId);
        }
    }

    @Test
    void testRegistersAllFourteenModsInExactOrderWhenAllLoaded() {
        Map<String, RegistryEntry<? extends BlockEntityType<?>>> expected = expectedOrderedEntries();
        List<RegistryEntry<? extends BlockEntityType<?>>> recordedEntries = new ArrayList<>();
        List<BlockEntityRendererProvider<?>> recordedProviders = new ArrayList<>();

        CompatBlockEntityRendererRegistry.registerAllEntries(
                modId -> true,
                new CompatBlockEntityRendererRegistry.EntryRegistrar() {
                    @Override
                    public <T extends BlockEntity> void register(
                            RegistryEntry<BlockEntityType<T>> typeEntry,
                            BlockEntityRendererProvider<T> provider
                    ) {
                        recordedEntries.add(typeEntry);
                        recordedProviders.add(provider);
                    }
                }
        );

        assertEquals(14, recordedEntries.size(), "Expected all 14 compat BERs to be registered");
        assertEquals(
                new ArrayList<>(expected.values()),
                recordedEntries,
                "Expected all 14 compat BERs to be registered in exact order"
        );
        for (int i = 0; i < recordedProviders.size(); i++) {
            int index = i;
            assertNotNull(recordedProviders.get(i), () -> "Expected non-null renderer provider at index " + index);
        }
    }

    @Test
    void testIgnoresUnrelatedAndNonBerModIds() {
        List<RegistryEntry<? extends BlockEntityType<?>>> recordedEntries = new ArrayList<>();

        CompatBlockEntityRendererRegistry.EntryRegistrar recorder = new CompatBlockEntityRendererRegistry.EntryRegistrar() {
            @Override
            public <T extends BlockEntity> void register(
                    RegistryEntry<BlockEntityType<T>> typeEntry,
                    BlockEntityRendererProvider<T> provider
            ) {
                recordedEntries.add(typeEntry);
            }
        };

        CompatBlockEntityRendererRegistry.registerAllEntries("twilightforest"::equals, recorder);
        CompatBlockEntityRendererRegistry.registerAllEntries("create"::equals, recorder);
        CompatBlockEntityRendererRegistry.registerAllEntries("unknown_mod"::equals, recorder);

        assertTrue(recordedEntries.isEmpty(), "Expected zero BER registrations for non-BER or unknown mod IDs");
    }

    @Test
    void testRejectsNullArguments() {
        CompatBlockEntityRendererRegistry.RendererRegistrar noopRegistrar =
                new CompatBlockEntityRendererRegistry.RendererRegistrar() {
                    @Override
                    public <T extends BlockEntity> void register(
                            BlockEntityType<? extends T> type,
                            BlockEntityRendererProvider<T> provider
                    ) {
                    }
                };

        assertThrows(NullPointerException.class, () -> CompatBlockEntityRendererRegistry.registerAll(null));
        assertThrows(NullPointerException.class, () -> CompatBlockEntityRendererRegistry.registerAll(null, noopRegistrar));
        assertThrows(NullPointerException.class, () -> CompatBlockEntityRendererRegistry.registerAll(modId -> false, null));
    }
}
