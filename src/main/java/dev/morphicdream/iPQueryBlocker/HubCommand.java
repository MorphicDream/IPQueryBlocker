package dev.morphicdream.iPQueryBlocker;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

public class HubCommand extends Command {

    private final IPQueryBlocker plugin;

    public HubCommand(IPQueryBlocker plugin) {
        super("hub", null, "lobby");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) {
            sender.sendMessage(new TextComponent("Players only."));
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) sender;

        ServerInfo lobby = ProxyServer.getInstance().getServerInfo("lobby");
        if (lobby == null) {
            player.sendMessage(new TextComponent("Lobby server not found."));
            return;
        }

        player.connect(lobby);
    }
}
