package net.larsmans.infinitybuttons.item;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.minecraft.core.particles.ParticleTypes;
//? if neoforge {
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructCompatTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestItem;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static net.larsmans.infinitybuttons.TestBlockFactory.testItemProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
//? if neoforge {
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
//?}

@ExtendWith(MinecraftTestBootstrapExtension.class)
class InfinityButtonsItemGroupTest {

    private static final List<String> BEFORE_PLANKS_PATHS = List.of(
            "brick_secret_button",
            "stone_brick_secret_button",
            "mossy_stone_brick_secret_button",
            "cracked_stone_brick_secret_button",
            "chiseled_stone_brick_secret_button",
            "deepslate_brick_secret_button",
            "cracked_deepslate_brick_secret_button",
            "deepslate_tile_secret_button",
            "cracked_deepslate_tile_secret_button"
    );

    @Test
    void testRankClassifiesAllFourteenPriorityGroupsAndFallback() {
        Map<Block, ResourceLocation> blockIds = new HashMap<>();

        Item smallWood = blockItem(
                constructTestBlock(() -> new WoodenButton(testBlockProperties("rank_small_wood"), false)),
                "rank_small_wood",
                blockIds
        );
        Item smallStone = blockItem(
                constructTestBlock(() -> new StoneButton(testBlockProperties("rank_small_stone"), false)),
                "rank_small_stone",
                blockIds
        );
        Item largeWood = blockItem(
                constructTestBlock(() -> new WoodenButton(testBlockProperties("rank_large_wood"), true)),
                "rank_large_wood",
                blockIds
        );
        Item largeStone = blockItem(
                constructTestBlock(() -> new StoneButton(testBlockProperties("rank_large_stone"), true)),
                "rank_large_stone",
                blockIds
        );
        Item emergency = blockItem(
                constructTestBlock(() -> new EmergencyButton(testBlockProperties("rank_emergency"))),
                "rank_emergency",
                blockIds
        );
        Item safeEmergency = blockItem(
                constructTestBlock(() -> new SafeEmergencyButton(testBlockProperties("rank_safe_emergency"))),
                "rank_safe_emergency",
                blockIds
        );
        Item bookshelfSecret = blockItem(
                constructTestBlock(() -> new BookshelfSecretButton(testBlockProperties("rank_bookshelf"), Blocks.BOOKSHELF)),
                "rank_bookshelf",
                blockIds
        );
        Item plankSecret = blockItem(
                constructTestBlock(() -> new PlankSecretButton(testBlockProperties("rank_plank"), Blocks.OAK_PLANKS)),
                "rank_plank",
                blockIds
        );
        Item otherSecret = blockItem(
                constructTestBlock(() -> new BigBrickSecretButton(testBlockProperties("rank_other_secret"), Blocks.NETHER_BRICKS)),
                "rank_other_secret",
                blockIds
        );
        Item doorbell = blockItem(
                constructTestBlock(() -> new DoorbellButton(testBlockProperties("rank_doorbell"))),
                "rank_doorbell",
                blockIds
        );
        Item lamp = blockItem(
                constructTestBlock(() -> new LampButton(testBlockProperties("rank_lamp"), false)),
                "rank_lamp",
                blockIds
        );
        Item letter = blockItem(
                constructTestBlock(() -> new LetterButton(testBlockProperties("rank_letter"), false)),
                "rank_letter",
                blockIds
        );
        Item suppMechanism = blockItem(
                constructCompatTestBlock(SupplementariesBlocks.FAUCET_BUTTON),
                "faucet_button",
                blockIds
        );
        Item afMechanism = blockItem(
                constructCompatTestBlock(AnotherFurnitureBlocks.SERVICE_BELL_BUTTON),
                "service_bell_button",
                blockIds
        );
        Item exposureOptical = blockItem(
                constructCompatTestBlock(ExposureBlocks.LIGHTROOM_PRINT_BUTTON),
                "lightroom_print_button",
                blockIds
        );
        Item lantern = blockItem(
                constructTestBlock(() -> new LanternButton(testBlockProperties("rank_lantern"), false)),
                "rank_lantern",
                blockIds
        );
        Item console = blockItem(
                constructTestBlock(() -> new SmallConsoleButton(testBlockProperties("rank_console"), false)),
                "rank_console",
                blockIds
        );
        Item torch = blockItem(
                constructTestBlock(() -> new TorchButton(testBlockProperties("rank_torch"), ParticleTypes.FLAME, false)),
                "rank_torch",
                blockIds
        );
        Item trophy = blockItem(
                constructTestBlock(() -> new TestTrophyButton(testBlockProperties("rank_trophy"))),
                "rank_trophy",
                blockIds
        );

        assertEquals("AA", InfinityButtonsItemGroup.rank(smallWood, blockIds::get));
        assertEquals("AZ", InfinityButtonsItemGroup.rank(smallStone, blockIds::get));
        assertEquals("BA", InfinityButtonsItemGroup.rank(largeWood, blockIds::get));
        assertEquals("BZ", InfinityButtonsItemGroup.rank(largeStone, blockIds::get));
        assertEquals("C", InfinityButtonsItemGroup.rank(emergency, blockIds::get));
        assertEquals("C", InfinityButtonsItemGroup.rank(safeEmergency, blockIds::get));
        assertEquals("DA", InfinityButtonsItemGroup.rank(bookshelfSecret, blockIds::get));
        for (String beforePlankPath : BEFORE_PLANKS_PATHS) {
            Item beforePlankItem = blockItem(
                    constructTestBlock(() -> new BigBrickSecretButton(testBlockProperties(beforePlankPath), Blocks.BRICKS)),
                    beforePlankPath,
                    blockIds
            );
            assertEquals("DB", InfinityButtonsItemGroup.rank(beforePlankItem, blockIds::get),
                    "Expected DB rank for BEFORE_PLANKS path " + beforePlankPath);
        }
        assertEquals("DC", InfinityButtonsItemGroup.rank(plankSecret, blockIds::get));
        assertEquals("DZ", InfinityButtonsItemGroup.rank(otherSecret, blockIds::get));
        assertEquals("E", InfinityButtonsItemGroup.rank(doorbell, blockIds::get));
        assertEquals("E", InfinityButtonsItemGroup.rank(lamp, blockIds::get));
        assertEquals("E", InfinityButtonsItemGroup.rank(letter, blockIds::get));
        assertEquals("E", InfinityButtonsItemGroup.rank(suppMechanism, blockIds::get));
        assertEquals("E", InfinityButtonsItemGroup.rank(afMechanism, blockIds::get));
        // ExposureOpticalButton extends AbstractAnimatedCompatButton -> AbstractSmallButton (large=true),
        // so it matches the AbstractSmallButton branch before the "E" branch.
        assertEquals("BZ", InfinityButtonsItemGroup.rank(exposureOptical, blockIds::get));
        assertEquals("F", InfinityButtonsItemGroup.rank(lantern, blockIds::get));
        assertEquals("G", InfinityButtonsItemGroup.rank(console, blockIds::get));
        assertEquals("H", InfinityButtonsItemGroup.rank(torch, blockIds::get));
        assertEquals("I", InfinityButtonsItemGroup.rank(trophy, blockIds::get));

        // Uncategorized block item and plain non-block item fall back to "ZZ"
        assertEquals("ZZ", InfinityButtonsItemGroup.rank(Items.STONE, blockIds::get));
        assertEquals("ZZ", InfinityButtonsItemGroup.rank(Items.STICK, blockIds::get));
    }

