package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.joad.client.compat.Sink;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.joad.client.render.Models.*;

/**
 * Capas divinas y exclusivas hechas en Blockbench (assets/joad/bbmodels/capes). Cada proyecto tiene un
 * hueso raíz {@code cape} y una cadena de huesos {@code row1..row8}: la tela se dobla fila a fila con el
 * viento y al caminar. Las piezas extra se animan por el nombre de su grupo (spin, spinz, bob, flicker,
 * fall) y una segunda textura de brillo se ve en la oscuridad.
 */
public final class DivineCapes {
    private DivineCapes() {}

    /** Cuello de la capa en coordenadas de Blockbench (arriba de la espalda, 1,8 px detrás del cuerpo). */
    public static final float TOP = 24.0F, Z0 = 3.8F;

    enum Glow { GOLD, RAINBOW, PULSE, FLICKER }

    record Def(String model, Glow glow) {}

    private static final Map<String, Def> DEFS = Map.ofEntries(
        Map.entry("cape_seraph", new Def("seraph", Glow.PULSE)),
        Map.entry("cape_dragon_divine", new Def("dragon_divine", Glow.RAINBOW)),
        Map.entry("cape_aurora_divine", new Def("aurora_divine", Glow.RAINBOW)),
        Map.entry("cape_solar_divine", new Def("solar_divine", Glow.GOLD)),
        Map.entry("cape_angel_divine", new Def("angel_divine", Glow.RAINBOW)),
        Map.entry("cape_prism_divine", new Def("prism_divine", Glow.RAINBOW)),
        Map.entry("cape_cosmos_divine", new Def("cosmos_divine", Glow.RAINBOW)),
        Map.entry("cape_phoenix_divine", new Def("phoenix_divine", Glow.FLICKER)),
        Map.entry("cape_starlight_divine", new Def("starlight_divine", Glow.RAINBOW)),
        Map.entry("cape_rainbow_dragon_divine", new Def("rainbow_dragon_divine", Glow.RAINBOW)),
        Map.entry("cape_celestial_dragon_divine", new Def("celestial_dragon_divine", Glow.RAINBOW)),
        Map.entry("cape_eternal_light_divine", new Def("eternal_light_divine", Glow.RAINBOW)),
        Map.entry("cape_celestial", new Def("celestial", Glow.RAINBOW)),
        Map.entry("cape_joad_king", new Def("joad_king", Glow.GOLD)),
        Map.entry("cape_coin_rain", new Def("coin_rain", Glow.GOLD)),
        Map.entry("cape_black_hole", new Def("black_hole", Glow.PULSE)),
        Map.entry("cape_diamond_emperor", new Def("diamond_emperor", Glow.RAINBOW)),
        Map.entry("cape_infinity", new Def("infinity", Glow.RAINBOW)),
        Map.entry("cape_arcane", new Def("arcane", Glow.PULSE)),
        Map.entry("cape_starforge", new Def("starforge", Glow.FLICKER)),
        Map.entry("cape_newyear_snow", new Def("newyear_snow", Glow.GOLD))
    );

    public static boolean has(String id) { return DEFS.containsKey(id) || TierModels.is(id, TierModels.Kind.CAPE); }

    /** Def de un cosmético: los divinos/exclusivos tienen la suya; los Común a Mítica salen de TierModels. */
    private static Def def(String id) {
        Def d = DEFS.get(id);
        if (d != null) return d;
        TierModels.Def td = TierModels.get(id);
        if (td == null || td.kind() != TierModels.Kind.CAPE) return null;
        return new Def(TIER + id, Glow.valueOf(td.glow().name()));
    }

    /** Prefijo de los modelos Común a Mítica: viven en bbmodels/tier y usan el atlas compartido. */
    private static final String TIER = "@tier/";

    /** Nombre del archivo .bbmodel de cada capa (para pruebas y herramientas). */
    public static Map<String, String> models() {
        Map<String, String> m = new HashMap<>();
        DEFS.forEach((k, v) -> m.put(k, v.model()));
        return m;
    }

    private static final Map<String, BBModel> MODELS = new ConcurrentHashMap<>();

    private static BBModel model(String name) {
        return MODELS.computeIfAbsent(name, k -> {
            Identifier id = Identifier.fromNamespaceAndPath("joad", k.startsWith(TIER) ? TierModels.DIR + k.substring(TIER.length()) + ".bbmodel" : "bbmodels/capes/" + k + ".bbmodel");
            try (Reader r = new InputStreamReader(Minecraft.getInstance().getResourceManager().open(id), StandardCharsets.UTF_8)) {
                return BBModel.parse(r);
            } catch (Exception ex) {
                return BBModel.EMPTY;
            }
        });
    }

    private static Identifier tex(String name) {
        if (name.startsWith(TIER)) return Identifier.fromNamespaceAndPath("joad", name.endsWith("_glow") ? TierModels.GLOW_TEX : TierModels.TEX);
        return Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/capes_bb/" + name + ".png");
    }

    /** Punto de Blockbench en el espacio de la capa (Y hacia abajo, origen en el cuello). */
    static float[] toModel(float x, float y, float z) { return new float[]{x, TOP - y, z - Z0}; }

    private record Anim(float t, float base, float move, boolean air, boolean sparks) {}

