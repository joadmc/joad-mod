"""Auras y hechizos Común a Mítica como proyectos de Blockbench (grupo raíz 'root', alrededor del jugador).
Las piezas se animan con las palabras del nombre del grupo: spin, spinr, bob, pulse, flicker, riseN, fallN."""
import math
from bb2 import G, ring, vring, gem, card, xcard, sphere, cloud, bolt, sword, star3, rays
from common import add, tier
from serpent import serpent as dragon_serpent

def ROOT(): return G('root', (0, 24, 0))
def fx(id, glow):
    def deco(fn):
        def build():
            t = tier(id); r = ROOT(); fn(r, t); return [r]
        add('body', id, glow, build); return fn
    return deco

# ------------------------------------------------ piezas
def base_ring(r, mat, rad=7.0, y=0.3, nm='base_spin_slow', n=22, w=0.25, th=0.6):
    g = r.g(nm, (0, y, 0)); ring(g, (0, y, 0), rad, n, w, th, mat); return g
def risers(r, mat, n, rad=6.5, size=1.2, mode='rise', y0=0, y1=28, x=False, sway=False, _k=1.35):
    for i in range(n):
        a = 2 * math.pi * i / n + i * 0.37; rr = rad * (0.75 + 0.25 * ((i * 7) % 5) / 4); x0, z0 = rr * math.cos(a), rr * math.sin(a)
        y = y0 + (y1 - y0) * ((i * 0.618) % 1)
        g = r.g('%s%d_p%s' % (mode, i, '_sway' if sway else ''), (x0, y, z0))
        (xcard if x else card)(g, (x0, y, z0), size * _k, mat, rot=(0, -math.degrees(a) - 90, 0) if not x else (0, 0, 0))
def orbit(r, fn, n, rad, y, nm='spin', tilt=(0, 0, 0)):
    g = r.g('orbit_' + nm, (0, y, 0), tilt)
    for i in range(n): a = 2 * math.pi * i / n; fn(g, (rad * math.cos(a), y, rad * math.sin(a)), a, i)
    return g
def helix(r, mat, n, rad, y0, y1, turns=2.0, size=1.0, nm='spin', strands=2, xc=False):
    g = r.g('helix_' + nm, (0, (y0 + y1) / 2, 0))
    for s in range(strands):
        for i in range(n):
            f = i / n; a = 2 * math.pi * (f * turns + s / strands); y = y0 + (y1 - y0) * f
            (xcard if xc else card)(g, (rad * math.cos(a), y, rad * math.sin(a)), size, mat if isinstance(mat, str) else mat[s % len(mat)], rot=(0, -math.degrees(a), 0) if not xc else (0, 0, 0))
    return g
def pillars(r, mat, n, rad, h, size=2.4, nm='flicker'):
    g = r.g('pillars_' + nm, (0, 0, 0))
    for i in range(n):
        a = 2 * math.pi * i / n; x, z = rad * math.cos(a), rad * math.sin(a)
        for k in range(int(h / (size * 0.8))): xcard(g, (x, size / 2 + k * size * 0.8, z), size * (1 - k * 0.12), mat)
    return g
def tier_bonus(r, t, spark, top=36.0):
    if t >= 2: base_ring(r, spark if spark.startswith('e:') else 'e:FFF0C0', 7.5, 0.25, 'tb_spinr_slow', 24, 0.15, 0.4)
    if t >= 3: risers(r, spark if not spark.startswith('e:') else 'star:FFF6C0', 4 + 2 * t, 8.5, 0.8, 'rise')
    if t >= 4:
        g = r.g('crown_spin_slow_bob', (0, top, 0)); ring(g, (0, top, 0), 3.0, 14, 0.35, 0.5, spark if spark.startswith('e:') else 'e:FFFFFF')

def aura(id, glow, spark='star:FFF6C0', top=36.0):
    def deco(fn):
        def build():
            t = tier(id); r = ROOT(); fn(r, t); tier_bonus(r, t, spark, top); return [r]
        add('body', id, glow, build); return fn
    return deco
spell = aura

# =========================================================== AURAS
@aura('aura_halo', 'GOLD')
def _(r, t): g = r.g('halo_spin_bob', (0, 34.5, 0)); ring(g, (0, 34.5, 0), 3.2, 14, 0.5, 0.6, 'e:FFE680'); risers(r, 'glow:FFF0A0', 6, 5.5, 0.4)
@aura('aura_stars', 'GOLD')
def _(r, t): risers(r, 'star:FFF6A0', 10, 6.5, 1.2); base_ring(r, 'e:FFF0A0', 6.5)
@aura('aura_hearts', 'PULSE')
def _(r, t): risers(r, 'heart:FF4A7A', 10, 6.0, 1.4)
@aura('aura_bubbles', 'GOLD')
def _(r, t): risers(r, 'bubble:9AE0FF', 12, 6.0, 1.1)
@aura('aura_sea_bubbles', 'PULSE')
def _(r, t): risers(r, 'bubble:3AC8E0', 14, 6.5, 1.0); base_ring(r, 'water:2A8AC0', 7.0, 0.3, 'base_spin', 22, 0.3, 0.8)
@aura('aura_flowers', 'GOLD')
def _(r, t):
    g = r.g('ring_spin_slow', (0, 0.4, 0))
    for i in range(12): a = 2 * math.pi * i / 12; g.cbox((6.5 * math.cos(a), 0.9, 6.5 * math.sin(a)), (1.6, 1.6, 0.1), ('flower:FF9AC0', 'flower:FFE040', 'flower:B09AFF')[i % 3], rot=(0, -math.degrees(a) - 90, 0)); g.cbox((6.5 * math.cos(a), 0.3, 6.5 * math.sin(a)), (1.4, 0.3, 1.4), 'leaf:4AA03A', rot=(0, 45, 0))
    risers(r, 'petal:FFC0DC:FF7AB0', 6, 6.0, 0.9)
