package fenix.enderite;

import java.util.Random;
import net.kyori.adventure.text.Component;
import org.bukkit.Axis;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Orientable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * The ore is infested deepslate lying on its side. The game only generates it upright and survival players cannot get
 * the block, so that state is never seen otherwise and the texture pack can give it a look of its own.
 */
final class Ore extends BlockPopulator implements Listener {
    /** Chunks beyond this distance from the centre belong to the outer islands, as in the vanilla generator. */
    private static final int MAIN_ISLAND_CHUNKS = 64;
    private static final int MIN_Y = 4;
    private static final int MAX_Y = 64;
    private static final BlockFace[] SIDES = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
    /** Ancient debris is this many times harder than infested deepslate. */
    private static final double ORE_SPEED = 1 / 20.0;
    private static final double WRONG_TOOL_SPEED = ORE_SPEED / 20;
    private static final int REACH = 6;
    private static final String ITEM_ID = "ore";

    private final Plugin plugin;
    private final EnderiteItems items;
    private final int triesPerChunk;
    private final NamespacedKey speedKey;
    private final BlockData ore;

    Ore(Plugin plugin, EnderiteItems items, int triesPerChunk) {
        this.plugin = plugin;
        this.items = items;
        this.triesPerChunk = triesPerChunk;
        speedKey = new NamespacedKey(plugin, "ore_speed");
        Orientable data = (Orientable) Material.INFESTED_DEEPSLATE.createBlockData();
        data.setAxis(Axis.X);
        ore = data;
    }

    void addTo(World world) {
        if (world.getEnvironment() == World.Environment.THE_END) {
            world.getPopulators().add(this);
        }
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        addTo(event.getWorld());
    }

    @Override
    public void populate(WorldInfo world, Random random, int chunkX, int chunkZ, LimitedRegion region) {
        if ((long) chunkX * chunkX + (long) chunkZ * chunkZ <= (long) MAIN_ISLAND_CHUNKS * MAIN_ISLAND_CHUNKS) {
            return;
        }
        for (int i = 0; i < triesPerChunk; i++) {
            int x = (chunkX << 4) + random.nextInt(16);
            int y = random.nextInt(MIN_Y, MAX_Y);
            int z = (chunkZ << 4) + random.nextInt(16);
            if (region.getType(x, y, z) == Material.END_STONE && isBuried(region, x, y, z)) {
                region.setBlockData(x, y, z, ore);
            }
        }
    }

    private static boolean isBuried(LimitedRegion region, int x, int y, int z) {
        for (BlockFace side : SIDES) {
            if (region.getType(x + side.getModX(), y + side.getModY(), z + side.getModZ()).isAir()) {
                return false;
            }
        }
        return true;
    }

    static boolean isOre(Block block) {
        return block.getType() == Material.INFESTED_DEEPSLATE && ((Orientable) block.getBlockData()).getAxis() != Axis.Y;
    }

/** Common deepslate that turns into the ore when placed. */
ItemStack createItem() {
    ItemStack item = new ItemStack(Material.DEEPSLATE);
    item.editMeta(meta -> {
        meta.itemName(Component.text("Minério de Enderite", EnderiteItems.COLOR));
        items.mark(meta, ITEM_ID);
    });
    return item;
}

@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
public void onPlace(BlockPlaceEvent event) {
    if (ITEM_ID.equals(items.idOf(event.getItemInHand()))) {
        event.getBlockPlaced().setBlockData(ore);
    }
}

void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::watchPlayers, 1, 1);
    }

    /**
     * Clients dig the block in a fraction of a second, so the slower speed has to reach them before they start. The ore
     * only exists in the End.
     */
    private void watchPlayers() {
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() == World.Environment.THE_END) {
                for (Player player : world.getPlayers()) {
                    Block target = player.getTargetBlockExact(REACH);
                    setSlowed(player, target != null && isOre(target), player.getInventory().getItemInMainHand());
                }
            }
        }
    }

    /** For a player who gets to the ore before the next check. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDigStart(BlockDamageEvent event) {
        setSlowed(event.getPlayer(), isOre(event.getBlock()), event.getItemInHand());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        setSlowed(event.getPlayer(), false, null);
    }

    private void setSlowed(Player player, boolean slowed, ItemStack tool) {
        AttributeInstance speed = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        AttributeModifier current = speed.getModifier(speedKey);
        double amount = slowed ? (canMine(tool) ? ORE_SPEED : WRONG_TOOL_SPEED) - 1 : 0;
        if ((current == null ? 0 : current.getAmount()) == amount) {
            return;
        }
        speed.removeModifier(speedKey);
        if (slowed) {
            speed.addTransientModifier(new AttributeModifier(speedKey, amount, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
        }
    }

    private static boolean canMine(ItemStack tool) {
        return tool.getType() == Material.NETHERITE_PICKAXE;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!isOre(event.getBlock())) {
            return;
        }
        // Also keeps the silverfish away.
        event.setDropItems(false);
        event.setExpToDrop(0);
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE && canMine(event.getPlayer().getInventory().getItemInMainHand())) {
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), items.create(EnderiteItems.Part.RAW, 1));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(Ore::isOre);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(Ore::isOre);
    }
}
