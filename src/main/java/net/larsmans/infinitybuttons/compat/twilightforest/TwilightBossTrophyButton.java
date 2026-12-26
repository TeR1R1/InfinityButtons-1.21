package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Interactive Twilight Forest Boss Trophy button extending {@link TrophyButton}.
 * Pressing triggers a tilted/glowing active state, plays the boss's signature sound
 * (safely resolved via registry with vanilla fallback), spawns boss-themed particles,
 * emits light, and outputs a 20-tick redstone pulse.
 */
public class TwilightBossTrophyButton extends TrophyButton {

    public enum BossTrophyType {
        NAGA(
                "naga_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.naga.hiss"),
                SoundEvents.ENDER_DRAGON_GROWL,
                ParticleTypes.HAPPY_VILLAGER,
                1.0f
        ),
        LICH(
                "lich_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.lich.ambient"),
                SoundEvents.WITHER_AMBIENT,
                ParticleTypes.WITCH,
                1.0f
        ),
        MINOSHROOM(
                "minoshroom_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.minoshroom.ambient"),
                SoundEvents.RAVAGER_ROAR,
                ParticleTypes.CRIMSON_SPORE,
                0.95f
        ),
        HYDRA(
                "hydra_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.hydra.roar"),
                SoundEvents.ENDER_DRAGON_GROWL,
                ParticleTypes.FLAME,
                0.9f
        ),
        KNIGHT_PHANTOM(
                "knight_phantom_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.knight_phantom.ambient"),
                SoundEvents.SKELETON_AMBIENT,
                ParticleTypes.SOUL_FIRE_FLAME,
                1.0f
        ),
        UR_GHAST(
                "ur_ghast_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.ur_ghast.warn"),
                SoundEvents.GHAST_WARN,
                DustParticleOptions.REDSTONE,
                0.9f
        ),
        ALPHA_YETI(
                "alpha_yeti_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.alpha_yeti.roar"),
                SoundEvents.POLAR_BEAR_WARNING,
                ParticleTypes.SNOWFLAKE,
                0.95f
        ),
        SNOW_QUEEN(
                "snow_queen_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.snow_queen.ambient"),
                SoundEvents.WITCH_AMBIENT,
                ParticleTypes.SNOWFLAKE,
                1.05f
        ),
        QUEST_RAM(
                "quest_ram_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.quest_ram.ambient"),
                SoundEvents.SHEEP_AMBIENT,
                ParticleTypes.END_ROD,
                1.0f
        );

        private final String upstreamItemPath;
        private final ResourceLocation soundId;
        private final SoundEvent fallbackSound;
        private final ParticleOptions particle;
        private final float pitch;

        BossTrophyType(
                String upstreamItemPath,
                ResourceLocation soundId,
                SoundEvent fallbackSound,
                ParticleOptions particle,
                float pitch
        ) {
            this.upstreamItemPath = upstreamItemPath;
            this.soundId = soundId;
            this.fallbackSound = fallbackSound;
            this.particle = particle;
            this.pitch = pitch;
        }

        public String upstreamItemPath() {
            return this.upstreamItemPath;
        }

        public ResourceLocation soundId() {
            return this.soundId;
        }

        public SoundEvent fallbackSound() {
            return this.fallbackSound;
        }

        public ParticleOptions particle() {
            return this.particle;
        }

        public float pitch() {
            return this.pitch;
        }

        public SoundEvent resolvePressSound() {
            return TwilightSoundHelper.resolve(this.soundId, this.fallbackSound);
        }
    }

    private static final VoxelShape BOSS_NORTH_SHAPE = Block.box(2, 2, 10, 14, 14, 16);
    private static final VoxelShape BOSS_EAST_SHAPE = Block.box(0, 2, 2, 6, 14, 14);
    private static final VoxelShape BOSS_SOUTH_SHAPE = Block.box(2, 2, 0, 14, 14, 6);
    private static final VoxelShape BOSS_WEST_SHAPE = Block.box(10, 2, 2, 16, 14, 14);

    private static final int BOSS_PRESS_TICKS = 20;

    private final BossTrophyType bossType;

    public TwilightBossTrophyButton(Properties properties, BossTrophyType bossType) {
        super(properties, BOSS_NORTH_SHAPE, BOSS_EAST_SHAPE, BOSS_SOUTH_SHAPE, BOSS_WEST_SHAPE);
        this.bossType = Objects.requireNonNull(bossType, "bossType");
    }

    public BossTrophyType getBossType() {
        return this.bossType;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new TwilightBossTrophyButton(props, this.bossType));
    }

    @Override
    public int getPressTicks() {
        return BOSS_PRESS_TICKS;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5 + facing.getStepX() * 0.25;
            double y = pos.getY() + 0.55;
            double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.25;
            serverLevel.sendParticles(this.bossType.particle(), x, y, z, 10, 0.22, 0.22, 0.22, 0.03);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.bossType.resolvePressSound() : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        if (pressed) {
            level.playSound(player, pos, this.getClickSound(true), SoundSource.BLOCKS, 0.7f, this.bossType.pitch());
        } else {
            super.playClickSound(player, level, pos, false);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PRESSED)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.28 + (random.nextDouble() - 0.5) * 0.35;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.28 + (random.nextDouble() - 0.5) * 0.35;
        level.addParticle(this.bossType.particle(), x, y, z, 0.0, 0.02, 0.0);
    }
}
//?}
