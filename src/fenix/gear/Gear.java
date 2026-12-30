package fenix.gear;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.Tool;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/** The nine kinds of equipment, and what each netherite piece becomes when upgraded. */
@SuppressWarnings("UnstableApiUsage")
enum Gear {
    SWORD(Material.NETHERITE_SWORD, "espada", "Espada de Enderite", EquipmentSlot.HAND, 2600, 0),
    PICKAXE(Material.NETHERITE_PICKAXE, "picareta", "Picareta de Enderite", EquipmentSlot.HAND, 2600, 0),
    AXE(Material.NETHERITE_AXE, "machado", "Machado de Enderite", EquipmentSlot.HAND, 2600, 0),
    SHOVEL(Material.NETHERITE_SHOVEL, "pa", "Pá de Enderite", EquipmentSlot.HAND, 2600, 0),
    HOE(Material.NETHERITE_HOE, "enxada", "Enxada de Enderite", EquipmentSlot.HAND, 2600, 0),
    HELMET(Material.NETHERITE_HELMET, "capacete", "Capacete de Enderite", EquipmentSlot.HEAD, 510, 0),
    CHESTPLATE(Material.NETHERITE_CHESTPLATE, "peitoral", "Peitoral de Enderite", EquipmentSlot.CHEST, 740, 1),
    LEGGINGS(Material.NETHERITE_LEGGINGS, "calca", "Calça de Enderite", EquipmentSlot.LEGS, 690, 1),
    BOOTS(Material.NETHERITE_BOOTS, "botas", "Botas de Enderite", EquipmentSlot.FEET, 600, 0);

    private static final float NETHERITE_SPEED = 9;
    private static final float ENDERITE_SPEED = 11;
    private static final double EXTRA_DAMAGE = 1;
    private static final double EXTRA_TOUGHNESS = 1;
    private static final double EXTRA_KNOCKBACK_RESISTANCE = 0.05;
    static final List<Gear> ARMOR = Stream.of(values()).filter(Gear::isArmor).toList();
    static final Key ARMOR_ASSET = Key.key(EnderiteItems.NAMESPACE, "enderite");

    final Material base;
    /** The same piece one step earlier. */
    final Material diamond;
    final Material gold;
    final Material iron;
    final String command;
    final EquipmentSlot slot;
    final String label;
    private final int durability;
    private final double extraArmor;

    Gear(Material base, String command, String label, EquipmentSlot slot, int durability, double extraArmor) {
        this.base = base;
        this.diamond = Material.valueOf(base.name().replace("NETHERITE", "DIAMOND"));
        this.gold = Material.valueOf(base.name().replace("NETHERITE", "GOLDEN"));
        this.iron = Material.valueOf(base.name().replace("NETHERITE", "IRON"));
        this.command = command;
        this.label = label;
        this.slot = slot;
        this.durability = durability;
        this.extraArmor = extraArmor;
    }

    /** Null when the material cannot be upgraded. */
    static Gear of(Material material) {
        for (Gear gear : values()) {
            if (gear.base == material) {
                return gear;
            }
        }
        return null;
    }

    String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    boolean isArmor() {
        return slot != EquipmentSlot.HAND;
    }

    String labelOf(String material) {
        return label.replace("Enderite", material);
    }

    /**
     * A copy of the piece made of Enderite. Its enchantments, name, trim, wear and other plugins' data stay. A gold coat
     * comes off.
     */
    ItemStack upgrade(ItemStack piece, EnderiteItems items) {
        Plating coat = items.platingOf(piece);
        ItemStack upgraded = piece.asOne();
        upgraded.editMeta(meta -> {
            if (coat != null) {
                coat.strip(meta, items);
            }
            meta.itemName(Component.text(label, EnderiteItems.COLOR));
            meta.setAttributeModifiers(attributes());
            if (isArmor()) {
                List<Component> lore = new ArrayList<>();
                if (meta.hasLore()) {
                    lore.addAll(meta.lore());
                }
                lore.add(EnderiteItems.gray("Conjunto completo: salva você do vazio."));
                meta.lore(lore);
            }
            items.mark(meta, id());
        });
        upgraded.setData(DataComponentTypes.MAX_DAMAGE, durability);
        if (isArmor()) {
            Equippable equippable = upgraded.getData(DataComponentTypes.EQUIPPABLE);
            upgraded.setData(DataComponentTypes.EQUIPPABLE, equippable.toBuilder().assetId(ARMOR_ASSET).build());
        } else if (this != SWORD) {
            upgraded.setData(DataComponentTypes.TOOL, withSpeed(upgraded.getData(DataComponentTypes.TOOL), NETHERITE_SPEED, ENDERITE_SPEED));
        }
        applyItemModel(upgraded, base);
        return upgraded;
    }

    /** Other server packs change the look of the hoe (Vane's sickles do) and may be on top of ours. */
    void applyItemModel(ItemStack piece, Material material) {
        if (this == HOE) {
            Material shovel = material == diamond ? SHOVEL.diamond : material == gold ? SHOVEL.gold : SHOVEL.base;
            piece.setData(DataComponentTypes.ITEM_MODEL, shovel.key());
        }
    }

    private Multimap<Attribute, AttributeModifier> attributes() {
        Multimap<Attribute, AttributeModifier> result = LinkedHashMultimap.create();
        for (Map.Entry<Attribute, AttributeModifier> entry : base.getDefaultAttributeModifiers(slot).entries()) {
            AttributeModifier modifier = entry.getValue();
            result.put(entry.getKey(), new AttributeModifier(modifier.getKey(), modifier.getAmount() + extra(entry.getKey()),
                modifier.getOperation(), modifier.getSlotGroup()));
        }
        return result;
    }

    private double extra(Attribute attribute) {
        if (attribute == Attribute.ATTACK_DAMAGE) {
            return this == SWORD || this == AXE ? EXTRA_DAMAGE : 0;
        }
        if (attribute == Attribute.ARMOR) {
            return extraArmor;
        }
        if (attribute == Attribute.ARMOR_TOUGHNESS) {
            return EXTRA_TOUGHNESS;
        }
        return attribute == Attribute.KNOCKBACK_RESISTANCE ? EXTRA_KNOCKBACK_RESISTANCE : 0;
    }

    /** The same tool, with one of its mining speeds replaced. */
    static Tool withSpeed(Tool tool, float from, float to) {
        Tool.Builder builder = Tool.tool().defaultMiningSpeed(tool.defaultMiningSpeed()).damagePerBlock(tool.damagePerBlock());
        for (Tool.Rule rule : tool.rules()) {
            Float speed = rule.speed();
            builder.addRule(Tool.rule(rule.blocks(), speed != null && speed == from ? Float.valueOf(to) : speed,
                rule.correctForDrops()));
        }
        return builder.build();
    }
}
