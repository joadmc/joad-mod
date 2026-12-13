package com.joad.client;
import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticRarity;
import com.joad.client.cosmetics.CosmeticsRegistry;
import com.joad.client.crate.CrateType;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class CatalogTest {
    @Test void divineCrateOnlyGivesDivine() {
        Random r = new Random(42);
        for (int i = 0; i < 2000; i++) assertEquals(CosmeticRarity.DIVINE, CrateType.DIVINE.roll(r).getRarity());
        for (CosmeticRarity x : CosmeticRarity.values())
            if (x != CosmeticRarity.DIVINE) assertEquals(0, CrateType.DIVINE.getChance(x), x.name());
    }
    @Test void divineCratePrefersUnownedItems() {
        List<CosmeticItem> all = CrateType.pool(CosmeticRarity.DIVINE);
        String keep = all.get(3).getId();
        Random r = new Random(7);
        for (int i = 0; i < 200; i++) assertEquals(keep, CrateType.DIVINE.rollPrize(r, id -> !id.equals(keep)).getId());
    }
    @Test void manyDivineItems() { assertTrue(CrateType.pool(CosmeticRarity.DIVINE).size() >= 25); }
    @Test void noClothingLeft() {
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) assertFalse(it.getId().startsWith("outfit_"), it.getId());
        for (CosmeticCategory c : CosmeticCategory.values()) assertNotEquals("OUTFITS", c.name());
    }
    @Test void everyCategoryHasADragon() {
        for (CosmeticCategory c : CosmeticCategory.values()) {
            boolean dragon = false;
            for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(c)) dragon |= it.getId().contains("dragon");
            assertTrue(dragon, "sin dragón en " + c);
        }
    }
    @Test void hatsCategoryIsFull() { assertTrue(CosmeticsRegistry.getCategoryItems(CosmeticCategory.HATS).size() >= 20); }
    @Test void everyIconExists() {
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            File f = new File("src/common/resources/assets/joad/" + it.getIcon().getPath());
            assertTrue(f.isFile(), "falta icono: " + f);
        }
    }
}