    @Test
    void testBuildContentsFiltersToModNamespaceAndSortsByRankThenPath() {
        Map<Block, ResourceLocation> blockIds = new HashMap<>();
        Map<Item, ResourceLocation> itemIds = new HashMap<>();

        Item zebraEmergency = registerSynthetic(
                constructTestBlock(() -> new EmergencyButton(testBlockProperties("z_emergency"))),
                InfinityButtons.MOD_ID,
                "z_emergency",
                blockIds,
                itemIds
        );
        Item alphaEmergency = registerSynthetic(
                constructTestBlock(() -> new EmergencyButton(testBlockProperties("a_emergency"))),
                InfinityButtons.MOD_ID,
                "a_emergency",
                blockIds,
                itemIds
        );
        Item smallWood = registerSynthetic(
                constructTestBlock(() -> new WoodenButton(testBlockProperties("oak_small"), false)),
                InfinityButtons.MOD_ID,
                "oak_small",
                blockIds,
                itemIds
        );
        Item lantern = registerSynthetic(
                constructTestBlock(() -> new LanternButton(testBlockProperties("lantern_btn"), false)),
                InfinityButtons.MOD_ID,
                "lantern_btn",
                blockIds,
                itemIds
        );
        Item fallbackModItem = constructTestItem(() -> new Item(testItemProperties("zzz_misc")));
        itemIds.put(fallbackModItem, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "zzz_misc"));

