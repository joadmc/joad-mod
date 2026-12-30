package com.joad.client.cosmetics;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Guardado seguro de los archivos del mod: se escribe en un archivo temporal y luego se cambia de golpe,
 * así un cierre o crash a mitad de guardado ya no deja el archivo vacío o roto (y no se pierden monedas).
 * Si un archivo está roto al cargarlo, se guarda una copia ".roto" antes de empezar de nuevo.
 */
public final class SafeFiles {
    private SafeFiles() {}

    public static void write(File file, String text) throws IOException {
        Path target = file.toPath();
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.writeString(tmp, text, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static Reader reader(File file) throws IOException {
        return Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8);
    }

    /** Copia un archivo que no se pudo leer para que nadie pierda sus datos al sobrescribirlo. */
    /** @return true si la copia se hizo (o no había archivo); false si falló y no conviene sobrescribirlo. */
    public static boolean backupBroken(File file) {
        try {
            if (!file.exists()) return true;
            Path b = file.toPath().resolveSibling(file.getName() + ".roto-" + System.currentTimeMillis());
            Files.copy(file.toPath(), b, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
