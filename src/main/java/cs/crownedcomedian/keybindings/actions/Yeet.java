package cs.crownedcomedian.keybindings.actions;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class Yeet implements CommandExecutor {
    private static final double YEET_AMOUNT = 1.4;

    public static void yeetEntity(Entity entity) {
        Vector velocity = entity.getVelocity();
        Vector yeet = new Vector(0, YEET_AMOUNT, 0);

        entity.setVelocity(velocity.add(yeet));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("yeet")) {
            if(args.length == 0 && sender instanceof Player) {
                yeetEntity((Player) sender);

                return true;
            } else if(args.length == 1) {
                yeetEntity(findEntity(args[0]));
            }
        }

        return false;
    }

    public static Entity findEntity(String usernameOrUUID) {
        try {
            return Bukkit.getEntity(UUID.fromString(usernameOrUUID));
        } catch(IllegalArgumentException e) {
            return Bukkit.getPlayer(usernameOrUUID);
        }
    }
}
