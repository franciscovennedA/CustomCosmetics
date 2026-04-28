package com.venned.customCosmetics.gui;

import com.venned.customCosmetics.build.PlayerData;
import com.venned.customCosmetics.manager.PlayerDataManager;
import com.venned.customCosmetics.task.TaskVisual;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EquipGUI implements Listener {

    private static final String TITLE = "Cosmetic Editor";
    private static final int SIZE = 27;


    private static final Map<UUID, Inventory> playerInventory = new ConcurrentHashMap<>();

    public static void open(PlayerData data, Player player) {
        Inventory inv = Bukkit.createInventory(null, SIZE, TITLE);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);

        for (int i = 0; i < SIZE; i++) inv.setItem(i, filler.clone());

        inv.setItem(11, createStatusItem(data.getHeadFake(), "Head"));
        inv.setItem(12, createStatusItem(data.getChestFake(), "Chest"));
        inv.setItem(13, createStatusItem(data.getLegsFake(), "Legs"));
        inv.setItem(14, createStatusItem(data.getBootsFake(), "Boots"));
        inv.setItem(15, createStatusItem(data.getOffhandFake(), "Offhand"));

        inv.setItem(20, safeItem(data.getHead()));
        inv.setItem(21, safeItem(data.getChest()));
        inv.setItem(22, safeItem(data.getLegs()));
        inv.setItem(23, safeItem(data.getBoots()));
        inv.setItem(24, safeItem(data.getOffhand()));


        playerInventory.put(player.getUniqueId(), inv);

        player.openInventory(inv);
    }

    private static ItemStack createStatusItem(boolean enabled, String name) {
        Material mat = enabled ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§e" + name + ": " + (enabled ? "§aEnabled" : "§cDisabled"));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack safeItem(ItemStack stack) {
        if (stack == null) return new ItemStack(Material.AIR);
        return stack.clone();
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) return;

        UUID uuid = ((Player) e.getWhoClicked()).getUniqueId();
        Inventory inventory = playerInventory.get(uuid);

        if (inventory == null) return;


        if (!e.getClickedInventory().equals(inventory)) return;

        Player player = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();


        PlayerData data = PlayerDataManager.getInstance().get(player.getUniqueId());


        if (slot == 20 || slot == 21 || slot == 22 || slot == 23 || slot == 24) {

            return;
        }

        e.setCancelled(true);

        // --- CLICK EN BOTONES DE ESTADO ---
        switch (slot) {
            case 11 -> {
                boolean newValue = !data.getHeadFake();
                data.setHeadFake(newValue);
                data.markDirty(); // marca cambio
                e.getInventory().setItem(11, createStatusItem(newValue, "Head"));

                if (newValue) {
                    // ACTIVADO → enviar item fake
                    sendSlotUpdate(player, 0, data.getHead());
                } else {
                    // DESACTIVADO → enviar item real
                    sendSlotUpdate(player, 0, player.getInventory().getHelmet());
                }
            }

            case 12 -> {
                boolean newValue = !data.getChestFake();
                data.setChestFake(newValue);
                data.markDirty();
                e.getInventory().setItem(12, createStatusItem(newValue, "Chest"));

                if (newValue) sendSlotUpdate(player, 1, data.getChest());
                else sendSlotUpdate(player, 1, player.getInventory().getChestplate());
            }

            case 13 -> {
                boolean newValue = !data.getLegsFake();
                data.setLegsFake(newValue);
                data.markDirty();
                e.getInventory().setItem(13, createStatusItem(newValue, "Legs"));

                if (newValue) sendSlotUpdate(player, 2, data.getLegs());
                else sendSlotUpdate(player, 2, player.getInventory().getLeggings());
            }

            case 14 -> {
                boolean newValue = !data.getBootsFake();
                data.setBootsFake(newValue);
                data.markDirty();
                e.getInventory().setItem(14, createStatusItem(newValue, "Boots"));

                if (newValue) sendSlotUpdate(player, 3, data.getBoots());
                else sendSlotUpdate(player, 3, player.getInventory().getBoots());
            }

            case 15 -> {
                boolean newValue = !data.getOffhandFake();
                data.setOffhandFake(newValue);
                data.markDirty();
                e.getInventory().setItem(15, createStatusItem(newValue, "Offhand"));

                if (newValue) sendSlotUpdate(player, 4, data.getOffhand());
                else sendSlotUpdate(player, 4, player.getInventory().getItemInOffHand());
            }

        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        // NO usar title: comprobar por la instancia almacenada del Inventory
        Player player = (Player) e.getPlayer();
        UUID uuid = player.getUniqueId();
        Inventory stored = playerInventory.get(uuid);

        if (stored == null) return; // No era nuestro GUI

        // Si el inventario cerrado no es el que guardamos, ignoramos (evita spoof/title exploits)
        if (!e.getInventory().equals(stored)) return;


        PlayerData data = PlayerDataManager.getInstance().get(uuid);


        data.setHead(cloneOrNull(stored.getItem(20)));
        data.setChest(cloneOrNull(stored.getItem(21)));
        data.setLegs(cloneOrNull(stored.getItem(22)));
        data.setBoots(cloneOrNull(stored.getItem(23)));
        data.setOffhand(cloneOrNull(stored.getItem(24)));

        data.markDirty();

        // removemos el mapping al cerrar para evitar leaks
        playerInventory.remove(uuid);
    }

    private ItemStack cloneOrNull(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        return item.clone();
    }

    private void sendSlotUpdate(Player player, int slotIndex, ItemStack item) {
        TaskVisual.sendSingleSlotUpdate(player.getUniqueId(), slotIndex, item);
    }

}
