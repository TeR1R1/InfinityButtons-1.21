package net.larsmans.infinitybuttons.compat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.jade.JadeDisguiseHelper;
import net.larsmans.infinitybuttons.compat.top.TopCompat;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ReiWthitTopCompatTest {

    private static final List<String> OPTIONAL_MOD_PACKAGE_PREFIXES = List.of(
            "me.shedaniel.rei.",
            "mcp.mobius.waila.",
            "mcjty.theoneprobe.",
            "snownee.jade."
    );

    private static final List<String> WTHIT_CONFIG_LANG_KEYS = List.of(
            "config.waila.plugin_infinitybuttons.hide_secret_buttons",
            "config.waila.plugin_infinitybuttons.hide_torch_buttons",
            "config.waila.plugin_infinitybuttons.hide_lantern_buttons"
    );

    @Test
    void testSharedDisguiseHelperMatchesJadeDisguiseHelper() {
        List<BlockState> states = List.of(
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()
                        .setValue(AbstractSecretButton.PRESSED, true),
                InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON.get().defaultBlockState(),
                InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState()
                        .setValue(TorchButton.PRESSED, true),
                InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState()
                        .setValue(TorchButton.PRESSED, true),
                InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState()
                        .setValue(RedstoneTorchButton.LIT, false),
                InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState()
                        .setValue(LanternBlock.WATERLOGGED, true)
                        .setValue(LanternButton.PRESSED, true),
                InfinityButtonsBlocks.SOUL_LANTERN_LEVER.get().defaultBlockState()
                        .setValue(LanternBlock.WATERLOGGED, false)
                        .setValue(LanternButton.PRESSED, true),
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().defaultBlockState(),
                Blocks.STONE.defaultBlockState()
        );

        for (BlockState state : states) {
            assertEquals(
                    JadeDisguiseHelper.resolveDisguiseState(state),
                    DisguiseHelper.resolveDisguiseState(state),
                    "DisguiseHelper and JadeDisguiseHelper must resolve identical state for " + state
            );
            for (boolean serverForceHide : new boolean[]{false, true}) {
                for (boolean clientOption : new boolean[]{false, true}) {
                    assertEquals(
                            JadeDisguiseHelper.getDisguisedState(state, serverForceHide, clientOption),
                            DisguiseHelper.getDisguisedState(state, serverForceHide, clientOption),
                            "DisguiseHelper and JadeDisguiseHelper must agree for " + state
                    );
                }
            }
        }
    }

    @Test
    void testDisguiseHelperRespectsSyncedServerForceHide() {
        InfinityButtonsConfig.resetDefaults();
        try {
            assertFalse(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.SECRET_BUTTON));
            assertFalse(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.TORCH_BUTTON));
            assertFalse(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.LANTERN_BUTTON));

            InfinityButtonsConfig.applySyncedServerConfig(new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.RANGE, 12, true, true, true, false
            ));

            assertTrue(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.SECRET_BUTTON));
            assertTrue(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.TORCH_BUTTON));
            assertFalse(DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.LANTERN_BUTTON));

            BlockState pressedBookshelf = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()
                    .defaultBlockState()
                    .setValue(AbstractSecretButton.PRESSED, true);
            assertEquals(
                    Blocks.BOOKSHELF.defaultBlockState(),
                    DisguiseHelper.getDisguisedState(
                            pressedBookshelf,
                            DisguiseHelper.isServerForceHidden(DisguiseHelper.Category.SECRET_BUTTON),
                            false
                    )
            );
            assertNull(DisguiseHelper.getDisguisedState(pressedBookshelf, false, false));
        } finally {
            InfinityButtonsConfig.resetDefaults();
        }
    }

    @Test
    void testSharedRecipeViewerInfoEntriesArePopulatedForRei() {
        assertEquals("roughlyenoughitems", RecipeViewerInfoHelper.REI_MOD_ID);
        assertEquals(8, RecipeViewerInfoHelper.getAllTranslationKeys().size(),
                "Expected 8 shared recipe viewer info translation keys");
        List<RecipeViewerInfoHelper.InfoEntry> entries = RecipeViewerInfoHelper.getInfoEntries();
        //? if neoforge {
        assertFalse(entries.isEmpty(), "Expected at least one populated InfoEntry");
        assertEquals(RecipeViewerInfoHelper.getAllTranslationKeys().size(), entries.size(),
                "Every info translation key should produce a populated InfoEntry");
        //?}
        for (RecipeViewerInfoHelper.InfoEntry entry : entries) {
            assertFalse(entry.id().isBlank(), "InfoEntry id must not be blank");
            assertFalse(entry.stacks().isEmpty(), "InfoEntry stacks must not be empty for " + entry.id());
            assertTrue(RecipeViewerInfoHelper.getAllTranslationKeys().contains(entry.translationKey()),
                    "InfoEntry translation key must be declared in RecipeViewerInfoHelper: " + entry.translationKey());
        }
        assertFalse(InfinityButtonsUtil.WAX_ON_BY_BLOCK.get().isEmpty(),
                "Copper button wax-on map must be populated for REI waxing displays");
        assertFalse(InfinityButtonsUtil.WAX_OFF_BY_BLOCK.get().isEmpty(),
                "Copper button wax-off map must be populated for REI wax-scraping displays");
        assertFalse(InfinityButtonsUtil.PREVIOUS_BY_BLOCK.get().isEmpty(),
                "Copper button scrape map must be populated for REI oxidation-scraping displays");
        assertFalse(InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get().isEmpty(),
                "Copper button sticky-on map must be populated for REI sticky copper displays");
        assertFalse(InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get().isEmpty(),
                "Copper button sticky-off map must be populated for REI sticky copper scraping displays");
        assertEquals(
                InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get().size(),
                InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get().size(),
                "STICKY_ON_BY_BLOCK and STICKY_OFF_BY_BLOCK must have matching sizes"
        );
        assertEquals(
                InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get().inverse(),
                InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get(),
                "STICKY_OFF_BY_BLOCK must be the exact inverse of STICKY_ON_BY_BLOCK"
        );
    }

    @Test
    void testReiPluginRegistersStickyCopperInteractionsWithAccurateTools() throws IOException {
        Path reiPluginSource = resolveMainSourcesRoot()
                .resolve("net/larsmans/infinitybuttons/compat/rei/InfinityButtonsReiPlugin.java");
        String source = Files.readString(reiPluginSource, StandardCharsets.UTF_8);

        assertTrue(source.contains("InfinityButtonsUtil.STICKY_ON_BY_BLOCK"),
                "InfinityButtonsReiPlugin must register STICKY_ON_BY_BLOCK interactions");
        assertTrue(source.contains("Items.HONEY_BOTTLE"),
                "InfinityButtonsReiPlugin must use Items.HONEY_BOTTLE for STICKY_ON_BY_BLOCK");
        assertTrue(source.contains("DefaultCustomShapelessDisplay"),
                "InfinityButtonsReiPlugin must use DefaultCustomShapelessDisplay for STICKY_ON_BY_BLOCK instead of honeycomb DefaultWaxingDisplay");
        assertTrue(source.contains("InfinityButtonsUtil.STICKY_OFF_BY_BLOCK"),
                "InfinityButtonsReiPlugin must register STICKY_OFF_BY_BLOCK interactions");
        assertTrue(source.contains("DefaultWaxScrapingDisplay"),
                "InfinityButtonsReiPlugin must use DefaultWaxScrapingDisplay for axe scraping");

        int stickyOnIndex = source.indexOf("InfinityButtonsUtil.STICKY_ON_BY_BLOCK");
        int stickyOffIndex = source.indexOf("InfinityButtonsUtil.STICKY_OFF_BY_BLOCK");
        assertTrue(stickyOnIndex >= 0 && stickyOffIndex > stickyOnIndex);
        String stickyOnBlock = source.substring(stickyOnIndex, stickyOffIndex);
        assertFalse(stickyOnBlock.contains("DefaultWaxingDisplay"),
                "STICKY_ON_BY_BLOCK must not reuse DefaultWaxingDisplay (honeycomb icon)");
    }

    private static Path resolveMainSourcesRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/java");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/java from " + Path.of("").toAbsolutePath());
    }

    @Test
    void testWthitPluginManifestAndTranslationsExist() throws IOException {
        Path resourcesRoot = resolveResourcesRoot();
        JsonObject manifest = readJsonObject(resourcesRoot.resolve("waila_plugins.json"));
        assertTrue(manifest.has("infinitybuttons:plugin"), "waila_plugins.json must declare infinitybuttons:plugin");
        JsonObject plugin = manifest.getAsJsonObject("infinitybuttons:plugin");
        JsonObject entrypoints = plugin.getAsJsonObject("entrypoints");
        assertNotNull(entrypoints, "waila_plugins.json must declare entrypoints");
        assertEquals(
                "net.larsmans.infinitybuttons.compat.wthit.InfinityButtonsWthitCommonPlugin",
                entrypoints.get("common").getAsString()
        );
        assertEquals(
                "net.larsmans.infinitybuttons.compat.wthit.InfinityButtonsWthitClientPlugin",
                entrypoints.get("client").getAsString()
        );

        JsonObject enUs = readJsonObject(resourcesRoot.resolve("assets/infinitybuttons/lang/en_us.json"));
        JsonObject zhCn = readJsonObject(resourcesRoot.resolve("assets/infinitybuttons/lang/zh_cn.json"));
        for (String key : WTHIT_CONFIG_LANG_KEYS) {
            assertTrue(enUs.has(key), "Missing WTHIT translation key in en_us.json: " + key);
            assertFalse(enUs.get(key).getAsString().isBlank(), "Blank WTHIT translation in en_us.json: " + key);
            assertTrue(zhCn.has(key), "Missing WTHIT translation key in zh_cn.json: " + key);
            assertFalse(zhCn.get(key).getAsString().isBlank(), "Blank WTHIT translation in zh_cn.json: " + key);
        }
    }

    @Test
    void testSoftDependencyClassloadingIsolationWithoutReiWthitOrTop() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("me.shedaniel.rei.api.client.plugins.REIClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcp.mobius.waila.api.IWailaClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcjty.theoneprobe.api.ITheOneProbe"));

        assertEquals("theoneprobe", TopCompat.TOP_MOD_ID);
        assertEquals("getTheOneProbe", TopCompat.GET_THE_ONE_PROBE_METHOD);

        List<Class<?>> commonClasses = List.of(
                InfinityButtons.class,
                InfinityButtonsUtil.class,
                DisguiseHelper.class,
                JadeDisguiseHelper.class,
                RecipeViewerInfoHelper.class,
                TopCompat.class
        );
        for (Class<?> clazz : commonClasses) {
            assertNoOptionalModOrClientReferences(clazz);
        }
    }

    private static void assertNoOptionalModOrClientReferences(Class<?> clazz) {
        for (Field field : clazz.getDeclaredFields()) {
            assertAllowedType(clazz, field.getName(), field.getType().getName());
        }
        for (Method method : clazz.getDeclaredMethods()) {
            assertAllowedType(clazz, method.getName(), method.getReturnType().getName());
            for (Class<?> paramType : method.getParameterTypes()) {
                assertAllowedType(clazz, method.getName(), paramType.getName());
            }
        }
    }

    private static void assertAllowedType(Class<?> owner, String member, String typeName) {
        assertFalse(typeName.startsWith("net.minecraft.client."),
                owner.getSimpleName() + "#" + member + " must not reference Minecraft client types: " + typeName);
        for (String prefix : OPTIONAL_MOD_PACKAGE_PREFIXES) {
            assertFalse(typeName.startsWith(prefix),
                    owner.getSimpleName() + "#" + member + " must not reference optional mod type: " + typeName);
        }
    }

    private static Path resolveResourcesRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources from " + Path.of("").toAbsolutePath());
    }

    private static JsonObject readJsonObject(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
