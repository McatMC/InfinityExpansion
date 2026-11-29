package io.github.mooy1.infinityexpansion.tiangong;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nonnull;

import com.xzavier0722.mc.plugin.slimefun4.storage.util.StorageCacheUtils;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldUnloadEvent;

import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;

/**
 * 天工开物：按方块累计经过的粘液刻（Slimefun tick）。
 *
 * <p>原版用全服共享的 {@code slimefunTickCount() % N} 决定哪一刻出货：方块被弹性降频跳过时，
 * 若总是错过那一刻就永远不出货，或者反过来只付一部分电。这里改为每个方块自己记「上次被 tick
 * 时的游戏刻」，下次被 tick 时按实际经过的游戏刻折算成粘液刻数返回，调用方据此补上被跳过的进度。</p>
 *
 * <ul>
 *     <li>时钟是本插件每游戏刻加一的计数（等同服务器游戏刻，随服务器一起变慢，卡服不会白送产出），
 *     按 {@code TickerTask} 的周期折算，余数累计到下一次，长期不漂移。</li>
 *     <li>「上次被 tick 的刻」只放内存：重启后从头计（停服期间不补）；区块卸载、方块重新放置时清掉
 *     （未加载的区块不该有产出）。机器自己的进度刻数存在方块数据里，由调用方读写。</li>
 *     <li>单次最多补 {@link #maxCatchUp()} 个粘液刻（默认 1200 = 10 分钟）。</li>
 * </ul>
 */
public final class TickClock implements Listener {

    private static final Map<String, Map<Long, long[]>> LAST = new ConcurrentHashMap<>();

    private TickClock() {}

    /** 服务器游戏刻（spigot-api 没有 getCurrentTick，自己每游戏刻加一） */
    private static volatile long gameTick;

    public static void setup(@Nonnull org.bukkit.plugin.Plugin plugin) {
        Bukkit.getPluginManager().registerEvents(new TickClock(), plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, () -> gameTick++, 1L, 1L);
    }

    public static long gameTick() {
        return gameTick;
    }

    public static int maxCatchUp() {
        return TgBalance.CATCH_UP_MAX_TICKS;
    }

    private static int tickRate() {
        try {
            return Math.max(1, Slimefun.getTickerTask().getTickRate());
        }
        catch (RuntimeException | LinkageError e) {
            return 10;
        }
    }

    private static String chunkKey(String world, int cx, int cz) {
        return world + ';' + cx + ';' + cz;
    }

    private static long blockKey(Location l) {
        return ((long) (l.getBlockX() & 0x3FFFFFF) << 38) | ((long) (l.getBlockZ() & 0x3FFFFFF) << 12) | (l.getBlockY() & 0xFFF);
    }

    /**
     * 返回自上次调用以来经过的粘液刻数（0..maxCatchUp），并记下本次。第一次（新放置、区块刚加载、
     * 刚重启）返回 1。偶尔返回 0（两轮 tick 落在同一个周期内），下一次会多返回 1，长期总数准确。
     */
    public static int elapsed(@Nonnull Location l) {
        int rate = tickRate();
        long now = gameTick;
        Map<Long, long[]> chunk = LAST.computeIfAbsent(
                chunkKey(l.getWorld().getName(), l.getBlockX() >> 4, l.getBlockZ() >> 4), k -> new ConcurrentHashMap<>());
        long key = blockKey(l);
        long[] entry = chunk.get(key);
        if (entry == null) {
            // 半个周期的初始余量：异步 ticker 读到的游戏刻有 ±1 的抖动，避免整数除法频繁出现 0
            chunk.put(key, new long[] { now, rate / 2 });
            return 1;
        }
        return advance(entry, now, rate, maxCatchUp());
    }

    /**
     * 纯计算（单测用）：entry = {上次的游戏刻, 不足一个周期的余量}；返回本次应结算的粘液刻数并更新 entry。
     */
    static int advance(long[] entry, long now, int rate, int max) {
        long diff = now - entry[0];
        entry[0] = now;
        if (diff < 0) {
            diff = rate;
        }
        long credit = entry[1] + diff;
        long rounds = credit / rate;
        credit -= rounds * rate;
        if (rounds > max) {
            rounds = max;
            credit = rate / 2;
        }
        entry[1] = credit;
        return (int) rounds;
    }

    /** 方块被重新放置时调用：不让新机器继承旧机器的时钟。 */
    public static void forget(@Nonnull Location l) {
        Map<Long, long[]> chunk = LAST.get(chunkKey(l.getWorld().getName(), l.getBlockX() >> 4, l.getBlockZ() >> 4));
        if (chunk != null) {
            chunk.remove(blockKey(l));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent e) {
        Chunk c = e.getChunk();
        LAST.remove(chunkKey(c.getWorld().getName(), c.getX(), c.getZ()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldUnload(WorldUnloadEvent e) {
        String prefix = e.getWorld().getName() + ';';
        LAST.keySet().removeIf(k -> k.startsWith(prefix));
    }

    /* 方块数据里的整数（进度刻数等），缺失或损坏时返回 def */
    public static int getInt(@Nonnull Location l, @Nonnull String key, int def) {
        String s = StorageCacheUtils.getData(l, key);
        if (s == null) {
            return def;
        }
        try {
            return Integer.parseInt(s);
        }
        catch (NumberFormatException e) {
            return def;
        }
    }

    public static void setInt(@Nonnull Location l, @Nonnull String key, int value) {
        StorageCacheUtils.setData(l, key, String.valueOf(value));
    }

}
