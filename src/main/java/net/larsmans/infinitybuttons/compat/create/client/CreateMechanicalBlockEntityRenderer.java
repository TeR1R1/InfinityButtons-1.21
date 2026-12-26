package net.larsmans.infinitybuttons.compat.create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalAnimation;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalBlockEntity;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

import java.util.function.Function;

/**
 * Client-only {@link BlockEntityRenderer} for Create mechanical buttons.
 * Renders articulated moving parts (rotating brass handwheel & plunging stem,
 * pressurized copper whistle cap & fluttering gauge needle, ratcheting cogwheel &
 * plunging andesite piston) across all 24 {@code (AttachFace, Direction)} orientations
 * with smooth {@code partialTick}-interpolated nonlinear easing curves.
 */
public class CreateMechanicalBlockEntityRenderer implements BlockEntityRenderer<CreateMechanicalBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    // Verified create-1.21.1-6.0.10-281 block textures
    private static final ResourceLocation TEX_BRASS = createBlock("brass_block");
    private static final ResourceLocation TEX_HANDLE = createBlock("valve_handle/valve_handle_copper");
    private static final ResourceLocation TEX_WHISTLE = createBlock("whistle");
    private static final ResourceLocation TEX_COGWHEEL = createBlock("cogwheel");
    private static final ResourceLocation TEX_IRON = createBlock("industrial_iron_block");
    private static final ResourceLocation TEX_IRON_TOP = createBlock("industrial_iron_block_top");
    private static final ResourceLocation TEX_BRIDGE = createBlock("redstone_bridge");
    private static final ResourceLocation TEX_BRIDGE_POWERED = createBlock("redstone_bridge_powered");

    public CreateMechanicalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation createBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateCompat.CREATE_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            CreateMechanicalBlockEntity blockEntity,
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
    @Override
    public void render(
            CreateMechanicalBlockEntity blockEntity,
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
            CreateMechanicalBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof CreateMechanicalButton mechanicalButton)) {
            return;
        }

        CreateMechanicalButton.MechanismStyle style = mechanicalButton.getStyle();
        boolean pressed = state.hasProperty(CreateMechanicalButton.PRESSED)
                && state.getValue(CreateMechanicalButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        float activeTicks = blockEntity.getInterpolatedActiveTicks(partialTick);
        float releaseTicks = blockEntity.getInterpolatedReleaseTicks(partialTick);
        CreateMechanicalAnimation.MechanicalPose pose = CreateMechanicalAnimation.solvePose(
                style, pressed, activeTicks, releaseTicks, mechanicalButton.getPressTicks()
        );

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        switch (style) {
            case BRASS_VALVE -> renderBrassValve(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case COPPER_PRESSURE_VALVE -> renderCopperPressureValve(
                    poseStack, consumer, atlas, pose, packedLight, packedOverlay
            );
            case ANDESITE_MECHANICAL -> renderAndesiteMechanical(
                    poseStack, consumer, atlas, pose, pressed, packedLight, packedOverlay
            );
        }

        poseStack.popPose();
    }

    private static void applyFaceAndFacingTransform(PoseStack poseStack, AttachFace face, Direction facing) {
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        switch (face) {
            case WALL -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            case CEILING -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
            case FLOOR -> {
            }
        }
        poseStack.translate(-0.5f, -0.5f, -0.5f);
    }

    private static float facingToYRot(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }

    private static void renderBrassValve(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            CreateMechanicalAnimation.MechanicalPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite brass = atlas.apply(TEX_BRASS);
        TextureAtlasSprite handle = atlas.apply(TEX_HANDLE);

        float plunge = (pose.plungePx() + pose.microTremorPx()) * PX;

        poseStack.pushPose();
        poseStack.translate(0.5f, -plunge, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.wheelAngleDeg()));
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        // Central brass stem [7, 2.5, 7] -> [9, 5.2, 9]
        renderUniformBox(poseStack, consumer, 7.0f, 2.5f, 7.0f, 9.0f, 5.2f, 9.0f, brass, packedLight, packedOverlay);
        // Central hub cap [6.5, 5.0, 6.5] -> [9.5, 6.0, 9.5]
        renderUniformBox(poseStack, consumer, 6.5f, 5.0f, 6.5f, 9.5f, 6.0f, 9.5f, brass, packedLight, packedOverlay);

        // 4-spoke copper/brass handwheel spokes
        renderUniformBox(poseStack, consumer, 7.3f, 4.9f, 4.2f, 8.7f, 5.7f, 11.8f, handle, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 4.2f, 4.9f, 7.3f, 11.8f, 5.7f, 8.7f, handle, packedLight, packedOverlay);

        // Handwheel outer rim segments
        renderUniformBox(poseStack, consumer, 4.0f, 4.8f, 4.0f, 12.0f, 5.8f, 5.0f, handle, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 4.0f, 4.8f, 11.0f, 12.0f, 5.8f, 12.0f, handle, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 4.0f, 4.8f, 5.0f, 5.0f, 5.8f, 11.0f, handle, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 11.0f, 4.8f, 5.0f, 12.0f, 5.8f, 11.0f, handle, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void renderCopperPressureValve(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            CreateMechanicalAnimation.MechanicalPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite whistle = atlas.apply(TEX_WHISTLE);
        TextureAtlasSprite brass = atlas.apply(TEX_BRASS);

        float plunge = (pose.plungePx() + pose.microTremorPx()) * PX;

        // Plunging & shuddering steam whistle pressure cap
        poseStack.pushPose();
        poseStack.translate(0.0f, -plunge, 0.0f);
        renderUniformBox(poseStack, consumer, 5.5f, 4.2f, 5.5f, 10.5f, 5.9f, 10.5f, whistle, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 6.8f, 5.9f, 6.8f, 9.2f, 6.3f, 9.2f, brass, packedLight, packedOverlay);
        poseStack.popPose();

        // Articulated brass pressure gauge dial needle pivoting at (8.0, 3.5, 3.35)
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 3.5f * PX, 3.35f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.needleAngleDeg()));
        poseStack.translate(-8.0f * PX, -3.5f * PX, -3.35f * PX);
        renderUniformBox(poseStack, consumer, 7.65f, 3.3f, 3.22f, 8.35f, 4.75f, 3.48f, brass, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderAndesiteMechanical(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            CreateMechanicalAnimation.MechanicalPose pose,
            boolean pressed,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite cogwheel = atlas.apply(TEX_COGWHEEL);
        TextureAtlasSprite iron = atlas.apply(TEX_IRON);
        TextureAtlasSprite ironTop = atlas.apply(TEX_IRON_TOP);
        TextureAtlasSprite indicator = atlas.apply(pressed ? TEX_BRIDGE_POWERED : TEX_BRIDGE);

        // Rotating exposed cogwheel rim
        poseStack.pushPose();
        poseStack.translate(0.5f, 2.5f * PX, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.wheelAngleDeg()));
        poseStack.translate(-0.5f, -2.5f * PX, -0.5f);
        renderUniformBox(poseStack, consumer, 4.2f, 1.9f, 4.2f, 11.8f, 3.05f, 11.8f, cogwheel, packedLight, packedOverlay);
        poseStack.popPose();

        // Plunging industrial iron piston + redstone bridge indicator cap
        float plunge = (pose.plungePx() + pose.microTremorPx()) * PX;
        poseStack.pushPose();
        poseStack.translate(0.0f, -plunge, 0.0f);
        renderBox(poseStack, consumer, 5.0f, 3.0f, 5.0f, 11.0f, 5.7f, 11.0f,
                ironTop, 5.0f, 5.0f, 11.0f, 11.0f,
                iron, 5.0f, 5.0f, 11.0f, 11.0f,
                iron, 5.0f, 10.3f, 11.0f, 13.0f,
                iron, 5.0f, 10.3f, 11.0f, 13.0f,
                iron, 5.0f, 10.3f, 11.0f, 13.0f,
                iron, 5.0f, 10.3f, 11.0f, 13.0f,
                packedLight, packedOverlay);

        int indicatorLight = (pressed || pose.indicatorGlow() > 0.35f) ? LightTexture.FULL_BRIGHT : packedLight;
        renderUniformBox(poseStack, consumer, 6.2f, 5.65f, 6.2f, 9.8f, 6.08f, 9.8f,
                indicator, indicatorLight, packedOverlay);
        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderUniformBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite sprite,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = Math.max(0.0f, Math.min(16.0f, x1Px));
        float u2 = Math.max(0.0f, Math.min(16.0f, x2Px));
        float v1 = Math.max(0.0f, Math.min(16.0f, z1Px));
        float v2 = Math.max(0.0f, Math.min(16.0f, z2Px));
        float sideV1 = Math.max(0.0f, Math.min(16.0f, 16.0f - y2Px));
        float sideV2 = Math.max(0.0f, Math.min(16.0f, 16.0f - y1Px));
        renderBox(poseStack, consumer, x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                sprite, u1, v1, u2, v2,
                sprite, u1, v1, u2, v2,
                sprite, u1, sideV1, u2, sideV2,
                sprite, u1, sideV1, u2, sideV2,
                sprite, v1, sideV1, v2, sideV2,
                sprite, v1, sideV1, v2, sideV2,
                packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite upSprite, float upU1, float upV1, float upU2, float upV2,
            TextureAtlasSprite downSprite, float dnU1, float dnV1, float dnU2, float dnV2,
            TextureAtlasSprite northSprite, float nU1, float nV1, float nU2, float nV2,
            TextureAtlasSprite southSprite, float sU1, float sV1, float sU2, float sV2,
            TextureAtlasSprite westSprite, float wU1, float wV1, float wU2, float wV2,
            TextureAtlasSprite eastSprite, float eU1, float eV1, float eU2, float eV2,
            int packedLight,
            int packedOverlay
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;
        PoseStack.Pose pose = poseStack.last();

        // Up (+Y, shade 1.0)
        emitQuad(pose, consumer, upSprite, upU1, upV1, upU2, upV2,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                0, 1, 0, 1.0f, packedLight, packedOverlay);
        // Down (-Y, shade 0.5)
        emitQuad(pose, consumer, downSprite, dnU1, dnV1, dnU2, dnV2,
                x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                0, -1, 0, 0.5f, packedLight, packedOverlay);
        // North (-Z, shade 0.8)
        emitQuad(pose, consumer, northSprite, nU1, nV1, nU2, nV2,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0, 0, -1, 0.8f, packedLight, packedOverlay);
        // South (+Z, shade 0.8)
        emitQuad(pose, consumer, southSprite, sU1, sV1, sU2, sV2,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0, 0, 1, 0.8f, packedLight, packedOverlay);
        // West (-X, shade 0.6)
        emitQuad(pose, consumer, westSprite, wU1, wV1, wU2, wV2,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1, 0, 0, 0.6f, packedLight, packedOverlay);
        // East (+X, shade 0.6)
        emitQuad(pose, consumer, eastSprite, eU1, eV1, eU2, eV2,
                x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                1, 0, 0, 0.6f, packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float u1Px, float v1Px, float u2Px, float v2Px,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float nx, float ny, float nz,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = sprite.getU(u1Px * PX);
        float v1 = sprite.getV(v1Px * PX);
        float u2 = sprite.getU(u2Px * PX);
        float v2 = sprite.getV(v2Px * PX);
        int c = (int) (shade * 255.0f);

        consumer.addVertex(pose, x1, y1, z1).setColor(c, c, c, 255).setUv(u1, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(c, c, c, 255).setUv(u1, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(c, c, c, 255).setUv(u2, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x4, y4, z4).setColor(c, c, c, 255).setUv(u2, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
    }
}
