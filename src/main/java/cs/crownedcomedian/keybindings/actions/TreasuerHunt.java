package cs.crownedcomedian.keybindings.actions;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.CompassMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TreasuerHunt implements CommandExecutor {
    public static final int BOUND = 100;

    public static class EmptyInventoryException extends Exception {}

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("buryitem")) {
            try {
                if(args.length == 0 && sender instanceof Player) {
                    buryItem((Player)sender);
                } else if(args.length == 1) {
                    Player p = Bukkit.getPlayer(args[0]);

                    if(p != null) {
                        buryItem(p);
                    } else {
                        sender.sendMessage(ChatColor.RED + "Could not find player: " + args[0]);
                    }
                }
            } catch (EmptyInventoryException e) {
                sender.sendMessage(ChatColor.RED + "that player's inventory is empty");
            }
        }

        return true;
    }

    public static void buryItem(Player p) throws EmptyInventoryException {
        int slot = getItemInSlot(p.getInventory());
        Random rand = new Random();
        int buryX = rand.nextInt(BOUND) + p.getLocation().getBlockX();
        int buryZ = rand.nextInt(BOUND) + p.getLocation().getBlockZ();
        Location surfaceLocation = getSurfaceLocationFor(p.getWorld(), buryX, buryZ);
        Location lodestoneLocation = new Location(p.getWorld(), surfaceLocation.getX(), surfaceLocation.getY()-4, surfaceLocation.getZ());
        Location chestLocation = new Location(p.getWorld(), surfaceLocation.getX(), surfaceLocation.getY()-3, surfaceLocation.getZ());
        ItemStack item = p.getInventory().getItem(slot);
        p.getInventory().remove(item);
        p.getWorld().setType(lodestoneLocation, Material.LODESTONE);
        p.getWorld().setType(chestLocation, Material.CHEST);

        Chest chest = (Chest) p.getWorld().getBlockAt(chestLocation).getState();
        ItemStack compass = new ItemStack(Material.COMPASS);
        CompassMeta compassMeta = (CompassMeta) compass.getItemMeta();

        compassMeta.setLodestoneTracked(true);
        compassMeta.setLodestone(lodestoneLocation);
        compass.setItemMeta(compassMeta);
        chest.getInventory().setItem(13, item);
        p.getInventory().setItem(slot, compass);
    }

    private static int getItemInSlot(PlayerInventory inventory) throws EmptyInventoryException {
        List<Integer> slots = IntStream.range(0, 36).boxed().collect(Collectors.toList());
        Collections.shuffle(slots);

        for (Integer slot : slots) {
            ItemStack item = inventory.getItem(slot);

            if (item != null) {
                return slot;
            }
        }

        throw new EmptyInventoryException();
    }

    private static Location getSurfaceLocationFor(World world, int x, int z) {
        Block block = world.getHighestBlockAt(x, z);

        while( !(block.getType() == Material.GRASS_BLOCK ||
              block.getType() == Material.SAND ||
              block.getType() == Material.GRAVEL ||
              block.getType() == Material.RED_SAND ||
              block.getType() == Material.MYCELIUM ||
              block.getType() == Material.DIRT ||
              block.getType() == Material.SANDSTONE ||
              block.getType() == Material.TERRACOTTA ||
              block.getType() == Material.STONE) ) {
            block = block.getWorld().getBlockAt(block.getX(), block.getY() -1, block.getZ());
        }

        return block.getLocation();
    }
}