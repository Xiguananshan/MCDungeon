package plugin.xiguananshan.mCDungeon.listeners;

import com.jeff_media.morepersistentdatatypes.DataType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.SlimeSplitEvent;
import org.bukkit.persistence.PersistentDataType;
import plugin.xiguananshan.mCDungeon.ToolClass;

import java.util.Map;
import java.util.UUID;

public class CubeMobSplitListener implements Listener {
    private static Map<Location, UUID> locationUUIDMap;
    @EventHandler
    public void Split(SlimeSplitEvent e){
        if(e.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("boss"))){
            locationUUIDMap.put(normalize(e.getEntity().getLocation()),e.getEntity().getUniqueId());
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void Spawn(CreatureSpawnEvent e){
        if(e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.SLIME_SPLIT){
            UUID uuid = locationUUIDMap.get(normalize(e.getEntity().getLocation()));
            if(uuid != null){
                Entity parent = Bukkit.getEntity(uuid);
                if(parent != null){
                    if(parent.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("LavaKingSpawn"))){
                        e.getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("entity"), PersistentDataType.BOOLEAN,true);
                        e.getEntity().setCustomNameVisible(true);
                        e.getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("all_defence"), DataType.STRING_ARRAY,new String[]{"FIRE"});
                        e.getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("element_entity"),PersistentDataType.BOOLEAN,true);
                        Integer h = parent.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("max_health"),PersistentDataType.INTEGER);
                        if(h!=null)
                            e.getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,(int)Math.ceil(h/2.0f));
                        else
                            e.getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,300);
                    }
                }
            }
        }
    }

    private Location normalize(Location loc) {
        return new Location(loc.getWorld(),
                Math.round(loc.getX() * 100.0) / 100.0,
                Math.round(loc.getY() * 100.0) / 100.0,
                Math.round(loc.getZ() * 100.0) / 100.0);
    }
}
