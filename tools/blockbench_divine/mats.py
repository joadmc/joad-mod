"""Pinta la biblioteca de materiales (teselas de 32x32) para el atlas de los modelos divinos."""
import numpy as np, colorsys, math, random
T = 32
S = 1  # escala HD: las teselas miden 32*S px (los UV del modelo no cambian)
def setup(scale):
    global T, S, yy, xx
    S = scale; T = 32 * scale
    yy, xx = np.mgrid[0:T, 0:T] / (T - 1.0)
def hexc(h): return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)
def rng(seed): return np.random.default_rng(seed)
def clamp(a): return np.clip(a, 0, 255)
yy, xx = np.mgrid[0:T, 0:T] / (T - 1.0)

def bevel(img, k=0.28):
    out = np.broadcast_to(img, (T, T, 3)).astype(float).copy(); b = 2 * S
    out[0:b, :] = out[0:b, :] * (1 + k) + 20
    out[:, 0:b] = out[:, 0:b] * (1 + k * 0.7) + 12
    out[-b:, :] *= (1 - k)
    out[:, -b:] *= (1 - k * 0.8)
    if S > 1:
        # sombreado HD: oclusión suave hacia los bordes y brillo fino en la arista
        edge = np.minimum(np.minimum(xx, 1 - xx), np.minimum(yy, 1 - yy))
        out *= (0.9 + 0.1 * np.clip(edge * 8, 0, 1))[..., None]
        out[S:S + max(1, S // 2), b:-b] = out[S:S + max(1, S // 2), b:-b] * 1.08 + 14
    return out

def metal(c, seed=1, engrave=True):
    c = hexc(c); r = rng(seed)
    g = 1.18 - 0.42 * yy + 0.10 * np.sin(xx * 9 + yy * 3)
    img = c[None, None, :] * g[..., None]
    img += r.normal(0, 5, (T, T, 1))
    if S > 1:
        # metal cepillado: vetas horizontales finas
        img *= (1 + 0.035 * np.repeat(r.normal(0, 1, (T, 1)), T, 1))[..., None]
    if engrave:
        for k in (10, 21):
            k *= S; m = 3 * S
            img[k:k + S, m:-m] *= 0.72; img[k + S:k + 2 * S, m:-m] = img[k + S:k + 2 * S, m:-m] * 1.15 + 10
    spec = np.exp(-((xx - 0.3) ** 2 + (yy - 0.25) ** 2) / 0.02) * 70
    img += spec[..., None]
    return bevel(img)

def marble(c=0xF2F0EA, vein=0xB8B4C8, seed=2):
    c = hexc(c); v = hexc(vein); r = rng(seed)
    img = c[None, None, :] * (1.04 - 0.12 * yy)[..., None]
    n = np.sin(xx * 7 + np.sin(yy * 9 + seed) * 2.2 + r.normal(0, .15, (T, T)) * 3)
    m = np.clip(1 - np.abs(n) * 6, 0, 1) * 0.55
    img = img * (1 - m[..., None]) + v * m[..., None]
    return bevel(img, 0.15)

def gem(c, seed=3):
    c = hexc(c)
    img = np.zeros((T, T, 3))
    cx, cy = xx - 0.5, yy - 0.5
    ang = (np.arctan2(cy, cx) + math.pi) / (2 * math.pi)
    facet = np.floor(ang * 8) % 2
    rad = np.sqrt(cx ** 2 + cy ** 2)
    shade = 0.65 + 0.35 * facet - rad * 0.5 + (rad < 0.22) * 0.35
    img = c[None, None, :] * shade[..., None]
    img += (np.exp(-((xx - 0.32) ** 2 + (yy - 0.28) ** 2) / 0.006) * 200)[..., None]
    if S > 1:
        # destellos internos y aristas finas entre facetas
        edge = np.abs(((ang * 8) % 1) - 0.5) > 0.46
        img[edge] = img[edge] * 1.25 + 25
        img += (np.exp(-((xx - 0.62) ** 2 + (yy - 0.66) ** 2) / 0.002) * 120)[..., None]
    img[0:S, :] *= 0.6; img[-S:, :] *= 0.6; img[:, 0:S] *= 0.6; img[:, -S:] *= 0.6
    return img

def feather(c, tip=None, seed=4):
    c = hexc(c); tp = hexc(tip) if tip is not None else c * 1.1
    img = c[None, None, :] * (1 - yy[..., None]) + tp[None, None, :] * yy[..., None]
    barb = (np.sin((xx * 1.0 + np.abs(yy - 0.5) * 0.0) * 0 + (yy * 40 + np.abs(xx - 0.5) * 30)) > 0.2)
    img *= (0.88 + 0.12 * barb)[..., None]
    shaft = np.abs(xx - 0.5) < 0.04
    img[shaft] = img[shaft] * 0.7 + 60
    img *= (1 - np.abs(xx - 0.5) * 0.5)[..., None]
    if S > 1:
        # barbas finas en diagonal desde el raquis y pequeñas separaciones
        fine = np.sin((yy * 90 - np.abs(xx - 0.5) * 60))
        img *= (1 + 0.06 * fine * (np.abs(xx - 0.5) > 0.05))[..., None]
    return img

def scales(c, c2=None, seed=5):
    c = hexc(c); d = hexc(c2) if c2 is not None else c * 0.6
    img = np.zeros((T, T, 3))
    s = 8 * S
    for y in range(T):
        for x in range(T):
            row = y // (s // 2 + 2)
            ox = (s // 2) if row % 2 else 0
            lx = ((x + ox) % s) / s - 0.5
            ly = (y % (s // 2 + 2)) / (s // 2 + 2)
            v = 1 - (lx * lx * 2.6 + ly * 0.9)
            img[y, x] = c * (0.55 + 0.6 * max(0, v) + (0.25 * max(0, v - 0.75) if S > 1 else 0)) if v > 0.05 else d
    return bevel(img, 0.12)

def cloud(c=0xE8EEF8, seed=6):
    c = hexc(c); r = rng(seed)
    n = np.zeros((T, T))
    for k in range(10):
        px, py, rr = r.random(), r.random(), 0.15 + r.random() * 0.25
        n += np.exp(-((xx - px) ** 2 + (yy - py) ** 2) / (rr * rr * 0.4))
    sh = 0.72 + 0.28 * np.clip(n / n.max(), 0, 1) - yy * 0.15
    return c[None, None, :] * sh[..., None]

def energy(c, seed=7):
    c = hexc(c)
    v = np.exp(-((yy - 0.5) ** 2) / 0.05) * 0.7 + 0.35
    img = c[None, None, :] * v[..., None] + (np.exp(-((yy - 0.5) ** 2) / 0.008) * 160)[..., None]
    return img

def fire(seed=8):
    r = rng(seed)
    n = yy + r.normal(0, 0.08, (T, T)) + 0.1 * np.sin(xx * 14)
    a = hexc(0xFFF6A0); b = hexc(0xFF9A1E); d = hexc(0xD8301A)
    img = np.where((n < 0.4)[..., None], a, np.where((n < 0.75)[..., None], b, d))
    return img.astype(float)

def stars(bg=0x1A1040, seed=9, dens=0.03):
    r = rng(seed); bg = hexc(bg)
    img = bg[None, None, :] * (0.8 + 0.4 * (1 - yy))[..., None]
    neb = np.sin(xx * 5 + seed) * np.cos(yy * 4 - seed)
    img += (np.clip(neb, 0, 1) * 50)[..., None] * np.array([0.9, 0.3, 1.0])
    m = r.random((T, T)) < dens / (S * 1.4 if S > 1 else 1)
    if S > 1:
        # estrellas grandes con cruz de luz, además de las pequeñas
        for _ in range(int(dens * 40)):
            x, y = r.integers(S * 2, T - S * 2, 2)
            m[y, x - S:x + S + 1] = True; m[y - S:y + S + 1, x] = True
    img[m] = 255
    return img, m

def rune(bg=0x2A1A48, glyph=0xC88CFF, seed=10):
    r = rng(seed); bg = hexc(bg)
    img = bg[None, None, :] * (0.9 + r.normal(0, .05, (T, T, 1)))
    m = np.zeros((T, T), bool)
    q = lambda a, b: slice(a * S, b * S)
    m[q(6, 26), q(15, 17)] = True; m[q(6, 8), q(9, 23)] = True
    a = rng(seed).integers(0, 3)
    if a == 0: m[q(14, 16), q(9, 23)] = True
    if a == 1: [m.__setitem__((q(10 + i, 11 + i), slice((9 + i // 2) * S, (10 + i // 2) * S)), True) for i in range(14)]
    if a == 2: m[q(24, 26), q(11, 21)] = True; m[q(16, 18), q(19, 23)] = True
    if S > 1:
        # círculo grabado alrededor del glifo
        rr = np.sqrt((xx - 0.5) ** 2 + (yy - 0.5) ** 2)
        m |= np.abs(rr - 0.44) < 0.018
    img[m] = hexc(glyph)
    return bevel(img, 0.2), m

def velvet(c, seed=11):
    c = hexc(c); r = rng(seed)
    img = c[None, None, :] * (0.85 + 0.25 * np.sin(xx * 3.14)[..., None]) * (1 + r.normal(0, .04, (T, T, 1)))
    if S > 1:
        img *= (1 + 0.05 * np.sin(xx * 9 + np.sin(yy * 4) * 1.5))[..., None]  # pliegues del terciopelo
    return img

def ermine():
    img = np.full((T, T, 3), 245.0)
    for (x, y) in [(6, 6), (20, 10), (10, 20), (26, 24), (16, 28)]:
        x *= S; y *= S
        img[y:y + 4 * S, x:x + 2 * S] = 20; img[y + S:y + 2 * S, x - S:x + 3 * S] = 20
    if S > 1:
        img *= (1 + 0.04 * np.sin(yy * 120 + np.sin(xx * 30) * 2))[..., None]  # pelo fino
    return img * (1 - yy[..., None] * 0.1)

def rainbow():
    img = np.zeros((T, T, 3))
    for y in range(T):
        for x in range(T):
            h = (x + y) / (2 * T)
            img[y, x] = np.array(colorsys.hsv_to_rgb(h, 0.55, 1)) * 255
    return img

def eye(iris):
    img = np.full((T, T, 3), 240.0)
    cx, cy = xx - 0.5, yy - 0.5; r = np.sqrt(cx ** 2 + cy ** 2)
    ir = hexc(iris)
    img[r < 0.36] = ir * 1.0
    img[r < 0.28] = ir * 1.3
    img[r < 0.13] = 15
    img[(np.abs(cx + 0.12) < 0.05) & (np.abs(cy + 0.12) < 0.05)] = 255
    return img, r < 0.36

def planet(c1, c2, seed=12):
    r = rng(seed); a = hexc(c1); b = hexc(c2)
    n = np.sin(xx * 6 + r.random() * 6) + np.sin(yy * 7 + np.sin(xx * 5) * 2) + r.normal(0, .2, (T, T))
    img = np.where((n > 0.5)[..., None], b, a).astype(float)
    img *= (1.15 - 0.4 * np.sqrt((xx - 0.3) ** 2 + (yy - 0.3) ** 2))[..., None]
    return img

def bands(c1, c2):
    a = hexc(c1); b = hexc(c2)
    k = (np.sin(yy * 22 + np.sin(xx * 6)) > 0)[..., None]
    return np.where(k, a, b).astype(float) * (1.1 - 0.3 * xx)[..., None]

def solid(c, shade=True):
    c = hexc(c)
    img = c[None, None, :] * ((1.1 - 0.25 * yy)[..., None] if shade else 1)
    return bevel(img, 0.12)

def bolt():
    img = np.full((T, T, 3), 0.0); m = np.zeros((T, T), bool)
    xs = [16 * S, 10 * S, 18 * S, 12 * S, 20 * S]
    for i in range(T):
        x = int(np.interp(i, [0, 8 * S, 16 * S, 24 * S, T - 1], xs))
        m[i, max(0, x - 2 * S):x + 3 * S] = True
    img[m] = hexc(0xFFF27A); img[~m] = hexc(0xFFE040) * 0.8
    return img

def lighten(img, k=0.55): return img * (1 - k) + 255 * k

# nombre -> (función que devuelve rgb, modo de brillo) ; brillo: None | 'full' | 'mask' | 'spec'
def build():
    M = {}
    def add(name, img, glow=None):
        M[name] = (clamp(img), glow)
    add('gold', metal(0xE8B530, 1), 'spec'); add('gold_dark', metal(0xA8741A, 2, False))
    add('gold_plain', metal(0xF0C040, 3, False), 'spec')
    add('silver', metal(0xD6DCE8, 4), 'spec'); add('steel', metal(0x8A94A8, 5, False))
    add('obsidian', metal(0x2A2236, 6, False)); add('crimson', metal(0x9A1E28, 7))
    add('marble', marble()); add('marble_gold', marble(0xF6F0DC, 0xD8B85A, 4))
    for n, c in [('diamond', 0x7AF0FF), ('ruby', 0xFF2E4C), ('sapphire', 0x3A6AFF), ('emerald', 0x2EE07A),
                 ('amethyst', 0xB25CFF), ('topaz', 0xFFC83A), ('pearl', 0xFFF4FA), ('rose', 0xFF7AD8)]:
        add(n, gem(hexc(c).astype(int) @ [65536, 256, 1]), 'gem')
    add('feather_white', feather(0xFFFFFF, 0xDCE4FF), None); add('feather_gold', feather(0xFFE08A, 0xE0A020))
    add('feather_rainbow', rainbow() * 0.6 + feather(0xFFFFFF) * 0.4, 'full')
    add('scale_gold', scales(0xF0C040, 0x8A5A10)); add('scale_white', scales(0xF4F4FF, 0xA8B0D0))
    add('scale_red', scales(0xC0283A, 0x5A0C14)); add('scale_purple', scales(0x8A4ADF, 0x3A1A6A))
    add('cloud', cloud()); add('cloud_dark', cloud(0x6A7488, 16))
    add('fire', fire(), 'full'); add('bolt', bolt(), 'full')
    for n, c in [('e_gold', 0xFFD34A), ('e_white', 0xFFFFFF), ('e_cyan', 0x5AF0FF), ('e_purple', 0xC070FF),
                 ('e_pink', 0xFF6AD8), ('e_orange', 0xFF8A2A), ('e_blue', 0x5A8AFF), ('e_green', 0x5AFFA0)]:
        add(n, energy(hexc(c).astype(int) @ [65536, 256, 1]), 'full')
    s, m = stars(); add('stars', s, ('mask', m))
    s, m = stars(0x0A0A1A, 21, 0.05); add('void', s, ('mask', m))
    for i in range(4):
        s, m = rune(seed=30 + i); add('rune%d' % i, s, ('mask', m))
    add('velvet_red', velvet(0xA01830)); add('velvet_black', velvet(0x22202C)); add('velvet_purple', velvet(0x5A2A9A))
    add('ermine', ermine()); add('rainbow', rainbow(), 'full')
    for n, c in [('eye_rainbow', 0xFF5AD8), ('eye_gold', 0xFFC020), ('eye_cyan', 0x40E8FF), ('eye_red', 0xFF2020), ('eye_purple', 0xB040FF)]:
        s, m = eye(hexc(c).astype(int) @ [65536, 256, 1]); add(n, s, ('mask', m))
    add('planet_earth', planet(0x2A6AE0, 0x3AC060, 1)); add('planet_mars', planet(0xD86030, 0xA03A20, 2))
    add('planet_ice', planet(0xB8F0FF, 0xFFFFFF, 3)); add('planet_lava', planet(0x3A1010, 0xFF6A1A, 4), 'spec')
    add('planet_gas', bands(0xE8C08A, 0xB07A4A)); add('planet_violet', bands(0x9A6AFF, 0x5A2AA8))
    add('black', solid(0x0A0A10, False)); add('white', solid(0xFFFFFF)); add('skin', solid(0xF4D0B0))
    add('robe', solid(0xF6F4FF)); add('owl', scales(0x7A4ACF, 0x3A1A6A)); add('owl_belly', feather(0xD8C0FF, 0xB89AF0))
    add('beak', solid(0xFFB030)); add('dark_cloud', cloud(0x3A4058, 22)); add('wood', solid(0x6A4428))
    add('core_white', energy(0xFFFFFF), 'full'); add('ring_orange', energy(0xFF9A3A), 'full')
    # v3.7 (siempre al final: así no se mueve ninguna tesela de los modelos que ya existen)
    add('fur_white', cloud(0xFFFFFF, 31)); add('pine', velvet(0x1E7A3A, 35))
    add('scale_ice', scales(0xC8F2FF, 0x5AA0D8)); add('scale_jade', scales(0x34D08A, 0x0C5A3A))
    add('fur_fox', velvet(0xE8702A, 33)); add('fur_cream', velvet(0xFFF0DC, 34))
    return M

def glow_tile(img, mode):
    a = np.zeros((T, T)); col = lighten(img, 0.35)
    if mode is None: return np.zeros((T, T, 4))
    if mode == 'full': a[:] = 235
    elif mode == 'spec':
        a = np.clip((img.mean(2) - 200) * 3, 0, 160)
        col = np.full((T, T, 3), 255.0)
    elif mode == 'gem':
        a = 120 + 100 * np.exp(-((xx - 0.5) ** 2 + (yy - 0.5) ** 2) / 0.05)
    elif isinstance(mode, tuple):
        a = np.where(mode[1], 240, 0)
    return np.dstack([clamp(col), a])
