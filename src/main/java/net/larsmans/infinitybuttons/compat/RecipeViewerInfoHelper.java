package net.larsmans.infinitybuttons.compat;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public final class RecipeViewerInfoHelper {
    public static final String EMI_MOD_ID = "emi";
    public static final String JEI_MOD_ID = "jei";
    public static final String REI_MOD_ID = "roughlyenoughitems";

    public static final String INFO_COPPER_BUTTONS = "infinitybuttons.info.copper_buttons";
    public static final String INFO_WAXED_COPPER_BUTTONS = "infinitybuttons.info.waxed_copper_buttons";
    public static final String INFO_STICKY_COPPER_BUTTONS = "infinitybuttons.info.sticky_copper_buttons";
    public static final String INFO_SAFE_EMERGENCY_BUTTONS = "infinitybuttons.info.safe_emergency_buttons";
    public static final String INFO_SECRET_BUTTONS = "infinitybuttons.info.secret_buttons";
    public static final String INFO_LETTER_BUTTONS = "infinitybuttons.info.letter_buttons";
    public static final String INFO_LANTERN_BUTTONS = "infinitybuttons.info.lantern_buttons";
    public static final String INFO_TORCH_BUTTONS = "infinitybuttons.info.torch_buttons";

    private static final List<String> ALL_TRANSLATION_KEYS = List.of(
            INFO_COPPER_BUTTONS,
            INFO_WAXED_COPPER_BUTTONS,
            INFO_STICKY_COPPER_BUTTONS,
            INFO_SAFE_EMERGENCY_BUTTONS,
            INFO_SECRET_BUTTONS,
            INFO_LETTER_BUTTONS,
            INFO_LANTERN_BUTTONS,
            INFO_TORCH_BUTTONS
    );

    private RecipeViewerInfoHelper() {
    }

    public record InfoEntry(String id, List<ItemStack> stacks, String translationKey) {
    }

    public static boolean shouldRegisterEmiInfoRecipes() {
        return shouldRegisterEmiInfoRecipes(IBServices.PLATFORM.isModLoaded(JEI_MOD_ID));
    }

    public static boolean shouldRegisterEmiInfoRecipes(boolean jeiLoaded) {
        return !jeiLoaded;
    }

    public static List<String> getAllTranslationKeys() {
        return ALL_TRANSLATION_KEYS;
    }

    public static List<InfoEntry> getInfoEntries() {
        List<InfoEntry> entries = new ArrayList<>();
        addIfNonEmpty(entries, "copper_buttons",
                toItemStacks(InfinityButtonsUtil.WAX_ON_BY_BLOCK.get().keySet()),
                INFO_COPPER_BUTTONS);
        addIfNonEmpty(entries, "waxed_copper_buttons",
                toItemStacks(InfinityButtonsUtil.WAX_ON_BY_BLOCK.get().values()),
                INFO_WAXED_COPPER_BUTTONS);
        addIfNonEmpty(entries, "sticky_copper_buttons",
                toItemStacks(InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get().values()),
                INFO_STICKY_COPPER_BUTTONS);
        addIfNonEmpty(entries, "safe_emergency_buttons",
                collectBlocksMatching(block -> block instanceof SafeEmergencyButton),
                INFO_SAFE_EMERGENCY_BUTTONS);
        addIfNonEmpty(entries, "secret_buttons",
                collectBlocksMatching(RecipeViewerInfoHelper::isSecretButtonInfoBlock),
                INFO_SECRET_BUTTONS);
        addIfNonEmpty(entries, "letter_buttons",
                collectBlocksMatching(block -> block instanceof LetterButton),
                INFO_LETTER_BUTTONS);
        addIfNonEmpty(entries, "lantern_buttons",
                collectBlocksMatching(block -> block instanceof LanternButton),
                INFO_LANTERN_BUTTONS);
        addIfNonEmpty(entries, "torch_buttons",
                collectBlocksMatching(RecipeViewerInfoHelper::isTorchButtonInfoBlock),
                INFO_TORCH_BUTTONS);
        return List.copyOf(entries);
    }

    public static boolean isSecretButtonInfoBlock(Block block) {
        return block instanceof AbstractSecretButton
                || block instanceof FarmersDelightKitchenButton
                || block instanceof ChippedWorkbenchButton;
    }

    public static boolean isTorchButtonInfoBlock(Block block) {
        return block instanceof TorchButton || block instanceof RedstoneTorchButton;
    }

    private static void addIfNonEmpty(List<InfoEntry> entries, String id, List<ItemStack> stacks, String translationKey) {
        if (!stacks.isEmpty()) {
            entries.add(new InfoEntry(id, stacks, translationKey));
        }
    }

    private static List<ItemStack> toItemStacks(Collection<Block> blocks) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Block block : blocks) {
            Item item = block.asItem();
            if (item != Items.AIR) {
                stacks.add(new ItemStack(item));
            }
        }
        return List.copyOf(stacks);
    }

    private static List<ItemStack> collectBlocksMatching(Predicate<Block> predicate) {
        return collectBlocksMatching(BuiltInRegistries.BLOCK, BuiltInRegistries.BLOCK::getKey, Block::asItem, predicate);
    }

    public static List<ItemStack> collectBlocksMatching(
            Iterable<? extends Block> blocks,
            Function<Block, ResourceLocation> keyResolver,
            Function<Block, Item> itemResolver,
            Predicate<Block> predicate
    ) {
        List<ItemStack> stacks = new ArrayList<>();
        Set<Item> seenItems = new LinkedHashSet<>();
        for (Block block : blocks) {
            ResourceLocation id = keyResolver.apply(block);
            if (id != null && InfinityButtons.MOD_ID.equals(id.getNamespace()) && predicate.test(block)) {
                Item item = itemResolver.apply(block);
                if (item != null && item != Items.AIR && seenItems.add(item)) {
                    stacks.add(new ItemStack(item));
                }
            }
        }
        return List.copyOf(stacks);
    }
}
