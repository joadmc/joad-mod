package com.joad.client.economy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.*;

/**
 * Misiones: la única forma de ganar monedas. Cuanto más difícil, mayor la recompensa.
 * Al reclamar una misión su progreso vuelve a cero y se puede repetir.
 */
public final class MissionManager {
    private MissionManager() {}

    private static final Logger LOGGER = LoggerFactory.getLogger("joad-missions");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum Stat { WALK, SWIM, JUMP, MINE, KILL, KILL_HOSTILE, PLAY_MIN }

    public enum Difficulty {
        EASY("Fácil", 0x3BD16F), NORMAL("Normal", 0x4FA8FF), HARD("Difícil", 0xB25CFF),
        EXTREME("Extremo", 0xFFAA00), LEGENDARY("Legendario", 0xFF3B4E);

        public final String label;
        public final int color;

        Difficulty(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    public record Mission(String id, String title, Stat stat, int goal, Difficulty diff, int reward) {}

    public static final List<Mission> ALL = List.of(
        // Fácil
        new Mission("walk_1", "Camina 500 bloques", Stat.WALK, 500, Difficulty.EASY, 150),
        new Mission("jump_1", "Salta 100 veces", Stat.JUMP, 100, Difficulty.EASY, 100),
        new Mission("mine_1", "Rompe 64 bloques", Stat.MINE, 64, Difficulty.EASY, 200),
        new Mission("play_1", "Juega 15 minutos", Stat.PLAY_MIN, 15, Difficulty.EASY, 150),
        new Mission("kill_1", "Derrota 5 criaturas", Stat.KILL, 5, Difficulty.EASY, 250),
        // Normal
        new Mission("walk_2", "Camina 3,000 bloques", Stat.WALK, 3000, Difficulty.NORMAL, 600),
        new Mission("swim_2", "Nada 300 bloques", Stat.SWIM, 300, Difficulty.NORMAL, 600),
        new Mission("mine_2", "Rompe 500 bloques", Stat.MINE, 500, Difficulty.NORMAL, 700),
        new Mission("kill_2", "Derrota 25 monstruos", Stat.KILL_HOSTILE, 25, Difficulty.NORMAL, 900),
        new Mission("play_2", "Juega 1 hora", Stat.PLAY_MIN, 60, Difficulty.NORMAL, 800),
        // Difícil
        new Mission("walk_3", "Camina 15,000 bloques", Stat.WALK, 15000, Difficulty.HARD, 2000),
        new Mission("mine_3", "Rompe 2,500 bloques", Stat.MINE, 2500, Difficulty.HARD, 2500),
        new Mission("kill_3", "Derrota 150 monstruos", Stat.KILL_HOSTILE, 150, Difficulty.HARD, 3000),
        new Mission("jump_3", "Salta 2,000 veces", Stat.JUMP, 2000, Difficulty.HARD, 2000),
        // Extremo
        new Mission("mine_4", "Rompe 10,000 bloques", Stat.MINE, 10000, Difficulty.EXTREME, 6000),
        new Mission("kill_4", "Derrota 600 monstruos", Stat.KILL_HOSTILE, 600, Difficulty.EXTREME, 8000),
        new Mission("swim_4", "Nada 5,000 bloques", Stat.SWIM, 5000, Difficulty.EXTREME, 6000),
        new Mission("play_4", "Juega 8 horas", Stat.PLAY_MIN, 480, Difficulty.EXTREME, 7000),
        // Legendario
        new Mission("walk_5", "Camina 100,000 bloques", Stat.WALK, 100000, Difficulty.LEGENDARY, 20000),
        new Mission("mine_5", "Rompe 50,000 bloques", Stat.MINE, 50000, Difficulty.LEGENDARY, 20000),
        new Mission("kill_5", "Derrota 2,500 monstruos", Stat.KILL_HOSTILE, 2500, Difficulty.LEGENDARY, 25000)
    );

    private static final Map<String, Long> progress = new HashMap<>();
    private static final Map<String, Integer> completions = new HashMap<>();
    private static boolean loaded = false, dirty = false;
    private static int saveTimer = 0, playTicks = 0;

    // seguimiento de movimiento y combate
    private static double lastX, lastZ, walkAcc, swimAcc;
    private static boolean hasLast = false, wasOnGround = true;
    private static final Map<LivingEntity, Long> attacked = new WeakHashMap<>();

    // ------------------------------------------------------------ consulta
    public static long getProgress(Mission m) {
        ensureLoaded();
        return Math.min(m.goal(), progress.getOrDefault(m.id(), 0L));
    }

    public static boolean isComplete(Mission m) {
        return getProgress(m) >= m.goal();
    }

    public static int getCompletions(Mission m) {
        ensureLoaded();
        return completions.getOrDefault(m.id(), 0);
    }

    public static int claimableCount() {
        int n = 0;
        for (Mission m : ALL) if (isComplete(m)) n++;
        return n;
    }

    /** Reclama la recompensa. Devuelve las monedas recibidas (0 si no está completa o si ya tienes el máximo). */
    public static int claim(Mission m) {
        if (!isComplete(m) || CoinManager.isFull()) return 0;
        int got = CoinManager.addCoins(m.reward(), "mission:" + m.id());
        progress.put(m.id(), 0L);
        completions.merge(m.id(), 1, Integer::sum);
        save();
        return got;
    }

    // ------------------------------------------------------------ progreso
    public static void add(Stat stat, long amount) {
        if (amount <= 0) return;
        ensureLoaded();
        for (Mission m : ALL) {
            if (m.stat() != stat) continue;
            long before = progress.getOrDefault(m.id(), 0L);
            if (before >= m.goal()) continue;
            long now = Math.min(m.goal(), before + amount);
            progress.put(m.id(), now);
            dirty = true;
            if (now >= m.goal()) announce(m);
        }
    }

    private static void announce(Mission m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("§6§l[Joad] §a¡Misión completada! §f" + m.title()
                + " §7· §e+" + String.format("%,d", m.reward()) + " §7(reclámala en §fJ → Misiones§7)"), false);
        }
    }

