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
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.*;

/**
 * Misiones: la única forma de ganar monedas. Cuanto más difícil, mayor la recompensa (máximo 100,000 por misión).
 * Al reclamar una misión su progreso vuelve a cero y se puede repetir.
 */
public final class MissionManager {
    private MissionManager() {}

    private static final Logger LOGGER = LoggerFactory.getLogger("joad-missions");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum Stat {
        WALK, SPRINT, SNEAK, SWIM, FLY, RIDE, CLIMB, JUMP, MINE, ORE, DIAMOND, LOG,
        KILL, KILL_HOSTILE, KILL_ZOMBIE, KILL_SKELETON, KILL_CREEPER, KILL_ENDERMAN, KILL_BOSS, HIT,
        EAT, XP_LEVEL, NETHER_MIN, END_MIN, DEEP_MIN, PLAY_MIN, OPEN_CRATE
    }

    public enum Difficulty {
        EASY("Fácil", 0x3BD16F), NORMAL("Normal", 0x4FA8FF), HARD("Difícil", 0xB25CFF),
        EXTREME("Extremo", 0xFFAA00), LEGENDARY("Legendario", 0xFF3B4E), MYTHIC("Mítico", 0xFF4FD8);

        public final String label;
        public final int color;

        Difficulty(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    /** itemId: cosmético exclusivo que se gana la primera vez que reclamas la misión (o null). */
    public record Mission(String id, String title, Stat stat, int goal, Difficulty diff, int reward, String itemId) {
        public Mission {
            reward = Math.min(reward, CoinManager.MAX_MISSION_REWARD);
        }
    }

    public static final List<Mission> ALL = List.of(
        // Fácil
        new Mission("walk_1", "Camina 500 bloques", Stat.WALK, 500, Difficulty.EASY, 150, null),
        new Mission("jump_1", "Salta 100 veces", Stat.JUMP, 100, Difficulty.EASY, 100, null),
        new Mission("mine_1", "Rompe 64 bloques", Stat.MINE, 64, Difficulty.EASY, 200, null),
        new Mission("play_1", "Juega 15 minutos", Stat.PLAY_MIN, 15, Difficulty.EASY, 150, null),
        new Mission("kill_1", "Derrota 5 criaturas", Stat.KILL, 5, Difficulty.EASY, 250, null),
        new Mission("log_1", "Tala 32 troncos", Stat.LOG, 32, Difficulty.EASY, 200, null),
        new Mission("sprint_1", "Corre 300 bloques", Stat.SPRINT, 300, Difficulty.EASY, 150, null),
        new Mission("sneak_1", "Camina agachado 50 bloques", Stat.SNEAK, 50, Difficulty.EASY, 120, null),
        new Mission("eat_1", "Come 10 veces", Stat.EAT, 10, Difficulty.EASY, 120, null),
        new Mission("hit_1", "Da 50 golpes a criaturas", Stat.HIT, 50, Difficulty.EASY, 150, null),
        new Mission("climb_1", "Sube 30 bloques por escaleras o lianas", Stat.CLIMB, 30, Difficulty.EASY, 180, null),
        new Mission("zombie_1", "Derrota 5 zombis", Stat.KILL_ZOMBIE, 5, Difficulty.EASY, 300, null),
        new Mission("ore_1", "Mina 10 menas", Stat.ORE, 10, Difficulty.EASY, 350, null),
        new Mission("crate_1", "Abre 1 caja", Stat.OPEN_CRATE, 1, Difficulty.EASY, 100, null),
        new Mission("xp_1", "Sube 5 niveles de experiencia", Stat.XP_LEVEL, 5, Difficulty.EASY, 400, null),
        // Normal
        new Mission("walk_2", "Camina 3,000 bloques", Stat.WALK, 3000, Difficulty.NORMAL, 600, null),
        new Mission("swim_2", "Nada 300 bloques", Stat.SWIM, 300, Difficulty.NORMAL, 600, null),
        new Mission("mine_2", "Rompe 500 bloques", Stat.MINE, 500, Difficulty.NORMAL, 700, null),
        new Mission("kill_2", "Derrota 25 monstruos", Stat.KILL_HOSTILE, 25, Difficulty.NORMAL, 900, null),
        new Mission("play_2", "Juega 1 hora", Stat.PLAY_MIN, 60, Difficulty.NORMAL, 800, null),
        new Mission("skeleton_2", "Derrota 20 esqueletos", Stat.KILL_SKELETON, 20, Difficulty.NORMAL, 1000, null),
        new Mission("creeper_2", "Derrota 15 creepers", Stat.KILL_CREEPER, 15, Difficulty.NORMAL, 1200, null),
        new Mission("log_2", "Tala 256 troncos", Stat.LOG, 256, Difficulty.NORMAL, 900, null),
        new Mission("ore_2", "Mina 64 menas", Stat.ORE, 64, Difficulty.NORMAL, 1100, null),
        new Mission("ride_2", "Recorre 1,000 bloques montado (caballo, barco, cerdo…)", Stat.RIDE, 1000, Difficulty.NORMAL, 900, null),
        new Mission("deep_2", "Pasa 15 minutos bajo la capa 0", Stat.DEEP_MIN, 15, Difficulty.NORMAL, 1000, null),
        new Mission("nether_2", "Pasa 10 minutos en el Nether", Stat.NETHER_MIN, 10, Difficulty.NORMAL, 1300, null),
        new Mission("crate_2", "Abre 5 cajas", Stat.OPEN_CRATE, 5, Difficulty.NORMAL, 700, null),
        new Mission("eat_2", "Come 64 veces", Stat.EAT, 64, Difficulty.NORMAL, 800, null),
        new Mission("xp_2", "Sube 30 niveles de experiencia", Stat.XP_LEVEL, 30, Difficulty.NORMAL, 1500, null),
        // Difícil
        new Mission("walk_3", "Camina 15,000 bloques", Stat.WALK, 15000, Difficulty.HARD, 2000, null),
        new Mission("mine_3", "Rompe 2,500 bloques", Stat.MINE, 2500, Difficulty.HARD, 2500, null),
        new Mission("kill_3", "Derrota 150 monstruos", Stat.KILL_HOSTILE, 150, Difficulty.HARD, 3000, null),
        new Mission("jump_3", "Salta 2,000 veces", Stat.JUMP, 2000, Difficulty.HARD, 2000, null),
        new Mission("diamond_3", "Mina 16 diamantes", Stat.DIAMOND, 16, Difficulty.HARD, 4000, null),
        new Mission("enderman_3", "Derrota 20 endermans", Stat.KILL_ENDERMAN, 20, Difficulty.HARD, 4500, null),
        new Mission("fly_3", "Vuela 5,000 bloques con élitros", Stat.FLY, 5000, Difficulty.HARD, 4000, null),
        new Mission("sprint_3", "Corre 10,000 bloques", Stat.SPRINT, 10000, Difficulty.HARD, 2500, null),
        new Mission("nether_3", "Pasa 1 hora en el Nether", Stat.NETHER_MIN, 60, Difficulty.HARD, 5000, null),
        new Mission("climb_3", "Sube 500 bloques por escaleras o lianas", Stat.CLIMB, 500, Difficulty.HARD, 2500, null),
        new Mission("zombie_3", "Derrota 100 zombis", Stat.KILL_ZOMBIE, 100, Difficulty.HARD, 3500, null),
        // Extremo
        new Mission("mine_4", "Rompe 10,000 bloques", Stat.MINE, 10000, Difficulty.EXTREME, 6000, null),
        new Mission("kill_4", "Derrota 600 monstruos", Stat.KILL_HOSTILE, 600, Difficulty.EXTREME, 8000, null),
        new Mission("swim_4", "Nada 5,000 bloques", Stat.SWIM, 5000, Difficulty.EXTREME, 6000, null),
        new Mission("play_4", "Juega 8 horas", Stat.PLAY_MIN, 480, Difficulty.EXTREME, 7000, null),
        new Mission("diamond_4", "Mina 64 diamantes", Stat.DIAMOND, 64, Difficulty.EXTREME, 12000, null),
        new Mission("boss_4", "Derrota a un jefe (Wither, Dragón, Warden o Guardián Anciano)", Stat.KILL_BOSS, 1, Difficulty.EXTREME, 15000, null),
        new Mission("end_4", "Pasa 30 minutos en el End", Stat.END_MIN, 30, Difficulty.EXTREME, 9000, null),
        new Mission("fly_4", "Vuela 25,000 bloques con élitros", Stat.FLY, 25000, Difficulty.EXTREME, 10000, null),
        new Mission("ride_4", "Recorre 20,000 bloques montado", Stat.RIDE, 20000, Difficulty.EXTREME, 8000, null),
        new Mission("xp_4", "Sube 150 niveles de experiencia", Stat.XP_LEVEL, 150, Difficulty.EXTREME, 10000, null),
        // Legendario
        new Mission("walk_5", "Camina 100,000 bloques", Stat.WALK, 100000, Difficulty.LEGENDARY, 20000, null),
        new Mission("mine_5", "Rompe 50,000 bloques", Stat.MINE, 50000, Difficulty.LEGENDARY, 20000, null),
        new Mission("kill_5", "Derrota 2,500 monstruos", Stat.KILL_HOSTILE, 2500, Difficulty.LEGENDARY, 25000, null),
        new Mission("boss_5", "Derrota 5 jefes", Stat.KILL_BOSS, 5, Difficulty.LEGENDARY, 40000, null),
        new Mission("diamond_5", "Mina 200 diamantes", Stat.DIAMOND, 200, Difficulty.LEGENDARY, 30000, null),
        new Mission("fly_5", "Vuela 100,000 bloques con élitros", Stat.FLY, 100000, Difficulty.LEGENDARY, 30000, null),
        new Mission("play_5", "Juega 48 horas", Stat.PLAY_MIN, 2880, Difficulty.LEGENDARY, 35000, null),
        new Mission("ore_5", "Mina 5,000 menas", Stat.ORE, 5000, Difficulty.LEGENDARY, 25000, null),
        // Mítico
        new Mission("kill_6", "Derrota 10,000 monstruos", Stat.KILL_HOSTILE, 10000, Difficulty.MYTHIC, 100000, "acc_legend_crown"),
        new Mission("fly_6", "Vuela 250,000 bloques con élitros", Stat.FLY, 250000, Difficulty.MYTHIC, 80000, "wings_champion"),
        new Mission("diamond_6", "Mina 500 diamantes", Stat.DIAMOND, 500, Difficulty.MYTHIC, 90000, "pet_trophy"),
        new Mission("boss_6", "Derrota 20 jefes", Stat.KILL_BOSS, 20, Difficulty.MYTHIC, 100000, null),
        new Mission("walk_6", "Camina 500,000 bloques", Stat.WALK, 500000, Difficulty.MYTHIC, 75000, null),
        new Mission("play_6", "Juega 200 horas", Stat.PLAY_MIN, 12000, Difficulty.MYTHIC, 60000, null)
    );

    /** Misión que regala este cosmético, o null. */
    public static Mission missionFor(String itemId) {
        for (Mission m : ALL) if (itemId.equals(m.itemId())) return m;
        return null;
    }

    private static final Map<String, Long> progress = new HashMap<>();
    private static final Map<String, Integer> completions = new HashMap<>();
    private static boolean loaded = false, dirty = false;
    private static int saveTimer = 0, playTicks = 0;

    // seguimiento de movimiento y combate
    private static double lastX, lastY, lastZ, walkAcc, swimAcc, sprintAcc, sneakAcc, flyAcc, rideAcc, climbAcc;
    private static int lastFood = -1, lastLevel = -1;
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

    /** Reclama la recompensa. Devuelve las monedas recibidas (0 si no está completa). */
    public static int claim(Mission m) {
        if (!isComplete(m)) return 0;
        int got = CoinManager.addCoins(m.reward(), "mission:" + m.id());
        if (m.itemId() != null) {
            com.joad.client.cosmetics.CosmeticsConfig cfg = com.joad.client.cosmetics.CosmeticsConfig.getInstance();
            if (!cfg.isOwnedForReal(m.itemId())) cfg.unlock(m.itemId());
        }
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
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && counts(mc.player)) add(Stat.HIT, 1);
    }

