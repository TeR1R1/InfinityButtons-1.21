package net.larsmans.infinitybuttons.compat.anotherfurniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureAnimationCurves;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Client-only {@link AbstractCompatBlockEntityRenderer} for Another Furniture interactive mechanism buttons.
 * Renders smooth {@code partialTick}-interpolated animation for {@link ServiceBellButton}:
 * plunging brass service bell crown and cap with damped ring wobble.
 */
public class AnotherFurnitureMechanismBlockEntityRenderer
        extends AbstractCompatBlockEntityRenderer<AnotherFurnitureMechanismBlockEntity> {

    private static final float PIXEL = 1.0f / 16.0f;

    private static final ResourceLocation TEX_SERVICE_BELL = ResourceLocation.fromNamespaceAndPath(
            AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, "block/service_bell"
    );

    private static final PixelBoxRenderer.BoxFaceUvs BELL_DOME_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(5.0f, 11.0f, 11.0f, 14.5f),
            new PixelBoxRenderer.FaceUv(5.0f, 5.0f, 11.0f, 11.0f),
            null
    );

    private static final PixelBoxRenderer.BoxFaceUvs BELL_CAP_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(6.5f, 9.0f, 9.5f, 11.0f),
            new PixelBoxRenderer.FaceUv(6.5f, 6.5f, 9.5f, 9.5f),
            new PixelBoxRenderer.FaceUv(6.5f, 6.5f, 9.5f, 9.5f)
    );

    public AnotherFurnitureMechanismBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderBlockEntity(
            AnotherFurnitureMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof AnotherFurnitureMechanismButton)) {
            return;
        }

        boolean animate = isButtonAnimationsEnabled();
        boolean pressed = state.getValue(AnotherFurnitureMechanismButton.PRESSED);
        Direction facing = state.getValue(AnotherFurnitureMechanismButton.FACING);
        float activeTicks = animate ? blockEntity.getInterpolatedActiveTicks(partialTick) : 0.0f;
        float releaseTicks = animate ? blockEntity.getInterpolatedReleaseTicks(partialTick) : 0.0f;

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        VertexConsumer cutoutConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        if (block instanceof ServiceBellButton) {
            renderServiceBell(
                    poseStack, cutoutConsumer, animate, pressed, activeTicks, releaseTicks, packedLight, packedOverlay
            );
        }

        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderServiceBell(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean animate,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite bellSprite = blockSprite(TEX_SERVICE_BELL);
        float plungePx = animate
                ? AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(pressed, activeTicks, releaseTicks)
                : (pressed ? 1.15f : 0.0f);
        float wobbleDeg = animate
                ? AnotherFurnitureAnimationCurves.evaluateServiceBellRingWobbleDeg(pressed, activeTicks)
                : 0.0f;

        // Gently vibrating brass dome [5, 1.5, 5] -> [11, 5, 11]
        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, 2.0f * PIXEL, 8.0f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobbleDeg));
        poseStack.translate(-8.0f * PIXEL, -2.0f * PIXEL, -8.0f * PIXEL);
        PixelBoxRenderer.renderBox(poseStack.last(), consumer, bellSprite,
                5.0f, 1.5f, 5.0f, 11.0f, 5.0f, 11.0f,
                BELL_DOME_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        poseStack.popPose();

        // Plunging brass striker cap seated into the dome crown (y1 = 4.5px) so release rebound never leaves a gap
        poseStack.pushPose();
        poseStack.translate(0.0f, -plungePx * PIXEL, 0.0f);
        PixelBoxRenderer.renderBox(poseStack.last(), consumer, bellSprite,
                6.5f, 4.5f, 6.5f, 9.5f, 7.0f, 9.5f,
                BELL_CAP_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        poseStack.popPose();
    }

    private static TextureAtlasSprite blockSprite(ResourceLocation textureLocation) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(textureLocation);
    }
}
