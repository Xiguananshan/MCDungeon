package plugin.xiguananshan.mCDungeon.listeners;

import com.jeff_media.morepersistentdatatypes.DataType;
import org.bukkit.entity.AbstractCubeMob;
import org.bukkit.entity.MagmaCube;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.SlimeSplitEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import plugin.xiguananshan.mCDungeon.ToolClass;

public class CubeMobSplitListener implements Listener {

    @EventHandler
    public void Split(SlimeSplitEvent event) {
        AbstractCubeMob parent = event.getEntity();

        if (parent.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("boss"))) {
            event.setCancelled(true);
            return;
        }

        if (!parent.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("LavaKingSpawn"))) {
            return;
        }


        event.setCancelled(true);

        int count = Math.max(2, event.getCount());
        int size = Math.max(1, parent.getSize() / 2);

        Integer maxHealth = parent.getPersistentDataContainer()
                .get(ToolClass.fromNamespaceKey("max_health"), PersistentDataType.INTEGER);
        int health = maxHealth != null ? Math.max(1, maxHealth / 2) : 300;

        for (int i = 0; i < count; i++) {
            parent.getWorld().spawn(parent.getLocation(), MagmaCube.class, cube -> {
                cube.setSize(size);
                cube.setAI(true);
                cube.setCustomNameVisible(true);

                PersistentDataContainer pdc = cube.getPersistentDataContainer();
                pdc.set(ToolClass.fromNamespaceKey("entity"), PersistentDataType.BOOLEAN, true);
                pdc.set(ToolClass.fromNamespaceKey("LavaKingSpawn"), PersistentDataType.BOOLEAN, true);
                pdc.set(ToolClass.fromNamespaceKey("all_defence"), DataType.STRING_ARRAY, new String[]{"FIRE"});
                pdc.set(ToolClass.fromNamespaceKey("element_entity"), PersistentDataType.STRING, "FIRE");
                pdc.set(ToolClass.fromNamespaceKey("health"), PersistentDataType.INTEGER, health);
                pdc.set(ToolClass.fromNamespaceKey("max_health"), PersistentDataType.INTEGER, health);
            });
        }
    }
}
