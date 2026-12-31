# v3.7 "todo a Blender", tanda 3: rehace 8 capas divinas/únicas que eran planas (mismos IDs), con el esqueleto de DivineCapes.
# Uso: python3 capes_v4_gen.py <salida_bbmodels> <salida_texturas> [nombre ...]
import math, random, colorsys, sys
from PIL import Image
from cape_gen import build, flake, CW, CH

def canvas(): return Image.new('RGBA', (CW, CH)), Image.new('RGBA', (CW, CH)), Image.new('RGBA', (CW, CH), (0, 0, 0, 0))
def cl(c): return tuple(max(0, min(255, int(v))) for v in c)
def mix(a, b, t): return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))
def hsv(h, s, v): return tuple(int(k * 255) for k in colorsys.hsv_to_rgb(h % 1, s, v))
def noise(seed, sc):
    random.seed(seed); g = {}
    def n(x, y):
        x, y = x / sc, y / sc; xi, yi = int(math.floor(x)), int(math.floor(y)); fx, fy = x - xi, y - yi
        def r(i, j):
            if (i, j) not in g: g[(i, j)] = random.random()
            return g[(i, j)]
        sx, sy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
        return (r(xi, yi) * (1 - sx) + r(xi + 1, yi) * sx) * (1 - sy) + (r(xi, yi + 1) * (1 - sx) + r(xi + 1, yi + 1) * sx) * sy
    return n
def put(o, x, y, c, k=0.05):
    if 0 <= x < CW and 0 <= y < CH: o.putpixel((x, y), (*cl([v * (1 + random.uniform(-k, k)) for v in c]), 255))
def glo(g, x, y, c, a):
    if 0 <= x < CW and 0 <= y < CH: g.putpixel((x, y), (*cl(c), int(a)))
def border(o, g, c, gl=None, w=2):
    for y in range(CH):
        for x in range(CW):
            if x < w or x >= CW - w or y < w + 1 or y >= CH - w - 1:
                put(o, x, y, c, 0.07)
                if gl: glo(g, x, y, gl, 200)
def lining(inn, a, b):
    for y in range(CH):
        for x in range(CW): inn.putpixel((x, y), (*(a if (x + y) % 7 else b), 255))
def coin(o, g, cx, cy, r, glow=True):
    for y in range(cy - r, cy + r + 1):
        for x in range(cx - r, cx + r + 1):
            d = math.hypot(x - cx, y - cy)
            if d <= r + 0.3:
                c = (255, 214, 70) if d < r - 1.2 else (190, 120, 20)
                if abs(x - cx) <= max(1, r // 3) and abs(y - cy) <= max(1, r // 3) and r >= 4: c = (255, 245, 170)   # el ● del centro
                if x < cx and y < cy and d < r - 1.2: c = (255, 232, 120)
                put(o, x, y, c, 0.03)
                if glow: glo(g, x, y, (255, 220, 120), 150 if d < r - 1.2 else 60)

# ---------------------------------------------------------------- Solar Divina: sol vivo con rayos arcoíris
def paint_solar():
    o, inn, g = canvas(); random.seed(11); cx, cy = 30, 30
    for y in range(CH):
        for x in range(CW):
            t = y / CH; c = mix((255, 150, 40), (120, 20, 40), t)
            a = math.atan2(y - cy, x - cx); d = math.hypot(x - cx, y - cy)
            ray = (math.cos(a * 12) > 0.55) and 11 < d < 40
            if ray: c = mix(c, hsv(a / (2 * math.pi), 0.55, 1.0), 0.75 * max(0, 1 - (d - 11) / 29)); glo(g, x, y, (255, 255, 255), 150 * max(0, 1 - (d - 11) / 29))
            if d < 10: c = mix((255, 252, 220), (255, 200, 60), d / 10); glo(g, x, y, (255, 240, 180), 230)
            elif d < 11.5: c = (255, 130, 30); glo(g, x, y, (255, 200, 100), 200)
            put(o, x, y, c)
    for x in range(CW):   # olas de calor abajo
        for k in range(3):
            y = int(76 + k * 6 + 2 * math.sin(x * 0.35 + k))
            put(o, x, y, (255, 190, 80)); glo(g, x, y, (255, 220, 140), 120)
    border(o, g, (255, 200, 70), (255, 230, 150)); lining(inn, (110, 30, 20), (140, 46, 24))
    return o, inn, g, (255, 196, 70), (255, 240, 170)
def solar_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.8, 1.8, 0.5), ACC, (0, 0, 45))]
    rows[2]['children'].append({'name': 'spinz_sun', 'origin': [0, 19.0, 4.8], 'rotation': [0, 0, 0], 'children': [
        sbox((0, 19.0, 4.8), (2.6, 2.6, 0.5), ACC), sbox((0, 19.0, 4.8), (2.6, 2.6, 0.5), ACC, (0, 0, 45))] +
        [sbox((math.cos(k * math.pi / 4) * 2.6, 19.0 + math.sin(k * math.pi / 4) * 2.6, 4.75), (1.4, 0.4, 0.3), TRIM, (0, 0, k * 45)) for k in range(8)]})
    for i, x in enumerate((-4.2, -1.4, 1.4, 4.2)):
        rows[7]['children'] += [sbox((x, 7.4, 4.1), (0.9, 1.2, 0.6), TRIM), sbox((x, 6.5, 4.1), (0.5, 0.6, 0.4), ACC)]
    rows[0]['_free'] = []

