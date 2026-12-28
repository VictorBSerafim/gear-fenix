package fenix.enderite;

import java.util.Set;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;

/** Takes the given items out of every generated chest, so that players have to craft them. */
final class ChestLoot implements Listener {
    private final Set<Material> removed;

    ChestLoot(Set<Material> removed) {
        this.removed = removed;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLoot(LootGenerateEvent event) {
        event.getLoot().removeIf(item -> item != null && removed.contains(item.getType()));
    }
}
