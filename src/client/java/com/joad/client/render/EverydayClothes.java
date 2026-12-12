package com.joad.client.render;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
/** Original articulated clothing inspired by the reference photos. */
final class EverydayClothes {
    private EverydayClothes() {}
    static boolean supports(String id) { return id.equals("outfit_tshirt") || id.equals("outfit_hoodie") || id.equals("outfit_puffer"); }
    static void draw(String id, Models.Slot slot, PoseStack m, VertexConsumer vc, boolean glow, int l) {
        if (glow || slot == Models.Slot.HEAD) return;
        boolean puffer = id.equals("outfit_puffer"), shirt = id.equals("outfit_tshirt");
        int fabric = puffer ? 0xFFF07830 : shirt ? 0xFF387ECC : 0xFF282A32;
        int shade = puffer ? 0xFFC24F20 : shirt ? 0xFF285DA1 : 0xFF17191F;
        int edge = puffer ? 0xFFFFA15E : shirt ? 0xFF64A3DF : 0xFF454851;
        if (slot == Models.Slot.BODY) {
            if (puffer) {
                for (int i=0; i<5; i++) {
                    float y=i*2.25F;
                    Models.bx(m, vc, -4.8F, y, -2.95F, 4.8F, y+2.05F, 2.95F, fabric, l);
                    Models.bx(m, vc, -4.7F, y+1.8F, -3, 4.7F, y+2.05F, -2.85F, shade, l);
                }
            } else {
                Models.bx(m, vc, -4.35F, 0.05F, -2.4F, 4.35F, 11.85F, 2.4F, fabric, l);
                Models.bx(m, vc, -4.45F, 11.15F, -2.5F, 4.45F, 11.85F, 2.5F, shade, l);
            }
            Models.bx(m, vc, -2.3F, -0.5F, -2.65F, 2.3F, 0.3F, -1.75F, edge, l);
            Models.bx(m, vc, -2.3F, -0.5F, 1.75F, 2.3F, 0.3F, 2.65F, edge, l);
            if (!shirt) {
                Models.bx(m, vc, -0.14F, 0.3F, -3.06F, 0.14F, 10.9F, -2.9F, 0xFFCFD2D8, l);
                Models.bx(m, vc, -0.3F, 2.3F, -3.2F, 0.3F, 3, -3.02F, 0xFFE3E6EA, l);
                for (int side=-1; side<=1; side+=2) {
                    float x=side*2.6F;
                    Models.bx(m, vc, x-1, 7.4F, -3.1F, x+1, 9.65F, -2.9F, shade, l);
                    Models.bx(m, vc, x-1, 7.4F, -3.18F, x+1, 7.65F, -3, edge, l);
                    if (!puffer) Models.bx(m, vc, side*1.2F-0.12F, 0.8F, -2.65F, side*1.2F+0.12F, 3.6F, -2.48F, 0xFFE9E5DC, l);
                }
                if (!puffer) {
                    Models.bx(m, vc, -3.4F, -0.9F, 2.42F, 3.4F, 2.3F, 3.3F, fabric, l);
                    Models.bx(m, vc, -2.7F, -0.8F, 3.3F, 2.7F, 1.45F, 3.65F, shade, l);
                }
            } else Models.bx(m, vc, -3.8F, 8.9F, -2.52F, -1.2F, 9.1F, -2.4F, shade, l);
        } else if (slot == Models.Slot.RARM || slot == Models.Slot.LARM) {
            float end=shirt?2:9.2F;
            if (puffer) for(int i=0;i<5;i++) {
                float y=-2.2F+i*2.25F;
                Models.bx(m, vc, -3.75F, y, -2.75F, 1.75F, y+2.05F, 2.75F, fabric, l);
                Models.bx(m, vc, -3.8F, y+1.8F, -2.78F, 1.8F, y+2.05F, -2.63F, shade, l);
            } else Models.bx(m, vc, -3.4F, -2.3F, -2.4F, 1.4F, end, 2.4F, fabric, l);
            Models.bx(m, vc, -3.5F, end-0.55F, -2.5F, 1.5F, end, 2.5F, shade, l);
        } else {
            Models.bx(m, vc, -2.3F, 0, -2.3F, 2.3F, 10.1F, 2.3F, 0xFF363E4D, l);
            Models.bx(m, vc, -1.75F, 1.1F, 2.3F, 1.75F, 3.25F, 2.5F, 0xFF29313F, l);
            Models.bx(m, vc, -1.7F, 5.15F, -2.45F, 1.7F, 5.38F, -2.3F, 0xFF252D39, l);
            Models.bx(m, vc, -2.4F, 9.55F, -2.95F, 2.4F, 11.8F, 2.4F, 0xFFE0E3E8, l);
            Models.bx(m, vc, -2.5F, 11.8F, -3.05F, 2.5F, 12.3F, 2.5F, 0xFF17191F, l);
            for(int i=0;i<3;i++) Models.bx(m, vc, -0.9F, 9.9F+i*0.45F, -3.02F, 0.9F, 10.08F+i*0.45F, -2.93F, 0xFF626874, l);
        }
    }
}
