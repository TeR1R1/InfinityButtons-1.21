package net.larsmans.infinitybuttons.compat.chipped.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchAnimation;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchBlockEntity;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

import java.util.function.Function;

/**
 * Client-only BlockEntityRenderer for Chipped interactive workbench buttons.
 * Renders multi-part articulated craft benches using safe vanilla block atlas textures
 * with smooth {@code partialTick}-interpolated nonlinear easing animations.
 */
public class ChippedWorkbenchBlockEntityRenderer implements BlockEntityRenderer<ChippedWorkbenchBlockEntity> {

    private static final ResourceLocation OAK_PLANKS = mcBlock("oak_planks");
    private static final ResourceLocation SPRUCE_PLANKS = mcBlock("spruce_planks");
    private static final ResourceLocation DARK_OAK_PLANKS = mcBlock("dark_oak_planks");
    private static final ResourceLocation CRAFTING_TOP = mcBlock("crafting_table_top");
    private static final ResourceLocation BREWING_STAND = mcBlock("brewing_stand");
    private static final ResourceLocation BREWING_BASE = mcBlock("brewing_stand_base");
    private static final ResourceLocation AMETHYST = mcBlock("amethyst_block");
    private static final ResourceLocation TERRACOTTA = mcBlock("terracotta");
    private static final ResourceLocation MOSS_BLOCK = mcBlock("moss_block");
    private static final ResourceLocation IRON_BLOCK = mcBlock("iron_block");
    private static final ResourceLocation BLAST_FURNACE_FRONT = mcBlock("blast_furnace_front_on");
    private static final ResourceLocation BLAST_FURNACE_SIDE = mcBlock("blast_furnace_side");
    private static final ResourceLocation BLAST_FURNACE_TOP = mcBlock("blast_furnace_top");
    private static final ResourceLocation ORANGE_GLASS = mcBlock("orange_stained_glass");
    private static final ResourceLocation LOOM_TOP = mcBlock("loom_top");
    private static final ResourceLocation LOOM_FRONT = mcBlock("loom_front");
    private static final ResourceLocation LOOM_SIDE = mcBlock("loom_side");
    private static final ResourceLocation RED_WOOL = mcBlock("red_wool");
    private static final ResourceLocation STONECUTTER_TOP = mcBlock("stonecutter_top");
    private static final ResourceLocation STONECUTTER_SIDE = mcBlock("stonecutter_side");
    private static final ResourceLocation SMOOTH_STONE = mcBlock("smooth_stone");
    private static final ResourceLocation SMITHING_TOP = mcBlock("smithing_table_top");
    private static final ResourceLocation SMITHING_SIDE = mcBlock("smithing_table_side");
    private static final ResourceLocation COPPER_BLOCK = mcBlock("copper_block");
    private static final ResourceLocation REDSTONE_LAMP_ON = mcBlock("redstone_lamp_on");

    private static final float PX = 1.0f / 16.0f;

    public ChippedWorkbenchBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation mcBlock(String path) {
        return ResourceLocation.withDefaultNamespace("block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            ChippedWorkbenchBlockEntity blockEntity,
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
            ChippedWorkbenchBlockEntity blockEntity,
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
            ChippedWorkbenchBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof ChippedWorkbenchButton workbenchButton)) {
            return;
        }

        ChippedWorkbenchButton.WorkbenchType type = workbenchButton.getWorkbenchType();
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float phaseTicks = blockEntity.getInterpolatedPhaseTicks(partialTick);
        boolean pressed = state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
        Direction facing = state.hasProperty(AbstractHorizontalButton.FACING)
                ? state.getValue(AbstractHorizontalButton.FACING)
                : Direction.NORTH;

