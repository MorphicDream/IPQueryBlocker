package dev.morphicdream.iPQueryBlocker;

import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IPQueryBlocker extends Plugin implements Listener {

    @Getter
    private final Set<String> bannedIps = new HashSet<>();
    private File configFile;
    private Configuration config;

    @Override
    public void onEnable() {
        loadConfig();
        getProxy().getPluginManager().registerListener(this, this);
        getProxy().getPluginManager().registerCommand(this, new IPBanCommand(this));
        getProxy().getPluginManager().registerCommand(this, new HubCommand(this));
    }

    /**
     * Just loads the config.yml and all of the banned ips
     */
    public void loadConfig() {
        try {
            if (!getDataFolder().exists()) {
                getDataFolder().mkdir();
            }

            configFile = new File(getDataFolder(), "config.yml");

            if (!configFile.exists()) {
                configFile.createNewFile();
                Configuration cfg = new Configuration();
                cfg.set("banned-ips", Collections.emptyList());
                ConfigurationProvider.getProvider(YamlConfiguration.class).save(cfg, configFile);
            }

            config = ConfigurationProvider.getProvider(YamlConfiguration.class).load(configFile);

            bannedIps.clear();
            bannedIps.addAll(config.getStringList("banned-ips"));

        } catch (IOException e) {
            getLogger().severe("Failed to load config.yml");
            e.printStackTrace();
        }
    }

    /**
     * Saves the config.yml, so any new ips will be written
     */
    private void saveConfig() {
        try {
            config.set("banned-ips", bannedIps.stream().toList());
            ConfigurationProvider.getProvider(YamlConfiguration.class).save(config, configFile);
        } catch (IOException e) {
            getLogger().severe("Failed to save config.yml");
            e.printStackTrace();
        }
    }

    /**
     *
     * @param ip This is the IP to add
     * @return boolean true if added, otherwise false
     */
    public boolean addIP(String ip) {
        if(!bannedIps.contains(ip)) {
            bannedIps.add(ip);
            saveConfig();
            return true;
        }
        return false;
    }

    /**
     *
     * @param ip This is the IP to remove
     * @return boolean true if removed, otherwise false
     */
    public boolean removeIP(String ip) {
        if(bannedIps.contains(ip)) {
            bannedIps.remove(ip);
            saveConfig();
            return true;
        }
        return false;
    }

    /**
     * Just a better worded way of reloading the config
     */
    public void reloadConfig() {
        loadConfig();
    }

    /**
     *
     * @param event The event is fired when a minecraft client checks the server is active (usually in the server page)
     */
    @EventHandler
    public void onPing(ProxyPingEvent event) {
        PendingConnection conn = event.getConnection();
        InetSocketAddress socketAddress = (InetSocketAddress) conn.getSocketAddress();
        String ip = socketAddress.getAddress().getHostAddress();

        //getLogger().info("Ping from IP " + ip + " banned = " + bannedIps.contains(ip));

        if (bannedIps.contains(ip)) {
            getLogger().info(ChatColor.RED + "Banned IP: " + ip);
            ServerPing ping = event.getResponse();
            ping.setDescriptionComponent(new TextComponent(""));
            ping.setPlayers(new ServerPing.Players(0, 0, new ServerPing.PlayerInfo[0]));
            ping.setVersion(new ServerPing.Protocol("Unavailable", 1));
            ping.setFavicon((Favicon) null);
            event.setResponse(ping);
        }

    }

    /**
     *
     * @param event Catches the player prelogin so we can sort things out before login
     */
    @EventHandler
    public void onPreLogin(net.md_5.bungee.api.event.PreLoginEvent event) {
        PendingConnection conn = event.getConnection();
        InetSocketAddress addr = (InetSocketAddress) conn.getSocketAddress();
        String ip = addr.getAddress().getHostAddress();

        //getLogger().info("PreLogin from IP: " + ip + " | banned=" + bannedIps.contains(ip));

        if (bannedIps.contains(ip)) {
            getLogger().info(ChatColor.RED + "BLOCKED IP: " + ip);
            event.setCancelled(true);
            event.setReason(null);
        }
    }
}