@aura('aura_petals', 'GOLD')
def _(r, t): risers(r, 'petal:FFC0DC:FF7AB0', 14, 6.5, 1.0, 'fall', sway=True)
@aura('aura_leaves', 'GOLD')
def _(r, t): risers(r, 'leaf:5AB040', 14, 6.5, 1.2, 'fall', sway=True)
@aura('aura_fireflies', 'FLICKER', 'glow:FFF07A')
def _(r, t):
    for i in range(12):
        a = i * 2.4; g = r.g('ff%d_bob_flicker' % i, (6 * math.cos(a), 4 + (i * 2.3) % 22, 6 * math.sin(a))); g.cbox((6 * math.cos(a), 4 + (i * 2.3) % 22, 6 * math.sin(a)), (0.5, 0.5, 0.5), 'glow:FFF07A')
@aura('aura_glow_bugs', 'FLICKER', 'glow:7AFFC0')
def _(r, t):
    for i in range(14):
        a = i * 2.1; g = r.g('gb%d_bob_flicker' % i, (5.5 * math.cos(a), 2 + (i * 1.9) % 26, 5.5 * math.sin(a))); g.cbox((5.5 * math.cos(a), 2 + (i * 1.9) % 26, 5.5 * math.sin(a)), (0.5, 0.5, 0.5), ('glow:7AFFC0', 'glow:7AC8FF')[i % 2])
@aura('aura_rune_circle', 'PULSE', 'e:5AD8FF')
def _(r, t):
    g = base_ring(r, 'e:5AD8FF', 7.0, 0.2, 'circle_spin_slow', 26, 0.3, 0.5); ring(g, (0, 0.2, 0), 5.2, 20, 0.2, 0.3, 'e:5AD8FF')
    for i in range(8): a = 2 * math.pi * i / 8; g.cbox((6.1 * math.cos(a), 0.25, 6.1 * math.sin(a)), (1.4, 0.2, 1.4), 'rune:1A2A6A:5AD8FF', rot=(0, -math.degrees(a), 0))
@aura('aura_sakura', 'GOLD')
def _(r, t): risers(r, 'petal:FFC0DC:FF7AB0', 16, 7.0, 1.0, 'fall', sway=True); base_ring(r, 'e:FFB0D0', 7.0)
@aura('aura_snow', 'PULSE', 'flake:FFFFFF')
def _(r, t): risers(r, 'flake:FFFFFF', 16, 7.0, 1.0, 'fall')
@aura('aura_toxic', 'PULSE', 'e:9AFF3A')
def _(r, t): risers(r, 'bubble:9AFF3A', 12, 6.0, 1.0); base_ring(r, 'slime:5AC020', 6.5, 0.2, 'base_pulse', 22, 0.3, 1.0)
@aura('aura_flame_pillars', 'FLICKER', 'e:FFA040')
def _(r, t): pillars(r, 'flame:FFF6A0:FF4A1A', 4, 7.0, 10.0, 2.6); risers(r, 'glow:FFA040', 8, 6.5, 0.5)
@aura('aura_frost_ring', 'PULSE', 'e:7AE8FF')
def _(r, t):
    g = base_ring(r, 'ice:BFEFFF', 7.0, 0.5, 'ring_spin_slow', 22, 0.8, 0.8)
    for i in range(10): a = 2 * math.pi * i / 10; g.cbox((7.0 * math.cos(a), 1.6, 7.0 * math.sin(a)), (0.8, 2.6 + (i % 2), 0.8), 'crys:BFEFFF', rot=(0, 45, 10))
@aura('aura_music', 'PULSE', 'note:FFFFFF')
def _(r, t): risers(r, 'note:FF7AE0', 6, 6.0, 1.4, sway=True); risers(r, 'note:7AE0FF', 6, 7.0, 1.2, sway=True)
@aura('aura_rain_cloud', 'PULSE', 'drop:9AD8FF')
def _(r, t):
    c = r.g('cloud_bob', (0, 38, 0)); cloud(c, (0, 38, 0), 3.4, 'cloud:9AA0B0'); cloud(c, (2.4, 38.4, 1), 2.4, 'cloud:B0B8C8')
    for i in range(10): x = -3 + 6 * ((i * 0.618) % 1); z = -2 + 4 * ((i * 0.37) % 1); g = r.g('fall%d_drop' % i, (x, 30, z)); card(g, (x, 30 - (i * 3.1) % 14, z), 0.8, 'drop:7AC8FF')
@aura('aura_crystals', 'PULSE', 'e:D090FF')
def _(r, t): orbit(r, lambda g, c, a, i: g.cbox(c, (1.2, 3.0, 1.2), ('crys:B25CFF', 'crys:7AF0FF')[i % 2], rot=(0, 45, 0)), 6, 7.5, 14, 'spin_slow')
@aura('aura_rings', 'PULSE', 'e:7AD8FF')
def _(r, t):
    for k, (y, tilt) in enumerate(((6, (10, 0, 0)), (14, (-10, 0, 8)), (22, (0, 0, -10)))):
        g = r.g('r%d_%s' % (k, 'spin' if k % 2 == 0 else 'spinr'), (0, y, 0), tilt); ring(g, (0, y, 0), 7.0, 24, 0.3, 0.4, ('e:7AD8FF', 'e:D07AFF', 'e:FFFFFF')[k])
@aura('aura_thunder', 'FLICKER', 'bolt2:FFF27A')
def _(r, t):
    g = r.g('bolts_flicker', (0, 12, 0))
    for i in range(5): a = 2 * math.pi * i / 5; card(g, (7 * math.cos(a), 8 + (i % 3) * 7, 7 * math.sin(a)), 3.2, 'bolt2:FFF27A', rot=(0, -math.degrees(a) - 90, 0))
    base_ring(r, 'e:FFF27A', 7.0)
@aura('aura_data', 'PULSE', 'e:3AFF8A')
def _(r, t):
    for i in range(16):
        a = 2 * math.pi * i / 16; x, z = 6.5 * math.cos(a), 6.5 * math.sin(a); g = r.g('fall%d_code' % i, (x, 14, z))
        g.cbox((x, 4 + (i * 1.7) % 24, z), (0.4, 2.4 + (i % 3), 0.1), 'e:3AFF8A', rot=(0, -math.degrees(a) - 90, 0))