# ---------------------------------------------------------------- Cosmos Divina: nebulosas, estrellas y anillo galáctico
def paint_cosmos():
    o, inn, g = canvas(); n1, n2 = noise(21, 9), noise(22, 4); random.seed(23); cx, cy = 30, 44
    for y in range(CH):
        for x in range(CW):
            v = n1(x, y) * 0.7 + n2(x, y) * 0.3
            c = mix((8, 6, 26), hsv(0.62 + 0.25 * n1(x + 40, y), 0.8, 0.85), max(0, v - 0.35) * 1.6)
            dx, dy = x - cx, (y - cy) * 1.0; d = math.hypot(dx, dy); a = math.atan2(dy, dx)
            arm = math.cos(2 * a - d * 0.32)    # brazos en espiral
            if d < 22 and arm > 0.4:
                k = (1 - d / 22) * (arm - 0.4) / 0.6; c = mix(c, (230, 210, 255), k * 0.9)
                if k > 0.25: glo(g, x, y, (255, 255, 255), 180 * k)
            if d < 3.5: c = (255, 250, 230); glo(g, x, y, (255, 255, 255), 240)
            put(o, x, y, c, 0.04)
    for _ in range(55): flake(o, g, random.randrange(3, CW - 3), random.randrange(5, CH - 5), (255, 255, 240), big=random.random() < 0.1)
    border(o, g, (200, 190, 255), (255, 255, 255)); lining(inn, (24, 16, 50), (36, 24, 70))
    return o, inn, g, (196, 186, 250), (255, 255, 255)
def cosmos_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.6, 1.6, 0.5), ACC, (0, 0, 45))]
    ring = [sbox((math.cos(k * math.pi / 6) * 3.6, 16.6 + math.sin(k * math.pi / 6) * 3.6, 4.9), (1.6, 0.45, 0.3), ACC, (0, 0, k * 30 + 90)) for k in range(12)]
    rows[3]['children'].append({'name': 'spinz_galaxy_ring', 'origin': [0, 16.6, 4.9], 'rotation': [0, 0, 0], 'children': ring})
    rows[0]['_free'] = [{'name': 'fall%d_flicker_star' % (i + 1), 'origin': [x, 20.0, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 21.0 - i * 1.6, 6.0), (0.8, 0.25, 0.2), WHITE), sbox((x, 21.0 - i * 1.6, 6.0), (0.25, 0.8, 0.2), WHITE)]} for i, x in enumerate((-3.8, 0.6, 3.6))]

