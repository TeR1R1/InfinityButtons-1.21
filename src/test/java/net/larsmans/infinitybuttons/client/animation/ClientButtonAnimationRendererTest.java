package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientButtonAnimationRendererTest {

    private static final float EPSILON = 1.0e-4f;

    @BeforeEach
    void setUp() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientRenderPipelineCompat.clearRegisteredCustomBackend();
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientRenderPipelineCompat.clearRegisteredCustomBackend();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testEmitColoredBoxEmitsSixIndependentOutwardQuads() {
        RecordingVertexConsumer consumer = new RecordingVertexConsumer();
        Matrix4f identity = new Matrix4f();

        float minX = 0.1f;
        float minY = 0.2f;
        float minZ = 0.3f;
        float maxX = 0.9f;
        float maxY = 0.8f;
        float maxZ = 0.7f;

        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                identity,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                1.0f,
                0.12f,
                0.12f,
                0.36f
        );

        List<RecordedVertex> vertices = consumer.vertices();
        assertEquals(24, vertices.size(), "Expected 6 quad faces * 4 vertices = 24 vertices for a single box");

        Vector3f[] expectedNormals = new Vector3f[]{
            new Vector3f(0.0f, 0.0f, -1.0f), // North (-Z)
            new Vector3f(0.0f, 0.0f, 1.0f),  // South (+Z)
            new Vector3f(-1.0f, 0.0f, 0.0f), // West (-X)
            new Vector3f(1.0f, 0.0f, 0.0f),  // East (+X)
            new Vector3f(0.0f, -1.0f, 0.0f), // Down (-Y)
            new Vector3f(0.0f, 1.0f, 0.0f)   // Up (+Y)
        };

        int expectedR = (int) (1.0f * 255.0f);
        int expectedG = (int) (0.12f * 255.0f);
        int expectedB = (int) (0.12f * 255.0f);
        int expectedA = (int) (0.36f * 255.0f);

        for (int face = 0; face < 6; face++) {
            int base = face * 4;
            RecordedVertex v0 = vertices.get(base);
            RecordedVertex v1 = vertices.get(base + 1);
            RecordedVertex v2 = vertices.get(base + 2);
            RecordedVertex v3 = vertices.get(base + 3);

            for (int i = 0; i < 4; i++) {
                RecordedVertex v = vertices.get(base + i);
                assertWithinBox(v, minX, minY, minZ, maxX, maxY, maxZ);
                assertEquals(expectedR, v.r());
                assertEquals(expectedG, v.g());
                assertEquals(expectedB, v.b());
                assertEquals(expectedA, v.a());
            }

            Vector3f e01 = new Vector3f(v1.x() - v0.x(), v1.y() - v0.y(), v1.z() - v0.z());
            Vector3f e02 = new Vector3f(v2.x() - v0.x(), v2.y() - v0.y(), v2.z() - v0.z());
            Vector3f e03 = new Vector3f(v3.x() - v0.x(), v3.y() - v0.y(), v3.z() - v0.z());

            Vector3f tri1Normal = new Vector3f(e01).cross(e02);
            Vector3f tri2Normal = new Vector3f(e02).cross(e03);
            assertTrue(tri1Normal.length() > EPSILON, "Face " + face + " first triangle must have non-zero area");
            assertTrue(tri2Normal.length() > EPSILON, "Face " + face + " second triangle must have non-zero area");

            tri1Normal.normalize();
            tri2Normal.normalize();
            Vector3f expectedNormal = expectedNormals[face];
            assertEquals(1.0f, tri1Normal.dot(expectedNormal), EPSILON,
                    "Face " + face + " first triangle must wind outward");
            assertEquals(1.0f, tri2Normal.dot(expectedNormal), EPSILON,
                    "Face " + face + " second triangle must wind outward");
        }
    }

    @Test
    void testTwoConcurrentAlarmPulsesEmitFortyEightIndependentVerticesWithoutCrossBoxBridge() {
        RecordingVertexConsumer consumer = new RecordingVertexConsumer();

        Matrix4f firstPulseMatrix = new Matrix4f().translation(2.0f, 64.0f, -4.0f);
        Matrix4f secondPulseMatrix = new Matrix4f().translation(18.0f, 70.0f, 12.0f);

        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                firstPulseMatrix,
                0.2f,
                0.2f,
                0.2f,
                0.8f,
                0.8f,
                0.8f,
                1.0f,
                0.12f,
                0.12f,
                0.30f
        );
        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                secondPulseMatrix,
                0.15f,
                0.15f,
                0.15f,
                0.85f,
                0.85f,
                0.85f,
                1.0f,
                0.12f,
                0.12f,
                0.20f
        );

        List<RecordedVertex> vertices = consumer.vertices();
        assertEquals(48, vertices.size(), "Two pulses must emit 48 independent quad vertices with no degenerate bridges");

        for (int i = 0; i < 24; i++) {
            assertWithinBox(vertices.get(i), 2.2f, 64.2f, -3.8f, 2.8f, 64.8f, -3.2f);
        }
        for (int i = 24; i < 48; i++) {
            assertWithinBox(vertices.get(i), 18.15f, 70.15f, 12.15f, 18.85f, 70.85f, 12.85f);
        }

        // Verify every 4-vertex quad stays completely within a single box (no cross-box connecting quad)
        for (int quad = 0; quad < 12; quad++) {
            int base = quad * 4;
            RecordedVertex first = vertices.get(base);
            for (int corner = 1; corner < 4; corner++) {
                RecordedVertex v = vertices.get(base + corner);
                float dx = Math.abs(v.x() - first.x());
                float dy = Math.abs(v.y() - first.y());
                float dz = Math.abs(v.z() - first.z());
                assertTrue(dx <= 1.0f && dy <= 1.0f && dz <= 1.0f,
                        "Quad " + quad + " must not bridge across spatially separated pulse boxes");
            }
        }
    }

    @Test
    void testAlarmPulseRendererUsesDebugQuadsInsteadOfDebugFilledBox() throws IOException {
        ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                ClientButtonAnimationRenderer.class.getName()
        );
        assertFalse(
                pool.findReferencesContaining("debugQuads").isEmpty(),
                "Expected ClientButtonAnimationRenderer to request RenderType.debugQuads()"
        );
        assertTrue(
                pool.findReferencesContaining("debugFilledBox").isEmpty(),
                "ClientButtonAnimationRenderer must not reference RenderType.debugFilledBox() (TRIANGLE_STRIP)"
        );
    }

    @Test
    void testShouldHideStaticBlockModelCoversNullSectionConfigTrackedAndDimensionBranches(@TempDir Path tempDir)
            throws IOException {
        WoodenButton button = constructTestBlock(
                () -> new WoodenButton(testBlockProperties("test_wooden_hide_button"), false)
        );
        BlockState buttonState = button.defaultBlockState();
        BlockState stoneState = Blocks.STONE.defaultBlockState();
        BlockPos pos = new BlockPos(12, 64, -5);
        SectionPos matchingSection = SectionPos.of(pos);
        SectionPos otherSection = SectionPos.of(pos.offset(32, 0, 0));

        RecordingClientLevel overworld = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        RecordingClientLevel nether = RecordingClientLevel.create(Level.NETHER, 100L, 42L);

        // Null pos / null state -> false
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(overworld, null, buttonState));
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(overworld, pos, null));

        // No active animations -> false
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(overworld, pos, buttonState));

        // Start an active animation in OVERWORLD at pos
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                Level.OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "unpressed",
                "pressed",
                0.0f,
                1.0f,
                100L,
                8,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );

        // SectionPos mismatch -> false
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                overworld, otherSection, pos, buttonState
        ));

        // Untracked block -> false
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                overworld, matchingSection, pos, stoneState
        ));

        // Wrong dimension -> false
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                nether, matchingSection, pos, buttonState
        ));

        // Config buttonAnimations = false -> false
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, false, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                overworld, matchingSection, pos, buttonState
        ));

        // Re-enable buttonAnimations -> matching dimension, tracked block, and section -> true
        InfinityButtonsConfig.resetDefaults();
        assertTrue(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                overworld, matchingSection, pos, buttonState
        ));

        // Custom backend declining vanilla section compiler hiding -> false
        ClientRenderPipelineCompat.registerStaticBlockHidingBackend(new StaticBlockHidingBackend() {
            @Override
            public String id() {
                return "test-declining-backend";
            }

            @Override
            public boolean supportsStaticBlockHiding() {
                return false;
            }

            @Override
            public boolean shouldHideInVanillaSectionCompiler(
                    @Nullable BlockAndTintGetter level,
                    @Nullable SectionPos sectionPos,
                    BlockPos blockPos,
                    BlockState state
            ) {
                return false;
            }

            @Override
            public boolean requestBlockVisibilityUpdate(String dimensionId, BlockPos blockPos, boolean hideStaticModel) {
                return false;
            }
        });
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(
                overworld, matchingSection, pos, buttonState
        ));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testRegisterPriorityArticulatedRendererPrependsAndDeduplicatesByClass() throws ReflectiveOperationException {
        Field renderersField = ClientButtonAnimationRenderer.class.getDeclaredField("ARTICULATED_RENDERERS");
        renderersField.setAccessible(true);
        List<ArticulatedButtonRenderer> liveList = (List<ArticulatedButtonRenderer>) renderersField.get(null);
        List<ArticulatedButtonRenderer> snapshot = new ArrayList<>(liveList);

        try {
            assertThrows(NullPointerException.class,
                    () -> ClientButtonAnimationRenderer.registerPriorityArticulatedRenderer(null));

            TestPriorityRenderer first = new TestPriorityRenderer(BlockRenderLayerHelper.RenderLayer.CUTOUT);
            TestPriorityRenderer duplicate = new TestPriorityRenderer(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT);
            int sizeBefore = liveList.size();

            ClientButtonAnimationRenderer.registerPriorityArticulatedRenderer(first);
            assertEquals(sizeBefore + 1, liveList.size());
            assertSame(first, liveList.get(0), "Priority renderer must be inserted at index 0");
            assertSame(first, ClientButtonAnimationRenderer.findArticulatedRenderer(Blocks.STONE.defaultBlockState()));

            // Second instance of the exact same class must be ignored (deduplicated)
            ClientButtonAnimationRenderer.registerPriorityArticulatedRenderer(duplicate);
            assertEquals(sizeBefore + 1, liveList.size(), "Duplicate class registration must be ignored");
            assertSame(first, liveList.get(0));
        } finally {
            liveList.clear();
            liveList.addAll(snapshot);
        }
    }

    @Test
    void testResolveRenderTypeWithAndWithoutArticulatedRenderer() {
        BlockState solidState = Blocks.STONE.defaultBlockState();
        AetherCelestialButton cutoutButton = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.AETHER_ALTAR),
                        AetherCelestialButton.Variant.AETHER_ALTAR
                )
        );
        AetherCelestialButton translucentButton = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.BLUE_AERCLOUD),
                        AetherCelestialButton.Variant.BLUE_AERCLOUD
                )
        );

        // Fallback without articulated renderer delegates to BlockRenderLayerHelper.classify
        assertSame(RenderType.solid(), ClientButtonAnimationRenderer.resolveRenderType(solidState, null));
        assertSame(
                RenderType.cutout(),
                ClientButtonAnimationRenderer.resolveRenderType(cutoutButton.defaultBlockState(), null)
        );
        assertSame(
                RenderType.translucent(),
                ClientButtonAnimationRenderer.resolveRenderType(translucentButton.defaultBlockState(), null)
        );

        // With articulated renderer, uses articulated.resolveRenderLayer(state)
        ArticulatedButtonRenderer solidArticulated = new TestPriorityRenderer(null);
        ArticulatedButtonRenderer cutoutArticulated = new TestPriorityRenderer(BlockRenderLayerHelper.RenderLayer.CUTOUT);
        ArticulatedButtonRenderer translucentArticulated =
                new TestPriorityRenderer(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT);

        assertSame(RenderType.solid(),
                ClientButtonAnimationRenderer.resolveRenderType(translucentButton.defaultBlockState(), solidArticulated));
        assertSame(RenderType.cutout(),
                ClientButtonAnimationRenderer.resolveRenderType(solidState, cutoutArticulated));
        assertSame(RenderType.translucent(),
                ClientButtonAnimationRenderer.resolveRenderType(solidState, translucentArticulated));
    }

    @Test
    void testResolvePressDirectionForFaceAttachedHorizontalAndFallbackStates() {
        WoodenButton button = constructTestBlock(
                () -> new WoodenButton(testBlockProperties("test_press_dir_button"), false)
        );
        Direction[] horizontals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

        for (Direction facing : horizontals) {
            BlockState floorState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.FLOOR)
                    .setValue(AbstractButton.FACING, facing);
            assertEquals(Direction.DOWN, ClientButtonAnimationRenderer.resolvePressDirection(floorState));

            BlockState ceilingState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.CEILING)
                    .setValue(AbstractButton.FACING, facing);
            assertEquals(Direction.UP, ClientButtonAnimationRenderer.resolvePressDirection(ceilingState));

            BlockState wallState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.WALL)
                    .setValue(AbstractButton.FACING, facing);
            assertEquals(facing.getOpposite(), ClientButtonAnimationRenderer.resolvePressDirection(wallState));
        }

        // AbstractHorizontalButton uses FACING.getOpposite()
        ServiceBellButton horizontalButton = constructTestBlock(
                () -> new ServiceBellButton(testBlockProperties("test_press_dir_bell"), () -> Blocks.BELL)
        );
        for (Direction facing : horizontals) {
            BlockState horizontalState = horizontalButton.defaultBlockState()
                    .setValue(AbstractHorizontalButton.FACING, facing);
            assertEquals(facing.getOpposite(), ClientButtonAnimationRenderer.resolvePressDirection(horizontalState));
        }

        // Block without FACE/FACING falls back to Direction.DOWN
        assertEquals(Direction.DOWN, ClientButtonAnimationRenderer.resolvePressDirection(Blocks.STONE.defaultBlockState()));
    }

    private static final class TestPriorityRenderer implements ArticulatedButtonRenderer {

        private final @Nullable BlockRenderLayerHelper.RenderLayer layer;

        TestPriorityRenderer(@Nullable BlockRenderLayerHelper.RenderLayer layer) {
            this.layer = layer;
        }

        @Override
        public boolean supports(BlockState state) {
            return state.is(Blocks.STONE);
        }

        @Override
        @Nullable
        public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
            return this.layer;
        }

        @Override
        public void render(ArticulatedRenderContext context) {
        }
    }

    private static void assertWithinBox(
            RecordedVertex v,
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ
    ) {
        assertTrue(v.x() >= minX - EPSILON && v.x() <= maxX + EPSILON, "x out of bounds: " + v.x());
        assertTrue(v.y() >= minY - EPSILON && v.y() <= maxY + EPSILON, "y out of bounds: " + v.y());
        assertTrue(v.z() >= minZ - EPSILON && v.z() <= maxZ + EPSILON, "z out of bounds: " + v.z());
    }

    private record RecordedVertex(float x, float y, float z, int r, int g, int b, int a) {
    }

    private static final class RecordingVertexConsumer implements VertexConsumer {

        private final List<RecordedVertex> vertices = new ArrayList<>();
        private float pendingX;
        private float pendingY;
        private float pendingZ;
        private boolean hasPendingPosition;

        List<RecordedVertex> vertices() {
            return this.vertices;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.pendingX = x;
            this.pendingY = y;
            this.pendingZ = z;
            this.hasPendingPosition = true;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            assertTrue(this.hasPendingPosition, "setColor must follow addVertex");
            this.vertices.add(new RecordedVertex(this.pendingX, this.pendingY, this.pendingZ, red, green, blue, alpha));
            this.hasPendingPosition = false;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }
}
