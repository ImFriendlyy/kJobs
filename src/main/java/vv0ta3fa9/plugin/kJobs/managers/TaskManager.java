package vv0ta3fa9.plugin.kJobs.managers;

import org.bukkit.Location;
import org.bukkit.Material;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class TaskManager {

    private final KJobs plugin;

    public TaskManager(KJobs plugin) {
        this.plugin = plugin;
    }
    public void setBlockAfterDelay(Location location, Material material, long delayTicks) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            location.getBlock().setType(material);
        }, delayTicks);
    }

}
