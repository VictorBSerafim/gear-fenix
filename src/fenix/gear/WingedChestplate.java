package fenix.gear;

import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

/** The Enderite chestplate joined with an elytra. It protects like the first and flies like the second. */
@SuppressWarnings("UnstableApiUsage")
final class WingedChestplate {
    static final String ID = "winged_chestplate";
    static final String LABEL = "Peitoral Alado de Enderite";
    static final Key ASSET = Key.key(EnderiteItems.NAMESPACE, "enderite_winged");

    private WingedChestplate() {
    }

    /** Everything on the chestplate stays, its diamond coat too, and the enchantments of the elytra that fit are added. */
    static ItemStack join(ItemStack chestplate, ItemStack elytra, EnderiteItems items) {
        Plating coat = items.platingOf(chestplate);
        ItemStack winged = chestplate.asOne();
        winged.editMeta(meta -> {
            meta.itemName(coat == null ? Component.text(LABEL, EnderiteItems.COLOR) : coat.name(Gear.CHESTPLATE, true));
            List<Component> lore = new ArrayList<>();
            if (meta.hasLore()) {
                lore.addAll(meta.lore());
            }
            lore.add(EnderiteItems.gray("Voa como um élitro."));
            meta.lore(lore);
            for (Map.Entry<Enchantment, Integer> entry : elytra.getEnchantments().entrySet()) {
                Enchantment enchantment = entry.getKey();
                boolean improves = entry.getValue() > meta.getEnchantLevel(enchantment);
                if (improves && (meta.hasEnchant(enchantment) || !meta.hasConflictingEnchant(enchantment))) {
                    meta.addEnchant(enchantment, entry.getValue(), true);
                }
            }
            items.mark(meta, ID);
            if (coat != null) {
                items.setLook(meta, coat.look(ID));
            }
        });
        winged.setData(DataComponentTypes.GLIDER);
        winged.setData(DataComponentTypes.EQUIPPABLE,
            winged.getData(DataComponentTypes.EQUIPPABLE).toBuilder().assetId(coat == null ? ASSET : Plating.DIAMOND_WINGED_ASSET).build());
        return winged;
    }
}
