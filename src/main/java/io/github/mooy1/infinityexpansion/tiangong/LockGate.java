package io.github.mooy1.infinityexpansion.tiangong;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Level;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinitylib.machines.CraftingBlockRecipe;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;

/**
 * 天工开物：让本附属自己的合成机（无尽工作台、存储锻造台、生物芯片注入器）遵守 MiaoSkyCore 的科技层锁定。
 *
 * <p>MiaoSkyCore 的 locks 模块拦的是多方块合成、原版合成和 {@code AContainer} 配方表；InfinityLib 的
 * {@code CraftingBlock} 自己匹配配方、没有事件，拦不到。这里在合成前查一次 {@code MscApi.locks()}：
 * 产物所属的科技层未开放（且玩家没有绕过权限）就拒绝。MiaoSkyCore 是软依赖，用反射调用；不存在或
 * locks 模块未启用时一律放行。</p>
 */
public final class LockGate {

    private static boolean resolved;
    private static Method locksMethod;
    private static Method isLockedFor;
    private static Field recipeOutput;

    private LockGate() {}

    private static synchronized void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            recipeOutput = CraftingBlockRecipe.class.getDeclaredField("output");
            recipeOutput.setAccessible(true);
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            InfinityExpansion.log(Level.WARNING, "LockGate: cannot read crafting recipe output: " + e);
        }
        if (Bukkit.getPluginManager().getPlugin("MiaoSkyCore") == null) {
            return;
        }
        try {
            ClassLoader cl = Bukkit.getPluginManager().getPlugin("MiaoSkyCore").getClass().getClassLoader();
            Class<?> api = Class.forName("top.miaomc.skycore.api.MscApi", true, cl);
            locksMethod = api.getMethod("locks");
            Class<?> svc = Class.forName("top.miaomc.skycore.locks.LocksService", true, cl);
            isLockedFor = svc.getMethod("isLockedFor", Player.class, String.class);
        }
        catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            InfinityExpansion.log(Level.WARNING, "LockGate: MiaoSkyCore found but LocksService is not available: " + e);
            locksMethod = null;
            isLockedFor = null;
        }
    }

    /** 物品对这名玩家是否处于未开放的科技层。 */
    public static boolean isLockedFor(Player p, @Nullable String slimefunId) {
        if (!TgBalance.RESPECT_LOCKS || slimefunId == null) {
            return false;
        }
        resolve();
        if (locksMethod == null) {
            return false;
        }
        try {
            Object svc = locksMethod.invoke(null);
            return svc != null && (Boolean) isLockedFor.invoke(svc, p, slimefunId);
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /**
     * 合成前检查：产物或任何一件粘液原料未开放时提示玩家并返回 true（调用方随即放弃合成）。
     */
    public static boolean denyCraft(Player p, @Nullable CraftingBlockRecipe recipe, ItemStack[] input) {
        if (!TgBalance.RESPECT_LOCKS || recipe == null) {
            return false;
        }
        resolve();
        if (locksMethod == null) {
            return false;
        }
        ItemStack output = null;
        try {
            output = recipeOutput == null ? null : (ItemStack) recipeOutput.get(recipe);
        }
        catch (ReflectiveOperationException e) {
            // ignore
        }
        SlimefunItem out = output == null ? null : SlimefunItem.getByItem(output);
        if (out != null && isLockedFor(p, out.getId())) {
            p.sendMessage(ChatColor.RED + TgBalance.LOCKED_MESSAGE);
            return true;
        }
        for (ItemStack in : input) {
            SlimefunItem sf = in == null ? null : SlimefunItem.getByItem(in);
            if (sf != null && isLockedFor(p, sf.getId())) {
                p.sendMessage(ChatColor.RED + TgBalance.LOCKED_MESSAGE);
                return true;
            }
        }
        return false;
    }

}
