package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import com.joad.client.compat.Sink;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static com.joad.client.render.Models.*;

/**
 * Cosméticos Divinos y Exclusivos hechos en Blockbench (assets/joad/bbmodels/divine): armaduras, sombreros,
 * accesorios, hechizos, auras y mascotas. Todos comparten un atlas de materiales pintados en HD
 * (textures/cosmetics/divine/atlas.png) y su textura de brillo (atlas_glow.png).
 *
 * <p>Cada grupo raíz del proyecto dice dónde va pegado: {@code head}, {@code body}, {@code right_arm},
 * {@code left_arm}, {@code right_leg}, {@code left_leg} (siguen la animación de esa parte del cuerpo),
 * {@code root} (alrededor del jugador) o {@code pet} (la mascota). Las coordenadas son las de Blockbench con
 * el jugador de pie en el origen: cuello en Y=24, brazo derecho en X=-5.
 *
 * <p>Los grupos se animan por las palabras de su nombre: spin/spinr (giro en Y), spinz/spinzr, spinx,
 * slow/fast (velocidad), bob (flota), pulse (late), flapl/flapr (aleteo), sway (balanceo), flicker
 * (parpadea), riseN (sube en bucle) y fallN (cae en bucle).
 */
public final class DivineModels {
    private DivineModels() {}

    public enum Glow { GOLD, RAINBOW, PULSE, FLICKER }

    private static final Map<String, Glow> DEFS = Map.ofEntries(
        Map.entry("acc_celestial_crown", Glow.RAINBOW),
        Map.entry("acc_divine_eye", Glow.GOLD),
        Map.entry("acc_divine_halo", Glow.RAINBOW),
        Map.entry("acc_nebula_crown", Glow.RAINBOW),
        Map.entry("acc_planet_orbit", Glow.PULSE),
        Map.entry("acc_legend_crown", Glow.GOLD),
        Map.entry("acc_divine_feathers", Glow.RAINBOW),
        Map.entry("acc_seraph_halo", Glow.RAINBOW),
        Map.entry("acc_galaxy_orbit", Glow.RAINBOW),
        Map.entry("hat_divine_dragon", Glow.RAINBOW),
        Map.entry("hat_divine_sun", Glow.GOLD),
        Map.entry("hat_storm_cloud", Glow.FLICKER),
        Map.entry("hat_divine_star", Glow.RAINBOW),
        Map.entry("hat_arcane_crown", Glow.PULSE),
        Map.entry("hat_divine_halo_crown", Glow.RAINBOW),
        Map.entry("hat_cosmic_top_hat", Glow.RAINBOW),
        Map.entry("spell_blackhole", Glow.PULSE),
        Map.entry("spell_dragon_divine", Glow.RAINBOW),
        Map.entry("spell_judgment", Glow.GOLD),
        Map.entry("spell_supernova", Glow.FLICKER),
        Map.entry("spell_galaxy_divine", Glow.RAINBOW),
        Map.entry("spell_angel_divine", Glow.RAINBOW),
        Map.entry("spell_arcane_storm", Glow.PULSE),
        Map.entry("spell_rainbow_dragon_divine", Glow.RAINBOW),
        Map.entry("spell_star_storm_divine", Glow.RAINBOW),
        Map.entry("aura_divine", Glow.RAINBOW),
        Map.entry("aura_seraph", Glow.GOLD),
        Map.entry("aura_divine_sun", Glow.GOLD),
        Map.entry("aura_divine_dragon", Glow.RAINBOW),
        Map.entry("aura_tempest", Glow.FLICKER),
        Map.entry("aura_supernova", Glow.FLICKER),
        Map.entry("aura_rainbow_divine", Glow.RAINBOW),
        Map.entry("aura_cosmic_divine", Glow.RAINBOW),
        Map.entry("aura_arcane_rift", Glow.PULSE),
        Map.entry("aura_heaven_light_divine", Glow.RAINBOW),
        Map.entry("aura_rainbow_helix_divine", Glow.RAINBOW),
        Map.entry("pet_divine_dragon", Glow.RAINBOW),
        Map.entry("pet_rainbow_dragon_divine", Glow.RAINBOW),
        Map.entry("pet_seraph", Glow.RAINBOW),
        Map.entry("pet_storm_spirit", Glow.FLICKER),
        Map.entry("pet_mini_planet", Glow.PULSE),
        Map.entry("pet_trophy", Glow.GOLD),
        Map.entry("pet_angel_divine", Glow.RAINBOW),
        Map.entry("pet_arcane_owl", Glow.PULSE),
        Map.entry("pet_star_spirit_divine", Glow.RAINBOW),
        Map.entry("armor_celestial_divine_head", Glow.RAINBOW),
        Map.entry("armor_celestial_divine_chest", Glow.RAINBOW),
        Map.entry("armor_celestial_divine_arm", Glow.RAINBOW),
        Map.entry("armor_celestial_divine_leg", Glow.RAINBOW),
        Map.entry("armor_dragon_god_divine_head", Glow.FLICKER),
        Map.entry("armor_dragon_god_divine_chest", Glow.FLICKER),
        Map.entry("armor_dragon_god_divine_arm", Glow.FLICKER),
        Map.entry("armor_dragon_god_divine_leg", Glow.FLICKER),
        Map.entry("hat_phoenix_crown_divine", Glow.FLICKER),
        Map.entry("acc_phoenix_plume_divine", Glow.FLICKER),
        Map.entry("pet_phoenix_divine", Glow.FLICKER),
        Map.entry("aura_phoenix_divine", Glow.FLICKER),
        Map.entry("spell_phoenix_rebirth_divine", Glow.FLICKER),
        // v3.7
        Map.entry("hat_newyear_santa", Glow.GOLD),
        Map.entry("aura_newyear_fireworks", Glow.FLICKER),
        Map.entry("hat_frost_crown", Glow.PULSE),
        Map.entry("aura_starfall_ring", Glow.RAINBOW),
        Map.entry("spell_meteor_rain", Glow.FLICKER),
        Map.entry("pet_ember_fox", Glow.FLICKER),
        Map.entry("pet_jade_dragon", Glow.PULSE),
        Map.entry("armor_glacier_knight_head", Glow.PULSE),
        Map.entry("armor_glacier_knight_chest", Glow.PULSE),
        Map.entry("armor_glacier_knight_arm", Glow.PULSE),
        Map.entry("armor_glacier_knight_leg", Glow.PULSE)
    );

