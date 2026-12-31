package com.joad.client.cloud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.joad.client.cosmetics.SafeFiles;

import java.io.File;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Estado de la nube en config/joad_cloud.json. La nube viene APAGADA: solo se activa con
 * /joad nube activar (o "enabled": true). Aquí solo se guarda el token de ESTE dispositivo
 * (nunca el login de la web ni contraseñas) y la cola de cambios que faltan por subir.
 */
public final class CloudState {
    /** Worker de Cloudflare (repo joadmc/joad-cloud). Las páginas /vincular y /mis-dispositivos viven en la misma dirección sin /api. */
    public static final String DEFAULT_API = "https://joad-cloud.joadmc.workers.dev/api";
    /** Dirección de pruebas anterior: si un archivo la tiene guardada se cambia por la nueva. */
    static final String OLD_API = "https://joad-cosmic-cosmetics.lovable.app/api/public/joad-api";
    /** Máximo de cambios guardados sin conexión (los más viejos no se tiran: se deja de jugar con la nube hasta subirlos). */
    public static final int MAX_PENDING = 2000;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = false;
    public String api = DEFAULT_API;
    /** ID de esta instalación (aleatorio, no dice nada de la persona). */
    public String installId = UUID.randomUUID().toString();
    /** Token de este dispositivo. Se puede revocar desde "Mis dispositivos" en la web. */
    public String deviceToken;
    /** Cómo se muestra la cuenta: correo enmascarado (j***@gmail.com) o "premium". */
    public String accountLabel;
    public boolean premium;
    /** Nombre y UUID de Minecraft con los que se vinculó este dispositivo. */
    public String linkedName, linkedUuid;
    /** true cuando ya se fusionó lo local con la nube en este dispositivo. */
    public boolean merged;
    /** true cuando los datos locales ya son una copia de la nube: entonces sus monedas no se vuelven a importar a otra cuenta. */
    public boolean localIsCloudCopy;
    public long profileRev;
    public long lastSyncAt;
    public final List<JsonObject> pending = new ArrayList<>();

    private transient File file;

    public boolean linked() { return deviceToken != null && !deviceToken.isEmpty(); }

    public static CloudState load(File file) {
        CloudState s = new CloudState();
        s.file = file;
        if (file == null || !file.exists()) { s.save(); return s; }
        try (Reader r = SafeFiles.reader(file)) {
            JsonObject j = JsonParser.parseReader(r).getAsJsonObject();
            if (j.has("enabled")) s.enabled = j.get("enabled").getAsBoolean();
            if (j.has("api") && j.get("api").isJsonPrimitive()) {
                String a = j.get("api").getAsString().trim();
                // solo https (o localhost para pruebas): así nadie manda el token a una web sin cifrar
                if (a.startsWith("https://") || a.startsWith("http://localhost") || a.startsWith("http://127.0.0.1")) s.api = a.replaceAll("/+$", "");
                if (OLD_API.equals(s.api)) s.api = DEFAULT_API;
            }
            if (j.has("installId")) s.installId = j.get("installId").getAsString();
            s.deviceToken = str(j, "deviceToken");
            s.accountLabel = str(j, "accountLabel");
            s.linkedName = str(j, "linkedName");
            s.linkedUuid = str(j, "linkedUuid");
            if (j.has("premium")) s.premium = j.get("premium").getAsBoolean();
            if (j.has("merged")) s.merged = j.get("merged").getAsBoolean();
            if (j.has("localIsCloudCopy")) s.localIsCloudCopy = j.get("localIsCloudCopy").getAsBoolean();
            if (j.has("profileRev")) s.profileRev = j.get("profileRev").getAsLong();
            if (j.has("lastSyncAt")) s.lastSyncAt = j.get("lastSyncAt").getAsLong();
            if (j.has("pending") && j.get("pending").isJsonArray()) {
                for (JsonElement e : j.getAsJsonArray("pending")) if (e.isJsonObject()) s.pending.add(e.getAsJsonObject());
            }
        } catch (Exception e) {
            SafeFiles.backupBroken(file);
        }
        return s;
    }

    private static String str(JsonObject j, String k) {
        return j.has(k) && j.get(k).isJsonPrimitive() ? j.get(k).getAsString() : null;
    }

    public synchronized void save() {
        if (file == null) return;
        JsonObject j = new JsonObject();
        j.addProperty("_info", "Joad Cosmetics: cuenta en la nube. No compartas este archivo: tiene el token de este dispositivo.");
        j.addProperty("enabled", enabled);
        j.addProperty("api", api);
        j.addProperty("installId", installId);
        if (deviceToken != null) j.addProperty("deviceToken", deviceToken);
        if (accountLabel != null) j.addProperty("accountLabel", accountLabel);
        if (linkedName != null) j.addProperty("linkedName", linkedName);
        if (linkedUuid != null) j.addProperty("linkedUuid", linkedUuid);
        j.addProperty("premium", premium);
        j.addProperty("merged", merged);
        j.addProperty("localIsCloudCopy", localIsCloudCopy);
        j.addProperty("profileRev", profileRev);
        j.addProperty("lastSyncAt", lastSyncAt);
        JsonArray p = new JsonArray();
        for (JsonObject e : pending) p.add(e);
        j.add("pending", p);
        try { SafeFiles.write(file, GSON.toJson(j)); } catch (Exception ignored) { }
    }

    /**
     * Olvida la cuenta en este dispositivo. Los datos locales se quedan (como copia), pero la cola se borra:
     * esos movimientos eran de esa cuenta y no deben subirse a otra.
     */
    public synchronized void forgetAccount() {
        deviceToken = null; accountLabel = null; linkedName = null; linkedUuid = null;
        premium = false; merged = false; profileRev = 0;
        pending.clear();
        save();
    }
}
