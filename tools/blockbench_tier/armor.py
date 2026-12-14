"""Las 31 armaduras Común a Mítica (casco, pechera, brazos y piernas) como proyectos de Blockbench.
Cada set comparte paleta y piezas temáticas; la rareza añade capas, gemas, brillo y piezas animadas."""
import math
from bb2 import G, ring, gem, card, xcard, mirror_x, vring
from common import add, tier

def helmet(t, S):
    h = G('head', (0, 24, 0)); b, tr, ac = S['base'], S['trim'], S['acc']
    hv = S.get('helm', 'closed')
    if hv == 'hood':
        h.box((-4.7, 24.0, -4.4), (4.7, 33.0, 4.9), b); h.box((-4.9, 31.0, -4.6), (4.9, 33.4, 4.9), b)
        h.box((-3.4, 25.6, -4.75), (3.4, 30.2, -4.45), 'flat:0A0A0E')
        h.box((-2.6, 28.0, -4.8), (-0.8, 28.8, -4.7), ac); h.box((0.8, 28.0, -4.8), (2.6, 28.8, -4.7), ac)
        h.box((-1.5, 23.0, 3.0), (1.5, 25.0, 6.5), b, origin=(0, 25, 4.9), rot=(-25, 0, 0))
    elif hv == 'mask':      # ninja: tela y banda
        h.box((-4.5, 24.1, -4.5), (4.5, 32.5, 4.5), b); h.box((-4.6, 28.4, -4.6), (4.6, 29.6, 4.6), tr)
        h.box((-3.6, 26.0, -4.65), (3.6, 28.2, -4.5), 'flat:0E0E12'); h.box((-2.8, 26.8, -4.7), (-0.8, 27.4, -4.6), ac); h.box((0.8, 26.8, -4.7), (2.8, 27.4, -4.6), ac)
        for k in range(2): h.cbox((1.5 + k * 1.2, 28.8 - k * 1.6, 5.4 + k * 1.2), (1.0, 2.6, 0.2), tr, rot=(40, 0, 20 + k * 15))
    elif hv == 'pharaoh':
        h.box((-4.7, 24.1, -4.7), (4.7, 32.8, 4.7), b)
        for k in range(5): h.box((-4.8, 24.2 + k * 1.7, -4.75), (4.8, 24.9 + k * 1.7, 4.75), tr)
        for sx in (-1, 1): h.box((sx * 4.2, 18.0, -2.4), (sx * 6.2, 30.5, 2.4), b); [h.box((sx * 4.3, 18.5 + k * 1.8, -2.5), (sx * 6.3, 19.2 + k * 1.8, 2.5), tr) for k in range(6)]
        h.box((-3.0, 25.0, -4.85), (3.0, 29.6, -4.6), 'skin:C8A070'); h.box((-0.8, 29.6, -5.3), (0.8, 33.4, -4.6), ac)
        h.cbox((0, 33.6, -5.2), (1.2, 1.4, 1.2), ac, rot=(30, 0, 0)); h.box((-0.6, 21.0, -4.9), (0.6, 24.2, -4.4), tr)
    else:
        h.box((-4.6, 24.2, -4.6), (4.6, 32.6, 4.6), b)
        h.box((-4.75, 27.6, -4.8), (4.75, 28.8, -4.5), tr)
        if hv == 'visor':
            h.box((-4.0, 28.8, -4.85), (4.0, 30.2, -4.55), ac)
        elif hv == 'tslot':
            h.box((-3.4, 29.0, -4.85), (3.4, 30.0, -4.55), 'flat:0A0A0E'); h.box((-0.5, 25.0, -4.85), (0.5, 29.0, -4.55), 'flat:0A0A0E')
        elif hv == 'open':
            h.box((-3.4, 24.2, -4.75), (3.4, 30.0, -4.55), 'skin:B88A6A'); h.box((-2.6, 28.0, -4.8), (-0.9, 28.8, -4.7), 'flat:F0F0F0'); h.box((0.9, 28.0, -4.8), (2.6, 28.8, -4.7), 'flat:F0F0F0')
        else:
            h.box((-4.0, 29.0, -4.85), (-0.6, 30.0, -4.55), ac); h.box((0.6, 29.0, -4.85), (4.0, 30.0, -4.55), ac)
        if t >= 1: h.box((-0.6, 24.4, -4.9), (0.6, 30.4, -4.55), tr)
        if t >= 1: ring(h, (0, 32.4, 0), 4.65, 16, 0.5, 0.35, tr)
        if t >= 2: gem(h, (0, 31.3, -4.95), 1.0, S.get('gem', ac))
    for e in S.get('hx', []): e(h, t, S)
    return h

