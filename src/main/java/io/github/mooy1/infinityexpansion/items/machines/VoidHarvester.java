package io.github.mooy1.infinityexpansion.items.machines;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import com.xzavier0722.mc.plugin.slimefun4.storage.util.StorageCacheUtils;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinityexpansion.items.materials.Materials;
import io.github.mooy1.infinityexpansion.tiangong.CatchUpMachineBlock;
import io.github.mooy1.infinityexpansion.tiangong.TickClock;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;

/**
 * harvests void bits from... the void
 *
 * @author Mooy1
 */
public final class VoidHarvester extends CatchUpMachineBlock implements RecipeDisplayItem {

    public static final RecipeType TYPE = new RecipeType(InfinityExpansion.createKey("void_harvester"), Machines.VOID_HARVESTER);

    private static final int[] OUTPUT_SLOTS = { 13 };
    private static final int TIME = 1024;

    private final int speed;
    private final int time;

    public VoidHarvester(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe, int speed) {
        this(category, item, type, recipe, speed, TIME);
    }

    public VoidHarvester(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe, int speed, int time) {
        super(category, item, type, recipe);
        this.speed = speed;
        this.time = time;
    }

    @Override
    protected int process(@Nonnull Block b, @Nonnull BlockMenu inv, int ticks) {
        // 天工：按经过的刻数累计进度（键缺失或损坏时从 0 开始，原来会抛异常）；满一次出一个，余数保留
        int progress = TickClock.getInt(b.getLocation(), "progress", 0);
        ItemStack output = Materials.VOID_BIT;

        if (progress >= this.time && !inv.fits(output, OUTPUT_SLOTS)) {
            if (inv.hasViewer()) {
                inv.replaceExistingItem(getStatusSlot(), NO_ROOM_ITEM);
            }
            return 0;
        }

        progress += this.speed * ticks;
        while (progress >= this.time) {
            if (!inv.fits(output, OUTPUT_SLOTS)) {
                progress = this.time;
                break;
            }
            inv.pushItem(output.clone(), OUTPUT_SLOTS);
            progress -= this.time;
        }

        setProgress(b, progress);
        if (inv.hasViewer()) { //update status
            inv.replaceExistingItem(getStatusSlot(), new CustomItemStack(Material.LIME_STAINED_GLASS_PANE,
                    "&a收集中 - " + progress * 100 / this.time + "%",
                    "&7(" + progress + "/" + this.time + ")"
            ));
        }
        return ticks;
    }

    @Override
    protected int getStatusSlot() {
        return 4;
    }

    @Override
    protected void setup(BlockMenuPreset blockMenuPreset) {
        blockMenuPreset.drawBackground(new int[] {
                0, 1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 14, 15, 16, 17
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
        if (getProgress(b) == null) {
            setProgress(b, 0);
        }
    }

    private static void setProgress(Block b, int progress) {
        StorageCacheUtils.setData(b.getLocation(), "progress", String.valueOf(progress));
    }

    private static String getProgress(Block b) {
        return StorageCacheUtils.getData(b.getLocation(), "progress");
    }

    @Nonnull
    @Override
    public List<ItemStack> getDisplayRecipes() {
        final List<ItemStack> items = new ArrayList<>();

        items.add(null);
        items.add(Materials.VOID_BIT);

        return items;
    }

    @Nonnull
    @Override
    public String getRecipeSectionLabel(@Nonnull Player p) {
        return "&7收集:";
    }

}

