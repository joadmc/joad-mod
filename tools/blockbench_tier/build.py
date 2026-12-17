"""Genera todos los modelos de Blockbench de rareza Común a Mítica, el atlas compartido y TierModels.java.
Uso: python3 tools/blockbench_tier/build.py"""
import sys, os, json, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import bb2, mats2, common
import wings, capes, heads, armor, pets, fx   # noqa: registran los diseños
R = common.ROOT; A = R + '/src/common/resources/assets/joad'

def _no_uuid(x):
    if isinstance(x, dict): return {k: _no_uuid(v) for k, v in x.items() if k != 'uuid'}
    if isinstance(x, list): return [_no_uuid(v) for v in x if not (isinstance(v, str) and len(v) == 36 and v.count('-') == 4)]
    return x

def save(path, d):
    """Solo reescribe el .bbmodel si cambió algo más que los UUID, para no ensuciar git."""
    try:
        if _no_uuid(json.load(open(path))) == _no_uuid(d): return
    except (OSError, ValueError): pass
    json.dump(d, open(path, 'w'), separators=(',', ':'))

def run(only=None):
    built = {}
    for id, (kind, f, glow) in common.D.items():
        if only and id not in only: continue
        built[id] = (kind, f(), glow)
    import dragons_divine
    div = dragons_divine.prebuild() if not only or 'divine' in only else {}
    open(bb2._ORDER, 'w').write('\n'.join(bb2.USED) + '\n')
    n_mat = len(bb2.USED); assert n_mat <= 1024, 'demasiados materiales: %d' % n_mat
    assert len(common.ART) <= 128, 'demasiados dibujos: %d' % len(common.ART)
    atlas = np.zeros((bb2.ATLAS_H, bb2.ATLAS_W, 4), np.uint8); glow = np.zeros_like(atlas)
    for i, m in enumerate(bb2.USED):
        img, a, mode = mats2.paint(m); u = (i % bb2.PER) * 32; v = (i // bb2.PER) * 32
        atlas[v:v + 32, u:u + 32, :3] = img.astype(np.uint8); atlas[v:v + 32, u:u + 32, 3] = a.astype(np.uint8)
        glow[v:v + 32, u:u + 32] = mats2.glow_tile(img, a, mode).astype(np.uint8)
    for s, (fn, spec, seed) in enumerate(common.ART):
        rgba, gm = fn(spec, seed); u = (s % bb2.ART_PER) * bb2.ART_W; v = bb2.ART_Y + (s // bb2.ART_PER) * bb2.ART_H
        atlas[v:v + 128, u:u + 64] = np.clip(rgba, 0, 255).astype(np.uint8)
        gl = np.zeros((128, 64, 4)); gl[..., :3] = np.clip(rgba[..., :3] * 0.65 + 90, 0, 255); gl[..., 3] = np.where(gm, 230, 0) * (rgba[..., 3] > 0)
        glow[v:v + 128, u:u + 64] = gl.astype(np.uint8)
    os.makedirs(A + '/textures/cosmetics/tier', exist_ok=True)
    Image.fromarray(atlas, 'RGBA').save(A + '/textures/cosmetics/tier/atlas.png', optimize=True)
    Image.fromarray(glow, 'RGBA').save(A + '/textures/cosmetics/tier/atlas_glow.png', optimize=True)
    dragons_divine.export(div, atlas, glow, A, R, save)
    os.makedirs(A + '/bbmodels/tier', exist_ok=True)
    out = {}
    for id, (kind, roots, gl) in built.items():
        cat = common.ITEMS[id][0]
        d, n = bb2.project(id, roots, '')
        save(A + '/bbmodels/tier/' + id + '.bbmodel', d)
        sub = {'W': 'wings', 'K': 'capes', 'Z': 'hats', 'A': 'accessories', 'H': 'armor', 'T': 'armor', 'B': 'armor', 'G': 'armor',
               'M': 'pets', 'U': 'auras', 'S': 'spells'}[cat]
        os.makedirs(R + '/blockbench/tier/' + sub, exist_ok=True)
        d2, _ = bb2.project(id, roots, '../../../src/common/resources/assets/joad/textures/cosmetics/tier/')
        save(R + '/blockbench/tier/%s/%s.bbmodel' % (sub, id), d2)
        out[id] = (kind, gl, n)
    return out

def java(out):
    rows = []
    for id in sorted(out):
        kind, gl, n = out[id]
        rows.append('        Map.entry("%s", new Def(Kind.%s, Glow.%s))' % (id, kind.upper(), gl))
    src = '''package com.joad.client.render;

import java.util.Map;

/**
 * GENERADO por tools/blockbench_tier/build.py; no editar a mano.
 * Cosméticos Común, Raro, Épico, Legendario y Mítico hechos en Blockbench (assets/joad/bbmodels/tier).
 * Comparten el atlas textures/cosmetics/tier/atlas.png y su brillo atlas_glow.png.
 */
public final class TierModels {
    private TierModels() {}

    public enum Kind { WINGS, CAPE, BODY }
    public enum Glow { GOLD, RAINBOW, PULSE, FLICKER }
    public record Def(Kind kind, Glow glow) {}

    public static final String DIR = "bbmodels/tier/";
    public static final String TEX = "textures/cosmetics/tier/atlas.png";
    public static final String GLOW_TEX = "textures/cosmetics/tier/atlas_glow.png";

    public static final Map<String, Def> DEFS = Map.ofEntries(
%s
    );

    public static Def get(String id) { return id == null ? null : DEFS.get(id); }
    public static boolean is(String id, Kind k) { Def d = get(id); return d != null && d.kind() == k; }
}
''' % ',\n'.join(rows)
    open(R + '/src/common/java/com/joad/client/render/TierModels.java', 'w').write(src)

if __name__ == '__main__':
    out = run()
    java(out)
    json.dump({k: list(v) for k, v in out.items()}, open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'out.json'), 'w'))
    print(len(out), 'modelos', sum(v[2] for v in out.values()), 'cubos', len(bb2.USED), 'materiales', len(common.ART), 'dibujos')
