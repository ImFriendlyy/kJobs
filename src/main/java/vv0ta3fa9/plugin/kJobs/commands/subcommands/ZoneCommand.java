package vv0ta3fa9.plugin.kJobs.commands.subcommands;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import vv0ta3fa9.plugin.kJobs.Jobs.JobType;
import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.utils.ZoneSelector;

public class ZoneCommand implements SubCommand {

    private final KJobs plugin;
    private final ZoneSelector zoneSelector = new ZoneSelector();

    public ZoneCommand(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("kjobs.admin")) {
            player.sendMessage(plugin.getMessageManager().get("no-permission"));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(plugin.getMessageManager().get("zone-usage"));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "pos1"     -> setPos(player, 1);
            case "pos2"     -> setPos(player, 2);
            case "complete" -> complete(player, args);
            default         -> player.sendMessage(plugin.getMessageManager().get("zone-usage"));
        }
    }

    private void setPos(Player player, int num) {
        Location loc = player.getLocation().getBlock().getLocation();
        String formatted = formatLoc(loc);
        if (num == 1) {
            zoneSelector.setPos1(player.getUniqueId(), loc);
            player.sendMessage(plugin.getMessageManager().get("zone-pos1-set")
                    .replace("{location}", formatted));
        } else {
            zoneSelector.setPos2(player.getUniqueId(), loc);
            player.sendMessage(plugin.getMessageManager().get("zone-pos2-set")
                    .replace("{location}", formatted));
        }
    }

    private void complete(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(plugin.getMessageManager().get("zone-usage"));
            return;
        }

        if (!zoneSelector.hasBothPositions(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageManager().get("zone-complete-no-pos"));
            return;
        }

        JobType jobType = switch (args[2].toLowerCase()) {
            case "farmer" -> JobType.FARMER;
            case "miner"  -> JobType.MINER;
            default -> null;
        };

        if (jobType == null) {
            player.sendMessage(plugin.getMessageManager().get("unknown-job").replace("{job}", args[2]));
            return;
        }

        Location pos1 = zoneSelector.getPos1(player.getUniqueId());
        Location pos2 = zoneSelector.getPos2(player.getUniqueId());

        if (!pos1.getWorld().equals(pos2.getWorld())) {
            player.sendMessage(plugin.getMessageManager().get("zone-different-worlds"));
            return;
        }

        int count = plugin.getConfigManager().scanAndAddZone(pos1, pos2, jobType);
        zoneSelector.clear(player.getUniqueId());
        player.sendMessage(plugin.getMessageManager().get("zone-complete-success")
                .replace("{count}", String.valueOf(count)));
    }

    private String formatLoc(Location loc) {
        return loc.getWorld().getName() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }
}
