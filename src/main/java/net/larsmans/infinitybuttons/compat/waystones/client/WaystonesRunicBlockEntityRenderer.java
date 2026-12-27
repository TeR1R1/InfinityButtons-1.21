package net.larsmans.infinitybuttons.compat.waystones.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicBlockEntity;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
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
 * Client-only BlockEntityRenderer for Waystones arcane runic buttons.
 * Renders verified Waystones native stone base textures, fullbright breathing rune overlays,
 * and articulated 3D accents (including the 90-degree rotating Warp Plate lock) across all
 * 24 {@code (AttachFace, Direction)} orientations with smooth {@code partialTick} easing.
 */
public class WaystonesRunicBlockEntityRenderer implements BlockEntityRenderer<WaystonesRunicBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    // Verified Waystones native block textures (1.21.1, 1.21.4, 1.21.5)
    private static final ResourceLocation ANDESITE_WAYSTONE_TEX = waystonesBlock("andesite_waystone");
    private static final ResourceLocation DEEPSLATE_WAYSTONE_TEX = waystonesBlock("deepslate_waystone");
    private static final ResourceLocation BLACKSTONE_WAYSTONE_TEX = waystonesBlock("blackstone_waystone");
    private static final ResourceLocation END_STONE_WAYSTONE_TEX = waystonesBlock("end_stone_waystone");
    private static final ResourceLocation WARP_PLATE_TEX = waystonesBlock("warp_plate");
    private static final ResourceLocation WAYSTONE_RUNES_TEX = waystonesBlock("waystone_runes");
    private static final ResourceLocation WARP_PLATE_RUNES_TEX = waystonesBlock("warp_plate_runes");
    private static final ResourceLocation WARP_PLATE_LOCK_TEX = waystonesBlock("warp_plate_lock");
    private static final ResourceLocation SHARESTONE_RUNES_TEX = waystonesBlock("sharestone_runes");
    private static final ResourceLocation PORTSTONE_RUNES_TEX = waystonesBlock("portstone_runes");

    public WaystonesRunicBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation waystonesBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(WaystonesCompat.WAYSTONES_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            WaystonesRunicBlockEntity blockEntity,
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
            WaystonesRunicBlockEntity blockEntity,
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
            WaystonesRunicBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof WaystonesRunicButton runicButton)) {
            return;
        }

        WaystonesRunicButton.Variant variant = runicButton.getVariant();
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float phaseTicks = blockEntity.getInterpolatedPhaseTicks(partialTick);
        float ambientTicks = blockEntity.getInterpolatedAmbientTicks(partialTick);
        float afterglow = blockEntity.getAfterglowFactor(partialTick);
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        WaystonesRunicAnimation.RunicButtonPose pose = WaystonesRunicAnimation.solvePose(
                variant, progress, phaseTicks, ambientTicks, pressed, afterglow
        );

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        // Apply tactile squash-and-stretch and spring micro-tilt anchored at the button base center
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderBaseButton(poseStack, bufferSource, atlas, variant, pose, packedLight, packedOverlay);
        renderRunicOverlay(poseStack, bufferSource, atlas, variant, pose, packedOverlay);
        renderRunicAccent(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);

        poseStack.popPose();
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

    private static void renderBaseButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        ResourceLocation baseTex = switch (variant) {
            case WAYSTONE, SHARESTONE, PORTSTONE -> ANDESITE_WAYSTONE_TEX;
            case DEEPSLATE_WAYSTONE -> DEEPSLATE_WAYSTONE_TEX;
            case BLACKSTONE_WAYSTONE -> BLACKSTONE_WAYSTONE_TEX;
            case END_STONE_WAYSTONE -> END_STONE_WAYSTONE_TEX;
            case WARP_PLATE_LOCK -> WARP_PLATE_TEX;
        };

        TextureAtlasSprite sprite = atlas.apply(baseTex);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);
    }

    private static void renderRunicOverlay(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedOverlay
    ) {
        ResourceLocation overlayId = switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> WAYSTONE_RUNES_TEX;
            case WARP_PLATE_LOCK -> WARP_PLATE_RUNES_TEX;
            case SHARESTONE -> SHARESTONE_RUNES_TEX;
            case PORTSTONE -> PORTSTONE_RUNES_TEX;
        };
        TextureAtlasSprite overlay = atlas.apply(overlayId);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );

        int glowAlpha = Math.max(32, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));
        int r;
        int g;
        int b;
        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                r = 215;
                g = 185;
                b = 255;
            }
            case WARP_PLATE_LOCK -> {
                r = 140;
                g = 248;
                b = 242;
            }
            case SHARESTONE -> {
                r = 232;
                g = 170;
                b = 255;
            }
            case PORTSTONE -> {
                r = 155;
                g = 232;
                b = 255;
            }
            default -> {
                r = 255;
                g = 255;
                b = 255;
            }
        }

        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.scale(pose.glowScale(), 1.0f, pose.glowScale());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderBox(poseStack, consumer, 3.92f, 0.02f, 3.92f, 12.08f, h + 0.06f, 12.08f,
                overlay, 4.0f, 4.0f, 12.0f, 12.0f,
                overlay, 4.0f, 4.0f, 12.0f, 12.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                r, g, b, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);

        poseStack.popPose();
    }

    private static void renderRunicAccent(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            boolean pressed,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        float h = pose.buttonHeightPx();
        float lift = pose.accentLiftPx();
        int glowAlpha = Math.max(48, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));

        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                // Raised arcane sigil plate pulsing at fullbright on the top face
                TextureAtlasSprite runeSprite = atlas.apply(WAYSTONE_RUNES_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                renderBox(poseStack, consumer,
                        5.4f, h, 5.4f, 10.6f, h + 0.24f + lift * 0.5f, 10.6f,
                        runeSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        runeSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        220, 190, 255, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
            }
            case WARP_PLATE_LOCK -> {
                // Rotating 90-degree Warp Plate lock clasp that lifts slightly when toggled ON
                TextureAtlasSprite lockSprite = atlas.apply(WARP_PLATE_LOCK_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                renderBox(poseStack, consumer,
                        5.5f, baseY, 6.2f, 10.5f, baseY + 0.65f, 9.8f,
                        lockSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                        lockSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                        lockSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        lockSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        lockSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        lockSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        255, 255, 255, 255,
                        pressed ? LightTexture.FULL_BRIGHT : packedLight, packedOverlay, !pressed);
                poseStack.popPose();
            }
            case SHARESTONE, PORTSTONE -> {
                // Resonating levitating rune crest spinning while active
                TextureAtlasSprite crestSprite = atlas.apply(
                        variant == WaystonesRunicButton.Variant.SHARESTONE ? SHARESTONE_RUNES_TEX : PORTSTONE_RUNES_TEX
                );
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                int cr = variant == WaystonesRunicButton.Variant.SHARESTONE ? 235 : 155;
                int cg = variant == WaystonesRunicButton.Variant.SHARESTONE ? 175 : 235;
                int cb = 255;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                renderBox(poseStack, consumer,
                        6.2f, baseY, 6.2f, 9.8f, baseY + 0.62f, 9.8f,
                        crestSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crestSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        cr, cg, cb, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
                poseStack.popPose();
            }
        }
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
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean shadeFaces
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;
        PoseStack.Pose pose = poseStack.last();

        float sUp = 1.0f;
        float sDown = shadeFaces ? 0.5f : 1.0f;
        float sNs = shadeFaces ? 0.8f : 1.0f;
        float sEw = shadeFaces ? 0.6f : 1.0f;

        // Up (+Y)
        emitQuad(pose, consumer, upSprite, upU1, upV1, upU2, upV2,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                0, 1, 0, r, g, b, a, sUp, packedLight, packedOverlay);
        // Down (-Y)
        emitQuad(pose, consumer, downSprite, dnU1, dnV1, dnU2, dnV2,
                x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                0, -1, 0, r, g, b, a, sDown, packedLight, packedOverlay);
        // North (-Z)
        emitQuad(pose, consumer, northSprite, nU1, nV1, nU2, nV2,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0, 0, -1, r, g, b, a, sNs, packedLight, packedOverlay);
        // South (+Z)
        emitQuad(pose, consumer, southSprite, sU1, sV1, sU2, sV2,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0, 0, 1, r, g, b, a, sNs, packedLight, packedOverlay);
        // West (-X)
        emitQuad(pose, consumer, westSprite, wU1, wV1, wU2, wV2,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1, 0, 0, r, g, b, a, sEw, packedLight, packedOverlay);
        // East (+X)
        emitQuad(pose, consumer, eastSprite, eU1, eV1, eU2, eV2,
                x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                1, 0, 0, r, g, b, a, sEw, packedLight, packedOverlay);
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
            int r, int g, int b, int a,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = sprite.getU(u1Px * PX);
        float v1 = sprite.getV(v1Px * PX);
        float u2 = sprite.getU(u2Px * PX);
        float v2 = sprite.getV(v2Px * PX);
        int cr = Math.round(r * shade);
        int cg = Math.round(g * shade);
        int cb = Math.round(b * shade);

        consumer.addVertex(pose, x1, y1, z1).setColor(cr, cg, cb, a).setUv(u1, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(cr, cg, cb, a).setUv(u1, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(cr, cg, cb, a).setUv(u2, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x4, y4, z4).setColor(cr, cg, cb, a).setUv(u2, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
    }
}
