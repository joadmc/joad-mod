# v3.7 "todo a Blender", tanda 3: alas Dragon Emperor y Thunder God, cubo por cubo (mismos IDs).
# Uso: python3 wings_v4_gen.py <salida>
import math, random, sys
from wings_v2_gen import Atlas, mul
from wings_v3_gen import dragon

# ---------------------------------------------------------------- Dragón Emperador: membrana carmesí y oro, cuernos y monedas ●
def dragon_emperor(out):
    def coins(A, groups):
        A.solid('coin', (255, 206, 60), (255, 230, 140)); A.solid('coin_c', (255, 246, 190), (255, 255, 220))
        cs = []
        for i, (x, y) in enumerate(((-6.5, 14.5), (6.0, 13.0), (-2.5, 11.5), (3.0, 16.5))):
            cs += [A.box((x, y, 4.0), (1.3, 1.3, 0.3), 'coin'), A.box((x, y, 4.2), (0.5, 0.5, 0.1), 'coin_c')]
        groups.append({'name': 'bob_spin_coins', 'origin': [0, 14, 4.0], 'rotation': [0, 0, 0], 'children': cs})
        # corona de cuernos dorados sobre la espina
        groups.append({'name': 'crest', 'origin': [0, 26, 2.5], 'rotation': [0, 0, 0], 'children': [
            A.box((0, 27.6, 2.5), (0.7, 2.2, 0.7), 'bone'), A.box((-1.0, 27.0, 2.5), (0.6, 1.6, 0.6), 'bone', (0, 0, 25)),
            A.box((1.0, 27.0, 2.5), (0.6, 1.6, 0.6), 'bone', (0, 0, -25)), A.box((0, 28.9, 2.5), (0.5, 0.5, 0.5), 'gem', (0, 0, 45))]})
    dragon(out, 'dragon_emperor', dict(bone=(255, 200, 60), bone_d=(190, 120, 24), claw=(255, 250, 220), claw_g=(255, 255, 230), edge=(255, 196, 64),
                                       gem=(60, 220, 120), mem_in=(200, 30, 40), mem_out=(110, 10, 24), vein=(255, 210, 90), dust=(255, 220, 120)), 71, coins)

