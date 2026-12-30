package com.joad.client.emote;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;

public class EmoteAnimator {
    private static final float PI = (float) Math.PI;

    public static float getDuration(String id) {
        return switch (id) {
            case "emote_dance", "emote_floss", "emote_zombie" -> 10.0F;
            case "emote_dab" -> 2.2F;
            case "emote_tpose" -> 4.0F;
            case "emote_dragon_roar", "emote_ascend" -> 4.0F;
            case "emote_shrug", "emote_flap" -> 3.0F;
            case "emote_bow", "emote_salute" -> 2.5F;
            case "emote_meditate" -> 6.0F;
            case "emote_jump" -> 2.4F;
            case "emote_backflip" -> 1.6F;
            case "emote_point", "emote_victory" -> 2.5F;
            case "emote_sit", "emote_sleep", "emote_think" -> 6.0F;
            case "emote_robot", "emote_guitar", "emote_hula", "emote_drum", "emote_boxing", "emote_swim", "emote_helicopter", "emote_worm", "emote_push_ups", "emote_karate" -> 6.0F;
            case "emote_cry", "emote_laugh" -> 4.0F;
            case "emote_dragon_fly", "emote_divine_spin" -> 5.0F;
            default -> 3.0F;
        };
    }

    private static float sin(float v) { return Mth.sin(v); }
    private static float cos(float v) { return Mth.cos(v); }

    private static void rot(ModelPart p, float x, float y, float z, float e) {
        p.xRot = Mth.lerp(e, p.xRot, x);
        // ángulo equivalente más corto: al terminar un giro no se "desenrolla" de golpe
        float turn = (y - p.yRot) % (PI * 2);
        if (turn > PI) turn -= PI * 2;
        if (turn < -PI) turn += PI * 2;
        p.yRot += turn * e;
        p.zRot = Mth.lerp(e, p.zRot, z);
    }

    private static void bounce(PlayerModel m, float px) {
        m.head.y -= px; m.body.y -= px; m.rightArm.y -= px; m.leftArm.y -= px;
        m.rightLeg.y -= px; m.leftLeg.y -= px;
    }

    /** Curva suave (0..1 → 0..1) sin tirones al empezar ni al terminar. */
    static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** Peso de entrada/salida del emote (0..1) con curva suave. */
    static float blend(float t, float dur) {
        return smooth(Math.min(t / 0.3F, (dur - t) / 0.35F));
    }

    /**
     * Poses por pasos (robot, karate) sin saltos: cada paso dura 1/rate s y el cambio al siguiente
     * se hace con una curva suave en el primer 35% del paso.
     */
    static float steps(float t, float rate, float... poses) {
        float ph = t * rate;
        int i = (int) Math.floor(ph);
        float k = smooth((ph - i) / 0.35F);
        float prev = poses[Math.floorMod(i - 1, poses.length)], cur = poses[Math.floorMod(i, poses.length)];
        return Mth.lerp(k, prev, cur);
    }

    /** Emotes en los que todo el cuerpo se mueve mucho: sin respiración extra. */
    private static boolean acrobatic(String id) {
        return switch (id) {
            case "emote_backflip", "emote_helicopter", "emote_spin", "emote_divine_spin", "emote_worm", "emote_swim", "emote_push_ups" -> true;
            default -> false;
        };
    }

    public static void apply(PlayerModel m, String id, float t) { apply(m, id, t, 1.0F); }

