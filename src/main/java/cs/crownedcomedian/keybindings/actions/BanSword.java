package cs.crownedcomedian.keybindings.actions;

import io.papermc.paper.event.entity.EntityMoveEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class BanSword implements CommandExecutor, Listener {
    private static final Set<Entity> markedPlayers = new HashSet<>();

    public static void banSword(Entity playerToBan) {
        markedPlayers.add(playerToBan);
        dropSword(playerToBan);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("bansword")) {
            if(args.length == 1) {
                banSword(Bukkit.getEntity(UUID.fromString(args[0])));

                return true;
            }
        }

        return false;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        if(markedPlayers.contains(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityMove(EntityMoveEvent e) {
        if(markedPlayers.contains(e.getEntity())) {
            e.setCancelled(true);
        }
    }

    private static void dropSword(Entity player) {
        Giant sword = (Giant) player.getWorld().spawnEntity(player.getLocation().add(0, 20, 0), EntityType.GIANT);
        sword.getLocation().setYaw(0f);
        sword.getLocation().setX(sword.getLocation().getX() -3);
        sword.getLocation().setZ(sword.getLocation().getZ() -3);
        sword.setAI(false);
//        sword.setInvisible(true);
        sword.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
        sword.setCustomName("Dinnerbone");

        int tpTaskID = Bukkit.getScheduler().scheduleSyncRepeatingTask(Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("KeyBindings")), () -> {
            sword.teleport(sword.getLocation().add(0, -1.2, 0));
        }, 1,2);

        Bukkit.getScheduler().runTaskLater(Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("KeyBindings")), () -> {
            //player.getWorld().strikeLightning(player.getLocation());
            //player.kick(null);
            Bukkit.getScheduler().cancelTask(tpTaskID);
            markedPlayers.remove(player);
            sword.teleport(sword.getLocation().add(0, -255, 0));
            sword.setHealth(0.0);
        }, 35);
    }
}
