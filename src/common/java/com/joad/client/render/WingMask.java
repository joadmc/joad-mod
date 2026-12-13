package com.joad.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Lee qué píxeles de la textura de alas son opacos para darles grosor 3D. */
public final class WingMask {
    private static final Map<Identifier, boolean[][]> CACHE = new HashMap<>();
    public static final int SIZE = 32;

    private WingMask() {}

    public static boolean[][] get(Identifier texture) {
        return CACHE.computeIfAbsent(texture, WingMask::load);
    }

    private static boolean[][] load(Identifier texture) {
        boolean[][] mask = new boolean[SIZE][SIZE];
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture);
             NativeImage img = NativeImage.read(in)) {
            int w = Math.min(SIZE, img.getWidth());
            int h = Math.min(SIZE, img.getHeight());
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    //? >=1.21.2
                    mask[y][x] = ((img.getPixel(x, y) >>> 24) & 0xFF) > 16;
                    //? else
                    mask[y][x] = ((img.getPixelRGBA(x, y) >>> 24) & 0xFF) > 16;
                    //? end
                }
            }
        } catch (Exception e) {
            return null;
        }
        return mask;
    }
}
