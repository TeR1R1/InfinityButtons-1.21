package net.larsmans.infinitybuttons;

import java.util.Set;

public final class CompatTestIds {

    public static final Set<String> NEOFORGE_ONLY_TWILIGHT_FOREST_IDS = Set.of(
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

    public static final Set<String> KNOWN_INVALID_EXTERNAL_TEXTURES = Set.of(
            "supplementaries:block/stone_tile",
            "supplementaries:block/blackstone_tile",
            "supplementaries:block/checker_block",
            "supplementaries:block/brittlestone_bricks",
            "supplementaries:block/hourglass_redstone",
            "handcrafted:block/stackable_book",
            "handcrafted:item/bear_trophy",
            "handcrafted:item/blaze_trophy",
            "handcrafted:item/fox_trophy",
            "handcrafted:item/goat_trophy",
            "handcrafted:item/wolf_trophy",
            "handcrafted:item/wither_skeleton_trophy",
            "twilightforest:block/twilight_oak_planks",
            "twilightforest:block/canopy_planks",
            "twilightforest:block/mangrove_planks",
            "twilightforest:block/dark_planks",
            "twilightforest:block/time_planks",
            "twilightforest:block/transformation_planks",
            "twilightforest:block/mining_planks",
            "twilightforest:block/sorting_planks"
    );

    private CompatTestIds() {
    }
}
