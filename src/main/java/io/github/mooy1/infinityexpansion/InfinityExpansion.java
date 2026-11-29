package io.github.mooy1.infinityexpansion;

import java.io.File;
import java.util.logging.Level;

import javax.annotation.Nonnull;

import net.guizhanss.guizhanlibplugin.updater.GuizhanUpdater;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPluginLoader;

import io.github.mooy1.infinityexpansion.categories.Groups;
import io.github.mooy1.infinityexpansion.commands.GiveRecipe;
import io.github.mooy1.infinityexpansion.commands.PrintItem;
import io.github.mooy1.infinityexpansion.commands.SetData;
import io.github.mooy1.infinityexpansion.commands.UpgradeItem;
import io.github.mooy1.infinityexpansion.items.Researches;
import io.github.mooy1.infinityexpansion.items.SlimefunExtension;
import io.github.mooy1.infinityexpansion.items.blocks.Blocks;
import io.github.mooy1.infinityexpansion.items.gear.Gear;
import io.github.mooy1.infinityexpansion.items.generators.Generators;
import io.github.mooy1.infinityexpansion.items.machines.Machines;
import io.github.mooy1.infinityexpansion.items.materials.Materials;
import io.github.mooy1.infinityexpansion.items.mobdata.MobData;
import io.github.mooy1.infinityexpansion.items.quarries.Quarries;
import io.github.mooy1.infinityexpansion.items.storage.Storage;
import io.github.mooy1.infinityexpansion.items.storage.StorageSaveFix;
import io.github.mooy1.infinityexpansion.tiangong.TickClock;
import io.github.mooy1.infinitylib.common.Scheduler;
import io.github.mooy1.infinitylib.core.AbstractAddon;
import io.github.mooy1.infinitylib.metrics.bukkit.Metrics;
import io.github.mooy1.infinitylib.metrics.charts.SimplePie;

import net.guizhanss.guizhanlibplugin.updater.GuizhanBuildsUpdaterWrapper;
import net.guizhanss.slimefun4.utils.WikiUtils;

public final class InfinityExpansion extends AbstractAddon {

    public InfinityExpansion(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file,
                "SlimefunGuguProject", "InfinityExpansion", "master", "auto-update");
    }

    public InfinityExpansion() {
        super("SlimefunGuguProject", "InfinityExpansion", "master", "auto-update");
        StorageSaveFix.fixStuff(getLogger());
    }

    @Override
    protected void enable() {
        Metrics metrics = new Metrics(this, 8991);
        boolean enableAutoUpdate = getConfig().getBoolean("auto-update");
        String autoUpdates = String.valueOf(enableAutoUpdate);
        metrics.addCustomChart(new SimplePie("auto_updates", () -> autoUpdates));

        if (enableAutoUpdate && getDescription().getVersion().startsWith("Build")) {
            GuizhanUpdater.start(this, getFile(), "SlimefunGuguProject", "InfinityExpansion", "master");
        }

        Plugin lx = getServer().getPluginManager().getPlugin("LiteXpansion");
        if (lx != null && lx.getConfig().getBoolean("options.nerf-other-addons")) {
            Scheduler.run(() -> log(Level.WARNING,
                    "########################################################",
                    "LiteXpansion 对本附属插件中的发电机效率进行了削弱",
                    "你可以在 LiteXpansion 的配置文件中更改设置",
                    "在 'options' 中设置 'nerf-other-addons' 为false",
                    "########################################################"
            ));
        }

        getAddonCommand()
                .addSub(new GiveRecipe())
                .addSub(new SetData())
                .addSub(new PrintItem())
                .addSub(new UpgradeItem());

        TickClock.setup(this);
        Groups.setup(this);
        MobData.setup(this);
        Materials.setup(this);
        Machines.setup(this);
        Quarries.setup(this);
        Gear.setup(this);
        Blocks.setup(this);
        Storage.setup(this);
        Generators.setup(this);
        SlimefunExtension.setup(this);

        WikiUtils.setupJson(this);

        if (getConfig().getBoolean("balance-options.enable-researches")) {
            Researches.setup();
        }
    }

    @Override
    public void disable() {
        // 天工：停服时把存储单元里还没落盘的数量变化交给粘液数据层（粘液随后关闭时会写完队列）
        try {
            io.github.mooy1.infinityexpansion.items.storage.StorageUnit.flushAll(null, 0, 0, true);
        }
        catch (RuntimeException | LinkageError e) {
            getLogger().log(Level.WARNING, "Failed to flush storage units on disable", e);
        }
    }

    @Nonnull
    public String getWikiURL() {
        return "https://slimefun-addons-wiki.guizhanss.cn/infinity-expansion/{0}";
    }

}
