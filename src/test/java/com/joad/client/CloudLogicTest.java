package com.joad.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.joad.client.cloud.CloudLogic;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** v3.8.0: reglas de la nube que no necesitan Minecraft ni internet. */
class CloudLogicTest {
    @Test void everyEventHasItsOwnId() {
        assertNotEquals(CloudLogic.earn(10, "mena").get("id").getAsString(), CloudLogic.earn(10, "mena").get("id").getAsString());
    }

    @Test void oneEarnCannotAskForMoreThanTheLimit() {
        assertEquals(CloudLogic.MAX_EARN_EVENT, CloudLogic.earn(10_000_000, "hack").get("amount").getAsInt());
        assertEquals(0, CloudLogic.earn(-5, "hack").get("amount").getAsInt());
    }

    @Test void pendingChangesMoveTheShownBalance() {
        List<JsonObject> p = new ArrayList<>();
        p.add(CloudLogic.earn(500, "mission:walk"));
        p.add(CloudLogic.buy("wings_x", 300));
        p.add(CloudLogic.spend(100, "crate:COMMON"));
        assertEquals(100, CloudLogic.pendingCoinDelta(p));
        assertEquals(1100, CloudLogic.displayCoins(1000, p));
        assertEquals(0, CloudLogic.displayCoins(0, List.of(CloudLogic.spend(50, "x"))));
        assertTrue(CloudLogic.pendingItems(p).contains("wings_x"));
    }

    @Test void retryingDoesNotDuplicate() {
        List<JsonObject> p = new ArrayList<>();
        JsonObject a = CloudLogic.earn(10, "mena"), b = CloudLogic.earn(20, "mena");
        p.add(a); p.add(b);
        JsonArray results = new JsonArray();
        JsonObject r = new JsonObject();
        r.addProperty("id", a.get("id").getAsString());
        r.addProperty("ok", true);
        results.add(r);
        results.add(r.deepCopy()); // el servidor repite la respuesta: no pasa nada
        assertEquals(1, CloudLogic.removeAcked(p, results));
        assertEquals(1, p.size());
        assertEquals(b.get("id").getAsString(), p.get(0).get("id").getAsString());
        assertEquals(0, CloudLogic.removeAcked(p, null));
    }

    @Test void missionClaimedOnOnePcIsNotClaimableAgain() {
        // PC A cobró (1 vez, progreso 0); la nube aún tenía la misión completa sin cobrar
        assertArrayEquals(new long[]{1, 0}, CloudLogic.mergeMission(1, 0, 0, 1000));
        assertArrayEquals(new long[]{1, 0}, CloudLogic.mergeMission(0, 1000, 1, 0));
        // misma cantidad de cobros: gana el mayor progreso
        assertArrayEquals(new long[]{2, 70}, CloudLogic.mergeMission(2, 30, 2, 70));
    }

    @Test void maxMergeKeepsTheHighest() {
        Map<String, Long> m = CloudLogic.maxMerge(Map.of("a", 5L, "b", 1L), Map.of("a", 3L, "c", 9L));
        assertEquals(5L, m.get("a")); assertEquals(1L, m.get("b")); assertEquals(9L, m.get("c"));
    }

    @Test void backoffGrowsAndStops() {
        assertEquals(0, CloudLogic.retryDelayMs(0));
        assertTrue(CloudLogic.retryDelayMs(1) < CloudLogic.retryDelayMs(2));
        assertEquals(300_000, CloudLogic.retryDelayMs(50));
    }

    @Test void deviceNameIsShort() {
        assertTrue(CloudLogic.deviceName("Windows 11 with a very very long operating system name", "Minecraft").length() <= 40);
        assertEquals("PC · Minecraft", CloudLogic.deviceName("", "Minecraft"));
    }
}
