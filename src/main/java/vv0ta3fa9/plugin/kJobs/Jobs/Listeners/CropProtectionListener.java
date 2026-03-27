package vv0ta3fa9.plugin.kJobs.Jobs.Listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class CropProtectionListener implements Listener {

    private final KJobs plugin;

    public CropProtectionListener(KJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        Material type = event.getItemDrop().getItemStack().getType();
        if (hasFarmedOf(player, type)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("crop-locked"));
        }
    }
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        InventoryType topType = event.getView().getTopInventory().getType();
        if (topType == InventoryType.CRAFTING) return;

        ItemStack current = event.getCurrentItem();
        if (current != null && current.getType() != Material.AIR
                && hasFarmedOf(player, current.getType())) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("crop-locked"));
            return;
        }

        ItemStack cursor = event.getCursor();
        if (cursor != null && cursor.getType() != Material.AIR
                && hasFarmedOf(player, cursor.getType())) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("crop-locked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        InventoryType topType = event.getView().getTopInventory().getType();
        if (topType == InventoryType.CRAFTING) return;

        Material type = event.getOldCursor().getType();
        if (type != Material.AIR && hasFarmedOf(player, type)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("crop-locked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEat(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Material type = event.getItem().getType();
        if (hasFarmedOf(player, type)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("crop-locked"));
        }
    }

    private boolean hasFarmedOf(Player player, Material material) {
        return plugin.getPlayerData().getFarmerItems(player.getUniqueId())
                .getOrDefault(material, 0) > 0;
    }
}
