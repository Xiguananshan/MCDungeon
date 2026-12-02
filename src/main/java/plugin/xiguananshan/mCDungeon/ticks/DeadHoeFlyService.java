package plugin.xiguananshan.mCDungeon.ticks;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.enums.DamageType;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class DeadHoeFlyService extends BukkitRunnable {
    private final ItemDisplay display;
    private final Player player;
    private Vector vec;
    private boolean returning;
    private final HashSet<UUID> damaged;
    private int ticks;
    private Location goal;
    private final ItemStack stack;
    public DeadHoeFlyService(ItemDisplay display,Player player,Vector vec,ItemStack stack){
        this.display = display;
        this.player = player;
        this.vec = vec;
        this.returning = false;
        this.ticks = 0;
        this.damaged = new HashSet<>();
        this.goal = player.getEyeLocation();
        this.stack = stack;
    }
    @Override
    public void run() {
        PointHoe(display,ticks/5f);
        if(!returning){
            Location loc = display.getLocation();
            loc.add(vec.getX()/20f,vec.getY()/20f,vec.getZ()/20f);
            display.teleport(loc);
            World world = display.getWorld();
            if(!world.getType(loc).isAir()){
                damaged.clear();
                world.playSound(loc, Sound.BLOCK_ANVIL_PLACE,3,1);
                returning = true;
                return;
            }
            if(ticks > 400){
                damaged.clear();
                world.playSound(loc, Sound.BLOCK_ANVIL_PLACE,3,1);
                returning = true;
                return;
            }
        }
        if(returning){
            if(player.isValid())
                goal = player.getEyeLocation();
            Location loc = display.getLocation();
            Vector dir = goal.subtract(loc).toVector().normalize();
            vec = dir.multiply(15f);
            loc.add(vec.getX()/20f,vec.getY()/20f,vec.getZ()/20f);
            display.teleport(loc);
            List<Entity> entities = display.getNearbyEntities(1,1,1);
            for(Entity entity : entities) {
                if(entity.getUniqueId().equals(player.getUniqueId())){
                    player.getInventory().addItem(stack);
                    display.remove();
                    cancel();
                    return;
                }
            }
        }
        List<Entity> entities = display.getNearbyEntities(1.5,1.5,1.5);
        for(Entity entity : entities){
            if(entity instanceof LivingEntity l && l.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity")) && !damaged.contains(l.getUniqueId())){
                DamageType t;
                ItemMeta meta = stack.getItemMeta();
                try{
                    t = DamageType.valueOf(meta.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("element"), PersistentDataType.STRING));
                }catch (Exception _){
                    t = DamageType.PHYSIC;
                }
                ToolClass.Damage(l,player,240,t);
                int time = BleedingService.bleeding_ticks.get(l.getUniqueId()) != null ? BleedingService.bleeding_ticks.get(l.getUniqueId()) : 0;
                BleedingService.bleeding_ticks.put(l.getUniqueId(),Math.max(time,100));
                damaged.add(l.getUniqueId());
            }
        }
        ticks++;
    }
    private static void PointHoe(ItemDisplay display,float angle){
        Transformation transformation = display.getTransformation();
        Quaternionf rotation = new Quaternionf()
                .rotateY(angle)
                .rotateX((float)Math.PI/2f)
                .rotateZ(-(float)Math.PI/4f);
        transformation.getLeftRotation().set(rotation);
        display.setTransformation(transformation);
    }
}
