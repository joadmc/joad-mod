package com.joad.client.cloud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.client.economy.MissionManager;
import com.joad.client.economy.ServerWallet;
import com.joad.cosmetics.Tr;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cuenta en la nube (v3.8.0, apagada por defecto). Premium: se vincula sola con Mojang (joinServer/hasJoined).
 * No premium / offline / Android: /joad vincular da un código de 8 caracteres que se escribe en la web.
 * Al abrir el juego baja los datos; cada cambio se guarda en una cola y se sube con reintentos.
 * Sin internet se juega en local y la cola se sube después. En servidores con el mod manda el servidor.
 */
public final class CloudSync {
    private CloudSync() {}

    private static final Logger LOGGER = LoggerFactory.getLogger("joad-cloud");
    private static CloudState state;
    private static final ConcurrentLinkedQueue<Runnable> MAIN = new ConcurrentLinkedQueue<>();
    private static ExecutorService io;

    private static volatile boolean busy;
    private static boolean applying, startupDone, premiumTried, premiumHintShown, limitHintShown;
    private static boolean profileDirty, missionsDirty;
    private static long dirtyAt, nextTryAt, lastPullAt, nextPremiumAt;
    private static int failures;

    // vinculación por código (solo en memoria: no se guarda)
    private static String pollToken, shownCode, confirmLabel;
    private static long pollUntil, nextPollAt;

    // ------------------------------------------------------------ estado
    public static synchronized CloudState state() {
        if (state == null) state = CloudState.load(file());
        return state;
    }

    private static File file() {
        try { return com.joad.Platform.get().configDir().resolve("joad_cloud.json").toFile(); }
        catch (Throwable t) { return new File("config/joad_cloud.json"); }
    }

