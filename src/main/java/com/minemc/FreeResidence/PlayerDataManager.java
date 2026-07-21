package com.minemc.FreeResidence;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerDataManager {

    private final FreeResidence plugin;
    private final File dataFile;
    private FileConfiguration data;

    // 已经领取过免费领地的玩家 UUID 集合
    private final Set<UUID> claimedPlayers = new HashSet<>();

    public PlayerDataManager(FreeResidence plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        load();
    }

    public void load() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("无法创建玩家数据文件: " + e.getMessage());
            }
        }

        data = YamlConfiguration.loadConfiguration(dataFile);

        claimedPlayers.clear();
        if (data.contains("claimed-players")) {
            for (String uuidStr : data.getStringList("claimed-players")) {
                try {
                    claimedPlayers.add(UUID.fromString(uuidStr));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        if (data == null) return;

        // 将 UUID 集合转为字符串列表保存
        java.util.List<String> uuidList = new java.util.ArrayList<>();
        for (UUID uuid : claimedPlayers) {
            uuidList.add(uuid.toString());
        }
        data.set("claimed-players", uuidList);

        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("无法保存玩家数据: " + e.getMessage());
        }
    }

    public boolean hasClaimed(UUID uuid) {
        return claimedPlayers.contains(uuid);
    }

    public void setClaimed(UUID uuid) {
        claimedPlayers.add(uuid);
        save(); // 立即保存，防止数据丢失
    }

    public void resetPlayer(UUID uuid) {
        claimedPlayers.remove(uuid);
        save();
    }
}
