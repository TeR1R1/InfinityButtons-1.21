package net.larsmans.infinitybuttons.compat.top;

//? if neoforge && <1.21.4 {
import mcjty.theoneprobe.api.IBlockDisplayOverride;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import mcjty.theoneprobe.apiimpl.ProbeHitData;
import mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoProvider;
import mcjty.theoneprobe.config.Config;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class InfinityButtonsTopPlugin implements Function<ITheOneProbe, Void> {

    @Override
    @Nullable
    public Void apply(ITheOneProbe probe) {
        probe.registerBlockDisplayOverride(new DisguiseBlockDisplayOverride());
        return null;
    }

    private static final class DisguiseBlockDisplayOverride implements IBlockDisplayOverride {
        @Override
        public boolean overrideStandardInfo(
                ProbeMode mode,
                IProbeInfo probeInfo,
                Player player,
                Level level,
                BlockState blockState,
                IProbeHitData data
        ) {
            DisguiseHelper.Category category = DisguiseHelper.getCategory(blockState.getBlock());
            if (category == null) {
                return false;
            }
            boolean serverForceHide = DisguiseHelper.isServerForceHidden(category);
            boolean defaultHide = mode != ProbeMode.DEBUG;
            BlockState disguisedState = DisguiseHelper.getDisguisedState(blockState, serverForceHide, defaultHide);
            if (disguisedState == null) {
                return false;
            }
            ItemStack disguisedPickBlock = new ItemStack(disguisedState.getBlock());
            IProbeHitData disguisedHitData = new ProbeHitData(
                    data.getPos(),
                    data.getHitVec(),
                    data.getSideHit(),
                    disguisedPickBlock
            );
            DefaultProbeInfoProvider.showStandardBlockInfo(
                    Config.getRealConfig(),
                    mode,
                    probeInfo,
                    disguisedState,
                    disguisedState.getBlock(),
                    level,
                    data.getPos(),
                    player,
                    disguisedHitData
            );
            return true;
        }
    }
}
//?} else {
/*public class InfinityButtonsTopPlugin {
}
*///?}
