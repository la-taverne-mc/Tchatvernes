package org.taverne.listeners;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.taverne.tchatvernes;
import org.taverne.gui.GuiManager;
import org.taverne.gui.PlayerGui;
import org.taverne.gui.UpgradeGui; // Assure-toi d'avoir importé ça
import org.taverne.models.AutoMessage;

import java.util.UUID;

public class GuiListener implements Listener {

    private final tchatvernes plugin;

    public GuiListener(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        // LISTE DE TOUS LES TITRES DE MENUS DU PLUGIN
        boolean isMyMenu = title.equals(PlayerGui.TITLE_MAIN)
                || title.startsWith(PlayerGui.TITLE_CAT_PREFIX)
                || title.equals(PlayerGui.TITLE_CONFIRM)
                || title.equals("§8» §6Boutique AFK");

        // Si ce n'est pas un de nos menus, on ne fait rien
        if (!isMyMenu) return;

        // --- SÉCURITÉ ABSOLUE : ON BLOQUE TOUT ---
        event.setCancelled(true);
        // -----------------------------------------

        if (event.getCurrentItem() == null) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCurrentItem();
        PlayerGui gui = new PlayerGui(plugin);
        String id = GuiManager.extractId(item);

        if (id == null) return;

        // =========================================================
        // 1. MENU BOUTIQUE AFK (Nouveau)
        // =========================================================
        if (title.equals("§8» §6Boutique AFK")) {
            if (id.equals("afk:upgrade")) {
                // Tentative d'achat
                if (plugin.getUpgradeManager().buyNextLevel(player)) {
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
                    // On rafraîchit le menu pour voir le nouveau niveau
                    new UpgradeGui(plugin).openUpgradeMenu(player);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                    player.closeInventory();
                }
            }
            return;
        }

        // =========================================================
        // 2. MENU CONFIRMATION (Suppression)
        // =========================================================
        if (title.equals(PlayerGui.TITLE_CONFIRM)) {
            if (id.startsWith("confirm:yes:")) {
                try {
                    UUID uuid = UUID.fromString(id.replace("confirm:yes:", ""));

                    // Récup catégorie pour retour
                    AutoMessage msg = null;
                    for(AutoMessage m : plugin.getMessageManager().getMessages()) {
                        if(m.getUuid().equals(uuid)) { msg = m; break; }
                    }
                    String cat = (msg != null) ? msg.getCategory() : "Defaut";

                    plugin.getMessageManager().deleteMessage(uuid);
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_BREAK, 1, 1);
                    player.sendMessage("§aMessage supprimé.");
                    gui.openCategoryMenu(player, cat, 0);

                } catch (Exception e) { player.closeInventory(); }
            }
            else if (id.startsWith("confirm:no:")) {
                String cat = id.replace("confirm:no:", "");
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                gui.openCategoryMenu(player, cat, 0);
            }
            return;
        }

        // =========================================================
        // 3. SOUS-MENU CATÉGORIE
        // =========================================================
        if (title.startsWith(PlayerGui.TITLE_CAT_PREFIX)) {
            String currentCat = title.replace(PlayerGui.TITLE_CAT_PREFIX, "");

            if (item.getType() == Material.BARRIER) {
                gui.openMainMenu(player);
                return;
            }

            if (id.startsWith("page:")) {
                int page = Integer.parseInt(id.replace("page:", ""));
                gui.openCategoryMenu(player, currentCat, page);
                return;
            }

            if (id.startsWith("msg:")) {
                UUID msgUuid = UUID.fromString(id.replace("msg:", ""));

                // Clic Droit : Supprimer (Confirm)
                if (event.getClick().isRightClick()) {
                    if (!player.hasPermission("tchatvernes.mod")) return;
                    AutoMessage target = null;
                    for (AutoMessage m : plugin.getMessageManager().getMessages()) {
                        if (m.getUuid().equals(msgUuid)) { target = m; break; }
                    }
                    if (target != null) {
                        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                        gui.openConfirmMenu(player, target);
                    }
                    return;
                }

                // Clic Gauche : Toggle
                if (event.getClick().isLeftClick()) {
                    plugin.getPrefsManager().toggleMessage(player, msgUuid);
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1);
                    gui.openCategoryMenu(player, currentCat, 0);
                }
            }
        }

        // =========================================================
        // 4. MENU PRINCIPAL
        // =========================================================
        if (title.equals(PlayerGui.TITLE_MAIN)) {
            if (item.getType() == Material.EMERALD) {
                player.closeInventory();
                plugin.getEditorManager().startCreation(player);
            }
            else if (item.getType() == Material.BARRIER) {
                player.closeInventory();
            }
            else if (id.startsWith("sys:")) {
                plugin.getPrefsManager().toggleVisibility(player, id.replace("sys:", ""));
                gui.openMainMenu(player);
            }
            else if (!id.contains(":")) { // C'est une catégorie
                gui.openCategoryMenu(player, id, 0);
            }
        }
    }
}