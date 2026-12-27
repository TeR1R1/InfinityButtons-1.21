package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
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
 * Animated client-side with zero {@code BlockEntity} overhead via the articulated
 * client button animation framework, emits forward radial boss-themed particle bursts,
 * plays 3-layer randomized sound feedback (mechanical click + registry-resolved Boss
 * signature sound + thematic accent), emits dynamic light, and outputs a 20-tick redstone pulse.
 */
public class TwilightBossTrophyButton extends TrophyButton {

    public enum BossTrophyType {
        NAGA(
                "naga_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.naga.hiss"),
                SoundEvents.ENDER_DRAGON_GROWL,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                ParticleTypes.HAPPY_VILLAGER,
                ParticleTypes.TOTEM_OF_UNDYING,
                1.0f,
                1.35f
        ),
        LICH(
                "lich_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.lich.ambient"),
                SoundEvents.WITHER_AMBIENT,
                SoundEvents.ENCHANTMENT_TABLE_USE,
                ParticleTypes.WITCH,
                ParticleTypes.ENCHANT,
                1.0f,
                1.25f
        ),
        MINOSHROOM(
                "minoshroom_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.minoshroom.ambient"),
                SoundEvents.RAVAGER_ROAR,
                SoundEvents.SHROOMLIGHT_HIT,
                ParticleTypes.CRIMSON_SPORE,
                ParticleTypes.MYCELIUM,
                0.95f,
                0.9f
        ),
        HYDRA(
                "hydra_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.hydra.roar"),
                SoundEvents.ENDER_DRAGON_GROWL,
                SoundEvents.BLAZE_SHOOT,
                ParticleTypes.FLAME,
                ParticleTypes.SMOKE,
                0.9f,
                1.15f
        ),
        KNIGHT_PHANTOM(
                "knight_phantom_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.knight_phantom.ambient"),
                SoundEvents.SKELETON_AMBIENT,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                ParticleTypes.SOUL_FIRE_FLAME,
                ParticleTypes.SOUL,
                1.0f,
                1.2f
        ),
        UR_GHAST(
                "ur_ghast_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.ur_ghast.warn"),
                SoundEvents.GHAST_WARN,
                SoundEvents.RESPAWN_ANCHOR_CHARGE,
                DustParticleOptions.REDSTONE,
                ParticleTypes.SMOKE,
                0.9f,
                1.3f
        ),
        ALPHA_YETI(
                "alpha_yeti_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.alpha_yeti.roar"),
                SoundEvents.POLAR_BEAR_WARNING,
                SoundEvents.POWDER_SNOW_STEP,
                ParticleTypes.SNOWFLAKE,
                ParticleTypes.CLOUD,
                0.95f,
                0.85f
        ),
        SNOW_QUEEN(
                "snow_queen_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.snow_queen.ambient"),
                SoundEvents.WITCH_AMBIENT,
                SoundEvents.AMETHYST_CLUSTER_STEP,
                ParticleTypes.SNOWFLAKE,
                ParticleTypes.END_ROD,
                1.05f,
                1.45f
        ),
        QUEST_RAM(
                "quest_ram_trophy",
                TwilightSoundHelper.tfSoundId("entity.twilightforest.quest_ram.ambient"),
                SoundEvents.SHEEP_AMBIENT,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                ParticleTypes.END_ROD,
                ParticleTypes.GLOW,
                1.0f,
                1.5f
        );

        private final String upstreamItemPath;
        private final ResourceLocation soundId;
        private final SoundEvent fallbackSound;
        private final SoundEvent accentSound;
        private final ParticleOptions particle;
        private final ParticleOptions secondaryParticle;
        private final float pitch;
        private final float accentPitch;

        @SuppressWarnings("checkstyle:ParameterNumber")
        BossTrophyType(
                String upstreamItemPath,
                ResourceLocation soundId,
                SoundEvent fallbackSound,
                SoundEvent accentSound,
                ParticleOptions particle,
                ParticleOptions secondaryParticle,
                float pitch,
                float accentPitch
        ) {
            this.upstreamItemPath = upstreamItemPath;
            this.soundId = soundId;
            this.fallbackSound = fallbackSound;
            this.accentSound = accentSound;
            this.particle = particle;
            this.secondaryParticle = secondaryParticle;
            this.pitch = pitch;
            this.accentPitch = accentPitch;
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

        public SoundEvent accentSound() {
            return this.accentSound;
        }

        public ParticleOptions particle() {
            return this.particle;
        }

        public ParticleOptions secondaryParticle() {
            return this.secondaryParticle;
        }

        public float pitch() {
            return this.pitch;
        }

        public float accentPitch() {
            return this.accentPitch;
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
    protected void spawnPressParticles(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.28;
        double cy = pos.getY() + 0.54;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.28;
        // Radial ring burst perpendicular to the wall-mounted trophy face
        spawnTrophyHalo(level, this.bossType.particle(), pos, facing, 0.24, 10, 0.025);
        // Secondary thematic sparkle core
        spawnTrophyBurst(level, this.bossType.secondaryParticle(), cx, cy, cz, 7, 0.18, 0.18, 0.18, 0.04);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.bossType.resolvePressSound() : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        RandomSource random = level.getRandom();
        boolean enhanced = ButtonFeedbackHelper.shouldPlayEnhancedSounds(level);
        if (pressed) {
            // Signature Boss vocalization (registry-resolved with vanilla fallback)
            level.playSound(player, pos, this.getClickSound(true), SoundSource.BLOCKS,
                    0.72f, enhanced ? TwilightSoundHelper.randomPitch(random, this.bossType.pitch(), 0.14f) : this.bossType.pitch());
        } else {
            level.playSound(player, pos, SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundSource.BLOCKS,
                    0.32f, enhanced ? TwilightSoundHelper.randomPitch(random, 0.88f, 0.10f) : 0.88f);
        }
        if (enhanced) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        if (pressed) {
            // Crisp mechanical wooden plaque click
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON,
                    0.36f, TwilightSoundHelper.randomPitch(random, 1.15f, 0.12f));
            // Subtle thematic resonance accent
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, this.bossType.accentSound(),
                    0.26f, TwilightSoundHelper.randomPitch(random, this.bossType.accentPitch(), 0.12f));
        } else {
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
                    0.20f, TwilightSoundHelper.randomPitch(random, 1.05f, 0.08f));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PRESSED)
                || !ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.28 + (random.nextDouble() - 0.5) * 0.35;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.28 + (random.nextDouble() - 0.5) * 0.35;
        SableCompat.addParticle(level, this.bossType.secondaryParticle(), x, y, z, 0.0, 0.02, 0.0);
    }
}
//?}
