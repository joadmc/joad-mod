# v3.7: capas nuevas (Año Nuevo y Forja Estelar) como .bbmodel con el esqueleto de DivineCapes (cape > row1..row8).
# Pintado a mano píxel a píxel con PIL (6 px por unidad, como las capas divinas). Uso: python3 cape_gen.py <salida_bbmodels> <salida_texturas>
import json, math, random, uuid, sys, base64, io
from PIL import Image
RES = 256; PX = 6; W = 10; ROWS = 8; RH = 2
CW, CH = W * PX, ROWS * RH * PX   # 60 x 96 px

def u(): return str(uuid.uuid4())
def b64(im):
    b = io.BytesIO(); im.save(b, 'PNG'); return 'data:image/png;base64,' + base64.b64encode(b.getvalue()).decode()

FONT = {'2': ['111', '001', '111', '100', '111'], '0': ['111', '101', '101', '101', '111'], '7': ['111', '001', '010', '010', '010']}

def flake(img, glow, x, y, c=(255, 255, 255), big=False):
    pts = [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)] + ([(2, 0), (-2, 0), (0, 2), (0, -2), (1, 1), (-1, -1), (1, -1), (-1, 1)] if big else [])
    for dx, dy in pts:
        if 0 <= x + dx < CW and 0 <= y + dy < CH:
            img.putpixel((x + dx, y + dy), (*c, 255)); glow.putpixel((x + dx, y + dy), (*c, 200 if (dx, dy) == (0, 0) else 140))

