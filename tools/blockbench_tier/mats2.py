"""Pinta cada material pedido por nombre ('tipo:color:color2') como una tesela de 32x32 RGBA y dice cómo brilla."""
import numpy as np, colorsys, math
import zlib
T = 32
yy, xx = np.mgrid[0:T, 0:T] / (T - 1.0)
def hexc(h): h = int(h, 16) if isinstance(h, str) else h; return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)
def rng(key): return np.random.default_rng(zlib.crc32(key.encode()))  # estable entre ejecuciones
def clamp(a): return np.clip(a, 0, 255)
def full(c): return np.ones((T, T)) * 255

def bevel(img, k=0.25):
    out = img.copy()
    out[0:2, :] = out[0:2, :] * (1 + k) + 18; out[:, 0:2] = out[:, 0:2] * (1 + k * 0.7) + 10
    out[-2:, :] *= (1 - k); out[:, -2:] *= (1 - k * 0.8)
    return out

def metal(c, r, engrave=True):
    g = 1.18 - 0.42 * yy + 0.10 * np.sin(xx * 9 + yy * 3)
    img = c[None, None, :] * g[..., None] + r.normal(0, 5, (T, T, 1))
    if engrave:
        for k in (10, 21):
            img[k, 3:-3] *= 0.72; img[k + 1, 3:-3] = img[k + 1, 3:-3] * 1.15 + 10
    img += (np.exp(-((xx - 0.3) ** 2 + (yy - 0.25) ** 2) / 0.02) * 70)[..., None]
    return bevel(img)

def shape_feather(tip_round=False):
    """Pluma vertical: ancha casi entera y con la punta redondeada abajo (alfa)."""
    w = 0.47 * np.sqrt(np.clip(1.0 - np.maximum(0, yy - 0.62) / 0.38, 0, 1)) * (0.8 + 0.2 * np.minimum(1, yy / 0.15))
    return (np.abs(xx - 0.5) < w).astype(float)

def feather(c, tip, r, spots=None):
    img = c[None, None, :] * (1 - yy[..., None] ** 1.5) + tip[None, None, :] * (yy[..., None] ** 1.5)
    barb = np.sin(yy * 46 + np.abs(xx - 0.5) * 34) > 0.25
    img *= (0.86 + 0.14 * barb)[..., None]
    img *= (1.08 - np.abs(xx - 0.5) * 0.55)[..., None]
    sh = np.abs(xx - 0.5) < 0.035
    img[sh] = img[sh] * 0.65 + 70
    if spots is not None:
        m = r.random((T, T)) < 0.05; img[m] = spots
    return img

def gemtile(c):
    cx, cy = xx - 0.5, yy - 0.5
    ang = (np.arctan2(cy, cx) + math.pi) / (2 * math.pi); facet = np.floor(ang * 8) % 2
    rad = np.sqrt(cx ** 2 + cy ** 2)
    img = c[None, None, :] * (0.65 + 0.35 * facet - rad * 0.5 + (rad < 0.22) * 0.35)[..., None]
    img += (np.exp(-((xx - 0.32) ** 2 + (yy - 0.28) ** 2) / 0.006) * 200)[..., None]
    img[0, :] *= 0.6; img[-1, :] *= 0.6; img[:, 0] *= 0.6; img[:, -1] *= 0.6
    return img

def scales(c, d):
    img = np.zeros((T, T, 3)); s = 8
    for y in range(T):
        for x in range(T):
            row = y // 6; ox = 4 if row % 2 else 0
            lx = ((x + ox) % s) / s - 0.5; ly = (y % 6) / 6
            v = 1 - (lx * lx * 2.6 + ly * 0.9)
            img[y, x] = c * (0.55 + 0.6 * max(0, v)) if v > 0.05 else d
    return bevel(img, 0.12)

