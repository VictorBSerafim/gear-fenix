package fenix.enderite;

import java.time.Duration;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class EnderitePlugin extends JavaPlugin implements Listener {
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
        EnderiteItems items = new EnderiteItems(this);
        for (EnderiteItems.Part part : EnderiteItems.Part.values()) {
            catalog.put(part.command, items.create(part, 1));
        }
        for (Gear gear : Gear.values()) {
            catalog.put(gear.command, gear.upgrade(new ItemStack(gear.base), items));
        }
        catalog.put("peitoral-alado", WingedChestplate.join(catalog.get(Gear.CHESTPLATE.command), new ItemStack(Material.ELYTRA), items));

        Recipes recipes = new Recipes(this, items);
        recipes.register();
        if (getConfig().getBoolean("receitas-das-pocoes")) {
            recipes.replacePotions();
        }
        Ore ore = new Ore(this, items, getConfig().getInt("minerio.tentativas-por-chunk"));
        getServer().getWorlds().forEach(ore::addTo);
        ore.start();
        VoidRescue rescue = new VoidRescue(this, items, Duration.ofMinutes(getConfig().getInt("espera-do-vazio")));
        rescue.start();
        DragonScales scales = new DragonScales(this, items);
        scales.start();
        for (Listener listener : List.of(this, recipes, ore, rescue, scales, new CityLoot(items, getConfig().getDouble("chance-do-molde")))) {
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
        ItemStack item = args.length == 1 ? catalog.get(args[0]) : null;
        if (item == null) {
            return false;
        }
        if (sender instanceof Player player) {
            player.getInventory().addItem(item.clone());
        } else {
            sender.sendMessage("Use este comando dentro do jogo.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return args.length == 1 ? catalog.keySet().stream().filter(name -> name.startsWith(args[0])).toList() : List.of();
    }
}
