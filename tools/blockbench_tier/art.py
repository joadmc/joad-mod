"""Dibujos grandes (64x128) para capas y alas de mariposa: la tela entera de la capa o el par de alas pintado."""
import numpy as np, math, colorsys
from mats2 import hexc, sdf_star, scales3
W, H = 64, 128

def grid(h=H, w=W):
    y, x = np.mgrid[0:h, 0:w]; return x / (w - 1.0), y / (h - 1.0)

def lerp(a, b, t): return a * (1 - t[..., None]) + b * t[..., None]

def blob(x, y, cx, cy, rx, ry): return ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 < 1

def stamp(img, glow, mask, col, g=False):
    img[mask] = col
    if g: glow[mask] = True

def star_stamp(img, glow, x, y, cx, cy, s, col, g=True):
    m = (np.abs(x - cx) * W < s) & (np.abs(y - cy) * H < 0.6) | (np.abs(y - cy) * H < s) & (np.abs(x - cx) * W < 0.6)
    stamp(img, glow, m, col, g)

# ================================================================== CAPAS
def cape(spec, seed):
    """spec: dict(base=(c1,c2), pattern=[...], torn=bool). Devuelve rgba (H,W,4) y máscara de brillo."""
    r = np.random.default_rng(seed); x, y = grid()
    c1 = hexc(spec['base'][0]); c2 = hexc(spec['base'][1] if len(spec['base']) > 1 else spec['base'][0])
    img = lerp(c1, c2, y ** 1.1)
    img *= (0.9 + 0.12 * np.sin(x * math.pi))[..., None]               # pliegue de tela
    img *= (1 + r.normal(0, 0.025, (H, W, 1)))
    glow = np.zeros((H, W), bool); alpha = np.full((H, W), 255.0)
    for p in spec.get('pattern', []):
        k = p[0]; a = p[1:]
        if k == 'stars':
            n = int(a[0]) if a else 40
            for _ in range(n):
                cx, cy = r.random(), r.random() * 0.95; s = 1 + r.integers(0, 3)
                star_stamp(img, glow, x, y, cx, cy, s, np.array([255, 255, 240.0]))
        elif k == 'dots':
            col = hexc(a[0]); n = int(a[1]); g = len(a) > 2
            for _ in range(n):
                stamp(img, glow, blob(x, y * 2, r.random(), r.random() * 2, 0.04 + r.random() * 0.03, 0.04 + r.random() * 0.03), col, g)
        elif k == 'flames':  # llamas que suben desde abajo
            col1, col2 = hexc(a[0]), hexc(a[1]); h0 = float(a[2]) if len(a) > 2 else 0.45
            edge = 1 - h0 + 0.12 * np.sin(x * 19 + 1) + 0.08 * np.sin(x * 41) + r.normal(0, 0.01, (W,))[None, :]
            m = y > edge; t = np.clip((y - edge) / h0, 0, 1)
            img[m] = lerp(col1, col2, t)[m]; glow |= m
        elif k == 'stripes_h':
            cols = [hexc(c) for c in a[0]]; n = int(a[1])
            idx = (y * n).astype(int) % len(cols)
            for i, c in enumerate(cols): img[idx == i] = img[idx == i] * 0.25 + c * 0.75
        elif k == 'stripes_v':
            cols = [hexc(c) for c in a[0]]; n = int(a[1])
            idx = (x * n * 0.999).astype(int) % len(cols)
            for i, c in enumerate(cols): img[idx == i] = img[idx == i] * 0.25 + c * 0.75
        elif k == 'diag':
            c = hexc(a[0]); m = np.sin((x * 1.0 + y * 0.5) * float(a[1])) > 0.3; img[m] = img[m] * 0.3 + c * 0.7
        elif k == 'border':
            c = hexc(a[0]); w = float(a[1]) if len(a) > 1 else 0.06; g = len(a) > 2
            m = (x < w) | (x > 1 - w) | (y > 1 - w * 0.5); stamp(img, glow, m, c, g)
        elif k == 'runes':
            c = hexc(a[0])
            for i in range(10):
                cx = 0.2 + 0.6 * r.random(); cy = 0.08 + i * 0.09
                m = (np.abs(x - cx) < 0.12) & (np.abs(y - cy) < 0.006) | (np.abs(x - cx - r.uniform(-.1, .1)) < 0.015) & (np.abs(y - cy) < 0.03)
                stamp(img, glow, m, c, True)
        elif k == 'waves':
            c = hexc(a[0]); g = len(a) > 1
            for i in range(7):
                yc = 0.14 + i * 0.13; m = np.abs(y - yc - 0.025 * np.sin(x * 12 + i)) < 0.008
                stamp(img, glow, m, c, g)
        elif k == 'bolts':
            c = hexc(a[0]); n = int(a[1]) if len(a) > 1 else 3
            for i in range(n):
                cx = 0.15 + 0.7 * (i + r.random() * 0.5) / n; px, py = cx, 0.0
                while py < 1:
                    nx = px + r.uniform(-0.12, 0.12); ny = py + r.uniform(0.06, 0.14)
                    for t in np.linspace(0, 1, 30):
                        xi = int((px + (nx - px) * t) * (W - 1)); yi = int((py + (ny - py) * t) * (H - 1))
                        if 0 <= xi < W and 0 <= yi < H: img[yi, max(0, xi - 1):xi + 1] = c; glow[yi, max(0, xi - 1):xi + 1] = True
                    px, py = nx, ny
        elif k == 'emblem':
            kind = a[0]; c = hexc(a[1]); cy = float(a[2]) if len(a) > 2 else 0.35; g = len(a) > 3
            cx = 0.5
            if kind == 'crown':
                m = (np.abs(x - cx) < 0.22) & (y > cy) & (y < cy + 0.05)
                for k2 in (-0.2, -0.1, 0, 0.1, 0.2): m |= (np.abs(x - cx - k2) < 0.035 - abs(y - cy + 0.03) * 0.3) & (y > cy - 0.06 - (0.03 if k2 == 0 else 0)) & (y <= cy)
                stamp(img, glow, m, c, g)
            elif kind == 'skull':
                m = blob(x, y, cx, cy, 0.2, 0.07) | ((np.abs(x - cx) < 0.12) & (y > cy) & (y < cy + 0.09))
                stamp(img, glow, m, c, g)
                for ex in (-0.08, 0.08): stamp(img, glow, blob(x, y, cx + ex, cy, 0.05, 0.022), np.array([20, 20, 20.0]))
                for ang in (35, -35):
                    t = math.radians(ang); d = np.abs((x - cx) * math.sin(t) * 2 - (y - cy - 0.17) * math.cos(t)) < 0.012
                    stamp(img, glow, d & (np.abs(x - cx) < 0.3) & (np.abs(y - cy - 0.17) < 0.07), c, g)
            elif kind == 'creeper':
                q = lambda x0, y0, x1, y1: (x > x0) & (x < x1) & (y > y0) & (y < y1)
                m = q(.22, cy, .42, cy + .1) | q(.58, cy, .78, cy + .1) | q(.42, cy + .1, .58, cy + .2) | q(.32, cy + .15, .42, cy + .28) | q(.58, cy + .15, .68, cy + .28)
                stamp(img, glow, m, c, g)
            elif kind == 'shield':
                m = (np.abs(x - cx) < 0.28 * np.clip(1 - (y - cy) / 0.28, 0, 1) ** 0.5) & (y > cy - 0.12) & (y < cy + 0.28)
                stamp(img, glow, m, c, g); stamp(img, glow, (np.abs(x - cx) < 0.03) & (y > cy - 0.08) & (y < cy + 0.2) | (np.abs(y - cy) < 0.012) & (np.abs(x - cx) < 0.2), c * 0.6)
            elif kind == 'sun':
                stamp(img, glow, blob(x, y, cx, cy, 0.2, 0.1), c, g)
                for i in range(12):
                    t = i * math.pi / 6; d = np.abs((x - cx) * math.sin(t) - (y - cy) * 2 * math.cos(t)) < 0.02
                    rr = np.sqrt((x - cx) ** 2 + ((y - cy) * 2) ** 2)
                    stamp(img, glow, d & (rr > 0.22) & (rr < 0.36) & (((x - cx) * math.cos(t) + (y - cy) * 2 * math.sin(t)) > 0), c, g)
            elif kind == 'moon':
                m = blob(x, y, cx, cy, 0.2, 0.1) & ~blob(x, y, cx + 0.09, cy - 0.03, 0.18, 0.09); stamp(img, glow, m, c, g)
            elif kind == 'coin':
                stamp(img, glow, blob(x, y, cx, cy, 0.22, 0.11), c, g); stamp(img, glow, blob(x, y, cx, cy, 0.17, 0.085), c * 0.82, g)
                stamp(img, glow, blob(x, y, cx, cy, 0.08, 0.04), c * 0.45)
            elif kind == 'eye':
                stamp(img, glow, blob(x, y, cx, cy, 0.24, 0.06), np.array([230, 230, 230.0])); stamp(img, glow, blob(x, y, cx, cy, 0.09, 0.045), c, True)
                stamp(img, glow, blob(x, y, cx, cy, 0.03, 0.04), np.array([10, 10, 10.0]))
            elif kind == 'flake':
                for i in range(6):
                    t = i * math.pi / 3; d = np.abs((x - cx) * math.sin(t) - (y - cy) * 2 * math.cos(t)) < 0.018
                    rr = np.sqrt((x - cx) ** 2 + ((y - cy) * 2) ** 2); stamp(img, glow, d & (rr < 0.3), c, g)
            elif kind == 'diamond':
                m = (np.abs(x - cx) / 0.2 + np.abs(y - cy) / 0.12) < 1; stamp(img, glow, m, c, g)
                stamp(img, glow, ((np.abs(x - cx) / 0.2 + np.abs(y - cy) / 0.12) < 0.55) & (x < cx), np.minimum(c * 1.3, 255), g)
            elif kind == 'rune':
                rr = np.sqrt((x - cx) ** 2 + ((y - cy) * 2) ** 2)
                m = (np.abs(rr - 0.3) < 0.02) | (np.abs(rr - 0.2) < 0.012) | ((np.abs(x - cx) < 0.015) & (rr < 0.2)) | ((np.abs(y - cy) < 0.008) & (rr < 0.2))
                stamp(img, glow, m, c, True)
            elif kind == 'heart':
                xs = (x - cx) / 0.25; ys = (cy - y) / 0.12
                stamp(img, glow, (xs * xs + ys * ys - 1) ** 3 - xs * xs * ys ** 3 <= 0, c, g)
            elif kind == 'wings':
                for sd in (-1, 1):
                    for i in range(5):
                        m = blob(x, y, cx + sd * (0.1 + i * 0.07), cy + i * 0.02, 0.05, 0.05 + i * 0.01); stamp(img, glow, m, c, g)
            elif kind == 'tree':
                stamp(img, glow, (np.abs(x - cx) < 0.03) & (y > cy) & (y < cy + 0.25), c * 0.6); stamp(img, glow, blob(x, y, cx, cy, 0.25, 0.1), c, g)
        elif k == 'scales':
            c = hexc(a[0]); d = c * 0.55
            rows = (y * 26).astype(int); off = (rows % 2) * 0.5; lx = ((x * 7 + off) % 1.0) - 0.5; ly = (y * 26) % 1.0
            v = 1 - (lx * lx * 2.6 + ly * 0.9); img = np.where((v > 0.05)[..., None], c * (0.55 + 0.6 * np.clip(v, 0, 1))[..., None], d)
        elif k == 'dscales':   # escamas de dragón de tres tonos: ('dscales', medio, sombra, brillo, brillo_que_brilla)
            c, d, hi = hexc(a[0]), hexc(a[1]), hexc(a[2])
            sc, rim = scales3(c, d, hi, size=H, w=W, cw=8, ch=7, r=r)
            fade = np.clip((y - 0.04) / 0.08, 0, 1)[..., None]           # bajo el cuello se funde con la tela
            img = img * (1 - fade) + sc * fade
            if len(a) > 3 and a[3]: glow |= rim & (fade[..., 0] > 0.5)
        elif k == 'hue':       # tiñe todo en arcoíris conservando las luces y sombras
            lum = img.mean(2, keepdims=True) / 255.0; h = (y * float(a[0]) + x * 0.25) % 1.0
            hc = np.stack(np.vectorize(lambda v: colorsys.hsv_to_rgb(v, 0.75, 1.0))(h), -1) * 255
            img = np.clip(lum * hc * 1.25, 0, 255)
        elif k == 'spine':     # franja oscura por el centro donde nacen las púas
            c = hexc(a[0]); m = np.abs(x - 0.5) < 0.06 + 0.02 * np.sin(y * 60)
            img[m] = img[m] * 0.35 + c * 0.65
        elif k == 'diamonds':
            c = hexc(a[0]); g = len(a) > 1
            m = ((np.abs(((x * 4) % 1) - 0.5) + np.abs(((y * 8) % 1) - 0.5)) < 0.12); stamp(img, glow, m, c, g)
        elif k == 'aurora':
            for i, hc in enumerate(a[0]):
                c = hexc(hc); yc = 0.2 + i * 0.22; m = np.abs(y - yc - 0.06 * np.sin(x * 6 + i * 2)) < 0.07
                img[m] = img[m] * 0.35 + c * 0.65; glow |= m
        elif k == 'gradient_rainbow':
            for yy_ in range(H):
                img[yy_] = np.array(colorsys.hsv_to_rgb(yy_ / H, 0.65, 1.0)) * 255
            glow |= True
        elif k == 'swirl':
            c = hexc(a[0]); ang = np.arctan2((y - 0.45) * 2, x - 0.5); rr = np.sqrt((x - 0.5) ** 2 + ((y - 0.45) * 2) ** 2)
            m = np.sin(ang * 3 + rr * 18) > 0.6; img[m] = img[m] * 0.4 + c * 0.6
        elif k == 'leaves':
            c = hexc(a[0])
            for _ in range(int(a[1]) if len(a) > 1 else 30):
                cx, cy = r.random(), r.random(); t = r.uniform(0, math.pi)
                m = (((x - cx) * math.cos(t) + (y - cy) * 2 * math.sin(t)) / 0.07) ** 2 + ((-(x - cx) * math.sin(t) + (y - cy) * 2 * math.cos(t)) / 0.03) ** 2 < 1
                img[m] = c * r.uniform(0.75, 1.15)
        elif k == 'vines':
            c = hexc(a[0])
            for i in range(4):
                cx = 0.12 + i * 0.25; m = (np.abs(x - cx - 0.04 * np.sin(y * 20 + i)) < 0.018) & (y < 0.6 + 0.35 * r.random()); img[m] = c
        elif k == 'drips':
            c = hexc(a[0]); g = len(a) > 1
            for i in range(9):
                cx = 0.05 + i * 0.11 + r.uniform(-.02, .02); L = r.uniform(0.08, 0.25)
                m = (np.abs(x - cx) < 0.025) & (y < L) | blob(x, y, cx, L, 0.04, 0.02); stamp(img, glow, m, c, g)
        elif k == 'cracks':
            c = hexc(a[0]); n = np.sin(x * 11 + np.sin(y * 21) * 2) * np.sin(y * 17 + x * 5)
            m = np.abs(n) < 0.06; stamp(img, glow, m, c, True)
        elif k == 'bubbles':
            c = hexc(a[0])
            for _ in range(int(a[1]) if len(a) > 1 else 14):
                cx, cy, s = r.random(), r.random(), r.uniform(0.03, 0.07)
                rr = np.sqrt(((x - cx) / s) ** 2 + ((y - cy) * 2 / s) ** 2); stamp(img, glow, (rr < 1) & (rr > 0.6), c, True)
        elif k == 'petals':
            c = hexc(a[0])
            for _ in range(int(a[1]) if len(a) > 1 else 20):
                cx, cy = r.random(), r.random(); stamp(img, glow, blob(x, y, cx, cy, 0.05, 0.014) | blob(x, y, cx, cy, 0.025, 0.028), c)
        elif k == 'coins':
            for _ in range(int(a[0]) if a else 10):
                cx, cy = r.uniform(.1, .9), r.uniform(.05, .95)
                stamp(img, glow, blob(x, y, cx, cy, 0.07, 0.035), hexc('F2C232'), True); stamp(img, glow, blob(x, y, cx, cy, 0.025, 0.013), hexc('8A5A08'))
        elif k == 'eyes':
            c = hexc(a[0])
            for _ in range(int(a[1]) if len(a) > 1 else 6):
                cx, cy = r.uniform(.15, .85), r.uniform(.1, .9)
                stamp(img, glow, blob(x, y, cx, cy, 0.09, 0.02), c * 0.6, True); stamp(img, glow, blob(x, y, cx, cy, 0.04, 0.018), c, True)
        elif k == 'sunset':
            cols = [hexc(c) for c in a[0]]
            for yy_ in range(H):
                t = yy_ / (H - 1) * (len(cols) - 1); i = min(int(t), len(cols) - 2); f = t - i
                img[yy_] = cols[i] * (1 - f) + cols[i + 1] * f
    if spec.get('torn'):
        for xi in range(W):
            cut = int(H - 4 - abs(math.sin(xi * 0.7)) * 10 - r.integers(0, 4)); alpha[cut:, xi] = 0
    if spec.get('points'):   # borde inferior en picos
        n = int(spec['points'])
        for xi in range(W):
            f = (xi + 0.5) / W * n; tri = 1 - abs((f % 1.0) - 0.5) * 2      # 1 en la punta, 0 entre picos
            cut = int(H - 13 + tri * 13); alpha[cut:, xi] = 0
    if spec.get('lining'):
        pass
    img = np.clip(img, 0, 255)
    return np.dstack([img, alpha]), glow

