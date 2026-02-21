package org.taverne.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.taverne.tchatvernes;

public class PlayerListener implements Listener {

    private final tchatvernes plugin;

    public PlayerListener(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // 1. Désactiver le message par défaut
        event.setJoinMessage(null);

        Player player = event.getPlayer();

        // 2. Récupérer le format depuis la config (ou mettre une valeur par défaut)
        String rawMsg = plugin.getConfig().getString("messages.join", "&8[&a+&8] &7%player%");
        String formattedMsg = rawMsg.replace("&", "§").replace("%player%", player.getName());

        // 3. Diffuser manuellement en respectant les préférences
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            // "join_leave" est l'ID de catégorie utilisé dans le GUI
            if (plugin.getPrefsManager().isVisible(onlinePlayer, "join_leave")) {
                onlinePlayer.sendMessage(formattedMsg);
            }
        }

        // (Optionnel) Jouer un son discret à ceux qui ont les messages activés ?
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Même logique pour la déconnexion
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        String rawMsg = plugin.getConfig().getString("messages.leave", "&8[&c-&8] &7%player%");
        String formattedMsg = rawMsg.replace("&", "§").replace("%player%", player.getName());

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (plugin.getPrefsManager().isVisible(onlinePlayer, "join_leave")) {
                onlinePlayer.sendMessage(formattedMsg);
            }
        }
    }
}