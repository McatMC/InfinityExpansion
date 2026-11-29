package io.github.mooy1.infinityexpansion.items.machines;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import lombok.Setter;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinityexpansion.items.quarries.Quarry;
import io.github.mooy1.infinityexpansion.tiangong.CatchUpMachineBlock;
import io.github.mooy1.infinityexpansion.tiangong.TgBalance;
import io.github.mooy1.infinityexpansion.tiangong.TickClock;
import io.github.thebusybiscuit.slimefun4.api.geo.GEOResource;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.collections.Pair;
import io.github.thebusybiscuit.slimefun4.libraries.dough.collections.RandomizedSet;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;

@ParametersAreNonnullByDefault
public final class GeoQuarry extends CatchUpMachineBlock implements RecipeDisplayItem {

    private static final int STATUS = 4;
    /** 天工：进度刻数存在方块数据里（按方块累计） */
    private static final String PROGRESS_KEY = "tg_progress";
    private static final int[] OUTPUT_SLOTS = { 29, 30, 31, 32, 33, 38, 39, 40, 41, 42 };

    private final Map<Pair<Biome, World.Environment>, RandomizedSet<ItemStack>> recipes = new HashMap<>();
    @Setter
    private int ticksPerOutput;

    public GeoQuarry(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe) {
        super(category, item, type, recipe);
    }

    @Override
    protected void setup(@Nonnull BlockMenuPreset blockMenuPreset) {
        blockMenuPreset.drawBackground(new int[] {
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 26, 27, 35, 36, 44, 45, 53
        });
        blockMenuPreset.drawBackground(OUTPUT_BORDER, new int[] {
                19, 20, 21, 22, 23, 24, 25, 28, 34, 37, 43, 46, 47, 48, 49, 50, 51, 52
        });
    }

    @Override
    protected int[] getInputSlots() {
        return new int[0];
    }

    @Override
    protected int[] getOutputSlots() {
        return OUTPUT_SLOTS;
    }

    @Override
    public void onNewInstance(@Nonnull BlockMenu menu, @Nonnull Block b) {

    }

    @Override
    protected void onPlace(@Nonnull org.bukkit.event.block.BlockPlaceEvent e, @Nonnull Block b) {
        super.onPlace(e, b);
        if (TgBalance.GEO_QUARRY_WORLD_RESTRICTED && !TgBalance.isQuarryWorld(b.getWorld())) {
            e.getPlayer().sendMessage(io.github.thebusybiscuit.slimefun4.libraries.dough.common.ChatColors.color(TgBalance.QUARRY_WRONG_WORLD));
        }
    }

    @Override
    protected boolean canWork(Block b, BlockMenu inv) {
        if (TgBalance.GEO_QUARRY_WORLD_RESTRICTED && !TgBalance.isQuarryWorld(b.getWorld())) {
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS, Quarry.WRONG_WORLD);
            }
            return false;
        }
        return true;
    }

    @Override
    protected int process(Block b, BlockMenu inv, int ticks) {
        int progress = TickClock.getInt(b.getLocation(), PROGRESS_KEY, 0) + ticks;
        int count = progress / this.ticksPerOutput;
        if (count == 0) {
            TickClock.setInt(b.getLocation(), PROGRESS_KEY, progress);
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS, new CustomItemStack(Material.LIME_STAINED_GLASS_PANE, "&a正在钻探..."));
            }
            return ticks;
        }

        RandomizedSet<ItemStack> set = this.recipes.computeIfAbsent(new Pair<>(b.getBiome(), b.getWorld().getEnvironment()), k -> {
            RandomizedSet<ItemStack> s = new RandomizedSet<>();
            for (GEOResource resource : Slimefun.getRegistry().getGEOResources().values()) {
                if (resource.isObtainableFromGEOMiner()) {
                    int supply = resource.getDefaultSupply(b.getWorld().getEnvironment(), b.getBiome());
                    if (supply > 0) {
                        s.add(resource.getItem(), supply);
                    }
                }
            }
            return s;
        });

        int produced = 0;
        while (produced < count) {
            ItemStack output = set.getRandom();
            if (!inv.fits(output, OUTPUT_SLOTS)) {
                break;
            }
            inv.pushItem(output.clone(), OUTPUT_SLOTS);
            produced++;
        }

        if (produced < count) {
            // 输出满了：最多保留一次待出的进度，之后停机不扣电
            TickClock.setInt(b.getLocation(), PROGRESS_KEY, this.ticksPerOutput);
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS, NO_ROOM_ITEM);
            }
            return produced == 0 ? 0 : ticks;
        }

        TickClock.setInt(b.getLocation(), PROGRESS_KEY, progress % this.ticksPerOutput);
        if (inv.hasViewer()) {
            inv.replaceExistingItem(STATUS, new CustomItemStack(Material.LIME_STAINED_GLASS_PANE, "&a已获取!"));
        }
        return ticks;
    }

    @Override
    protected int getStatusSlot() {
        return STATUS;
    }

    @Nonnull
    @Override
    public List<ItemStack> getDisplayRecipes() {
        List<ItemStack> displayRecipes = new LinkedList<>();

        for (GEOResource resource : Slimefun.getRegistry().getGEOResources().values()) {
            if (resource.isObtainableFromGEOMiner()) {
                displayRecipes.add(resource.getItem());
            }
        }

        return displayRecipes;
    }

}
