package net.larsmans.infinitybuttons.compat.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
//? if neoforge {
import me.shedaniel.rei.forge.REIPluginClient;
//?}
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import me.shedaniel.rei.plugin.common.displays.DefaultOxidationScrapingDisplay;
import me.shedaniel.rei.plugin.common.displays.DefaultWaxScrapingDisplay;
import me.shedaniel.rei.plugin.common.displays.DefaultWaxingDisplay;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapelessDisplay;
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.Optional;

//? if neoforge {
@REIPluginClient
//?}
public class InfinityButtonsReiPlugin implements REIClientPlugin {

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registerCopperInteractions(registry);
        registerInfoDisplays(registry);
    }

    private static void registerCopperInteractions(DisplayRegistry registry) {
        for (Map.Entry<Block, Block> entry : InfinityButtonsUtil.WAX_ON_BY_BLOCK.get().entrySet()) {
            registry.add(new DefaultWaxingDisplay(
                    List.of(blockIngredient(entry.getKey())),
                    List.of(blockIngredient(entry.getValue()))
            ));
        }
        for (Map.Entry<Block, Block> entry : InfinityButtonsUtil.WAX_OFF_BY_BLOCK.get().entrySet()) {
            registry.add(new DefaultWaxScrapingDisplay(
                    List.of(blockIngredient(entry.getKey())),
                    List.of(blockIngredient(entry.getValue()))
            ));
        }
        for (Map.Entry<Block, Block> entry : InfinityButtonsUtil.PREVIOUS_BY_BLOCK.get().entrySet()) {
            registry.add(new DefaultOxidationScrapingDisplay(
                    List.of(blockIngredient(entry.getKey())),
                    List.of(blockIngredient(entry.getValue()))
            ));
        }
        EntryIngredient honeyBottle = itemIngredient(Items.HONEY_BOTTLE);
        for (Map.Entry<Block, Block> entry : InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get().entrySet()) {
            List<EntryIngredient> inputs = List.of(blockIngredient(entry.getKey()), honeyBottle);
            List<EntryIngredient> outputs = List.of(blockIngredient(entry.getValue()));
            //? if <1.21.4 {
            registry.add(DefaultCustomShapelessDisplay.simple(inputs, outputs, Optional.empty()));
            //?} else {
            /*registry.add(new DefaultCustomShapelessDisplay(inputs, outputs, Optional.empty()));
            *///?}
        }
        for (Map.Entry<Block, Block> entry : InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get().entrySet()) {
            registry.add(new DefaultWaxScrapingDisplay(
                    List.of(blockIngredient(entry.getKey())),
                    List.of(blockIngredient(entry.getValue()))
            ));
        }
    }

    private static EntryIngredient blockIngredient(Block block) {
        return EntryIngredients.ofItemStacks(List.of(new ItemStack(block)));
    }

    private static EntryIngredient itemIngredient(Item item) {
        return EntryIngredients.ofItemStacks(List.of(new ItemStack(item)));
    }

    private static void registerInfoDisplays(DisplayRegistry registry) {
        for (RecipeViewerInfoHelper.InfoEntry entry : RecipeViewerInfoHelper.getInfoEntries()) {
            if (entry.stacks().isEmpty()) {
                continue;
            }
            EntryIngredient stacks = EntryIngredients.ofItemStacks(entry.stacks());
            Component title = entry.stacks().getFirst().getHoverName();
            DefaultInformationDisplay display = DefaultInformationDisplay.createFromEntries(stacks, title)
                    .line(Component.translatable(entry.translationKey()));
            registry.add(display);
        }
    }
}
