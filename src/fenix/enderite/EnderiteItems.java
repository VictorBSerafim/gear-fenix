package fenix.enderite;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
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
        TEMPLATE("molde", "template", "Molde de Melhoria de Enderite", "netherite_upgrade_smithing_template",
            "Melhora armaduras, armas e ferramentas", "de netherite na mesa de ferraria."),
        SCULK_TEMPLATE("molde-sculk", "sculk_template", "Molde de Revestimento de Sculk", "netherite_upgrade_smithing_template",
            "Reveste peças de diamante na mesa de ferraria,", "com 1 fragmento de eco.", "O Sculk sai se a peça virar netherite."),
        GOLD_TEMPLATE("molde-ouro", "gold_template", "Molde de Revestimento Dourado", "netherite_upgrade_smithing_template",
            "Reveste peças de netherite na mesa de ferraria,", "com 1 barra de ouro.", "O ouro sai se a peça virar Enderite."),
        DIAMOND_TEMPLATE("molde-diamante", "diamond_template", "Molde de Revestimento de Diamante", "netherite_upgrade_smithing_template",
            "Reveste peças de Enderite na mesa de ferraria,", "com 1 bloco de diamante."),
        SCALE("escama", "scale", "Escama do Dragão", "turtle_scute",
            "Une o Peitoral de Enderite a um élitro", "na mesa de ferraria.");

        final String command;
        final String id;
        private final String label;
        private final NamespacedKey plainModel;
        private final List<Component> lore;

        Part(String command, String id, String label, String plainModel, String... lore) {
            this.command = command;
            this.id = id;
            this.label = label;
            this.plainModel = NamespacedKey.minecraft(plainModel);
            this.lore = Stream.of(lore).map(EnderiteItems::gray).toList();
        }
    }

    /** Has no recipe or use of its own; vaults only take a key with nothing changed. */
    private static final Material BASE = Material.TRIAL_KEY;

    private final NamespacedKey idKey;
    private final NamespacedKey platingKey;

    EnderiteItems(Plugin plugin) {
        idKey = new NamespacedKey(plugin, "id");
        platingKey = new NamespacedKey(plugin, "plating");
    }

    ItemStack create(Part part, int amount) {
        ItemStack item = new ItemStack(BASE, amount);
        item.editMeta(meta -> {
            meta.itemName(Component.text(part.label, COLOR));
            meta.setItemModel(part.plainModel);
            meta.setDamageResistant(DamageTypeTags.IS_FIRE);
            if (!part.lore.isEmpty()) {
                meta.lore(part.lore);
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

    /** Null when the piece has no coat. */
    Plating platingOf(ItemStack item) {
        String id = item == null || item.isEmpty() ? null : item.getPersistentDataContainer().get(platingKey, PersistentDataType.STRING);
        if (id != null) {
            for (Plating plating : Plating.values()) {
                if (plating.id.equals(id)) {
                    return plating;
                }
            }
        }
        return null;
    }

    void setPlating(ItemMeta meta, Plating plating) {
        if (plating == null) {
            meta.getPersistentDataContainer().remove(platingKey);
        } else {
            meta.getPersistentDataContainer().set(platingKey, PersistentDataType.STRING, plating.id);
        }
    }

    void mark(ItemMeta meta, String id) {
        setLook(meta, id);
        meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
    }

    /** The name by which the texture pack picks the model. */
    void setLook(ItemMeta meta, String look) {
        CustomModelDataComponent data = meta.getCustomModelDataComponent();
        List<String> strings = new ArrayList<>(data.getStrings());
        if (strings.isEmpty()) {
            strings.add("");
        }
        strings.set(0, "enderitefenix:" + look);
        data.setStrings(strings);
        meta.setCustomModelDataComponent(data);
    }

    /** Undoes setLook. Names that other plugins added after it stay. */
    void clearLook(ItemMeta meta) {
        CustomModelDataComponent data = meta.getCustomModelDataComponent();
        List<String> strings = new ArrayList<>(data.getStrings());
        if (strings.size() > 1) {
            strings.set(0, "");
        } else {
            strings.clear();
        }
        data.setStrings(strings);
        boolean empty = strings.isEmpty() && data.getFloats().isEmpty() && data.getFlags().isEmpty() && data.getColors().isEmpty();
        meta.setCustomModelDataComponent(empty ? null : data);
    }

    static Component gray(String text) {
        return Component.text(text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }
}
