package net.larsmans.infinitybuttons;

//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraItems;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherItems;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureItems;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgItems;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonItems;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsItems;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresItems;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersItems;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesItems;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatItems;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatItems;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchItems;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterItems;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryItems;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerItems;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureItems;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrItems;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageItems;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesItems;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;

public final class TestBlockFactory {

    private static Map<String, Block> cachedAllRegisteredBlocks;

    private TestBlockFactory() {
    }

    public static <T extends Block> T constructTestBlock(Supplier<T> factory) {
        return constructOnRegistry(BuiltInRegistries.BLOCK, factory);
    }

    public static Block constructCompatTestBlock(RegistryEntry<? extends Block> entry) {
        if (entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_BUTTON
                || entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER
                || entry == AetherBlocks.AMBROSIUM_WALL_TORCH_BUTTON
                || entry == EternalStarlightBlocks.DOOMED_WALL_TORCH_BUTTON) {
            boolean isLever = entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER;
            return constructTestBlock(() -> new WallTorchButton(
                    withTestId(IBRegistrationHelpers.torchProperties(14), entry.getId().getPath()),
                    ParticleTypes.FLAME,
                    isLever,
                    () -> Blocks.TORCH
            ));
        }
        if (entry == EternalStarlightBlocks.DOOMED_REDSTONE_WALL_TORCH_BUTTON) {
            return constructTestBlock(() -> new RedstoneWallTorchButton(
                    withTestId(IBRegistrationHelpers.torchProperties(7), entry.getId().getPath()),
                    false,
                    () -> Blocks.REDSTONE_TORCH
            ));
        }
        return constructTestBlock(entry::createUnregisteredInstance);
    }

    public static List<IBRegistry<Block>> allCompatBlockRegistries() {
        List<IBRegistry<Block>> registries = new ArrayList<>();
        registries.add(AetherBlocks.BLOCKS);
        registries.add(AnotherFurnitureBlocks.BLOCKS);
        registries.add(BopBlocks.BLOCKS);
        registries.add(CreateBlocks.BLOCKS);
        registries.add(DeeperDarkerBlocks.BLOCKS);
        registries.add(ExposureBlocks.BLOCKS);
        registries.add(FarmersDelightBlocks.BLOCKS);
        registries.add(FriendsAndFoesBlocks.BLOCKS);
        registries.add(GalosphereBlocks.BLOCKS);
        registries.add(CobblemonBlocks.BLOCKS);
        registries.add(VineryBlocks.BLOCKS);
        registries.add(AdAstraBlocks.BLOCKS);
        registries.add(EternalStarlightBlocks.BLOCKS);
        registries.add(RegionsUnexploredBlocks.BLOCKS);
        registries.add(BwgBlocks.BLOCKS);
        registries.add(BumblezoneBlocks.BLOCKS);
        registries.add(CookingForBlockheadsBlocks.BLOCKS);
        registries.add(McwFurnituresBlocks.BLOCKS);
        registries.add(StorageDrawersBlocks.BLOCKS);
        registries.add(FishOfThievesBlocks.BLOCKS);
        registries.add(PfmCompatBlocks.BLOCKS);
        registries.add(ToughAsNailsCompatBlocks.BLOCKS);
        registries.add(MagnumTorchBlocks.BLOCKS);
        registries.add(TorchMasterBlocks.BLOCKS);
        registries.add(HandcraftedBlocks.BLOCKS);
        registries.add(LootrBlocks.BLOCKS);
        registries.add(McwLightsBlocks.BLOCKS);
        registries.add(MyNethersDelightBlocks.BLOCKS);
        registries.add(SupplementariesBlocks.BLOCKS);
        registries.add(TomsStorageBlocks.BLOCKS);
        registries.add(WaystonesBlocks.BLOCKS);
        //? if neoforge {
        registries.add(TwilightForestBlocks.BLOCKS);
        //?}
        return registries;
    }

