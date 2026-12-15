"""Texturas HD (x2) para las alas y capas Divinas y Exclusivas de Blockbench.

Duplica la resolución de cada textura sin mover los UV (los .bbmodel siguen en 256: el mod y Blockbench
escalan solos) y pinta el detalle que cabe en los píxeles nuevos:
  - plumas (piezas altas y finas): raquis central, barbas en diagonal y punta más oscura;
  - el resto (huesos, membranas, tela, adornos): grano fino y vetas suaves;
  - membranas de dragón: venas; tela de las capas: trama y pliegues;
  - todas: oclusión en los bordes, luz en el borde superior y degradado de arriba abajo.
Los recortes salen de las caras de cada .bbmodel. La textura de brillo (_glow) se escala igual para que coincida pixel a pixel.

Uso: python3 tools/hd_textures/enhance.py   (lee y escribe en su sitio; guarda los originales en .orig/)
"""
import os, sys, json, io, base64
import numpy as np
from PIL import Image
from scipy import ndimage as nd

R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
A = R + '/src/common/resources/assets/joad'
S = 2

FEATHER = ('primary', 'secondary', 'covert', 'hcovert', 'feather', 'plume', 'quill')
CLOTH = ('cloth', 'row', 'cape', 'lining', 'hem', 'fringe')

def kind(name):
    n = name.lower()
    if n.startswith(FEATHER) or 'feather' in n: return 'feather'
    if 'membrane' in n: return 'membrane'
    if n.startswith(CLOTH): return 'cloth'
    return 'surface'

def regions(bbpath):
    """Rectángulos UV (x1, y1, x2, y2, tipo) de las caras del modelo, sin repetir."""
    d = json.load(open(bbpath)); out = {}
    for e in d['elements']:
        k = kind(e['name'])
        for fn, f in e['faces'].items():
            if f.get('texture') is None: continue
            u1, v1, u2, v2 = f['uv']
            x1, x2 = sorted((u1, u2)); y1, y2 = sorted((v1, v2))
            if x2 - x1 < 1 or y2 - y1 < 1: continue
            kk = k if fn in ('north', 'south') else ('surface' if k != 'cloth' else 'cloth')
            key = (int(round(x1)), int(round(y1)), int(round(x2)), int(round(y2)))
            if key not in out or kk == 'feather': out[key] = kk
    return [(a, b, c, dd, k) for (a, b, c, dd), k in out.items()]

