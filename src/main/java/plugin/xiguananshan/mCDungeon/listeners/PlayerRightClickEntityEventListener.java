package plugin.xiguananshan.mCDungeon.listeners;

import com.jeff_media.morepersistentdatatypes.DataType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.data.ActivityRequest;

import java.util.UUID;


public class PlayerRightClickEntityEventListener implements Listener {
    @EventHandler
    public void run(PlayerInteractEntityEvent e){
        if(e.getHand() != EquipmentSlot.HAND) return;

        Entity entity = e.getRightClicked();
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if(pdc.has(ToolClass.fromNamespaceKey("player"))){
            e.setCancelled(true);
            return;
        }
        if(pdc.has(ToolClass.fromNamespaceKey("uuid"),PersistentDataType.STRING)){
            String uuid = pdc.get(ToolClass.fromNamespaceKey("uuid"),PersistentDataType.STRING);
            assert  uuid != null;
            UUID Uuid = UUID.fromString(uuid);
            if(ToolClass.requestMap.containsKey(Uuid)){
                ActivityRequest request = ToolClass.requestMap.get(Uuid);
                request.onRightClick(entity,e.getPlayer());
                e.setCancelled(true);
                return;
            }
        }
        if(pdc.has(ToolClass.fromNamespaceKey("outer"))){
            if(ToolClass.next_players.contains(e.getPlayer().getUniqueId())){
                ToolClass.next_players.remove(e.getPlayer().getUniqueId());
                e.getPlayer().sendMessage(Component.text("你已取消准备",NamedTextColor.RED));
                e.getPlayer().playSound(e.getPlayer(),Sound.BLOCK_NOTE_BLOCK_HARP,3,1);
            }else{
                ToolClass.next_players.add(e.getPlayer().getUniqueId());
                e.getPlayer().sendMessage(Component.text("你已准备前往出口",NamedTextColor.GREEN));
                e.getPlayer().playSound(e.getPlayer(),Sound.ENTITY_EXPERIENCE_ORB_PICKUP,3,1);
            }
            e.setCancelled(true);
            if(ToolClass.next_players.size() >= ToolClass.game_players.size()){
                for(Player player : Bukkit.getOnlinePlayers()){
                    player.teleport(new Location(player.getWorld(),0.7f,1f,-2f));
                }
                ToolClass.NextRound();
            }
            return;
        }
        if(!pdc.has(ToolClass.fromNamespaceKey("shop"))) return;

        Integer iron = pdc.get(ToolClass.fromNamespaceKey("iron"), PersistentDataType.INTEGER);
        Integer gold = pdc.get(ToolClass.fromNamespaceKey("gold"),PersistentDataType.INTEGER);
        ItemStack out = pdc.get(ToolClass.fromNamespaceKey("out"), DataType.ITEM_STACK);
        Boolean limited = pdc.get(ToolClass.fromNamespaceKey("limited"),PersistentDataType.BOOLEAN);
        if(iron == null || gold == null || out == null || limited == null) return;

        Player player = e.getPlayer();
        if(!ToolClass.CheckItem(player, Material.IRON_INGOT,iron) || !ToolClass.CheckItem(player,Material.GOLD_INGOT,gold)){
            player.sendMessage(Component.text("资源不足", NamedTextColor.RED));
            player.playSound(player,Sound.BLOCK_NOTE_BLOCK_HARP,1,1);
            return;
        }

        e.setCancelled(true);
        ToolClass.ClearItem(player,Material.IRON_INGOT,iron);
        ToolClass.ClearItem(player,Material.GOLD_INGOT,gold);
        player.getInventory().addItem(ToolClass.fromItem(out));
        player.sendMessage(Component.text("购买成功", NamedTextColor.GREEN));
        player.playSound(player,Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);

        if(limited){
            removeLinked(pdc,"shop_item");
            removeLinked(pdc,"shop_text");
            entity.getWorld().spawnParticle(Particle.POOF,entity.getLocation(),25);
            entity.remove();
        }
    }

    private static void removeLinked(PersistentDataContainer pdc, String key){
        String uuid = pdc.get(ToolClass.fromNamespaceKey(key),PersistentDataType.STRING);
        if(uuid == null) return;
        try{
            Entity linked = Bukkit.getEntity(UUID.fromString(uuid));
            if(linked != null) linked.remove();
        }catch(IllegalArgumentException ignored){
        }
    }
}
