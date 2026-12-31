# v3.7 "todo a Blender", tanda 1: rehace las capas divinas Celestial y Aurora Divina con el esqueleto de DivineCapes.
# Uso: python3 capes_v2_gen.py <salida_bbmodels> <salida_texturas>
import math, random, colorsys
from PIL import Image
from cape_gen import build, flake, CW, CH

def paint_celestial():
    random.seed(4242)
    out = Image.new('RGBA', (CW, CH)); gl = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); inn = Image.new('RGBA', (CW, CH))
    for y in range(CH):
        for x in range(CW):
            t = y / (CH - 1)
            # cielo de noche que baja a un arcoíris pastel en diagonal
            base = (int(18 + 30 * t), int(16 + 10 * t), int(58 + 50 * t))
            band = (x * 0.6 + y) / (CW * 0.6 + CH)
            if band > 0.55:
                r, g, b = colorsys.hsv_to_rgb((band * 2.2) % 1.0, 0.45, 0.95); k = min(1, (band - 0.55) / 0.2) * 0.85
                base = tuple(int(base[i] * (1 - k) + (r, g, b)[i] * 255 * k) for i in range(3))
            k = 1 + random.uniform(-0.05, 0.05)
            out.putpixel((x, y), (*[max(0, min(255, int(v * k))) for v in base], 255))
            inn.putpixel((x, y), (40, 30, 90, 255) if (x + y) % 9 else (60, 46, 120, 255))
            if band > 0.55 and band < 0.95: gl.putpixel((x, y), (255, 255, 255, int(70 * min(1, (band - 0.55) / 0.2))))
    for _ in range(40):  # estrellas en la parte oscura
        x, y = random.randrange(3, CW - 3), random.randrange(6, CH - 10)
        if (x * 0.6 + y) / (CW * 0.6 + CH) < 0.6: flake(out, gl, x, y, (255, 250, 230), big=random.random() < 0.15)
    # luna creciente
    for y in range(8, 24):
        for x in range(8, 24):
            if (x - 16) ** 2 + (y - 16) ** 2 <= 49 and (x - 19) ** 2 + (y - 14) ** 2 > 36:
                out.putpixel((x, y), (255, 240, 190, 255)); gl.putpixel((x, y), (255, 255, 255, 230))
    for y in range(CH):  # ribete plateado
        for x in range(CW):
            if x < 2 or x >= CW - 2 or y < 3 or y >= CH - 3:
                v = 210 + random.randint(-15, 15); out.putpixel((x, y), (v, v, min(255, v + 25), 255))
    return out, inn, gl, (214, 220, 245), (255, 236, 150)

def celestial_extras(rows, sbox, TRIM, ACC, WHITE):
    free = []
    for i, (x, y) in enumerate(((-4.0, 20.0), (3.6, 18.5), (-1.0, 15.0), (2.0, 12.0))):
        free.append({'name': 'fall%d_flicker_star' % (i + 1), 'origin': [x, y, 6.0], 'rotation': [0, 0, 0], 'children': [
            sbox((x, y, 6.0), (0.9, 0.3, 0.2), WHITE), sbox((x, y, 6.0), (0.3, 0.9, 0.2), WHITE)]})
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.8, 1.8, 0.4), ACC, (0, 0, 45)), sbox((0, 23.0, 5.55), (0.8, 0.8, 0.3), WHITE, (0, 0, 45))]
    rows[2]['children'].append({'name': 'bob_spinz_star', 'origin': [0, 17.5, 4.9], 'rotation': [0, 0, 0], 'children': [
        sbox((0, 17.5, 4.9), (2.4, 0.5, 0.3), ACC), sbox((0, 17.5, 4.9), (0.5, 2.4, 0.3), ACC), sbox((0, 17.5, 5.0), (1.0, 1.0, 0.3), WHITE, (0, 0, 45))]})
    for x in (-4.2, -1.4, 1.4, 4.2): rows[7]['children'].append(sbox((x, 7.4, 4.1), (0.8, 0.8, 0.8), TRIM, (0, 0, 45)))
    rows[0]['_free'] = free