def membrane(c, vein, r):
    img = c[None, None, :] * (0.85 + 0.25 * (1 - yy))[..., None] + r.normal(0, 4, (T, T, 1))
    m = np.zeros((T, T), bool)
    for k in range(3):
        x0 = 4 + k * 11 + r.integers(-2, 3)
        for y in range(T):
            x = int(x0 + math.sin(y * 0.3 + k) * 2.0 + y * 0.12)
            if 0 <= x < T: m[y, max(0, x - 1):x + 1] = True
    img[m] = vein
    return img, m

def stars(bg, r, dens=0.04, neb=(0.9, 0.3, 1.0)):
    img = bg[None, None, :] * (0.8 + 0.4 * (1 - yy))[..., None]
    n = np.sin(xx * 5 + r.random() * 6) * np.cos(yy * 4 - r.random() * 6)
    img += (np.clip(n, 0, 1) * 55)[..., None] * np.array(neb)
    m = r.random((T, T)) < dens; img[m] = 255
    return img, m

def sdf_heart():
    x = (xx - 0.5) * 2.4; y = (0.45 - yy) * 2.4
    return ((x * x + y * y - 1) ** 3 - x * x * y ** 3 <= 0).astype(float)

def sdf_star(n=5, r0=0.47, r1=0.2):
    cx, cy = xx - 0.5, yy - 0.52; a = np.arctan2(cx, -cy); rad = np.sqrt(cx ** 2 + cy ** 2)
    k = (a / (2 * math.pi / n)) % 1.0; lim = r1 + (r0 - r1) * np.abs(1 - 2 * k) ** 1.4
    return (rad < lim).astype(float)

def sdf_flake():
    cx, cy = xx - 0.5, yy - 0.5; m = np.zeros((T, T))
    for k in range(6):
        a = k * math.pi / 3; d = np.abs(cx * math.sin(a) - cy * math.cos(a)); t = cx * math.cos(a) + cy * math.sin(a)
        m += ((d < 0.045) & (t > 0) & (t < 0.46)); m += ((np.abs(t - 0.28) < 0.04) & (d < 0.14) & (t > 0))
    return (m > 0).astype(float)

def sdf_leaf():
    x = (xx - 0.5); y = yy
    w = 0.42 * np.sin(np.clip(y, 0, 1) * math.pi) ** 0.8
    return ((np.abs(x) < w) & (y > 0.04)).astype(float)

def sdf_petal():
    x = (xx - 0.5); y = yy
    w = 0.44 * np.sin(np.clip(y * 0.92, 0, 1) * math.pi) ** 0.5 * (1 - 0.25 * (y < 0.12))
    return (np.abs(x) < w).astype(float)

def sdf_flame(r):
    x = (xx - 0.5); y = yy
    w = 0.42 * np.clip(y, 0, 1) ** 0.75 * (1 - np.clip((y - 0.8) / 0.2, 0, 1) ** 2 * 0.25)
    w += 0.06 * np.sin(y * 18 + r.random() * 6)
    return ((np.abs(x + 0.05 * np.sin(y * 7)) < w) & (y < 0.97)).astype(float)

def sdf_circle(rr=0.47): return (np.sqrt((xx - 0.5) ** 2 + (yy - 0.5) ** 2) < rr).astype(float)

def sdf_note():
    m = ((xx - 0.36) ** 2 / 0.03 + (yy - 0.78) ** 2 / 0.018 < 1)
    m |= (np.abs(xx - 0.52) < 0.04) & (yy > 0.12) & (yy < 0.8)
    m |= (xx > 0.52) & (xx < 0.82) & (yy > 0.12) & (yy < 0.12 + 0.12 + (xx - 0.52) * 0.4)
    return m.astype(float)

def sdf_moon():
    a = np.sqrt((xx - 0.5) ** 2 + (yy - 0.5) ** 2) < 0.45; b = np.sqrt((xx - 0.68) ** 2 + (yy - 0.4) ** 2) < 0.38
    return (a & ~b).astype(float)

