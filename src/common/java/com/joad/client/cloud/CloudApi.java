package com.joad.client.cloud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Llamadas HTTP a la API de Joad Cosmetics (y a Mojang para premium). Solo java.base, para que funcione
 * igual en Fabric, Forge, NeoForge y Android. (parseReader y no parseString: el Gson de 1.17 no lo tiene.) Nunca se registra el cuerpo ni el token en el log.
 */
public final class CloudApi {
    public static final String MOJANG_JOIN = "https://sessionserver.mojang.com/session/minecraft/join";
    public static final String USER_AGENT = "JoadCosmetics/3.8.0";

    /** Respuesta: status 0 = sin conexión. */
    public record Result(int status, JsonObject body) {
        public boolean ok() { return status >= 200 && status < 300; }
        public boolean offline() { return status == 0; }
        public String error() { return body != null && body.has("error") && body.get("error").isJsonPrimitive() ? body.get("error").getAsString() : null; }
    }

    private final String base;

    public CloudApi(String base) { this.base = base; }

    public Result get(String path, String token) { return call("GET", base + path, null, token); }

    public Result post(String path, JsonObject body, String token) { return call("POST", base + path, body, token); }

    /**
     * Premium: avisa a Mojang de que esta cuenta "entra" al servidor serverId. El token de Minecraft solo va a
     * sessionserver.mojang.com, nunca a nuestro backend; el backend luego pregunta a Mojang con hasJoined.
     */
    public static Result mojangJoin(String accessToken, String uuidNoDashes, String serverId) {
        JsonObject b = new JsonObject();
        b.addProperty("accessToken", accessToken);
        b.addProperty("selectedProfile", uuidNoDashes);
        b.addProperty("serverId", serverId);
        return call("POST", MOJANG_JOIN, b, null);
    }

    static Result call(String method, String url, JsonObject body, String token) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(8000);
            c.setReadTimeout(12000);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", USER_AGENT);
            c.setRequestProperty("Accept", "application/json");
            if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream o = c.getOutputStream()) { o.write(bytes); }
            }
            int status = c.getResponseCode();
            InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
            JsonObject json = null;
            if (in != null) {
                String text = readAll(in, 1 << 20);
                if (!text.isBlank()) {
                    try {
                        JsonElement e = JsonParser.parseReader(new java.io.StringReader(text));
                        if (e.isJsonObject()) json = e.getAsJsonObject();
                    } catch (Exception ignored) { }
                }
            }
            return new Result(status, json == null ? new JsonObject() : json);
        } catch (Exception e) {
            return new Result(0, new JsonObject());
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static String readAll(InputStream in, int max) throws java.io.IOException {
        try (InputStream s = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = s.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > max) break;
            }
            return out.toString(StandardCharsets.UTF_8);
        }
    }
}
