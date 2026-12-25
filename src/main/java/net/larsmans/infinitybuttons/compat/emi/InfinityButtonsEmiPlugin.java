package net.larsmans.infinitybuttons.compat.emi;

//? if <1.21.4 {
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;

@EmiEntrypoint
public class InfinityButtonsEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registerCopperInteractions(registry);
        if (RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes()) {
            registerInfoRecipes(registry);
        }
    }

    private static void registerCopperInteractions(EmiRegistry registry) {
        EmiStack honeycomb = EmiStack.of(Items.HONEYCOMB);
        EmiIngredient axes = EmiIngredient.of(ItemTags.AXES);
        EmiStack honeyBottle = EmiStack.of(Items.HONEY_BOTTLE).setRemainder(EmiStack.of(Items.GLASS_BOTTLE));

        registerInteractionMap(registry, InfinityButtonsUtil.WAX_ON_BY_BLOCK.get(), honeycomb, false, "wax_on");
        registerInteractionMap(registry, InfinityButtonsUtil.WAX_OFF_BY_BLOCK.get(), axes, true, "wax_off");
        registerInteractionMap(registry, InfinityButtonsUtil.PREVIOUS_BY_BLOCK.get(), axes, true, "scrape");
        registerInteractionMap(registry, InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get(), honeyBottle, false, "sticky_on");
        registerInteractionMap(registry, InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get(), axes, true, "sticky_off");
    }

    private static void registerInteractionMap(
            EmiRegistry registry,
            Map<Block, Block> mapping,
            EmiIngredient tool,
            boolean catalyst,
            String category
    ) {
        for (Map.Entry<Block, Block> entry : mapping.entrySet()) {
            Block input = entry.getKey();
            Block output = entry.getValue();
            String outputPath = BuiltInRegistries.BLOCK.getKey(output).getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    InfinityButtons.MOD_ID,
                    "/world_interaction/" + category + "/" + outputPath
            );
            registry.addRecipe(EmiWorldInteractionRecipe.builder()
                    .id(id)
                    .leftInput(EmiStack.of(input))
                    .rightInput(tool, catalyst)
                    .output(EmiStack.of(output))
                    .build());
        }
    }

    private static void registerInfoRecipes(EmiRegistry registry) {
        for (RecipeViewerInfoHelper.InfoEntry entry : RecipeViewerInfoHelper.getInfoEntries()) {
            List<EmiIngredient> ingredients = entry.stacks().stream()
                    .map(InfinityButtonsEmiPlugin::toEmiIngredient)
                    .toList();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    InfinityButtons.MOD_ID,
                    "/info/" + entry.id()
            );
            registry.addRecipe(new EmiInfoRecipe(
                    ingredients,
                    List.of(Component.translatable(entry.translationKey())),
                    id
            ));
        }
    }

    private static EmiIngredient toEmiIngredient(ItemStack stack) {
        return EmiStack.of(stack);
    }
}
//?} else {
/*public class InfinityButtonsEmiPlugin {
}
*///?}