    /** Grupos raíz válidos y su pivote en coordenadas de Blockbench. */
    public static final Map<String, float[]> ANCHORS = Map.of(
        "head", new float[]{0, 24, 0}, "body", new float[]{0, 24, 0},
        "right_arm", new float[]{-5, 22, 0}, "left_arm", new float[]{5, 22, 0},
        "right_leg", new float[]{-1.9F, 12, 0}, "left_leg", new float[]{1.9F, 12, 0},
        "root", new float[]{0, 24, 0}, "pet", new float[]{0, 4, 0});

    public static final Set<String> BODY_ANCHORS = Set.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg");

    private static final Identifier TEX = Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/divine/atlas.png");
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/divine/atlas_glow.png");

    private static final Identifier TIER_TEX = Identifier.fromNamespaceAndPath("joad", TierModels.TEX);
    private static final Identifier TIER_GLOW = Identifier.fromNamespaceAndPath("joad", TierModels.GLOW_TEX);

    /** Cosméticos Común a Mítica de Blockbench (bbmodels/tier) que se dibujan con este mismo motor. */
    static boolean isTier(String id) { return id != null && !DEFS.containsKey(id) && TierModels.is(id, TierModels.Kind.BODY); }

    public static boolean has(String id) { return id != null && (DEFS.containsKey(id) || isTier(id)); }
    public static Set<String> ids() { return DEFS.keySet(); }

    private static final Map<String, BBModel> MODELS = new ConcurrentHashMap<>();

    static BBModel model(String id) {
        return MODELS.computeIfAbsent(id, k -> {
            Identifier rl = Identifier.fromNamespaceAndPath("joad", (isTier(k) ? TierModels.DIR : "bbmodels/divine/") + k + ".bbmodel");
            try (Reader r = new InputStreamReader(Minecraft.getInstance().getResourceManager().open(rl), StandardCharsets.UTF_8)) {
                return BBModel.parse(r);
            } catch (Exception ex) {
                return BBModel.EMPTY;
            }
        });
    }