        // Non-mod namespace items that must be excluded
        itemIds.put(Items.STONE, ResourceLocation.fromNamespaceAndPath("minecraft", "stone"));
        Item otherModItem = registerSynthetic(
                constructTestBlock(() -> new WoodenButton(testBlockProperties("other_mod_btn"), false)),
                "othermod",
                "other_mod_btn",
                blockIds,
                itemIds
        );

        List<Item> input = List.of(
                fallbackModItem,
                Items.STONE,
                lantern,
                otherModItem,
                zebraEmergency,
                smallWood,
                alphaEmergency
        );

        List<Item> accepted = new ArrayList<>();
        CreativeModeTab.Output output = (stack, visibility) -> accepted.add(stack.getItem());
        InfinityButtonsItemGroup.buildContents(input, itemIds::get, blockIds::get, output);

        assertEquals(
                List.of(smallWood, alphaEmergency, zebraEmergency, lantern, fallbackModItem),
                accepted
        );
    }

    //? if neoforge {
    @Test
    void testBuildContentsAgainstBuiltInRegistryFiltersAndSortsRegisteredModItems() {
        List<Item> accepted = new ArrayList<>();
        CreativeModeTab.Output output = (stack, visibility) -> accepted.add(stack.getItem());

        InfinityButtonsItemGroup.buildContents(null, output);

        assertFalse(accepted.isEmpty(), "Expected registered InfinityButtons items in creative tab");
        String prevRank = "";
        String prevPath = "";
        for (Item item : accepted) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            assertNotNull(id);
            assertEquals(InfinityButtons.MOD_ID, id.getNamespace());
            String currentRank = InfinityButtonsItemGroup.rank(item);
            String currentPath = id.getPath();
            int rankCmp = prevRank.compareTo(currentRank);
            assertTrue(
                    rankCmp < 0 || (rankCmp == 0 && prevPath.compareTo(currentPath) <= 0),
                    "Out-of-order creative tab entry: (" + prevRank + ", " + prevPath + ") before ("
                            + currentRank + ", " + currentPath + ")"
            );
            prevRank = currentRank;
            prevPath = currentPath;
        }
    }
    //?}

    private static Item blockItem(Block block, String path, Map<Block, ResourceLocation> blockIds) {
        blockIds.put(block, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, path));
        return constructTestItem(() -> new BlockItem(block, testItemProperties(path)));
    }

    private static Item registerSynthetic(
            Block block,
            String namespace,
            String path,
            Map<Block, ResourceLocation> blockIds,
            Map<Item, ResourceLocation> itemIds
    ) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, path);
        blockIds.put(block, id);
        Item item = constructTestItem(() -> new BlockItem(block, testItemProperties(path)));
        itemIds.put(item, id);
        return item;
    }

    private static final class TestTrophyButton extends TrophyButton {
        private TestTrophyButton(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(TestTrophyButton::new);
        }
    }
}
