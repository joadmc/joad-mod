package com.joad.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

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

        // Render Aura
        if (activeAura != AuraType.NONE) {
            spawnAuraParticles(client, player);
        }

        // Render Trail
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

    private static void spawnAuraParticles(Minecraft client, LocalPlayer player) {
        if (activeAura == AuraType.ANGEL_WINGS || activeAura == AuraType.DEMON_WINGS) {
            spawnWingParticles(client, player, activeAura.getParticleType());
            return;
        }

        if (activeAura.getParticleType() == null) return;

        // Double spiral helix
        double angle = (tickCount * 0.2);
        double radius = 0.85;

        double x1 = player.getX() + Math.cos(angle) * radius;
        double z1 = player.getZ() + Math.sin(angle) * radius;
        double y1 = player.getY() + (Math.sin(tickCount * 0.12) * 0.6) + 1.0;

        double x2 = player.getX() + Math.cos(angle + Math.PI) * radius;
        double z2 = player.getZ() + Math.sin(angle + Math.PI) * radius;
        double y2 = player.getY() + (Math.sin(tickCount * 0.12 + Math.PI) * 0.6) + 1.0;

        client.level.addParticle(activeAura.getParticleType(), x1, y1, z1, 0.0, 0.01, 0.0);
        client.level.addParticle(activeAura.getParticleType(), x2, y2, z2, 0.0, 0.01, 0.0);
    }

    private static void spawnWingParticles(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        if (tickCount % 2 != 0) return;

        double yawRad = Math.toRadians(player.getYRot());
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);

        // Behind player
        double backX = player.getX() - sinY * 0.22;
        double backZ = player.getZ() + cosY * 0.22;
        double baseY = player.getY() + 0.95;

        // Wing arc
        for (int i = 1; i <= 4; i++) {
            double span = i * 0.22;
            double height = Math.sin(i * 0.5) * 0.35 + (i * 0.08);

            // Right wing
            double rx = backX + cosY * span;
            double rz = backZ + sinY * span;
            client.level.addParticle(particle, rx, baseY + height, rz, 0.0, 0.0, 0.0);

            // Left wing
            double lx = backX - cosY * span;
            double lz = backZ - sinY * span;
            client.level.addParticle(particle, lx, baseY + height, lz, 0.0, 0.0, 0.0);
        }
    }
}
