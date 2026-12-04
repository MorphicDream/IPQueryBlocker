package dev.morphicdream.iPQueryBlocker;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;

public class IPBanCommand extends Command {

    private final IPQueryBlocker plugin;

    public IPBanCommand(IPQueryBlocker plugin) {
        super("ipban", "ipban.use"); // permission optional
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!sender.equals(plugin.getProxy().getConsole())) {
            sender.sendMessage(new TextComponent("§cThis command can only be used from console."));
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(new TextComponent("§eUsage:"));
            sender.sendMessage(new TextComponent("§e/ipban add <ip>"));
            sender.sendMessage(new TextComponent("§e/ipban remove <ip>"));
            sender.sendMessage(new TextComponent("§e/ipban reload"));
            return;
        }

        switch (args[0].toLowerCase()) {
            case "add":
                if (args.length != 2) {
                    sender.sendMessage(new TextComponent("§cUsage: /ipban add <ip>"));
                    return;
                }
                if (plugin.addIP(args[1])) {
                    sender.sendMessage(new TextComponent("§aAdded IP: " + args[1]));
                }else{
                    sender.sendMessage(new TextComponent("§cIP: " + args[1] + " already banned"));
                }
                break;
            case "remove":
                if (args.length != 2) {
                    sender.sendMessage(new TextComponent("§cUsage: /ipban remove <ip>"));
                    return;
                }
                if (plugin.removeIP(args[1])) {
                    sender.sendMessage(new TextComponent("§aRemoved IP: " + args[1]));
                }else{
                    sender.sendMessage(new TextComponent("§cIP: " + args[1] + " doesn't exist to be removed"));
                }
                break;

            case "reload":
                plugin.reloadConfig();
                sender.sendMessage(new TextComponent("§aReloaded config."));
                break;

            case "list":
                StringBuilder list = new StringBuilder();
                for( String ip : plugin.getBannedIps()){
                    list.append(ip).append("\n");
                }
                sender.sendMessage(new TextComponent(list.toString()));

            default:
                sender.sendMessage(new TextComponent("§cUnknown subcommand."));
        }
    }
}

