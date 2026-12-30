package fenix.enderite;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Folded wings go through a chest carried on the back with the Chestpack Fenix plugin, and clients decide where they
 * are. So the winged chestplate looks like the plain one while its owner carries a chest, except in flight.
 */
@SuppressWarnings("UnstableApiUsage")
final class BackpackWings {
    private static final long CHECK_TICKS = 2;
    /** Set by Chestpack Fenix on the item: true for a backpack with a chest, false for an empty one. */
    private static final NamespacedKey FULL_BACKPACK = new NamespacedKey("chestpackfenix", "full");

    private final EnderiteItems items;

    BackpackWings(EnderiteItems items) {
        this.items = items;
    }

    void start(Plugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> Bukkit.getOnlinePlayers().forEach(this::update), CHECK_TICKS, CHECK_TICKS);
    }

    private void update(Player player) {
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null || chestplate.getType() != Gear.CHESTPLATE.base || !chestplate.hasData(DataComponentTypes.GLIDER)) {
            return;
        }
        boolean hidden = !player.isGliding() && carriesChest(player);
        Equippable equippable = chestplate.getData(DataComponentTypes.EQUIPPABLE);
        if (equippable == null) {
            return;
        }
        boolean diamond = Plating.DIAMOND.armorAsset.equals(equippable.assetId()) || Plating.DIAMOND_WINGED_ASSET.equals(equippable.assetId());
        Key look = diamond ? hidden ? Plating.DIAMOND.armorAsset : Plating.DIAMOND_WINGED_ASSET
            : hidden ? Gear.ARMOR_ASSET : WingedChestplate.ASSET;
        if (!look.equals(equippable.assetId()) && WingedChestplate.ID.equals(items.idOf(chestplate))) {
            // Changes the worn item in place. Putting it on again would play the equip sound.
            chestplate.setData(DataComponentTypes.EQUIPPABLE, equippable.toBuilder().assetId(look).build());
        }
    }

    private static boolean carriesChest(Player player) {
        return Boolean.TRUE.equals(player.getInventory().getItemInOffHand().getPersistentDataContainer()
            .get(FULL_BACKPACK, PersistentDataType.BOOLEAN));
    }
}
