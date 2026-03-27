package vv0ta3fa9.plugin.kJobs;

import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import vv0ta3fa9.plugin.kJobs.Jobs.PlayerData;
import vv0ta3fa9.plugin.kJobs.commands.CommandManager;
import vv0ta3fa9.plugin.kJobs.database.DatabaseManager;
import vv0ta3fa9.plugin.kJobs.managers.ConfigManager;
import vv0ta3fa9.plugin.kJobs.managers.MessageManager;
import vv0ta3fa9.plugin.kJobs.managers.SalaryService;
import vv0ta3fa9.plugin.kJobs.managers.TaskManager;
import vv0ta3fa9.plugin.kJobs.managers.VaultManager;
import vv0ta3fa9.plugin.kJobs.utils.Color.impl.Utils;

@Getter(AccessLevel.PUBLIC)
public class KJobs extends JavaPlugin {

    private final PlayerData playerData = new PlayerData();
    ConfigManager configManager;
    MessageManager messageManager;
    CommandManager commandsManager;
    TaskManager taskManager;
    VaultManager vaultManager;
    Utils utils;
    DatabaseManager databaseManager;
    SalaryService salaryService;

    private KJobsService service;

    @Override
    public void onEnable() {
        service = new KJobsService(this);
        service.enable();
    }

    @Override
    public void onDisable() {
        service.disable();
    }
}
