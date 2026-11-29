package io.github.mooy1.infinityexpansion.tiangong;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinitylib.machines.AbstractMachineBlock;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;

/**
 * 天工开物：按经过的粘液刻结算的耗电机器（见 {@link TickClock}）。
 *
 * <p>每次被 tick 时先算出自上次以来经过了几个粘液刻（被降频跳过的也算，最多 10 分钟），再看电容里的电
 * 够付几刻，取两者较小值交给 {@link #process(Block, BlockMenu, int)}；子类返回实际工作了几刻，按此扣电。
 * 所以降频后产量与耗电都按比例补齐，不会出现「不出货但照扣电」或「出货但只付一部分电」。
 * 电容默认 = 每刻耗电 × {@code tiangong.catch-up.energy-buffer-ticks}（默认 20 刻），
 * 让被跳过的几轮能用电容里的存电补上。</p>
 */
@ParametersAreNonnullByDefault
public abstract class CatchUpMachineBlock extends AbstractMachineBlock {

    protected CatchUpMachineBlock(ItemGroup category, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(category, item, recipeType, recipe);
    }

    @Nonnull
    @Override
    public AbstractMachineBlock energyPerTick(int energyPerTick) {
        super.energyPerTick(energyPerTick);
        super.energyCapacity(energyPerTick * TgBalance.CATCH_UP_BUFFER_TICKS);
        return this;
    }

    @Override
    protected final void tick(Block b, BlockMenu menu) {
        Location l = menu.getLocation();
        int elapsed = TickClock.elapsed(l);
        if (elapsed <= 0) {
            return;
        }
        if (!canWork(b, menu)) {
            return;
        }
        int ticks = elapsed;
        if (this.energyPerTick > 0) {
            ticks = Math.min(elapsed, getCharge(l) / this.energyPerTick);
            if (ticks <= 0) {
                if (menu.hasViewer()) {
                    menu.replaceExistingItem(getStatusSlot(), NO_ENERGY_ITEM);
                }
                return;
            }
        }
        int used = process(b, menu, ticks);
        if (used > 0 && this.energyPerTick > 0) {
            removeCharge(l, Math.min(used, ticks) * this.energyPerTick);
        }
    }

    /**
     * 在查电量之前调用：返回 false 表示此刻不能工作（不结算、不扣电），由子类自己更新状态格。
     */
    protected boolean canWork(Block b, BlockMenu menu) {
        return true;
    }

    /**
     * @param ticks 本次要结算的粘液刻数（≥1，电已经够付）
     * @return 实际工作的刻数（按此扣电；0 = 没工作，不扣电）
     */
    protected abstract int process(Block b, BlockMenu menu, int ticks);

    @Override
    protected final boolean process(Block b, BlockMenu menu) {
        return process(b, menu, 1) > 0;
    }

    @Override
    protected void onPlace(BlockPlaceEvent e, Block b) {
        super.onPlace(e, b);
        TickClock.forget(b.getLocation());
    }

}
