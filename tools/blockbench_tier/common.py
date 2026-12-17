import re, os
from bb2 import G
D = {}            # id -> (tipo, función, brillo)   tipo: wings | cape | body
ART = []          # dibujos grandes: (función de art.py, spec, semilla)
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
_src = open(ROOT + '/src/common/java/com/joad/cosmetics/CosmeticsRegistry.java').read()
ITEMS = {i: (c, r, d) for i, n, d, c, r in re.findall(r'reg\("([^"]+)",\s*"([^"]*)",\s*"([^"]*)",\s*(\w+),\s*(\w+(?:\.\w+)?),', _src)}
TIER = {'C': 0, 'R': 1, 'P': 2, 'L': 3, 'Y': 4}
def tier(id): return TIER[ITEMS[id][1]]

def add(kind, id, glow, fn):
    assert id in ITEMS, id
    assert id not in D, 'repetido ' + id
    D[id] = (kind, fn, glow)

def art(fn, spec, seed):
    ART.append((fn, spec, seed)); return len(ART) - 1

def artmat(slot, u0, v0, u1, v1): return 'ART|%d|%g|%g|%g|%g' % (slot, u0, v0, u1, v1)
