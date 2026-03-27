package vv0ta3fa9.plugin.kJobs.Jobs;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerData {

    // All players are always farmers — no join/leave system.
    // We only track what each player has collected so the salary command can pay out.
    private final Map<UUID, Map<Material, Integer>> farmerCollectedItems = new HashMap<>();

    public int addFarmerItem(UUID playerUUID, Material material) {
        farmerCollectedItems.computeIfAbsent(playerUUID, k -> new HashMap<>())
                .merge(material, 1, Integer::sum);
        return getTotalFarmerItems(playerUUID);
    }

    public Map<Material, Integer> getFarmerItems(UUID playerUUID) {
        return farmerCollectedItems.getOrDefault(playerUUID, new HashMap<>());
    }

    public int getTotalFarmerItems(UUID playerUUID) {
        return farmerCollectedItems.getOrDefault(playerUUID, new HashMap<>())
                .values().stream().mapToInt(Integer::intValue).sum();
    }

    public void clearFarmerItems(UUID playerUUID) {
        farmerCollectedItems.remove(playerUUID);
    }
}
