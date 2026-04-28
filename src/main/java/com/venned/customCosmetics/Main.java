package com.venned.customCosmetics;

import com.venned.customCosmetics.build.PlayerData;
import com.venned.customCosmetics.commands.MainCommand;
import com.venned.customCosmetics.gui.EquipGUI;
import com.venned.customCosmetics.manager.PlayerDataManager;
import com.venned.customCosmetics.task.TaskVisual;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.*;
import java.util.zip.GZIPInputStream;

public final class Main extends JavaPlugin implements Listener {

    private static final Logger log = LogManager.getLogger(Main.class);
    PlayerDataManager playerDataManager;

    @Override
    public void onEnable() {
        playerDataManager = new PlayerDataManager(this.getDataFolder());

        TaskVisual taskVisual = new TaskVisual();


        getCommand("cosmetic").setExecutor(new MainCommand());
        getServer().getPluginManager().registerEvents(new EquipGUI(), this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(taskVisual, this);

        migrateOldData();
        taskVisual.runTaskTimerAsynchronously(this,5, 20);


        new BukkitRunnable() {
            @Override
            public void run() {
                playerDataManager.saveAll();
            }
        }.runTaskTimerAsynchronously(this, 40, 200); // cada 10s async



    }

    @Override
    public void onDisable() {

        playerDataManager.saveAll();
    }



    private void migrateOldData() {

        File file = new File(getDataFolder(), "migrated.yml");
        if (!file.exists()) return;

        getLogger().info("Migrating old cosmetic data...");

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        for (String key : config.getKeys(false)) {

            UUID uuid = UUID.fromString(key);
            String gzipBase64 = config.getString(key + ".items");

            if (gzipBase64 == null) {
                getLogger().warning("No items stored for " + uuid);
                continue;
            }

            List<ItemStack> items = decodeItems(gzipBase64);
            PlayerData data = PlayerDataManager.getInstance().get(uuid);

            if (items.size() > 0) data.setHead(items.get(0));
            if (items.size() > 1) data.setChest(items.get(1));
            if (items.size() > 2) data.setLegs(items.get(2));
            if (items.size() > 3) data.setBoots(items.get(3));
            if (items.size() > 4) data.setOffhand(items.get(4));

            PlayerDataManager.getInstance().save(data);
        }

        file.delete();
        getLogger().info("Migration completed and migrated.yml removed.");
    }

    public List<ItemStack> decodeItems(String gzipBase64) {

        try {

            byte[] compressed = Base64.getDecoder().decode(gzipBase64);


            ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            GZIPInputStream gzip = new GZIPInputStream(bais);

            Scanner scanner = new Scanner(gzip).useDelimiter("\\A");
            String yamlString = scanner.hasNext() ? scanner.next() : "";
            scanner.close();


            YamlConfiguration yaml = new YamlConfiguration();
            yaml.loadFromString(yamlString);

            List<ItemStack> items = new ArrayList<>();

            ConfigurationSection sec = yaml.getConfigurationSection("items");
            if (sec == null) return items;

            for (String key : sec.getKeys(false)) {

                ItemStack item = sec.getItemStack(key);
                if(item == null) continue;
                if (item != null
                        && item.getType() != Material.AIR
                        && !item.getType().name().contains("STAINED")) {

                    items.add(item);
                }

            }

            return items;

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

}
