"""Visor por software para los modelos tier: misma geometría que DivineModels/DivineWings/DivineCapes (pose fija)."""
import json, math, os, numpy as np, colorsys
from PIL import Image, ImageFilter
import common
A = common.ROOT + '/src/common/resources/assets/joad'
_T = {}
def tex():
    if not _T:
        _T['a'] = np.asarray(Image.open(A + '/textures/cosmetics/tier/atlas.png').convert('RGBA')).astype(float)
        _T['g'] = np.asarray(Image.open(A + '/textures/cosmetics/tier/atlas_glow.png').convert('RGBA')).astype(float)
    return _T['a'], _T['g']
def Rx(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Ry(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rz(a): a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def M4(R=None, T=None, S=None):
    m = np.eye(4)
    if R is not None: m[:3, :3] = R
    if S is not None: m[:3, :3] *= S
    if T is not None: m[:3, 3] = T
    return m
def rotm(r): return M4(Rz(r[2]) @ Ry(r[1]) @ Rx(r[0]))
FACES = ['north', 'south', 'east', 'west', 'up', 'down']
def corners(f, a, b):
    return {0: [(b[0], b[1], a[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2]), (a[0], b[1], a[2])],
            1: [(a[0], b[1], b[2]), (a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], b[1], b[2])],
            2: [(b[0], b[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (b[0], b[1], a[2])],
            3: [(a[0], b[1], a[2]), (a[0], a[1], a[2]), (a[0], a[1], b[2]), (a[0], b[1], b[2])],
            4: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], b[1], a[2])],
            5: [(a[0], a[1], b[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])]}[f]
def load(id):
    d = json.load(open(A + '/bbmodels/tier/%s.bbmodel' % id)); els = {e['uuid']: e for e in d['elements']}
    def node(n):
        return dict(name=n['name'], origin=n['origin'], rot=n.get('rotation', [0, 0, 0]),
                    cubes=[els[c] for c in n['children'] if isinstance(c, str)], kids=[node(c) for c in n['children'] if not isinstance(c, str)])
    return [node(n) for n in d['outliner']]

def quads(roots, kind, t=40):
    out = []
    def bone(b, M):
        o = np.array(b['origin'], float); L = M4(T=o); nm = b['name']; tk = nm.split('_')
        if kind == 'wings' and (nm.startswith('right') or nm.startswith('left')) and nm.endswith('_arm'):
            side = 1 if nm.startswith('right') else -1; L = L @ M4(Ry(side * 16))   # alas abiertas hacia atrás
        if kind == 'cape' and nm.startswith('row') and nm != 'row1': L = L @ M4(Rx(-2.5))
        if kind == 'cape' and nm == 'cape': L = L @ M4(Rx(-8))
        L = L @ rotm(b['rot'])
        if 'spin' in tk: L = L @ M4(Ry(t * 2.5))
        if 'pulse' in tk: L = L @ M4(S=1.0)
        L = L @ M4(T=-o); N = M @ L
        for c in b['cubes']:
            co = np.array(c['origin'], float); C = N @ M4(T=co) @ rotm(c['rotation']) @ M4(T=-co)
            for f in range(6):
                fc = c['faces'][FACES[f]]
                if fc.get('texture') is None: continue
                q = np.array([list(p) + [1] for p in corners(f, c['from'], c['to'])]) @ C.T
                out.append((q[:, :3], fc['uv'], f))
        for k in b['kids']: bone(k, N)
    for r in roots:
        M = np.eye(4)
        if r['name'] == 'pet': M = M4(T=(-15, 24 + 3 - 4 - 4, 1))
        bone(r, M)
    return out

def steve():
    S = []
    def box(a, b, col):
        for f in range(6): S.append((np.array(corners(f, a, b), float), col, f))
    box((-4, 24, -4), (4, 32, 4), (190, 140, 110)); box((-4, 12, -2), (4, 24, 2), (60, 170, 190))
    box((-8, 12, -2), (-4, 24, 2), (190, 140, 110)); box((4, 12, -2), (8, 24, 2), (190, 140, 110))
    box((-4, 0, -2), (0, 12, 2), (70, 70, 160)); box((0, 0, -2), (4, 12, 2), (70, 70, 160))
    return S
