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
    @Test void wingsSitOutsideCapeAndArmor() {
        assertTrue(BackRenderPolicy.wingDepth(true,false) > 3.8F + 1.0F, "las alas deben quedar por fuera de la capa");
        assertTrue(BackRenderPolicy.wingDepth(false,true) > BackRenderPolicy.wingDepth(false,false), "con pechera las alas se separan");
    }
}
