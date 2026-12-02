package plugin.xiguananshan.mCDungeon.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;
import plugin.xiguananshan.mCDungeon.ToolClass;


public class ShopDisplayLoadListener implements Listener {

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof ItemDisplay display)) {
                continue;
            }
            Integer shopRound = display.getPersistentDataContainer()
                    .get(ToolClass.fromNamespaceKey("shop_round"), PersistentDataType.INTEGER);
            if (shopRound == null || !shopRound.equals(ToolClass.round)) {
                display.remove();
            }
        }
    }
}
