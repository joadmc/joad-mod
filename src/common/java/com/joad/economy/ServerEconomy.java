package com.joad.economy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.joad.JoadMod;
import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.crate.CrateType;
import com.joad.economy.Missions.Mission;
import com.joad.economy.Missions.Stat;
import com.joad.net.CrateResultPayload;
import com.joad.net.ShopActionPayload;
import com.joad.net.WalletPayload;
import com.joad.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Economía con autoridad del servidor: monedas, cosméticos comprados, cajas y misiones de cada jugador viven en
 * el mundo (archivo joad_economy.json) y solo el servidor los cambia. El cliente pide y el servidor decide.
 * <p>
 * El dueño de una partida de un jugador sigue usando su saldo local (no hay a quién hacerle trampa);
 * esto aplica a servidores dedicados y a los invitados de una partida LAN.
 */
public final class ServerEconomy {
    private ServerEconomy() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Random RND = new Random();
    private static final Map<UUID, PlayerData> DATA = new ConcurrentHashMap<>();
    private static Path file;
    private static boolean dirty;
    private static int tick;
    /** true si no se pudo leer ni respaldar el archivo: así nunca se sobrescribe. */
    private static boolean saveBlocked;

    public static final class PlayerData {
        public long coins;
        public final Set<String> owned = new HashSet<>();
        /** Valor de la estadística cuando se reclamó (o empezó) cada misión. */
        public final Map<String, Long> base = new HashMap<>();
        public final Map<String, Integer> completions = new HashMap<>();
        public int cratesOpened;
        /** v3.7: regalos únicos ya entregados (p. ej. SeasonGift.KEY), para no darlos dos veces. */
        public final Set<String> grants = new HashSet<>();
        /** Regalos de monedas enviados hoy (día UTC en giftDay). */
        public long giftDay, giftSentToday;
        public long hits, levelsGained, netherSeconds, endSeconds, deepSeconds;
        transient int lastLevel = -1;
        transient long lastActionMs;

        boolean owns(String id) {
            CosmeticItem it = CosmeticsRegistry.getItem(id);
            return it != null && (it.isFree() || owned.contains(id));
        }
    }

    // ------------------------------------------------------------------ ciclo de vida
    public static void onServerStarted(MinecraftServer server) {
        MissionStats.rebuildCaches();
        file = server.getWorldPath(LevelResource.ROOT).resolve("joad_economy.json");
        DATA.clear();
        saveBlocked = false;
        load();
    }

    public static void onServerStopping(MinecraftServer server) {
        save();
        DATA.clear();
        file = null;
    }

    /** ¿Este jugador usa la economía del servidor? (no el dueño de su propia partida). */
    public static boolean applies(ServerPlayer p) {
        MinecraftServer server = p.level().getServer();
        //? >=1.21.9
        return server != null && !(server.isSingleplayer() && server.isSingleplayerOwner(p.nameAndId()));
        //? else
        return server != null && !(server.isSingleplayer() && server.isSingleplayerOwner(p.getGameProfile()));
        //? end
    }

    public static PlayerData get(ServerPlayer p) {
        return DATA.computeIfAbsent(p.getUUID(), id -> {
            PlayerData d = new PlayerData();
            // las misiones empiezan desde cero en este servidor
            Map<Stat, Long> now = MissionStats.read(p, d);
            for (Mission m : Missions.ALL) d.base.put(m.id(), now.getOrDefault(m.stat(), 0L));
            dirty = true;
            return d;
        });
    }

    public static void onJoin(ServerPlayer p) {
        if (!applies(p)) return;
        PlayerData d = get(p);
        d.lastLevel = p.experienceLevel;
        if (com.joad.cosmetics.SeasonGift.active() && d.grants.add(com.joad.cosmetics.SeasonGift.KEY)) {
            d.owned.addAll(com.joad.cosmetics.SeasonGift.ITEMS);
            dirty = true;
            sync(p, com.joad.cosmetics.Tr.wire("§b", "msg.joad.season_gift"));
            return;
        }
        sync(p, "");
    }

