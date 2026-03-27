package vv0ta3fa9.plugin.kJobs.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.util.UUID;

public class KJobsExpansion extends PlaceholderExpansion {

    private final KJobs plugin;

    public KJobsExpansion(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "kjob";
    }

    @Override
    public @NotNull String getAuthor() {
        return "vv0ta3fa9";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";

        UUID uuid = player.getUniqueId();

        return switch (params.toLowerCase()) {
            case "job"    -> plugin.getConfigManager().getConfig().getString("job-name.farmer", "Фермер");
            case "jobnow" -> "true";
            case "earned_farmer" -> {
                if (plugin.getDatabaseManager() == null) yield "0";
                yield String.format("%.2f", plugin.getDatabaseManager().getEarnings(uuid, "farmer"));
            }
            case "earned_miner" -> {
                if (plugin.getDatabaseManager() == null) yield "0";
                yield String.format("%.2f", plugin.getDatabaseManager().getEarnings(uuid, "miner"));
            }
            case "earned_total" -> {
                if (plugin.getDatabaseManager() == null) yield "0";
                yield String.format("%.2f", plugin.getDatabaseManager().getTotalEarnings(uuid));
            }
            default -> null;
        };
    }
}
