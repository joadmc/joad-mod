"""DSL para escribir proyectos de Blockbench (.bbmodel, Modded Entity) que comparten un atlas de materiales.

Los materiales se piden por nombre ('metal:E8B530', 'fea:FFFFFF:C0C8E0'...) y mats2.py los pinta al final.
Los cubos con material 'ART|slot|u0|v0|u1|v1' usan un dibujo grande (capas, alas de mariposa) del atlas.
"""
import os, json, math, uuid
ATLAS_W = 2048; ATLAS_H = 1024; TILE = 32; PER = ATLAS_W // TILE
ART_Y = 512; ART_W = 64; ART_H = 128; ART_PER = ATLAS_W // ART_W
MAT_INDEX = {}
USED = []          # materiales en el orden en que se usan
# Orden fijo del atlas: los materiales que ya existían conservan su casilla y los nuevos van al final,
# así cambiar un diseño no mueve las texturas de todos los demás modelos.
_ORDER = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'materials.txt')
if os.path.exists(_ORDER):
    for _m in open(_ORDER).read().split('\n'):
        if _m and _m not in MAT_INDEX: MAT_INDEX[_m] = len(USED); USED.append(_m)
SHAPED = set()     # materiales con forma (alfa): solo se dibujan sus caras grandes

_UID = ['', 0]
def uid():
    # estables: el mismo modelo genera los mismos UUID, así regenerar no ensucia el historial de git
    _UID[1] += 1; return str(uuid.uuid5(uuid.NAMESPACE_URL, 'joad/tier/%s/%d' % (_UID[0], _UID[1])))

def use(mat):
    if not mat.startswith('ART|') and mat not in MAT_INDEX:
        MAT_INDEX[mat] = len(USED); USED.append(mat)
    return mat

class G:
    def __init__(self, name, origin=(0, 0, 0), rot=(0, 0, 0)):
        self.name = name; self.origin = list(map(float, origin)); self.rot = list(map(float, rot))
        self.children = []; self.cubes = []
    def g(self, name, origin=None, rot=(0, 0, 0)):
        c = G(name, origin if origin is not None else self.origin, rot); self.children.append(c); return c
    def box(self, a, b, mat, origin=None, rot=(0, 0, 0), name=None, flip=False):
        use(mat)
        a = [float(v) for v in a]; b = [float(v) for v in b]
        lo = [min(a[i], b[i]) for i in range(3)]; hi = [max(a[i], b[i]) for i in range(3)]
        for i in range(3):
            if hi[i] - lo[i] < 0.2: m = (hi[i] + lo[i]) / 2; lo[i] = m - 0.1; hi[i] = m + 0.1
        o = origin if origin is not None else [(lo[i] + hi[i]) / 2 for i in range(3)]
        self.cubes.append(dict(name=name or mat.split(':')[0].split('|')[0].lower(), a=lo, b=hi, mat=mat,
                               origin=list(map(float, o)), rot=list(map(float, rot)), flip=flip))
        return self
    def cbox(self, c, size, mat, rot=(0, 0, 0), origin=None, name=None, flip=False):
        a = [c[i] - size[i] / 2 for i in range(3)]; b = [c[i] + size[i] / 2 for i in range(3)]
        return self.box(a, b, mat, origin=origin if origin is not None else list(c), rot=rot, name=name, flip=flip)
    def count(self): return len(self.cubes) + sum(ch.count() for ch in self.children)

FULL = ('gem', 'crys', 'rune', 'eye', 'coin', 'heart', 'note', 'star', 'flake', 'gear', 'fea', 'leaf', 'petal', 'flame',
        'skull', 'face', 'bolt', 'planet', 'dots', 'moon', 'cross', 'drop', 'bubble', 'flower', 'fang', 'shard')