    /** La pose ya está en el cuello de la capa (1/16 de bloque), con la inercia aplicada. */
    public static void submit(String capeId, PoseStack ps, Sink c, int light, Models.Ctx ctx) {
        Def def = def(capeId);
        if (def == null) return;
        BBModel m = model(def.model());
        if (m.roots.isEmpty()) return;
        float t = ctx.t();
        // al equiparla la capa ondea hacia atrás y vuelve a caer
        float billow = ctx.equip() > 0.0F ? Mth.sin(ctx.equip() * (float) Math.PI) * 40.0F : 0.0F;
        Anim an = new Anim(t, (ctx.air() ? 0 : BackRenderPolicy.capeAngle(ctx.move())) + billow, ctx.move(), ctx.air(),
            rnd((int) (t * 0.25F) * 7) > 0.35F);
        int tint = tint(def.glow(), t);
        Glow g = def.glow();
        c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(tex(def.model())), (p, vc) -> {
            PoseStack s = new PoseStack();
            com.joad.client.compat.Sink.load(s, p);
            for (BBModel.Bone b : m.roots) bone(s, vc, m, b, an, light, -1, null, t);
        });
        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(tex(def.model() + "_glow")), (p, vc) -> {
            PoseStack s = new PoseStack();
            com.joad.client.compat.Sink.load(s, p);
            for (BBModel.Bone b : m.roots) bone(s, vc, m, b, an, Geo.FULL_BRIGHT, tint, g, t);
        });
    }

    /** Índice de una fila de tela (row3 -> 3), o 0 si el hueso no es una fila. */
    static int row(String name) {
        if (!name.startsWith("row")) return 0;
        try { return Integer.parseInt(name.substring(3)); } catch (NumberFormatException e) { return 0; }
    }

    private static void rot(PoseStack s, float[] r) {
        if (r[2] != 0) s.mulPose(Axis.ZP.rotationDegrees(-r[2]));
        if (r[1] != 0) s.mulPose(Axis.YP.rotationDegrees(r[1]));
        if (r[0] != 0) s.mulPose(Axis.XP.rotationDegrees(-r[0]));
    }

    private static void bone(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Bone b, Anim an, int light, int tint, Glow g, float t) {
        if (b.name.contains("flicker") && !an.sparks()) return;
        float[] o = toModel(b.origin[0], b.origin[1], b.origin[2]);
        s.pushPose();
        s.translate(o[0], o[1], o[2]);
        if (b.name.equals("cape")) s.mulPose(Axis.XP.rotationDegrees(an.base() * 0.45F));
        int r = row(b.name);
        if (r > 1 && !an.air()) {
            int i = r - 1;
            float d = an.base() * 0.55F / 8.0F + Mth.sin(t * 0.12F + i * 0.7F) * (1.2F + an.move() * 3.5F);
            s.mulPose(Axis.XP.rotationDegrees(d));
        }
        if (b.name.startsWith("fall")) {
            int k = 0;
            try { k = Integer.parseInt(b.name.substring(4, b.name.indexOf('_'))); } catch (Exception ignored) {}
            s.translate(0.0F, ((t * 0.12F + k * 1.7F) % 7.0F) - 2.0F, 0.0F);
        }
        if (b.name.contains("bob")) s.translate(0.0F, Mth.sin(t * 0.08F) * 0.4F, 0.0F);
        rot(s, b.rot);
        if (b.name.equals("jaw")) {   // cabeza de dragón de las capas: abre la boca de vez en cuando
            float c = (t * 0.018F) % 1.0F;
            float open = c < 0.16F ? Mth.sin(c / 0.16F * Mth.PI) : 0.0F;
            s.mulPose(Axis.XP.rotationDegrees(-open * 24.0F));
        }
        if (b.name.contains("spinz")) s.mulPose(Axis.ZP.rotationDegrees(t * 1.2F));
        else if (b.name.contains("spin")) s.mulPose(Axis.YP.rotationDegrees(t * 2.5F));
        s.translate(-o[0], -o[1], -o[2]);
        for (BBModel.Cube cu : b.cubes) cube(s, vc, m, cu, light, tint, g, t);
        for (BBModel.Bone ch : b.children) bone(s, vc, m, ch, an, light, tint, g, t);
        s.popPose();
    }

    private static final float[][] N = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    private static void cube(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Cube cu, int light, int tint, Glow g, float t) {
        float[] o = toModel(cu.origin[0], cu.origin[1], cu.origin[2]);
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
                float[] mp = toModel(q[k][0], q[k][1], q[k][2]);
                int col = tint;
                if (g == Glow.RAINBOW) col = a(hsv(t * 0.01F + mp[0] * 0.03F + mp[1] * 0.02F, 0.5F, 1.0F), 0.95F);
                Geo.v(vc, p, mp[0], mp[1], mp[2], tuv[k][0], tuv[k][1], col, light, N[f][0], N[f][1], N[f][2]);
            }
        }
        if (turned) s.popPose();
    }

    private static int tint(Glow g, float t) {
        return switch (g) {
            case GOLD -> a(0xFFFFFF, 0.8F + 0.2F * pulse(t, 0.12F, 0));
            case PULSE -> a(0xFFFFFF, 0.55F + 0.45F * pulse(t, 0.09F, 0));
            case FLICKER -> a(0xFFFFFF, rnd((int) (t * 0.5F)) > 0.55F ? 1.0F : 0.45F + 0.2F * pulse(t, 0.6F, 0));
            case RAINBOW -> -1;
        };
    }
}
