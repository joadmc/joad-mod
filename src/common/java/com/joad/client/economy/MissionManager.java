package com.joad.client.economy;

import com.joad.economy.Missions;
import com.joad.economy.Missions.Mission;
import com.joad.economy.Missions.Stat;
import com.joad.economy.Missions.Difficulty;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

    public static final List<Mission> ALL = Missions.ALL;

    public static Mission missionFor(String itemId) { return Missions.missionFor(itemId); }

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
        if (ServerWallet.isActive()) return Math.min(m.goal(), ServerWallet.getProgress(m.id()));
        ensureLoaded();
        return Math.min(m.goal(), progress.getOrDefault(m.id(), 0L));
    }

    public static boolean isComplete(Mission m) {
        return getProgress(m) >= m.goal();
    }

    public static int getCompletions(Mission m) {
        if (ServerWallet.isActive()) return ServerWallet.getCompletions(m.id());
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
        if (ServerWallet.isActive()) {
            // el servidor comprueba el progreso real y paga; la respuesta llega con el nuevo saldo
            ServerWallet.claimMission(m.id());
            return m.reward();
        }
        int got = CoinManager.addCoins(m.reward(), "mission:" + m.id());
        if (m.itemId() != null) {
            com.joad.client.cosmetics.CosmeticsConfig cfg = com.joad.client.cosmetics.CosmeticsConfig.getInstance();
            if (!cfg.isOwnedForReal(m.itemId())) cfg.unlock(m.itemId(), "mission:" + m.id());
        }
        progress.put(m.id(), 0L);
        completions.merge(m.id(), 1, Integer::sum);
        save();
        return got;
    }

    // ------------------------------------------------------------ progreso
    public static void add(Stat stat, long amount) {
        if (amount <= 0) return;
        if (ServerWallet.isActive()) return; // en servidores el progreso lo cuenta el servidor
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
            com.joad.client.compat.Mc.message(mc.player, Component.literal(com.joad.cosmetics.Tr.f("msg.joad.mission_done", "§6§l[Joad] §a¡Misión completada! §f%s §7· §e+%s §7(reclámala en §fJ → Misiones§7)", m.title(), String.format("%,d", m.reward()))), false);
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
        if (state.is(net.minecraft.tags.BlockTags.LOGS)) add(Stat.LOG, 1);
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
            if (dirty) save(); // al salir del mundo no se pierde el último progreso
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
            return com.joad.Platform.get().configDir().resolve("joad_missions.json").toFile();
        } catch (Throwable t) {
            return new File("config/joad_missions.json");
        }
    }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        File f = file();
        if (!f.exists()) return;
        try (java.io.Reader r = com.joad.client.cosmetics.SafeFiles.reader(f)) {
            JsonObject json = JsonParser.parseReader(r).getAsJsonObject();
            JsonObject pr = json.has("progress") ? json.getAsJsonObject("progress") : new JsonObject();
            JsonObject co = json.has("completions") ? json.getAsJsonObject("completions") : new JsonObject();
            for (Mission m : ALL) {
                if (pr.has(m.id())) progress.put(m.id(), pr.get(m.id()).getAsLong());
                if (co.has(m.id())) completions.put(m.id(), co.get(m.id()).getAsInt());
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar joad_missions.json (se guardó una copia .roto)", e);
            com.joad.client.cosmetics.SafeFiles.backupBroken(f);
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
            com.joad.client.cosmetics.SafeFiles.write(f, GSON.toJson(json));
        } catch (Exception e) {
            LOGGER.error("Error al guardar joad_missions.json", e);
        }
        com.joad.client.cloud.CloudSync.markMissionsDirty();
    }

    /** Nube: progreso y veces completada de cada misión. */
    public static JsonObject exportCloud() {
        ensureLoaded();
        JsonObject json = new JsonObject();
        JsonObject pr = new JsonObject(), co = new JsonObject();
        for (Map.Entry<String, Long> e : progress.entrySet()) pr.addProperty(e.getKey(), e.getValue());
        for (Map.Entry<String, Integer> e : completions.entrySet()) co.addProperty(e.getKey(), e.getValue());
        json.add("progress", pr);
        json.add("completions", co);
        return json;
    }

    /** Nube: en cada misión gana quien la completó más veces; si empatan, el mayor progreso (así no se cobra dos veces). */
    public static void applyCloud(JsonObject cloud) {
        ensureLoaded();
        JsonObject pr = cloud.has("progress") && cloud.get("progress").isJsonObject() ? cloud.getAsJsonObject("progress") : new JsonObject();
        JsonObject co = cloud.has("completions") && cloud.get("completions").isJsonObject() ? cloud.getAsJsonObject("completions") : new JsonObject();
        boolean changed = false;
        for (Mission m : ALL) {
            long cp = pr.has(m.id()) ? pr.get(m.id()).getAsLong() : 0L;
            int cc = co.has(m.id()) ? co.get(m.id()).getAsInt() : 0;
            long[] win = com.joad.client.cloud.CloudLogic.mergeMission(completions.getOrDefault(m.id(), 0), progress.getOrDefault(m.id(), 0L), cc, cp);
            if (win[0] != completions.getOrDefault(m.id(), 0) || win[1] != progress.getOrDefault(m.id(), 0L)) {
                completions.put(m.id(), (int) win[0]);
                progress.put(m.id(), win[1]);
                changed = true;
            }
        }
        if (changed) save();
    }
}
