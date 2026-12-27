package net.larsmans.infinitybuttons.compat.anotherfurniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureAnimationCurves;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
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
 * Renders smooth {@code partialTick}-interpolated animation for {@link ServiceBellButton}:
 * plunging brass service bell crown and cap with damped ring wobble.
 */
public class AnotherFurnitureMechanismBlockEntityRenderer
        implements BlockEntityRenderer<AnotherFurnitureMechanismBlockEntity> {

    private static final float PIXEL = 1.0f / 16.0f;

    private static final ResourceLocation TEX_SERVICE_BELL = ResourceLocation.fromNamespaceAndPath(
            AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, "block/service_bell"
    );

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

        // Plunging brass striker cap seated into the dome crown (y1 = 4.5px) so release rebound never leaves a gap
        poseStack.pushPose();
        poseStack.translate(0.0f, -plungePx * PIXEL, 0.0f);
        renderBox(poseStack.last(), consumer, bellSprite,
                6.5f, 4.5f, 6.5f, 9.5f, 7.0f, 9.5f,
                5.0f, 0.0f, 11.0f, 4.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);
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
