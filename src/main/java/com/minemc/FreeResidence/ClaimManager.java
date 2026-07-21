package com.minemc.FreeResidence;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * 核心领地领取逻辑
 */
public final class ClaimManager {

    private ClaimManager() {
        // 工具类，不允许实例化
    }

    /**
     * 处理玩家的免费领地申请
     *
     * @param plugin   插件实例
     * @param player   玩家
     * @param fromItem 是否通过物品触发 (false = 通过命令触发)
     * @return true 表示领取成功
     */
    public static boolean processClaim(FreeResidence plugin, Player player, boolean fromItem) {
        ConfigManager config = plugin.getConfigManager();
        PlayerDataManager data = plugin.getPlayerDataManager();
        ResidenceService resService = plugin.getResidenceService();

        // 1. 检查 Residence 是否可用
        if (!resService.isAvailable()) {
            player.sendMessage(config.getPrefixedMessage("claim-failed"));
            return false;
        }

        // 2. 检查玩家是否已经领取过
        if (data.hasClaimed(player.getUniqueId())) {
            player.sendMessage(config.getPrefixedMessage("already-claimed"));
            return false;
        }

        // 3. 检查世界是否允许
        String worldName = player.getWorld().getName();
        if (!config.isWorldAllowed(worldName)) {
            player.sendMessage(config.getPrefixedMessage("world-disabled"));
            return false;
        }

        // 4. 检查领地数量是否已达上限
        if (resService.isAtLimit(player)) {
            player.sendMessage(config.getPrefixedMessage("residence-limit-reached"));
            return false; // 物品不会被消耗，因为返回 false
        }

        // 5. 使用玩家名作为领地名称
        String resName = player.getName();

        // 检查是否已存在同名领地（玩家名被占用时加序号）
        if (resService.residenceExists(resName)) {
            int i = 1;
            while (resService.residenceExists(resName + "_" + i)) {
                i++;
            }
            resName = resName + "_" + i;
        }

        // 6. 计算领地范围 (以玩家位置为底面中心)
        int halfX = config.getSizeX() / 2;
        int halfZ = config.getSizeZ() / 2;

        Location center = player.getLocation();
        Location loc1 = new Location(center.getWorld(),
                center.getBlockX() - halfX,
                center.getBlockY(),
                center.getBlockZ() - halfZ);
        Location loc2 = new Location(center.getWorld(),
                center.getBlockX() + halfX - 1 + (config.getSizeX() % 2),
                center.getBlockY() + config.getSizeY() - 1,
                center.getBlockZ() + halfZ - 1 + (config.getSizeZ() % 2));

        // 7. 调用 Residence API 创建领地
        boolean created = resService.createResidence(player, resName, loc1, loc2);

        if (created) {
            // 成功！
            data.setClaimed(player.getUniqueId());
            String msg = config.getPrefixedMessage("claim-success")
                    .replace("{name}", resName)
                    .replace("{size}", config.getSizeX() + "x" + config.getSizeY() + "x" + config.getSizeZ());
            player.sendMessage(msg);
            return true;
        } else {
            // 失败（可能与已有领地重叠、空间有其他问题等）
            player.sendMessage(config.getPrefixedMessage("claim-failed"));
            return false;
        }
    }
}
