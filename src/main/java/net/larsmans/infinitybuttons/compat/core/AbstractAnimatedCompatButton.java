package net.larsmans.infinitybuttons.compat.core;

//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractSmallButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.network.chat.Component;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
//? if >=1.21.5 {
/*import net.minecraft.world.entity.InsideBlockEffectApplier;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
//? if <1.21.4 {
import org.joml.Vector3f;
//?}

import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Shared base class for compat small buttons backed by a client-ticked
 * {@link AbstractAnimatedCompatBlockEntity} and a block entity renderer.
 * Strictly free of client-only imports and optional mod references for dedicated-server
 * and optional-mod isolation safety.
 */
public abstract class AbstractAnimatedCompatButton extends AbstractSmallButton
        implements HoverTextBlock, EntityBlock {

    private static final double DEFAULT_SURFACE_OFFSET = 0.18;
    private static final double DEFAULT_SURFACE_JITTER = 0.45;

    protected AbstractAnimatedCompatButton(boolean arrowsCanPress, boolean waterloggable, Properties properties) {
        super(arrowsCanPress, waterloggable, properties);
    }

    public static BlockBehaviour.Properties createAnimatedProperties(
            String blockId,
            MapColor mapColor,
            SoundType soundType,
            boolean requiresTool,
            ToIntFunction<BlockState> lightLevel
    ) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .strength(0.5f)
                .noCollission()
                .noOcclusion()
                .sound(soundType)
                .lightLevel(lightLevel);
        if (requiresTool) {
            props.requiresCorrectToolForDrops();
        }
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, blockId)
        ));
        *///?}
        return props;
    }

    protected abstract BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType();

    protected abstract String getTooltipKey();

    public boolean isToggleable() {
        return false;
    }

    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
    }

    protected void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        if (pressed) {
            this.spawnActivationBurst(state, level, pos);
        } else if (this.isToggleable()) {
            this.spawnDeactivationShimmer(state, level, pos);
        }
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (!level.isClientSide) {
            return null;
        }
        if (blockEntityType == this.getAnimatedBlockEntityType()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<AbstractAnimatedCompatBlockEntity>)
                            AbstractAnimatedCompatBlockEntity::clientTick;
            return ticker;
        }
        return null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (this.isToggleable()) {
            boolean nowPressed = !state.getValue(PRESSED);
            if (nowPressed) {
                this.powerOn(state, level, pos);
            } else {
                this.powerOff(state, level, pos);
            }
            this.playClickSound(player, level, pos, nowPressed);
            ButtonFeedbackHelper.dispatchInteractionParticles(
                    level, pos, state, this, this.getFeedbackProfile(state), nowPressed, true);
            if (level.isClientSide) {
                this.spawnAdditionalInteractionParticles(level, pos, state, nowPressed);
            }
            level.gameEvent(player, nowPressed ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
            //? if >=1.21.4 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        if (!this.isToggleable()) {
            level.scheduleTick(pos, this, this.getPressTicks());
        }
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.isToggleable()) {
            return;
        }
        super.tick(state, level, pos, random);
    }

    //? if >=1.21.5 {
    /*@Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effectApplier
    ) {
        if (!this.isToggleable()) {
            super.entityInside(state, level, pos, entity, effectApplier);
            return;
        }
        this.handleToggleProjectileEntityInside(state, level, pos);
    }
    *///?} else {
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!this.isToggleable()) {
            super.entityInside(state, level, pos, entity);
            return;
        }
        this.handleToggleProjectileEntityInside(state, level, pos);
    }
    //?}

    private void handleToggleProjectileEntityInside(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide || !this.projectile) {
            return;
        }
        List<AbstractArrow> intersectingArrows = level.getEntitiesOfClass(
                AbstractArrow.class,
                state.getShape(level, pos).bounds().move(pos)
        );
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AbstractAnimatedCompatBlockEntity animatedBlockEntity) {
            AbstractArrow triggeringArrow = animatedBlockEntity.trackIntersectingToggleArrows(intersectingArrows);
            if (triggeringArrow == null) {
                return;
            }
            boolean nowPressed = !state.getValue(PRESSED);
            if (nowPressed) {
                this.powerOn(state, level, pos);
            } else {
                this.powerOff(state, level, pos);
            }
            this.playClickSound(null, level, pos, nowPressed);
            ButtonFeedbackHelper.dispatchInteractionParticles(
                    level, pos, state, this, this.getFeedbackProfile(state), nowPressed, false);
            level.gameEvent(
                    triggeringArrow,
                    nowPressed ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE,
                    pos
            );
            return;
        }

        if (!intersectingArrows.isEmpty() && !state.getValue(PRESSED)) {
            this.powerOn(state, level, pos);
            this.playClickSound(null, level, pos, true);
            ButtonFeedbackHelper.dispatchInteractionParticles(
                    level, pos, state, this, this.getFeedbackProfile(state), true, false);
            level.gameEvent(intersectingArrows.get(0), GameEvent.BLOCK_ACTIVATE, pos);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.getTooltipKey());
        }
    }

    public static double[] surfaceCenter(BlockState state, BlockPos pos) {
        return surfaceCenter(state, pos, DEFAULT_SURFACE_OFFSET, DEFAULT_SURFACE_OFFSET);
    }

    public static double[] surfaceCenter(BlockState state, BlockPos pos, double verticalOffset, double wallOffset) {
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        switch (face) {
            case FLOOR -> y = pos.getY() + verticalOffset;
            case CEILING -> y = pos.getY() + (1.0 - verticalOffset);
            case WALL -> {
                switch (facing) {
                    case NORTH -> z = pos.getZ() + (1.0 - wallOffset);
                    case SOUTH -> z = pos.getZ() + wallOffset;
                    case WEST -> x = pos.getX() + (1.0 - wallOffset);
                    case EAST -> x = pos.getX() + wallOffset;
                    default -> {
                    }
                }
            }
        }
        return new double[]{x, y, z};
    }

    public static double[] outwardNormal(BlockState state) {
        AttachFace face = state.getValue(FACE);
        if (face == AttachFace.FLOOR) {
            return new double[]{0.0, 1.0, 0.0};
        }
        if (face == AttachFace.CEILING) {
            return new double[]{0.0, -1.0, 0.0};
        }
        Direction facing = state.getValue(FACING);
        return new double[]{facing.getStepX(), 0.0, facing.getStepZ()};
    }

    public static double[] surfacePoint(BlockState state, BlockPos pos, RandomSource random) {
        return surfacePoint(state, pos, random, DEFAULT_SURFACE_OFFSET, DEFAULT_SURFACE_OFFSET, DEFAULT_SURFACE_JITTER);
    }

    public static double[] surfacePoint(
            BlockState state,
            BlockPos pos,
            RandomSource random,
            double verticalOffset,
            double wallOffset,
            double jitterSpan
    ) {
        double[] center = surfaceCenter(state, pos, verticalOffset, wallOffset);
        AttachFace face = state.getValue(FACE);
        double jitterA = (random.nextDouble() - 0.5) * jitterSpan;
        double jitterB = (random.nextDouble() - 0.5) * jitterSpan;
        if (face == AttachFace.WALL) {
            Direction facing = state.getValue(FACING);
            if (facing == Direction.NORTH || facing == Direction.SOUTH) {
                center[0] += jitterA;
                center[1] += jitterB;
            } else {
                center[2] += jitterA;
                center[1] += jitterB;
            }
        } else {
            center[0] += jitterA;
            center[2] += jitterB;
        }
        return center;
    }

    public static DustParticleOptions createDustParticle(int rgb, float scale) {
        //? if >=1.21.4 {
        /*return new DustParticleOptions(rgb, scale);
        *///?} else {
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        return new DustParticleOptions(new Vector3f(r, g, b), scale);
        //?}
    }

    protected static void spawnBurst(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int baseCount,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(baseCount);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 2.0 * dx;
            double oy = (random.nextDouble() - 0.5) * 2.0 * dy;
            double oz = (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vy = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vz = (random.nextDouble() - 0.5) * 2.0 * speed;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, vx, vy, vz);
        }
    }
}
