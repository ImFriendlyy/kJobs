package vv0ta3fa9.plugin.kJobs.commands.subcommands;

import org.bukkit.entity.Player;
import vv0ta3fa9.plugin.kJobs.KJobs;

public class HelpCommand implements SubCommand {

    private final KJobs plugin;

    public HelpCommand(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        player.sendMessage(plugin.getMessageManager().get("help-header"));
        player.sendMessage(plugin.getMessageManager().get("help-salary"));
        player.sendMessage(plugin.getMessageManager().get("help-edit"));
        player.sendMessage(plugin.getMessageManager().get("help-zone"));
        player.sendMessage(plugin.getMessageManager().get("help-reload"));
    }
}
