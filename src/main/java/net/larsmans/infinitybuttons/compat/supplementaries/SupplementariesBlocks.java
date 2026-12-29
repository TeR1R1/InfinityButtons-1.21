package net.larsmans.infinitybuttons.compat.supplementaries;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public final class SupplementariesBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> ASH_BRICK_SECRET_BUTTON = registerSecret(
            "ash_brick_secret_button",
            "ash_bricks",
            CompatSecretButtonStyle.BIG_BRICK,
            MapColor.COLOR_LIGHT_GRAY,
            SoundType.STONE,
            1.5f,
            6.0f
    );
    public static final RegistryEntry<Block> LAPIS_BRICK_SECRET_BUTTON = registerSecret(
            "lapis_brick_secret_button",
            "lapis_bricks",
            CompatSecretButtonStyle.BIG_BRICK,
            MapColor.LAPIS,
            SoundType.STONE,
            3.0f,
            3.0f
    );
    public static final RegistryEntry<Block> GRAVEL_BRICK_SECRET_BUTTON = registerSecret(
            "gravel_brick_secret_button",
            "gravel_bricks",
            CompatSecretButtonStyle.BIG_BRICK,
            MapColor.STONE,
            SoundType.STONE,
            1.5f,
            6.0f
    );
    public static final RegistryEntry<Block> BRITTLESTONE_BRICK_SECRET_BUTTON = registerSecret(
            "brittlestone_brick_secret_button",
            "brittlestone_bricks",
            CompatSecretButtonStyle.BIG_BRICK,
            MapColor.STONE,
            SoundType.STONE,
            1.5f,
            6.0f
    );
    public static final RegistryEntry<Block> STONE_TILE_SECRET_BUTTON = registerSecret(
            "stone_tile_secret_button",
            "stone_tile",
            CompatSecretButtonStyle.TILE,
            MapColor.STONE,
            SoundType.STONE,
            2.0f,
            6.0f
    );
    public static final RegistryEntry<Block> BLACKSTONE_TILE_SECRET_BUTTON = registerSecret(
            "blackstone_tile_secret_button",
            "blackstone_tile",
            CompatSecretButtonStyle.TILE,
            MapColor.COLOR_BLACK,
            SoundType.STONE,
            2.0f,
            6.0f
    );
    public static final RegistryEntry<Block> CHECKER_BLOCK_SECRET_BUTTON = registerSecret(
            "checker_block_secret_button",
            "checker_block",
            CompatSecretButtonStyle.FULL_BLOCK_BRICK,
            MapColor.QUARTZ,
            SoundType.STONE,
            1.5f,
            6.0f
    );
    public static final RegistryEntry<Block> FAUCET_BUTTON = registerMechanism(
            "faucet_button",
            MapColor.METAL,
            SoundType.METAL,
            1.5f,
            6.0f,
            props -> new FaucetButton(props, FACTORY.lazyModBlock("faucet"))
    );
    public static final RegistryEntry<Block> CRANK_BUTTON = registerMechanism(
            "crank_button",
            MapColor.STONE,
            SoundType.STONE,
            1.0f,
            3.0f,
            props -> new CrankButton(props, FACTORY.lazyModBlock("crank"))
    );
    public static final RegistryEntry<Block> HOURGLASS_BUTTON = registerMechanism(
            "hourglass_button",
            MapColor.GOLD,
            SoundType.GLASS,
            1.0f,
            3.0f,
            props -> new HourglassButton(props, FACTORY.lazyModBlock("hourglass"))
    );

    private SupplementariesBlocks() {
    }

    private static RegistryEntry<Block> registerSecret(
            String blockId,
            String upstreamBlockPath,
            CompatSecretButtonStyle style,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, true, destroyTime, explosionResistance),
                props -> style.create(props, FACTORY.lazyModBlock(upstreamBlockPath))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerMechanism(
            String blockId,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance,
            Function<BlockBehaviour.Properties, Block> factory
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, false, destroyTime, explosionResistance)
                        .pushReaction(PushReaction.DESTROY),
                factory
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
