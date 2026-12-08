package pluginsfix.icecommandwhitelist.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import pluginsfix.icecommandwhitelist.IceCommandWhiteList;
import pluginsfix.icecommandwhitelist.config.MessageService;
import pluginsfix.icecommandwhitelist.config.WhitelistConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class WhitelistCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN_PERMISSION = "icecommandwhitelist.admin";

    private final IceCommandWhiteList plugin;
    private final WhitelistConfig config;
    private final MessageService messages;

    public WhitelistCommand(
            IceCommandWhiteList plugin,
            WhitelistConfig config,
            MessageService messages
    ) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            messages.send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            messages.send(sender, "usage");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                plugin.reloadPluginConfig();
                messages.send(sender, "reloaded");
                return true;
            }
            case "list" -> {
                String group = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "default";
                if (!config.hasGroup(group)) {
                    messages.send(sender, "group-not-found", Map.of("{group}", group));
                    return true;
                }
                Set<String> commands = config.getGroupCommands(group);
                messages.send(sender, "list-header", Map.of("{group}", group));
                if (commands.isEmpty()) {
                    messages.send(sender, "list-empty");
                } else {
                    for (String cmd : commands) {
                        messages.send(sender, "list-entry", Map.of("{command}", cmd));
                    }
                }
                return true;
            }
            case "add" -> {
                if (args.length < 3) {
                    messages.send(sender, "usage");
                    return true;
                }
                String group = args[1].toLowerCase(Locale.ROOT);
                String targetCmd = WhitelistConfig.normalizeCommand(args[2]);
                if (config.addCommand(plugin.getConfig(), group, targetCmd)) {
                    plugin.saveConfig();
                    plugin.refreshOnlinePlayersCommands();
                    messages.send(sender, "command-added", Map.of(
                            "{group}", group,
                            "{command}", targetCmd
                    ));
                } else {
                    messages.send(sender, "command-already-exists", Map.of(
                            "{group}", group,
                            "{command}", targetCmd
                    ));
                }
                return true;
            }
            case "remove" -> {
                if (args.length < 3) {
                    messages.send(sender, "usage");
                    return true;
                }
                String group = args[1].toLowerCase(Locale.ROOT);
                if (!config.hasGroup(group)) {
                    messages.send(sender, "group-not-found", Map.of("{group}", group));
                    return true;
                }
                String targetCmd = WhitelistConfig.normalizeCommand(args[2]);
                if (config.removeCommand(plugin.getConfig(), group, targetCmd)) {
                    plugin.saveConfig();
                    plugin.refreshOnlinePlayersCommands();
                    messages.send(sender, "command-removed", Map.of(
                            "{group}", group,
                            "{command}", targetCmd
                    ));
                } else {
                    messages.send(sender, "command-not-in-group", Map.of(
                            "{group}", group,
                            "{command}", targetCmd
                    ));
                }
                return true;
            }
            case "notify" -> {
                if (!(sender instanceof Player player)) {
                    messages.send(sender, "player-only");
                    return true;
                }
                boolean enabled = plugin.toggleNotify(player.getUniqueId());
                messages.send(player, enabled ? "notify-enabled" : "notify-disabled");
                return true;
            }
            default -> {
                messages.send(sender, "usage");
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            return List.of();
        }
        if (args.length == 1) {
            return filterPrefix(args[0], List.of("reload", "list", "add", "remove", "notify"));
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if ("list".equals(sub) || "add".equals(sub) || "remove".equals(sub)) {
                return filterPrefix(args[1], new ArrayList<>(config.getGroupNames()));
            }
        }
        if (args.length == 3 && "remove".equalsIgnoreCase(args[0])) {
            return filterPrefix(args[2], new ArrayList<>(config.getGroupCommands(args[1])));
        }
        return List.of();
    }

    private List<String> filterPrefix(String input, List<String> candidates) {
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(candidate);
            }
        }
        return matches;
    }
}
