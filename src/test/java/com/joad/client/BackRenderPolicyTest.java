package com.joad.client;
import com.joad.client.render.BackRenderPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BackRenderPolicyTest {
    @Test void cosmeticWingsReplaceElytra() {
        assertTrue(BackRenderPolicy.replaceVanillaWings(true,false,true,true), "con alas del mod no se dibujan los élitros");
        assertTrue(BackRenderPolicy.drawCosmeticWings(false,true), "las alas no desaparecen al ponerse élitros");
    }
    @Test void capeReplacesElytra() {
        assertTrue(BackRenderPolicy.replaceVanillaWings(true,true,false,true));
        assertTrue(BackRenderPolicy.replaceVanillaCape(true,true));
    }
    @Test void noCosmeticsKeepsVanillaElytra() { assertFalse(BackRenderPolicy.replaceVanillaWings(true,false,false,true)); }
    @Test void otherPlayersAreNotModified() {
        assertFalse(BackRenderPolicy.replaceVanillaCape(false,true));
        assertFalse(BackRenderPolicy.replaceVanillaWings(false,true,true,true));
    }
    @Test void noGliderKeepsCosmeticWings() {
        assertTrue(BackRenderPolicy.drawCosmeticWings(true,false));
        assertFalse(BackRenderPolicy.replaceVanillaWings(true,true,true,false));
    }
    @Test void wingsSitOutsideCapeAndArmor() {
        assertTrue(BackRenderPolicy.wingDepth(true,false) > 3.8F + 1.0F, "las alas deben quedar por fuera de la capa");
        assertTrue(BackRenderPolicy.wingDepth(false,true) > BackRenderPolicy.wingDepth(false,false), "con pechera las alas se separan");
    }
}
