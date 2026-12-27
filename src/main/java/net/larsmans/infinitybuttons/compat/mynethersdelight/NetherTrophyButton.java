package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class NetherTrophyButton extends TrophyButton {

    public enum Variant implements StringRepresentable {
        ZOGLIN("zoglin"),
        SKOGLIN("skoglin"),
        GOLDEN("golden");

        public static final StringRepresentable.EnumCodec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        private final String serializedName;

        Variant(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }

    public static final MapCodec<NetherTrophyButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Variant.CODEC.fieldOf("variant").forGetter(NetherTrophyButton::getVariant)
    ).apply(instance, NetherTrophyButton::new));

    private final Variant variant;

    public NetherTrophyButton(Properties properties, Variant variant) {
        super(properties);
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (this.variant == Variant.GOLDEN) {
            return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }
        return pressed ? SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON : SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF;
    }

    @Override
    public net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType getMaterialFeedbackType() {
        return this.variant == Variant.GOLDEN
                ? net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType.CRYSTAL
                : net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType.WOOD;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return switch (this.variant) {
            case ZOGLIN -> pressed ? SoundEvents.ZOGLIN_AMBIENT : SoundEvents.SOUL_SAND_STEP;
            case SKOGLIN -> pressed ? SoundEvents.BONE_BLOCK_HIT : SoundEvents.BONE_BLOCK_STEP;
            case GOLDEN -> pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.AMETHYST_BLOCK_STEP;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return switch (this.variant) {
            case ZOGLIN -> pressed ? 0.22f : 0.2f;
            case SKOGLIN -> pressed ? 0.36f : 0.22f;
            case GOLDEN -> pressed ? 0.45f : 0.28f;
        };
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return switch (this.variant) {
            case ZOGLIN -> pressed ? 1.1f : 0.85f;
            case SKOGLIN -> pressed ? 0.95f : 1.15f;
            case GOLDEN -> pressed ? 1.35f : 1.15f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.22;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.22;
        switch (this.variant) {
            case ZOGLIN -> {
                spawnTrophyHalo(level, ParticleTypes.SOUL_FIRE_FLAME, pos, facing, 0.24, 6, 0.015);
                SableCompat.sendParticles(level, ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 5, 0.14, 0.12, 0.14, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy + 0.08, cz, 4, 0.14, 0.12, 0.14, 0.012);
            }
            case SKOGLIN -> {
                spawnTrophyHalo(level, ParticleTypes.WHITE_ASH, pos, facing, 0.25, 8, 0.015);
                SableCompat.sendParticles(level, ParticleTypes.ASH, cx, cy, cz, 8, 0.18, 0.16, 0.18, 0.02);
            }
            case GOLDEN -> {
                spawnTrophyHalo(level, ParticleTypes.WAX_ON, pos, facing, 0.26, 6, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.FLAME, cx, cy + 0.05, cz, 4, 0.14, 0.12, 0.14, 0.018);
            }
        }
    }

    @Override
    protected void spawnReleaseParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.18;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.18;
        switch (this.variant) {
            case ZOGLIN -> SableCompat.sendParticles(level, ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
            case SKOGLIN -> SableCompat.sendParticles(level, ParticleTypes.WHITE_ASH, cx, cy, cz, 4, 0.12, 0.1, 0.12, 0.01);
            case GOLDEN -> SableCompat.sendParticles(level, ParticleTypes.WAX_ON, cx, cy, cz, 3, 0.12, 0.1, 0.12, 0.012);
        }
    }
}
