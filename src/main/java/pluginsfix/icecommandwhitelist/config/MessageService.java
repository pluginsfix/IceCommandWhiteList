package pluginsfix.icecommandwhitelist.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MessageService {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([0-9a-fA-F]{6})");
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private volatile Map<String, String> messages = Map.of();

    public void reload(File file) {
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        Map<String, String> loaded = new HashMap<>();
        for (String key : yaml.getKeys(false)) {
            if (yaml.isString(key)) {
                loaded.put(key, yaml.getString(key));
            }
        }
        String prefix = loaded.get("prefix");
        if (prefix != null) {
            for (Map.Entry<String, String> entry : loaded.entrySet()) {
                entry.setValue(entry.getValue().replace("{prefix}", prefix));
            }
        }
        this.messages = Map.copyOf(loaded);
    }

    public void send(CommandSender sender, String key) {
        String raw = messages.get(key);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        sender.sendMessage(format(raw));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        String raw = messages.get(key);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        String formatted = raw;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            formatted = formatted.replace(entry.getKey(), entry.getValue());
        }
        sender.sendMessage(format(formatted));
    }

    public static Component format(String raw) {
        String normalized = translateHex(raw);
        return LEGACY_SERIALIZER.deserialize(normalized)
                .decoration(TextDecoration.ITALIC, false);
    }

    private static String translateHex(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuilder out = new StringBuilder(input.length());
        while (matcher.find()) {
            matcher.appendReplacement(out, "&#" + matcher.group(1));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
