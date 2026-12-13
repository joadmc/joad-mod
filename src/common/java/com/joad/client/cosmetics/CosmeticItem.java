package com.joad.client.cosmetics;

import net.minecraft.resources.Identifier;

public class CosmeticItem {
    private final String id;
    private final String name;
    private final String description;
    private final CosmeticCategory category;
    private final CosmeticRarity rarity;
    private final int coinPrice;
    private final Identifier icon;
    private final boolean halfIcon;

    public CosmeticItem(String id, String name, String description, CosmeticCategory category,
                        CosmeticRarity rarity, int coinPrice, String iconPath) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.rarity = rarity;
        this.coinPrice = coinPrice;
        this.halfIcon = iconPath.startsWith("wings/");
        this.icon = Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/" + iconPath + ".png");
    }

    public String getId() { return id; }
    public String getName() { return Tr.of("cosmetic.joad." + id, name); }
    public String getDescription() { return Tr.of("cosmetic.joad." + id + ".desc", description); }
    public CosmeticCategory getCategory() { return category; }
    public CosmeticRarity getRarity() { return rarity; }
    public int getCoinPrice() { return coinPrice; }
    public Identifier getIcon() { return icon; }
    /** El icono es una sola ala y hay que dibujarlo en espejo para formar el par. */
    public boolean isHalfIcon() { return halfIcon; }
    public boolean isFree() { return coinPrice <= 0; }
    public boolean isCrateOnly() { return rarity.isCrateOnly(); }
}
