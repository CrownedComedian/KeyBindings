package cs.crownedcomedian.keybindings.actions;

import cs.crownedcomedian.keybindings.KeyBindings;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TreeChopper implements CommandExecutor, Listener {
    private static final int DURATION = 100;
    private static final Set<Player> lumberjacks = new HashSet<>();
    private static Set<Block> blocksToBreak = new HashSet<>();
    private static int taskID;

    public static void enable(Plugin plugin) {
        taskID = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            Set<Block> nextBlocks = new HashSet<>();

            for(Block block : TreeChopper.blocksToBreak) {
                Block adjacentBlock = block.getRelative(BlockFace.DOWN);
                addLog(adjacentBlock, nextBlocks);

                adjacentBlock = block.getRelative(BlockFace.UP);
                addLog(adjacentBlock, nextBlocks);

                Block diagonalBlock = adjacentBlock.getRelative(BlockFace.NORTH);
                addLog(diagonalBlock, nextBlocks);
                addEastAndWestBlocks(diagonalBlock, nextBlocks);

                diagonalBlock = adjacentBlock.getRelative(BlockFace.SOUTH);
                addLog(diagonalBlock, nextBlocks);
                addEastAndWestBlocks(diagonalBlock, nextBlocks);

                addEastAndWestBlocks(adjacentBlock, nextBlocks);

                block.breakNaturally();
            }

            TreeChopper.blocksToBreak = nextBlocks;
        }, 1L, 2);
    }

    public static void disable() {
        Bukkit.getScheduler().cancelTask(taskID);
    }

    public static void chop(Player lumberjack, Plugin plugin) {
        lumberjacks.add(lumberjack);
        lumberjack.sendMessage("you've become strong, like a lumberjack");

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            lumberjacks.remove(lumberjack);
            lumberjack.sendMessage("you are no longer strong like unto a lumberjack");
        }, DURATION);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("chop")) {
            if(args.length == 0) {
                if(sender instanceof Player) {
                    TreeChopper.chop((Player) sender, Bukkit.getPluginManager().getPlugin("KeyBindings"));

                    return true;
                }

                return false;
            }

            for(String arg : args) {
                TreeChopper.chop(Bukkit.getPlayer(arg), Bukkit.getPluginManager().getPlugin("KeyBindings"));
            }
        }

        return true;
    }

    @EventHandler
    public void onPunch(PlayerInteractEvent e) {
        if(lumberjacks.contains(e.getPlayer())) {
            Block block = e.getClickedBlock();
            if(block != null && block.getType().toString().contains("_LOG")) {
                blocksToBreak.add(block);
            }
        }
    }

    private static void addEastAndWestBlocks(Block block, Set<Block> set) {
        addLog(block.getRelative(BlockFace.EAST), set);
        addLog(block.getRelative(BlockFace.WEST), set);
    }

    private static void addLog(Block block, Set<Block> set) {
        if(block.getType().toString().contains("_LOG")) {
            set.add(block);
        }
    }
}
