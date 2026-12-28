package net.larsmans.infinitybuttons.compat.exposure.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalAnimation;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExposureOpticalBlockEntityRendererTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testApplyFaceAndFacingTransformProjectsOutwardForAllFacesAndFacings() {
        Direction[] horizontals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

        for (Direction facing : horizontals) {
            Vector3f floorOutward = transformOutwardNormal(AttachFace.FLOOR, facing);
            assertEquals(0.0f, floorOutward.x, EPSILON);
            assertEquals(1.0f, floorOutward.y, EPSILON);
            assertEquals(0.0f, floorOutward.z, EPSILON);

            Vector3f ceilingOutward = transformOutwardNormal(AttachFace.CEILING, facing);
            assertEquals(0.0f, ceilingOutward.x, EPSILON);
            assertEquals(-1.0f, ceilingOutward.y, EPSILON);
            assertEquals(0.0f, ceilingOutward.z, EPSILON);

            Vector3f wallOutward = transformOutwardNormal(AttachFace.WALL, facing);
            assertEquals(facing.getStepX(), wallOutward.x, EPSILON,
                    "WALL facing " + facing + " must project outward along +facing");
            assertEquals(0.0f, wallOutward.y, EPSILON);
            assertEquals(facing.getStepZ(), wallOutward.z, EPSILON,
                    "WALL facing " + facing + " must project outward along +facing");
        }
    }

    @Test
    void testRenderLightroomPrintUsesAmbientLightForHousingAndFullBrightOnlyForSafelightGlow() {
        int ambientLight = LightTexture.pack(4, 2);
        assertEquals(ambientLight, ExposureOpticalBlockEntityRenderer.resolveHousingLight(ambientLight));

        TextureAtlasSprite dummySprite = allocateDummySprite();
        Map<RenderType, List<Integer>> recordedLightsByType = new HashMap<>();
        MultiBufferSource bufferSource = renderType -> {
            List<Integer> lights = recordedLightsByType.computeIfAbsent(renderType, k -> new ArrayList<>());
            return createLightRecordingConsumer(lights);
        };

        ExposureOpticalAnimation.OpticalPose pressedPose =
                ExposureOpticalAnimation.OpticalPose.staticFor(ExposureOpticalButton.Variant.LIGHTROOM_PRINT, true);
        assertTrue(pressedPose.safelightGlow() > 0.15f, "Pressed lightroom pose must emit safelight glow");

        ExposureOpticalBlockEntityRenderer.renderLightroomPrint(
                new PoseStack(),
                bufferSource,
                loc -> dummySprite,
                true,
                pressedPose,
                ambientLight,
                OverlayTexture.NO_OVERLAY
        );

        RenderType cutoutType = RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
        RenderType glowType = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);

        List<Integer> housingLights = recordedLightsByType.get(cutoutType);
        List<Integer> glowLights = recordedLightsByType.get(glowType);
        assertFalse(housingLights == null || housingLights.isEmpty(), "Expected cutout housing/platen vertices");
        assertFalse(glowLights == null || glowLights.isEmpty(), "Expected translucent safelight glow vertices");

        for (int light : housingLights) {
            assertEquals(ambientLight, light,
                    "Pressed lightroom housing and platen must use ambient packedLight, not FULL_BRIGHT");
        }
        for (int light : glowLights) {
            assertEquals(LightTexture.FULL_BRIGHT, light,
                    "Red safelight glow overlay must remain FULL_BRIGHT");
        }
    }

    private static VertexConsumer createLightRecordingConsumer(List<Integer> recordedLights) {
        return (VertexConsumer) Proxy.newProxyInstance(
                VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("setLight".equals(name) && args != null && args.length == 1 && args[0] instanceof Integer light) {
                        recordedLights.add(light);
                    } else if ("setUv2".equals(name) && args != null && args.length == 2
                            && args[0] instanceof Integer u && args[1] instanceof Integer v) {
                        recordedLights.add((v << 16) | (u & 0xFFFF));
                    }
                    return proxy;
                }
        );
    }

    private static TextureAtlasSprite allocateDummySprite() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (TextureAtlasSprite) allocateInstance.invoke(unsafe, TextureAtlasSprite.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate dummy TextureAtlasSprite", e);
        }
    }

    private static Vector3f transformOutwardNormal(AttachFace face, Direction facing) {
        PoseStack poseStack = new PoseStack();
        ExposureOpticalBlockEntityRenderer.applyFaceAndFacingTransform(poseStack, face, facing);
        return poseStack.last().normal().transform(new Vector3f(0.0f, 1.0f, 0.0f));
    }
}
