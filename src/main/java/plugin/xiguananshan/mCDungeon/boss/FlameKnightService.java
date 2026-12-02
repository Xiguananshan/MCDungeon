package plugin.xiguananshan.mCDungeon.boss;

import org.bukkit.*;


import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;

import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.data.CornerData;
import plugin.xiguananshan.mCDungeon.ticks.BossService;

import java.util.*;

public class FlameKnightService extends BossService {
    private int next_skill_ticks;
    private SkillType next_skill;
    private final HashMap<Location, Material> locs;
    public boolean in_skill;
    public CornerData.Corner room;
    public FlameKnightService(LivingEntity entity, CornerData.Corner room) {
        next_skill_ticks = -1;
        next_skill = null;
        in_skill = false;
        this.room = room;
        this.locs = new HashMap<>();
        super(entity);
    }

    @Override
    public void run() {
        if(!getEntity().isValid()){
            World world = Bukkit.getWorld("world");
            assert world != null;
            Iterator<Map.Entry<Location,Material>> itr = locs.entrySet().iterator();
            while(itr.hasNext()){
                Map.Entry<Location,Material> entry = itr.next();
                world.setType(entry.getKey(),entry.getValue());
                itr.remove();
            }
            cancel();
            return;
        }
        Location core = getEntity().getLocation().clone().add(0,1,0);
        World world = getEntity().getWorld();
        for(int x = core.getBlockX() - 3; x <= core.getBlockX() + 3; x++){
            for(int y = core.getBlockY() - 3; y <= core.getBlockY() + 3; y++){
                for(int z = core.getBlockZ() - 3; z <= core.getBlockZ() + 3; z++){
                    Location l = new Location(world,x,y,z);
                    if(core.distanceSquared(l) > 9){
                        continue;
                    }
                    Material type = world.getType(l);
                    if(!type.isAir() && type != Material.LIGHT){
                        if(type != Material.OAK_LEAVES && type != Material.DARK_OAK_FENCE && type != Material.GOLD_INGOT && type != Material.BLUE_ICE)
                            locs.putIfAbsent(l,type);
                    }
                }
            }
        }
        Iterator<Map.Entry<Location,Material>> itr = locs.entrySet().iterator();
        while(itr.hasNext()){
            Map.Entry<Location,Material> entry = itr.next();
            if(core.distanceSquared(entry.getKey()) > 9){
                entry.getKey().getBlock().setType(entry.getValue(),false);
                itr.remove();
            }else{
                if(!world.getType(entry.getKey()).isAir())
                    entry.getKey().getBlock().setType(Material.NETHERRACK,false);
            }
        }
        for(Player p : Bukkit.getOnlinePlayers()){
            if(ToolClass.game_players.contains(p.getUniqueId()) && ! ToolClass.died_players.contains(p.getUniqueId())){
                if(p.getLocation().getBlock().getRelative(BlockFace.DOWN).getType() == Material.NETHERRACK){
                    p.setFireTicks(40);
                }
            }
        }


        if(next_skill_ticks <=0 && !in_skill && next_skill == null){
            Random random = new Random();
            next_skill_ticks = random.nextInt(150)+100;
            next_skill = SkillType.values()[random.nextInt(SkillType.values().length)];
            in_skill = false;
        }
        if(next_skill != null && next_skill_ticks > 0){
            next_skill_ticks--;
        }
        if(next_skill_ticks<=0 && next_skill != null && !in_skill){
            in_skill = true;
            switch (next_skill){
                case SPAWN -> new SpawnService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
                case TURN -> new TurnService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
                case SHOOT -> new ShootService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
                case THROW -> new ThrowService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
            }
            new ThrowService(this).runTaskTimer(ToolClass.PLUGIN,0,1);
            next_skill = null;
        }
        super.run();
    }

