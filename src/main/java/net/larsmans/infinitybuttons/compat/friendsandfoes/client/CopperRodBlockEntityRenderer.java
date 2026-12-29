package net.larsmans.infinitybuttons.compat.friendsandfoes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodAnimation;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodBlockEntity;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * Client-only BlockEntityRenderer for Friends&amp;Foes oxidized lightning rod buttons.
 * Reuses native Friends&amp;Foes oxidized lightning rod textures via {@link PixelBoxRenderer#renderBox},
 * honors {@code buttonAnimations}, and enforces the shared 32-block idle culling radius.
 */
public class CopperRodBlockEntityRenderer extends AbstractCompatBlockEntityRenderer<CopperRodBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    private static final ResourceLocation EXPOSED_LIGHTNING_ROD_TEX =
            friendsAndFoesBlock("exposed_lightning_rod");
    private static final ResourceLocation WEATHERED_LIGHTNING_ROD_TEX =
            friendsAndFoesBlock("weathered_lightning_rod");
    private static final ResourceLocation OXIDIZED_LIGHTNING_ROD_TEX =
            friendsAndFoesBlock("oxidized_lightning_rod");

    private static final PixelBoxRenderer.FaceUv BASE_CAP_UV =
            new PixelBoxRenderer.FaceUv(4.0f, 4.0f, 12.0f, 12.0f);
    private static final PixelBoxRenderer.FaceUv STEM_CAP_UV =
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 2.0f, 2.0f);
    private static final PixelBoxRenderer.FaceUv STEM_SIDE_UV =
            new PixelBoxRenderer.FaceUv(0.0f, 4.0f, 2.0f, 14.0f);
    private static final PixelBoxRenderer.FaceUv TIP_UV =
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 4.0f, 4.0f);

    public CopperRodBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation friendsAndFoesBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, "block/" + path);
    }

    public static ResourceLocation textureFor(CopperRodButton.Variant variant) {
        return switch (variant) {
            case EXPOSED -> EXPOSED_LIGHTNING_ROD_TEX;
            case WEATHERED -> WEATHERED_LIGHTNING_ROD_TEX;
            case OXIDIZED -> OXIDIZED_LIGHTNING_ROD_TEX;
        };
    }

    public static CopperRodAnimation.CopperRodPose resolveRenderPose(
            CopperRodButton.Variant variant,
            CopperRodBlockEntity blockEntity,
            float partialTick,
            boolean pressed,
            Vec3 cameraPos,
            boolean animationsEnabled
    ) {
        if (!animationsEnabled) {
            return CopperRodAnimation.CopperRodPose.staticFor(variant, pressed);
        }
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float afterglow = blockEntity.getAfterglowFactor(partialTick);
        boolean shouldAnimate = shouldAnimateIdle(
                blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
        );
        return shouldAnimate
                ? CopperRodAnimation.solvePose(
                        variant,
                        progress,
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        blockEntity.getInterpolatedAmbientTicks(partialTick),
                        pressed,
                        afterglow
                )
                : CopperRodAnimation.CopperRodPose.restFor(variant);
    }

    @Override
    protected void renderBlockEntity(
            CopperRodBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof CopperRodButton copperRodButton)) {
            return;
        }

        CopperRodButton.Variant variant = copperRodButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        CopperRodAnimation.CopperRodPose pose = resolveRenderPose(
                variant,
                blockEntity,
                partialTick,
                pressed,
                cameraPos,
                isButtonAnimationsEnabled()
        );

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite rodSprite = atlas.apply(textureFor(variant));
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        // Base oxidized copper plinth
        float baseH = pose.baseHeightPx();
        float baseSideV1 = Math.max(0.0f, 16.0f - baseH);
        PixelBoxRenderer.FaceUv baseSideUv = new PixelBoxRenderer.FaceUv(4.0f, baseSideV1, 12.0f, 16.0f);
        PixelBoxRenderer.renderBox(
                poseStack,
                consumer,
                rodSprite,
                4.0f, 0.0f, 4.0f,
                12.0f, baseH, 12.0f,
                PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(baseSideUv, BASE_CAP_UV, BASE_CAP_UV),
                packedLight,
                packedOverlay
        );

        // Vertical lightning rod stem
        float stemTop = baseH + Math.max(1.2f, pose.rodHeightPx() - 1.5f);
        PixelBoxRenderer.renderBox(
                poseStack,
                consumer,
                rodSprite,
                7.0f, baseH, 7.0f,
                9.0f, stemTop, 9.0f,
                PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(STEM_SIDE_UV, STEM_CAP_UV, STEM_CAP_UV),
                packedLight,
                packedOverlay
        );

        // Rotating conductor bulb at the rod tip
        int tipLight = pose.chargeGlow() > 0.75f ? LightTexture.FULL_BRIGHT : packedLight;
        poseStack.pushPose();
        poseStack.translate(0.5f, stemTop * PX, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.tipSpinDeg()));
        poseStack.translate(-0.5f, 0.0f, -0.5f);
        PixelBoxRenderer.renderBox(
                poseStack,
                consumer,
                rodSprite,
                6.0f, 0.0f, 6.0f,
                10.0f, 2.0f, 10.0f,
                PixelBoxRenderer.BoxFaceUvs.all(TIP_UV),
                tipLight,
                packedOverlay
        );
        poseStack.popPose();

        poseStack.popPose();
        poseStack.popPose();
    }
}
