package fenix.gear;

import fenix.gear.EnderiteItems.Part;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionType;

final class Recipes implements Listener {
    private static final float SMELTING_XP = 2;
    private static final int FURNACE_TICKS = 200;
    private static final int BLAST_FURNACE_TICKS = 100;
    private static final NamespacedKey BEDROCK_ESSENCE = new NamespacedKey("hcrplus", "bedrock_essence");
    private static final NamespacedKey AXOLOTL_BLESSING = new NamespacedKey("hcrplus", "axolotl_blessing");

    /** Goes in the template slot when gold becomes rose gold. */
    private static final Material ROSE_TEMPLATE = Material.COPPER_BLOCK;

    private final Plugin plugin;
    private final EnderiteItems items;
    private final List<NamespacedKey> startKeys = new ArrayList<>();
    private final List<NamespacedKey> goldKeys = new ArrayList<>();
    private final List<NamespacedKey> endKeys = new ArrayList<>();

    Recipes(Plugin plugin, EnderiteItems items) {
        this.plugin = plugin;
        this.items = items;
    }

    void register() {
        ItemStack fragment = items.create(Part.FRAGMENT, 1);
        add(new FurnaceRecipe(key("fragment"), fragment, exact(Part.RAW), SMELTING_XP, FURNACE_TICKS));
        add(new BlastingRecipe(key("fragment_blasting"), fragment, exact(Part.RAW), SMELTING_XP, BLAST_FURNACE_TICKS));

        ShapelessRecipe ingot = new ShapelessRecipe(key("ingot"), items.create(Part.INGOT, 1));
        for (int i = 0; i < 4; i++) {
            ingot.addIngredient(exact(Part.FRAGMENT));
            ingot.addIngredient(Material.DIAMOND);
        }
        add(ingot);

        ShapedRecipe template = new ShapedRecipe(key("template"), items.create(Part.TEMPLATE, 2));
        template.shape("NTN", "NSN", "NDN");
        template.setIngredient('N', Material.NETHERITE_INGOT);
        template.setIngredient('T', exact(Part.TEMPLATE));
        template.setIngredient('S', Material.END_STONE);
        template.setIngredient('D', exact(Part.SCALE));
        add(template);

        for (Gear gear : Gear.values()) {
            add(new SmithingTransformRecipe(key(gear.id()), gear.upgrade(new ItemStack(gear.base), items),
                exact(Part.TEMPLATE), new RecipeChoice.MaterialChoice(gear.base), exact(Part.INGOT)));
        }
        ItemStack chestplate = Gear.CHESTPLATE.upgrade(new ItemStack(Gear.CHESTPLATE.base), items);
        add(new SmithingTransformRecipe(key(WingedChestplate.ID), WingedChestplate.join(chestplate, new ItemStack(Material.ELYTRA), items),
            exact(Part.SCALE), new RecipeChoice.MaterialChoice(Gear.CHESTPLATE.base), new RecipeChoice.MaterialChoice(Material.ELYTRA)));

        registerRoseGold();

        ShapedRecipe sculkTemplate = new ShapedRecipe(key("sculk_template"), items.create(Part.SCULK_TEMPLATE, 1));
        sculkTemplate.shape("SSS", "SES", "SSS");
        sculkTemplate.setIngredient('S', Material.SCULK);
        sculkTemplate.setIngredient('E', Material.ECHO_SHARD);
        add(sculkTemplate, startKeys);

        ShapedRecipe goldTemplate = new ShapedRecipe(key("gold_template"), items.create(Part.GOLD_TEMPLATE, 1));
        goldTemplate.shape("GGG", "GDG", "GGG");
        goldTemplate.setIngredient('G', Material.GOLD_INGOT);
        goldTemplate.setIngredient('D', Material.DIAMOND);
        add(goldTemplate, goldKeys);

        ShapedRecipe diamondTemplate = new ShapedRecipe(key("diamond_template"), items.create(Part.DIAMOND_TEMPLATE, 1));
        diamondTemplate.shape(" D ", "DFD", " D ");
        diamondTemplate.setIngredient('D', Material.DIAMOND);
        diamondTemplate.setIngredient('F', exact(Part.FRAGMENT));
        add(diamondTemplate);

        for (Gear gear : Gear.values()) {
            ItemStack netherite = new ItemStack(gear.base);
            add(plating(Plating.SCULK, gear, new ItemStack(gear.diamond)), startKeys);
            add(plating(Plating.GOLD, gear, netherite), goldKeys);
            add(plating(Plating.DIAMOND, gear, gear.upgrade(netherite, items)), endKeys);
        }
    }

