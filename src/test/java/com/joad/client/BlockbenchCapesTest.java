package com.joad.client;

import com.joad.client.render.BBModel;
import com.joad.client.render.DivineCapes;
import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.cosmetics.CosmeticsRegistry;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Cada capa divina/exclusiva tiene su proyecto de Blockbench con las 8 filas de tela y sus texturas. */
class BlockbenchCapesTest {
    private static final Path ASSETS = Path.of("src/common/resources/assets/joad");

    @Test void everyDivineAndExclusiveCapeHasABlockbenchModel() throws Exception {
        List<String> bad = new ArrayList<>();
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            if (it.getCategory() != CosmeticCategory.CAPES) continue;
            boolean top = it.getRarity() == CosmeticRarity.DIVINE || it.getRarity() == CosmeticRarity.UNIQUE;
            if (top && !DivineCapes.has(it.getId())) bad.add(it.getId() + ": sin modelo de Blockbench");
        }
        for (Map.Entry<String, String> e : DivineCapes.models().entrySet()) {
            Path file = ASSETS.resolve("bbmodels/capes/" + e.getValue() + ".bbmodel");
            if (!Files.exists(file)) { bad.add(e.getKey() + ": falta " + file); continue; }
            BBModel m;
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { m = BBModel.parse(r); }
            if (m.cubeCount() < 25) bad.add(e.getKey() + ": solo " + m.cubeCount() + " cubos");
            int rows = 0;
            BBModel.Bone b = m.roots.isEmpty() ? null : m.roots.get(0);
            if (b == null || !b.name.equals("cape")) bad.add(e.getKey() + ": falta el hueso cape");
            else {
                for (BBModel.Bone cur = first(b, "row1"); cur != null; cur = first(cur, "row" + (rows + 1))) rows++;
                if (rows != 8) bad.add(e.getKey() + ": " + rows + " filas de tela en vez de 8");
            }
            for (String t : new String[]{e.getValue(), e.getValue() + "_glow"})
                if (!Files.exists(ASSETS.resolve("textures/cosmetics/capes_bb/" + t + ".png"))) bad.add(e.getKey() + ": falta textura " + t);
            if (CosmeticsRegistry.getItem(e.getKey()) == null) bad.add(e.getKey() + ": no existe en el catálogo");
        }
        assertEquals(19, DivineCapes.models().size());
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    private static BBModel.Bone first(BBModel.Bone b, String name) {
        for (BBModel.Bone c : b.children) if (c.name.equals(name)) return c;
        return null;
    }
}
