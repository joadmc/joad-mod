package com.joad.client;

import com.joad.client.render.BBModel;
import com.joad.client.render.DivineWings;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Cada ala divina/exclusiva tiene su proyecto de Blockbench, sus texturas y huesos de los dos lados. */
class BlockbenchWingsTest {
    private static final Path ASSETS = Path.of("src/common/resources/assets/joad");

    @Test void everyDivineWingHasABlockbenchModel() throws Exception {
        List<String> bad = new ArrayList<>();
        for (Map.Entry<String, String> e : DivineWings.models().entrySet()) {
            Path file = ASSETS.resolve("bbmodels/" + e.getValue() + ".bbmodel");
            if (!Files.exists(file)) { bad.add(e.getKey() + ": falta " + file); continue; }
            BBModel m;
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { m = BBModel.parse(r); }
            if (m.cubeCount() < 6) bad.add(e.getKey() + ": solo " + m.cubeCount() + " cubos");
            if (m.cubeCount() > 180) bad.add(e.getKey() + ": demasiados cubos para los FPS (" + m.cubeCount() + ")");
            boolean left = false, right = false;
            for (BBModel.Bone b : m.roots) { left |= b.side < 0 && b.is("arm"); right |= b.side > 0 && b.is("arm"); }
            if (!left || !right) bad.add(e.getKey() + ": faltan los huesos right_arm/left_arm");
            for (String t : new String[]{e.getValue(), e.getValue() + "_glow"})
                if (!Files.exists(ASSETS.resolve("textures/cosmetics/wings_bb/" + t + ".png"))) bad.add(e.getKey() + ": falta textura " + t);
        }
        assertEquals(15, DivineWings.models().size());
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }
}
