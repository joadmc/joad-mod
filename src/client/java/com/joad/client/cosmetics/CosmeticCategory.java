package com.joad.client.cosmetics;

public enum CosmeticCategory {
    WINGS("🪽 Alas 3D", "Alas dinámicas y animadas"),
    ACCESSORIES("🎩 Ropa y Accesorios", "Auriculares, coronas y prendas"),
    SPELLS("🔮 Hechizos", "Orbes giratorios y círculos arcanos"),
    AURAS("✨ Auras", "Efectos místicos continuos"),
    TRAILS("👣 Estelas", "Rastros mágicos al moverte");

    private final String displayName;
    private final String description;

    CosmeticCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
