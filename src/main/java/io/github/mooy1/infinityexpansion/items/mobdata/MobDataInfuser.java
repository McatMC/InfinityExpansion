package io.github.mooy1.infinityexpansion.items.mobdata;

import io.github.mooy1.infinityexpansion.tiangong.LockGate;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import io.github.mooy1.infinitylib.machines.CraftingBlock;
import io.github.mooy1.infinitylib.machines.MachineRecipeType;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.EnergyNetComponent;
import io.github.thebusybiscuit.slimefun4.core.networks.energy.EnergyNetComponentType;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;

@ParametersAreNonnullByDefault
public final class MobDataInfuser extends CraftingBlock implements EnergyNetComponent {

    public static final MachineRecipeType TYPE = new MachineRecipeType("mob_data_infuser", MobData.INFUSER);

    private final int energy;

    public MobDataInfuser(ItemGroup category, SlimefunItemStack stack, RecipeType type, ItemStack[] recipe, int energy) {
        super(category, stack, type, recipe);
        addRecipesFrom(TYPE);
        this.energy = energy;
    }

    @Override
    protected void craft(Block b, BlockMenu menu, Player p) {
        if (getCharge(menu.getLocation()) < this.energy) {
            p.sendMessage(ChatColor.RED + "电力不足!");
        }
        else if (!tgLocked(menu, p)) {
            super.craft(b, menu, p);
        }
    }

    /** 天工：MiaoSkyCore 未开放的物品不能在这里合成 */
    private boolean tgLocked(BlockMenu menu, Player p) {
        int[] slots = this.layout.inputSlots();
        ItemStack[] input = new ItemStack[slots.length];
        for (int i = 0 ; i < slots.length ; i++) {
            input[i] = menu.getItemInSlot(slots[i]);
        }
        return LockGate.denyCraft(p, getOutput(input), input);
    }

    @Override
    protected void onSuccessfulCraft(BlockMenu menu, ItemStack toOutput) {
        setCharge(menu.getLocation(), 0);
    }

    @Nonnull
    @Override
    public EnergyNetComponentType getEnergyComponentType() {
        return EnergyNetComponentType.CONSUMER;
    }

    @Override
    public int getCapacity() {
        return this.energy;
    }

}
