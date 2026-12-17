"""Visor por software: dibuja los .bbmodel con las mismas transformaciones que DivineModels.java."""
import json, math, numpy as np
from PIL import Image
import os
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src/common/resources/assets/joad')
ATL = np.asarray(Image.open(A + '/textures/cosmetics/divine/atlas.png').convert('RGBA')).astype(float)
GLW = np.asarray(Image.open(A + '/textures/cosmetics/divine/atlas_glow.png').convert('RGBA')).astype(float)
ANCH = {'head': (0, 24, 0), 'body': (0, 24, 0), 'right_arm': (-5, 22, 0), 'left_arm': (5, 22, 0), 'right_leg': (-1.9, 12, 0),
        'left_leg': (1.9, 12, 0), 'root': (0, 24, 0), 'pet': (0, 4, 0)}

def jhash(s):
    h = 0
    for ch in s: h = (31 * h + ord(ch)) & 0xFFFFFFFF
    return h
def Rx(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Ry(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rz(a):
    a = math.radians(a); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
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

def load(path):
    d = json.load(open(path)); els = {e['uuid']: e for e in d['elements']}
    def node(n):
        if isinstance(n, str): return None
        return dict(name=n['name'], origin=n['origin'], rot=n.get('rotation', [0, 0, 0]),
                    cubes=[els[c] for c in n['children'] if isinstance(c, str)], kids=[node(c) for c in n['children'] if not isinstance(c, str)])
    return [node(n) for n in d['outliner']]

def quads(roots, t, place=None, glowmode='GOLD'):
    """Lista de (4 puntos BB mundo, uv, cara, glow?)"""
    out = []
    def bone(b, M):
        tk = b['name'].split('_'); ph = (jhash(b['name']) & 0xFF) / 40.0
        sp = 2.0 if 'fast' in tk else 0.4 if 'slow' in tk else 1.0
        o = np.array(b['origin'], float)
        L = M4(T=o)
        if 'bob' in tk: L = L @ M4(T=(0, -math.sin(t * 0.08 + ph) * 0.6, 0))
        for w in tk:
            if w.startswith('rise') and w[4:].isdigit(): L = L @ M4(T=(0, -(4.0 - ((t * 0.12 + int(w[4:]) * 1.7) % 8.0)), 0))
            if w.startswith('fall') and w[4:].isdigit(): L = L @ M4(T=(0, -(((t * 0.25 + int(w[4:]) * 1.3) % 5.0) - 1.0), 0))
        L = L @ rotm(b['rot'])
        if 'spin' in tk: L = L @ M4(Ry(t * 2.5 * sp))
        if 'spinr' in tk: L = L @ M4(Ry(-t * 2.5 * sp))
        if 'spinz' in tk: L = L @ M4(Rz(-t * 1.5 * sp))
        if 'spinzr' in tk: L = L @ M4(Rz(t * 1.5 * sp))
        if 'spinx' in tk: L = L @ M4(Rx(-t * 3 * sp))
        if 'flapl' in tk: L = L @ M4(Ry(math.sin(t * 0.25) * 22))
        if 'flapr' in tk: L = L @ M4(Ry(-math.sin(t * 0.25) * 22))
        if 'sway' in tk: L = L @ M4(Rz(-math.sin(t * 0.1 + ph) * 8))
        if 'pulse' in tk: L = L @ M4(S=1 + 0.08 * math.sin(t * 0.15 + ph))
        if 'nod' in tk: L = L @ M4(Ry(math.sin(t * 0.031 + ph) * 16)) @ M4(Rx(-(math.sin(t * 0.07 + ph) * 5)))
        for w in tk:
            if w.startswith('wag') and w[3:].isdigit():
                n = int(w[3:]); L = L @ M4(Ry(math.sin(t * 0.12 - n * 0.7) * (5 + n * 1.2)))
        if 'jaw' in tk:
            c = (t * 0.018 + ph) % 1.0; op = math.sin(c / 0.16 * math.pi) if c < 0.16 else 0.0
            L = L @ M4(Rx(-op * 28))
        if 'breathe' in tk:
            k = math.sin(t * 0.09); L = L @ np.diag([1 + 0.035 * k, 1 + 0.025 * k, 1 + 0.02 * k, 1])
        if 'blink' in tk and (t * 0.012 + ph) % 1.0 < 0.035: L = L @ np.diag([1, 0.12, 1, 1])
        L = L @ M4(T=-o); N = M @ L
        for c in b['cubes']:
            co = np.array(c['origin'], float); C = N @ M4(T=co) @ rotm(c['rotation']) @ M4(T=-co)
            for f in range(6):
                q = np.array([list(p) + [1] for p in corners(f, c['from'], c['to'])]) @ C.T
                out.append((q[:, :3], c['faces'][FACES[f]]['uv'], f))
        for k in b['kids']: bone(k, N)
    for r in roots:
        M = place(r['name']) if place else np.eye(4)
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

SH = [0.8, 0.8, 0.6, 0.6, 1.0, 0.5]
def draw(qs, cam_yaw, cam_pitch, center, scale, W, H, t, glowmode, solids=(), bg=(20, 18, 34)):
    R = Rx(cam_pitch) @ Ry(cam_yaw)
    img = np.zeros((H, W, 3)); img[:] = bg if bg is not None else (0, 0, 0); z = np.full((H, W), 1e9); gl = np.zeros((H, W, 3))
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
            sub[m] = zz[m]
            if col is not None:
                img[y0:y1 + 1, x0:x1 + 1][m] = np.array(col) * SH[f]; gl[y0:y1 + 1, x0:x1 + 1][m] = 0; continue
            tuv = np.array([[uv[0], uv[1]], [uv[0], uv[3]], [uv[2], uv[3]], [uv[2], uv[1]]], float)[list(tri)]
            u = w0 * tuv[0, 0] + w1 * tuv[1, 0] + w2 * tuv[2, 0]; v = w0 * tuv[0, 1] + w1 * tuv[1, 1] + w2 * tuv[2, 1]
            K = globals().get('ATL_K') or ATL.shape[0] / 512.0  # el atlas puede estar en HD; los UV van en la rejilla de 512
            ui = np.clip((u * K).astype(int), 0, ATL.shape[1] - 1); vi = np.clip((v * K).astype(int), 0, ATL.shape[0] - 1)
            base = ATL[vi, ui, :3] * SH[f]; g = GLW[vi, ui]
            ga = g[..., 3:4] / 255.0 * 0.9
            gc = g[..., :3]
            if glowmode == 'RAINBOW':
                import colorsys
                h = (t * 0.01 + ((w0 * q[tri[0]][0] + w1 * q[tri[1]][0] + w2 * q[tri[2]][0]) * 0.03)) % 1
                tintc = np.stack(np.vectorize(lambda hh: colorsys.hsv_to_rgb(hh, 0.45, 1))(h), -1)
                gc = gc * tintc
            img[y0:y1 + 1, x0:x1 + 1][m] = (base * (1 - ga * 0.6) + gc * ga)[m]
            gl[y0:y1 + 1, x0:x1 + 1][m] = (gc * ga)[m]
    # bloom suave
    from PIL import ImageFilter
    bl = np.asarray(Image.fromarray(np.clip(gl, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(5))).astype(float)
    img = np.clip(img + bl * 0.6, 0, 255)
    if bg is None:
        al = (z < 1e9).astype(float) * 255
        al = np.maximum(al, np.clip(bl.max(2) * 1.2, 0, 255))
        return Image.fromarray(np.dstack([img, al]).astype(np.uint8), 'RGBA')
    return Image.fromarray(img.astype(np.uint8))

def view(id, t=40, yaw=200, pitch=12, size=420, with_steve=True, glowmode='GOLD', zoom=None):
    roots = load(A + '/bbmodels/divine/%s.bbmodel' % id)
    pet = any(r['name'] == 'pet' for r in roots)
    place = None
    if pet:
        place = lambda n: M4(T=(-15 + 0, 27 - 4 + math.sin(t * 0.08) * -1.2, 1))
    qs = quads(roots, t, place)
    pts = np.concatenate([q for q, _, _ in qs])
    sol = steve() if with_steve else []
    allp = np.concatenate([pts] + ([q for q, _, _ in sol] if sol else []))
    lo, hi = allp.min(0), allp.max(0); c = (lo + hi) / 2
    ext = max(hi - lo) * 0.62
    sc = zoom or (size / 2) / ext
    return draw(qs, yaw, pitch, c, sc, size, size, t, glowmode, sol)

def view2(id, t=40, yaw=200, pitch=14, size=300, glowmode='GOLD'):
    roots = load(A + '/bbmodels/divine/%s.bbmodel' % id)
    pet = any(r['name'] == 'pet' for r in roots)
    qs = quads(roots, t)
    pts = np.concatenate([q for q, _, _ in qs])
    lo, hi = pts.min(0), pts.max(0)
    if not pet:
        sol = steve(); lo = np.minimum(lo, [-8, 0 if roots[0]['name'] in ('root',) else lo[1], -4]); hi = np.maximum(hi, [8, hi[1], 4])
    else: sol = []
    c = (lo + hi) / 2; ext = max(hi - lo) * 0.6
    return draw(qs, yaw, pitch, c, (size / 2) / ext, size, size, t, glowmode, sol)

def icon(id, glowmode, size=32):
    roots = load(A + '/bbmodels/divine/%s.bbmodel' % id)
    qs = quads(roots, 40)
    pts = np.concatenate([q for q, _, _ in qs]); lo, hi = pts.min(0), pts.max(0)
    c = (lo + hi) / 2; ext = max(hi - lo) * 0.56
    big = draw(qs, 205, 18, c, 128 / ext, 256, 256, 40, glowmode, (), bg=None)
    return big.resize((size, size), Image.LANCZOS), big