# ================================================================== ALAS DE MARIPOSA
def butterfly(spec, seed):
    """Ala derecha: mitad de arriba (64x64) ala superior, mitad de abajo (64x64) ala inferior; raíz a la izquierda."""
    r = np.random.default_rng(seed); out = np.zeros((H, W, 4)); glow = np.zeros((H, W), bool)
    c1 = hexc(spec['c1']); c2 = hexc(spec['c2']); edge = hexc(spec.get('edge', '101010')); vein = hexc(spec.get('vein', spec.get('edge', '101010')))
    shape = spec.get('shape', 'round')
    for half in (0, 1):
        x, y = grid(64, 64)
        if shape == 'long':   # libélula: alas largas y finas
            m = blob(x, y, 0.5, 0.55 if half == 0 else 0.45, 0.5, 0.16)
        elif shape == 'heart':
            xs = (x - 0.55) / 0.42; ys = (0.5 - y) / 0.42 if half == 0 else (y - 0.5) / 0.42
            m = (xs * xs + ys * ys - 1) ** 3 - xs * xs * ys ** 3 <= 0
        elif shape == 'fin':  # aleta de koi
            m = (y > 0.15 + x * 0.25) & (y < 0.95 - 0.2 * np.sin(x * 9) * x) if half == 0 else (y < 0.85 - x * 0.25) & (y > 0.05 + 0.2 * np.sin(x * 9) * x)
            m &= x < 0.98
        else:
            if half == 0: m = blob(x, y, 0.5, 0.55, 0.52, 0.42) & ~blob(x, y, 1.05, 1.1, 0.35, 0.35) & (x > 0.02)
            else: m = blob(x, y, 0.38, 0.4, 0.4, 0.5) & (x > 0.02)
        d = np.sqrt((x - 0.0) ** 2 + ((y - (1.0 if half == 0 else 0.0))) ** 2)
        img = lerp(c1, c2, np.clip(d / 1.1, 0, 1))
        if spec.get('rainbow'):
            for yy_ in range(64):
                for xx_ in range(64): img[yy_, xx_] = np.array(colorsys.hsv_to_rgb((xx_ + yy_ + half * 40) / 140.0, 0.55, 1)) * 255
        g = np.zeros((64, 64), bool)
        if spec.get('stars'):
            st = r.random((64, 64)) < 0.035; img[st] = 255; g |= st
        # venas
        root = (0.0, 1.0 if half == 0 else 0.0)
        for k in range(6):
            ang = math.radians(8 + k * 14)
            if half == 0: dist = np.abs((x - root[0]) * math.sin(ang) + (y - root[1]) * math.cos(ang))
            else: dist = np.abs((x - root[0]) * math.sin(ang) - (y - root[1]) * math.cos(ang))
            t = dist < 0.012
            img[t & m] = vein
            if spec.get('glow_veins'): g |= t & m
        # borde
        inner = blob(x, y, 0.5, 0.55, 0.45, 0.35) if half == 0 else blob(x, y, 0.38, 0.4, 0.33, 0.43)
        if shape in ('round', 'heart'):
            bm = m & ~inner; img[bm] = edge
            if spec.get('edge_dots'):
                for i in range(9):
                    t = i / 8.0
                    cx = 0.12 + 0.8 * t if half == 0 else 0.1 + 0.6 * t; cy = (0.2 + 0.2 * abs(t - 0.6)) if half == 0 else (0.85 - 0.15 * abs(t - 0.5))
                    img[blob(x, y, cx, cy, 0.025, 0.025) & m] = 245
        for (sx, sy, s, col) in spec.get('spots', []):
            if (half == 0) == (sy < 0.5):
                cy = (sy * 2) if half == 0 else (sy - 0.5) * 2; sm = blob(x, y, sx, cy, s, s) & m
                img[sm] = hexc(col); img[blob(x, y, sx, cy, s * 0.5, s * 0.5) & m] = hexc(col) * 0.3 + 60
                if spec.get('glow_spots'): g |= sm
        if spec.get('glow_all'): g |= m
        a = np.where(m, spec.get('alpha', 255), 0)
        out[half * 64:(half + 1) * 64, :, :3] = np.clip(img, 0, 255); out[half * 64:(half + 1) * 64, :, 3] = a
        glow[half * 64:(half + 1) * 64] = g & m
    return out, glow
