package io.github.mooy1.infinityexpansion.items.mobdata;

import javax.annotation.Nonnull;

import com.xzavier0722.mc.plugin.slimefun4.storage.controller.SlimefunBlockData;
import com.xzavier0722.mc.plugin.slimefun4.storage.util.StorageCacheUtils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.mooy1.infinityexpansion.tiangong.TgBalance;
import io.github.mooy1.infinityexpansion.tiangong.TickClock;
import io.github.mooy1.infinityexpansion.utils.Util;
import io.github.mooy1.infinitylib.common.StackUtils;
import io.github.mooy1.infinitylib.machines.AbstractMachineBlock;
import io.github.mooy1.infinitylib.machines.MachineLore;
import io.github.mooy1.infinitylib.machines.TickingMenuBlock;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.EnergyNetComponent;
import io.github.thebusybiscuit.slimefun4.core.networks.energy.EnergyNetComponentType;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import me.mrCookieSlime.Slimefun.api.inventory.DirtyChestMenu;

public final class MobSimulationChamber extends TickingMenuBlock implements EnergyNetComponent {

    static final double XP_MULTIPLIER = InfinityExpansion.config().getDouble("mob-simulation-options.xp-multiplier", 0, 1000);

    private static final ItemStack NO_CARD = new CustomItemStack(Material.BARRIER, "&c请放入生物芯片!");
    private static final int CARD_SLOT = 37;
    private static final int STATUS_SLOT = 10;
    private static final int[] OUTPUT_SLOTS = {
            13, 14, 15, 16,
            22, 23, 24, 25,
            31, 32, 33, 34,
            40, 41, 42, 43
    };
    private static final int XP_SLOT = 46;
    /** 天工：进度刻数与累计模拟次数存在方块数据里（按方块累计，不再看全服计数取模） */
    private static final String PROGRESS_KEY = "tg_progress";
    private static final String CYCLES_KEY = "tg_cycles";

    private final int energy;
    private final int interval;

    public MobSimulationChamber(ItemGroup category, SlimefunItemStack item, RecipeType type, ItemStack[] recipe, int energy, int interval) {
        super(category, item, type, recipe);
        this.energy = energy;
        this.interval = interval;
    }

    @Override
    protected void onBreak(@Nonnull BlockBreakEvent e, @Nonnull BlockMenu menu) {
        super.onBreak(e, menu);
        e.getPlayer().giveExp(Util.getIntData("xp", menu.getLocation()));
        StorageCacheUtils.setData(menu.getLocation(), "xp", "0");
    }

    @Nonnull
    @Override
    public EnergyNetComponentType getEnergyComponentType() {
        return EnergyNetComponentType.CONSUMER;
    }

    @Override
    public int getCapacity() {
        // 天工：放大到能存下 energy-buffer-ticks 刻的电，被降频跳过的几轮可以用存电补上
        return (this.energy + Math.max(MobDataTier.BOSS.energy, this.energy * 9)) * TgBalance.CATCH_UP_BUFFER_TICKS;
    }

    @Override
    protected void onPlace(@Nonnull BlockPlaceEvent e, @Nonnull Block b) {
        super.onPlace(e, b);
        TickClock.forget(b.getLocation());
    }

    @Override
    protected void setup(BlockMenuPreset blockMenuPreset) {
        blockMenuPreset.drawBackground(OUTPUT_BORDER, new int[] {
                3, 4, 5, 6, 7, 8,
                12, 17,
                21, 26,
                30, 35,
                39, 44,
                48, 49, 50, 51, 52, 53
        });
        blockMenuPreset.drawBackground(new int[] {
                0, 1, 2,
                9, 11,
                18, 19, 20,
                STATUS_SLOT, XP_SLOT
        });
        blockMenuPreset.drawBackground(INPUT_BORDER, new int[] {
                27, 28, 29,
                36, 38,
                45, 46, 47
        });
    }

    @Nonnull
    @Override
    protected int[] getInputSlots(@Nonnull DirtyChestMenu menu, @Nonnull ItemStack item) {
        return new int[0];
    }

    @Override
    protected int[] getInputSlots() {
        return new int[] { CARD_SLOT };
    }

    @Override
    protected int[] getOutputSlots() {
        return OUTPUT_SLOTS;
    }

    @Override
    public void onNewInstance(@Nonnull BlockMenu menu, @Nonnull Block b) {
        Location l = b.getLocation();
        SlimefunBlockData blockData = StorageCacheUtils.getBlock(l);
        if (blockData.getData("xp") == null) {
            blockData.setData("xp", "O");
        }
        menu.replaceExistingItem(XP_SLOT, makeXpItem(0));
        menu.addMenuClickHandler(XP_SLOT, (p, slot, item, action) -> {
            int xp = Util.getIntData("xp", l);
            if (xp > 0) {
                p.giveExp(xp);
                p.playSound(l, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
                blockData.setData("xp", "O");
                menu.replaceExistingItem(XP_SLOT, makeXpItem(0));
            }
            return false;
        });
    }

    private static ItemStack makeXpItem(int stored) {
        return new CustomItemStack(Material.LIME_STAINED_GLASS_PANE, "&a已储存经验值: " + stored, "", "&a> 点击领取");
    }

    @Override
    protected void tick(@Nonnull Block b, @Nonnull BlockMenu inv) {
        Location l = b.getLocation();
        int elapsed = TickClock.elapsed(l);
        if (elapsed <= 0) {
            return;
        }

        ItemStack input = inv.getItemInSlot(CARD_SLOT);

        if (input == null) {
            return;
        }

        MobDataCard card = MobDataCard.CARDS.get(StackUtils.getId(input));

        if (card == null) {
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS_SLOT, NO_CARD);
            }
            return;
        }

        int energy = card.tier.energy + this.energy;
        int ticks = Math.min(elapsed, getCharge(l) / energy);

        if (ticks <= 0) {
            if (inv.hasViewer()) {
                inv.replaceExistingItem(STATUS_SLOT, AbstractMachineBlock.NO_ENERGY_ITEM);
            }
            return;
        }

        removeCharge(l, ticks * energy);

        int xp = Util.getIntData("xp", l);

        int progress = TickClock.getInt(l, PROGRESS_KEY, 0) + ticks;
        int count = progress / this.interval;
        TickClock.setInt(l, PROGRESS_KEY, progress % this.interval);

        if (count > 0) {
            xp += card.tier.xp * count;
            StorageCacheUtils.setData(l, "xp", String.valueOf(xp));

            int cycles = TickClock.getInt(l, CYCLES_KEY, 0);
            boolean full = false;
            for (int i = 0 ; i < count ; i++) {
                cycles = (cycles + 1) % card.tier.dropEvery;
                if (cycles != 0) {
                    continue;
                }
                ItemStack item = card.drops.getRandom();
                if (inv.fits(item, OUTPUT_SLOTS)) {
                    inv.pushItem(item.clone(), OUTPUT_SLOTS);
                }
                else {
                    full = true;
                }
            }
            TickClock.setInt(l, CYCLES_KEY, cycles);
            if (full && inv.hasViewer()) {
                inv.replaceExistingItem(STATUS_SLOT, NO_ROOM_ITEM);
                inv.replaceExistingItem(XP_SLOT, makeXpItem(xp));
                return;
            }
        }

        if (inv.hasViewer()) {
            inv.replaceExistingItem(STATUS_SLOT, new CustomItemStack(Material.LIME_STAINED_GLASS_PANE,
                    "&a模拟中... (" + MachineLore.formatEnergy(energy) + " J/s)")
            );
            inv.replaceExistingItem(XP_SLOT, makeXpItem(xp));
        }
    }
}
