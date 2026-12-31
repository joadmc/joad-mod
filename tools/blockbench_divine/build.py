import sys, os, json, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import mats, bb, designs
R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
A = R + '/src/common/resources/assets/joad'
HD = 4  # las teselas se pintan a 32*HD px; los UV siguen en la rejilla de 512
mats.setup(HD)
M = mats.build()
names = list(M.keys())
for i, n in enumerate(names): bb.MAT_INDEX[n] = i
P = bb.ATLAS * HD; TP = bb.TILE * HD
atlas = np.zeros((P, P, 4), np.uint8); glow = np.zeros((P, P, 4), np.uint8)
for i, n in enumerate(names):
    img, mode = M[n]; u = (i % bb.PER) * TP; v = (i // bb.PER) * TP
    atlas[v:v + TP, u:u + TP, :3] = img.astype(np.uint8); atlas[v:v + TP, u:u + TP, 3] = 255
    glow[v:v + TP, u:u + TP] = mats.glow_tile(img, mode).astype(np.uint8)
os.makedirs(A + '/textures/cosmetics/divine', exist_ok=True)
ai = Image.fromarray(atlas, 'RGBA'); gi = Image.fromarray(glow, 'RGBA')
ai.save(A + '/textures/cosmetics/divine/atlas.png'); gi.save(A + '/textures/cosmetics/divine/atlas_glow.png')
os.makedirs(A + '/bbmodels/divine', exist_ok=True); os.makedirs(R + '/blockbench/divine', exist_ok=True)
tiny = Image.new('RGBA', (1, 1))
out = {}
ONLY = set(sys.argv[1:])  # v3.7: si se pasan ids, solo se reescriben esos modelos (los demás quedan igual)
for id, (f, g) in designs.D.items():
    if ONLY and id not in ONLY:
        out[id] = (g, 0); continue
    roots = f()
    n = bb.write(A + '/bbmodels/divine/' + id + '.bbmodel', id, roots, tiny, tiny, 'atlas')
    # copia para editar en Blockbench: apunta a la textura del mod en vez de incrustarla
    d = json.load(open(A + '/bbmodels/divine/' + id + '.bbmodel'))
    for t, nm in zip(d['textures'], ('atlas', 'atlas_glow')):
        t['source'] = ''; t['width'] = t['height'] = P; t['relative_path'] = '../../src/common/resources/assets/joad/textures/cosmetics/divine/' + nm + '.png'
        t['path'] = ''; t['internal'] = False
    json.dump(d, open(R + '/blockbench/divine/' + id + '.bbmodel', 'w'), separators=(',', ':'))
    # el del mod no necesita imagen incrustada
    for t in d['textures']: t['relative_path'] = ''
    json.dump(d, open(A + '/bbmodels/divine/' + id + '.bbmodel', 'w'), separators=(',', ':'))
    out[id] = (g, n)
json.dump(out, open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'out.json'), 'w'))
print(len(out), 'models', sum(v[1] for v in out.values()), 'cubes')
