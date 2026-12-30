package com.joad.client;

import com.joad.client.economy.CommunityCodes;
import com.joad.client.render.SlotRules;
import com.joad.client.render.Variants;
import com.joad.cosmetics.CosmeticCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class V36RulesTest {
    @Test
    void hatsAndHelmetsClash() {
        assertEquals(CosmeticCategory.HELMETS, SlotRules.clashOf(CosmeticCategory.HATS));
        assertEquals(CosmeticCategory.HATS, SlotRules.clashOf(CosmeticCategory.HELMETS));
        assertNull(SlotRules.clashOf(CosmeticCategory.WINGS));
    }

    @Test
    void armorHidesOnlyItsSlot() {
        assertFalse(SlotRules.visible(CosmeticCategory.HELMETS, true, true, false, false, false));
        assertTrue(SlotRules.visible(CosmeticCategory.HELMETS, false, true, false, false, false));
        assertTrue(SlotRules.visible(CosmeticCategory.WINGS, true, true, true, true, true));
        assertFalse(SlotRules.visible(CosmeticCategory.CHESTPLATES, true, false, true, false, false));
        assertTrue(SlotRules.visible(CosmeticCategory.CHESTPLATES, true, true, false, true, true));
    }

    @Test
    void variantsKeepAlphaAndOriginal() {
        int c = 0x80FF0000;
        assertEquals(c, Variants.apply(c, 0));
        for (int v = 1; v < Variants.count(); v++) assertEquals(0x80000000, Variants.apply(c, v) & 0xFF000000);
        assertNotEquals(c, Variants.apply(c, 2)); // azul no es rojo
    }

    @Test
    void wrongCodesGiveNothing() {
        assertNull(CommunityCodes.itemFor("NO-EXISTE"));
        assertNull(CommunityCodes.itemFor(""));
        assertEquals(64, CommunityCodes.hash("x").length());
    }

    @Test
    void communityCapeNeverInCratesOrShop() {
        assertNotNull(com.joad.cosmetics.CosmeticsRegistry.getItem("cape_community"));
        for (com.joad.cosmetics.CosmeticRarity r : com.joad.cosmetics.CosmeticRarity.values())
            for (com.joad.cosmetics.CosmeticItem it : com.joad.crate.CrateType.pool(r)) assertNotEquals("cape_community", it.getId());
        assertTrue(com.joad.cosmetics.CosmeticsRegistry.getItem("cape_community").isCrateOnly());
    }
}
