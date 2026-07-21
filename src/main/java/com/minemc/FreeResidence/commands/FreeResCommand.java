package com.minemc.FreeResidence.commands;

import com.minemc.FreeResidence.FreeResidence;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FreeResCommand implements CommandExecutor, TabCompleter {

    private final FreeResidence plugin;
    private final NamespacedKey claimKey;

    public FreeResCommand(FreeResidence plugin) {
        this.plugin = plugin;
        this.claimKey = new NamespacedKey(plugin, "free_claim_item");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 0) {
            // 玩家直接使用 /freeres 领取领地
            if (!(sender instanceof Player player)) {
                sender.sendMessage("§c该命令只能由玩家执行！用法: /freeres give <玩家> 或 /freeres reload");
                return true;
            }
            return handleClaim(player);
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "give" -> {
                if (!sender.hasPermission("freeresidence.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getPrefixedMessage("no-permission"));
                    return true;
                }

                Player target;
                if (args.length >= 2) {
                    target = Bukkit.getPlayer(args[1]);
                    if (target == null) {
                        String msg = plugin.getConfigManager().getPrefixedMessage("player-not-found")
                                .replace("{player}", args[1]);
                        sender.sendMessage(msg);
                        return true;
                    }
                } else {
                    // /freeres give (给自己)
                    if (!(sender instanceof Player player)) {
                        sender.sendMessage("§c用法: /freeres give <玩家>");
                        return true;
                    }
                    target = player;
                }

                giveClaimItem(target);
                String msg = plugin.getConfigManager().getPrefixedMessage("item-given")
                        .replace("{player}", target.getName());
                sender.sendMessage(msg);
            }

            case "reload" -> {
                if (!sender.hasPermission("freeresidence.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getPrefixedMessage("no-permission"));
                    return true;
                }
                plugin.getConfigManager().load();
                sender.sendMessage(plugin.getConfigManager().getPrefixedMessage("config-reloaded"));
            }

            // 隐藏命令：重置玩家数据
            case "reset" -> {
                if (!sender.hasPermission("freeresidence.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getPrefixedMessage("no-permission"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§c用法: /freeres reset <玩家名>");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    // 尝试通过离线玩家
                    UUID offlineUuid = Bukkit.getOfflinePlayer(args[1]).getUniqueId();
                    plugin.getPlayerDataManager().resetPlayer(offlineUuid);
                } else {
                    plugin.getPlayerDataManager().resetPlayer(target.getUniqueId());
                }
                sender.sendMessage("§a已重置玩家 " + args[1] + " 的免费领地状态！");
            }

            default -> {
                sender.sendMessage("§c未知参数！用法: /freeres [give <玩家>|reload]");
            }
        }

        return true;
    }

    /**
     * 给玩家发放免费领地券
     */
    public void giveClaimItem(Player player) {
        ItemStack item = new ItemStack(plugin.getConfigManager().getClaimMaterial());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(plugin.getConfigManager().getItemName());
            meta.setLore(plugin.getConfigManager().getItemLore());

            // 使用 PersistentDataContainer 标记此物品
            meta.getPersistentDataContainer().set(claimKey, PersistentDataType.BOOLEAN, true);

            item.setItemMeta(meta);
        }

        // 尝试放入背包，满了则丢在地上
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        } else {
            player.getInventory().addItem(item);
        }

        String msg = plugin.getConfigManager().getPrefixedMessage("item-received")
                .replace("{item}", plugin.getConfigManager().getItemName());
        player.sendMessage(msg);
    }

    /**
     * 处理玩家领取领地
     */
    private boolean handleClaim(Player player) {
        // 检查权限
        if (!player.hasPermission("freeresidence.use")) {
            player.sendMessage(plugin.getConfigManager().getPrefixedMessage("no-permission"));
            return true;
        }

        // 委托给 ClaimManager 执行
        return com.minemc.FreeResidence.ClaimManager.processClaim(plugin, player, false);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>(Arrays.asList("give", "reload"));
            if (sender.hasPermission("freeresidence.admin")) {
                completions.add("reset");
            }
            return completions.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give") && sender.hasPermission("freeresidence.admin")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("reset") && sender.hasPermission("freeresidence.admin")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
