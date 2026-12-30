package fenix.enderite;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import org.bukkit.Bukkit;
import org.bukkit.GameEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockReceiveGameEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffectType;

/** What the sculk coat does. Wardens and shriekers are left alone: only the sensors stop hearing the player. */
final class SculkEffects implements Listener {
    /** Drops of a mob appear on top of it. */
    private static final double DROP_DISTANCE = 2;

    private final EnderiteItems items;
    /** Drops that land without a sound. They leave the set along with the item in the world. */
    private final Set<Item> quietDrops = Collections.newSetFromMap(new WeakHashMap<>());
    private Location quietDeath;
    private int quietDeathTick;

    SculkEffects(EnderiteItems items) {
        this.items = items;
    }

    @EventHandler(ignoreCancelled = true)
    public void onVibration(BlockReceiveGameEvent event) {
        if (isSensor(event.getBlock()) && isMuffled(event.getEvent(), event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent event) {
        if (holdsTool(event.getPlayer())) {
            quietDrops.addAll(event.getItems());
        }
    }

    /** The game drops the items right after this event. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        if (isHitWithTool(event.getEntity())) {
            quietDeath = event.getEntity().getLocation();
            quietDeathTick = Bukkit.getCurrentTick();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (quietDeath != null && quietDeathTick == Bukkit.getCurrentTick() && event.getLocation().getWorld() == quietDeath.getWorld()
            && event.getLocation().distance(quietDeath) < DROP_DISTANCE) {
            quietDrops.add(event.getEntity());
        }
    }

    /** A step on the sensor itself reaches it by another way. */
    @EventHandler
    public void onStepOnSensor(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && isSensor(event.getClickedBlock()) && wears(event.getPlayer(), 1)) {
            event.setUseInteractedBlock(Event.Result.DENY);
        }
    }

    /** Wardens and shriekers give it to everyone around. */
    @EventHandler(ignoreCancelled = true)
    public void onEffect(EntityPotionEffectEvent event) {
        if (event.getCause() == EntityPotionEffectEvent.Cause.WARDEN && event.getNewEffect() != null
            && event.getModifiedType().equals(PotionEffectType.DARKNESS) && event.getEntity() instanceof Player player
            && wears(player, Gear.ARMOR.size())) {
            event.setCancelled(true);
        }
    }

    private static boolean isSensor(Block block) {
        return block.getType() == Material.SCULK_SENSOR || block.getType() == Material.CALIBRATED_SCULK_SENSOR;
    }

    private boolean isMuffled(GameEvent sound, Entity source) {
        if (sound.equals(GameEvent.STEP) || sound.equals(GameEvent.HIT_GROUND)) {
            return switch (source) {
                case Player player -> wears(player, 1);
                case Item item -> quietDrops.contains(item);
                case ExperienceOrb orb -> isFromTool(orb);
                case null, default -> false;
            };
        }
        if (sound.equals(GameEvent.BLOCK_DESTROY)) {
            return source instanceof Player player && holdsTool(player);
        }
        if (sound.equals(GameEvent.ENTITY_DAMAGE) || sound.equals(GameEvent.ENTITY_DIE)) {
            return source != null && isHitWithTool(source);
        }
        return false;
    }

    /** Orbs of broken blocks and killed mobs know the player who made them. */
    private boolean isFromTool(ExperienceOrb orb) {
        boolean earned = orb.getSpawnReason() == ExperienceOrb.SpawnReason.BLOCK_BREAK || orb.getSpawnReason() == ExperienceOrb.SpawnReason.ENTITY_DEATH;
        Player player = earned && orb.getTriggerEntityId() != null ? Bukkit.getPlayer(orb.getTriggerEntityId()) : null;
        return player != null && holdsTool(player);
    }

    private boolean isHitWithTool(Entity victim) {
        return victim.getLastDamageCause() instanceof EntityDamageByEntityEvent hit
            && (hit.getCause() == DamageCause.ENTITY_ATTACK || hit.getCause() == DamageCause.ENTITY_SWEEP_ATTACK)
            && hit.getDamager() instanceof Player player && holdsTool(player);
    }

    private boolean wears(Player player, int pieces) {
        return Plating.SCULK.countWorn(player.getInventory(), items) >= pieces;
    }

    private boolean holdsTool(Player player) {
        return Plating.SCULK.isOnTool(player.getInventory().getItemInMainHand(), items);
    }
}
