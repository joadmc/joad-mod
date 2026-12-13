package com.joad.client;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsRegistry;
import org.junit.jupiter.api.Test;
import java.io.FileReader;
import static org.junit.jupiter.api.Assertions.*;
class TranslationTest {
    private static JsonObject lang(String code) throws Exception {
        try (FileReader r = new FileReader("src/common/resources/assets/joad/lang/" + code + ".json")) {
            return JsonParser.parseReader(r).getAsJsonObject();
        }
    }
    @Test void everyCosmeticHasSpanishAndEnglishText() throws Exception {
        for (String code : new String[]{"es_es", "en_us"}) {
            JsonObject l = lang(code);
            for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
                assertTrue(l.has("cosmetic.joad." + it.getId()), code + " sin nombre: " + it.getId());
                assertTrue(l.has("cosmetic.joad." + it.getId() + ".desc"), code + " sin descripción: " + it.getId());
            }
        }
    }
    @Test void languagesHaveSameKeys() throws Exception {
        assertEquals(lang("en_us").keySet(), lang("es_es").keySet());
    }
}
