package plugin.xiguananshan.mCDungeon.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import plugin.xiguananshan.mCDungeon.ToolClass;

public class TestGunCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if(sender instanceof Player p){
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.DefaultGun));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.WindSword));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.StoneBook));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.LightningGun));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.GrassSword));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.WaterBook));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.Null));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.FireBook));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.IceBow));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.PhysicSword));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.GodSpawner));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.ExplodeExpress));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.Goal));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.HealthContainer));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.SuperManPotion));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.SuperManPotionPro));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.IronSword));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.SmallHealth));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.MidHealth));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.BigHealth));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.DeathHoe));
            p.getInventory().addItem(ToolClass.fromItem(ToolClass.UnStableDiamond));
        }
        return false;
    }
}
