"""Las capas Común a Mítica como proyectos de Blockbench: 8 filas de tela encadenadas (row1..row8) que el mod
hace ondear, con la tela pintada entera en el atlas, forro, bordes, broche y adornos 3D según la rareza."""
import math
import zlib
from bb2 import G, gem, card, xcard, ring
from common import add, art, artmat, tier
import art as ART

Z0 = 3.8; TOP = 24.0

def cape_model(t, slot, P):
    cape = G('cape', (0, TOP, Z0))
    trim = P.get('trim'); lining = P.get('lining', 'cloth:2A2A30')
    parent = cape; rows = []
    for i in range(8):
        y1 = TOP - i * 2; y0 = y1 - 2
        r = parent.g('row%d' % (i + 1), (0, y1, Z0)); rows.append(r)
        r.box((-5, y0, Z0), (5, y1, Z0 + 0.6), artmat(slot, 0, i * 16, 64, i * 16 + 16), name='cloth_%d' % (i + 1))
        if not (P.get('torn') and i == 7): r.box((-4.95, y0, Z0 - 0.08), (4.95, y1, Z0 - 0.01), lining, name='lining_%d' % (i + 1))
        if trim and not (P.get('torn') and i == 7):
            r.box((-5.2, y0, Z0 - 0.08), (-4.8, y1, Z0 + 0.7), trim, name='trim_l%d' % (i + 1))
            r.box((4.8, y0, Z0 - 0.08), (5.2, y1, Z0 + 0.7), trim, name='trim_r%d' % (i + 1))
        parent = r
    if trim and not P.get('torn'): rows[7].box((-5.2, 7.9, Z0 - 0.08), (5.2, 8.35, Z0 + 0.7), trim, name='hem')
    # cuello y broche
    if P.get('collar'):
        rows[0].box((-5.6, 23.0, Z0 - 0.4), (5.6, 24.2, Z0 + 0.95), P['collar'], name='collar')
    if P.get('clasp'):
        for sx in (-1, 1): gem(rows[0], (sx * 3.9, 23.6, Z0 + 0.95), 1.0, P['clasp'])
    for o in P.get('orn', []): o(cape, rows, t)
    return cape

# ------------------------------------------------------------------ adornos
def o_icicles(mat='shard:CFF4FF'):
    def f(cape, rows, t):
        for k in range(5 + t):
            x = -4.5 + 9 * k / (4 + t); L = 1.4 + (k % 3) * 0.7
            rows[7].cbox((x, 8 - L / 2, Z0 + 0.3), (0.9, L, 0.1), mat, rot=(0, 0, 180), name='icicle')
    return f

def o_hem_flames(mat='flame:FFF6A0:FF4A1A'):
    def f(cape, rows, t):
        g = rows[7].g('flicker_flames', (0, 8, Z0 + 0.7))
        for k in range(4 + t):
            x = -4.2 + 8.4 * k / (3 + t); xcard(g, (x, 8.8 + (k % 2) * 0.6, Z0 + 0.7), 2.2 + 0.2 * t, mat)
    return f

def o_fur(mat='fur:F4F0E8'):
    def f(cape, rows, t):
        rows[0].box((-5.9, 22.6, Z0 - 0.6), (5.9, 24.6, Z0 + 1.2), mat, name='fur_collar')
    return f

def o_high_collar(mat, inner):
    def f(cape, rows, t):
        for sx in (-1, 1):
            rows[0].box((sx * 2.0, 23.5, Z0 - 1.6), (sx * 5.6, 27.5, Z0 - 1.2), mat, origin=(sx * 5.4, 23.5, Z0 - 1.3), rot=(-12, sx * 18, 0), name='collar_wing')
            rows[0].box((sx * 2.2, 23.7, Z0 - 1.25), (sx * 5.4, 27.2, Z0 - 1.15), inner, origin=(sx * 5.4, 23.5, Z0 - 1.3), rot=(-12, sx * 18, 0), name='collar_inner')
    return f

def o_epaulettes(mat, fringe):
    def f(cape, rows, t):
        for sx in (-1, 1):
            rows[0].box((sx * 3.6, 23.6, Z0 - 2.4), (sx * 7.8, 24.6, Z0 + 0.2), mat, name='epaulette')
            for k in range(4): rows[0].box((sx * (4.0 + k), 22.4, Z0 - 2.3), (sx * (4.3 + k), 23.6, Z0 - 2.0), fringe, name='fringe')
    return f