    private static void onKill(LivingEntity le) {
        add(Stat.KILL, 1);
        if (le instanceof Enemy) add(Stat.KILL_HOSTILE, 1);
        String e = le.getType().getDescriptionId();
        if (e.endsWith("zombie") || e.endsWith("husk") || e.endsWith("drowned") || e.endsWith("zombie_villager")) add(Stat.KILL_ZOMBIE, 1);
        if (e.endsWith(".skeleton") || e.endsWith("stray") || e.endsWith("bogged")) add(Stat.KILL_SKELETON, 1);
        if (e.endsWith("creeper")) add(Stat.KILL_CREEPER, 1);
        if (e.endsWith("enderman")) add(Stat.KILL_ENDERMAN, 1);
        if (e.endsWith(".wither") || e.endsWith("ender_dragon") || e.endsWith("warden") || e.endsWith("elder_guardian")) add(Stat.KILL_BOSS, 1);
    }

    public static void onBlockBroken(net.minecraft.world.level.block.state.BlockState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !counts(mc.player)) return;
        add(Stat.MINE, 1);
        if (state == null) return;
        String b = state.getBlock().getDescriptionId();
        if (b.endsWith("_ore") || b.endsWith("ancient_debris")) add(Stat.ORE, 1);
        if (b.endsWith("diamond_ore")) add(Stat.DIAMOND, 1);
        if (b.endsWith("_log") || b.endsWith("_stem")) add(Stat.LOG, 1);
    }

