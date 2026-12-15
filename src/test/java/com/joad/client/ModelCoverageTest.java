package com.joad.client;
import com.joad.client.render.ArmorData;
import com.joad.client.render.CosmeticModels;
import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticsRegistry;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Cada cosmético a la venta debe tener un modelo que lo dibuje; si no, se compraría algo invisible. */
class ModelCoverageTest {
    @org.junit.jupiter.api.BeforeAll static void boot() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @Test void everyCosmeticHasAModel() {
        List<String> missing = new ArrayList<>();
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            String id = it.getId();
            // los Divinos y Exclusivos de Blockbench se dibujan con DivineModels antes que con cualquier otro modelo
            if (com.joad.client.render.DivineModels.has(id)) continue;
            boolean ok = switch (it.getCategory()) {
                case PETS -> CosmeticModels.pet(id) != null;
                case HATS, ACCESSORIES -> CosmeticModels.head(id) != null || CosmeticModels.isLegacyHead(id) || CosmeticModels.isTexturedHead(id);
                case AURAS -> CosmeticModels.aura(id) != null || CosmeticModels.isLegacyAura(id);
                case WINGS -> CosmeticModels.wings(id) != null || it.getIcon() != null;
                case HELMETS, CHESTPLATES, ARM_ARMOR, LEG_ARMOR -> ArmorData.get(id) != null;
                case CAPES, SPELLS, EMOTES -> true; // capas y hechizos tienen modelo genérico; emotes no son modelos
            };
            if (!ok) missing.add(it.getCategory() + ":" + id);
        }
        assertTrue(missing.isEmpty(), "sin modelo: " + missing);
    }
}
