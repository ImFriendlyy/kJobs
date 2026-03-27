package vv0ta3fa9.plugin.kJobs.commands.subcommands;

import org.bukkit.entity.Player;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.util.UUID;

public class SalaryCommand implements SubCommand {

    private final KJobs plugin;

    public SalaryCommand(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("kjobs.use")) {
            player.sendMessage(plugin.getMessageManager().get("no-permission"));
            return;
        }

        UUID uuid = player.getUniqueId();

        if (plugin.getPlayerData().getFarmerItems(uuid).isEmpty()) {
            player.sendMessage(plugin.getMessageManager().get("salary-nothing-collected"));

            if (plugin.getConfigManager().getConfig().getBoolean("titles.no-crops.enabled", true)) {
                String text = plugin.getConfigManager().getConfig()
                        .getString("titles.no-crops.text", "&cУ вас нет урожая для сдачи!");
                String sub = plugin.getConfigManager().getConfig()
                        .getString("titles.no-crops.subtitle", "");
                player.sendTitle(
                        plugin.getConfigManager().COLORIZER.colorize(text),
                        plugin.getConfigManager().COLORIZER.colorize(sub)
                );
            }
            return;
        }

        plugin.getSalaryService().payFarmerSalary(player);
    }
}
