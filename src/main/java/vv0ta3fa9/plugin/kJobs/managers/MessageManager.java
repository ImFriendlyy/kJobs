package vv0ta3fa9.plugin.kJobs.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.io.File;

public class MessageManager {

    private final KJobs plugin;
    private FileConfiguration messages;

    public MessageManager(KJobs plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        load();
    }

    public String get(String key) {
        String raw = messages.getString(key, "&c[" + key + "]");
        return plugin.getConfigManager().COLORIZER.colorize(raw);
    }
}
