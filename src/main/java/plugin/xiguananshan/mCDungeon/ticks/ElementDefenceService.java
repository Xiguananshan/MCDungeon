package plugin.xiguananshan.mCDungeon.ticks;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.enums.DamageType;

import java.util.HashMap;
import java.util.HashSet;

public class ElementDefenceService extends BukkitRunnable {

    @Override
    public void run() {
        World world = Bukkit.getWorld("world");
        assert  world != null;
        for(Entity entity : world.getEntities()){
            if (entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("ElementStrongDefence"), PersistentDataType.STRING)) {
                DamageType t;
                try{
                    t = DamageType.valueOf(entity.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("ElementStrongDefence"), PersistentDataType.STRING));
                }catch (Exception _){
                    t = DamageType.PHYSIC;
                }
                if(!ToolClass.entity_type.containsKey(entity.getUniqueId())){
                    DamageType finalT = t;
                    ToolClass.entity_type.put(entity.getUniqueId(),new HashSet<>(){{
                        add(finalT);
                    }});
                    DamageType finalT1 = t;
                    ToolClass.element_type.put(entity.getUniqueId(),new HashMap<>(){{put(finalT1,1);}});
                }else{
                    ToolClass.entity_type.get(entity.getUniqueId()).add(t);
                    ToolClass.element_type.get(entity.getUniqueId()).put(t,1);
                }
            }else if(entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("ElementWeakDefence"), PersistentDataType.STRING)){
                DamageType t;
                try{
                    t = DamageType.valueOf(entity.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("ElementWeakDefence"), PersistentDataType.STRING));
                }catch (Exception _){
                    t = DamageType.PHYSIC;
                }
                if(!ToolClass.entity_type.containsKey(entity.getUniqueId())){
                    DamageType finalT = t;
                    ToolClass.entity_type.put(entity.getUniqueId(),new HashSet<>(){{
                        add(finalT);
                    }});
                    DamageType finalT1 = t;
                    ToolClass.element_type.put(entity.getUniqueId(),new HashMap<>(){{put(finalT1,1);}});
                }else{
                    ToolClass.entity_type.get(entity.getUniqueId()).add(t);
                    ToolClass.element_type.get(entity.getUniqueId()).put(t,1);
                }
            }else if(entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("element_entity"),PersistentDataType.STRING)){
                DamageType t;
                try{
                    t = DamageType.valueOf(entity.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("element_entity"), PersistentDataType.STRING));
                }catch (Exception _){
                    t = DamageType.PHYSIC;
                }
                if(!ToolClass.entity_type.containsKey(entity.getUniqueId())){
                    DamageType finalT = t;
                    ToolClass.entity_type.put(entity.getUniqueId(),new HashSet<>(){{
                        add(finalT);
                    }});
                    DamageType finalT1 = t;
                    ToolClass.element_type.put(entity.getUniqueId(),new HashMap<>(){{put(finalT1,1);}});
                }else{
                    ToolClass.entity_type.get(entity.getUniqueId()).add(t);
                    ToolClass.element_type.get(entity.getUniqueId()).put(t,1);
                }
            }
        }
    }
}
