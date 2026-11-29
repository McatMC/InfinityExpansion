package io.github.mooy1.infinityexpansion.items.quarries;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinityexpansion.tiangong.CatchUpMachineBlock;
import io.github.mooy1.infinityexpansion.tiangong.TgBalance;
import io.github.mooy1.infinityexpansion.tiangong.TickClock;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import io.github.thebusybiscuit.slimefun4.libraries.dough.common.ChatColors;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import me.mrCookieSlime.Slimefun.api.inventory.DirtyChestMenu;

/**
 * Mines stuff
 *
 * @author Mooy1
 */
@ParametersAreNonnullByDefault
public final class Quarry extends CatchUpMachineBlock implements RecipeDisplayItem {

    private static final boolean ALLOW_NETHER_IN_OVERWORLD =
            InfinityExpansion.config().getBoolean("quarry-options.output-nether-materials-in-overworld");
    private static final int INTERVAL =
            InfinityExpansion.config().getInt("quarry-options.ticks-per-output", 1, 100);
    private static final ItemStack MINING = new CustomItemStack(Material.LIME_STAINED_GLASS_PANE, "&a采矿中...");
    private static final ItemStack OSCILLATOR_INFO = new CustomItemStack(
            Material.CYAN_STAINED_GLASS_PANE,
            "&b生产加速器槽",
            "&7放置一个生产加速器",
            "&7提高某些材料的生产速率!"
    );
    private static final int[] OUTPUT_SLOTS = {
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };
    /** 天工：凭空产矿只允许在矿权地块世界（tiangong.quarry.allowed-worlds） */
    public static final ItemStack WRONG_WORLD = new CustomItemStack(Material.RED_STAINED_GLASS_PANE,
            TgBalance.QUARRY_WRONG_WORLD, TgBalance.QUARRY_WRONG_WORLD_HINT);
    private static final int OSCILLATOR_SLOT = 49;
    private static final int STATUS_SLOT = 4;

    /** 天工：进度刻数存在方块数据里（按方块累计，不再看全服计数取模） */
    private static final String PROGRESS_KEY = "tg_progress";

    private final int speed;
    private final int chance;
    private final Material[] outputs;
    private final int interval;

    public Quarry(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe,
                  int speed, int chance, Material... outputs) {
        this(category, item, type, recipe, speed, chance, 1, outputs);
    }

    /**
     * @param intervalMultiplier 天工：本级采石场的产出周期 = quarry-options.ticks-per-output × 该倍率
     */
    public Quarry(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe,
                  int speed, int chance, int intervalMultiplier, Material... outputs) {
        super(category, item, type, recipe);

        this.speed = speed;
        this.chance = chance;
        this.outputs = outputs;
        this.interval = INTERVAL * Math.max(1, intervalMultiplier);
    }

    @Override
    protected void setup(@Nonnull BlockMenuPreset blockMenuPreset) {
        blockMenuPreset.drawBackground(new int[] {
                0, 1, 2, 3, 4, 5, 6, 7, 8, 45, 46, 47, 51, 52, 53
        });
        blockMenuPreset.addItem(48, OSCILLATOR_INFO, ChestMenuUtils.getEmptyClickHandler());
        blockMenuPreset.addItem(50, OSCILLATOR_INFO, ChestMenuUtils.getEmptyClickHandler());
    }

    @Override
    protected int[] getInputSlots(DirtyChestMenu menu, ItemStack item) {
        return new int[0];
    }

    @Override
    protected int[] getInputSlots() {
        return new int[] { OSCILLATOR_SLOT };
    }

    @Override
    protected int[] getOutputSlots() {
        return OUTPUT_SLOTS;
    }

    @Override
    public void onNewInstance(@Nonnull BlockMenu menu, @Nonnull Block b) {

    }

    @Override
    protected void onPlace(BlockPlaceEvent e, Block b) {
        super.onPlace(e, b);
        if (!TgBalance.isQuarryWorld(b.getWorld())) {
            e.getPlayer().sendMessage(ChatColors.color(TgBalance.QUARRY_WRONG_WORLD));
        }
    }

    @Override
    protected boolean canWork(Block b, BlockMenu inv) {
        if (!TgBalance.isQuarryWorld(b.getWorld())) {
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS_SLOT, WRONG_WORLD);
            }
            return false;
        }
        return true;
    }

    @Override
    protected int process(Block b, BlockMenu inv, int ticks) {
        if (inv.hasViewer()) {
            inv.replaceExistingItem(STATUS_SLOT, MINING);
        }

        int progress = TickClock.getInt(b.getLocation(), PROGRESS_KEY, 0) + ticks;
        int count = progress / this.interval;
        TickClock.setInt(b.getLocation(), PROGRESS_KEY, progress % this.interval);

        for (int i = 0 ; i < count ; i++) {
            inv.pushItem(nextOutput(b, inv), OUTPUT_SLOTS);
        }
        return ticks;
    }

    private ItemStack nextOutput(Block b, BlockMenu inv) {
        if (ThreadLocalRandom.current().nextInt(this.chance) == 0) {
            Oscillator oscillator = Oscillator.getOscillator(inv.getItemInSlot(OSCILLATOR_SLOT));
            if (oscillator == null || ThreadLocalRandom.current().nextDouble() >= oscillator.chance) {
                Material outputType = this.outputs[ThreadLocalRandom.current().nextInt(this.outputs.length)];
                if (!ALLOW_NETHER_IN_OVERWORLD && b.getWorld().getEnvironment() != World.Environment.NETHER &&
                        (outputType == Material.QUARTZ || outputType == Material.NETHERITE_INGOT || outputType == Material.NETHERRACK)
                ) {
                    return new ItemStack(Material.COBBLESTONE, this.speed);
                }
                return new ItemStack(outputType, this.speed);
            }
            return new ItemStack(oscillator.getItem().getType(), this.speed);
        }
        return new ItemStack(Material.COBBLESTONE, this.speed);
    }

    @Override
    protected int getStatusSlot() {
        return STATUS_SLOT;
    }

    @Nonnull
    @Override
    public List<ItemStack> getDisplayRecipes() {
        List<ItemStack> items = new ArrayList<>();

        items.add(new ItemStack(Material.COBBLESTONE, this.speed));
        for (Material mat : this.outputs) {
            items.add(new ItemStack(mat, this.speed));
        }

        return items;
    }

    @Nonnull
    @Override
    public String getRecipeSectionLabel(@Nonnull Player p) {
        return "&7产物:";
    }
}