def sdf_cross():
    return (((np.abs(xx - 0.5) < 0.14) & (yy > 0.08) & (yy < 0.92)) | ((np.abs(yy - 0.42) < 0.14) & (xx > 0.12) & (xx < 0.88))).astype(float)

def sdf_drop():
    r = np.sqrt((xx - 0.5) ** 2 + (yy - 0.66) ** 2)
    return ((r < 0.3) | ((np.abs(xx - 0.5) < (yy - 0.05) * 0.5) & (yy < 0.66) & (yy > 0.05))).astype(float)

def sdf_gear():
    cx, cy = xx - 0.5, yy - 0.5; a = np.arctan2(cy, cx); rad = np.sqrt(cx ** 2 + cy ** 2)
    teeth = 0.36 + 0.1 * (np.cos(a * 8) > 0.2)
    return ((rad < teeth) & (rad > 0.12)).astype(float)

def sdf_skull():
    m = (((xx - 0.5) ** 2 / 0.16 + (yy - 0.42) ** 2 / 0.12) < 1) | ((np.abs(xx - 0.5) < 0.22) & (yy > 0.55) & (yy < 0.88))
    return m.astype(float)

def sdf_fang():
    w = 0.4 * (1 - yy)
    return ((np.abs(xx - 0.5) < w) & (yy > 0.02)).astype(float)

def sdf_shard():
    w = 0.42 * np.minimum(yy / 0.3, 1) * np.clip((1 - yy) / 0.7, 0, 1) ** 0.9
    return (np.abs(xx - 0.5) < w + 0.02).astype(float)

def sdf_cloudp(r):
    n = np.zeros((T, T))
    for px, py, rr in [(0.3, 0.6, 0.22), (0.55, 0.45, 0.28), (0.75, 0.62, 0.2), (0.45, 0.68, 0.22)]:
        n = np.maximum(n, (np.sqrt((xx - px) ** 2 + (yy - py) ** 2) < rr))
    return n

def rainbow():
    img = np.zeros((T, T, 3))
    for y in range(T):
        for x in range(T): img[y, x] = np.array(colorsys.hsv_to_rgb((x + y) / (2 * T), 0.6, 1)) * 255
    return img


def scales3(c, d, hi, size=T, w=None, cw=8, ch=8, r=None):
    """Escamas de dragón de tres tonos que apuntan hacia abajo, como tejas: sombra oscura entre escamas,
    tono medio en el cuerpo y un brillo en el borde de cada escama. Devuelve (rgb, máscara del borde)."""
    w = w or size
    Y, X = np.mgrid[0:size, 0:w].astype(float)
    img = np.ones((size, w, 3)) * d * 0.8; rim = np.zeros((size, w), bool)
    if r is not None: img *= (1 + r.normal(0, 0.03, (size, w, 1)))
    nr = int(size / ch) + 2
    for row in range(nr, -2, -1):               # de abajo arriba: la fila de arriba tapa a la de abajo
        top = row * ch - ch * 0.35; ox = (row % 2) * cw / 2
        for col in range(-1, int(w / cw) + 2):
            cx = col * cw + ox
            for wrap in ((0,) if w != size else (0, -w, w)):
                u = (X - cx - wrap) / (cw * 0.58); v = (Y - top) / (ch * 1.25)
                half = np.sqrt(np.clip(1 - v ** 2, 0, 1)) * (1.0 - 0.12 * v)
                inside = (v >= 0) & (v <= 1) & (np.abs(u) <= half)
                if not inside.any(): continue
                e = np.minimum(half - np.abs(u), 1 - v)            # distancia al contorno
                shade = 0.5 + 0.6 * v - 0.18 * np.abs(u)
                colr = c[None, None, :] * shade[..., None]
                spec = ((u + 0.28) ** 2 + (v - 0.42) ** 2) < 0.025
                colr = np.where(spec[..., None], colr * 0.4 + hi * 0.6, colr)
                edge = (e < 0.2) & (v > 0.3)
                colr = np.where(edge[..., None], colr * 0.25 + hi * 0.75, colr)
                colr = np.where((e < 0.07)[..., None], d * 0.7, colr)
                img[inside] = colr[inside]; rim[inside] = edge[inside]; rim[inside & (e < 0.07)] = False
    return img, rim

