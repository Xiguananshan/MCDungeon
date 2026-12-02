package plugin.xiguananshan.mCDungeon.listeners;

import com.jeff_media.morepersistentdatatypes.DataType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.network.protocol.Packet;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.eclipse.aether.internal.impl.resolution.TrustedChecksumsArtifactResolverPostProcessor;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.data.DataModify;
import plugin.xiguananshan.mCDungeon.enums.DamageType;
import plugin.xiguananshan.mCDungeon.events.GunShotEvent;

import plugin.xiguananshan.mCDungeon.ticks.*;

import java.util.*;

public class EntityDamageEventListener implements Listener {
    @EventHandler
    public void run(EntityDamageEvent e){
        if(e.getEntity() instanceof Item){
            e.setCancelled(true);
        }
        if(e.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))
                && isFireBookFireballDamage(e)){
            e.setDamage(0);
            return;
        }
        if(e.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))
                && isIceBowArrowDamage(e)){
            e.setDamage(0);
            return;
        }

        if(e.getEntity() instanceof LivingEntity l){
            PersistentDataContainer pdc = l.getPersistentDataContainer();
            Player source = e.getDamageSource().getCausingEntity() instanceof Player p ? p : null;
            if(e.getEntity() instanceof Player p){
                Integer defence = ToolClass.defence.get(p.getUniqueId());
                e.setDamage(e.getDamage()*(1d-2/Math.PI*Math.atan(1/200f*defence)));
                return;
            }
            if(l.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("friend"))){
                if(e.getDamageSource().getCausingEntity() instanceof Player p){
                    e.setCancelled(true);
                    return;
                }
                Integer k = l.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER);
                if(k!=null){
                    k-=(int)Math.ceil(e.getDamage());
                    l.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,k);
                    e.setDamage(0);
                    if(k<=0){
                        l.setHealth(0);
                    }
                    return;
                }
            }
            if(e.getDamageSource().getCausingEntity() != null){
                if(e.getDamageSource().getCausingEntity() instanceof Player p){
                    ItemStack stack = p.getInventory().getItemInMainHand();
                    ItemMeta meta = stack.getItemMeta();
                    if(meta != null){
                        PersistentDataContainer pdc1 = meta.getPersistentDataContainer();
                        if(pdc1.has(ToolClass.fromNamespaceKey("sword"),PersistentDataType.INTEGER)){
                            Integer k = pdc1.get(ToolClass.fromNamespaceKey("sword"),PersistentDataType.INTEGER);
                            assert k!=null;
                            if(pdc1.has(ToolClass.fromNamespaceKey("element"),PersistentDataType.STRING)){
                                String ele = pdc1.get(ToolClass.fromNamespaceKey("element"),PersistentDataType.STRING);
                                if(pdc1.has(ToolClass.fromNamespaceKey("unstable_diamond")) && pdc1.has(ToolClass.fromNamespaceKey("high"),PersistentDataType.BOOLEAN)){
                                    Boolean b = pdc1.get(ToolClass.fromNamespaceKey("high"),PersistentDataType.BOOLEAN);
                                    assert b!=null;
                                    if(b){
                                        Random random = new Random();
                                        k = random.nextInt(201)+100;
                                    }
                                }
                                assert ele!=null;
                                try{
                                    float lv = ToolClass.getPlayerFloat(p.getUniqueId(),"lv");
                                    float la = ToolClass.getPlayerFloat(p.getUniqueId(),"la");
                                    if(pdc1.has(ToolClass.fromNamespaceKey("dead_hoe"))){
                                        if(BleedingService.bleeding_ticks.containsKey(e.getEntity().getUniqueId())){
                                            la+=40;
                                        }
                                    }
                                    double r = Math.random();
                                    if(r<lv/100f){
                                        k = (int)Math.ceil(k+(la/100f)*k);
                                        ToolClass.SpawnTextEntity(Component.text("暴击",NamedTextColor.DARK_RED), e.getEntity().getWorld(), e.getEntity().getLocation().clone().add(0,2.5,0));
                                    }
                                    DamageType type = DamageType.valueOf(ele);
                                    ToolClass.typeMap.put(l.getUniqueId(),type);
                                    ToolClass.playerMap.put(l.getUniqueId(),p.getUniqueId());
                                    Long ticks = ToolClass.sword_tick.get(l.getUniqueId());
                                    if(ticks == null) ticks = 0L;
                                    e.setDamage(System.currentTimeMillis() - ticks > 300 ? k : 1);
                                    if(pdc1.has(ToolClass.fromNamespaceKey("iron_sword"))){
                                        int t = BleedingService.bleeding_ticks.get(e.getEntity().getUniqueId()) != null ?  BleedingService.bleeding_ticks.get(e.getEntity().getUniqueId())  : 0;
                                        BleedingService.bleeding_ticks.put(e.getEntity().getUniqueId(),Math.max(t,60));
                                    }

                                    ToolClass.sword_tick.put(l.getUniqueId(),System.currentTimeMillis());
                                }catch (Exception ignor){
                                    ignor.printStackTrace();
                                }

                            }
                        }
                    }
                }
                Entity causingEntity = e.getDamageSource().getCausingEntity();
                if(causingEntity != null
                        && causingEntity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("friend"))){
                    e.setDamage(e.getDamage()*15);
                }
            }
            if(pdc.has(ToolClass.fromNamespaceKey("entity"))){
                if(e.getDamageSource().getCausingEntity() instanceof LivingEntity ll){
                    if(ll.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                        e.setCancelled(true);
                        return;
                    }
                }
                if(e.getDamageSource().getCausingEntity() instanceof LightningStrike strike){
                    if(strike.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("spawn"))){
                        e.setCancelled(true);
                        return;
                    }
                }

                if(e.getDamageSource().getCausingEntity() instanceof Player p){
                    if(p.getInventory().getItemInMainHand().getType() != Material.AIR){
                        ItemMeta m = p.getInventory().getItemInMainHand().getItemMeta();
                        assert m !=null;
                        if(m.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("null"))){
                            if(!pdc.has(ToolClass.fromNamespaceKey("boss"))){
                                    p.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
                                    if(l.getDeathSound() != null)
                                        p.getWorld().playSound(p.getLocation(),l.getDeathSound(),3,1);
                                    e.getEntity().remove();

                            }

                            return;
                        }
                    }
                }
                UUID damager = ToolClass.playerMap.get(l.getUniqueId());
                DamageType t = ToolClass.typeMap.get(l.getUniqueId());

                if(t==null) t=DamageType.PHYSIC;
                if(ToolClass.typeMap.containsKey(l.getUniqueId())){

                    ToolClass.playerMap.get(l.getUniqueId());

                    ToolClass.typeMap.remove(l.getUniqueId());
                    if(ToolClass.entity_defence.containsKey(e.getEntity().getUniqueId())){
                        Map<DamageType,Integer> ds = ToolClass.entity_defence.get(e.getEntity().getUniqueId());
                        if(ds.containsKey(t)){
                            Integer d = ds.get(t);
                            e.setDamage(e.getDamage()*(1d-2/Math.PI*Math.atan(1/200f*d)));
                        }
                    }
                    if(t!=DamageType.PHYSIC){
                        if(ToolClass.entity_type.containsKey(l.getUniqueId())){
                            HashSet<DamageType> types = ToolClass.entity_type.get(l.getUniqueId());
                            if(t != DamageType.EXPLODE)
                                types.add(t);
                            ToolClass.entity_type.replace(l.getUniqueId(),types);
                            Integer tt = ToolClass.element_type.get(l.getUniqueId()).get(t);
                            if(t == DamageType.AIR || t == DamageType.ROCK){
                                ToolClass.element_type.get(l.getUniqueId()).put(t,1);
                            }else if(t != DamageType.EXPLODE){
                                if(tt == null){
                                    ToolClass.element_type.get(l.getUniqueId()).put(t,200);
                                }else {
                                    ToolClass.element_type.get(l.getUniqueId()).put(t,Math.max(tt,200));
                                }

                            }

                            if(t == DamageType.WATER){
                                if(types.contains(DamageType.FIRE)){
                                    e.setDamage(e.getDamage()*2);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("蒸发", NamedTextColor.GOLD),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.FIRE){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.LIGHTNING)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).put(DamageType.LIGHTNING,400);
                                    ToolClass.SpawnTextEntity(Component.text("感电", NamedTextColor.LIGHT_PURPLE),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    e.setDamage(e.getDamage()*1.2f);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.LIGHTNING){
                                                f += (float)1/100f*(float) e.getDamage();
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.ICE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.SpawnTextEntity(Component.text("冻结", NamedTextColor.AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    if(!pdc.has(ToolClass.fromNamespaceKey("boss")))
                                        ToolClass.freeze_tick.put(l.getUniqueId(),40);
                                }else if(types.contains(DamageType.GRASS)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.SpawnTextEntity(Component.text("绽放", NamedTextColor.GREEN),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ItemStack stack = new ItemStack(Material.LIME_WOOL);
                                    Item item = l.getWorld().dropItemNaturally(l.getLocation(),stack);
                                    PersistentDataContainer pdc1 = item.getPersistentDataContainer();
                                    item.setPickupDelay(Integer.MAX_VALUE);
                                    pdc1.set(ToolClass.fromNamespaceKey("grass"),PersistentDataType.INTEGER,(int)(Math.ceil(e.getDamage())*0.8));
                                    ToolClass.grass_tick.put(item.getUniqueId(),60);
                                }
                            }else if(t == DamageType.FIRE) {
                                if (types.contains(DamageType.WATER)) {
                                    e.setDamage(e.getDamage() * 1.5f);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("蒸发", NamedTextColor.GOLD), l.getWorld(), l.getLocation().add(0, l.getHeight() + 0.2f, 0));
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.WATER){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.LIGHTNING)){
                                    if(damager != null){
                                        Player p = Bukkit.getPlayer(damager);
                                        if(p!=null){
                                            boolean exp_eps = false;
                                            for(ItemStack stack : p.getInventory()){
                                                if(stack != null){
                                                    ItemMeta meta = stack.getItemMeta();
                                                    assert meta != null;
                                                    if(meta.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("explode_express"))){
                                                        exp_eps = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            if(exp_eps){
                                                DataModifierService.AddModify(new DataModify(DataModify.Modifier.ADD,60,14.5f,"la",damager));
                                            }
                                        }
                                    }
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("超载", NamedTextColor.LIGHT_PURPLE),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    List<Entity> entities = l.getNearbyEntities(1.5,1.5,1.5);
                                    for(Entity entity : entities){
                                        if(entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity ll){
                                                ToolClass.typeMap.put(ll.getUniqueId(),DamageType.EXPLODE);
                                                ll.damage(e.getDamage()*0.8f);
                                            }
                                        }
                                    }
                                    ToolClass.typeMap.put(l.getUniqueId(),DamageType.EXPLODE);
                                    l.damage(e.getDamage()*0.8f);
                                    l.getWorld().spawnParticle(Particle.EXPLOSION,l.getLocation(),20);
                                    l.getWorld().playSound(l.getLocation(),Sound.ENTITY_GENERIC_EXPLODE,1,1);
                                }
                                else if(types.contains(DamageType.GRASS)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("燃烧", NamedTextColor.GOLD),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.grass_burn.put(l.getUniqueId(),5);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.GRASS){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.ICE)){
                                    e.setDamage(e.getDamage()*2);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    if(ToolClass.freeze_tick.containsKey(l.getUniqueId())){
                                        ToolClass.freeze_tick.replace(l.getUniqueId(),0);
                                    }
                                    ToolClass.SpawnTextEntity(Component.text("融化", NamedTextColor.GOLD),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.ICE){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }
                            }else if(t == DamageType.ICE){
                                if(types.contains(DamageType.WATER)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.SpawnTextEntity(Component.text("冻结", NamedTextColor.AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    if(!pdc.has(ToolClass.fromNamespaceKey("boss")))
                                        ToolClass.freeze_tick.put(l.getUniqueId(),40);
                                }else if(types.contains(DamageType.FIRE)){
                                    e.setDamage(e.getDamage()*1.5);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    if(ToolClass.freeze_tick.containsKey(l.getUniqueId())){
                                        ToolClass.freeze_tick.replace(l.getUniqueId(),0);
                                    }
                                    ToolClass.SpawnTextEntity(Component.text("融化", NamedTextColor.GOLD),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.FIRE){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.LIGHTNING)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.SpawnTextEntity(Component.text("超导", NamedTextColor.AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.physic_attack.put(l.getUniqueId(),60);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.LIGHTNING){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }

                            }else if(t == DamageType.AIR){
                                if(types.contains(DamageType.WATER)){

                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.SpawnTextEntity(Component.text("扩散", NamedTextColor.DARK_AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));

                                    List<Entity> entities = l.getNearbyEntities(2,2,2);
                                    for(Entity entity : entities){
                                        PersistentDataContainer pdc1 = entity.getPersistentDataContainer();
                                        if(pdc1.has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity el){
                                                ToolClass.typeMap.put(entity.getUniqueId(),DamageType.WATER);
                                                el.damage(e.getDamage()/2f);
                                            }
                                        }
                                    }
                                    ToolClass.fillCubeWithParticles(l.getWorld(),l.getLocation(),2,50,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.WATER),3));
                                    l.getWorld().playSound(l.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST,1,1);
                                }
                                if(types.contains(DamageType.FIRE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("扩散", NamedTextColor.DARK_AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));

                                    List<Entity> entities = l.getNearbyEntities(2,2,2);
                                    for(Entity entity : entities){
                                        PersistentDataContainer pdc1 = entity.getPersistentDataContainer();
                                        if(pdc1.has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity el){
                                                ToolClass.typeMap.put(entity.getUniqueId(),DamageType.FIRE);
                                                el.damage(e.getDamage()/2f);
                                            }
                                        }else if(pdc1.has(ToolClass.fromNamespaceKey("grass")) && entity instanceof Item){
                                            Collection<Entity> entities1 = entity.getNearbyEntities(1,1,1);
                                            for(Entity entity2 : entities1){
                                                if(entity2 instanceof LivingEntity ll){
                                                    if(ll.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                                                        ToolClass.typeMap.put(ll.getUniqueId(),DamageType.FIRE);
                                                        ll.damage(30);
                                                    }
                                                }
                                            }
                                            ToolClass.fillCubeWithParticles(entity.getWorld(),entity.getLocation(),0.8,10,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.FIRE),3));
                                            entity.getWorld().playSound(entity.getLocation(),Sound.BLOCK_GRASS_BREAK,1,1);
                                            entity.remove();
                                        }
                                    }
                                    ToolClass.fillCubeWithParticles(l.getWorld(),l.getLocation(),2,50,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.FIRE),3));
                                    l.getWorld().playSound(l.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST,1,1);
                                }
                                if(types.contains(DamageType.ICE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.SpawnTextEntity(Component.text("扩散", NamedTextColor.DARK_AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));

                                    List<Entity> entities = l.getNearbyEntities(2,2,2);
                                    for(Entity entity : entities){
                                        PersistentDataContainer pdc1 = entity.getPersistentDataContainer();
                                        if(pdc1.has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity el){
                                                ToolClass.typeMap.put(entity.getUniqueId(),DamageType.ICE);
                                                el.damage(e.getDamage()/2f);
                                            }
                                        }
                                    }
                                    ToolClass.fillCubeWithParticles(l.getWorld(),l.getLocation(),2,50,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.ICE),3));
                                    l.getWorld().playSound(l.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST,1,1);
                                }
                                if(types.contains(DamageType.LIGHTNING)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.AIR);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.SpawnTextEntity(Component.text("扩散", NamedTextColor.DARK_AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));

                                    List<Entity> entities = l.getNearbyEntities(2,2,2);
                                    for(Entity entity : entities){
                                        PersistentDataContainer pdc1 = entity.getPersistentDataContainer();
                                        if(pdc1.has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity el){
                                                ToolClass.typeMap.put(entity.getUniqueId(),DamageType.LIGHTNING);
                                                el.damage(e.getDamage()/2f);
                                            }
                                        }else if(pdc1.has(ToolClass.fromNamespaceKey("grass")) && entity instanceof Item){
                                            Collection<Entity> entities1 = entity.getNearbyEntities(8,8,8);
                                            LivingEntity goal = null;
                                            double min = Double.MAX_VALUE;
                                            for(Entity entity2 : entities1){
                                                if(entity2 instanceof LivingEntity ll){
                                                    if(ll.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                                                        if(ll.getLocation().distanceSquared(entity.getLocation())<=min){
                                                            min = ll.getLocation().distanceSquared(entity.getLocation());
                                                            goal = ll;

                                                        }
                                                    }
                                                }
                                            }
                                            if(goal != null){
                                                Integer d = entity.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("grass"),PersistentDataType.INTEGER);
                                                if(d != null)
                                                    new SeedLightningTickTimer(entity.getLocation(),goal,goal.getWorld(),d).runTaskTimer(ToolClass.PLUGIN,0,1);
                                            }
                                            ToolClass.fillCubeWithParticles(entity.getWorld(),entity.getLocation(),0.8,10,new Particle.DustOptions(Color.GREEN,3));
                                            entity.getWorld().playSound(entity.getLocation(),Sound.BLOCK_GRASS_BREAK,1,1);
                                            entity.remove();
                                        }
                                    }
                                    ToolClass.fillCubeWithParticles(l.getWorld(),l.getLocation(),2,50,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.LIGHTNING),3));
                                    l.getWorld().playSound(l.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST,1,1);
                                }
                            }else if(t == DamageType.GRASS){
                                if(types.contains(DamageType.WATER)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.SpawnTextEntity(Component.text("绽放", NamedTextColor.GREEN),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ItemStack stack = new ItemStack(Material.LIME_WOOL);
                                    Item item = l.getWorld().dropItemNaturally(l.getLocation(),stack);
                                    PersistentDataContainer pdc1 = item.getPersistentDataContainer();
                                    item.setPickupDelay(Integer.MAX_VALUE);
                                    pdc1.set(ToolClass.fromNamespaceKey("grass"),PersistentDataType.INTEGER,(int)(Math.ceil(e.getDamage())*0.8));
                                    ToolClass.grass_tick.put(item.getUniqueId(),60);
                                } else if (types.contains(DamageType.FIRE)) {
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.GRASS);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("燃烧", NamedTextColor.GOLD),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.grass_burn.put(l.getUniqueId(),5);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.FIRE){
                                                f += (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }

                                } else if(types.contains(DamageType.LIGHTNING)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).put(DamageType.GRASS,400);
                                    ToolClass.SpawnTextEntity(Component.text("原激化", NamedTextColor.GREEN ),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.typeMap.put(l.getUniqueId(),DamageType.GRASS);
                                    l.damage(e.getDamage()*1.2f);
                                }
                            }else if(t == DamageType.LIGHTNING){
                                if(types.contains(DamageType.WATER)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).put(DamageType.LIGHTNING,400);
                                    ToolClass.SpawnTextEntity(Component.text("感电", NamedTextColor.LIGHT_PURPLE),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    e.setDamage(e.getDamage()*1.2f);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.WATER){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.FIRE)){
                                    if(damager != null){
                                        Player p = Bukkit.getPlayer(damager);
                                        if(p!=null){
                                            boolean exp_eps = false;
                                            for(ItemStack stack : p.getInventory()){
                                                if(stack != null){
                                                    ItemMeta meta = stack.getItemMeta();
                                                    assert meta != null;
                                                    if(meta.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("explode_express"))){
                                                        exp_eps = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            if(exp_eps){
                                                DataModifierService.AddModify(new DataModify(DataModify.Modifier.ADD,60,14.5f,"la",damager));
                                            }
                                        }
                                    }
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.SpawnTextEntity(Component.text("超载", NamedTextColor.LIGHT_PURPLE),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    List<Entity> entities = l.getNearbyEntities(1.5,1.5,1.5);
                                    for(Entity entity : entities){
                                        if(entity.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                                            if(entity instanceof  LivingEntity ll){
                                                ToolClass.typeMap.put(ll.getUniqueId(),DamageType.EXPLODE);
                                                ll.damage(e.getDamage()*0.8f);
                                            }
                                        }
                                    }
                                    ToolClass.typeMap.put(l.getUniqueId(),DamageType.EXPLODE);
                                    l.damage(e.getDamage()*0.8f);
                                    l.getWorld().spawnParticle(Particle.EXPLOSION,l.getLocation(),20);
                                    l.getWorld().playSound(l.getLocation(),Sound.ENTITY_GENERIC_EXPLODE,1,1);
                                }else if(types.contains(DamageType.ICE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.SpawnTextEntity(Component.text("超导", NamedTextColor.AQUA),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.physic_attack.put(l.getUniqueId(),60);
                                    if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                                        Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                                        assert f!=null;
                                        if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                            DamageType kk;
                                            try{
                                                kk = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                            }catch (Exception _){
                                                kk = DamageType.PHYSIC;
                                            }
                                            if(kk == DamageType.ICE){
                                                f -= (float)Math.min(1/100f*e.getDamage(),6);
                                                pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                                if(f<=0){
                                                    if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                                        Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                                        assert b!=null;
                                                        if(b){
                                                            l.setHealth(0);
                                                            return;
                                                        }
                                                    }else{
                                                        pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                                        pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                                    }
                                                }
                                            }
                                            e.setDamage(0);
                                        }
                                    }
                                }else if(types.contains(DamageType.GRASS)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).put(DamageType.GRASS,400);
                                    ToolClass.SpawnTextEntity(Component.text("原激化", NamedTextColor.GREEN),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    ToolClass.typeMap.put(l.getUniqueId(),DamageType.GRASS);
                                    l.damage(e.getDamage()*1.2f);
                                }
                            }else if(t == DamageType.ROCK){
                                if(types.contains(DamageType.WATER)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.WATER);
                                    Item i = l.getWorld().dropItemNaturally(l.getLocation(),new ItemStack(Material.YELLOW_WOOL));
                                    i.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("rock"),PersistentDataType.INTEGER,(int)Math.ceil(e.getDamage()));
                                    ToolClass.SpawnTextEntity(Component.text("结晶", NamedTextColor.YELLOW ),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    new RockLifeTickTimer(100,i).runTaskTimer(ToolClass.PLUGIN,0,1);
                                }
                                if(types.contains(DamageType.FIRE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.FIRE);
                                    Item i = l.getWorld().dropItemNaturally(l.getLocation(),new ItemStack(Material.YELLOW_WOOL));
                                    i.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("rock"),PersistentDataType.INTEGER,(int)Math.ceil(e.getDamage()));
                                    ToolClass.SpawnTextEntity(Component.text("结晶", NamedTextColor.YELLOW ),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    new RockLifeTickTimer(100,i).runTaskTimer(ToolClass.PLUGIN,0,1);
                                }
                                if(types.contains(DamageType.ICE)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ICE);
                                    Item i = l.getWorld().dropItemNaturally(l.getLocation(),new ItemStack(Material.YELLOW_WOOL));
                                    i.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("rock"),PersistentDataType.INTEGER,(int)Math.ceil(e.getDamage()));
                                    ToolClass.SpawnTextEntity(Component.text("结晶", NamedTextColor.YELLOW ),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    new RockLifeTickTimer(100,i).runTaskTimer(ToolClass.PLUGIN,0,1);
                                }
                                if(types.contains(DamageType.LIGHTNING)){
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.ROCK);
                                    ToolClass.entity_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    ToolClass.element_type.get(l.getUniqueId()).remove(DamageType.LIGHTNING);
                                    Item i = l.getWorld().dropItemNaturally(l.getLocation(),new ItemStack(Material.YELLOW_WOOL));
                                    i.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("rock"),PersistentDataType.INTEGER,(int)Math.ceil(e.getDamage()));
                                    ToolClass.SpawnTextEntity(Component.text("结晶", NamedTextColor.YELLOW ),l.getWorld(),l.getLocation().add(0,l.getHeight()+0.2f,0));
                                    new RockLifeTickTimer(100,i).runTaskTimer(ToolClass.PLUGIN,0,1);
                                }
                            }

                        }else{
                            HashSet<DamageType> types = new HashSet<>();
                            if(t != DamageType.EXPLODE)
                                types.add(t);
                            ToolClass.entity_type.put(l.getUniqueId(),types);
                            DamageType finalT = t;
                            ToolClass.element_type.put(l.getUniqueId(),new HashMap<>(){{
                                if(finalT == DamageType.AIR || finalT == DamageType.ROCK){
                                    put(finalT,1);
                                }else if( finalT != DamageType.EXPLODE){
                                    put(finalT,200);
                                }
                            }});
                        }
                    }else{
                        if(ToolClass.physic_attack.containsKey(l.getUniqueId())){
                            e.setDamage(e.getDamage()*2);
                        }
                    }
                    if(pdc.has(ToolClass.fromNamespaceKey("all_defence"), DataType.STRING_ARRAY)){
                        String[] s = pdc.get(ToolClass.fromNamespaceKey("all_defence"),DataType.STRING_ARRAY);
                        assert s != null;
                        DamageType dt;
                        try{

                            for(String ss : s){
                                dt = DamageType.valueOf(ss);
                                if(dt == t){
                                    ToolClass.SpawnTextEntity(Component.text("免疫",NamedTextColor.GRAY),l.getWorld(),l.getLocation().clone().add(0,l.getHeight()+0.2f,0));
                                    e.setDamage(0);
                                    return;
                                }
                            }
                        } catch (IllegalArgumentException _) {

                        }
                    }
                    Bukkit.getPluginManager().callEvent(new GunShotEvent((int)Math.ceil(e.getDamage()), t,l,true,source));

                }else{
                    if(ToolClass.physic_attack.containsKey(l.getUniqueId())){
                        e.setDamage(e.getDamage()*2);
                    }
                    if(pdc.has(ToolClass.fromNamespaceKey("all_defence"), DataType.STRING_ARRAY)){
                        String[] s = pdc.get(ToolClass.fromNamespaceKey("all_defence"),DataType.STRING_ARRAY);
                        assert s != null;
                        DamageType dt;
                        try{

                            for(String ss : s){
                                dt = DamageType.valueOf(ss);
                                if(dt == t){
                                    ToolClass.SpawnTextEntity(Component.text("免疫",NamedTextColor.GRAY),l.getWorld(),l.getLocation().clone().add(0,l.getHeight()+0.2f,0));
                                    e.setDamage(0);
                                    return;
                                }
                            }
                        } catch (IllegalArgumentException _) {

                        }
                    }
                    Bukkit.getPluginManager().callEvent(new GunShotEvent((int)Math.ceil(e.getDamage()), DamageType.PHYSIC,l,true,source));
                }
                Integer health = pdc.get(ToolClass.fromNamespaceKey("health"), PersistentDataType.INTEGER);
                Integer d = pdc.get(ToolClass.fromNamespaceKey("NearProtect"),PersistentDataType.INTEGER);
                if(health != null){
                    if(d == null || d<=0){
                        if(pdc.has(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT)){
                            Float f = pdc.get(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT);
                            assert f!=null;
                            if(pdc.has(ToolClass.fromNamespaceKey("ElementStrongDefence"))){
                                DamageType tt;
                                try{
                                    tt = DamageType.valueOf(pdc.get(ToolClass.fromNamespaceKey("ElementStrongDefence"),PersistentDataType.STRING));
                                }catch (Exception _){
                                    tt = DamageType.PHYSIC;
                                }
                                if(t != tt){
                                    f -= (float)Math.min(1/100f*e.getDamage(),6);
                                    pdc.set(ToolClass.fromNamespaceKey("Defence"),PersistentDataType.FLOAT,f);
                                    if(f<=0){
                                        if(pdc.has(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN)){
                                            Boolean b = pdc.get(ToolClass.fromNamespaceKey("static"),PersistentDataType.BOOLEAN);
                                            assert b!=null;
                                            if(b){
                                                l.setHealth(0);
                                                return;
                                            }
                                        }else{
                                            pdc.remove(ToolClass.fromNamespaceKey("ElementStrongDefence"));
                                            pdc.remove(ToolClass.fromNamespaceKey("defence"));
                                        }
                                    }
                                }
                                e.setDamage(0);
                            }


                        }
                        health -= (int)Math.ceil(e.getDamage());
                        pdc.set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,health);
                        if(health <= 0){
                            Player p = null;
                            if (damager != null) {
                                p = Bukkit.getPlayer(damager);
                            }
                            if(p != null){
                                for(int slot = 0;slot<p.getInventory().getSize();slot++){
                                    ItemStack stack = p.getInventory().getItem(slot);
                                    if(stack != null){
                                        ItemMeta meta = stack.getItemMeta();
                                        assert meta != null;
                                        if(meta.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("health_container"))){
                                            Integer h = meta.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER);
                                            Integer pro = meta.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("process"),PersistentDataType.INTEGER);
                                            if(h!= null && pro != null){
                                                if(Math.random()<0.4){
                                                    pro += (int)Math.ceil(0.1*e.getDamage());
                                                    while(pro>=100){
                                                        pro-=100;
                                                        if(h<10){
                                                            h++;
                                                        }
                                                    }
                                                    meta.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("health"),PersistentDataType.INTEGER,h);
                                                    meta.getPersistentDataContainer().set(ToolClass.fromNamespaceKey("process"),PersistentDataType.INTEGER,pro);
                                                    List<Component> lore = meta.lore();
                                                    if(lore != null){
                                                        lore.set(4,Component.text("当前生命点：",NamedTextColor.YELLOW).append(Component.text(h,NamedTextColor.GREEN)).append(Component.text("/10",NamedTextColor.GREEN)));
                                                        lore.set(5,Component.text("当前充能进度：",NamedTextColor.YELLOW).append(Component.text(pro,NamedTextColor.GREEN)).append(Component.text("%",NamedTextColor.GREEN)));
                                                    }
                                                    meta.lore(lore);
                                                    stack.setItemMeta(meta);
                                                    p.getInventory().setItem(slot,stack);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if(l.getWorld().getBlockAt(l.getLocation()).getType() == Material.BLUE_ICE){
                                l.getWorld().setBlockData(l.getLocation(),Bukkit.createBlockData(Material.AIR));

                            }
                            ToolClass.freeze_tick.remove(l.getUniqueId());
                            l.setHealth(0f);
                        }
                    }else{
                        if(e.getDamageSource().getCausingEntity()  != null){
                            if(!e.getDamageSource().isIndirect()){
                                if(e.getDamageSource().getCausingEntity() instanceof Player){
                                    d -= (int)Math.ceil(e.getDamage());
                                    pdc.set(ToolClass.fromNamespaceKey("NearProtect"),PersistentDataType.INTEGER,d);
                                }
                            }
                        }
                    }


                }
                e.setDamage(0);
            }

        }
    }
    @EventHandler
    public void explode(EntityExplodeEvent e){
        if(e.getEntity() instanceof LargeFireball){
            e.blockList().clear();
            if(e.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("fire_book"))){
                List<Entity> entity = e.getEntity().getNearbyEntities(2,2,2);
                for(Entity entity1 :entity){
                    if(entity1.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("grass"))){
                        Collection<Entity> entities = entity1.getNearbyEntities(1,1,1);
                        for(Entity entity2 : entities){
                            if(entity2 instanceof LivingEntity ll){
                                if(ll.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                                    ToolClass.typeMap.put(ll.getUniqueId(),DamageType.FIRE);
                                    ll.damage(30);
                                }
                            }
                        }
                        ToolClass.fillCubeWithParticles(entity1.getWorld(),entity1.getLocation(),0.8,10,new Particle.DustOptions(ToolClass.typeColorMap.get(DamageType.FIRE),3));
                        entity1.getWorld().playSound(entity1.getLocation(),Sound.BLOCK_GRASS_BREAK,1,1);
                        entity1.remove();
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player || event.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("friend")))) return;
        if(event.getDamager() instanceof Player){
            event.setCancelled(true);
            return;
        }
        if (event.getDamager() instanceof Fireball fireball) {
            if (fireball.getPersistentDataContainer().has(
                    ToolClass.fromNamespaceKey("fire_book"), PersistentDataType.BOOLEAN)) {
                event.setCancelled(true);
                return;
            }
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                && event.getDamager() instanceof Fireball fireball) {
            if (fireball.getPersistentDataContainer().has(
                    ToolClass.fromNamespaceKey("fire_book"), PersistentDataType.BOOLEAN)) {
                event.setCancelled(true);
            }
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                && event.getDamager() instanceof Fireball fireball) {
            if (fireball.getPersistentDataContainer().has(
                    ToolClass.fromNamespaceKey("fire_book"), PersistentDataType.BOOLEAN)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFireballDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Fireball fireball)) return;
        Player source = fireball.getShooter() instanceof Player p ? p : null;
        if(!event.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
            return;
        }
        if (!fireball.getPersistentDataContainer().has(
                ToolClass.fromNamespaceKey("fire_book"), PersistentDataType.BOOLEAN)) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            if(event.getEntity() instanceof LivingEntity l){
                if (source != null) {
                    ToolClass.Damage(l, source, 110, DamageType.FIRE);
                }
            }
        }
        event.setDamage(0);
    }

    private static boolean isFireBookFireballDamage(EntityDamageEvent event) {
        return event instanceof EntityDamageByEntityEvent byEntity
                && isFireBookFireball(byEntity.getDamager());
    }

    private static boolean isFireBookFireball(Entity entity) {
        return entity instanceof Fireball fireball
                && fireball.getPersistentDataContainer().has(
                        ToolClass.fromNamespaceKey("fire_book"), PersistentDataType.BOOLEAN);
    }

    private static boolean isIceBowArrowDamage(EntityDamageEvent event) {
        return event instanceof EntityDamageByEntityEvent byEntity
                && isIceBowArrow(byEntity.getDamager());
    }

    private static boolean isIceBowArrow(Entity entity) {
        return entity instanceof AbstractArrow arrow
                && (arrow.getPersistentDataContainer().has(
                ToolClass.fromNamespaceKey("ice_bow_arrow"), PersistentDataType.BOOLEAN) || arrow.getPersistentDataContainer().has(
                ToolClass.fromNamespaceKey("ice_skill_arrow"), PersistentDataType.BOOLEAN));
    }

    @EventHandler
    public void Hit(ProjectileHitEvent e){
        if(e.getEntity() instanceof AbstractArrow arrow){
            Player source = arrow.getShooter() instanceof Player p ? p : null;
            if(arrow.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("ice_bow_arrow"))){
                if(e.getHitEntity() instanceof LivingEntity l){
                    if(l.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                        ToolClass.Damage(l, source, 300, DamageType.ICE);
                        e.getHitEntity().setVelocity(arrow.getVelocity().multiply(0.3f).setY(0.3f));
                    }
                }
            }
            if(arrow.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("ice_skill_arrow"))){
                if(e.getHitEntity() instanceof LivingEntity l){
                    if(l.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                        if (source != null) {
                            ToolClass.Damage(l, source, 150, DamageType.ICE);
                        }
                    }
                }
            }
        }
    }
}
