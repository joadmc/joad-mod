"""Mini DSL para escribir proyectos de Blockbench (.bbmodel, Modded Entity) con UV por material."""
import json, math, uuid, base64, io
ATLAS = 512; TILE = 32; PER = ATLAS // TILE
MAT_INDEX = {}

def uid(): return str(uuid.uuid4())

class G:
    def __init__(self, name, origin=(0, 0, 0), rot=(0, 0, 0)):
        self.name = name; self.origin = list(map(float, origin)); self.rot = list(map(float, rot))
        self.children = []; self.cubes = []
    def g(self, name, origin=None, rot=(0, 0, 0)):
        c = G(name, origin if origin is not None else self.origin, rot); self.children.append(c); return c
    def box(self, a, b, mat, origin=None, rot=(0, 0, 0), name=None):
        a = [float(v) for v in a]; b = [float(v) for v in b]
        lo = [min(a[i], b[i]) for i in range(3)]; hi = [max(a[i], b[i]) for i in range(3)]
        for i in range(3):
            if hi[i] - lo[i] < 0.25: m = (hi[i] + lo[i]) / 2; lo[i] = m - 0.125; hi[i] = m + 0.125
        o = origin if origin is not None else [(lo[i] + hi[i]) / 2 for i in range(3)]
        self.cubes.append(dict(name=name or mat, a=lo, b=hi, mat=mat, origin=list(map(float, o)), rot=list(map(float, rot))))
        return self
    def cbox(self, c, size, mat, rot=(0, 0, 0), origin=None):
        """Caja centrada en c con tamaño size; gira sobre su centro (u origin)."""
        a = [c[i] - size[i] / 2 for i in range(3)]; b = [c[i] + size[i] / 2 for i in range(3)]
        return self.box(a, b, mat, origin=origin if origin is not None else list(c), rot=rot)
    def count(self): return len(self.cubes) + sum(ch.count() for ch in self.children)