def paint_snow():
    random.seed(2027)
    out = Image.new('RGBA', (CW, CH)); gl = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); inn = Image.new('RGBA', (CW, CH))
    for y in range(CH):
        t = y / (CH - 1)
        top, bot = (16, 26, 74), (64, 30, 104)
        base = tuple(int(top[i] + (bot[i] - top[i]) * t) for i in range(3))
        for x in range(CW):
            k = 1 + random.uniform(-0.05, 0.05) + (0.06 if (x // 3 + y // 3) % 2 == 0 else 0)
            out.putpixel((x, y), (*[max(0, min(255, int(v * k))) for v in base], 255))
            inn.putpixel((x, y), (150, 22, 34, 255) if (x + y) % 7 else (120, 16, 28, 255))   # forro rojo navideño
    # copos repartidos y dos fuegos artificiales arriba
    for _ in range(26):
        flake(out, gl, random.randrange(3, CW - 3), random.randrange(14, CH - 22), big=random.random() < 0.25)
    for cx, cy, col in ((16, 20, (255, 210, 80)), (44, 28, (255, 110, 210))):
        for a in range(12):
            ang = a * math.pi / 6
            for r in range(2, 8):
                x, y = int(cx + math.cos(ang) * r), int(cy + math.sin(ang) * r)
                if r % 2 == 0 or r > 5:
                    out.putpixel((x, y), (*col, 255)); gl.putpixel((x, y), (*col, 230))
        out.putpixel((cx, cy), (255, 255, 255, 255)); gl.putpixel((cx, cy), (255, 255, 255, 255))
    # "2027" en oro sobre el borde de piel
    x0 = (CW - (4 * 3 * 2 + 3 * 2)) // 2; y0 = CH - 24
    for i, ch in enumerate('2027'):
        for r, row in enumerate(FONT[ch]):
            for c_, bit in enumerate(row):
                if bit == '1':
                    for dx in range(2):
                        for dy in range(2):
                            p = (x0 + i * 8 + c_ * 2 + dx, y0 + r * 2 + dy)
                            out.putpixel(p, (255, 200, 70, 255)); gl.putpixel(p, (255, 220, 120, 220))
    # piel blanca en el cuello y el borde de abajo, esponjosa
    for y in range(CH):
        for x in range(CW):
            fur = y < 5 or y >= CH - 9 + (1 if (x // 2) % 2 else 0)
            if fur:
                v = 236 + random.randint(-14, 14)
                out.putpixel((x, y), (v, v, min(255, v + 8), 255)); inn.putpixel((x, y), (v, v, min(255, v + 8), 255))
    return out, inn, gl, (236, 236, 244), (255, 220, 120)

def paint_forge():
    random.seed(77)
    out = Image.new('RGBA', (CW, CH)); gl = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); inn = Image.new('RGBA', (CW, CH))
    for y in range(CH):
        for x in range(CW):
            v = 34 + random.randint(-6, 6) + (8 if (x // 6 + y // 6) % 2 else 0)
            out.putpixel((x, y), (v, v - 2, v + 4, 255)); inn.putpixel((x, y), (70, 20, 12, 255))
    stars = [(10, 14), (24, 22), (40, 12), (50, 30), (34, 40), (18, 46), (8, 62), (28, 64), (46, 58), (52, 78), (30, 82), (12, 80)]
    links = [(0, 1), (1, 2), (2, 3), (3, 4), (1, 4), (4, 5), (5, 6), (5, 7), (7, 8), (8, 9), (7, 10), (10, 11), (9, 10)]
    for a, b in links:
        (x1, y1), (x2, y2) = stars[a], stars[b]; n = max(abs(x2 - x1), abs(y2 - y1))
        for i in range(n + 1):
            x = round(x1 + (x2 - x1) * i / n); y = round(y1 + (y2 - y1) * i / n)
            out.putpixel((x, y), (255, 120, 30, 255)); gl.putpixel((x, y), (255, 140, 40, 200))
    for x, y in stars:
        for dx, dy in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
            out.putpixel((x + dx, y + dy), (255, 236, 160, 255)); gl.putpixel((x + dx, y + dy), (255, 240, 180, 255))
    for y in range(CH):
        for x in range(CW):
            if x < 2 or x >= CW - 2 or y < 3 or y >= CH - 4:
                k = 1 + random.uniform(-0.1, 0.1)
                out.putpixel((x, y), (int(220 * k), int(160 * k), int(50 * k), 255))
    return out, inn, gl, (200, 150, 50), (255, 150, 40)

def build(name, painter, extras):
    out, inn, gl, trim_c, accent = painter()
    tex = Image.new('RGBA', (RES, RES), (0, 0, 0, 0)); glow = Image.new('RGBA', (RES, RES), (0, 0, 0, 0))
    # tiras de cada fila: exterior (south) e interior (north), como en las capas divinas
    slots = []
    for r in range(ROWS):
        sx, sy = 2 + (r % 2) * 120, (r // 2) * 12
        y0 = r * RH * PX
        tex.paste(out.crop((0, y0, CW, y0 + 12)), (sx, sy)); glow.paste(gl.crop((0, y0, CW, y0 + 12)), (sx, sy))
        tex.paste(inn.crop((0, y0, CW, y0 + 12)).transpose(Image.FLIP_LEFT_RIGHT), (sx + 60, sy))
        slots.append((sx, sy))
    # parches sólidos: borde y acento
    def patch(x, y, c, g=None):
        for i in range(4):
            for j in range(4):
                k = 1 + random.uniform(-0.06, 0.06); tex.putpixel((x + i, y + j), (*[min(255, int(v * k)) for v in c], 255))
                if g: glow.putpixel((x + i, y + j), (*g, 220))
    patch(0, 52, trim_c); patch(4, 52, accent, accent); patch(8, 52, (255, 255, 255), (255, 255, 255))
    E = []
    def cube(frm, to, faces, rot=(0, 0, 0), origin=None):
        e = dict(name='cube', box_uv=False, rescale=False, locked=False, render_order='default', autouv=0, color=0, type='cube', uuid=u(),
                 origin=list(origin or [(frm[i] + to[i]) / 2 for i in range(3)]), rotation=list(rot), faces=faces, to=[round(v, 3) for v in to])
        e['from'] = [round(v, 3) for v in frm]; E.append(e); return e['uuid']
    def solid(px, py):
        f = {'uv': [px, py, px + 2, py + 2], 'texture': 0}; return {k: dict(f) for k in ('north', 'south', 'east', 'west', 'up', 'down')}
    def sbox(c, s, p, rot=(0, 0, 0)):
        return cube([c[i] - s[i] / 2 for i in range(3)], [c[i] + s[i] / 2 for i in range(3)], solid(*p), rot)
    TRIM, ACC, WHITE = (1, 53), (5, 53), (9, 53)
    rows = []
    for r in range(ROWS):
        y1 = 24.0 - r * RH; y0 = y1 - RH; sx, sy = slots[r]
        faces = {'south': {'uv': [sx, sy, sx + 60, sy + 12], 'texture': 0}, 'north': {'uv': [sx + 60, sy, sx + 120, sy + 12], 'texture': 0},
                 'east': {'uv': [sx, sy, sx + 1, sy + 12], 'texture': 0}, 'west': {'uv': [sx + 59, sy, sx + 60, sy + 12], 'texture': 0},
                 'up': {'uv': [sx, sy, sx + 60, sy + 1], 'texture': 0}, 'down': {'uv': [sx, sy + 11, sx + 60, sy + 12], 'texture': 0}}
        kids = [cube([-5.0, y0, 3.8], [5.0, y1, 4.4], faces),
                cube([-5.2, y0, 3.72], [-4.75, y1, 4.52], solid(*TRIM)), cube([4.75, y0, 3.72], [5.2, y1, 4.52], solid(*TRIM))]
        if r == 0: kids.append(cube([-6.0, 22.4, 3.3], [6.0, 24.3, 5.2], solid(*TRIM)))
        rows.append({'name': 'row%d' % (r + 1), 'origin': [0, y1, 3.8], 'rotation': [0, 0, 0], 'children': kids})
    extras(rows, sbox, TRIM, ACC, WHITE)
    for i in range(ROWS - 1, 0, -1): rows[i - 1]['children'].append(rows[i])
    outl = [{'name': 'cape', 'origin': [0, 24.0, 3.8], 'rotation': [0, 0, 0], 'children': [rows[0]] + rows[0].pop('_free', [])}]
    def fix(g):
        g.update(color=0, uuid=u(), export=True, isOpen=True, locked=False, visibility=True, autouv=0)
        for c in g['children']:
            if isinstance(c, dict): fix(c)
    for g in outl: fix(g)
    model = {'meta': {'format_version': '4.5', 'model_format': 'modded_entity', 'box_uv': False}, 'name': name, 'model_identifier': name,
             'modded_entity_version': 'Fabric 1.17+', 'modded_entity_flip_y': True, 'visible_box': [1, 1, 0], 'variable_placeholders': '',
             'variable_placeholder_buttons': [], 'timeline_setups': [], 'unhandled_root_fields': {}, 'resolution': {'width': RES, 'height': RES},
             'elements': E, 'outliner': outl, 'animations': [],
             'textures': [{'name': name + '.png', 'id': '0', 'width': RES, 'height': RES, 'uv_width': RES, 'uv_height': RES, 'source': b64(tex), 'uuid': u()}]}
    json.dump(model, open(sys.argv[1] + '/' + name + '.bbmodel', 'w'), separators=(',', ':'))
    tex.save(sys.argv[2] + '/' + name + '.png'); glow.save(sys.argv[2] + '/' + name + '_glow.png')
    print(name, len(E), 'cubos')

def snow_extras(rows, sbox, TRIM, ACC, WHITE):
    free = []
    for i, (x, y) in enumerate(((-4.0, 21.0), (-1.5, 19.5), (1.0, 22.5), (3.5, 20.0), (0.0, 17.5))):
        g = {'name': 'fall%d_spin_flake' % (i + 1), 'origin': [x, y, 6.0], 'rotation': [0, 0, 0], 'children': []}
        g['children'] += [sbox((x, y, 6.0), (1.2, 0.3, 0.2), WHITE), sbox((x, y, 6.0), (0.3, 1.2, 0.2), WHITE), sbox((x, y, 6.0), (0.5, 0.5, 0.25), WHITE, (0, 0, 45))]
        free.append(g)
    # broche: estrella dorada en el cuello
    rows[0]['children'].append(sbox((0, 23.0, 5.3), (1.6, 1.6, 0.4), ACC, (0, 0, 45)))
    rows[0]['_free'] = free
    # pompones en las esquinas de abajo
    rows[7]['children'] += [sbox((-4.6, 7.6, 4.1), (1.0, 1.0, 1.0), WHITE), sbox((4.6, 7.6, 4.1), (1.0, 1.0, 1.0), WHITE)]

def forge_extras(rows, sbox, TRIM, ACC, WHITE):
    free = []
    for i, x in enumerate((-3.5, -1.0, 1.5, 4.0)):
        g = {'name': 'fall%d_ember' % (i + 1), 'origin': [x, 20.0, 5.6], 'rotation': [0, 0, 0], 'children': [sbox((x, 20.0 - i, 5.6), (0.4, 0.4, 0.4), ACC, (45, 0, 45))]}
        free.append(g)
    em = {'name': 'bob_spin_star', 'origin': [0, 16.0, 5.0], 'rotation': [0, 0, 0], 'children': [
        sbox((0, 16.0, 5.0), (2.2, 2.2, 0.4), ACC, (0, 0, 45)), sbox((0, 16.0, 5.0), (3.2, 0.6, 0.3), WHITE), sbox((0, 16.0, 5.0), (0.6, 3.2, 0.3), WHITE)]}
    rows[3]['children'].append(em)
    for x in (-4.0, -2.0, 0.0, 2.0, 4.0): rows[7]['children'].append(sbox((x, 7.5, 4.1), (0.8, 1.0, 0.8), TRIM, (0, 45, 0)))
    rows[0]['_free'] = free

if __name__ == '__main__':
    build('newyear_snow', paint_snow, snow_extras)
    build('starforge', paint_forge, forge_extras)
