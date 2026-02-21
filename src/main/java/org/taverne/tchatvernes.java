package org.taverne;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import org.taverne.commands.AfkCommand;
import org.taverne.commands.MainCommand;
import org.taverne.listeners.AfkListener;
import org.taverne.listeners.ChatWizardListener;
import org.taverne.listeners.GuiListener;
import org.taverne.listeners.PlayerListener;
import org.taverne.managers.*;
import org.taverne.tasks.BroadcastTask;
import org.taverne.tasks.GlobalTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class tchatvernes extends JavaPlugin {

    private MessageManager messageManager;
    private PlayerPrefsManager prefsManager;
    private EditorManager editorManager;
    private CategoryManager categoryManager;
    private AfkUpgradeManager upgradeManager;

    // Variables pour l'AFK
    private final Map<UUID, Long> lastMoveTimes = new HashMap<>();
    private final Set<UUID> afkPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.categoryManager = new CategoryManager(this);
        this.messageManager = new MessageManager(this);
        this.prefsManager = new PlayerPrefsManager(this);
        this.editorManager = new EditorManager();
        this.upgradeManager = new AfkUpgradeManager(this);

        getCommand("tchatvernes").setExecutor(new MainCommand(this));
        getCommand("afk").setExecutor(new AfkCommand(this));

        // Enregistrement des Listeners
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatWizardListener(this), this);

        // Listener AFK (Chat + Mouvement)
        getServer().getPluginManager().registerEvents(new AfkListener(this), this);

        new BroadcastTask(this).runTaskTimer(this, 20L, 20L);
        new GlobalTask(this).runTaskTimer(this, 20L, 20L);

        getLogger().info("Tchatvernes chargé !");
    }

    @Override
    public void onDisable() {
        if (prefsManager != null) prefsManager.savePrefs();

        // Sécurité : Retirer l'invincibilité
        for (UUID uuid : afkPlayers) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) p.setInvulnerable(false);
        }
    }

    // --- GESTION DU TEMPS ---

    // CORRECTION ICI : J'ai renommé "updateLastMoveTime" en "updateLastMove"
    public void updateLastMove(Player p) {
        lastMoveTimes.put(p.getUniqueId(), System.currentTimeMillis());
    }

    public long getLastMoveTime(Player p) {
        return lastMoveTimes.getOrDefault(p.getUniqueId(), System.currentTimeMillis());
    }

    // --- GESTION DE L'ÉTAT AFK ---
    public boolean isAfk(Player p) {
        return afkPlayers.contains(p.getUniqueId());
    }

    public void setAfk(Player p, boolean afk) {
        if (afk) {
            // Si déjà AFK, ON NE FAIT RIEN (Évite les doublons)
            if (afkPlayers.contains(p.getUniqueId())) return;

            afkPlayers.add(p.getUniqueId());
            p.setInvulnerable(true);
            p.sendTitle("§cTu est AFK", "§7Encore ?", 10, 72000, 20);
            broadcastAfkChange(p, true);
        }
        else {
            // Si pas AFK, ON NE FAIT RIEN (Évite les doublons)
            if (!afkPlayers.contains(p.getUniqueId())) return;

            afkPlayers.remove(p.getUniqueId());
            p.setInvulnerable(false);
            p.resetTitle();
            broadcastAfkChange(p, false); // SEUL ENDROIT QUI ENVOIE LE MESSAGE
            updateLastMove(p);
        }
    }

    private void broadcastAfkChange(Player target, boolean isAfk) {
        // 1. Récupération du message depuis la config
        String path = isAfk ? "messages.afk-start" : "messages.afk-end";
        String def = isAfk ? "&7%player% &es''est endormi sur sa bière (AFK)" : "&7%player% &eviens de se réveiller (n''est plus AFK)";
        String rawMessage = getConfig().getString(path, def);

        // 2. Remplacement des variables
        String finalMessage = rawMessage.replace("%player%", target.getName()).replace("&", "§");

        // 3. Diffusion
        for (Player p : Bukkit.getOnlinePlayers()) {

            // CAS 1 : C'est le joueur lui-même (target)
            // On lui envoie TOUJOURS le message pour confirmation, même s'il a désactivé les alertes.
            if (p.getUniqueId().equals(target.getUniqueId())) {
                p.sendMessage(finalMessage);
            }

            // CAS 2 : C'est un autre joueur
            // On vérifie s'il veut voir les alertes AFK
            else if (getPrefsManager().isVisible(p, "afk_alert")) {
                p.sendMessage(finalMessage);
            }
        }
    }

    // --- Getters Managers ---
    public MessageManager getMessageManager() { return messageManager; }
    public PlayerPrefsManager getPrefsManager() { return prefsManager; }
    public EditorManager getEditorManager() { return editorManager; }
    public CategoryManager getCategoryManager() { return categoryManager; }
    public AfkUpgradeManager getUpgradeManager() { return upgradeManager; }
}