    /** weight: 1 = emote completo; baja a 0 cuando el emote se corta para volver a la pose normal sin saltos. */
    public static void apply(PlayerModel m, String id, float t, float weight) {
        float dur = getDuration(id);
        // Entrada y salida suaves
        float e = blend(t, dur) * Mth.clamp(weight, 0.0F, 1.0F);
        if (e <= 0.0F) return;
        switch (id) {
            case "emote_backflip" -> {
                float k = Mth.clamp((t - 0.2F) / 1.1F, 0.0F, 1.0F), up = sin(k * PI);
                rot(m.head, -0.9F * up, 0.0F, 0.0F, e);
                rot(m.rightArm, -3.0F * up, 0.0F, 0.3F, e);
                rot(m.leftArm, -3.0F * up, 0.0F, -0.3F, e);
                rot(m.rightLeg, -1.3F * up, 0.0F, 0.0F, e);
                rot(m.leftLeg, -1.3F * up, 0.0F, 0.0F, e);
                bounce(m, up * 9.0F * e);
            }
            case "emote_robot" -> {
                // movimientos secos de robot, pero cada pose llega con una curva corta (sin saltos)
                rot(m.rightArm, steps(t, 3.0F, -1.57F, -0.8F, 0.0F, -0.8F), 0.0F, 0.0F, e);
                rot(m.leftArm, steps(t, 3.0F, -0.8F, -1.57F, -0.8F, 0.0F), 0.0F, 0.0F, e);
                rot(m.head, 0.0F, steps(t, 3.0F, 0.5F, -0.5F), 0.0F, e);
                rot(m.rightLeg, steps(t, 3.0F, 0.0F, -0.4F, 0.0F, 0.0F), 0.0F, 0.0F, e);
                rot(m.leftLeg, steps(t, 3.0F, 0.0F, 0.0F, 0.0F, -0.4F), 0.0F, 0.0F, e);
            }
            case "emote_sit" -> {
                rot(m.rightLeg, -1.4F, 0.15F, 0.0F, e);
                rot(m.leftLeg, -1.4F, -0.15F, 0.0F, e);
                rot(m.rightArm, -0.5F, 0.0F, 0.1F, e);
                rot(m.leftArm, -0.5F, 0.0F, -0.1F, e);
                bounce(m, -10.0F * e);
            }
            case "emote_point" -> {
                rot(m.rightArm, -1.57F, -0.15F, 0.0F, e);
                rot(m.head, 0.0F, -0.1F, 0.0F, e);
                rot(m.leftArm, 0.0F, 0.0F, -0.4F, e);
            }
            case "emote_think" -> {
                rot(m.rightArm, -2.0F, 0.6F, 0.0F, e);
                rot(m.leftArm, -0.9F, 0.9F, 0.0F, e);
                rot(m.head, 0.25F, 0.2F * sin(t * 0.8F), 0.15F, e);
            }
            case "emote_cry" -> {
                float sob = sin(t * 14.0F) * 0.05F;
                rot(m.rightArm, -2.3F, 0.5F, 0.0F, e);
                rot(m.leftArm, -2.3F, -0.5F, 0.0F, e);
                rot(m.head, 0.5F + sob, 0.0F, 0.0F, e);
                rot(m.body, 0.15F + sob, 0.0F, 0.0F, e);
            }
            case "emote_laugh" -> {
                float h = sin(t * 18.0F);
                rot(m.head, -0.5F + h * 0.1F, 0.0F, 0.0F, e);
                rot(m.body, -0.1F + h * 0.05F, 0.0F, 0.0F, e);
                rot(m.rightArm, -0.6F, 0.0F, 0.4F, e);
                rot(m.leftArm, -0.6F, 0.0F, -0.4F, e);
                bounce(m, Math.abs(h) * 0.6F * e);
            }
            case "emote_sleep" -> {
                float nod = Math.max(0.0F, sin(t * 1.2F));
                rot(m.head, 0.3F + 0.6F * nod, 0.0F, 0.15F, e);
                rot(m.rightArm, 0.1F, 0.0F, 0.05F, e);
                rot(m.leftArm, 0.1F, 0.0F, -0.05F, e);
                rot(m.body, 0.1F * nod, 0.0F, 0.0F, e);
            }
            case "emote_push_ups" -> {
                float d = 0.5F + 0.5F * sin(t * 4.0F);
                rot(m.rightArm, -1.57F, 0.0F, 0.0F, e);
                rot(m.leftArm, -1.57F, 0.0F, 0.0F, e);
                rot(m.rightLeg, -0.9F * d, 0.3F, 0.0F, e);
                rot(m.leftLeg, -0.9F * d, -0.3F, 0.0F, e);
                rot(m.head, -0.2F * d, 0.0F, 0.0F, e);
                bounce(m, -4.0F * d * e);
            }
            case "emote_karate" -> {
                rot(m.rightArm, steps(t, 2.5F, -1.57F, -0.4F), 0.0F, steps(t, 2.5F, 0.0F, 0.6F), e);
                rot(m.leftArm, steps(t, 2.5F, -0.4F, -1.57F), 0.0F, steps(t, 2.5F, -0.6F, 0.0F), e);
                rot(m.rightLeg, steps(t, 2.5F, 0.0F, -1.3F), 0.0F, 0.0F, e);
                rot(m.leftLeg, 0.0F, 0.0F, -0.15F, e);
                rot(m.body, 0.0F, steps(t, 2.5F, -0.3F, 0.3F), 0.0F, e);
            }
            case "emote_guitar" -> {
                float strum = sin(t * 14.0F);
                rot(m.leftArm, -1.0F, 0.9F, 0.0F, e);
                rot(m.rightArm, -0.6F + strum * 0.3F, -0.4F, 0.0F, e);
                rot(m.head, 0.25F * Math.abs(sin(t * 4.0F)), 0.0F, 0.0F, e);
                rot(m.rightLeg, 0.0F, 0.0F, 0.2F, e);
                bounce(m, Math.abs(sin(t * 4.0F)) * 0.8F * e);
            }
            case "emote_hula" -> {
                float w = sin(t * 5.0F);
                rot(m.body, 0.0F, 0.0F, w * 0.15F, e);
                rot(m.rightArm, 0.0F, 0.0F, 1.2F + w * 0.4F, e);
                rot(m.leftArm, 0.0F, 0.0F, -1.2F + w * 0.4F, e);
                rot(m.rightLeg, 0.0F, 0.0F, -w * 0.12F, e);
                rot(m.leftLeg, 0.0F, 0.0F, -w * 0.12F, e);
                rot(m.head, 0.0F, 0.0F, -w * 0.1F, e);
            }
            case "emote_swim" -> {
                float p = t * 5.0F;
                rot(m.rightArm, -PI + sin(p) * 1.4F, 0.0F, 0.0F, e);
                rot(m.leftArm, -PI - sin(p) * 1.4F, 0.0F, 0.0F, e);
                rot(m.rightLeg, sin(p * 2.0F) * 0.4F, 0.0F, 0.0F, e);
                rot(m.leftLeg, -sin(p * 2.0F) * 0.4F, 0.0F, 0.0F, e);
                rot(m.head, -0.3F, 0.0F, 0.0F, e);
                bounce(m, (2.0F + sin(p) * 0.8F) * e);
            }
            case "emote_boxing" -> {
                float r = Math.max(0.0F, sin(t * 9.0F)), lft = Math.max(0.0F, -sin(t * 9.0F));
                rot(m.rightArm, -1.3F - 0.3F * r, -0.3F + 0.3F * r, 0.0F, e);
                rot(m.leftArm, -1.3F - 0.3F * lft, 0.3F - 0.3F * lft, 0.0F, e);
                rot(m.body, 0.0F, (r - lft) * 0.25F, 0.0F, e);
                rot(m.head, 0.15F, 0.0F, 0.0F, e);
                bounce(m, Math.abs(sin(t * 6.0F)) * 0.6F * e);
            }
            case "emote_drum" -> {
                float a = sin(t * 16.0F);
                rot(m.rightArm, -1.0F + a * 0.5F, 0.0F, 0.0F, e);
                rot(m.leftArm, -1.0F - a * 0.5F, 0.0F, 0.0F, e);
                rot(m.head, 0.2F * Math.abs(sin(t * 4.0F)), 0.0F, 0.0F, e);
            }
            case "emote_victory" -> {
                float k = Mth.clamp(t / 0.4F, 0.0F, 1.0F);
                float pump = Math.abs(sin(t * 6.0F));
                rot(m.rightArm, -2.9F * k - 0.2F * pump, 0.0F, 0.2F, e);
                rot(m.leftArm, 0.0F, 0.0F, -0.3F, e);
                rot(m.head, -0.3F, 0.0F, 0.0F, e);
                bounce(m, pump * 1.5F * e);
            }
            case "emote_helicopter" -> {
                float spin = Mth.wrapDegrees((float) Math.toDegrees(t * 10.0F)) * (PI / 180.0F);
                rot(m.rightArm, 0.0F, 0.0F, PI / 2.0F, e);
                rot(m.leftArm, 0.0F, 0.0F, -PI / 2.0F, e);
                rot(m.body, 0.0F, spin, 0.0F, e);
                rot(m.head, 0.0F, spin, 0.0F, e);
                bounce(m, Mth.clamp(t / 2.0F, 0.0F, 1.0F) * 3.0F * e);
            }
            case "emote_worm" -> {
                float w = sin(t * 6.0F);
                rot(m.body, 0.0F, 0.0F, w * 0.25F, e);
                rot(m.head, 0.0F, 0.0F, -w * 0.35F, e);
                rot(m.rightArm, 0.0F, 0.0F, 1.4F + w * 0.6F, e);
                rot(m.leftArm, 0.0F, 0.0F, -1.4F + w * 0.6F, e);
                rot(m.rightLeg, 0.0F, 0.0F, -w * 0.2F, e);
                rot(m.leftLeg, 0.0F, 0.0F, -w * 0.2F, e);
                bounce(m, Math.abs(w) * 1.2F * e);
            }
            case "emote_dragon_fly" -> {
                float f = sin(t * 8.0F);
                rot(m.rightArm, 0.2F, 0.0F, 1.6F + f * 0.7F, e);
                rot(m.leftArm, 0.2F, 0.0F, -1.6F - f * 0.7F, e);
                rot(m.rightLeg, 0.3F, 0.0F, 0.0F, e);
                rot(m.leftLeg, 0.3F, 0.0F, 0.0F, e);
                rot(m.body, 0.25F, 0.0F, 0.0F, e);
                rot(m.head, -0.4F, 0.0F, 0.0F, e);
                bounce(m, (4.0F + f * 1.5F) * Mth.clamp(t / 1.0F, 0.0F, 1.0F) * e);
            }
            case "emote_divine_spin" -> {
                float up = Mth.clamp(t / 1.2F, 0.0F, 1.0F);
                float spin = Mth.wrapDegrees((float) Math.toDegrees(t * 6.0F)) * (PI / 180.0F);
                rot(m.body, 0.0F, spin, 0.0F, e);
                rot(m.head, -0.3F, spin, 0.0F, e);
                rot(m.rightArm, -0.3F, 0.0F, 2.3F, e);
                rot(m.leftArm, -0.3F, 0.0F, -2.3F, e);
                rot(m.rightLeg, 0.2F, 0.0F, 0.05F, e);
                rot(m.leftLeg, -0.1F, 0.0F, -0.05F, e);
                bounce(m, (up * 5.0F + sin(t * 3.0F) * 0.6F) * e);
            }
            case "emote_spin" -> {
                rot(m.rightArm, 0.0F, 0.0F, 1.5F, e);
                rot(m.leftArm, 0.0F, 0.0F, -1.5F, e);
                float spin = Mth.wrapDegrees((float) Math.toDegrees(t * 8.0F)) * (PI / 180.0F);
                rot(m.body, 0.0F, spin, 0.0F, e);
                rot(m.head, 0.0F, spin, 0.0F, e);
            }
            case "emote_jump" -> {
                float j = Math.abs(sin(t * 5.0F));
                rot(m.rightArm, -2.8F * j, 0.0F, 0.3F, e);
                rot(m.leftArm, -2.8F * j, 0.0F, -0.3F, e);
                rot(m.rightLeg, -0.3F * j, 0.0F, 0.0F, e);
                rot(m.leftLeg, -0.3F * j, 0.0F, 0.0F, e);
                bounce(m, j * 4.0F * e);
            }
            case "emote_coin_flip" -> {
                float k = Mth.clamp(t / 0.5F, 0.0F, 1.0F);
                rot(m.rightArm, -1.2F - 0.6F * sin(Mth.clamp(t - 0.4F, 0.0F, 1.0F) * PI), 0.0F, 0.0F, e);
                rot(m.head, -0.6F * sin(Mth.clamp((t - 0.5F) / 1.6F, 0.0F, 1.0F) * PI) * k, 0.0F, 0.0F, e);
            }
            case "emote_meditate" -> {
                rot(m.rightLeg, -1.4F, 0.4F, 0.0F, e);
                rot(m.leftLeg, -1.4F, -0.4F, 0.0F, e);
                rot(m.rightArm, -0.6F, 0.0F, 0.3F, e);
                rot(m.leftArm, -0.6F, 0.0F, -0.3F, e);
                bounce(m, (2.0F + sin(t * 2.0F) * 1.0F) * e);
            }
            case "emote_dragon_roar" -> {
                // se agacha, toma aire y ruge con los brazos como garras
                float k = Mth.clamp((t - 0.8F) / 0.3F, 0.0F, 1.0F);
                float shake = k * sin(t * 40.0F) * 0.05F;
                rot(m.head, -0.5F * k + 0.3F * (1 - k), shake, 0.0F, e);
                rot(m.body, 0.25F * (1 - k), 0.0F, 0.0F, e);
                rot(m.rightArm, -1.6F * k - 0.4F, 0.4F, 0.9F * k + shake, e);
                rot(m.leftArm, -1.6F * k - 0.4F, -0.4F, -0.9F * k - shake, e);
                rot(m.rightLeg, 0.0F, 0.0F, 0.2F * k, e);
                rot(m.leftLeg, 0.0F, 0.0F, -0.2F * k, e);
            }
            case "emote_flap" -> {
                float f = sin(t * 12.0F);
                rot(m.rightArm, 0.0F, 0.0F, 1.2F + f * 0.9F, e);
                rot(m.leftArm, 0.0F, 0.0F, -1.2F - f * 0.9F, e);
                bounce(m, (0.5F + 0.5F * f) * 1.5F * e);
            }
            case "emote_bow" -> {
                float k = sin(Mth.clamp(t / 2.5F, 0.0F, 1.0F) * PI);
                rot(m.head, 0.9F * k, 0.0F, 0.0F, e);
                rot(m.rightArm, -0.6F * k, 0.0F, 0.0F, e);
                rot(m.leftArm, 0.4F * k, 0.0F, -0.3F * k, e);
            }
            case "emote_salute" -> {
                rot(m.rightArm, -2.4F, -0.6F, 0.0F, e);
                rot(m.head, -0.1F, 0.0F, 0.0F, e);
            }
            case "emote_shrug" -> {
                float k = 0.5F + 0.5F * sin(t * 4.0F);
                rot(m.rightArm, -0.9F, -0.7F, 0.5F + 0.2F * k, e);
                rot(m.leftArm, -0.9F, 0.7F, -0.5F - 0.2F * k, e);
                rot(m.head, 0.0F, 0.0F, 0.25F * (k - 0.5F), e);
                bounce(m, 0.0F);
            }
            case "emote_ascend" -> {
                // brazos abiertos y elevación divina
                float up = Mth.clamp(t / 1.5F, 0.0F, 1.0F);
                rot(m.head, -0.4F * up, 0.0F, 0.0F, e);
                rot(m.rightArm, -0.2F, 0.0F, 1.9F + sin(t * 3.0F) * 0.1F, e);
                rot(m.leftArm, -0.2F, 0.0F, -1.9F - sin(t * 3.0F) * 0.1F, e);
                rot(m.rightLeg, 0.15F, 0.0F, 0.05F, e);
                rot(m.leftLeg, -0.05F, 0.0F, -0.05F, e);
                bounce(m, (up * 3.0F + sin(t * 2.5F) * 0.6F) * e);
            }
            case "emote_wave" -> {
                rot(m.rightArm, 0.0F, 0.0F, 2.6F + sin(t * 10.0F) * 0.4F, e);
                rot(m.head, m.head.xRot, m.head.yRot, sin(t * 5.0F) * 0.08F, e);
            }
            case "emote_clap" -> {
                float open = Math.abs(sin(t * 9.0F));
                float inward = 0.45F - open * 0.4F;
                rot(m.rightArm, -1.3F, -inward, 0.0F, e);
                rot(m.leftArm, -1.3F, inward, 0.0F, e);
            }
            case "emote_dance" -> {
                float p = t * 6.0F;
                float s = sin(p);
                rot(m.rightArm, 0.0F, 0.0F, 0.3F + 2.2F * Math.max(0.0F, s), e);
                rot(m.leftArm, 0.0F, 0.0F, -(0.3F + 2.2F * Math.max(0.0F, -s)), e);
                rot(m.rightLeg, 0.0F, 0.0F, 0.15F * s, e);
                rot(m.leftLeg, 0.0F, 0.0F, 0.15F * s, e);
                rot(m.head, 0.0F, 0.0F, 0.2F * s, e);
                bounce(m, Math.abs(s) * 1.5F * e);
            }
            case "emote_floss" -> {
                float s = sin(t * 8.0F);
                float c = cos(t * 16.0F);
                rot(m.rightArm, 0.45F * c, 0.0F, 0.75F * s, e);
                rot(m.leftArm, -0.45F * c, 0.0F, 0.75F * s, e);
                rot(m.rightLeg, 0.0F, 0.0F, -0.2F * s, e);
                rot(m.leftLeg, 0.0F, 0.0F, -0.2F * s, e);
                rot(m.head, 0.0F, 0.0F, -0.1F * s, e);
            }
            case "emote_dab" -> {
                rot(m.head, 0.75F, 0.55F, 0.0F, e);
                rot(m.rightArm, -0.2F, 0.0F, 2.25F, e);
                rot(m.leftArm, -1.85F, 0.95F, 0.0F, e);
            }
            case "emote_tpose" -> {
                rot(m.rightArm, 0.0F, 0.0F, PI / 2.0F, e);
                rot(m.leftArm, 0.0F, 0.0F, -PI / 2.0F, e);
                rot(m.head, 0.0F, 0.0F, 0.0F, e);
            }
            case "emote_facepalm" -> {
                rot(m.rightArm, -2.25F, -0.65F, 0.0F, e);
                rot(m.head, 0.45F, sin(t * 6.0F) * 0.18F, 0.0F, e);
            }
            case "emote_zombie" -> {
                rot(m.rightArm, -PI / 2.0F + sin(t * 3.0F) * 0.1F, 0.0F, 0.0F, e);
                rot(m.leftArm, -PI / 2.0F - sin(t * 3.0F) * 0.1F, 0.0F, 0.0F, e);
                rot(m.head, 0.1F, 0.0F, sin(t * 2.0F) * 0.15F, e);
            }
            case "emote_cheer" -> {
                float s = sin(t * 12.0F) * 0.25F;
                rot(m.rightArm, 0.0F, 0.0F, 2.75F + s, e);
                rot(m.leftArm, 0.0F, 0.0F, -2.75F - s, e);
                rot(m.head, -0.3F, 0.0F, 0.0F, e);
                bounce(m, Math.abs(sin(t * 6.0F)) * 2.0F * e);
            }
            case "emote_heart" -> {
                rot(m.rightArm, -0.35F, 0.0F, 2.55F, e);
                rot(m.leftArm, -0.35F, 0.0F, -2.55F, e);
                rot(m.head, -0.15F, 0.0F, sin(t * 4.0F) * 0.15F, e);
            }
            default -> { }
        }
        // Respiración suave encima del emote (se ve más vivo)
        if (!acrobatic(id)) {
            float br = sin(t * 2.4F);
            m.body.xRot += br * 0.012F * e;
            m.head.xRot += br * 0.02F * e;
            m.rightArm.zRot += (0.025F + br * 0.02F) * e;
            m.leftArm.zRot -= (0.025F + br * 0.02F) * e;
        }
        // Si el torso gira, los hombros lo siguen (antes los brazos se quedaban flotando fuera del cuerpo)
        float by = m.body.yRot;
        if (Math.abs(by) > 1.0E-4F) {
            m.rightArm.z = sin(by) * 5.0F;
            m.rightArm.x = -cos(by) * 5.0F;
            m.leftArm.z = -sin(by) * 5.0F;
            m.leftArm.x = cos(by) * 5.0F;
            m.rightArm.yRot += by;
            m.leftArm.yRot += by;
        }
    }
}
