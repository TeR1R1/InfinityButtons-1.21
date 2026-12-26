package net.larsmans.infinitybuttons.compat.handcrafted;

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

public class HandcraftedTrophyButton extends TrophyButton {

    public enum Style implements StringRepresentable {
        BEAR("bear"),
        BLAZE("blaze"),
        FOX("fox"),
        GOAT("goat"),
        WOLF("wolf"),
        WITHER_SKELETON("wither_skeleton");

        public static final StringRepresentable.EnumCodec<Style> CODEC = StringRepresentable.fromEnum(Style::values);
        private final String serializedName;

        Style(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }

    public static final MapCodec<HandcraftedTrophyButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Style.CODEC.optionalFieldOf("style", Style.BEAR).forGetter(HandcraftedTrophyButton::getStyle)
    ).apply(instance, HandcraftedTrophyButton::new));

    private final Style style;

    public HandcraftedTrophyButton(Properties properties) {
        this(properties, Style.BEAR);
    }

    public HandcraftedTrophyButton(Properties properties, Style style) {
        super(properties);
        this.style = style;
    }

    public Style getStyle() {
        return this.style;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        if (!pressed) {
            return null;
        }
        return switch (this.style) {
            case BEAR -> SoundEvents.POLAR_BEAR_AMBIENT;
            case BLAZE -> SoundEvents.BLAZE_BURN;
            case FOX -> SoundEvents.FOX_AMBIENT;
            case GOAT -> SoundEvents.GOAT_AMBIENT;
            //? if >=1.21.5 {
            /*case WOLF -> SoundEvents.WOLF_SHAKE;
            *///?} else {
            case WOLF -> SoundEvents.WOLF_AMBIENT;
            //?}
            case WITHER_SKELETON -> SoundEvents.WITHER_SKELETON_AMBIENT;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return this.style == Style.BLAZE ? 0.25f : 0.2f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return switch (this.style) {
            case BEAR -> 0.9f;
            case BLAZE -> 1.25f;
            case FOX -> 1.2f;
            case GOAT -> 1.1f;
            case WOLF -> 1.15f;
            case WITHER_SKELETON -> 0.85f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.2;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.2;
        switch (this.style) {
            case BEAR -> {
                level.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 5, 0.16, 0.14, 0.16, 0.02);
                level.sendParticles(ParticleTypes.CLOUD, cx, cy + 0.05, cz, 3, 0.12, 0.1, 0.12, 0.01);
            }
            case BLAZE -> {
                level.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.025);
                level.sendParticles(ParticleTypes.SMALL_FLAME, cx, cy + 0.08, cz, 4, 0.14, 0.12, 0.14, 0.015);
            }
            case FOX -> level.sendParticles(ParticleTypes.ENCHANT, cx, cy, cz, 7, 0.18, 0.14, 0.18, 0.05);
            case GOAT -> level.sendParticles(ParticleTypes.CLOUD, cx, cy, cz, 5, 0.16, 0.12, 0.16, 0.015);
            case WOLF -> {
                level.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 4, 0.15, 0.12, 0.15, 0.02);
                level.sendParticles(ParticleTypes.HEART, cx, cy + 0.12, cz, 2, 0.12, 0.08, 0.12, 0.01);
            }
            case WITHER_SKELETON -> {
                level.sendParticles(ParticleTypes.SMOKE, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.015);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy + 0.05, cz, 4, 0.14, 0.12, 0.14, 0.02);
            }
        }
    }
}
