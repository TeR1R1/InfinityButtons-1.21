package net.larsmans.infinitybuttons.compat.farmersdelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenBlockEntity;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//? if neoforge {
import net.minecraft.core.BlockPos;
//?}
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
//? if neoforge {
import net.minecraft.world.phys.AABB;
//?}
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * Client-only BlockEntityRenderer for Farmer's Delight interactive kitchenware buttons.
 * Renders pixel-accurate multi-part kitchenware directly from Farmer's Delight's block
 * texture atlas with smooth {@code partialTick}-interpolated nonlinear easing animations.
 */
public class FarmersDelightKitchenBlockEntityRenderer
        extends AbstractCompatBlockEntityRenderer<FarmersDelightKitchenBlockEntity> {

    private static final ResourceLocation CUTTING_BOARD_TEX = fdBlock("cutting_board");
    private static final ResourceLocation SKILLET_TOP_TEX = fdBlock("skillet_top");
    private static final ResourceLocation SKILLET_SIDE_TEX = fdBlock("skillet_side");
    private static final ResourceLocation SKILLET_BOTTOM_TEX = fdBlock("skillet_bottom");
    private static final ResourceLocation COOKING_POT_TOP_TEX = fdBlock("cooking_pot_top");
    private static final ResourceLocation COOKING_POT_SIDE_TEX = fdBlock("cooking_pot_side");
    private static final ResourceLocation COOKING_POT_BOTTOM_TEX = fdBlock("cooking_pot_bottom");
    private static final ResourceLocation COOKING_POT_PARTS_TEX = fdBlock("cooking_pot_parts");

    private static final float PX = 1.0f / 16.0f;

    public FarmersDelightKitchenBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation fdBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, "block/" + path);
    }

    //? if neoforge {
    @Override
    public AABB getRenderBoundingBox(FarmersDelightKitchenBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        BlockState state = blockEntity.getBlockState();
        FarmersDelightKitchenButton.KitchenUtensilType type =
                state != null && state.getBlock() instanceof FarmersDelightKitchenButton kitchenButton
                        ? kitchenButton.getUtensilType()
                        : null;
        FarmersDelightKitchenAnimation.RenderBounds bounds =
                FarmersDelightKitchenAnimation.renderBoundsFor(type);
        return new AABB(
                pos.getX() + bounds.minX(),
                pos.getY() + bounds.minY(),
                pos.getZ() + bounds.minZ(),
                pos.getX() + bounds.maxX(),
                pos.getY() + bounds.maxY(),
                pos.getZ() + bounds.maxZ()
        );
    }
    //?}

    //? if fabric {
    /*@Override
    public boolean shouldRenderOffScreen(FarmersDelightKitchenBlockEntity blockEntity) {
        BlockState state = blockEntity.getBlockState();
        if (state != null && state.getBlock() instanceof FarmersDelightKitchenButton kitchenButton) {
            return FarmersDelightKitchenAnimation.needsExpandedRenderBounds(kitchenButton.getUtensilType());
        }
        return super.shouldRenderOffScreen(blockEntity);
    }
    *///?}

    @Override
    protected void renderBlockEntity(
            FarmersDelightKitchenBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof FarmersDelightKitchenButton kitchenButton)) {
            return;
        }

        FarmersDelightKitchenButton.KitchenUtensilType type = kitchenButton.getUtensilType();
        boolean pressed = state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
        Direction facing = state.hasProperty(AbstractHorizontalButton.FACING)
                ? state.getValue(AbstractHorizontalButton.FACING)
                : Direction.NORTH;

        FarmersDelightKitchenAnimation.UtensilPose pose = isButtonAnimationsEnabled()
                ? FarmersDelightKitchenAnimation.solvePose(
                        type,
                        blockEntity.getInterpolatedProgress(partialTick),
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        pressed
                )
                : FarmersDelightKitchenAnimation.UtensilPose.staticFor(type, pressed);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));

        poseStack.pushPose();
        // Rotate around block center to match blockstate facing (north=0, east=90, south=180, west=270)
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        switch (type) {
            case CUTTING_BOARD -> renderCuttingBoard(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case SKILLET -> renderSkillet(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case COOKING_POT -> renderCookingPot(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    private static void renderCuttingBoard(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            FarmersDelightKitchenAnimation.UtensilPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite main = atlas.apply(CUTTING_BOARD_TEX);

        poseStack.pushPose();
        // Pivot near the handle edge so the board depresses and kicks upward smoothly
        poseStack.translate(0.5f, pose.bodyOffsetY(), 0.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.bodyPitchDeg()));
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.bodyRollDeg()));
        poseStack.scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        // Main board body [1, 0, 1] -> [12, 1.5, 15]
        PixelBoxRenderer.renderBox(poseStack, consumer, 1, 0, 1, 12, 1.5f, 15,
                main, 1, 1, 12, 15,
                main, 1, 1, 12, 15,
                main, 1, 15, 12, 16,
                main, 1, 15, 12, 16,
                main, 1, 15, 15, 16,
                main, 1, 15, 15, 16,
                packedLight, packedOverlay);
        // Handle bar [13, 0, 1] -> [15, 1.5, 15]
        PixelBoxRenderer.renderBox(poseStack, consumer, 13, 0, 1, 15, 1.5f, 15,
                main, 13, 1, 15, 15,
                main, 13, 1, 15, 15,
                main, 1, 15, 3, 16,
                main, 13, 15, 15, 16,
                main, 1, 15, 15, 16,
                main, 1, 15, 15, 16,
                packedLight, packedOverlay);
        // North handle-slot bridge [12, 0, 1] -> [13, 1.5, 6]
        PixelBoxRenderer.renderBox(poseStack, consumer, 12, 0, 1, 13, 1.5f, 6,
                main, 12, 1, 13, 6,
                main, 12, 10, 13, 15,
                main, 3, 15, 4, 16,
                main, 12, 15, 13, 16,
                main, 12, 15, 13, 16,
                main, 12, 15, 13, 16,
                packedLight, packedOverlay);
        // South handle-slot bridge [12, 0, 10] -> [13, 1.5, 15]
        PixelBoxRenderer.renderBox(poseStack, consumer, 12, 0, 10, 13, 1.5f, 15,
                main, 12, 10, 13, 15,
                main, 12, 1, 13, 6,
                main, 3, 15, 4, 16,
                main, 12, 15, 13, 16,
                main, 12, 15, 13, 16,
                main, 12, 15, 13, 16,
                packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void renderSkillet(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            FarmersDelightKitchenAnimation.UtensilPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(SKILLET_TOP_TEX);
        TextureAtlasSprite side = atlas.apply(SKILLET_SIDE_TEX);
        TextureAtlasSprite bottom = atlas.apply(SKILLET_BOTTOM_TEX);

        poseStack.pushPose();
        // Pivot around the handle attachment (z = 15/16) for a lively chef's pan-toss hop
        poseStack.translate(0.5f, pose.bodyOffsetY(), 15.0f * PX);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.bodyPitchDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.bodyRollDeg()));
        poseStack.scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ());
        poseStack.translate(-0.5f, 0.0f, -15.0f * PX);

        // Pan base [1, 0, 1] -> [15, 1, 15]
        PixelBoxRenderer.renderBox(poseStack, consumer, 1, 0, 1, 15, 1, 15,
                top, 1, 1, 15, 15,
                bottom, 1, 1, 15, 15,
                side, 1, 3, 15, 4,
                side, 1, 3, 15, 4,
                side, 1, 3, 15, 4,
                side, 1, 3, 15, 4,
                packedLight, packedOverlay);
        // North wall [1, 1, 1] -> [15, 4, 2]
        PixelBoxRenderer.renderBox(poseStack, consumer, 1, 1, 1, 15, 4, 2,
                top, 1, 1, 15, 2,
                bottom, 1, 1, 15, 2,
                side, 1, 0, 15, 3,
                side, 1, 0, 15, 3,
                side, 1, 0, 2, 3,
                side, 14, 0, 15, 3,
                packedLight, packedOverlay);
        // South wall [1, 1, 14] -> [15, 4, 15]
        PixelBoxRenderer.renderBox(poseStack, consumer, 1, 1, 14, 15, 4, 15,
                top, 1, 1, 15, 2,
                bottom, 1, 1, 15, 2,
                side, 1, 0, 15, 3,
                side, 1, 0, 15, 3,
                side, 1, 0, 2, 3,
                side, 14, 0, 15, 3,
                packedLight, packedOverlay);
        // West wall [1, 1, 2] -> [2, 4, 14]
        PixelBoxRenderer.renderBox(poseStack, consumer, 1, 1, 2, 2, 4, 14,
                top, 1, 2, 2, 14,
                bottom, 1, 2, 2, 14,
                side, 1, 0, 2, 3,
                side, 1, 0, 2, 3,
                side, 2, 0, 14, 3,
                side, 2, 0, 14, 3,
                packedLight, packedOverlay);
        // East wall [14, 1, 2] -> [15, 4, 14]
        PixelBoxRenderer.renderBox(poseStack, consumer, 14, 1, 2, 15, 4, 14,
                top, 1, 2, 2, 14,
                bottom, 1, 2, 2, 14,
                side, 14, 0, 15, 3,
                side, 14, 0, 15, 3,
                side, 2, 0, 14, 3,
                side, 2, 0, 14, 3,
                packedLight, packedOverlay);
        // Long handle [7, 1, 15] -> [9, 3, 27]
        PixelBoxRenderer.renderBox(poseStack, consumer, 7, 1, 15, 9, 3, 27,
                side, 7, 4, 9, 16,
                side, 11, 4, 13, 16,
                side, 3, 14, 5, 16,
                side, 3, 14, 5, 16,
                side, 5, 4, 7, 16,
                side, 9, 4, 11, 16,
                packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void renderCookingPot(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            FarmersDelightKitchenAnimation.UtensilPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(COOKING_POT_TOP_TEX);
        TextureAtlasSprite side = atlas.apply(COOKING_POT_SIDE_TEX);
        TextureAtlasSprite bottom = atlas.apply(COOKING_POT_BOTTOM_TEX);
        TextureAtlasSprite parts = atlas.apply(COOKING_POT_PARTS_TEX);

        // Pot body + handles with subtle boiling squash & lift-compensated micro-tremor
        poseStack.pushPose();
        poseStack.translate(0.5f, pose.bodyOffsetY(), 0.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.bodyRollDeg()));
        poseStack.scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        // Main pot body [2, 0, 2] -> [14, 10, 14]
        PixelBoxRenderer.renderBox(poseStack, consumer, 2, 0, 2, 14, 10, 14,
                top, 2, 2, 14, 14,
                bottom, 2, 2, 14, 14,
                side, 2, 6, 14, 16,
                side, 2, 6, 14, 16,
                side, 2, 6, 14, 16,
                side, 2, 6, 14, 16,
                packedLight, packedOverlay);
        // East handle [14, 7, 5] -> [16, 9, 11]
        PixelBoxRenderer.renderBox(poseStack, consumer, 14, 7, 5, 16, 9, 11,
                parts, 4, 0, 10, 2,
                parts, 4, 2, 10, 4,
                parts, 10, 0, 12, 2,
                parts, 2, 0, 4, 2,
                parts, 4, 2, 10, 4,
                parts, 4, 2, 10, 4,
                packedLight, packedOverlay);
        // West handle [0, 7, 5] -> [2, 9, 11]
        PixelBoxRenderer.renderBox(poseStack, consumer, 0, 7, 5, 2, 9, 11,
                parts, 4, 0, 10, 2,
                parts, 4, 2, 10, 4,
                parts, 2, 0, 4, 2,
                parts, 10, 0, 12, 2,
                parts, 4, 2, 10, 4,
                parts, 4, 2, 10, 4,
                packedLight, packedOverlay);

        // Articulated wooden spoon popping out of the pot while the lid is open
        if (pose.spoonRiseBlocks() > 0.004f) {
            poseStack.pushPose();
            poseStack.translate(8.0f * PX, 4.0f * PX + pose.spoonRiseBlocks(), 8.0f * PX);
            poseStack.mulPose(Axis.ZP.rotationDegrees(pose.spoonTiltDeg()));
            poseStack.translate(-8.0f * PX, -4.0f * PX, -8.0f * PX);
            PixelBoxRenderer.renderBox(poseStack, consumer, 7, 1, 7, 9, 12, 9,
                    parts, 0, 0, 2, 2,
                    parts, 0, 0, 2, 2,
                    parts, 0, 2, 2, 14,
                    parts, 0, 2, 2, 14,
                    parts, 0, 2, 2, 14,
                    parts, 0, 2, 2, 14,
                    packedLight, packedOverlay);
            poseStack.popPose();
        }

        // Articulated iron lid + knob hinged smoothly along the rim at [13.5, 10, 8]
        poseStack.pushPose();
        poseStack.translate(13.5f * PX, 10.0f * PX + pose.lidLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-pose.lidAngleDeg()));
        poseStack.translate(-13.5f * PX, -10.0f * PX, -8.0f * PX);

        // Lid plate [2.5, 10, 2.5] -> [13.5, 11, 13.5]
        PixelBoxRenderer.renderBox(poseStack, consumer, 2.5f, 10, 2.5f, 13.5f, 11, 13.5f,
                bottom, 2, 2, 14, 14,
                bottom, 2, 2, 14, 14,
                side, 2, 6, 14, 7,
                side, 2, 6, 14, 7,
                side, 2, 6, 14, 7,
                side, 2, 6, 14, 7,
                packedLight, packedOverlay);
        // Lid knob [6.5, 11, 6.5] -> [9.5, 12, 9.5]
        PixelBoxRenderer.renderBox(poseStack, consumer, 6.5f, 11, 6.5f, 9.5f, 12, 9.5f,
                parts, 4, 0, 10, 2,
                parts, 4, 0, 10, 2,
                parts, 4, 0, 10, 2,
                parts, 4, 0, 10, 2,
                parts, 4, 0, 10, 2,
                parts, 4, 0, 10, 2,
                packedLight, packedOverlay);
        poseStack.popPose();

        poseStack.popPose();
    }
}