def o_emblem(mat, row=2, size=3.4, spin=False):
    def f(cape, rows, t):
        y = TOP - row * 2 - 1
        g = rows[row].g('spin_emblem' if spin else 'emblem', (0, y, Z0 + 0.75)) if spin else rows[row]
        g.cbox((0, y, Z0 + 0.75), (size, size, 0.12), mat, name='emblem')
    return f

def o_crown(metal='metal:E8B530', gems=('gem:FF2E4C', 'gem:2EE07A', 'gem:3A6AFF')):
    def f(cape, rows, t):
        y = 19.0; r = rows[2]
        r.box((-2.4, y - 0.6, Z0 + 0.62), (2.4, y + 0.4, Z0 + 0.95), metal, name='crown_band')
        for k in range(5):
            x = -2.0 + k; h = 1.4 if k % 2 == 0 else 0.9
            r.box((x - 0.35, y + 0.4, Z0 + 0.62), (x + 0.35, y + 0.4 + h, Z0 + 0.95), metal, name='crown_spike')
            if k % 2 == 0: gem(r, (x, y + 0.6 + h, Z0 + 1.0), 0.6, gems[(k // 2) % len(gems)])
    return f

def o_studs(mat, n=3):
    def f(cape, rows, t):
        for i in range(1, 8, 2):
            for k in range(n): gem(rows[i], (-3 + 6 * k / max(1, n - 1), TOP - i * 2 - 1, Z0 + 0.7), 0.55, mat)
    return f

def o_crystals(mat):
    def f(cape, rows, t):
        for i, (x, row) in enumerate([(-3, 2), (2.5, 3), (-1, 5), (3.2, 6), (-3.5, 7), (0.5, 1)][:3 + t]):
            y = TOP - row * 2 - 1
            rows[row].cbox((x, y, Z0 + 1.0), (0.9, 2.2, 0.9), mat, rot=(25, 45, 15 * (i % 3 - 1)), name='crystal')
            rows[row].cbox((x + 0.6, y - 0.4, Z0 + 0.8), (0.6, 1.4, 0.6), mat, rot=(30, 45, -25), name='crystal')
    return f

def o_eyes(mat='eye:B040FF'):
    def f(cape, rows, t):
        for i, (x, row) in enumerate([(-2.5, 2), (2.2, 3), (0, 5), (-2.8, 6), (2.6, 7)][:2 + t]):
            g = rows[row].g('eye%d_pulse' % i, (x, TOP - row * 2 - 1, Z0 + 0.7))
            g.cbox((x, TOP - row * 2 - 1, Z0 + 0.7), (1.6, 1.0, 0.15), mat, name='eye')
    return f

def o_falling(mat, n=5, size=1.2):
    def f(cape, rows, t):
        for k in range(n + t):
            x = -4 + 8 * ((k * 0.618) % 1); y = 18 - (k * 2.3) % 10
            g = cape.g('fall%d_bit' % k, (x, y, Z0 + 1.6)); card(g, (x, y, Z0 + 1.6), size, mat, rot=(0, 0, (k * 47) % 90))
    return f

def o_bob_cards(mat, n=3, size=1.6, nm='bob_bits'):
    def f(cape, rows, t):
        g = cape.g(nm, (0, 16, Z0 + 2))
        for k in range(n + t // 2):
            x = -6.5 + 13 * ((k * 0.618) % 1); y = 10 + (k * 3.7) % 13
            card(g, (x, y, Z0 + 1.8), size, mat, rot=(0, 0, (k * 37) % 60 - 30))
    return f

def o_coins_spin(n=2):
    def f(cape, rows, t):
        for k in range(n + t // 2):
            x = -2.5 + 5 * (k % 2); row = 2 + k * 2
            if row > 7: break
            y = TOP - row * 2 - 1; g = rows[row].g('spin_coin%d' % k, (x, y, Z0 + 1.0)); g.cbox((x, y, Z0 + 1.0), (2.0, 2.0, 0.2), 'coin')
    return f

def o_runering(mat='e:3AD8FF'):
    def f(cape, rows, t):
        g = rows[3].g('spinz_rune', (0, 16.5, Z0 + 0.8))
        from bb2 import vring
        vring(g, (0, 16.5, Z0 + 0.8), 3.0, 14, 0.15, 0.3, mat); vring(g, (0, 16.5, Z0 + 0.8), 2.0, 10, 0.15, 0.2, mat)
    return f

def o_skull3d(mat='skull'):
    def f(cape, rows, t):
        rows[2].cbox((0, 18.5, Z0 + 0.75), (3.6, 3.6, 0.15), mat, name='skull')
    return f

def o_vines(mat='leaf:3A8A30'):
    def f(cape, rows, t):
        for k in range(5 + t):
            x = -4.5 + 9 * ((k * 0.618) % 1); row = 1 + (k * 3) % 7
            rows[row].cbox((x, TOP - row * 2 - 1, Z0 + 0.75), (1.4, 1.8, 0.1), mat, rot=(0, 0, (k * 53) % 80 - 40), name='leaf')
        for k in range(3): rows[7].cbox((-3 + 3 * k, 6.8, Z0 + 0.3), (0.3, 2.6, 0.3), 'leaf:2A6A20', name='liana')
    return f

def o_bolts():
    def f(cape, rows, t):
        g = cape.g('flicker_bolts', (0, 16, Z0 + 1.2))
        for k in range(2 + t // 2):
            card(g, (-3 + 6 * (k % 2), 20 - k * 4, Z0 + 1.2), 3.0, 'bolt2:FFF27A', rot=(0, 0, 15 - 30 * (k % 2)))
    return f

# ================================================================== CATÁLOGO
def C(id, glow, art_spec, **P):
    def f():
        t = tier(id); slot = art(ART.cape, art_spec, zlib.crc32(id.encode()) % 10000)
        P2 = dict(P); P2['torn'] = art_spec.get('torn')
        if t >= 1: P2.setdefault('trim', 'metal:E8B530')
        if t >= 1: P2.setdefault('collar', P2.get('trim'))
        if t >= 2: P2.setdefault('clasp', 'gem:FFC83A')
        return [cape_model(t, slot, P2)]
    add('cape', id, glow, f)


# ------------------------------------------------------------------ v3.4 dragones vivos: capas dragón
from heads import seg, curved_horn

def o_dragon_spine(mat, tipm=None):
    """Fila de púas por el centro de la espalda: una grande por fila de tela y otra chica entre medio;
    van en cada fila, así ondean con la tela."""
    tipm = tipm or mat
    def f(cape, rows, t):
        for i in range(8):
            y1 = TOP - i * 2; h = (1.9 - 0.14 * i) * (1 + 0.06 * t)
            seg(rows[i], (0, y1 - 0.4, Z0 + 0.5), (0, y1 - 0.4 - h * 0.55, Z0 + 0.6 + h), 0.6 - 0.03 * i, mat, h=0.35)
            seg(rows[i], (0, y1 - 0.4 - h * 0.5, Z0 + 0.6 + h * 0.92), (0, y1 - 0.6 - h * 0.75, Z0 + 0.6 + h * 1.15), 0.3, tipm, h=0.22)
            seg(rows[i], (0, y1 - 1.5, Z0 + 0.5), (0, y1 - 1.9, Z0 + 0.6 + h * 0.45), 0.35, mat, h=0.25)
    return f

def o_dragon_head(sc, horn, eye, belly, tip=None):
    """Cabeza de dragón en la nuca, mirando hacia atrás, con cuernos, cejas, ojos que brillan y la boca
    entreabierta (la mandíbula se abre de vez en cuando)."""
    tip = tip or horn; TE = 'metal:F4ECD8'; MO = 'flat:4A0A10'
    def f(cape, rows, t):
        r = rows[0]; y = 24.4; z = Z0 + 1.1
        r.box((-1.7, y - 0.8, z - 0.4), (1.7, y + 1.4, z + 2.2), sc, name='head')                       # cráneo
        for k in range(3): r.cbox((0, y + 1.45, z + 0.2 + k * 0.75), (3.0 - k * 0.4, 0.3, 0.7), dk2(sc), rot=(-8, 0, 0), name='head_plate')
        r.box((-1.2, y - 0.6, z + 2.2), (1.2, y + 0.8, z + 4.0), sc, name='snout')                       # hocico
        r.box((-0.9, y - 0.5, z + 4.0), (0.9, y + 0.55, z + 4.7), sc, name='snout_tip')
        for sx in (-1, 1):
            r.cbox((sx * 0.45, y + 0.35, z + 4.72), (0.3, 0.25, 0.1), 'flat:0A0A0A', name='nostril')
            r.cbox((sx * 1.72, y + 0.55, z + 1.4), (0.1, 0.55, 0.9), eye, name='eye')                   # ojos a los lados
            r.cbox((sx * 1.4, y + 1.15, z + 1.4), (0.9, 0.35, 1.3), dk2(sc), rot=(0, 0, -sx * 18), name='brow')
            r.cbox((sx * 0.85, y - 0.95, z + 4.3), (0.22, 0.6, 0.22), TE, name='fang')                  # colmillos
            for k in range(3): r.cbox((sx * 1.05, y - 0.75, z + 2.5 + k * 0.55), (0.18, 0.35, 0.18), TE, name='tooth')
            curved_horn(r, (sx * 1.2, y + 1.2, z + 0.2), (sx * 2.4, y + 3.0, z - 0.2), (sx * 2.9, y + 3.6, z - 1.6), 0.8, 0.3, horn, tip, 5)
            curved_horn(r, (sx * 1.6, y + 0.2, z + 0.4), (sx * 2.6, y + 0.6, z + 0.2), (sx * 3.1, y + 0.1, z - 0.8), 0.45, 0.22, horn, tip, 3)
        r.box((-1.1, y - 0.62, z + 2.2), (1.1, y - 0.5, z + 4.0), MO, name='mouth')
        jw = r.g('jaw', (0, y - 0.8, z + 1.8))                                                              # mandíbula
        jw.box((-1.1, y - 1.4, z + 1.8), (1.1, y - 0.8, z + 4.2), sc, name='jaw')
        jw.box((-0.9, y - 1.48, z + 1.9), (0.9, y - 1.38, z + 4.0), belly, name='jaw_belly')
        jw.box((-0.85, y - 0.82, z + 2.0), (0.85, y - 0.7, z + 4.0), MO, name='tongue_bed')
        for sx in (-1, 1): jw.cbox((sx * 0.75, y - 0.55, z + 3.7), (0.2, 0.45, 0.2), TE, name='fang')
    return f

def o_dragon_claws(claw, gemm=None):
    """Una garra en cada esquina del cuello que agarra la capa (tres dedos que pasan por encima del borde)."""
    def f(cape, rows, t):
        r = rows[0]
        for sx in (-1, 1):
            x0 = sx * 4.3; z = Z0 + 0.8
            r.cbox((x0, 23.3, z + 0.2), (1.6, 1.4, 0.9), claw[0], name='paw')
            for k in range(3):
                x = x0 + sx * (k - 1) * 0.55; a = (x, 23.8, z + 0.6); b = (x + sx * 0.1, 24.7, z + 0.2); c = (x + sx * 0.1, 24.6, z - 0.9)
                seg(r, a, b, 0.4, claw[0]); seg(r, b, c, 0.32, claw[1]); seg(r, c, (c[0], 23.9, c[2] - 0.5), 0.22, claw[1])
            if gemm: gem(r, (x0, 23.2, z + 0.75), 0.75, gemm)
    return f

def o_hem_spikes(mat):
    """Una púa en la punta de cada pico del borde inferior."""
    def f(cape, rows, t):
        for k in range(5):
            x = -5 + 10 * (k + 0.5) / 5
            seg(rows[7], (x, 8.3, Z0 + 0.3), (x, 7.4, Z0 + 0.4), 0.42, mat, h=0.3)
    return f

def dk2(mat):
    p = mat.split(':')
    if p[0] in ('dscale', 'dscaleG') and len(p) >= 3: return 'dscale:%s:%s:%s' % (p[2], p[2], p[1])
    return dk(mat)
from heads import dk

def DC(id, glow, art_spec, **P):
    """Capa dragón: escamas de tres tonos, borde en picos sin forro abajo y piezas 3D de dragón."""
    def f():
        t = tier(id); slot = art(ART.cape, art_spec, zlib.crc32(id.encode()) % 10000)
        P2 = dict(P); P2['torn'] = True
        return [cape_model(t, slot, P2)]
    add('cape', id, glow, f)

GOLD = 'metal:E8B530'; SILV = 'metal:D6DCE8'
C('cape_emerald', 'PULSE', dict(base=('2E9A4A', '145A28'), pattern=[('runes', '7AFFA8')]), trim=None, lining='cloth:0E3A1A')
C('cape_rainbow', 'RAINBOW', dict(base=('FFFFFF',), pattern=[('stripes_h', ['FF3A3A', 'FF9A2A', 'FFE03A', '3AD05A', '3A8AFF', '9A4AFF'], 6)]), lining='cloth:FFFFFF')
C('cape_creeper', 'GOLD', dict(base=('5AC048', '3A8A30'), pattern=[('dots', '7AD868', 25), ('emblem', 'creeper', '101010', 0.25)]), lining='cloth:2A6A20')
C('cape_jungle', 'GOLD', dict(base=('3A8A30', '1A4A18'), pattern=[('leaves', '5AB040', 40), ('vines', '2A6A20')]), lining='cloth:1A3A10', orn=[o_vines()])
C('cape_deep_sea', 'PULSE', dict(base=('1A4A9A', '0A1A4A'), pattern=[('waves', '6AD8FF', 1)]), lining='cloth:0A1A3A')
C('cape_autumn', 'GOLD', dict(base=('D86A1A',), pattern=[('stripes_h', ['D86A1A', '8A4A1A', 'E8A030'], 9)]), lining='cloth:4A2A10')
C('cape_creeper_green', 'GOLD', dict(base=('4AB040', '2A6A20'), pattern=[('scales', '5AC048')]), lining='cloth:1A4A18')
C('cape_candy', 'GOLD', dict(base=('FFFFFF',), pattern=[('diag', 'FF6AB0', 16)]), lining='cloth:FFC0DC')
# raras
C('cape_frost', 'PULSE', dict(base=('BFEFFF', '5AA8E0'), pattern=[('dots', 'FFFFFF', 18), ('emblem', 'flake', 'FFFFFF', 0.3, 1)]), trim='ice:DFF8FF', lining='cloth:3A7AB0', orn=[o_icicles()])
C('cape_shadow', 'PULSE', dict(base=('3A2A4A', '140A1A'), pattern=[('swirl', '6A3AA0')], torn=True), trim='pmetal:1A1424', lining='cloth:140A1A', orn=[o_bob_cards('ink:7A3AC0', 4, 2.0, 'bob_smoke')])
C('cape_sakura', 'GOLD', dict(base=('FFD0E4', 'FF8AB8'), pattern=[('petals', 'FFFFFF', 18), ('emblem', 'tree', 'FF6AA8', 0.4)]), trim='pmetal:F0C0D0', lining='cloth:FFE8F0', orn=[o_falling('petal:FFC0DC:FF7AB0', 4, 1.2)])
C('cape_midnight', 'PULSE', dict(base=('1A2A6A', '0A0A2A'), pattern=[('stars', 35), ('emblem', 'moon', 'FFF4C0', 0.28, 1)]), trim=SILV, lining='cloth:0A0A20')
C('cape_lava', 'FLICKER', dict(base=('3A2420', '1A0A08'), pattern=[('cracks', 'FF7A1A'), ('flames', 'FFE040', 'FF3A0A', 0.25)]), trim='rock:3A2A28', lining='cloth:2A0A08', orn=[o_falling('drop:FF7A1A', 4, 1.0)])
C('cape_toxic', 'PULSE', dict(base=('3A8A20', '1A3A0A'), pattern=[('bubbles', 'AFFF5A', 16)]), trim='pmetal:2A3A20', lining='cloth:0E2A08', orn=[o_bob_cards('bubble:9AFF5A', 4, 1.3, 'bob_bubbles')])
C('cape_pirate', 'GOLD', dict(base=('1A1A1A', '0A0A0A'), pattern=[('emblem', 'skull', 'F0F0E8', 0.3)], torn=True), trim='leather:3A2A1A', lining='cloth:6A1010')
C('cape_sunset', 'GOLD', dict(base=('FF9A3A',), pattern=[('sunset', ['FFD04A', 'FF7A2A', 'D83A6A', '6A2A9A', '2A1A5A']), ('emblem', 'sun', 'FFE860', 0.32, 1)]), lining='cloth:2A1A4A')
C('cape_knight', 'GOLD', dict(base=('1A3A9A', '0A1A5A'), pattern=[('emblem', 'shield', 'D6DCE8', 0.3), ('border', 'D6DCE8', 0.05)]), trim=SILV, lining='cloth:D0D8E8')
C('cape_vampire_lord', 'PULSE', dict(base=('141014', '0A0608'), pattern=[('drips', 'C01020', 1)]), trim='pmetal:3A0A10', lining='cloth:8A0A18', orn=[o_high_collar('cloth:1A1014', 'cloth:A01020')])
C('cape_galaxy_swirl', 'PULSE', dict(base=('5A2AA0', '1A0A40'), pattern=[('swirl', 'C070FF'), ('stars', 40)]), trim=SILV, lining='cloth:1A0A30')
C('cape_lime_neon', 'PULSE', dict(base=('1A1E1A', '0A0E0A'), pattern=[('border', 'AFFF3A', 0.08, 1), ('diamonds', 'AFFF3A', 1)]), trim='neon:1A1E1A:AFFF3A', lining='cloth:0A0E0A')
# épicas
C('cape_royal', 'GOLD', dict(base=('A01830', '600818'), pattern=[('emblem', 'crown', 'F2C232', 0.3, 1), ('border', 'F2C232', 0.06)]), trim=GOLD, lining='cloth:F6F4FF', orn=[o_fur('fur:F4F0E8')])
C('cape_fire', 'FLICKER', dict(base=('8A1A0A', '3A0A04'), pattern=[('flames', 'FFE040', 'FF3A0A', 0.6)]), trim='metal:FF8A2A', lining='cloth:3A0A04', orn=[o_hem_flames()])
C('cape_galaxy', 'RAINBOW', dict(base=('FF6AD8',), pattern=[('gradient_rainbow',), ('stars', 30)]), trim=SILV, lining='cloth:2A1A4A', orn=[o_bob_cards('star:FFFFFF', 3, 1.4, 'flicker_stars')])
C('cape_gold', 'GOLD', dict(base=('F0C040', 'B08010'), pattern=[('diamonds', 'FFF0A0'), ('border', 'FFF6C0', 0.07, 1)]), trim=GOLD, lining='cloth:8A6010', orn=[o_studs('gem:FFF4FA')])
C('cape_ocean', 'PULSE', dict(base=('1A6AC0', '0A2A6A'), pattern=[('waves', 'BFF4FF', 1), ('bubbles', 'BFF4FF', 8)]), trim='metal:5AC8E0', lining='cloth:0A2A4A', orn=[o_bob_cards('bubble:BFF4FF', 3, 1.0, 'bob_bubbles')])
C('cape_thunder', 'FLICKER', dict(base=('3A4058', '1A1E2A'), pattern=[('bolts', 'FFF27A', 3)]), trim='metal:E8D040', lining='cloth:1A1E2A', orn=[o_bolts()])
C('cape_amethyst', 'PULSE', dict(base=('7A3AC0', '3A1A6A'), pattern=[('diamonds', 'C090FF')]), trim='metal:C8A040', lining='cloth:2A1A4A', orn=[o_crystals('crys:B25CFF')])
C('cape_ender', 'PULSE', dict(base=('1A1424', '0A0610'), pattern=[('eyes', '5AFFA0', 6), ('stars', 20)]), trim='pmetal:2A2236', lining='cloth:0A0610', orn=[o_eyes('eye:3AE08A')])
C('cape_ice_king', 'PULSE', dict(base=('DFF8FF', '7AB8E0'), pattern=[('emblem', 'flake', 'FFFFFF', 0.3, 1), ('dots', 'FFFFFF', 20)]), trim='ice:BFEFFF', lining='cloth:5A9AD0', orn=[o_icicles('shard:BFEFFF'), o_fur('ice:DFF8FF')])
C('cape_phoenix_flame', 'FLICKER', dict(base=('C0300A', '4A0A04'), pattern=[('flames', 'FFF080', 'FF5A0A', 0.75), ('emblem', 'wings', 'FFE040', 0.25, 1)]), trim='metal:FF9A2A', lining='cloth:4A0A04', orn=[o_hem_flames(), o_falling('glow:FFB040', 4, 0.5)])
C('cape_blizzard', 'PULSE', dict(base=('C8E8F8', '6A9AC8'), pattern=[('dots', 'FFFFFF', 30)]), trim='ice:DFF8FF', lining='cloth:4A7AA8', orn=[o_falling('flake:FFFFFF', 5, 1.2)])
C('cape_thunder_lord', 'FLICKER', dict(base=('2A2A50', '0A0A20'), pattern=[('bolts', 'FFE040', 4), ('border', 'FFE040', 0.05, 1)]), trim='metal:E8D040', lining='cloth:0A0A20', orn=[o_bolts(), o_epaulettes('metal:8A94A8', 'metal:E8D040')])
C('cape_toxic_waste', 'PULSE', dict(base=('2A4A1A', '0A1A08'), pattern=[('drips', '9AFF3A', 1), ('bubbles', '9AFF3A', 6)]), trim='pmetal:3A3A20', lining='cloth:0A1A08', orn=[o_falling('drop:9AFF3A', 5, 1.0)])
# legendarias
C('cape_void', 'PULSE', dict(base=('140A2A', '04020A'), pattern=[('stars', 60), ('swirl', '3A1A6A')]), trim='crys:B25CFF', lining='cloth:04020A', clasp='gem:B25CFF', orn=[o_bob_cards('star:E0C0FF', 5, 1.2, 'flicker_stars'), o_runering('e:B060FF')])
DC('cape_dragon', 'FLICKER', dict(base=('A01A26', '3A060C'), pattern=[('dscales', 'B8242E', '2A0408', 'FF9A50', 1), ('spine', '1A0204'), ('eyes', 'FFB020', 2)], points=5), trim=GOLD, lining='cloth:3A0A10', collar=None, orn=[o_high_collar('dscale:B8242E:2A0408:FF9A50', 'cloth:3A0A10'), o_dragon_spine('horn:3A2420', 'horn:E8D8B0'), o_dragon_head('dscale:B8242E:2A0408:FF9A50', 'horn:3A2420', 'glow:FFB020', 'scale:E8A070:8A4A30', 'horn:E8D8B0'), o_dragon_claws(('dscale:7A1418:1A0404:E0603A', 'horn:2A2020'), 'gem:FF2E4C'), o_hem_spikes('horn:3A2420'), o_falling('glow:FF8A2A', 4, 0.5)])
C('cape_vampire', 'PULSE', dict(base=('1A1014', '0A0608'), pattern=[('drips', 'D01828', 1), ('border', '8A0A18', 0.06)]), trim='metal:8A0A18', lining='cloth:A01020', clasp='gem:FF2E4C', orn=[o_high_collar('cloth:1A1014', 'cloth:A01020'), o_falling('drop:FF2030', 4, 0.9)])
C('cape_soul', 'FLICKER', dict(base=('1A2A3A', '0A0E14'), pattern=[('flames', 'CFFFFF', '2AA8FF', 0.35), ('emblem', 'skull', '5AD8FF', 0.3, 1)]), trim='pmetal:2A3A4A', lining='cloth:0A0E14', clasp='gem:5AD8FF', orn=[o_hem_flames('flame:CFFFFF:2AA8FF'), o_bob_cards('ink:3AD8FF', 4, 1.3, 'bob_souls')])
C('cape_diamond', 'PULSE', dict(base=('5AD8E8', '1A7A9A'), pattern=[('diamonds', 'DFFFFF', 1), ('emblem', 'diamond', 'BFFFFF', 0.3, 1)]), trim='crys:7AF0FF', lining='cloth:0A3A4A', clasp='gem:7AF0FF', orn=[o_studs('gem:7AF0FF'), o_bob_cards('star:E0FFFF', 4, 1.2, 'flicker_glints')])
C('cape_storm_god', 'FLICKER', dict(base=('3A4058', '0A0E1A'), pattern=[('bolts', 'FFF27A', 5)]), trim='metal:E8D040', lining='cloth:0A0E1A', clasp='gem:FFC83A', orn=[o_bolts(), o_epaulettes('metal:D6DCE8', 'metal:E8D040'), o_bob_cards('cloudp:8A94A8', 3, 2.4, 'bob_clouds')])
C('cape_soul_lantern', 'FLICKER', dict(base=('1A2A34', '0A1014'), pattern=[('emblem', 'rune', '5AD8FF', 0.35)]), trim='pmetal:3A4A50', lining='cloth:0A1014', clasp='gem:5AD8FF', orn=[o_runering('e:5AD8FF'), o_hem_flames('flame:CFFFFF:2AA8FF')])
C('cape_coin_baron', 'GOLD', dict(base=('2A1A0A', '140A04'), pattern=[('coins', 14), ('border', 'F2C232', 0.06, 1)]), trim=GOLD, lining='cloth:6A1010', clasp='gem:FFC83A', orn=[o_coins_spin(3), o_fur('fur:F4F0E8')])
C('cape_enderman', 'PULSE', dict(base=('141018', '06040A'), pattern=[('eyes', 'E070FF', 5), ('dots', '9A40FF', 14, 1)]), trim='pmetal:2A2236', lining='cloth:06040A', clasp='gem:B25CFF', orn=[o_eyes('eye:D060FF'), o_bob_cards('ink:B040FF', 5, 1.0, 'bob_particles')])
# míticas
C('cape_blood', 'PULSE', dict(base=('A01020', '3A0408'), pattern=[('drips', '5A0408'), ('emblem', 'moon', 'FF3A3A', 0.3, 1)]), trim='metal:A01020', lining='cloth:2A0206', clasp='gem:FF2E4C', orn=[o_falling('glow:FF4A3A', 6, 0.6), o_high_collar('cloth:5A0810', 'cloth:200206'), o_studs('gem:FF2E4C')])
C('cape_crimson_king', 'FLICKER', dict(base=('B01828', '4A0610'), pattern=[('emblem', 'crown', 'F2C232', 0.28, 1), ('border', 'F2C232', 0.06, 1), ('flames', 'FFB040', 'C01818', 0.2)]), trim=GOLD, lining='cloth:F6F4FF', clasp='gem:FF2E4C', orn=[o_fur(), o_crown(), o_falling('glow:FF6A2A', 5, 0.5), o_epaulettes(GOLD, GOLD)])
C('cape_netherite', 'PULSE', dict(base=('3A3436', '1A1618'), pattern=[('cracks', 'F2C232')]), trim='metal:4A4446', lining='cloth:141012', clasp='gem:FFC83A', orn=[o_epaulettes('metal:4A4446', GOLD), o_studs('gem:FFC83A', 2), o_emblem('metal:E8B530', 3, 3.0)])
C('cape_emerald_king', 'GOLD', dict(base=('1A8A40', '0A3A1A'), pattern=[('emblem', 'crown', 'F2C232', 0.26, 1), ('diamonds', '7AFFA8', 1), ('border', 'F2C232', 0.06)]), trim=GOLD, lining='cloth:F6F4FF', clasp='gem:2EE07A', orn=[o_fur(), o_crown(gems=('gem:2EE07A',)), o_studs('gem:2EE07A'), o_bob_cards('star:C0FFD8', 3, 1.2, 'flicker_glints')])
DC('cape_dragon_ember', 'FLICKER', dict(base=('9A1A20', '2A0406'), pattern=[('dscales', 'B0202A', '220306', 'FFC060', 1), ('spine', '140202'), ('flames', 'FFE040', 'FF3A0A', 0.34)], points=5), trim=GOLD, lining='cloth:2A0408', collar=None, orn=[o_hem_flames(), o_high_collar('dscale:B0202A:220306:FFC060', 'cloth:2A0408'), o_dragon_spine('horn:2A1814', 'horn:FFB04A'), o_dragon_head('dscaleG:B0202A:220306:FFC060', 'horn:2A1814', 'glow:FFE040', 'scale:FFB060:A04A20', 'horn:FFB04A'), o_dragon_claws(('dscale:6A1014:180303:E0603A', 'horn:1A1010'), 'gem:FF7A1A'), o_falling('glow:FFA040', 7, 0.5), o_bob_cards('flame:FFF6A0:FF4A1A', 3, 1.4, 'flicker_embers')])
C('cape_aurora_borealis', 'RAINBOW', dict(base=('0A1A3A', '04081A'), pattern=[('stars', 40), ('aurora', ['3AFFB0', '9A4AFF', '3AD8FF'])]), trim=SILV, lining='cloth:04081A', clasp='gem:7AF0FF', orn=[o_bob_cards('star:E0FFF0', 5, 1.2, 'flicker_stars'), o_runering('e:5AFFC0')])
C('cape_obsidian_king', 'PULSE', dict(base=('1A1424', '06040A'), pattern=[('emblem', 'rune', 'B040FF', 0.35), ('border', '6A3AA0', 0.05, 1)]), trim='crys:6A2AA0', lining='cloth:06040A', clasp='gem:B25CFF', orn=[o_runering('e:B040FF'), o_crown('pmetal:2A2236', ('gem:B25CFF',)), o_epaulettes('pmetal:2A2236', 'crys:B25CFF')])