    public static void onCrateOpened() {
        add(Stat.OPEN_CRATE, 1);
    }

    private static boolean counts(LocalPlayer p) {
        return !p.isCreative() && !p.isSpectator();
    }

    public static void onClientTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            hasLast = false;
            lastFood = -1;
            lastLevel = -1;
            attacked.clear();
            return;
        }
        if (mc.isPaused()) return;
        ensureLoaded();
        boolean ok = counts(p);

        // tiempo jugado y tiempo en lugares
        if (ok && ++playTicks >= 1200) {
            playTicks = 0;
            add(Stat.PLAY_MIN, 1);
            if (mc.level.dimension() == Level.NETHER) add(Stat.NETHER_MIN, 1);
            else if (mc.level.dimension() == Level.END) add(Stat.END_MIN, 1);
            else if (p.getY() < 0) add(Stat.DEEP_MIN, 1);
        }

        // distancias (caminar, correr, agacharse, nadar, volar, montar, escalar)
        double x = p.getX(), y = p.getY(), z = p.getZ();
        if (hasLast && ok) {
            double dx = x - lastX, dy = y - lastY, dz = z - lastZ;
            double d = Math.sqrt(dx * dx + dz * dz);
            double d3 = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d3 < 6.0) { // ignora teletransportes
                if (p.isPassenger()) rideAcc += d;
                else if (p.isFallFlying()) flyAcc += d3;
                else if (d < 2.0) {
                    if (p.isInWater()) swimAcc += d;
                    else if (p.onGround()) {
                        walkAcc += d;
                        if (p.isSprinting()) sprintAcc += d;
                        if (p.isShiftKeyDown()) sneakAcc += d;
                    }
                    if (p.onClimbable() && dy > 0) climbAcc += dy;
                }
            }
        }
        lastX = x;
        lastY = y;
        lastZ = z;
        hasLast = true;
        walkAcc = flush(Stat.WALK, walkAcc);
        swimAcc = flush(Stat.SWIM, swimAcc);
        sprintAcc = flush(Stat.SPRINT, sprintAcc);
        sneakAcc = flush(Stat.SNEAK, sneakAcc);
        flyAcc = flush(Stat.FLY, flyAcc);
        rideAcc = flush(Stat.RIDE, rideAcc);
        climbAcc = flush(Stat.CLIMB, climbAcc);

        // saltos
        boolean ground = p.onGround();
        if (ok && wasOnGround && !ground && !p.isInWater() && p.getDeltaMovement().y > 0.2) add(Stat.JUMP, 1);
        wasOnGround = ground;

        // comer (sube el hambre) y niveles de experiencia ganados
        int food = p.getFoodData().getFoodLevel();
        if (lastFood >= 0 && food > lastFood && ok) add(Stat.EAT, 1);
        lastFood = food;
        int lvl = p.experienceLevel;
        if (lastLevel >= 0 && lvl > lastLevel && ok && lvl - lastLevel <= 10) add(Stat.XP_LEVEL, lvl - lastLevel);
        lastLevel = lvl;

        // criaturas derrotadas (golpeadas por ti hace menos de 5 s)
        if (!attacked.isEmpty()) {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<LivingEntity, Long>> it = attacked.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<LivingEntity, Long> e = it.next();
                LivingEntity le = e.getKey();
                if (le.isDeadOrDying()) {
                    if (ok) onKill(le);
                    it.remove();
                } else if (now - e.getValue() > 5000L || le.isRemoved()) {
                    it.remove();
                }
            }
        }

        if (dirty && ++saveTimer >= 200) save();
    }

    private static double flush(Stat stat, double acc) {
        if (acc >= 1.0) {
            add(stat, (long) acc);
            acc -= (long) acc;
        }
        return acc;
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
