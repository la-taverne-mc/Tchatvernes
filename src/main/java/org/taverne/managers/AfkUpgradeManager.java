package org.taverne.managers;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.taverne.tchatvernes;

import java.io.File;
import java.io.IOException;

public class AfkUpgradeManager {

    private final tchatvernes plugin;
    private File file;
    private FileConfiguration config;

    public AfkUpgradeManager(tchatvernes plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    // ==========================================
    // GESTION DU FICHIER UPGRADES.YML
    // ==========================================
    private void loadConfig() {
        file = new File(plugin.getDataFolder(), "upgrades.yml");
        if (!file.exists()) {
            try { file.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    private void saveConfig() {
        try { config.save(file); } catch (IOException e) { e.printStackTrace(); }
    }

    // ==========================================
    // GESTION DES NIVEAUX
    // ==========================================

    /**
     * Récupère le niveau d'achat du joueur (0 à 6).
     */
    public int getLevel(Player p) {
        return config.getInt(p.getUniqueId().toString(), 0);
    }

    /**
     * Définit le niveau d'un joueur et sauvegarde.
     */
    public void setLevel(Player p, int level) {
        config.set(p.getUniqueId().toString(), level);
        saveConfig();
    }

    // ==========================================
    // LOGIQUE DE TEMPS (CALCUL)
    // ==========================================

    /**
     * Retourne le temps en millisecondes nécessaire pour passer AFK.
     * FORMULE : Temps de Base (config) + (Niveau * 5 minutes).
     */
    public long getPlayerAfkThreshold(Player p) {
        int level = getLevel(p);

        // 1. On récupère le temps par défaut défini dans config.yml (ex: 5 minutes)
        int baseMinutes = plugin.getConfig().getInt("settings.afk-timer", 5);

        // 2. On ajoute 5 minutes BONUS par niveau acheté
        // Lvl 0 -> Bonus 0  => Total 5 min
        // Lvl 1 -> Bonus 5  => Total 10 min
        // Lvl 6 -> Bonus 30 => Total 35 min
        int bonusMinutes = level * 5;

        // 3. Conversion en millisecondes pour le scheduler
        return (baseMinutes + bonusMinutes) * 60 * 1000L;
    }

    // ==========================================
    // LOGIQUE D'ACHAT
    // ==========================================

    /**
     * Tente d'acheter le niveau suivant avec des Diamants.
     */
    public boolean buyNextLevel(Player p) {
        int currentLevel = getLevel(p);
        int nextLevel = currentLevel + 1;

        // Limite max fixée à 6 niveaux
        if (nextLevel > 6) {
            p.sendMessage("§cVous avez déjà atteint le niveau maximum !");
            return false;
        }

        // Le coût est égal au niveau visé (1 diamant pour lvl 1, 2 pour lvl 2...)
        int cost = nextLevel;
        ItemStack currency = new ItemStack(Material.DIAMOND, cost);

        // Vérification de l'inventaire
        if (p.getInventory().containsAtLeast(currency, cost)) {
            // Paiement
            p.getInventory().removeItem(currency);

            // Mise à jour
            setLevel(p, nextLevel);

            // Calcul pour le message de succès
            int base = plugin.getConfig().getInt("settings.afk-timer", 5);
            int newTime = base + (nextLevel * 5);

            p.sendMessage("§a§lSuccès ! §r§aVotre délai avant AFK est passé à " + newTime + " minutes.");
            return true;
        } else {
            p.sendMessage("§cPas assez de diamants ! Il vous en faut " + cost + ".");
            return false;
        }
    }
}