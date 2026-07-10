package cs.crownedcomedian.keybindings.actions;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class EntitySwap implements CommandExecutor, Listener {

    public static void swap(Entity one, Entity two) {
        Location locOfOne = one.getLocation();
        Location locOfTwo = two.getLocation();

        one.teleport(locOfTwo);
        two.teleport(locOfOne);

        one.playSound(Sound.sound(Key.key("minecraft:entity_enderman_teleport"), Sound.Source.NEUTRAL, 1.0f, 1.0f), locOfOne.getX(), locOfOne.getY(), locOfOne.getZ());
        two.playSound(Sound.sound(Key.key("minecraft:entity_enderman_teleport"), Sound.Source.NEUTRAL, 1.0f, 1.0f), locOfTwo.getX(), locOfTwo.getY(), locOfTwo.getZ());
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("swap")) {
            try {
                Entity one;
                Entity two;

                if(args.length == 1) {
                    if(!(sender instanceof Entity)) {
                        sender.sendMessage("provide second entity to swap");

                        return false;
                    }

                    one = (Entity) sender;
                    two = findEntityOrPlayer(args[0]);
                } else if(args.length == 2) {
                    one = findEntityOrPlayer(args[0]);
                    two = findEntityOrPlayer(args[1]);
                } else {
                    sender.sendMessage("Too many arguments!");

                    return false;
                }

                swap(one, two);
                sender.sendMessage("poof!");
            } catch (IllegalArgumentException | NoSuchEntityException e) {
                sender.sendMessage(e.getMessage());
            }
        }

        return true;
    }

    private static Entity findEntityOrPlayer(String uuidOrPlayername) throws NoSuchEntityException {
        Entity e = Bukkit.getServer().getPlayer(uuidOrPlayername);

        if(e == null) {
            e = Bukkit.getServer().getEntity(UUID.fromString(uuidOrPlayername));
        }

        if(e == null) {
            throw new NoSuchEntityException(uuidOrPlayername);
        }

        return e;
    }
}

class NoSuchEntityException extends Exception {
    private final String attemptedUUIDorPlayerName;

    NoSuchEntityException(String arg) {
        this.attemptedUUIDorPlayerName = arg;
    }

    @Override
    public String getMessage() {
        return "could not find entity or player " + attemptedUUIDorPlayerName;
    }
}
