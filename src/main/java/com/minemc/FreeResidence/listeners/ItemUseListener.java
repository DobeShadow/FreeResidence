package com.minemc.FreeResidence.listeners;

import com.minemc.FreeResidence.ClaimManager;
import com.minemc.FreeResidence.FreeResidence;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class ItemUseListener implements Listener {

    private final FreeResidence plugin;
    private final NamespacedKey claimKey;

    public ItemUseListener(FreeResidence plugin) {
        this.plugin = plugin;
        this.claimKey = new NamespacedKey(plugin, "free_claim_item");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // 只处理主手，避免触发两次
        if (event.getHand() != EquipmentSlot.HAND) return;

        // 只处理右键点击
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
                event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        // 检查物品是否为空
        if (item == null || item.getType() == Material.AIR) return;

        // 检查是否有我们的标记
        if (!isClaimItem(item)) return;

        // 取消事件，防止原物品的功能（如铲子犁地）
        event.setCancelled(true);

        // 执行领地领取
        boolean success = ClaimManager.processClaim(plugin, player, true);

        // 成功且需要消耗物品
        if (success && plugin.getConfigManager().isConsumeItem()) {
            int amount = item.getAmount();
            if (amount > 1) {
                item.setAmount(amount - 1);
            } else {
                player.getInventory().setItemInMainHand(null);
            }
        }
    }

    /**
     * 检查物品是否为免费领地券
     */
    private boolean isClaimItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;

        // 先检查材质
        if (item.getType() != plugin.getConfigManager().getClaimMaterial()) return false;

        // 再检查 PersistentDataContainer 标记
        var meta = item.getItemMeta();
        if (meta == null) return false;

        return meta.getPersistentDataContainer().has(claimKey, PersistentDataType.BOOLEAN);
    }
}