def face_uv(mat, w, h, face, flip=False):
    if mat.startswith('ART|'):
        p = mat.split('|'); s = int(p[1]); u0, v0, u1, v1 = map(float, p[2:6])
        if face not in ('north', 'south'): return None
        bu = (s % ART_PER) * ART_W; bv = ART_Y + (s // ART_PER) * ART_H
        r = [bu + u0, bv + v0, bu + u1, bv + v1]
        if flip: r = [r[2], r[1], r[0], r[3]]
        return r
    i = MAT_INDEX[mat]; u0 = (i % PER) * TILE; v0 = (i // PER) * TILE
    kind = mat.split(':')[0]
    if kind in SHAPED_KINDS:
        if face not in ('north', 'south'): return None
        r = [u0, v0, u0 + TILE, v0 + TILE]
        return [r[2], r[1], r[0], r[3]] if flip else r
    if mat.startswith(FULL): return [u0, v0, u0 + TILE, v0 + TILE]
    tw = max(4, min(TILE, round(w * 3))); th = max(4, min(TILE, round(h * 3)))
    ox = (TILE - tw) // 2; oy = (TILE - th) // 2
    return [u0 + ox, v0 + oy, u0 + ox + tw, v0 + oy + th]

SHAPED_KINDS = {'fea', 'feaG', 'leaf', 'petal', 'flame', 'heart', 'note', 'star', 'flake', 'coin', 'gear', 'bubble', 'flower',
                'moon', 'cross', 'drop', 'skull', 'bolt2', 'fang', 'shard', 'cloudp', 'ink', 'peye'}

def cube_json(c):
    a, b = c['a'], c['b']; dx, dy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    dims = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    faces = {}
    for f in dims:
        uv = face_uv(c['mat'], *dims[f], f, c.get('flip', False))
        faces[f] = {'uv': uv, 'texture': 0} if uv is not None else {'uv': [0, 0, 0, 0], 'texture': None}
    u = uid(); c['uuid'] = u
    return dict(name=c['name'], box_uv=False, rescale=False, locked=False, render_order='default', **{'from': a}, to=b,
                autouv=0, color=0, origin=c['origin'], rotation=c['rot'], faces=faces, type='cube', uuid=u)

def outline(g, elements):
    kids = []
    for c in g.cubes:
        elements.append(cube_json(c)); kids.append(c['uuid'])
    for ch in g.children: kids.append(outline(ch, elements))
    return dict(name=g.name, origin=g.origin, rotation=g.rot, color=0, uuid=uid(), export=True, isOpen=True, visibility=True, children=kids)

def project(ident, roots, rel_dir):
    """Proyecto .bbmodel; las texturas apuntan al atlas del mod (relative_path) sin incrustarlo."""
    _UID[0] = ident; _UID[1] = 0
    elements = []; out = [outline(r, elements) for r in roots]
    tex = []
    for i, n in enumerate(('atlas', 'atlas_glow')):
        tex.append(dict(path='', name=n + '.png', folder='', namespace='joad', id=str(i), width=ATLAS_W, height=ATLAS_H,
                        uv_width=ATLAS_W, uv_height=ATLAS_H, particle=False, layers_enabled=False, sync_to_project='',
                        render_mode='default', render_sides='auto', frame_time=1, frame_order_type='loop', frame_order='',
                        frame_interpolate=False, visible=True, internal=False, saved=True, uuid=uid(),
                        relative_path=(rel_dir + n + '.png') if rel_dir else '', source=''))
    d = dict(meta=dict(format_version='4.5', model_format='modded_entity', box_uv=False), name=ident, model_identifier=ident,
             modded_entity_version='1.17', modded_entity_flip_y=True, visible_box=[1, 1, 0], variable_placeholders='',
             variable_placeholder_buttons=[], timeline_setups=[], unhandled_root_fields={},
             resolution=dict(width=ATLAS_W, height=ATLAS_H), elements=elements, outliner=out, textures=tex, animations=[])
    return d, len(elements)

# ---------------------------------------------------------------- piezas reutilizables
def ring(g, c, r, n, h, th, mat, phase=0.0, gap=1.06):
    L = 2 * math.pi * r / n * gap
    for i in range(n):
        a = 2 * math.pi * i / n + phase
        g.cbox((c[0] + r * math.cos(a), c[1], c[2] + r * math.sin(a)), (L, h, th), mat, rot=(0, -math.degrees(a) - 90, 0))
    return g

def vring(g, c, r, n, w, th, mat, phase=0.0, gap=1.06):
    L = 2 * math.pi * r / n * gap
    for i in range(n):
        a = 2 * math.pi * i / n + phase
        g.cbox((c[0] + r * math.cos(a), c[1] + r * math.sin(a), c[2]), (L, th, w), mat, rot=(0, 0, math.degrees(a) + 90))
    return g

def gem(g, c, s, mat):
    g.cbox(c, (s, s, s), mat, rot=(45, 0, 45))
    g.cbox(c, (s * 0.55, s * 1.25, s * 0.55), mat, rot=(0, 45, 0))
    return g

def sphere(g, c, r, mat, mat2=None):
    m2 = mat2 or mat
    g.cbox(c, (2 * r, 2 * r * 0.72, 2 * r * 0.72), mat)
    g.cbox(c, (2 * r * 0.72, 2 * r, 2 * r * 0.72), m2)
    g.cbox(c, (2 * r * 0.72, 2 * r * 0.72, 2 * r), mat)
    return g

def card(g, c, s, mat, rot=(0, 0, 0), th=0.1):
    """Tarjeta plana con forma (corazón, nota, estrella, llama...) vista de frente."""
    return g.cbox(c, (s, s, th), mat, rot=rot)

def xcard(g, c, s, mat, rot=(0, 0, 0)):
    """Dos tarjetas cruzadas: se ve desde cualquier lado (llamas, cristales, hojas sueltas)."""
    g.cbox(c, (s, s, 0.1), mat, rot=(rot[0], rot[1], rot[2]))
    g.cbox(c, (s, s, 0.1), mat, rot=(rot[0], rot[1] + 90, rot[2]))
    return g

def rays(g, c, r0, r1, n, w, th, mat, mat2=None):
    for i in range(n):
        a = 360 * i / n; rad = math.radians(a); L = (r1 if i % 2 == 0 else r1 * 0.7) - r0
        rm = r0 + L / 2
        g.cbox((c[0] + math.cos(rad) * rm, c[1] + math.sin(rad) * rm, c[2]), (L, w, th), (mat2 if (mat2 and i % 2) else mat), rot=(0, 0, a))
    return g

def star3(g, c, r, th, mat, core=None):
    for k in range(5):
        a = 90 + k * 72; rad = math.radians(a)
        g.cbox((c[0] + math.cos(rad) * r * 0.5, c[1] + math.sin(rad) * r * 0.5, c[2]), (r * 0.42, r, th), mat, rot=(0, 0, a - 90))
    g.cbox(c, (r * 0.6, r * 0.6, th * 1.4), core or mat, rot=(0, 0, 45))
    return g

def sword(g, c, h, blade, guard, grip, down=True):
    s = -1 if down else 1
    g.cbox((c[0], c[1] + s * h * 0.25, c[2]), (1.0, h * 0.7, 0.4), blade)
    g.cbox((c[0], c[1] + s * h * 0.62, c[2]), (0.5, h * 0.1, 0.3), blade, rot=(0, 0, 45))
    g.cbox((c[0], c[1] - s * h * 0.12, c[2]), (3.2, 0.7, 0.8), guard)
    g.cbox((c[0], c[1] - s * h * 0.25, c[2]), (0.6, h * 0.2, 0.6), grip)
    g.cbox((c[0], c[1] - s * h * 0.37, c[2]), (1.0, 1.0, 1.0), guard, rot=(45, 0, 45))
    return g

def cloud(g, c, s, mat):
    for dx, dy, dz, k in [(0, 0, 0, 1), (-0.9, -0.15, 0.1, 0.75), (0.9, -0.1, -0.1, 0.8), (0.3, 0.45, 0.2, 0.7), (-0.4, 0.35, -0.3, 0.6), (0, -0.1, 0.7, 0.6)]:
        g.cbox((c[0] + dx * s, c[1] + dy * s, c[2] + dz * s), (s * 1.3 * k, s * 0.9 * k, s * 1.1 * k), mat)
    return g

def bolt(g, c, h, mat):
    pts = [(0, 0), (-1.2, -h * 0.3), (0.8, -h * 0.55), (-0.6, -h)]
    for (x1, y1), (x2, y2) in zip(pts, pts[1:]):
        L = math.hypot(x2 - x1, y2 - y1); ang = math.degrees(math.atan2(y2 - y1, x2 - x1)) - 90
        g.cbox((c[0] + (x1 + x2) / 2, c[1] + (y1 + y2) / 2, c[2]), (0.6, L + 0.3, 0.6), mat, rot=(0, 0, ang))
    return g

def mirror_x(g, src_name, dst_name):
    def cp(s):
        nm = dst_name if s.name == src_name else s.name.replace('right', 'left')
        d = G(nm, (-s.origin[0], s.origin[1], s.origin[2]), (s.rot[0], -s.rot[1], -s.rot[2]))
        for c in s.cubes:
            a, b = c['a'], c['b']
            d.cubes.append(dict(name=c['name'], a=[-b[0], a[1], a[2]], b=[-a[0], b[1], b[2]], mat=c['mat'],
                                origin=[-c['origin'][0], c['origin'][1], c['origin'][2]], rot=[c['rot'][0], -c['rot'][1], -c['rot'][2]],
                                flip=not c.get('flip', False)))
        d.children = [cp(ch) for ch in s.children]
        return d
    return cp(g)