    static class SpawnService extends BukkitRunnable {
        private final FlameKnightService service;
        private int ticks;
        public SpawnService(FlameKnightService service) {
            this.service =  service;
            this.ticks = 0;
        }
        @Override
        public void run() {
            if(!service.getEntity().isValid()){
                service.in_skill = false;
                cancel();
                return;
            }
            World world = Bukkit.getWorld("world");
            assert world != null;
            if(ticks == 0){
                service.getEntity().setAI(false);

            }
            if(ticks%20 == 0){
                ToolClass.fillCubeWithParticles(service.getEntity().getWorld(), service.getEntity().getLocation(),2,25, Particle.ANGRY_VILLAGER);
            }
            if(ticks>=60){
                for(int i = 0;i<4;i++){
                     Mob mob = ToolClass.SummonEntity(world,service.getEntity().getLocation(),
                            ToolClass.fromEquipment(
                                    Material.WITHER_SKELETON_SKULL,
                                    Material.LEATHER_CHESTPLATE,
                                    Material.LEATHER_LEGGINGS,
                                    Material.LEATHER_BOOTS,
                                    Material.STONE_SWORD
                            ),
                            true,
                            200,
                            Zombie.class
                    );
                    new SpawnerService(mob).runTaskTimer(ToolClass.PLUGIN,0,20);
                }
                service.getEntity().setAI(true);
                service.in_skill = false;
                cancel();
                return;
            }
            ticks++;
        }
        static class SpawnerService extends BukkitRunnable{
            private final Mob mob;
            public SpawnerService(Mob mob){
                this.mob = mob;
            }
            @Override
            public void run() {
                if(!mob.isValid()){
                    cancel();
                    return;
                }
                mob.launchProjectile(WitherSkull.class);
            }
        }
    }
    static class ShootService extends BukkitRunnable{
        private final FlameKnightService service;
        private final List<ItemDisplay> sword;
        private int ticks;
        public ShootService(FlameKnightService service){
            this.service = service;
            this.sword = new ArrayList<>();
            this.ticks = 0;
        }
        @Override
        public void run() {
            if(!service.getEntity().isValid()){
                for(ItemDisplay display : sword){
                    display.remove();
                }
            }
            if(ticks == 0){
                World world = service.getEntity().getWorld();
                world.playSound(service.getEntity().getLocation(),Sound.BLOCK_ENCHANTMENT_TABLE_USE,3,1);
                for(int i = 0;i<6;i++){
                    float angle = (float) Math.PI/3*i;
                    ItemDisplay display = world.spawn(new Location(world,service.getEntity().getX()+2f*Math.sin(angle),service.getEntity().getY()+1.5f,service.getEntity().getZ()+2f*Math.cos(angle)),ItemDisplay.class);
                    display.setItemStack(new ItemStack(Material.NETHERITE_SWORD));
                    display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.GUI);
                    display.setBillboard(Display.Billboard.FIXED);
                    display.setRotation(0f,0f);
                    Transformation transformation = display.getTransformation();
                    transformation.getScale().set(0.8f);
                    display.setTransformation(transformation);
                    PointSword(display,angle);
                    sword.add(display);
                }
            }
            if(ticks >= 0 && ticks<= 30){
                World world = service.getEntity().getWorld();

                for(int i = 0;i<6;i++){
                    ItemDisplay display = sword.get(i);
                    float offset = (float) Math.PI/3*i + ticks/20f;
                    Location loc = new Location(world,service.getEntity().getX()+2f*Math.sin(offset),service.getEntity().getY()+1.5f,service.getEntity().getZ()+2f*Math.cos(offset));
                    display.teleport(loc);
                    PointSword(display,offset);
                }
            }
            if(ticks == 30){
                service.getEntity().getWorld().playSound(service.getEntity().getLocation(),Sound.ENTITY_ARROW_SHOOT,3,1);
                for(int i = 0;i<6;i++){
                    ItemDisplay display = sword.get(i);
                    float offset = (float) Math.PI/3*i+ticks/20f;
                    new SwordService(service,display,new Vector2f( 15f*(float)Math.sin(offset),15f*(float) Math.cos(offset))).runTaskTimer(ToolClass.PLUGIN,0,1);

                }
                service.in_skill = false;
                cancel();
            }
            this.ticks++;
        }

