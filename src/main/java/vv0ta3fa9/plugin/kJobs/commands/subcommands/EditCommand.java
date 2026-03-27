package vv0ta3fa9.plugin.kJobs.commands.subcommands;

import org.bukkit.entity.Player;
import vv0ta3fa9.plugin.kJobs.Jobs.JobType;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EditCommand implements SubCommand {

    private final KJobs plugin;
    private final Set<UUID> pointModePlayersFarmer = new HashSet<>();
    private final Set<UUID> pointModePlayersMiner = new HashSet<>();

    public EditCommand(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("kjobs.admin")) {
            player.sendMessage(plugin.getMessageManager().get("no-permission"));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(plugin.getMessageManager().get("edit-usage"));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "farmer" -> toggle(player, JobType.FARMER);
            case "miner"  -> toggle(player, JobType.MINER);
            default       -> player.sendMessage(
                    plugin.getMessageManager().get("unknown-job").replace("{job}", args[1]));
        }
    }

    private void toggle(Player player, JobType jobType) {
        UUID uuid = player.getUniqueId();
        Set<UUID> set = jobType == JobType.FARMER ? pointModePlayersFarmer : pointModePlayersMiner;

        if (set.contains(uuid)) {
            set.remove(uuid);
            player.sendMessage(plugin.getMessageManager().get("edit-mode-off"));
        } else {
            set.add(uuid);
            player.sendMessage(plugin.getMessageManager().get("edit-mode-on"));
            player.sendMessage(plugin.getMessageManager().get("edit-mode-hint"));
        }
    }

    public boolean isInPointModeFarmer(Player player) {
        return pointModePlayersFarmer.contains(player.getUniqueId());
    }

    public boolean isInPointModeMiner(Player player) {
        return pointModePlayersMiner.contains(player.getUniqueId());
    }
}
