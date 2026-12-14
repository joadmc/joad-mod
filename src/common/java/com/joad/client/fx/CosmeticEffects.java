package com.joad.client.fx;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.cosmetics.CosmeticsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Partículas reales en el mundo para los cosméticos equipados (se pueden apagar en el menú). */
public final class CosmeticEffects {
    private static final RandomSource R = RandomSource.create();
    private static int tick = 0;

    private CosmeticEffects() {}

    public static void onClientTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null || mc.isPaused()) return;
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (!cfg.isEffectsEnabled() || p.isInvisible() || p.isSpectator()) return;
        tick++;
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        double moving = p.getDeltaMovement().horizontalDistanceSqr();

        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        double bx = Mth.sin(yaw), bz = -Mth.cos(yaw); // hacia la espalda
        double rx = -bz, rz = bx;                     // hacia el lado

        // ---------------------------------------------------------------- alas
        CosmeticItem wings = item(cfg, CosmeticCategory.WINGS);
        if (wings != null && every(3)) {
            ParticleOptions o = wingParticle(wings.getId());
            if (o != null) {
                for (int s = -1; s <= 1; s += 2) {
                    double side = 0.5 + R.nextDouble() * 0.9;
                    double x = p.getX() + bx * (0.35 + R.nextDouble() * 0.2) + rx * side * s;
                    double y = p.getY() + 1.0 + R.nextDouble() * 0.9;
                    double z = p.getZ() + bz * (0.35 + R.nextDouble() * 0.2) + rz * side * s;
                    level.addParticle(o, x, y, z, bx * 0.01, -0.01, bz * 0.01);
                }
            }
        }

        // ---------------------------------------------------------------- capa (estela al caminar)
        CosmeticItem cape = item(cfg, CosmeticCategory.CAPES);
        if (cape != null && moving > 0.002 && every(2)) {
            ParticleOptions o = capeParticle(cape.getId());
            if (o != null) {
                level.addParticle(o, p.getX() + bx * 0.45 + (R.nextDouble() - 0.5) * 0.4,
                    p.getY() + 0.3 + R.nextDouble() * 0.8, p.getZ() + bz * 0.45 + (R.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
            }
        }

        // ---------------------------------------------------------------- auras
        CosmeticItem aura = item(cfg, CosmeticCategory.AURAS);
        if (aura != null && every(4)) {
            ParticleOptions o = auraParticle(aura.getId());
            if (o != null) {
                double a = R.nextDouble() * Math.PI * 2, r = 0.7 + R.nextDouble() * 0.3;
                level.addParticle(o, p.getX() + Math.cos(a) * r, p.getY() + 0.1 + R.nextDouble() * 1.6,
                    p.getZ() + Math.sin(a) * r, 0, 0.02, 0);
            }
        }

        // ---------------------------------------------------------------- hechizos
        CosmeticItem spell = item(cfg, CosmeticCategory.SPELLS);
        if (spell != null && every(5)) {
            ParticleOptions o = spellParticle(spell.getId());
            if (o != null) {
                double s = R.nextBoolean() ? 1 : -1;
                level.addParticle(o, p.getX() + rx * 0.45 * s - bx * 0.2, p.getY() + 0.75, p.getZ() + rz * 0.45 * s - bz * 0.2,
                    (R.nextDouble() - 0.5) * 0.02, 0.03, (R.nextDouble() - 0.5) * 0.02);
            }
        }

        // ---------------------------------------------------------------- accesorio (no en primera persona)
        CosmeticItem acc = item(cfg, CosmeticCategory.ACCESSORIES);
        if (acc != null && !firstPerson && every(6)) {
            ParticleOptions o = accessoryParticle(acc.getId());
            if (o != null) {
                level.addParticle(o, p.getX() + (R.nextDouble() - 0.5) * 0.6, p.getEyeY() + 0.45 + R.nextDouble() * 0.3,
                    p.getZ() + (R.nextDouble() - 0.5) * 0.6, 0, 0.01, 0);
            }
        }

        // ---------------------------------------------------------------- brillo por rareza
        CosmeticRarity best = null;
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            CosmeticItem it = item(cfg, cat);
            if (it != null && (best == null || it.getRarity().getTier() > best.getTier())) best = it.getRarity();
        }
        if (best != null && best.getTier() >= CosmeticRarity.DIVINE.getTier() && every(4)) {
            spawnAround(level, p, ParticleTypes.TOTEM_OF_UNDYING, 0.9);
            if (every(8)) spawnAround(level, p, ParticleTypes.END_ROD, 0.8);
        } else if (best == CosmeticRarity.MYTHIC && every(7)) {
            spawnAround(level, p, ParticleTypes.REVERSE_PORTAL, 0.8);
        }

        actionEffects(level, p, cfg, best);

        // pasos brillantes al caminar con algo legendario o mejor
        if (best != null && best.getTier() >= CosmeticRarity.LEGENDARY.getTier() && moving > 0.002 && p.onGround() && every(3)) {
            level.addParticle(best.getTier() >= CosmeticRarity.DIVINE.getTier() ? ParticleTypes.END_ROD : ParticleTypes.ENCHANT,
                p.getX() + (R.nextDouble() - 0.5) * 0.4, p.getY() + 0.05, p.getZ() + (R.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
        }
    }

    // ---------------------------------------------------------------- partículas por acción
    private static boolean wasOnGround = true, wasFlying = false;
    private static float maxFall = 0.0F;

    /** Destellos al saltar, onda al aterrizar, estela al volar con élitros y chispas al correr. */
    private static void actionEffects(ClientLevel level, LocalPlayer p, CosmeticsConfig cfg, CosmeticRarity best) {
        boolean onGround = p.onGround();
        boolean flying = p.isFallFlying();
        CosmeticItem wings = item(cfg, CosmeticCategory.WINGS);
        CosmeticItem cape = item(cfg, CosmeticCategory.CAPES);
        ParticleOptions signature = wings != null ? wingParticle(wings.getId())
            : cape != null ? capeParticle(cape.getId())
            : best != null && best.getTier() >= CosmeticRarity.LEGENDARY.getTier() ? ParticleTypes.END_ROD : null;

        if (!onGround && p.getDeltaMovement().y < 0) maxFall = Math.max(maxFall, (float) -p.getDeltaMovement().y);

        if (signature != null) {
            // salto: pequeño destello bajo los pies
            if (wasOnGround && !onGround && p.getDeltaMovement().y > 0.2) {
                for (int i = 0; i < 6; i++) {
                    level.addParticle(signature, p.getX() + (R.nextDouble() - 0.5) * 0.6, p.getY() + 0.05,
                        p.getZ() + (R.nextDouble() - 0.5) * 0.6, 0, 0.04, 0);
                }
            }
            // aterrizaje: onda en el suelo, más grande cuanto más alta la caída
            if (!wasOnGround && onGround && maxFall > 0.45F) {
                int n = Math.min(28, 8 + (int) (maxFall * 14));
                double sp = Math.min(0.25, 0.06 + maxFall * 0.08);
                for (int i = 0; i < n; i++) {
                    double a = Math.PI * 2 * i / n;
                    level.addParticle(signature, p.getX() + Math.cos(a) * 0.3, p.getY() + 0.1, p.getZ() + Math.sin(a) * 0.3,
                        Math.cos(a) * sp, 0.01, Math.sin(a) * sp);
                }
            }
            // vuelo con élitros: estela detrás de la espalda
            if (flying && every(1)) {
                var v = p.getDeltaMovement();
                level.addParticle(signature, p.getX() - v.x * 1.5, p.getY() + 0.6 - v.y * 1.5, p.getZ() - v.z * 1.5,
                    -v.x * 0.05, -v.y * 0.05, -v.z * 0.05);
            }
            // empezar a volar: estallido
            if (flying && !wasFlying) {
                for (int i = 0; i < 12; i++) spawnAround(level, p, signature, 0.7);
            }
            // correr: estela baja
            if (p.isSprinting() && onGround && every(2)) {
                float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
                level.addParticle(signature, p.getX() + Mth.sin(yaw) * 0.5, p.getY() + 0.15, p.getZ() - Mth.cos(yaw) * 0.5, 0, 0.01, 0);
            }
        }
        if (onGround) maxFall = 0.0F;
        wasOnGround = onGround;
        wasFlying = flying;
    }

    private static void spawnAround(ClientLevel level, LocalPlayer p, ParticleOptions o, double r) {
        double a = R.nextDouble() * Math.PI * 2;
        level.addParticle(o, p.getX() + Math.cos(a) * r, p.getY() + 0.2 + R.nextDouble() * 1.7, p.getZ() + Math.sin(a) * r,
            0, 0.03, 0);
    }

    private static boolean every(int n) { return tick % n == 0; }

    private static CosmeticItem item(CosmeticsConfig cfg, CosmeticCategory cat) {
        return CosmeticsRegistry.getItem(cfg.getEquipped(cat));
    }

    private static ParticleOptions wingParticle(String id) {
        return switch (id) {
            case "wings_phoenix", "wings_dragon" -> ParticleTypes.FLAME;
            case "wings_bone" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "wings_void", "wings_shadow" -> ParticleTypes.PORTAL;
            case "wings_angel", "wings_mecha_angel", "wings_gold" -> ParticleTypes.END_ROD;
            case "wings_frost", "wings_crystal" -> ParticleTypes.SNOWFLAKE;
            case "wings_cyber", "wings_neon" -> ParticleTypes.ELECTRIC_SPARK;
            case "wings_heart", "wings_fairy" -> R.nextInt(4) == 0 ? ParticleTypes.HEART : ParticleTypes.GLOW;
            case "wings_warden" -> ParticleTypes.SCULK_SOUL;
            case "wings_emerald" -> ParticleTypes.HAPPY_VILLAGER;
            case "wings_steam" -> ParticleTypes.SMOKE;
            case "wings_blood" -> ParticleTypes.LAVA;
            case "wings_celestial" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "wings_moth" -> ParticleTypes.WAX_ON;
            case "wings_lava_dragon", "wings_ember_butterfly" -> ParticleTypes.FLAME;
            case "wings_toxic_dragon" -> ParticleTypes.HAPPY_VILLAGER;
            case "wings_ice_butterfly", "wings_swan" -> ParticleTypes.SNOWFLAKE;
            case "wings_coin" -> ParticleTypes.WAX_ON;
            case "wings_holy_light" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "wings_void_dragon_divine" -> ParticleTypes.REVERSE_PORTAL;
            case "wings_arcane_king" -> ParticleTypes.WITCH;
            default -> com.joad.client.render.V25Models.particle(id);
        };
    }

    private static ParticleOptions capeParticle(String id) {
        return switch (id) {
            case "cape_fire", "cape_blood" -> ParticleTypes.FLAME;
            case "cape_void" -> ParticleTypes.PORTAL;
            case "cape_frost" -> ParticleTypes.SNOWFLAKE;
            case "cape_emerald" -> ParticleTypes.HAPPY_VILLAGER;
            case "cape_shadow" -> ParticleTypes.SMOKE;
            case "cape_galaxy", "cape_celestial" -> ParticleTypes.END_ROD;
            case "cape_royal", "cape_gold", "cape_emerald_king" -> ParticleTypes.WAX_ON;
            case "cape_jungle" -> ParticleTypes.HAPPY_VILLAGER;
            case "cape_ice_king" -> ParticleTypes.SNOWFLAKE;
            case "cape_storm_god" -> ParticleTypes.ELECTRIC_SPARK;
            case "cape_sunset" -> ParticleTypes.FLAME;
            case "cape_starlight_divine", "cape_rainbow_dragon_divine" -> ParticleTypes.END_ROD;
            case "cape_arcane" -> ParticleTypes.WITCH;
            default -> com.joad.client.render.V25Models.particle(id);
        };
    }

    private static ParticleOptions auraParticle(String id) {
        return switch (id) {
            case "aura_hearts" -> ParticleTypes.HEART;
            case "aura_stars", "aura_halo" -> ParticleTypes.END_ROD;
            case "aura_rune_circle" -> ParticleTypes.ENCHANT;
            case "aura_crystals", "aura_aurora" -> ParticleTypes.GLOW;
            case "aura_rings" -> ParticleTypes.WAX_ON;
            case "aura_frost" -> ParticleTypes.SNOWFLAKE;
            case "aura_inferno" -> ParticleTypes.FLAME;
            case "aura_divine", "aura_rainbow_divine" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "aura_coins" -> ParticleTypes.WAX_ON;
            case "aura_fireflies" -> ParticleTypes.GLOW;
            case "aura_snow" -> ParticleTypes.SNOWFLAKE;
            case "aura_soul" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "aura_toxic" -> ParticleTypes.HAPPY_VILLAGER;
            case "aura_cosmic_divine" -> ParticleTypes.END_ROD;
            case "aura_arcane_rift" -> ParticleTypes.REVERSE_PORTAL;
            default -> com.joad.client.render.V25Models.particle(id);
        };
    }

    private static ParticleOptions spellParticle(String id) {
        return switch (id) {
            case "spell_fire" -> ParticleTypes.FLAME;
            case "spell_lightning" -> ParticleTypes.ELECTRIC_SPARK;
            case "spell_ice" -> ParticleTypes.SNOWFLAKE;
            case "spell_book" -> ParticleTypes.ENCHANT;
            case "spell_swords" -> ParticleTypes.CRIT;
            case "spell_portal" -> ParticleTypes.REVERSE_PORTAL;
            case "spell_leaves" -> ParticleTypes.HAPPY_VILLAGER;
            case "spell_shadow" -> ParticleTypes.SMOKE;
            case "spell_water" -> ParticleTypes.SPLASH;
            case "spell_blood" -> ParticleTypes.CRIMSON_SPORE;
            case "spell_wind" -> ParticleTypes.CLOUD;
            case "spell_holy", "spell_star" -> ParticleTypes.END_ROD;
            case "spell_crystal", "spell_dragon" -> ParticleTypes.GLOW;
            case "spell_meteor" -> ParticleTypes.LAVA;
            case "spell_chrono" -> ParticleTypes.WAX_OFF;
            case "spell_blackhole", "spell_ender" -> ParticleTypes.REVERSE_PORTAL;
            case "spell_soul_fire" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "spell_lava" -> ParticleTypes.LAVA;
            case "spell_heal", "spell_vines" -> ParticleTypes.HAPPY_VILLAGER;
            case "spell_sand" -> ParticleTypes.WHITE_ASH;
            case "spell_coin_storm" -> ParticleTypes.WAX_ON;
            case "spell_dragon_ice" -> ParticleTypes.SNOWFLAKE;
            case "spell_galaxy_divine", "spell_angel_divine" -> ParticleTypes.END_ROD;
            case "spell_arcane_storm" -> ParticleTypes.WITCH;
            default -> com.joad.client.render.V25Models.particle(id);
        };
    }

    private static ParticleOptions accessoryParticle(String id) {
        return switch (id) {
            case "acc_flame_crown", "acc_oni_mask", "acc_dragon_horns" -> ParticleTypes.FLAME;
            case "acc_void_crown" -> ParticleTypes.PORTAL;
            case "acc_celestial_crown", "acc_crystal_tiara" -> ParticleTypes.END_ROD;
            case "acc_witch_hat", "acc_wizard_hat" -> ParticleTypes.WITCH;
            case "acc_rgb_headphones" -> ParticleTypes.NOTE;
            case "acc_crown" -> ParticleTypes.WAX_ON;
            case "acc_fire_halo", "acc_dragon_eyes" -> ParticleTypes.FLAME;
            case "acc_divine_feathers" -> ParticleTypes.END_ROD;
            case "acc_flower_crown" -> ParticleTypes.HAPPY_VILLAGER;
            default -> com.joad.client.render.V25Models.particle(id);
        };
    }
}
