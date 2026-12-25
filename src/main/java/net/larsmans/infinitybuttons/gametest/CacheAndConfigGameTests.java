package net.larsmans.infinitybuttons.gametest;

import com.google.common.collect.BiMap;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.WeatheringButton;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
public class CacheAndConfigGameTests {

    @GameTest(template = "empty")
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
                helper.fail("Worker threads did not become ready in time");
                return;
            }
            start.countDown();

            for (Future<?> future : futures) {
                future.get(15, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            helper.fail("Concurrent cache access failed: " + e.getMessage());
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
            helper.fail("Expected SAFETY_BUTTONS to be immutable");
            return;
        }

        boolean immutableMap = false;
        try {
            InfinityButtonsUtil.NEXT_BY_BLOCK.get().put(copper, exposed);
        } catch (UnsupportedOperationException expected) {
            immutableMap = true;
        }
        if (!immutableMap) {
            helper.fail("Expected NEXT_BY_BLOCK to be immutable");
            return;
        }

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void configSpecsAreSplitIntoClientAndServer(GameTestHelper helper) {
        if (!InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("muteAlarmSound")
                || !InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("tooltips")
                || !InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("diamondParticles")) {
            helper.fail("CLIENT_SPEC is missing expected client keys");
            return;
        }
        if (InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmSoundType")
                || InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmSoundRange")
                || InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmVillagerPanic")) {
            helper.fail("CLIENT_SPEC should not contain server keys");
            return;
        }

        if (!InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmSoundType")
                || !InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmSoundRange")
                || !InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmVillagerPanic")) {
            helper.fail("SERVER_SPEC is missing expected server keys");
            return;
        }
        if (InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("muteAlarmSound")
                || InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("tooltips")
                || InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("diamondParticles")) {
            helper.fail("SERVER_SPEC should not contain client keys");
            return;
        }

        if (!InfinityButtonsConfig.SERVER_SPEC.isLoaded()) {
            helper.fail("Expected SERVER_SPEC to be loaded on server");
            return;
        }
        if (InfinityButtonsConfig.SERVER.alarmSoundType.get() != AlarmEnum.RANGE
                || InfinityButtonsConfig.SERVER.alarmSoundRange.get() != 6
                || !InfinityButtonsConfig.SERVER.alarmVillagerPanic.get()) {
            helper.fail("Unexpected default SERVER config values");
            return;
        }

        helper.succeed();
    }
}
