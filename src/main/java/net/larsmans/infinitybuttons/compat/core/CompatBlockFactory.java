package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.InfinityButtons;
//? if >=1.21.5 {
/*import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
*///?}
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
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if >=1.21.5 {
/*import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}
import org.jetbrains.annotations.Nullable;

//? if >=1.21.5 {
/*import java.util.ArrayList;
import java.util.List;
*///?}
import java.util.Objects;
//? if >=1.21.5 {
/*import java.util.function.Consumer;
*///?}
import java.util.function.Function;
import java.util.function.Supplier;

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
        return this.itemRegistry.register(itemName, () -> {
            Block resolvedBlock = block.get();
            Item.Properties props = blockItemProperties(itemName);
            //? if >=1.21.5 {
            /*if (resolvedBlock instanceof HoverTextBlock hoverTextBlock) {
                return new BlockItem(resolvedBlock, props) {
                    @Override
                    public void appendHoverText(
                            ItemStack stack,
                            Item.TooltipContext context,
                            TooltipDisplay tooltipDisplay,
                            Consumer<Component> tooltipAdder,
                            TooltipFlag flag
                    ) {
                        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
                        List<Component> lines = new ArrayList<>();
                        hoverTextBlock.appendHoverText(stack, context, lines, flag);
                        lines.forEach(tooltipAdder);
                    }
                };
            }
            *///?}
            return new BlockItem(resolvedBlock, props);
        });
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

    private static Item.Properties blockItemProperties(String name) {
        Item.Properties props = new Item.Properties();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        props.useBlockDescriptionPrefix();
        *///?}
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
