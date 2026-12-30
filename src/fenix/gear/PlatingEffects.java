package fenix.gear;

import com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent;
import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.Map;
import java.util.WeakHashMap;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.block.Crafter;
import org.bukkit.craftbukkit.entity.CraftPiglin;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.potion.PotionEffectType;

/** What the gold and diamond coats do, and what no coat allows. Everything here answers to events; nothing runs on a timer. */
@SuppressWarnings("UnstableApiUsage")
final class PlatingEffects implements Listener {
    /** Piglins see players up to this far. */
    private static final double PIGLIN_SIGHT = 16;

    /** The cost set for a player's anvil, and when. */
    private record Discount(int tick, int cost) {
    }

    private final EnderiteItems items;
    private final int anvilDiscount;
    private final Map<Player, Discount> discounts = new WeakHashMap<>();

    PlatingEffects(EnderiteItems items, int anvilDiscount) {
        if (anvilDiscount < 0 || anvilDiscount > 100) {
            throw new IllegalArgumentException("the anvil discount must be between 0 and 100");
        }
        this.items = items;
        this.anvilDiscount = anvilDiscount;
    }

    // Gold armor

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPiglinTarget(EntityTargetLivingEntityEvent event) {
        if (event.getEntity() instanceof Piglin piglin && event.getTarget() instanceof Player player
            && !isProvoked(piglin, player) && wears(player, Plating.GOLD)) {
            event.setCancelled(true);
        }
    }

    /** Opened chests, broken gold and hits leave a grudge, which gold armor does not take away in the game either. */
    private static boolean isProvoked(Piglin piglin, Player player) {
        return player.getUniqueId().equals(piglin.getMemory(MemoryKey.ANGRY_AT))
            || Boolean.TRUE.equals(piglin.getMemory(MemoryKey.UNIVERSAL_ANGER));
    }

    /** As with real gold, a piglin already after the player gives up once a piece is put on. */
    @EventHandler
    public void onArmorChange(PlayerArmorChangeEvent event) {
        if (items.platingOf(event.getNewItem()) != Plating.GOLD || items.platingOf(event.getOldItem()) == Plating.GOLD) {
            return;
        }
        Player player = event.getPlayer();
        for (Piglin piglin : player.getWorld().getNearbyEntitiesByType(Piglin.class, player.getLocation(), PIGLIN_SIGHT)) {
            if (player.equals(piglin.getTarget()) && !isProvoked(piglin, player)) {
                // Bukkit's setTarget does not reach mobs that keep their target in their memories.
                ((CraftPiglin) piglin).getHandle().getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
        }
    }

    // Diamond armor

    /** Only about being looked at. An Enderman that was hit goes after the player by other means. */
    @EventHandler(ignoreCancelled = true)
    public void onStare(EndermanAttackPlayerEvent event) {
        if (wears(event.getPlayer(), Plating.DIAMOND)) {
            event.setCancelled(true);
        }
    }

    /** In the game, shulker bullets are the only attack that gives levitation. */
    @EventHandler(ignoreCancelled = true)
    public void onEffect(EntityPotionEffectEvent event) {
        if (event.getCause() == EntityPotionEffectEvent.Cause.ATTACK && event.getNewEffect() != null
            && event.getModifiedType().equals(PotionEffectType.LEVITATION) && event.getEntity() instanceof Player player
            && Plating.DIAMOND.countWorn(player.getInventory(), items) == Gear.ARMOR.size()) {
            event.setCancelled(true);
        }
    }

    private boolean wears(Player player, Plating plating) {
        return plating.countWorn(player.getInventory(), items) > 0;
    }

    // Gold weapons and tools

    /** The game may call this twice for one change, the second time with the cost already reduced. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onAnvil(PrepareAnvilEvent event) {
        ItemStack piece = event.getInventory().getFirstItem();
        AnvilView view = event.getView();
        int cost = view.getRepairCost();
        if (cost <= 0 || event.getResult() == null || event.getResult().isEmpty()
            || !(view.getPlayer() instanceof Player player) || !Plating.GOLD.isOnTool(piece, items)) {
            return;
        }
        Discount last = discounts.get(player);
        if (last != null && last.tick == Bukkit.getCurrentTick() && last.cost == cost) {
            return;
        }
        int reduced = Math.max(1, cost * (100 - anvilDiscount) / 100);
        view.setRepairCost(reduced);
        discounts.put(player, new Discount(Bukkit.getCurrentTick(), reduced));
    }

    // Diamond weapons and tools

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWear(PlayerItemDamageEvent event) {
        ItemStack item = event.getItem();
        if (!Plating.DIAMOND.isOnTool(item, items)) {
            return;
        }
        int left = usesLeft(item);
        if (left <= 0) {
            event.setCancelled(true);
        } else if (event.getDamage() >= left) {
            event.setDamage(left);
            event.getPlayer().playSound(event.getPlayer().getLocation(), Sound.ENTITY_ITEM_BREAK, 0.8f, 0.8f);
            warn(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDig(BlockDamageEvent event) {
        if (isUseless(event.getPlayer(), event.getItemInHand()) && event.getBlock().getType().getHardness() != 0) {
            event.setCancelled(true);
            warn(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (isUseless(event.getPlayer(), event.getPlayer().getInventory().getItemInMainHand())
            && event.getBlock().getType().getHardness() != 0) {
            event.setCancelled(true);
            warn(event.getPlayer());
        }
    }

    /** Tilling, stripping and making paths. Doors and chests still open. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction().isRightClick() && isUseless(event.getPlayer(), event.getItem())) {
            event.setUseItemInHand(Event.Result.DENY);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        boolean swing = event.getCause() == DamageCause.ENTITY_ATTACK || event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK;
        if (swing && event.getDamager() instanceof Player player && isUseless(player, player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            warn(player);
        }
    }

    private boolean isUseless(Player player, ItemStack item) {
        return player.getGameMode() != GameMode.CREATIVE && Plating.DIAMOND.isOnTool(item, items) && usesLeft(item) <= 0;
    }

    /** One point always stays, because the game destroys the item with the last one. */
    private static int usesLeft(ItemStack item) {
        Integer max = item.getData(DataComponentTypes.MAX_DAMAGE);
        Integer damage = item.getData(DataComponentTypes.DAMAGE);
        return max == null ? Integer.MAX_VALUE : max - 1 - (damage == null ? 0 : damage);
    }

    private static void warn(Player player) {
        player.sendActionBar(Component.text("Está gasto demais. Conserte com uma barra de netherite.", Plating.DIAMOND.color));
    }

    // All coats and rose gold

    /** Joining two worn pieces in a crafting grid makes a plain one, so the coat or the rose gold would be lost. */
    @EventHandler
    public void onCraft(PrepareItemCraftEvent event) {
        if (event.isRepair() && hasUpgraded(event.getInventory().getMatrix())) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCrafter(CrafterCraftEvent event) {
        if (event.getResult().getType().getMaxDurability() > 0 && event.getBlock().getState(false) instanceof Crafter crafter
            && hasUpgraded(crafter.getInventory().getContents())) {
            event.setCancelled(true);
        }
    }

    private boolean hasUpgraded(ItemStack[] ingredients) {
        for (ItemStack item : ingredients) {
            if (items.platingOf(item) != null || items.goldTierOf(item) == GoldTier.ROSE) {
                return true;
            }
        }
        return false;
    }
}