    public static List<IBRegistry<Item>> allCompatItemRegistries() {
        List<IBRegistry<Item>> registries = new ArrayList<>();
        registries.add(AetherItems.ITEMS);
        registries.add(AnotherFurnitureItems.ITEMS);
        registries.add(BopItems.ITEMS);
        registries.add(CreateItems.ITEMS);
        registries.add(DeeperDarkerItems.ITEMS);
        registries.add(ExposureItems.ITEMS);
        registries.add(FarmersDelightItems.ITEMS);
        registries.add(FriendsAndFoesItems.ITEMS);
        registries.add(GalosphereItems.ITEMS);
        registries.add(CobblemonItems.ITEMS);
        registries.add(VineryItems.ITEMS);
        registries.add(AdAstraItems.ITEMS);
        registries.add(EternalStarlightItems.ITEMS);
        registries.add(RegionsUnexploredItems.ITEMS);
        registries.add(BwgItems.ITEMS);
        registries.add(BumblezoneItems.ITEMS);
        registries.add(CookingForBlockheadsItems.ITEMS);
        registries.add(McwFurnituresItems.ITEMS);
        registries.add(StorageDrawersItems.ITEMS);
        registries.add(FishOfThievesItems.ITEMS);
        registries.add(PfmCompatItems.ITEMS);
        registries.add(ToughAsNailsCompatItems.ITEMS);
        registries.add(MagnumTorchItems.ITEMS);
        registries.add(TorchMasterItems.ITEMS);
        registries.add(HandcraftedItems.ITEMS);
        registries.add(LootrItems.ITEMS);
        registries.add(McwLightsItems.ITEMS);
        registries.add(MyNethersDelightItems.ITEMS);
        registries.add(SupplementariesItems.ITEMS);
        registries.add(TomsStorageItems.ITEMS);
        registries.add(WaystonesItems.ITEMS);
        //? if neoforge {
        registries.add(TwilightForestItems.ITEMS);
        //?}
        return registries;
    }

    public static Set<String> collectAllRegisteredBlockPaths() {
        Set<String> ids = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            ids.add(entry.getId().getPath());
        }
        for (IBRegistry<Block> registry : allCompatBlockRegistries()) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                ids.add(entry.getId().getPath());
            }
        }
        return ids;
    }

    public static Set<String> collectLoaderExemptBlockAndItemPaths() {
        //? if neoforge {
        return Set.of();
        //?} else {
        /*return Set.of(
                "twilight_oak_plank_secret_button",
                "canopy_plank_secret_button",
                "twilight_mangrove_plank_secret_button",
                "dark_plank_secret_button",
                "time_plank_secret_button",
                "transformation_plank_secret_button",
                "mining_plank_secret_button",
                "sorting_plank_secret_button",
                "mazestone_brick_secret_button",
                "underbrick_secret_button",
                "castle_brick_secret_button",
                "carminite_reactor_button",
                "firefly_jar_button",
                "cicada_jar_button"
        );
        *///?}
    }

    public static Set<String> collectAllRegisteredItemPaths() {
        Set<String> ids = new TreeSet<>();
        for (RegistryEntry<? extends Item> entry : InfinityButtonsItems.ITEMS.getEntries()) {
            ids.add(entry.getId().getPath());
        }
        for (IBRegistry<Item> registry : allCompatItemRegistries()) {
            for (RegistryEntry<? extends Item> entry : registry.getEntries()) {
                ids.add(entry.getId().getPath());
            }
        }
        return ids;
    }

    public static synchronized Map<String, Block> constructAllRegisteredBlocks() {
        if (cachedAllRegisteredBlocks != null) {
            return cachedAllRegisteredBlocks;
        }
        Map<String, Block> blocks = new LinkedHashMap<>();
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            blocks.put(entry.getId().getPath(), constructTestBlock(entry::get));
        }
        for (IBRegistry<Block> registry : allCompatBlockRegistries()) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                blocks.put(entry.getId().getPath(), constructCompatTestBlock(entry));
            }
        }
        cachedAllRegisteredBlocks = Collections.unmodifiableMap(blocks);
        return cachedAllRegisteredBlocks;
    }

    public static <T extends BlockEntity> BlockEntityType<T> constructTestBlockEntityType(Block... validBlocks) {
        return constructOnRegistry(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                () -> IBRegistrationHelpers.createBlockEntityType((pos, state) -> null, validBlocks)
        );
    }

    private static <T> T constructOnRegistry(Registry<?> registry, Supplier<T> factory) {
        if (!(registry instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (wasFrozen) {
                frozenField.setBoolean(mappedRegistry, false);
            }
            try {
                T entry = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(entry);
                }
                return entry;
            } finally {
                if (wasFrozen) {
                    frozenField.setBoolean(mappedRegistry, true);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test entry on frozen registry", e);
        }
    }

    public static BlockBehaviour.Properties testBlockProperties(String name) {
        return withTestId(BlockBehaviour.Properties.of(), name);
    }

    public static BlockBehaviour.Properties withTestId(BlockBehaviour.Properties props, String name) {
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }

    public static <T extends Item> T constructTestItem(Supplier<T> factory) {
        return constructOnRegistry(BuiltInRegistries.ITEM, factory);
    }

    public static Item.Properties testItemProperties(String name) {
        return withTestItemId(new Item.Properties(), name);
    }

    public static Item.Properties withTestItemId(Item.Properties props, String name) {
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }
}
