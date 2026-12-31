# v3.7 "todo a Blender", tanda 2: rehace la capa divina Prisma (cape_prism_divine) con el esqueleto de DivineCapes.
# Uso: python3 capes_v3_gen.py <salida_bbmodels> <salida_texturas>
import math, random, colorsys
from PIL import Image
from cape_gen import build, CW, CH

def paint_prism():
    random.seed(5151)
    out = Image.new('RGBA', (CW, CH)); gl = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); inn = Image.new('RGBA', (CW, CH))
    S = 10  # vidriera de triángulos: cada celda de SxS se parte en dos por la diagonal
    for y in range(CH):
        for x in range(CW):
            cx, cy = x // S, y // S; fx, fy = (x % S) / S, (y % S) / S
            flip = (cx + cy) % 2
            tri = (fx > fy) if flip else (fx + fy > 1)
            lead = (x % S == 0) or (y % S == 0) or (abs(fx - fy) < 0.09 if flip else abs(fx + fy - 1) < 0.09)
            # el tono avanza en diagonal como la luz que pasa por un prisma
            h = ((cx * 0.6 + cy + tri * 0.5) / 11.0) % 1.0
            v = 0.78 + 0.22 * (1 - (fy if tri else fx))      # brillo de faceta
            if lead:
                c = (54, 50, 70)
            else:
                r, g, b = colorsys.hsv_to_rgb(h, 0.62, v); c = (int(r * 255), int(g * 255), int(b * 255))
                if (fx < 0.3 and fy < 0.3): c = tuple(min(255, int(k * 1.18)) for k in c)  # destello en la esquina
                gl.putpixel((x, y), (*c, 120))
            k = 1 + random.uniform(-0.04, 0.04)
            out.putpixel((x, y), (*[max(0, min(255, int(q * k))) for q in c], 255))
            inn.putpixel((x, y), (36, 30, 52, 255) if (x + y) % 7 else (52, 44, 74, 255))
    for y in range(CH):  # marco de plata
        for x in range(CW):
            if x < 2 or x >= CW - 2 or y < 3 or y >= CH - 3:
                v = 215 + random.randint(-15, 15); out.putpixel((x, y), (v, v, min(255, v + 20), 255)); gl.putpixel((x, y), (0, 0, 0, 0))
    return out, inn, gl, (220, 222, 240), (255, 255, 255)

def prism_extras(rows, sbox, TRIM, ACC, WHITE):
    # broche de cristal y un prisma que gira sobre la espalda
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.9, 1.9, 0.5), ACC, (0, 0, 45)), sbox((0, 23.0, 5.6), (1.0, 1.0, 0.3), TRIM, (0, 0, 45))]
    rows[2]['children'].append({'name': 'bob_spin_prism', 'origin': [0, 17.0, 5.6], 'rotation': [0, 0, 0], 'children': [
        sbox((0, 17.0, 5.6), (1.4, 2.6, 1.4), ACC, (0, 45, 0)), sbox((0, 18.6, 5.6), (0.8, 0.8, 0.8), ACC, (0, 45, 0)), sbox((0, 15.4, 5.6), (0.8, 0.8, 0.8), ACC, (0, 45, 0))]})
    # cristales que cuelgan del borde de abajo
    for i, x in enumerate((-4.3, -2.15, 0.0, 2.15, 4.3)):
        L = 2.2 if i % 2 == 0 else 1.5
        rows[7]['children'] += [sbox((x, 8.0 - L / 2, 4.1), (0.8, L, 0.8), ACC, (0, 45, 0)), sbox((x, 8.0 - L - 0.25, 4.1), (0.45, 0.5, 0.45), WHITE, (0, 45, 0))]
    # destellos de luz que caen
    rows[0]['_free'] = [{'name': 'fall%d_flicker_spark' % (i + 1), 'origin': [x, 20.0, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 20.0 - i, 6.0), (0.8, 0.25, 0.2), WHITE), sbox((x, 20.0 - i, 6.0), (0.25, 0.8, 0.2), WHITE)]} for i, x in enumerate((-3.6, 0.8, 3.4))]

if __name__ == '__main__':
    build('prism_divine', paint_prism, prism_extras)