SH = [0.8, 0.8, 0.62, 0.62, 1.0, 0.5]
def draw(qs, yaw, pitch, center, scale, W, H, solids=(), bg=(26, 24, 40), glowmode='GOLD'):
    ATL, GLW = tex(); AH, AW = ATL.shape[:2]
    R = Rx(pitch) @ Ry(yaw)
    img = np.zeros((H, W, 3)); img[:] = bg if bg is not None else (0, 0, 0); z = np.full((H, W), 1e9); gl = np.zeros((H, W, 3)); cov = np.zeros((H, W))
    def proj(p):
        v = (p - center) @ R.T
        return np.stack([W / 2 + v[:, 0] * scale, H / 2 - v[:, 1] * scale, -v[:, 2]], 1)
    items = [(q, uv, f, None) for q, uv, f in qs] + [(q, None, f, col) for q, col, f in solids]
    for q, uv, f, col in items:
        P = proj(q)
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = P[list(tri)]
            x0, x1 = int(max(0, math.floor(min(a[0], b[0], c[0])))), int(min(W - 1, math.ceil(max(a[0], b[0], c[0]))))
            y0, y1 = int(max(0, math.floor(min(a[1], b[1], c[1])))), int(min(H - 1, math.ceil(max(a[1], b[1], c[1]))))
            if x1 < x0 or y1 < y0: continue
            den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(den) < 1e-9: continue
            ys, xs = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
            w0 = ((b[1] - c[1]) * (xs - c[0]) + (c[0] - b[0]) * (ys - c[1])) / den
            w1 = ((c[1] - a[1]) * (xs - c[0]) + (a[0] - c[0]) * (ys - c[1])) / den
            w2 = 1 - w0 - w1
            m = (w0 >= -0.01) & (w1 >= -0.01) & (w2 >= -0.01)
            if not m.any(): continue
            zz = w0 * a[2] + w1 * b[2] + w2 * c[2]
            sub = z[y0:y1 + 1, x0:x1 + 1]; m &= zz < sub
            if not m.any(): continue
            if col is not None:
                sub[m] = zz[m]; img[y0:y1 + 1, x0:x1 + 1][m] = np.array(col) * SH[f]; gl[y0:y1 + 1, x0:x1 + 1][m] = 0; cov[y0:y1 + 1, x0:x1 + 1][m] = 1; continue
            tuv = np.array([[uv[0], uv[1]], [uv[0], uv[3]], [uv[2], uv[3]], [uv[2], uv[1]]], float)[list(tri)]
            u = w0 * tuv[0, 0] + w1 * tuv[1, 0] + w2 * tuv[2, 0]; v = w0 * tuv[0, 1] + w1 * tuv[1, 1] + w2 * tuv[2, 1]
            ui = np.clip(u.astype(int), 0, AW - 1); vi = np.clip(v.astype(int), 0, AH - 1)
            al = ATL[vi, ui, 3]; m &= al > 25
            if not m.any(): continue
            sub[m] = zz[m]
            base = ATL[vi, ui, :3] * SH[f]; g = GLW[vi, ui]; ga = g[..., 3:4] / 255.0 * 0.9; gc = g[..., :3]
            if glowmode == 'RAINBOW':
                h = (xs * 0.01 + ys * 0.006) % 1
                gc = gc * np.stack(np.vectorize(lambda hh: colorsys.hsv_to_rgb(hh, 0.45, 1))(h), -1)
            img[y0:y1 + 1, x0:x1 + 1][m] = (base * (1 - ga * 0.6) + gc * ga)[m]
            gl[y0:y1 + 1, x0:x1 + 1][m] = (gc * ga)[m]; cov[y0:y1 + 1, x0:x1 + 1][m] = 1
    bl = np.asarray(Image.fromarray(np.clip(gl, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(max(2, W // 80)))).astype(float)
    img = np.clip(img + bl * 0.6, 0, 255)
    if bg is None:
        al = np.maximum(cov * 255, np.clip(bl.max(2) * 1.2, 0, 255))
        return Image.fromarray(np.dstack([img, al]).astype(np.uint8), 'RGBA')
    return Image.fromarray(img.astype(np.uint8))

def view(id, kind, yaw=200, pitch=12, size=300, with_steve=True, glowmode='GOLD'):
    qs = quads(load(id), kind)
    sol = steve() if with_steve else []
    pts = np.concatenate([q for q, _, _ in qs] + [q for q, _, _ in sol])
    lo, hi = pts.min(0), pts.max(0); c = (lo + hi) / 2; ext = max(hi - lo) * 0.58
    return draw(qs, yaw, pitch, c, (size / 2) / ext, size, size, sol, glowmode=glowmode)

def icon(id, kind, glowmode='GOLD', size=32):
    qs = quads(load(id), kind)
    pts = np.concatenate([q for q, _, _ in qs]); lo, hi = pts.min(0), pts.max(0)
    c = (lo + hi) / 2; ext = max(hi - lo) * 0.56
    yaw = 20 if kind in ('wings', 'cape') else 205
    big = draw(qs, yaw, 14, c, 128 / ext, 256, 256, (), bg=None, glowmode=glowmode)
    return big.resize((size, size), Image.LANCZOS), big

def sheet(ids, path, cols=6, size=260, yaw=200):
    tiles = []
    for id in ids:
        kind, f, g = common.D[id]
        im = view(id, kind, yaw=yaw, size=size, glowmode=g)
        from PIL import ImageDraw
        ImageDraw.Draw(im).text((4, 4), id, fill=(255, 255, 255))
        tiles.append(im)
    rows = (len(tiles) + cols - 1) // cols
    S = Image.new('RGB', (cols * size, rows * size))
    for i, t in enumerate(tiles): S.paste(t, ((i % cols) * size, (i // cols) * size))
    S.save(path)

# ---- visor para proyectos sueltos (capas divinas en bbmodels/capes): su propia textura en vez del atlas
def load_file(path):
    d = json.load(open(path)); els = {e['uuid']: e for e in d['elements']}
    def node(n):
        return dict(name=n['name'], origin=n['origin'], rot=n.get('rotation', [0, 0, 0]),
                    cubes=[els[c] for c in n['children'] if isinstance(c, str)], kids=[node(c) for c in n['children'] if not isinstance(c, str)])
    return [node(n) for n in d['outliner']], d['resolution']
def view_file(path, texp, glowp, kind='cape', yaw=20, pitch=12, size=300, glowmode='GOLD'):
    roots, res = load_file(path)
    a = np.asarray(Image.open(texp).convert('RGBA')).astype(float); g = np.asarray(Image.open(glowp).convert('RGBA')).astype(float)
    k = a.shape[1] / res['width']
    qs = [(q, [u * k for u in uv], f) for q, uv, f in quads(roots, kind)]
    old = dict(_T); _T['a'], _T['g'] = a, g
    try:
        sol = steve(); pts = np.concatenate([q for q, _, _ in qs] + [q for q, _, _ in sol])
        lo, hi = pts.min(0), pts.max(0); c = (lo + hi) / 2; ext = max(hi - lo) * 0.58
        return draw(qs, yaw, pitch, c, (size / 2) / ext, size, size, sol, glowmode=glowmode)
    finally:
        _T.clear(); _T.update(old)
