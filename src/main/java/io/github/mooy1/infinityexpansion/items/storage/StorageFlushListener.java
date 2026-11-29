package io.github.mooy1.infinityexpansion.items.storage;

import org.bukkit.Chunk;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldSaveEvent;

/**
 * 天工开物：存储单元的数量变化在区块卸载、世界保存时必定落盘（原来只在 BlockTicker 里写）。
 * 停服时由 {@code InfinityExpansion#disable} 调用 {@link StorageUnit#flushAll}。
 */
public final class StorageFlushListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChunkUnload(ChunkUnloadEvent e) {
        Chunk c = e.getChunk();
        StorageUnit.flushAll(c.getWorld(), c.getX(), c.getZ(), false);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onWorldSave(WorldSaveEvent e) {
        StorageUnit.flushAll(e.getWorld(), 0, 0, true);
    }

}