@aura('aura_soul', 'FLICKER', 'ink:5AD8FF')
def _(r, t): risers(r, 'flame:CFFFFF:2AA8FF', 10, 6.0, 1.6, x=True); base_ring(r, 'e:5AD8FF', 6.5)
@aura('aura_crystal_ring', 'PULSE', 'e:7AF0FF')
def _(r, t):
    g = orbit(r, lambda g, c, a, i: (g.cbox(c, (1.0, 2.6, 1.0), 'crys:7AF0FF', rot=(0, 45, 0)), gem(g, (c[0], c[1] + 2.2, c[2]), 0.6, 'gem:FFFFFF')), 8, 7.0, 3.0, 'spin')
    ring(g, (0, 1.4, 0), 7.0, 24, 0.2, 0.3, 'e:7AF0FF')
@aura('aura_helix', 'RAINBOW', 'star:FFFFFF')
def _(r, t): helix(r, ('glow:FF7AE0', 'glow:7AD8FF'), 14, 6.0, 0, 30, 2.0, 0.9)
@aura('aura_toxic_ring', 'PULSE', 'bubble:9AFF3A')
def _(r, t):
    base_ring(r, 'slime:5AC020', 7.0, 0.4, 'ring_spin', 22, 0.6, 1.0); risers(r, 'bubble:9AFF3A', 10, 7.0, 1.0)
    for i in range(6): a = 2 * math.pi * i / 6; g = r.g('fall%d_drip' % i, (7 * math.cos(a), 6, 7 * math.sin(a))); card(g, (7 * math.cos(a), 6, 7 * math.sin(a)), 0.9, 'drop:9AFF3A')
@aura('aura_angel_halo', 'RAINBOW', 'e:FFF6C0')
def _(r, t):
    g = r.g('halo_spin_bob', (0, 35, 0)); ring(g, (0, 35, 0), 3.4, 14, 0.6, 0.8, 'e:FFF6C0'); ring(g, (0, 35, 0), 2.6, 12, 0.3, 0.3, 'e:FFFFFF')
    risers(r, 'fea:FFFFFF', 10, 7.0, 1.6, 'fall', sway=True)
@aura('aura_frost', 'PULSE', 'flake:FFFFFF')
def _(r, t):
    risers(r, 'flake:E0FFFF', 14, 7.5, 1.2, 'fall'); base_ring(r, 'ice:BFEFFF', 7.0, 0.4, 'ice_spin_slow', 22, 0.6, 1.2)
    for i in range(6): a = 2 * math.pi * i / 6; r.cbox((8 * math.cos(a), 1.6, 8 * math.sin(a)), (1.0, 3.2, 1.0), 'crys:BFEFFF', rot=(0, 45, 15))
RED = dict(scale='dscale:B8242E:2A0408:FF9A50', dark='dscale:6A0E14:140204:C04A30', belly='scale:E8B060:8A5A20', horn='horn:2A1814',
           tip='horn:E8D8B0', eye='e:FFD34A', pupil='flat:0A0A0A', tooth='metal:F4ECD8', mouth='flat:5A0E16', fin='dmem:5A0C14:C0303A:FF7A3A',
           whisker='e:FFB040')
EMBER = dict(RED, scale='dscale:2A2024:0A0608:FF6A1A', dark='dscale:140E10:050304:FF4A0A', belly='lava:FF7A1A', horn='horn:1A1012',
             tip='horn:FFB04A', eye='e:FF5A1A', fin='dmem:2A0A06:FF5A1A:FFB040', whisker='e:FF7A1A')
@aura('aura_dragon', 'FLICKER', 'glow:FF8A2A')
def _(r, t):
    # Dos dragones (rojo y de brasas) que se persiguen en espiral alrededor del jugador
    dragon_serpent(r, 'd1', RED, R=8.6, y_head=31, y_tail=5, turns=1.15, n=30, S=2.5, a0=0.0, tail_flame='flame:FFF6A0:FF4A1A')
    dragon_serpent(r, 'd2', EMBER, R=8.6, y_head=31, y_tail=5, turns=1.15, n=30, S=2.5, a0=math.pi, tail_flame='flame:FFE080:FF5A1A')
    risers(r, 'glow:FFA040', 10, 7.0, 0.5)
    base_ring(r, 'lava:FF7A1A', 7.5, 0.3, 'base_spinr_slow', 24, 0.3, 0.9)
@aura('aura_galaxy', 'RAINBOW', 'star:FFFFFF')
def _(r, t):
    g = r.g('disc_spin_slow', (0, 2, 0), (8, 0, 0)); ring(g, (0, 2, 0), 7.5, 26, 0.3, 1.4, 'stars:2A1A5A:FF6AD8'); ring(g, (0, 2, 0), 9.0, 28, 0.2, 0.8, 'stars:1A0A3A:6AD8FF')
    risers(r, 'star:FFFFFF', 10, 8.0, 0.9); orbit(r, lambda g, c, a, i: sphere(g, c, 0.9, ('planet:3A6AFF:2EE07A', 'planet:FF8A3A:FFE060')[i % 2]), 2, 9.5, 18, 'spinr_slow')
@aura('aura_swords', 'GOLD', 'e:FFF0A0')
def _(r, t): orbit(r, lambda g, c, a, i: sword(g, c, 6.0, 'metal:D6DCE8', 'metal:E8B530', 'leather:5A3A1A'), 6, 7.0, 14, 'spin_slow')
@aura('aura_coins', 'GOLD', 'coin')
def _(r, t):
    orbit(r, lambda g, c, a, i: g.cbox(c, (2.0, 2.0, 0.25), 'coin', rot=(0, -math.degrees(a), 0)), 8, 7.0, 14, 'spin'); risers(r, 'coin', 8, 6.0, 1.2, 'fall')
@aura('aura_soul_pillars', 'FLICKER', 'ink:5AD8FF')
def _(r, t): pillars(r, 'flame:CFFFFF:2AA8FF', 4, 7.0, 14.0, 2.8); base_ring(r, 'e:5AD8FF', 7.0); risers(r, 'ink:5AD8FF', 8, 6.0, 0.8)
@aura('aura_ender_ring', 'PULSE', 'ink:B060FF')
def _(r, t):
    g = base_ring(r, 'pmetal:1A1424', 7.0, 0.4, 'ring_spin_slow', 22, 0.6, 1.0)
    for i in range(8): a = 2 * math.pi * i / 8; g.cbox((7 * math.cos(a), 1.2, 7 * math.sin(a)), (1.4, 0.9, 0.1), 'eye:3AE08A', rot=(0, -math.degrees(a) - 90, 0))
    risers(r, 'ink:B060FF', 12, 6.5, 0.8)
