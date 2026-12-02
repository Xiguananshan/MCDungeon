package plugin.xiguananshan.mCDungeon.ticks;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.enums.DamageType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class GrassSwordSkillService extends BukkitRunnable {
    private final Map<UUID, Location> locationMap = new HashMap<>();
    private final Map<UUID, Location> blockMap = new HashMap<>();
    private final Map<UUID, BlockData> originalBlockMap = new HashMap<>();

    private void restoreBlock(UUID uuid){
        Location loc = blockMap.get(uuid);
        if(loc != null){
            Block block = loc.getWorld().getBlockAt(loc);
            // 只有这里仍然是我们放的树叶时才恢复，绝不无条件 setType(AIR)
            if(block.getType() == Material.OAK_LEAVES){
                BlockData original = originalBlockMap.get(uuid);
                if(original != null){
                    block.setBlockData(original, false);
                }else{
                    block.setType(Material.AIR, false);
                }
            }
        }
        locationMap.remove(uuid);
        blockMap.remove(uuid);
        originalBlockMap.remove(uuid);
    }

    @Override
    public void run() {
        for(UUID uuid : ToolClass.grass_sword_skill_tick.keySet()){
            Entity entity = Bukkit.getEntity(uuid);
            if(entity == null){
                ToolClass.grass_sword_skill_tick.remove(uuid);
                Location loc = blockMap.get(uuid);
                if(loc != null){
                    World world = loc.getWorld();
                    world.spawnParticle(Particle.BLOCK, locationMap.getOrDefault(uuid, loc), 20, Bukkit.createBlockData(Material.OAK_LEAVES));
                    world.playSound(locationMap.getOrDefault(uuid, loc), Sound.BLOCK_LEAF_LITTER_BREAK,1,1);
                }
                restoreBlock(uuid);
                return;
            }
            if(!locationMap.containsKey(entity.getUniqueId())){
                locationMap.put(entity.getUniqueId(),entity.getLocation());
                Block block = entity.getWorld().getBlockAt(entity.getLocation().getBlockX(),entity.getLocation().getBlockY(),entity.getLocation().getBlockZ());
                // 只替换空气，避免把地板或墙替换成树叶
                if(block.getType().isAir()){
                    originalBlockMap.put(uuid, block.getBlockData().clone());
                    block.setType(Material.OAK_LEAVES,false);
                }
                blockMap.put(uuid, block.getLocation());
            }

            Integer ticks =  ToolClass.grass_sword_skill_tick.get(uuid);
            ticks--;
            ToolClass.grass_sword_skill_tick.replace(uuid,ticks);
            if(ticks <= 0){
                ToolClass.grass_sword_skill_tick.remove(uuid);
                Location loc = blockMap.get(uuid);
                if(loc != null){
                    entity.getWorld().spawnParticle(Particle.BLOCK,entity.getLocation(),20,Bukkit.createBlockData(Material.OAK_LEAVES));
                    entity.getWorld().playSound(entity.getLocation(), Sound.BLOCK_LEAF_LITTER_BREAK,1,1);
                }
                restoreBlock(uuid);
                Integer gk = ToolClass.entity_defence.get(uuid).get(DamageType.GRASS);
                ToolClass.entity_defence.get(uuid).replace(DamageType.GRASS,gk+240);
                return;
            }

            entity.teleport(locationMap.get(uuid));
            if(ToolClass.entity_type.containsKey(uuid)){
                ToolClass.entity_type.get(uuid).add(DamageType.GRASS);
                ToolClass.element_type.get(uuid).put(DamageType.GRASS,100);
            }else{
                ToolClass.entity_type.put(uuid,new HashSet<>(){{add(DamageType.GRASS);}});
                ToolClass.element_type.put(uuid,new HashMap<>(){{put(DamageType.GRASS,100);}});
            }

        }
    }
}
