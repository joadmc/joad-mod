package com.joad.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
/** Solid tailored seams, pockets, cuffs and shoe soles follow each animated limb. */
final class OutfitDetails {
    private OutfitDetails() {}
    private record Fabric(int shade, int edge) {}
    private static Fabric fabric(String id) {
        return switch (id) {
            case "outfit_knight" -> new Fabric(0xFF6A7080, 0xFFD8DFE8);
            case "outfit_cyber" -> new Fabric(0xFF0C1020, 0xFF36445C);
            case "outfit_steam" -> new Fabric(0xFF3A2414, 0xFFD9A437);
            case "outfit_wizard" -> new Fabric(0xFF2A1856, 0xFFFFC832);
            case "outfit_ninja" -> new Fabric(0xFF0E0E10, 0xFF55555E);
            case "outfit_frost" -> new Fabric(0xFF7FB8D6, 0xFFF4F8FF);
            case "outfit_inferno" -> new Fabric(0xFF100C14, 0xFF694438);
            default -> null;
        };
    }
    static void body(String id, PoseStack m, VertexConsumer vc, boolean glow, int l) {
        Fabric f = fabric(id); if (glow || f == null) return;
        for (int side = -1; side <= 1; side += 2) {
            m.pushPose(); m.translate(side * 1.9F, 1, -2.82F);
            m.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(side * 24));
            Models.bx(m, vc, -0.5F, -0.5F, -0.16F, 0.5F, 2.2F, 0.1F, f.edge(), l); m.popPose();
            float x = side * 3.1F;
            Models.bx(m, vc, x-0.12F, 3.3F, -2.76F, x+0.12F, 8.2F, -2.62F, f.shade(), l);
            Models.bx(m, vc, x-0.8F, 6.8F, -2.86F, x+0.8F, 7.05F, -2.68F, f.edge(), l);
            Models.bx(m, vc, x-0.6F, 7.1F, -2.8F, x+0.6F, 8.2F, -2.65F, f.shade(), l);
        }
    }
    static void arm(String id, PoseStack m, VertexConsumer vc, boolean glow, int l) {
        Fabric f = fabric(id); if (glow || f == null) return;
        Models.bx(m, vc, -3.55F, 8.7F, -2.55F, 1.55F, 9.15F, 2.55F, f.edge(), l);
        Models.bx(m, vc, -3.55F, 4.1F, -2.58F, 1.55F, 4.35F, -2.43F, f.shade(), l);
        Models.bx(m, vc, -3.65F, -1.3F, -2.65F, 1.65F, -1, -2.5F, f.edge(), l);
    }
    static void leg(String id, PoseStack m, VertexConsumer vc, boolean glow, int l) {
        Fabric f = fabric(id); if (glow || f == null) return;
        Models.bx(m, vc, -1.6F, 4.9F, -2.72F, 1.6F, 5.15F, -2.56F, f.shade(), l);
        Models.bx(m, vc, -2.5F, 10, -3, 2.5F, 11.85F, -2.4F, f.shade(), l);
        Models.bx(m, vc, -2.6F, 11.85F, -3.15F, 2.6F, 12.3F, 2.6F, f.shade(), l);
        Models.bx(m, vc, -2.62F, 11.6F, -3.17F, 2.62F, 11.85F, -2.5F, f.edge(), l);
    }
}
