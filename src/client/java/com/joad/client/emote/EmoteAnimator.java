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
            default -> 3.0F;
        };
    }

    private static float sin(float v) { return Mth.sin(v); }
    private static float cos(float v) { return Mth.cos(v); }

    private static void rot(ModelPart p, float x, float y, float z, float e) {
        p.xRot = Mth.lerp(e, p.xRot, x);
        p.yRot = Mth.lerp(e, p.yRot, y);
        p.zRot = Mth.lerp(e, p.zRot, z);
    }

    private static void bounce(PlayerModel m, float px) {
        m.head.y -= px; m.body.y -= px; m.rightArm.y -= px; m.leftArm.y -= px;
        m.rightLeg.y -= px; m.leftLeg.y -= px;
    }

    public static void apply(PlayerModel m, String id, float t) {
        float dur = getDuration(id);
        // Entrada y salida suaves
        float e = Mth.clamp(Math.min(t / 0.2F, (dur - t) / 0.25F), 0.0F, 1.0F);
        switch (id) {
            case "emote_spin" -> {
                rot(m.rightArm, 0.0F, 0.0F, 1.5F, e);
                rot(m.leftArm, 0.0F, 0.0F, -1.5F, e);
                rot(m.body, 0.0F, t * 8.0F % (PI * 2), 0.0F, e);
                rot(m.head, 0.0F, t * 8.0F % (PI * 2), 0.0F, e);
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
    }
}