# ---------------------------------------------------------------- Fénix Divina: un fénix de fuego arcoíris y llamas que suben
def paint_phoenix():
    o, inn, g = canvas(); nz = noise(31, 5); random.seed(33)
    def bird(x, y):   # silueta: cuerpo, alas que suben en arco con plumas, cola de tres plumas
        X, Y = x - 30, y - 36; ax = abs(X)
        body = (X / 3.2) ** 2 + (Y / 8) ** 2 < 1
        head = math.hypot(X, Y + 11) < 2.6 or (ax < 1 and -17 < Y < -12)
        top = -6 - ax * 0.95 + ax * ax * 0.012
        bot = top + 7 - ax * 0.12 + (3 if (ax // 3) % 2 else 0) * (ax > 8)
        wing = 2 < ax < 28 and top < Y < bot
        tail = 6 < Y < 40 and min(abs(X), abs(X - (Y - 6) * 0.35), abs(X + (Y - 6) * 0.35)) < 1.2 + (Y - 6) * 0.05
        return body or head or wing or tail
    for y in range(CH):
        for x in range(CW):
            t = y / CH; c = mix((40, 8, 20), (120, 24, 10), t)
            fl = nz(x, y * 0.6) + (t - 0.55) * 1.6    # llamas desde abajo
            if fl > 0.75: c = mix(c, (255, 120, 20), min(1, (fl - 0.75) * 3)); glo(g, x, y, (255, 170, 60), 120 * min(1, (fl - 0.75) * 3))
            if bird(x, y):
                c = hsv(0.0 + 0.16 * (1 - abs(x - 30) / 30) + 0.05 * math.sin(y * 0.3), 0.85, 1.0)
                if not (bird(x - 1, y) and bird(x + 1, y) and bird(x, y - 1) and bird(x, y + 1)): c = (255, 236, 150)
                glo(g, x, y, c, 170)
            put(o, x, y, c)
    for (x, y) in ((29, 25), (31, 25)): put(o, x, y, (60, 10, 10), 0)   # ojo
    border(o, g, (255, 170, 60), (255, 200, 120)); lining(inn, (70, 14, 12), (96, 22, 14))
    return o, inn, g, (255, 168, 60), (255, 230, 140)
def phoenix_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.8, 1.4, 0.5), ACC), sbox((0, 24.2, 5.2), (0.5, 1.4, 0.4), ACC, (0, 0, 15)), sbox((-0.6, 24.0, 5.2), (0.5, 1.2, 0.4), TRIM, (0, 0, 35)), sbox((0.6, 24.0, 5.2), (0.5, 1.2, 0.4), TRIM, (0, 0, -5))]
    for i, x in enumerate((-4.3, -2.2, 0.0, 2.2, 4.3)):
        L = 1.4 if i % 2 else 2.2
        rows[7]['children'].append({'name': 'flicker_flame%d' % i, 'origin': [x, 8.0, 4.1], 'rotation': [0, 0, 0], 'children': [
            sbox((x, 8.0 - L / 2, 4.1), (0.9, L, 0.6), TRIM), sbox((x, 8.0 - L - 0.3, 4.1), (0.45, 0.7, 0.4), ACC)]})
    rows[0]['_free'] = [{'name': 'fall%d_ember' % (i + 1), 'origin': [x, 20.0, 5.9], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 20.0 - i * 1.3, 5.9), (0.45, 0.45, 0.45), ACC, (0, 0, 45))]} for i, x in enumerate((-3.4, -0.6, 2.4, 4.0))]