@aura('aura_dragon_ring', 'FLICKER', 'glow:FF8A2A')
def _(r, t):
    # Un dragón de fuego da vueltas a ras del suelo, casi mordiéndose la cola, entre columnas de fuego
    dragon_serpent(r, 'dr', RED, R=8.2, y_head=3.2, y_tail=1.6, turns=0.9, n=30, S=2.3, a0=0.0, tail_flame='flame:FFF6A0:FF4A1A', legs=(0.15, 0.55))
    pillars(r, 'flame:FFF6A0:FF4A1A', 6, 10.0, 4.0, 2.0)
    risers(r, 'flame:FFE080:FF5A1A', 8, 9.0, 0.9, x=True)
@aura('aura_aurora', 'RAINBOW', 'e:7AFFC0')
def _(r, t):
    for k, (y, mat) in enumerate(((10, 'e:3AFFB0'), (18, 'e:9A4AFF'), (26, 'e:3AD8FF'))):
        g = r.g('band%d_%s' % (k, 'spin_slow' if k % 2 else 'spinr_slow'), (0, y, 0), (6 * k - 6, 0, 4))
        for i in range(18): a = 2 * math.pi * i / 18; g.cbox((7.5 * math.cos(a), y + math.sin(a * 3) * 1.2, 7.5 * math.sin(a)), (2.6, 3.4, 0.1), mat, rot=(0, -math.degrees(a) - 90, 0))
@aura('aura_inferno', 'FLICKER', 'glow:FFA040')
def _(r, t): pillars(r, 'flame:FFF6A0:FF4A1A', 8, 7.0, 8.0, 2.6); risers(r, 'flame:FFE080:FF5A1A', 10, 6.0, 1.4, x=True); base_ring(r, 'lava:FF7A1A', 7.0, 0.3, 'base_spin', 22, 0.4, 1.4)
@aura('aura_void_rift', 'PULSE', 'star:E0C0FF')
def _(r, t):
    g = r.g('rift_spinz_slow', (0, 16, 6)); vring(g, (0, 16, 6), 6.0, 22, 1.0, 0.8, 'crys:6A2AA0'); vring(g, (0, 16, 6.2), 4.6, 18, 0.6, 0.5, 'e:B060FF')
    g.cbox((0, 16, 6.3), (7.6, 7.6, 0.2), 'stars:06040A:B060FF', rot=(0, 0, 45))
    risers(r, 'star:E0C0FF', 10, 7.5, 0.9); orbit(r, lambda g, c, a, i: g.cbox(c, (1.0, 1.0, 1.0), 'crys:B25CFF', rot=(30, 30, 30)), 6, 8.0, 14, 'spinr')
@aura('aura_storm_ring', 'FLICKER', 'bolt2:FFF27A')
def _(r, t):
    g = r.g('clouds_spin_slow', (0, 2, 0))
    for i in range(8): a = 2 * math.pi * i / 8; cloud(g, (7.5 * math.cos(a), 2.0, 7.5 * math.sin(a)), 1.8, 'cloud:6A7088')
    f = r.g('bolts_flicker', (0, 8, 0))
    for i in range(4): a = 2 * math.pi * i / 4 + 0.4; card(f, (7.5 * math.cos(a), 6.5, 7.5 * math.sin(a)), 4.0, 'bolt2:FFF27A', rot=(0, -math.degrees(a) - 90, 0))
@aura('aura_gold_helix', 'GOLD', 'coin')
def _(r, t): helix(r, ('coin', 'star:FFE860'), 16, 6.5, 0, 30, 2.2, 1.3); base_ring(r, 'metal:E8B530', 7.0, 0.3, 'base_spin', 22, 0.5, 0.8)
@aura('aura_void_crystals', 'PULSE', 'star:E0C0FF')
def _(r, t):
    for k, (y, rad, nm) in enumerate(((6, 7.5, 'spin'), (16, 8.5, 'spinr'), (26, 6.5, 'spin_slow'))):
        orbit(r, lambda g, c, a, i: (g.cbox(c, (1.3, 3.2, 1.3), ('crys:B25CFF', 'crys:FF3AD8')[i % 2], rot=(0, 45, 0)), g.cbox(c, (0.6, 4.0, 0.6), 'e:FFFFFF', rot=(0, 45, 0))), 5, rad, y, nm + str(k))

# =========================================================== HECHIZOS (encima o alrededor)
Y = 40.0
def orb_spell(r, core, shell, ringm, parts=None, size=2.2, y=Y):
    b = r.g('orb_bob', (0, y, 0)); sphere(b, (0, y, 0), size, core, shell)
    g = b.g('ring_spin_fast', (0, y, 0), (20, 0, 10)); ring(g, (0, y, 0), size + 1.6, 16, 0.3, 0.5, ringm)
    if parts:
        o = b.g('parts_spinr', (0, y, 0))
        for i in range(6): a = 2 * math.pi * i / 6; card(o, (math.cos(a) * (size + 3), y + math.sin(i * 2.1), math.sin(a) * (size + 3)), 1.0, parts, rot=(0, -math.degrees(a), 0))
    return b
def falling(r, mat, n, size=1.2, rad=6.0, y0=20, y1=42, mode='fall', x=False):
    for i in range(n):
        a = i * 2.39; rr = rad * ((i * 0.37) % 1) ** 0.5; xx, zz = rr * math.cos(a), rr * math.sin(a); y = y0 + (y1 - y0) * ((i * 0.618) % 1)
        g = r.g('%s%d_s' % (mode, i), (xx, y, zz)); (xcard if x else card)(g, (xx, y, zz), size, mat)
