package me.FrogTerra.Prison.inventory;

import lombok.Data;
import me.FrogTerra.Prison.Prison;
import me.FrogTerra.Prison.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public final class InventoryManager {

    private final InventoryCache inventoryCache;

    public InventoryManager() {
        this.inventoryCache = Prison.getInstance().getInventoryCache();
    }

    /**
     * Adds items to a player's inventory.
     * This method is optimized for high-frequency calls.
     *
     * @param playerUuid The UUID of the player
     * @param items      The items to add
     * @return Result containing items that couldn't be added
     */
    public AddItemsResult addItemsToInventory(final UUID playerUuid, final ItemStack... items) {
        if (playerUuid == null || items == null || items.length == 0) {
            return new AddItemsResult(false, new ArrayList<>(), "Invalid parameters");
        }

        final Player player = Bukkit.getPlayer(playerUuid);
        if (player == null || !player.isOnline()) {
            return new AddItemsResult(false, List.of(items), "Player is not online");
        }

        final Inventory inventory = player.getInventory();
        final List<ItemStack> leftoverItems = new ArrayList<>();

        try {
            for (final ItemStack item : items) {
                if (item == null || item.getType() == Material.AIR) {
                    continue;
                }

                final HashMap<Integer, ItemStack> leftover = inventory.addItem(item.clone());
                if (!leftover.isEmpty()) {
                    leftoverItems.addAll(leftover.values());
                }
            }

            this.inventoryCache.invalidateCache(playerUuid);

            final boolean success = leftoverItems.isEmpty();
            return new AddItemsResult(success, leftoverItems, success ? "Items added successfully" : "Some items couldn't be added");

        } catch (final Exception exception) {
            Prison.getInstance().getLogger().severe("Error adding items to inventory: " + exception.getMessage());
            return new AddItemsResult(false, List.of(items), "Error occurred: " + exception.getMessage());
        }
    }

    /**
     * Adds a custom item (with NBT/metadata) to a player's inventory.
     *
     * @param playerUuid The UUID of the player
     * @param customItem The custom item to add
     * @return Result of the operation
     */
    public AddItemsResult addCustomItemToInventory(final UUID playerUuid, final ItemStack customItem) {
        return this.addItemsToInventory(playerUuid, customItem);
    }

    /**
     * Scans a player's inventory and counts items of a specific material.
     * Optimized for high-frequency calls using caching.
     *
     * @param playerUuid The UUID of the player
     * @param material   The material to count
     * @return The total count of items
     */
    public int scanAndCountItems(final UUID playerUuid, final Material material) {
        if (playerUuid == null || material == null || material == Material.AIR) {
            return 0;
        }

        final Player player = Bukkit.getPlayer(playerUuid);
        if (player == null || !player.isOnline()) {
            return 0;
        }

        final Inventory inventory = player.getInventory();
        int totalCount = 0;

        try {
            final ItemStack[] contents = inventory.getContents();

            for (final ItemStack item : contents) {
                if (item != null && item.getType() == material) {
                    totalCount += item.getAmount();
                }
            }

            return totalCount;

        } catch (final Exception exception) {
            Prison.getInstance().getLogger().severe("Error counting items: " + exception.getMessage());
            return 0;
        }
    }

    /**
     * Scans inventory, counts items, and when threshold is reached, removes items and adds replacements.
     * This is an atomic operation optimized for high-frequency calls.
     *
     * @param playerUuid       The UUID of the player
     * @param targetMaterial   The material to scan for
     * @param threshold        The amount required to trigger replacement
     * @param amountToRemove   The amount to remove when threshold is met
     * @param replacementItems The items to add after removal
     * @return Result of the operation
     */
    public ScanAndReplaceResult scanAndReplaceItems(
            final UUID playerUuid,
            final Material targetMaterial,
            final int threshold,
            final int amountToRemove,
            final ItemStack... replacementItems
    ) {
        if (playerUuid == null || targetMaterial == null || targetMaterial == Material.AIR) {
            return new ScanAndReplaceResult(false, 0, 0, "Invalid parameters");
        }

        if (threshold <= 0 || amountToRemove <= 0) {
            return new ScanAndReplaceResult(false, 0, 0, "Threshold and amount must be positive");
        }

        final Player player = Bukkit.getPlayer(playerUuid);
        if (player == null || !player.isOnline()) {
            return new ScanAndReplaceResult(false, 0, 0, "Player is not online");
        }

        final Inventory inventory = player.getInventory();

        try {
            final int currentCount = this.scanAndCountItems(playerUuid, targetMaterial);

            if (currentCount < threshold) {
                return new ScanAndReplaceResult(false, currentCount, threshold, "Threshold not reached");
            }

            if (currentCount < amountToRemove) {
                return new ScanAndReplaceResult(false, currentCount, amountToRemove, "Not enough items to remove");
            }

            final boolean removed = this.removeItemsFromInventory(inventory, targetMaterial, amountToRemove);

            if (!removed) {
                return new ScanAndReplaceResult(false, currentCount, amountToRemove, "Failed to remove items");
            }

            if (replacementItems != null && replacementItems.length > 0) {
                final AddItemsResult addResult = this.addItemsToInventory(playerUuid, replacementItems);
                if (!addResult.isSuccess() && !addResult.getLeftoverItems().isEmpty()) {
                    player.sendMessage(MessageUtils.parseMessage("<yellow>Warning: Some replacement items couldn't be added to inventory!"));
                }
            }

            this.inventoryCache.invalidateCache(playerUuid);

            final int remainingCount = this.scanAndCountItems(playerUuid, targetMaterial);
            return new ScanAndReplaceResult(true, remainingCount, threshold, "Items replaced successfully");

        } catch (final Exception exception) {
            Prison.getInstance().getLogger().severe("Error in scan and replace: " + exception.getMessage());
            return new ScanAndReplaceResult(false, 0, threshold, "Error occurred: " + exception.getMessage());
        }
    }

    /**
     * Removes a specific amount of items from inventory.
     * Internal helper method optimized for performance.
     *
     * @param inventory The inventory to remove from
     * @param material  The material to remove
     * @param amount    The amount to remove
     * @return true if successful, false otherwise
     */
    private boolean removeItemsFromInventory(final Inventory inventory, final Material material, final int amount) {
        if (inventory == null || material == null || material == Material.AIR || amount <= 0) {
            return false;
        }

        int remainingToRemove = amount;
        final ItemStack[] contents = inventory.getContents();

        for (int slot = 0; slot < contents.length; slot++) {
            final ItemStack item = contents[slot];

            if (item == null || item.getType() != material) {
                continue;
            }

            final int itemAmount = item.getAmount();

            if (itemAmount <= remainingToRemove) {
                inventory.setItem(slot, null);
                remainingToRemove -= itemAmount;
            } else {
                item.setAmount(itemAmount - remainingToRemove);
                inventory.setItem(slot, item);
                remainingToRemove = 0;
            }

            if (remainingToRemove <= 0) {
                break;
            }
        }

        return remainingToRemove == 0;
    }

    /**
     * Scans inventory for similar items (including NBT data) and counts them.
     *
     * @param playerUuid  The UUID of the player
     * @param targetItem  The item to match against (including NBT)
     * @return The total count of similar items
     */
    public int scanAndCountSimilarItems(final UUID playerUuid, final ItemStack targetItem) {
        if (playerUuid == null || targetItem == null || targetItem.getType() == Material.AIR) {
            return 0;
        }

        final Player player = Bukkit.getPlayer(playerUuid);
        if (player == null || !player.isOnline()) {
            return 0;
        }

        final Inventory inventory = player.getInventory();
        int totalCount = 0;

        try {
            final ItemStack[] contents = inventory.getContents();

            for (final ItemStack item : contents) {
                if (item != null && item.isSimilar(targetItem)) {
                    totalCount += item.getAmount();
                }
            }

            return totalCount;

        } catch (final Exception exception) {
            Prison.getInstance().getLogger().severe("Error counting similar items: " + exception.getMessage());
            return 0;
        }
    }

    @Data
    public static final class AddItemsResult {
        private final boolean success;
        private final List<ItemStack> leftoverItems;
        private final String message;
    }

    @Data
    public static final class ScanAndReplaceResult {
        private final boolean success;
        private final int currentCount;
        private final int threshold;
        private final String message;
    }
}