# ---------------------------------------------------------------- Luz Estelar Divina: constelaciones y estrellas que parpadean
def paint_starlight():
    o, inn, g = canvas(); random.seed(41); nz = noise(42, 12)
    for y in range(CH):
        for x in range(CW):
            c = mix((6, 10, 40), (20, 30, 80), nz(x, y)); put(o, x, y, c, 0.03)
    cons = [[(10, 12), (18, 16), (26, 11), (33, 18), (40, 14)], [(14, 40), (22, 34), (30, 42), (38, 36), (46, 44), (40, 52)], [(12, 70), (20, 64), (28, 72), (36, 66), (48, 74)]]
    for pts in cons:
        for (a, b) in zip(pts, pts[1:]):
            for k in range(30):
                x = int(a[0] + (b[0] - a[0]) * k / 30); y = int(a[1] + (b[1] - a[1]) * k / 30)
                put(o, x, y, (120, 140, 220), 0.02); glo(g, x, y, (200, 210, 255), 80)
        for (x, y) in pts: flake(o, g, x, y, (255, 255, 255), big=True)
    for _ in range(40): flake(o, g, random.randrange(3, CW - 3), random.randrange(5, CH - 5), (255, 250, 230))
    border(o, g, (230, 236, 255), (255, 255, 255)); lining(inn, (16, 20, 56), (26, 30, 74))
    return o, inn, g, (226, 232, 255), (255, 255, 255)
def starlight_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (0.6, 2.0, 0.4), WHITE), sbox((0, 23.0, 5.3), (2.0, 0.6, 0.4), WHITE)]
    for r, (x, y) in ((1, (-2.0, 21.4)), (3, (3.2, 17.6)), (5, (-2.6, 13.0)), (6, (2.4, 11.0))):
        rows[r]['children'].append({'name': 'flicker_star%d' % r, 'origin': [x, y, 4.6], 'rotation': [0, 0, 0], 'children': [
            sbox((x, y, 4.6), (1.2, 0.35, 0.3), WHITE), sbox((x, y, 4.6), (0.35, 1.2, 0.3), WHITE)]})
    rows[0]['_free'] = []

# ---------------------------------------------------------------- Luz Eterna Divina: rayos de luz que bajan de un halo, bordes arcoíris
def paint_eternal():
    o, inn, g = canvas(); random.seed(51)
    for y in range(CH):
        for x in range(CW):
            c = mix((255, 250, 238), (220, 214, 236), y / CH)
            a = math.atan2(y + 6, x - 30)
            if math.cos(a * 18) > 0.6: c = mix(c, (255, 244, 200), 0.7); glo(g, x, y, (255, 255, 255), 70 * (1 - y / CH))
            d = math.hypot(x - 30, (y - 14) * 1.6)
            if 6 < d < 9: c = (255, 220, 110); glo(g, x, y, (255, 255, 255), 230)
            put(o, x, y, c, 0.025)
    for _ in range(20): flake(o, g, random.randrange(4, CW - 4), random.randrange(28, CH - 6), (255, 230, 150))
    for y in range(CH):   # borde arcoíris (el juego lo hace girar)
        for x in range(CW):
            if x < 3 or x >= CW - 3 or y < 4 or y >= CH - 4:
                put(o, x, y, hsv((x + y) / 40, 0.5, 1.0), 0.02); glo(g, x, y, (255, 255, 255), 230)
    lining(inn, (232, 226, 246), (214, 206, 236))
    return o, inn, g, (255, 226, 140), (255, 255, 255)
def eternal_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.7, 1.7, 0.5), ACC, (0, 0, 45))]
    halo = [sbox((math.cos(k * math.pi / 5) * 3.0, 27.2, 3.6 + math.sin(k * math.pi / 5) * 1.4), (1.3, 0.45, 0.45), TRIM, (0, -math.degrees(k * math.pi / 5) - 90, 0)) for k in range(10)]
    rows[0]['_free'] = [{'name': 'bob_spin_halo', 'origin': [0, 27.2, 3.6], 'rotation': [0, 0, 0], 'children': halo}] + [
        {'name': 'fall%d_flicker_orb' % (i + 1), 'origin': [x, 20.0, 5.9], 'rotation': [0, 0, 0], 'children': [sbox((x, 19.5 - i * 1.5, 5.9), (0.55, 0.55, 0.55), WHITE, (45, 0, 45))]}
        for i, x in enumerate((-3.6, 0.0, 3.6))]

