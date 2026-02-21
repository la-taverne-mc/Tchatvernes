package org.taverne.managers;

import org.bukkit.entity.Player;
import org.taverne.models.AutoMessage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EditorManager {

    // Enum des étapes (Mise à jour avec EXPIRATION et INTERVAL)
    public enum Step {
        TITLE,
        CATEGORY,
        EXPIRATION, // <--- NOUVEAU (Pour les Events)
        INTERVAL,   // (Anciennement TIME)
        CONTENT
    }

    // Classe interne pour la session en cours
    public static class EditorSession {
        public Step step;
        public AutoMessage draft; // On stocke l'objet directement

        public EditorSession() {
            this.step = Step.TITLE;
            // On initialise un message vide avec des valeurs par défaut pour éviter les null pointer
            this.draft = new AutoMessage("Sans titre", "Contenu vide", "Defaut", 300);
        }
    }

    private final Map<UUID, EditorSession> sessions = new HashMap<>();

    // --- DÉMARRAGE ---
    public void startCreation(Player p) {
        sessions.put(p.getUniqueId(), new EditorSession());

        p.sendMessage("§8§m--------------------------------");
        p.sendMessage("§a§lCréation de message - Étape 1/4");
        p.sendMessage("§7Entrez le §eTITRE §7de ce message (ex: Annonce VIP)");
        p.sendMessage("§7(Tapez 'cancel' pour annuler)");
    }

    // --- GESTION DE LA SESSION ---

    public boolean isCreating(Player p) {
        return sessions.containsKey(p.getUniqueId());
    }

    public void stopCreation(Player p) {
        sessions.remove(p.getUniqueId());
    }

    // --- GETTERS / SETTERS POUR LE LISTENER ---

    public Step getStep(Player p) {
        if (!isCreating(p)) return null;
        return sessions.get(p.getUniqueId()).step;
    }

    public void setStep(Player p, Step step) {
        if (isCreating(p)) {
            sessions.get(p.getUniqueId()).step = step;
        }
    }

    public AutoMessage getDraft(Player p) {
        if (!isCreating(p)) return null;
        return sessions.get(p.getUniqueId()).draft;
    }

    // Pour compatibilité si vous avez gardé d'anciens noms de méthode
    public boolean isEditing(Player p) { return isCreating(p); }
    public void stopEditing(Player p) { stopCreation(p); }
}