def serpent(r, scale, belly, horn, eye, rad=7.0, y0=6, y1=34, turns=1.4, seg=16, nm='spin'):
    g = r.g('serpent_' + nm, (0, (y0 + y1) / 2, 0))
    for i in range(seg):
        f = i / seg; a = 2 * math.pi * f * turns; y = y0 + (y1 - y0) * f; s = 1.0 + 1.4 * f
        g.cbox((rad * math.cos(a), y, rad * math.sin(a)), (s, s, s * 1.5), scale, rot=(0, -math.degrees(a), 0))
        if i % 2: g.cbox((rad * math.cos(a), y - s * 0.4, rad * math.sin(a)), (s * 0.7, 0.2, s * 1.2), belly, rot=(0, -math.degrees(a), 0))
    a = 2 * math.pi * turns; hx, hz = rad * math.cos(a), rad * math.sin(a)
    g.cbox((hx, y1 + 1.0, hz), (3.0, 2.4, 3.4), scale, rot=(0, -math.degrees(a), 0)); g.cbox((hx, y1 + 0.4, hz), (2.2, 0.6, 2.8), belly, rot=(0, -math.degrees(a), 0))
    for sx in (-1, 1): g.cbox((hx + sx * 0.8 * math.sin(a), y1 + 2.8, hz - sx * 0.8 * math.cos(a)), (0.5, 1.8, 0.5), horn, rot=(0, -math.degrees(a), -sx * 15))
    g.cbox((hx, y1 + 1.6, hz), (3.1, 0.5, 1.0), eye, rot=(0, -math.degrees(a), 0))
    return g

@spell('spell_fire', 'FLICKER', 'glow:FFA040')
def _(r, t): b = orb_spell(r, 'e:FFB040', 'flame:FFF6A0:FF4A1A', 'e:FF6A1A'); f = b.g('flicker', (0, Y, 0)); xcard(f, (0, Y + 2.4, 0), 4.0, 'flame:FFF6A0:FF4A1A')
@spell('spell_ice', 'PULSE', 'flake:E0FFFF')
def _(r, t): orb_spell(r, 'crys:BFEFFF', 'ice:DFF8FF', 'e:7AE8FF', 'flake:FFFFFF'); orbit(r, lambda g, c, a, i: g.cbox(c, (0.8, 2.4, 0.8), 'crys:BFEFFF', rot=(0, 45, 20)), 6, 6.0, Y, 'spin')
@spell('spell_water', 'PULSE', 'drop:7AC8FF')
def _(r, t): orb_spell(r, 'water:3A8AE0', 'water:5AB0F0', 'e:7AD8FF', 'drop:7AC8FF')
@spell('spell_poison', 'PULSE', 'bubble:9AFF3A')
def _(r, t): orb_spell(r, 'slime:6AD020', 'slime:3A8A10', 'e:9AFF3A', 'bubble:9AFF3A'); falling(r, 'drop:9AFF3A', 5, 0.8, 3, 26, 38)
@spell('spell_poison_cloud', 'PULSE', 'bubble:9AFF3A')
def _(r, t):
    c = r.g('cloud_bob', (0, Y, 0)); cloud(c, (0, Y, 0), 3.4, 'cloud:5A9A2A'); cloud(c, (2.6, Y + 0.4, 0.6), 2.4, 'cloud:6AB030')
    falling(r, 'drop:9AFF3A', 8, 0.9, 3.5, 24, 37); risers(r, 'bubble:9AFF3A', 6, 4.0, 0.9, 'rise', 24, 44)
@spell('spell_snow', 'PULSE', 'flake:FFFFFF')
def _(r, t): c = r.g('cloud_bob', (0, Y, 0)); cloud(c, (0, Y, 0), 3.2, 'cloud:E8F0FF'); falling(r, 'flake:FFFFFF', 12, 1.0, 5, 10, 37)
@spell('spell_frost_orb', 'PULSE', 'flake:E0FFFF')
def _(r, t):
    b = orb_spell(r, 'e:BFF4FF', 'ice:DFF8FF', 'e:7AE8FF'); 
    for k in range(6): a = 2 * math.pi * k / 6; b.cbox((math.cos(a) * 3.0, Y, math.sin(a) * 3.0), (0.7, 0.7, 2.8), 'crys:BFEFFF', rot=(0, -math.degrees(a), 0))
@spell('spell_book', 'PULSE', 'rune:2A1A6A:5AD8FF')
def _(r, t):
    b = r.g('book_bob', (0, Y, -1)); b.cbox((0, Y, 0), (6.4, 0.6, 4.4), 'leather:6A2A1A')
    for sx in (-1, 1): b.cbox((sx * 1.6, Y + 0.5, 0), (3.0, 0.4, 4.0), 'cloth:F4E8C8', rot=(0, 0, sx * 10))
    o = b.g('runes_spin', (0, Y + 2, 0))
    for i in range(5): a = 2 * math.pi * i / 5; card(o, (math.cos(a) * 3.6, Y + 2.4 + math.sin(i * 1.7) * 0.6, math.sin(a) * 3.6), 1.2, 'rune:1A2A6A:5AD8FF', rot=(0, -math.degrees(a), 0))
@spell('spell_swords', 'GOLD', 'e:FFF0A0')
def _(r, t): orbit(r, lambda g, c, a, i: sword(g, c, 5.0, 'metal:D6DCE8', 'metal:E8B530', 'leather:5A3A1A', down=False), 3, 4.0, Y, 'spin')
@spell('spell_sword_orbit', 'GOLD', 'e:FFF0A0')
def _(r, t): orbit(r, lambda g, c, a, i: sword(g, c, 7.0, ('metal:D6DCE8', 'e:7AD8FF')[i % 2], 'metal:E8B530', 'leather:5A3A1A'), 6, 7.0, 16, 'spin')
@spell('spell_wind', 'GOLD', 'cloudp:F0F8FF')
def _(r, t): helix(r, 'cloudp:F0F8FF', 12, 3.5, 32, 44, 2.0, 1.4, 'spin_fast', 2)
@spell('spell_wind_helix', 'PULSE', 'cloudp:F0F8FF')
def _(r, t): helix(r, ('cloudp:F0F8FF', 'e:BFF4FF'), 18, 6.5, 0, 34, 2.4, 1.4, 'spin_fast', 2)
@spell('spell_bats', 'PULSE', 'ink:3A1A3A')
def _(r, t):
    def bat(g, c, a, i):
        g.cbox(c, (0.8, 0.8, 0.8), 'fur:1A1420')
        for sx in (-1, 1): g.cbox((c[0] + sx * 1.0 * math.sin(a), c[1], c[2] - sx * 1.0 * math.cos(a)), (0.2, 0.8, 1.6), 'mem:2A1A2A', rot=(0, -math.degrees(a), sx * 20))
    orbit(r, bat, 6, 5.0, Y - 2, 'spin_fast'); orbit(r, bat, 4, 7.0, Y - 6, 'spinr')
