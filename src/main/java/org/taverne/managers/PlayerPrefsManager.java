package org.taverne.managers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.bukkit.entity.Player;
import org.taverne.tchatvernes;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PlayerPrefsManager {

    private final tchatvernes plugin;
    private final File dataFile;
    private final Gson gson;

    // Deux listes distinctes :
    // 1. Les catégories masquées (ex: "Info")
    private Map<UUID, Set<String>> hiddenCategories = new ConcurrentHashMap<>();
    // 2. Les messages spécifiques masqués (ex: "1234-5678-...")
    private Map<UUID, Set<String>> hiddenMessages = new ConcurrentHashMap<>();

    public PlayerPrefsManager(tchatvernes plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "user_prefs.json");
        this.gson = new Gson();
        loadPrefs();
    }

    // --- GESTION CATÉGORIE ---
    public boolean isCategoryVisible(Player player, String category) {
        Set<String> hidden = hiddenCategories.get(player.getUniqueId());
        return hidden == null || !hidden.contains(category);
    }

    public void toggleCategory(Player player, String category) {
        toggleSet(hiddenCategories, player.getUniqueId(), category);
    }

    // --- GESTION MESSAGE SPÉCIFIQUE ---
    public boolean isMessageVisible(Player player, UUID msgUuid) {
        Set<String> hidden = hiddenMessages.get(player.getUniqueId());
        return hidden == null || !hidden.contains(msgUuid.toString());
    }

    public void toggleMessage(Player player, UUID msgUuid) {
        toggleSet(hiddenMessages, player.getUniqueId(), msgUuid.toString());
    }

    // Méthode utilitaire pour éviter de dupliquer le code
    private void toggleSet(Map<UUID, Set<String>> map, UUID playerUuid, String value) {
        map.putIfAbsent(playerUuid, new HashSet<>());
        Set<String> set = map.get(playerUuid);
        if (set.contains(value)) set.remove(value);
        else set.add(value);
        savePrefs();
    }

    public boolean isVisible(Player player, String category) {
        Set<String> hidden = hiddenCategories.get(player.getUniqueId());
        // Si null (pas de préférence) ou ne contient pas la catégorie -> Visible
        return hidden == null || !hidden.contains(category);
    }

    public void toggleVisibility(Player player, String category) {
        UUID uuid = player.getUniqueId();
        hiddenCategories.putIfAbsent(uuid, new HashSet<>());

        Set<String> hidden = hiddenCategories.get(uuid);

        if (hidden.contains(category)) {
            hidden.remove(category); // Devient visible
            // J'ai supprimé le message "Vous voyez maintenant..."
        } else {
            hidden.add(category); // Devient masqué
            // J'ai supprimé le message "Vous ne voyez plus..."
        }

        savePrefs();
    }

    // --- SAUVEGARDE / CHARGEMENT (Modifié pour gérer les deux maps) ---

    // Petite classe conteneur pour le JSON
    private static class PrefsData {
        Map<UUID, Set<String>> cats;
        Map<UUID, Set<String>> msgs;
    }

    public void savePrefs() {
        try (Writer writer = new FileWriter(dataFile)) {
            PrefsData data = new PrefsData();
            data.cats = hiddenCategories;
            data.msgs = hiddenMessages;
            gson.toJson(data, writer);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadPrefs() {
        if (!dataFile.exists()) return;
        try (Reader reader = new FileReader(dataFile)) {
            PrefsData data = gson.fromJson(reader, PrefsData.class);
            if (data != null) {
                if (data.cats != null) hiddenCategories = data.cats;
                if (data.msgs != null) hiddenMessages = data.msgs;
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}