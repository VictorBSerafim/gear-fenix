package fenix.gear;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.ItemStack;

/**
 * The two levels of golden equipment, between iron and diamond. The numbers are written on the piece, which stays a golden
 * item: piglins and enchanting tables treat it as before.
 */
@SuppressWarnings("UnstableApiUsage")
enum GoldTier {
    /** What the game's own gold becomes. Its name and looks do not change. */
    COMMON("common", 800, 6.5f, new double[] {6.25, 4.25, 9, 4.75, 1}, 0.93, 3.25,
        new int[] {242, 352, 330, 286}, new double[] {3, 7, 5, 2}, 0.5),
    ROSE("rose", 1250, 7.5f, new double[] {6.75, 4.75, 9, 5.25, 1}, 0.97, 3.75,
        new int[] {308, 448, 420, 364}, new double[] {3, 7, 6, 3}, 1);

    static final TextColor ROSE_COLOR = TextColor.color(0xF8C8AA);
    private static final Key ROSE_ASSET = Key.key(EnderiteItems.NAMESPACE, "rose_gold");
    private static final float IRON_SPEED = 6;
    /** What a bare hand has. The numbers on an item are added to it. */
    private static final double HAND_DAMAGE = 1;
    private static final double HAND_ATTACK_SPEED = 4;
    /** Set only by plugins, data packs and commands. Such a piece is special and keeps its own numbers. */
    private static final List<DataComponentType> OWN_DESIGN = List.of(DataComponentTypes.ITEM_NAME, DataComponentTypes.ITEM_MODEL,
        DataComponentTypes.CUSTOM_MODEL_DATA, DataComponentTypes.EQUIPPABLE, DataComponentTypes.ATTRIBUTE_MODIFIERS, DataComponentTypes.TOOL);

    final String id;
    private final int toolDurability;
    private final float miningSpeed;
    /** In the order of Gear, the bare hand included. */
    private final double[] damage;
    private final double axeAttackSpeed;
    private final double hoeAttackSpeed;
    /** In the order of Gear.ARMOR. */
    private final int[] armorDurability;
    private final double[] armor;
    private final double toughness;

    GoldTier(String id, int toolDurability, float miningSpeed, double[] damage, double axeAttackSpeed, double hoeAttackSpeed,
            int[] armorDurability, double[] armor, double toughness) {
        this.id = id;
        this.toolDurability = toolDurability;
        this.miningSpeed = miningSpeed;
        this.damage = damage;
        this.axeAttackSpeed = axeAttackSpeed;
        this.hoeAttackSpeed = hoeAttackSpeed;
        this.armorDurability = armorDurability;
        this.armor = armor;
        this.toughness = toughness;
    }

    /** Null when the piece is not golden. */
    private static Gear gearOf(ItemStack piece) {
        if (piece != null) {
            for (Gear gear : Gear.values()) {
                if (gear.gold == piece.getType()) {
                    return gear;
                }
            }
        }
        return null;
    }

    /** Whether this is golden equipment as the game makes it, still with the old numbers. */
    static boolean isOutdated(ItemStack piece, EnderiteItems items) {
        Gear gear = gearOf(piece);
        if (gear == null || items.goldTierOf(piece) != null || OWN_DESIGN.stream().anyMatch(piece::isDataOverridden)) {
            return false;
        }
        // Joining two pieces in a crafting grid makes a new one that only keeps their durability.
        Integer durability = piece.getData(DataComponentTypes.MAX_DAMAGE);
        return durability != null && (durability == gear.gold.getMaxDurability() || durability == COMMON.durability(gear));
    }

    static boolean canBecomeRose(ItemStack piece, EnderiteItems items) {
        return items.goldTierOf(piece) == COMMON || isOutdated(piece, items);
    }

    /** A copy of the piece with the numbers of this level. Everything else on it stays, and so does the share of its wear. */
    ItemStack apply(ItemStack piece, EnderiteItems items) {
        Gear gear = gearOf(piece);
        ItemStack result = piece.asOne();
        int oldDurability = result.getData(DataComponentTypes.MAX_DAMAGE);
        Integer wear = result.getData(DataComponentTypes.DAMAGE);
        result.editMeta(meta -> {
            meta.setAttributeModifiers(attributes(gear));
            items.setGoldTier(meta, this);
            if (this == ROSE) {
                meta.itemName(Component.text(gear.labelOf("Ouro Rosa"), ROSE_COLOR));
                items.setLook(meta, look(gear));
            }
        });
        int durability = durability(gear);
        result.setData(DataComponentTypes.MAX_DAMAGE, durability);
        if (wear != null && wear > 0) {
            result.setData(DataComponentTypes.DAMAGE, (int) Math.min(durability - 1, (long) wear * durability / oldDurability));
        }
        if (!gear.isArmor() && gear != Gear.SWORD) {
            // Iron already mines everything up to diamond and nothing beyond.
            result.setData(DataComponentTypes.TOOL,
                Gear.withSpeed(new ItemStack(gear.iron).getData(DataComponentTypes.TOOL), IRON_SPEED, miningSpeed));
        }
        if (this == ROSE) {
            if (gear.isArmor()) {
                result.setData(DataComponentTypes.EQUIPPABLE,
                    result.getData(DataComponentTypes.EQUIPPABLE).toBuilder().assetId(ROSE_ASSET).build());
            }
            gear.applyItemModel(result, gear.gold);
        }
        return result;
    }

    String look(Gear gear) {
        return id + "_" + gear.id();
    }

    private int durability(Gear gear) {
        return gear.isArmor() ? armorDurability[Gear.ARMOR.indexOf(gear)] : toolDurability;
    }

    private Multimap<Attribute, AttributeModifier> attributes(Gear gear) {
        Multimap<Attribute, AttributeModifier> result = LinkedHashMultimap.create();
        for (Map.Entry<Attribute, AttributeModifier> entry : gear.gold.getDefaultAttributeModifiers(gear.slot).entries()) {
            AttributeModifier modifier = entry.getValue();
            result.put(entry.getKey(), new AttributeModifier(modifier.getKey(), amount(gear, entry.getKey(), modifier.getAmount()),
                modifier.getOperation(), modifier.getSlotGroup()));
        }
        return result;
    }

    private double amount(Gear gear, Attribute attribute, double current) {
        if (attribute == Attribute.ATTACK_DAMAGE) {
            return damage[gear.ordinal()] - HAND_DAMAGE;
        }
        if (attribute == Attribute.ATTACK_SPEED && gear == Gear.AXE) {
            return axeAttackSpeed - HAND_ATTACK_SPEED;
        }
        if (attribute == Attribute.ATTACK_SPEED && gear == Gear.HOE) {
            return hoeAttackSpeed - HAND_ATTACK_SPEED;
        }
        if (attribute == Attribute.ARMOR) {
            return armor[Gear.ARMOR.indexOf(gear)];
        }
        return attribute == Attribute.ARMOR_TOUGHNESS ? toughness : current;
    }
}
