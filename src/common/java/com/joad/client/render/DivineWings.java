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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.joad.client.render.Models.*;

/**
 * Alas divinas y exclusivas hechas en Blockbench: cada una es un proyecto .bbmodel (Modded Entity) con
 * huesos y cubos texturizados, en assets/joad/bbmodels. El mod lee el archivo, anima los huesos por su
 * nombre (right_arm, left_hand, spin_..., spinz_..., bob, flicker) y dibuja encima una textura de brillo
 * que se ve en la oscuridad.
 */
public final class DivineWings {
    private DivineWings() {}

    enum Glow { GOLD, RAINBOW, PULSE, FLICKER }

    record Def(String model, Glow glow) {}

    private static final Map<String, Def> DEFS = Map.ofEntries(
        Map.entry("wings_seraph", new Def("seraph", Glow.PULSE)),
        Map.entry("wings_archangel", new Def("archangel", Glow.RAINBOW)),
        Map.entry("wings_holy_light", new Def("holy_light", Glow.RAINBOW)),
        Map.entry("wings_rainbow_seraph", new Def("rainbow_seraph", Glow.RAINBOW)),
        Map.entry("wings_champion", new Def("champion", Glow.PULSE)),
        Map.entry("wings_arcane_king", new Def("arcane_king", Glow.PULSE)),
        Map.entry("wings_thunder_god", new Def("thunder_god", Glow.FLICKER)),
        Map.entry("wings_dragon_divine", new Def("dragon_divine", Glow.RAINBOW)),
        Map.entry("wings_void_dragon_divine", new Def("void_dragon_divine", Glow.RAINBOW)),
        Map.entry("wings_dragon_emperor", new Def("dragon_emperor", Glow.GOLD)),
        Map.entry("wings_cosmic", new Def("cosmic", Glow.RAINBOW)),
        Map.entry("wings_celestial", new Def("celestial", Glow.RAINBOW)),
        Map.entry("wings_solar", new Def("solar", Glow.GOLD)),
        Map.entry("wings_galaxy_rift", new Def("galaxy_rift", Glow.RAINBOW)),
        Map.entry("wings_royal_eclipse", new Def("royal_eclipse", Glow.PULSE)),
        Map.entry("wings_glacier_aurora", new Def("glacier_aurora", Glow.PULSE))
    );

    public static boolean has(String id) { return DEFS.containsKey(id) || TierModels.is(id, TierModels.Kind.WINGS); }

    /** Def de un cosmético: los divinos/exclusivos tienen la suya; los Común a Mítica salen de TierModels. */
    private static Def def(String id) {
        Def d = DEFS.get(id);
        if (d != null) return d;
        TierModels.Def td = TierModels.get(id);
        if (td == null || td.kind() != TierModels.Kind.WINGS) return null;
        return new Def(TIER + id, Glow.valueOf(td.glow().name()));
    }

    /** Prefijo de los modelos Común a Mítica: viven en bbmodels/tier y usan el atlas compartido. */
    private static final String TIER = "@tier/";

    /** Nombre del archivo .bbmodel de cada ala (para pruebas y herramientas). */
    public static Map<String, String> models() {
        Map<String, String> m = new java.util.HashMap<>();
        DEFS.forEach((k, v) -> m.put(k, v.model()));
        return m;
    }

    private static final Map<String, BBModel> MODELS = new ConcurrentHashMap<>();

    private static BBModel model(String name) {
        return MODELS.computeIfAbsent(name, k -> {
            Identifier id = Identifier.fromNamespaceAndPath("joad", k.startsWith(TIER) ? TierModels.DIR + k.substring(TIER.length()) + ".bbmodel" : "bbmodels/" + k + ".bbmodel");
            try (Reader r = new InputStreamReader(Minecraft.getInstance().getResourceManager().open(id), StandardCharsets.UTF_8)) {
                return BBModel.parse(r);
            } catch (Exception ex) {
                return BBModel.EMPTY;
            }
        });
    }

    private static Identifier tex(String name) {
        if (name.startsWith(TIER)) return Identifier.fromNamespaceAndPath("joad", name.endsWith("_glow") ? TierModels.GLOW_TEX : TierModels.TEX);
        return Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/wings_bb/" + name + ".png");
    }

    /** Estado de la animación de este cuadro. */
    private record Anim(float t, float speed, float amp, float open, boolean sparks) {}

