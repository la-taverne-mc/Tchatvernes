package org.taverne.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.taverne.tchatvernes;
import org.taverne.gui.UpgradeGui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AfkCommand implements CommandExecutor, TabCompleter {

    private final tchatvernes plugin;

    public AfkCommand(tchatvernes plugin) {
        this.plugin = plugin;
    }

    // ==========================================
    // EXÉCUTION
    // ==========================================
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeul un joueur peut utiliser cette commande.");
            return true;
        }
        Player player = (Player) sender;

        // 1. SIMPLE TOGGLE (/afk)
        if (args.length == 0) {
            // On remet le compteur d'inactivité à zéro
            plugin.updateLastMove(player);
            // On inverse le statut via le Main
            boolean isCurrentlyAfk = plugin.isAfk(player);
            plugin.setAfk(player, !isCurrentlyAfk);
            return true;
        }

        String sub = args[0].toLowerCase();

        // 2. BOUTIQUE / UPGRADE (/afk upgrade)
        if (sub.equals("upgrade") || sub.equals("shop")) {
            new UpgradeGui(plugin).openUpgradeMenu(player);
            return true;
        }

        // 3. ADMIN / MODÉRATION (/afk mod ...)
        if (sub.equals("mod")) {
            if (!player.hasPermission("tchatvernes.mod")) {
                player.sendMessage("§cPermission refusée.");
                return true;
            }
            if (args.length < 2) {
                player.sendMessage("§cUsage: /afk mod <check|add|remove> <Joueur>");
                return true;
            }
            handleAfkMod(player, args);
            return true;
        }

        // Si argument inconnu
        player.sendMessage("§cCommande inconnue. Faites /afk ou /afk upgrade");
        return true;
    }

    // ==========================================
    // LOGIQUE ADMIN (Déplacée ici)
    // ==========================================
    private void handleAfkMod(Player p, String[] args) {
        String action = args[1].toLowerCase();

        if (args.length < 3) {
            p.sendMessage("§cPrécisez un joueur.");
            return;
        }

        Player target = Bukkit.getPlayer(args[2]);
        if (target == null) {
            p.sendMessage("§cJoueur introuvable.");
            return;
        }

        int currentLevel = plugin.getUpgradeManager().getLevel(target);

        // --- CHECK ---
        if (action.equals("check")) {
            long timeMs = plugin.getUpgradeManager().getPlayerAfkThreshold(target);
            int timeMin = (int) (timeMs / 60000);

            p.sendMessage("§8§m-----------------------------");
            p.sendMessage("§6Infos AFK de : §e" + target.getName());
            p.sendMessage("§7Niveau actuel : §b" + currentLevel + " / 6");
            p.sendMessage("§7Délai avant AFK : §f" + timeMin + " minutes");
            p.sendMessage("§8§m-----------------------------");
        }

        // --- ADD / REMOVE ---
        else if (action.equals("add") || action.equals("remove")) {
            int amount = 1;
            if (args.length >= 4) {
                try { amount = Integer.parseInt(args[3]); }
                catch (NumberFormatException e) { p.sendMessage("§cNombre invalide."); return; }
            }

            if (action.equals("add")) {
                int newLevel = Math.min(currentLevel + amount, 6); // Max 6
                plugin.getUpgradeManager().setLevel(target, newLevel);
                p.sendMessage("§aNiveau de " + target.getName() + " augmenté (§e" + newLevel + "§a).");
            }
            else {
                int newLevel = Math.max(currentLevel - amount, 0); // Min 0
                plugin.getUpgradeManager().setLevel(target, newLevel);
                p.sendMessage("§cNiveau de " + target.getName() + " réduit (§e" + newLevel + "§c).");
            }
        }
        else {
            p.sendMessage("§cUsage: /afk mod <check|add|remove>");
        }
    }

    // ==========================================
    // TAB COMPLETION
    // ==========================================
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            suggestions.add("upgrade");
            suggestions.add("shop");
            if (sender.hasPermission("tchatvernes.mod")) {
                suggestions.add("mod");
            }
            StringUtil.copyPartialMatches(args[0], suggestions, completions);
        }
        else if (args.length == 2 && args[0].equalsIgnoreCase("mod")) {
            if (sender.hasPermission("tchatvernes.mod")) {
                suggestions.add("check");
                suggestions.add("add");
                suggestions.add("remove");
            }
            StringUtil.copyPartialMatches(args[1], suggestions, completions);
        }
        else if (args.length == 3 && args[0].equalsIgnoreCase("mod")) {
            return null; // Affiche la liste des joueurs
        }

        Collections.sort(completions);
        return completions;
    }
}