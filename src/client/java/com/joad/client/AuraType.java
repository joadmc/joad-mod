package com.joad.client;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public enum AuraType {
    NONE("Ninguna", null),
    CELESTIAL("✨ Celestial", ParticleTypes.END_ROD),
    FLAME("🔥 Fuego Infernal", ParticleTypes.FLAME),
    SOUL_FLAME("❄️ Fuego de Almas", ParticleTypes.SOUL_FIRE_FLAME),
    PORTAL("🌌 Ender Místico", ParticleTypes.PORTAL),
    HEART("💖 Corazones", ParticleTypes.HEART),
    SPARK("⚡ Chispas", ParticleTypes.ELECTRIC_SPARK),
    WITCH("🧙 Hechicería", ParticleTypes.WITCH),
    TOTEM("🌟 Bendición Tótem", ParticleTypes.TOTEM_OF_UNDYING),
    ANGEL_WINGS("🪽 Alas de Luz", ParticleTypes.END_ROD),
    DEMON_WINGS("🪽 Alas de Fuego", ParticleTypes.FLAME);

    private final String displayName;
    private final ParticleOptions particleType;

    AuraType(String displayName, ParticleOptions particleType) {
        this.displayName = displayName;
        this.particleType = particleType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ParticleOptions getParticleType() {
        return particleType;
    }
}
