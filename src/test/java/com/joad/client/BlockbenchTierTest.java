package com.joad.client;

import com.joad.client.render.BBModel;
import com.joad.client.render.DivineModels;
import com.joad.client.render.TierModels;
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
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Todos los cosméticos Común, Raro, Épico, Legendario y Mítico (menos los emotes, que son animaciones del jugador)
 * tienen su proyecto de Blockbench en bbmodels/tier, con copia editable en blockbench/tier.
 */
class BlockbenchTierTest {
    private static final Path ASSETS = Path.of("src/common/resources/assets/joad");
    private static final Set<CosmeticRarity> LOW = EnumSet.of(CosmeticRarity.COMMON, CosmeticRarity.RARE, CosmeticRarity.EPIC,
        CosmeticRarity.LEGENDARY, CosmeticRarity.MYTHIC);

    private static TierModels.Kind kind(CosmeticCategory c) {
        return switch (c) {
            case WINGS -> TierModels.Kind.WINGS;
            case CAPES -> TierModels.Kind.CAPE;
            default -> TierModels.Kind.BODY;
        };
    }

    @Test void everyLowerRarityCosmeticHasABlockbenchModel() throws Exception {
        List<String> bad = new ArrayList<>();
        int n = 0;
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            if (it.getCategory() == CosmeticCategory.EMOTES || !LOW.contains(it.getRarity())) continue;
            n++;
            String id = it.getId();
            TierModels.Def d = TierModels.get(id);
            if (d == null) { bad.add(id + ": sin modelo de Blockbench"); continue; }
            if (d.kind() != kind(it.getCategory())) bad.add(id + ": tipo " + d.kind() + " no va con " + it.getCategory());
            Path file = ASSETS.resolve(TierModels.DIR + id + ".bbmodel");
            if (!Files.exists(file)) { bad.add(id + ": falta " + file); continue; }
            BBModel m;
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { m = BBModel.parse(r); }
            if (m.roots.isEmpty()) bad.add(id + ": sin grupos");
            if (m.cubeCount() < 3) bad.add(id + ": solo " + m.cubeCount() + " cubos");
            if (d.kind() == TierModels.Kind.BODY) {
                if (!DivineModels.has(id)) bad.add(id + ": DivineModels no lo dibuja");
                for (BBModel.Bone b : m.roots) if (!DivineModels.ANCHORS.containsKey(b.name)) bad.add(id + ": grupo raíz desconocido " + b.name);
            }
            if (d.kind() == TierModels.Kind.CAPE && (m.roots.size() != 1 || !m.roots.get(0).name.equals("cape"))) bad.add(id + ": la capa debe tener un único grupo raíz 'cape'");
            if (!it.getIcon().getPath().equals("textures/cosmetics/icons/" + id + ".png")) bad.add(id + ": icono " + it.getIcon().getPath());
            if (!Files.exists(ASSETS.resolve("textures/cosmetics/icons/" + id + ".png"))) bad.add(id + ": falta el icono");
        }
        for (String t : new String[]{TierModels.TEX, TierModels.GLOW_TEX})
            if (!Files.exists(ASSETS.resolve(t))) bad.add("falta textura " + t);
        assertEquals(n, TierModels.DEFS.size(), "modelos sobrantes o que faltan");
        assertTrue(n >= 450, "solo " + n);
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test void editableCopiesExist() {
        List<String> bad = new ArrayList<>();
        for (String id : TierModels.DEFS.keySet()) {
            try (var s = Files.walk(Path.of("blockbench/tier"))) {
                if (s.noneMatch(p -> p.getFileName().toString().equals(id + ".bbmodel"))) bad.add(id);
            } catch (Exception e) { bad.add(id + ": " + e); }
        }
        assertTrue(bad.isEmpty(), "sin copia editable: " + bad);
    }
}
