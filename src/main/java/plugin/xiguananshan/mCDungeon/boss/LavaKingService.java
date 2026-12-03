package plugin.xiguananshan.mCDungeon.boss;

import com.jeff_media.morepersistentdatatypes.DataType;
import org.bukkit.*;

import org.bukkit.craftbukkit.entity.CraftZombie;
import org.bukkit.entity.*;

import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.data.CornerData;
import plugin.xiguananshan.mCDungeon.ticks.BossService;
import plugin.xiguananshan.mCDungeon.ticks.LavaKingHealService;

import java.util.List;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class LavaKingService extends BossService {
    private int next_skill_ticks;
    private SkillType next_skill;
    public boolean in_skill;
    public CornerData.Corner room;
    private int ticks;
    public LavaKingService(LivingEntity entity, CornerData.Corner room) {
        next_skill_ticks = -1;
        next_skill = null;
        in_skill = false;
        this.room = room;
        this.ticks = 0;
        super(entity);
    }
    @Override
    public void run() {
        if(ticks%10==0){
            List<Entity> entities = getEntity().getNearbyEntities(4,4,4);
            for(Entity entity : entities){
                if(entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("LavaKingHealSpawn"))){
                    Vector step = getEntity().getLocation().subtract(entity.getLocation().clone().add(0,1.8,0)).toVector().normalize();
                    for(double i = 0;i<=getEntity().getLocation().subtract(entity.getLocation().clone().add(0,1.8,0)).toVector().length();i+=0.5f){
                        Location loc = entity.getLocation().clone().clone().add(0,1.8,0).add(step.clone().multiply(i));
                        getEntity().getWorld().spawnParticle(Particle.DUST,loc,1,new Particle.DustOptions(Color.RED,2));
                    }
                    Integer h = getEntity().getPersistentDataContainer().get(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER);
                    if(h!=null){
                        h+=50;
                        if(h > 34000){
                            h = 34000;
                        }
                        getEntity().getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,h);
                    }
                }
            }
        }
        ticks++;
        if(next_skill_ticks <=0 && !in_skill && next_skill == null){
            Random random = new Random();
            next_skill_ticks = random.nextInt(250)+200;
            next_skill = SkillType.values()[random.nextInt(ZombieKingService.SkillType.values().length)];
            in_skill = false;
        }
        if(next_skill != null && next_skill_ticks > 0){
            next_skill_ticks--;
        }
        if(next_skill_ticks<=0 && next_skill != null && !in_skill){
            in_skill = true;
            new SpawnService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
            next_skill = null;
        }
        super.run();
    }
    static class HealService extends BukkitRunnable {
        private final LavaKingService service;
        public HealService(LavaKingService service){
            this.service = service;
        }
        @Override
        public void run() {
            ToolClass.fillCubeWithParticles(service.getEntity().getWorld(),service.getEntity().getBoundingBox().getCenter().toLocation(service.getEntity().getWorld()),5,45, Particle.HAPPY_VILLAGER);
            for(int i = 0;i<4;i++){
                double angle = ThreadLocalRandom.current().nextDouble() * 2 * Math.PI;
                double r = 4 * Math.sqrt(ThreadLocalRandom.current().nextDouble());

                double x = Double.MAX_VALUE;
                double z = Double.MAX_VALUE;
                double k = 10000;

                do{
                   x = service.getEntity().getX() + r * Math.cos(angle);
                   z = service.getEntity().getZ() + r * Math.sin(angle);
                   k--;
                }while(!(x>service.room.minx&&x<service.room.maxx&&z>service.room.minz&&z<service.room.maxz) && k>0);
                if(x>service.room.minx&&x<service.room.maxx&&z>service.room.minz&&z<service.room.maxz){
                    Zombie zombie = service.getEntity().getWorld().spawn(new Location(service.getEntity().getWorld(),x,101,z), Zombie.class);
                    zombie.setAI(false);
                    CraftZombie craftZombie = (CraftZombie) zombie;
                    net.minecraft.world.entity.monster.zombie.Zombie nmsZombie = craftZombie.getHandle();
                    nmsZombie.setBaby(false);
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("entity"), PersistentDataType.BOOLEAN,true);
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"), PersistentDataType.INTEGER,10);
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("LavaKingHealSpawn"),PersistentDataType.BOOLEAN,true);
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING,"FIRE");
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,10f);
                    zombie.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN,true);
                    EntityEquipment equipment = zombie.getEquipment();
                    equipment.setHelmetDropChance(0.0F);
                    equipment.setChestplateDropChance(0.0F);
                    equipment.setLeggingsDropChance(0.0F);
                    equipment.setBootsDropChance(0.0F);
                    equipment.setItemInMainHandDropChance(0.0F);
                    equipment.setHelmet(new ItemStack(Material.MAGMA_BLOCK));
                    zombie.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY,Integer.MAX_VALUE,0,false,false));
                    TextDisplay nameDisplay = zombie.getWorld().spawn(zombie.getLocation().add(0, 1.5, 0), TextDisplay.class, display -> {
                        display.setBillboard(Display.Billboard.CENTER);
                        display.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
                        display.setShadowed(true);
                    });
                    new LavaKingHealService(zombie,nameDisplay).runTaskTimer(ToolClass.PLUGIN,0,1);

                }



            }
            service.getEntity().getWorld().playSound(service.getEntity().getLocation(), Sound.ENTITY_MAGMA_CUBE_DEATH,4,1);
            service.in_skill = false;
            cancel();
        }
    }
    static class SpawnService extends BukkitRunnable{
        private final LavaKingService service;
        private int spawn_tick;
        public SpawnService(LavaKingService service){
            this.service = service;
            spawn_tick = 60;
        }
        @Override
        public void run() {
            LivingEntity entity = service.getEntity();
            if(!entity.isValid()){
                cancel();
                return;
            }
            entity.setAI(false);
            if(spawn_tick%20 == 0){
                ToolClass.fillCubeWithParticles(entity.getWorld(), entity.getLocation(),2,25,Particle.ANGRY_VILLAGER);
            }
            spawn_tick --;
            if(spawn_tick<=0){
                for(int i = 0;i<4;i++){
                    MagmaCube cube = (MagmaCube) ToolClass.SummonEntity(service.getEntity().getWorld(),service.getEntity().getLocation(),true,800,MagmaCube.class);
                    cube.setSize(2);
                    cube.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("LavaKingSpawn"),PersistentDataType.BOOLEAN,true);
                    cube.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("all_defence"), DataType.STRING_ARRAY,new String[]{"FIRE"});
                    cube.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("element_entity"),PersistentDataType.STRING,"FIRE");
                    cube.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("max_health"),PersistentDataType.INTEGER,800);
                }
                entity.setAI(true);
                service.in_skill = false;
                cancel();
            }
        }
    }

    enum SkillType{
        SPAWN,
        HEAL,
        JUMP,
        SHOOT
    }
}
