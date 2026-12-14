package com.joad.client;

import com.joad.client.render.BBModel;
import com.joad.client.render.DivineModels;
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
 * Los Divinos y Exclusivos de armaduras, sombreros, accesorios, mascotas, auras y hechizos tienen su proyecto
 * de Blockbench. Capas y alas tienen sus propios sistemas y no pasan por aquí.
 */
class BlockbenchDivineTest {
    private static final Path ASSETS = Path.of("src/common/resources/assets/joad");
    private static final Set<CosmeticCategory> CATS = EnumSet.of(CosmeticCategory.HELMETS, CosmeticCategory.CHESTPLATES,
        CosmeticCategory.ARM_ARMOR, CosmeticCategory.LEG_ARMOR, CosmeticCategory.HATS, CosmeticCategory.ACCESSORIES,
        CosmeticCategory.PETS, CosmeticCategory.AURAS, CosmeticCategory.SPELLS);

    private static boolean top(CosmeticItem it) {
        return it.getRarity() == CosmeticRarity.DIVINE || it.getRarity() == CosmeticRarity.UNIQUE;
    }

    @Test void everyDivineAndExclusiveHasABlockbenchModel() throws Exception {
        List<String> bad = new ArrayList<>();
        for (CosmeticItem it : CosmeticsRegistry.getAllItems())
            if (CATS.contains(it.getCategory()) && top(it) && !DivineModels.has(it.getId())) bad.add(it.getId() + ": sin modelo de Blockbench");
        for (String id : DivineModels.ids()) {
            CosmeticItem it = CosmeticsRegistry.getItem(id);
            if (it == null) { bad.add(id + ": no existe en el catálogo"); continue; }
            if (!CATS.contains(it.getCategory())) bad.add(id + ": categoría " + it.getCategory() + " no va con DivineModels");
            if (!top(it)) bad.add(id + ": no es Divino ni Exclusivo");
            Path file = ASSETS.resolve("bbmodels/divine/" + id + ".bbmodel");
            if (!Files.exists(file)) { bad.add(id + ": falta " + file); continue; }
            BBModel m;
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { m = BBModel.parse(r); }
            if (m.cubeCount() < 18) bad.add(id + ": solo " + m.cubeCount() + " cubos");
            if (m.roots.isEmpty()) bad.add(id + ": sin grupos");
            for (BBModel.Bone b : m.roots) if (!DivineModels.ANCHORS.containsKey(b.name)) bad.add(id + ": grupo raíz desconocido " + b.name);
            if (!Files.exists(Path.of("blockbench/divine/" + id + ".bbmodel"))) bad.add(id + ": falta la copia editable en blockbench/divine");
        }
        for (String t : new String[]{"atlas", "atlas_glow"})
            if (!Files.exists(ASSETS.resolve("textures/cosmetics/divine/" + t + ".png"))) bad.add("falta textura " + t);
        assertEquals(53, DivineModels.ids().size());
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test void armorPiecesUseTheirOwnBodyParts() throws Exception {
        String[][] want = {{"_head", "head"}, {"_chest", "body"}, {"_arm", "right_arm", "left_arm"}, {"_leg", "right_leg", "left_leg"}};
        for (String set : new String[]{"armor_celestial_divine", "armor_dragon_god_divine"}) {
            for (String[] w : want) {
                BBModel m;
                try (Reader r = Files.newBufferedReader(ASSETS.resolve("bbmodels/divine/" + set + w[0] + ".bbmodel"), StandardCharsets.UTF_8)) { m = BBModel.parse(r); }
                List<String> names = new ArrayList<>();
                for (BBModel.Bone b : m.roots) names.add(b.name);
                assertEquals(List.of(w).subList(1, w.length), names, set + w[0]);
            }
        }
    }
}
