package com.joad.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lector de proyectos de Blockbench (.bbmodel, formato Modded Entity): grupos (huesos) con pivote y
 * rotación, y cubos con UV por cara. Convierte las coordenadas de Blockbench (Y hacia arriba, pies en 0)
 * al espacio de las alas del mod (Y hacia abajo, raíz en la espalda: Blockbench 0, 21, 2).
 */
public final class BBModel {
    public static final float ROOT_Y = 21.0F, ROOT_Z = 2.0F;
    /** Orden de caras: north, south, east, west, up, down. */
    public static final String[] FACES = {"north", "south", "east", "west", "up", "down"};

    public final float texW, texH;
    public final List<Bone> roots;

    public static final class Cube {
        public final float[] from, to, origin, rot;
        /** uv[cara] = {u1, v1, u2, v2} en píxeles, o null si la cara no se dibuja. */
        public final float[][] uv;
        Cube(float[] from, float[] to, float[] origin, float[] rot, float[][] uv) {
            this.from = from; this.to = to; this.origin = origin; this.rot = rot; this.uv = uv;
        }
    }

    public static final class Bone {
        public final String name;
        public final float[] origin, rot;
        public final List<Cube> cubes = new ArrayList<>();
        public final List<Bone> children = new ArrayList<>();
        /** -1 izquierda, 1 derecha, 0 centro (según el nombre del grupo). */
        public final int side;
        /** Número de par (right2_arm -> 1). */
        public final int pair;
        Bone(String name, float[] origin, float[] rot) {
            this.name = name; this.origin = origin; this.rot = rot;
            this.side = name.startsWith("left") ? -1 : name.startsWith("right") ? 1 : 0;
            int p = 0;
            int us = name.indexOf('_');
            if (side != 0 && us > 0) {
                String n = name.substring(side < 0 ? 4 : 5, us);
                if (!n.isEmpty()) try { p = Integer.parseInt(n) - 1; } catch (NumberFormatException ignored) {}
            }
            this.pair = p;
        }
        public boolean is(String part) { return name.endsWith("_" + part) || name.contains("_" + part + "_"); }
    }

    private BBModel(float texW, float texH, List<Bone> roots) {
        this.texW = texW; this.texH = texH; this.roots = roots;
    }

    public static final BBModel EMPTY = new BBModel(16, 16, List.of());

    public int cubeCount() {
        int[] n = {0};
        for (Bone b : roots) count(b, n);
        return n[0];
    }

    private static void count(Bone b, int[] n) {
        n[0] += b.cubes.size();
        for (Bone c : b.children) count(c, n);
    }

    /** Pasa un punto de Blockbench al espacio del modelo del mod. */
    public static float[] toModel(float x, float y, float z) {
        return new float[]{x, ROOT_Y - y, z - ROOT_Z};
    }

    public static BBModel parse(Reader in) {
        JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
        JsonObject res = root.getAsJsonObject("resolution");
        float tw = res == null ? 16 : res.get("width").getAsFloat();
        float th = res == null ? 16 : res.get("height").getAsFloat();
        Map<String, Cube> cubes = new HashMap<>();
        for (JsonElement el : root.getAsJsonArray("elements")) {
            JsonObject e = el.getAsJsonObject();
            if (e.has("type") && !"cube".equals(e.get("type").getAsString())) continue;
            float[][] uv = new float[6][];
            JsonObject faces = e.getAsJsonObject("faces");
            for (int i = 0; i < 6; i++) {
                JsonObject f = faces.getAsJsonObject(FACES[i]);
                if (f == null || !f.has("texture") || f.get("texture").isJsonNull()) continue;
                uv[i] = vec(f.getAsJsonArray("uv"), 4);
            }
            cubes.put(e.get("uuid").getAsString(), new Cube(vec(e.getAsJsonArray("from"), 3), vec(e.getAsJsonArray("to"), 3),
                vec(e.getAsJsonArray("origin"), 3), e.has("rotation") ? vec(e.getAsJsonArray("rotation"), 3) : new float[3], uv));
        }
        List<Bone> roots = new ArrayList<>();
        Bone loose = new Bone("root", new float[3], new float[3]);
        for (JsonElement n : root.getAsJsonArray("outliner")) {
            if (n.isJsonObject()) roots.add(bone(n.getAsJsonObject(), cubes));
            else if (cubes.containsKey(n.getAsString())) loose.cubes.add(cubes.get(n.getAsString()));
        }
        if (!loose.cubes.isEmpty()) roots.add(loose);
        return new BBModel(tw, th, List.copyOf(roots));
    }

    private static Bone bone(JsonObject g, Map<String, Cube> cubes) {
        Bone b = new Bone(g.get("name").getAsString(), vec(g.getAsJsonArray("origin"), 3),
            g.has("rotation") ? vec(g.getAsJsonArray("rotation"), 3) : new float[3]);
        for (JsonElement ch : g.getAsJsonArray("children")) {
            if (ch.isJsonObject()) b.children.add(bone(ch.getAsJsonObject(), cubes));
            else {
                Cube c = cubes.get(ch.getAsString());
                if (c != null) b.cubes.add(c);
            }
        }
        return b;
    }

    private static float[] vec(JsonArray a, int n) {
        float[] r = new float[n];
        for (int i = 0; i < n && a != null && i < a.size(); i++) r[i] = a.get(i).getAsFloat();
        return r;
    }
}
