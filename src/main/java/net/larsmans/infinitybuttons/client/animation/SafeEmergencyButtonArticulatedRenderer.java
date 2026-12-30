package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

/**
 * Lightweight zero-{@code BlockEntity} articulated client renderer for {@link SafeEmergencyButton}.
 * Renders the fixed smooth-stone base, independently depressing colored inner button, and
 * rear-hinged translucent protective glass cover via {@link PixelBoxRenderer} in unified
 * blockstate local coordinates ({@code FLOOR}/{@code CEILING}/{@code WALL} × 4 horizontal facings),
 * preserving {@link BlockRenderLayerHelper.RenderLayer#TRANSLUCENT} compatibility.
 */
public final class SafeEmergencyButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_COVER_OPEN_DEGREES = 98.0f;
    public static final float WALL_MAX_COVER_OPEN_DEGREES = 67.5f;
    public static final float MAX_BUTTON_PRESS_OFFSET = 2.0f / 16.0f;
    public static final float COVER_HINGE_PIVOT_X = 8.0f / 16.0f;
    public static final float COVER_HINGE_PIVOT_Y = 1.0f / 16.0f;
    public static final float COVER_HINGE_PIVOT_Z = 4.0f / 16.0f;

    public static final ResourceLocation SMOOTH_STONE_TEXTURE =
            ResourceLocation.withDefaultNamespace("block/smooth_stone");
    public static final ResourceLocation GLASS_COVER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "block/emergency_buttons/glass");

    private static final String SAFE_EMERGENCY_SUFFIX = "_safe_emergency_button";
    private static final float CLOSED_COVER_DOWN_FACE_THRESHOLD_DEGREES = -1.0f;
    private static final PixelBoxRenderer.BoxFaceUvs BASE_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(3.0f, 7.0f, 13.0f, 8.0f),
            new PixelBoxRenderer.FaceUv(3.0f, 3.0f, 13.0f, 13.0f),
            new PixelBoxRenderer.FaceUv(3.0f, 3.0f, 13.0f, 13.0f)
    );
    private static final PixelBoxRenderer.FaceUv BUTTON_TOP_UV =
            new PixelBoxRenderer.FaceUv(10.0f, 0.0f, 16.0f, 6.0f);
    private static final PixelBoxRenderer.BoxFaceUvs GLASS_COVER_CLOSED_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 8.0f, 7.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 0.0f, 16.0f, 8.0f),
            null
    );
    private static final PixelBoxRenderer.BoxFaceUvs GLASS_COVER_OPEN_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 8.0f, 7.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 0.0f, 16.0f, 8.0f),
            new PixelBoxRenderer.FaceUv(0.0f, 8.0f, 8.0f, 16.0f)
    );

    /**
     * Pure mathematical multi-part kinematic pose for {@link SafeEmergencyButton}.
     * The stone base always remains strictly welded to the mounting surface
     * ({@code baseOffsetY == 0}, {@code baseTiltDegrees == 0}).
     */
    public record SafeEmergencyPose(
            float baseOffsetY,
            float baseTiltDegrees,
            float buttonPressOffset,
            float coverHingeDegrees,
            float coverAntiClipLift
    ) {
    }

    /**
     * Blockstate JSON {@code (x, y)} rotation degrees matching {@code red_safe_emergency_button.json}.
     */
    public record BlockstateRotation(int xDegrees, int yDegrees) {
    }

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof SafeEmergencyButton;
    }

    @Override
    public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.RenderLayer.TRANSLUCENT;
    }

    @Override
    public boolean supportsRenderPass(BlockState state, ClientButtonAnimationRenderer.RenderPass pass) {
        Objects.requireNonNull(pass, "pass");
        return true;
    }

    @Override
    public void collectUsedRenderTypes(
            BlockState state,
            RenderType resolvedBlockRenderType,
            Collection<RenderType> target
    ) {
        target.add(Sheets.solidBlockSheet());
        target.add(Sheets.translucentItemSheet());
    }

    @Override
    public void collectUsedRenderTypesForPass(
            BlockState state,
            RenderType resolvedBlockRenderType,
            ClientButtonAnimationRenderer.RenderPass pass,
            Collection<RenderType> target
    ) {
        Objects.requireNonNull(pass, "pass");
        if (pass == ClientButtonAnimationRenderer.RenderPass.OPAQUE) {
            target.add(Sheets.solidBlockSheet());
        } else {
            target.add(Sheets.translucentItemSheet());
        }
    }

    /**
     * Resolves the glass cover face UVs for the given hinge angle.
     * Omits the bottom ({@code down}) face when resting closed at {@code y = 1} to prevent
     * coplanar Z-fighting against the smooth-stone base top face, matching
     * {@code safe_emergency_button_closed.json}.
     */
    public static PixelBoxRenderer.BoxFaceUvs resolveGlassCoverUvs(float coverHingeDegrees) {
        return coverHingeDegrees > CLOSED_COVER_DOWN_FACE_THRESHOLD_DEGREES
                ? GLASS_COVER_CLOSED_UVS
                : GLASS_COVER_OPEN_UVS;
    }

    /**
     * Resolves the maximum glass cover open angle in degrees for the given attachment face.
     * Wall-mounted buttons restrict opening to {@value #WALL_MAX_COVER_OPEN_DEGREES} degrees
     * to match {@code safe_emergency_button_wall_open.json} and avoid clipping into the wall.
     */
    public static float resolveMaxCoverOpenDegrees(AttachFace face) {
        return face == AttachFace.WALL ? WALL_MAX_COVER_OPEN_DEGREES : MAX_COVER_OPEN_DEGREES;
    }

    /**
     * Computes the hinged cover rotation in degrees for {@code COVER_HINGE} transitions.
     * {@code interpolatedValue == 0} corresponds to {@code CLOSED} (0 deg) and {@code 1} to {@code OPEN} (-110 deg).
     */
    public static float computeCoverHingeDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            return 0.0f;
        }
        return -MAX_COVER_OPEN_DEGREES * interpolatedValue;
    }

    /**
     * Computes the face-aware hinged cover rotation in degrees around the local rear edge {@code (8, 1, 4)}.
     * During {@code COVER_HINGE} transitions, interpolates smoothly between {@code 0} (closed) and
     * {@code -resolveMaxCoverOpenDegrees(face)} (open); during {@code PRESS} transitions, holds the cover open.
     */
    public static float computeCoverHingeDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            AttachFace face
    ) {
        float maxOpen = resolveMaxCoverOpenDegrees(face);
        if (entry.kind() == ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            float scaled = computeCoverHingeDegrees(entry, interpolatedValue) * (maxOpen / MAX_COVER_OPEN_DEGREES);
            float minAngle = face == AttachFace.WALL ? -85.0f : -125.0f;
            return Math.max(minAngle, Math.min(0.0f, scaled));
        }
        return -maxOpen;
    }

    /**
     * Computes the inner button depression offset in block units for {@code PRESS} transitions.
     * Returns {@code 0} during {@code COVER_HINGE} transitions so the inner button stays fixed.
     */
    public static float computeButtonPressOffset(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.PRESS) {
            return 0.0f;
        }
        float clamped = EasingCurves.clamp01(interpolatedValue);
        return MAX_BUTTON_PRESS_OFFSET * clamped;
    }

    /**
     * Computes the minimal cover-only lift along local {@code +Y} so rotating the 7px-tall glass box
     * past 98.2 degrees around {@code (8/16, 1/16, 4/16)} never dips below the mounting plane {@code y = 0}.
     * Always {@code 0} for angles in {@code [-98.2, 0]} (including the full {@code WALL} range).
     */
    public static float computeCoverAntiClipLift(float coverHingeDegrees) {
        if (!Float.isFinite(coverHingeDegrees) || coverHingeDegrees >= 0.0f) {
            return 0.0f;
        }
        double rad = Math.toRadians(coverHingeDegrees);
        double cos = Math.cos(rad);
        if (cos >= 0.0d) {
            return 0.0f;
        }
        double minY = COVER_HINGE_PIVOT_Y + (7.0d / 16.0d) * cos;
        return minY < 0.0d ? (float) (-minY) : 0.0f;
    }

    /**
     * Evaluates the complete multi-part kinematic pose for {@link SafeEmergencyButton}.
     */
    public static SafeEmergencyPose computeSafeEmergencyPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            AttachFace face
    ) {
        float coverHingeDegrees = computeCoverHingeDegrees(entry, interpolatedValue, face);
        float coverAntiClipLift = computeCoverAntiClipLift(coverHingeDegrees);
        float buttonPressOffset = computeButtonPressOffset(entry, interpolatedValue);
        return new SafeEmergencyPose(0.0f, 0.0f, buttonPressOffset, coverHingeDegrees, coverAntiClipLift);
    }

    /**
     * Resolves the exact {@code (x, y)} blockstate rotation matching {@code red_safe_emergency_button.json}
     * for every {@link AttachFace} and horizontal {@link Direction}.
     */
    public static BlockstateRotation resolveBlockstateRotation(AttachFace face, Direction facing) {
        if (face == AttachFace.FLOOR) {
            int y = switch (facing) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return new BlockstateRotation(0, y);
        }
        int y = switch (facing) {
            case NORTH -> 180;
            case EAST -> 270;
            case WEST -> 90;
            default -> 0;
        };
        int x = face == AttachFace.CEILING ? 180 : 270;
        return new BlockstateRotation(x, y);
    }

    /**
     * Resolves the block-atlas texture path for any registered {@link SafeEmergencyButton} variant.
     * Prefers {@link SafeEmergencyButton#getInnerButtonTextureId()} when non-null before falling
     * back to {@code infinitybuttons:block/emergency_buttons/<variant>} derived from the registry key.
     */
    public static ResourceLocation resolveButtonTextureId(Block block) {
        if (block instanceof SafeEmergencyButton safeButton) {
            ResourceLocation override = safeButton.getInnerButtonTextureId();
            if (override != null) {
                return override;
            }
        }
        return resolveButtonTextureId(BuiltInRegistries.BLOCK.getKey(block));
    }

    /**
     * Returns {@code true} if the atlas sprite is absent or points to {@link MissingTextureAtlasSprite}.
     */
    public static boolean isMissingSprite(@Nullable TextureAtlasSprite sprite) {
        return sprite == null
                || sprite.contents() == null
                || MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name());
    }

    /**
     * Wraps a block texture atlas lookup so missing sprites resolve to {@code null}
     * and trigger the static fallback renderer.
     */
    public static Function<ResourceLocation, PixelBoxRenderer.UvMapper> createAtlasUvLookup(
            Function<ResourceLocation, TextureAtlasSprite> blockAtlas
    ) {
        return location -> {
            TextureAtlasSprite sprite = blockAtlas.apply(location);
            return isMissingSprite(sprite) ? null : PixelBoxRenderer.UvMapper.forSprite(sprite);
        };
    }

    /**
     * Resolves the block-atlas texture path {@code infinitybuttons:block/emergency_buttons/<variant>}
     * from a block registry identifier.
     */
    public static ResourceLocation resolveButtonTextureId(ResourceLocation blockKey) {
        String path = blockKey.getPath();
        String variant = path.endsWith(SAFE_EMERGENCY_SUFFIX)
                ? path.substring(0, path.length() - SAFE_EMERGENCY_SUFFIX.length())
                : "red";
        if (variant.isEmpty()) {
            variant = "red";
        }
        return ResourceLocation.fromNamespaceAndPath(
                InfinityButtons.MOD_ID,
                "block/emergency_buttons/" + variant
        );
    }

    /**
     * Legacy helper retained for policy contract compatibility; no longer used by {@link #render}.
     */
    public static float computeCoverSettleAngleDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            return 0.0f;
        }
        float remaining = 1.0f - easedProgress;
        float directionSign = entry.targetValue() >= entry.startValue() ? 1.0f : -1.0f;
        return directionSign * MAX_COVER_OPEN_DEGREES * 0.08f * remaining;
    }

    /**
     * Legacy helper retained for policy contract compatibility; no longer used by {@link #render}.
     */
    public static float computeCoverHingeNormalLift(float settleAngleDegrees) {
        return AnimationMath.computeTiltLiftCompensation(
                0.0f, 10.0f / 16.0f, settleAngleDegrees, 0.0f, 1.0f
        );
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        Collection<RenderType> ignored = new ArrayList<>(2);
        renderForPass(context, ClientButtonAnimationRenderer.RenderPass.OPAQUE, ignored);
        renderForPass(context, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT, ignored);
    }

    @Override
    public void renderForPass(
            ArticulatedRenderContext context,
            ClientButtonAnimationRenderer.RenderPass pass,
            Collection<RenderType> writtenTypes
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        Function<ResourceLocation, TextureAtlasSprite> blockAtlas = minecraft != null
                ? minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                : null;
        Function<ResourceLocation, PixelBoxRenderer.UvMapper> uvLookup = blockAtlas == null
                ? null
                : createAtlasUvLookup(blockAtlas);
        renderForPass(
                context,
                pass,
                writtenTypes,
                uvLookup,
                () -> ClientButtonAnimationRenderer.renderAnimatedBlockState(context)
        );
    }

    public void renderForPass(
            ArticulatedRenderContext context,
            ClientButtonAnimationRenderer.RenderPass pass,
            Collection<RenderType> writtenTypes,
            @Nullable Function<ResourceLocation, PixelBoxRenderer.UvMapper> uvLookup,
            Runnable fallbackRenderer
    ) {
        Objects.requireNonNull(pass, "pass");
        BlockState state = context.state();
        PixelBoxRenderer.UvMapper smoothStoneUv = uvLookup != null ? uvLookup.apply(SMOOTH_STONE_TEXTURE) : null;
        PixelBoxRenderer.UvMapper buttonUv = uvLookup != null
                ? uvLookup.apply(resolveButtonTextureId(state.getBlock()))
                : null;
        PixelBoxRenderer.UvMapper glassUv = uvLookup != null ? uvLookup.apply(GLASS_COVER_TEXTURE) : null;
        if (smoothStoneUv == null || buttonUv == null || glassUv == null) {
            if (pass == ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT) {
                fallbackRenderer.run();
                writtenTypes.add(ClientButtonAnimationRenderer.resolveBlockSheetRenderType(context.renderType()));
            }
            return;
        }

        AttachFace face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
        Direction facing = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING);
        SafeEmergencyPose pose = computeSafeEmergencyPose(context.entry(), context.interpolatedValue(), face);
        BlockstateRotation rotation = resolveBlockstateRotation(face, facing);

        PoseStack poseStack = context.poseStack();
        int packedLight = context.packedLight();
        int packedOverlay = context.packedOverlay();

        poseStack.pushPose();
        applyBlockstateLocalTransform(poseStack, rotation);

        if (pass == ClientButtonAnimationRenderer.RenderPass.OPAQUE) {
            // 1. Fixed smooth-stone base [3, 0, 3] -> [13, 1, 13] (zero displacement, zero tilt)
            VertexConsumer solidConsumer = context.bufferSource().getBuffer(Sheets.solidBlockSheet());
            PixelBoxRenderer.renderBox(
                    poseStack.last(),
                    solidConsumer,
                    smoothStoneUv,
                    3.0f, 0.0f, 3.0f,
                    13.0f, 1.0f, 13.0f,
                    BASE_UVS,
                    255, 255, 255, 255,
                    packedLight,
                    packedOverlay,
                    true
            );

            // 2. Inner colored emergency button [5, 1, 5] -> [11, 5 - pressPx, 11]
            float buttonTopYPx = 5.0f - pose.buttonPressOffset() * 16.0f;
            float buttonSideHeightPx = Math.max(0.5f, buttonTopYPx - 1.0f);
            PixelBoxRenderer.BoxFaceUvs buttonUvs = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
                    new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 6.0f, buttonSideHeightPx),
                    BUTTON_TOP_UV,
                    null
            );
            PixelBoxRenderer.renderBox(
                    poseStack.last(),
                    solidConsumer,
                    buttonUv,
                    5.0f, 1.0f, 5.0f,
                    11.0f, buttonTopYPx, 11.0f,
                    buttonUvs,
                    255, 255, 255, 255,
                    packedLight,
                    packedOverlay,
                    true
            );
            writtenTypes.add(Sheets.solidBlockSheet());
        } else {
            // 3. Rear-hinged translucent glass cover [4, 1, 4] -> [12, 8, 12] pivoting at (8/16, 1/16, 4/16)
            poseStack.pushPose();
            poseStack.translate(COVER_HINGE_PIVOT_X, COVER_HINGE_PIVOT_Y + pose.coverAntiClipLift(), COVER_HINGE_PIVOT_Z);
            poseStack.mulPose(Axis.XP.rotationDegrees(pose.coverHingeDegrees()));
            poseStack.translate(-COVER_HINGE_PIVOT_X, -COVER_HINGE_PIVOT_Y, -COVER_HINGE_PIVOT_Z);
            VertexConsumer translucentConsumer = context.bufferSource().getBuffer(Sheets.translucentItemSheet());
            PixelBoxRenderer.renderBox(
                    poseStack.last(),
                    translucentConsumer,
                    glassUv,
                    4.0f, 1.0f, 4.0f,
                    12.0f, 8.0f, 12.0f,
                    resolveGlassCoverUvs(pose.coverHingeDegrees()),
                    255, 255, 255, 255,
                    packedLight,
                    packedOverlay,
                    true
            );
            poseStack.popPose();
            writtenTypes.add(Sheets.translucentItemSheet());
        }

        poseStack.popPose();
    }

    private static void applyBlockstateLocalTransform(PoseStack poseStack, BlockstateRotation rotation) {
        poseStack.translate(0.5d, 0.5d, 0.5d);
        if (rotation.yDegrees() != 0) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-rotation.yDegrees()));
        }
        if (rotation.xDegrees() != 0) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-rotation.xDegrees()));
        }
        poseStack.translate(-0.5d, -0.5d, -0.5d);
    }
}
