package net.larsmans.infinitybuttons.compat.anotherfurniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureAnimationCurves;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.CurtainButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.GrandfatherClockButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.LampPullButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

/**
 * Client-only {@link BlockEntityRenderer} for Another Furniture interactive mechanism buttons.
 * Renders smooth {@code partialTick}-interpolated animations for:
 * <ul>
 *   <li>{@link ServiceBellButton}: plunging brass service bell crown and cap with damped ring wobble.</li>
 *   <li>{@link GrandfatherClockButton}: damped swinging brass pendulum and advancing clock hand.</li>
 *   <li>{@link LampPullButton}: spring-rebounding pull-chain cord and glowing warm lampshade core.</li>
 *   <li>{@link CurtainButton}: smoothly gathering and swaying pleated curtain fabric panels.</li>
 * </ul>
 */
public class AnotherFurnitureMechanismBlockEntityRenderer
        implements BlockEntityRenderer<AnotherFurnitureMechanismBlockEntity> {

    private static final float PIXEL = 1.0f / 16.0f;
    private static final int FULL_BRIGHT = 0x00F000F0;

    private static final ResourceLocation TEX_SERVICE_BELL = ResourceLocation.fromNamespaceAndPath(
            AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, "block/service_bell"
    );
    private static final ResourceLocation TEX_CLOCK_ANIMATED = ResourceLocation.fromNamespaceAndPath(
            AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, "block/grandfather_clock/animated"
    );
    private static final ResourceLocation TEX_GOLD = ResourceLocation.withDefaultNamespace("block/gold_block");
    private static final ResourceLocation TEX_WOOL = ResourceLocation.withDefaultNamespace("block/white_wool");
    private static final ResourceLocation TEX_GLOWSTONE = ResourceLocation.withDefaultNamespace("block/glowstone");

    public AnotherFurnitureMechanismBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    //? if >=1.21.5 {
    /*public void render(
            AnotherFurnitureMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    *///?} else {
    public void render(
            AnotherFurnitureMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    //?}

    private void renderInternal(
            AnotherFurnitureMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof AnotherFurnitureMechanismButton)) {
            return;
        }

        boolean pressed = state.getValue(AnotherFurnitureMechanismButton.PRESSED);
        Direction facing = state.getValue(AnotherFurnitureMechanismButton.FACING);
        float activeTicks = blockEntity.getInterpolatedActiveTicks(partialTick);
        float releaseTicks = blockEntity.getInterpolatedReleaseTicks(partialTick);

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToDegrees(facing)));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        VertexConsumer cutoutConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        if (block instanceof ServiceBellButton) {
            renderServiceBell(poseStack, cutoutConsumer, pressed, activeTicks, releaseTicks, packedLight, packedOverlay);
        } else if (block instanceof GrandfatherClockButton) {
            renderGrandfatherClockPendulum(poseStack, cutoutConsumer, pressed, activeTicks, releaseTicks, packedLight, packedOverlay);
        } else if (block instanceof LampPullButton) {
            renderLampPull(poseStack, cutoutConsumer, bufferSource, pressed, activeTicks, releaseTicks, packedLight, packedOverlay);
        } else if (block instanceof CurtainButton) {
            renderCurtainPanels(poseStack, cutoutConsumer, pressed, activeTicks, releaseTicks, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    private static void renderServiceBell(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite bellSprite = blockSprite(TEX_SERVICE_BELL);
        float plungePx = AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(pressed, activeTicks, releaseTicks);
        float wobbleDeg = AnotherFurnitureAnimationCurves.evaluateServiceBellRingWobbleDeg(pressed, activeTicks);

        // Gently vibrating brass dome
        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, 2.0f * PIXEL, 8.0f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobbleDeg));
        poseStack.translate(-8.0f * PIXEL, -2.0f * PIXEL, -8.0f * PIXEL);
        renderBox(poseStack.last(), consumer, bellSprite,
                5.0f, 1.5f, 5.0f, 11.0f, 5.0f, 11.0f,
                2.0f, 4.0f, 14.0f, 12.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, false);
        poseStack.popPose();

        // Plunging brass striker cap on top of dome
        poseStack.pushPose();
        poseStack.translate(0.0f, -plungePx * PIXEL, 0.0f);
        renderBox(poseStack.last(), consumer, bellSprite,
                6.5f, 5.0f, 6.5f, 9.5f, 7.0f, 9.5f,
                5.0f, 0.0f, 11.0f, 4.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();
    }

    private static void renderGrandfatherClockPendulum(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite clockSprite = blockSprite(TEX_CLOCK_ANIMATED);
        TextureAtlasSprite brassSprite = blockSprite(TEX_GOLD);
        float pendulumAngle = AnotherFurnitureAnimationCurves.evaluateClockPendulumAngleDeg(pressed, activeTicks, releaseTicks);
        float handAngle = AnotherFurnitureAnimationCurves.evaluateClockHandAdvanceDeg(pressed, activeTicks, releaseTicks);

        // Swinging brass pendulum pivoted near top of lower cabinet window (8, 10, 4.5)
        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, 10.0f * PIXEL, 4.5f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pendulumAngle));
        poseStack.translate(-8.0f * PIXEL, -10.0f * PIXEL, -4.5f * PIXEL);

        // Pendulum rod
        renderBox(poseStack.last(), consumer, brassSprite,
                7.5f, 3.5f, 4.0f, 8.5f, 10.0f, 5.0f,
                6.0f, 0.0f, 10.0f, 16.0f,
                255, 240, 200, 255, packedLight, packedOverlay, false, false);
        // Pendulum weight bob
        renderBox(poseStack.last(), consumer, clockSprite,
                6.5f, 1.5f, 3.5f, 9.5f, 4.0f, 5.5f,
                0.0f, 0.0f, 16.0f, 16.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();

        // Subtle advancing clock hand on the upper dial face (8, 13, 2.3)
        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, 13.0f * PIXEL, 2.3f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-handAngle));
        poseStack.translate(-8.0f * PIXEL, -13.0f * PIXEL, -2.3f * PIXEL);
        renderBox(poseStack.last(), consumer, brassSprite,
                7.6f, 13.0f, 1.8f, 8.4f, 15.2f, 2.4f,
                4.0f, 4.0f, 12.0f, 12.0f,
                60, 45, 30, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();
    }

    private static void renderLampPull(
            PoseStack poseStack,
            VertexConsumer cutoutConsumer,
            MultiBufferSource bufferSource,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite goldSprite = blockSprite(TEX_GOLD);
        float dropPx = AnotherFurnitureAnimationCurves.evaluateLampPullDropPx(pressed, activeTicks, releaseTicks);
        float swayDeg = AnotherFurnitureAnimationCurves.evaluateLampPullSwayDeg(pressed, activeTicks, releaseTicks);
        float glow = AnotherFurnitureAnimationCurves.evaluateLampGlowIntensity(pressed, activeTicks, releaseTicks);

        // Hanging pull-chain cord pivoting beneath lampshade rim (10.5, 8.0, 5.5)
        poseStack.pushPose();
        poseStack.translate(10.5f * PIXEL, 8.0f * PIXEL, 5.5f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(swayDeg));
        poseStack.translate(-10.5f * PIXEL, -8.0f * PIXEL, -5.5f * PIXEL);

        float cordBottom = 4.6f - dropPx;
        renderBox(poseStack.last(), cutoutConsumer, goldSprite,
                10.2f, cordBottom, 5.2f, 10.8f, 8.0f, 5.8f,
                6.0f, 0.0f, 10.0f, 16.0f,
                255, 230, 160, 255, packedLight, packedOverlay, false, false);
        // Brass pull bead at end of cord
        renderBox(poseStack.last(), cutoutConsumer, goldSprite,
                9.8f, cordBottom - 1.1f, 4.8f, 11.2f, cordBottom, 6.2f,
                4.0f, 4.0f, 12.0f, 12.0f,
                255, 225, 140, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();

        // Warm illuminated bulb glow inside shade when active
        if (glow > 0.02f) {
            TextureAtlasSprite glowSprite = blockSprite(TEX_GLOWSTONE);
            VertexConsumer translucent = bufferSource.getBuffer(
                    RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
            );
            int alpha = Math.min(235, Math.max(20, (int) (glow * 220.0f)));
            renderBox(poseStack.last(), translucent, glowSprite,
                    5.5f, 8.5f, 5.5f, 10.5f, 13.5f, 10.5f,
                    0.0f, 0.0f, 16.0f, 16.0f,
                    255, 235, 185, alpha, FULL_BRIGHT, packedOverlay, true, true);
        }
    }

    private static void renderCurtainPanels(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite woolSprite = blockSprite(TEX_WOOL);
        float gatherPx = AnotherFurnitureAnimationCurves.evaluateCurtainGatherPx(pressed, activeTicks, releaseTicks);
        float swayDeg = AnotherFurnitureAnimationCurves.evaluateCurtainSwayDeg(pressed, activeTicks, releaseTicks);

        // Left curtain panel gathered leftward & swaying gently from curtain rod (0..8 -> 0..8-gather)
        poseStack.pushPose();
        poseStack.translate(4.0f * PIXEL, 14.0f * PIXEL, 14.2f * PIXEL);
        poseStack.mulPose(Axis.XP.rotationDegrees(swayDeg));
        poseStack.translate(-4.0f * PIXEL, -14.0f * PIXEL, -14.2f * PIXEL);
        renderBox(poseStack.last(), consumer, woolSprite,
                0.5f, 1.0f, 13.4f, 7.6f - gatherPx, 14.0f, 15.0f,
                0.0f, 0.0f, 16.0f, 16.0f,
                248, 245, 240, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();

        // Right curtain panel gathered rightward & swaying gently from curtain rod (8+gather..15.5)
        poseStack.pushPose();
        poseStack.translate(12.0f * PIXEL, 14.0f * PIXEL, 14.2f * PIXEL);
        poseStack.mulPose(Axis.XP.rotationDegrees(-swayDeg * 0.85f));
        poseStack.translate(-12.0f * PIXEL, -14.0f * PIXEL, -14.2f * PIXEL);
        renderBox(poseStack.last(), consumer, woolSprite,
                8.4f + gatherPx, 1.0f, 13.4f, 15.5f, 14.0f, 15.0f,
                0.0f, 0.0f, 16.0f, 16.0f,
                248, 245, 240, 255, packedLight, packedOverlay, true, true);
        poseStack.popPose();
    }

    private static TextureAtlasSprite blockSprite(ResourceLocation textureLocation) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(textureLocation);
    }

    private static float facingToDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px,
            float y1Px,
            float z1Px,
            float x2Px,
            float y2Px,
            float z2Px,
            float u1Px,
            float v1Px,
            float u2Px,
            float v2Px,
            int r,
            int g,
            int b,
            int a,
            int light,
            int overlay,
            boolean renderTop,
            boolean renderBottom
    ) {
        float x1 = x1Px * PIXEL;
        float y1 = y1Px * PIXEL;
        float z1 = z1Px * PIXEL;
        float x2 = x2Px * PIXEL;
        float y2 = y2Px * PIXEL;
        float z2 = z2Px * PIXEL;

        float u0 = sprite.getU(u1Px * PIXEL);
        float v0 = sprite.getV(v1Px * PIXEL);
        float u1 = sprite.getU(u2Px * PIXEL);
        float v1 = sprite.getV(v2Px * PIXEL);

        // North (-Z)
        vertex(pose, consumer, x2, y2, z1, r, g, b, a, u0, v0, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x2, y1, z1, r, g, b, a, u0, v1, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x1, y1, z1, r, g, b, a, u1, v1, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x1, y2, z1, r, g, b, a, u1, v0, overlay, light, 0.0f, 0.0f, -1.0f);

        // South (+Z)
        vertex(pose, consumer, x1, y2, z2, r, g, b, a, u0, v0, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x1, y1, z2, r, g, b, a, u0, v1, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x2, y1, z2, r, g, b, a, u1, v1, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x2, y2, z2, r, g, b, a, u1, v0, overlay, light, 0.0f, 0.0f, 1.0f);

        // West (-X)
        vertex(pose, consumer, x1, y2, z1, r, g, b, a, u0, v0, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y1, z1, r, g, b, a, u0, v1, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y1, z2, r, g, b, a, u1, v1, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y2, z2, r, g, b, a, u1, v0, overlay, light, -1.0f, 0.0f, 0.0f);

        // East (+X)
        vertex(pose, consumer, x2, y2, z2, r, g, b, a, u0, v0, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y1, z2, r, g, b, a, u0, v1, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y1, z1, r, g, b, a, u1, v1, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y2, z1, r, g, b, a, u1, v0, overlay, light, 1.0f, 0.0f, 0.0f);

        if (renderTop) {
            vertex(pose, consumer, x1, y2, z1, r, g, b, a, u0, v0, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x1, y2, z2, r, g, b, a, u0, v1, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x2, y2, z2, r, g, b, a, u1, v1, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x2, y2, z1, r, g, b, a, u1, v0, overlay, light, 0.0f, 1.0f, 0.0f);
        }

        if (renderBottom) {
            vertex(pose, consumer, x1, y1, z2, r, g, b, a, u0, v0, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x1, y1, z1, r, g, b, a, u0, v1, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x2, y1, z1, r, g, b, a, u1, v1, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x2, y1, z2, r, g, b, a, u1, v0, overlay, light, 0.0f, -1.0f, 0.0f);
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void vertex(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            int r,
            int g,
            int b,
            int a,
            float u,
            float v,
            int overlay,
            int light,
            float nx,
            float ny,
            float nz
    ) {
        consumer.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
