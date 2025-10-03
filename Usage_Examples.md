# Usage Examples

This document provides practical examples of how to use the InventoryPlugin's methods.

## Basic Setup

```java
// Get the inventory manager instance
InventoryManager manager = InventoryPlugin.getInstance().getInventoryManager();

// Get player UUID (always use UUID, never store Player objects)
UUID playerUuid = player.getUniqueId();
```

---

## Example 1: Adding Items to Inventory

### Single Item
```java
ItemStack diamond = new ItemStack(Material.DIAMOND, 10);
AddItemsResult result = manager.addItemsToInventory(playerUuid, diamond);

if (result.isSuccess()) {
    player.sendMessage("Added 10 diamonds to your inventory!");
} else {
    player.sendMessage("Couldn't add all items: " + result.getMessage());
    // Check what items couldn't be added
    for (ItemStack leftover : result.getLeftoverItems()) {
        player.sendMessage("- " + leftover.getAmount() + "x " + leftover.getType());
    }
}
```

### Multiple Items at Once
```java
ItemStack diamonds = new ItemStack(Material.DIAMOND, 10);
ItemStack emeralds = new ItemStack(Material.EMERALD, 5);
ItemStack gold = new ItemStack(Material.GOLD_INGOT, 32);

AddItemsResult result = manager.addItemsToInventory(playerUuid, diamonds, emeralds, gold);

if (result.isSuccess()) {
    MessageUtil.sendSuccess(player, "Added all items to inventory!");
}
```

---

## Example 2: Adding Custom Items with NBT

```java
// Create a custom sword with display name and lore
ItemStack customSword = new ItemStack(Material.DIAMOND_SWORD);
ItemMeta meta = customSword.getItemMeta();

meta.displayName(Component.text("Legendary Blade").color(NamedTextColor.GOLD));
meta.lore(List.of(
    Component.text("Forged in dragon fire").color(NamedTextColor.GRAY),
    Component.text("+10 Attack Damage").color(NamedTextColor.RED)
));

customSword.setItemMeta(meta);

// Add the custom item
AddItemsResult result = manager.addCustomItemToInventory(playerUuid, customSword);

if (result.isSuccess()) {
    MessageUtil.sendSuccess(player, "Received a legendary weapon!");
}
```

---

## Example 3: Scanning and Counting Items

### Count Specific Material
```java
// Count how many diamonds the player has
int diamondCount = manager.scanAndCountItems(playerUuid, Material.DIAMOND);

MessageUtil.sendInfo(player, "You have " + diamondCount + " diamonds");

// Example: Check if player has enough for a trade
if (diamondCount >= 10) {
    player.sendMessage("You have enough diamonds for the trade!");
} else {
    player.sendMessage("You need " + (10 - diamondCount) + " more diamonds");
}
```

### High-Frequency Monitoring
```java
// This can safely run every tick (20 times per second)
Bukkit.getScheduler().runTaskTimer(plugin, () -> {
    for (Player online : Bukkit.getOnlinePlayers()) {
        UUID uuid = online.getUniqueId();

        // Check coal count every tick
        int coalCount = manager.scanAndCountItems(uuid, Material.COAL);

        // Update action bar with coal count
        if (coalCount > 0) {
            MessageUtil.sendActionBar(online,
                "<gray>Coal: <white>" + coalCount + "</white></gray>");
        }
    }
}, 0L, 1L); // Every tick
```

---

## Example 4: Scan and Replace Items (Auto-Crafting)

### Basic Replacement
```java
// Convert 64 iron ingots into 7 iron blocks automatically
ScanAndReplaceResult result = manager.scanAndReplaceItems(
    playerUuid,
    Material.IRON_INGOT,    // Target material
    64,                      // Threshold (trigger when player has 64+)
    64,                      // Amount to remove
    new ItemStack(Material.IRON_BLOCK, 7)  // Replacement items
);

if (result.isSuccess()) {
    MessageUtil.sendSuccess(player,
        "Converted 64 iron ingots to 7 iron blocks! Remaining ingots: " +
        result.getCurrentCount());
} else {
    if (result.getMessage().equals("Threshold not reached")) {
        // Player doesn't have enough yet
        int needed = result.getThreshold() - result.getCurrentCount();
        MessageUtil.sendInfo(player, "Need " + needed + " more iron ingots");
    }
}
```

