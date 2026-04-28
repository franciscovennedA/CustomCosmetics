package com.venned.customCosmetics.manager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.venned.customCosmetics.build.PlayerData;

import java.util.Base64;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class PlayerDataManager {

    private final File dataFolder;
    private final HashMap<UUID, PlayerData> cache = new HashMap<>();

    static PlayerDataManager instance;

    public PlayerDataManager(File pluginFolder) {
        this.dataFolder = new File(pluginFolder, "data");
        instance = this;
        if (!dataFolder.exists()) dataFolder.mkdirs();
    }

    public static PlayerDataManager getInstance() {
        return instance;
    }

    public PlayerData get(UUID uuid) {
        return cache.computeIfAbsent(uuid, this::load);
    }

    public List<PlayerData> getAll() {
        return new ArrayList<>(cache.values());
    }

    private JsonElement encodeItem(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return null;
        }

        return new JsonPrimitive(Base64.getEncoder().encodeToString(item.serializeAsBytes()));
    }

    public void save(PlayerData data) {
        if (data == null) return;

        try {
            JsonObject json = new JsonObject();

            JsonElement h = (data.getHead() != null) ? encodeItem(data.getHead()) : null;
            JsonElement c = (data.getChest() != null) ? encodeItem(data.getChest()) : null;
            JsonElement l = (data.getLegs() != null) ? encodeItem(data.getLegs()) : null;
            JsonElement b = (data.getBoots() != null) ? encodeItem(data.getBoots()) : null;
            JsonElement o = (data.getOffhand() != null) ? encodeItem(data.getOffhand()) : null;

            if (h != null) json.add("head", h);
            if (c != null) json.add("chest", c);
            if (l != null) json.add("legs", l);
            if (b != null) json.add("boots", b);
            if (o != null) json.add("offhand", o);

            File file = new File(dataFolder, data.getUuid() + ".json");
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(json.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void unload(Player player){
        PlayerData data = cache.get(player.getUniqueId());
        save(data);
        cache.remove(player.getUniqueId());
    }

    public PlayerData load(UUID uuid) {

        File file = new File(dataFolder, uuid + ".json");

        if (!file.exists()) {
            return new PlayerData(uuid);
        }

        try {
            JsonObject json = JsonParser.parseReader(new FileReader(file)).getAsJsonObject();

            PlayerData data = new PlayerData(uuid);

            data.setHead(decodeItem(json, "head"));
            data.setChest(decodeItem(json, "chest"));
            data.setLegs(decodeItem(json, "legs"));
            data.setBoots(decodeItem(json, "boots"));
            data.setOffhand(decodeItem(json, "offhand"));


            return data;

        } catch (Exception e) {
            e.printStackTrace();
            return new PlayerData(uuid);
        }
    }

    private ItemStack decodeItem(JsonObject json, String key) {
        if (!json.has(key) || json.get(key).isJsonNull()) {
            return null;
        }

        JsonElement element = json.get(key);
        String base64 = element.getAsString();

        return ItemStack.deserializeBytes(Base64.getDecoder().decode(base64));
    }

    public void saveAll() {
        for (PlayerData data : cache.values()) {
            if (data.isDirty()) {
                save(data);
                data.clearDirty();
            }
        }

    }
}
