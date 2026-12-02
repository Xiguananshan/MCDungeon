package plugin.xiguananshan.mCDungeon.ticks;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.enums.DamageType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class FreezeTicksTimer extends BukkitRunnable {
    private final Map<UUID,Location> frozenBlockLocations = new HashMap<>();
    private final Map<UUID,BlockData> originalBlocks = new HashMap<>();

    private void restoreBlock(UUID uuid){
        Location loc = frozenBlockLocations.remove(uuid);
        if(loc == null){
            originalBlocks.remove(uuid);
            return;
        }
        Block block = loc.getWorld().getBlockAt(loc);
        if(block.getType() == Material.BLUE_ICE){
            BlockData original = originalBlocks.remove(uuid);
            if(original != null){
                block.setBlockData(original, false);
            }else{
                block.setType(Material.AIR, false);
            }
        }else{
            originalBlocks.remove(uuid);
        }
    }

    @Override
    public void run() {
        for(UUID uuid : ToolClass.freeze_tick.keySet()){
            Integer ticks = ToolClass.freeze_tick.get(uuid);
            ticks--;
            ToolClass.freeze_tick.replace(uuid,ticks);
            if(!ToolClass.entity_type.containsKey(uuid)){
                ToolClass.entity_type.put(uuid,new HashSet<>(){{
                    add(DamageType.ICE);
                }});
                ToolClass.element_type.put(uuid,new HashMap<>(){{put(DamageType.ICE,1);}});
            }else{
                ToolClass.entity_type.get(uuid).add(DamageType.ICE);
                ToolClass.element_type.get(uuid).put(DamageType.ICE,1);
            }

            Entity entity = Bukkit.getEntity(uuid);
            if(entity instanceof LivingEntity l){
                if(!frozenBlockLocations.containsKey(uuid)){
                    Block block = l.getLocation().getBlock();
                    // 只冻结空气，避免把地板/墙替换成蓝冰后再删除
                    if(block.getType().isAir()){
                        frozenBlockLocations.put(uuid, block.getLocation());
                        originalBlocks.put(uuid, block.getBlockData().clone());
                        block.setBlockData(Bukkit.createBlockData(Material.BLUE_ICE), false);
                    }
                }
                l.setAI(false);
                l.setVelocity(new Vector(0,0,0));
            }

            if(ticks<=0){
                restoreBlock(uuid);
                if(entity instanceof LivingEntity l){
                    l.setAI(true);
                }
                ToolClass.freeze_tick.remove(uuid);
                return;
            }
        }
    }
}
