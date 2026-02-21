package org.taverne.models;

import org.bukkit.Material;

public enum MessageCategory {

    INFO("Information", "§b[Info]", Material.BOOK),
    EVENT("Événement", "§6[Event]", Material.CAKE),
    VIP("VIP", "§d[VIP]", Material.GOLD_INGOT),
    ALERT("Alerte", "§c[Alerte]", Material.REDSTONE_TORCH),
    DIVERS("Divers", "§7[Divers]", Material.PAPER);

    private final String displayName;
    private final String prefix;
    private final Material icon;

    MessageCategory(String displayName, String prefix, Material icon) {
        this.displayName = displayName;
        this.prefix = prefix;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPrefix() {
        return prefix;
    }

    public Material getIcon() {
        return icon;
    }

    // Méthode utilitaire pour retrouver une catégorie depuis une String
    public static MessageCategory fromString(String name) {
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DIVERS; // Valeur par défaut si non trouvée
        }
    }
}