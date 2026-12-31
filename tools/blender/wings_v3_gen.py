# v3.7 "todo a Blender", tanda 2: alas Galaxy Rift, Dragon Divine, Void Dragon Divine y Solar, cubo por cubo (mismos IDs).
# Uso: python3 wings_v3_gen.py <salida>
import math, random, sys, colorsys
from wings_v2_gen import Atlas, mul

def inpoly(x, y, P):
    c = False; n = len(P)
    for i in range(n):
        x1, y1 = P[i]; x2, y2 = P[(i + 1) % n]
        if (y1 > y) != (y2 > y) and x < x1 + (y - y1) * (x2 - x1) / (y2 - y1): c = not c
    return c

def mask_poly(W, H, P, holes=()):
    return [[inpoly(i + 0.5, j + 0.5, P) and not any(h(i + 0.5, j + 0.5) for h in holes) for i in range(W)] for j in range(H)]

def paint_mask(A, m, W, H, PX, color, glow=None):
    """color(i, j, X, Y, edge) -> (r,g,b) para cada píxel; glow igual -> (r,g,b,a) o None."""
    x0, y0 = A.alloc(W * PX, H * PX)
    for j in range(H):
        for i in range(W):
            if not m[j][i]: continue
            inn = lambda a, b: 0 <= j + a < H and 0 <= i + b < W and m[j + a][i + b]
            op = {d: not inn(*d) for d in ((1, 0), (-1, 0), (0, 1), (0, -1))}
            for py in range(PX):
                for px in range(PX):
                    edge = (op[(-1, 0)] and py == 0) or (op[(1, 0)] and py == PX - 1) or (op[(0, -1)] and px == 0) or (op[(0, 1)] and px == PX - 1)
                    X, Y = i * PX + px, j * PX + py
                    A.tex.putpixel((x0 + X, y0 + Y), (*mul(color(i, j, X / PX, Y / PX, edge), 1 + random.uniform(-0.05, 0.05)), 255))
                    if glow:
                        g = glow(i, j, X / PX, Y / PX, edge)
                        if g: A.glow.putpixel((x0 + X, y0 + Y), g)
    return x0, y0

def rows(A, m, x0, y0, W, H, PX, side, ox, oy, z, edge_patch, th=0.5):
    ids = []; ex, ey = A.patch[edge_patch]; ed = {'uv': [ex, ey, ex + 4, ey + 4], 'texture': 0}
    for j in range(H):
        i = 0
        while i < W:
            if not m[j][i]: i += 1; continue
            k = i
            while k < W and m[j][k]: k += 1
            u1, u2 = x0 + i * PX, x0 + k * PX; v1, v2 = y0 + j * PX, y0 + (j + 1) * PX
            fr = {'uv': [u1, v1, u2, v2] if side > 0 else [u2, v1, u1, v2], 'texture': 0}
            bk = {'uv': [u2, v1, u1, v2] if side > 0 else [u1, v1, u2, v2], 'texture': 0}
            xa, xb = ox + side * i, ox + side * k
            ids.append(A.cube([min(xa, xb), oy - (j + 1), z], [max(xa, xb), oy - j, z + th], [ox, oy, z], [0, 0, 0],
                              {'south': fr, 'north': bk, 'east': dict(ed), 'west': dict(ed), 'up': dict(ed), 'down': dict(ed)}))
            i = k
    return ids

def stars(A, m, x0, y0, W, H, PX, n, col=(255, 255, 240)):
    for _ in range(n):
        i, j = random.randrange(W), random.randrange(H)
        if m[j][i]:
            X, Y = x0 + i * PX + random.randrange(1, PX - 1), y0 + j * PX + random.randrange(1, PX - 1)
            A.tex.putpixel((X, Y), (*col, 255)); A.glow.putpixel((X, Y), (255, 255, 255, 255))

