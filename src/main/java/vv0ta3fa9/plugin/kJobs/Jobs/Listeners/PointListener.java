package vv0ta3fa9.plugin.kJobs.Jobs.Listeners;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import vv0ta3fa9.plugin.kJobs.Jobs.JobType;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class PointListener implements Listener {

    private final KJobs plugin;

    public PointListener(KJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        boolean farmerMode = plugin.getCommandsManager().isInPointModeFarmer(player);
        boolean minerMode = plugin.getCommandsManager().isInPointModeMiner(player);

        if (!farmerMode && !minerMode) return;

        Location loc = event.getClickedBlock().getLocation();
        String location = loc.getWorld().getName() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
        String material = event.getClickedBlock().getType().toString();

        JobType jobType = farmerMode ? JobType.FARMER : JobType.MINER;
        boolean added = plugin.getConfigManager().addJobLocation(location, jobType, material);
        player.getWorld().playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 0.5f);

        if (added) {
            player.sendMessage(plugin.getMessageManager().get("point-added").replace("{location}", location));
        } else {
            player.sendMessage(plugin.getMessageManager().get("point-exists").replace("{location}", location));
        }

        event.setCancelled(true);
    }
}