        public static void PointSword(ItemDisplay display,float angle){
            Transformation transformation = display.getTransformation();
            Quaternionf rotation = new Quaternionf()
                    .rotateY(angle)
                    .rotateX((float)Math.PI/2f)
                    .rotateZ(-(float)Math.PI/4f);
            transformation.getLeftRotation().set(rotation);
            display.setTransformation(transformation);
        }
        static class SwordService extends BukkitRunnable{
           private final FlameKnightService service;
           private final ItemDisplay display;
           private final Vector2f vec;
            public SwordService(FlameKnightService service,ItemDisplay display,Vector2f vec){
                this.service = service;
                this.display = display;
                this.vec = vec;
            }
            @Override
            public void run() {
                Location loc = display.getLocation();
                loc.add(vec.x/20f,0,vec.y/20f);
                display.teleport(loc);
                World world = loc.getWorld();
                if(!world.getType(loc).isAir()){
                    world.spawnParticle(Particle.EXPLOSION,loc,15);
                    world.playSound(loc,Sound.ENTITY_GENERIC_EXPLODE,3,1);
                    display.remove();
                    cancel();
                    return;
                }
                double x,y,z;
                x = loc.x();
                y = loc.y();
                z = loc.z();
                if(!(x>=service.room.minx && x<=service.room.maxx && y>=service.room.miny && y<= service.room.maxy && z>= service.room.minz && z<= service.room.maxz)){
                    world.spawnParticle(Particle.EXPLOSION,loc,15);
                    world.playSound(loc,Sound.ENTITY_GENERIC_EXPLODE,3,1);
                    display.remove();
                    cancel();
                    return;
                }
                List<Entity> nearby = display.getNearbyEntities(1.0,1.0,1.0);
                boolean flag = false;
                for(Entity e : nearby){
                    if(e instanceof Player player
                            && ToolClass.game_players.contains(player.getUniqueId())
                            && !ToolClass.died_players.contains(player.getUniqueId())){
                        player.damage(5);
                        flag = true;
                    }
                }
                if(flag){
                    world.spawnParticle(Particle.EXPLOSION,loc,15);
                    world.playSound(loc,Sound.ENTITY_GENERIC_EXPLODE,3,1);
                    display.remove();
                    cancel();
                }
            }
        }
    }
    static class ThrowService extends BukkitRunnable{
        private final FlameKnightService service;
        private int ticks;
        private final HashSet<FallingBlock> blocks;
        public ThrowService(FlameKnightService service){
            this.service = service;
            this.ticks = 0;
            this.blocks = new HashSet<>();
        }

        @Override
        public void run() {
            if(ticks == 0){
                World world = service.getEntity().getWorld();
                world.playSound(service.getEntity().getLocation(),Sound.BLOCK_FIRE_EXTINGUISH,3,1);
                for(Player p : Bukkit.getOnlinePlayers()){
                    if(ToolClass.game_players.contains(p.getUniqueId()) && !ToolClass.died_players.contains(p.getUniqueId())){
                        Vector vec = CalcMeteorVec(service.getEntity().getLocation(),p.getLocation());
                        if(vec == null){
                            continue;
                        }
                        FallingBlock block = world.spawn(service.getEntity().getLocation().clone().add(0,1.5,0),FallingBlock.class);
                        block.setBlockData(Bukkit.createBlockData(Material.MAGMA_BLOCK));
                        block.setDropItem(false);
                        block.setHurtEntities(false);
                        block.setCancelDrop(true);
                        block.setVelocity(vec);
                        blocks.add(block);
                    }
                }

            }
            Iterator<FallingBlock> itr = blocks.iterator();
            while(itr.hasNext()){
                FallingBlock block = itr.next();
                if(block.isOnGround()){
                    List<Entity> entities = block.getNearbyEntities(3.5,3.5,3.5);
                    for(Entity entity : entities){
                        if(entity instanceof LivingEntity l && ToolClass.game_players.contains(l.getUniqueId()) && !ToolClass.died_players.contains(l.getUniqueId())){
                            l.damage(6);
                            l.setFireTicks(40);
                        }
                    }
                    block.getWorld().playSound(block.getLocation(),Sound.ENTITY_GENERIC_EXPLODE,3,1);
                    ToolClass.fillCubeWithParticles(block.getWorld(),block.getLocation(),3.5f,20,Particle.EXPLOSION);
                    itr.remove();
                }
            }
            ticks++;
            if(blocks.isEmpty()){
                service.in_skill = false;
                cancel();
            }
        }
    }
    static class TurnService extends BukkitRunnable{
        private final FlameKnightService service;
        private int ticks;
        public TurnService(FlameKnightService service){
            this.service = service;
            this.ticks = 0;
        }

        @Override
        public void run() {
            if(!service.getEntity().isValid()){
                cancel();
                return;
            }
            World world = service.getEntity().getWorld();
            if(ticks == 0){
                service.getEntity().teleport(new Location(
                        world,
                        service.room.minx + 14,
                        service.room.miny + 1,
                        service.room.minz + 14,
                        0f,
                        0f));
                service.getEntity().setAI(false);
                world.playSound(service.getEntity().getLocation(),Sound.ENTITY_ENDERMAN_TELEPORT,3,1);
            }
            if(ticks<=400){
                float angle = (float) Math.toRadians(ticks * 1.8f);
                Vector vec = new Vector(Math.sin(angle), 0, Math.cos(angle));
                Location origin = service.getEntity().getLocation().clone().add(0,1.2d,0);

                for(int i = 1;i<=18;i++){
                    world.spawnParticle(
                            Particle.FLAME,
                            origin.clone().add(vec.clone().multiply(i)),
                            1,0,0,0,0);
                }

                if(ticks%10==0){
                    List<Entity> entities = ToolClass.GetCyEntity(origin.toVector(),world,vec,18f,2.5f);
                    for(Entity e : entities){
                        if(e instanceof LivingEntity l
                                && ToolClass.game_players.contains(l.getUniqueId())
                                && !ToolClass.died_players.contains(l.getUniqueId())){
                            l.damage(2f);
                            l.setFireTicks(40);
                        }
                    }
                }
            }
            if(ticks>400){
                service.getEntity().setAI(true);
                service.in_skill = false;
                cancel();
            }
            this.ticks++;

        }
    }
    @Nullable
    static Vector CalcMeteorVec(Location start,Location goal){
        double vy = 0.55d;
        double g = 0.08d;
        double dy = goal.getY() - start.getY();
        if(dy > 3){
            return null;
        }
        double delta = (vy*vy) - (0.16*dy);
        if(delta < 0){
            return null;
        }
        double t = (vy+Math.sqrt(delta))/g;
        double dx = goal.getX() - start.getX();
        double dz = goal.getZ() - start.getZ();
        double x = 49.0 * (1-Math.pow(0.98,t));
        double vx = dx / x;
        double vz = dz / x;
        return new Vector(vx,vy,vz);
    }
    enum SkillType{
        SPAWN,
        SHOOT,
        TURN,
        THROW
    }
}
