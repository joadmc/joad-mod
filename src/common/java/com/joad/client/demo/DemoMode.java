package com.joad.client.demo;

import com.joad.client.CosmeticsScreen;
import com.joad.client.CrateScreen;
import com.joad.client.MissionsScreen;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.client.cosmetics.TryOn;
import com.joad.client.economy.MissionManager;
import com.joad.client.emote.EmoteManager;
import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.cosmetics.Tr;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modo demo / pruebas automáticas (APAGADO por defecto).
 * Se enciende solo con -Djoad.autotest=true al arrancar (lo usa el Probador) o con /joad demo.
 * Pone cada cosmético en el jugador unos segundos (con el "probador", sin comprar ni guardar nada),
 * abre las pantallas, cambia el idioma, prueba el guardado y escribe un informe en joad-demo/.
 * Los tiempos de cada tramo van en el informe para que el Probador corte los clips de la grabación.
 */
public final class DemoMode {
    private static final Logger LOGGER = LoggerFactory.getLogger("joad-demo");

    private record Step(String kind, String id, String label, int ticks) {}
    private record Seg(String kind, String id, String label, long start, long end, String camera) {}
    private record Check(String name, boolean ok, String detail) {}

    private static boolean armed = Boolean.getBoolean("joad.autotest");
    private static final boolean QUIT_AT_END = Boolean.getBoolean("joad.autotest");
    private static boolean running = false;
    private static int waitTicks = 0;
    private static List<Step> steps = new ArrayList<>();
    private static int index = -1;
    private static int stepTick = 0;
    private static long stepStart = 0;
    private static float baseYaw = 0;
    private static final List<Seg> segs = new ArrayList<>();
    private static final List<Check> checks = new ArrayList<>();
    private static Path outDir;
    private static java.util.concurrent.CompletableFuture<?> pendingReload;
    private static long startedAt;
    private static final java.util.Map<CosmeticCategory, String> SAVED = new java.util.EnumMap<>(CosmeticCategory.class);

    private DemoMode() {}

    public static boolean isRunning() { return running; }

    /** /joad demo: arranca la demo en la partida actual (no cierra el juego al terminar). */
    public static void startFromCommand() { armed = true; waitTicks = 0; }

    public static void onClientTick(Minecraft mc) {
        try { tick(mc); } catch (Throwable t) {
            LOGGER.error("Joad demo: error", t);
            check("demo sin errores", false, String.valueOf(t));
            finish(mc);
        }
    }

    private static void tick(Minecraft mc) {
        if (!armed && !running) return;
        LocalPlayer p = mc.player;
        if (!running) {
            if (p == null || mc.level == null) return;
            if (++waitTicks < 100) return; // 5 s para que carguen los chunks
            begin(mc);
            return;
        }
        if (p == null) { check("seguir en el mundo", false, "el jugador desapareció"); finish(mc); return; }
        if (pendingReload != null && !pendingReload.isDone()) return; // esperando el cambio de idioma
        Step s = steps.get(index);
        stepTick++;
        animate(mc, p, s);
        during(mc, p, s);
        if (stepTick >= s.ticks()) next(mc);
    }

