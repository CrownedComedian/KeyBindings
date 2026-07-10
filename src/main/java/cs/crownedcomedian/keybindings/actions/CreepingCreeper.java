package cs.crownedcomedian.keybindings.actions;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;


public class CreepingCreeper implements CommandExecutor {

    public static void creepUpOn(Entity unsuspectingPlayer) {
        float angle = unsuspectingPlayer.getLocation().getYaw() - 180;
        if(angle < 0) { angle += 360; }
        double spawnX = Math.cos(Math.toRadians(angle +90));
        double spawnZ = Math.sin(Math.toRadians(angle +90));
        Location spawnLocation = unsuspectingPlayer.getLocation();

        spawnLocation.setX(spawnLocation.getX() + spawnX);
        spawnLocation.setZ(spawnLocation.getZ() + spawnZ);
        unsuspectingPlayer.getWorld().setGameRule(GameRule.MOB_GRIEFING, false);
        unsuspectingPlayer.getWorld().spawnEntity(spawnLocation, EntityType.CREEPER);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("spook")) {
            if(args.length == 0) {
                return false;
            }

            for(String arg : args) {
                CreepingCreeper.creepUpOn(Bukkit.getPlayer(arg));
            }
        }

        return true;
    }
}
