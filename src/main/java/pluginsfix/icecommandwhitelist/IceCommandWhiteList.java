package pluginsfix.icecommandwhitelist;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icecommandwhitelist.command.WhitelistCommand;
import pluginsfix.icecommandwhitelist.config.MessageService;
import pluginsfix.icecommandwhitelist.config.WhitelistConfig;
import pluginsfix.icecommandwhitelist.listener.CommandFilterListener;

import java.io.File;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class IceCommandWhiteList extends JavaPlugin {

    private final WhitelistConfig whitelistConfig = new WhitelistConfig();
    private final MessageService messageService = new MessageService();
    private final Set<UUID> mutedNotifyAdmins = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveMessagesFile();

        reloadPluginConfig();

        getServer().getPluginManager().registerEvents(
                new CommandFilterListener(this, whitelistConfig, messageService),
                this
        );

        PluginCommand adminCmd = getCommand("icwl");
        if (adminCmd != null) {
            WhitelistCommand executor = new WhitelistCommand(this, whitelistConfig, messageService);
            adminCmd.setExecutor(executor);
            adminCmd.setTabCompleter(executor);
        }
    }

    public void reloadPluginConfig() {
        reloadConfig();
        whitelistConfig.reload(getConfig());
        messageService.reload(new File(getDataFolder(), "messages.yml"));
        refreshOnlinePlayersCommands();
    }

    public void refreshOnlinePlayersCommands() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(this, task -> player.updateCommands(), null);
        }
    }

    public boolean isNotifyMuted(UUID uuid) {
        return mutedNotifyAdmins.contains(uuid);
    }

    public boolean toggleNotify(UUID uuid) {
        if (mutedNotifyAdmins.remove(uuid)) {
            return true;
        }
        mutedNotifyAdmins.add(uuid);
        return false;
    }

    private void saveMessagesFile() {
        File messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false);
        }
    }
}
