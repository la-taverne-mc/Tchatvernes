package org.taverne.commands;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.taverne.tchatvernes;
import org.taverne.gui.PlayerGui;
import org.taverne.models.AutoMessage;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainCommand implements CommandExecutor, TabCompleter {

    private final tchatvernes plugin;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM HH:mm");

    public MainCommand(tchatvernes plugin) {
        this.plugin = plugin;
    }

    // ==========================================
    // EXECUTION
    // ==========================================
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (args.length == 0) {
            sendMainMenu(player);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "help":
            case "?":
                sendHelp(player);
                break;

            case "gui":
                new PlayerGui(plugin).openMainMenu(player);
                break;

            // --- CRÉATION (Assistant OU Commande rapide) ---
            case "create":
            case "add": // Alias pratique
                if (!player.hasPermission("tchatvernes.mod")) {
                    player.sendMessage("§cPermission refusée.");
                    return true;
                }

                // CAS 1 : Lancer l'assistant (Aucun argument)
                if (args.length == 1) {
                    plugin.getEditorManager().startCreation(player);
                    return true;
                }

                // CAS 2 : Commande rapide (arguments fournis)
                // Syntaxe : /tv create <Cat> <Time> <Titre> ; <Contenu>
                handleQuickCreate(player, args);
                break;

            case "showcat":
                if (args.length < 2) return true;
                sendCategoryView(player, args[1]);
                break;

            case "category":
            case "cat":
                if (!player.hasPermission("tchatvernes.admin")) return true;
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /tv cat <add|remove|list>");
                    return true;
                }
                handleCategoryCommand(player, args);
                break;

            case "delete":
                if (!player.hasPermission("tchatvernes.mod")) return true;
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /tv delete <Titre>");
                    return true;
                }
                handleDelete(player, args);
                break;

            case "reload":
                if (!player.hasPermission("tchatvernes.admin")) return true;
                plugin.reloadConfig();
                player.sendMessage("§aReload effectué.");
                break;

            case "toggle":
                if (args.length < 3) return true;
                handleToggle(player, args[1], args[2]);
                break;

            default:
                sendMainMenu(player);
                break;
        }
        return true;
    }

    // ==========================================
    // LOGIQUE "COMMANDE RAPIDE" (NOUVEAU)
    // ==========================================
    private void handleQuickCreate(Player p, String[] args) {
        // args[0] = create
        // args[1] = Category
        // args[2] = Time (min)
        // args[3...] = Title ; Content

        if (args.length < 5) {
            p.sendMessage("§cUsage rapide :");
            p.sendMessage("§c/tv create <Catégorie> <Min> <Titre> ; <Contenu>");
            p.sendMessage("§7Exemple: /tv create Info 10 Bienvenue ; Bienvenue sur le serveur !");
            return;
        }

        // 1. Validation Catégorie
        String catInput = args[1];
        if (!plugin.getCategoryManager().isValid(catInput)) {
            p.sendMessage("§cCatégorie '" + catInput + "' inconnue.");
            p.sendMessage("§7Disponibles: " + plugin.getCategoryManager().getFormattedList());
            return;
        }
        String category = plugin.getCategoryManager().getExactName(catInput);

        // 2. Validation Temps
        int intervalMinutes;
        try {
            intervalMinutes = Integer.parseInt(args[2]);
            if (intervalMinutes <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            p.sendMessage("§cLe temps doit être un nombre entier valide (minutes).");
            return;
        }

        // 3. Extraction Titre et Contenu (Séparés par ";")
        StringBuilder sb = new StringBuilder();
        for (int i = 3; i < args.length; i++) {
            sb.append(args[i]).append(" ");
        }
        String fullText = sb.toString().trim();

        if (!fullText.contains(";")) {
            p.sendMessage("§cErreur de syntaxe : Séparez le titre et le contenu avec un ';'");
            p.sendMessage("§7Exemple: Titre du message ; Contenu du message");
            return;
        }

        String[] parts = fullText.split(";", 2);
        String title = parts[0].trim().replace("&", "§");
        String content = parts[1].trim().replace("&", "§");

        if (title.isEmpty() || content.isEmpty()) {
            p.sendMessage("§cLe titre ou le contenu ne peut pas être vide.");
            return;
        }

        // 4. Création
        AutoMessage msg = new AutoMessage(title, content, category, intervalMinutes * 60); // *60 pour secondes

        // Note: La création rapide ne gère pas la date d'expiration (Event).
        // Elle est mise à 0 (illimité) par défaut.

        plugin.getMessageManager().addMessage(msg);

        p.sendMessage("§aMessage créé avec succès !");
        p.sendMessage("§7[" + category + "] " + title + " (" + intervalMinutes + "m)");
    }

    // ==========================================
    // LOGIQUES EXISTANTES (Simplifiées pour lecture)
    // ==========================================

    private void handleToggle(Player p, String type, String value) {
        if (type.equals("cat")) {
            plugin.getPrefsManager().toggleVisibility(p, value);
            sendMainMenu(p);
        } else if (type.equals("msg")) {
            try {
                UUID uuid = UUID.fromString(value);
                plugin.getPrefsManager().toggleMessage(p, uuid);
                // Retour intelligent vers la catégorie
                String parentCat = "Defaut";
                for(AutoMessage m : plugin.getMessageManager().getMessages()) {
                    if(m.getUuid().equals(uuid)) { parentCat = m.getCategory(); break; }
                }
                sendCategoryView(p, parentCat);
            } catch (Exception e) { sendMainMenu(p); }
        }
    }

    private void handleDelete(Player p, String[] args) {
        boolean isConfirmed = args[args.length - 1].equalsIgnoreCase("confirm");
        StringBuilder sb = new StringBuilder();
        int limit = isConfirmed ? args.length - 1 : args.length;
        for (int i = 1; i < limit; i++) sb.append(args[i]).append(" ");
        String target = sb.toString().trim();

        AutoMessage msgToDelete = null;
        for (AutoMessage msg : plugin.getMessageManager().getMessages()) {
            if (ChatColor.stripColor(msg.getTitle()).equalsIgnoreCase(target) || msg.getUuid().toString().equals(target)) {
                msgToDelete = msg;
                break;
            }
        }

        if (msgToDelete == null) {
            p.sendMessage("§cMessage introuvable.");
            return;
        }

        if (!isConfirmed) {
            p.sendMessage("§8§m--------------------------------");
            p.sendMessage("§c§lATTENTION ! §7Suppression de :");
            p.sendMessage("§f" + msgToDelete.getTitle());
            TextComponent confirmBtn = new TextComponent("§8[ §a§lCLIQUEZ POUR CONFIRMER §8]");
            confirmBtn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tv delete " + target + " confirm"));
            p.spigot().sendMessage(confirmBtn);
            return;
        }

        plugin.getMessageManager().deleteMessage(msgToDelete.getUuid());
        p.sendMessage("§aMessage supprimé.");
    }

    private void handleCategoryCommand(Player p, String[] args) {
        String action = args[1].toLowerCase();
        if (action.equals("list")) p.sendMessage("§6Liste: §f" + plugin.getCategoryManager().getFormattedList());
        else if (action.equals("add") && args.length >= 3) {
            if (plugin.getCategoryManager().createCategory(args[2])) p.sendMessage("§aCatégorie créée.");
            else p.sendMessage("§cExiste déjà.");
        } else if (action.equals("remove") && args.length >= 3) {
            if (args[2].equalsIgnoreCase("Event")) p.sendMessage("§cImpossible de supprimer Event.");
            else if (plugin.getCategoryManager().deleteCategory(args[2])) p.sendMessage("§aCatégorie supprimée.");
            else p.sendMessage("§cIntrouvable.");
        }
    }

    private void sendMainMenu(Player p) {
        p.sendMessage(" ");
        p.sendMessage("§8§m--------§r §6§lTchatvernes Principal §8§m--------");
        TextComponent guiBtn = new TextComponent("   §8[§e§lMENU COFFRE§8]");
        guiBtn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tv gui"));
        p.spigot().sendMessage(guiBtn);
        p.sendMessage(" ");

        p.sendMessage("§e§l1. Alertes Système");
        sendToggleLine(p, "Alertes AFK", "cat", "afk_alert");
        sendToggleLine(p, "Connexions", "cat", "join_leave");
        p.sendMessage(" ");

        p.sendMessage("§e§l2. Vos Catégories");
        List<String> cats = plugin.getCategoryManager().getCategories();
        Set<String> allCats = new HashSet<>(cats);
        for(AutoMessage m : plugin.getMessageManager().getMessages()) allCats.add(m.getCategory());
        List<String> sortedCats = new ArrayList<>(allCats);
        Collections.sort(sortedCats);

        boolean anyDisplayed = false;
        for (String cat : sortedCats) {
            long count = plugin.getMessageManager().getMessages().stream()
                    .filter(m -> m.getCategory().equalsIgnoreCase(cat)).count();
            if (count == 0) continue;
            sendCategoryLink(p, cat);
            anyDisplayed = true;
        }
        if (!anyDisplayed) p.sendMessage("§7  (Aucune catégorie avec messages)");
        p.sendMessage("§8§m-------------------------------------");
    }

    private void sendCategoryView(Player p, String categoryName) {
        p.sendMessage(" ");
        p.sendMessage("§8§m----§r §6Gestion: " + categoryName + " §8§m----");
        p.sendMessage("§7Retour: /tv");
        p.sendMessage(" ");

        List<AutoMessage> msgs = new ArrayList<>();
        for (AutoMessage m : plugin.getMessageManager().getMessages()) {
            if (m.getCategory().equalsIgnoreCase(categoryName)) msgs.add(m);
        }

        if (msgs.isEmpty()) p.sendMessage("§7Aucun message.");
        else {
            for (AutoMessage msg : msgs) {
                int mins = msg.getInterval() / 60;
                String time = (mins > 0 ? mins + "m" : msg.getInterval() + "s");
                String expiry = "";
                if (msg.getExpiration() > 0) {
                    String date = dateFormat.format(new Date(msg.getExpiration()));
                    expiry = msg.isExpired() ? " §c[Expiré]" : " §e[Fin:" + date + "]";
                }
                String label = "§f" + msg.getTitle() + " §7(" + time + ")" + expiry;
                sendToggleLine(p, label, "msg", msg.getUuid().toString());
            }
        }
        p.sendMessage("§8§m-----------------------------");
    }

    private void sendToggleLine(Player p, String label, String type, String value) {
        boolean visible = true;
        if (type.equals("cat")) visible = plugin.getPrefsManager().isVisible(p, value);
        else if (type.equals("msg")) try { visible = plugin.getPrefsManager().isMessageVisible(p, UUID.fromString(value)); } catch(Exception e){}
        TextComponent root = new TextComponent("  ");
        TextComponent btn = new TextComponent(visible ? "§a[✔] " : "§c[✖] ");
        String cmd = "/tv toggle " + type + " " + value;
        btn.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd));
        TextComponent txt = new TextComponent(label);
        txt.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd));
        root.addExtra(btn); root.addExtra(txt);
        p.spigot().sendMessage(root);
    }

    private void sendCategoryLink(Player p, String catName) {
        boolean visible = plugin.getPrefsManager().isVisible(p, catName);
        TextComponent root = new TextComponent("  §8» ");
        TextComponent txt = new TextComponent((visible ? "§b" : "§7§m") + catName);
        txt.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tv showcat " + catName));
        root.addExtra(txt);
        TextComponent toggleAll = new TextComponent(" " + (visible ? "§a[ON]" : "§c[OFF]"));
        toggleAll.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tv toggle cat " + catName));
        root.addExtra(toggleAll);
        p.spigot().sendMessage(root);
    }

    // ==========================================
    // TAB COMPLETE
    // ==========================================
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            suggestions.add("help"); suggestions.add("gui"); suggestions.add("showcat"); suggestions.add("toggle");
            if (sender.hasPermission("tchatvernes.mod")) { suggestions.add("create"); suggestions.add("delete"); }
            if (sender.hasPermission("tchatvernes.admin")) { suggestions.add("category"); suggestions.add("reload"); }
            StringUtil.copyPartialMatches(args[0], suggestions, completions);
        }
        else if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("category") || sub.equals("cat")) { if (sender.hasPermission("tchatvernes.admin")) { suggestions.add("add"); suggestions.add("remove"); suggestions.add("list"); } }
            else if (sub.equals("create") || sub.equals("add")) { suggestions.addAll(plugin.getCategoryManager().getCategories()); } // Tab pour la catégorie
            else if (sub.equals("showcat")) { suggestions.addAll(plugin.getCategoryManager().getCategories()); }
            else if (sub.equals("delete") && sender.hasPermission("tchatvernes.mod")) { for (AutoMessage msg : plugin.getMessageManager().getMessages()) { suggestions.add(ChatColor.stripColor(msg.getTitle())); } }
            else if (sub.equals("toggle")) { suggestions.add("cat"); suggestions.add("msg"); }
            StringUtil.copyPartialMatches(args[1], suggestions, completions);
        }
        // Helper visuel pour la commande rapide
        else if (args.length == 3 && (args[0].equalsIgnoreCase("create") || args[0].equalsIgnoreCase("add"))) {
            suggestions.add("10"); suggestions.add("30"); suggestions.add("60"); // Suggestions de minutes
            StringUtil.copyPartialMatches(args[2], suggestions, completions);
        }
        else if (args.length == 4 && (args[0].equalsIgnoreCase("create") || args[0].equalsIgnoreCase("add"))) {
            suggestions.add("Titre ; Contenu"); // Aide visuelle
            StringUtil.copyPartialMatches(args[3], suggestions, completions);
        }
        else if (args.length == 3) {
            if (args[0].startsWith("cat") && args[1].equals("remove")) suggestions.addAll(plugin.getCategoryManager().getCategories());
            else if (args[0].equals("toggle") && args[1].equals("cat")) { suggestions.add("afk_alert"); suggestions.add("join_leave"); suggestions.addAll(plugin.getCategoryManager().getCategories()); }
            StringUtil.copyPartialMatches(args[2], suggestions, completions);
        }

        Collections.sort(completions);
        return completions;
    }

    private void sendHelp(Player p) { p.sendMessage("§cFaite /tv"); }
}