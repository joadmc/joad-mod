package com.joad.client;
import com.joad.client.crate.CrateType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CratePriceTest {
    @Test void divineCrateCostsFifteenThousandModCoins() { assertEquals(15000,CrateType.DIVINE.getPrice()); }
}
