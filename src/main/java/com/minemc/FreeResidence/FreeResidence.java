package com.minemc.FreeResidence;

import com.minemc.FreeResidence.commands.FreeResCommand;
import com.minemc.FreeResidence.listeners.ItemUseListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class FreeResidence extends JavaPlugin {

    private ConfigManager configManager;
    private PlayerDataManager playerDataManager;
    private ResidenceService residenceService;

    @Override
    public void onEnable() {
        // 初始化配置
        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.configManager.load();

        // 初始化玩家数据
        this.playerDataManager = new PlayerDataManager(this);

        // 初始化 Residence 服务
        this.residenceService = new ResidenceService();

        // 注册事件
        getServer().getPluginManager().registerEvents(new ItemUseListener(this), this);

        // 注册命令
        FreeResCommand command = new FreeResCommand(this);
        getCommand("freeres").setExecutor(command);
        getCommand("freeres").setTabCompleter(command);

        getLogger().info("FreeResidence v" + getPluginMeta().getVersion() + " 已启动！");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.save();
        }
        getLogger().info("FreeResidence 已卸载！");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public ResidenceService getResidenceService() {
        return residenceService;
    }
}
