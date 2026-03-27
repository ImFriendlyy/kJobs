package vv0ta3fa9.plugin.kJobs.Jobs.Listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class BlockProtectionListener implements Listener {

    private final KJobs plugin;

    public BlockProtectionListener(KJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("kjobs.admin")) return;

        Location loc = event.getBlock().getLocation();
        String locationKey = loc.getWorld().getName() + ":"
                + loc.getBlockX() + ":"
                + loc.getBlockY() + ":"
                + loc.getBlockZ();

        if (isJobLocation(locationKey)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("block-protected"));
        }
    }

    private boolean isJobLocation(String locationKey) {
        for (String entry : plugin.getConfigManager().getConfig().getStringList("farmer.locations")) {
            if (toLocationKey(entry).equals(locationKey)) return true;
        }
        for (String entry : plugin.getConfigManager().getConfig().getStringList("miner.locations")) {
            if (toLocationKey(entry).equals(locationKey)) return true;
        }
        return false;
    }

    private String toLocationKey(String entry) {
        int last = entry.lastIndexOf(':');
        return last > 0 ? entry.substring(0, last) : entry;
    }
}
