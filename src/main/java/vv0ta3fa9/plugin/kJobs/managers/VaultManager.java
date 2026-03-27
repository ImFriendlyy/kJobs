package vv0ta3fa9.plugin.kJobs.managers;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.OfflinePlayer;

public class VaultManager {

    private final Economy economy;

    public VaultManager(Economy economy) {
        this.economy = economy;
    }

    public boolean depositPlayer(OfflinePlayer player, double amount) {
        EconomyResponse response = economy.depositPlayer(player, amount);
        return response.transactionSuccess();
    }
}

