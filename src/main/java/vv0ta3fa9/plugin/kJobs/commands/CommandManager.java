package vv0ta3fa9.plugin.kJobs.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.commands.subcommands.*;

import java.util.Arrays;
import java.util.List;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final KJobs plugin;
    private final EditCommand editCommand;
    private final SalaryCommand salaryCommand;
    private final ReloadCommand reloadCommand;
    private final HelpCommand helpCommand;
    private final ZoneCommand zoneCommand;

    public CommandManager(KJobs plugin) {
        this.plugin = plugin;
        this.editCommand   = new EditCommand(plugin);
        this.salaryCommand = new SalaryCommand(plugin);
        this.reloadCommand = new ReloadCommand(plugin);
        this.helpCommand   = new HelpCommand(plugin);
        this.zoneCommand   = new ZoneCommand(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getMessageManager().get("player-only"));
            return true;
        }

        if (args.length == 0) {
            helpCommand.execute(player, args);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "salary" -> salaryCommand.execute(player, args);
            case "edit"   -> editCommand.execute(player, args);
            case "reload" -> reloadCommand.execute(player, args);
            case "help"   -> helpCommand.execute(player, args);
            case "zone"   -> zoneCommand.execute(player, args);
            default       -> player.sendMessage(plugin.getMessageManager().get("unknown-command"));
        }

        return true;
    }

    public boolean isInPointModeFarmer(Player player) {
        return editCommand.isInPointModeFarmer(player);
    }

    public boolean isInPointModeMiner(Player player) {
        return editCommand.isInPointModeMiner(player);
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("help", "salary", "edit", "reload", "zone");
        }

        if (args.length == 2) {
            return switch (args[0].toLowerCase()) {
                case "edit" -> Arrays.asList("farmer", "miner");
                case "zone" -> Arrays.asList("pos1", "pos2", "complete");
                default     -> List.of();
            };
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("zone")
                && args[1].equalsIgnoreCase("complete")) {
            return Arrays.asList("farmer", "miner");
        }

        return List.of();
    }
}
