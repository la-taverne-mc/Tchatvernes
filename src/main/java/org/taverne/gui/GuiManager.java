package org.taverne.gui;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GuiManager {

    // Crée un item simple
    public static ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) {
                meta.setLore(Arrays.asList(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    // Crée un item avec un ID caché (ex: "global") pour les catégories
    public static ItemStack createItemWithId(Material material, String name, String id, String... lore) {
        List<String> loreList = new ArrayList<>(Arrays.asList(lore));
        // On cache l'ID en noir (invisible) en bas du lore
        loreList.add("§0id:" + id);
        return createItem(material, name, loreList.toArray(new String[0]));
    }

    // La méthode qui manquait : Récupère l'ID caché
    public static String extractId(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasLore()) return null;

        List<String> lore = item.getItemMeta().getLore();
        for (String line : lore) {
            if (line.startsWith("§0id:")) {
                return line.replace("§0id:", "");
            }
        }
        return null;
    }
}