def membrane2(c, vein, edge, r):
    """Membrana de dragón: tono que se aclara hacia el borde, manchas suaves y venas que se ramifican."""
    img = c[None, None, :] * (0.7 + 0.45 * yy)[..., None] * (1 + 0.06 * np.sin(xx * 13 + yy * 7) * np.cos(yy * 9 - xx * 4))[..., None]
    img += r.normal(0, 3.5, (T, T, 1))
    m = np.zeros((T, T), bool)
    for k in range(2):
        x0 = 8 + k * 16 + r.integers(-2, 3)
        for y in range(T):
            x = int(x0 + math.sin(y * 0.25 + k) * 1.6 + (y - T / 2) * (k - 1) * 0.18)
            if 0 <= x < T: m[y, x] = True
            if y > 12 and y % 9 == k * 2:                         # ramitas
                for j in range(1, 5):
                    xb = x + j * (1 if k % 2 else -1)
                    if 0 <= xb < T and y + j < T: m[y + j, xb] = True
    img[m] = img[m] * 0.5 + vein * 0.5
    img[-3:] = img[-3:] * 0.45 + edge * 0.55                      # borde más claro
    return img, m

def _paint(key):
    """Devuelve (rgb, alfa, brillo) ; brillo: None | 'full' | 'spec' | 'gem' | máscara bool."""
    p = key.split(':'); k = p[0]; r = rng(key)
    c = hexc(p[1]) if len(p) > 1 and len(p[1]) == 6 else None
    c2 = hexc(p[2]) if len(p) > 2 and len(p[2]) == 6 else None
    A = full(0)
    if k == 'metal': return metal(c, r), A, 'spec'
    if k == 'pmetal': return metal(c, r, False), A, None
    if k == 'gem': return gemtile(c), A, 'gem'
    if k == 'crys':
        img = gemtile(c) * 0.6 + c * 0.5 + (np.abs(xx - yy) < 0.06)[..., None] * 90
        return img, A, 'gem'
    if k in ('fea', 'feaG'):
        sp = hexc(p[3]) if len(p) > 3 else None
        return feather(c, c2 if c2 is not None else c * 1.1, r, sp), shape_feather() * 255, ('full' if k == 'feaG' else None)
    if k == 'scale': return scales(c, c2 if c2 is not None else c * 0.55), A, None
    if k == 'mem':
        img, m = membrane(c, c2 if c2 is not None else c * 0.6, r); return img, A, None
    if k in ('dscale', 'dscaleG'):     # escamas de tres tonos: 'dscale:medio:sombra:brillo'
        hi = hexc(p[3]) if len(p) > 3 else np.minimum(c * 1.6 + 40, 255)
        img, rim = scales3(c, c2 if c2 is not None else c * 0.4, hi, r=r); return bevel(img, 0.08), A, (rim if k == 'dscaleG' else None)
    if k in ('dmem', 'dmemv'):         # membrana de dragón: 'dmem:base:vena:borde'
        e3 = hexc(p[3]) if len(p) > 3 else np.minimum(c * 1.5 + 30, 255)
        img, m = membrane2(c, c2, e3, r); return img, A, (m if k == 'dmemv' else None)
    if k == 'memv':
        img, m = membrane(c, c2, r); return img, A, m
    if k == 'e':
        v = np.exp(-((yy - 0.5) ** 2) / 0.05) * 0.7 + 0.35
        return c[None, None, :] * v[..., None] + (np.exp(-((yy - 0.5) ** 2) / 0.008) * 150)[..., None], A, 'full'
    if k == 'glass':
        return c[None, None, :] * (0.8 + 0.3 * (xx + yy > 1.1))[..., None] + (np.abs(xx - yy + 0.3) < 0.07)[..., None] * 120, A, 'full'
    if k == 'cloth':
        img = c[None, None, :] * (0.85 + 0.2 * np.sin(xx * 3.14)[..., None]) * (1 + r.normal(0, .04, (T, T, 1)))
        img *= (0.94 + 0.06 * ((np.arange(T)[None, :] + np.arange(T)[:, None]) % 3 == 0))[..., None]
        return img, A, None
    if k == 'fur':
        n = np.sin(xx * 40 + r.normal(0, 1, (T, T)) * 0.8) * 0.08 + r.normal(0, 0.05, (T, T))
        return c[None, None, :] * (1.0 + n - 0.15 * yy)[..., None], A, None
    if k == 'leather':
        img = c[None, None, :] * (1 + r.normal(0, .06, (T, T, 1)) - 0.15 * yy[..., None])
        img[[3, 28], 3:-3] = img[[3, 28], 3:-3] * 0.7; img[:, [3, 28]] *= 0.8
        return bevel(img, 0.1), A, None
    if k in ('leaf', 'petal'):
        sh = sdf_leaf() if k == 'leaf' else sdf_petal()
        img = c[None, None, :] * (0.75 + 0.35 * (1 - yy))[..., None]
        vein = np.abs(xx - 0.5) < 0.03
        if k == 'leaf': img[vein] *= 0.7
        else: img = img * (1 - 0.3 * yy[..., None]) + (c2 if c2 is not None else c) * 0.3 * yy[..., None]
        return img, sh * 255, None
    if k == 'flame':
        a = hexc(p[1]); b = hexc(p[2]) if len(p) > 2 else a * 0.6
        img = a[None, None, :] * (1 - yy[..., None]) + b[None, None, :] * yy[..., None] + (1 - yy[..., None]) * 40
        return img, np.flipud(sdf_flame(r)) * 255, 'full'
    if k == 'heart': return c[None, None, :] * (1.15 - 0.4 * yy)[..., None] + (np.exp(-((xx - .32) ** 2 + (yy - .3) ** 2) / .006) * 160)[..., None], sdf_heart() * 255, 'full'
    if k == 'star': return c[None, None, :] * (1.2 - 0.3 * np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2))[..., None] + 30, sdf_star() * 255, 'full'
    if k == 'flake': return c[None, None, :] * 1.0 + 40, sdf_flake() * 255, 'full'
    if k == 'note': return c[None, None, :] * 1.1, sdf_note() * 255, 'full'
    if k == 'moon': return c[None, None, :] * (1.1 - 0.2 * yy)[..., None], sdf_moon() * 255, 'full'
    if k == 'cross': return c[None, None, :] * 1.05 + 30, sdf_cross() * 255, 'full'
    if k == 'drop': return c[None, None, :] * (1.1 - 0.3 * yy)[..., None] + (np.exp(-((xx - .42) ** 2 + (yy - .62) ** 2) / .004) * 150)[..., None], sdf_drop() * 255, 'full'
    if k == 'bubble':
        rad = np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2)
        img = c[None, None, :] * (0.6 + 0.8 * rad)[..., None] + (np.exp(-((xx - .35) ** 2 + (yy - .32) ** 2) / .005) * 200)[..., None]
        return img, sdf_circle() * (90 + 165 * (rad > 0.38)) , 'full'
    if k == 'coin':
        rad = np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2)
        img = hexc('F2C232')[None, None, :] * (1.15 - 0.4 * yy)[..., None]
        img[(rad > 0.38) & (rad < 0.47)] *= 0.72
        img[rad < 0.17] = hexc('8A5A08')        # el símbolo ● de la moneda
        img[(rad < 0.12) & (xx < 0.47) & (yy < 0.47)] = hexc('B07A18')
        return img, sdf_circle() * 255, 'spec'
    if k == 'gear':
        img = metal(c, r, False); rad = np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2)
        img[(rad > 0.2) & (rad < 0.25)] *= 0.6
        return img, sdf_gear() * 255, 'spec'
    if k == 'skull':
        img = np.full((T, T, 3), 230.0) * (1.05 - 0.2 * yy)[..., None]
        for ex in (0.36, 0.64): img[((xx - ex) ** 2 + (yy - 0.45) ** 2) < 0.01] = (c if c is not None else hexc('101010'))
        img[(np.abs(xx - 0.5) < 0.04) & (yy > 0.58) & (yy < 0.66)] = 30
        img[(yy > 0.72) & ((np.arange(T)[None, :] % 4) == 0).repeat(T, 0)] = 60
        return img, sdf_skull() * 255, (((xx - 0.36) ** 2 + (yy - 0.45) ** 2 < 0.01) | ((xx - 0.64) ** 2 + (yy - 0.45) ** 2 < 0.01)) if c is not None else None
    if k == 'peye':
        rad = np.sqrt((xx - .5) ** 2 + ((yy - .5) * 0.85) ** 2); img = np.zeros((T, T, 3)) + hexc('1AA080')
        img[rad < 0.4] = hexc('E0B030'); img[rad < 0.3] = hexc('1AB0A0'); img[rad < 0.2] = hexc('2A50D0'); img[rad < 0.1] = hexc('101850')
        return img, (rad < 0.47) * 255.0, (rad < 0.3)
    if k == 'flower':
        ang = np.arctan2(yy - .5, xx - .5); rad = np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2)
        edge = 0.32 + 0.14 * np.cos(ang * 5); sh = rad < edge
        img = c[None, None, :] * (1.15 - 0.6 * rad)[..., None]; img[rad < 0.12] = hexc('FFD030')
        return img, sh * 255.0, None
    if k == 'fang': return np.full((T, T, 3), 240.0) * (1.05 - 0.2 * yy)[..., None], sdf_fang() * 255, None
    if k == 'shard':
        img = c[None, None, :] * (0.7 + 0.5 * (xx > 0.5))[..., None] + (np.abs(xx - 0.5) < 0.04)[..., None] * 80
        return img, sdf_shard() * 255, 'gem'
    if k == 'cloudp': return c[None, None, :] * (1.1 - 0.35 * yy)[..., None], sdf_cloudp(r) * 255, None
    if k == 'ink': return c[None, None, :] * (1.0 - 0.3 * yy)[..., None], sdf_circle(0.45) * 255, 'full'
    if k == 'bolt2':
        m = np.zeros((T, T), bool); xs = [18, 10, 20, 12, 16]
        for i in range(T):
            x = int(np.interp(i, [0, 8, 16, 24, 31], xs)); m[i, max(0, x - 2):x + 3] = True
        return np.full((T, T, 3), 0.0) + c, m * 255.0, 'full'
    if k == 'scalesv':  # escamas con brillo entre ellas
        img = scales(c, c2); m = img.mean(2) < (c2.mean() + 5); return img, A, m
    if k == 'stars':
        img, m = stars(c, r, neb=(c2 / 255) if c2 is not None else (0.9, 0.3, 1.0)); return img, A, m
    if k == 'rune':
        img = c[None, None, :] * (0.9 + r.normal(0, .05, (T, T, 1))); m = np.zeros((T, T), bool)
        m[6:26, 15:17] = True; m[6:8, 9:23] = True; a = r.integers(0, 3)
        if a == 0: m[14:16, 9:23] = True
        if a == 1:
            for i in range(14): m[10 + i, 9 + i // 2] = True
        if a == 2: m[24:26, 11:21] = True; m[16:18, 19:23] = True
        img[m] = c2 if c2 is not None else hexc('5AD8FF'); return bevel(img, 0.2), A, m
    if k == 'eye':
        img = np.full((T, T, 3), 235.0); rad = np.sqrt((xx - .5) ** 2 + (yy - .5) ** 2)
        img[rad < 0.4] = c; img[rad < 0.3] = c * 1.25; img[(np.abs(xx - .5) < 0.07) & (rad < 0.34)] = 15
        img[((xx - .38) ** 2 + (yy - .36) ** 2) < 0.004] = 255
        return img, A, rad < 0.4
    if k == 'pupil':  # ojo de mascota (negro brillante)
        img = np.full((T, T, 3), 18.0); img[((xx - .35) ** 2 + (yy - .32) ** 2) < 0.02] = 255
        return img, A, None
    if k == 'lava':
        img = hexc('3A2A28')[None, None, :] * (0.8 + 0.3 * r.random((T, T, 1))); n = np.sin(xx * 9 + np.sin(yy * 7) * 2) * np.sin(yy * 8 + xx * 3)
        m = np.abs(n) < 0.12; img[m] = (c if c is not None else hexc('FF7A1A')); return img, A, m
    if k == 'sculk':
        img = hexc('0E2A30')[None, None, :] * (0.8 + 0.3 * r.random((T, T, 1))); m = r.random((T, T)) < 0.07
        m |= np.abs(np.sin(xx * 6 + yy * 3)) < 0.06; img[m] = c if c is not None else hexc('3AF0F0'); return img, A, m
    if k == 'neon':
        img = c[None, None, :] * (0.9 + 0.15 * (1 - yy))[..., None]; m = np.zeros((T, T), bool)
        m[4:6, 3:-3] = True; m[-6:-4, 3:-3] = True; m[4:-4, 3:5] = True; m[14:16, 8:-8] = True
        img[m] = c2; return bevel(img, 0.2), A, m
    if k == 'ice':
        img = c[None, None, :] * (0.85 + 0.3 * (1 - yy))[..., None] + (np.abs(xx * 0.7 - yy + 0.4) < 0.05)[..., None] * 90
        img += (np.abs(xx * 0.4 - yy + 0.8) < 0.03)[..., None] * 70; return img, A, 'spec'
    if k == 'rock':
        img = c[None, None, :] * (0.8 + 0.35 * r.random((T, T, 1)) ** 2 - 0.15 * yy[..., None]); return bevel(img, 0.15), A, None
    if k == 'wood':
        img = c[None, None, :] * (0.88 + 0.12 * np.sin(xx * 30 + np.sin(yy * 5) * 3))[..., None]; return bevel(img, 0.1), A, None
    if k == 'straw':
        img = c[None, None, :] * (0.85 + 0.2 * (np.sin(yy * 60 + xx * 4) > 0))[..., None]; return img, A, None
    if k == 'horn':   # cuerno / garra: oscuro en la base, claro en la punta, con brillo
        img = c[None, None, :] * (0.55 + 0.7 * yy + r.normal(0, .03, (T, T)))[..., None]
        img += (np.exp(-((xx - .3) ** 2) / .004) * 60)[..., None]; return bevel(img, 0.18), A, None
    if k == 'bone':
        img = hexc('E8E0C8')[None, None, :] * (1.05 - 0.25 * yy + r.normal(0, .03, (T, T)))[..., None]; return bevel(img, 0.15), A, None
    if k == 'slime':
        cc = c; img = np.ones((T, T, 1)) * cc * 0.9; inner = (np.abs(xx - .5) < .28) & (np.abs(yy - .5) < .28)
        img[inner] = cc * 0.7; img += (np.exp(-((xx - .25) ** 2 + (yy - .22) ** 2) / .01) * 100)[..., None]; return img, A, 'spec'
    if k == 'cloud':
        n = np.zeros((T, T))
        for _ in range(10):
            px, py, rr = r.random(), r.random(), 0.15 + r.random() * 0.25
            n += np.exp(-((xx - px) ** 2 + (yy - py) ** 2) / (rr * rr * 0.4))
        return c[None, None, :] * (0.72 + 0.28 * np.clip(n / n.max(), 0, 1) - yy * 0.15)[..., None], A, None
    if k == 'water':
        img = c[None, None, :] * (0.8 + 0.25 * np.sin(xx * 12 + np.sin(yy * 8) * 2))[..., None]; img += (np.sin(xx * 12 + yy * 6) > 0.92)[..., None] * 90
        return img, A, 'spec'
    if k == 'stripe':
        return np.where((np.sin((xx + yy) * 18) > 0)[..., None], c, c2).astype(float) * (1.05 - 0.15 * yy)[..., None], A, None
    if k == 'check':
        return np.where((((xx * 4).astype(int) + (yy * 4).astype(int)) % 2 == 0)[..., None], c, c2).astype(float), A, None
    if k == 'dots':
        img = c[None, None, :] * (1.05 - 0.2 * yy)[..., None]
        for px, py in [(0.25, 0.3), (0.7, 0.22), (0.5, 0.65), (0.15, 0.78), (0.85, 0.7)]:
            img[((xx - px) ** 2 + (yy - py) ** 2) < 0.012] = c2
        return img, A, None
    if k == 'rainbow': return rainbow(), A, 'full'
    if k == 'bolt':
        m = np.zeros((T, T), bool); xs = [16, 10, 18, 12, 20]
        for i in range(T):
            x = int(np.interp(i, [0, 8, 16, 24, 31], xs)); m[i, max(0, x - 2):x + 3] = True
        img = np.full((T, T, 3), 0.0); img[m] = hexc('FFF27A'); img[~m] = (c if c is not None else hexc('FFE040')) * 0.8
        return img, A, 'full'
    if k == 'planet':
        n = np.sin(xx * 6 + r.random() * 6) + np.sin(yy * 7 + np.sin(xx * 5) * 2) + r.normal(0, .2, (T, T))
        img = np.where((n > 0.5)[..., None], c2, c).astype(float) * (1.15 - 0.4 * np.sqrt((xx - .3) ** 2 + (yy - .3) ** 2))[..., None]
        return img, A, None
    if k == 'skin':
        return c[None, None, :] * (1.06 - 0.16 * yy + r.normal(0, .025, (T, T)))[..., None], A, None
    if k == 'face':  # cara de creeper / calabaza: patrón en fondo
        img = c[None, None, :] * (1 + r.normal(0, .06, (T, T, 1))); m = np.zeros((T, T), bool)
        m[8:14, 6:12] = True; m[8:14, 20:26] = True; m[14:20, 12:20] = True; m[18:26, 9:13] = True; m[18:26, 19:23] = True
        img[m] = c2; return img, A, (m if p[3:] == ['glow'] else None)
    if k == 'solid': return bevel(c[None, None, :] * (1.1 - 0.25 * yy)[..., None], 0.12), A, None
    if k == 'flat': return c[None, None, :] * np.ones((T, T, 1)), A, None
    if k == 'glow': return c[None, None, :] * np.ones((T, T, 1)) * 1.05, A, 'full'
    raise ValueError('material desconocido: ' + key)

def glow_tile(img, alpha, mode):
    col = img * 0.65 + 255 * 0.35; a = np.zeros((T, T))
    if mode is None: return np.zeros((T, T, 4))
    if isinstance(mode, str):
        if mode == 'full': a[:] = 235
        elif mode == 'spec':
            a = np.clip((img.mean(2) - 200) * 3, 0, 150); col = np.full((T, T, 3), 255.0)
        elif mode == 'gem': a = 110 + 100 * np.exp(-((xx - 0.5) ** 2 + (yy - 0.5) ** 2) / 0.05)
    else: a = np.where(mode, 240, 0)
    a = np.minimum(a, alpha)
    return np.dstack([clamp(col), a])

def paint(key):
    img, a, m = _paint(key)
    img = np.broadcast_to(np.asarray(img, float), (T, T, 3)).copy(); a = np.broadcast_to(np.asarray(a, float), (T, T)).copy()
    return clamp(img), a, m
