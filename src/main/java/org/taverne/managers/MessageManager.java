package org.taverne.managers;

import org.bukkit.configuration.ConfigurationSection;
import org.taverne.tchatvernes;
import org.taverne.models.AutoMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageManager {

    private final tchatvernes plugin;
    private final List<AutoMessage> messages = new ArrayList<>();

    public MessageManager(tchatvernes plugin) {
        this.plugin = plugin;
        loadMessages();
    }

    // --- CHARGEMENT ---
    public void loadMessages() {
        messages.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("messages");

        if (section == null) return;

        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String path = "messages." + key;

                AutoMessage msg = new AutoMessage(uuid);
                msg.setTitle(plugin.getConfig().getString(path + ".title"));
                msg.setContent(plugin.getConfig().getString(path + ".content"));
                msg.setCategory(plugin.getConfig().getString(path + ".category"));
                msg.setInterval(plugin.getConfig().getInt(path + ".interval"));
                msg.setEnabled(plugin.getConfig().getBoolean(path + ".enabled"));

                // Chargement de l'expiration (0 par défaut)
                msg.setExpiration(plugin.getConfig().getLong(path + ".expiration", 0));

                messages.add(msg);
            } catch (Exception e) {
                plugin.getLogger().warning("Erreur lors du chargement du message ID: " + key);
            }
        }
    }

    // --- SAUVEGARDE ---
    public void saveMessages() {
        plugin.getConfig().set("messages", null); // Reset pour éviter les fantômes

        for (AutoMessage msg : messages) {
            String path = "messages." + msg.getUuid().toString();

            plugin.getConfig().set(path + ".title", msg.getTitle());
            plugin.getConfig().set(path + ".content", msg.getContent());
            plugin.getConfig().set(path + ".category", msg.getCategory());
            plugin.getConfig().set(path + ".interval", msg.getInterval());
            plugin.getConfig().set(path + ".enabled", msg.isEnabled());
            plugin.getConfig().set(path + ".expiration", msg.getExpiration());
        }
        plugin.saveConfig();
    }

    // --- GESTION (Add/Delete) ---
    public void addMessage(AutoMessage message) {
        this.messages.add(message);
        saveMessages();
    }

    public void deleteMessage(UUID uuid) {
        messages.removeIf(msg -> msg.getUuid().equals(uuid));
        saveMessages();
    }

    // --- GETTER ---
    public List<AutoMessage> getMessages() {
        return messages;
    }

    // --- NOUVEAU : NETTOYAGE AUTOMATIQUE ---
    public void cleanupExpiredMessages() {
        long oneHour = 3600 * 1000; // 1 heure en ms
        long now = System.currentTimeMillis();

        // On supprime SI : (Date définie > 0) ET (Maintenant > Expiration + 1h)
        boolean removed = messages.removeIf(msg ->
                msg.getExpiration() > 0 && now > (msg.getExpiration() + oneHour)
        );

        if (removed) {
            saveMessages();
            plugin.getLogger().info("[Tchatvernes] Nettoyage : Des messages d'événements terminés ont été supprimés.");
        }
    }
}