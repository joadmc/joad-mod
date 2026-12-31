package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/**
 * v3.6: códigos de la comunidad (se reparten en el Discord). Solo se guarda el hash SHA-256 del código,
 * así el código no se puede leer en el repositorio público. Cada código se canjea una vez por partida.
 */
public final class CommunityCodes {
    private CommunityCodes() {}

    /** hash SHA-256 del código en mayúsculas → cosmético que regala. */
    private static final Map<String, String> CODES = Map.of(
        "a8857db0d65c11fafae340df35284a6ce32246c97a8991f0cc6c9890ce31390b", "cape_community"
    );

    public enum Result { OK, ALREADY, INVALID, SERVER }

    public static String hash(String code) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(code.trim().toUpperCase(java.util.Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    /** Hash → cosmético (para el catálogo que usa el servidor de la nube). */
    public static Map<String, String> hashes() { return CODES; }

    /** Cosmético que da este código, o null si no es válido. */
    public static String itemFor(String code) {
        return code == null ? null : CODES.get(hash(code));
    }

    public static Result redeem(String code) {
        String item = itemFor(code);
        if (item == null) return Result.INVALID;
        if (ServerWallet.isActive()) return Result.SERVER;
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (cfg.isOwnedForReal(item) || !cfg.claimGrant("code_" + hash(code).substring(0, 12))) return Result.ALREADY;
        // el servidor de la nube vuelve a comprobar el código (solo guarda su hash, igual que el mod)
        cfg.unlock(item, "code:" + code.trim().toUpperCase(java.util.Locale.ROOT));
        return Result.OK;
    }
}
