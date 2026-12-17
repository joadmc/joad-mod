"""Renderiza los iconos de tienda (32x32) de todos los modelos Común a Mítica."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from multiprocessing import Pool
import build, render2, common
OUT = common.ROOT + '/src/common/resources/assets/joad/textures/cosmetics/icons/'
def one(id):
    kind, f, g = common.D[id]
    small, big = render2.icon(id, kind, g)
    small.save(OUT + id + '.png')
    return id, big
if __name__ == '__main__':
    ids = sys.argv[1:] or list(common.D)
    with Pool(os.cpu_count()) as p:
        res = p.map(one, ids)
    print(len(res), 'iconos')
