package pluginsfix.icecommandwhitelist.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import pluginsfix.icecommandwhitelist.IceCommandWhiteList;
import pluginsfix.icecommandwhitelist.config.MessageService;
import pluginsfix.icecommandwhitelist.config.WhitelistConfig;

import java.util.Map;
import java.util.Set;

public final class CommandFilterListener implements Listener {

    private static final String BYPASS_PERMISSION = "icecommandwhitelist.bypass";
    private static final String ADMIN_PERMISSION = "icecommandwhitelist.admin";
    private static final String NOTIFY_PERMISSION = "icecommandwhitelist.notify";

    private final IceCommandWhiteList plugin;
    private final WhitelistConfig config;
    private final MessageService messages;

    public CommandFilterListener(
            IceCommandWhiteList plugin,
            WhitelistConfig config,
            MessageService messages
    ) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerCommandSend(PlayerCommandSendEvent event) {
        if (!config.isTabCompleteFilter()) {
            return;
        }
        Player player = event.getPlayer();
        if (hasBypass(player)) {
            return;
        }
        Set<String> allowed = config.getAllowedCommands(player);
        event.getCommands().removeIf(command -> !config.isCommandAllowed(command, allowed));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if (!config.isCommandBlock()) {
            return;
        }
        Player player = event.getPlayer();
        if (hasBypass(player)) {
            return;
        }
        String label = WhitelistConfig.extractLabel(event.getMessage());
        if (label.isEmpty()) {
            return;
        }
        Set<String> allowed = config.getAllowedCommands(player);
        if (!config.isCommandAllowed(label, allowed)) {
            event.setCancelled(true);
            messages.send(player, "command-blocked");
            notifyAdmins(player, event.getMessage());
        }
    }

    private void notifyAdmins(Player offender, String rawCommand) {
        if (!config.isNotifyAdmins()) {
            return;
        }
        String commandText = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
        Map<String, String> placeholders = Map.of(
                "{player}", offender.getName(),
                "{command}", commandText
        );
        messages.send(Bukkit.getConsoleSender(), "admin-notify", placeholders);
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(offender)) {
                continue;
            }
            if ((online.hasPermission(NOTIFY_PERMISSION) || online.hasPermission(ADMIN_PERMISSION))
                    && !plugin.isNotifyMuted(online.getUniqueId())) {
                messages.send(online, "admin-notify", placeholders);
            }
        }
    }

    private boolean hasBypass(Player player) {
        return player.hasPermission(ADMIN_PERMISSION) || player.hasPermission(BYPASS_PERMISSION);
    }
}
