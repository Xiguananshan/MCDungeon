package plugin.xiguananshan.mCDungeon.ticks;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitRunnable;
import plugin.xiguananshan.mCDungeon.ToolClass;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class BleedingService extends BukkitRunnable {
    private int ticks;
    public static final Map<UUID,Integer> bleeding_ticks = new HashMap<>();
    public BleedingService(){
        ticks = 0;
    }
    @Override
    public void run() {
        ticks++;
        if(ticks >= 20){
            for(UUID uuid : bleeding_ticks.keySet()){
                if(Bukkit.getEntity(uuid) != null){
                    Entity entity = Bukkit.getEntity(uuid);
                    if(entity instanceof LivingEntity e){
                        if(e.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                            e.getWorld().spawnParticle(Particle.BLOCK,e.getLocation(),25,Bukkit.createBlockData(Material.REDSTONE_BLOCK));
                            e.damage(40);
                            e.getWorld().playSound(e.getLocation(), Sound.BLOCK_STONE_BREAK,3,1);
                        }
                    }
                }
            }
            ticks = 0;
        }
        Iterator<Map.Entry<UUID,Integer>> itr = bleeding_ticks.entrySet().iterator();
        while(itr.hasNext()){
            Map.Entry<UUID,Integer> entry = itr.next();
            bleeding_ticks.compute(entry.getKey(),(_,v)->{
                assert  v != null;
                return v-1;
            });
            if(bleeding_ticks.get(entry.getKey()) <= 0){
                itr.remove();
            }
        }
    }
}
