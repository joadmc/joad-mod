# v3.7 "todo a Blender", tanda 1: rehace las alas divinas Celestial y Cosmic cubo por cubo, con los mismos IDs.
# Uso: python3 wings_v2_gen.py <salida>   -> celestial.bbmodel/.png/_glow.png y cosmic.bbmodel/.png/_glow.png
import json, math, random, uuid, sys, base64, io, colorsys
from PIL import Image
RES = 256
def u(): return str(uuid.uuid4())
def mul(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def b64(im): b = io.BytesIO(); im.save(b, 'PNG'); return 'data:image/png;base64,' + base64.b64encode(b.getvalue()).decode()

class Atlas:
    def __init__(s):
        s.tex = Image.new('RGBA', (RES, RES), (0, 0, 0, 0)); s.glow = Image.new('RGBA', (RES, RES), (0, 0, 0, 0)); s.cur = [0, 0, 0]
        s.patch = {}; s.E = []
    def alloc(s, w, h):
        c = s.cur
        if c[0] + w > RES: c[0] = 0; c[1] += c[2]; c[2] = 0
        x, y = c[0], c[1]; c[0] += w; c[2] = max(c[2], h); assert y + h <= RES, 'atlas lleno'; return x, y
    def solid(s, name, col, g=None):
        x, y = s.alloc(4, 4)
        for i in range(4):
            for j in range(4):
                k = 1.0 + random.uniform(-0.07, 0.07)
                if i == 0 or j == 0: k *= 1.12
                if i == 3 or j == 3: k *= 0.82
                s.tex.putpixel((x + i, y + j), (*mul(col, k), 255))
                if g: s.glow.putpixel((x + i, y + j), (*g, 255))
        s.patch[name] = (x, y)
    def cube(s, frm, to, origin, rot, faces):
        s.E.append({'name': 'cube', 'box_uv': False, 'rescale': False, 'locked': False, 'render_order': 'default',
                    'from': [round(v, 3) for v in frm], 'to': [round(v, 3) for v in to], 'autouv': 0, 'color': 0,
                    'origin': [round(v, 3) for v in origin], 'rotation': [round(v, 2) for v in rot], 'type': 'cube', 'uuid': u(), 'faces': faces})
        return s.E[-1]['uuid']
    def pface(s, name):
        x, y = s.patch[name]; f = {'uv': [x, y, x + 4, y + 4], 'texture': 0}; return {k: dict(f) for k in ['north', 'south', 'east', 'west', 'up', 'down']}
    def box(s, c, sz, name, rot=(0, 0, 0), origin=None):
        return s.cube([c[i] - sz[i] / 2 for i in range(3)], [c[i] + sz[i] / 2 for i in range(3)], origin or c, rot, s.pface(name))
    def save(s, name, groups, out):
        def fix(g):
            g.update({'color': 0, 'uuid': u(), 'export': True, 'isOpen': True, 'locked': False, 'visibility': True, 'autouv': 0})
            for c in g['children']:
                if isinstance(c, dict): fix(c)
        for g in groups: fix(g)
        model = {'meta': {'format_version': '4.5', 'model_format': 'modded_entity', 'box_uv': False}, 'name': name, 'model_identifier': name,
                 'modded_entity_version': 'Fabric 1.17+', 'modded_entity_flip_y': True, 'visible_box': [1, 1, 0], 'variable_placeholders': '',
                 'variable_placeholder_buttons': [], 'timeline_setups': [], 'unhandled_root_fields': {}, 'resolution': {'width': RES, 'height': RES},
                 'elements': s.E, 'outliner': groups, 'animations': [],
                 'textures': [{'name': name + '.png', 'id': '0', 'width': RES, 'height': RES, 'uv_width': RES, 'uv_height': RES, 'source': b64(s.tex), 'uuid': u()}]}
        json.dump(model, open(out + '/' + name + '.bbmodel', 'w'), separators=(',', ':'))
        s.tex.save(out + '/' + name + '.png'); s.glow.save(out + '/' + name + '_glow.png')
        print(name, len(s.E), 'cubos, atlas hasta y', s.cur[1] + s.cur[2])

# ---------------------------------------------------------------- Celestial: alas de ángel nacaradas con puntas arcoíris
def celestial(out):
    random.seed(11); A = Atlas()
    PEARL = [(236, 240, 255), (222, 226, 252), (206, 212, 248), (190, 198, 244)]
    SILVER, SILVER_D, SILVER_L, STAR = (196, 206, 230), (120, 130, 170), (240, 246, 255), (255, 236, 150)
    A.solid('silver', SILVER); A.solid('silver_d', SILVER_D); A.solid('silver_l', SILVER_L, (230, 240, 255)); A.solid('star', STAR, (255, 250, 220))
    def strip(W, L, kind, hue):
        x, y = A.alloc(W + 1, L)
        for v in range(L):
            t = v / (L - 1)
            for uu_ in range(W + 1):
                uu = min(uu_, W - 1)
                if kind == 'p':
                    base = PEARL[min(3, int(t * 4))]
                    if t > 0.35:  # punta teñida de un color del arcoíris (cada pluma el suyo)
                        r, g, b = colorsys.hsv_to_rgb(hue, 0.8, 1.0); k = min(1, (t - 0.35) / 0.45)
                        base = tuple(int(base[i] * (1 - k) + (r, g, b)[i] * 255 * k) for i in range(3))
                    c = base
                    if W > 2 and uu == W // 2 and v < L - 2: c = mul(c, 1.08)
                    if uu in (0, W - 1) and W > 2: c = mul(c, 0.82)
                    if v >= L - 1 and uu != W // 2: continue
                else:
                    c = PEARL[0] if v < L - 1 else SILVER
                    if uu == 0: c = mul(c, 0.86)
                c = mul(c, 1 + random.uniform(-0.04, 0.04))
                A.tex.putpixel((x + uu_, y + v), (*c, 255))
                if kind == 'p' and t > 0.55:
                    a = int(255 * min(1, ((t - 0.55) / 0.45) ** 1.2))
                    A.glow.putpixel((x + uu_, y + v), (255, 255, 255, a))   # el juego lo tiñe de arcoíris
                if random.random() < 0.035:  # destellos de estrella sueltos
                    A.tex.putpixel((x + uu_, y + v), (255, 255, 240, 255)); A.glow.putpixel((x + uu_, y + v), (255, 255, 255, 255))
        return x, y
    def feather(base, L, W, ang, z, kind, hue):
        x, y = strip(W, L, kind, hue); bx, by = base
        fr = {'uv': [x, y, x + W, y + L], 'texture': 0}; side = {'uv': [x + W, y, x + W + 1, y + L], 'texture': 0}
        faces = {'north': fr, 'south': dict(fr), 'east': side, 'west': dict(side), 'up': {'uv': [x, y, x + W, y + 1], 'texture': 0},
                 'down': {'uv': [x, y + L - 1, x + W, y + L], 'texture': 0}}
        return A.cube([bx - W / 2, by - L, z], [bx + W / 2, by, z + 0.5], [bx, by, z], [0, 0, ang], faces)
    S = 0.6; BZ = 4.0
    def P(px, pz): return (px * S, 21 + (pz - 21) * S)
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        pts = [P(side * 2.5, 22), P(side * 10, 35), P(side * 19, 46), P(side * 28, 52)]   # más alto y curvado que Royal Eclipse
        seg = [math.dist(pts[i], pts[i + 1]) for i in range(3)]
        def sample(s):
            d = s * sum(seg)
            for i in range(3):
                if d <= seg[i] or i == 2:
                    t = min(1, d / seg[i]); return (pts[i][0] + (pts[i + 1][0] - pts[i][0]) * t, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * t), i
                d -= seg[i]
        arm, hand = [], []
        for i in range(3):
            a, b = pts[i], pts[i + 1]; L = math.dist(a, b); ang = math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))
            sz = [1.4, 1.2, 1.0][i]; (arm if i == 0 else hand).append(A.box(((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, BZ), (L + 0.5, sz, sz), 'silver', (0, 0, ang)))
        for i, p in enumerate(pts[:3]):
            s = [2.0, 1.8, 1.6][i]; tgt = arm if i == 0 else hand
            tgt.append(A.box((p[0], p[1], BZ), (s, s, s), 'silver_l', (0, 0, 45)))
            tgt.append(A.box((p[0], p[1], BZ + s / 2 + 0.15), (0.7, 0.7, 0.3), 'star', (0, 0, 45)))
        # estrella de cuatro puntas en la punta del ala
        tip = pts[3]
        hand += [A.box((tip[0], tip[1], BZ), (2.6, 0.6, 0.5), 'star'), A.box((tip[0], tip[1], BZ), (0.6, 2.6, 0.5), 'star'),
                 A.box((tip[0], tip[1], BZ + 0.1), (1.0, 1.0, 0.5), 'silver_l', (0, 0, 45))]
        for row, (N, kind, z0) in enumerate([(13, 'p', 2.3), (9, 'c', 2.85), (7, 'c', 3.4)]):
            for i in range(N):
                s = 0.04 + 0.9 * i / (N - 1); (bx, by), sg = sample(s)
                ang = -10 + 62 * (s ** 1.2) if kind == 'p' else -6 + 60 * (s ** 1.2)
                if kind == 'p':
                    L = int(18 + 10 * s) if s < 0.6 else int(28 + 5 * math.sin((s - 0.6) / 0.4 * math.pi * 0.8))
                    L = max(6, round(L * S + random.uniform(-0.5, 0.5))); W = 3
                else:
                    L = max(3, round(([10, 6][row - 1] + 3 * math.sin(s * math.pi)) * S)); W = 2
                hue = (0.0 + i / N) % 1.0
                (arm if sg == 0 else hand).append(feather((bx, by - 0.3), L, W, side * ang, z0 + i * 0.012, kind, hue))
        groups.append({'name': f'{pre}_arm', 'origin': [side * 1.0, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [round(pts[1][0], 3), round(pts[1][1], 3), 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    # halo de estrellas que gira entre las alas (pocos cubos)
    halo = []
    for k in range(6):
        a = k * math.pi / 3; x, y = math.cos(a) * 3.2, 27 + math.sin(a) * 3.2
        halo.append(A.box((x, y, 3.2), (0.8, 0.8, 0.4), 'star', (0, 0, 45)))
    groups.append({'name': 'spinz_halo', 'origin': [0, 27, 3.2], 'rotation': [0, 0, 0], 'children': halo})
    br = [A.box((0, 20.5, 2.5), (2.4, 2.4, 0.6), 'silver_l', (0, 0, 45)), A.box((0, 20.5, 2.9), (1.1, 1.1, 0.3), 'star', (0, 0, 45))]
    groups.append({'name': 'brooch', 'origin': [0, 20.5, 2], 'rotation': [0, 0, 0], 'children': br})
    A.save('celestial', groups, out)

# ---------------------------------------------------------------- Cosmic: mariposa de nebulosa, cada fila de píxeles un cubo
def cosmic(out):
    random.seed(23); A = Atlas()
    PX = 4
    A.solid('edge', (236, 232, 255), (255, 255, 255)); A.solid('body', (40, 20, 80)); A.solid('tipc', (255, 230, 140), (255, 240, 190)); A.solid('vein', (20, 8, 40))
    def lobe(W, H, cx, cy, rx, ry, tilt, seed):
        """Máscara elíptica girada en una rejilla W x H (unidades). Devuelve máscara y la pinta en el atlas."""
        random.seed(seed); m = [[False] * W for _ in range(H)]
        ct, st = math.cos(tilt), math.sin(tilt)
        for j in range(H):
            for i in range(W):
                dx, dy = i + 0.5 - cx, j + 0.5 - cy; x, y = dx * ct + dy * st, -dx * st + dy * ct
                m[j][i] = (x / rx) ** 2 + (y / ry) ** 2 <= 1
        x0, y0 = A.alloc(W * PX, H * PX)
        for j in range(H):
            for i in range(W):
                if not m[j][i]: continue
                inn = lambda a, b: 0 <= j + a < H and 0 <= i + b < W and m[j + a][i + b]
                op = {d: not inn(*d) for d in ((1, 0), (-1, 0), (0, 1), (0, -1))}
                for py in range(PX):
                    for px in range(PX):
                        X, Y = i * PX + px, j * PX + py
                        d = math.hypot((X / PX - cx) / rx, (Y / PX - cy) / ry)
                        h = 0.76 - 0.26 * d + 0.03 * math.sin(X * 0.3 + Y * 0.2)   # violeta en el centro -> azul/cian afuera
                        r, g, b = colorsys.hsv_to_rgb(h, 0.85 - 0.15 * d, 0.35 + 0.5 * d)
                        c = (int(r * 255), int(g * 255), int(b * 255))
                        edge = (op[(-1, 0)] and py == 0) or (op[(1, 0)] and py == PX - 1) or (op[(0, -1)] and px == 0) or (op[(0, 1)] and px == PX - 1)
                        if edge: c = (236, 232, 255)
                        A.tex.putpixel((x0 + X, y0 + Y), (*mul(c, 1 + random.uniform(-0.06, 0.06)), 255))
                        if edge: A.glow.putpixel((x0 + X, y0 + Y), (255, 255, 255, 200))
                        elif d > 0.85: A.glow.putpixel((x0 + X, y0 + Y), (255, 255, 255, 60))
        for _ in range(W * H // 6):   # estrellas
            i, j = random.randrange(W), random.randrange(H)
            if m[j][i]:
                X, Y = x0 + i * PX + random.randrange(1, PX - 1), y0 + j * PX + random.randrange(1, PX - 1)
                A.tex.putpixel((X, Y), (255, 255, 235, 255)); A.glow.putpixel((X, Y), (255, 255, 255, 255))
                if random.random() < 0.3:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        A.tex.putpixel((X + dx, Y + dy), (220, 230, 255, 255)); A.glow.putpixel((X + dx, Y + dy), (255, 255, 255, 180))
        return m, x0, y0
    def rows(m, x0, y0, W, H, side, ox, oy, z):
        """Una fila de la máscara = un cubo (o varios si hay huecos). ox,oy: esquina superior interna en BB."""
        ids = []
        for j in range(H):
            i = 0
            while i < W:
                if not m[j][i]: i += 1; continue
                k = i
                while k < W and m[j][k]: k += 1
                u1, u2 = x0 + i * PX, x0 + k * PX; v1, v2 = y0 + j * PX, y0 + (j + 1) * PX
                fr = {'uv': [u1, v1, u2, v2] if side > 0 else [u2, v1, u1, v2], 'texture': 0}
                bk = {'uv': [u2, v1, u1, v2] if side > 0 else [u1, v1, u2, v2], 'texture': 0}
                ex, ey = A.patch['edge']; ed = {'uv': [ex, ey, ex + 4, ey + 4], 'texture': 0}
                faces = {'south': fr, 'north': bk, 'east': dict(ed), 'west': dict(ed), 'up': dict(ed), 'down': dict(ed)}
                xa, xb = ox + side * i, ox + side * k
                ya, yb = oy - (j + 1), oy - j
                ids.append(A.cube([min(xa, xb), ya, z], [max(xa, xb), yb, z + 0.5], [ox, oy, z], [0, 0, 0], faces))
                i = k
        return ids
    # alas superiores grandes (15x14) y de abajo más pequeñas (11x10), en la rejilla de cada una
    UW, UH = 17, 16; LW, LH = 13, 11
    up = lobe(UW, UH, 9.0, 7.8, 8.6, 6.4, -0.6, 5)
    lo = lobe(LW, LH, 6.2, 5.0, 6.4, 4.4, 0.55, 9)
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        arm = rows(*up, UW, UH, side, side * 0.6, 37.0, 2.6)
        # venas: dos varillas oscuras finas encima
        for ang, L in ((40, 9), (14, 10)):
            a = math.radians(ang); cx, cy = side * (0.6 + math.cos(a) * L / 2), 25.5 + math.sin(a) * L / 2
            arm.append(A.box((cx, cy, 3.15), (L, 0.4, 0.3), 'vein', (0, 0, side * ang)))
        hand = rows(*lo, LW, LH, side, side * 0.6, 22.5, 2.75)
        a = math.radians(-35); hand.append(A.box((side * (0.6 + math.cos(a) * 3), 21 + math.sin(a) * 3, 3.3), (6, 0.4, 0.3), 'vein', (0, 0, side * -35)))
        groups.append({'name': f'{pre}_arm', 'origin': [side * 0.6, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [side * 0.6, 21.5, 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    # cuerpo de la mariposa, antenas con punta de estrella
    body = [A.box((0, 24.5, 2.6), (1.4, 9.0, 1.2), 'body'), A.box((0, 29.5, 2.6), (1.8, 1.8, 1.4), 'body')]
    for s in (1, -1):
        body.append(A.box((s * 1.2, 32.6, 2.6), (0.35, 4.5, 0.35), 'vein', (0, 0, -s * 20)))
        body.append(A.box((s * 2.0, 34.9, 2.6), (0.9, 0.9, 0.9), 'tipc', (0, 0, 45)))
    groups.append({'name': 'body', 'origin': [0, 24, 2.6], 'rotation': [0, 0, 0], 'children': body})
    dust = [A.box((x, y, 3.6), (0.5, 0.5, 0.5), 'tipc', (45, 0, 45)) for x, y in ((-6, 18), (5, 16), (-3, 14), (7, 21))]
    groups.append({'name': 'bob_flicker_dust', 'origin': [0, 17, 3.6], 'rotation': [0, 0, 0], 'children': dust})
    A.save('cosmic', groups, out)

if __name__ == '__main__':
    celestial(sys.argv[1]); cosmic(sys.argv[1])
