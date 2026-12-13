package com.joad.client.cosmetics;

public enum CosmeticRarity {
    COMMON("Común", 0xAAAAAA, 1),
    RARE("Raro", 0x4FA8FF, 2),
    EPIC("Épico", 0xB25CFF, 3),
    LEGENDARY("Legendario", 0xFFAA00, 4),
    MYTHIC("Mítico", 0xFF3B4E, 5),
    DIVINE("Divino", 0xFFFFFF, 6),
    UNIQUE("Exclusivo", 0xFF4FD8, 7);

    private final String name;
    private final int color;
    private final int tier;

    CosmeticRarity(String name, int color, int tier) {
        this.name = name;
        this.color = color;
        this.tier = tier;
    }

    /** Nombre sin códigos de color. */
    public String getName() { return Tr.of("rarity.joad." + name().toLowerCase(java.util.Locale.ROOT), name); }

    /** Nombre con código de color de chat. */
    public String getLabel() {
        return switch (this) {
            case COMMON -> "§7" + getName();
            case RARE -> "§9" + getName();
            case EPIC -> "§d" + getName();
            case LEGENDARY -> "§6" + getName();
            case MYTHIC -> "§c§l" + getName();
            case DIVINE -> "§f§l✦ " + getName() + " ✦";
            case UNIQUE -> "§d§l❖ " + getName() + " ❖";
        };
    }

    public int getColor() { return color; }

    public int getTier() { return tier; }

    /** Solo se consigue abriendo cajas. */
    public boolean isCrateOnly() { return this == MYTHIC || this == DIVINE || this == UNIQUE; }

    /** Exclusivo: solo sale en su caja exclusiva o como premio de una misión. */
    public boolean isExclusive() { return this == UNIQUE; }

    /** Color animado (RGB) para brillos de la interfaz. */
    public int getAnimatedColor(long millis) {
        if (this == DIVINE) return hsv((millis % 4000L) / 4000.0F, 0.55F, 1.0F);
        if (this == UNIQUE) {
            float p = 0.5F + 0.5F * (float) Math.sin(millis / 300.0);
            return lerp(0xFF4FD8, 0x4FE8FF, p);
        }
        if (this == MYTHIC) {
            float p = 0.5F + 0.5F * (float) Math.sin(millis / 220.0);
            return lerp(0xFF2244, 0xFF8A3B, p);
        }
        return color;
    }

    /** Monedas devueltas al obtener un duplicado en una caja. */
    public int getDuplicateRefund() {
        return switch (this) {
            case COMMON -> 50;
            case RARE -> 120;
            case EPIC -> 300;
            case LEGENDARY -> 700;
            case MYTHIC -> 1500;
            case DIVINE -> 3000;
            case UNIQUE -> 8000;
        };
    }

    public static int lerp(int c1, int c2, float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        int r = (int) (((c1 >> 16) & 255) + (((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * f);
        int g = (int) (((c1 >> 8) & 255) + (((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * f);
        int b = (int) ((c1 & 255) + ((c2 & 255) - (c1 & 255)) * f);
        return (r << 16) | (g << 8) | b;
    }

    public static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        int i = (int) (h * 6.0F);
        float f = h * 6.0F - i, p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
