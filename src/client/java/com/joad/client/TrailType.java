package com.joad.client;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public enum TrailType {
    NONE("Ninguna", null),
    CELESTIAL("✨ Estrellas", ParticleTypes.END_ROD),
    FLAME("🔥 Fuego", ParticleTypes.FLAME),
    SOUL_FLAME("❄️ Fuego Azul", ParticleTypes.SOUL_FIRE_FLAME),
    PORTAL("🌌 Portal", ParticleTypes.PORTAL),
    HEART("💖 Corazones", ParticleTypes.HEART),
    CHERRY("🌸 Sakura", ParticleTypes.CHERRY_LEAVES);

    private final String displayName;
    private final ParticleOptions particleType;

    TrailType(String displayName, ParticleOptions particleType) {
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