    private static ExecutorService io() {
        if (io == null) io = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "joad-cloud");
            t.setDaemon(true);
            return t;
        });
        return io;
    }

    public static boolean enabled() { return state().enabled; }

    /** La nube guarda los cambios ahora (encendida, vinculada y fuera de un servidor con el mod). */
    public static boolean active() {
        CloudState s = state();
        return s.enabled && s.linked() && !ServerWallet.isActive();
    }

    private static boolean recording() { return active() && !applying; }

    private static CloudApi api() { return new CloudApi(state().api); }

    /** Página de la web donde se escribe el código. */
    public static String linkPage() {
        String a = state().api;
        int i = a.indexOf("/api/");
        return (i > 0 ? a.substring(0, i) : a) + "/vincular";
    }

    // ------------------------------------------------------------ movimientos
    private static void record(JsonObject e) {
        if (!recording()) return;
        CloudState s = state();
        synchronized (s) {
            if (s.pending.size() >= CloudState.MAX_PENDING) {
                LOGGER.warn("Cola de la nube llena; el cambio queda solo en local");
                return;
            }
            s.pending.add(e);
            s.save();
        }
        nextTryAt = Math.min(nextTryAt, System.currentTimeMillis() + 2000);
    }

    public static void earn(int amount, String reason) {
        if (amount <= 0 || reason == null) return;
        if (reason.startsWith("regalo")) return; // los regalos grandes los da el servidor, no el archivo local
        record(CloudLogic.earn(amount, reason));
    }

    public static void spend(int amount, String what) {
        if (amount <= 0) return;
        if (what != null && what.startsWith("item:")) record(CloudLogic.buy(what.substring(5), amount));
        else record(CloudLogic.spend(amount, what == null ? "other" : what));
    }

    public static void unlock(String itemId, String source) {
        if (itemId == null || "buy".equals(source)) return; // la compra ya va en el movimiento "buy"
        record(CloudLogic.unlock(itemId, source == null ? "other" : source));
    }

    public static void markProfileDirty() {
        if (!recording()) return;
        profileDirty = true;
        dirtyAt = System.currentTimeMillis();
    }

    public static void markMissionsDirty() {
        if (!recording()) return;
        missionsDirty = true;
        if (dirtyAt == 0) dirtyAt = System.currentTimeMillis();
    }

    // ------------------------------------------------------------ bucle
    public static void onClientTick(Minecraft mc) {
        Runnable r;
        while ((r = MAIN.poll()) != null) {
            try { r.run(); } catch (Throwable t) { LOGGER.warn("Joad nube", t); }
        }
        CloudState s = state();
        if (!s.enabled) return;
        long now = System.currentTimeMillis();

        if (pollToken != null && !busy && now >= nextPollAt) poll(now);

        if (!s.linked()) {
            if (!premiumTried && pollToken == null && mc.player != null && !busy && now >= nextPremiumAt) {
                premiumTried = true;
                nextPremiumAt = now + 60_000; // sin internet se reintenta cada minuto, no cada tick
                tryPremium(mc);
            }
            return;
        }
        if (ServerWallet.isActive() || busy) return;
        if (!startupDone) { startupDone = true; syncNow(); return; }
        if (now < nextTryAt) return;
        boolean dirty = (profileDirty || missionsDirty) && now - dirtyAt > 5000;
        if (!s.pending.isEmpty() || dirty || now - lastPullAt > 5 * 60_000L) syncNow();
    }

    private static void say(String key, String fallback, Object... args) {
        MAIN.add(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) com.joad.client.compat.Mc.message(mc.player, Component.literal("§b☁ §f" + Tr.f(key, fallback, args)), false);
        });
    }

    // ------------------------------------------------------------ premium (automático)
    private static String accessToken(Minecraft mc) {
        try { return mc.getUser().getAccessToken(); } catch (Throwable t) { return null; }
    }

    private static void tryPremium(Minecraft mc) {
        String name = mc.getUser().getName();
        UUID uuid = mc.player.getUUID();
        String token = accessToken(mc);
        if (token == null || token.length() < 20) { premiumHint(); return; }
        String install = state().installId;
        busy = true;
        io().submit(() -> {
            try {
                CloudApi api = api();
                JsonObject b = new JsonObject();
                b.addProperty("name", name);
                CloudApi.Result ch = api.post("/auth/challenge", b, null);
                String serverId = ch.ok() ? CloudLogic.str(ch.body(), "serverId") : null;
                if (serverId == null) { if (ch.offline()) premiumTried = false; fail(ch); return; }
                CloudApi.Result j = CloudApi.mojangJoin(token, CloudLogic.uuidNoDashes(uuid), serverId);
                if (j.status() != 204 && !j.ok()) { if (j.offline()) premiumTried = false; else premiumHint(); return; }
                b.addProperty("serverId", serverId);
                b.addProperty("installId", install);
                b.addProperty("device", CloudLogic.deviceName(System.getProperty("os.name"), "Minecraft"));
                CloudApi.Result p = api.post("/auth/premium", b, null);
                String devToken = p.ok() ? CloudLogic.str(p.body(), "token") : null;
                if (devToken == null) { fail(p); return; }
                MAIN.add(() -> {
                    CloudState s = state();
                    s.deviceToken = devToken;
                    s.premium = true;
                    s.accountLabel = "premium";
                    s.linkedName = name;
                    s.linkedUuid = uuid.toString();
                    s.merged = false;
                    s.save();
                    startupDone = false;
                    failures = 0;
                    nextTryAt = 0;
                    say("msg.joad.cloud_premium_linked", "Cuenta premium §a%s§f vinculada sola. Tus cosméticos, monedas y misiones se guardan en la nube.", name);
                });
            } finally { busy = false; }
        });
    }

    private static void fail(CloudApi.Result r) {
        LOGGER.info("Nube: no se pudo vincular la cuenta premium (HTTP {})", r.status());
    }

    private static void premiumHint() {
        if (premiumHintShown) return;
        premiumHintShown = true;
        say("msg.joad.cloud_not_premium", "Esta cuenta no es premium. Para guardar en la nube usa §e/joad vincular§f.");
    }

    // ------------------------------------------------------------ código (no premium / offline / Android)
    /** /joad vincular: pide un código. Devuelve false si no se puede ahora. */
    public static boolean startLink() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || busy) return false;
        String name = mc.getUser().getName();
        UUID uuid = mc.player.getUUID();
        CloudState s = state();
        busy = true;
        io().submit(() -> {
            try {
                JsonObject b = new JsonObject();
                b.addProperty("name", name);
                b.addProperty("uuid", uuid.toString());
                b.addProperty("installId", s.installId);
                b.addProperty("device", CloudLogic.deviceName(System.getProperty("os.name"), "Minecraft"));
                CloudApi.Result r = api().post("/link/start", b, null);
                String code = r.ok() ? CloudLogic.str(r.body(), "code") : null;
                String poll = r.ok() ? CloudLogic.str(r.body(), "pollToken") : null;
                if (code == null || poll == null) {
                    if ("rate_limited".equals(r.error()) || r.status() == 429) say("msg.joad.cloud_wait", "Demasiados intentos. Espera unos minutos y vuelve a probar.");
                    else say("msg.joad.cloud_offline", "No se pudo conectar con la nube. Se sigue jugando en local.");
                    return;
                }
                long ttl = Math.max(60, Math.min(600, CloudLogic.num(r.body(), "expiresIn")));
                MAIN.add(() -> {
                    pollToken = poll;
                    shownCode = code;
                    confirmLabel = null;
                    pollUntil = System.currentTimeMillis() + ttl * 1000L;
                    nextPollAt = System.currentTimeMillis() + 3000;
                    String pretty = code.length() == 8 ? code.substring(0, 4) + "-" + code.substring(4) : code;
                    say("msg.joad.cloud_code", "Tu código: §e§l%s§f (caduca en 10 minutos, sirve una vez). Entra en §b%s§f, inicia sesión con Google o tu correo y escríbelo. No se lo des a nadie.", pretty, linkPage());
                });
            } finally { busy = false; }
        });
        return true;
    }

    private static void poll(long now) {
        if (now > pollUntil) {
            pollToken = null;
            say("msg.joad.cloud_code_expired", "El código caducó. Pide otro con §e/joad vincular§f.");
            return;
        }
        nextPollAt = now + 3000;
        String token = pollToken;
        busy = true;
        io().submit(() -> {
            try {
                JsonObject b = new JsonObject();
                b.addProperty("pollToken", token);
                CloudApi.Result r = api().post("/link/poll", b, null);
                if (!r.ok()) {
                    if (r.status() == 404 || r.status() == 410 || r.status() == 423) MAIN.add(() -> endLink("msg.joad.cloud_code_expired", "El código caducó. Pide otro con §e/joad vincular§f."));
                    return;
                }
                String status = CloudLogic.str(r.body(), "status");
                if ("confirm".equals(status)) {
                    String label = CloudLogic.str(r.body(), "email");
                    MAIN.add(() -> {
                        if (label != null && !label.equals(confirmLabel)) {
                            confirmLabel = label;
                            say("msg.joad.cloud_confirm", "¿Vincular a §e%s§f? Escribe §a/joad vincular si§f o §c/joad vincular no§f.", label);
                        }
                    });
                } else if ("expired".equals(status) || "locked".equals(status) || "denied".equals(status)) {
                    MAIN.add(() -> endLink("locked".equals(status) ? "msg.joad.cloud_code_locked" : "msg.joad.cloud_code_expired",
                        "locked".equals(status) ? "Demasiados intentos con ese código: se bloqueó. Pide otro con §e/joad vincular§f." : "El código caducó. Pide otro con §e/joad vincular§f."));
                }
            } finally { busy = false; }
        });
    }

    private static void endLink(String key, String fallback) {
        pollToken = null; shownCode = null; confirmLabel = null;
        say(key, fallback);
    }

    public static boolean waitingConfirm() { return pollToken != null && confirmLabel != null; }

    /** /joad vincular si|no: segunda confirmación, en el juego. */
    public static void confirm(boolean accept) {
        if (!waitingConfirm() || busy) return;
        String token = pollToken;
        String label = confirmLabel;
        Minecraft mc = Minecraft.getInstance();
        String name = mc.getUser().getName();
        String uuid = mc.player == null ? null : mc.player.getUUID().toString();
        CloudState s = state();
        busy = true;
        io().submit(() -> {
            try {
                JsonObject b = new JsonObject();
                b.addProperty("pollToken", token);
                b.addProperty("accept", accept);
                b.addProperty("installId", s.installId);
                CloudApi.Result r = api().post("/link/confirm", b, null);
                String devToken = r.ok() ? CloudLogic.str(r.body(), "token") : null;
                MAIN.add(() -> {
                    pollToken = null; shownCode = null; confirmLabel = null;
                    if (!accept) { say("msg.joad.cloud_link_cancelled", "Vinculación cancelada. No se guardó nada."); return; }
                    if (devToken == null) { say("msg.joad.cloud_code_expired", "El código caducó. Pide otro con §e/joad vincular§f."); return; }
                    s.deviceToken = devToken;
                    s.premium = false;
                    s.accountLabel = label;
                    s.linkedName = name;
                    s.linkedUuid = uuid;
                    s.merged = false;
                    s.save();
                    startupDone = false;
                    failures = 0;
                    nextTryAt = 0;
                    say("msg.joad.cloud_linked", "¡Vinculado a §e%s§f! Tus cosméticos, monedas y misiones se guardan en la nube.", label);
                });
            } finally { busy = false; }
        });
    }

    // ------------------------------------------------------------ sincronizar
    /** Sube la cola y baja el estado. Llamar en el hilo del cliente. */
    public static boolean syncNow() {
        CloudState s = state();
        if (!s.enabled || !s.linked() || busy || ServerWallet.isActive()) return false;
        String token = s.deviceToken;
        boolean needMerge = !s.merged;
        List<JsonObject> events;
        synchronized (s) { events = new ArrayList<>(s.pending); }
        boolean sendProfile = profileDirty || needMerge, sendMissions = missionsDirty || needMerge;
        JsonObject profile = sendProfile ? CosmeticsConfig.getInstance().exportCloudProfile() : null;
        JsonObject missions = sendMissions ? MissionManager.exportCloud() : null;
        JsonObject merge = null;
        if (needMerge) {
            merge = new JsonObject();
            merge.add("owned", CosmeticsConfig.getInstance().exportCloudOwned());
            // las monedas locales se importan una sola vez por cuenta (y no si este archivo ya era una copia de la nube)
            merge.addProperty("coins", s.localIsCloudCopy ? 0 : CosmeticsConfig.getInstance().getCoins());
            merge.add("profile", profile);
            merge.add("missions", missions);
            merge.addProperty("installId", s.installId);
        }
        profileDirty = false;
        missionsDirty = false;
        dirtyAt = 0;
        busy = true;
        JsonObject mergeBody = merge;
        io().submit(() -> {
            try {
                CloudApi api = api();
                JsonObject latest = null;
                if (mergeBody != null) {
                    CloudApi.Result m = api.post("/sync/merge", mergeBody, token);
                    if (!m.ok()) { retryLater(m, true, true); return; }
                    latest = m.body();
                    MAIN.add(() -> { s.merged = true; s.localIsCloudCopy = true; s.save(); });
                }
                JsonObject push = new JsonObject();
                JsonArray arr = new JsonArray();
                for (JsonObject e : events) arr.add(e);
                push.add("events", arr);
                if (mergeBody == null && profile != null) { push.add("profile", profile); push.addProperty("profileRev", s.profileRev); }
                if (mergeBody == null && missions != null) push.add("missions", missions);
                CloudApi.Result r = api.post("/sync/push", push, token);
                if (!r.ok()) {
                    if (latest != null) { JsonObject l = latest; MAIN.add(() -> apply(l, null)); }
                    retryLater(r, mergeBody == null && profile != null, mergeBody == null && missions != null);
                    return;
                }
                JsonObject body = r.body();
                MAIN.add(() -> apply(body, body.has("results") && body.get("results").isJsonArray() ? body.getAsJsonArray("results") : null));
            } finally { busy = false; }
        });
        return true;
    }

    private static void retryLater(CloudApi.Result r, boolean profileAgain, boolean missionsAgain) {
        MAIN.add(() -> {
            if (profileAgain) profileDirty = true;
            if (missionsAgain) missionsDirty = true;
            if (r.status() == 401) {
                // token revocado o caducado: se cierra la sesión en este dispositivo y se sigue en local
                state().forgetAccount();
                say("msg.joad.cloud_revoked", "La sesión de este dispositivo se cerró (se revocó desde la web o caducó). Se sigue jugando en local. Vuelve a vincular cuando quieras.");
                return;
            }
            failures++;
            nextTryAt = System.currentTimeMillis() + CloudLogic.retryDelayMs(failures);
            if (failures == 3) say("msg.joad.cloud_offline", "No se pudo conectar con la nube. Se sigue jugando en local.");
        });
    }

    /** Aplica el estado que manda el servidor (hilo del cliente). */
    private static void apply(JsonObject body, JsonArray results) {
        CloudState s = state();
        if (!s.linked()) return;
        synchronized (s) {
            CloudLogic.removeAcked(s.pending, results);
            s.save();
        }
        if (results != null) {
            for (JsonElement e : results) {
                if (!e.isJsonObject()) continue;
                String err = CloudLogic.str(e.getAsJsonObject(), "error");
                if (("hourly_limit".equals(err) || "daily_earn_limit".equals(err)) && !limitHintShown) {
                    limitHintShown = true;
                    say("msg.joad.cloud_limit", "Llegaste al límite de monedas por hora de la nube. Las que pasen del límite no se suman.");
                }
            }
        }
        JsonObject st = body.has("state") && body.get("state").isJsonObject() ? body.getAsJsonObject("state") : body;
        applying = true;
        try {
            List<JsonObject> pending;
            synchronized (s) { pending = new ArrayList<>(s.pending); }
            if (st.has("coins") && st.has("owned") && st.get("owned").isJsonArray()) {
                Set<String> owned = new HashSet<>();
                for (JsonElement e : st.getAsJsonArray("owned")) if (e.isJsonPrimitive()) owned.add(e.getAsString());
                owned.addAll(CloudLogic.pendingItems(pending));
                long coins = CloudLogic.displayCoins(st.get("coins").getAsLong(), pending);
                long rev = CloudLogic.num(st, "profileRev");
                JsonObject profile = !profileDirty && rev > s.profileRev && st.has("profile") && st.get("profile").isJsonObject() ? st.getAsJsonObject("profile") : null;
                CosmeticsConfig.getInstance().applyCloud(owned, coins, profile);
                if (rev > s.profileRev) s.profileRev = rev;
            }
            if (st.has("missions") && st.get("missions").isJsonObject() && !missionsDirty) MissionManager.applyCloud(st.getAsJsonObject("missions"));
        } finally {
            applying = false;
        }
        failures = 0;
        nextTryAt = 0;
        lastPullAt = System.currentTimeMillis();
        s.lastSyncAt = lastPullAt;
        s.save();
    }

    // ------------------------------------------------------------ comandos
    public static void setEnabled(boolean on) {
        CloudState s = state();
        s.enabled = on;
        s.save();
        premiumTried = false;
        startupDone = false;
        nextTryAt = 0;
    }

    /** /joad desvincular: cierra la sesión en ESTE dispositivo (la cuenta y sus datos siguen en la nube). */
    public static void signOutDevice() {
        CloudState s = state();
        String token = s.deviceToken;
        if (token != null) io().submit(() -> { api().post("/devices/revoke", new JsonObject(), token); });
        s.forgetAccount();
        premiumTried = true; // no volver a vincular premium solo hasta reiniciar o /joad nube activar
        pollToken = null;
    }

    public static String statusLine() {
        CloudState s = state();
        if (!s.enabled) return Tr.of("msg.joad.cloud_status_off", "Nube: §cAPAGADA§f (beta). Actívala con §e/joad nube activar§f.");
        if (!s.linked()) return Tr.of("msg.joad.cloud_status_unlinked", "Nube: §aencendida§f, sin cuenta. Premium se vincula solo; si no eres premium usa §e/joad vincular§f.");
        String when = s.lastSyncAt == 0 ? "-" : Tr.f("msg.joad.cloud_ago", "hace %s min", Math.max(0, (System.currentTimeMillis() - s.lastSyncAt) / 60000));
        return Tr.f("msg.joad.cloud_status_linked", "Nube: §aencendida§f · cuenta §e%s§f · %s cambios por subir · última vez %s", s.accountLabel == null ? "?" : s.accountLabel, s.pending.size(), when);
    }
}
