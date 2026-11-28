package com.joad.client;

import com.joad.client.economy.CoinManager;
import com.joad.client.modules.CosmeticsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;

import java.util.Random;

public class AuraManager {
    private static AuraType activeAura = AuraType.NONE;
    private static TrailType activeTrail = TrailType.NONE;
    private static int tickCount = 0;
    private static final Random RANDOM = new Random();

    public static AuraType getActiveAura() {
        return activeAura;
    }

    public static void setActiveAura(AuraType aura) {
        activeAura = aura != null ? aura : AuraType.NONE;
    }

    public static TrailType getActiveTrail() {
        return activeTrail;
    }

    public static void setActiveTrail(TrailType trail) {
        activeTrail = trail != null ? trail : TrailType.NONE;
    }

    public static void onClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.isPaused()) {
            return;
        }

        tickCount++;
        LocalPlayer player = client.player;

        // Renderizado modular de cosméticos 3D (Alas, Ropa/Accesorios, Hechizos, Auras, Estelas)
        CosmeticsRenderer.onClientTick(client);

        // Sistema de recompensas de monedas gratis por tiempo jugado
        CoinManager.onClientTick(client);

        // Soporte retrocompatible para Auras y Estelas heredadas
        if (activeAura != AuraType.NONE && activeAura.getParticleType() != null) {
            spawnLegacyAura(client, player, activeAura.getParticleType());
        }

        if (activeTrail != TrailType.NONE && activeTrail.getParticleType() != null) {
            double motion = player.getDeltaMovement().horizontalDistanceSqr();
            if (motion > 0.0005) {
                double px = player.getX() + (RANDOM.nextDouble() - 0.5) * 0.4;
                double py = player.getY() + 0.05;
                double pz = player.getZ() + (RANDOM.nextDouble() - 0.5) * 0.4;
                client.level.addParticle(activeTrail.getParticleType(), px, py, pz, 0.0, 0.02, 0.0);
            }
        }
    }

    private static void spawnLegacyAura(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        double angle = (tickCount * 0.2);
        double radius = 0.85;

        double x1 = player.getX() + Math.cos(angle) * radius;
        double z1 = player.getZ() + Math.sin(angle) * radius;
        double y1 = player.getY() + (Math.sin(tickCount * 0.12) * 0.6) + 1.0;

        client.level.addParticle(particle, x1, y1, z1, 0.0, 0.01, 0.0);
    }
}
