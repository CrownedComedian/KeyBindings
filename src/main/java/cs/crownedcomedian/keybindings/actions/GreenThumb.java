package cs.crownedcomedian.keybindings.actions;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Sapling;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class GreenThumb implements CommandExecutor, Listener {
    private static final int DURATION = 300;
    private static final Set<Player> gardeners = new HashSet<>();

    public static void greenThumb(Player gardener, Plugin plugin) {
        gardeners.add(gardener);
        gardener.sendMessage("you now have a green thumb!");

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            gardeners.remove(gardener);
            gardener.sendMessage("no more");
        }, DURATION);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("greenthumb")) {
            if(args.length == 0) {
                if(sender instanceof Player) {
                    greenThumb((Player) sender, Bukkit.getPluginManager().getPlugin("KeyBindings"));

                    return true;
                }

                return false;
            }

            for(String arg : args) {
                greenThumb(Bukkit.getPlayer(arg), Bukkit.getPluginManager().getPlugin("KeyBindings"));
            }
        }

        return true;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if(gardeners.contains(e.getPlayer())) {
            e.getClickedBlock().applyBoneMeal(e.getBlockFace());
        }
    }

    private void sendPacketGrowBlock(Location location) {
        Collection<Player> players = location.getNearbyPlayers(48);
        for (Player player : players)
            player.playEffect(location, Effect.VILLAGER_PLANT_GROW, Integer.valueOf(0));
    }

    private void sendPacketGrowEntity(Location location) {
        Collection<Player> players = location.getNearbyPlayers(48);
        for (Player player : players)
            player.spawnParticle(Particle.VILLAGER_HAPPY, location, 5, .2, .2, .2);
    }
}
