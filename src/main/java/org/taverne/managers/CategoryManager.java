package org.taverne.managers;

import org.taverne.tchatvernes;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryManager {

    private final tchatvernes plugin;
    private List<String> categories;

    public CategoryManager(tchatvernes plugin) {
        this.plugin = plugin;
        loadCategories();
    }

    private void loadCategories() {
        this.categories = plugin.getConfig().getStringList("categories");
        // Catégories par défaut si la config est vide
        if (this.categories.isEmpty()) {
            this.categories.add("Info");
            this.categories.add("Event");
            this.categories.add("VIP");
            saveCategories();
        }
    }

    public void saveCategories() {
        plugin.getConfig().set("categories", this.categories);
        plugin.saveConfig();
    }

    public boolean createCategory(String name) {
        // On vérifie si elle existe déjà (insensible à la casse)
        if (isValid(name)) return false;

        categories.add(name);
        saveCategories();
        return true;
    }

    public boolean deleteCategory(String name) {
        // On cherche le vrai nom pour le supprimer
        String exact = getExactName(name);
        if (categories.contains(exact)) {
            categories.remove(exact);
            saveCategories();
            return true;
        }
        return false;
    }

    public List<String> getCategories() {
        return categories;
    }

    public boolean isValid(String name) {
        for (String cat : categories) {
            if (cat.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public String getExactName(String name) {
        for (String cat : categories) {
            if (cat.equalsIgnoreCase(name)) return cat;
        }
        return name;
    }

    // Helper pour afficher la liste proprement (ex: "Info, Event, VIP")
    public String getFormattedList() {
        return String.join(", ", categories);
    }
}