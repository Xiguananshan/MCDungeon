package plugin.xiguananshan.mCDungeon.ticks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import plugin.xiguananshan.mCDungeon.ToolClass;

public class OutDoorService extends BukkitRunnable {
    private final Interaction interaction;
    private final TextDisplay display;
    private int ticks;
    public OutDoorService(Interaction interaction,TextDisplay display){
        this.interaction = interaction;
        this.ticks = 0;
        this.display = display;
    }
    @Override
    public void run() {
        if(!interaction.isValid()){
            cancel();
            return;
        }
        Location loc = interaction.getLocation().clone().add(0,2,0);
        interaction.getWorld().spawnParticle(Particle.DRIPPING_DRIPSTONE_WATER,loc.clone().add(Math.sin(3*ticks/20f),0,Math.cos(3*ticks/20f)),1);
        interaction.getWorld().spawnParticle(Particle.DRIPPING_DRIPSTONE_WATER,loc.clone().add(Math.sin(3*ticks/20f + 2*Math.PI/3),0,Math.cos(3*ticks/20f + 2*Math.PI/3)),1);
        interaction.getWorld().spawnParticle(Particle.DRIPPING_DRIPSTONE_WATER,loc.clone().add(Math.sin(3*ticks/20f + 4*Math.PI/3),0,Math.cos(3*ticks/20f + 4*Math.PI/3)),1);
        if(ticks % 5 == 0){
            for(double x = 0;x<=2;x+=0.5){
                interaction.getWorld().spawnParticle(Particle.DUST,loc.clone().add(0,-x,0),1,new Particle.DustOptions(Color.fromARGB(100,0,255,60),3));
            }
        }
        Component text = Component.text("出口", NamedTextColor.YELLOW)
                .appendNewline()
                .append(Component.text("右键准备前往出口",NamedTextColor.YELLOW))
                .appendNewline()
                .append(Component.text("当前已准备人数：",NamedTextColor.YELLOW).append(Component.text(ToolClass.next_players.size(),NamedTextColor.GREEN)).append(Component.text("/",NamedTextColor.GREEN)).append(Component.text(ToolClass.game_players.size(),NamedTextColor.GREEN)));
        display.text(text);
        ticks++;
    }
}
