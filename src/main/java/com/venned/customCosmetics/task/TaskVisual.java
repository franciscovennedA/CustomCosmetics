package com.venned.customCosmetics.task;

import com.mojang.datafixers.util.Pair;
import com.venned.customCosmetics.build.PlayerData;
import com.venned.customCosmetics.manager.PlayerDataManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class TaskVisual extends BukkitRunnable implements Listener {

    @Override
    public void run() {

        List<ArmorPair> pairs = new ArrayList<>();

        for (PlayerData data : PlayerDataManager.getInstance().getAll()) {

            UUID uuid = data.getUuid();
            Player bukkitPlayer = Bukkit.getPlayer(uuid);
            if (bukkitPlayer == null) {
                continue;
            }

            if (data.getHeadFake()) {
                pairs.add(new ArmorPair(uuid, 0, data.getHead()));
            }

            // CHEST
            if (data.getChestFake()) {
                pairs.add(new ArmorPair(uuid, 1, data.getChest()));
            }

            if (data.getLegsFake()) {
                pairs.add(new ArmorPair(uuid, 2, data.getLegs()));
            }

            if (data.getBootsFake()) {
                pairs.add(new ArmorPair(uuid, 3, data.getBoots()));
            }

            if (data.getOffhandFake()) {
                pairs.add(new ArmorPair(uuid, 4, data.getOffhand()));
            }

        }

        sendPackets(pairs);
    }

    private void sendPackets(List<ArmorPair> pairs) {

        Map<Player, List<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>>> packetsMap = new HashMap<>();

        for (ArmorPair pair : pairs) {
            Player target = Bukkit.getPlayer(pair.uuid());
            if (target == null) {
                continue;
            }
            packetsMap.putIfAbsent(target, new ArrayList<>());
            packetsMap.get(target).add(Pair.of(getSlotByIndex(pair.slotIndex()), CraftItemStack.asNMSCopy(pair.item())));
        }

        for (Map.Entry<Player, List<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>>> entry : packetsMap.entrySet()) {
            ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
                ((CraftEntity) entry.getKey()).getHandle().getId(),
                entry.getValue()
            );
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                ((CraftPlayer) viewer).getHandle().connection.send(packet);
            }
        }

    }

    public static void sendSingleSlotUpdate(UUID uuid, int slotIndex, ItemStack item) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return;
        }

        ClientboundSetEquipmentPacket packet =
            createArmorPacket(player, slotIndex, item);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            ((CraftPlayer) viewer)
                .getHandle()
                .connection
                .send(packet);
        }
    }


    @EventHandler
    public void onQuit(org.bukkit.event.player.PlayerQuitEvent e) {
        Player player = e.getPlayer();
        UUID uuid = player.getUniqueId();

        PlayerData data = PlayerDataManager.getInstance().get(uuid);
        if (data == null) {
            return;
        }

        // Crear lista de armor real (no fake)
        List<TaskVisual.ArmorPair> pairs = new ArrayList<>();

        pairs.add(new TaskVisual.ArmorPair(uuid, 0, player.getInventory().getHelmet()));
        pairs.add(new TaskVisual.ArmorPair(uuid, 1, player.getInventory().getChestplate()));
        pairs.add(new TaskVisual.ArmorPair(uuid, 2, player.getInventory().getLeggings()));
        pairs.add(new TaskVisual.ArmorPair(uuid, 3, player.getInventory().getBoots()));
        pairs.add(new TaskVisual.ArmorPair(uuid, 4, player.getInventory().getItemInOffHand()));

        sendPackets(pairs);

        PlayerDataManager.getInstance().save(data);
    }


    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) {
            return;
        }
        sendUpdate(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onHit(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            sendUpdate(player); // quien pega
        }
        if (e.getEntity() instanceof Player victim) {
            sendUpdate(victim); // la víctima
        }
    }


    private void sendUpdate(Player player) {
        PlayerData data = PlayerDataManager.getInstance().get(player.getUniqueId());
        if (data == null) {
            return;
        }

        List<ArmorPair> pairs = new ArrayList<>();
        UUID uuid = player.getUniqueId();

        pairs.add(new ArmorPair(uuid, 0, data.getHeadFake() ? data.getHead() : player.getInventory().getHelmet()));
        pairs.add(new ArmorPair(uuid, 1, data.getChestFake() ? data.getChest() : player.getInventory().getChestplate()));
        pairs.add(new ArmorPair(uuid, 2, data.getLegsFake() ? data.getLegs() : player.getInventory().getLeggings()));
        pairs.add(new ArmorPair(uuid, 3, data.getBootsFake() ? data.getBoots() : player.getInventory().getBoots()));
        pairs.add(new ArmorPair(uuid, 4, data.getOffhandFake() ? data.getOffhand() : player.getInventory().getItemInOffHand()));

        sendPackets(pairs);
    }

    public static ClientboundSetEquipmentPacket createArmorPacket(
        Player player, int slotIndex, ItemStack item) {

        EquipmentSlot slot = getSlotByIndex(slotIndex);
        net.minecraft.world.item.ItemStack nmsItem = CraftItemStack.asNMSCopy(item);

        return new ClientboundSetEquipmentPacket(
            ((CraftEntity) player).getHandle().getId(),
            List.of(Pair.of(slot, nmsItem))
        );
    }

    private static EquipmentSlot getSlotByIndex(int index) {
        return switch (index) {
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            case 3 -> EquipmentSlot.FEET;
            case 4 -> EquipmentSlot.OFFHAND;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    public record ArmorPair(UUID uuid, int slotIndex, ItemStack item) {

    }
}
