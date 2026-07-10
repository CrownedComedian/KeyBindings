package cs.crownedcomedian.keybindings;

import cs.crownedcomedian.keybindings.actions.*;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

import static cs.crownedcomedian.keybindings.KeyBindingsPluginUtils.*;


public final class KeyBindings extends JavaPlugin {
    public static Logger log;
    private static KeyBindings instance = null;
    private static final String CONFIG_ROOT_USER_PATH = "rootPlayerUUID";
    private static final String CONFIG_SHOULD_DEBUG_PATH = "debug";

    @Override
    public void onEnable() {
        log = this.getLogger();
        instance = this;
        this.saveDefaultConfig();

//        try {
//            linkKeyboards((msg) -> { log.info(msg); });
//        } catch (IOException e) {
//            log.severe(e.getMessage());
//        }

        BukkitRunnable runnable = new BukkitRunnable() {

            @Override
            public void run() {
                getServer().getPluginManager().registerEvents(new SuperStar(), KeyBindings.this);
                getServer().getPluginManager().registerEvents(new TreeChopper(), KeyBindings.this);
                getServer().getPluginManager().registerEvents(new GreenThumb(), KeyBindings.this);
                getServer().getPluginManager().registerEvents(new BanSword(), KeyBindings.this);

                KeyBindings.this.getCommand("stars").setExecutor(new SuperStar());
                KeyBindings.this.getCommand("buryitem").setExecutor(new TreasuerHunt());
                KeyBindings.this.getCommand("swap").setExecutor(new EntitySwap());
                KeyBindings.this.getCommand("spook").setExecutor(new CreepingCreeper());
                KeyBindings.this.getCommand("chop").setExecutor(new TreeChopper());
                KeyBindings.this.getCommand("greenthumb").setExecutor(new GreenThumb());
                KeyBindings.this.getCommand("yeet").setExecutor(new Yeet());
                KeyBindings.this.getCommand("bansword").setExecutor(new BanSword());
                KeyBindings.this.getCommand("randomfirework").setExecutor(new RandomFirework());

                KeyBindings.log.info("Completed loading KeyBindings");
            }
        };
        runnable.runTaskLater(this, 1L);

        //Tree Chopping action:
        TreeChopper.enable(this);
    }

    @Override
    public void onDisable() {
        //Tree Chopping action:
        TreeChopper.disable();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("keybindings")) {
            if(args.length == 0) {
                return false;
            } else if(args[0].equalsIgnoreCase("root")) {
                if(args.length == 1) { // ex: '/keybindings root'
                    sender.sendMessage(Objects.requireNonNull(this.getConfig().getString(CONFIG_ROOT_USER_PATH)));
                } else if (args.length == 2) { // ex: '/keybindings root CrownedComedian'
                    this.getConfig().set(CONFIG_ROOT_USER_PATH, args[1]);
                    sender.sendMessage("Master of commands now set to: " + args[1]);
                } else {
                    return false;
                }
            } else if(args[0].equalsIgnoreCase("relink")) {
                // Just send a message to the MinecraftCmdServerLauncher.jar program
                log.info("relink requested");
            } else if(args[0].equalsIgnoreCase("debug")) {
                instance.getConfig().set( CONFIG_SHOULD_DEBUG_PATH, !instance.getConfig().getBoolean(CONFIG_SHOULD_DEBUG_PATH));
            } else if(args[0].equalsIgnoreCase("command")) {
                inputReceived(Integer.parseInt(args[1]));

                return true;
            } else {
              return false;
            }
        }

