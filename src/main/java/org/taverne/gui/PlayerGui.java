package org.taverne.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.taverne.tchatvernes;
import org.taverne.models.AutoMessage;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class PlayerGui {

    private final tchatvernes plugin;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public static final String TITLE_MAIN = "§8» §6Catégories & Système";
    public static final String TITLE_CAT_PREFIX = "§8» §eCatégorie: ";
    public static final String TITLE_CONFIRM = "§c§lSupprimer ce message ?";

    public PlayerGui(tchatvernes plugin) {
        this.plugin = plugin;
    }

    // =================================================================
    // 1. MENU PRINCIPAL
    // =================================================================
    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_MAIN);

        // Bouton Création
        if (player.hasPermission("tchatvernes.mod")) {
            inv.setItem(4, GuiManager.createItem(Material.EMERALD, "§a§lCréer un message", "§7Cliquez pour lancer l'assistant"));
        }

        // Système
        addSystemToggle(inv, player, 0, "afk_alert", Material.CLOCK, "Alertes AFK");
        addSystemToggle(inv, player, 8, "join_leave", Material.OAK_DOOR, "Connexions");

        // --- LISTE DES CATÉGORIES ---
        List<String> categories = plugin.getCategoryManager().getCategories();

        // On commence au slot 9 (2ème ligne)
        int slot = 9;

        for (String cat : categories) {
            long count = plugin.getMessageManager().getMessages().stream()
                    .filter(m -> m.getCategory().equalsIgnoreCase(cat))
                    .count();

            if (count == 0) continue; // Masquer si vide

            ItemStack item = GuiManager.createItemWithId(
                    Material.BOOK,
                    "§6" + cat,
                    cat,
                    "§7Contient : §e" + count + " message(s)",
                    "§7Cliquez pour gérer."
            );

            // On s'arrête à la ligne de navigation (slot 45)
            if (slot < 45) {
                inv.setItem(slot, item);
                slot++;
            }
        }

        inv.setItem(49, GuiManager.createItem(Material.BARRIER, "§cFermer"));
        player.openInventory(inv);
    }

    // =================================================================
    // 2. SOUS-MENU AVEC PAGINATION (Page 1, 2, 3...)
    // =================================================================
    public void openCategoryMenu(Player player, String categoryId, int page) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_CAT_PREFIX + categoryId);

        // 1. On récupère tous les messages de la catégorie
        List<AutoMessage> allMsgs = plugin.getMessageManager().getMessages().stream()
                .filter(m -> {
                    String c = m.getCategory() != null ? m.getCategory() : "Defaut";
                    return c.equalsIgnoreCase(categoryId);
                })
                .collect(Collectors.toList());

        // 2. Calculs de pagination (45 items par page)
        int itemsPerPage = 45;
        int startIndex = page * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allMsgs.size());

        // 3. Boucle d'affichage
        int slot = 0;
        for (int i = startIndex; i < endIndex; i++) {
            AutoMessage msg = allMsgs.get(i);
            boolean isVisible = plugin.getPrefsManager().isMessageVisible(player, msg.getUuid());

            // --- Construction du Lore ---
            List<String> lore = new ArrayList<>();
            lore.add(isVisible ? "§a✔ Visible" : "§c✖ Masqué");

            // Intervalle & Expiration
            int minutes = msg.getInterval() / 60;
            lore.add("§7⏱ Intervalle: " + (minutes > 0 ? minutes + "m" : msg.getInterval() + "s"));

            if (msg.getExpiration() > 0) {
                String dateStr = dateFormat.format(new Date(msg.getExpiration()));
                lore.add(msg.isExpired() ? "§c⚠ EXPIRÉ: " + dateStr : "§e📅 Fin: " + dateStr);
            }
            lore.add("");
            lore.add("§7Clic Gauche : §bMasquer/Afficher");
            if (player.hasPermission("tchatvernes.mod")) lore.add("§cClic Droit : §4SUPPRIMER");

            ItemStack item = GuiManager.createItemWithId(
                    isVisible ? Material.PAPER : Material.MAP,
                    "§e" + (msg.getTitle() != null ? msg.getTitle() : "Message"),
                    "msg:" + msg.getUuid().toString(),
                    lore.toArray(new String[0])
            );

            inv.setItem(slot, item);
            slot++;
        }

        // --- BARRE DE NAVIGATION ---

        // Bouton Précédent
        if (page > 0) {
            inv.setItem(45, GuiManager.createItemWithId(Material.ARROW, "§ePage Précédente", "page:" + (page - 1)));
        }

        // Bouton Suivant
        if (endIndex < allMsgs.size()) {
            inv.setItem(53, GuiManager.createItemWithId(Material.ARROW, "§ePage Suivante", "page:" + (page + 1)));
        }

        // Bouton Retour
        inv.setItem(49, GuiManager.createItem(Material.BARRIER, "§cRetour"));

        player.openInventory(inv);
    }

    // =================================================================
    // 3. MENU DE CONFIRMATION (NOUVEAU)
    // =================================================================
    public void openConfirmMenu(Player player, AutoMessage msg) {
        Inventory inv = Bukkit.createInventory(null, 9, TITLE_CONFIRM);

        // Bouton CONFIRMER (Vert)
        ItemStack yes = GuiManager.createItemWithId(
                Material.LIME_WOOL,
                "§a§lOUI, SUPPRIMER",
                "confirm:yes:" + msg.getUuid().toString(),
                "§7Cette action est irréversible."
        );

        // Bouton ANNULER (Rouge)
        ItemStack no = GuiManager.createItemWithId(
                Material.RED_WOOL,
                "§c§lNON, ANNULER",
                "confirm:no:" + msg.getCategory(),
                "§7Retour à la liste."
        );

        // Item Info (au milieu pour rappel)
        ItemStack info = GuiManager.createItem(
                Material.PAPER,
                "§e" + msg.getTitle(),
                "§7" + (msg.getContent().length() > 30 ? msg.getContent().substring(0, 30) + "..." : msg.getContent())
        );

        // Disposition : 4 cases OUI, 1 Info, 4 cases NON
        inv.setItem(0, yes); inv.setItem(1, yes); inv.setItem(2, yes); inv.setItem(3, yes);
        inv.setItem(4, info);
        inv.setItem(5, no); inv.setItem(6, no); inv.setItem(7, no); inv.setItem(8, no);

        player.openInventory(inv);
    }

    // =================================================================
    // HELPER
    // =================================================================
    private void addSystemToggle(Inventory inv, Player player, int slot, String prefKey, Material mat, String name) {
        boolean visible = plugin.getPrefsManager().isVisible(player, prefKey);
        inv.setItem(slot, GuiManager.createItemWithId(
                mat, (visible ? "§a" : "§c") + name, "sys:" + prefKey,
                visible ? "§a✔ Actif" : "§c✖ Désactivé"
        ));
    }
}