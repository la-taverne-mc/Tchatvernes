package org.taverne.gui;

import org.taverne.models.AutoMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class AdminGui {

    public static final String EDIT_TITLE = "§8Édition du Message";

    public void open(Player player, AutoMessage message) {
        Inventory inv = Bukkit.createInventory(null, 27, EDIT_TITLE); // 27 slots (3 lignes) suffisent

        // --- 1. Prévisualisation du contenu ---
        ItemStack preview = GuiManager.createItem(Material.PAPER,
                "§eContenu du message",
                "§7" + message.getContent(), // Affiche le message
                " ",
                "§7(Cliquez pour modifier le texte)"
        );
        inv.setItem(4, preview); // En haut au milieu

        // --- 2. Réglage du Timer (Intervalle) ---
        // On explique les contrôles dans le lore
        ItemStack timer = GuiManager.createItem(Material.CLOCK,
                "§6Intervalle de diffusion",
                "§7Actuel : §b" + message.getInterval() + " minutes",
                " ",
                "§eClic Gauche : §a+1 minute",
                "§eClic Droit : §c-1 minute",
                "§eShift+Clic : §a+10 minutes"
        );
        inv.setItem(11, timer);

        // --- 3. Catégorie ---
        ItemStack category = GuiManager.createItem(Material.NAME_TAG,
                "§6Catégorie",
                "§7Actuelle : §d" + message.getCategory(),
                " ",
                "§7Cliquez pour changer la catégorie"
        );
        inv.setItem(15, category);

        // --- 4. Validation (Sauvegarder et Activer) ---
        // On cache l'UUID du message dans cet item pour le retrouver au clic
        ItemStack saveBtn = GuiManager.createItemWithId(Material.LIME_WOOL,
                "§a§lValider et Activer",
                message.getUuid().toString(), // L'ID caché
                "§7Le message sera visible",
                "§7selon les préférences des joueurs."
        );
        inv.setItem(22, saveBtn); // En bas au milieu

        // --- 5. Annulation / Suppression ---
        ItemStack cancelBtn = GuiManager.createItem(Material.RED_WOOL,
                "§cSupprimer / Annuler",
                "§7Ne pas sauvegarder ce message."
        );
        inv.setItem(18, cancelBtn); // En bas à gauche

        player.openInventory(inv);
    }
}