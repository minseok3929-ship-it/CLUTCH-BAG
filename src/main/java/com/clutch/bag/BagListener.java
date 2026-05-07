package com.clutch.bag;

import java.util.Set;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class BagListener implements Listener {
    private static final Set<String> BLOCKED_MATERIAL_NAMES = Set.of("BUNDLE");
    private final BagManager bagManager;
    private final NamespacedKey clutchBagItemKey;

    public BagListener(BagManager bagManager) {
        this.bagManager = bagManager;
        this.clutchBagItemKey = new NamespacedKey(bagManager.getPlugin(), "clutch_bag_item");
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && bagManager.isOwner(event.getInventory(), player.getUniqueId())) {
            bagManager.saveBag(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        bagManager.saveBag(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (!bagManager.isBagInventory(topInventory)) {
            return;
        }

        if (isBlockedBagClick(event, topInventory)) {
            event.setCancelled(true);
            sendBlockedMessage(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (!bagManager.isBagInventory(topInventory)) {
            return;
        }

        boolean draggingIntoBag = event.getRawSlots().stream().anyMatch(slot -> slot < topInventory.getSize());
        if (draggingIntoBag && isBlockedItem(event.getOldCursor())) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) {
                player.sendMessage(ClutchBagPlugin.PREFIX + "해당 아이템은 가방에 넣을 수 없습니다.");
            }
        }
    }

    private boolean isBlockedBagClick(InventoryClickEvent event, Inventory topInventory) {
        boolean clickedBagSlot = event.getRawSlot() >= 0 && event.getRawSlot() < topInventory.getSize();
        boolean clickedPlayerInventory = event.getClickedInventory() != null
                && event.getClickedInventory().getType() == InventoryType.PLAYER;

        return switch (event.getClick()) {
            case SHIFT_LEFT, SHIFT_RIGHT -> clickedPlayerInventory && isBlockedItem(event.getCurrentItem());
            case NUMBER_KEY -> clickedBagSlot && isBlockedItem(event.getWhoClicked().getInventory().getItem(event.getHotbarButton()));
            case SWAP_OFFHAND -> clickedBagSlot && isBlockedItem(event.getWhoClicked().getInventory().getItemInOffHand());
            default -> clickedBagSlot && isBlockedItem(event.getCursor());
        };
    }

    private boolean isBlockedItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            return false;
        }

        Material material = itemStack.getType();
        String materialName = material.name();
        return isBlockedByMaterialName(materialName) || isClutchBagItem(itemStack);
    }

    private boolean isBlockedByMaterialName(String materialName) {
        return BLOCKED_MATERIAL_NAMES.contains(materialName)
                || materialName.endsWith("_BUNDLE")
                || materialName.endsWith("SHULKER_BOX");
    }

    private boolean isClutchBagItem(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        return itemMeta != null
                && itemMeta.getPersistentDataContainer().has(clutchBagItemKey, PersistentDataType.BYTE);
    }

    private void sendBlockedMessage(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            player.sendMessage(ClutchBagPlugin.PREFIX + "해당 아이템은 가방에 넣을 수 없습니다.");
        }
    }
}