# ---------------------------------------------------------------- Rey Joad: terciopelo rojo, armiño y la moneda ●
def paint_king():
    o, inn, g = canvas(); random.seed(61)
    for y in range(CH):
        for x in range(CW):
            c = (150, 18, 30) if (x // 3 + y // 3) % 2 else (136, 14, 26)     # terciopelo
            c = mix(c, (90, 6, 16), 0.25 * (1 + math.sin(x * 0.5)) / 2)
            put(o, x, y, c, 0.04)
    for y in range(CH):   # armiño: blanco con colitas negras
        for x in range(CW):
            if x < 6 or x >= CW - 6 or y >= CH - 8:
                put(o, x, y, (246, 244, 236), 0.03)
                if (x * 7 + y * 3) % 23 == 0: put(o, x, y, (20, 20, 24), 0); put(o, x, y + 1, (20, 20, 24), 0)
    coin(o, g, 30, 40, 12)
    for (x0, y0) in ((30, 22),):   # corona pequeña sobre la moneda
        for dx in range(-7, 8):
            for dy in range(0, 4): put(o, x0 + dx, y0 + dy, (255, 200, 60), 0.03)
        for dx in (-7, -3, 0, 3, 7):
            for dy in range(1, 4 if dx else 5): put(o, x0 + dx, y0 - dy, (255, 210, 70), 0.03)
        for dx in (-3, 3): put(o, x0 + dx, y0 + 1, (60, 200, 120)); 
        put(o, x0, y0 + 1, (220, 40, 60))
    for x in range(CW):
        for y in range(0, 3): put(o, x, y, (255, 200, 60))
    lining(inn, (110, 10, 22), (130, 16, 28))
    return o, inn, g, (255, 196, 64), (255, 236, 140)
def king_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.2, 5.0), (11.4, 1.6, 1.8), WHITE)] + [sbox((x, 23.2, 5.95), (0.4, 0.6, 0.1), TRIM) for x in (-4.5, -1.5, 1.5, 4.5)]
    rows[0]['children'] += [sbox((0, 22.4, 6.0), (1.8, 1.8, 0.5), ACC, (0, 0, 45))]
    rows[0]['_free'] = [{'name': 'fall%d_coin' % (i + 1), 'origin': [x, 21.0, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 21.0 - i * 1.4, 6.0), (1.0, 1.0, 0.25), ACC), sbox((x, 21.0 - i * 1.4, 6.15), (0.4, 0.4, 0.1), WHITE)]} for i, x in enumerate((-3.8, -0.4, 3.0, 4.4))]

# ---------------------------------------------------------------- Lluvia de Monedas: monedas que caen y un montón abajo
def paint_coinrain():
    o, inn, g = canvas(); random.seed(71)
    for y in range(CH):
        for x in range(CW): put(o, x, y, mix((24, 60, 44), (10, 30, 24), y / CH), 0.04)
    for x in range(CW):   # estelas de lluvia
        if x % 5 == 2:
            for y in range(random.randrange(0, 30), CH, 1):
                if (y + x * 3) % 9 < 3: put(o, x, y, (60, 110, 70), 0.03)
    for _ in range(22): coin(o, g, random.randrange(5, CW - 5), random.randrange(6, 74), random.choice((2, 3, 3, 4)))
    for x in range(CW):   # montón de monedas
        top = int(80 - 6 * math.exp(-((x - 30) / 14) ** 2) - 2 * math.sin(x * 0.7))
        for y in range(top, CH):
            c = (255, 210, 70) if (y - top + (x % 4 == 0)) % 3 else (190, 120, 20); put(o, x, y, c, 0.05)
            if y - top < 2: glo(g, x, y, (255, 230, 140), 150)
    border(o, g, (255, 200, 70), (255, 230, 150)); lining(inn, (18, 44, 32), (26, 56, 40))
    return o, inn, g, (255, 200, 70), (255, 240, 170)
