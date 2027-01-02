package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.platform.IBPlatform;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public final class CompatBlockFactory {
    private final String sourceModId;
    private final IBRegistry<Block> blockRegistry;
    private final IBRegistry<Item> itemRegistry;

    private CompatBlockFactory(
            String sourceModId,
            IBRegistry<Block> blockRegistry,
            IBRegistry<Item> itemRegistry
    ) {
        this.sourceModId = requireNonBlank(sourceModId, "sourceModId");
        this.blockRegistry = Objects.requireNonNull(blockRegistry, "blockRegistry");
        this.itemRegistry = Objects.requireNonNull(itemRegistry, "itemRegistry");
    }

    public static CompatBlockFactory create(String sourceModId) {
        return new CompatBlockFactory(
                sourceModId,
                IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID),
                IBRegistry.create(Registries.ITEM, InfinityButtons.MOD_ID)
        );
    }

    public static CompatBlockFactory of(
            String sourceModId,
            IBRegistry<Block> blockRegistry,
            IBRegistry<Item> itemRegistry
    ) {
        return new CompatBlockFactory(sourceModId, blockRegistry, itemRegistry);
    }

    public String sourceModId() {
        return this.sourceModId;
    }

    public IBRegistry<Block> blockRegistry() {
        return this.blockRegistry;
    }

    public IBRegistry<Item> itemRegistry() {
        return this.itemRegistry;
    }

    public boolean isSourceModLoaded() {
        return isSourceModLoaded(IBServices.PLATFORM);
    }

    public boolean isSourceModLoaded(IBPlatform platform) {
        Objects.requireNonNull(platform, "platform");
        return platform.isModLoaded(this.sourceModId);
    }

    public boolean runIfModLoaded(IBPlatform platform, Runnable action) {
        Objects.requireNonNull(platform, "platform");
        Objects.requireNonNull(action, "action");
        if (!platform.isModLoaded(this.sourceModId)) {
            return false;
        }
        action.run();
        return true;
    }

    //? if neoforge {
    public boolean registerIfLoaded(IEventBus modBus) {
        return registerIfLoaded(IBServices.PLATFORM, modBus);
    }

    public boolean registerIfLoaded(IBPlatform platform, IEventBus modBus) {
        Objects.requireNonNull(modBus, "modBus");
        return runIfModLoaded(platform, () -> {
            this.blockRegistry.register(modBus);
            this.itemRegistry.register(modBus);
        });
    }
    //?}
    //? if fabric {
    /*public boolean registerIfLoaded() {
        return registerIfLoaded(IBServices.PLATFORM);
    }

    public boolean registerIfLoaded(IBPlatform platform) {
        return runIfModLoaded(platform, () -> {
            this.blockRegistry.register();
            this.itemRegistry.register();
        });
    }
    *///?}

    public CompatMaterialSet registerWoodFamily(String materialName, MapColor mapColor) {
        return registerWoodFamily(materialName, mapColor, true, true, true);
    }

    public CompatMaterialSet registerWoodFamily(
            String materialName,
            MapColor mapColor,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton
    ) {
        return registerWoodFamily(
                materialName,
                mapColor,
                CompatMaterialKind.WOOD.defaultSoundType(),
                materialName + "_planks",
                includeNormalButton,
                includeLargeButton,
                includeSecretButton
        );
    }

    public CompatMaterialSet registerWoodFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            String secretBaseBlockPath,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton
    ) {
        return registerWoodFamily(
                materialName,
                mapColor,
                soundType,
                secretBaseBlockPath,
                includeNormalButton,
                includeLargeButton,
                includeSecretButton,
                null,
                null
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public CompatMaterialSet registerWoodFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            String secretBaseBlockPath,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton,
            @Nullable ButtonFeedbackProfile buttonFeedbackProfile,
            @Nullable ButtonFeedbackProfile secretFeedbackProfile
    ) {
        String name = requireNonBlank(materialName, "materialName");
        Objects.requireNonNull(mapColor, "mapColor");
        Objects.requireNonNull(soundType, "soundType");
        requireNonBlank(secretBaseBlockPath, "secretBaseBlockPath");

        RegistryEntry<Block> button = null;
        RegistryEntry<Item> buttonItem = null;
        if (includeNormalButton) {
            String blockId = name + "_button";
            button = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, false),
                    props -> new WoodenButton(props, false, buttonFeedbackProfile)
            );
            buttonItem = registerBlockItem(blockId, button);
        }

        RegistryEntry<Block> largeButton = null;
        RegistryEntry<Item> largeButtonItem = null;
        if (includeLargeButton) {
            String blockId = name + "_large_button";
            largeButton = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, false),
                    props -> new WoodenButton(props, true, buttonFeedbackProfile)
            );
            largeButtonItem = registerBlockItem(blockId, largeButton);
        }

        RegistryEntry<Block> secretButton = null;
        RegistryEntry<Item> secretButtonItem = null;
        if (includeSecretButton) {
            String blockId = name + CompatSecretButtonStyle.PLANK.defaultSuffix();
            secretButton = registerBlock(
                    blockId,
                    () -> secretProperties(
                            mapColor,
                            soundType,
                            false,
                            CompatMaterialKind.WOOD.defaultSecretDestroyTime(),
                            CompatMaterialKind.WOOD.defaultSecretExplosionResistance()
                    ),
                    props -> CompatSecretButtonStyle.PLANK.create(props, lazyModBlock(secretBaseBlockPath), secretFeedbackProfile)
            );
            secretButtonItem = registerBlockItem(blockId, secretButton);
        }

        return new CompatMaterialSet(
                this.sourceModId,
                name,
                CompatMaterialKind.WOOD,
                button,
                largeButton,
                secretButton,
                buttonItem,
                largeButtonItem,
                secretButtonItem
        );
    }

    public CompatMaterialSet registerStoneFamily(
            String materialName,
            MapColor mapColor,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton
    ) {
        return registerStoneFamily(
                materialName,
                mapColor,
                CompatMaterialKind.STONE.defaultSoundType(),
                CompatMaterialKind.STONE.defaultSecretDestroyTime(),
                CompatMaterialKind.STONE.defaultSecretExplosionResistance(),
                materialName + "_bricks",
                CompatSecretButtonStyle.BIG_BRICK,
                includeNormalButton,
                includeLargeButton,
                includeSecretButton
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public CompatMaterialSet registerStoneFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            float secretDestroyTime,
            float secretExplosionResistance,
            String secretBaseBlockPath,
            CompatSecretButtonStyle secretStyle,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton
    ) {
        return registerStoneFamily(
                materialName,
                mapColor,
                soundType,
                secretDestroyTime,
                secretExplosionResistance,
                secretBaseBlockPath,
                secretStyle,
                includeNormalButton,
                includeLargeButton,
                includeSecretButton,
                null,
                null
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public CompatMaterialSet registerStoneFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            float secretDestroyTime,
            float secretExplosionResistance,
            String secretBaseBlockPath,
            CompatSecretButtonStyle secretStyle,
            boolean includeNormalButton,
            boolean includeLargeButton,
            boolean includeSecretButton,
            @Nullable ButtonFeedbackProfile buttonFeedbackProfile,
            @Nullable ButtonFeedbackProfile secretFeedbackProfile
    ) {
        String name = requireNonBlank(materialName, "materialName");
        Objects.requireNonNull(mapColor, "mapColor");
        Objects.requireNonNull(soundType, "soundType");
        requireNonBlank(secretBaseBlockPath, "secretBaseBlockPath");
        Objects.requireNonNull(secretStyle, "secretStyle");

        RegistryEntry<Block> button = null;
        RegistryEntry<Item> buttonItem = null;
        if (includeNormalButton) {
            String blockId = name + "_button";
            button = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, false),
                    props -> new StoneButton(props, false, buttonFeedbackProfile)
            );
            buttonItem = registerBlockItem(blockId, button);
        }

        RegistryEntry<Block> largeButton = null;
        RegistryEntry<Item> largeButtonItem = null;
        if (includeLargeButton) {
            String blockId = name + "_large_button";
            largeButton = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, false),
                    props -> new StoneButton(props, true, buttonFeedbackProfile)
            );
            largeButtonItem = registerBlockItem(blockId, largeButton);
        }

        RegistryEntry<Block> secretButton = null;
        RegistryEntry<Item> secretButtonItem = null;
        if (includeSecretButton) {
            String blockId = name + secretStyle.defaultSuffix();
            secretButton = registerBlock(
                    blockId,
                    () -> secretProperties(mapColor, soundType, true, secretDestroyTime, secretExplosionResistance),
                    props -> secretStyle.create(props, lazyModBlock(secretBaseBlockPath), secretFeedbackProfile)
            );
            secretButtonItem = registerBlockItem(blockId, secretButton);
        }

        return new CompatMaterialSet(
                this.sourceModId,
                name,
                CompatMaterialKind.STONE,
                button,
                largeButton,
                secretButton,
                buttonItem,
                largeButtonItem,
                secretButtonItem
        );
    }

    public CompatMaterialSet registerMetalFamily(
            String materialName,
            MapColor mapColor,
            boolean includeNormalButton,
            boolean includeLargeButton
    ) {
        return registerMetalFamily(
                materialName,
                mapColor,
                CompatMaterialKind.METAL.defaultSoundType(),
                includeNormalButton,
                includeLargeButton
        );
    }

    public CompatMaterialSet registerMetalFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            boolean includeNormalButton,
            boolean includeLargeButton
    ) {
        return registerMetalFamily(
                materialName,
                mapColor,
                soundType,
                includeNormalButton,
                includeLargeButton,
                ButtonFeedbackProfiles.COMPAT_METAL
        );
    }

    public CompatMaterialSet registerMetalFamily(
            String materialName,
            MapColor mapColor,
            SoundType soundType,
            boolean includeNormalButton,
            boolean includeLargeButton,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        String name = requireNonBlank(materialName, "materialName");
        Objects.requireNonNull(mapColor, "mapColor");
        Objects.requireNonNull(soundType, "soundType");
        ButtonFeedbackProfile resolvedProfile = feedbackProfile != null
                ? feedbackProfile
                : ButtonFeedbackProfiles.COMPAT_METAL;

        RegistryEntry<Block> button = null;
        RegistryEntry<Item> buttonItem = null;
        if (includeNormalButton) {
            String blockId = name + "_button";
            button = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, true),
                    props -> new ArrowButton(props, false, resolvedProfile)
            );
            buttonItem = registerBlockItem(blockId, button);
        }

        RegistryEntry<Block> largeButton = null;
        RegistryEntry<Item> largeButtonItem = null;
        if (includeLargeButton) {
            String blockId = name + "_large_button";
            largeButton = registerBlock(
                    blockId,
                    () -> smallButtonProperties(mapColor, soundType, true),
                    props -> new ArrowButton(props, true, resolvedProfile)
            );
            largeButtonItem = registerBlockItem(blockId, largeButton);
        }

        return new CompatMaterialSet(
                this.sourceModId,
                name,
                CompatMaterialKind.METAL,
                button,
                largeButton,
                null,
                buttonItem,
                largeButtonItem,
                null
        );
    }

    @FunctionalInterface
    public interface CompatSecretButtonConstructor<V extends Enum<V> & CompatSecretButtonVariant> {
        AbstractCompatSecretButton<V> create(
                BlockBehaviour.Properties properties,
                V variant,
                Supplier<Block> disguiseBlockSupplier
        );
    }

    public <V extends Enum<V> & CompatSecretButtonVariant> RegistryEntry<Block> registerSecretButton(
            V variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            CompatSecretButtonConstructor<V> constructor
    ) {
        Objects.requireNonNull(variant, "variant");
        return registerSecretButton(
                variant,
                mapColor,
                soundType,
                strength,
                variant.isCutout() || variant.isTranslucent(),
                false,
                null,
                constructor
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public <V extends Enum<V> & CompatSecretButtonVariant> RegistryEntry<Block> registerSecretButton(
            V variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            boolean noOcclusion,
            boolean requiresCorrectToolForDrops,
            @Nullable ToIntFunction<BlockState> lightLevel,
            CompatSecretButtonConstructor<V> constructor
    ) {
        Objects.requireNonNull(variant, "variant");
        Objects.requireNonNull(mapColor, "mapColor");
        Objects.requireNonNull(soundType, "soundType");
        Objects.requireNonNull(constructor, "constructor");
        RegistryEntry<Block> block = registerBlock(
                variant.blockId(),
                () -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(strength)
                            .sound(soundType);
                    if (noOcclusion) {
                        props.noOcclusion();
                    }
                    if (requiresCorrectToolForDrops) {
                        props.requiresCorrectToolForDrops();
                    }
                    if (lightLevel != null) {
                        props.lightLevel(lightLevel);
                    }
                    return props;
                },
                props -> constructor.create(props, variant, lazyModBlock(variant.disguiseTargetPath()))
        );
        registerBlockItem(variant.blockId(), block);
        return block;
    }

    public RegistryEntry<Block> registerBlock(
            String name,
            Supplier<BlockBehaviour.Properties> properties,
            Function<BlockBehaviour.Properties, Block> factory
    ) {
        String blockName = requireNonBlank(name, "name");
        Objects.requireNonNull(properties, "properties");
        Objects.requireNonNull(factory, "factory");
        return this.blockRegistry.register(blockName, () -> {
            BlockBehaviour.Properties props = properties.get();
            //? if >=1.21.4 {
            /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, blockName)));
            *///?}
            return factory.apply(props);
        });
    }

    public RegistryEntry<Item> registerBlockItem(String name, RegistryEntry<? extends Block> block) {
        String itemName = requireNonBlank(name, "name");
        Objects.requireNonNull(block, "block");
        return IBRegistrationHelpers.registerBlockItem(this.itemRegistry, itemName, block);
    }

    public Supplier<Block> lazyModBlock(String blockPath) {
        return IBRegistrationHelpers.lazyBlockById(this.sourceModId, requireNonBlank(blockPath, "blockPath"));
    }

    public static BlockBehaviour.Properties smallButtonProperties(
            MapColor mapColor,
            SoundType soundType,
            boolean requiresCorrectToolForDrops
    ) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .strength(0.5f)
                .noCollission()
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)
                .sound(soundType);
        if (requiresCorrectToolForDrops) {
            props.requiresCorrectToolForDrops();
        }
        return props;
    }

    public static BlockBehaviour.Properties secretProperties(
            MapColor mapColor,
            SoundType soundType,
            boolean requiresCorrectToolForDrops,
            float destroyTime,
            float explosionResistance
    ) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .noOcclusion()
                .sound(soundType)
                .strength(destroyTime, explosionResistance);
        if (requiresCorrectToolForDrops) {
            props.requiresCorrectToolForDrops();
        }
        return props;
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }
}
