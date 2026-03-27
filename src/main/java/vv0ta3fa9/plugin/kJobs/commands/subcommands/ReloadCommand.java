package vv0ta3fa9.plugin.kJobs.commands.subcommands;

import org.bukkit.entity.Player;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class ReloadCommand implements SubCommand {

    private final KJobs plugin;

    public ReloadCommand(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("kjobs.admin")) {
            player.sendMessage(plugin.getMessageManager().get("no-permission"));
            return;
        }
        plugin.getConfigManager().reload();
        plugin.getMessageManager().reload();
        player.sendMessage(plugin.getMessageManager().get("reload-success"));
    }
}
