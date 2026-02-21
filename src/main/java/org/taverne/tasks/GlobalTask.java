package org.taverne.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.taverne.tchatvernes;

public class GlobalTask extends BukkitRunnable {

    private final tchatvernes plugin;

    public GlobalTask(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        long now = System.currentTimeMillis();

        // Réglages Kick (reste global pour l'instant, ou modifiable si tu veux)
        int kickMinutes = plugin.getConfig().getInt("settings.kick-timer", 10);
        long kickMillis = kickMinutes * 60 * 1000L;

        for (Player p : Bukkit.getOnlinePlayers()) {
            // Sécurité
            if (p == null || !p.isOnline()) continue;

            long lastMove = plugin.getLastMoveTime(p);
            long timeInactive = now - lastMove;

            // 1. KICK (Prioritaire)
            if (kickMinutes > 0 && timeInactive >= kickMillis) {
                if (p.hasPermission("tchatvernes.antikick")) continue;
                String kickReason = plugin.getConfig().getString("settings.kick-reason", "§cAbsent depuis trop longtemps.");
                Bukkit.getScheduler().runTask(plugin, () -> p.kickPlayer(kickReason.replace("&", "§")));
                continue;
            }

            // 2. AFK DYNAMIQUE (MODIFIÉ)
            // On récupère le temps propre à CE joueur
            long requiredTime = plugin.getUpgradeManager().getPlayerAfkThreshold(p);

            // Si le joueur a dépassé SON temps limite et n'est pas encore AFK
            if (timeInactive >= requiredTime && !plugin.isAfk(p)) {
                plugin.setAfk(p, true);
            }
        }

        // Nettoyage Messages expirés
        if (now % 60000 < 100) {
            plugin.getMessageManager().cleanupExpiredMessages();
        }
    }
}