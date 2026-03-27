package vv0ta3fa9.plugin.kJobs;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import vv0ta3fa9.plugin.kJobs.Jobs.Listeners.BlockProtectionListener;
import vv0ta3fa9.plugin.kJobs.Jobs.Listeners.CropProtectionListener;
import vv0ta3fa9.plugin.kJobs.Jobs.Listeners.FarmerListener;
import vv0ta3fa9.plugin.kJobs.Jobs.Listeners.PointListener;
import vv0ta3fa9.plugin.kJobs.commands.CommandManager;
import vv0ta3fa9.plugin.kJobs.database.impl.MySQLDatabaseManager;
import vv0ta3fa9.plugin.kJobs.database.impl.SQLiteDatabaseManager;
import vv0ta3fa9.plugin.kJobs.managers.ConfigManager;
import vv0ta3fa9.plugin.kJobs.managers.MessageManager;
import vv0ta3fa9.plugin.kJobs.managers.SalaryService;
import vv0ta3fa9.plugin.kJobs.managers.TaskManager;
import vv0ta3fa9.plugin.kJobs.managers.VaultManager;
import vv0ta3fa9.plugin.kJobs.placeholders.KJobsExpansion;
import vv0ta3fa9.plugin.kJobs.utils.Color.impl.Utils;

public class KJobsService {

    private final KJobs plugin;

    public KJobsService(KJobs plugin) {
        this.plugin = plugin;
    }

    public void enable() {
        plugin.configManager = new ConfigManager(plugin);
        plugin.configManager.setupColorizer();
        plugin.messageManager = new MessageManager(plugin);
        plugin.utils = new Utils();
        plugin.commandsManager = new CommandManager(plugin);
        plugin.taskManager = new TaskManager(plugin);
        plugin.salaryService = new SalaryService(plugin);

        plugin.getCommand("jobs").setExecutor(plugin.commandsManager);
        plugin.getCommand("jobs").setTabCompleter(plugin.commandsManager);

        plugin.getServer().getPluginManager().registerEvents(new PointListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new FarmerListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BlockProtectionListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new CropProtectionListener(plugin), plugin);

        setupVault();
        setupDatabase();
        setupPlaceholders();
    }

    public void disable() {
        if (plugin.databaseManager != null) {
            plugin.databaseManager.disconnect();
        }
    }

    private void setupVault() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) return;
        RegisteredServiceProvider<Economy> rsp =
                plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) plugin.vaultManager = new VaultManager(rsp.getProvider());
    }

    private void setupDatabase() {
        String dbType = plugin.configManager.getConfig().getString("database.type", "SQLITE").toUpperCase();
        plugin.databaseManager = "MYSQL".equals(dbType)
                ? new MySQLDatabaseManager(plugin)
                : new SQLiteDatabaseManager(plugin);
        try {
            plugin.databaseManager.connect();
        } catch (Exception e) {
            plugin.getLogger().severe("Не удалось подключиться к базе данных: " + e.getMessage());
            plugin.databaseManager = null;
        }
    }

    private void setupPlaceholders() {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) return;
        new KJobsExpansion(plugin).register();
        plugin.getLogger().info("PlaceholderAPI найден — плейсхолдеры зарегистрированы.");
    }
}