    // ------------------------------------------------------------------- dibujo
    /** La pose ya está en la raíz de las alas (espalda, 1/16 de bloque). */
    public static void submit(String wingId, PoseStack ps, Sink c, int light, Models.Ctx ctx) {
        Def def = def(wingId);
        if (def == null) return;
        BBModel m = model(def.model());
        if (m.roots.isEmpty()) return;
        float t = ctx.t();
        boolean air = ctx.air();
        float move = ctx.move();
        float jump = air ? 0.0F : ctx.jump(), eq = ctx.equip();
        // al saltar se abren de golpe y baten fuerte; al equiparlas se despliegan del todo y vuelven a su sitio
        float reveal = eq > 0.0F ? Mth.sin(eq * (float) Math.PI) * 38.0F : 0.0F;
        Anim an = new Anim(t, (air ? 0.42F : 0.085F + move * 0.18F) + jump * 0.3F + eq * 0.35F,
            (air ? 20.0F : 6.0F + move * 10.0F) + jump * 14.0F,
            (air ? 6.0F : 14.0F + move * 8.0F) + jump * 26.0F + reveal, rnd((int) (t * 0.25F) * 7) > 0.35F);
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

    private static void rot(PoseStack s, float[] r) {
        // Blockbench gira Z, luego Y, luego X; al invertir el eje Y, X y Z cambian de signo
        if (r[2] != 0) s.mulPose(Axis.ZP.rotationDegrees(-r[2]));
        if (r[1] != 0) s.mulPose(Axis.YP.rotationDegrees(r[1]));
        if (r[0] != 0) s.mulPose(Axis.XP.rotationDegrees(-r[0]));
    }

    private static void bone(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Bone b, Anim an, int light, int tint, Glow g, float t) {
        if (b.name.contains("flicker") && !an.sparks()) return;
        float[] o = BBModel.toModel(b.origin[0], b.origin[1], b.origin[2]);
        s.pushPose();
        s.translate(o[0], o[1], o[2]);
        if (b.name.contains("bob")) s.translate(0.0F, Mth.sin(t * 0.08F) * 0.5F, 0.0F);
        if (b.side != 0) {
            float ph = b.pair * 0.7F;
            if (b.is("arm") || b.name.contains("_arm")) {
                float wave = Mth.sin(t * an.speed() + ph);
                s.mulPose(Axis.YP.rotationDegrees(-b.side * (an.open() + wave * an.amp())));
            } else if (b.is("hand")) {
                float fold = 6.0F + Mth.sin(t * an.speed() + ph - 0.9F) * an.amp() * 0.55F;
                s.mulPose(Axis.YP.rotationDegrees(-b.side * fold));
            }
        }
        rot(s, b.rot);
        if (b.name.contains("spinz")) s.mulPose(Axis.ZP.rotationDegrees(t * 1.2F));
        else if (b.name.contains("spin")) s.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
        s.translate(-o[0], -o[1], -o[2]);
        for (BBModel.Cube cu : b.cubes) cube(s, vc, m, cu, light, tint, g, t);
        for (BBModel.Bone ch : b.children) bone(s, vc, m, ch, an, light, tint, g, t);
        s.popPose();
    }

    /** Normales de cada cara en el espacio del modelo (Y hacia abajo). */
    private static final float[][] N = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    private static void cube(PoseStack s, VertexConsumer vc, BBModel m, BBModel.Cube cu, int light, int tint, Glow g, float t) {
        float[] o = BBModel.toModel(cu.origin[0], cu.origin[1], cu.origin[2]);
        boolean turned = cu.rot[0] != 0 || cu.rot[1] != 0 || cu.rot[2] != 0;
        if (turned) {
            s.pushPose();
            s.translate(o[0], o[1], o[2]);
            rot(s, cu.rot);
            s.translate(-o[0], -o[1], -o[2]);
        }
        PoseStack.Pose p = s.last();
        float[] a = cu.from, b = cu.to;
        for (int f = 0; f < 6; f++) {
            float[] uv = cu.uv[f];
            if (uv == null) continue;
            float[][] q = corners(f, a, b);
            float u1 = uv[0] / m.texW, v1 = uv[1] / m.texH, u2 = uv[2] / m.texW, v2 = uv[3] / m.texH;
            float[][] tuv = {{u1, v1}, {u1, v2}, {u2, v2}, {u2, v1}};
            for (int k = 0; k < 4; k++) {
                float[] mp = BBModel.toModel(q[k][0], q[k][1], q[k][2]);
                int col = tint;
                if (g == Glow.RAINBOW) col = a(hsv(t * 0.01F + mp[0] * 0.025F + mp[1] * 0.015F, 0.5F, 1.0F), 0.95F);
                Geo.v(vc, p, mp[0], mp[1], mp[2], tuv[k][0], tuv[k][1], col, light, N[f][0], N[f][1], N[f][2]);
            }
        }
        if (turned) s.popPose();
    }

    /** Esquinas de una cara en coordenadas de Blockbench: arriba-izq, abajo-izq, abajo-der, arriba-der de su UV. */
    static float[][] corners(int f, float[] a, float[] b) {
        return switch (f) {
            case 0 -> new float[][]{{b[0], b[1], a[2]}, {b[0], a[1], a[2]}, {a[0], a[1], a[2]}, {a[0], b[1], a[2]}};
            case 1 -> new float[][]{{a[0], b[1], b[2]}, {a[0], a[1], b[2]}, {b[0], a[1], b[2]}, {b[0], b[1], b[2]}};
            case 2 -> new float[][]{{b[0], b[1], b[2]}, {b[0], a[1], b[2]}, {b[0], a[1], a[2]}, {b[0], b[1], a[2]}};
            case 3 -> new float[][]{{a[0], b[1], a[2]}, {a[0], a[1], a[2]}, {a[0], a[1], b[2]}, {a[0], b[1], b[2]}};
            case 4 -> new float[][]{{a[0], b[1], a[2]}, {a[0], b[1], b[2]}, {b[0], b[1], b[2]}, {b[0], b[1], a[2]}};
            default -> new float[][]{{a[0], a[1], b[2]}, {a[0], a[1], a[2]}, {b[0], a[1], a[2]}, {b[0], a[1], b[2]}};
        };
    }

    private static int tint(Glow g, float t) {
        return switch (g) {
            case GOLD -> a(0xFFFFFF, 0.8F + 0.2F * pulse(t, 0.12F, 0));
            case PULSE -> a(0xFFFFFF, 0.55F + 0.45F * pulse(t, 0.09F, 0));
            case FLICKER -> {
                float f = rnd((int) (t * 0.5F)) > 0.55F ? 1.0F : 0.45F + 0.2F * pulse(t, 0.6F, 0);
                yield a(0xFFFFFF, f);
            }
            case RAINBOW -> -1;
        };
    }
}
