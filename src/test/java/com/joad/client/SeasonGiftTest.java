package com.joad.client;

import static org.junit.jupiter.api.Assertions.*;

import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.cosmetics.SeasonGift;
import com.joad.crate.CrateType;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** v3.7: el regalo de Año Nuevo solo se entrega en sus fechas y nunca sale en cajas ni en la tienda. */
class SeasonGiftTest {
    @Test
    void fechas() {
        assertFalse(SeasonGift.active(LocalDate.of(2026, 12, 23)));
        assertTrue(SeasonGift.active(LocalDate.of(2026, 12, 24)));
        assertTrue(SeasonGift.active(LocalDate.of(2027, 1, 1)));
        assertTrue(SeasonGift.active(LocalDate.of(2027, 1, 15)));
        assertFalse(SeasonGift.active(LocalDate.of(2027, 1, 16)));
        assertFalse(SeasonGift.active(null));
    }

    @Test
    void objetosExistenYNoSalenEnCajas() {
        for (String id : SeasonGift.ITEMS) {
            CosmeticItem it = CosmeticsRegistry.getItem(id);
            assertNotNull(it, id);
            assertTrue(CosmeticsRegistry.isCodeOnly(id), id);
            assertFalse(CrateType.pool(it.getRarity()).contains(it), id + " en cajas");
        }
    }
}