# ---------------------------------------------------------------- Dios del Trueno: placas de acero enormes con rayos dorados
def thunder_god(out):
    random.seed(81); A = Atlas()
    STEEL = [(176, 186, 204), (146, 158, 178), (116, 128, 150), (86, 96, 118)]
    GOLD, GOLD_D = (255, 206, 60), (190, 130, 30)
    A.solid('steel', (170, 180, 196)); A.solid('steel_d', (90, 100, 120)); A.solid('gold', GOLD, (255, 236, 150)); A.solid('gold_d', GOLD_D)
    A.solid('bolt', (255, 244, 140), (255, 255, 200)); A.solid('core', (140, 220, 255), (200, 240, 255))
    def strip(W, L):
        x, y = A.alloc(W + 1, L)
        for v in range(L):
            t = v / (L - 1)
            for uu_ in range(W + 1):
                uu = min(uu_, W - 1); c = STEEL[min(3, int(t * 4))]
                if uu == W - 1 and v > L // 3: c = GOLD if v % 3 else GOLD_D   # filo dorado en la punta
                elif uu == W // 2: c = mul(c, 1.12)                          # nervio pulido
                if v >= L - 2 and uu != W // 2: continue                    # punta afilada
                if v == L // 2 and 0 < uu < W - 1: c = (255, 236, 120)       # remache de rayo
                c = mul(c, 1 + random.uniform(-0.04, 0.04)); A.tex.putpixel((x + uu_, y + v), (*c, 255))
                if v == L // 2 and 0 < uu < W - 1: A.glow.putpixel((x + uu_, y + v), (255, 240, 170, 200))
        return x, y
    def plate(base, L, W, ang, z):
        x, y = strip(W, L); bx, by = base
        fr = {'uv': [x, y, x + W, y + L], 'texture': 0}; side = {'uv': [x + W, y, x + W + 1, y + L], 'texture': 0}
        faces = {'north': fr, 'south': dict(fr), 'east': side, 'west': dict(side), 'up': {'uv': [x, y, x + W, y + 1], 'texture': 0},
                 'down': {'uv': [x, y + L - 1, x + W, y + L], 'texture': 0}}
        return A.cube([bx - W / 2, by - L, z], [bx + W / 2, by, z + 0.6], [bx, by, z], [0, 0, ang], faces)
    S = 0.62; BZ = 4.0
    def P(px, pz): return (px * S, 21 + (pz - 21) * S)
    groups = []
    for side, pre in ((1, 'right'), (-1, 'left')):
        pts = [P(side * 2.5, 23), P(side * 12, 33), P(side * 22, 40), P(side * 31, 43)]   # ancho y recto: alas gigantes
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
            sz = [1.6, 1.4, 1.2][i]; (arm if i == 0 else hand).append(A.box(((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, BZ), (L + 0.5, sz, sz), 'steel', (0, 0, ang)))
        for i, p in enumerate(pts[:3]):
            s = [2.2, 2.0, 1.7][i]; tgt = arm if i == 0 else hand
            tgt += [A.box((p[0], p[1], BZ), (s, s, s), 'gold', (0, 0, 45)), A.box((p[0], p[1], BZ + s / 2 + 0.15), (0.8, 0.8, 0.3), 'core', (0, 0, 45))]
        tip = pts[3]; ta = math.degrees(math.atan2(pts[3][1] - pts[2][1], pts[3][0] - pts[2][0]))
        hand += [A.box((tip[0] + side * 0.6, tip[1], BZ), (2.4, 0.9, 0.9), 'gold', (0, 0, ta)), A.box((tip[0] + side * 1.8, tip[1], BZ), (1.0, 0.5, 0.5), 'gold_d', (0, 0, ta))]
        for row, (N, z0, Lk, W) in enumerate([(12, 2.3, 1.0, 3), (8, 2.95, 0.55, 3), (6, 3.5, 0.32, 2)]):
            for i in range(N):
                s = 0.05 + 0.9 * i / (N - 1); (bx, by), sg = sample(s)
                ang = -4 + 58 * (s ** 1.15)
                L = max(4, round((20 + 14 * s) * Lk * S + random.uniform(-0.4, 0.4)))
                (arm if sg == 0 else hand).append(plate((bx, by - 0.3), L, W, side * ang, z0 + i * 0.012))
        # rayo dorado en zigzag sobre las placas
        bolt = []; x, y = pts[1][0], pts[1][1] - 2.0
        for k in range(5):
            nx, ny = x + side * (1.6 if k % 2 == 0 else 0.4), y - 2.0
            L = math.hypot(nx - x, ny - y); ang = math.degrees(math.atan2(ny - y, nx - x))
            bolt.append(A.box(((x + nx) / 2, (y + ny) / 2, 4.9), (L + 0.3, 0.6, 0.35), 'bolt', (0, 0, ang))); x, y = nx, ny
        hand.append({'name': f'flicker_bolt_{pre}', 'origin': [round(pts[1][0], 3), round(pts[1][1], 3), 4.3], 'rotation': [0, 0, 0], 'children': bolt})
        groups.append({'name': f'{pre}_arm', 'origin': [side * 1.0, 23.5, 2.0], 'rotation': [0, 0, 0], 'children': arm + [
            {'name': f'{pre}_hand', 'origin': [round(pts[1][0], 3), round(pts[1][1], 3), 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    core = [A.box((0, 21.0, 2.5), (2.8, 2.8, 0.7), 'steel_d', (0, 0, 45)), A.box((0, 21.0, 2.95), (1.6, 1.6, 0.3), 'gold', (0, 0, 45)), A.box((0, 21.0, 3.15), (0.7, 0.7, 0.2), 'core', (0, 0, 45))]
    groups.append({'name': 'core', 'origin': [0, 21, 2.5], 'rotation': [0, 0, 0], 'children': core})
    sparks = [A.box((x, y, 4.6), (0.45, 0.45, 0.45), 'bolt', (45, 0, 45)) for x, y in ((-12, 24), (11, 22), (-6, 18), (7, 27))]
    groups.append({'name': 'bob_flicker_sparks', 'origin': [0, 22, 4.6], 'rotation': [0, 0, 0], 'children': sparks})
    A.save('thunder_god', groups, out)

# ================================================================ tanda 4: alas de plumas con el método de Celestial, con paleta y adornos propios
def feathered(out, name, seed, FEATHER, TIP, BONE, BONE_L, GEM, tipglow=True, arc=(22, 35, 46, 52), S=0.6, extra=None, pairs=1):
    random.seed(seed); A = Atlas()
    A.solid('bone', BONE); A.solid('bone_l', BONE_L); A.solid('gem', GEM, (255, 255, 255))
    def strip(W, L, kind, i):
        x, y = A.alloc(W + 1, L)
        for v in range(L):
            t = v / (L - 1)
            for uu_ in range(W + 1):
                uu = min(uu_, W - 1)
                if kind == 'p':
                    c = FEATHER[min(len(FEATHER) - 1, int(t * len(FEATHER)))]
                    if t > 0.45: k = min(1, (t - 0.45) / 0.4); tc = TIP(i); c = tuple(int(c[j] * (1 - k) + tc[j] * k) for j in range(3))
                    if W > 2 and uu == W // 2 and v < L - 2: c = mul(c, 1.1)
                    if uu in (0, W - 1) and W > 2: c = mul(c, 0.84)
                    if v >= L - 1 and uu != W // 2: continue
                else:
                    c = FEATHER[0] if v < L - 1 else mul(FEATHER[1], 0.85)
                    if uu == 0: c = mul(c, 0.86)
                c = mul(c, 1 + random.uniform(-0.04, 0.04)); A.tex.putpixel((x + uu_, y + v), (*c, 255))
                if kind == 'p' and tipglow and t > 0.6: A.glow.putpixel((x + uu_, y + v), (*TIP(i), int(255 * min(1, (t - 0.6) / 0.4))))
        return x, y
    def feather(base, L, W, ang, z, kind, i):
        x, y = strip(W, L, kind, i); bx, by = base
        fr = {'uv': [x, y, x + W, y + L], 'texture': 0}; side = {'uv': [x + W, y, x + W + 1, y + L], 'texture': 0}
        faces = {'north': fr, 'south': dict(fr), 'east': side, 'west': dict(side), 'up': {'uv': [x, y, x + W, y + 1], 'texture': 0}, 'down': {'uv': [x, y + L - 1, x + W, y + L], 'texture': 0}}
        return A.cube([bx - W / 2, by - L, z], [bx + W / 2, by, z + 0.5], [bx, by, z], [0, 0, ang], faces)
    def P(px, pz): return (px * S, 21 + (pz - 21) * S)
    groups = []
    for pi in range(pairs):
        lift, BZ, sc = [(0, 4.0, 1.0), (-4, 3.0, 0.62), (3, 3.2, 0.5)][pi]   # 2.º par más bajo y 3.º más alto, ambos detrás
        for side, pre in ((1, 'right'), (-1, 'left')):
            pre = pre if pi == 0 else pre + str(pi + 1)
            ARC = [((10, arc[1]), (19, arc[2]), (28, arc[3])), ((8, 16), (14, 12), (19, 9)), ((5, 33), (8, 42), (10, 50))][pi]
            pts = [P(side * 2.5 * (1 if pi == 0 else 0.8), 22 + lift * 0.4)] + [P(side * a, b) for a, b in ARC]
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
                sz = [1.4, 1.2, 1.0][i] * (1 if pi == 0 else 0.8); (arm if i == 0 else hand).append(A.box(((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, BZ), (L + 0.5, sz, sz), 'bone', (0, 0, ang)))
            for i, p in enumerate(pts[:3]):
                s_ = [2.0, 1.8, 1.6][i] * (1 if pi == 0 else 0.7); tgt = arm if i == 0 else hand
                tgt += [A.box((p[0], p[1], BZ), (s_, s_, s_), 'bone_l', (0, 0, 45)), A.box((p[0], p[1], BZ + s_ / 2 + 0.15), (0.7, 0.7, 0.3), 'gem', (0, 0, 45))]
            spec = [[(13, 'p', BZ - 1.7), (9, 'c', BZ - 1.15), (7, 'c', BZ - 0.6)], [(9, 'p', BZ - 1.2), (6, 'c', BZ - 0.65)], [(7, 'p', BZ - 1.2), (4, 'c', BZ - 0.65)]][pi]
            for row, (N, kind, z0) in enumerate(spec):
                for i in range(N):
                    s_ = 0.04 + 0.9 * i / (N - 1); (bx, by), sg = sample(s_)
                    ang = -10 + 62 * (s_ ** 1.2) if kind == 'p' else -6 + 60 * (s_ ** 1.2)
                    if kind == 'p':
                        L = int(18 + 10 * s_) if s_ < 0.6 else int(28 + 5 * math.sin((s_ - 0.6) / 0.4 * math.pi * 0.8))
                        L = max(5, round(L * S * sc + random.uniform(-0.5, 0.5))); W = 3
                    else:
                        L = max(3, round(([10, 6][row - 1] + 3 * math.sin(s_ * math.pi)) * S * sc)); W = 2
                    (arm if sg == 0 else hand).append(feather((bx, by - 0.3), L, W, side * ang, z0 + i * 0.012, kind, i))
            o = [side * 1.0, 23.5 + lift * 0.4, 2.0]
            groups.append({'name': f'{pre}_arm', 'origin': o, 'rotation': [0, 0, 0], 'children': arm + [
                {'name': f'{pre}_hand', 'origin': [round(pts[1][0], 3), round(pts[1][1], 3), 2.0], 'rotation': [0, 0, 0], 'children': hand}]})
    groups.append({'name': 'brooch', 'origin': [0, 20.5, 2], 'rotation': [0, 0, 0], 'children': [A.box((0, 20.5, 2.5), (2.4, 2.4, 0.6), 'bone_l', (0, 0, 45)), A.box((0, 20.5, 2.9), (1.1, 1.1, 0.3), 'gem', (0, 0, 45))]})
    if extra: extra(A, groups)
    A.save(name, groups, out)

def champion(out):   # laurel dorado: plumas verde hoja con borde de oro
    def laurel(A, groups):
        A.solid('leaf', (110, 170, 60), (200, 240, 140)); A.solid('lgold', (255, 210, 70), (255, 236, 150))
        lv = []
        for k in range(9):
            a = 2 * math.pi * k / 9; x, z = math.cos(a) * 2.6, math.sin(a) * 2.6; y = 34.2
            lv.append(A.box((x, y, z), (1.1, 0.45, 0.6), 'leaf', (0, -math.degrees(a) + 90, 20)))
        lv.append(A.box((0, 34.2, -2.7), (0.7, 0.7, 0.4), 'lgold', (0, 0, 45)))
        groups.append({'name': 'bob_spin_laurel', 'origin': [0, 34.2, 0], 'rotation': [0, 0, 0], 'children': lv})
    feathered(out, 'champion', 121, [(120, 180, 66), (100, 160, 54), (84, 140, 44), (70, 120, 36)], lambda i: (255, 214, 80),
              (230, 170, 40), (255, 226, 120), (90, 220, 120), extra=laurel)

def arcane_king(out):   # plumas moradas con runas que giran
    def runes(A, groups):
        A.solid('rune', (200, 140, 255), (230, 190, 255))
        rs = [A.box((math.cos(k * math.pi / 3) * 3.4, 20.5 + math.sin(k * math.pi / 3) * 3.4, 3.0), (0.9, 0.9, 0.3), 'rune', (0, 0, 45)) for k in range(6)]
        groups.append({'name': 'spinz_runes', 'origin': [0, 20.5, 3.0], 'rotation': [0, 0, 0], 'children': rs})
        cr = [A.box((0, 33.6, 0), (3.0, 0.7, 3.0), 'bone_l')] + [A.box((x, 34.4, z), (0.5, 1.0, 0.5), 'bone_l') for x, z in ((-1.2, -1.2), (1.2, -1.2), (-1.2, 1.2), (1.2, 1.2), (0, -1.3), (0, 1.3))] + [A.box((0, 33.6, -1.6), (0.6, 0.6, 0.2), 'gem', (0, 0, 45))]
        groups.append({'name': 'bob_crown', 'origin': [0, 33.6, 0], 'rotation': [0, 0, 0], 'children': cr})
    feathered(out, 'arcane_king', 131, [(120, 70, 190), (96, 50, 160), (70, 34, 130), (46, 20, 96)], lambda i: (200, 140, 255) if i % 2 else (140, 230, 255),
              (230, 180, 60), (255, 220, 110), (200, 120, 255), extra=runes)

import colorsys
def _rb(i, s=0.55): return tuple(int(c * 255) for c in colorsys.hsv_to_rgb((i % 13) / 13, s, 1.0))
def _halo(A, groups, col, glowc, y=34.0, r=2.6, n=12, name='spin_bob_halo'):
    A.solid('halo', col, glowc)
    hs = [A.box((math.cos(k * 2 * math.pi / n) * r, y, math.sin(k * 2 * math.pi / n) * r), (1.5, 0.45, 0.6), 'halo', (0, -k * 360 / n + 90, 0)) for k in range(n)]
    groups.append({'name': name, 'origin': [0, y, 0], 'rotation': [0, 0, 0], 'children': hs})
WHITE_F = [(250, 250, 255), (236, 238, 250), (222, 226, 244), (210, 214, 236)]
def seraph(out):      # seis alas blancas con puntas doradas y aro de luz
    feathered(out, 'seraph', 141, WHITE_F, lambda i: (255, 214, 90), (230, 176, 50), (255, 226, 120), (255, 240, 170), pairs=3,
              extra=lambda A, g: _halo(A, g, (255, 220, 110), (255, 240, 170)))
def archangel(out):   # cuatro alas doradas con puntas arcoíris y aro
    feathered(out, 'archangel', 151, [(255, 226, 130), (244, 204, 96), (230, 184, 70), (214, 164, 54)], lambda i: _rb(i), (200, 150, 40), (255, 236, 150), (255, 255, 255), pairs=2,
              extra=lambda A, g: _halo(A, g, (255, 236, 150), (255, 250, 210)))
def holy_light(out):  # cuatro alas blancas con luz arcoíris y un anillo de luz detrás
    def ring(A, g):
        A.solid('ring', (255, 250, 220), (255, 255, 240))
        rs = [A.box((math.cos(k * math.pi / 8) * 4.2, 22.0 + math.sin(k * math.pi / 8) * 4.2, 6.2), (1.7, 0.5, 0.4), 'ring', (0, 0, k * 22.5 + 90)) for k in range(16)]
        g.append({'name': 'spinz_ring', 'origin': [0, 22.0, 6.2], 'rotation': [0, 0, 0], 'children': rs})
    feathered(out, 'holy_light', 161, WHITE_F, lambda i: _rb(i, 0.4), (220, 220, 236), (255, 255, 255), (200, 240, 255), pairs=2, extra=ring)
def rainbow_seraph(out):  # cuatro alas que pasan por el arcoíris, con runas que giran
    def runes(A, g):
        rs = []
        for k in range(8):
            A.solid('rune%d' % k, _rb(k * 13 / 8, 0.9), (255, 255, 255))
            rs.append(A.box((math.cos(k * math.pi / 4) * 3.6, 21.0 + math.sin(k * math.pi / 4) * 3.6, 6.2), (1.4, 1.4, 0.35), 'rune%d' % k, (0, 0, 45)))
        g.append({'name': 'spinz_runes', 'origin': [0, 21.0, 6.2], 'rotation': [0, 0, 0], 'children': rs})
    feathered(out, 'rainbow_seraph', 171, [(255, 140, 160), (255, 200, 120), (150, 230, 150), (130, 180, 255)], lambda i: _rb(i + 8, 0.6), (230, 230, 250), (255, 255, 255), (255, 255, 255), pairs=2, extra=runes)

if __name__ == '__main__' and len(sys.argv) > 2:
    for n in sys.argv[2:]: globals()[n](sys.argv[1])
    sys.exit()

if __name__ == '__main__':
    dragon_emperor(sys.argv[1]); thunder_god(sys.argv[1])
