package net.larsmans.infinitybuttons.compat.lootr;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class LootrSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape TROPHY_SHAPE = Block.box(2.0d, 0.0d, 2.0d, 14.0d, 15.0d, 14.0d);

    public enum Variant {
        TROPHY("lootr_trophy_button", "trophy", 20, ButtonFeedbackProfiles.SECRET_STONE, Blocks.GOLD_BLOCK, true),
        BARREL("lootr_barrel_secret_button", "lootr_barrel", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.BARREL, false),
        OPENED_BARREL("lootr_opened_barrel_secret_button", "lootr_barrel", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.BARREL, false);

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;
        private final boolean cutout;

        Variant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock,
                boolean cutout
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
            this.cutout = cutout;
        }

        public String blockId() {
            return this.blockId;
        }

        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }

        public boolean cutout() {
            return this.cutout;
        }
    }

    private final Variant variant;

    public LootrSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                shapeFor(variant),
                shapeFor(variant),
                shapeFor(variant),
                shapeFor(variant),
                shapeFor(variant),
                jadeBlockSupplier,
                variant.feedbackProfile()
        );
        this.variant = variant;
    }

    private static VoxelShape shapeFor(Variant variant) {
        return variant == Variant.TROPHY ? TROPHY_SHAPE : FULL_BLOCK;
    }

    public Variant getVariant() {
        return this.variant;
    }

    public boolean isCutout() {
        return this.variant.cutout();
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new LootrSecretButton(props, this.variant, this.variant::fallbackDustBlock));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    public Block resolveDustBlock() {
        Block jade = this.getJadeBlock();
        if (jade != null && jade != Blocks.AIR) {
            return jade;
        }
        return this.variant.fallbackDustBlock();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case TROPHY -> pressed ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE;
            case BARREL, OPENED_BARREL -> pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        };
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        switch (this.variant) {
            case TROPHY -> {
                float chimePitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.45f : 1.15f, 0.06f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.4f, chimePitch);
                SoundEvent latch = pressed ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE;
                float latchPitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.35f : 1.15f, 0.05f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, latch, 0.22f, latchPitch);
            }
            case BARREL, OPENED_BARREL -> {
                SoundEvent barrelSound = pressed ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE;
                float pitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.2f : 1.05f, 0.05f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, barrelSound, 0.3f, pitch);
            }
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (this.variant != Variant.TROPHY || !level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.25;
        double cy = pos.getY() + 0.65;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.25;
        int glintCount = ButtonFeedbackHelper.resolveScaledParticleCount(pressed ? 5 : 2);
        RandomSource random = level.getRandom();
        for (int i = 0; i < glintCount; i++) {
            double ox = (random.nextDouble() - 0.5) * 0.36;
            double oy = (random.nextDouble() - 0.5) * 0.28;
            double oz = (random.nextDouble() - 0.5) * 0.36;
            SableCompat.addParticle(level, ParticleTypes.WAX_ON, cx + ox, cy + oy, cz + oz, 0.0, 0.02, 0.0);
        }
        if (pressed) {
            int redstoneCount = ButtonFeedbackHelper.resolveScaledParticleCount(3);
            for (int i = 0; i < redstoneCount; i++) {
                double ox = (random.nextDouble() - 0.5) * 0.24;
                double oy = (random.nextDouble() - 0.5) * 0.2;
                double oz = (random.nextDouble() - 0.5) * 0.24;
                SableCompat.addParticle(level, DustParticleOptions.REDSTONE, cx + ox, cy - 0.15 + oy, cz + oz, 0.0, 0.01, 0.0);
            }
        }
    }
}
