package cs.crownedcomedian.keybindings.actions;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class RandomFirework implements CommandExecutor {
    private static final Random rand = new Random();

    public static void spawnRandomFirework(Location location) {
        Location loc = location;
        Firework fw = loc.getWorld().spawn(loc, Firework.class);
        FireworkMeta fwm = fw.getFireworkMeta();
        FireworkEffect.Builder builder = FireworkEffect.builder();

        builder.withColor(randColors());

        if(rand.nextBoolean()) {
            builder.withFlicker();
        }

        if(rand.nextBoolean()) {
            builder.withTrail();
        }

        if(rand.nextBoolean()) {
            builder.withFade(randColors());
        }

        int shape = rand.nextInt(5);

        if(shape == 0) {
            builder.with(FireworkEffect.Type.BALL);
        } else if(shape == 1) {
            builder.with(FireworkEffect.Type.BALL_LARGE);
        } else if(shape == 2) {
            builder.with(FireworkEffect.Type.BURST);
        } else if(shape == 3) {
            builder.with(FireworkEffect.Type.STAR);
        } else if(shape == 4) {
            builder.with(FireworkEffect.Type.CREEPER);
        }


        fwm.setPower(1);
        fwm.addEffect(builder.build());
        fw.setFireworkMeta(fwm);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("randomfirework") && sender instanceof Player) {
            Player player = (Player) sender;

            if(args.length != 3) {
                spawnRandomFirework(Objects.requireNonNull(player.getLastTwoTargetBlocks(null, 60)).get(0).getLocation());

            } else {
                spawnRandomFirework(new Location(player.getWorld(),
                        Double.parseDouble(args[0]), Double.parseDouble(args[1]), Double.parseDouble(args[2])));

            }

            return true;
        }

        return false;
    }

    private static Iterable<Color> randColors() {
        int maxColors = 6;
        int numColors = 0;
        Set<Color> colors = new HashSet<>();

        do {
            colors.add(Color.fromRGB(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)));
            numColors++;
        } while (rand.nextBoolean() && numColors < maxColors);

        return colors;
    }
}
