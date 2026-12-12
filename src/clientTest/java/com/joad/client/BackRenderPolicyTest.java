package com.joad.client;
import com.joad.client.render.BackRenderPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BackRenderPolicyTest {
    @Test void capeAndGliderHaveOneOwner() {
        assertTrue(BackRenderPolicy.replaceVanillaWings(true,true,true));
        assertFalse(BackRenderPolicy.drawCosmeticWings(true,true));
        assertTrue(BackRenderPolicy.replaceVanillaCape(true,true));
    }
    @Test void unequippingCapeRestoresVanillaWings() { assertFalse(BackRenderPolicy.replaceVanillaWings(true,false,true)); }
    @Test void otherPlayersAreNotModified() {
        assertFalse(BackRenderPolicy.replaceVanillaCape(false,true));
        assertFalse(BackRenderPolicy.replaceVanillaWings(false,true,true));
    }
    @Test void noGliderKeepsCosmeticWings() {
        assertTrue(BackRenderPolicy.drawCosmeticWings(true,false));
        assertFalse(BackRenderPolicy.replaceVanillaWings(true,true,false));
    }
}
