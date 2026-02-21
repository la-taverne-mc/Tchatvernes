package org.taverne.listeners;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.taverne.tchatvernes;
import org.taverne.managers.EditorManager;
import org.taverne.models.AutoMessage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ChatWizardListener implements Listener {

    private final tchatvernes plugin;
    // Format de date pour les Events
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public ChatWizardListener(tchatvernes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        EditorManager editor = plugin.getEditorManager();

        // Si le joueur n'est pas en train de créer, on ignore
        if (!editor.isCreating(player)) return;

        event.setCancelled(true); // Bloque le message dans le chat
        String input = event.getMessage();

        // Annulation
        if (input.equalsIgnoreCase("cancel") || input.equalsIgnoreCase("annuler")) {
            editor.stopCreation(player);
            player.sendMessage("§c[Tchatvernes] Création annulée.");
            return;
        }

        // On récupère le brouillon (AutoMessage) et l'étape
        EditorManager.Step currentStep = editor.getStep(player);
        AutoMessage draft = editor.getDraft(player);

        switch (currentStep) {

            // --- ÉTAPE 1 : TITRE ---
            case TITLE:
                draft.setTitle(input.replace("&", "§"));

                // Passage à l'étape suivante
                editor.setStep(player, EditorManager.Step.CATEGORY);

                player.sendMessage("§aTitre validé : §f" + draft.getTitle());
                player.sendMessage(" ");

                // Affichage de la liste stricte
                List<String> validCats = plugin.getCategoryManager().getCategories();
                player.sendMessage("§a§lÉtape 2/4 : §7Choisissez une §eCATÉGORIE §7existant dans la liste :");
                player.sendMessage("§7[" + String.join(", ", validCats) + "]");
                break;

            // --- ÉTAPE 2 : CATÉGORIE (Stricte + Event) ---
            case CATEGORY:
                String catInput = input.trim();

                // 1. Validation Stricte via CategoryManager
                if (!plugin.getCategoryManager().isValid(catInput)) {
                    player.sendMessage("§cErreur : Cette catégorie n'existe pas !");
                    player.sendMessage("§7Veuillez copier un nom de la liste ci-dessus.");
                    return; // On reste à cette étape
                }

                // 2. On récupère le vrai nom et on sauvegarde
                String realName = plugin.getCategoryManager().getExactName(catInput);
                draft.setCategory(realName);
                player.sendMessage("§aCatégorie validée : §b" + realName);

                // 3. LOGIQUE EVENT : Si c'est "Event", on demande la date
                if (realName.equalsIgnoreCase("Event")) {
                    editor.setStep(player, EditorManager.Step.EXPIRATION);
                    player.sendMessage(" ");
                    player.sendMessage("§6§l[Spécial Event] §eDéfinissez la date de fin.");
                    player.sendMessage("§7Format attendu : §fJJ/MM/AAAA HH:mm");
                    player.sendMessage("§7Exemple : 31/12/2026 23:59");
                } else {
                    // Sinon, on passe directement au temps (intervalle)
                    editor.setStep(player, EditorManager.Step.INTERVAL);
                    player.sendMessage(" ");
                    player.sendMessage("§a§lÉtape 3/4 : §7Entrez l'intervalle en §eMINUTES §7(ex: 10).");
                }
                break;

            // --- ÉTAPE 2-BIS : EXPIRATION (Uniquement pour Event) ---
            case EXPIRATION:
                try {
                    Date date = dateFormat.parse(input);
                    // Vérif futur
                    if (date.getTime() < System.currentTimeMillis()) {
                        player.sendMessage("§cCette date est déjà passée. Réessayez.");
                        return;
                    }

                    draft.setExpiration(date.getTime());
                    player.sendMessage("§aDate validée ! Fin le " + input);

                    // Une fois la date mise, on continue vers l'intervalle
                    editor.setStep(player, EditorManager.Step.INTERVAL);
                    player.sendMessage(" ");
                    player.sendMessage("§a§lÉtape 3/4 : §7Entrez l'intervalle en §eMINUTES §7(ex: 10).");

                } catch (ParseException e) {
                    player.sendMessage("§cFormat invalide. Utilisez : JJ/MM/AAAA HH:mm");
                }
                break;

            // --- ÉTAPE 3 : INTERVALLE (Temps) ---
            case INTERVAL: // Note: Dans votre code c'était TIME, j'utilise INTERVAL pour coller à l'Enum standard
                try {
                    int minutes = Integer.parseInt(input);
                    if (minutes <= 0) throw new NumberFormatException();

                    // Conversion Minutes -> Secondes
                    draft.setInterval(minutes * 60);

                    editor.setStep(player, EditorManager.Step.CONTENT);

                    player.sendMessage("§aIntervalle validé : §f" + minutes + " min");
                    player.sendMessage(" ");
                    player.sendMessage("§a§lÉtape 4/4 : §7Entrez le §eCONTENU §7du message.");
                    player.sendMessage("§7(Les codes couleurs & sont acceptés)");

                } catch (NumberFormatException e) {
                    player.sendMessage("§cErreur : Entrez un nombre entier valide (ex: 5).");
                }
                break;

            // --- ÉTAPE 4 : CONTENU & FIN ---
            case CONTENT:
                draft.setContent(input.replace("&", "§"));

                // Sauvegarde finale via MessageManager
                plugin.getMessageManager().addMessage(draft);

                // Nettoyage de l'éditeur
                editor.stopCreation(player);

                player.sendMessage("§8§m--------------------------------");
                player.sendMessage("§a§lSuccès ! §7Le message a été créé.");
                player.sendMessage("§7Catégorie : " + draft.getCategory());
                if (draft.getExpiration() > 0) {
                    player.sendMessage("§7Expire le : " + dateFormat.format(new Date(draft.getExpiration())));
                }
                player.sendMessage("§8§m--------------------------------");
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
                break;
        }
    }
}