    private void registerRoseGold() {
        ShapelessRecipe ingot = new ShapelessRecipe(key(Part.ROSE_INGOT.id), items.create(Part.ROSE_INGOT, 1));
        ingot.addIngredient(4, Material.GOLD_INGOT);
        ingot.addIngredient(4, Material.COPPER_INGOT);
        add(ingot, startKeys);
        for (Gear gear : Gear.values()) {
            add(new SmithingTransformRecipe(key(GoldTier.ROSE.look(gear)), GoldTier.ROSE.apply(new ItemStack(gear.gold), items),
                new RecipeChoice.MaterialChoice(ROSE_TEMPLATE), new RecipeChoice.MaterialChoice(gear.gold), exact(Part.ROSE_INGOT)), startKeys);
        }
    }

    private SmithingTransformRecipe plating(Plating plating, Gear gear, ItemStack example) {
        return new SmithingTransformRecipe(key(plating.look(gear.id())), plating.coat(example, items),
            exact(plating.template), new RecipeChoice.MaterialChoice(plating.base(gear)), new RecipeChoice.MaterialChoice(plating.material));
    }

    void replacePotions() {
        replacePotion(BEDROCK_ESSENCE, PotionType.STRONG_TURTLE_MASTER, PotionType.LONG_FIRE_RESISTANCE);
        replacePotion(AXOLOTL_BLESSING, PotionType.STRONG_REGENERATION, PotionType.STRONG_HEALING);
    }

    /** Keeps the recipe id: the Hardcore Revive datapack hands out the potion when the recipe with that id is crafted. */
    private void replacePotion(NamespacedKey key, PotionType left, PotionType right) {
        if (!Bukkit.removeRecipe(key)) {
            plugin.getLogger().info("Recipe " + key + " not found, is the Hardcore Revive datapack installed?");
            return;
        }
        ShapedRecipe recipe = new ShapedRecipe(key, new ItemStack(Material.KNOWLEDGE_BOOK));
        recipe.shape("NSD", "LTR", "EAE");
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('S', Material.NETHER_STAR);
        recipe.setIngredient('D', exact(Part.SCALE));
        recipe.setIngredient('L', potion(left));
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);
        recipe.setIngredient('R', potion(right));
        recipe.setIngredient('E', exact(Part.INGOT));
        recipe.setIngredient('A', Material.ENCHANTED_GOLDEN_APPLE);
        Bukkit.addRecipe(recipe);
    }

    private static RecipeChoice potion(PotionType type) {
        ItemStack potion = new ItemStack(Material.POTION);
        potion.editMeta(PotionMeta.class, meta -> meta.setBasePotionType(type));
        return new RecipeChoice.ExactChoice(potion);
    }

    private void add(Recipe recipe) {
        add(recipe, endKeys);
    }

    private static void add(Recipe recipe, List<NamespacedKey> keys) {
        Bukkit.addRecipe(recipe);
        keys.add(((Keyed) recipe).getKey());
    }

    private NamespacedKey key(String name) {
        return EnderiteItems.key(name);
    }

    private RecipeChoice exact(Part part) {
        return new RecipeChoice.ExactChoice(items.create(part, 1));
    }

    /** The recipes only open the slots. The result is built from the piece itself, so that nothing on it is lost. */
    @EventHandler
    public void onSmithing(PrepareSmithingEvent event) {
        SmithingInventory table = event.getInventory();
        ItemStack piece = table.getInputEquipment();
        ItemStack addition = table.getInputMineral();
        if (items.is(table.getInputTemplate(), Part.TEMPLATE)) {
            Gear gear = piece == null ? null : Gear.of(piece.getType());
            boolean upgradable = gear != null && items.idOf(piece) == null && items.is(addition, Part.INGOT);
            event.setResult(upgradable ? gear.upgrade(piece, items) : null);
        } else if (items.is(table.getInputTemplate(), Part.SCALE)) {
            boolean joinable = Gear.CHESTPLATE.id().equals(items.idOf(piece)) && addition != null && addition.getType() == Material.ELYTRA;
            event.setResult(joinable ? WingedChestplate.join(piece, addition, items) : null);
        } else if (table.getInputTemplate() != null && table.getInputTemplate().getType() == ROSE_TEMPLATE && items.is(addition, Part.ROSE_INGOT)) {
            event.setResult(GoldTier.canBecomeRose(piece, items) ? GoldTier.ROSE.apply(piece, items) : null);
        } else {
            for (Plating plating : Plating.values()) {
                if (items.is(table.getInputTemplate(), plating.template)) {
                    boolean fits = plating.fits(piece, items) && addition != null && addition.getType() == plating.material;
                    event.setResult(fits ? plating.coat(piece, items) : null);
                    return;
                }
            }
            ItemStack result = event.getResult();
            if (result != null && items.platingOf(result) == Plating.SCULK && result.getType() != piece.getType()) {
                event.setResult(Plating.SCULK.remove(result, items));
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().discoverRecipes(startKeys);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World.Environment place = player.getWorld().getEnvironment();
        if (place == World.Environment.NETHER || place == World.Environment.THE_END) {
            player.discoverRecipes(goldKeys);
        }
        if (place == World.Environment.THE_END) {
            player.discoverRecipes(endKeys);
        }
    }
}
