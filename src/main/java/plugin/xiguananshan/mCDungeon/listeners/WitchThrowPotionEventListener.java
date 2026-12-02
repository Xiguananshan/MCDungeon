package plugin.xiguananshan.mCDungeon.listeners;

import com.destroystokyo.paper.event.entity.WitchThrowPotionEvent;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Witch;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import plugin.xiguananshan.mCDungeon.ToolClass;

public class WitchThrowPotionEventListener implements Listener {
    @EventHandler
    public void a(WitchThrowPotionEvent e){
        if(e.getEntity().getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
            if (e.getPotion() != null) {
                PotionMeta meta = (PotionMeta) e.getPotion().getItemMeta();
                assert meta != null;
                for(PotionEffect effect : meta.getAllEffects()){
                    if(effect.getType().equals(PotionEffectType.INSTANT_DAMAGE)){
                        e.setCancelled(true);
                        return;
                    }
                }

            }

        }
    }
    @EventHandler
    public void b(ProjectileLaunchEvent e){
        if(e.getEntity() instanceof ThrownPotion potion){
            if(potion.getShooter() instanceof Witch witch){
                if(witch.getPersistentDataContainer().has(ToolClass.fromNamespaceKey("entity"))){
                    Vector vec = potion.getVelocity();
                    potion.setVelocity(vec.multiply(0.6f));
                }
            }
        }
    }
}
