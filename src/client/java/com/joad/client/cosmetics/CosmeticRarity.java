package com.joad.client.cosmetics;

public enum CosmeticRarity {
    COMMON("§7Común", 0xAAAAAA),
    RARE("§bRaro", 0x55FFFF),
    EPIC("§dÉpico", 0xFF55FF),
    LEGENDARY("§6Legendario", 0xFFAA00);

    private final String label;
    private final int color;

    CosmeticRarity(String label, int color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public int getColor() {
        return color;
    }
}
