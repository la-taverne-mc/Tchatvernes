package org.taverne.listeners;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.taverne.tchatvernes;

public class AfkListener implements Listener {

    private final tchatvernes plugin;

    public AfkListener(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.updateLastMove(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        e.getPlayer().setInvulnerable(false);
        plugin.setAfk(e.getPlayer(), false);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        if (plugin.isAfk(e.getPlayer())) {
            // On retire l'AFK via le Main (qui enverra le message unique)
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                plugin.setAfk(e.getPlayer(), false);
            });
        }
        plugin.updateLastMove(e.getPlayer());
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        String message = e.getMessage().toLowerCase();
        if (message.startsWith("/afk") || message.startsWith("/tchatvernes:afk")) {
            return;
        }

        if (plugin.isAfk(e.getPlayer())) {
            plugin.setAfk(e.getPlayer(), false);
        }
        plugin.updateLastMove(e.getPlayer());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Location from = e.getFrom();
        Location to = e.getTo();

        if (to == null) return;

        // Ignorer rotation de tête
        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        if (plugin.isAfk(e.getPlayer())) {
            plugin.setAfk(e.getPlayer(), false);
        }
        plugin.updateLastMove(e.getPlayer());
    }
}