### Auto-Compression System
```java
// Automatically compress items when threshold is reached
public class AutoCompressionTask implements Runnable {

    private final InventoryManager manager;

    public AutoCompressionTask(InventoryManager manager) {
        this.manager = manager;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();

            // Coal: 64 coal -> 7 coal blocks
            compressItem(uuid, player, Material.COAL, Material.COAL_BLOCK, 64, 7);

            // Iron: 64 ingots -> 7 blocks
            compressItem(uuid, player, Material.IRON_INGOT, Material.IRON_BLOCK, 64, 7);

            // Gold: 64 ingots -> 7 blocks
            compressItem(uuid, player, Material.GOLD_INGOT, Material.GOLD_BLOCK, 64, 7);

            // Diamond: 64 diamonds -> 7 diamond blocks
            compressItem(uuid, player, Material.DIAMOND, Material.DIAMOND_BLOCK, 64, 7);

            // Emerald: 64 emeralds -> 7 emerald blocks
            compressItem(uuid, player, Material.EMERALD, Material.EMERALD_BLOCK, 64, 7);
        }
    }

    private void compressItem(UUID uuid, Player player, Material from, Material to,
                             int threshold, int resultAmount) {
        ScanAndReplaceResult result = manager.scanAndReplaceItems(
            uuid,
            from,
            threshold,
            threshold,
            new ItemStack(to, resultAmount)
        );

        if (result.isSuccess()) {
            MessageUtil.sendActionBar(player,
                "<green>✓</green> <gray>Compressed " + threshold + "x " +
                from.name() + " → " + resultAmount + "x " + to.name() + "</gray>");
        }
    }
}

// Schedule to run every second (20 ticks)
Bukkit.getScheduler().runTaskTimer(
    plugin,
    new AutoCompressionTask(manager),
    0L,
    20L
);
```

---

## Example 5: Currency/Token System

```java
public class TokenSystem {

    private final InventoryManager manager;
    private final Material TOKEN_MATERIAL = Material.EMERALD;
    private final int SHOP_PRICE = 10;

    public TokenSystem(InventoryManager manager) {
        this.manager = manager;
    }

    public boolean purchaseItem(Player player, ItemStack item, int price) {
        UUID uuid = player.getUniqueId();

        // Check if player has enough tokens
        int tokenCount = manager.scanAndCountItems(uuid, TOKEN_MATERIAL);

        if (tokenCount < price) {
            MessageUtil.sendError(player,
                "Not enough tokens! Need: " + price + ", Have: " + tokenCount);
            return false;
        }

        // Remove tokens and give item
        ScanAndReplaceResult result = manager.scanAndReplaceItems(
            uuid,
            TOKEN_MATERIAL,
            price,      // Threshold
            price,      // Amount to remove
            item        // Item to give
        );

        if (result.isSuccess()) {
            MessageUtil.sendSuccess(player,
                "Purchased " + item.getAmount() + "x " + item.getType() +
                " for " + price + " tokens!");
            return true;
        }

        return false;
    }

    public void giveTokens(UUID playerUuid, int amount) {
        ItemStack tokens = new ItemStack(TOKEN_MATERIAL, amount);
        AddItemsResult result = manager.addItemsToInventory(playerUuid, tokens);

        if (!result.isSuccess()) {
            // Handle inventory full - drop items or store them
            InventoryPlugin.getInstance().getLogger().warning(
                "Couldn't give all tokens to player: " + playerUuid);
        }
    }
}

// Usage
TokenSystem tokenSystem = new TokenSystem(manager);

// Give player tokens
tokenSystem.giveTokens(player.getUniqueId(), 50);

// Player buys an item
ItemStack diamondSword = new ItemStack(Material.DIAMOND_SWORD);
tokenSystem.purchaseItem(player, diamondSword, 25);
```

---

## Example 6: Resource Collection with Auto-Sell