    public static void onAttack(LivingEntity target) {
        attacked.put(target, System.currentTimeMillis());
    }

    public static void onBlockBroken() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && counts(mc.player)) add(Stat.MINE, 1);
    }

    private static boolean counts(LocalPlayer p) {
        return !p.isCreative() && !p.isSpectator();
    }

    public static void onClientTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            hasLast = false;
            attacked.clear();
            return;
        }
        if (mc.isPaused()) return;
        ensureLoaded();
        boolean ok = counts(p);

        // tiempo jugado
        if (ok && ++playTicks >= 1200) {
            playTicks = 0;
            add(Stat.PLAY_MIN, 1);
        }

        // distancia caminada / nadada
        double x = p.getX(), z = p.getZ();
        if (hasLast && ok && !p.isPassenger() && !p.isFallFlying()) {
            double dx = x - lastX, dz = z - lastZ;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d < 2.0) { // ignora teletransportes
                if (p.isInWater()) swimAcc += d;
                else if (p.onGround()) walkAcc += d;
            }
        }
        lastX = x;
        lastZ = z;
        hasLast = true;
        if (walkAcc >= 1.0) { add(Stat.WALK, (long) walkAcc); walkAcc -= (long) walkAcc; }
        if (swimAcc >= 1.0) { add(Stat.SWIM, (long) swimAcc); swimAcc -= (long) swimAcc; }

        // saltos
        boolean ground = p.onGround();
        if (ok && wasOnGround && !ground && !p.isInWater() && p.getDeltaMovement().y > 0.2) add(Stat.JUMP, 1);
        wasOnGround = ground;

        // criaturas derrotadas (golpeadas por ti hace menos de 5 s)
        if (!attacked.isEmpty()) {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<LivingEntity, Long>> it = attacked.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<LivingEntity, Long> e = it.next();
                LivingEntity le = e.getKey();
                if (le.isDeadOrDying()) {
                    if (ok) {
                        add(Stat.KILL, 1);
                        if (le instanceof Enemy) add(Stat.KILL_HOSTILE, 1);
                    }
                    it.remove();
                } else if (now - e.getValue() > 5000L || le.isRemoved()) {
                    it.remove();
                }
            }
        }

        if (dirty && ++saveTimer >= 200) save();
    }

    // ------------------------------------------------------------ guardado
    private static File file() {
        try {
            return FabricLoader.getInstance().getConfigDir().resolve("joad_missions.json").toFile();
        } catch (Throwable t) {
            return new File("config/joad_missions.json");
        }
    }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        File f = file();
        if (!f.exists()) return;
        try (FileReader r = new FileReader(f)) {
            JsonObject json = JsonParser.parseReader(r).getAsJsonObject();
            JsonObject pr = json.has("progress") ? json.getAsJsonObject("progress") : new JsonObject();
            JsonObject co = json.has("completions") ? json.getAsJsonObject("completions") : new JsonObject();
            for (Mission m : ALL) {
                if (pr.has(m.id())) progress.put(m.id(), pr.get(m.id()).getAsLong());
                if (co.has(m.id())) completions.put(m.id(), co.get(m.id()).getAsInt());
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar joad_missions.json", e);
        }
    }

    public static void save() {
        dirty = false;
        saveTimer = 0;
        File f = file();
        try {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            JsonObject json = new JsonObject();
            JsonObject pr = new JsonObject(), co = new JsonObject();
            for (Map.Entry<String, Long> e : progress.entrySet()) pr.addProperty(e.getKey(), e.getValue());
            for (Map.Entry<String, Integer> e : completions.entrySet()) co.addProperty(e.getKey(), e.getValue());
            json.add("progress", pr);
            json.add("completions", co);
            try (FileWriter w = new FileWriter(f)) {
                GSON.toJson(json, w);
            }
        } catch (Exception e) {
            LOGGER.error("Error al guardar joad_missions.json", e);
        }
    }
}
