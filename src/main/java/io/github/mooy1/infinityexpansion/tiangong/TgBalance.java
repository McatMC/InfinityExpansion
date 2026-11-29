package io.github.mooy1.infinityexpansion.tiangong;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinitylib.core.AddonConfig;

/**
 * 天工开物修改版的数值，全部来自 {@code config.yml} 的 {@code tiangong} 一节（缺省值即天工定稿值）。
 * 每一项的原值、新值与理由见 {@code docs/balance-tiangong.md}。
 */
public final class TgBalance {

    private TgBalance() {}

    private static AddonConfig c() {
        return InfinityExpansion.config();
    }

    /* 按方块补 tick */
    public static final int CATCH_UP_MAX_TICKS = c().getInt("tiangong.catch-up.max-ticks", 1, 72000);
    public static final int CATCH_UP_BUFFER_TICKS = c().getInt("tiangong.catch-up.energy-buffer-ticks", 2, 1200);

}
