package fenix.enderite;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.loot.LootTables;

/** Puts upgrade templates in End city chests. */
final class CityLoot implements Listener {
    private final EnderiteItems items;
    private final double chance;

    CityLoot(EnderiteItems items, double percent) {
        this.items = items;
        this.chance = percent / 100;
    }

    @EventHandler
    public void onLoot(LootGenerateEvent event) {
        if (event.getLootTable().getKey().equals(LootTables.END_CITY_TREASURE.getKey())
            && ThreadLocalRandom.current().nextDouble() < chance) {
            event.getLoot().add(items.create(EnderiteItems.Part.TEMPLATE, 1));
        }
    }
}