def coinrain_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.7, 1.7, 0.4), ACC), sbox((0, 23.0, 5.5), (0.7, 0.7, 0.2), WHITE)]
    for i, x in enumerate((-3.6, -1.2, 1.2, 3.6)):   # monedas en relieve sobre el montón
        rows[7]['children'] += [sbox((x, 9.0 + (i % 2) * 0.5, 4.6), (1.2, 1.2, 0.3), ACC)]
    rows[0]['_free'] = [{'name': 'fall%d_coin' % (i + 1), 'origin': [x, 22.0, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 22.0 - i * 1.2, 6.0), (1.1, 1.1, 0.25), ACC), sbox((x, 22.0 - i * 1.2, 6.15), (0.4, 0.4, 0.1), WHITE)]} for i, x in enumerate((-4.0, -2.0, 0.4, 2.6, 4.2))]

# ---------------------------------------------------------------- Agujero Negro: disco de acreción de fuego que gira
def paint_blackhole():
    o, inn, g = canvas(); random.seed(81); cx, cy = 30, 42
    for y in range(CH):
        for x in range(CW):
            dx, dy = x - cx, y - cy; d = math.hypot(dx, dy); a = math.atan2(dy, dx)
            c = (6, 4, 14)
            if d > 26: c = mix((14, 8, 34), (30, 12, 60), random.random() * 0.3)
            ring = abs(math.hypot(dx, dy * 2.6) - 17)           # disco inclinado
            if ring < 4: k = 1 - ring / 4; c = mix(c, hsv(0.04 + 0.08 * (0.5 + 0.5 * math.sin(a * 3)), 0.9, 1.0), k); glo(g, x, y, (255, 170, 70), 230 * k)
            lens = abs(d - 10.5)                                  # anillo de luz curvada
            if lens < 1.6 and dy < 2: k = 1 - lens / 1.6; c = mix(c, (255, 220, 150), k); glo(g, x, y, (255, 220, 160), 220 * k)
            if d < 9: c = (0, 0, 0)
            put(o, x, y, c, 0.03)
    for _ in range(35):
        x, y = random.randrange(3, CW - 3), random.randrange(4, CH - 4)
        if math.hypot(x - cx, y - cy) > 24: flake(o, g, x, y, (230, 220, 255))
    border(o, g, (150, 110, 220), (220, 180, 255)); lining(inn, (12, 8, 24), (20, 12, 36))
    return o, inn, g, (150, 108, 216), (255, 160, 60)
def blackhole_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.6, 1.6, 0.5), TRIM, (0, 0, 45))]
    ring = [sbox((math.cos(k * math.pi / 7) * 4.0, 17.0 + math.sin(k * math.pi / 7) * 1.4, 5.0), (1.5, 0.5, 0.4), ACC, (0, 0, math.degrees(math.atan2(math.cos(k * math.pi / 7) * 1.4, -math.sin(k * math.pi / 7) * 4.0)))) for k in range(14)]
    rows[3]['children'].append({'name': 'spin_accretion', 'origin': [0, 17.0, 4.4], 'rotation': [0, 0, 0], 'children': ring})
    rows[3]['children'].append(sbox((0, 17.0, 4.6), (2.6, 2.6, 0.5), (13, 53) if False else TRIM, (0, 0, 45)))
    rows[0]['_free'] = []

ALL = {'solar_divine': (paint_solar, solar_extras), 'cosmos_divine': (paint_cosmos, cosmos_extras), 'phoenix_divine': (paint_phoenix, phoenix_extras),
       'starlight_divine': (paint_starlight, starlight_extras), 'eternal_light_divine': (paint_eternal, eternal_extras), 'joad_king': (paint_king, king_extras),
       'coin_rain': (paint_coinrain, coinrain_extras), 'black_hole': (paint_blackhole, blackhole_extras)}
