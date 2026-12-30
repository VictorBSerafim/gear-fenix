package fenix.gear;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import java.util.List;
import org.bukkit.block.BlockState;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** Replaces the game's golden equipment wherever it shows up: on players and mobs, in chests and on the ground. */
final class GoldGear implements Listener {
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD,
        EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private final EnderiteItems items;

    GoldGear(EnderiteItems items) {
        this.items = items;
    }

    /** Also called for everything a player carries when joining. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onSlotChange(PlayerInventorySlotChangeEvent event) {
        if (!GoldTier.isOutdated(event.getNewItemStack(), items)) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack current = player.getInventory().getItem(event.getSlot());
        if (GoldTier.isOutdated(current, items)) {
            player.getInventory().setItem(event.getSlot(), GoldTier.COMMON.apply(current, items));
        }
    }

    /** Called when something spawns and also when its chunk loads, so mobs from before the plugin are included. */
    @EventHandler
    public void onEntityAdd(EntityAddToWorldEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Item item) {
            if (GoldTier.isOutdated(item.getItemStack(), items)) {
                item.setItemStack(GoldTier.COMMON.apply(item.getItemStack(), items));
            }
        } else if (entity instanceof LivingEntity living && !(entity instanceof Player)) {
            replaceEquipment(living.getEquipment());
        }
    }

    private void replaceEquipment(EntityEquipment equipment) {
        if (equipment == null) {
            return;
        }
        for (EquipmentSlot slot : SLOTS) {
            ItemStack piece = equipment.getItem(slot);
            if (GoldTier.isOutdated(piece, items)) {
                equipment.setItem(slot, GoldTier.COMMON.apply(piece, items), true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLoot(LootGenerateEvent event) {
        List<ItemStack> loot = event.getLoot();
        for (int i = 0; i < loot.size(); i++) {
            if (GoldTier.isOutdated(loot.get(i), items)) {
                loot.set(i, GoldTier.COMMON.apply(loot.get(i), items));
            }
        }
    }

    /** For chests filled before the plugin. Menus of other plugins are not touched. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        Inventory inventory = event.getInventory();
        if (!isStorage(inventory)) {
            return;
        }
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (GoldTier.isOutdated(item, items)) {
                inventory.setItem(slot, GoldTier.COMMON.apply(item, items));
            }
        }
    }

    private static boolean isStorage(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder(false);
        return holder instanceof BlockState || holder instanceof DoubleChest || holder instanceof Entity && !(holder instanceof Player)
            || inventory.getType() == InventoryType.ENDER_CHEST;
    }

    /** So that the numbers are already right in the crafting grid. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onCraft(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (GoldTier.isOutdated(result, items)) {
            event.getInventory().setResult(GoldTier.COMMON.apply(result, items));
        }
    }

    /** The grindstone gives the first piece the durability of the better one, which would make gold as lasting as rose gold. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onGrindstone(PrepareGrindstoneEvent event) {
        ItemStack upper = event.getInventory().getUpperItem();
        ItemStack lower = event.getInventory().getLowerItem();
        if (upper != null && lower != null && isRose(upper) != isRose(lower)) {
            event.setResult(null);
        }
    }

    private boolean isRose(ItemStack item) {
        return items.goldTierOf(item) == GoldTier.ROSE;
    }
}
