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

        // 1. Módulo Alas 3D Cinemáticas y Volumétricas
        String wingsId = config.getEquipped(CosmeticCategory.WINGS);
        if (wingsId != null && !wingsId.equals("none")) {
            CosmeticItem wingItem = CosmeticsRegistry.getItem(wingsId);
            if (wingItem != null) {
                renderWings3DVolumetric(client, player, wingItem);
            }
        }

        // 2. Módulo Ropa y Accesorios 3D
        String accId = config.getEquipped(CosmeticCategory.ACCESSORIES);
        if (accId != null && !accId.equals("none")) {
            CosmeticItem accItem = CosmeticsRegistry.getItem(accId);
            if (accItem != null) {
                renderAccessory3D(client, player, accItem);
            }
        }

        // 3. Módulo Hechizos Mágicos 3D
        String spellId = config.getEquipped(CosmeticCategory.SPELLS);
        if (spellId != null && !spellId.equals("none")) {
            CosmeticItem spellItem = CosmeticsRegistry.getItem(spellId);
            if (spellItem != null) {
                renderSpell3D(client, player, spellItem);
            }
        }

        // 4. Módulo Auras 3D
        String auraId = config.getEquipped(CosmeticCategory.AURAS);
        if (auraId != null && !auraId.equals("none")) {
            CosmeticItem auraItem = CosmeticsRegistry.getItem(auraId);
            if (auraItem != null && auraItem.getPrimaryParticle() != null) {
                renderAura(client, player, auraItem.getPrimaryParticle());
            }
        }

        // 5. Módulo Estelas de Movimiento
        String trailId = config.getEquipped(CosmeticCategory.TRAILS);
        if (trailId != null && !trailId.equals("none")) {
            CosmeticItem trailItem = CosmeticsRegistry.getItem(trailId);
            if (trailItem != null && trailItem.getPrimaryParticle() != null) {
                renderTrail(client, player, trailItem.getPrimaryParticle());
            }
        }
    }

    /**
     * Renderizado de alas volumétricas 3D con cinemática procedural,
     * doble articulación ósea, plumaje multinivel y profundidad Z.
     */
    private static void renderWings3DVolumetric(Minecraft client, LocalPlayer player, CosmeticItem wingItem) {
        double yawRad = Math.toRadians(player.getYRot());
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);

        boolean isSneaking = player.isCrouching();
        boolean isSprinting = player.isSprinting();
        double motionSq = player.getDeltaMovement().horizontalDistanceSqr();
        boolean isMoving = motionSq > 0.0005;
        boolean isFalling = !player.onGround() && player.getDeltaMovement().y < -0.05;

        // Frecuencia y amplitud de aleteo cinemático
        double flapSpeed = isFalling ? 0.38 : (isSprinting ? 0.28 : (isMoving ? 0.20 : 0.10));
        double flapAngle = Math.sin(tickCount * flapSpeed) * (isFalling ? 0.65 : (isSprinting ? 0.45 : (isSneaking ? 0.22 : 0.36)));

        // Pliegue aerodinámico hacia atrás al correr
        double sweepBack = isSprinting ? 0.36 : (isMoving ? 0.22 : 0.08);

        // Anclaje ergonómico en la espalda del jugador
        double backOffset = isSneaking ? 0.32 : 0.22;
        double backX = player.getX() - sinY * backOffset;
        double backZ = player.getZ() + cosY * backOffset;
        double baseY = player.getY() + (isSneaking ? 0.78 : 0.96);

        ParticleOptions boneParticle = wingItem.getPrimaryParticle();
        ParticleOptions featherParticle = wingItem.getSecondaryParticle() != null ? wingItem.getSecondaryParticle() : boneParticle;

        // Vector normal perpendicular para dar volumen y grosor 3D real
        double normalX = -sinY * 0.07;
        double normalZ = cosY * 0.07;

        // Renderizado simétrico de ambas alas (Derecha: side = 1, Izquierda: side = -1)
        for (int side = -1; side <= 1; side += 2) {
            // 1. Estructura ósea principal (Húmero + Codo + Radio de ala)
            for (int seg = 1; seg <= 6; seg++) {
                double t = seg / 6.0;
                // Curvatura parabólica hacia arriba y afuera
                double span = side * (t * 1.05);
                double height = Math.sin(t * Math.PI * 0.65) * 0.75 + (t * 0.18);
                // Profundidad de aleteo angular en 3D
                double flapDepth = Math.sin(flapAngle) * (t * 0.48) + (sweepBack * t);

                double wx = backX + cosY * span - sinY * flapDepth;
                double wz = backZ + sinY * span + cosY * flapDepth;
                double wy = baseY + height;

                // Línea ósea central
                client.level.addParticle(boneParticle, wx, wy, wz, 0.0, 0.0, 0.0);

                // Volumen 3D (Cara delantera y trasera con espesor físico)
                if (seg % 2 == 0) {
                    client.level.addParticle(boneParticle, wx + normalX, wy, wz + normalZ, 0.0, 0.002, 0.0);
                    client.level.addParticle(boneParticle, wx - normalX, wy, wz - normalZ, 0.0, -0.002, 0.0);
                }
            }

            // 2. Plumaje primario y secundario (Plumas largas descendentes con volumen)
            for (int feather = 1; feather <= 5; feather++) {
                double fRootT = 0.30 + (feather * 0.14); // Punto de origen a lo largo del hueso
                double rootSpan = side * (fRootT * 1.05);
                double rootHeight = Math.sin(fRootT * Math.PI * 0.65) * 0.75 + (fRootT * 0.18);
                double rootFlapDepth = Math.sin(flapAngle) * (fRootT * 0.48) + (sweepBack * fRootT);

                // Extensión de cada pluma hacia abajo y hacia atrás
                double featherLength = 0.42 + (feather * 0.11);
                double tipSpan = rootSpan + side * 0.16;
                double tipHeight = rootHeight - featherLength;
                double tipDepth = rootFlapDepth + (sweepBack * 0.3) + Math.sin(flapAngle * 1.1) * 0.18;

                // Punto medio de la pluma
                double midX = backX + cosY * ((rootSpan + tipSpan) * 0.5) - sinY * ((rootFlapDepth + tipDepth) * 0.5);
                double midZ = backZ + sinY * ((rootSpan + tipSpan) * 0.5) + cosY * ((rootFlapDepth + tipDepth) * 0.5);
                double midY = baseY + ((rootHeight + tipHeight) * 0.5);

                // Punta de la pluma
                double tipX = backX + cosY * tipSpan - sinY * tipDepth;
                double tipZ = backZ + sinY * tipSpan + cosY * tipDepth;
                double tipY = baseY + tipHeight;

                client.level.addParticle(featherParticle, midX, midY, midZ, 0.0, 0.0, 0.0);
                client.level.addParticle(featherParticle, tipX, tipY, tipZ, 0.0, -0.005, 0.0);
            }

            // 3. Destello especial en la punta del ala (Wing-Tip)
            double wingTipSpan = side * 1.18;
            double wingTipHeight = 0.88;
            double wingTipDepth = Math.sin(flapAngle) * 0.54 + sweepBack;

            double tx = backX + cosY * wingTipSpan - sinY * wingTipDepth;
            double tz = backZ + sinY * wingTipSpan + cosY * wingTipDepth;
            double ty = baseY + wingTipHeight;

            if (tickCount % 2 == 0) {
                client.level.addParticle(boneParticle, tx, ty, tz, 0.0, 0.01, 0.0);
            }
        }
    }

    private static void renderAccessory3D(Minecraft client, LocalPlayer player, CosmeticItem item) {
        double yawRad = Math.toRadians(player.getYRot());
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);

        String id = item.getId();
        if (id.equals("headset_gamer")) {
            // Luces LED RGB en los auriculares en cada oreja con profundidad 3D
            if (tickCount % 3 == 0) {
                double leftEarX = player.getX() - cosY * 0.32;
                double leftEarZ = player.getZ() - sinY * 0.32;
                double rightEarX = player.getX() + cosY * 0.32;
                double rightEarZ = player.getZ() + sinY * 0.32;
                double earY = player.getY() + 1.68;

                ParticleOptions p = (tickCount % 6 == 0) ? item.getPrimaryParticle() : item.getSecondaryParticle();
                client.level.addParticle(p, leftEarX, earY, leftEarZ, 0.0, 0.005, 0.0);
                client.level.addParticle(p, rightEarX, earY, rightEarZ, 0.0, 0.005, 0.0);

                // Diadema superior
                double topY = player.getY() + 2.02;
                client.level.addParticle(ParticleTypes.ELECTRIC_SPARK, player.getX(), topY, player.getZ(), 0.0, 0.0, 0.0);
            }
        } else if (id.equals("royal_crown")) {
            // Corona dorada brillante 3D sobre la cabeza
            if (tickCount % 2 == 0) {
                double headY = player.getY() + 2.06;
                for (int i = 0; i < 6; i++) {
                    double angle = (i * Math.PI / 3.0) + (tickCount * 0.04);
                    double cx = player.getX() + Math.cos(angle) * 0.28;
                    double cz = player.getZ() + Math.sin(angle) * 0.28;
                    client.level.addParticle(item.getPrimaryParticle(), cx, headY, cz, 0.0, 0.01, 0.0);
                }
            }
        } else if (id.equals("divine_halo")) {
            // Halo angelical giratorio de luz levitando sobre la cabeza
            double haloY = player.getY() + 2.22 + Math.sin(tickCount * 0.1) * 0.05;
            for (int i = 0; i < 8; i++) {
                double angle = (i * (Math.PI * 2.0 / 8.0)) + (tickCount * 0.06);
                double hx = player.getX() + Math.cos(angle) * 0.36;
                double hz = player.getZ() + Math.sin(angle) * 0.36;
                client.level.addParticle(item.getPrimaryParticle(), hx, haloY, hz, 0.0, 0.004, 0.0);
            }
        } else if (id.equals("wizard_hat")) {
            if (tickCount % 3 == 0) {
                double hatTipY = player.getY() + 2.38;
                client.level.addParticle(item.getPrimaryParticle(),
                    player.getX() + (RANDOM.nextDouble() - 0.5) * 0.16,
                    hatTipY,
                    player.getZ() + (RANDOM.nextDouble() - 0.5) * 0.16,
                    0.0, 0.015, 0.0);
            }
        }
    }

    private static void renderSpell3D(Minecraft client, LocalPlayer player, CosmeticItem item) {
        String id = item.getId();
        if (id.equals("spell_elemental_orbs")) {
            // 3 Orbes elementales orbitando el torso con estela
            for (int i = 0; i < 3; i++) {
                double angle = (tickCount * 0.08) + (i * (Math.PI * 2.0 / 3.0));
                double radius = 0.95;
                double ox = player.getX() + Math.cos(angle) * radius;
                double oz = player.getZ() + Math.sin(angle) * radius;
                double oy = player.getY() + 0.95 + Math.sin(tickCount * 0.12 + i) * 0.24;

                ParticleOptions p = (i == 0) ? ParticleTypes.FLAME : (i == 1 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK);
                client.level.addParticle(p, ox, oy, oz, 0.0, 0.0, 0.0);
            }
        } else if (id.equals("spell_arcane_circle")) {
            // Círculo rúnico arcano a los pies con giro
            double baseY = player.getY() + 0.08;
            double rot = tickCount * 0.04;
            for (int i = 0; i < 12; i++) {
                double angle = (i * (Math.PI * 2.0 / 12.0)) + rot;
                double cx = player.getX() + Math.cos(angle) * 1.30;
                double cz = player.getZ() + Math.sin(angle) * 1.30;
                client.level.addParticle(ParticleTypes.ENCHANT, cx, baseY, cz, 0.0, 0.02, 0.0);
            }
        } else if (id.equals("spell_celestial_shield")) {
            // Escudo orbital de 6 pilares sagrados
            double rot = -tickCount * 0.06;
            for (int i = 0; i < 6; i++) {
                double angle = (i * (Math.PI * 2.0 / 6.0)) + rot;
                double sx = player.getX() + Math.cos(angle) * 1.10;
                double sz = player.getZ() + Math.sin(angle) * 1.10;
                double sy = player.getY() + 0.95 + (Math.sin(tickCount * 0.08 + i) * 0.18);
                client.level.addParticle(item.getPrimaryParticle(), sx, sy, sz, 0.0, 0.01, 0.0);
            }
        } else if (id.equals("spell_dragon_breath")) {
            if (tickCount % 2 == 0) {
                double angle = tickCount * 0.16;
                double dx = player.getX() + Math.cos(angle) * 0.70;
                double dz = player.getZ() + Math.sin(angle) * 0.70;
                double dy = player.getY() + 0.70 + (RANDOM.nextDouble() * 0.7);
                client.level.addParticle(item.getPrimaryParticle(), dx, dy, dz, 0.0, 0.01, 0.0);
            }
        } else if (id.equals("spell_soul_vortex")) {
            double progress = (tickCount % 40) / 40.0;
            double vy = player.getY() + (progress * 1.95);
            double vAngle = tickCount * 0.28;
            double vRadius = 0.80 * (1.0 - (progress * 0.32));
            double vx = player.getX() + Math.cos(vAngle) * vRadius;
            double vz = player.getZ() + Math.sin(vAngle) * vRadius;
            client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, vx, vy, vz, 0.0, 0.03, 0.0);
        }
    }

    private static void renderAura(Minecraft client, LocalPlayer player, ParticleOptions particle) {
        double angle = (tickCount * 0.20);
        double radius = 0.88;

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
