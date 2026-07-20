package cs.crownedcomedian.keybindings;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;


public final class KeyBindings extends JavaPlugin {
    public static Logger log;
    private static KeyBindings instance = null;
    private static final String CONFIG_ROOT_USER_PATH = "rootPlayerUUID";
    private static final String CONFIG_KEY_COMMANDS_PATH = "key_commands";

    //MARK: onEnable
    @Override
    public void onEnable() {
        log = this.getLogger();
        instance = this;
        this.saveDefaultConfig();
        log.info("KeyBindings enabled");
    }

    //MARK: onCommand
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(command.getName().equalsIgnoreCase("keybindings")) {
            if(args.length == 0) {
                return false;
            } else if(args[0].equalsIgnoreCase("root")) {
                if(args.length == 1) { // ex: '/keybindings root'
                    sender.sendMessage(Objects.requireNonNull(this.getConfig().getString(CONFIG_ROOT_USER_PATH)));
                } else if(args.length == 2) { // ex: '/keybindings root CrownedComedian'
                    this.getConfig().set(CONFIG_ROOT_USER_PATH, args[1]);
                    this.saveConfig();
                    sender.sendMessage("Master of commands now set to: " + args[1]);
                } else {
                    return false;
                }
            } else if(args[0].equalsIgnoreCase("relink")) {
                // Just send a message to the MinecraftCmdServerLauncher.jar program
                log.info("relink requested");
            } else if(args[0].equalsIgnoreCase("set") && args.length >= 4 && args[1].equalsIgnoreCase("command")) {
                // ex: '/keybindings set command 02 say hello'
                int num;

                try {
                    num = Integer.parseInt(args[2]);

                    if(num < 0 || num > 21) {
                        sender.sendMessage("Button number must be between 0 and 21");
                        return true;
                    }
                } catch(NumberFormatException e) {
                    sender.sendMessage("Invalid button number: " + args[2]);
                    return true;
                }

                String cmd = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
                instance.getConfig().set(CONFIG_KEY_COMMANDS_PATH + "." + num, cmd);
                instance.saveConfig();
                sender.sendMessage("Button " + num + " set to: " + cmd);
            } else if(args[0].equalsIgnoreCase("get")) {
                if(args.length == 3 && args[1].equalsIgnoreCase("command")) {
                    // ex: '/keybindings get command 02'
                    int num;

                    try {
                        num = Integer.parseInt(args[2]);
                        
                        if(num < 0 || num > 21) {
                            sender.sendMessage("Button number must be between 0 and 21");
                            return true;
                        }
                    } catch(NumberFormatException e) {
                        sender.sendMessage("Invalid button number: " + args[2]);
                        return true;
                    }

                    String cmd = instance.getConfig().getString(CONFIG_KEY_COMMANDS_PATH + "." + num);

                    if(cmd == null || cmd.isEmpty()) {
                        sender.sendMessage("No command mapped for button " + num);
                    } else {
                        sender.sendMessage("Button " + num + ": " + cmd);
                    }
                } else if(args.length == 2 && args[1].equalsIgnoreCase("commands")) {
                    // ex: '/keybindings get commands'
                    sender.sendMessage("Key Bindings:");
                    for(String key : instance.getConfig().getConfigurationSection(CONFIG_KEY_COMMANDS_PATH).getKeys(false)) {
                        String cmd = instance.getConfig().getString(CONFIG_KEY_COMMANDS_PATH + "." + key);
                        sender.sendMessage("Button " + key + ": " + cmd);
                    }
                } else {
                    return false;
                }
            } else if(args[0].equalsIgnoreCase("execute") && args[1].equalsIgnoreCase("command") && args.length == 3) {
                // ex: '/keybindings execute command 02'
                String buttonNumArg = args[2].replaceAll("\\.", "");

                try {
                    int num = Integer.parseInt(buttonNumArg);
                        
                    if(num < 0 || num > 21) {
                        sender.sendMessage("Button number must be between 0 and 21");
                        return true;
                    }

                    inputReceived(num);
                } catch(NumberFormatException e) {
                    sender.sendMessage("Invalid button number: " + buttonNumArg);
                }
                return true;
            } else {
                return false;
            }
        }

        return true;
    }

    //MARK: inputReceived
    public static void inputReceived(int cmdNum) {
        KeyBindings.log.info("input command number from keyboard: " + cmdNum);
        Player root = Bukkit.getPlayer(instance.getConfig().getString(CONFIG_ROOT_USER_PATH));

        Bukkit.getScheduler().runTask(instance, () -> {
            String cmd = instance.getConfig().getString(CONFIG_KEY_COMMANDS_PATH + "." + cmdNum);
            if(cmd == null || cmd.isEmpty()) {
                if(root != null) {
                    root.sendMessage("No command mapped for button " + cmdNum);
                } else {
                    KeyBindings.log.warning("No command mapped for button " + cmdNum + " and root player is not online");
                }
            } else {
                if(root != null) {
                  try {
                      Bukkit.getServer().dispatchCommand(root, cmd);
                  } catch (Exception e) {
                      root.sendMessage("Failed to execute command for button " + cmdNum + ": " + e.getMessage());
                      KeyBindings.log.warning("Failed to execute command for button " + cmdNum + ": " + e.getMessage());
                  }
                } else {
                    KeyBindings.log.warning("Cannot dispatch command for button " + cmdNum + ": root player is not online");
                }
            }
        });
    }


    //MARK: onTabComplete
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(!command.getName().equalsIgnoreCase("keybindings")) return null;

        if(args.length == 1) {
            // First word after /keybindings
            return StringUtil.copyPartialMatches(args[0],
                Arrays.asList("root", "relink", "set", "get", "command"),
                new ArrayList<>());
        }

        if(args.length == 2) {
            if(args[0].equalsIgnoreCase("set")) {
                return Collections.singletonList("command");
            }
            if(args[0].equalsIgnoreCase("get")) {
                return Arrays.asList("command", "commands");
            }
            if(args[0].equalsIgnoreCase("execute")) {
                return Collections.singletonList("command");
            }
        }

        if(args.length == 3) {
          if((args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("get")) && args[1].equalsIgnoreCase("command")) {
            return Collections.singletonList("<button_number>");
          }
          if(args[0].equalsIgnoreCase("execute") && args[1].equalsIgnoreCase("command")) {
            return Collections.singletonList("<button_number>");
          }
        }

        if(args.length >= 4 && args[0].equalsIgnoreCase("set") && args[1].equalsIgnoreCase("command")) {
            return Collections.singletonList("<command>");
        }

        return Collections.emptyList();
    }
}
