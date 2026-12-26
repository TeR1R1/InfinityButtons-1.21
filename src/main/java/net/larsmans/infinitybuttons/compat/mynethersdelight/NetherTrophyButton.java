package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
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
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        if (!pressed) {
            return null;
        }
        return switch (this.variant) {
            case ZOGLIN -> SoundEvents.ZOGLIN_AMBIENT;
            case SKOGLIN -> SoundEvents.BONE_BLOCK_HIT;
            case GOLDEN -> SoundEvents.AMETHYST_BLOCK_CHIME;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return switch (this.variant) {
            case ZOGLIN -> 0.2f;
            case SKOGLIN -> 0.35f;
            case GOLDEN -> 0.45f;
        };
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return switch (this.variant) {
            case ZOGLIN -> 1.1f;
            case SKOGLIN -> 0.95f;
            case GOLDEN -> 1.35f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.2;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.2;
        switch (this.variant) {
            case ZOGLIN -> {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 5, 0.16, 0.14, 0.16, 0.02);
                level.sendParticles(ParticleTypes.SMOKE, cx, cy + 0.08, cz, 4, 0.14, 0.12, 0.14, 0.01);
            }
            case SKOGLIN -> {
                level.sendParticles(ParticleTypes.ASH, cx, cy, cz, 8, 0.2, 0.18, 0.2, 0.02);
                level.sendParticles(ParticleTypes.WHITE_ASH, cx, cy + 0.05, cz, 6, 0.18, 0.14, 0.18, 0.01);
            }
            case GOLDEN -> {
                level.sendParticles(ParticleTypes.WAX_ON, cx, cy, cz, 6, 0.2, 0.18, 0.2, 0.02);
                level.sendParticles(ParticleTypes.FLAME, cx, cy + 0.05, cz, 4, 0.14, 0.12, 0.14, 0.015);
            }
        }
    }
}
