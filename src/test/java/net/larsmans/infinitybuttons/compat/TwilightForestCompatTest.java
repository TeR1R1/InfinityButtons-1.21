package net.larsmans.infinitybuttons.compat;

//? if neoforge {
//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightBossTrophyButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightSoundHelper;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class TwilightForestCompatTest {

    @Test
    void testAllNineBossTrophyButtonsRegisteredAndConfigured() {
        Set<String> registeredPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : TwilightForestBlocks.BLOCKS.getEntries()) {
            registeredPaths.add(entry.getId().getPath());
        }

        Set<String> expectedNewBlocks = Set.of(
                "naga_trophy_button",
                "lich_trophy_button",
                "minoshroom_trophy_button",
                "hydra_trophy_button",
                "knight_phantom_trophy_button",
                "ur_ghast_trophy_button",
                "alpha_yeti_trophy_button",
                "snow_queen_trophy_button",
                "quest_ram_trophy_button",
                "carminite_reactor_button",
                "firefly_jar_button",
                "cicada_jar_button"
        );
        assertTrue(registeredPaths.containsAll(expectedNewBlocks),
                "Expected all 12 new Twilight Forest interactive blocks to be registered, found: " + registeredPaths);

        assertEquals(9, TwilightBossTrophyButton.BossTrophyType.values().length);
        for (TwilightBossTrophyButton.BossTrophyType type : TwilightBossTrophyButton.BossTrophyType.values()) {
            BlockBehaviour.Properties props = testBlockProperties(type.name().toLowerCase() + "_trophy_button")
                    .noOcclusion()
                    .strength(1.0f)
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> state.getValue(TwilightBossTrophyButton.PRESSED) ? 7 : 0);
            TwilightBossTrophyButton trophy = constructBlock(() -> new TwilightBossTrophyButton(props, type));

            assertInstanceOf(TrophyButton.class, trophy);
            assertEquals(type, trophy.getBossType());
            assertEquals(20, trophy.getPressTicks());

            BlockState idleState = trophy.defaultBlockState();
            BlockState pressedState = idleState.setValue(TwilightBossTrophyButton.PRESSED, true);
            assertFalse(idleState.getValue(TwilightBossTrophyButton.PRESSED));
            assertEquals(0, idleState.getLightEmission(), "Idle boss trophy should emit light 0");
            assertEquals(7, pressedState.getLightEmission(), "Pressed boss trophy should emit light 7");

            assertEquals("twilightforest", type.soundId().getNamespace());
            assertNotNull(type.particle());
            assertEquals(type.fallbackSound(), type.resolvePressSound(),
                    "Without twilightforest loaded, boss sound resolution must safely return vanilla fallback");
            assertNull(BlockRenderLayerHelper.classify(trophy));
        }
    }

    @Test
    void testCarminiteReactorButtonPropertiesDisguiseAndRenderLayer() {
        BlockBehaviour.Properties props = testBlockProperties("carminite_reactor_button")
                .strength(1.5f, 6.0f)
                .lightLevel(state -> state.getValue(CarminiteReactorButton.PRESSED) ? 13 : 4);
        CarminiteReactorButton reactor = constructBlock(
                () -> new CarminiteReactorButton(props, () -> Blocks.REDSTONE_BLOCK)
        );

        assertInstanceOf(AbstractSecretButton.class, reactor);
        assertEquals(30, reactor.getPressTicks());

        BlockState idle = reactor.defaultBlockState();
        BlockState pressed = idle.setValue(CarminiteReactorButton.PRESSED, true);
        assertEquals(4, idle.getLightEmission(), "Idle carminite reactor button should emit light 4");
        assertEquals(13, pressed.getLightEmission(), "Pressed carminite reactor button should emit light 13");
        assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(reactor));
        assertEquals(Blocks.REDSTONE_BLOCK.defaultBlockState(), DisguiseHelper.resolveDisguiseState(idle));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(reactor));
        assertTrue(BlockRenderLayerHelper.isCutoutBlock(reactor));
        assertEquals(SoundEvents.BEACON_ACTIVATE,
                TwilightSoundHelper.resolve(CarminiteReactorButton.PRESS_SOUND_ID, SoundEvents.BEACON_ACTIVATE));
    }

    @Test
    void testFireflyAndCicadaJarButtonsPropertiesLightAndRenderLayer() {
        TwilightJarButton fireflyJar = constructBlock(() -> new TwilightJarButton(
                testBlockProperties("firefly_jar_button")
                        .noOcclusion()
                        .lightLevel(TwilightJarButton.JarType.FIREFLY::lightForState),
                TwilightJarButton.JarType.FIREFLY
        ));
        TwilightJarButton cicadaJar = constructBlock(() -> new TwilightJarButton(
                testBlockProperties("cicada_jar_button")
                        .noOcclusion()
                        .lightLevel(TwilightJarButton.JarType.CICADA::lightForState),
                TwilightJarButton.JarType.CICADA
        ));

        assertEquals(TwilightJarButton.JarType.FIREFLY, fireflyJar.getJarType());
        assertEquals(TwilightJarButton.JarType.CICADA, cicadaJar.getJarType());
        assertEquals(25, fireflyJar.getPressTicks());
        assertEquals(25, cicadaJar.getPressTicks());

        BlockState fireflyIdle = fireflyJar.defaultBlockState();
        BlockState fireflyPressed = fireflyIdle.setValue(TwilightJarButton.PRESSED, true);
        assertFalse(fireflyIdle.getValue(TwilightJarButton.WATERLOGGED));
        assertEquals(10, fireflyIdle.getLightEmission());
        assertEquals(15, fireflyPressed.getLightEmission());

        BlockState cicadaIdle = cicadaJar.defaultBlockState();
        BlockState cicadaPressed = cicadaIdle.setValue(TwilightJarButton.PRESSED, true);
        assertFalse(cicadaIdle.getValue(TwilightJarButton.WATERLOGGED));
        assertEquals(0, cicadaIdle.getLightEmission());
        assertEquals(6, cicadaPressed.getLightEmission());

        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(fireflyJar));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(cicadaJar));
        assertEquals(SoundEvents.AMETHYST_BLOCK_CHIME, fireflyJar.getJarType().resolvePressSound());
        assertEquals(SoundEvents.NOTE_BLOCK_CHIME.value(), cicadaJar.getJarType().resolvePressSound());
        assertEquals(SoundEvents.STONE_BUTTON_CLICK_ON,
                TwilightSoundHelper.resolve(
                        ResourceLocation.fromNamespaceAndPath("twilightforest", "nonexistent.sound"),
                        SoundEvents.STONE_BUTTON_CLICK_ON
                ));
    }

    private static BlockBehaviour.Properties testBlockProperties(String name) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }

    private static <T extends Block> T constructBlock(Supplier<T> factory) {
        if (!(BuiltInRegistries.BLOCK instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (!wasFrozen) {
                return factory.get();
            }
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            frozenField.setBoolean(mappedRegistry, false);
            try {
                T block = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(block);
                }
                return block;
            } finally {
                frozenField.setBoolean(mappedRegistry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test block on frozen registry", e);
        }
    }
}
//?}
