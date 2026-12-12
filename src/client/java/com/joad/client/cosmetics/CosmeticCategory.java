package com.joad.client.cosmetics;

public enum CosmeticCategory {
    WINGS("Alas", "Alas 3D animadas"),
    CAPES("Capas", "Capas 3D con tela que ondea"),
    HELMETS("Cascos", "Casco de armadura 3D"),
    CHESTPLATES("Torsos", "Pechera de armadura 3D"),
    ARM_ARMOR("Brazos", "Hombreras y guanteletes 3D"),
    LEG_ARMOR("Piernas", "Grebas y botas 3D"),
    OUTFITS("Ropa", "Trajes y armaduras 3D con efectos"),
    ACCESSORIES("Accesorios", "Sombreros, máscaras y coronas"),
    SPELLS("Hechizos", "Magia 3D que te rodea"),
    PETS("Mascotas", "Mascotas 3D que flotan a tu lado"),
    AURAS("Auras", "Efectos 3D brillantes"),
    EMOTES("Emotes", "Animaciones para tu personaje");

    private final String displayName;
    private final String description;

    CosmeticCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return Tr.of("category.joad." + name().toLowerCase(java.util.Locale.ROOT), displayName); }
    public String getDescription() { return Tr.of("category.joad." + name().toLowerCase(java.util.Locale.ROOT) + ".desc", description); }
    public boolean isEquippable() { return this != EMOTES; }
}
