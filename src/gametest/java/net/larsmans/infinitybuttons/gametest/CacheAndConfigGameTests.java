package net.larsmans.infinitybuttons.gametest;

import com.google.common.collect.BiMap;
//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.WeatheringButton;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class CacheAndConfigGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void concurrentCacheLookupsAreThreadSafeAndImmutable(GameTestHelper helper) {
        int threadCount = 8;
        int iterations = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        Block copper = InfinityButtonsBlocks.COPPER_BUTTON.get();
        Block exposed = InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get();
        Block waxed = InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get();
        Block sticky = InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get();

        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    for (int i = 0; i < iterations; i++) {
                        List<SafeEmergencyButtonItem> safetyButtons = InfinityButtonsUtil.SAFETY_BUTTONS.get();
                        if (safetyButtons.isEmpty()) {
                            throw new IllegalStateException("SAFETY_BUTTONS was empty");
                        }

                        BiMap<Block, Block> next = InfinityButtonsUtil.NEXT_BY_BLOCK.get();
                        BiMap<Block, Block> prev = InfinityButtonsUtil.PREVIOUS_BY_BLOCK.get();
                        BiMap<Block, Block> waxOn = InfinityButtonsUtil.WAX_ON_BY_BLOCK.get();
                        BiMap<Block, Block> waxOff = InfinityButtonsUtil.WAX_OFF_BY_BLOCK.get();
                        BiMap<Block, Block> stickyOn = InfinityButtonsUtil.STICKY_ON_BY_BLOCK.get();
                        BiMap<Block, Block> stickyOff = InfinityButtonsUtil.STICKY_OFF_BY_BLOCK.get();

                        if (next.get(copper) != exposed || prev.get(exposed) != copper) {
                            throw new IllegalStateException("Unexpected oxidation mapping");
                        }
                        if (waxOn.get(copper) != waxed || waxOff.get(waxed) != copper) {
                            throw new IllegalStateException("Unexpected wax mapping");
                        }
                        if (stickyOn.get(waxed) != sticky || stickyOff.get(sticky) != waxed) {
                            throw new IllegalStateException("Unexpected sticky mapping");
                        }

                        BlockState copperState = copper.defaultBlockState();
                        BlockState waxedState = WeatheringButton.getWaxed(copperState).orElseThrow();
                        BlockState unwaxedState = WeatheringButton.getUnwaxed(waxedState).orElseThrow();
                        BlockState stickyState = WeatheringButton.getSticky(waxedState).orElseThrow();
                        BlockState unstickyState = WeatheringButton.getUnsticky(stickyState).orElseThrow();
                        if (!unwaxedState.is(copper) || !unstickyState.is(waxed)) {
                            throw new IllegalStateException("Unexpected WeatheringButton transition");
                        }
                        if (WeatheringButton.getNext(copper).orElse(null) != exposed
                                || WeatheringButton.getPrevious(exposed).orElse(null) != copper) {
                            throw new IllegalStateException("Unexpected WeatheringButton oxidation transition");
                        }
                    }
                    return null;
                }));
            }

            if (!ready.await(10, TimeUnit.SECONDS)) {
                fail(helper, "Worker threads did not become ready in time");
                return;
            }
            start.countDown();

            for (Future<?> future : futures) {
                future.get(15, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            fail(helper, "Concurrent cache access failed: " + e.getMessage());
            return;
        } finally {
            executor.shutdownNow();
        }

        List<SafeEmergencyButtonItem> safetyButtons = InfinityButtonsUtil.SAFETY_BUTTONS.get();
        boolean immutableList = false;
        try {
            safetyButtons.add(safetyButtons.getFirst());
        } catch (UnsupportedOperationException expected) {
            immutableList = true;
        }
        if (!immutableList) {
            fail(helper, "Expected SAFETY_BUTTONS to be immutable");
            return;
        }

        boolean immutableMap = false;
        try {
            InfinityButtonsUtil.NEXT_BY_BLOCK.get().put(copper, exposed);
        } catch (UnsupportedOperationException expected) {
            immutableMap = true;
        }
        if (!immutableMap) {
            fail(helper, "Expected NEXT_BY_BLOCK to be immutable");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void configSpecsAreSplitIntoClientAndServer(GameTestHelper helper) {
        if (!InfinityButtonsConfig.CLIENT_KEYS.contains("muteAlarmSound")
                || !InfinityButtonsConfig.CLIENT_KEYS.contains("tooltips")
                || !InfinityButtonsConfig.CLIENT_KEYS.contains("diamondParticles")) {
            fail(helper, "CLIENT_KEYS is missing expected client keys");
            return;
        }
        if (InfinityButtonsConfig.CLIENT_KEYS.contains("alarmSoundType")
                || InfinityButtonsConfig.CLIENT_KEYS.contains("alarmSoundRange")
                || InfinityButtonsConfig.CLIENT_KEYS.contains("alarmVillagerPanic")) {
            fail(helper, "CLIENT_KEYS should not contain server keys");
            return;
        }

        if (!InfinityButtonsConfig.SERVER_KEYS.contains("alarmSoundType")
                || !InfinityButtonsConfig.SERVER_KEYS.contains("alarmSoundRange")
                || !InfinityButtonsConfig.SERVER_KEYS.contains("alarmVillagerPanic")
                || !InfinityButtonsConfig.SERVER_KEYS.contains("forceHideSecretButtons")
                || !InfinityButtonsConfig.SERVER_KEYS.contains("forceHideTorchButtons")
                || !InfinityButtonsConfig.SERVER_KEYS.contains("forceHideLanternButtons")) {
            fail(helper, "SERVER_KEYS is missing expected server keys");
            return;
        }
        if (InfinityButtonsConfig.SERVER_KEYS.contains("muteAlarmSound")
                || InfinityButtonsConfig.SERVER_KEYS.contains("tooltips")
                || InfinityButtonsConfig.SERVER_KEYS.contains("diamondParticles")) {
            fail(helper, "SERVER_KEYS should not contain client keys");
            return;
        }

        if (!InfinityButtonsConfig.isServerLoaded()) {
            fail(helper, "Expected JSON server config to be loaded on server");
            return;
        }
        InfinityButtonsConfig.ServerConfig serverConfig = InfinityButtonsConfig.server();
        if (serverConfig.alarmSoundType() != AlarmEnum.RANGE
                || serverConfig.alarmSoundRange() != 6
                || !serverConfig.alarmVillagerPanic()) {
            fail(helper, "Unexpected default SERVER config values");
            return;
        }

        helper.succeed();
    }

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
