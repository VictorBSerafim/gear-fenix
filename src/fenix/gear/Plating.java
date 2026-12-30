package fenix.gear;

import fenix.gear.EnderiteItems.Part;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

/** A coat put on a finished piece in a smithing table: sculk on diamond, gold on netherite, diamond on Enderite. */
@SuppressWarnings("UnstableApiUsage")
enum Plating {
    SCULK("sculk", "sculk", 0x2FC4BE, Part.SCULK_TEMPLATE, Material.ECHO_SHARD, "diamond_sculk",
        List.of("Com uma peça vestida, sensores de sculk não ouvem seus passos.", "Conjunto completo: imune à Escuridão."),
        List.of("Quebra e bate sem alertar os sensores de sculk.")),
    GOLD("gold", "ouro", 0xF8CF4E, Part.GOLD_TEMPLATE, Material.GOLD_INGOT, "netherite_gold",
        List.of("Com uma peça vestida, piglins não atacam."),
        List.of("Gasta menos níveis na bigorna.")),
    DIAMOND("diamond", "diamante", 0x86F2E4, Part.DIAMOND_TEMPLATE, Material.DIAMOND_BLOCK, "enderite_diamond",
        List.of("Com uma peça vestida, Endermen não ligam para o seu olhar.", "Conjunto completo: tiros de shulker não fazem levitar."),
        List.of("Não quebra: quando gasta, espera o conserto."));

    static final Key DIAMOND_WINGED_ASSET = Key.key(EnderiteItems.NAMESPACE, "enderite_diamond_winged");

    final String id;
    final String command;
    final TextColor color;
    final Part template;
    /** What the smithing table takes along with the template. */
    final Material material;
    final Key armorAsset;
    private final List<Component> armorLore;
    private final List<Component> toolLore;

    Plating(String id, String command, int color, Part template, Material material, String asset, List<String> armorLore, List<String> toolLore) {
        this.id = id;
        this.command = command;
        this.color = TextColor.color(color);
        this.template = template;
        this.material = material;
        this.armorAsset = Key.key(EnderiteItems.NAMESPACE, asset);
        this.armorLore = armorLore.stream().map(EnderiteItems::gray).toList();
        this.toolLore = toolLore.stream().map(EnderiteItems::gray).toList();
    }

    /** The vanilla item under the coat. */
    Material base(Gear gear) {
        return this == SCULK ? gear.diamond : gear.base;
    }

    /** Null when the coat does not go on this kind of item. */
    private Gear gearOf(ItemStack piece) {
        for (Gear gear : Gear.values()) {
            if (piece != null && base(gear) == piece.getType()) {
                return gear;
            }
        }
        return null;
    }

    boolean fits(ItemStack piece, EnderiteItems items) {
        Gear gear = gearOf(piece);
        if (gear == null || items.platingOf(piece) != null) {
            return false;
        }
        String enderite = items.idOf(piece);
        return switch (this) {
            case SCULK -> !hasOwnLook(piece);
            case GOLD -> enderite == null;
            case DIAMOND -> gear.id().equals(enderite) || gear == Gear.CHESTPLATE && WingedChestplate.ID.equals(enderite);
        };
    }

    /** Special items of other plugins. Taking the coat off gives back the looks of the game, so theirs would be lost. */
    private static boolean hasOwnLook(ItemStack piece) {
        return piece.isDataOverridden(DataComponentTypes.ITEM_NAME) || piece.isDataOverridden(DataComponentTypes.ITEM_MODEL)
            || piece.isDataOverridden(DataComponentTypes.EQUIPPABLE);
    }

    /** A copy of the piece with the coat. Everything else on it stays. */
    ItemStack coat(ItemStack piece, EnderiteItems items) {
        Gear gear = gearOf(piece);
        boolean winged = WingedChestplate.ID.equals(items.idOf(piece));
        ItemStack coated = piece.asOne();
        coated.editMeta(meta -> {
            meta.itemName(name(gear, winged));
            List<Component> lore = new ArrayList<>();
            if (meta.hasLore()) {
                lore.addAll(meta.lore());
            }
            lore.addAll(gear.isArmor() ? armorLore : toolLore);
            meta.lore(lore);
            items.setPlating(meta, this);
            items.setLook(meta, look(winged ? WingedChestplate.ID : gear.id()));
        });
        if (gear.isArmor()) {
            Key asset = winged ? DIAMOND_WINGED_ASSET : armorAsset;
            coated.setData(DataComponentTypes.EQUIPPABLE, coated.getData(DataComponentTypes.EQUIPPABLE).toBuilder().assetId(asset).build());
        }
        gear.applyItemModel(coated, piece.getType());
        return coated;
    }

    /** Takes the texts and the mark away. The caller replaces the name and the looks. */
    void strip(ItemMeta meta, EnderiteItems items) {
        if (meta.hasLore()) {
            List<Component> lore = new ArrayList<>(meta.lore());
            lore.removeAll(armorLore);
            lore.removeAll(toolLore);
            meta.lore(lore.isEmpty() ? null : lore);
        }
        items.setPlating(meta, null);
    }

    /** The game's own smithing keeps everything on the piece, so the coat has to come off the result: it becomes a plain piece. */
    ItemStack remove(ItemStack coated, EnderiteItems items) {
        ItemStack plain = coated.clone();
        plain.editMeta(meta -> {
            strip(meta, items);
            meta.itemName(null);
            items.clearLook(meta);
        });
        plain.resetData(DataComponentTypes.EQUIPPABLE);
        plain.resetData(DataComponentTypes.ITEM_MODEL);
        return plain;
    }

    Component name(Gear gear, boolean winged) {
        return Component.text(switch (this) {
            case SCULK -> gear.labelOf("Diamante com Sculk");
            case GOLD -> gear.labelOf("Netherite Dourada");
            case DIAMOND -> (winged ? WingedChestplate.LABEL : gear.label) + " com Diamante";
        }, color);
    }

    String look(String pieceId) {
        return id + "_" + pieceId;
    }

    /** How many of the worn armor pieces have this coat. */
    int countWorn(PlayerInventory inventory, EnderiteItems items) {
        int worn = 0;
        for (Gear gear : Gear.ARMOR) {
            if (items.platingOf(inventory.getItem(gear.slot)) == this) {
                worn++;
            }
        }
        return worn;
    }

    boolean isOnTool(ItemStack item, EnderiteItems items) {
        return items.platingOf(item) == this && !gearOf(item).isArmor();
    }
}