def chest(t, S):
    b0 = G('body', (0, 24, 0)); b, tr, ac = S['base'], S['trim'], S['acc']
    b0.box((-4.5, 12.4, -2.6), (4.5, 24.2, 2.6), b)
    b0.box((-4.6, 12.6, -2.8), (4.6, 13.8, 2.8), S.get('belt', tr))
    if t >= 1:
        b0.box((-4.6, 22.6, -2.75), (4.6, 23.4, 2.75), tr); b0.box((-1.2, 13.8, -2.85), (1.2, 22.6, -2.6), tr)
        b0.box((-3.6, 14.4, 2.6), (3.6, 22.0, 3.0), tr)
    if t >= 2:
        core = b0.g('core_pulse', (0, 19.5, -3.0)); gem(core, (0, 19.5, -3.0), 1.7, S.get('gem', ac))
        for sx in (-1, 1): b0.cbox((sx * 2.8, 18.5, -2.75), (1.2, 5.0, 0.3), ac, rot=(0, 0, sx * 18))
    else:
        b0.cbox((0, 19.0, -2.75), (2.4, 2.4, 0.3), ac, rot=(0, 0, 45))
    if t >= 3:
        for sx in (-1, 1): b0.cbox((sx * 2.4, 21.6, -2.95), (2.6, 1.2, 0.4), tr, rot=(0, 0, -sx * 20))
        for k in range(3): b0.box((-4.62, 15.0 + k * 2.4, -2.0), (-4.5, 15.8 + k * 2.4, 2.0), ac); b0.box((4.5, 15.0 + k * 2.4, -2.0), (4.62, 15.8 + k * 2.4, 2.0), ac)
    for e in S.get('cx', []): e(b0, t, S)
    return b0