def paint_aurora():
    random.seed(909)
    out = Image.new('RGBA', (CW, CH)); gl = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); inn = Image.new('RGBA', (CW, CH))
    curt = [(0.36, 10, 5, 0.0), (0.47, 30, 5, 1.7), (0.8, 50, 4, 3.1)]   # (tono, altura, grosor, fase)
    for y in range(CH):
        for x in range(CW):
            t = y / (CH - 1); base = [int(6 + 10 * t), int(16 + 18 * t), int(34 + 22 * t)]
            g = 0.0; hue = 0.4
            for h, cy, th, ph in curt:
                yy = cy + 5 * math.sin(x * 0.16 + ph) + 2 * math.sin(x * 0.41 + ph * 2)
                d = (y - yy) / th
                if -0.6 < d < 3.2:   # cortina: borde de arriba brillante y rayos verticales que se apagan hacia abajo
                    a = (1 - d / 3.2 if d > 0 else 1 + d / 0.6) * (0.35 + 0.65 * (0.5 + 0.5 * math.sin(x * 0.9 + ph * 5)) ** 2)
                    if a > g: g, hue = a, h
            if g > 0:
                r, gg, b = colorsys.hsv_to_rgb(hue, 0.7, 1.0)
                base = [int(base[0] * (1 - g) + r * 255 * g), int(base[1] * (1 - g) + gg * 255 * g), int(base[2] * (1 - g) + b * 255 * g)]
                if g > 0.35: gl.putpixel((x, y), (*[int(v * 255) for v in (r, gg, b)], int(200 * g)))
            k = 1 + random.uniform(-0.05, 0.05)
            out.putpixel((x, y), (*[max(0, min(255, int(v * k))) for v in base], 255))
            inn.putpixel((x, y), (14, 40, 58, 255) if (x // 2 + y // 2) % 2 else (18, 48, 66, 255))
    for _ in range(22):
        x, y = random.randrange(2, CW - 2), random.randrange(4, 60)
        out.putpixel((x, y), (240, 250, 255, 255)); gl.putpixel((x, y), (255, 255, 255, 220))
    # montañas nevadas abajo
    for x in range(CW):
        top = int(80 - 9 * (1 - abs(((x % 30) - 15) / 15)) - 4 * (1 - abs((((x + 13) % 22) - 11) / 11)))
        for y in range(top, CH):
            snow = y - top < 4
            v = random.randint(-8, 8)
            out.putpixel((x, y), (230 + v, 240 + v, 250, 255) if snow else (64 + v, 84 + v, 118 + v, 255))
    for y in range(CH):
        for x in range(CW):
            if x < 2 or x >= CW - 2 or y < 3:
                v = random.randint(-12, 12); out.putpixel((x, y), (180 + v, 230 + v, 240, 255))
    return out, inn, gl, (190, 236, 244), (120, 255, 200)

def aurora_extras(rows, sbox, TRIM, ACC, WHITE):
    free = []
    for i, x in enumerate((-3.0, 0.5, 3.5)):
        free.append({'name': 'fall%d_flake' % (i + 1), 'origin': [x, 21.0, 5.8], 'rotation': [0, 0, 0], 'children': [
            sbox((x, 21.0 - i * 1.5, 5.8), (0.9, 0.25, 0.2), WHITE), sbox((x, 21.0 - i * 1.5, 5.8), (0.25, 0.9, 0.2), WHITE)]})
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.6, 2.2, 0.5), ACC, (0, 0, 0)), sbox((0, 23.0, 5.6), (0.7, 1.2, 0.3), WHITE)]
    # carámbanos de cristal colgando del borde
    for i, x in enumerate((-4.4, -2.2, 0.0, 2.2, 4.4)):
        L = 1.6 if i % 2 else 2.4
        rows[7]['children'] += [sbox((x, 8.0 - L / 2, 4.1), (0.7, L, 0.7), TRIM), sbox((x, 8.0 - L - 0.3, 4.1), (0.4, 0.6, 0.4), ACC)]
    rows[0]['_free'] = free

if __name__ == '__main__':
    build('celestial', paint_celestial, celestial_extras)
    build('aurora_divine', paint_aurora, aurora_extras)