@spell('spell_heal', 'PULSE', 'cross:5AFF8A')
def _(r, t): risers(r, 'cross:5AFF8A', 10, 5.0, 1.4); base_ring(r, 'e:5AFF8A', 5.5)
@spell('spell_soul_fire', 'FLICKER', 'ink:5AD8FF')
def _(r, t): b = orb_spell(r, 'e:CFFFFF', 'flame:CFFFFF:2AA8FF', 'e:2AA8FF'); f = b.g('flicker', (0, Y, 0)); xcard(f, (0, Y + 2.4, 0), 4.0, 'flame:CFFFFF:2AA8FF')
@spell('spell_sand', 'GOLD', 'flat:E0C080')
def _(r, t): helix(r, ('flat:E0C080', 'flat:C8A060'), 20, 4.0, 28, 44, 3.0, 0.6, 'spin_fast', 2, True)
@spell('spell_vines', 'GOLD', 'leaf:5AB040')
def _(r, t):
    for i in range(4):
        a = 2 * math.pi * i / 4; g = r.g('vine%d_sway' % i, (6 * math.cos(a), 0, 6 * math.sin(a)))
        for k in range(8): x = 6 * math.cos(a + k * 0.2); z = 6 * math.sin(a + k * 0.2); g.cbox((x, 1 + k * 2.2, z), (0.6, 2.4, 0.6), 'leaf:2A6A20'); card(g, (x + 0.6, 1.6 + k * 2.2, z), 1.2, 'leaf:5AB040', rot=(0, -math.degrees(a), 30))
        g.cbox((6 * math.cos(a + 1.6), 18.6, 6 * math.sin(a + 1.6)), (1.4, 1.4, 0.1), 'flower:FF6AA0')
@spell('spell_leaves', 'GOLD', 'leaf:5AB040')
def _(r, t): helix(r, 'leaf:5AB040', 10, 3.5, 32, 44, 2.0, 1.2, 'spin', 2)
@spell('spell_leaf_spiral', 'GOLD', 'leaf:5AB040')
def _(r, t): helix(r, ('leaf:5AB040', 'leaf:9AD040'), 16, 6.0, 0, 30, 2.0, 1.3, 'spin', 2)
@spell('spell_bubbles', 'GOLD', 'bubble:9AE0FF')
def _(r, t): risers(r, 'bubble:9AE0FF', 10, 3.5, 1.0, 'rise', 30, 46)
@spell('spell_sparkle', 'FLICKER', 'star:FFF6C0')
def _(r, t): falling(r, 'star:FFF6A0', 10, 1.0, 4.5, 30, 44, 'rise'); 
@spell('spell_hearts', 'PULSE', 'heart:FF4A7A')
def _(r, t): risers(r, 'heart:FF4A7A', 8, 3.5, 1.3, 'rise', 30, 46)
@spell('spell_music', 'PULSE', 'note:FFFFFF')
def _(r, t): risers(r, 'note:FF7AE0', 5, 3.5, 1.4, 'rise', 30, 46, sway=True); risers(r, 'note:7AE0FF', 5, 4.5, 1.2, 'rise', 30, 46, sway=True)
@spell('spell_fire_ring', 'FLICKER', 'glow:FFA040')
def _(r, t): pillars(r, 'flame:FFF6A0:FF4A1A', 10, 6.5, 3.0, 2.4); base_ring(r, 'e:FF6A1A', 6.5)
@spell('spell_holy', 'RAINBOW', 'e:FFF6C0')
def _(r, t):
    b = r.g('holy_bob', (0, Y, 0)); star3(b, (0, Y, 0), 4.0, 0.6, 'metal:FFE680', 'e:FFFFFF'); s = b.g('rays_spinz', (0, Y, 0.4)); rays(s, (0, Y, 0.4), 3.0, 7.0, 12, 0.5, 0.2, 'e:FFF6C0')
    falling(r, 'fea:FFFFFF', 6, 1.4, 5, 24, 40)
@spell('spell_crystal', 'PULSE', 'e:D090FF')
def _(r, t):
    b = r.g('crys_spin_bob', (0, Y, 0)); b.cbox((0, Y, 0), (1.8, 4.6, 1.8), 'crys:B25CFF', rot=(0, 45, 0)); b.cbox((0, Y, 0), (2.6, 2.6, 2.6), 'crys:FF8AE0', rot=(45, 0, 45))
    orbit(r, lambda g, c, a, i: g.cbox(c, (0.7, 1.8, 0.7), 'crys:7AF0FF', rot=(0, 45, 0)), 4, 4.0, Y, 'spinr')
@spell('spell_crystal_orbit', 'PULSE', 'e:D090FF')
def _(r, t): orbit(r, lambda g, c, a, i: (g.cbox(c, (1.2, 3.0, 1.2), ('crys:B25CFF', 'crys:7AF0FF', 'crys:FF8AE0')[i % 3], rot=(0, 45, 0))), 6, 6.5, 18, 'spin'); orbit(r, lambda g, c, a, i: gem(g, c, 0.8, 'gem:FFFFFF'), 6, 5.0, 10, 'spinr')
@spell('spell_star', 'PULSE', 'star:FFF6C0')
def _(r, t): b = r.g('star_spin_bob', (0, Y, 0)); star3(b, (0, Y, 0), 4.0, 0.8, 'metal:FFE040', 'e:FFFFFF'); falling(r, 'star:FFF6A0', 6, 0.8, 4, 30, 42, 'rise')
@spell('spell_rainbow', 'RAINBOW', 'star:FFFFFF')
def _(r, t):
    g = r.g('arc_bob', (0, 30, 0))
    for k, col in enumerate(('FF3A3A', 'FF9A2A', 'FFE03A', '3AD05A', '3A8AFF', '9A4AFF')):
        rr = 9.0 - k * 0.7
        for i in range(13): a = math.pi * i / 12; g.cbox((rr * math.cos(a), 30 + rr * math.sin(a) * 0.8, 3.5), (1.8, 0.7, 0.4), 'e:' + col, rot=(0, 0, math.degrees(a) + 90))
    for sx in (-1, 1): cloud(g, (sx * 7.0, 30.4, 3.5), 1.6, 'cloud:FFFFFF')