        ChippedWorkbenchAnimation.WorkbenchPose pose =
                ChippedWorkbenchAnimation.solvePose(type, progress, phaseTicks, pressed);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));

        poseStack.pushPose();
        poseStack.translate(0.5f, pose.bodyOffsetY(), 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        poseStack.scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        switch (type) {
            case ALCHEMY_BENCH -> renderAlchemyBench(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case BOTANIST_WORKBENCH -> renderBotanistWorkbench(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case CARPENTERS_TABLE -> renderCarpentersTable(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case GLASSBLOWER -> renderGlassblower(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case LOOM_TABLE -> renderLoomTable(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case MASON_TABLE -> renderMasonTable(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
            case TINKERING_TABLE -> renderTinkeringTable(poseStack, consumer, atlas, pose, packedLight, packedOverlay);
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

    private static void renderTableBase(
            PoseStack poseStack,
            VertexConsumer consumer,
            TextureAtlasSprite topSprite,
            TextureAtlasSprite sideSprite,
            TextureAtlasSprite legSprite,
            int packedLight,
            int packedOverlay
    ) {
        // Tabletop [0, 12, 0] -> [16, 16, 16]
        renderUniformBox(poseStack, consumer, 0, 12, 0, 16, 16, 16,
                topSprite, sideSprite, sideSprite, packedLight, packedOverlay);
        // Four corner legs
        renderUniformBox(poseStack, consumer, 1, 0, 1, 4, 12, 4,
                legSprite, legSprite, legSprite, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 12, 0, 1, 15, 12, 4,
                legSprite, legSprite, legSprite, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 1, 0, 12, 4, 12, 15,
                legSprite, legSprite, legSprite, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 12, 0, 12, 15, 12, 15,
                legSprite, legSprite, legSprite, packedLight, packedOverlay);
        // Cross shelf [3, 4, 3] -> [13, 6, 13]
        renderUniformBox(poseStack, consumer, 3, 4, 3, 13, 6, 13,
                legSprite, legSprite, legSprite, packedLight, packedOverlay);
    }

    private static void renderAlchemyBench(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite darkOak = atlas.apply(DARK_OAK_PLANKS);
        TextureAtlasSprite brewingBase = atlas.apply(BREWING_BASE);
        TextureAtlasSprite brewingRod = atlas.apply(BREWING_STAND);
        TextureAtlasSprite crystal = atlas.apply(AMETHYST);

        renderTableBase(poseStack, consumer, darkOak, darkOak, darkOak, packedLight, packedOverlay);
        // Alembic base plate [4, 16, 4] -> [12, 17, 12]
        renderUniformBox(poseStack, consumer, 4, 16, 4, 12, 17, 12,
                brewingBase, brewingBase, brewingBase, packedLight, packedOverlay);

        // Articulated brewing rod + swirling alembic flask
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 17.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -17.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 7, 17, 7, 9, 22, 9,
                brewingRod, brewingRod, brewingRod, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 5, 18, 6, 7, 21, 10,
                crystal, crystal, crystal, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderBotanistWorkbench(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite oak = atlas.apply(OAK_PLANKS);
        TextureAtlasSprite spruce = atlas.apply(SPRUCE_PLANKS);
        TextureAtlasSprite pot = atlas.apply(TERRACOTTA);
        TextureAtlasSprite moss = atlas.apply(MOSS_BLOCK);

        renderTableBase(poseStack, consumer, oak, oak, spruce, packedLight, packedOverlay);
        // Planter pot [4, 16, 4] -> [10, 19, 10]
        renderUniformBox(poseStack, consumer, 4, 16, 4, 10, 19, 10,
                pot, pot, pot, packedLight, packedOverlay);

        // Articulated botanical sprout popping up & swaying
        poseStack.pushPose();
        poseStack.translate(7.0f * PX, 19.0f * PX + pose.primaryLiftBlocks(), 7.0f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-7.0f * PX, -19.0f * PX, -7.0f * PX);
        renderUniformBox(poseStack, consumer, 5, 19, 5, 9, 22, 9,
                moss, moss, moss, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderCarpentersTable(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(CRAFTING_TOP);
        TextureAtlasSprite oak = atlas.apply(OAK_PLANKS);
        TextureAtlasSprite iron = atlas.apply(IRON_BLOCK);

        renderTableBase(poseStack, consumer, top, oak, oak, packedLight, packedOverlay);

        // Articulated hand saw reciprocating across the tabletop
        poseStack.pushPose();
        poseStack.translate(8.0f * PX + pose.secondaryOffsetBlocks(), 16.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -16.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 3, 16, 7, 11, 18.5f, 8.5f,
                iron, iron, iron, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 11, 16, 6.5f, 14, 19, 9,
                oak, oak, oak, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderGlassblower(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(BLAST_FURNACE_TOP);
        TextureAtlasSprite side = atlas.apply(BLAST_FURNACE_SIDE);
        TextureAtlasSprite front = atlas.apply(BLAST_FURNACE_FRONT);
        TextureAtlasSprite iron = atlas.apply(IRON_BLOCK);
        TextureAtlasSprite moltenGlass = atlas.apply(ORANGE_GLASS);

        // Kiln body [0, 0, 0] -> [16, 15, 16]
        renderBox(poseStack, consumer, 0, 0, 0, 16, 15, 16,
                top, 0, 0, 16, 16,
                top, 0, 0, 16, 16,
                front, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                packedLight, packedOverlay);

        // Articulated blowpipe & glowing molten glass bulb
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 15.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -15.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 2, 15.5f, 7.25f, 11, 17, 8.75f,
                iron, iron, iron, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 10.5f, 15, 6, 14.5f, 19, 10,
                moltenGlass, moltenGlass, moltenGlass, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderLoomTable(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(LOOM_TOP);
        TextureAtlasSprite front = atlas.apply(LOOM_FRONT);
        TextureAtlasSprite side = atlas.apply(LOOM_SIDE);
        TextureAtlasSprite oak = atlas.apply(OAK_PLANKS);
        TextureAtlasSprite wool = atlas.apply(RED_WOOL);

        // Loom body [0, 0, 0] -> [16, 14, 16]
        renderBox(poseStack, consumer, 0, 0, 0, 16, 14, 16,
                top, 0, 0, 16, 16,
                oak, 0, 0, 16, 16,
                front, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                packedLight, packedOverlay);

        // Articulated heddle bar & sliding wool shuttle
        poseStack.pushPose();
        poseStack.translate(8.0f * PX + pose.secondaryOffsetBlocks(), 14.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -14.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 4, 14, 6, 12, 16.5f, 10,
                wool, wool, wool, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderMasonTable(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(STONECUTTER_TOP);
        TextureAtlasSprite side = atlas.apply(STONECUTTER_SIDE);
        TextureAtlasSprite stone = atlas.apply(SMOOTH_STONE);
        TextureAtlasSprite iron = atlas.apply(IRON_BLOCK);

        // Stone base [0, 0, 0] -> [16, 14, 16]
        renderBox(poseStack, consumer, 0, 0, 0, 16, 14, 16,
                top, 0, 0, 16, 16,
                stone, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                packedLight, packedOverlay);

        // Articulated mason's mallet & chisel
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 14.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -14.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 4, 14.5f, 7, 12, 16.5f, 9,
                stone, stone, stone, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 9, 14, 5.5f, 13, 18, 10.5f,
                iron, iron, iron, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderTinkeringTable(
            PoseStack poseStack,
            VertexConsumer consumer,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ChippedWorkbenchAnimation.WorkbenchPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite top = atlas.apply(SMITHING_TOP);
        TextureAtlasSprite side = atlas.apply(SMITHING_SIDE);
        TextureAtlasSprite copper = atlas.apply(COPPER_BLOCK);
        TextureAtlasSprite lamp = atlas.apply(REDSTONE_LAMP_ON);

        // Smithing-style steel bench [0, 0, 0] -> [16, 14, 16]
        renderBox(poseStack, consumer, 0, 0, 0, 16, 14, 16,
                top, 0, 0, 16, 16,
                top, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                side, 0, 0, 16, 16,
                packedLight, packedOverlay);

        // Articulated rotating brass gear & indicator lamp
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 14.0f * PX + pose.primaryLiftBlocks(), 8.0f * PX);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.primaryAngleDeg()));
        poseStack.translate(-8.0f * PX, -14.0f * PX, -8.0f * PX);
        renderUniformBox(poseStack, consumer, 5, 14, 5, 11, 16.5f, 11,
                copper, copper, copper, packedLight, packedOverlay);
        renderUniformBox(poseStack, consumer, 6.5f, 16.5f, 6.5f, 9.5f, 19, 9.5f,
                lamp, lamp, lamp, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderUniformBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite upSprite,
            TextureAtlasSprite downSprite,
            TextureAtlasSprite sideSprite,
            int packedLight,
            int packedOverlay
    ) {
        renderBox(poseStack, consumer,
                x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                upSprite, 0, 0, 16, 16,
                downSprite, 0, 0, 16, 16,
                sideSprite, 0, 0, 16, 16,
                sideSprite, 0, 0, 16, 16,
                sideSprite, 0, 0, 16, 16,
                sideSprite, 0, 0, 16, 16,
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
