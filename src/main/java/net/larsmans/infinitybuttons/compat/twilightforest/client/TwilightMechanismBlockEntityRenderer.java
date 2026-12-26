package net.larsmans.infinitybuttons.compat.twilightforest.client;

//? if neoforge {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightBossTrophyButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightMechanismAnimation;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightMechanismBlockEntity;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Client-only {@link BlockEntityRenderer} for Twilight Forest interactive Boss Trophies,
 * Carminite Reactor core pulse overlay, and Firefly/Cicada Jar buttons.
 * Uses {@code partialTick}-interpolated nonlinear easing curves from {@link TwilightMechanismAnimation}
 * and verified block textures from Twilight Forest's texture atlas.
 */
public class TwilightMechanismBlockEntityRenderer implements BlockEntityRenderer<TwilightMechanismBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    private record TrophyTextures(
            ResourceLocation plaque,
            ResourceLocation trim,
            ResourceLocation head,
            ResourceLocation accent
    ) {
    }

    private static final Map<TwilightBossTrophyButton.BossTrophyType, TrophyTextures> TROPHY_TEXTURES =
            createTrophyTextures();

    private static final ResourceLocation CARMINITE_CORE_TEX = tfBlock("carminite_block");
    private static final ResourceLocation CARMINITE_CORE_GLOW_TEX = tfBlock("carminite_block_overlay");

    private static final ResourceLocation JAR_SIDE_TEX = tfBlock("jar_side");
    private static final ResourceLocation JAR_TOP_TEX = tfBlock("jar_top");
    private static final ResourceLocation JAR_BOTTOM_TEX = tfBlock("jar_bottom");
    private static final ResourceLocation LID_TOP_TEX = tfBlock("canopy_log_top");
    private static final ResourceLocation LID_SIDE_TEX = tfBlock("canopy_log");
    private static final ResourceLocation FIREFLY_CORK_TEX = tfBlock("firefly_jar_cork");
    private static final ResourceLocation CICADA_CORK_TEX = tfBlock("cicada_jar_cork");
    private static final ResourceLocation FIREFLY_CRITTER_TEX = tfBlock("firefly");
    private static final ResourceLocation CICADA_CRITTER_TEX = tfBlock("cicada");

    public TwilightMechanismBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Map<TwilightBossTrophyButton.BossTrophyType, TrophyTextures> createTrophyTextures() {
        EnumMap<TwilightBossTrophyButton.BossTrophyType, TrophyTextures> map =
                new EnumMap<>(TwilightBossTrophyButton.BossTrophyType.class);
        map.put(TwilightBossTrophyButton.BossTrophyType.NAGA, new TrophyTextures(
                tfBlock("mazestone_brick"),
                tfBlock("steeleaf_block"),
                tfBlock("pedestal/naga"),
                tfBlock("nagastone_face_left")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.LICH, new TrophyTextures(
                tfBlock("towerwood"),
                tfBlock("ironwood_block"),
                tfBlock("pedestal/lich"),
                tfBlock("pedestal/top")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.MINOSHROOM, new TrophyTextures(
                tfBlock("mazestone_brick"),
                tfBlock("underbrick"),
                ResourceLocation.withDefaultNamespace("block/red_mushroom_block"),
                tfBlock("underbrick")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.HYDRA, new TrophyTextures(
                tfBlock("underbrick"),
                tfBlock("fiery_block"),
                tfBlock("pedestal/hydra"),
                tfBlock("fiery_block")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.KNIGHT_PHANTOM, new TrophyTextures(
                tfBlock("underbrick"),
                tfBlock("knightmetal_block"),
                tfBlock("knightmetal_block"),
                tfBlock("ironwood_block")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.UR_GHAST, new TrophyTextures(
                tfBlock("encased_towerwood"),
                tfBlock("carminite_block"),
                tfBlock("pedestal/ur-ghast"),
                tfBlock("carminite_block")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.ALPHA_YETI, new TrophyTextures(
                tfBlock("castle_brick"),
                tfBlock("aurora_block_0"),
                tfBlock("arctic_fur_block"),
                tfBlock("aurora_block_0")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.SNOW_QUEEN, new TrophyTextures(
                tfBlock("castle_brick"),
                tfBlock("aurora_block_0"),
                tfBlock("pedestal/snow_queen"),
                tfBlock("aurora_block_0")
        ));
        map.put(TwilightBossTrophyButton.BossTrophyType.QUEST_RAM, new TrophyTextures(
                tfBlock("wood/planks_twilight_oak_0"),
                tfBlock("ironwood_block"),
                tfBlock("aurora_block_0"),
                tfBlock("pedestal/top")
        ));
        return map;
    }

    private static ResourceLocation tfBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            TwilightMechanismBlockEntity blockEntity,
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
            TwilightMechanismBlockEntity blockEntity,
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
            TwilightMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        Block block = state.getBlock();
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float phaseTicks = blockEntity.getInterpolatedPhaseTicks(partialTick);
        float ageTicks = blockEntity.getInterpolatedAgeTicks(partialTick);
        boolean pressed = state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
        Direction facing = state.hasProperty(AbstractHorizontalButton.FACING)
                ? state.getValue(AbstractHorizontalButton.FACING)
                : Direction.NORTH;

        if (block instanceof CarminiteReactorButton && !pressed && progress <= 0.005f) {
            return;
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        if (block instanceof TwilightBossTrophyButton trophyButton) {
            TwilightMechanismAnimation.BossTrophyPose pose =
                    TwilightMechanismAnimation.solveBossTrophyPose(progress, phaseTicks, ageTicks, pressed);
            renderBossTrophy(poseStack, consumer, atlas, trophyButton.getBossType(), pose, packedLight, packedOverlay);
        } else if (block instanceof CarminiteReactorButton) {
            TwilightMechanismAnimation.CarminiteReactorPose pose =
                    TwilightMechanismAnimation.solveCarminiteReactorPose(progress, phaseTicks, ageTicks, pressed);
            renderCarminiteCore(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
        } else if (block instanceof TwilightJarButton jarButton) {
            TwilightMechanismAnimation.JarPose pose =
                    TwilightMechanismAnimation.solveJarPose(jarButton.getJarType(), progress, phaseTicks, ageTicks, pressed);
            renderJar(poseStack, consumer, atlas, jarButton.getJarType(), pose, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    private static float facingToYRot(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }

    private static int blendWithFullBright(int packedLight, float glowIntensity) {
        if (glowIntensity <= 0.01f) {
            return packedLight;
        }
        int blockLight = LightTexture.block(packedLight);
        int skyLight = LightTexture.sky(packedLight);
        int boostedBlock = Math.min(15, Math.round(blockLight + (15 - blockLight) * glowIntensity));
        return LightTexture.pack(boostedBlock, skyLight);
    }

    private static void renderBossTrophy(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            TwilightBossTrophyButton.BossTrophyType bossType,
            TwilightMechanismAnimation.BossTrophyPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TrophyTextures textures = TROPHY_TEXTURES.get(bossType);
        TextureAtlasSprite plaque = atlas.apply(textures.plaque());
        TextureAtlasSprite trim = atlas.apply(textures.trim());
        TextureAtlasSprite head = atlas.apply(textures.head());
        TextureAtlasSprite accent = atlas.apply(textures.accent());
        int activeLight = blendWithFullBright(packedLight, pose.glowIntensity());

        // Wall plaque + decorative trim with subtle press recoil
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.0f, pose.plaqueRecoilPx() * PX);
        renderBox(poseStack, consumer, 2, 2, 14, 14, 14, 16,
                plaque, 2, 14, 14, 16,
                plaque, 2, 0, 14, 2,
                plaque, 2, 2, 14, 14,
                plaque, 2, 2, 14, 14,
                plaque, 14, 2, 16, 14,
                plaque, 0, 2, 2, 14,
                packedLight, packedOverlay);
        renderBox(poseStack, consumer, 3, 3, 13, 13, 13, 14,
                trim, 3, 13, 13, 14,
                trim, 3, 2, 13, 3,
                trim, 3, 3, 13, 13,
                trim, 3, 3, 13, 13,
                trim, 13, 3, 14, 13,
                trim, 2, 3, 3, 13,
                activeLight, packedOverlay);
        poseStack.popPose();

        // Sculpted boss head with nonlinear press-in, tilt-up, roar tremor, and squash-stretch
        poseStack.pushPose();
        poseStack.translate(0.5f, 8.5f * PX, (13.2f + pose.headRecessPx()) * PX);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.headPitchDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.headRollDeg()));
        poseStack.scale(pose.headScaleXZ(), pose.headScaleY(), pose.headScaleXZ());
        poseStack.translate(-0.5f, -8.5f * PX, -13.2f * PX);

        renderBox(poseStack, consumer, 4, 5.5f, 8.5f, 12, 13, 13.5f,
                accent, 4, 4, 12, 12,
                accent, 4, 4, 12, 12,
                head, 0, 0, 16, 16,
                accent, 4, 4, 12, 12,
                accent, 4, 4, 12, 12,
                accent, 4, 4, 12, 12,
                activeLight, packedOverlay);

        // Articulated lower jaw hinged at the back of the throat [8, 5.5, 13.2]
        poseStack.pushPose();
        poseStack.translate(0.5f, 5.5f * PX, 13.2f * PX);
        poseStack.mulPose(Axis.XP.rotationDegrees(-pose.jawOpenDeg()));
        poseStack.translate(-0.5f, -5.5f * PX, -13.2f * PX);
        renderBox(poseStack, consumer, 5, 3.5f, 9.5f, 11, 5.5f, 13.5f,
                accent, 4, 8, 12, 12,
                accent, 4, 8, 12, 12,
                accent, 4, 12, 12, 16,
                accent, 4, 12, 12, 16,
                accent, 8, 12, 12, 16,
                accent, 4, 12, 8, 16,
                activeLight, packedOverlay);
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderCarminiteCore(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            TwilightMechanismAnimation.CarminiteReactorPose pose,
            int packedLight,
            int packedOverlay
    ) {
        if (pose.coreExtensionPx() <= 0.01f) {
            return;
        }
        TextureAtlasSprite core = atlas.apply(CARMINITE_CORE_TEX);
        TextureAtlasSprite glow = atlas.apply(CARMINITE_CORE_GLOW_TEX);
        int coreLight = blendWithFullBright(packedLight, pose.glowIntensity());

        poseStack.pushPose();
        // Pivot on the front face center [8, 8, 0] and pop the pulsing core outward along -Z
        poseStack.translate(0.5f, 0.5f, -pose.coreExtensionPx() * PX * 0.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.coreTwistDeg()));
        poseStack.scale(pose.coreScale(), pose.coreScale(), 1.0f);
        poseStack.translate(-0.5f, -0.5f, 0.0f);

        float zMin = -pose.coreExtensionPx() * 0.5f;
        float zMax = pose.coreExtensionPx() * 0.5f + 0.15f;
        renderBox(poseStack, consumer, 4, 4, zMin, 12, 12, zMax,
                core, 4, 3, 12, 4,
                core, 4, 12, 12, 13,
                core, 4, 4, 12, 12,
                core, 4, 4, 12, 12,
                core, 12, 4, 13, 12,
                core, 3, 4, 4, 12,
                coreLight, packedOverlay);

        // Emissive carminite vein overlay slightly inflated to prevent z-fighting
        float pad = 0.04f;
        renderBox(poseStack, consumer, 4 - pad, 4 - pad, zMin - pad, 12 + pad, 12 + pad, zMax + pad,
                glow, 4, 3, 12, 4,
                glow, 4, 12, 12, 13,
                glow, 4, 4, 12, 12,
                glow, 4, 4, 12, 12,
                glow, 12, 4, 13, 12,
                glow, 3, 4, 4, 12,
                LightTexture.FULL_BRIGHT, packedOverlay);

        poseStack.popPose();
    }

    private static void renderJar(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            TwilightJarButton.JarType jarType,
            TwilightMechanismAnimation.JarPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite jarSide = atlas.apply(JAR_SIDE_TEX);
        TextureAtlasSprite jarTop = atlas.apply(JAR_TOP_TEX);
        TextureAtlasSprite jarBottom = atlas.apply(JAR_BOTTOM_TEX);
        TextureAtlasSprite lidTop = atlas.apply(LID_TOP_TEX);
        TextureAtlasSprite lidSide = atlas.apply(LID_SIDE_TEX);
        TextureAtlasSprite cork = atlas.apply(
                jarType == TwilightJarButton.JarType.FIREFLY ? FIREFLY_CORK_TEX : CICADA_CORK_TEX
        );
        TextureAtlasSprite critter = atlas.apply(
                jarType == TwilightJarButton.JarType.FIREFLY ? FIREFLY_CRITTER_TEX : CICADA_CRITTER_TEX
        );
        int critterLight = blendWithFullBright(packedLight, pose.glowIntensity());

        // Jar assembly with subtle press squash-stretch
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.scale(pose.jarScaleXZ(), pose.jarScaleY(), pose.jarScaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        // Floating/chirping critter inside the glass jar
        poseStack.pushPose();
        poseStack.translate(
                (8.0f + pose.critterOffsetX()) * PX,
                (6.5f + pose.critterOffsetY()) * PX,
                (8.0f + pose.critterOffsetZ()) * PX
        );
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.critterYawDeg()));
        poseStack.scale(pose.critterScale(), pose.critterScale(), pose.critterScale());
        poseStack.translate(-8.0f * PX, -6.5f * PX, -8.0f * PX);
        renderBox(poseStack, consumer, 5.5f, 4, 5.5f, 10.5f, 9, 10.5f,
                critter, 0, 0, 16, 16,
                critter, 0, 0, 16, 16,
                critter, 0, 0, 16, 16,
                critter, 0, 0, 16, 16,
                critter, 0, 0, 16, 16,
                critter, 0, 0, 16, 16,
                critterLight, packedOverlay);
        poseStack.popPose();

        // Wooden cork lid depressing smoothly into the jar neck
        poseStack.pushPose();
        poseStack.translate(0.5f, (14.0f - pose.corkDepressPx()) * PX, 0.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.corkTiltDeg()));
        poseStack.translate(-0.5f, -14.0f * PX, -0.5f);
        renderBox(poseStack, consumer, 4, 12, 4, 12, 16, 12,
                cork, 4, 4, 12, 12,
                lidTop, 4, 4, 12, 12,
                lidSide, 4, 0, 12, 4,
                lidSide, 4, 0, 12, 4,
                lidSide, 4, 0, 12, 4,
                lidSide, 4, 0, 12, 4,
                packedLight, packedOverlay);
        poseStack.popPose();

        // Outer glass mason jar body
        renderBox(poseStack, consumer, 3, 0, 3, 13, 14, 13,
                jarTop, 0, 0, 16, 16,
                jarBottom, 0, 0, 16, 16,
                jarSide, 0, 0, 16, 16,
                jarSide, 0, 0, 16, 16,
                jarSide, 0, 0, 16, 16,
                jarSide, 0, 0, 16, 16,
                packedLight, packedOverlay);

        poseStack.popPose();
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

        emitQuad(pose, consumer, upSprite, upU1, upV1, upU2, upV2,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                0, 1, 0, 1.0f, packedLight, packedOverlay);
        emitQuad(pose, consumer, downSprite, dnU1, dnV1, dnU2, dnV2,
                x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                0, -1, 0, 0.5f, packedLight, packedOverlay);
        emitQuad(pose, consumer, northSprite, nU1, nV1, nU2, nV2,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0, 0, -1, 0.8f, packedLight, packedOverlay);
        emitQuad(pose, consumer, southSprite, sU1, sV1, sU2, sV2,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0, 0, 1, 0.8f, packedLight, packedOverlay);
        emitQuad(pose, consumer, westSprite, wU1, wV1, wU2, wV2,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1, 0, 0, 0.6f, packedLight, packedOverlay);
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
//?}
