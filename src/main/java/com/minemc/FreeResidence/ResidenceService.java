package com.minemc.FreeResidence;

import com.bekvon.bukkit.residence.Residence;
import com.bekvon.bukkit.residence.api.ResidenceInterface;
import com.bekvon.bukkit.residence.api.ResidencePlayerInterface;
import com.bekvon.bukkit.residence.containers.ResidencePlayer;
import com.bekvon.bukkit.residence.protection.ClaimedResidence;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class ResidenceService {

    private final Residence residence;
    private ResidenceInterface residenceAPI;
    private ResidencePlayerInterface playerAPI;

    public ResidenceService() {
        this.residence = (Residence) Bukkit.getPluginManager().getPlugin("Residence");
        if (isAvailable()) {
            this.residenceAPI = residence.getResidenceManagerAPI();
            this.playerAPI = residence.getPlayerManagerAPI();
        }
    }

    public boolean isAvailable() {
        return residence != null && residence.isEnabled();
    }

    /**
     * 获取玩家当前拥有的领地数量
     */
    public int getResidenceCount(Player player) {
        if (!isAvailable() || playerAPI == null) return 0;
        try {
            return playerAPI.getResidenceList(player.getName()).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * 获取玩家最大可拥有领地数量
     */
    public int getMaxResidences(Player player) {
        if (!isAvailable() || playerAPI == null) return 0;
        try {
            ResidencePlayer rPlayer = playerAPI.getResidencePlayer(player.getName());
            return rPlayer.getMaxRes();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * 检查玩家是否已达到领地上限
     */
    public boolean isAtLimit(Player player) {
        if (!isAvailable()) return true;
        int current = getResidenceCount(player);
        int max = getMaxResidences(player);
        return current >= max;
    }

    /**
     * 创建领地
     * @return 成功返回 true，失败返回 false
     */
    public boolean createResidence(Player player, String resName, Location loc1, Location loc2) {
        if (!isAvailable() || residenceAPI == null) return false;

        try {
            // 确保 loc1 是最小坐标，loc2 是最大坐标
            Location min = new Location(loc1.getWorld(),
                    Math.min(loc1.getX(), loc2.getX()),
                    Math.min(loc1.getY(), loc2.getY()),
                    Math.min(loc1.getZ(), loc2.getZ()));
            Location max = new Location(loc2.getWorld(),
                    Math.max(loc1.getX(), loc2.getX()),
                    Math.max(loc1.getY(), loc2.getY()),
                    Math.max(loc1.getZ(), loc2.getZ()));

            // 使用 Residence API: addResidence(Player, String resName, Location loc1, Location loc2, boolean resadmin)
            return residenceAPI.addResidence(player, resName, min, max, false);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 检查指定名称的领地是否已存在
     */
    public boolean residenceExists(String name) {
        if (!isAvailable() || residenceAPI == null) return false;
        try {
            return residenceAPI.getByName(name) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 根据名称获取领地
     */
    public ClaimedResidence getResidence(String name) {
        if (!isAvailable() || residenceAPI == null) return null;
        try {
            return residenceAPI.getByName(name);
        } catch (Exception e) {
            return null;
        }
    }
}