def arms(t, S):
    b, tr, ac = S['base'], S['trim'], S['acc']
    ar = G('right_arm', (-5, 22, 0))
    ar.box((-8.5, 12.3, -2.5), (-3.5, 20.0, 2.5), b)
    ar.box((-8.7, 12.0, -2.7), (-3.4, 14.2, 2.7), tr)
    if t >= 1: ar.box((-8.7, 16.0, -2.65), (-3.4, 16.8, 2.65), ac if t >= 2 else tr)
    if t >= 2: gem(ar, (-8.9, 13.1, 0), 0.8, S.get('gem', ac))
    sh = ar.g('pauldron', (-6, 24, 0)); st = S.get('shoulder', 'round')
    sh.box((-9.2 - 0.2 * t, 21.0, -3.0 - 0.1 * t), (-3.4, 24.6 + 0.1 * t, 3.0 + 0.1 * t), b)
    sh.box((-9.4 - 0.2 * t, 20.4, -3.1 - 0.1 * t), (-3.6, 21.2, 3.1 + 0.1 * t), tr)
    if st == 'spikes':
        for k in range(1 + t): sh.cbox((-8.0 + k * 1.3, 25.6 + 0.4 * (k % 2), 0), (0.7, 2.0 + 0.3 * t, 0.7), S.get('spike', tr), rot=(0, 0, 25 - k * 15))
    elif st == 'feathers':
        for k in range(2 + t // 2): sh.cbox((-9.6 - k * 0.3, 22.8 - k * 1.1, 0), (1.5, 0.7, 6.0 - k), S.get('feather', 'fea:FFFFFF'), rot=(0, 0, -25 - k * 10))
    elif st == 'crystals':
        for k in range(1 + t): sh.cbox((-8.4 + k * 1.2, 25.4, -1.6 + (k % 3) * 1.6), (0.9, 2.2 + 0.4 * (k % 2), 0.9), S.get('crys', ac), rot=(15, 45, 20 - k * 12))
    elif st == 'plates':
        for k in range(t + 1): sh.box((-9.8 - 0.2 * k, 20.0 - k * 1.2, -3.2), (-6.5, 20.8 - k * 1.2, 3.2), tr)
    elif st == 'leaf':
        for k in range(2 + t): sh.cbox((-7.0 + k * 0.8, 25.0, -2 + k * 1.2), (1.6, 2.2, 0.1), 'leaf:4AA03A', rot=(0, k * 40, 20 - k * 10))
    elif st == 'fins':
        sh.cbox((-8.4, 25.6, 0), (0.4, 2.4 + t * 0.4, 4.6), S.get('fin', ac), rot=(0, 0, 25))
    for e in S.get('ax', []): e(ar, t, S)
    return ar, mirror_x(ar, 'right_arm', 'left_arm')

def legs(t, S):
    b, tr, ac = S['base'], S['trim'], S['acc']
    lr = G('right_leg', (-1.9, 12, 0))
    lr.box((-4.4, 3.5, -2.5), (0.4, 12.2, 2.5), b)
    lr.box((-4.6, 0.0, -3.0 - 0.1 * t), (0.6, 3.6, 2.6), S.get('boot', tr))
    if t >= 1: lr.box((-4.6, 7.0, -2.75), (0.6, 8.0, 2.7), tr)
    lr.cbox((-2.0, 9.6, -2.65), (2.2, 2.0, 0.3), ac if t >= 1 else tr, rot=(0, 0, 45))
    if t >= 2: gem(lr, (-2.0, 9.6, -2.95), 0.7, S.get('gem', ac))
    if t >= 3:
        lr.cbox((-4.7, 5.8, 0), (0.4, 2.6, 0.6), tr, rot=(0, 0, 20))
        lr.box((-4.7, 3.4, -3.2), (0.7, 4.0, 2.7), ac)
    for e in S.get('lx', []): e(lr, t, S)
    return lr, mirror_x(lr, 'right_leg', 'left_leg')

# ------------------------------------------------------------------ extras temáticos
def horns(mat, tip, n=5, up=1.1):
    def f(h, t, S):
        for sx in (-1, 1):
            g = h.g('horn', (sx * 4, 31, 0))
            for k in range(n): g.cbox((sx * (4.6 + k * 0.9), 31.6 + k * up - k * k * 0.08, -0.5 + k * 0.6), (1.5 - k * 0.2, 1.4, 1.5 - k * 0.2), mat if k < n - 1 else tip, rot=(-20, 0, -sx * 30))
    return f
def crest(mat, n=5):
    def f(h, t, S):
        for k in range(n): h.cbox((0, 33.0 - k * 1.1, -2.0 + k * 1.5), (0.6, 1.6, 1.2), mat, rot=(30, 0, 0))
    return f
def plume(mat):
    def f(h, t, S):
        g = h.g('plume_sway', (0, 32.6, 0))
        for k in range(4 + t): g.cbox((0, 33.4 + math.sin(k * 0.6) * 1.2, -2.5 + k * 1.1), (0.7, 1.6, 1.2), mat, rot=(20 + k * 6, 0, 0))
    return f
def wings_head(mat):
    def f(h, t, S):
        for sx, nm in ((-1, 'crestr_flapr'), (1, 'crestl_flapl')):
            g = h.g(nm, (sx * 4.6, 30.0, 1.0))
            for k in range(3 + t // 2): g.cbox((sx * (5.6 + k * 0.7), 30.8 + k * 0.9, 1.2 + k * 0.3), (2.6 - k * 0.2, 0.7, 1.0), mat, rot=(0, 0, sx * (25 + k * 12)))
    return f
def halo_h(mat='e:FFE680'):
    def f(h, t, S):
        g = h.g('halo_spin_bob', (0, 35.0, 0)); ring(g, (0, 35.0, 0), 3.2, 14, 0.5, 0.6, mat)
    return f
def ears(mat, inner):
    def f(h, t, S):
        for sx in (-1, 1): h.cbox((sx * 3.0, 33.6, 0.5), (1.8, 2.4, 0.6), mat, rot=(0, 0, -sx * 15)); h.cbox((sx * 3.0, 33.5, 0.15), (1.0, 1.6, 0.1), inner, rot=(0, 0, -sx * 15))
    return f
def kabuto(mat, front):
    def f(h, t, S):
        for sx in (-1, 1): h.cbox((sx * 2.4, 33.4, -4.6), (0.6, 4.0, 0.3), front, rot=(0, 0, -sx * 28))
        h.box((-6.2, 25.8, -3.5), (6.2, 27.0, 5.4), mat, origin=(0, 27, 0), rot=(-8, 0, 0))
        h.cbox((0, 31.8, -4.9), (1.6, 1.6, 0.3), front, rot=(0, 0, 45))
    return f
def fins(mat):
    def f(h, t, S):
        for k in range(4): h.cbox((0, 33.2, -2.5 + k * 1.6), (0.3, 1.6 + (2 - abs(k - 1.5)) * 0.7, 1.4), mat)
        for sx in (-1, 1): h.cbox((sx * 4.9, 29.0, 1.0), (0.3, 2.0, 2.8), mat, rot=(0, 0, sx * 15))
    return f
def antlers_h(mat):
    def f(h, t, S):
        for sx in (-1, 1):
            g = h.g('antler', (sx * 3, 32, 0))
            g.cbox((sx * 3.4, 34.0, 0), (0.6, 3.2, 0.6), mat, rot=(0, 0, -sx * 20)); g.cbox((sx * 4.8, 35.4, 0), (2.2, 0.5, 0.5), mat, rot=(0, 0, sx * 20))
            g.cbox((sx * 4.0, 36.6, 0), (0.5, 1.8, 0.5), mat); g.cbox((sx * 5.6, 36.2, 0), (0.5, 1.6, 0.5), mat, rot=(0, 0, -sx * 15))
            g.cbox((sx * 3.2, 35.0, 0.3), (1.2, 1.4, 0.1), 'leaf:5AB040', rot=(0, 0, sx * 30))
    return f
def flames_h(mat='flame:FFF6A0:FF4A1A'):
    def f(h, t, S):
        g = h.g('flicker_flames', (0, 33, 0))
        for k in range(3 + t): a = 2 * math.pi * k / (3 + t); xcard(g, (math.cos(a) * 3.2, 34.0, math.sin(a) * 3.2), 2.4, mat)
    return f
def crown_h(metal, gems):
    def f(h, t, S):
        ring(h, (0, 33.2, 0), 4.0, 14, 1.0, 0.5, metal)
        for i in range(6):
            a = 2 * math.pi * i / 6; x, z = 4.0 * math.cos(a), 4.0 * math.sin(a)
            h.cbox((x, 34.6, z), (0.9, 1.8, 0.5), metal, rot=(0, -math.degrees(a) - 90, 0)); gem(h, (x, 35.8, z), 0.7, gems[i % len(gems)])
    return f
def shards_h(mat):
    def f(h, t, S):
        for i in range(3 + t):
            a = math.pi * (0.15 + 0.7 * i / (2 + t)); h.cbox((math.cos(a) * 3.0, 33.4 + (i % 2) * 0.6, math.sin(a) * 1.8 - 0.8), (0.9, 2.4 + (i % 2), 0.9), mat, rot=(10, 45, -math.degrees(a) + 90))
    return f
def scythe_back():
    def f(b, t, S):
        g = b.g('scythe', (0, 18, 3.2), (0, 0, 35))
        g.cbox((0, 18, 3.4), (0.6, 18, 0.6), 'wood:2A2020'); g.cbox((3.2, 26.6, 3.4), (6.4, 1.6, 0.3), 'metal:C8D0E0', rot=(0, 0, -15)); g.cbox((6.2, 25.6, 3.4), (1.2, 1.2, 0.3), 'metal:C8D0E0', rot=(0, 0, 45))
    return f
def back_wings(mat):
    def f(b, t, S):
        for sx in (-1, 1):
            g = b.g('backw%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.0, 21, 3.1))
            for k in range(4): g.cbox((sx * (2.0 + k * 1.2), 21.5 - k * 0.8, 3.4), (1.2, 4.5 - k * 0.5, 0.2), mat, rot=(0, 0, sx * (30 + k * 15)))
    return f
def back_spikes(mat):
    def f(b, t, S):
        for k in range(4 + t // 2): b.cbox((0, 23.0 - k * 2.0, 3.3), (0.6, 1.3, 1.4), mat, rot=(45, 0, 0))
    return f
def coin_core():
    def f(b, t, S):
        g = b.g('spin_coin', (0, 19, -3.4)); g.cbox((0, 19, -3.4), (2.6, 2.6, 0.2), 'coin')
    return f
def orbit(mat, n=3, nm='spin_orbit'):
    def f(b, t, S):
        g = b.g(nm, (0, 19, 0))
        for k in range(n): a = 2 * math.pi * k / n; gem(g, (math.cos(a) * 5.6, 19 + 0.6 * (k % 2), math.sin(a) * 3.6), 0.8, mat)
    return f
def gauntlet_flame(mat='flame:FFF6A0:FF4A1A'):
    def f(ar, t, S):
        g = ar.g('flicker_fist', (-6, 11, 0)); xcard(g, (-6, 11.0, 0), 2.0, mat)
    return f
def arm_blade(mat):
    def f(ar, t, S):
        ar.cbox((-8.9, 15.0, 0), (0.3, 6.0, 1.0), mat, rot=(0, 0, -6)); ar.cbox((-8.9, 11.6, 0), (0.3, 1.2, 0.7), mat, rot=(0, 0, 45))
    return f
def knee_spike(mat):
    def f(lr, t, S):
        lr.cbox((-2.0, 8.4, -3.2), (0.7, 1.8, 0.7), mat, rot=(-40, 0, 0))
    return f
def ankle_wing(mat):
    def f(lr, t, S):
        g = lr.g('ankle_flapr', (-4.6, 2.5, 0))
        for k in range(3): g.cbox((-5.4 - k * 0.5, 2.8 + k * 0.6, 0.8 + k * 0.3), (1.6, 0.5, 0.8), mat, rot=(0, 0, -20 - k * 15))
    return f
def drips(mat):
    def f(b, t, S):
        for k in range(4): b.cbox((-3 + 2 * k, 12.0 - (k % 2) * 0.6, -2.7), (0.6, 1.2 + (k % 2), 0.2), mat)
    return f

# ================================================================== SETS
def armor(key, glow, **S):
    for part, fn in (('head', lambda t: [helmet(t, S)]), ('chest', lambda t: [chest(t, S)]), ('arm', lambda t: list(arms(t, S))), ('leg', lambda t: list(legs(t, S)))):
        id = 'armor_%s_%s' % (key, part)
        add('body', id, glow, (lambda id=id, fn=fn: fn(tier(id))))

IRON = 'metal:C8CED8'; GOLD = 'metal:E8B530'; DARK = 'pmetal:2A2A34'
armor('iron_guard', 'GOLD', base=IRON, trim='metal:8A92A0', acc='flat:1A1A20', helm='tslot', shoulder='round', belt='leather:5A3A20')
armor('leather_ranger', 'GOLD', base='leather:8A5A30', trim='leather:5A3A1A', acc='metal:B8A070', helm='hood', shoulder='round', boot='leather:4A2A10', hx=[plume('fea:4A8A3A')])
armor('copper', 'GOLD', base='metal:D07A4A', trim='metal:5AB0A0', acc='flat:2A1A10', helm='tslot', shoulder='plates')
armor('bamboo', 'GOLD', base='straw:8AB040', trim='wood:5A7A2A', acc='flat:20301A', helm='open', shoulder='leaf', hx=[ears('straw:8AB040', 'straw:6A9030')])
armor('samurai', 'GOLD', base='cloth:A01818', trim='metal:2A2A2A', acc='flat:0A0A0A', helm='closed', shoulder='plates', hx=[kabuto('pmetal:2A2A2A', GOLD)])
armor('frost', 'PULSE', base='ice:BFEFFF', trim='metal:E8F6FF', acc='e:7AE8FF', gem='gem:7AF0FF', helm='visor', shoulder='crystals', crys='crys:BFEFFF', hx=[shards_h('crys:BFEFFF')])
armor('druid', 'GOLD', base='wood:6A4A2A', trim='leaf:4AA03A', acc='e:9AFF6A', helm='hood', shoulder='leaf', hx=[antlers_h('wood:8A6A40')], lx=[knee_spike('wood:5A3A20')])
armor('shadow', 'PULSE', base='pmetal:1E1A26', trim='pmetal:3A2A4A', acc='e:B060FF', gem='gem:B25CFF', helm='hood', shoulder='spikes', spike='pmetal:3A2A4A', ax=[arm_blade('metal:6A5A80')])
armor('ocean_knight', 'PULSE', base='scale:2A8AB0:0A3A5A', trim='metal:6AD0C0', acc='e:5AF0FF', gem='gem:3AE0E0', helm='visor', shoulder='fins', fin='mem:3AC0D0', hx=[fins('mem:3AC0D0')])
armor('rose_knight', 'GOLD', base='metal:F0C0D0', trim='metal:D04A70', acc='petal:FF5A8A:C01A4A', gem='gem:FF4A7A', helm='closed', shoulder='round', hx=[plume('petal:FF5A8A:C01A4A')], cx=[orbit('petal:FF8AB0:C01A4A', 4, 'spin_petals')])
armor('emerald', 'PULSE', base='metal:2EA060', trim=GOLD, acc='e:5AFF9A', gem='gem:2EE07A', helm='visor', shoulder='crystals', crys='crys:2EE07A')
armor('amethyst', 'PULSE', base='crys:8A4AD0', trim='metal:C8A040', acc='e:D090FF', gem='gem:B25CFF', helm='closed', shoulder='crystals', crys='crys:B25CFF', hx=[shards_h('crys:B25CFF')])
armor('royal', 'GOLD', base=GOLD, trim='cloth:A01830', acc='gem:3A6AFF', gem='gem:FF2E4C', helm='closed', shoulder='round', hx=[crown_h(GOLD, ('gem:FF2E4C', 'gem:3A6AFF'))], cx=[drips('fur:F4F0E8')])
armor('mecha', 'PULSE', base='metal:B8C0CC', trim='pmetal:3A4048', acc='e:3AD8FF', gem='gem:3AD8FF', helm='visor', shoulder='plates', hx=[crest('pmetal:3A4048', 4)], cx=[orbit('gear:B8C0CC', 2, 'spin_gears')], ax=[arm_blade('e:3AD8FF')])
armor('angel', 'RAINBOW', base='metal:F4F4FA', trim=GOLD, acc='e:FFF0A0', gem='gem:FFE680', helm='closed', shoulder='feathers', feather='fea:FFFFFF', hx=[wings_head('fea:FFFFFF'), halo_h()], cx=[back_wings('fea:FFFFFF')], lx=[ankle_wing('fea:FFFFFF')])
armor('magma', 'FLICKER', base='lava:FF7A1A', trim='rock:3A2A28', acc='e:FF8A2A', gem='gem:FF6A1A', helm='visor', shoulder='spikes', spike='rock:2A1A18', hx=[flames_h()], ax=[gauntlet_flame()])
armor('sculk', 'PULSE', base='sculk:3AF0F0', trim='pmetal:0E2A30', acc='e:3AF0F0', gem='gem:3AF0F0', helm='closed', shoulder='spikes', spike='bone', hx=[horns('bone', 'e:3AF0F0', 4)])
armor('cyber_neon', 'PULSE', base='neon:1A1E2A:FF3AD8', trim='pmetal:101018', acc='e:FF3AD8', gem='gem:3AD8FF', helm='visor', shoulder='plates', ax=[arm_blade('e:3AD8FF')], lx=[knee_spike('e:FF3AD8')])
armor('ninja', 'GOLD', base='cloth:1A1A22', trim='cloth:A01818', acc='metal:C8D0E0', gem='gem:FF2E4C', helm='mask', shoulder='round', cx=[scythe_back()] if False else [], ax=[arm_blade('metal:C8D0E0')])
armor('dragon', 'FLICKER', base='scale:C0283A:5A0C14', trim=GOLD, acc='e:FFB020', gem='gem:FF2E4C', helm='closed', shoulder='spikes', spike='pmetal:1A1414', hx=[horns('pmetal:1A1414', 'gem:FF2E4C'), crest('scale:C0283A:5A0C14')], cx=[back_spikes('pmetal:1A1414')], lx=[knee_spike('pmetal:1A1414')])
armor('void', 'PULSE', base='stars:140A2A:B060FF', trim='pmetal:2A1A40', acc='e:B060FF', gem='gem:B25CFF', helm='visor', shoulder='crystals', crys='crys:B25CFF', hx=[halo_h('e:B060FF')], cx=[orbit('crys:B25CFF', 3)])
armor('sovereign', 'GOLD', base='metal:F0F0F6', trim=GOLD, acc='e:FFE680', gem='gem:3A6AFF', helm='closed', shoulder='plates', hx=[crown_h(GOLD, ('gem:3A6AFF', 'gem:FF2E4C', 'gem:2EE07A'))], cx=[orbit('gem:FFE680', 3)])
armor('arcane', 'PULSE', base='cloth:2A1A6A', trim=GOLD, acc='e:5AD8FF', gem='gem:5AD8FF', helm='hood', shoulder='round', hx=[halo_h('e:5AD8FF')], cx=[orbit('rune:2A1A6A:5AD8FF', 4, 'spin_runes')])
armor('blood_moon', 'PULSE', base='pmetal:5A0A14', trim='pmetal:1A0A0E', acc='e:FF2A3A', gem='gem:FF2E4C', helm='closed', shoulder='spikes', spike='pmetal:1A0A0E', hx=[horns('pmetal:1A0A0E', 'e:FF2A3A', 4), halo_h('e:FF3A3A')], cx=[drips('drop:FF2030')])
armor('thunder', 'FLICKER', base='metal:3A4058', trim='metal:E8D040', acc='e:FFF27A', gem='gem:FFE040', helm='visor', shoulder='plates', hx=[wings_head('metal:E8D040')], cx=[orbit('bolt2:FFF27A', 3, 'spin_bolts_flicker')], lx=[ankle_wing('metal:E8D040')])
armor('netherite_lord', 'GOLD', base='metal:4A4446', trim=GOLD, acc='e:FFB020', gem='gem:FFC83A', helm='tslot', shoulder='spikes', spike=GOLD, hx=[crown_h('metal:4A4446', ('gem:FFC83A',))], cx=[back_spikes(GOLD)])
armor('inferno', 'FLICKER', base='lava:FFB020', trim='pmetal:2A0A08', acc='e:FF6A1A', gem='gem:FF6A1A', helm='visor', shoulder='spikes', spike='pmetal:1A0A08', hx=[horns('pmetal:2A0A08', 'e:FF8A2A'), flames_h()], cx=[back_spikes('flame:FFF6A0:FF4A1A')], ax=[gauntlet_flame()], lx=[knee_spike('pmetal:1A0A08')])
armor('coin', 'GOLD', base=GOLD, trim='metal:FFF0A0', acc='coin', gem='gem:FFC83A', helm='closed', shoulder='round', hx=[crown_h(GOLD, ('coin',))], cx=[coin_core(), orbit('coin', 4, 'spin_coins')], lx=[ankle_wing('metal:FFF0A0')])
armor('ice_dragon', 'PULSE', base='scale:BFEFFF:5A9AD0', trim='metal:E8F6FF', acc='e:7AE8FF', gem='gem:7AF0FF', helm='closed', shoulder='crystals', crys='crys:BFEFFF', hx=[horns('ice:DFF8FF', 'crys:7AF0FF'), crest('crys:BFEFFF')], cx=[back_spikes('crys:BFEFFF')], lx=[knee_spike('crys:BFEFFF')])
armor('soul_reaper', 'FLICKER', base='cloth:1A1E26', trim='pmetal:3A4A50', acc='e:5AD8FF', gem='gem:5AD8FF', helm='hood', shoulder='spikes', spike='bone', hx=[flames_h('flame:CFFFFF:2AA8FF')], cx=[scythe_back(), orbit('ink:5AD8FF', 3, 'spin_souls')], ax=[gauntlet_flame('flame:CFFFFF:2AA8FF')])
armor('golden_pharaoh', 'GOLD', base='metal:F0D060', trim='metal:2A5AC0', acc='gem:2A5AC0', gem='gem:2EE07A', helm='pharaoh', shoulder='plates', cx=[orbit('gem:2A5AC0', 3)], lx=[ankle_wing(GOLD)])
