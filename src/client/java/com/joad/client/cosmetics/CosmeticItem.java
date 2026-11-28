package com.joad.client.cosmetics;

import net.minecraft.core.particles.ParticleOptions;

public class CosmeticItem {
    private final String id;
    private final String name;
    private final String description;
    private final CosmeticCategory category;
    private final CosmeticRarity rarity;
    private final int coinPrice;
    private final String iconEmoji;
    private final ParticleOptions primaryParticle;
    private final ParticleOptions secondaryParticle;

    public CosmeticItem(String id, String name, String description, CosmeticCategory category,
                        CosmeticRarity rarity, int coinPrice, String iconEmoji,
                        ParticleOptions primaryParticle, ParticleOptions secondaryParticle) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.rarity = rarity;
        this.coinPrice = coinPrice;
        this.iconEmoji = iconEmoji;
        this.primaryParticle = primaryParticle;
        this.secondaryParticle = secondaryParticle;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public CosmeticCategory getCategory() {
        return category;
    }

    public CosmeticRarity getRarity() {
        return rarity;
    }

    public int getCoinPrice() {
        return coinPrice;
    }

    public String getIconEmoji() {
        return iconEmoji;
    }

    public ParticleOptions getPrimaryParticle() {
        return primaryParticle;
    }

    public ParticleOptions getSecondaryParticle() {
        return secondaryParticle;
    }

    public boolean isFree() {
        return coinPrice <= 0;
    }
}