@spell('spell_runes', 'PULSE', 'e:5AD8FF')
def _(r, t): orbit(r, lambda g, c, a, i: card(g, c, 1.8, 'rune:1A2A6A:5AD8FF', rot=(0, -math.degrees(a) - 90, 0)), 8, 6.0, 16, 'spin'); base_ring(r, 'e:5AD8FF', 6.0)
@spell('spell_rune_circle', 'PULSE', 'e:5AD8FF')
def _(r, t):
    for k, (y, rad, nm) in enumerate(((0.3, 7.0, 'spin_slow'), (Y - 1, 4.0, 'spinr'))):
        g = r.g('circle%d_%s' % (k, nm), (0, y, 0)); ring(g, (0, y, 0), rad, 24, 0.3, 0.4, 'e:5AD8FF'); ring(g, (0, y, 0), rad - 1.2, 20, 0.2, 0.25, 'e:9AF0FF')
        for i in range(6): a = 2 * math.pi * i / 6; g.cbox(((rad - 0.6) * math.cos(a), y + 0.05, (rad - 0.6) * math.sin(a)), (1.2, 0.2, 1.2), 'rune:1A2A6A:5AD8FF', rot=(0, -math.degrees(a), 0))
@spell('spell_ender', 'PULSE', 'ink:B060FF')
def _(r, t): b = orb_spell(r, 'stars:06040A:B060FF', 'pmetal:1A1424', 'e:B060FF', 'ink:B060FF'); b.cbox((0, Y, -2.3), (2.4, 1.4, 0.1), 'eye:3AE08A')
@spell('spell_lava', 'FLICKER', 'glow:FFA040')
def _(r, t): orb_spell(r, 'lava:FF7A1A', 'rock:3A2A28', 'e:FF6A1A'); falling(r, 'drop:FF7A1A', 8, 0.9, 3.0, 24, 38)
@spell('spell_shadow_hands', 'PULSE', 'ink:6A3AA0')
def _(r, t):
    for i in range(5):
        a = 2 * math.pi * i / 5; x, z = 6.5 * math.cos(a), 6.5 * math.sin(a); g = r.g('hand%d_sway' % i, (x, 0, z))
        g.cbox((x, 2.4, z), (1.4, 4.8, 1.4), 'ink:1A1020' if False else 'pmetal:1A1020')
        for k in range(4): g.cbox((x - 0.5 + k * 0.35, 5.6, z), (0.3, 1.6, 0.3), 'pmetal:1A1020', rot=(0, -math.degrees(a), (k - 1.5) * 12))
        g.cbox((x, 3.2, z), (1.5, 0.3, 1.5), 'e:B060FF')
@spell('spell_shadow', 'PULSE', 'ink:6A3AA0')
def _(r, t): risers(r, 'ink:6A3AA0', 12, 4.0, 1.6, 'rise', 26, 44); b = orb_spell(r, 'stars:06040A:6A3AA0', 'pmetal:1A1020', 'e:6A3AA0')
@spell('spell_portal', 'PULSE', 'star:E0C0FF')
def _(r, t):
    g = r.g('portal_spinz_slow', (0, 16, 7)); vring(g, (0, 16, 7), 6.4, 22, 1.0, 1.2, 'rock:1A1424'); vring(g, (0, 16, 7.3), 5.2, 18, 0.6, 0.6, 'e:B060FF')
    s = r.g('swirl_spinz_fast', (0, 16, 7.4)); [s.cbox((0, 16, 7.4), (9.4, 0.8, 0.1), 'e:D090FF', rot=(0, 0, k * 30)) for k in range(6)]
    r.cbox((0, 16, 7.5), (7.2, 7.2, 0.1), 'stars:06040A:B060FF', rot=(0, 0, 45))
@spell('spell_lightning', 'FLICKER', 'bolt2:FFF27A')
def _(r, t):
    c = r.g('cloud_bob', (0, Y, 0)); cloud(c, (0, Y, 0), 3.6, 'cloud:4A5068'); f = r.g('bolts_flicker', (0, 30, 0))
    for k in range(3): bolt(f, (-3 + 3 * k, Y - 2, 0), 10.0, 'e:FFF27A')
@spell('spell_thunder_strike', 'FLICKER', 'bolt2:FFF27A')
def _(r, t):
    c = r.g('cloud_bob', (0, Y + 2, 0)); cloud(c, (0, Y + 2, 0), 4.2, 'cloud:3A4058'); cloud(c, (3.4, Y + 2.6, 1), 3.0, 'cloud:4A5068')
    f = r.g('bolts_flicker', (0, 20, 0))
    for k in range(4): a = 2 * math.pi * k / 4; bolt(f, (math.cos(a) * 6, Y, math.sin(a) * 6), 38.0, 'e:FFF27A')
    base_ring(r, 'e:FFF27A', 7.0)
@spell('spell_meteor', 'FLICKER', 'glow:FFA040')
def _(r, t):
    for k in range(3):
        x, z = (-5, 3, 6)[k], (2, -4, 4)[k]; g = r.g('fall%d_meteor' % k, (x, 34, z)); sphere(g, (x, 36 - k * 4, z), 1.2 + 0.3 * k, 'lava:FF7A1A', 'rock:3A2A28')
        for j in range(3): xcard(g, (x, 38 - k * 4 + j * 1.6, z), 2.2 - j * 0.5, 'flame:FFF6A0:FF4A1A')