    public static void onServerTick(MinecraftServer server) {
        tick++;
        if (tick % 20 == 0) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (!applies(p)) continue;
                PlayerData d = get(p);
                var dim = p.level().dimension();
                if (dim == Level.NETHER) d.netherSeconds++;
                else if (dim == Level.END) d.endSeconds++;
                else if (p.getY() < 0) d.deepSeconds++;
                if (d.lastLevel >= 0 && p.experienceLevel > d.lastLevel) d.levelsGained += p.experienceLevel - d.lastLevel;
                d.lastLevel = p.experienceLevel;
                dirty = true;
            }
        }
        // progreso de misiones cada 5 segundos
        if (tick % 100 == 0) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) if (applies(p)) sync(p, "");
        }
        if (tick % 6000 == 0 && dirty) save();
    }

    public static void onHit(ServerPlayer p) {
        if (!applies(p)) return;
        get(p).hits++;
        dirty = true;
    }

    /** Premio de una mena de monedas. Devuelve true si lo guardó el servidor. */
    public static boolean rewardOre(ServerPlayer p, int amount) {
        if (!applies(p) || amount <= 0) return false;
        PlayerData d = get(p);
        d.coins = addSafe(d.coins, amount);
        dirty = true;
        sync(p, "");
        return true;
    }

    // ------------------------------------------------------------------ acciones del jugador
    public static void handle(ServerPlayer p, ShopActionPayload a) {
        if (!applies(p)) return;
        PlayerData d = get(p);
        long now = System.currentTimeMillis();
        if (now - d.lastActionMs < 150) return; // anti-spam
        d.lastActionMs = now;
        switch (a.action()) {
            case ShopActionPayload.BUY -> buy(p, d, a.target());
            case ShopActionPayload.OPEN_CRATE -> openCrate(p, d, a.target());
            case ShopActionPayload.CLAIM_MISSION -> claim(p, d, a.target());
            case ShopActionPayload.GIFT -> gift(p, d, a.target());
            default -> { }
        }
    }

    private static void buy(ServerPlayer p, PlayerData d, String id) {
        CosmeticItem it = CosmeticsRegistry.getItem(id);
        if (it == null) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.no_such_item")); return; }
        if (d.owns(id)) { sync(p, ""); return; }
        if (it.isCrateOnly() || CrateType.exclusiveCrateOf(id) != null || Missions.missionFor(id) != null) {
            sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.not_buyable")); return;
        }
        if (d.coins < it.getCoinPrice()) { sync(p, com.joad.cosmetics.Tr.wire("§c", "gui.joad.not_enough_plain")); return; }
        d.coins -= it.getCoinPrice();
        d.owned.add(id);
        dirty = true;
        sync(p, com.joad.cosmetics.Tr.wire("§a", "gui.joad.unlocked", "@item:" + it.getId()));
    }

    public static final long MAX_GIFT = 1_000_000L, MAX_GIFT_PER_DAY = 2_000_000L;

    /** Regalo de monedas entre jugadores conectados: lo hace el servidor, así nadie puede inventarse monedas. */
    private static void gift(ServerPlayer p, PlayerData d, String target) {
        String[] parts = target == null ? new String[0] : target.trim().split(" ");
        long amount;
        try { amount = parts.length == 2 ? Long.parseLong(parts[1]) : -1; } catch (NumberFormatException e) { amount = -1; }
        if (amount < 1 || amount > MAX_GIFT) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.gift_bad_amount")); return; }
        MinecraftServer server = p.level().getServer();
        ServerPlayer to = server == null ? null : server.getPlayerList().getPlayerByName(parts[0]);
        if (to == null) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.gift_offline")); return; }
        if (to.getUUID().equals(p.getUUID())) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.gift_self")); return; }
        if (!applies(to)) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.gift_cant_receive")); return; }
        long day = System.currentTimeMillis() / 86_400_000L;
        if (d.giftDay != day) { d.giftDay = day; d.giftSentToday = 0; }
        if (d.giftSentToday + amount > MAX_GIFT_PER_DAY) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.gift_daily_limit")); return; }
        if (d.coins < amount) { sync(p, com.joad.cosmetics.Tr.wire("§c", "gui.joad.not_enough_plain")); return; }
        PlayerData r = get(to);
        d.coins -= amount;
        r.coins = addSafe(r.coins, amount);
        d.giftSentToday += amount;
        dirty = true;
        String n = String.format("%,d", amount);
        JoadMod.LOGGER.info("Joad: {} regaló {} monedas a {}", p.getName().getString(), amount, to.getName().getString());
        sync(p, com.joad.cosmetics.Tr.wire("§a", "msg.joad.gift_sent", n, to.getName().getString()));
        sync(to, com.joad.cosmetics.Tr.wire("§a", "msg.joad.gift_got", p.getName().getString(), n));
    }

    private static void openCrate(ServerPlayer p, PlayerData d, String name) {
        CrateType t;
        try { t = CrateType.valueOf(name); } catch (IllegalArgumentException e) { t = null; }
        if (t == null || d.coins < t.getPrice()) {
            Platform.get().sendToPlayer(p, new CrateResultPayload(name, "", false, 0));
            sync(p, t == null ? com.joad.cosmetics.Tr.wire("§c", "msg.joad.no_such_crate") : com.joad.cosmetics.Tr.wire("§c", "gui.joad.not_enough_plain"));
            return;
        }
        d.coins -= t.getPrice();
        CosmeticItem won = t.rollPrize(RND, d::owns);
        boolean dup = d.owns(won.getId());
        int refund = dup ? won.getRarity().getDuplicateRefund() : 0;
        if (dup) d.coins = addSafe(d.coins, refund); else d.owned.add(won.getId());
        d.cratesOpened++;
        dirty = true;
        Platform.get().sendToPlayer(p, new CrateResultPayload(t.name(), won.getId(), dup, refund));
        sync(p, "");
    }

    private static void claim(ServerPlayer p, PlayerData d, String id) {
        Mission m = Missions.byId(id);
        if (m == null) return;
        Map<Stat, Long> now = MissionStats.read(p, d);
        long cur = now.getOrDefault(m.stat(), 0L);
        if (cur - d.base.getOrDefault(m.id(), 0L) < m.goal()) { sync(p, com.joad.cosmetics.Tr.wire("§c", "msg.joad.mission_not_done")); return; }
        d.coins = addSafe(d.coins, m.reward());
        if (m.itemId() != null) d.owned.add(m.itemId());
        d.base.put(m.id(), cur);
        d.completions.merge(m.id(), 1, Integer::sum);
        dirty = true;
        sync(p, com.joad.cosmetics.Tr.wire("§6● §e", "msg.joad.mission_reward", String.format("%,d", m.reward()), "@mission:" + m.id()));
    }

    /** Quita del paquete de equipo lo que el jugador no tiene comprado o no va en esa categoría. */
    public static Map<String, String> filterEquipped(ServerPlayer p, Map<String, String> in) {
        if (!applies(p)) return in;
        PlayerData d = get(p);
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<String, String> e : in.entrySet()) {
            CosmeticItem it = CosmeticsRegistry.getItem(e.getValue());
            if (it == null || !d.owns(it.getId())) continue;
            CosmeticCategory cat;
            try { cat = CosmeticCategory.valueOf(e.getKey()); } catch (IllegalArgumentException ex) { continue; }
            if (it.getCategory() != cat) continue;
            out.put(e.getKey(), e.getValue());
        }
        return out;
    }

    // ------------------------------------------------------------------ envío al cliente
    public static void sync(ServerPlayer p, String message) {
        if (!Platform.get().hasMod(p)) return;
        PlayerData d = get(p);
        Map<Stat, Long> now = MissionStats.read(p, d);
        Map<String, Long> progress = new HashMap<>();
        for (Mission m : Missions.ALL) {
            long v = now.getOrDefault(m.stat(), 0L) - d.base.getOrDefault(m.id(), 0L);
            progress.put(m.id(), Math.max(0, Math.min(m.goal(), v)));
        }
        Platform.get().sendToPlayer(p, new WalletPayload(d.coins, new ArrayList<>(d.owned), progress, new HashMap<>(d.completions),
            message == null ? "" : message));
    }

    private static long addSafe(long a, long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    // ------------------------------------------------------------------ guardado
    private static void load() {
        if (file == null || !Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            JsonObject players = root.getAsJsonObject("players");
            if (players == null) { backup(); return; }
            boolean damaged = false;
            for (Map.Entry<String, JsonElement> e : players.entrySet()) {
                // cada jugador por separado: una entrada dañada no borra a los demás
                try {
                    JsonObject o = e.getValue().getAsJsonObject();
                    PlayerData d = new PlayerData();
                    d.coins = Math.max(0, o.has("coins") ? o.get("coins").getAsLong() : 0);
                    if (o.has("owned")) for (JsonElement el : o.getAsJsonArray("owned")) d.owned.add(el.getAsString());
                    if (o.has("grants")) for (JsonElement el : o.getAsJsonArray("grants")) d.grants.add(el.getAsString());
                    if (o.has("base")) for (var b : o.getAsJsonObject("base").entrySet()) d.base.put(b.getKey(), b.getValue().getAsLong());
                    if (o.has("completions")) for (var b : o.getAsJsonObject("completions").entrySet()) d.completions.put(b.getKey(), b.getValue().getAsInt());
                    d.giftDay = o.has("giftDay") ? o.get("giftDay").getAsLong() : 0;
                    d.giftSentToday = o.has("giftSentToday") ? o.get("giftSentToday").getAsLong() : 0;
                    d.cratesOpened = o.has("cratesOpened") ? o.get("cratesOpened").getAsInt() : 0;
                    d.hits = o.has("hits") ? o.get("hits").getAsLong() : 0;
                    d.levelsGained = o.has("levelsGained") ? o.get("levelsGained").getAsLong() : 0;
                    d.netherSeconds = o.has("netherSeconds") ? o.get("netherSeconds").getAsLong() : 0;
                    d.endSeconds = o.has("endSeconds") ? o.get("endSeconds").getAsLong() : 0;
                    d.deepSeconds = o.has("deepSeconds") ? o.get("deepSeconds").getAsLong() : 0;
                    DATA.put(UUID.fromString(e.getKey()), d);
                } catch (Exception ex) {
                    damaged = true;
                    JoadMod.LOGGER.error("Joad: datos dañados del jugador {}", e.getKey(), ex);
                }
            }
            if (damaged) backup();
            JoadMod.LOGGER.info("Joad: economía del servidor cargada ({} jugadores)", DATA.size());
        } catch (Exception ex) {
            JoadMod.LOGGER.error("Joad: no se pudo leer joad_economy.json", ex);
            backup();
        }
    }

    /** Guarda una copia del archivo dañado; si no se puede, bloquea el guardado para no pisarlo. */
    private static void backup() {
        try {
            Path copy = file.resolveSibling(file.getFileName() + ".corrupt-" + System.currentTimeMillis());
            Files.copy(file, copy);
            JoadMod.LOGGER.warn("Joad: copia de seguridad creada en {}", copy);
        } catch (Exception ex) {
            saveBlocked = true;
            JoadMod.LOGGER.error("Joad: no se pudo respaldar joad_economy.json; no se sobrescribirá", ex);
        }
    }

    public static void save() {
        if (file == null || saveBlocked) return;
        JsonObject players = new JsonObject();
        for (Map.Entry<UUID, PlayerData> e : DATA.entrySet()) {
            PlayerData d = e.getValue();
            JsonObject o = new JsonObject();
            o.addProperty("coins", d.coins);
            JsonArray owned = new JsonArray();
            d.owned.forEach(owned::add);
            o.add("owned", owned);
            JsonArray grants = new JsonArray();
            for (String g : d.grants) grants.add(g);
            o.add("grants", grants);
            JsonObject base = new JsonObject();
            d.base.forEach(base::addProperty);
            o.add("base", base);
            JsonObject comp = new JsonObject();
            d.completions.forEach(comp::addProperty);
            o.add("completions", comp);
            o.addProperty("cratesOpened", d.cratesOpened);
            o.addProperty("giftDay", d.giftDay);
            o.addProperty("giftSentToday", d.giftSentToday);
            o.addProperty("hits", d.hits);
            o.addProperty("levelsGained", d.levelsGained);
            o.addProperty("netherSeconds", d.netherSeconds);
            o.addProperty("endSeconds", d.endSeconds);
            o.addProperty("deepSeconds", d.deepSeconds);
            players.add(e.getKey().toString(), o);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("players", players);
        try {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) { GSON.toJson(root, w); }
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            dirty = false;
        } catch (Exception ex) {
            JoadMod.LOGGER.error("Joad: no se pudo guardar joad_economy.json", ex);
        }
    }
}
