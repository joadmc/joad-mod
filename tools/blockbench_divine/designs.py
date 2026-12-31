import math
from bb import G, ring, vring, gem, sphere, star, rays, feather_fan, sword, cloud, bolt, mirror_x
D = {}
def item(id, glow):
    def deco(f): D[id] = (f, glow); return f
    return deco
HEAD = lambda: G('head', (0, 24, 0))
ROOT = lambda: G('root', (0, 24, 0))
PET = lambda: G('pet', (0, 4, 0))

# ======================================================= piezas temáticas
def crown(g, y, r, mat, spike_mat, gems, n=8, spike=2.2, band=1.6):
    ring(g, (0, y + band / 2, 0), r, 16, band, 0.7, mat)
    ring(g, (0, y + 0.2, 0), r + 0.25, 16, 0.5, 0.5, 'gold_dark')
    for i in range(n):
        a = 2 * math.pi * i / n
        x, z = r * math.cos(a), r * math.sin(a)
        h = spike * (1.25 if i % 2 == 0 else 0.8)
        g.cbox((x, y + band + h / 2, z), (1.1, h, 0.7), spike_mat, rot=(0, -math.degrees(a) - 90, 0))
        gem(g, (x * 1.02, y + band + h + 0.5, z * 1.02), 0.9, gems[i % len(gems)])
        if i % 2 == 0: g.cbox((x * 1.08, y + band * 0.5, z * 1.08), (0.9, 0.9, 0.5), gems[(i // 2) % len(gems)], rot=(0, -math.degrees(a) - 90, 45))
    return g

def halo(parent, name, y, r, mat='e_gold', n=16, tilt=(0, 0, 0), z=0):
    h = parent.g(name, (0, y, z), tilt)
    ring(h, (0, y, z), r, n, 0.7, 0.9, mat)
    ring(h, (0, y, z), r - 0.6, n, 0.4, 0.4, 'e_white')
    return h

def small_wing(parent, name, base, side, length, mat, n=5):
    w = parent.g(name, base)
    feather_fan(w, base, n, length, 70, mat, side, w=1.4, start=-5)
    w.cbox((base[0] + side * length * 0.25, base[1] + length * 0.3, base[2]), (length * 0.5, 1.2, 0.8), mat, rot=(0, 0, side * 35))
    return w

def planet(parent, name, c, r, mat, ringmat=None, tilt=20):
    p = parent.g(name, c)
    sphere(p, c, r, mat)
    if ringmat:
        rg = p.g('ring', c, (tilt, 0, 12))
        ring(rg, c, r * 1.7, 14, 0.25, r * 0.5, ringmat)
    return p

def dragon_serpent(parent, name, scale_mat, belly, horn, eye, r=9.0, y0=-2.0, y1=34.0, turns=1.6, seg=18, size=2.4, wing='feather_gold'):
    d = parent.g(name, (0, 24, 0))
    pts = []
    for i in range(seg):
        t = i / (seg - 1)
        a = t * turns * 2 * math.pi
        pts.append((r * math.cos(a), y0 + (y1 - y0) * t, r * math.sin(a), a))
    for i, (x, y, z, a) in enumerate(pts):
        s = size * (0.45 + 0.55 * min(1, (i + 1) / seg * 1.6)) if i < seg - 1 else size
        rot = (0, -math.degrees(a) - 90, -18)
        d.cbox((x, y, z), (s * 1.5, s, s), scale_mat, rot=rot)
        d.cbox((x, y - s * 0.35, z), (s * 1.3, s * 0.35, s * 1.05), belly, rot=rot)
        if i % 2 == 0: d.cbox((x, y + s * 0.6, z), (0.5, s * 0.5, 0.5), horn, rot=rot)
    x, y, z, a = pts[-1]
    hd = d.g('dragonhead', (x, y, z), (0, -math.degrees(a) - 90, 0))
    S = size
    hd.cbox((x, y, z), (S * 1.6, S * 1.3, S * 1.5), scale_mat)
    hd.cbox((x + S * 1.2, y - S * 0.15, z), (S * 1.4, S * 0.8, S * 1.1), scale_mat)
    hd.cbox((x + S * 1.3, y - S * 0.55, z), (S * 1.3, S * 0.3, S * 1.0), belly)
    for sz in (-1, 1):
        hd.cbox((x - S * 0.5, y + S * 0.9, z + sz * S * 0.45), (S * 1.4, 0.5, 0.5), horn, rot=(0, 0, 25))
        hd.cbox((x + S * 0.3, y + S * 0.3, z + sz * S * 0.76), (0.6, 0.6, 0.2), eye)
        hd.cbox((x + S * 1.85, y - S * 0.4, z + sz * S * 0.3), (0.3, 0.6, 0.3), 'white')
    wg = d.g('dwings', (pts[seg // 2][0], pts[seg // 2][1], pts[seg // 2][2]))
    xm, ym, zm, am = pts[seg // 2]
    for sd in (-1, 1):
        wg.cbox((xm, ym + 2.5, zm + sd * 2.6), (3.5, 4.5, 0.4), wing, rot=(sd * 30, -math.degrees(am) - 90, 0))
    return d

# ======================================================= ACCESORIOS
@item('acc_celestial_crown', 'RAINBOW')
def _():
    h = HEAD(); crown(h, 31.2, 4.7, 'marble_gold', 'gold', ['diamond', 'pearl', 'sapphire', 'rose'], n=10)
    r1 = h.g('rings_spin_slow', (0, 37, 0), (12, 0, 8)); ring(r1, (0, 37, 0), 5.6, 18, 0.5, 0.5, 'e_cyan')
    r2 = h.g('rings2_spinr', (0, 37.5, 0), (-15, 0, -6)); ring(r2, (0, 37.5, 0), 6.4, 18, 0.5, 0.5, 'e_pink')
    s = h.g('star_bob_spin', (0, 38.5, 0)); star(s, (0, 38.5, 0), 2.6, 0.8, 'e_white', core='diamond')
    return [h]

@item('acc_divine_eye', 'GOLD')
def _():
    h = HEAD(); z = -4.35
    h.cbox((0, 29.5, z), (4.2, 2.6, 0.5), 'gold')
    h.cbox((0, 29.5, z - 0.2), (3.2, 2.0, 0.4), 'white')
    e = h.g('iris_pulse', (0, 29.5, z - 0.5)); e.cbox((0, 29.5, z - 0.45), (1.8, 1.8, 0.3), 'eye_rainbow')
    h.cbox((0, 31.0, z - 0.1), (4.6, 0.6, 0.6), 'gold_dark'); h.cbox((0, 28.0, z - 0.1), (4.6, 0.6, 0.6), 'gold_dark')
    for sx in (-1, 1): h.cbox((sx * 2.6, 29.5, z), (1.0, 1.6, 0.6), 'gold', rot=(0, 0, 45))
    r = h.g('rays_spinz_slow', (0, 29.5, z + 0.2)); rays(r, (0, 29.5, z + 0.2), 3.0, 6.5, 12, 0.5, 0.2, 'e_gold', 'e_white')
    for a in (-60, -30, 30, 60):
        rad = math.radians(a + 90); gem(h, (math.cos(rad) * 3.5, 29.5 + math.sin(rad) * 2.2, z), 0.7, 'topaz')
    ring(h, (0, 28.2, 0), 4.45, 16, 0.6, 0.4, 'gold')
    return [h]

@item('acc_divine_halo', 'RAINBOW')
def _():
    h = HEAD(); hl = halo(h, 'halo_bob_spin_slow', 35.5, 4.6, 'e_white', 18)
    ring(hl, (0, 35.5, 0), 5.3, 18, 0.3, 0.3, 'rainbow')
    small_wing(hl, 'wingr_flapr', (-5.0, 35.5, 0), -1, 5.5, 'feather_white')
    small_wing(hl, 'wingl_flapl', (5.0, 35.5, 0), 1, 5.5, 'feather_white')
    for i in range(6):
        a = i * math.pi / 3; gem(hl, (4.6 * math.cos(a), 36.3, 4.6 * math.sin(a)), 0.7, 'pearl')
    return [h]

@item('acc_nebula_crown', 'RAINBOW')
def _():
    h = HEAD(); crown(h, 31.0, 4.7, 'stars', 'obsidian', ['amethyst', 'diamond', 'rose', 'sapphire', 'emerald'], n=10, spike=2.6)
    o = h.g('stars_spin', (0, 34, 0))
    for i in range(5):
        a = i * 2 * math.pi / 5; star(o, (6.2 * math.cos(a), 34 + (i % 2), 6.2 * math.sin(a)), 1.4, 0.4, 'e_white', plane='xz')
    o2 = h.g('dust_spinr_fast', (0, 33, 0)); ring(o2, (0, 33, 0), 7.0, 10, 0.35, 0.35, 'e_purple', gap=0.4)
    return [h]

@item('acc_planet_orbit', 'PULSE')
def _():
    h = HEAD()
    o1 = h.g('o1_spin', (0, 34, 0)); planet(o1, 'p1', (6.5, 34, 0), 1.3, 'planet_earth')
    ring(o1, (0, 34, 0), 6.5, 24, 0.15, 0.15, 'e_cyan', gap=0.45)
    o2 = h.g('o2_spinr_slow', (0, 35.5, 0), (14, 0, 0)); planet(o2, 'p2', (0, 35.5, 7.8), 1.7, 'planet_gas', 'e_orange', 25)
    ring(o2, (0, 35.5, 0), 7.8, 28, 0.15, 0.15, 'e_orange', gap=0.45)
    o3 = h.g('o3_spin_fast', (0, 33, 0), (-10, 0, 10)); planet(o3, 'p3', (-5.2, 33, 0), 0.9, 'planet_mars')
    ring(o3, (0, 33, 0), 5.2, 20, 0.15, 0.15, 'e_purple', gap=0.45)
    s = h.g('sun_pulse', (0, 36.2, 0)); sphere(s, (0, 36.2, 0), 0.9, 'e_gold')
    return [h]

@item('acc_legend_crown', 'GOLD')
def _():
    h = HEAD()
    ring(h, (0, 31.0, 0), 4.75, 16, 1.4, 0.9, 'ermine')
    crown(h, 31.7, 4.55, 'gold', 'gold', ['ruby', 'sapphire', 'emerald', 'ruby'], n=8, spike=2.8, band=1.8)
    h.cbox((0, 34.2, 0), (7.2, 2.2, 7.2), 'velvet_red')
    for a in (0, 90): h.cbox((0, 35.2, 0), (8.6, 0.8, 0.8), 'gold', rot=(0, a, 0))
    sphere(h, (0, 36.6, 0), 1.0, 'gold')
    h.cbox((0, 38.4, 0), (0.6, 2.2, 0.6), 'gold'); h.cbox((0, 38.6, 0), (1.8, 0.6, 0.6), 'gold')
    s = h.g('cross_gem_pulse', (0, 38.6, 0)); gem(s, (0, 38.6, -0.4), 0.6, 'ruby')
    return [h]

@item('acc_divine_feathers', 'RAINBOW')
def _():
    h = HEAD()
    for sd, nm in ((-1, 'wr_flapr'), (1, 'wl_flapl')):
        w = h.g(nm, (sd * 4.2, 29.5, 1.0))
        feather_fan(w, (sd * 4.2, 29.5, 1.0), 6, 6.0, 80, 'feather_white', sd, w=1.3, start=-10, tilt=-25)
        feather_fan(w, (sd * 4.3, 29.3, 1.4), 4, 4.0, 60, 'feather_rainbow', sd, w=1.0, start=0, tilt=-25)
        w.cbox((sd * 4.5, 29.5, 1.0), (1.0, 2.0, 2.0), 'gold')
    h.cbox((0, 30.5, -4.3), (5.0, 0.8, 0.5), 'gold'); gem(h, (0, 30.5, -4.7), 1.1, 'rose')
    ring(h, (0, 30.5, 0), 4.45, 16, 0.8, 0.4, 'gold')
    return [h]

@item('acc_seraph_halo', 'RAINBOW')
def _():
    h = HEAD()
    halo(h, 'h1_spin', 35.0, 4.4, 'e_gold', 16, (8, 0, 0))
    halo(h, 'h2_spinr', 36.4, 5.4, 'e_white', 18, (-10, 0, 10))
    v = h.g('h3_spinz_slow', (0, 30, 5.2)); vring(v, (0, 30, 5.2), 6.2, 20, 0.6, 0.7, 'e_gold'); vring(v, (0, 30, 5.3), 5.4, 20, 0.4, 0.4, 'e_white')
    for i in range(8):
        a = i * math.pi / 4; gem(v, (6.2 * math.cos(a), 30 + 6.2 * math.sin(a), 5.2), 0.7, 'pearl')
    return [h]

@item('acc_galaxy_orbit', 'RAINBOW')
def _():
    h = HEAD()
    d = h.g('disc_spin_slow', (0, 33, 0), (18, 0, 6))
    for k, r in enumerate((5.5, 6.5, 7.5)): ring(d, (0, 33, 0), r, 18 + k * 2, 0.2, 0.7, ('e_purple', 'e_pink', 'e_blue')[k], phase=k * 0.3, gap=0.75)
    planet(d, 'pa', (7.0, 33, 0), 1.1, 'planet_violet'); planet(d, 'pb', (-6.0, 33, 0), 0.9, 'planet_ice')
    planet(d, 'pc', (0, 33, 7.5), 1.3, 'planet_gas', 'e_white'); planet(d, 'pd', (0, 33, -5.5), 0.8, 'planet_lava')
    s = h.g('sp_spinr', (0, 35, 0))
    for i in range(6):
        a = i * math.pi / 3; s.cbox((8.5 * math.cos(a), 35 + (i % 3) - 1, 8.5 * math.sin(a)), (0.5, 0.5, 0.5), 'e_white', rot=(45, 45, 0))
    return [h]

# ======================================================= SOMBREROS
@item('hat_divine_dragon', 'RAINBOW')
def _():
    h = HEAD()
    h.box((-4.6, 24.6, -4.6), (4.6, 33.0, 4.6), 'scale_gold')
    h.box((-4.0, 25.0, -7.6), (4.0, 28.6, -4.4), 'scale_gold'); h.box((-3.6, 24.2, -7.4), (3.6, 25.2, -4.4), 'gold_plain')
    for x in (-3.0, -1.5, 0, 1.5, 3.0): h.cbox((x, 24.6, -7.0), (0.5, 1.0, 0.5), 'white', rot=(0, 0, 45))
    for sx in (-1, 1):
        h.cbox((sx * 2.5, 29.8, -4.75), (2.0, 1.0, 0.4), 'eye_rainbow')
        h.cbox((sx * 2.5, 31.0, -4.9), (2.4, 0.5, 0.6), 'gold_dark', rot=(0, 0, -sx * 12))
        hn = h.g('horn', (sx * 3.2, 32.5, 1.5))
        for k in range(4): hn.cbox((sx * (3.4 + k * 0.6), 33.2 + k * 1.3, 2.0 + k * 1.1), (1.4 - k * 0.25, 1.6, 1.4 - k * 0.25), 'pearl' if k == 3 else 'gold', rot=(-30, 0, -sx * 15))
        h.cbox((sx * 4.9, 29.0, 1.0), (0.6, 3.0, 3.0), 'gold', rot=(0, 0, sx * 10))
        h.cbox((sx * 1.4, 28.0, -7.7), (0.6, 0.5, 0.4), 'black')
    for k in range(5): h.cbox((0, 33.4 - k * 0.9, -2 + k * 1.6), (0.6, 1.6, 1.2), 'diamond', rot=(30, 0, 0))
    halo(h, 'halo_spin_bob', 37.5, 4.6, 'rainbow', 18)
    return [h]

@item('hat_divine_sun', 'GOLD')
def _():
    h = HEAD(); crown(h, 31.0, 4.6, 'gold', 'gold_plain', ['topaz', 'ruby'], n=12, spike=1.8)
    s = h.g('sun_spinz_slow', (0, 31, 5.4))
    vring(s, (0, 31, 5.4), 4.4, 16, 0.9, 1.0, 'gold')
    s.cbox((0, 31, 5.6), (5.6, 5.6, 0.6), 'e_gold', rot=(0, 0, 45)); s.cbox((0, 31, 5.5), (6.0, 6.0, 0.6), 'e_orange')
    rays(s, (0, 31, 5.4), 5.0, 11.0, 16, 1.0, 0.5, 'gold_plain', 'e_gold')
    c = h.g('core_pulse', (0, 31, 5.0)); c.cbox((0, 31, 5.0), (3.0, 3.0, 0.4), 'core_white', rot=(0, 0, 45))
    return [h]

@item('hat_storm_cloud', 'FLICKER')
def _():
    h = HEAD(); c = h.g('cloud_bob', (0, 37, 0))
    cloud(c, (0, 37.5, 0), 4.2, 'dark_cloud'); cloud(c, (2.5, 38.5, 1.5), 2.6, 'cloud_dark'); cloud(c, (-2.6, 38.2, -1.2), 2.4, 'cloud')
    for i in range(6):
        x, z = (-3 + i * 1.3), ((i * 7) % 5 - 2.0)
        r = c.g('fall%d_rain' % i, (x, 35, z)); r.cbox((x, 35, z), (0.25, 1.2, 0.25), 'e_cyan')
    b = c.g('bolt_flicker', (0.5, 35, 0)); bolt(b, (0.5, 35.4, 0), 5.5)
    b2 = c.g('bolt2_flicker', (-2, 35, 1)); bolt(b2, (-2.2, 35.2, 1.4), 4.0)
    return [h]

@item('hat_divine_star', 'RAINBOW')
def _():
    h = HEAD(); s = h.g('star_spin_bob', (0, 38, 0))
    star(s, (0, 38, 0), 5.0, 1.6, 'gold_plain', core='diamond'); star(s, (0, 38, 0), 3.6, 2.2, 'e_white')
    o = h.g('spark_spinr_fast', (0, 38, 0))
    for i in range(6):
        a = i * math.pi / 3; o.cbox((5.5 * math.cos(a), 38 + math.sin(a * 2), 5.5 * math.sin(a)), (0.6, 0.6, 0.6), 'e_gold', rot=(45, 0, 45))
    ring(h, (0, 32.2, 0), 4.5, 16, 0.6, 0.4, 'gold')
    return [h]

@item('hat_arcane_crown', 'PULSE')
def _():
    h = HEAD(); ring(h, (0, 31.8, 0), 4.6, 16, 1.4, 0.7, 'obsidian')
    for i in range(10):
        a = 2 * math.pi * i / 10; ht = 3.6 if i % 2 == 0 else 2.2
        h.cbox((4.4 * math.cos(a), 32.5 + ht / 2, 4.4 * math.sin(a)), (1.2, ht, 1.2), 'amethyst', rot=(math.sin(a) * 12, -math.degrees(a), math.cos(a) * -12))
    r = h.g('runes_spin_slow', (0, 33, 0))
    for i in range(8):
        a = 2 * math.pi * i / 8; r.cbox((6.5 * math.cos(a), 33, 6.5 * math.sin(a)), (1.8, 1.8, 0.3), 'rune%d' % (i % 4), rot=(0, -math.degrees(a) - 90, 0))
    ring(r, (0, 33, 0), 6.5, 24, 0.2, 0.2, 'e_purple', gap=0.6)
    o = h.g('orb_bob_pulse', (0, 38, 0)); sphere(o, (0, 38, 0), 1.3, 'amethyst', 'e_purple')
    oo = o.g('orbring_spinx_fast', (0, 38, 0)); vring(oo, (0, 38, 0), 2.0, 10, 0.3, 0.3, 'e_pink')
    return [h]

@item('hat_divine_halo_crown', 'RAINBOW')
def _():
    h = HEAD(); crown(h, 31.0, 4.65, 'marble', 'marble_gold', ['pearl', 'diamond'], n=8, spike=2.4)
    ring(h, (0, 31.0, 0), 4.9, 16, 0.4, 0.4, 'gold')
    hl = halo(h, 'halo_spin_bob', 37.0, 4.0, 'e_white', 16); ring(hl, (0, 37.0, 0), 4.7, 18, 0.3, 0.3, 'rainbow')
    return [h]

@item('hat_cosmic_top_hat', 'RAINBOW')
def _():
    h = HEAD(); h.box((-6.0, 31.8, -6.0), (6.0, 32.6, 6.0), 'velvet_black')
    h.box((-4.0, 32.6, -4.0), (4.0, 40.0, 4.0), 'stars'); h.box((-4.3, 32.6, -4.3), (4.3, 34.0, 4.3), 'gold')
    h.box((-4.2, 39.6, -4.2), (4.2, 40.2, 4.2), 'velvet_purple')
    gem(h, (0, 33.3, -4.5), 1.0, 'rainbow')
    planet(h, 'pl', (3.8, 33.6, -3.8), 0.9, 'planet_ice', 'e_white')
    o = h.g('st_spin', (0, 37, 0))
    for i in range(4):
        a = i * math.pi / 2 + 0.4; star(o, (6.0 * math.cos(a), 36 + i, 6.0 * math.sin(a)), 1.4, 0.4, 'e_white', plane='xz')
    return [h]

# ======================================================= HECHIZOS
@item('spell_blackhole', 'PULSE')
def _():
    r = ROOT(); b = r.g('bh_bob', (0, 41, 0))
    sphere(b, (0, 41, 0), 2.6, 'void', 'black')
    d = b.g('disc_spin_fast', (0, 41, 0), (22, 0, 8))
    ring(d, (0, 41, 0), 4.0, 18, 0.4, 1.4, 'ring_orange'); ring(d, (0, 41, 0), 5.2, 20, 0.3, 1.0, 'fire'); ring(d, (0, 41, 0), 3.3, 16, 0.4, 0.4, 'e_white')
    d2 = b.g('disc2_spinr', (0, 41, 0), (-60, 0, 20)); ring(d2, (0, 41, 0), 4.4, 18, 0.2, 0.3, 'e_purple', gap=0.6)
    db = b.g('debris_spin', (0, 41, 0))
    for i in range(8):
        a = i * math.pi / 4; db.cbox((7.0 * math.cos(a), 41 + math.sin(a * 3) * 1.2, 7.0 * math.sin(a)), (0.7, 0.7, 0.7), 'obsidian' if i % 2 else 'e_purple', rot=(30 * i, 20 * i, 0))
    return [r]

@item('spell_dragon_divine', 'RAINBOW')
def _():
    r = ROOT(); s = r.g('dragon_spin_slow', (0, 24, 0))
    dragon_serpent(s, 'gold_dragon', 'scale_gold', 'gold_plain', 'pearl', 'eye_rainbow', r=10, y0=2, y1=34, turns=1.4, seg=20, size=2.2)
    return [r]

@item('spell_judgment', 'GOLD')
def _():
    r = ROOT(); halo(r, 'halo_spin_slow_bob', 37.5, 6.0, 'e_gold', 20)
    s = r.g('swords_spin', (0, 14, 0))
    for i in range(6):
        a = 2 * math.pi * i / 6; c = (9 * math.cos(a), 14, 9 * math.sin(a))
        sg = s.g('sw%d_bob' % i, c, (0, -math.degrees(a), 0)); sword(sg, c, 10, 'silver', 'gold', 'e_gold')
        gem(sg, (c[0], c[1] + 2.4, c[2]), 0.6, 'topaz')
    ring(r, (0, 0.3, 0), 9.0, 24, 0.2, 0.4, 'e_gold', gap=0.7)
    return [r]

@item('spell_supernova', 'FLICKER')
def _():
    r = ROOT(); c = r.g('core_pulse', (0, 41, 0))
    sphere(c, (0, 41, 0), 3.0, 'core_white', 'e_gold')
    rs = r.g('rays_spinz', (0, 41, 0)); rays(rs, (0, 41, 0), 3.6, 11, 16, 0.8, 0.8, 'e_orange', 'e_gold')
    for k, (rad, m) in enumerate(((5.0, 'e_orange'), (6.8, 'e_pink'), (8.6, 'e_white'))):
        w = r.g('wave%d_pulse_spin' % k, (0, 41, 0), (70 - k * 30, 0, k * 25)); ring(w, (0, 41, 0), rad, 20, 0.3, 0.6, m, gap=0.8)
    f = r.g('flare_flicker', (0, 41, 0)); star(f, (0, 41, -0.5), 8.0, 0.3, 'e_white')
    return [r]

@item('spell_galaxy_divine', 'RAINBOW')
def _():
    r = ROOT(); g = r.g('ring_spin_slow', (0, 16, 0), (10, 0, 0))
    for k, m in enumerate(('e_pink', 'e_gold', 'e_cyan', 'e_purple')): ring(g, (0, 16, 0), 9 + k * 0.6, 26, 0.25, 0.5, m, phase=k * 0.2)
    o = r.g('planets_spin', (0, 18, 0))
    for i, (m, rr, rm) in enumerate((('planet_earth', 1.3, None), ('planet_gas', 1.8, 'e_white'), ('planet_mars', 1.0, None), ('planet_violet', 1.4, 'e_pink'))):
        a = i * math.pi / 2; planet(o, 'pl%d_bob' % i, (12 * math.cos(a), 18 + (i % 2) * 4, 12 * math.sin(a)), rr, m, rm)
    st = r.g('stars_spinr', (0, 26, 0))
    for i in range(8):
        a = i * math.pi / 4; star(st, (8 * math.cos(a), 26 + (i % 3) * 3, 8 * math.sin(a)), 1.0, 0.3, 'e_white', plane='xz')
    return [r]

@item('spell_angel_divine', 'RAINBOW')
def _():
    r = ROOT(); hl = halo(r, 'halo_spin_bob', 36.5, 5.0, 'e_gold', 18); ring(hl, (0, 36.5, 0), 5.8, 18, 0.3, 0.3, 'rainbow')
    for i in range(10):
        a = 2 * math.pi * i / 10; x, z = 7.5 * math.cos(a), 7.5 * math.sin(a)
        f = r.g('rise%d_feather_sway' % i, (x, 2 + (i * 7) % 20, z))
        y = 2 + (i * 7) % 20
        f.cbox((x, y, z), (0.8, 3.2, 0.3), 'feather_rainbow' if i % 2 else 'feather_white', rot=(0, -math.degrees(a), 20))
        f.cbox((x, y - 1.8, z), (0.3, 0.8, 0.3), 'gold', rot=(0, -math.degrees(a), 20))
    w = r.g('wings_flapl', (0, 30, 6))
    for sd in (-1, 1): feather_fan(w, (sd * 1.5, 30, 6), 5, 8, 60, 'e_white', sd, w=0.8, th=0.3, start=0)
    return [r]

@item('spell_arcane_storm', 'PULSE')
def _():
    r = ROOT(); c1 = r.g('circle_spin_slow', (0, 0.3, 0))
    ring(c1, (0, 0.3, 0), 9, 28, 0.25, 0.5, 'e_purple'); ring(c1, (0, 0.3, 0), 7.2, 24, 0.25, 0.3, 'e_pink')
    for i in range(8):
        a = 2 * math.pi * i / 8; c1.cbox((8.1 * math.cos(a), 0.3, 8.1 * math.sin(a)), (1.6, 0.2, 1.6), 'rune%d' % (i % 4), rot=(0, -math.degrees(a), 0))
    c2 = r.g('circle2_spinr', (0, 0.5, 0)); ring(c2, (0, 0.5, 0), 5.0, 6, 0.2, 0.4, 'e_purple'); ring(c2, (0, 0.5, 0), 5.0, 6, 0.2, 0.4, 'e_purple', phase=math.pi / 6)
    fl = r.g('fly_spin_fast', (0, 16, 0))
    for i in range(6):
        a = 2 * math.pi * i / 6; y = 8 + i * 3.5
        fr = fl.g('rn%d_bob' % i, (8.5 * math.cos(a), y, 8.5 * math.sin(a)))
        fr.cbox((8.5 * math.cos(a), y, 8.5 * math.sin(a)), (2.0, 2.0, 0.3), 'rune%d' % (i % 4), rot=(0, -math.degrees(a) - 90, 0))
    o = r.g('orb_pulse_bob', (0, 37, 0)); sphere(o, (0, 37, 0), 1.0, 'e_purple')
    return [r]

@item('spell_rainbow_dragon_divine', 'RAINBOW')
def _():
    r = ROOT(); s = r.g('dragon_spinr_slow', (0, 24, 0))
    dragon_serpent(s, 'rb_dragon', 'scale_white', 'pearl', 'diamond', 'eye_rainbow', r=10.5, y0=0, y1=36, turns=1.6, seg=22, size=2.2, wing='feather_rainbow')
    return [r]

@item('spell_star_storm_divine', 'RAINBOW')
def _():
    r = ROOT()
    for k in range(3):
        y = 6 + k * 12
        o = r.g('lvl%d_%s' % (k, 'spin' if k % 2 == 0 else 'spinr'), (0, y, 0))
        for i in range(5):
            a = 2 * math.pi * i / 5 + k
            if i % 2: star(o, (9 * math.cos(a), y, 9 * math.sin(a)), 2.2, 0.5, 'e_gold' if k != 1 else 'e_white', core='diamond')
            else: o.cbox((9 * math.cos(a), y, 9 * math.sin(a)), (1.8, 1.8, 0.3), 'rune%d' % ((i + k) % 4), rot=(0, -math.degrees(a) - 90, 0))
        ring(o, (0, y, 0), 9, 20, 0.15, 0.15, 'e_white', gap=0.4)
    t = r.g('topstar_spin_bob', (0, 38, 0)); star(t, (0, 38, 0), 3.0, 0.8, 'rainbow', core='e_white')
    return [r]

# ======================================================= AURAS
@item('aura_divine', 'RAINBOW')
def _():
    r = ROOT()
    for k, (y, rad, tag) in enumerate(((0.4, 8.5, 'spin'), (12, 9.5, 'spinr'), (24, 8.0, 'spin_slow'))):
        g = r.g('r%d_%s' % (k, tag), (0, y, 0), (k * 8, 0, -k * 6)); ring(g, (0, y, 0), rad, 26, 0.4, 0.6, 'rainbow'); ring(g, (0, y, 0), rad - 0.7, 26, 0.2, 0.2, 'e_white')
    c = r.g('crystals_spin_fast', (0, 14, 0))
    for i in range(6):
        a = 2 * math.pi * i / 6; cc = c.g('c%d_bob' % i, (10.5 * math.cos(a), 10 + (i % 3) * 4, 10.5 * math.sin(a)))
        y = 10 + (i % 3) * 4; cc.cbox((10.5 * math.cos(a), y, 10.5 * math.sin(a)), (1.3, 3.2, 1.3), ('diamond', 'rose', 'amethyst')[i % 3], rot=(0, 45, 0))
        cc.cbox((10.5 * math.cos(a), y, 10.5 * math.sin(a)), (0.8, 4.0, 0.8), 'e_white', rot=(0, 45, 0))
    return [r]

@item('aura_seraph', 'GOLD')
def _():
    r = ROOT(); g = r.g('ring_spin', (0, 12, 0)); ring(g, (0, 12, 0), 8.5, 28, 0.8, 0.8, 'e_gold'); ring(g, (0, 12, 0), 9.4, 28, 0.3, 0.3, 'e_white')
    for i in range(12):
        a = 2 * math.pi * i / 12; x, z = 7 * math.cos(a), 7 * math.sin(a); y = (i * 5) % 26
        f = r.g('rise%d_f_sway' % i, (x, y, z)); f.cbox((x, y, z), (1.0, 3.4, 0.3), 'feather_gold' if i % 3 else 'feather_white', rot=(0, -math.degrees(a), 25))
    g2 = r.g('base_spinr_slow', (0, 0.3, 0)); ring(g2, (0, 0.3, 0), 6.5, 22, 0.2, 0.6, 'gold'); ring(g2, (0, 0.4, 0), 5.0, 8, 0.2, 0.5, 'e_gold')
    return [r]

@item('aura_divine_sun', 'GOLD')
def _():
    r = ROOT(); s = r.g('sun_spinz_slow', (0, 16, 7))
    vring(s, (0, 16, 7), 7.0, 24, 1.0, 1.3, 'gold'); vring(s, (0, 16, 7.3), 5.6, 20, 0.5, 0.6, 'e_gold')
    s.cbox((0, 16, 7.6), (9, 9, 0.4), 'e_orange', rot=(0, 0, 45)); s.cbox((0, 16, 7.5), (9.5, 9.5, 0.4), 'e_gold')
    rays(s, (0, 16, 7), 7.8, 17, 20, 1.3, 0.6, 'gold_plain', 'e_gold')
    c = r.g('core_pulse', (0, 16, 7.2)); c.cbox((0, 16, 7.2), (5, 5, 0.3), 'core_white', rot=(0, 0, 45))
    s2 = r.g('rays2_spinzr', (0, 16, 7.8)); rays(s2, (0, 16, 7.8), 6, 13, 12, 0.5, 0.3, 'e_white')
    return [r]

@item('aura_divine_dragon', 'RAINBOW')
def _():
    r = ROOT(); s = r.g('dragon_spin', (0, 24, 0))
    dragon_serpent(s, 'gd', 'scale_gold', 'gold_plain', 'pearl', 'eye_rainbow', r=8.5, y0=-0.5, y1=20, turns=2.2, seg=26, size=2.0)
    g = r.g('base_spinr', (0, 0.3, 0)); ring(g, (0, 0.3, 0), 10, 30, 0.2, 0.6, 'rainbow', gap=0.8)
    return [r]

@item('aura_tempest', 'FLICKER')
def _():
    r = ROOT()
    for k in range(6):
        y = k * 6; rad = 4.5 + k * 1.6
        g = r.g('t%d_%s' % (k, 'spin_fast' if k % 2 == 0 else 'spin'), (0, y, 0))
        for i in range(6 + k):
            a = 2 * math.pi * i / (6 + k) + k * 0.5
            cloud(g, (rad * math.cos(a), y, rad * math.sin(a)), 1.2 + k * 0.12, 'dark_cloud' if (i + k) % 3 == 0 else 'cloud_dark')
    for i in range(3):
        a = 2 * math.pi * i / 3; b = r.g('bolt%d_flicker' % i, (9 * math.cos(a), 30, 9 * math.sin(a))); bolt(b, (9 * math.cos(a), 30, 9 * math.sin(a)), 12)
    return [r]

@item('aura_supernova', 'FLICKER')
def _():
    r = ROOT(); c = r.g('core_pulse', (0, 1.5, 0)); sphere(c, (0, 1.5, 0), 1.6, 'core_white', 'e_gold')
    for k, (rad, m) in enumerate(((5, 'e_orange'), (8, 'e_pink'), (11, 'e_white'))):
        w = r.g('w%d_pulse_%s' % (k, 'spin' if k % 2 else 'spinr'), (0, 0.4 + k * 0.2, 0)); ring(w, (0, 0.4 + k * 0.2, 0), rad, 20 + k * 6, 0.4, 0.8, m, gap=0.85)
    rs = r.g('rays_spin_slow', (0, 0.5, 0))
    for i in range(12):
        a = 2 * math.pi * i / 12; L = 9 if i % 2 else 13
        rs.cbox((L / 2 * math.cos(a), 0.5, L / 2 * math.sin(a)), (L, 0.3, 0.8), 'e_gold', rot=(0, -math.degrees(a), 0))
    sp = r.g('sparks_flicker_spin', (0, 6, 0))
    for i in range(10):
        a = 2 * math.pi * i / 10; sp.cbox((7 * math.cos(a), 3 + (i * 3) % 12, 7 * math.sin(a)), (0.6, 0.6, 0.6), 'e_white', rot=(45, 45, 0))
    return [r]

@item('aura_rainbow_divine', 'RAINBOW')
def _():
    r = ROOT()
    for k in range(3):
        g = r.g('r%d_%s' % (k, ('spin', 'spinr', 'spin_fast')[k]), (0, 14, 0), (30 + k * 40, k * 60, 0)); ring(g, (0, 14, 0), 10 - k, 26, 0.5, 0.5, 'rainbow'); gem(g, (10 - k, 14, 0), 1.2, ('diamond', 'rose', 'topaz')[k])
    c = r.g('cr_spin_slow', (0, 2, 0))
    for i in range(8):
        a = 2 * math.pi * i / 8; c.cbox((7 * math.cos(a), 1.5, 7 * math.sin(a)), (1.2, 3 + (i % 3), 1.2), ('diamond', 'amethyst', 'rose', 'sapphire')[i % 4], rot=(10, 45, 10))
    return [r]

@item('aura_cosmic_divine', 'RAINBOW')
def _():
    r = ROOT(); g = r.g('galaxy_spin_slow', (0, 0.3, 0))
    g.cbox((0, 0.4, 0), (3, 0.4, 3), 'core_white', rot=(0, 45, 0))
    for arm in range(3):
        for k in range(14):
            t = k / 13; a = arm * 2 * math.pi / 3 + t * 3.6; rad = 1.5 + t * 11
            g.cbox((rad * math.cos(a), 0.35, rad * math.sin(a)), (1.6 - t, 0.25, 1.6 - t), ('e_purple', 'e_pink', 'e_blue', 'e_white')[k % 4], rot=(0, -math.degrees(a), 0))
    st = r.g('stars_spinr', (0, 10, 0))
    for i in range(10):
        a = 2 * math.pi * i / 10; star(st, (10 * math.cos(a), 3 + (i * 5) % 22, 10 * math.sin(a)), 1.2, 0.3, 'e_white', plane='xz')
    return [r]

@item('aura_arcane_rift', 'PULSE')
def _():
    r = ROOT(); f = r.g('rift_pulse', (0, 16, 7))
    pts = [(0, 32), (-3, 26), (-2, 20), (-5, 14), (-2, 6), (0, 1), (2, 7), (5, 13), (2, 20), (3, 27), (0, 32)]
    for (x1, y1), (x2, y2) in zip(pts, pts[1:]):
        L = math.hypot(x2 - x1, y2 - y1); ang = math.degrees(math.atan2(y2 - y1, x2 - x1)) - 90
        f.cbox(((x1 + x2) / 2, (y1 + y2) / 2, 7), (1.6, L + 0.8, 1.2), 'amethyst', rot=(0, 0, ang))
        f.cbox(((x1 + x2) / 2, (y1 + y2) / 2, 6.6), (0.6, L + 0.6, 0.4), 'e_pink', rot=(0, 0, ang))
    for y, w in ((28, 2.5), (22, 3.8), (16, 6), (10, 5), (4, 2.6)): f.cbox((0, y, 7.4), (w, 6.2, 0.4), 'void')
    for i in range(6):
        a = i; f.cbox((((i * 5) % 9) - 4.5, 3 + i * 5, 8.5), (1.2, 2.0, 1.2), 'amethyst', rot=(20 * i, 30 * i, 15 * i))
    o = r.g('runes_spin', (0, 14, 0))
    for i in range(6):
        a = 2 * math.pi * i / 6; o.cbox((9 * math.cos(a), 14 + math.sin(a) * 4, 9 * math.sin(a)), (2, 2, 0.3), 'rune%d' % (i % 4), rot=(0, -math.degrees(a) - 90, 0))
    return [r]

@item('aura_heaven_light_divine', 'RAINBOW')
def _():
    r = ROOT(); hl = halo(r, 'halo_spin_slow', 42, 8.0, 'e_white', 26); ring(hl, (0, 42, 0), 9.0, 26, 0.4, 0.4, 'rainbow')
    b = r.g('beams_spinr_slow', (0, 20, 0))
    for i in range(8):
        a = 2 * math.pi * i / 8; x, z = 8 * math.cos(a), 8 * math.sin(a)
        bb = b.g('beam%d_pulse' % i, (x, 21, z)); bb.cbox((x, 21, z), (0.8, 40, 0.8), 'e_white' if i % 2 else 'e_gold')
    g = r.g('glow_pulse', (0, 0.3, 0)); ring(g, (0, 0.3, 0), 8, 26, 0.2, 1.2, 'e_gold')
    for i in range(6):
        a = 2 * math.pi * i / 6; gem(hl, (8 * math.cos(a), 42, 8 * math.sin(a)), 1.0, 'pearl')
    return [r]

@item('aura_rainbow_helix_divine', 'RAINBOW')
def _():
    r = ROOT(); h = r.g('helix_spin', (0, 16, 0))
    for s in (0, math.pi):
        for k in range(26):
            t = k / 25; a = s + t * 4 * math.pi; y = t * 32
            h.cbox((8 * math.cos(a), y, 8 * math.sin(a)), (1.3, 1.3, 1.3), 'rainbow' if k % 3 else 'e_white', rot=(45, -math.degrees(a), 45))
    for k in range(9):
        t = k / 8; a = t * 4 * math.pi; y = t * 32
        h.cbox((0, y, 0), (16, 0.25, 0.25), 'e_white', rot=(0, -math.degrees(a), 0))
    return [r]

# ======================================================= MASCOTAS
def mini_dragon(p, body, belly, wingmat, horn, eye, tail_tip):
    p.cbox((0, 4, 0), (3.6, 3.2, 5.0), body); p.cbox((0, 3.0, 0), (3.0, 1.4, 4.4), belly)
    hd = p.g('head_bob', (0, 6, -2.5))
    hd.cbox((0, 6.4, -3.5), (3.2, 2.8, 3.0), body); hd.cbox((0, 5.8, -5.5), (2.2, 1.6, 2.0), body); hd.cbox((0, 5.1, -5.4), (2.0, 0.5, 1.8), belly)
    for sx in (-1, 1):
        hd.cbox((sx * 1.62, 6.8, -4.2), (0.2, 0.8, 0.8), eye)
        hd.cbox((sx * 1.0, 8.4, -2.6), (0.6, 2.0, 0.6), horn, rot=(-35, 0, -sx * 10))
        p.cbox((sx * 1.3, 2.0, -1.5), (1.0, 1.6, 1.0), body); p.cbox((sx * 1.3, 2.0, 1.5), (1.0, 1.6, 1.0), body)
        w = p.g('wing%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.8, 5.4, 0))
        feather_fan(w, (sx * 1.8, 5.4, 0.0), 4, 5.0, 60, wingmat, sx, w=1.6, th=0.3, start=0)
    t = p.g('tail_sway', (0, 3.8, 2.5))
    for k in range(5): t.cbox((0, 3.8 - k * 0.2, 3.0 + k * 1.2), (1.6 - k * 0.25, 1.4 - k * 0.2, 1.4), body)
    gem(t, (0, 3.0, 9.0), 0.9, tail_tip)
    for k in range(4): p.cbox((0, 5.8, -1.5 + k * 1.2), (0.4, 0.8, 0.6), horn, rot=(45, 0, 0))

@item('pet_divine_dragon', 'RAINBOW')
def _():
    p = PET(); mini_dragon(p, 'scale_gold', 'gold_plain', 'feather_gold', 'pearl', 'eye_rainbow', 'diamond')
    halo(p, 'halo_spin', 10.5, 2.4, 'rainbow', 12)
    return [p]

@item('pet_rainbow_dragon_divine', 'RAINBOW')
def _():
    p = PET(); mini_dragon(p, 'scale_white', 'pearl', 'feather_rainbow', 'diamond', 'eye_cyan', 'rose')
    o = p.g('sp_spin_fast', (0, 5, 0))
    for i in range(4):
        a = i * math.pi / 2; o.cbox((5 * math.cos(a), 5 + (i % 2), 5 * math.sin(a)), (0.6, 0.6, 0.6), 'rainbow', rot=(45, 45, 0))
    return [p]

@item('pet_seraph', 'RAINBOW')
def _():
    p = PET(); c = p.g('orb_pulse', (0, 4, 0)); sphere(c, (0, 4, 0), 1.8, 'core_white', 'e_gold')
    gem(c, (0, 4, 0), 2.0, 'pearl')
    for k, (y, ln) in enumerate(((6.0, 4.0), (4.0, 5.5), (2.0, 4.0))):
        for sx in (-1, 1):
            w = p.g('w%d%s_flap%s' % (k, 'r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.5, y, 0.5))
            feather_fan(w, (sx * 1.5, y, 0.5), 4, ln, 40, 'feather_white', sx, w=1.0, th=0.3, start=(30 if k == 0 else -15 if k == 1 else -55))
    halo(p, 'halo_spin', 8.0, 2.0, 'e_gold', 12)
    return [p]

@item('pet_storm_spirit', 'FLICKER')
def _():
    p = PET(); cloud(p, (0, 4.5, 0), 2.8, 'dark_cloud'); cloud(p, (0, 5.5, 0.5), 2.0, 'cloud_dark')
    for sx in (-1, 1): p.cbox((sx * 1.1, 4.8, -2.6), (0.9, 1.4, 0.3), 'bolt')
    p.cbox((0, 3.6, -2.5), (1.6, 0.4, 0.3), 'bolt')
    b = p.g('tail_flicker', (0, 2.5, 0)); bolt(b, (0, 2.6, 0), 4.0)
    for i in range(3):
        r = p.g('fall%d_drop' % i, (-1 + i, 2, 0.5)); r.cbox((-1 + i, 2, 0.5), (0.25, 0.9, 0.25), 'e_cyan')
    s = p.g('spark_spin_fast', (0, 5, 0))
    for i in range(3):
        a = i * 2.1; s.cbox((3.6 * math.cos(a), 5, 3.6 * math.sin(a)), (0.5, 0.5, 0.5), 'e_cyan', rot=(45, 0, 45))
    return [p]

@item('pet_mini_planet', 'PULSE')
def _():
    p = PET(); pl = p.g('planet_spin_slow', (0, 4, 0)); sphere(pl, (0, 4, 0), 2.6, 'planet_earth')
    for (x, y, z) in ((1.5, 5.5, -1.2), (-1.8, 3, 1.4), (0.6, 2.2, 1.9)): pl.cbox((x, y, z), (1.4, 0.8, 1.2), 'cloud')
    rg = p.g('ring_spinr', (0, 4, 0), (18, 0, 10)); ring(rg, (0, 4, 0), 4.2, 16, 0.25, 1.2, 'planet_gas'); ring(rg, (0, 4, 0), 5.0, 18, 0.2, 0.4, 'e_cyan', gap=0.7)
    m = p.g('moon_spin_fast', (0, 4, 0), (-12, 0, 0)); sphere(m, (6.0, 4, 0), 0.7, 'planet_ice')
    return [p]

@item('pet_trophy', 'GOLD')
def _():
    p = PET(); p.cbox((0, 0.8, 0), (3.6, 1.0, 3.6), 'obsidian'); p.cbox((0, 1.6, 0), (2.8, 0.6, 2.8), 'gold')
    p.cbox((0, 2.6, 0), (1.0, 1.6, 1.0), 'gold'); p.cbox((0, 3.6, 0), (2.0, 0.5, 2.0), 'gold_dark')
    for k, w in enumerate((2.4, 3.0, 3.4, 3.6, 3.6)): p.cbox((0, 4.2 + k * 0.7, 0), (w, 0.75, w), 'gold')
    p.cbox((0, 7.6, 0), (3.2, 0.4, 3.2), 'gold_dark'); p.cbox((0, 7.5, 0), (2.6, 0.3, 2.6), 'black')
    for sx in (-1, 1):
        p.cbox((sx * 2.4, 6.4, 0), (0.6, 2.4, 0.6), 'gold'); p.cbox((sx * 2.1, 7.4, 0), (1.0, 0.6, 0.6), 'gold'); p.cbox((sx * 2.1, 5.3, 0), (1.0, 0.6, 0.6), 'gold')
    s = p.g('star_spin_bob', (0, 10, 0)); star(s, (0, 10, 0), 2.2, 0.6, 'gold_plain', core='diamond')
    p.cbox((0, 5.2, -1.85), (1.4, 1.4, 0.3), 'ruby', rot=(0, 0, 45))
    p.cbox((0, 0.8, -1.85), (2.4, 0.5, 0.2), 'gold')
    return [p]

@item('pet_angel_divine', 'RAINBOW')
def _():
    p = PET(); p.cbox((0, 6.2, 0), (3.0, 3.0, 3.0), 'skin'); p.box((-1.6, 6.6, -1.6), (1.6, 7.9, 1.6), 'gold_plain')
    for sx in (-1, 1): p.cbox((sx * 0.7, 6.2, -1.55), (0.5, 0.6, 0.2), 'eye_cyan')
    p.cbox((0, 3.2, 0), (2.4, 3.0, 2.0), 'robe'); p.cbox((0, 1.8, 0), (3.0, 1.2, 2.4), 'robe'); p.cbox((0, 4.0, 0), (2.6, 0.4, 2.2), 'gold')
    for sx in (-1, 1):
        p.cbox((sx * 1.6, 3.6, 0), (0.8, 2.2, 0.8), 'robe', rot=(0, 0, sx * 15))
        w = p.g('w%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 0.8, 4.2, 1.2))
        feather_fan(w, (sx * 0.8, 4.2, 1.2), 5, 4.5, 70, 'feather_rainbow', sx, w=1.1, th=0.3, start=-10)
    halo(p, 'halo_spin_bob', 9.2, 1.8, 'rainbow', 12)
    return [p]

@item('pet_arcane_owl', 'PULSE')
def _():
    p = PET(); p.cbox((0, 3.6, 0), (3.6, 4.0, 3.2), 'owl'); p.cbox((0, 3.2, -1.5), (2.6, 2.8, 0.4), 'owl_belly')
    h = p.g('head_sway', (0, 6, 0)); h.cbox((0, 6.8, 0), (4.0, 2.8, 3.4), 'owl')
    for sx in (-1, 1):
        h.cbox((sx * 1.0, 6.9, -1.75), (1.6, 1.6, 0.2), 'eye_purple'); h.cbox((sx * 1.6, 8.6, 0), (0.7, 1.4, 0.7), 'owl', rot=(0, 0, -sx * 20))
        w = p.g('w%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.9, 4.6, 0)); w.cbox((sx * 2.2, 3.6, 0.2), (0.6, 3.2, 2.6), 'owl', rot=(0, 0, sx * 8))
        p.cbox((sx * 0.8, 1.4, -0.4), (0.7, 0.6, 1.2), 'beak')
    h.cbox((0, 6.2, -1.9), (0.7, 0.8, 0.5), 'beak', rot=(0, 45, 0))
    p.cbox((0, 2.2, 1.8), (2.4, 1.0, 1.4), 'owl', rot=(25, 0, 0))
    r = p.g('rune_spin_bob', (0, 11.0, 0)); r.cbox((0, 11, 0), (2.4, 2.4, 0.3), 'rune1'); vring(r, (0, 11, 0), 1.8, 10, 0.2, 0.3, 'e_purple')
    return [p]

@item('pet_star_spirit_divine', 'RAINBOW')
def _():
    p = PET(); s = p.g('star_sway_bob', (0, 4.5, 0)); star(s, (0, 4.5, 0), 4.6, 2.0, 'gold_plain', core='topaz')
    for sx in (-1, 1): s.cbox((sx * 0.7, 4.9, -1.3), (0.5, 0.8, 0.3), 'black')
    s.cbox((0, 4.0, -1.3), (1.0, 0.3, 0.3), 'black')
    for k, (tag, tilt) in enumerate((('spin', (60, 0, 0)), ('spinr', (-50, 0, 30)))):
        g = p.g('r%d_%s' % (k, tag), (0, 4.5, 0), tilt); ring(g, (0, 4.5, 0), 4.0 + k * 0.8, 16, 0.25, 0.25, 'rainbow')
    return [p]

# ======================================================= ARMADURAS
def armor_set(style):
    gold = 'gold'; base = 'marble' if style == 'celestial' else 'scale_gold'; trim = 'gold' if style == 'celestial' else 'crimson'
    gemm = 'diamond' if style == 'celestial' else 'ruby'; eyem = 'e_cyan' if style == 'celestial' else 'eye_red'
    # --- casco
    h = G('head', (0, 24, 0))
    h.box((-4.6, 24.2, -4.6), (4.6, 32.6, 4.6), base)
    h.box((-4.75, 27.8, -4.8), (4.75, 29.0, -4.5), trim)
    h.box((-4.0, 29.0, -4.85), (-0.6, 30.0, -4.55), eyem); h.box((0.6, 29.0, -4.85), (4.0, 30.0, -4.55), eyem)
    h.box((-0.6, 24.4, -4.9), (0.6, 30.6, -4.55), gold)
    gem(h, (0, 31.4, -4.9), 1.1, gemm)
    ring(h, (0, 32.4, 0), 4.65, 16, 0.6, 0.4, gold)
    if style == 'celestial':
        for sx, nm in ((-1, 'crestr_flapr'), (1, 'crestl_flapl')):
            w = h.g(nm, (sx * 4.6, 30.5, 1.0)); feather_fan(w, (sx * 4.6, 30.5, 1.0), 5, 5.5, 70, 'feather_white', sx, w=1.2, th=0.4, start=0, tilt=-20)
        halo(h, 'halo_spin_bob', 36.0, 3.6, 'e_white', 14)
    else:
        for sx in (-1, 1):
            hn = h.g('horn', (sx * 4, 31, 0))
            for k in range(5): hn.cbox((sx * (4.6 + k * 0.9), 31.8 + k * 1.1 - (k * k) * 0.08, -0.5 + k * 0.7), (1.6 - k * 0.22, 1.5, 1.6 - k * 0.22), 'obsidian' if k < 4 else 'ruby', rot=(-20, 0, -sx * 30))
        for k in range(5): h.cbox((0, 33.0 - k * 1.2, -1.5 + k * 1.6), (0.6, 1.4, 1.0), 'crimson', rot=(30, 0, 0))
        h.box((-3.6, 24.0, -5.4), (3.6, 25.4, -4.4), gold)
        for x in (-2.7, -0.9, 0.9, 2.7): h.cbox((x, 25.6, -5.2), (0.4, 0.9, 0.4), 'white', rot=(0, 0, 45))
    # --- pechera
    b = G('body', (0, 24, 0))
    b.box((-4.5, 12.4, -2.6), (4.5, 24.2, 2.6), base)
    b.box((-4.6, 13.0, -2.8), (4.6, 14.2, 2.8), trim); b.box((-4.6, 22.6, -2.75), (4.6, 23.4, 2.75), gold)
    b.box((-1.4, 14.2, -2.85), (1.4, 22.6, -2.6), gold)
    core = b.g('core_pulse', (0, 19.5, -3.0)); gem(core, (0, 19.5, -3.0), 2.0, gemm); core.cbox((0, 19.5, -3.1), (1.2, 1.2, 0.2), 'core_white', rot=(0, 0, 45))
    for sx in (-1, 1):
        b.cbox((sx * 2.8, 18.0, -2.75), (1.4, 6.0, 0.3), eyem, rot=(0, 0, sx * 18))
        b.cbox((sx * 2.4, 21.5, -2.9), (2.6, 1.4, 0.4), gold, rot=(0, 0, -sx * 20))
    b.box((-3.6, 14.0, 2.6), (3.6, 22.0, 3.1), trim)
    if style == 'dragon':
        for k in range(5): b.cbox((0, 22.5 - k * 2.0, 3.4), (0.6, 1.3, 1.4), 'obsidian', rot=(45, 0, 0))
        b.cbox((0, 19.5, -2.95), (5.0, 3.0, 0.3), 'scale_red', rot=(0, 0, 45))
    else:
        for sx in (-1, 1):
            w = b.g('backw%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.0, 21, 3.1))
            feather_fan(w, (sx * 1.0, 21, 3.2), 4, 4.0, 50, 'feather_white', sx, w=1.0, th=0.3, start=-20)
    # --- brazos (derecho = x negativo)
    ar = G('right_arm', (-5, 22, 0))
    ar.box((-8.5, 12.3, -2.5), (-3.5, 20.0, 2.5), base)
    ar.box((-8.7, 12.0, -2.7), (-3.4, 14.6, 2.7), gold)
    ar.box((-8.7, 15.8, -2.65), (-3.4, 16.6, 2.65), trim)
    gem(ar, (-8.9, 13.3, 0), 0.9, gemm)
    sh = ar.g('pauldron', (-6, 24, 0))
    sh.box((-9.4, 21.0, -3.2), (-3.4, 24.8, 3.2), base); sh.box((-9.6, 20.4, -3.3), (-3.6, 21.2, 3.3), gold)
    if style == 'celestial':
        for k in range(3): sh.cbox((-9.6 - k * 0.3, 22.8 - k * 1.3, 0), (1.6, 0.8, 6.2 - k), 'feather_white', rot=(0, 0, -25 - k * 10))
        gem(sh, (-6.5, 25.2, 0), 1.0, 'diamond')
    else:
        for k in range(3): sh.cbox((-8.0 + k * 1.6, 25.6 + (1 - abs(k - 1)) * 0.8, 0), (0.8, 2.8, 0.8), 'obsidian', rot=(0, 0, 20 - k * 20))
        for z in (-1.6, 0, 1.6): ar.cbox((-6.0 + 0.0, 11.4, z - 1.6 + 1.6), (0.5, 1.2, 0.5), 'white', rot=(0, 0, 0))
    al = mirror_x(ar, 'right_arm', 'left_arm')
    # --- piernas
    lr = G('right_leg', (-1.9, 12, 0))
    lr.box((-4.4, 3.5, -2.5), (0.4, 12.2, 2.5), base)
    lr.box((-4.6, 0.0, -3.2), (0.6, 3.6, 2.6), gold if style == 'celestial' else 'obsidian')
    lr.box((-4.6, 7.0, -2.75), (0.6, 8.2, 2.7), trim)
    lr.cbox((-2.0, 9.6, -2.7), (2.4, 2.0, 0.4), gold, rot=(0, 0, 45))
    gem(lr, (-2.0, 9.6, -3.0), 0.8, gemm)
    if style == 'celestial':
        w = lr.g('ankle_flapr', (-4.6, 2.5, 0)); feather_fan(w, (-4.6, 2.5, 0.5), 3, 3.2, 40, 'feather_white', -1, w=0.9, th=0.3, start=0)
    else:
        for z in (-3.6, ): [lr.cbox((x, 0.5, -3.6), (0.5, 0.8, 1.0), 'white', rot=(30, 0, 0)) for x in (-3.6, -2.0, -0.4)]
        lr.cbox((-4.7, 6.0, 0), (0.5, 2.6, 0.6), 'obsidian', rot=(0, 0, 20))
    ll = mirror_x(lr, 'right_leg', 'left_leg')
    return h, b, (ar, al), (lr, ll)

for style, key in (('celestial', 'armor_celestial_divine'), ('dragon', 'armor_dragon_god_divine')):
    def mk(style=style):
        return armor_set(style)
    glow = 'RAINBOW' if style == 'celestial' else 'FLICKER'
    D[key + '_head'] = ((lambda mk=mk: [mk()[0]]), glow)
    D[key + '_chest'] = ((lambda mk=mk: [mk()[1]]), glow)
    D[key + '_arm'] = ((lambda mk=mk: list(mk()[2])), glow)
    D[key + '_leg'] = ((lambda mk=mk: list(mk()[3])), glow)

# ======================================================= COLECCIÓN FÉNIX DIVINO (v3.3)
def phoenix_feathers(g, base, side, n, length, spread, start=-10, tilt=0, w=1.4):
    """Abanico de plumas en tres capas: oro por fuera, fuego en medio y arcoíris en las puntas."""
    feather_fan(g, base, n, length, spread, 'feather_gold', side, tilt=tilt, w=w, start=start)
    feather_fan(g, (base[0], base[1] - 0.2, base[2] + 0.35), n - 1, length * 0.78, spread * 0.85, 'fire', side, tilt=tilt, w=w * 0.85, th=0.4, start=start + 4)
    feather_fan(g, (base[0], base[1] - 0.3, base[2] + 0.7), max(2, n - 2), length * 0.5, spread * 0.6, 'feather_rainbow', side, tilt=tilt, w=w * 0.7, th=0.35, start=start + 8)

def flame(g, c, h, w=1.2, mat='fire', tip='e_orange'):
    x, y, z = c
    g.cbox((x, y + h * 0.3, z), (w, h * 0.6, w), mat, rot=(0, 45, 0))
    g.cbox((x, y + h * 0.7, z), (w * 0.6, h * 0.45, w * 0.6), tip, rot=(0, 45, 0))
    g.cbox((x, y + h * 0.95, z), (w * 0.3, h * 0.25, w * 0.3), 'e_gold', rot=(0, 45, 0))

@item('hat_phoenix_crown_divine', 'FLICKER')
def _():
    h = HEAD(); crown(h, 31.2, 4.7, 'gold', 'scale_red', ['ruby', 'topaz', 'ruby', 'diamond'], n=10, spike=2.4)
    f = h.g('flames_flicker', (0, 34, 0))
    for i in range(10):
        a = 2 * math.pi * i / 10; flame(f, (4.9 * math.cos(a), 33.6, 4.9 * math.sin(a)), 3.4 if i % 2 == 0 else 2.4, 0.9)
    # cabeza de fénix al frente, con cresta
    p = h.g('phoenix_bob', (0, 36, -4.6))
    p.cbox((0, 35.6, -4.8), (2.0, 2.0, 2.0), 'scale_red'); p.cbox((0, 35.2, -6.2), (0.9, 0.7, 1.4), 'gold', rot=(15, 0, 0))
    for sx in (-1, 1): p.cbox((sx * 1.02, 35.9, -5.2), (0.2, 0.5, 0.5), 'eye_gold')
    for k in range(4): p.cbox((0, 37.0 + k * 0.6, -4.4 + k * 0.7), (0.4, 1.4, 0.4), ('fire', 'e_orange', 'feather_gold', 'e_gold')[k], rot=(-30 - k * 10, 0, 0))
    for sd, nm in ((-1, 'wr_flapr'), (1, 'wl_flapl')):
        w = h.g(nm, (sd * 1.0, 35.6, -4.4)); phoenix_feathers(w, (sd * 1.0, 35.6, -4.4), sd, 5, 4.2, 70, start=0, w=1.0)
    halo(h, 'halo_spin_slow', 39.5, 3.0, 'e_orange', 14)
    return [h]

@item('acc_phoenix_plume_divine', 'FLICKER')
def _():
    h = HEAD()
    ring(h, (0, 30.6, 0), 4.45, 16, 0.7, 0.4, 'gold')
    for sx in (-1, 1): gem(h, (sx * 4.55, 30.6, -1.0), 0.9, 'ruby')
    # penacho que cae hacia atrás desde el lado derecho
    pl = h.g('plume_sway', (-4.4, 31.0, 1.0))
    for k in range(7):
        y = 31.0 + k * 0.9; z = 1.0 + k * 1.1
        pl.cbox((-4.6 - k * 0.15, y, z), (0.5, 3.2 - k * 0.15, 1.2), ('feather_gold', 'fire', 'feather_rainbow')[k % 3], rot=(-40 - k * 6, 0, 10))
    pl.cbox((-4.5, 31.0, 1.0), (1.2, 1.2, 1.2), 'gold', rot=(0, 45, 0))
    # brasas que suben del penacho
    for i in range(3):
        e = h.g('ember%d_rise%d' % (i, i), (-4.8 + i * 0.4, 34 + i, 3 + i)); e.cbox((-4.8 + i * 0.4, 34 + i, 3 + i), (0.5, 0.5, 0.5), 'e_orange', rot=(45, 45, 0))
    # pluma pequeña al otro lado para equilibrar
    w = h.g('wl_flapl', (4.4, 30.8, 0.8)); phoenix_feathers(w, (4.4, 30.8, 0.8), 1, 4, 3.4, 55, start=10, tilt=-20, w=0.9)
    return [h]

@item('pet_phoenix_divine', 'FLICKER')
def _():
    p = PET()
    p.cbox((0, 4.4, 0), (2.8, 2.8, 3.6), 'scale_red'); p.cbox((0, 3.7, -0.4), (2.2, 1.6, 2.8), 'feather_gold')
    hd = p.g('head_bob', (0, 6.5, -1.6))
    hd.cbox((0, 6.9, -2.0), (2.2, 2.2, 2.2), 'scale_red'); hd.cbox((0, 6.6, -3.5), (0.9, 0.7, 1.2), 'gold', rot=(15, 0, 0))
    for sx in (-1, 1): hd.cbox((sx * 1.12, 7.2, -2.4), (0.2, 0.6, 0.6), 'eye_gold')
    for k in range(4): hd.cbox((0, 8.3 + k * 0.5, -1.6 + k * 0.6), (0.4, 1.3, 0.4), ('fire', 'e_orange', 'feather_gold', 'e_gold')[k], rot=(-25 - k * 12, 0, 0))
    for sx in (-1, 1):
        w = p.g('w%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.4, 5.4, 0))
        phoenix_feathers(w, (sx * 1.4, 5.4, 0.0), sx, 5, 5.2, 65, start=-5, w=1.3)
        p.cbox((sx * 0.7, 2.6, -0.2), (0.4, 1.2, 0.4), 'gold')
    t = p.g('tail_sway', (0, 4.2, 1.8))
    for k in range(5):
        for sx in (-1, 0, 1):
            t.cbox((sx * (0.6 + k * 0.25), 4.0 - k * 0.45, 2.6 + k * 1.1), (0.6, 0.35, 1.6), ('feather_gold', 'fire', 'feather_rainbow', 'fire', 'e_orange')[k], rot=(18, sx * 12, 0))
    f = p.g('embers_spin_fast', (0, 4, 0))
    for i in range(4):
        a = i * math.pi / 2; f.cbox((3.6 * math.cos(a), 4 + (i % 2), 3.6 * math.sin(a)), (0.5, 0.5, 0.5), 'e_orange', rot=(45, 45, 0))
    halo(p, 'halo_spin', 10.4, 1.6, 'e_gold', 12)
    return [p]

@item('aura_phoenix_divine', 'FLICKER')
def _():
    r = ROOT()
    base = r.g('fire_spin', (0, 0.3, 0)); ring(base, (0, 0.3, 0), 8.0, 26, 0.3, 0.8, 'ring_orange'); ring(base, (0, 0.4, 0), 6.8, 26, 0.25, 0.3, 'e_gold')
    fl = r.g('flames_flicker', (0, 0.5, 0))
    for i in range(14):
        a = 2 * math.pi * i / 14; flame(fl, (8.0 * math.cos(a), 0.5, 8.0 * math.sin(a)), 3.0 + (i % 3), 1.0)
    for i in range(10):
        a = 2 * math.pi * i / 10 + 0.3; x, z = 6.0 * math.cos(a), 6.0 * math.sin(a); y = (i * 3.3) % 28
        f = r.g('rise%d_f%d_sway' % (i, i), (x, y, z)); f.cbox((x, y, z), (0.9, 3.0, 0.3), ('feather_gold', 'fire', 'feather_rainbow')[i % 3], rot=(0, -math.degrees(a), 25))
    # fénix grande que gira alrededor del jugador
    ph = r.g('bird_spin_slow', (0, 18, 0))
    x0 = 10.0
    ph.cbox((x0, 18, 0), (1.8, 1.6, 3.2), 'scale_red'); ph.cbox((x0, 18.6, -2.0), (1.4, 1.4, 1.4), 'scale_red'); ph.cbox((x0, 18.4, -3.0), (0.6, 0.5, 0.9), 'gold')
    for sd, nm in ((-1, 'bwr_flapr'), (1, 'bwl_flapl')):
        w = ph.g(nm, (x0 + sd * 0.9, 18.4, 0)); phoenix_feathers(w, (x0 + sd * 0.9, 18.4, 0.0), sd, 4, 4.4, 50, start=-10, tilt=-60, w=1.1)
    for k in range(4): ph.cbox((x0, 17.8 - k * 0.2, 2.0 + k * 1.1), (1.2 - k * 0.2, 0.3, 1.4), ('feather_gold', 'fire', 'feather_rainbow', 'e_orange')[k])
    return [r]

@item('spell_phoenix_rebirth_divine', 'FLICKER')
def _():
    r = ROOT(); c = r.g('core_pulse', (0, 41, 0)); sphere(c, (0, 41, 0), 1.6, 'core_white', 'e_orange')
    gem(c, (0, 41, 0), 1.6, 'topaz')
    for sd, nm in ((-1, 'wr_flapr'), (1, 'wl_flapl')):
        w = r.g(nm, (sd * 1.4, 41.4, 0.4)); phoenix_feathers(w, (sd * 1.4, 41.4, 0.4), sd, 6, 6.5, 80, start=-20, w=1.4)
    rg = r.g('ring_spinz_slow', (0, 41, 0.6)); vring(rg, (0, 41, 0.6), 4.6, 18, 0.35, 0.35, 'e_gold')
    rg2 = r.g('ring2_spin', (0, 41, 0), (70, 0, 0)); ring(rg2, (0, 41, 0), 5.6, 20, 0.25, 0.25, 'e_orange', gap=0.6)
    for i in range(6):
        a = 2 * math.pi * i / 6; e = r.g('ember%d_fall%d' % (i, i), (3.5 * math.cos(a), 37, 3.5 * math.sin(a)))
        e.cbox((3.5 * math.cos(a), 37, 3.5 * math.sin(a)), (0.5, 0.9, 0.5), ('e_orange', 'fire', 'e_gold')[i % 3])
    return [r]
import designs_v37  # v3.7: nuevos