@spell('spell_chrono', 'PULSE', 'e:FFE680')
def _(r, t):
    g = r.g('clock_bob', (0, Y, 0)); vring(g, (0, Y, 0), 4.0, 20, 0.6, 0.6, 'metal:E8B530'); g.cbox((0, Y, 0.1), (6.6, 6.6, 0.1), 'cloth:F4E8C8', rot=(0, 0, 45))
    for i in range(12): a = 2 * math.pi * i / 12; g.cbox((3.2 * math.cos(a), Y + 3.2 * math.sin(a), -0.05), (0.3, 0.6, 0.1), 'flat:2A2A2A', rot=(0, 0, math.degrees(a) + 90))
    h = g.g('hand_spinz_fast', (0, Y, -0.2)); h.cbox((0, Y + 1.4, -0.2), (0.3, 2.8, 0.1), 'flat:1A1A1A')
    m = g.g('hand2_spinz', (0, Y, -0.25)); m.cbox((0.9, Y, -0.25), (1.8, 0.4, 0.1), 'metal:E8B530')
    orbit(r, lambda g, c, a, i: card(g, c, 1.6, 'gear:E8B530', rot=(0, -math.degrees(a), 0)), 4, 6.0, Y, 'spinr')
@spell('spell_coin_storm', 'GOLD', 'coin')
def _(r, t): helix(r, 'coin', 18, 6.0, 4, 36, 2.5, 1.6, 'spin_fast', 2); falling(r, 'coin', 8, 1.4, 5, 10, 40)
@spell('spell_coin_rain', 'GOLD', 'coin')
def _(r, t): c = r.g('cloud_bob', (0, Y + 2, 0)); cloud(c, (0, Y + 2, 0), 3.6, 'cloud:FFF0B0'); falling(r, 'coin', 16, 1.4, 6, 4, 40)
@spell('spell_blood', 'PULSE', 'drop:FF2030')
def _(r, t):
    b = orb_spell(r, 'e:FF2A3A', 'pmetal:6A0A14', 'e:FF3A3A', 'drop:FF2030'); falling(r, 'drop:FF2030', 10, 1.0, 5, 6, 38)
    g = r.g('moon_bob', (0, Y + 6, 4)); card(g, (0, Y + 6, 4), 5.0, 'moon:FF3A3A')
@spell('spell_soul_helix', 'FLICKER', 'ink:5AD8FF')
def _(r, t): helix(r, ('flame:CFFFFF:2AA8FF', 'ink:5AD8FF'), 18, 6.0, 0, 34, 2.4, 1.6, 'spin', 2, True); base_ring(r, 'e:5AD8FF', 6.5)
@spell('spell_void_orbit', 'PULSE', 'star:E0C0FF')
def _(r, t):
    b = orb_spell(r, 'stars:06040A:B060FF', 'pmetal:1A1424', 'e:B060FF', size=2.4)
    for k, (tilt, nm) in enumerate((((20, 0, 0), 'spin'), ((-30, 0, 30), 'spinr'), ((60, 0, -20), 'spin_fast'))):
        o = r.g('o%d_%s' % (k, nm), (0, 18, 0), tilt); ring(o, (0, 18, 0), 8.0 + k, 24, 0.2, 0.3, 'e:B060FF', gap=0.6)
        for i in range(3): a = 2 * math.pi * i / 3 + k; o.cbox(((8 + k) * math.cos(a), 18, (8 + k) * math.sin(a)), (1.2, 1.2, 1.2), 'crys:B25CFF', rot=(45, 45, 0))
ICE = dict(RED, scale='dscale:BFEFFF:3A6AA0:FFFFFF', dark='dscale:7AB0E0:1A3A6A:E0FAFF', belly='ice:F0FAFF', horn='crys:7AF0FF',
           tip='crys:E0FFFF', eye='e:3AD8FF', mouth='flat:1A3A5A', fin='dmemv:14222E:3AD8FF:2A6A8A', whisker='e:CFFFFF')
BLAZE = dict(RED, scale='lava:FF7A1A', dark='rock:5A3A28', belly='lava:FFB040', horn='pmetal:2A1A18', tip='horn:FFB04A', eye='e:FFE040',
             fin='dmem:2A0A06:FF5A1A:FFB040', whisker='e:FF7A1A')
JADE = dict(RED, scale='dscale:2AA060:0A3A20:9AFFC0', dark='dscale:146A3A:04200E:5AE090', belly='metal:E8D890', horn='metal:E8B530',
            tip='metal:FFF0A0', eye='e:FFE040', mouth='flat:3A0A10', fin='dmem:0A3A20:2AC070:9AFFC0', whisker='e:FFE680')
@spell('spell_dragon', 'FLICKER', 'glow:7AFFC0')
def _(r, t):
    # dragón oriental de jade con bigotes y melena que persigue una perla
    dragon_serpent(r, 'sd', JADE, R=7.5, y_head=34, y_tail=6, turns=1.3, n=28, S=2.2, whiskers=True, mane=True, pearl=('crys:E0FFE8', 'glow:7AFFC0'))
    risers(r, 'glow:7AFFC0', 8, 7.0, 0.5)
@spell('spell_dragon_fire', 'FLICKER', 'glow:FFA040')
def _(r, t):
    # el dragón escupe fuego por delante mientras da vueltas
    g = dragon_serpent(r, 'sf', RED, R=7.0, y_head=38, y_tail=18, turns=1.0, n=24, S=2.2, tail_flame='flame:FFF6A0:FF4A1A')
    f = g.g('breath_flicker', (7.0, 38, -3))
    for k in range(5): xcard(f, (7.0 - k * 0.2, 37.6 - k * 0.5, -4.2 - k * 1.6), 1.6 + k * 0.7, 'flame:FFF6A0:FF4A1A')
@spell('spell_dragon_ice', 'PULSE', 'flake:E0FFFF')
def _(r, t):
    dragon_serpent(r, 'si', ICE, R=7.8, y_head=34, y_tail=5, turns=1.3, n=28, S=2.2, spin='spinr', whiskers=True, pearl=('crys:E0FFFF', 'glow:7AD8FF'))
    falling(r, 'flake:FFFFFF', 10, 1.0, 8, 4, 40)
@spell('spell_dragon_blaze', 'FLICKER', 'glow:FFA040')
def _(r, t):
    dragon_serpent(r, 'sb', BLAZE, R=8.0, y_head=36, y_tail=3, turns=1.55, n=32, S=2.4, tail_flame='flame:FFE080:FF5A1A')
    pillars(r, 'flame:FFF6A0:FF4A1A', 6, 10.0, 5.0, 2.2)
