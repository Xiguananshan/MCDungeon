package plugin.xiguananshan.mCDungeon.ticks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import plugin.xiguananshan.mCDungeon.ToolClass;
import plugin.xiguananshan.mCDungeon.enums.DamageType;

public class LavaKingHealService extends BukkitRunnable {
    private final LivingEntity entity;
    private final TextDisplay display;
    public LavaKingHealService(LivingEntity entity,TextDisplay display){
        this.entity = entity;
        this.display = display;
    }
    @Override
    public void run() {
        if(!entity.isValid()){
            display.remove();
            cancel();
            return;
        }
        Float f = entity.getPersistentDataContainer().get(ToolClass.fromNamespaceKey("Defence"), PersistentDataType.FLOAT);
        if(f != null){
            Component text = Component.text("剩余火元素计量：", NamedTextColor.YELLOW).
                    append(Component.text(String.format("%.2f",f), NamedTextColor.nearestTo(TextColor.color(ToolClass.typeColorMap.get(DamageType.FIRE).asRGB()))));
            display.text(text);
        }
        display.teleport(entity.getLocation().clone().add(0,entity.getHeight()+0.5f,0));
    }
}
