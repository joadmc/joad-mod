package com.joad.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.joad.client.render.Models.*;

/**
 * Alas divinas y exclusivas en HD: textura pintada a mano (64x64) con grosor por píxel,
 * articuladas en dos partes (brazo y mano) que aletean como ola, y una capa de brillo
 * propia que se ilumina en la oscuridad (dorada, morada o arcoíris).
 */
public final class DivineWings {
    private DivineWings() {}

    /** Ancho de cada ala en píxeles del modelo y fila de la textura donde se une a la espalda. */
    private static final float SPAN = 22.0F;
    private static final int ROOT_ROW = 39;
    /** Columna de la textura donde se dobla el ala (muñeca). */
    private static final float HINGE = 0.42F;
    private static final float TH = 0.42F;

    enum Glow { GOLD, RAINBOW, PULSE, FLICKER }

    /** Un par de alas: inclinación hacia arriba (grados), altura, escala y cuánto aletea. */
    record Pair(float tilt, float y, float scale, float flap) {}

    record Def(String tex, Glow glow, Pair... pairs) {}

    private static final Pair ONE = new Pair(0.0F, 0.0F, 1.0F, 1.0F);

    private static final Map<String, Def> DEFS = Map.ofEntries(
        Map.entry("wings_seraph", new Def("seraph", Glow.PULSE,
            new Pair(28.0F, -1.5F, 0.82F, 0.8F), new Pair(2.0F, 0.0F, 1.0F, 1.0F), new Pair(-34.0F, 2.5F, 0.72F, 0.7F))),
        Map.entry("wings_archangel", new Def("archangel", Glow.RAINBOW,
            new Pair(12.0F, -0.5F, 1.05F, 1.0F), new Pair(-26.0F, 2.5F, 0.8F, 0.8F))),
        Map.entry("wings_holy_light", new Def("holy_light", Glow.RAINBOW,
            new Pair(10.0F, -0.5F, 1.0F, 1.0F), new Pair(-30.0F, 2.5F, 0.78F, 0.8F))),
        Map.entry("wings_rainbow_seraph", new Def("rainbow_seraph", Glow.RAINBOW,
            new Pair(14.0F, -0.5F, 1.0F, 1.0F), new Pair(-28.0F, 2.5F, 0.78F, 0.8F))),
        Map.entry("wings_champion", new Def("champion", Glow.PULSE, new Pair(12.0F, 0.0F, 1.0F, 1.0F))),
        Map.entry("wings_arcane_king", new Def("arcane_king", Glow.PULSE, new Pair(12.0F, 0.0F, 1.05F, 1.0F))),
        Map.entry("wings_thunder_god", new Def("thunder_god", Glow.FLICKER, new Pair(12.0F, -0.5F, 1.2F, 0.9F))),
        Map.entry("wings_dragon_divine", new Def("dragon_divine", Glow.RAINBOW, new Pair(4.0F, 0.0F, 1.05F, 1.0F))),
        Map.entry("wings_void_dragon_divine", new Def("void_dragon_divine", Glow.RAINBOW, new Pair(4.0F, 0.0F, 1.05F, 1.0F))),
        Map.entry("wings_dragon_emperor", new Def("dragon_emperor", Glow.GOLD, new Pair(4.0F, 0.0F, 1.1F, 1.0F))),
        Map.entry("wings_cosmic", new Def("cosmic", Glow.RAINBOW, new Pair(0.0F, 0.0F, 0.95F, 0.8F))),
        Map.entry("wings_celestial", new Def("celestial", Glow.RAINBOW, new Pair(0.0F, 0.0F, 0.95F, 0.7F))),
        Map.entry("wings_solar", new Def("solar", Glow.GOLD, new Pair(0.0F, -0.5F, 1.0F, 0.6F))),
        Map.entry("wings_galaxy_rift", new Def("galaxy_rift", Glow.RAINBOW, new Pair(4.0F, 0.0F, 1.08F, 0.9F)))
    );

    public static boolean has(String id) { return DEFS.containsKey(id); }

