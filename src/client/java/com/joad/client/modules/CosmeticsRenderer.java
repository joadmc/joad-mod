package com.joad.client.modules;

import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.client.cosmetics.CosmeticsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.Random;

public class CosmeticsRenderer {
    private static int tickCount = 0;
    private static final Random RANDOM = new Random();

    public static void onClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.isPaused()) {
            return;
        }

        tickCount++;
        LocalPlayer player = client.player;
        CosmeticsConfig config = CosmeticsConfig.getInstance();

        // 1. Wings Module (3D animadas)
        String wingsId = config.getEquipped(CosmeticCategory.WINGS);
        if (wingsId != null && !wingsId.equals("none")) {
            CosmeticItem wingItem = CosmeticsRegistry.getItem(wingsId);
            if (wingItem != null && wingItem.getPrimaryParticle() != null) {
                renderWings3D(client, player, wingItem.getPrimaryParticle());
            }
        }

        // 2. Accessories Module (3D en la cabeza / orejas)
        String accId = config.getEquipped(CosmeticCategory.ACCESSORIES);
        if (accId != null && !accId.equals("none")) {
            CosmeticItem accItem = CosmeticsRegistry.getItem(accId);
            if (accItem != null) {
                renderAccessory3D(client, player, accItem);
            }
        }

        // 3. Spells Module (Hechizos y orbes magicos)
        String spellId = config.getEquipped(CosmeticCategory.SPELLS);
        if (spellId != null && !spellId.equals("none")) {
            CosmeticItem spellItem = CosmeticsRegistry.getItem(spellId);
            if (spellItem != null) {
                renderSpell3D(client, player, spellItem);
            }
        }

        // 4. Auras Module (Doble helice o espiral)
        String auraId = config.getEquipped(CosmeticCategory.AURAS);
        if (auraId != null && !auraId.equals("none")) {
            CosmeticItem auraItem = CosmeticsRegistry.getItem(auraId);
            if (auraItem != null && auraItem.getPrimaryParticle() != null) {
                renderAura(client, player, auraItem.getPrimaryParticle());
            }
        }

        // 5. Trails Module (Estelas al correr o caminar)
        String trailId = config.getEquipped(CosmeticCategory.TRAILS);
        if (trailId != null && !trailId.equals("none")) {
            CosmeticItem trailItem = CosmeticsRegistry.getItem(trailId);
            if (trailItem != null && trailItem.getPrimaryParticle() != null) {
                renderTrail(client, player, trailItem.getPrimaryParticle());
            }
        }
    }

    private static void renderWings3D(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        if (tickCount % 2 != 0) return;

        double yawRad = Math.toRadians(player.getYRot());
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);

        double motion = player.getDeltaMovement().horizontalDistanceSqr();
        boolean isMoving = motion > 0.0005;
        boolean isFalling = !player.onGround() && player.getDeltaMovement().y < -0.05;

        double flapSpeed = isFalling ? 0.45 : (isMoving ? 0.32 : 0.12);
        double flapAngle = Math.sin(tickCount * flapSpeed);

        // Anclado en la espalda del jugador
        double backX = player.getX() - sinY * 0.24;
        double backZ = player.getZ() + cosY * 0.24;
        double baseY = player.getY() + 0.95;

        // Estructura 3D de 5 segmentos por ala
        for (int i = 1; i <= 5; i++) {
            double span = i * 0.21;
            double height = Math.sin(i * 0.45) * 0.36 + (i * 0.09);
            double depth = Math.sin(flapAngle) * (i * 0.14);

            // Ala Derecha (3D)
            double rx = backX + cosY * span - sinY * depth;
            double rz = backZ + sinY * span + cosY * depth;
            client.level.addParticle(particle, rx, baseY + height, rz, 0.0, 0.0, 0.0);

            // Ala Izquierda (3D simetrica)
            double lx = backX - cosY * span - sinY * depth;
            double lz = backZ - sinY * span + cosY * depth;
            client.level.addParticle(particle, lx, baseY + height, lz, 0.0, 0.0, 0.0);
        }
    }

    private static void renderAccessory3D(Minecraft client, LocalPlayer player, CosmeticItem item) {
        double yawRad = Math.toRadians(player.getYRot());
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);

        String id = item.getId();
        if (id.equals("headset_gamer")) {
            // Luces LED en los auriculares en cada oreja
            if (tickCount % 4 == 0) {
                double leftEarX = player.getX() - cosY * 0.30;
                double leftEarZ = player.getZ() - sinY * 0.30;
                double rightEarX = player.getX() + cosY * 0.30;
                double rightEarZ = player.getZ() + sinY * 0.30;
                double earY = player.getY() + 1.68;

                ParticleOptions p = (tickCount % 8 == 0) ? item.getPrimaryParticle() : item.getSecondaryParticle();
                client.level.addParticle(p, leftEarX, earY, leftEarZ, 0.0, 0.005, 0.0);
                client.level.addParticle(p, rightEarX, earY, rightEarZ, 0.0, 0.005, 0.0);
            }
        } else if (id.equals("royal_crown")) {
            // Corona dorada brillante sobre la cabeza
            if (tickCount % 3 == 0) {
                double headY = player.getY() + 2.05;
                for (int i = 0; i < 4; i++) {
                    double angle = (i * Math.PI / 2.0) + (tickCount * 0.04);
                    double cx = player.getX() + Math.cos(angle) * 0.25;
                    double cz = player.getZ() + Math.sin(angle) * 0.25;
                    client.level.addParticle(item.getPrimaryParticle(), cx, headY, cz, 0.0, 0.01, 0.0);
                }
            }
        } else if (id.equals("divine_halo")) {
            // Halo angelical giratorio de luz flotando sobre la cabeza
            if (tickCount % 2 == 0) {
                double haloY = player.getY() + 2.18;
                for (int i = 0; i < 6; i++) {
                    double angle = (i * (Math.PI * 2.0 / 6.0)) + (tickCount * 0.06);
                    double hx = player.getX() + Math.cos(angle) * 0.32;
                    double hz = player.getZ() + Math.sin(angle) * 0.32;
                    client.level.addParticle(item.getPrimaryParticle(), hx, haloY, hz, 0.0, 0.005, 0.0);
                }
            }
        } else if (id.equals("wizard_hat")) {
            // Destellos de bruja / magia flotando en la punta del sombrero
            if (tickCount % 4 == 0) {
                double hatTipY = player.getY() + 2.35;
                client.level.addParticle(item.getPrimaryParticle(),
                    player.getX() + (RANDOM.nextDouble() - 0.5) * 0.15,
                    hatTipY,
                    player.getZ() + (RANDOM.nextDouble() - 0.5) * 0.15,
                    0.0, 0.01, 0.0);
            }
        }
    }

    private static void renderSpell3D(Minecraft client, LocalPlayer player, CosmeticItem item) {
        String id = item.getId();
        if (id.equals("spell_elemental_orbs")) {
            // 3 Orbes elementales orbitando a 120 grados
            for (int i = 0; i < 3; i++) {
                double angle = (tickCount * 0.08) + (i * (Math.PI * 2.0 / 3.0));
                double radius = 0.88;
                double ox = player.getX() + Math.cos(angle) * radius;
                double oz = player.getZ() + Math.sin(angle) * radius;
                double oy = player.getY() + 0.90 + Math.sin(tickCount * 0.12 + i) * 0.22;

                ParticleOptions p = (i == 0) ? ParticleTypes.FLAME : (i == 1 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK);
                client.level.addParticle(p, ox, oy, oz, 0.0, 0.0, 0.0);
            }
        } else if (id.equals("spell_arcane_circle")) {
            // Circulo runico magico giratorio a los pies del jugador
            if (tickCount % 2 == 0) {
                double baseY = player.getY() + 0.06;
                double rot = tickCount * 0.04;
                for (int i = 0; i < 12; i++) {
                    double angle = (i * (Math.PI * 2.0 / 12.0)) + rot;
                    double cx = player.getX() + Math.cos(angle) * 1.25;
                    double cz = player.getZ() + Math.sin(angle) * 1.25;
                    client.level.addParticle(ParticleTypes.ENCHANT, cx, baseY, cz, 0.0, 0.02, 0.0);
                }
            }
        } else if (id.equals("spell_celestial_shield")) {
            // Escudo celestial protector orbital
            if (tickCount % 2 == 0) {
                double rot = -tickCount * 0.06;
                for (int i = 0; i < 6; i++) {
                    double angle = (i * (Math.PI * 2.0 / 6.0)) + rot;
                    double sx = player.getX() + Math.cos(angle) * 1.05;
                    double sz = player.getZ() + Math.sin(angle) * 1.05;
                    double sy = player.getY() + 0.95 + (Math.sin(tickCount * 0.08 + i) * 0.15);
                    client.level.addParticle(item.getPrimaryParticle(), sx, sy, sz, 0.0, 0.01, 0.0);
                }
            }
        } else if (id.equals("spell_dragon_breath")) {
            if (tickCount % 3 == 0) {
                double angle = tickCount * 0.15;
                double dx = player.getX() + Math.cos(angle) * 0.65;
                double dz = player.getZ() + Math.sin(angle) * 0.65;
                double dy = player.getY() + 0.70 + (RANDOM.nextDouble() * 0.6);
                client.level.addParticle(ParticleTypes.DRAGON_BREATH, dx, dy, dz, 0.0, 0.01, 0.0);
            }
        } else if (id.equals("spell_soul_vortex")) {
            // Vortice ascendente de almas
            double progress = (tickCount % 40) / 40.0;
            double vy = player.getY() + (progress * 1.9);
            double vAngle = tickCount * 0.25;
            double vRadius = 0.75 * (1.0 - (progress * 0.3));
            double vx = player.getX() + Math.cos(vAngle) * vRadius;
            double vz = player.getZ() + Math.sin(vAngle) * vRadius;
            client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, vx, vy, vz, 0.0, 0.03, 0.0);
        }
    }

    private static void renderAura(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        double angle = (tickCount * 0.20);
        double radius = 0.85;

        double x1 = player.getX() + Math.cos(angle) * radius;
        double z1 = player.getZ() + Math.sin(angle) * radius;
        double y1 = player.getY() + (Math.sin(tickCount * 0.12) * 0.6) + 1.0;

        double x2 = player.getX() + Math.cos(angle + Math.PI) * radius;
        double z2 = player.getZ() + Math.sin(angle + Math.PI) * radius;
        double y2 = player.getY() + (Math.sin(tickCount * 0.12 + Math.PI) * 0.6) + 1.0;

        client.level.addParticle(particle, x1, y1, z1, 0.0, 0.01, 0.0);
        client.level.addParticle(particle, x2, y2, z2, 0.0, 0.01, 0.0);
    }

    private static void renderTrail(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        double motion = player.getDeltaMovement().horizontalDistanceSqr();
        if (motion > 0.0005) {
            double px = player.getX() + (RANDOM.nextDouble() - 0.5) * 0.40;
            double py = player.getY() + 0.05;
            double pz = player.getZ() + (RANDOM.nextDouble() - 0.5) * 0.40;
            client.level.addParticle(particle, px, py, pz, 0.0, 0.02, 0.0);
        }
    }
}
