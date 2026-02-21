package org.taverne.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.taverne.tchatvernes;
import org.taverne.models.AutoMessage;

public class BroadcastTask extends BukkitRunnable {

    private final tchatvernes plugin;

    public BroadcastTask(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        long now = System.currentTimeMillis();

        for (AutoMessage msg : plugin.getMessageManager().getMessages()) {
            if (!msg.isEnabled()) continue;

            // --- 1. VERIFICATION EXPIRATION (NOUVEAU) ---
            // Si c'est un événement et que la date est passée, on ne l'envoie pas.
            // (Il sera supprimé plus tard par GlobalTask, mais on le bloque déjà ici)
            if (msg.isExpired()) continue;

            // --- 2. CALCUL INTERVALLE ---
            // Le "getInterval()" est stocké en SECONDES depuis le ChatWizard.
            // Donc on multiplie par 1000 pour avoir des Millisecondes.
            long intervalMillis = msg.getInterval() * 1000L;

            if (now - msg.getLastBroadcastTime() >= intervalMillis) {
                broadcastToPlayers(msg);
                msg.setLastBroadcastTime(now);
            }
        }
    }

    private void broadcastToPlayers(AutoMessage msg) {
        // Préparation du message
        String prefix = "§8[§b" + msg.getCategory() + "§8] §r";
        String finalMessage = prefix + msg.getContent().replace("&", "§"); // Sûr d'avoir les couleurs

        for (Player p : Bukkit.getOnlinePlayers()) {

            // A. Est-ce que le joueur a masqué toute la catégorie ?
            // Note: assurez-vous que la méthode s'appelle 'isVisible' ou 'isCategoryVisible' dans PrefsManager
            // J'utilise 'isVisible' car c'est ce qu'on a utilisé dans les commandes précédentes.
            boolean catVisible = plugin.getPrefsManager().isVisible(p, msg.getCategory());

            // B. Est-ce que le joueur a masqué ce message précis ?
            boolean msgVisible = plugin.getPrefsManager().isMessageVisible(p, msg.getUuid());

            // Si les deux sont OK et que le joueur n'est pas AFK (optionnel, selon tes gouts)
            if (catVisible && msgVisible) {
                p.sendMessage(finalMessage);
            }
        }
    }
}