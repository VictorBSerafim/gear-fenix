package fenix.gear;

import java.time.Duration;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class GearPlugin extends JavaPlugin implements Listener {
    /** Hands out the whole catalog, so new items are included as soon as they are added to it. */
    private static final String EVERYTHING = "tudo";

    private final Map<String, ItemStack> catalog = new LinkedHashMap<>();
    private TexturePack texturePack;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            texturePack = getConfig().getBoolean("texturas.enabled")
                ? TexturePack.from(Objects.requireNonNull(getConfig().getConfigurationSection("texturas"))) : null;
        } catch (IllegalArgumentException e) {
            getLogger().severe("Wrong value in config.yml, the textures are off: " + e.getMessage());
        }
        EnderiteItems items = new EnderiteItems();
        for (EnderiteItems.Part part : EnderiteItems.Part.values()) {
            catalog.put(part.command, items.create(part, 1));
        }
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command, gear.upgrade(new ItemStack(gear.base), items));
        }
        catalog.put("peitoral-alado", WingedChestplate.join(catalog.get(Gear.CHESTPLATE.command), new ItemStack(Material.ELYTRA), items));
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command + "-ouro-rosa", GoldTier.ROSE.apply(new ItemStack(gear.gold), items));
        }
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command + "-" + Plating.SCULK.command, Plating.SCULK.coat(new ItemStack(gear.diamond), items));
        }
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command + "-" + Plating.GOLD.command, Plating.GOLD.coat(new ItemStack(gear.base), items));
        }
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command + "-" + Plating.DIAMOND.command, Plating.DIAMOND.coat(catalog.get(gear.command), items));
        }
        catalog.put("peitoral-alado-" + Plating.DIAMOND.command, Plating.DIAMOND.coat(catalog.get("peitoral-alado"), items));

        Recipes recipes = new Recipes(this, items);
        recipes.register();
        if (getConfig().getBoolean("receitas-das-pocoes")) {
            recipes.replacePotions();
        }
        Ore ore = new Ore(this, items, getConfig().getInt("minerio.tentativas-por-chunk"));
        catalog.put("minerio", ore.createItem());
        getServer().getWorlds().forEach(ore::addTo);
        ore.start();
        VoidRescue rescue = new VoidRescue(this, items, Duration.ofMinutes(getConfig().getInt("espera-do-vazio")));
        rescue.start();
        DragonScales scales = new DragonScales(this, items);
        scales.start();
        new BackpackWings(items).start(this);
        try {
            getServer().getPluginManager().registerEvents(new PlatingEffects(items, getConfig().getInt("desconto-na-bigorna")), this);
        } catch (IllegalArgumentException e) {
            getLogger().severe("Wrong value in config.yml, the gold and diamond coats do nothing: " + e.getMessage());
        }
        for (Listener listener : List.of(this, recipes, ore, rescue, scales, new SculkEffects(items), new GoldGear(items),
            new CityLoot(items, getConfig().getDouble("chance-do-molde")))) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
        Set<Material> removedFromChests = EnumSet.noneOf(Material.class);
        for (String name : getConfig().getStringList("tirar-dos-baus")) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                getLogger().warning("Unknown item in tirar-dos-baus: " + name);
            } else {
                removedFromChests.add(material);
            }
        }
        getServer().getPluginManager().registerEvents(new ChestLoot(removedFromChests), this);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (texturePack != null) {
            texturePack.offer(event.getPlayer());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = args.length == 1 ? args[0] : "";
        if (!name.equals(EVERYTHING) && !catalog.containsKey(name)) {
            return false;
        }
        if (sender instanceof Player player) {
            for (ItemStack item : name.equals(EVERYTHING) ? catalog.values() : List.of(catalog.get(name))) {
                for (ItemStack left : player.getInventory().addItem(item.clone()).values()) {
                    player.getWorld().dropItem(player.getLocation(), left);
                }
            }
        } else {
            sender.sendMessage("Use este comando dentro do jogo.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return args.length == 1
            ? Stream.concat(Stream.of(EVERYTHING), catalog.keySet().stream()).filter(name -> name.startsWith(args[0])).toList()
            : List.of();
    }
}