    private static void begin(Minecraft mc) {
        running = true;
        armed = false;
        startedAt = System.currentTimeMillis();
        segs.clear();
        checks.clear();
        outDir = com.joad.Platform.get().configDir().getParent().resolve("joad-demo");
        try { Files.createDirectories(outDir); } catch (Exception e) { LOGGER.warn("joad-demo", e); }
        backup();
        // Para que en los clips solo salga el cosmético de cada tramo: se quita lo equipado y se devuelve al terminar.
        SAVED.clear();
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (!c.isEquippable()) continue;
            String id = cfg.getEquipped(c);
            if (id != null && !"none".equals(id)) SAVED.put(c, id);
        }
        cfg.unequipAll();
        steps = buildSteps();
        LOGGER.info("[JoadDemo] START {} pasos", steps.size());
        mc.options.hideGui = true;
        baseYaw = mc.player.getYRot();
        mc.player.setXRot(0);
        index = -1;
        next(mc);
    }

    private static List<Step> buildSteps() {
        if (Boolean.getBoolean("joad.demo.showcase")) return showcaseSteps();
        int sec = Integer.getInteger("joad.demo.seconds", 6);
        int t = Math.max(2, sec) * 20;
        List<Step> l = new ArrayList<>();
        l.add(new Step("intro", "intro", "Inicio", 60)); // 3 s para que el Probador empiece a grabar
        List<CosmeticItem> items = new ArrayList<>();
        String only = System.getProperty("joad.demo.items", "").trim();
        String set = System.getProperty("joad.demo.set", "divinos").trim().toLowerCase(Locale.ROOT);
        if (!only.isEmpty()) {
            for (String id : only.split("[,;+ ]+")) { CosmeticItem it = CosmeticsRegistry.getItem(id.trim()); if (it != null) items.add(it); }
        } else {
            CosmeticItem star = CosmeticsRegistry.getItem("wings_royal_eclipse");
            if (star != null) items.add(star);
            for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
                if (it == star || it.getCategory() == CosmeticCategory.EMOTES) continue;
                boolean top = it.getRarity() == CosmeticRarity.DIVINE || it.getRarity() == CosmeticRarity.UNIQUE;
                if ("todo".equals(set) || "all".equals(set) || top) items.add(it);
            }
        }
        for (CosmeticItem it : items) l.add(new Step("cosmetic", it.getId(), it.getName(), t));
        int emotes = 0;
        for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(CosmeticCategory.EMOTES)) {
            if (emotes++ >= 4) break;
            l.add(new Step("emote", it.getId(), it.getName(), 80));
        }
        l.add(new Step("screen", "wardrobe", "Guardarropa", 80));
        l.add(new Step("screen", "crates", "Cajas", 80));
        l.add(new Step("screen", "missions", "Misiones", 80));
        //? >=1.19.3
        l.add(new Step("lang", "en_us", "English", 60));
        l.add(new Step("screen", "wardrobe", "Wardrobe (EN)", 60));
        l.add(new Step("lang", "es_es", "Español", 60));
        l.add(new Step("screen", "wardrobe", "Guardarropa (ES)", 60));
        //? end
        l.add(new Step("save", "save", "Guardado", 20));
        return l;
    }

    /** Tramos largos (8–15 s) pensados para Shorts. */
    private static List<Step> showcaseSteps() {
        List<Step> l = new ArrayList<>();
        l.add(new Step("intro", "intro", "Inicio", 60));
        l.add(new Step("fly", "wings_royal_eclipse", "Royal Eclipse", 280));
        l.add(new Step("try", "wardrobe", "Guardarropa: probarse cosméticos", 260));
        l.add(new Step("crate", "DIVINE", "Abrir una Caja Divina", 280));
        l.add(new Step("mission", "walk_1", "Misión y monedas", 260));
        l.add(new Step("emote", "emote_spin", "Emote", 200));
        l.add(new Step("cosmetic", "aura_divine_dragon", "Aura Divine Dragon", 220));
        l.add(new Step("cosmetic", "pet_divine_dragon", "Mascota Divine Baby Dragon", 220));
        l.add(new Step("save", "save", "Guardado", 20));
        return l;
    }

    private static final String[] TRY = {"wings_seraph", "cape_joad_king", "hat_arcane_crown", "aura_divine", "pet_angel_divine", "wings_royal_eclipse"};

    /** Lo que pasa durante un tramo del modo showcase. */
    private static void during(Minecraft mc, LocalPlayer p, Step s) {
        switch (s.kind()) {
            case "try" -> {
                if (stepTick % 40 == 20) {
                    CosmeticItem it = CosmeticsRegistry.getItem(TRY[(stepTick / 40) % TRY.length]);
                    if (it != null) { TryOn.clear(); TryOn.set(it.getCategory(), it.getId()); }
                }
            }
            case "crate" -> {
                if (stepTick == 40 && com.joad.client.compat.Mc.screen() instanceof CrateScreen cs) {
                    try {
                        java.lang.reflect.Method m = CrateScreen.class.getDeclaredMethod("open", com.joad.crate.CrateType.class);
                        m.setAccessible(true);
                        m.invoke(cs, com.joad.crate.CrateType.valueOf(s.id()));
                        check("abre una caja: " + s.id(), true, "");
                    } catch (Throwable t) { check("abre una caja: " + s.id(), false, String.valueOf(t)); }
                }
            }
            case "mission" -> {
                if (stepTick == 1) mc.options.keyUp.setDown(true);
                if (stepTick == 70) {
                    mc.options.keyUp.setDown(false);
                    com.joad.client.economy.MissionManager.add(com.joad.economy.Missions.Stat.WALK, 500);
                }
                if (stepTick == 130) com.joad.client.compat.Mc.setScreen(new MissionsScreen(null));
                if (stepTick == 180) {
                    for (var m : com.joad.client.economy.MissionManager.ALL) {
                        if (!m.id().equals(s.id())) continue;
                        long before = com.joad.client.economy.CoinManager.getCoins();
                        com.joad.client.economy.MissionManager.claim(m);
                        check("misión cobrada: " + s.id(), com.joad.client.economy.CoinManager.getCoins() > before, "+" + m.reward());
                    }
                }
            }
            case "emote" -> { if (!EmoteManager.isPlaying()) EmoteManager.play(s.id(), false); }
            default -> { }
        }
    }

    private static void next(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (index >= 0) {
            Step s = steps.get(index);
            segs.add(new Seg(s.kind(), s.id(), s.label(), stepStart, now, camFor(s)));
            end(mc, s);
            writeReport(false);
        }
        index++;
        stepTick = 0;
        stepStart = System.currentTimeMillis();
        if (index >= steps.size()) { finish(mc); return; }
        start(mc, steps.get(index));
    }

    private static String camFor(Step s) {
        if ("fly".equals(s.kind())) return "back";
        if (!"cosmetic".equals(s.kind())) return "front";
        CosmeticItem it = CosmeticsRegistry.getItem(s.id());
        if (it == null) return "front";
        return it.getCategory() == CosmeticCategory.WINGS || it.getCategory() == CosmeticCategory.CAPES ? "back" : "front";
    }

    private static void start(Minecraft mc, Step s) {
        LOGGER.info("[JoadDemo] STEP {} {} {}", index, s.kind(), s.id());
        switch (s.kind()) {
            case "fly" -> {
                CosmeticItem it = CosmeticsRegistry.getItem(s.id());
                TryOn.clear();
                if (it != null) TryOn.set(it.getCategory(), it.getId());
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                check("se puede poner: " + s.id(), it != null, "");
            }
            case "try" -> {
                mc.options.hideGui = false;
                com.joad.client.compat.Mc.setScreen(new CosmeticsScreen());
            }
            case "crate" -> {
                mc.options.hideGui = false;
                com.joad.client.economy.CoinManager.addCoins(20000, "demo");
                com.joad.client.compat.Mc.setScreen(new CrateScreen(null));
            }
            case "mission" -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            case "cosmetic" -> {
                com.joad.client.compat.Mc.setScreen(null);
                CosmeticItem it = CosmeticsRegistry.getItem(s.id());
                TryOn.clear();
                if (it != null) TryOn.set(it.getCategory(), it.getId());
                mc.options.setCameraType("back".equals(camFor(s)) ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
                check("se puede poner: " + s.id(), it != null && TryOn.isTrying(s.id()), it == null ? "no existe" : "");
            }
            case "emote" -> {
                TryOn.clear();
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                EmoteManager.play(s.id(), false);
                check("emote: " + s.id(), EmoteManager.isPlaying(), "");
            }
            case "screen" -> {
                mc.options.hideGui = false;
                net.minecraft.client.gui.screens.Screen sc = switch (s.id()) {
                    case "crates" -> new CrateScreen(null);
                    case "missions" -> new MissionsScreen(null);
                    default -> new CosmeticsScreen();
                };
                com.joad.client.compat.Mc.setScreen(sc);
                check("abre la pantalla: " + s.label(), com.joad.client.compat.Mc.screen() == sc, "");
            }
            case "lang" -> {
                com.joad.client.compat.Mc.setScreen(null);
                //? >=1.19.3
                {
                    mc.options.languageCode = s.id();
                    mc.getLanguageManager().setSelected(s.id());
                    pendingReload = mc.reloadResourcePacks();
                }
                //? end
            }
            case "save" -> saveTest();
            default -> { }
        }
    }

    private static void end(Minecraft mc, Step s) {
        switch (s.kind()) {
            case "cosmetic" -> TryOn.clear();
            case "fly" -> { TryOn.clear(); mc.player.getAbilities().flying = false; }
            case "try", "crate" -> { TryOn.clear(); com.joad.client.compat.Mc.setScreen(null); mc.options.hideGui = true; }
            case "mission" -> { mc.options.keyUp.setDown(false); com.joad.client.compat.Mc.setScreen(null); mc.options.hideGui = true; }
            case "emote" -> EmoteManager.stop();
            case "screen" -> { com.joad.client.compat.Mc.setScreen(null); mc.options.hideGui = true; }
            case "lang" -> {
                String want = "en_us".equals(s.id()) ? "coins" : "monedas";
                String got = Tr.of("gui.joad.coins_word", "?");
                check("idioma " + s.id() + " (gui.joad.coins_word)", want.equalsIgnoreCase(got), "sale: " + got);
                String back = Tr.of("gui.joad.back", "?");
                check("idioma " + s.id() + " (gui.joad.back)", back.contains("en_us".equals(s.id()) ? "Back" : "Volver"), "sale: " + back);
            }
            default -> { }
        }
    }

    /** Cuerpo y cabeza giran despacio (la cámara queda quieta), así se ve el cosmético desde varios lados. */
    private static void animate(Minecraft mc, LocalPlayer p, Step s) {
        if ("screen".equals(s.kind()) || "lang".equals(s.kind()) || "try".equals(s.kind()) || "crate".equals(s.kind())) return;
        if ("mission".equals(s.kind())) return;
        p.setYRot(baseYaw);
        p.setXRot(0);
        float f = (float) Math.sin(stepTick * 2.0 * Math.PI / Math.max(40, s.ticks())) * 50.0F;
        if ("fly".equals(s.kind())) {
            f = stepTick * 360.0F / Math.max(40, s.ticks() / 2);
            p.getAbilities().mayfly = true;
            boolean up = stepTick > s.ticks() / 2;
            p.getAbilities().flying = up;
            if (up && stepTick == s.ticks() / 2 + 1) p.setPos(p.getX(), p.getY() + 1.5, p.getZ());
            if (up) p.setDeltaMovement(0, 0, 0);
        }
        float body = baseYaw + f;
        p.yBodyRotO = p.yBodyRot;
        p.yBodyRot = body;
        p.yHeadRotO = p.yHeadRot;
        p.yHeadRot = body;
    }

    // ---- guardado ----

    private static Path cfg(String name) { return com.joad.Platform.get().configDir().resolve(name); }

    private static void backup() {
        for (String n : new String[]{"joad_cosmetics.json", "joad_missions.json"}) {
            Path f = cfg(n);
            try {
                if (Files.exists(f)) {
                    Files.copy(f, outDir.resolve(n + ".antes-de-la-demo"), StandardCopyOption.REPLACE_EXISTING);
                    check("copia de seguridad de " + n, true, "");
                }
            } catch (Exception e) { check("copia de seguridad de " + n, false, String.valueOf(e)); }
        }
    }

    private static void saveTest() {
        CosmeticsConfig c = CosmeticsConfig.getInstance();
        String id = "wings_royal_eclipse";
        boolean was = c.isFavorite(id);
        try {
            c.toggleFavorite(id);
            String a = Files.readString(cfg("joad_cosmetics.json"), StandardCharsets.UTF_8);
            new com.google.gson.Gson().fromJson(a, com.google.gson.JsonElement.class);
            check("guarda joad_cosmetics.json (JSON válido)", true, a.length() + " bytes");
            check("el favorito se guarda", a.contains(id) != was, "");
            c.toggleFavorite(id);
            String b = Files.readString(cfg("joad_cosmetics.json"), StandardCharsets.UTF_8);
            check("el favorito se quita al guardar", b.contains(id) == was || !b.contains("\"" + id + "\""), "");
        } catch (Exception e) { check("guardado de cosméticos", false, String.valueOf(e)); }
        try {
            MissionManager.save();
            Path m = cfg("joad_missions.json");
            if (Files.exists(m)) {
                new com.google.gson.Gson().fromJson(Files.readString(m, StandardCharsets.UTF_8), com.google.gson.JsonElement.class);
                check("guarda joad_missions.json (JSON válido)", true, "");
            } else check("guarda joad_missions.json", true, "aún no hay misiones que guardar");
        } catch (Exception e) { check("guardado de misiones", false, String.valueOf(e)); }
        try (var s = Files.list(com.joad.Platform.get().configDir())) {
            long tmp = s.filter(x -> x.getFileName().toString().startsWith("joad_") && x.getFileName().toString().endsWith(".tmp")).count();
            check("no quedan archivos .tmp", tmp == 0, tmp + "");
        } catch (Exception e) { check("no quedan archivos .tmp", false, String.valueOf(e)); }
    }

    // ---- informe ----

    private static void check(String name, boolean ok, String detail) {
        checks.add(new Check(name, ok, detail == null ? "" : detail));
        if (!ok) LOGGER.warn("[JoadDemo] FALLÓ: {} {}", name, detail);
    }

    private static void finish(Minecraft mc) {
        running = false;
        armed = false;
        TryOn.clear();
        try { EmoteManager.stop(); } catch (Throwable ignored) { }
        try {
            CosmeticsConfig cfg = CosmeticsConfig.getInstance();
            for (var e : SAVED.entrySet()) cfg.setEquipped(e.getKey(), e.getValue());
            boolean back = true;
            for (var e : SAVED.entrySet()) back &= e.getValue().equals(cfg.getEquipped(e.getKey()));
            check("devuelve lo que tenías equipado", back, SAVED.toString());
        } catch (Throwable t) { check("devuelve lo que tenías equipado", false, String.valueOf(t)); }
        mc.options.hideGui = false;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        writeReport(true);
        LOGGER.info("[JoadDemo] END");
        if (QUIT_AT_END) mc.stop();
        else if (mc.player != null) com.joad.client.compat.Mc.message(mc.player, Component.literal("§6[Joad] §fDemo: " + outDir.resolve("report.json")), false);
    }

    private static String q(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char ch : (s == null ? "" : s).toCharArray()) {
            if (ch == '"' || ch == '\\') b.append('\\').append(ch);
            else if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
            else b.append(ch);
        }
        return b.append('"').toString();
    }

    private static void writeReport(boolean done) {
        if (outDir == null) return;
        StringBuilder j = new StringBuilder("{\n");
        j.append("  \"mod_version\": ").append(q(System.getProperty("joad.demo.version", "3.7.0-probador"))).append(",\n");
        j.append("  \"done\": ").append(done).append(",\n");
        j.append("  \"started_ms\": ").append(startedAt).append(",\n");
        j.append("  \"segments\": [\n");
        for (int i = 0; i < segs.size(); i++) {
            Seg s = segs.get(i);
            j.append("    {\"kind\": ").append(q(s.kind())).append(", \"id\": ").append(q(s.id())).append(", \"label\": ").append(q(s.label()))
             .append(", \"start_ms\": ").append(s.start()).append(", \"end_ms\": ").append(s.end()).append(", \"camera\": ").append(q(s.camera())).append("}")
             .append(i < segs.size() - 1 ? ",\n" : "\n");
        }
        j.append("  ],\n  \"checks\": [\n");
        for (int i = 0; i < checks.size(); i++) {
            Check c = checks.get(i);
            j.append("    {\"name\": ").append(q(c.name())).append(", \"ok\": ").append(c.ok()).append(", \"detail\": ").append(q(c.detail())).append("}")
             .append(i < checks.size() - 1 ? ",\n" : "\n");
        }
        j.append("  ]\n}\n");
        try { Files.writeString(outDir.resolve("report.json"), j.toString(), StandardCharsets.UTF_8); }
        catch (Exception e) { LOGGER.warn("joad-demo report", e); }
    }
}
