package io.github.mooy1.infinityexpansion.items.mobdata;

import io.github.mooy1.infinityexpansion.tiangong.TgBalance;

import org.bukkit.Material;

public enum MobDataTier {

    // ex: chicken
    PASSIVE(1, 75, Material.IRON_CHESTPLATE),

    // ex: slime
    NEUTRAL(1, 150, Material.IRON_CHESTPLATE),

    // ex: zombie
    HOSTILE(2, 300, Material.DIAMOND_CHESTPLATE),

    // ex: endermen
    ADVANCED(4, 600, Material.DIAMOND_CHESTPLATE),

    // ex: wither
    // 天工：经验 32 → 8，每 8 次模拟掉落一次（见 docs/balance-tiangong.md）
    MINI_BOSS(TgBalance.MINI_BOSS_XP, 4500, Material.NETHERITE_CHESTPLATE, TgBalance.MINI_BOSS_DROP_EVERY),

    // ex: ender dragon
    // 天工：经验 96 → 24，每 8 次模拟掉落一次
    BOSS(TgBalance.BOSS_XP, 9000, Material.NETHERITE_CHESTPLATE, TgBalance.BOSS_DROP_EVERY);

    final int xp;
    final int energy;
    final Material material;
    /** 天工：每模拟几次才掉落一次（1 = 每次都掉，原版行为） */
    final int dropEvery;

    MobDataTier(int xp, int energy, Material material) {
        this(xp, energy, material, 1);
    }

    MobDataTier(int xp, int energy, Material material, int dropEvery) {
        this.xp = (int) (xp * MobSimulationChamber.XP_MULTIPLIER);
        this.energy = energy;
        this.material = material;
        this.dropEvery = Math.max(1, dropEvery);
    }

}
