package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.CompatDiscoveryHelper;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButtonBlockEntity;
import net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialBlockEntity;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyBlockEntity;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedBlockEntity;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneBlockEntity;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntity;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntity;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalBlockEntity;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenBlockEntity;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodBlockEntity;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeBlockEntity;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicBlockEntity;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pure-JVM regression suite invoking {@link AbstractCompatBlockEntityRenderer#renderBlockEntity}
 * directly across all discovered compat BERs using the {@code resolveBlockAtlas()} injection hook.
 * Guards against ambient lighting regressions (e.g., PR #172 base/housing leaking FULL_BRIGHT)
 * and degenerate/non-finite vertex geometry.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class CompatBlockEntityRendererRenderTest {

    private static final int AMBIENT_LIGHT = LightTexture.pack(4, 2);
    private static final Vec3 NEAR_CAMERA = new Vec3(0.5d, 0.5d, 2.5d);
    private static final float MIN_QUAD_AREA_TWICE = 1.0e-7f;

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testAllDiscoveredCompatRenderersSeparateAmbientAndGlowLightingWithValidGeometry()
            throws IOException, ClassNotFoundException, ReflectiveOperationException {
        TextureAtlasSprite stubSprite = allocateStubSprite();
        List<RendererFixture<?>> fixtures = createAllRendererFixtures(stubSprite);

        List<Class<?>> discoveredRenderers = CompatDiscoveryHelper.discoverCompatBlockEntityRenderers();
        assertTrue(
                discoveredRenderers.size() >= CompatDiscoveryHelper.MIN_COMPAT_BER_COUNT,
                "Expected at least " + CompatDiscoveryHelper.MIN_COMPAT_BER_COUNT
                        + " compat BERs, discovered " + discoveredRenderers.size()
        );

        Set<String> discoveredNames = new TreeSet<>();
        for (Class<?> rendererClass : discoveredRenderers) {
            discoveredNames.add(rendererClass.getName());
        }
        Set<String> fixtureNames = new TreeSet<>();
        for (RendererFixture<?> fixture : fixtures) {
            fixtureNames.add(fixture.rendererClass().getName());
        }
        assertEquals(discoveredNames, fixtureNames,
                "Every discovered compat BER must be covered by CompatBlockEntityRendererRenderTest");

        Map<String, Block> allRegisteredBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        RenderType cutoutType = RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
        RenderType solidType = RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS);
        RenderType translucentType = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);

        int totalBlocksRendered = 0;
        for (RendererFixture<?> fixture : fixtures) {
            List<Map.Entry<String, Block>> matchingBlocks = new ArrayList<>();
            for (Map.Entry<String, Block> entry : allRegisteredBlocks.entrySet()) {
                if (fixture.blockBaseClass().isInstance(entry.getValue())) {
                    matchingBlocks.add(entry);
                }
            }
            assertFalse(matchingBlocks.isEmpty(),
                    "No registered blocks found for " + fixture.rendererClass().getSimpleName());

            for (Map.Entry<String, Block> blockEntry : matchingBlocks) {
                totalBlocksRendered++;
                String blockId = blockEntry.getKey();
                Block block = blockEntry.getValue();
                for (boolean pressed : new boolean[]{false, true}) {
                    verifyRenderedBlock(
                            fixture,
                            blockId,
                            block,
                            pressed,
                            cutoutType,
                            solidType,
                            translucentType
                    );
                }
            }
        }

        assertTrue(totalBlocksRendered >= 30,
                "Expected full catalog of BER-backed compat blocks to be rendered, rendered " + totalBlocksRendered);
    }

    private <T extends BlockEntity> void verifyRenderedBlock(
            RendererFixture<T> fixture,
            String blockId,
            Block block,
            boolean pressed,
            RenderType cutoutType,
            RenderType solidType,
            RenderType translucentType
    ) throws ReflectiveOperationException {
        BlockState state = withPressed(block.defaultBlockState(), pressed);
        T blockEntity = constructBlockEntity(fixture.blockEntityClass(), block, state);
        AbstractCompatBlockEntityRenderer<T> renderer = fixture.rendererSupplier().get();

        Map<RenderType, List<RecordedVertex>> verticesByType = new LinkedHashMap<>();
        MultiBufferSource bufferSource = renderType -> {
            List<RecordedVertex> bucket = verticesByType.computeIfAbsent(renderType, k -> new ArrayList<>());
            return createRecordingVertexConsumer(bucket);
        };

        renderer.renderBlockEntity(
                blockEntity,
                0.5f,
                new PoseStack(),
                bufferSource,
                AMBIENT_LIGHT,
                OverlayTexture.NO_OVERLAY,
                NEAR_CAMERA
        );

        String label = fixture.rendererClass().getSimpleName() + "[" + blockId + ", pressed=" + pressed + "]";
        int totalVertices = 0;
        for (Map.Entry<RenderType, List<RecordedVertex>> entry : verticesByType.entrySet()) {
            List<RecordedVertex> vertices = entry.getValue();
            totalVertices += vertices.size();
            assertValidQuadGeometry(label + " (" + entry.getKey() + ")", vertices);
        }
        assertTrue(totalVertices > 0, label + " emitted zero vertices");

        List<RecordedVertex> solidVertices = verticesByType.getOrDefault(solidType, List.of());
        for (RecordedVertex vertex : solidVertices) {
            assertEquals(AMBIENT_LIGHT, vertex.packedLight(),
                    label + ": solid housing/sand vertex must use ambient packedLight");
        }

        List<RecordedVertex> cutoutVertices = verticesByType.getOrDefault(cutoutType, List.of());
        verifyCutoutLighting(label, block, pressed, cutoutVertices);

        List<RecordedVertex> translucentVertices = verticesByType.getOrDefault(translucentType, List.of());
        for (RecordedVertex vertex : translucentVertices) {
            assertTrue(
                    vertex.packedLight() == AMBIENT_LIGHT || vertex.packedLight() == LightTexture.FULL_BRIGHT,
                    label + ": translucent vertex must use either ambientLight or FULL_BRIGHT, got "
                            + vertex.packedLight()
            );
        }
    }

    private static void verifyCutoutLighting(
            String label,
            Block block,
            boolean pressed,
            List<RecordedVertex> cutoutVertices
    ) {
        if (cutoutVertices.isEmpty()) {
            return;
        }
        if (!pressed) {
            for (RecordedVertex vertex : cutoutVertices) {
                assertEquals(AMBIENT_LIGHT, vertex.packedLight(),
                        label + ": unpressed cutout base/housing must strictly use ambient packedLight");
            }
            return;
        }

        // CopperRodBlockEntityRenderer: base plinth (24 verts) + stem (16 verts) use ambientLight;
        // charged conductor tip bulb (24 verts) uses FULL_BRIGHT when pressed.
        if (block instanceof CopperRodButton) {
            assertEquals(64, cutoutVertices.size(), label + ": expected 64 cutout vertices (base+stem+tip)");
            for (int i = 0; i < 40; i++) {
                assertEquals(AMBIENT_LIGHT, cutoutVertices.get(i).packedLight(),
                        label + ": copper rod base/stem vertex " + i + " must use ambient packedLight");
            }
            for (int i = 40; i < 64; i++) {
                assertEquals(LightTexture.FULL_BRIGHT, cutoutVertices.get(i).packedLight(),
                        label + ": pressed copper rod charged tip vertex " + i + " must use FULL_BRIGHT");
            }
            return;
        }

        // WaystonesRunicBlockEntityRenderer WARP_PLATE_LOCK: base button (first 24 verts) uses ambientLight;
        // active rotating lock clasp (last 24 verts) uses FULL_BRIGHT when pressed.
        if (block instanceof WaystonesRunicButton runicButton
                && runicButton.getVariant() == WaystonesRunicButton.Variant.WARP_PLATE_LOCK) {
            assertEquals(48, cutoutVertices.size(), label + ": expected 48 cutout vertices (base+lock clasp)");
            for (int i = 0; i < 24; i++) {
                assertEquals(AMBIENT_LIGHT, cutoutVertices.get(i).packedLight(),
                        label + ": warp plate base vertex " + i + " must use ambient packedLight");
            }
            for (int i = 24; i < 48; i++) {
                assertEquals(LightTexture.FULL_BRIGHT, cutoutVertices.get(i).packedLight(),
                        label + ": pressed warp plate lock clasp vertex " + i + " must use FULL_BRIGHT");
            }
            return;
        }

        // DeeperDarkerBlockEntityRenderer POROUS_SCULK_GLEAM: porous gleam body intentionally illuminates when pressed.
        if (block instanceof DeeperDarkerButton deeperButton
                && deeperButton.getVariant() == DeeperDarkerButton.Variant.POROUS_SCULK_GLEAM) {
            for (RecordedVertex vertex : cutoutVertices) {
                assertEquals(LightTexture.FULL_BRIGHT, vertex.packedLight(),
                        label + ": pressed porous sculk gleam body uses FULL_BRIGHT");
            }
            return;
        }

        for (RecordedVertex vertex : cutoutVertices) {
            assertEquals(AMBIENT_LIGHT, vertex.packedLight(),
                    label + ": cutout housing/base vertex must strictly use ambient packedLight, not FULL_BRIGHT");
        }
    }

    private static void assertValidQuadGeometry(String label, List<RecordedVertex> vertices) {
        assertEquals(0, vertices.size() % 4, label + ": emitted vertex count must be a multiple of 4");
        for (int i = 0; i < vertices.size(); i++) {
            RecordedVertex v = vertices.get(i);
            assertTrue(
                    Float.isFinite(v.x()) && Float.isFinite(v.y()) && Float.isFinite(v.z()),
                    label + ": vertex " + i + " has non-finite coordinates ("
                            + v.x() + ", " + v.y() + ", " + v.z() + ")"
            );
            assertTrue(v.hasLight(), label + ": vertex " + i + " missing packedLight");
        }
        for (int i = 0; i < vertices.size(); i += 4) {
            RecordedVertex v0 = vertices.get(i);
            RecordedVertex v1 = vertices.get(i + 1);
            RecordedVertex v2 = vertices.get(i + 2);
            Vector3f e1 = new Vector3f(v1.x() - v0.x(), v1.y() - v0.y(), v1.z() - v0.z());
            Vector3f e2 = new Vector3f(v2.x() - v0.x(), v2.y() - v0.y(), v2.z() - v0.z());
            float areaTwice = e1.cross(e2).length();
            assertTrue(areaTwice > MIN_QUAD_AREA_TWICE,
                    label + ": degenerate quad at vertex index " + i + " (2*area=" + areaTwice + ")");
        }
    }

    private static List<RendererFixture<?>> createAllRendererFixtures(TextureAtlasSprite stubSprite) {
        Function<ResourceLocation, TextureAtlasSprite> stubAtlas = loc -> stubSprite;
        return List.of(
                new RendererFixture<>(
                        AdAstraButtonBlockEntityRenderer.class,
                        AdAstraButton.class,
                        AdAstraButtonBlockEntity.class,
                        () -> new AdAstraButtonBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        AetherCelestialBlockEntityRenderer.class,
                        AetherCelestialButton.class,
                        AetherCelestialBlockEntity.class,
                        () -> new AetherCelestialBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        AnotherFurnitureMechanismBlockEntityRenderer.class,
                        AnotherFurnitureMechanismButton.class,
                        AnotherFurnitureMechanismBlockEntity.class,
                        () -> new AnotherFurnitureMechanismBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        BopFantasyBlockEntityRenderer.class,
                        BopFantasyButton.class,
                        BopFantasyBlockEntity.class,
                        () -> new BopFantasyBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        BumblezoneBlockEntityRenderer.class,
                        BumblezoneAnimatedButton.class,
                        BumblezoneAnimatedBlockEntity.class,
                        () -> new BumblezoneBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        BwgArcaneBlockEntityRenderer.class,
                        BwgArcaneButton.class,
                        BwgArcaneBlockEntity.class,
                        () -> new BwgArcaneBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        DeeperDarkerBlockEntityRenderer.class,
                        DeeperDarkerButton.class,
                        DeeperDarkerBlockEntity.class,
                        () -> new DeeperDarkerBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        EternalStarlightBlockEntityRenderer.class,
                        EternalStarlightButton.class,
                        EternalStarlightBlockEntity.class,
                        () -> new EternalStarlightBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        ExposureOpticalBlockEntityRenderer.class,
                        ExposureOpticalButton.class,
                        ExposureOpticalBlockEntity.class,
                        () -> new ExposureOpticalBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        FarmersDelightKitchenBlockEntityRenderer.class,
                        FarmersDelightKitchenButton.class,
                        FarmersDelightKitchenBlockEntity.class,
                        () -> new FarmersDelightKitchenBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        CopperRodBlockEntityRenderer.class,
                        CopperRodButton.class,
                        CopperRodBlockEntity.class,
                        () -> new CopperRodBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        RegionsUnexploredBiomeBlockEntityRenderer.class,
                        RegionsUnexploredBiomeButton.class,
                        RegionsUnexploredBiomeBlockEntity.class,
                        () -> new RegionsUnexploredBiomeBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        SupplementariesMechanismBlockEntityRenderer.class,
                        SupplementariesMechanismButton.class,
                        SupplementariesMechanismBlockEntity.class,
                        () -> new SupplementariesMechanismBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                ),
                new RendererFixture<>(
                        WaystonesRunicBlockEntityRenderer.class,
                        WaystonesRunicButton.class,
                        WaystonesRunicBlockEntity.class,
                        () -> new WaystonesRunicBlockEntityRenderer(null) {
                            @Override
                            protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
                                return stubAtlas;
                            }
                        }
                )
        );
    }

    private static <T extends BlockEntity> T constructBlockEntity(
            Class<T> blockEntityClass,
            Block block,
            BlockState state
    ) throws ReflectiveOperationException {
        BlockEntityType<T> beType = TestBlockFactory.constructTestBlockEntityType(block);
        Constructor<T> ctor = blockEntityClass.getDeclaredConstructor(
                BlockEntityType.class, BlockPos.class, BlockState.class
        );
        ctor.setAccessible(true);
        return ctor.newInstance(beType, BlockPos.ZERO, state);
    }

    private static BlockState withPressed(BlockState state, boolean pressed) {
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof BooleanProperty boolProp && "pressed".equals(boolProp.getName())) {
                return state.setValue(boolProp, pressed);
            }
        }
        throw new IllegalStateException("Expected 'pressed' BooleanProperty on " + state.getBlock());
    }

    private static VertexConsumer createRecordingVertexConsumer(List<RecordedVertex> vertices) {
        return (VertexConsumer) Proxy.newProxyInstance(
                VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("addVertex".equals(name) && args != null) {
                        if (args.length == 4 && args[0] instanceof PoseStack.Pose pose) {
                            Vector4f transformed = pose.pose().transform(new Vector4f(
                                    ((Number) args[1]).floatValue(),
                                    ((Number) args[2]).floatValue(),
                                    ((Number) args[3]).floatValue(),
                                    1.0f
                            ));
                            vertices.add(new RecordedVertex(transformed.x, transformed.y, transformed.z));
                        } else if (args.length == 4 && args[0] instanceof Matrix4f matrix) {
                            Vector4f transformed = matrix.transform(new Vector4f(
                                    ((Number) args[1]).floatValue(),
                                    ((Number) args[2]).floatValue(),
                                    ((Number) args[3]).floatValue(),
                                    1.0f
                            ));
                            vertices.add(new RecordedVertex(transformed.x, transformed.y, transformed.z));
                        } else if (args.length == 3) {
                            vertices.add(new RecordedVertex(
                                    ((Number) args[0]).floatValue(),
                                    ((Number) args[1]).floatValue(),
                                    ((Number) args[2]).floatValue()
                            ));
                        }
                    } else if ("setLight".equals(name) && args != null && args.length == 1
                            && args[0] instanceof Integer light && !vertices.isEmpty()) {
                        vertices.get(vertices.size() - 1).setLight(light);
                    } else if ("setUv2".equals(name) && args != null && args.length == 2
                            && args[0] instanceof Integer u && args[1] instanceof Integer v && !vertices.isEmpty()) {
                        vertices.get(vertices.size() - 1).setLight((v << 16) | (u & 0xFFFF));
                    }
                    return proxy;
                }
        );
    }

    private static TextureAtlasSprite allocateStubSprite() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            TextureAtlasSprite sprite = (TextureAtlasSprite) allocateInstance.invoke(unsafe, TextureAtlasSprite.class);
            setFloatField(sprite, "u0", 0.0f);
            setFloatField(sprite, "u1", 1.0f);
            setFloatField(sprite, "v0", 0.0f);
            setFloatField(sprite, "v1", 1.0f);
            return sprite;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate stub TextureAtlasSprite", e);
        }
    }

    private static void setFloatField(Object target, String fieldName, float value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setFloat(target, value);
        } catch (ReflectiveOperationException ignored) {
            // Field name may differ across mappings; default 0.0f remains finite.
        }
    }

    private record RendererFixture<T extends BlockEntity>(
            Class<? extends AbstractCompatBlockEntityRenderer<T>> rendererClass,
            Class<? extends Block> blockBaseClass,
            Class<T> blockEntityClass,
            Supplier<AbstractCompatBlockEntityRenderer<T>> rendererSupplier
    ) {
    }

    private static final class RecordedVertex {
        private final float x;
        private final float y;
        private final float z;
        private int packedLight;
        private boolean hasLight;

        private RecordedVertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private void setLight(int light) {
            this.packedLight = light;
            this.hasLight = true;
        }

        private float x() {
            return this.x;
        }

        private float y() {
            return this.y;
        }

        private float z() {
            return this.z;
        }

        private int packedLight() {
            return this.packedLight;
        }

        private boolean hasLight() {
            return this.hasLight;
        }
    }
}