```java
public class AutoSellSystem {

    private final InventoryManager manager;

    public AutoSellSystem(InventoryManager manager) {
        this.manager = manager;
    }

    public void startAutoSell(Player player) {
        UUID uuid = player.getUniqueId();

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            // Auto-sell cobblestone: 64 cobblestone -> 10 emeralds
            sellResource(uuid, player, Material.COBBLESTONE, 64, 10);

            // Auto-sell dirt: 64 dirt -> 5 emeralds
            sellResource(uuid, player, Material.DIRT, 64, 5);

            // Auto-sell oak logs: 32 logs -> 20 emeralds
            sellResource(uuid, player, Material.OAK_LOG, 32, 20);

        }, 0L, 100L); // Every 5 seconds (100 ticks)
    }

    private void sellResource(UUID uuid, Player player, Material resource,
                             int amount, int emeraldReward) {
        ScanAndReplaceResult result = manager.scanAndReplaceItems(
            uuid,
            resource,
            amount,
            amount,
            new ItemStack(Material.EMERALD, emeraldReward)
        );

        if (result.isSuccess()) {
            MessageUtil.sendActionBar(player,
                "<green>+$" + emeraldReward + "</green> <gray>Sold " +
                amount + "x " + resource.name() + "</gray>");
        }
    }
}
```

---

## Example 7: Crafting Recipes with Scan and Replace

```java
public class CustomCrafting {

    private final InventoryManager manager;

    public CustomCrafting(InventoryManager manager) {
        this.manager = manager;
    }

    public boolean craftSpecialPickaxe(Player player) {
        UUID uuid = player.getUniqueId();

        // Check if player has required materials
        int diamondCount = manager.scanAndCountItems(uuid, Material.DIAMOND);
        int stickCount = manager.scanAndCountItems(uuid, Material.STICK);

        if (diamondCount < 5 || stickCount < 3) {
            MessageUtil.sendError(player,
                "Need 5 diamonds and 3 sticks to craft!");
            return false;
        }

        // Create the special pickaxe
        ItemStack specialPickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta meta = specialPickaxe.getItemMeta();
        meta.displayName(Component.text("Master's Pickaxe").color(NamedTextColor.AQUA));
        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.FORTUNE, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        specialPickaxe.setItemMeta(meta);

        // Remove diamonds
        ScanAndReplaceResult diamondResult = manager.scanAndReplaceItems(
            uuid, Material.DIAMOND, 5, 5
        );

        if (!diamondResult.isSuccess()) {
            return false;
        }

        // Remove sticks and give pickaxe
        ScanAndReplaceResult craftResult = manager.scanAndReplaceItems(
            uuid, Material.STICK, 3, 3, specialPickaxe
        );

        if (craftResult.isSuccess()) {
            MessageUtil.sendSuccess(player, "Crafted Master's Pickaxe!");
            return true;
        }

        // Refund diamonds if craft failed
        manager.addItemsToInventory(uuid, new ItemStack(Material.DIAMOND, 5));
        return false;
    }
}
```

---

## Example 8: Performance Testing

```java
public class PerformanceTest {

    public void testHighFrequencyOperations(Player player) {
        InventoryManager manager = InventoryPlugin.getInstance().getInventoryManager();
        UUID uuid = player.getUniqueId();

        long startTime = System.nanoTime();

        // Test 1000 scan operations
        for (int i = 0; i < 1000; i++) {
            manager.scanAndCountItems(uuid, Material.DIAMOND);
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        player.sendMessage("1000 scan operations took: " + durationMs + "ms");
        player.sendMessage("Average per operation: " + (durationMs / 1000.0) + "ms");

        // Test should complete in under 100ms for 1000 operations
        if (durationMs < 100) {
            MessageUtil.sendSuccess(player, "Performance test PASSED!");
        } else {
            MessageUtil.sendWarning(player, "Performance test SLOW!");
        }
    }
}
```

---

## Best Practices Summary

1. **Always use UUID**: Never store `Player` objects, always use `player.getUniqueId()`

2. **Batch operations**: Add multiple items at once instead of one by one

3. **Check results**: Always check the result object before assuming success

4. **Handle leftovers**: When adding items, handle the case where inventory is full

5. **Use MiniMessage**: Use `MessageUtil` for consistent, colorful player feedback

6. **Cache-aware**: Multiple calls within 50ms benefit from caching

7. **Thread safety**: Always call methods from the main server thread

8. **Error handling**: Log errors and provide user-friendly feedback