# ================================================================ tanda 4
# ---------------------------------------------------------------- Emperador de Diamante: diamantes tallados arcoíris y corona de diamante
def paint_diamond():
    o, inn, g = canvas(); random.seed(91)
    for y in range(CH):
        for x in range(CW):
            c = mix((20, 60, 90), (8, 26, 50), y / CH)
            if (x + y) % 10 == 0 or (x - y) % 10 == 0: c = (110, 190, 230); glo(g, x, y, (160, 220, 255), 50)     # rejilla de diamante
            put(o, x, y, c, 0.04)
    def gem(cx, cy, r, h):
        for y in range(cy - r, cy + r + 1):
            for x in range(cx - r, cx + r + 1):
                d = abs(x - cx) + abs(y - cy)
                if d <= r:
                    c = hsv(h, 0.75, 1.0) if d < r else (255, 255, 255)
                    if x < cx and y < cy: c = mix(c, (255, 255, 255), 0.45)
                    if x > cx and y > cy: c = mix(c, (40, 60, 120), 0.3)
                    put(o, x, y, c, 0.02); glo(g, x, y, c, 110 if d < r else 170)
    gem(30, 42, 11, 0.52)
    for i, (x, y) in enumerate(((12, 66), (48, 66), (30, 76), (12, 24), (48, 24))): gem(x, y, 4, i / 5)
    for dx in range(-8, 9):   # corona
        for dy in range(0, 3): put(o, 30 + dx, 20 + dy, (220, 240, 255))
    for dx in (-8, -4, 0, 4, 8):
        for dy in range(1, 5 if dx else 7): put(o, 30 + dx, 20 - dy, (200, 240, 255)); glo(g, 30 + dx, 20 - dy, (255, 255, 255), 160)
    border(o, g, (200, 240, 255), (255, 255, 255)); lining(inn, (10, 34, 60), (16, 46, 78))
    return o, inn, g, (196, 236, 255), (255, 255, 255)
def diamond_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.3, 5.2), (2.8, 0.8, 0.6), ACC)] + [sbox((x, 24.1 + (0.4 if x == 0 else 0), 5.2), (0.6, 1.0 + (0.6 if x == 0 else 0), 0.5), ACC) for x in (-1.2, 0, 1.2)]
    rows[3]['children'].append({'name': 'spin_diamond', 'origin': [0, 17.0, 5.2], 'rotation': [0, 0, 0], 'children': [
        sbox((0, 17.0, 5.2), (1.6, 1.6, 1.6), WHITE, (45, 0, 45))]})
    rows[0]['_free'] = [{'name': 'fall%d_flicker_shard' % (i + 1), 'origin': [x, 21.0, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 20.5 - i * 1.5, 6.0), (0.55, 0.55, 0.55), WHITE, (45, 0, 45))]} for i, x in enumerate((-3.8, -0.5, 3.2))]

# ---------------------------------------------------------------- Infinito: arcoíris sin fin y símbolo ∞ que brilla
def paint_infinity():
    o, inn, g = canvas(); random.seed(101)
    for y in range(CH):
        for x in range(CW):
            c = hsv((y * 1.2 + x * 0.6) / 70, 0.55, 0.95); put(o, x, y, c, 0.03)
    for k in range(700):   # lemniscata
        t = k / 700 * 2 * math.pi; d = 1 + math.sin(t) ** 2
        x = 30 + 20 * math.cos(t) / d; y = 42 + 20 * math.sin(t) * math.cos(t) / d
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                put(o, int(x) + dx, int(y) + dy, (255, 255, 255), 0); glo(g, int(x) + dx, int(y) + dy, (255, 255, 255), 240)
    for _ in range(30): flake(o, g, random.randrange(3, CW - 3), random.randrange(5, CH - 5), (255, 255, 255))
    border(o, g, (255, 255, 255), (255, 255, 255)); lining(inn, (230, 220, 250), (210, 236, 250))
    return o, inn, g, (240, 240, 255), (255, 255, 255)
