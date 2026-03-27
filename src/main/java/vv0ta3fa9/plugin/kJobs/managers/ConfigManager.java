package vv0ta3fa9.plugin.kJobs.managers;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import vv0ta3fa9.plugin.kJobs.Jobs.JobType;
import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.utils.Color.Colorizer;
import vv0ta3fa9.plugin.kJobs.utils.Color.impl.LegacyAdvancedColorizer;
import vv0ta3fa9.plugin.kJobs.utils.Color.impl.LegacyColorizer;
import vv0ta3fa9.plugin.kJobs.utils.Color.impl.VanillaColorizer;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private final KJobs plugin;
    @Getter
    private FileConfiguration config;
    private File configFile;
    public Colorizer COLORIZER;

    public ConfigManager(KJobs plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        configFile = new File(plugin.getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            try {
                plugin.saveResource("config.yml", false);
            } catch (Exception e) {
                plugin.getLogger().warning("Не удалось сохранить config.yml: " + e.getMessage());
            }
        }
        if (configFile.exists()) {
            config = YamlConfiguration.loadConfiguration(configFile);
        }
    }

    public void reload() {
        if (configFile != null && configFile.exists()) {
            config = YamlConfiguration.loadConfiguration(configFile);
            setupColorizer();
        }
    }

    public boolean addJobLocation(String location, JobType jobType, String material) {
        if (config == null || configFile == null) return false;

        String key = jobType.name().toLowerCase() + ".locations";
        String entry = location + ":" + material;
        List<String> locations = new ArrayList<>(config.getStringList(key));
        if (locations.contains(entry)) return false;

        locations.add(entry);
        config.set(key, locations);
        try {
            config.save(configFile);
            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка сохранения конфига: " + e.getMessage());
            return false;
        }
    }

    public void setupColorizer() {
        String serializer = config != null ? config.getString("serializer", "LEGACY") : "LEGACY";
        COLORIZER = switch (serializer.toUpperCase()) {
            case "LEGACY_ADVANCED" -> new LegacyAdvancedColorizer(plugin);
            case "VANILLA" -> new VanillaColorizer(plugin);
            default -> new LegacyColorizer(plugin);
        };
    }

    public Map<Material, Material> getFarmerBlocks() {
        Map<Material, Material> result = new LinkedHashMap<>();
        if (config == null) return result;
        ConfigurationSection section = config.getConfigurationSection("farmer.blocks");
        if (section == null) return result;
        for (String key : section.getKeys(false)) {
            try {
                Material block = Material.valueOf(key.toUpperCase());
                Material drop = Material.valueOf(section.getString(key, key).toUpperCase());
                result.put(block, drop);
            } catch (IllegalArgumentException ignored) {}
        }
        return result;
    }

    public double getCropPrice(Material dropMaterial) {
        double defaultPrice = config != null ? config.getDouble("farmer.money", 10.0) : 10.0;
        if (config == null) return defaultPrice;
        return config.getDouble("farmer.crop-prices." + dropMaterial.name(), defaultPrice);
    }

    public int scanAndAddZone(Location pos1, Location pos2, JobType jobType) {
        if (jobType != JobType.FARMER) {
            plugin.getLogger().warning("scanAndAddZone: zone scanning is only supported for FARMER (got " + jobType + ")");
            return 0;
        }
        Map<Material, Material> jobBlocks = getFarmerBlocks();
        if (jobBlocks.isEmpty()) return 0;

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        String world = pos1.getWorld().getName();
        int count = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = pos1.getWorld().getBlockAt(x, y, z);
                    if (jobBlocks.containsKey(block.getType())) {
                        String location = world + ":" + x + ":" + y + ":" + z;
                        if (addJobLocation(location, jobType, block.getType().name())) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }
}

