package fenix.enderite;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.tag.DamageTypeTags;

/** Creates and recognises Enderite items. They are told apart by plugin data, which survival players cannot forge. */
@SuppressWarnings("UnstableApiUsage")
final class EnderiteItems {
    static final TextColor COLOR = TextColor.color(0xB79CFF);

    /** The crafting materials. Without the textures each one looks like the given vanilla item. */
    enum Part {
        RAW("bruta", "raw", "Enderite Bruta", "amethyst_shard"),
        FRAGMENT("fragmento", "fragment", "Fragmento de Enderite", "netherite_scrap"),
        INGOT("barra", "ingot", "Barra de Enderite", "netherite_ingot"),
        TEMPLATE("molde", "template", "Molde de Melhoria de Enderite", "netherite_upgrade_smithing_template"),
        SCALE("escama", "scale", "Escama do Dragão", "turtle_scute");

        final String command;
        final String id;
        private final String label;
        private final NamespacedKey plainModel;

        Part(String command, String id, String label, String plainModel) {
            this.command = command;
            this.id = id;
            this.label = label;
            this.plainModel = NamespacedKey.minecraft(plainModel);
        }
    }

    /** Has no recipe or use of its own; vaults only take a key with nothing changed. */
    private static final Material BASE = Material.TRIAL_KEY;

    private final NamespacedKey idKey;

    EnderiteItems(Plugin plugin) {
        idKey = new NamespacedKey(plugin, "id");
    }

    ItemStack create(Part part, int amount) {
        ItemStack item = new ItemStack(BASE, amount);
        item.editMeta(meta -> {
            meta.itemName(Component.text(part.label, COLOR));
            meta.setItemModel(part.plainModel);
            meta.setDamageResistant(DamageTypeTags.IS_FIRE);
            if (part == Part.TEMPLATE) {
                meta.lore(List.of(gray("Melhora armaduras, armas e ferramentas"), gray("de netherite na mesa de ferraria.")));
            }
            if (part == Part.SCALE) {
                meta.lore(List.of(gray("Une o Peitoral de Enderite a um élitro"), gray("na mesa de ferraria.")));
            }
            mark(meta, part.id);
        });
        return item;
    }

    boolean is(ItemStack item, Part part) {
        return part.id.equals(idOf(item));
    }

    /** Null when the item is not made of Enderite. */
    String idOf(ItemStack item) {
        return item == null || !item.hasItemMeta() ? null
            : item.getItemMeta().getPersistentDataContainer().get(idKey, PersistentDataType.STRING);
    }

    /** The texture pack picks the model by the same id. */
    void mark(ItemMeta meta, String id) {
        CustomModelDataComponent data = meta.getCustomModelDataComponent();
        List<String> strings = new ArrayList<>(data.getStrings());
        if (strings.isEmpty()) {
            strings.add("");
        }
        strings.set(0, "enderitefenix:" + id);
        data.setStrings(strings);
        meta.setCustomModelDataComponent(data);
        meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
    }

    static Component gray(String text) {
        return Component.text(text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }
}