    // ------------------------------------------------------------ textura y bordes
    /** Píxeles opacos y los bordes que hay que extruir, separados en brazo (0) y mano (1). */
    private record Tex(int w, int h, int hinge, int[][] edges) {}

    private static final Map<String, Tex> TEX = new ConcurrentHashMap<>();
    private static final Tex NONE = new Tex(0, 0, 0, new int[][]{new int[0], new int[0]});

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/wings_hd/" + name + ".png");
    }

    private static Tex tex(String name) {
        return TEX.computeIfAbsent(name, k -> {
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(id(k));
                 NativeImage img = NativeImage.read(in)) {
                int w = img.getWidth(), h = img.getHeight(), hinge = Math.round(w * HINGE);
                boolean[][] m = new boolean[h][w];
                for (int y = 0; y < h; y++)
                    for (int x = 0; x < w; x++)
                        m[y][x] = ((img.getPixel(x, y) >>> 24) & 0xFF) > 16;
                List<int[]> e0 = new ArrayList<>(), e1 = new ArrayList<>();
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        if (!m[y][x]) continue;
                        int lo = x < hinge ? 0 : hinge, hi = x < hinge ? hinge - 1 : w - 1;
                        List<int[]> out = x < hinge ? e0 : e1;
                        // dirección: 0 -x, 1 +x, 2 -y, 3 +y
                        if (x == lo || !m[y][x - 1]) out.add(new int[]{x, y, 0});
                        if (x == hi || !m[y][x + 1]) out.add(new int[]{x, y, 1});
                        if (y == 0 || !m[y - 1][x]) out.add(new int[]{x, y, 2});
                        if (y == h - 1 || !m[y + 1][x]) out.add(new int[]{x, y, 3});
                    }
                }
                return new Tex(w, h, hinge, new int[][]{flat(e0), flat(e1)});
            } catch (Exception ex) {
                return NONE;
            }
        });
    }

    private static int[] flat(List<int[]> l) {
        int[] r = new int[l.size() * 3];
        for (int i = 0; i < l.size(); i++) System.arraycopy(l.get(i), 0, r, i * 3, 3);
        return r;
    }

    private static boolean hasGlow(String name) {
        return Minecraft.getInstance().getResourceManager().getResource(id(name + "_glow")).isPresent();
    }

    private static final Map<String, Boolean> GLOW = new ConcurrentHashMap<>();

    // ------------------------------------------------------------------- dibujo
    /** La pose ya está en la raíz de las alas (espalda, 1/16 de bloque). */
    public static void submit(String wingId, PoseStack ps, SubmitNodeCollector c, int light, Models.Ctx ctx) {
        Def def = DEFS.get(wingId);
        if (def == null) return;
        Tex tx = tex(def.tex());
        if (tx.w() == 0) return;
        boolean glow = GLOW.computeIfAbsent(def.tex(), DivineWings::hasGlow);
        Identifier base = id(def.tex()), glowTex = id(def.tex() + "_glow");
        float t = ctx.t();
        boolean air = ctx.air();
        float move = ctx.move();
        float speed = air ? 0.42F : 0.085F + move * 0.18F;
        float amp = air ? 20.0F : 6.0F + move * 10.0F;
        float open = air ? 6.0F : 16.0F + move * 8.0F;
        int tint = tint(def.glow(), t);

        for (int pi = 0; pi < def.pairs().length; pi++) {
            Pair pr = def.pairs()[pi];
            float wave = Mth.sin(t * speed + pi * 0.7F);
            float angle = open + wave * amp * pr.flap();
            // la mano va un poco atrasada: el ala se dobla como una ola
            float fold = 6.0F + Mth.sin(t * speed + pi * 0.7F - 0.9F) * amp * 0.55F * pr.flap();
            for (int side = -1; side <= 1; side += 2) {
                final int sd = side;
                ps.pushPose();
                ps.translate(sd * 1.0F, pr.y(), pi * 0.35F);
                ps.mulPose(Axis.ZP.rotationDegrees(-sd * pr.tilt()));
                ps.scale(pr.scale(), pr.scale(), pr.scale());
                ps.mulPose(Axis.YP.rotationDegrees(-sd * angle));
                final float px = SPAN / tx.w();
                final float hx = tx.hinge() * px;
                // brazo
                c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(base), (p, vc) -> segment(vc, p, light, sd, tx, 0, 0.0F, -1));
                if (glow) c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(glowTex), (p, vc) -> glowFace(vc, p, sd, tx, 0, 0.0F, def.glow(), t, tint));
                // mano
                ps.translate(sd * hx, 0.0F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(-sd * fold));
                c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(base), (p, vc) -> segment(vc, p, light, sd, tx, 1, hx, -1));
                if (glow) c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(glowTex), (p, vc) -> glowFace(vc, p, sd, tx, 1, hx, def.glow(), t, tint));
                ps.popPose();
            }
        }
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

    /** Caras delantera y trasera con la textura, más los bordes de cada píxel opaco. */
    private static void segment(VertexConsumer vc, PoseStack.Pose p, int light, int sd, Tex tx, int part, float shift, int col) {
        float px = SPAN / tx.w();
        float yOff = -ROOT_ROW * px;
        int i0 = part == 0 ? 0 : tx.hinge(), i1 = part == 0 ? tx.hinge() : tx.w();
        float x0 = sd * (i0 * px - shift), x1 = sd * (i1 * px - shift);
        float y0 = yOff, y1 = yOff + tx.h() * px;
        float u0 = (float) i0 / tx.w(), u1 = (float) i1 / tx.w();
        Geo.quad(vc, p, x0, y0, -TH, x0, y1, -TH, x1, y1, -TH, x1, y0, -TH, u0, 0, u1, 1, col, light, 0, 0, -1);
        Geo.quad(vc, p, x0, y0, TH, x0, y1, TH, x1, y1, TH, x1, y0, TH, u0, 0, u1, 1, col, light, 0, 0, 1);
        int[] e = tx.edges()[part];
        for (int k = 0; k < e.length; k += 3) {
            int i = e[k], j = e[k + 1], d = e[k + 2];
            float u = (i + 0.5F) / tx.w(), v = (j + 0.5F) / tx.h();
            float xa = sd * (i * px - shift), xb = sd * ((i + 1) * px - shift);
            float ya = yOff + j * px, yb = yOff + (j + 1) * px;
            switch (d) {
                case 0 -> Geo.quad(vc, p, xa, ya, -TH, xa, yb, -TH, xa, yb, TH, xa, ya, TH, u, v, u, v, col, light, -sd, 0, 0);
                case 1 -> Geo.quad(vc, p, xb, ya, -TH, xb, yb, -TH, xb, yb, TH, xb, ya, TH, u, v, u, v, col, light, sd, 0, 0);
                case 2 -> Geo.quad(vc, p, xa, ya, -TH, xb, ya, -TH, xb, ya, TH, xa, ya, TH, u, v, u, v, col, light, 0, -1, 0);
                default -> Geo.quad(vc, p, xa, yb, -TH, xb, yb, -TH, xb, yb, TH, xa, yb, TH, u, v, u, v, col, light, 0, 1, 0);
            }
        }
    }

    /** Capa de brillo encima de las dos caras; en arcoíris cada esquina tiene otro color y va cambiando. */
    private static void glowFace(VertexConsumer vc, PoseStack.Pose p, int sd, Tex tx, int part, float shift, Glow g, float t, int tint) {
        float px = SPAN / tx.w();
        float yOff = -ROOT_ROW * px;
        int i0 = part == 0 ? 0 : tx.hinge(), i1 = part == 0 ? tx.hinge() : tx.w();
        float x0 = sd * (i0 * px - shift), x1 = sd * (i1 * px - shift);
        float y0 = yOff, y1 = yOff + tx.h() * px;
        float u0 = (float) i0 / tx.w(), u1 = (float) i1 / tx.w();
        int full = Geo.FULL_BRIGHT;
        for (int f = -1; f <= 1; f += 2) {
            float z = f * (TH + 0.03F);
            int ca, cb, cc, cd;
            if (g == Glow.RAINBOW) {
                float h = t * 0.01F;
                ca = a(hsv(h + u0 * 0.6F, 0.55F, 1.0F), 0.95F);
                cb = a(hsv(h + u0 * 0.6F + 0.25F, 0.55F, 1.0F), 0.95F);
                cc = a(hsv(h + u1 * 0.6F + 0.25F, 0.55F, 1.0F), 0.95F);
                cd = a(hsv(h + u1 * 0.6F, 0.55F, 1.0F), 0.95F);
            } else {
                ca = cb = cc = cd = tint;
            }
            Geo.v(vc, p, x0, y0, z, u0, 0, ca, full, 0, 0, f);
            Geo.v(vc, p, x0, y1, z, u0, 1, cb, full, 0, 0, f);
            Geo.v(vc, p, x1, y1, z, u1, 1, cc, full, 0, 0, f);
            Geo.v(vc, p, x1, y0, z, u1, 0, cd, full, 0, 0, f);
        }
    }

    // ---------------------------------------------------- piezas 3D adicionales
    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    /** Halos, soles, anillos y runas que acompañan a cada ala; null si no lleva. */
    public static Models.Part extra(String id) {
        return switch (id) {
            case "wings_seraph" -> (m, vc, glow, l, c) -> halo(m, vc, glow, l, c.t(), 0xFFE27A, 0xE8B020);
            case "wings_champion" -> (m, vc, glow, l, c) -> laurel(m, vc, glow, l, c.t());
            case "wings_holy_light" -> (m, vc, glow, l, c) -> lightRing(m, vc, glow, l, c.t());
            case "wings_rainbow_seraph" -> (m, vc, glow, l, c) -> runes(m, vc, glow, l, c.t(), true);
            case "wings_arcane_king" -> (m, vc, glow, l, c) -> runes(m, vc, glow, l, c.t(), false);
            case "wings_solar" -> (m, vc, glow, l, c) -> sun(m, vc, glow, l, c.t());
            case "wings_galaxy_rift" -> (m, vc, glow, l, c) -> planet(m, vc, glow, l, c.t());
            case "wings_dragon_emperor" -> (m, vc, glow, l, c) -> coins(m, vc, glow, l, c.t());
            case "wings_thunder_god" -> (m, vc, glow, l, c) -> sparks(m, vc, glow, l, c.t());
            case "wings_celestial", "wings_cosmic" -> (m, vc, glow, l, c) -> crystals(m, vc, glow, l, c.t(), id.equals("wings_cosmic"));
            case "wings_archangel" -> (m, vc, glow, l, c) -> halo(m, vc, glow, l, c.t(), 0xFFFFFF, 0xF2C04A);
            default -> null;
        };
    }

    /** Aro de luz sobre la cabeza, con un pequeño balanceo. */
    private static void halo(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, int light, int metal) {
        m.pushPose();
        m.translate(0.0F, -14.0F + Mth.sin(t * 0.08F) * 0.4F, -2.4F);
        m.mulPose(Axis.XP.rotationDegrees(12.0F));
        if (glow) {
            ring(m, vc, 3.0F, 4.1F, a(light, 0.6F + 0.35F * pulse(t, 0.1F, 0)), l);
            ring(m, vc, 4.1F, 4.8F, a(light, 0.18F), l);
        } else {
            for (int k = 0; k < 16; k++) {
                float an = k * Mth.TWO_PI / 16;
                cube(m, vc, Mth.cos(an) * 3.5F, 0.0F, Mth.sin(an) * 3.5F, 0.32F, o(metal), l);
            }
        }
        m.popPose();
    }

    /** Corona de laurel dorado flotando sobre la cabeza. */
    private static void laurel(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        m.pushPose();
        m.translate(0.0F, -13.5F + Mth.sin(t * 0.07F) * 0.3F, -2.4F);
        m.mulPose(Axis.YP.rotationDegrees(t * 0.6F));
        for (int k = 0; k < 14; k++) {
            if (k == 0 || k == 7) continue; // huecos delante y detrás, como una corona de laurel
            float an = k * Mth.TWO_PI / 14;
            m.pushPose();
            m.translate(Mth.cos(an) * 3.8F, 0.0F, Mth.sin(an) * 3.8F);
            m.mulPose(Axis.YP.rotation(-an));
            m.mulPose(Axis.ZP.rotationDegrees(35.0F));
            if (glow) bx(m, vc, -0.7F, -0.25F, -0.15F, 0.7F, 0.25F, 0.15F, a(0xFFE27A, 0.35F + 0.25F * pulse(t, 0.1F, k)), l);
            else bx(m, vc, -0.8F, -0.35F, -0.2F, 0.8F, 0.35F, 0.2F, o(k % 2 == 0 ? 0xE8B020 : 0xF2D27A), l);
            m.popPose();
        }
        m.popPose();
    }

    /** Anillo de luz vertical detrás de la espalda que gira despacio. */
    private static void lightRing(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        if (!glow) return;
        m.pushPose();
        m.translate(0.0F, -3.0F, 0.6F);
        m.mulPose(Axis.XP.rotationDegrees(90.0F));
        m.mulPose(Axis.YP.rotationDegrees(t * 0.8F));
        ring(m, vc, 7.0F, 7.8F, a(hsv(t * 0.01F, 0.4F, 1.0F), 0.45F + 0.2F * pulse(t, 0.1F, 0)), l);
        ring(m, vc, 9.0F, 9.4F, a(hsv(t * 0.01F + 0.5F, 0.4F, 1.0F), 0.3F), l);
        m.popPose();
    }

    /** Runas que orbitan detrás de las alas. */
    private static void runes(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, boolean rainbow) {
        m.pushPose();
        m.translate(0.0F, -3.0F, 1.2F);
        for (int k = 0; k < 6; k++) {
            float an = t * 0.03F + k * Mth.TWO_PI / 6;
            m.pushPose();
            m.translate(Mth.cos(an) * 10.0F, Mth.sin(an) * 10.0F, 0.0F);
            m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F + k * 30));
            int col = rainbow ? hsv(t * 0.01F + k / 6.0F, 0.6F, 1.0F) : 0xC88CFF;
            if (glow) {
                bx(m, vc, -1.1F, -1.1F, -0.1F, 1.1F, 1.1F, 0.1F, a(col, 0.25F), l);
                bx(m, vc, -0.2F, -0.9F, -0.15F, 0.2F, 0.9F, 0.15F, a(col, 0.9F), l);
                bx(m, vc, -0.9F, -0.2F, -0.15F, 0.9F, 0.2F, 0.15F, a(col, 0.9F), l);
            } else {
                bx(m, vc, -1.2F, -1.2F, -0.08F, 1.2F, -0.9F, 0.08F, o(rainbow ? 0xFFF6DC : 0xE8C860), l);
                bx(m, vc, -1.2F, 0.9F, -0.08F, 1.2F, 1.2F, 0.08F, o(rainbow ? 0xFFF6DC : 0xE8C860), l);
            }
            m.popPose();
        }
        m.popPose();
    }

    /** Sol que gira entre las alas con rayos que laten. */
    private static void sun(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        m.pushPose();
        m.translate(0.0F, -4.5F, 2.0F);
        m.mulPose(Axis.ZP.rotationDegrees(t * 1.5F));
        if (glow) {
            ring(m, vc, 3.4F, 4.6F, a(0xFFD24A, 0.55F + 0.3F * pulse(t, 0.15F, 0)), l);
            for (int k = 0; k < 12; k++)
                ray(m, vc, 0, 0, k * 30.0F, 4.8F, 4.8F + 1.8F + 1.6F * pulse(t, 0.3F, k), 0.35F, 0.2F, a(0xFFF2A0, 0.85F), l);
        } else {
            bx(m, vc, -2.6F, -2.6F, -0.6F, 2.6F, 2.6F, 0.6F, o(0xF2A81E), l);
            m.mulPose(Axis.ZP.rotationDegrees(45.0F));
            bx(m, vc, -2.6F, -2.6F, -0.5F, 2.6F, 2.6F, 0.5F, o(0xFFD24A), l);
        }
        m.popPose();
    }

    /** Anillo planetario inclinado con un planeta pequeño dando vueltas. */
    private static void planet(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        m.pushPose();
        m.translate(0.0F, -2.0F, 3.0F);
        m.mulPose(Axis.XP.rotationDegrees(68.0F));
        m.mulPose(Axis.ZP.rotationDegrees(14.0F));
        if (glow) {
            ring(m, vc, 9.0F, 10.0F, a(hsv(t * 0.01F, 0.5F, 1.0F), 0.5F), l);
            ring(m, vc, 10.6F, 11.0F, a(hsv(t * 0.01F + 0.3F, 0.5F, 1.0F), 0.3F), l);
        }
        float an = t * 0.05F;
        m.translate(Mth.cos(an) * 9.5F, 0.0F, Mth.sin(an) * 9.5F);
        if (glow) cube(m, vc, 0, 0, 0, 1.3F, a(0xB48CFF, 0.35F), l);
        else cube(m, vc, 0, 0, 0, 1.0F, o(0x6A4ADC), l);
        m.popPose();
    }

    /** Monedas de oro con el símbolo ● que giran detrás del dragón. */
    private static void coins(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        for (int k = 0; k < 3; k++) {
            float an = t * 0.04F + k * Mth.TWO_PI / 3;
            m.pushPose();
            m.translate(Mth.cos(an) * 6.0F, -2.0F + Mth.sin(t * 0.06F + k) * 1.5F, 2.0F + Mth.sin(an) * 2.0F);
            m.mulPose(Axis.YP.rotationDegrees(t * 4.0F + k * 60));
            if (glow) bx(m, vc, -0.7F, -0.7F, -0.22F, 0.7F, 0.7F, 0.22F, a(0xFFF0A0, 0.8F), l);
            else {
                bx(m, vc, -1.4F, -1.0F, -0.2F, 1.4F, 1.0F, 0.2F, o(0xE8B020), l);
                bx(m, vc, -1.0F, -1.4F, -0.2F, 1.0F, 1.4F, 0.2F, o(0xE8B020), l);
            }
            m.popPose();
        }
    }

    /** Chispas eléctricas que saltan cerca de la espalda de vez en cuando. */
    private static void sparks(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        if (!glow) return;
        int beat = (int) (t * 0.25F);
        if (rnd(beat * 7) < 0.1F) return;
        for (int k = 0; k < 3; k++) {
            float bx0 = rnd(beat * 31 + k) * 9.0F, by0 = -6.0F + rnd(beat * 17 + k) * 5.0F;
            float x = bx0, y = by0;
            for (int s = 0; s < 4; s++) {
                float nx = x + rnd(beat * 13 + k * 5 + s) * 2.5F, ny = y + 1.6F;
                beam(m, vc, x, y, nx, ny, 0.14F, a(s % 2 == 0 ? 0xFFF6A0 : 0x8CE8FF, 0.9F), l);
                x = nx; y = ny;
            }
        }
    }

    /** Cristales o estrellas que flotan alrededor. */
    private static void crystals(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, boolean stars) {
        for (int k = 0; k < 5; k++) {
            float an = t * 0.025F + k * Mth.TWO_PI / 5;
            m.pushPose();
            m.translate(Mth.cos(an) * 11.0F, -3.0F + Mth.sin(an) * 7.0F + Mth.sin(t * 0.1F + k) * 0.6F, 2.0F);
            m.mulPose(Axis.ZP.rotationDegrees(45.0F));
            m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 40));
            float s = stars ? 0.35F + 0.25F * pulse(t, 0.2F, k) : 0.55F;
            int col = hsv(t * 0.01F + k / 5.0F, 0.45F, 1.0F);
            if (glow) cube(m, vc, 0, 0, 0, s * 1.6F, a(col, 0.4F), l);
            else cube(m, vc, 0, 0, 0, s, o(stars ? 0xFFFFFF : 0xDDEEFF), l);
            m.popPose();
        }
    }
}
