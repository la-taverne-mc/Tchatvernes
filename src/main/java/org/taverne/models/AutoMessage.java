package org.taverne.models;

import java.util.UUID;

public class AutoMessage {

    private final UUID uuid;
    private String title;
    private String content;
    private String category;
    private int interval;
    private boolean enabled;
    private transient long lastBroadcastTime;

    // NOUVEAU : Date d'expiration (Timestamp). 0 = Illimité.
    private long expiration;

    // Constructeur pour un nouveau message (création)
    public AutoMessage(String title, String content, String category, int interval) {
        this.uuid = UUID.randomUUID();
        this.title = title;
        this.content = content;
        this.category = category; // C'est ici qu'on définit la catégorie
        this.interval = interval;
        this.enabled = true;
        this.lastBroadcastTime = System.currentTimeMillis();
        this.expiration = 0; // Par défaut : pas de date limite
    }

    // Constructeur pour le chargement depuis la config (avec UUID existant)
    public AutoMessage(UUID uuid) {
        this.uuid = uuid;
        this.lastBroadcastTime = System.currentTimeMillis();
    }

    // --- Getters & Setters ---
    public UUID getUuid() { return uuid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getInterval() { return interval; }
    public void setInterval(int interval) { this.interval = interval; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public long getLastBroadcastTime() { return lastBroadcastTime; }
    public void setLastBroadcastTime(long lastBroadcastTime) { this.lastBroadcastTime = lastBroadcastTime; }

    // --- Gestion de l'expiration ---
    public long getExpiration() { return expiration; }
    public void setExpiration(long expiration) { this.expiration = expiration; }

    /**
     * Vérifie si le message est périmé.
     * Retourne VRAI seulement si une date est définie (>0) ET qu'elle est passée.
     */
    public boolean isExpired() {
        return expiration > 0 && System.currentTimeMillis() > expiration;
    }
}