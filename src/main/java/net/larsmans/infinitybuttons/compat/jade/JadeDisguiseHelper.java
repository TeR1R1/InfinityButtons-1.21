package net.larsmans.infinitybuttons.compat.jade;

import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class JadeDisguiseHelper {

    public enum Category {
        SECRET_BUTTON,
        TORCH_BUTTON,
        LANTERN_BUTTON;

        DisguiseHelper.Category toShared() {
            return switch (this) {
                case SECRET_BUTTON -> DisguiseHelper.Category.SECRET_BUTTON;
                case TORCH_BUTTON -> DisguiseHelper.Category.TORCH_BUTTON;
                case LANTERN_BUTTON -> DisguiseHelper.Category.LANTERN_BUTTON;
            };
        }

        @Nullable
        static Category fromShared(@Nullable DisguiseHelper.Category category) {
            if (category == null) {
                return null;
            }
            return switch (category) {
                case SECRET_BUTTON -> SECRET_BUTTON;
                case TORCH_BUTTON -> TORCH_BUTTON;
                case LANTERN_BUTTON -> LANTERN_BUTTON;
            };
        }
    }

    private JadeDisguiseHelper() {
    }

    public static boolean shouldHide(boolean serverForceHide, boolean clientJadeOption) {
        return DisguiseHelper.shouldHide(serverForceHide, clientJadeOption);
    }

    public static boolean isServerForceHidden(Category category) {
        return DisguiseHelper.isServerForceHidden(category.toShared());
    }

    @Nullable
    public static Category getCategory(@Nullable Block block) {
        return Category.fromShared(DisguiseHelper.getCategory(block));
    }

    @Nullable
    public static BlockState resolveDisguiseState(@Nullable BlockState originalState) {
        return DisguiseHelper.resolveDisguiseState(originalState);
    }

    @Nullable
    public static BlockState getDisguisedState(@Nullable BlockState originalState, boolean serverForceHide, boolean clientJadeOption) {
        return DisguiseHelper.getDisguisedState(originalState, serverForceHide, clientJadeOption);
    }
}
