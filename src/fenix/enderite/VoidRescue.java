package fenix.enderite;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

/** Brings a player with the whole Enderite armor back from the void to the last safe place they stood on. */
final class VoidRescue implements Listener {
    private static final long TRACK_TICKS = 20;

    private final Plugin plugin;
    private final EnderiteItems items;
    private final Duration cooldown;
    private final NamespacedKey lastRescueKey;
    private final Map<UUID, Location> safePlaces = new HashMap<>();

    VoidRescue(Plugin plugin, EnderiteItems items, Duration cooldown) {
        this.plugin = plugin;
        this.items = items;
        this.cooldown = cooldown;
        lastRescueKey = new NamespacedKey(plugin, "last_void_rescue");
    }

    void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::track, TRACK_TICKS, TRACK_TICKS);
    }

    private void track() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (hasWholeArmor(player) && isSafe(player.getLocation())) {
                safePlaces.put(player.getUniqueId(), player.getLocation());
            }
        }
    }

    private boolean hasWholeArmor(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (Gear gear : Gear.values()) {
            if (!gear.isArmor()) {
                continue;
            }
            String id = items.idOf(inventory.getItem(gear.slot));
            if (!gear.id().equals(id) && !(gear == Gear.CHESTPLATE && WingedChestplate.ID.equals(id))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSafe(Location place) {
        Block feet = place.getBlock();
        return feet.getRelative(BlockFace.DOWN).isSolid() && feet.isPassable() && !feet.isLiquid()
            && feet.getRelative(BlockFace.UP).isPassable();
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.VOID || !(event.getEntity() instanceof Player player)
            || !hasWholeArmor(player)) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = player.getPersistentDataContainer().get(lastRescueKey, PersistentDataType.LONG);
        if (last != null && now - last < cooldown.toMillis()) {
            return;
        }
        event.setCancelled(true);
        player.getPersistentDataContainer().set(lastRescueKey, PersistentDataType.LONG, now);
        // The game is still handling the damage, so the player moves on the next tick.
        Bukkit.getScheduler().runTask(plugin, () -> rescue(player));
    }

    private void rescue(Player player) {
        Location place = safePlaces.get(player.getUniqueId());
        if (place == null || !place.getWorld().equals(player.getWorld()) || !isSafe(place)) {
            Location respawn = player.getRespawnLocation();
            place = respawn != null ? respawn : Bukkit.getWorlds().getFirst().getSpawnLocation();
        }
        player.setVelocity(new Vector());
        player.setFallDistance(0);
        player.teleport(place);
        player.getWorld().playSound(place, Sound.ITEM_TOTEM_USE, 0.6f, 1.4f);
        player.getWorld().spawnParticle(Particle.PORTAL, place.clone().add(0, 1, 0), 80, 0.4, 0.8, 0.4);
        player.sendActionBar(Component.text("A Enderite salvou você do vazio. Ela volta a funcionar em "
            + cooldown.toMinutes() + " min.", EnderiteItems.COLOR));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        safePlaces.remove(event.getPlayer().getUniqueId());
    }
}
