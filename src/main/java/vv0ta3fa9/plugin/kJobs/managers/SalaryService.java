package vv0ta3fa9.plugin.kJobs.managers;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vv0ta3fa9.plugin.kJobs.Jobs.Listeners.FarmerListener;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.util.Map;
import java.util.UUID;

public class SalaryService {

    private final KJobs plugin;

    public SalaryService(KJobs plugin) {
        this.plugin = plugin;
    }

    public void payFarmerSalary(Player player) {
        UUID uuid = player.getUniqueId();

        Map<Material, Integer> items = plugin.getPlayerData().getFarmerItems(uuid);
        if (items.isEmpty()) {
            player.sendMessage(plugin.getMessageManager().get("salary-nothing-collected"));
            return;
        }

        // Compute per-crop salary and remove items from inventory.
        double salary = 0;
        int paid = 0;
        for (Map.Entry<Material, Integer> entry : items.entrySet()) {
            int removed = removeFromInventory(player, entry.getKey(), entry.getValue());
            paid += removed;
            salary += removed * plugin.getConfigManager().getCropPrice(entry.getKey());
        }

        plugin.getPlayerData().clearFarmerItems(uuid);
        FarmerListener.resetSpeed(player);

        if (paid == 0) {
            player.sendMessage(plugin.getMessageManager().get("salary-no-items"));
            return;
        }

        boolean success = pay(player, salary);

        if (success) {
            if (plugin.getDatabaseManager() != null) {
                final double finalSalary = salary;
                plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                    try {
                        plugin.getDatabaseManager().addEarnings(uuid, "farmer", finalSalary);
                    } catch (Exception e) {
                        plugin.getLogger().severe("Ошибка записи заработка в БД: " + e.getMessage());
                    }
                });
            }

            String moneyStr = String.format("%.2f", salary);

            player.sendMessage(plugin.getMessageManager().get("salary-success")
                    .replace("{count}", String.valueOf(paid))
                    .replace("{money}", moneyStr));

            if (plugin.getConfigManager().getConfig().getBoolean("titles.salary.enabled")) {
                String text = plugin.getConfigManager().getConfig()
                        .getString("titles.salary.text", "")
                        .replace("%amount%", moneyStr)
                        .replace("%money%", moneyStr);
                String sub = plugin.getConfigManager().getConfig()
                        .getString("titles.salary.subtitle", "")
                        .replace("%amount%", moneyStr)
                        .replace("%money%", moneyStr);
                player.sendTitle(
                        plugin.getConfigManager().COLORIZER.colorize(text),
                        plugin.getConfigManager().COLORIZER.colorize(sub)
                );

                if (plugin.getConfigManager().getConfig().getBoolean("effects.enabled")) {
                    String soundName = plugin.getConfigManager().getConfig()
                            .getString("effects.sound", "ENTITY_EXPERIENCE_ORB_PICKUP");
                    try {
                        player.getWorld().playSound(player.getLocation(),
                                Sound.valueOf(soundName), 0.5f, 0.5f);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        } else {
            player.sendMessage(plugin.getMessageManager().get("salary-fail"));
        }
    }

    private boolean pay(Player player, double amount) {
        String option = plugin.getConfigManager().getConfig()
                .getString("give-option", "VAULT").toUpperCase();

        if ("VAULT".equals(option)) {
            if (plugin.getVaultManager() == null) {
                plugin.getLogger().severe("Vault не подключён!");
                return false;
            }
            return plugin.getVaultManager().depositPlayer(player, amount);
        }

        if ("COMMAND".equals(option)) {
            String cmd = plugin.getConfigManager().getConfig()
                    .getString("give-cmd", "eco give %player% %count%")
                    .replace("%player%", player.getName())
                    .replace("%count%", String.format("%.2f", amount));
            plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), cmd);
            return true;
        }

        return false;
    }

    private int removeFromInventory(Player player, Material material, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() != material) continue;
            int inSlot = stack.getAmount();
            if (inSlot <= remaining) {
                remaining -= inSlot;
                contents[i] = null;
            } else {
                stack.setAmount(inSlot - remaining);
                remaining = 0;
            }
        }
        player.getInventory().setContents(contents);
        return amount - remaining;
    }
}
