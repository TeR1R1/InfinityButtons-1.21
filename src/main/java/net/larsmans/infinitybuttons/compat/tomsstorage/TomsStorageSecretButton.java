package net.larsmans.infinitybuttons.compat.tomsstorage;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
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

public class TomsStorageSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public enum Variant {
        FILING_CABINET("toms_filing_cabinet_secret_button", "filing_cabinet", 30, ButtonFeedbackProfiles.SECRET_METAL, Blocks.IRON_BLOCK),
        INVENTORY_CONNECTOR("toms_inventory_connector_secret_button", "inventory_connector", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.OAK_PLANKS),
        TRIM("toms_trim_secret_button", "trim", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.OAK_PLANKS),
        STORAGE_TERMINAL("toms_storage_terminal_button", "storage_terminal", 20, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.OAK_PLANKS),
        CRAFTING_TERMINAL("toms_crafting_terminal_button", "crafting_terminal", 20, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.CRAFTING_TABLE);

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        Variant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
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

        public boolean isTerminal() {
            return this == STORAGE_TERMINAL || this == CRAFTING_TERMINAL;
        }
    }

    private final Variant variant;

    public TomsStorageSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(properties, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, jadeBlockSupplier, variant.feedbackProfile());
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new TomsStorageSecretButton(
                props,
                this.variant,
                TomsStorageBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
        ));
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
            case FILING_CABINET -> pressed ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE;
            case INVENTORY_CONNECTOR, TRIM -> pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case STORAGE_TERMINAL, CRAFTING_TERMINAL -> pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        };
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        switch (this.variant) {
            case FILING_CABINET -> {
                SoundEvent mechanical = pressed ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE;
                float pitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.25f : 1.1f, 0.06f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, mechanical, 0.35f, pitch);
            }
            case INVENTORY_CONNECTOR -> {
                float pitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.15f : 0.95f, 0.05f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.CHEST_LOCKED, 0.25f, pitch);
            }
            case TRIM -> {
                // Trim uses restrained wood secret-button feedback only.
            }
            case STORAGE_TERMINAL, CRAFTING_TERMINAL -> {
                float pitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.35f : 1.15f, 0.05f, random);
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.LEVER_CLICK, 0.35f, pitch);
            }
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!this.variant.isTerminal() || !level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(pressed ? 5 : 2);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 0.28;
            double oy = (random.nextDouble() - 0.5) * 0.24;
            double oz = (random.nextDouble() - 0.5) * 0.28;
            SableCompat.addParticle(level, DustParticleOptions.REDSTONE, cx + ox, cy + oy, cz + oz, 0.0, 0.01, 0.0);
        }
    }
}
