package org.taverne.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.taverne.tchatvernes;

public class UpgradeGui {

    private final tchatvernes plugin;

    public UpgradeGui(tchatvernes plugin) {
        this.plugin = plugin;
    }

    public void openUpgradeMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8» §6Boutique AFK");

        int currentLevel = plugin.getUpgradeManager().getLevel(player);
        int nextLevel = currentLevel + 1;

        // Récupération du temps de base (Config)
        int baseTime = plugin.getConfig().getInt("settings.afk-timer", 5);

        // Calculs d'affichage
        int currentTime = baseTime + (currentLevel * 5);
        int nextTime = baseTime + (nextLevel * 5);

        // ITEM INFO ACTUEL
        inv.setItem(11, GuiManager.createItem(
                Material.CLOCK,
                "§eVotre niveau actuel : §b" + currentLevel,
                "§7Délai avant AFK : §f" + currentTime + " minutes"
        ));

        // ITEM ACHAT
        if (nextLevel <= 6) {
            int cost = nextLevel;

            ItemStack buyBtn = GuiManager.createItemWithId(
                    Material.EMERALD,
                    "§aAméliorer au Niveau " + nextLevel,
                    "afk:upgrade",
                    "§7Passer à : §e" + nextTime + " minutes", // Affiche 10 min si on est lvl 0
                    " ",
                    "§7Coût : §b" + cost + " Diamants",
                    "§eCliquez pour acheter !"
            );
            inv.setItem(15, buyBtn);
        } else {
            inv.setItem(15, GuiManager.createItem(
                    Material.BARRIER,
                    "§aNiveau Max Atteint",
                    "§7Vous avez le délai maximum (" + currentTime + " min)."
            ));
        }

        // Déco
        ItemStack glass = GuiManager.createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i=0; i<27; i++) {
            if (inv.getItem(i) == null) inv.setItem(i, glass);
        }

        player.openInventory(inv);
    }
}