def infinity_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((-0.7, 23.0, 5.3), (1.2, 1.2, 0.4), WHITE, (0, 0, 45)), sbox((0.7, 23.0, 5.3), (1.2, 1.2, 0.4), WHITE, (0, 0, 45))]
    loop = []
    for k in range(12):
        t = k / 12 * 2 * math.pi; d = 1 + math.sin(t) ** 2
        loop.append(sbox((3.6 * math.cos(t) / d, 16.6 + 3.6 * math.sin(t) * math.cos(t) / d, 5.0), (0.7, 0.7, 0.4), WHITE, (0, 0, 45)))
    rows[3]['children'].append({'name': 'bob_flicker_infinity', 'origin': [0, 16.6, 5.0], 'rotation': [0, 0, 0], 'children': loop})
    rows[0]['_free'] = []

# ---------------------------------------------------------------- Arcana: círculo de runas que gira y chispas que suben
def paint_arcane():
    o, inn, g = canvas(); random.seed(111); cx, cy = 30, 42; nz = noise(112, 10)
    for y in range(CH):
        for x in range(CW):
            c = mix((18, 10, 40), (44, 18, 80), nz(x, y)); d = math.hypot(x - cx, y - cy); a = math.atan2(y - cy, x - cx)
            if abs(d - 20) < 1 or abs(d - 15) < 0.8: c = (200, 140, 255); glo(g, x, y, (220, 170, 255), 220)
            elif 15.8 < d < 19.2 and int((a + math.pi) / (2 * math.pi) * 16) % 2 == 0 and int(d * 2) % 2: c = (240, 200, 255); glo(g, x, y, (240, 210, 255), 200)   # runas
            for k in range(6):   # estrella de seis puntas (dos triángulos)
                a1, a2 = -math.pi / 2 + k * 2 * math.pi / 3 + (k // 3) * math.pi, -math.pi / 2 + (k + 1) * 2 * math.pi / 3 + (k // 3) * math.pi
                p1, p2 = (cx + 14 * math.cos(a1), cy + 14 * math.sin(a1)), (cx + 14 * math.cos(a2), cy + 14 * math.sin(a2))
                vx, vy = p2[0] - p1[0], p2[1] - p1[1]; L = math.hypot(vx, vy); t = max(0, min(1, ((x - p1[0]) * vx + (y - p1[1]) * vy) / L / L))
                if math.hypot(x - p1[0] - vx * t, y - p1[1] - vy * t) < 0.7: c = (180, 120, 255); glo(g, x, y, (200, 150, 255), 200)
            if d < 3: c = (255, 230, 255); glo(g, x, y, (255, 240, 255), 240)
            put(o, x, y, c, 0.03)
    for _ in range(25): flake(o, g, random.randrange(3, CW - 3), random.randrange(64, CH - 5), (220, 180, 255))
    border(o, g, (150, 100, 220), (200, 160, 255)); lining(inn, (24, 12, 48), (36, 18, 66))
    return o, inn, g, (170, 120, 236), (240, 210, 255)
def arcane_extras(rows, sbox, TRIM, ACC, WHITE):
    rows[0]['children'] += [sbox((0, 23.0, 5.3), (1.6, 1.6, 0.5), ACC, (0, 0, 45))]
    ring = [sbox((math.cos(k * math.pi / 4) * 3.4, 17.0 + math.sin(k * math.pi / 4) * 3.4, 5.0), (0.8, 0.8, 0.35), ACC, (0, 0, 45)) for k in range(8)]
    rows[3]['children'].append({'name': 'spinz_runes', 'origin': [0, 17.0, 5.0], 'rotation': [0, 0, 0], 'children': ring})
    rows[0]['_free'] = [{'name': 'bob_flicker_spark%d' % i, 'origin': [x, 12.0 + i * 2, 6.0], 'rotation': [0, 0, 0], 'children': [
        sbox((x, 12.0 + i * 2, 6.0), (0.45, 0.45, 0.45), WHITE, (45, 0, 45))]} for i, x in enumerate((-3.6, 0.8, 3.8))]

ALL.update({'diamond_emperor': (paint_diamond, diamond_extras), 'infinity': (paint_infinity, infinity_extras), 'arcane': (paint_arcane, arcane_extras)})
if __name__ == '__main__':
    for n in (sys.argv[3:] or ALL): build(n, *ALL[n])
