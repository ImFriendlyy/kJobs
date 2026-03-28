package vv0ta3fa9.plugin.kJobs.Jobs.Listeners;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import vv0ta3fa9.plugin.kJobs.KJobs;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class FarmerListener implements Listener {

    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float MIN_WALK_SPEED     = 0.05f;
    private static final Material BERRY_BUSH      = Material.SWEET_BERRY_BUSH;

    private final KJobs plugin;

    public FarmerListener(KJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Location blockLocation = block.getLocation();

        Map<Material, Material> blockToDrop = plugin.getConfigManager().getFarmerBlocks();
        if (!blockToDrop.containsKey(block.getType())) return;

        String locationKey = blockLocation.getWorld().getName() + ":"
                + blockLocation.getBlockX() + ":"
                + blockLocation.getBlockY() + ":"
                + blockLocation.getBlockZ() + ":" + block.getType();

        Set<String> registeredLocations = new HashSet<>(
                plugin.getConfigManager().getConfig().getStringList("farmer.locations"));
        if (!registeredLocations.contains(locationKey)) return;

        if (block.getType() == BERRY_BUSH) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("berry-rmc-only"));
            return;
        }

        event.setCancelled(false);

        if (block.getBlockData() instanceof Ageable ageable
                && ageable.getAge() < ageable.getMaximumAge()) {
            event.setCancelled(true);
            if (plugin.getConfigManager().getConfig().getBoolean("messages.farmer-not-mature"))
                player.sendMessage(plugin.getMessageManager().get("farmer-not-mature"));
            if (plugin.getConfigManager().getConfig().getBoolean("titles.no.enabled")) {
                player.sendTitle(
                        plugin.getConfigManager().COLORIZER.colorize(
                                plugin.getConfigManager().getConfig().getString("titles.no.text", "")),
                        plugin.getConfigManager().COLORIZER.colorize(
                                plugin.getConfigManager().getConfig().getString("titles.no.subtitle", ""))
                );
            }
            if (!plugin.getConfigManager().getConfig().getString("sounds.not-mature").isEmpty()) {
                player.getWorld().playSound(
                        player.getLocation(),
                        plugin.getConfigManager().getConfig().getString("sounds.not-mature"),
                        0.5f, 0.8f
                );
            }
            return;
        }

        Material dropMaterial = blockToDrop.getOrDefault(block.getType(), block.getType());

        if (player.getInventory().firstEmpty() == -1) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().get("farmer-inventory-full"));
            return;
        }

        event.setDropItems(false);
        event.setExpToDrop(0);

        spawnEffects(player, blockLocation);

        player.getInventory().addItem(new ItemStack(dropMaterial, 1));

        int total = plugin.getPlayerData().addFarmerItem(player.getUniqueId(), dropMaterial);
        applySpeedPenalty(player, total);
        sendFarmerActionBar(player, dropMaterial, total);

        if (plugin.getConfigManager().getConfig().getBoolean("messages.farmer-collected")) {
            player.sendMessage(plugin.getMessageManager().get("farmer-collected")
                    .replace("{item}", dropMaterial.name().replace('_', ' ').toLowerCase()));
        }

        long delay = plugin.getConfigManager().getConfig().getLong("farmer.restore-delay-ticks", 600L);
        plugin.getTaskManager().setBlockAfterDelay(blockLocation, block.getType(), delay);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBerryHarvest(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;

        Block block = event.getClickedBlock();
        if (block.getType() != BERRY_BUSH) return;

        Location blockLocation = block.getLocation();
        String locationKey = blockLocation.getWorld().getName() + ":"
                + blockLocation.getBlockX() + ":"
                + blockLocation.getBlockY() + ":"
                + blockLocation.getBlockZ() + ":SWEET_BERRY_BUSH";

        Set<String> registeredLocations = new HashSet<>(
                plugin.getConfigManager().getConfig().getStringList("farmer.locations"));
        if (!registeredLocations.contains(locationKey)) return;

        event.setCancelled(true);

        Player player = event.getPlayer();

        if (!(block.getBlockData() instanceof Ageable ageable)) return;

        if (ageable.getAge() < ageable.getMaximumAge()) {
            if (plugin.getConfigManager().getConfig().getBoolean("messages.farmer-not-mature"))
                player.sendMessage(plugin.getMessageManager().get("farmer-not-mature"));
            if (plugin.getConfigManager().getConfig().getBoolean("titles.no.enabled")) {
                player.sendTitle(
                        plugin.getConfigManager().COLORIZER.colorize(
                                plugin.getConfigManager().getConfig().getString("titles.no.text", "")),
                        plugin.getConfigManager().COLORIZER.colorize(
                                plugin.getConfigManager().getConfig().getString("titles.no.subtitle", ""))
                );
            }
            if (!plugin.getConfigManager().getConfig().getString("sounds.not-mature").isEmpty()) {
                player.getWorld().playSound(
                        player.getLocation(),
                        Objects.requireNonNull(
                                plugin.getConfigManager().getConfig().getString("sounds.not-mature")
                        ),
                        0.5f, 0.8f
                );
            }

            return;
        }

        Material dropMaterial = Material.SWEET_BERRIES;
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack(dropMaterial, 1));
        overflow.values().forEach(item -> player.getWorld().dropItemNaturally(blockLocation, item));
        
        Ageable newData = (Ageable) block.getBlockData();
        newData.setAge(1);
        block.setBlockData(newData);

        spawnEffects(player, blockLocation);

        if (overflow.isEmpty()) {
            int total = plugin.getPlayerData().addFarmerItem(player.getUniqueId(), dropMaterial);
            applySpeedPenalty(player, total);
            sendFarmerActionBar(player, dropMaterial, total);
            if (plugin.getConfigManager().getConfig().getBoolean("messages.farmer-collected")) {
                player.sendMessage(plugin.getMessageManager().get("farmer-collected")
                        .replace("{item}", dropMaterial.name().replace('_', ' ').toLowerCase()));
            }
        } else {
            player.sendMessage(plugin.getMessageManager().get("farmer-inventory-full"));
        }
    }

    private void sendFarmerActionBar(Player player, Material dropMaterial, int total) {
        String colorized = plugin.getMessageManager().get("farmer-actionbar")
                .replace("{item}", dropMaterial.name().replace('_', ' ').toLowerCase())
                .replace("{total}", String.valueOf(total))
                .replace("{value}", String.format("%.2f",
                        plugin.getConfigManager().getCropPrice(dropMaterial)));
        player.sendActionBar(LegacyComponentSerializer.legacySection().deserialize(colorized));
    }

    private void spawnEffects(Player player, Location blockLocation) {
        try {
            blockLocation.getWorld().spawnParticle(
                    Particle.valueOf(plugin.getConfigManager().getConfig().getString("effects.particle")),
                    blockLocation, 30, 0.5, 0.5, 0.5, 0.1
            );
        } catch (IllegalArgumentException ignored) {}

        if (!plugin.getConfigManager().getConfig().getString("sounds.pickup").isEmpty()) {
            player.getWorld().playSound(
                    player.getLocation(),
                    plugin.getConfigManager().getConfig().getString("sounds.pickup"),
                    0.5f, 0.8f
            );
        }
    }

    private void applySpeedPenalty(Player player, int totalItems) {
        double reductionPercent = plugin.getConfigManager().getConfig()
                .getDouble("farmer.speed-reduction-per-item", 2.0);
        double factor = 1.0 - (totalItems * reductionPercent / 100.0);
        float newSpeed = (float) Math.max(MIN_WALK_SPEED, DEFAULT_WALK_SPEED * factor);
        player.setWalkSpeed(newSpeed);
    }

    public static void resetSpeed(Player player) {
        player.setWalkSpeed(DEFAULT_WALK_SPEED);
    }
}
