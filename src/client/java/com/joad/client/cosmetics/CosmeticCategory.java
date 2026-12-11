package com.joad.client.cosmetics;

public enum CosmeticCategory {
    WINGS("Alas", "Alas pixel art animadas"),
    ACCESSORIES("Accesorios", "Sombreros, orejas y coronas"),
    AURAS("Auras", "Efectos 3D brillantes"),
    EMOTES("Emotes", "Animaciones para tu personaje");

    private final String displayName;
    private final String description;

    CosmeticCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public boolean isEquippable() { return this != EMOTES; }
}