FULL = ('gem', 'rune', 'eye', 'planet', 'bolt', 'diamond', 'ruby', 'sapphire', 'emerald', 'amethyst', 'topaz', 'pearl', 'rose', 'feather', 'core')
def face_uv(mat, w, h):
    """Patrones (gemas, runas, ojos, plumas...) usan la tesela entera; el resto un trozo centrado a ~3 px por unidad."""
    i = MAT_INDEX[mat]; u0 = (i % PER) * TILE; v0 = (i // PER) * TILE
    if mat.startswith(FULL): return [u0, v0, u0 + TILE, v0 + TILE]
    tw = max(4, min(TILE, round(w * 3))); th = max(4, min(TILE, round(h * 3)))
    ox = (TILE - tw) // 2; oy = (TILE - th) // 2
    return [u0 + ox, v0 + oy, u0 + ox + tw, v0 + oy + th]

def cube_json(c):
    a, b = c['a'], c['b']; dx, dy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    dims = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    faces = {f: {'uv': face_uv(c['mat'], *dims[f]), 'texture': 0} for f in dims}
    u = uid(); c['uuid'] = u
    return dict(name=c['name'], box_uv=False, rescale=False, locked=False, render_order='default', **{'from': a}, to=b,
                autouv=0, color=0, origin=c['origin'], rotation=c['rot'], faces=faces, type='cube', uuid=u)

def outline(g, elements):
    kids = []
    for c in g.cubes:
        elements.append(cube_json(c)); kids.append(c['uuid'])
    for ch in g.children: kids.append(outline(ch, elements))
    return dict(name=g.name, origin=g.origin, rotation=g.rot, color=0, uuid=uid(), export=True, isOpen=True, visibility=True, children=kids)

def png_b64(img):
    b = io.BytesIO(); img.save(b, 'PNG'); return 'data:image/png;base64,' + base64.b64encode(b.getvalue()).decode()

def write(path, ident, roots, atlas_img, glow_img, texname):
    elements = []; out = [outline(r, elements) for r in roots]
    tex = []
    for i, (im, n) in enumerate([(atlas_img, texname), (glow_img, texname + '_glow')]):
        tex.append(dict(path='', name=n + '.png', folder='', namespace='', id=str(i), width=ATLAS, height=ATLAS, uv_width=ATLAS, uv_height=ATLAS,
                        particle=False, layers_enabled=False, sync_to_project='', render_mode='default', render_sides='auto',
                        frame_time=1, frame_order_type='loop', frame_order='', frame_interpolate=False, visible=True, internal=True,
                        saved=True, uuid=uid(), relative_path='', source=png_b64(im)))
    d = dict(meta=dict(format_version='4.5', model_format='modded_entity', box_uv=False), name=ident, model_identifier=ident,
             modded_entity_version='1.17', modded_entity_flip_y=True, visible_box=[1, 1, 0], variable_placeholders='',
             variable_placeholder_buttons=[], timeline_setups=[], unhandled_root_fields={}, resolution=dict(width=ATLAS, height=ATLAS),
             elements=elements, outliner=out, textures=tex, animations=[])
    json.dump(d, open(path, 'w'), separators=(',', ':'))
    return len(elements)

# ---------------------------------------------------------------- piezas reutilizables
def ring(g, c, r, n, h, th, mat, phase=0.0, gap=1.06):
    """Anillo horizontal (en el plano XZ) de n segmentos."""
    L = 2 * math.pi * r / n * gap
    for i in range(n):
        a = 2 * math.pi * i / n + phase
        p = (c[0] + r * math.cos(a), c[1], c[2] + r * math.sin(a))
        g.cbox(p, (L, h, th), mat, rot=(0, -math.degrees(a) - 90, 0))
    return g

def vring(g, c, r, n, w, th, mat, phase=0.0):
    """Anillo vertical (plano XY) de n segmentos."""
    L = 2 * math.pi * r / n * 1.06
    for i in range(n):
        a = 2 * math.pi * i / n + phase
        p = (c[0] + r * math.cos(a), c[1] + r * math.sin(a), c[2])
        g.cbox(p, (L, th, w), mat, rot=(0, 0, math.degrees(a) + 90))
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

def star(g, c, r, th, mat, core=None, plane='xy'):
    for k in range(5):
        a = 90 + k * 72
        rad = math.radians(a)
        if plane == 'xy':
            p = (c[0] + math.cos(rad) * r * 0.5, c[1] + math.sin(rad) * r * 0.5, c[2])
            g.cbox(p, (r * 0.42, r, th), mat, rot=(0, 0, a - 90))
        else:
            p = (c[0] + math.cos(rad) * r * 0.5, c[1], c[2] + math.sin(rad) * r * 0.5)
            g.cbox(p, (r * 0.42, th, r), mat, rot=(0, -(a - 90), 0))
    g.cbox(c, (r * 0.6, r * 0.6, th * 1.4), core or mat, rot=(0, 0, 45) if plane == 'xy' else (0, 45, 0))
    return g

def rays(g, c, r0, r1, n, w, th, mat, mat2=None):
    for i in range(n):
        a = 360 * i / n; rad = math.radians(a); L = (r1 if i % 2 == 0 else r1 * 0.7) - r0
        rm = r0 + L / 2
        g.cbox((c[0] + math.cos(rad) * rm, c[1] + math.sin(rad) * rm, c[2]), (L, w, th), (mat2 if (mat2 and i % 2) else mat), rot=(0, 0, a))
    return g

def feather_fan(g, base, n, length, spread, mat, side, tilt=0, w=1.6, th=0.5, start=-10):
    """Abanico de plumas en el plano XY que sale hacia el lado (side=-1 o 1)."""
    for i in range(n):
        a = start + spread * i / max(1, n - 1)
        L = length * (1 - 0.12 * i)
        rad = math.radians(a)
        dx, dy = side * math.cos(rad), math.sin(rad)
        cx = base[0] + dx * L / 2; cy = base[1] + dy * L / 2
        g.cbox((cx, cy, base[2] + i * 0.05), (L, w, th), mat, rot=(0, tilt * side, math.degrees(math.atan2(dy, dx))))
    return g

def sword(g, c, h, blade='silver', guard='gold', grip='crimson', down=True):
    s = -1 if down else 1
    g.cbox((c[0], c[1] + s * h * 0.25, c[2]), (1.0, h * 0.7, 0.4), blade)
    g.cbox((c[0], c[1] + s * h * 0.62, c[2]), (0.5, h * 0.1, 0.3), blade, rot=(0, 0, 45))
    g.cbox((c[0], c[1] - s * h * 0.12, c[2]), (3.2, 0.7, 0.8), guard)
    g.cbox((c[0], c[1] - s * h * 0.25, c[2]), (0.6, h * 0.2, 0.6), grip)
    g.cbox((c[0], c[1] - s * h * 0.37, c[2]), (1.0, 1.0, 1.0), guard, rot=(45, 0, 45))
    return g

def cloud(g, c, s, mat='cloud'):
    for dx, dy, dz, k in [(0, 0, 0, 1), (-0.9, -0.15, 0.1, 0.75), (0.9, -0.1, -0.1, 0.8), (0.3, 0.45, 0.2, 0.7), (-0.4, 0.35, -0.3, 0.6), (0, -0.1, 0.7, 0.6)]:
        g.cbox((c[0] + dx * s, c[1] + dy * s, c[2] + dz * s), (s * 1.3 * k, s * 0.9 * k, s * 1.1 * k), mat)
    return g

def bolt(g, c, h, mat='bolt'):
    pts = [(0, 0), (-1.2, -h * 0.3), (0.8, -h * 0.55), (-0.6, -h)]
    for (x1, y1), (x2, y2) in zip(pts, pts[1:]):
        L = math.hypot(x2 - x1, y2 - y1); ang = math.degrees(math.atan2(y2 - y1, x2 - x1)) - 90
        g.cbox((c[0] + (x1 + x2) / 2, c[1] + (y1 + y2) / 2, c[2]), (0.7, L + 0.3, 0.7), mat, rot=(0, 0, ang))
    return g

def mirror_x(g, src_name, dst_name):
    """Copia profunda de un grupo reflejada en X (para hombreras/piernas)."""
    def cp(s):
        d = G(dst_name if s.name == src_name else s.name.replace('right', 'left'), (-s.origin[0], s.origin[1], s.origin[2]), (s.rot[0], -s.rot[1], -s.rot[2]))
        for c in s.cubes:
            a, b = c['a'], c['b']
            d.cubes.append(dict(name=c['name'], a=[-b[0], a[1], a[2]], b=[-a[0], b[1], b[2]], mat=c['mat'],
                                origin=[-c['origin'][0], c['origin'][1], c['origin'][2]], rot=[c['rot'][0], -c['rot'][1], -c['rot'][2]]))
        d.children = [cp(ch) for ch in s.children]
        return d
    return cp(g)