        return true;
    }

    public static void inputReceived(int cmdNum) {
        KeyBindings.log.info("input command number from keyboard: " + cmdNum);
        Player root = Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH));

        Bukkit.getScheduler().runTask(instance, () -> {
            try {
                //////////////// LEFT BDN9 ////////////////
                if(cmdNum == 1) {
                    // Gamerule: mob greifing
                    debugLog("toggle mob griefing");
                    boolean mobGriefing = root.getWorld().getGameRuleValue(GameRule.MOB_GRIEFING);
                    root.getWorld().setGameRule(GameRule.MOB_GRIEFING, !mobGriefing);
                    root.sendMessage("toggled mob griefing to " + !mobGriefing);
                } else if(cmdNum == 2) {
                    debugLog("toggle phantoms");
                    // Gamerule: Phantom spawning
                    boolean currentGameRule = getRootOrTargetPlayer().getWorld().getGameRuleValue(GameRule.DO_INSOMNIA);
                    getRootOrTargetPlayer().getWorld().setGameRule(GameRule.DO_INSOMNIA, !currentGameRule);
                    root.sendMessage("toggled phantoms " + (!currentGameRule ? "on" : "off"));
                } else if(cmdNum == 3) {
                    debugLog("toggle fire tick");
                    // Gamerule: doFireTick
                    boolean currentGameRule = getRootOrTargetPlayer().getWorld().getGameRuleValue(GameRule.DO_FIRE_TICK);
                    getRootOrTargetPlayer().getWorld().setGameRule(GameRule.DO_FIRE_TICK, !currentGameRule);
                    root.sendMessage("toggled fire tick to " + !currentGameRule);
                } else if(cmdNum == 4) {
                    debugLog("play sound");
                    // Play sound
                    Player player = getRootOrTargetPlayer();
                    player.getWorld().playSound(player.getTargetBlock(12).getLocation(), Sound.BLOCK_AMETHYST_BLOCK_STEP, 1.0f, 1.0f);
                    root.sendMessage("played sound");
                } else if(cmdNum == 5) {
                    // Play sound
                    Player player = getRootOrTargetPlayer();
                    player.getWorld().playSound(player.getTargetBlock(12).getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.0f);
                    root.sendMessage("played sound");
                } else if(cmdNum == 6) {
                    // Play sound
                    Player player = getRootOrTargetPlayer();
                    player.getWorld().playSound(player.getTargetBlock(12).getLocation(), Sound.ENTITY_AXOLOTL_ATTACK, 1.0f, 1.0f);
                    root.sendMessage("played sound");
                } else if(cmdNum == 7) {
                    // Play sound
                    Player player = getRootOrTargetPlayer();
                    player.getWorld().playSound(player.getTargetBlock(12).getLocation(), Sound.BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0f, 1.0f);
                    root.sendMessage("played sound");

                //////////////// TOP BDN9 ////////////////
                } else if(cmdNum == 8) {
                    debugLog("swap");
                    // Swap
                    EntitySwap.swap(root, getRootOrTargetEntity());
                    root.sendMessage("entity swap");
                } else if(cmdNum == 9) {
                    // Creeper creepin' on up on you
                    Player p = getRootOrTargetPlayer();

                    if(!p.equals(Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH)))) {
                        CreepingCreeper.creepUpOn(p);
                    }

                    root.sendMessage("creeping creeper");
                } else if(cmdNum == 10) {
                    debugLog("insta chop");
                    // Insta chop tree
                    TreeChopper.chop(getRootOrTargetPlayer(), instance);
                    root.sendMessage("insta chop");
                } else if(cmdNum == 11) {
                    // Green thumb
                    GreenThumb.greenThumb(getRootOrTargetPlayer(), instance);
                    root.sendMessage("green thumb");
                } else if(cmdNum == 12) {
                    debugLog("star");
                    // Super Star
                    SuperStar.star(getRootOrTargetPlayer(), instance);
                    root.sendMessage("super star");
                } else if(cmdNum == 13) {
                    // Treasure hunt
                    TreasuerHunt.buryItem(getRootOrTargetPlayer());
                    root.sendMessage("treasure hunt");
                } else if(cmdNum == 14) {
                    // Ban sword
                    root.sendMessage("ban sword");

                //////////////// RIGHT BDN9 ////////////////
                } else if(cmdNum == 15) {
                    debugLog("set time day");
                    // Cmd: time set day
                    getRootOrTargetPlayer().getWorld().setTime(1200);
                    root.sendMessage("set time to day");
                } else if(cmdNum == 16) {
                    debugLog("toggle weather");

                    // Cmd: toggle weather
                    if(root.getWorld().isClearWeather()) {
                        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "weather thunder");
                        root.sendMessage("toggled weather to thunderstorm");
                    } else {
                        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "weather clear");
                        root.sendMessage("toggled weather to clear");
                    }
                } else if(cmdNum == 17) {
                    debugLog("toggle difficulty");
                    // Cmd: toggle difficulty
                    if(root.getWorld().getDifficulty().equals(Difficulty.PEACEFUL)) {
                        root.getWorld().setDifficulty(Difficulty.EASY);
                        root.sendMessage("toggled difficulty to easy");
                    } else if(root.getWorld().getDifficulty().equals(Difficulty.EASY)) {
                        root.getWorld().setDifficulty(Difficulty.NORMAL);
                        root.sendMessage("toggled difficulty to normal");
                    } else if(root.getWorld().getDifficulty().equals(Difficulty.NORMAL)) {
                        root.getWorld().setDifficulty(Difficulty.HARD);
                        root.sendMessage("toggled difficulty to hard");
                    } else if(root.getWorld().getDifficulty().equals(Difficulty.HARD)) {
                        root.getWorld().setDifficulty(Difficulty.PEACEFUL);
                        root.sendMessage("toggled difficulty to peaceful");
                    }
                } else if(cmdNum == 18) {
                    debugLog("firework");
                    // Summon random Firework
                    RandomFirework.spawnRandomFirework(getRootOrTargetPlayer().getLastTwoTargetBlocks(null, 60).get(0).getLocation());
                    root.sendMessage("firework");
                } else if(cmdNum == 19) {
                    debugLog("yeet");
                    // Yeet a player into the air
                    Yeet.yeetEntity(getRootOrTargetEntity());
                    root.sendMessage("yeet!");
                } else if(cmdNum == 20) {
                    debugLog("nightvis");
                    // Effect night vision
                    PotionEffect nightVis = new PotionEffect(PotionEffectType.NIGHT_VISION, 20*60*5, 0);
                    getRootOrTargetPlayer().addPotionEffect(nightVis);
                    root.sendMessage("night vision");
                } else if(cmdNum == 21) {
                    debugLog("fire");
                    // Spontaneous Combustion
                    Entity e = root.getTargetEntity(60);

                    if(e != null) {
                        if(e instanceof Ageable) {
                            Ageable a = (Ageable) e;
                            a.setAdult();
                        }

                        e.setFireTicks(200);
                    } else {
                        root.getLastTwoTargetBlocks(null, 60).get(0).setType(Material.FIRE);
                    }

                    root.sendMessage("fire!");
                }
            } catch(Exception e) {
                KeyBindings.log.warning("unable to perform action");
                KeyBindings.log.severe(e.getMessage());
            }
        });
    }

    private static Entity getRootOrTargetEntity() throws NullPointerException {
        Player root = Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH));
        Entity target = root.getTargetEntity(60);

        if(target == null) {
            return root;
        } else {
            return target;
        }
    }

    private static Player getRootOrTargetPlayer() throws NullPointerException {
        Player ret = Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH));
        Entity e = ret.getTargetEntity(60);

        if(e instanceof Player) {
            ret = (Player) e;
        }

        return ret;
    }

    private static void debugLog(String message) {
        if(instance.getConfig().getBoolean(CONFIG_SHOULD_DEBUG_PATH)) {
            Player ret = Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH));
            ret.sendMessage(message);
        }
    }
}
