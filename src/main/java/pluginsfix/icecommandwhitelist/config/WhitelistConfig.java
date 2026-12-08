package pluginsfix.icecommandwhitelist.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class WhitelistConfig {

    private static final String GROUP_PERMISSION_PREFIX = "icecommandwhitelist.group.";

    private volatile boolean tabCompleteFilter;
    private volatile boolean commandBlock;
    private volatile boolean blockColonCommands;
    private volatile boolean notifyAdmins;
    private volatile Map<String, Set<String>> groups = Map.of();

    public void reload(FileConfiguration config) {
        this.tabCompleteFilter = config.getBoolean("settings.tab-complete-filter");
        this.commandBlock = config.getBoolean("settings.command-block");
        this.blockColonCommands = config.getBoolean("settings.block-colon-commands");
        this.notifyAdmins = config.getBoolean("settings.notify-admins");

        Map<String, Set<String>> loaded = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("groups");
        if (section != null) {
            for (String groupKey : section.getKeys(false)) {
                String normalizedGroup = groupKey.toLowerCase(Locale.ROOT);
                Set<String> commands = new LinkedHashSet<>();
                for (String raw : section.getStringList(groupKey)) {
                    String normalized = normalizeCommand(raw);
                    if (!normalized.isEmpty()) {
                        commands.add(normalized);
                    }
                }
                loaded.put(normalizedGroup, Collections.unmodifiableSet(commands));
            }
        }
        this.groups = Collections.unmodifiableMap(loaded);
    }

    public Set<String> getAllowedCommands(Player player) {
        Set<String> allowed = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : groups.entrySet()) {
            String group = entry.getKey();
            if ("default".equals(group) || player.hasPermission(GROUP_PERMISSION_PREFIX + group)) {
                allowed.addAll(entry.getValue());
            }
        }
        return allowed;
    }

    public boolean isCommandAllowed(String rawLabel, Set<String> allowedCommands) {
        String label = normalizeCommand(rawLabel);
        if (label.isEmpty()) {
            return false;
        }
        if (blockColonCommands && label.contains(":")) {
            return allowedCommands.contains(label);
        }
        return allowedCommands.contains(label);
    }

    public static String extractLabel(String message) {
        if (message == null || message.isBlank()) {
            return "";
        }
        String trimmed = message.trim();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        int spaceIndex = trimmed.indexOf(' ');
        String label = spaceIndex >= 0 ? trimmed.substring(0, spaceIndex) : trimmed;
        return label.toLowerCase(Locale.ROOT);
    }

    public static String normalizeCommand(String command) {
        if (command == null) {
            return "";
        }
        String trimmed = command.trim();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    public boolean hasGroup(String group) {
        return groups.containsKey(group.toLowerCase(Locale.ROOT));
    }

    public Set<String> getGroupNames() {
        return groups.keySet();
    }

    public Set<String> getGroupCommands(String group) {
        Set<String> commands = groups.get(group.toLowerCase(Locale.ROOT));
        return commands != null ? commands : Set.of();
    }

    public boolean addCommand(FileConfiguration config, String group, String command) {
        String normalizedGroup = group.toLowerCase(Locale.ROOT);
        String normalizedCmd = normalizeCommand(command);
        if (normalizedCmd.isEmpty()) {
            return false;
        }
        List<String> list = new ArrayList<>(config.getStringList("groups." + normalizedGroup));
        for (String existing : list) {
            if (normalizeCommand(existing).equals(normalizedCmd)) {
                return false;
            }
        }
        list.add(normalizedCmd);
        config.set("groups." + normalizedGroup, list);
        reload(config);
        return true;
    }

    public boolean removeCommand(FileConfiguration config, String group, String command) {
        String normalizedGroup = group.toLowerCase(Locale.ROOT);
        String normalizedCmd = normalizeCommand(command);
        List<String> list = new ArrayList<>(config.getStringList("groups." + normalizedGroup));
        boolean removed = list.removeIf(existing -> normalizeCommand(existing).equals(normalizedCmd));
        if (!removed) {
            return false;
        }
        config.set("groups." + normalizedGroup, list);
        reload(config);
        return true;
    }

    public boolean isTabCompleteFilter() {
        return tabCompleteFilter;
    }

    public boolean isCommandBlock() {
        return commandBlock;
    }

    public boolean isBlockColonCommands() {
        return blockColonCommands;
    }

    public boolean isNotifyAdmins() {
        return notifyAdmins;
    }
}
