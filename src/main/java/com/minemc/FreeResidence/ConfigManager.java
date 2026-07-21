package com.minemc.FreeResidence;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigManager {

    private final FreeResidence plugin;

    // 领地尺寸
    private int sizeX = 10;
    private int sizeY = 10;
    private int sizeZ = 10;

    // 禁用的世界
    private final Set<String> disabledWorlds = new HashSet<>();

    // 允许的世界（白名单，为空则不启用白名单）
    private final Set<String> enabledWorlds = new HashSet<>();

    // 物品配置
    private Material claimMaterial = Material.GOLDEN_SHOVEL;
    private String itemName = "&6&l免费领地券 &7(右键使用)";
    private List<String> itemLore = new ArrayList<>();
    private boolean consumeItem = true;

    public ConfigManager(FreeResidence plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        sizeX = config.getInt("residence-size.x", 10);
        sizeY = config.getInt("residence-size.y", 10);
        sizeZ = config.getInt("residence-size.z", 10);

        disabledWorlds.clear();
        disabledWorlds.addAll(config.getStringList("disabled-worlds"));

        enabledWorlds.clear();
        enabledWorlds.addAll(config.getStringList("enabled-worlds"));

        // 物品配置
        String matName = config.getString("claim-item.material", "GOLDEN_SHOVEL");
        try {
            claimMaterial = Material.valueOf(matName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("无效的物品材质: " + matName + "，使用默认 GOLDEN_SHOVEL");
            claimMaterial = Material.GOLDEN_SHOVEL;
        }

        itemName = ChatColor.translateAlternateColorCodes('&',
                config.getString("claim-item.name", "&6&l免费领地券 &7(右键使用)"));

        itemLore.clear();
        for (String line : config.getStringList("claim-item.lore")) {
            itemLore.add(ChatColor.translateAlternateColorCodes('&', line));
        }

        consumeItem = config.getBoolean("claim-item.consume", true);
    }

    public String getMessage(String key) {
        String msg = plugin.getConfig().getString("messages." + key, "");
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    public String getPrefixedMessage(String key) {
        return getMessage("prefix") + getMessage(key);
    }

    public boolean isWorldAllowed(String worldName) {
        // 白名单模式
        if (!enabledWorlds.isEmpty()) {
            return enabledWorlds.contains(worldName);
        }
        // 黑名单模式
        return !disabledWorlds.contains(worldName);
    }

    // Getters
    public int getSizeX() { return sizeX; }
    public int getSizeY() { return sizeY; }
    public int getSizeZ() { return sizeZ; }
    public Material getClaimMaterial() { return claimMaterial; }
    public String getItemName() { return itemName; }
    public List<String> getItemLore() { return itemLore; }
    public boolean isConsumeItem() { return consumeItem; }
}