    /**
     * Dibuja el cosmético. La pose llega en el espacio del jugador (sin escalar). {@code parts} da la parte del
     * modelo del jugador para cada grupo pegado al cuerpo; para root y pet se usa la pose tal cual.
     */
    public static void submit(String id, PoseStack ps, Sink c, int light, Models.Ctx ctx, Function<String, ModelPart> parts) {
        Glow g = DEFS.get(id);
        boolean tier = false;
        if (g == null && isTier(id)) { g = Glow.valueOf(TierModels.get(id).glow().name()); tier = true; }
        if (g == null) return;
        final Glow gl = g;
        final Identifier tex = tier ? TIER_TEX : TEX, glowTex = tier ? TIER_GLOW : GLOW;
        BBModel m = model(id);
        float t = ctx.t();
        final float jump = ctx.jump();
        final float pop = ctx.pop();
        int tint = tint(gl, t);
        for (BBModel.Bone b : m.roots) {
            float[] pv = ANCHORS.get(b.name);
            if (pv == null) continue;
            ps.pushPose();
            ModelPart part = parts == null ? null : parts.apply(b.name);
            if (part != null) part.translateAndRotate(ps);
            ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            if (pop != 1.0F && !BODY_ANCHORS.contains(b.name)) {
                // al equiparlo aparece con un rebote y una media vuelta
                float[] o = toModel(pv, pv[0], pv[1], pv[2]);
                ps.translate(o[0], o[1], o[2]);
                ps.scale(pop, pop, pop);
                ps.mulPose(Axis.YP.rotationDegrees(ctx.equip() * ctx.equip() * 180.0F));
                ps.translate(-o[0], -o[1], -o[2]);
            }
            c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(tex), (p, vc) -> {
                PoseStack s = new PoseStack();
                com.joad.client.compat.Sink.load(s, p);
                bone(s, vc, m, b, pv, t, jump, light, -1, null);
            });
            c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(glowTex), (p, vc) -> {
                PoseStack s = new PoseStack();
                com.joad.client.compat.Sink.load(s, p);
                bone(s, vc, m, b, pv, t, jump, Geo.FULL_BRIGHT, tint, gl);
            });
            ps.popPose();
        }
    }

    static float[] toModel(float[] pv, float x, float y, float z) { return new float[]{x - pv[0], pv[1] - y, z - pv[2]}; }

    private static boolean tag(String[] tk, String w) {
        for (String s : tk) if (s.equals(w)) return true;
        return false;
    }

    private static int num(String[] tk, String prefix) {
        for (String s : tk) {
            if (s.startsWith(prefix) && s.length() > prefix.length()) {
                try { return Integer.parseInt(s.substring(prefix.length())); } catch (NumberFormatException ignored) {}
            }
        }
        return -1;
    }

    private static void rot(PoseStack s, float[] r) {
        if (r[2] != 0) s.mulPose(Axis.ZP.rotationDegrees(-r[2]));
        if (r[1] != 0) s.mulPose(Axis.YP.rotationDegrees(r[1]));
        if (r[0] != 0) s.mulPose(Axis.XP.rotationDegrees(-r[0]));
    }

    private static void bone(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Bone b, float[] pv, float t, float jump, int light, int tint, Glow g) {
        String[] tk = b.name.split("_");
        float ph = (b.name.hashCode() & 0xFF) / 40.0F;
        if (tag(tk, "flicker") && rnd((int) (t * 0.25F) * 7 + (int) (ph * 10)) <= 0.35F) return;
        float sp = tag(tk, "fast") ? 2.0F : tag(tk, "slow") ? 0.4F : 1.0F;
        float[] o = toModel(pv, b.origin[0], b.origin[1], b.origin[2]);
        s.pushPose();
        s.translate(o[0], o[1], o[2]);
        if (tag(tk, "bob")) s.translate(0.0F, Mth.sin(t * 0.08F + ph) * 0.6F, 0.0F);
        int rise = num(tk, "rise");
        if (rise >= 0) s.translate(0.0F, 4.0F - ((t * 0.12F + rise * 1.7F) % 8.0F), 0.0F);
        int fall = num(tk, "fall");
        if (fall >= 0) s.translate(0.0F, ((t * 0.25F + fall * 1.3F) % 5.0F) - 1.0F, 0.0F);
        rot(s, b.rot);
        if (tag(tk, "spin")) s.mulPose(Axis.YP.rotationDegrees(t * 2.5F * sp));
        if (tag(tk, "spinr")) s.mulPose(Axis.YP.rotationDegrees(-t * 2.5F * sp));
        if (tag(tk, "spinz")) s.mulPose(Axis.ZP.rotationDegrees(t * 1.5F * sp));
        if (tag(tk, "spinzr")) s.mulPose(Axis.ZP.rotationDegrees(-t * 1.5F * sp));
        if (tag(tk, "spinx")) s.mulPose(Axis.XP.rotationDegrees(t * 3.0F * sp));
        // al saltar o caer las aletas se abren y baten más rápido y más amplio
        float fs = 0.25F + jump * 0.2F, fa = 22.0F + jump * 16.0F, fo = jump * 25.0F;
        if (tag(tk, "flapl")) s.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * fs) * fa + fo));
        if (tag(tk, "flapr")) s.mulPose(Axis.YP.rotationDegrees(-Mth.sin(t * fs) * fa - fo));
        if (tag(tk, "sway")) s.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.1F + ph) * 8.0F));
        // v3.4: animaciones de criaturas (dragones): mirar alrededor, cola que latiguea, mandíbula, respirar y parpadear
        if (tag(tk, "nod")) {
            s.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.031F + ph) * 16.0F));
            s.mulPose(Axis.XP.rotationDegrees(Mth.sin(t * 0.07F + ph) * 5.0F - jump * 12.0F));
        }
        // v3.5: cuerpo de dragón serpiente que ondula; la ola viaja de la cabeza a la cola
        int und = num(tk, "und");
        if (und >= 0) s.translate(0.0F, Mth.sin(t * 0.16F - und * 0.45F) * 0.9F, 0.0F);
        int wag = num(tk, "wag");
        if (wag >= 0) s.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.12F - wag * 0.7F) * (5.0F + wag * 1.2F)));
        if (tag(tk, "jaw")) {
            float c = (t * 0.018F + ph) % 1.0F;
            float open = c < 0.16F ? Mth.sin(c / 0.16F * Mth.PI) : 0.0F;
            s.mulPose(Axis.XP.rotationDegrees(open * 28.0F + jump * 14.0F));
        }
        if (tag(tk, "breathe")) {
            float k = Mth.sin(t * 0.09F);
            s.scale(1.0F + 0.035F * k, 1.0F + 0.025F * k, 1.0F + 0.02F * k);
        }
        if (tag(tk, "blink") && (t * 0.012F + ph) % 1.0F < 0.035F) s.scale(1.0F, 0.12F, 1.0F);
        if (tag(tk, "pulse")) {
            float k = 1.0F + 0.08F * Mth.sin(t * 0.15F + ph);
            s.scale(k, k, k);
        }
        s.translate(-o[0], -o[1], -o[2]);
        for (BBModel.Cube cu : b.cubes) cube(s, vc, m, cu, pv, light, tint, g, t);
        for (BBModel.Bone ch : b.children) bone(s, vc, m, ch, pv, t, jump, light, tint, g);
        s.popPose();
    }

    private static final float[][] N = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    private static void cube(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Cube cu, float[] pv, int light, int tint, Glow g, float t) {
        float[] o = toModel(pv, cu.origin[0], cu.origin[1], cu.origin[2]);
        boolean turned = cu.rot[0] != 0 || cu.rot[1] != 0 || cu.rot[2] != 0;
        if (turned) {
            s.pushPose();
            s.translate(o[0], o[1], o[2]);
            rot(s, cu.rot);
            s.translate(-o[0], -o[1], -o[2]);
        }
        PoseStack.Pose p = s.last();
        for (int f = 0; f < 6; f++) {
            float[] uv = cu.uv[f];
            if (uv == null) continue;
            float[][] q = DivineWings.corners(f, cu.from, cu.to);
            float u1 = uv[0] / m.texW, v1 = uv[1] / m.texH, u2 = uv[2] / m.texW, v2 = uv[3] / m.texH;
            float[][] tuv = {{u1, v1}, {u1, v2}, {u2, v2}, {u2, v1}};
            for (int k = 0; k < 4; k++) {
                float[] mp = toModel(pv, q[k][0], q[k][1], q[k][2]);
                int col = tint;
                if (g == Glow.RAINBOW) col = a(hsv(t * 0.01F + mp[0] * 0.03F + mp[1] * 0.02F, 0.45F, 1.0F), 0.95F);
                Geo.v(vc, p, mp[0], mp[1], mp[2], tuv[k][0], tuv[k][1], col, light, N[f][0], N[f][1], N[f][2]);
            }
        }
        if (turned) s.popPose();
    }

    private static int tint(Glow g, float t) {
        return switch (g) {
            case GOLD -> a(0xFFFFFF, 0.8F + 0.2F * pulse(t, 0.12F, 0));
            case PULSE -> a(0xFFFFFF, 0.6F + 0.4F * pulse(t, 0.09F, 0));
            case FLICKER -> a(0xFFFFFF, rnd((int) (t * 0.5F)) > 0.55F ? 1.0F : 0.5F + 0.2F * pulse(t, 0.6F, 0));
            case RAINBOW -> -1;
        };
    }
}