def hd(base, glow, regs, seed):
    """base/glow: RGBA uint8 a resolución original. Devuelve ambas a x2, nítidas, con detalle nuevo."""
    rnd = np.random.default_rng(seed)
    up = lambda a: a.repeat(S, 0).repeat(S, 1)
    B = up(base).astype(float); G = up(glow)
    H, W = B.shape[:2]
    rgb = B[..., :3]; op = B[..., 3] > 0
    shade = np.ones((H, W)); add = np.zeros((H, W))
    dist = nd.distance_transform_edt(op)                       # distancia al fondo transparente
    top = op & ~np.vstack([np.zeros((1, W), bool), op[:-1]])
    # de mayor a menor: las piezas pequeñas mandan donde se pisan
    for x1, y1, x2, y2, k in sorted(regs, key=lambda r: -(r[2] - r[0]) * (r[3] - r[1])):
        X1, Y1, X2, Y2 = x1 * S, y1 * S, min(W, x2 * S), min(H, y2 * S)
        if X2 <= X1 or Y2 <= Y1: continue
        sl = (slice(Y1, Y2), slice(X1, X2))
        mask = op[sl]
        if not mask.any(): continue
        ph, pw = mask.shape
        ly, lx = np.mgrid[0:ph, 0:pw]
        fy = ly / max(1, ph - 1); fx = lx / max(1, pw - 1)
        kk = np.ones((ph, pw)); aa = np.zeros((ph, pw))
        if k == 'feather' and pw >= 4:
            c = np.abs(fx - 0.5) * 2                          # 0 en el raquis, 1 en el borde
            rach = np.abs(lx - (pw - 1) / 2) < (0.6 if pw < 10 else 1.1)
            barb = np.sin(2 * np.pi * (ly - np.abs(lx - (pw - 1) / 2) * 1.1) / 5.0)
            kk *= np.where(rach, 0.86, 1 + 0.045 * barb)
            aa += np.where(rach, 26, 0) * (1 - fy)             # raquis claro cerca de la base
            kk *= 1.07 - 0.20 * fy ** 2                         # punta más oscura
            kk *= 1 - 0.20 * c ** 4
            gap = (rnd.random(pw) < 0.12)[None, :] & (fy > 0.55) & (c > 0.5)
            kk = np.where(gap, kk * 0.86, kk)                   # pequeñas separaciones entre barbas
        elif k == 'membrane':
            n = nd.gaussian_filter(rnd.normal(0, 1, (ph, pw)), 2.0); n /= max(1e-6, np.abs(n).max())
            vein = np.abs(np.sin(fx * 7 + fy * 3 + n * 1.5)) < 0.08
            kk *= np.where(vein, 0.78, 1.0) * (1 + 0.05 * n) * (1.04 - 0.12 * fy)
        elif k == 'cloth':
            weave = ((lx + ly) % 2 == 0)
            fold = np.sin(fx * np.pi * max(2, pw // 12)) * 0.05
            n = nd.gaussian_filter(rnd.normal(0, 1, (ph, pw)), 1.5); n /= max(1e-6, np.abs(n).max())
            kk *= (1 + np.where(weave, 0.012, -0.012)) * (1 + fold) * (1 + 0.03 * n)
        else:
            n = nd.gaussian_filter(rnd.normal(0, 1, (ph, pw)), 1.0); n /= max(1e-6, np.abs(n).max())
            kk *= 1 + 0.045 * n
            kk *= 1.06 - 0.12 * fy
        # oclusión en los bordes del recorte y luz en el borde superior
        d = dist[sl]
        kk *= np.where(d <= 1, 0.84, np.where(d <= 2, 0.95, 1.0))
        aa += np.where(top[sl], 18, 0)
        shade[sl] = np.where(mask, kk, shade[sl]); add[sl] = np.where(mask, aa, add[sl])
    rgb = np.clip(rgb * shade[..., None] + add[..., None], 0, 255)
    lum = rgb.mean(2, keepdims=True)
    rgb = np.clip(lum + (rgb - lum) * 1.06, 0, 255)
    return np.dstack([rgb, B[..., 3]]).astype(np.uint8), G

def b64(im):
    b = io.BytesIO(); im.save(b, 'PNG', optimize=True); return 'data:image/png;base64,' + base64.b64encode(b.getvalue()).decode()

def embed(paths, name, img, gimg):
    for p in paths:
        if not os.path.exists(p): continue
        d = json.load(open(p))
        for t in d.get('textures', []):
            src = gimg if t['name'].endswith('_glow.png') else img
            t['width'], t['height'] = src.size
            t['uv_width'] = t.get('uv_width', 256); t['uv_height'] = t.get('uv_height', 256)
            if t.get('source', '').startswith('data:'): t['source'] = b64(src)
        json.dump(d, open(p, 'w'), separators=(',', ':'))

def run(folder, bbdir, bbsrc):
    tex = A + '/textures/cosmetics/' + folder
    bk = R + '/tools/hd_textures/.orig/' + folder
    os.makedirs(bk, exist_ok=True)
    names = sorted(f[:-4] for f in os.listdir(tex) if f.endswith('.png') and not f.endswith('_glow.png'))
    for i, n in enumerate(names):
        for suf in ('', '_glow'):
            o = bk + '/' + n + suf + '.png'
            if not os.path.exists(o): Image.open(tex + '/' + n + suf + '.png').save(o)
        base = np.array(Image.open(bk + '/' + n + '.png').convert('RGBA'))
        glow = np.array(Image.open(bk + '/' + n + '_glow.png').convert('RGBA'))
        regs = regions(A + '/bbmodels/' + bbdir + n + '.bbmodel')
        b, g = hd(base, glow, regs, 1000 + i)
        bi, gi = Image.fromarray(b, 'RGBA'), Image.fromarray(g, 'RGBA')
        bi.save(tex + '/' + n + '.png', optimize=True); gi.save(tex + '/' + n + '_glow.png', optimize=True)
        embed([A + '/bbmodels/' + bbdir + n + '.bbmodel', R + '/blockbench/' + bbsrc + n + '.bbmodel'], n, bi, gi)
    return names

if __name__ == '__main__':
    w = run('wings_bb', '', ''); c = run('capes_bb', 'capes/', 'capes/')
    print(len(w), 'alas,', len(c), 'capas en HD')
