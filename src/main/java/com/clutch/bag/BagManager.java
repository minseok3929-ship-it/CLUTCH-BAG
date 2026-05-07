package com.clutch.bag;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class BagManager {
    private final ClutchBagPlugin plugin;
    private final BagDatabase database;
    private final Map<UUID, Inventory> bagCache = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerNameCache = new ConcurrentHashMap<>();

    public BagManager(ClutchBagPlugin plugin, BagDatabase database) {
        this.plugin = plugin;
        this.database = database;
    }

    public void openBag(Player player) {
        UUID uuid = player.getUniqueId();
        playerNameCache.put(uuid, player.getName());

        if (isViewingOwnBag(player)) {
            player.sendMessage(ClutchBagPlugin.PREFIX + "이미 가방을 열고 있습니다.");
            return;
        }

        Inventory inventory = bagCache.computeIfAbsent(uuid, ignored -> createInventory(uuid));
        player.openInventory(inventory);
        player.sendMessage(ClutchBagPlugin.PREFIX + "가방을 열었습니다.");
    }

    public void saveBag(UUID uuid) {
        Inventory inventory = bagCache.get(uuid);
        if (inventory == null) {
            return;
        }

        String playerName = playerNameCache.get(uuid);
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            playerName = player.getName();
            playerNameCache.put(uuid, playerName);
        }

        database.saveBag(uuid, playerName, inventory);
    }

    public void saveBag(Player player) {
        playerNameCache.put(player.getUniqueId(), player.getName());
        saveBag(player.getUniqueId());
    }

    public void saveAll() {
        for (UUID uuid : bagCache.keySet()) {
            saveBag(uuid);
        }
    }

    public ClutchBagPlugin getPlugin() {
        return plugin;
    }

    public boolean isBagInventory(Inventory inventory) {
        return inventory != null && inventory.getHolder() instanceof BagHolder;
    }

    public boolean isOwner(Inventory inventory, UUID uuid) {
        return inventory != null
                && inventory.getHolder() instanceof BagHolder holder
                && holder.getOwnerUuid().equals(uuid);
    }

    private Inventory createInventory(UUID uuid) {
        BagHolder holder = new BagHolder(uuid);
        Inventory inventory = Bukkit.createInventory(holder, ClutchBagPlugin.BAG_SIZE, ClutchBagPlugin.BAG_TITLE);
        holder.setInventory(inventory);

        ItemStack[] contents = database.loadBag(uuid);
        if (contents != null) {
            inventory.setContents(normalizeContents(contents));
        }

        return inventory;
    }

    private ItemStack[] normalizeContents(ItemStack[] contents) {
        ItemStack[] normalized = new ItemStack[ClutchBagPlugin.BAG_SIZE];
        System.arraycopy(contents, 0, normalized, 0, Math.min(contents.length, normalized.length));
        return normalized;
    }

    private boolean isViewingOwnBag(Player player) {
        return player.getOpenInventory().getTopInventory().getHolder() instanceof BagHolder holder
                && holder.getOwnerUuid().equals(player.getUniqueId());
    }
}