def rod(A, a, b, z, t, patch):
    L = math.dist(a, b); ang = math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))
    return A.box(((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, z), (L + t * 0.5, t, t), patch, (0, 0, ang))

# ------------------------------------------------------------------------------------------ alas de dragón
def dragon(out, name, pal, seed, extra=None):
    random.seed(seed); A = Atlas(); PX = 4
    A.solid('bone', pal['bone']); A.solid('bone_d', pal['bone_d']); A.solid('claw', pal['claw'], pal.get('claw_g'))
    A.solid('edge', pal['edge']); A.solid('gem', pal['gem'], (255, 255, 255))
    # rejilla del ala derecha (x hacia afuera, y hacia abajo desde arriba). Hueso: hombro -> codo -> muñeca; 4 dedos desde la muñeca.
    W, H = 24, 20
    sh, el, wr = (0.5, 8.5), (7, 4.5), (13, 1.2)
    tips = [(23.5, 0.6), (23, 7.5), (19.5, 13.5), (13, 18.5), (6, 17.5)]
    # membrana: polígono por las puntas con festones (entrantes) entre dedos
    P = [sh, el, wr, tips[0]]
    for a, b in zip(tips, tips[1:]):
        mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2; cx, cy = mx - (mx - wr[0]) * 0.28, my - (my - wr[1]) * 0.28
        P += [(cx, cy), b]
    P += [(1.0, 13.5), (0.5, 9.5)]
    m = mask_poly(W, H, P)
    fingers = [(wr, t) for t in tips[:4]] + [(el, tips[4])]
    def near_finger(x, y):
        best = 9
        for a, b in fingers:
            ax, ay = b[0] - a[0], b[1] - a[1]; L2 = ax * ax + ay * ay
            t = max(0, min(1, ((x - a[0]) * ax + (y - a[1]) * ay) / L2)); px, py = a[0] + ax * t, a[1] + ay * t
            best = min(best, math.hypot(x - px, y - py))
        return best
    def col(i, j, x, y, edge):
        d = near_finger(x, y)
        if edge: return pal['edge']
        if d < 0.55: return pal['vein']
        t = min(1, math.hypot(x - wr[0], y - wr[1]) / 18)
        a, b = pal['mem_in'], pal['mem_out']; c = tuple(int(a[k] + (b[k] - a[k]) * t) for k in range(3))
        return mul(c, 0.92 + 0.08 * math.sin(x * 2.1 + y * 1.3))
    def glw(i, j, x, y, edge):
        d = near_finger(x, y)
        if d < 0.7: return (255, 255, 255, 230)          # venas arcoíris (el juego las tiñe)
        if edge: return (255, 255, 255, 120)
        return None
    x0, y0 = paint_mask(A, m, W, H, PX, col, glw)
    stars(A, m, x0, y0, W, H, PX, 26, pal['dust'])
    S = 0.95  # escala del ala a unidades del modelo
    OY = 31.0
    def M(p, side): return (side * (1.0 + p[0] * S), OY - p[1] * S)
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        # membrana en dos partes: lo que cuelga del brazo (x < 7) y de la mano
        mA = [[m[j][i] and i < 7 for i in range(W)] for j in range(H)]
        mB = [[m[j][i] and i >= 7 for i in range(W)] for j in range(H)]
        def mem(mm):
            ids = rows(A, mm, x0, y0, W, H, PX, side, side * 1.0, OY, 2.4, 'edge')
            for cid in ids:  # escalar la rejilla 1u -> S u
                e = next(e for e in A.E if e['uuid'] == cid)
                for k in ('from', 'to'):
                    e[k][0] = round(side * 1.0 + (e[k][0] - side * 1.0) * S, 3); e[k][1] = round(OY - (OY - e[k][1]) * S, 3)
                e['origin'] = [side * 1.0, OY, 2.4]
            return ids
        arm = mem(mA); hand = mem(mB)
        arm += [rod(A, M(sh, side), M(el, side), 3.0, 1.3, 'bone'), A.box((*M(el, side), 3.0), (1.6, 1.6, 1.6), 'bone_d', (0, 0, 45))]
        hand += [rod(A, M(el, side), M(wr, side), 3.0, 1.1, 'bone'), A.box((*M(wr, side), 3.0), (1.5, 1.5, 1.5), 'bone_d', (0, 0, 45)),
                 A.box((*M(wr, side), 3.85), (0.7, 0.7, 0.3), 'gem', (0, 0, 45))]
        for a, b in fingers:
            tgt = arm if a == el else hand
            tgt.append(rod(A, M(a, side), M(b, side), 2.95, 0.6, 'bone'))
            bx, by = M(b, side); ang = math.degrees(math.atan2(by - M(a, side)[1], bx - M(a, side)[0]))
            tgt.append(A.box((bx, by, 2.95), (1.4, 0.55, 0.55), 'claw', (0, 0, ang)))
        # garra del pulgar en la muñeca
        hand.append(A.box((M(wr, side)[0] + side * 0.2, M(wr, side)[1] + 1.2, 3.0), (0.5, 1.6, 0.5), 'claw', (0, 0, -side * 20)))
        groups.append({'name': f'{pre}_arm', 'origin': [side * 1.0, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [round(M(el, side)[0], 3), round(M(el, side)[1], 3), 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    # espina dorsal entre las alas
    sp = [A.box((0, 21 + k * 1.6, 2.5), (0.9, 0.9, 0.9), 'bone_d', (0, 0, 45)) for k in range(4)]
    sp.append(A.box((0, 20.0, 2.8), (1.4, 1.4, 0.5), 'gem', (0, 0, 45)))
    groups.append({'name': 'spine', 'origin': [0, 22, 2.5], 'rotation': [0, 0, 0], 'children': sp})
    dust = [A.box((x, y, 4.2), (0.45, 0.45, 0.45), 'gem', (45, 0, 45)) for x, y in ((-9, 20), (8, 18), (-4, 15), (11, 24), (3, 13))]
    groups.append({'name': 'bob_flicker_dust', 'origin': [0, 18, 4.2], 'rotation': [0, 0, 0], 'children': dust})
    if extra: extra(A, groups)
    A.save(name, groups, out)

# ------------------------------------------------------------------------------------------ Galaxy Rift
def galaxy_rift(out):
    random.seed(31); A = Atlas(); PX = 4
    A.solid('edge', (250, 250, 255), (255, 255, 255)); A.solid('ring', (230, 200, 255), (255, 255, 255)); A.solid('planet', (90, 60, 170))
    A.solid('planet_l', (150, 110, 230)); A.solid('core', (255, 240, 200), (255, 250, 230))
    # tres fragmentos angulosos por lado (como cristales de un portal roto)
    shards = [((17, 15), [(0.5, 14.5), (7, 2), (16.5, 0.5), (13, 9), (6, 14.5)], 36.0, 2.5),
              ((13, 11), [(0.5, 0.5), (12.5, 2.5), (10, 10.5), (2, 7.5)], 21.5, 2.7),
              ((7, 9), [(0.5, 0.5), (6.5, 1), (3.5, 8.5)], 21.0, 3.1)]
    paints = []
    for (W, H), P, oy, z in shards:
        m = mask_poly(W, H, P)
        cx, cy = sum(p[0] for p in P) / len(P), sum(p[1] for p in P) / len(P)
        def col(i, j, x, y, edge, cx=cx, cy=cy):
            if edge: return (250, 250, 255)
            d = math.hypot(x - cx, y - cy) / 8
            r, g, b = colorsys.hsv_to_rgb((0.7 + 0.18 * math.sin(x * 0.4 + y * 0.3)) % 1, 0.75, 0.22 + 0.35 * max(0, 1 - d))
            return (int(r * 255), int(g * 255), int(b * 255))
        def glw(i, j, x, y, edge): return (255, 255, 255, 255) if edge else None   # marco arcoíris
        x0, y0 = paint_mask(A, m, W, H, PX, col, glw); stars(A, m, x0, y0, W, H, PX, W * H // 4)
        paints.append((m, x0, y0, W, H, oy, z))
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        arm, hand = [], []
        for k, (m, x0, y0, W, H, oy, z) in enumerate(paints):
            ids = rows(A, m, x0, y0, W, H, PX, side, side * (1.0 if k < 2 else 11.5), oy, z, 'edge', 0.4)
            (hand if k == 0 else arm if k == 1 else hand).extend(ids)
        groups.append({'name': f'{pre}_arm', 'origin': [side * 1.0, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [side * 1.0, 25.0, 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    # planeta con anillo que gira entre las alas
    pl = [A.box((0, 19.5, 4.6), (4.4, 4.4, 4.4), 'planet'), A.box((0.5, 20.1, 4.6), (2.6, 1.6, 4.6), 'planet_l')]
    ring = [A.box((math.cos(a) * 4.8, 19.5 + math.sin(a) * 1.3, 4.6), (1.8, 0.4, 0.6), 'ring', (0, 0, math.degrees(math.atan2(math.cos(a) * 1.3, -math.sin(a) * 4.8))))
            for a in [k * math.pi / 5 for k in range(10)]]
    groups.append({'name': 'bob_planet', 'origin': [0, 19.5, 4.6], 'rotation': [0, 0, 0], 'children': pl + [
        {'name': 'spin_ring', 'origin': [0, 19.5, 4.6], 'rotation': [0, 0, 0], 'children': ring}]})
    rift = [A.box((0, 23 - k * 1.4, 2.6), (0.6 + 0.3 * (k % 2), 1.2, 0.4), 'core', (0, 0, 20 * (-1) ** k)) for k in range(4)]
    groups.append({'name': 'rift', 'origin': [0, 22, 2.6], 'rotation': [0, 0, 0], 'children': rift})
    A.save('galaxy_rift', groups, out)

# ------------------------------------------------------------------------------------------ Solar
def solar(out):
    random.seed(47); A = Atlas()
    GOLD = [(120, 60, 10), (190, 110, 20), (240, 170, 40), (255, 214, 90), (255, 240, 170)]
    A.solid('gold', (240, 170, 40)); A.solid('gold_d', (150, 80, 15)); A.solid('sun', (255, 220, 90), (255, 230, 140)); A.solid('sun_c', (255, 250, 210), (255, 255, 230))
    A.solid('ray', (255, 170, 40), (255, 190, 70))
    def plate(W, L):
        x, y = A.alloc(W + 1, L)
        for v in range(L):
            t = v / (L - 1)
            for uu in range(W + 1):
                c = GOLD[min(4, int(1 + t * 3.99))] if v < L - 1 else (255, 250, 200)
                if uu in (0, W - 1): c = mul(c, 0.78)
                if v == 0: c = GOLD[1]
                A.tex.putpixel((x + uu, y + v), (*mul(c, 1 + random.uniform(-0.05, 0.05)), 255))
                if t > 0.7: A.glow.putpixel((x + uu, y + v), (255, 210, 120, int(220 * (t - 0.7) / 0.3)))
        fr = {'uv': [x, y, x + W, y + L], 'texture': 0}; sd = {'uv': [x + W, y, x + W + 1, y + L], 'texture': 0}
        return {'north': fr, 'south': dict(fr), 'east': sd, 'west': dict(sd), 'up': {'uv': [x, y, x + W, y + 1], 'texture': 0}, 'down': {'uv': [x, y + L - 1, x + W, y + L], 'texture': 0}}
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        arm, hand = [], []
        # 3 filas de placas en abanico, de dentro (cortas) a fuera (largas), como una armadura de plumas
        for row, (N, L0, L1, z, r0) in enumerate([(9, 12, 19, 2.4, 3.0), (7, 8, 13, 2.9, 3.4), (5, 5, 8, 3.4, 3.6)]):
            for i in range(N):
                s = i / (N - 1); ang = 12 + 98 * s          # de casi horizontal a casi vertical
                L = round(L0 + (L1 - L0) * math.sin(s * math.pi * 0.9 + 0.2)); W = 3 if row == 0 else 2
                a = math.radians(ang); bx, by = side * (1.5 + math.cos(a) * r0), 24 + math.sin(a) * r0
                # la placa nace en (bx,by) y crece hacia afuera en la dirección 'ang'
                cid = A.cube([bx - W / 2, by, z], [bx + W / 2, by + L, z + 0.5], [bx, by, z], [0, 0, side * (ang - 90)], plate(W, L))
                tl = 3 if row == 0 else 2
                tip = A.cube([bx - (W - 1) / 2, by + L, z + 0.05], [bx + (W - 1) / 2, by + L + tl, z + 0.45], [bx, by, z], [0, 0, side * (ang - 90)], plate(max(1, W - 1), tl))
                (arm if s < 0.5 else hand).extend([cid, tip])
        groups.append({'name': f'{pre}_arm', 'origin': [side * 1.0, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [side * 2.5, 26.0, 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    sun = [A.box((0, 22, 3.9), (4.8, 4.8, 0.8), 'sun'), A.box((0, 22, 3.9), (4.8, 4.8, 0.8), 'sun', (0, 0, 45)), A.box((0, 22, 4.4), (2.6, 2.6, 0.4), 'sun_c', (0, 0, 45))]
    rays = [A.box((math.cos(k * math.pi / 6) * 4.8, 22 + math.sin(k * math.pi / 6) * 4.8, 3.9), (1.8 if k % 2 else 2.6, 0.6, 0.4), 'ray', (0, 0, k * 30)) for k in range(12)]
    groups.append({'name': 'sun', 'origin': [0, 22, 3.9], 'rotation': [0, 0, 0], 'children': sun + [{'name': 'spinz_rays', 'origin': [0, 22, 3.9], 'rotation': [0, 0, 0], 'children': rays}]})
    A.save('solar', groups, out)

if __name__ == '__main__':
    o = sys.argv[1]
    dragon(o, 'dragon_divine', dict(bone=(240, 180, 60), bone_d=(170, 110, 30), claw=(255, 245, 210), claw_g=(255, 255, 230), edge=(255, 214, 110),
                                   gem=(255, 120, 220), mem_in=(250, 200, 90), mem_out=(205, 120, 40), vein=(255, 245, 200), dust=(255, 255, 220)), 61)
    dragon(o, 'void_dragon_divine', dict(bone=(52, 30, 80), bone_d=(30, 16, 50), claw=(220, 200, 255), claw_g=(230, 210, 255), edge=(120, 70, 180),
                                        gem=(150, 230, 255), mem_in=(40, 20, 70), mem_out=(14, 8, 28), vein=(200, 170, 255), dust=(200, 220, 255)), 67)
    galaxy_rift(o); solar(o)
