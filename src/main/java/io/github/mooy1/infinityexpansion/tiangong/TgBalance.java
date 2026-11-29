package io.github.mooy1.infinityexpansion.tiangong;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import javax.annotation.Nonnull;

import org.bukkit.World;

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

    /* 采石场（Quarry）：只能在矿权地块世界运转 */
    private static final Set<String> QUARRY_WORLDS = Collections.unmodifiableSet(new HashSet<>(c().getStringList("tiangong.quarry.allowed-worlds")));
    public static final String QUARRY_WRONG_WORLD = c().getString("tiangong.messages.quarry-wrong-world", "&c只能在矿权地块中运转");
    public static final String QUARRY_WRONG_WORLD_HINT = c().getString("tiangong.messages.quarry-wrong-world-hint", "&7请将它放置在矿权地块内");

    public static int quarryAmount(String tier) {
        return c().getInt("tiangong.quarry." + tier + ".amount", 1, 1000);
    }

    public static int quarryEnergy(String tier) {
        return c().getInt("tiangong.quarry." + tier + ".energy");
    }

    public static int quarryIntervalMultiplier(String tier) {
        return c().getInt("tiangong.quarry." + tier + ".interval-multiplier", 1, 1000);
    }

    public static final boolean GEO_QUARRY_WORLD_RESTRICTED = c().getBoolean("tiangong.geo-quarry.world-restricted");

    /** 世界白名单为空表示不限制（关闭这条改动）。 */
    public static boolean isQuarryWorld(@Nonnull World world) {
        return QUARRY_WORLDS.isEmpty() || QUARRY_WORLDS.contains(world.getName());
    }

    public static List<String> quarryWorlds() {
        return new ArrayList<>(QUARRY_WORLDS);
    }

    /* 虚拟农场（自动农场）周期倍率 */
    public static final int VIRTUAL_FARM_INTERVAL_MULTIPLIER = c().getInt("tiangong.virtual-farm.interval-multiplier", 1, 100);

    /* 虚空收割机：每个虚空碎片所需进度 */
    public static final int VOID_HARVESTER_TIME = c().getInt("tiangong.void-harvester.basic-time");
    public static final int INFINITE_VOID_HARVESTER_TIME = c().getInt("tiangong.void-harvester.infinite-time", 1, 1_000_000);

    /* 生物模拟室：BOSS 卡（凋灵 MINI_BOSS、末影龙 BOSS） */
    public static final int MINI_BOSS_XP = c().getInt("tiangong.mob-simulation.mini-boss.xp");
    public static final int MINI_BOSS_DROP_EVERY = c().getInt("tiangong.mob-simulation.mini-boss.drop-every", 1, 1000);
    public static final int BOSS_XP = c().getInt("tiangong.mob-simulation.boss.xp");
    public static final int BOSS_DROP_EVERY = c().getInt("tiangong.mob-simulation.boss.drop-every", 1, 1000);

    /* 发电机（J / 粘液刻） */
    public static final int VOID_PANEL_ENERGY = c().getInt("tiangong.generators.void-panel");
    public static final int INFINITE_PANEL_ENERGY = c().getInt("tiangong.generators.infinite-panel", 0, 100_000_000);
    public static final int INFINITY_REACTOR_ENERGY = c().getInt("tiangong.generators.infinity-reactor");

    /* 无尽锭配方：每种材料的数量 */
    public static final int INFINITY_INGOT_RECIPE_AMOUNT = c().getInt("tiangong.infinity-ingot.recipe-amount", 1, 64);

    /* 自有合成机是否遵守 MiaoSkyCore 的科技层锁定 */
    public static final boolean RESPECT_LOCKS = c().getBoolean("tiangong.locks.respect-miaoskycore");
    public static final String LOCKED_MESSAGE = c().getString("tiangong.messages.locked", "该物品所属的科技层尚未开放");

}
