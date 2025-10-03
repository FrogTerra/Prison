package me.FrogTerra.Prison.inventory;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InventoryCache {

    private static final long CACHE_TTL_MS = 50L;

    private final Map<UUID, CachedInventory> cache;

    public InventoryCache() {
        this.cache = new ConcurrentHashMap<>();
    }

    public CachedInventory getCachedInventory(final UUID playerUuid, final Inventory inventory) {
        final CachedInventory cached = this.cache.get(playerUuid);
        final long currentTime = System.currentTimeMillis();

        if (cached != null && (currentTime - cached.getTimestamp()) < CACHE_TTL_MS) {
            return cached;
        }

        final ItemStack[] contents = inventory.getContents();
        final CachedInventory newCache = new CachedInventory(contents, currentTime);
        this.cache.put(playerUuid, newCache);

        return newCache;
    }

    public void invalidateCache(final UUID playerUuid) {
        this.cache.remove(playerUuid);
    }

    public void clearCache() {
        this.cache.clear();
    }

    public void cleanupExpiredEntries() {
        final long currentTime = System.currentTimeMillis();
        this.cache.entrySet().removeIf(entry ->
                (currentTime - entry.getValue().getTimestamp()) >= CACHE_TTL_MS
        );
    }

    @Data
    @AllArgsConstructor
    public static final class CachedInventory {
        private final ItemStack[] contents;
        private final long timestamp;
    }
}
