package org.taverne.managers;

import org.bukkit.entity.Player;
import org.taverne.tchatvernes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PrefsManager {

    private final tchatvernes plugin;
    // Stockage temporaire en mémoire (Map<Joueur, Map<Categorie, Visible>>)
    // Dans un vrai plugin, il faudrait sauvegarder ça dans un fichier ou SQL.
    private final Map<UUID, Map<String, Boolean>> playerPrefs = new HashMap<>();

    public PrefsManager(tchatvernes plugin) {
        this.plugin = plugin;
    }

    // Vérifie si une catégorie est visible pour un joueur (Par défaut : VRAI)
    public boolean isVisible(Player player, String categoryId) {
        playerPrefs.putIfAbsent(player.getUniqueId(), new HashMap<>());
        // Retourne true par défaut si le joueur n'a jamais touché au réglage
        return playerPrefs.get(player.getUniqueId()).getOrDefault(categoryId, true);
    }
    public boolean isMessageVisible(Player p, UUID msgUuid) {
        // Votre logique de stockage (ex: map<UUID, List<UUID>>)
        return true; // exemple
    }

    // Inverse la visibilité (Toggle)
    public void toggleVisibility(Player player, String categoryId) {
        boolean current = isVisible(player, categoryId);
        playerPrefs.get(player.getUniqueId()).put(categoryId, !current);
    }
}