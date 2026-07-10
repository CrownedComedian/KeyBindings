package cs.crownedcomedian.keybindings.actions;

import cs.crownedcomedian.keybindings.KeyBindings;
import io.papermc.paper.event.entity.EntityMoveEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuperStar implements CommandExecutor, Listener {
    private static final List<String> starTeams = new ArrayList<>();
    private static final Map<Player, Integer> starPlayers = new HashMap<>();
    private static final int DURATION = 300;

    static { createTeams(); }

    public static void star(Player starPlayer, Plugin plugin) {
        if(starPlayer == null) { return; }

        Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkRed").addPlayer(starPlayer);
        starPlayers.put(starPlayer, 5);
        starPlayer.setGlowing(true);
        starPlayer.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, DURATION, 1, true, false, false));
        starPlayer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, DURATION, 0, true, false, false));

        int taskID = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> updateStarColorForPlayer(starPlayer), 0, 3);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Bukkit.getScheduler().cancelTask(taskID);
            starPlayer.setGlowing(false);

            starPlayers.remove(starPlayer);

            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkRed").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarRed").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarGold").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarYellow").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarGreen").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkGreen").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarAqua").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkAqua").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarBlue").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkBlue").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarDarkPurple").removePlayer(starPlayer);
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam("StarLightPurple").removePlayer(starPlayer);
        }, DURATION);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("stars") && (sender instanceof Player)) {
            SuperStar.star((Player)sender, Bukkit.getPluginManager().getPlugin("KeyBindings"));

            return true;
        }

        return false;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        if(starPlayers.containsKey(e.getPlayer())) {
            for(Entity entity : e.getPlayer().getNearbyEntities(0.5, 1, 0.5)) {
                if(entity instanceof Monster) {
                    ((Monster) entity).setHealth(0.0);

                    return;
                }
            }
        }
    }

    @EventHandler
    public void onEntityMove(EntityMoveEvent e) {
        if(e.getEntity() instanceof Monster) {
            Monster monster = (Monster) e.getEntity();
            for(Entity entity : monster.getNearbyEntities(0.5, 1, 0.5)) {
                if(entity instanceof Player && starPlayers.containsKey((Player) entity)) {
                    monster.setHealth(0.0);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerAttack(EntityDamageByEntityEvent e) {
        if(e.getDamager() instanceof Player) {
            Player damager = (Player) e.getDamager();

            if(starPlayers.containsKey(damager)) {
                if((e.getEntity() instanceof Player) && (starPlayers.containsKey((Player) e.getEntity()))) {
                    e.setCancelled(true);
                }

                if(e.getEntity() instanceof Monster) {
                    ((Monster) e.getEntity()).setHealth(0);
                }
            }
        }

        if(e.getEntity() instanceof Player) {
            if(starPlayers.containsKey((Player) e.getEntity())) {
                e.setCancelled(true);
            }
        }
    }

    private static void createTeam(String teamName, NamedTextColor color) {
        Scoreboard mainScoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        if(mainScoreboard.getTeam(teamName) == null) {
            mainScoreboard.registerNewTeam(teamName).color(color);
        }

        starTeams.add(teamName);
    }

    private static void createTeams() {
        createTeam("StarDarkRed", NamedTextColor.DARK_RED);
        createTeam("StarRed", NamedTextColor.RED);
        createTeam("StarGold", NamedTextColor.GOLD);
        createTeam("StarYellow", NamedTextColor.YELLOW);
        createTeam("StarGreen", NamedTextColor.GREEN);
        createTeam("StarDarkGreen", NamedTextColor.DARK_GREEN);
        createTeam("StarAqua", NamedTextColor.AQUA);
        createTeam("StarDarkAqua", NamedTextColor.DARK_AQUA);
        createTeam("StarBlue", NamedTextColor.BLUE);
        createTeam("StarDarkBlue", NamedTextColor.DARK_BLUE);
        createTeam("StarDarkPurple", NamedTextColor.DARK_PURPLE);
        createTeam("StarLightPurple", NamedTextColor.LIGHT_PURPLE);
    }

    private static void updateStarColorForPlayer(Player p) {
        Team team = Bukkit.getScoreboardManager().getMainScoreboard().getPlayerTeam(p);
        int cycle = starPlayers.get(p);

        if(cycle == 0) {
            team.removePlayer(p);
            starPlayers.put(p, 5);

            for(int i = 0; i < starTeams.size(); i++) {
                if(starTeams.get(i).equalsIgnoreCase(team.getName())) {
                    if(i == starTeams.size() -1) {
                        team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(starTeams.get(0));
                    } else {
                        team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(starTeams.get(i +1));
                    }

                    break;
                }
            }

            team.addPlayer(p);
        } else {
            starPlayers.put(p, --cycle);
        }

        Color teamColor = Color.fromRGB(team.color().red(), team.color().green(), team.color().blue());
        Location particleLocation = p.getLocation();
        particleLocation.setY(particleLocation.getY() +1.2);
        p.spawnParticle(Particle.REDSTONE, particleLocation, 12, 0.2, 0.4, 0.2, new Particle.DustOptions(teamColor, 1));
    }
}
