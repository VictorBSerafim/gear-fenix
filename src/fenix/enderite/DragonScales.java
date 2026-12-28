package fenix.enderite;

import fenix.enderite.EnderiteItems.Part;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Gives one dragon scale to each player who hurt a dragon, once it dies. Who took part is kept in the dragon itself and
 * the scales not delivered yet in a file, so both survive a restart.
 */
final class DragonScales implements Listener {
    private static final long DELIVERY_TICKS = 40;
    /** Beds and respawn anchors do not say who set them off, so the closest player this near gets the credit. */
    private static final double EXPLOSION_RANGE = 12;

    private final Plugin plugin;
    private final EnderiteItems items;
    private final NamespacedKey fightersKey;
    private final File file;
    private final YamlConfiguration owed;

    DragonScales(Plugin plugin, EnderiteItems items) {
        this.plugin = plugin;
        this.items = items;
        fightersKey = new NamespacedKey(plugin, "fighters");
        file = new File(plugin.getDataFolder(), "escamas-a-entregar.yml");
        owed = YamlConfiguration.loadConfiguration(file);
    }

    void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::deliver, DELIVERY_TICKS, DELIVERY_TICKS);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon) || event.getFinalDamage() <= 0) {
            return;
        }
        Entity cause = event.getDamageSource().getCausingEntity();
        if (cause == null && event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            cause = closestPlayer(dragon);
        }
        if (cause instanceof Player player) {
            List<String> fighters = fighters(dragon);
            String id = player.getUniqueId().toString();
            if (!fighters.contains(id)) {
                fighters.add(id);
                dragon.getPersistentDataContainer().set(fightersKey, PersistentDataType.LIST.strings(), fighters);
            }
        }
    }

    private static Player closestPlayer(EnderDragon dragon) {
        Player closest = null;
        double best = EXPLOSION_RANGE * EXPLOSION_RANGE;
        for (Player player : dragon.getWorld().getPlayers()) {
            double distance = player.getLocation().distanceSquared(dragon.getLocation());
            if (distance < best) {
                best = distance;
                closest = player;
            }
        }
        return closest;
    }

    private List<String> fighters(EnderDragon dragon) {
        PersistentDataContainer data = dragon.getPersistentDataContainer();
        return new ArrayList<>(data.getOrDefault(fightersKey, PersistentDataType.LIST.strings(), List.of()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof EnderDragon dragon) {
            List<String> fighters = fighters(dragon);
            for (String id : fighters) {
                owed.set(id, owed.getInt(id) + 1);
            }
            if (!fighters.isEmpty()) {
                save();
            }
        }
    }

    /** Players who are away, dead or have no room get theirs as soon as they can carry it. */
    private void deliver() {
        for (String id : owed.getKeys(false)) {
            Player player = Bukkit.getPlayer(UUID.fromString(id));
            if (player == null || player.isDead()) {
                continue;
            }
            if (!player.getInventory().addItem(items.create(Part.SCALE, 1)).isEmpty()) {
                player.sendActionBar(Component.text("Libere um espaço no inventário para receber a Escama do Dragão.", EnderiteItems.COLOR));
                continue;
            }
            int left = owed.getInt(id) - 1;
            owed.set(id, left > 0 ? left : null);
            save();
            player.sendMessage(Component.text("Você ajudou a derrotar o dragão e recebeu uma Escama do Dragão!", EnderiteItems.COLOR));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 0.6f);
        }
    }

    private void save() {
        try {
            owed.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save " + file, e);
        }
    }
}
