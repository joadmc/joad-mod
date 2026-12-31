"""v3.7: cosméticos nuevos (regalo de Año Nuevo y uno nuevo de cada tipo). Diseños originales, cubo por cubo."""
import math
from bb import G, ring, vring, gem, sphere, star, rays, feather_fan, sword, cloud, bolt, mirror_x
import designs
from designs import D, item, HEAD, ROOT, PET, crown, halo, mini_dragon, flame

# ======================================================= REGALO AÑO NUEVO 2027
@item('hat_newyear_santa', 'GOLD')
def _():
    h = HEAD()
    ring(h, (0, 31.4, 0), 4.85, 16, 1.8, 1.0, 'fur_white')          # borde de piel
    c = h.g('cone_sway', (0, 32.4, 0))
    segs = [((0, 33.5, 0.1), (8.4, 2.2, 8.4), 0), ((0, 35.3, 0.7), (6.8, 2.0, 6.8), 10),
            ((0, 36.9, 1.7), (5.2, 1.8, 5.2), 24), ((0, 38.0, 3.0), (3.8, 1.6, 3.8), 42),
            ((0, 38.4, 4.5), (2.7, 1.5, 2.7), 64), ((0, 38.1, 5.8), (1.9, 1.4, 1.9), 86)]
    for i, (p, s, rx) in enumerate(segs):
        c.cbox(p, s, 'velvet_red', rot=(rx, 0, 0))
        if i in (1, 3): c.cbox((p[0], p[1] - s[1] * 0.42, p[2]), (s[0] * 1.02, 0.35, s[2] * 1.02), 'gold_plain', rot=(rx, 0, 0))
    pom = c.g('pompom_bob', (0, 37.6, 7.2)); sphere(pom, (0, 37.6, 7.2), 1.35, 'white')
    pom.cbox((0, 36.4, 7.2), (0.9, 0.9, 0.9), 'gold', rot=(0, 45, 0))  # cascabel
    # ramita de acebo al frente
    for k, (dx, a) in enumerate(((-2.6, 30), (-1.2, -30), (-1.9, 80))):
        h.cbox((dx, 32.3, -4.95), (1.6, 0.7, 0.25), 'pine', rot=(0, 0, a))
    for dx, dy in ((-1.9, 31.8), (-1.4, 32.5), (-2.4, 32.6)): gem(h, (dx, dy, -5.15), 0.55, 'ruby')
    # estrella dorada de Año Nuevo que gira sobre la punta
    s = h.g('star_spin_bob', (0, 40.6, 5.0)); star(s, (0, 40.6, 5.0), 1.3, 0.35, 'e_gold', core='topaz')
    return [h]

def burst(parent, name, c, r, mat, mat2, n=10):
    g = parent.g(name, c)
    rays(g, c, r * 0.2, r, n, 0.6, 0.6, mat, mat2)
    sphere(g, c, 0.9, mat)
    for i in range(n):
        a = 2 * math.pi * (i + 0.5) / n
        g.cbox((c[0] + r * 1.15 * math.cos(a), c[1] + r * 1.15 * math.sin(a), c[2]), (0.7, 0.7, 0.7), mat2, rot=(45, 0, 45))
    return g

@item('aura_newyear_fireworks', 'FLICKER')
def _():
    r = ROOT()
    # tres estallidos que suben y explotan sobre el jugador
    for i, (x, z, col, col2) in enumerate(((-7.5, 2.0, 'e_gold', 'e_orange'), (6.5, -1.5, 'e_pink', 'e_purple'), (0.5, 6.5, 'e_cyan', 'e_blue'))):
        f = r.g('fw%d_pulse_spinz_slow' % i, (x, 38 + i * 1.5, z))
        burst(f, 'b%d_flicker' % i, (x, 38 + i * 1.5, z), 4.6 - i * 0.4, col, col2)
        tr = r.g('trail%d_rise%d' % (i, i * 2), (x, 24, z))
        for k in range(4): tr.cbox((x, 22 + k * 1.6, z), (0.5, 1.3, 0.5), ('e_white', col, col2, 'e_gold')[k])
    # chispitas de bengala que giran a la altura de la cintura
    sp = r.g('sparks_spin_fast', (0, 14, 0))
    for i in range(12):
        a = 2 * math.pi * i / 12
        sp.cbox((7.0 * math.cos(a), 14 + (i % 3) * 0.7, 7.0 * math.sin(a)), (0.45, 0.45, 0.45), ('e_gold', 'e_white', 'e_orange')[i % 3], rot=(45, 0, 45))
    # aro dorado en el suelo con 2027 en estrellas
    rg = r.g('ring_spinr_slow', (0, 0.2, 0)); ring(rg, (0, 0.2, 0), 8.0, 24, 0.3, 0.5, 'e_gold', gap=0.6)
    for i in range(4):
        a = i * math.pi / 2 + math.pi / 4; star(rg, (8.0 * math.cos(a), 0.6, 8.0 * math.sin(a)), 1.0, 0.3, 'e_white', plane='xz')
    return [r]

# ======================================================= NUEVOS: uno de cada tipo
@item('hat_frost_crown', 'PULSE')
def _():
    h = HEAD()
    ring(h, (0, 31.6, 0), 4.75, 16, 1.4, 0.8, 'silver')
    ring(h, (0, 30.9, 0), 4.95, 16, 0.45, 0.45, 'scale_ice')
    for i in range(12):
        a = 2 * math.pi * i / 12; x, z = 4.8 * math.cos(a), 4.8 * math.sin(a)
        hh = (3.6, 1.8, 2.6)[i % 3]
        h.cbox((x, 32.3 + hh / 2, z), (0.9, hh, 0.9), 'diamond', rot=(0, -math.degrees(a), 0))
        h.cbox((x * 1.04, 32.3 + hh + 0.25, z * 1.04), (0.45, 0.6, 0.45), 'e_white', rot=(0, 45, 0))
    gem(h, (0, 32.6, -5.0), 1.1, 'sapphire')
    f = h.g('flake_spin_bob', (0, 38.2, 0))
    for k in range(3):
        f.cbox((0, 38.2, 0), (4.0, 0.4, 0.4), 'e_cyan', rot=(0, 0, k * 60))
    f.cbox((0, 38.2, 0), (0.9, 0.9, 0.5), 'diamond', rot=(0, 0, 45))
    return [h]

@item('aura_starfall_ring', 'RAINBOW')
def _():
    r = ROOT()
    o = r.g('ring_spin', (0, 12, 0), (8, 0, 0)); ring(o, (0, 12, 0), 9.0, 28, 0.5, 0.5, 'e_purple', gap=0.6)
    for i in range(6):
        a = 2 * math.pi * i / 6; star(o, (9.0 * math.cos(a), 12, 9.0 * math.sin(a)), 1.8, 0.45, ('e_gold', 'e_cyan', 'e_pink')[i % 3], plane='xz')
    for i in range(6):
        a = 2 * math.pi * i / 6 + 0.4
        s = r.g('star%d_fall%d_spin' % (i, i), (6.0 * math.cos(a), 30, 6.0 * math.sin(a)))
        star(s, (6.0 * math.cos(a), 30 - (i % 3) * 3, 6.0 * math.sin(a)), 1.2, 0.4, ('e_gold', 'e_white', 'e_cyan')[i % 3])
    return [r]

@item('spell_meteor_rain', 'FLICKER')
def _():
    r = ROOT()
    c = r.g('circle_spin_slow', (0, 0.15, 0)); ring(c, (0, 0.15, 0), 7.0, 24, 0.2, 0.7, 'ring_orange')
    for i in range(6):
        a = 2 * math.pi * i / 6; c.cbox((5.2 * math.cos(a), 0.2, 5.2 * math.sin(a)), (1.4, 0.15, 1.4), 'rune%d' % (i % 4), rot=(0, -math.degrees(a), 0))
    for i, (x, z, s) in enumerate(((-6, -3, 1.4), (5, 3, 1.1), (-2, 6, 1.0), (3, -6, 1.2), (7, -1, 0.8))):
        m = r.g('m%d_fall%d' % (i, i * 3), (x, 40, z))
        y = 40 - i * 2.5
        sphere(m, (x, y, z), s, 'planet_lava')
        m.cbox((x + 0.8, y + s * 1.6, z), (s * 0.9, s * 2.4, s * 0.9), 'fire', rot=(0, 0, -20))
        m.cbox((x + 1.4, y + s * 3.4, z), (s * 0.5, s * 1.8, s * 0.5), 'e_orange', rot=(0, 0, -20))
    return [r]

@item('pet_ember_fox', 'FLICKER')
def _():
    p = PET()
    p.cbox((0, 3.6, 0), (3.0, 2.8, 5.4), 'fur_fox'); p.cbox((0, 2.6, -0.2), (2.4, 1.0, 4.6), 'fur_cream')
    hd = p.g('head_bob', (0, 5.6, -3.0))
    hd.cbox((0, 5.6, -3.8), (3.4, 3.0, 2.8), 'fur_fox')
    hd.cbox((0, 4.9, -5.6), (1.8, 1.4, 1.6), 'fur_cream'); hd.cbox((0, 5.3, -6.5), (0.6, 0.5, 0.3), 'black')
    for sx in (-1, 1):
        hd.cbox((sx * 1.2, 7.8, -3.6), (1.0, 1.6, 0.6), 'fur_fox'); hd.cbox((sx * 1.2, 7.7, -3.95), (0.5, 1.0, 0.2), 'black')
        hd.cbox((sx * 0.9, 6.0, -5.25), (0.6, 0.6, 0.2), 'eye_gold')
        for sz in (-1.7, 1.7): p.cbox((sx * 0.9, 1.2, sz), (0.8, 1.6, 0.8), 'black')
    for k, sx in enumerate((-1, 0, 1)):
        t = p.g('tail%d_sway' % k, (sx * 0.6, 4.2, 2.6), (20, sx * 25, 0))
        t.cbox((sx * 0.6, 4.6, 3.8), (1.4, 1.4, 2.6), 'fur_fox', rot=(-20, sx * 25, 0))
        flame(t, (sx * 1.0, 5.0, 5.4), 2.6, 1.0)
    f = p.g('embers_flicker_rise1', (0, 6, 2))
    for i in range(3): f.cbox((-1 + i, 7 + i * 0.6, 3.0), (0.3, 0.3, 0.3), 'e_orange')
    return [p]

@item('pet_jade_dragon', 'PULSE')
def _():
    p = PET(); mini_dragon(p, 'scale_jade', 'gold_plain', 'scale_jade', 'gold', 'eye_gold', 'emerald')
    o = p.g('pearl_spin_bob', (0, 6, 0)); sphere(o, (3.8, 7.5, 0), 0.8, 'pearl')
    return [p]

def glacier_set():
    base, trim, gold, gemm, eyem = 'scale_ice', 'silver', 'steel', 'diamond', 'e_cyan'
    h = G('head', (0, 24, 0))
    h.box((-4.6, 24.2, -4.6), (4.6, 32.6, 4.6), base)
    h.box((-4.75, 27.8, -4.8), (4.75, 28.8, -4.5), trim)
    h.box((-3.8, 28.8, -4.85), (-0.7, 29.8, -4.55), eyem); h.box((0.7, 28.8, -4.85), (3.8, 29.8, -4.55), eyem)
    h.box((-0.7, 24.4, -4.9), (0.7, 30.6, -4.55), trim)
    for i, (x, hh) in enumerate(((-3.2, 2.2), (-1.6, 3.2), (0, 4.4), (1.6, 3.2), (3.2, 2.2))):
        h.cbox((x, 32.6 + hh / 2, -3.2 + abs(x) * 0.3), (1.0, hh, 1.0), 'diamond', rot=(-12, 0, -x * 4))
    gem(h, (0, 31.4, -4.95), 1.0, 'sapphire')
    for sx in (-1, 1):   # carrilleras, aletas de hielo y remaches
        h.box((sx * 4.55 - 0.25, 24.2, -4.7), (sx * 4.55 + 0.25, 27.6, 1.0), trim)
        h.cbox((sx * 5.0, 30.0, 0.5), (0.5, 2.6, 3.6), 'diamond', rot=(-20, 0, sx * 14))
        h.cbox((sx * 2.6, 26.0, -4.8), (0.6, 0.6, 0.3), 'gold_plain')
    h.box((-4.7, 24.0, 3.9), (4.7, 25.4, 4.9), trim)            # cubrenuca
    h.box((-4.7, 32.4, -4.7), (4.7, 32.9, 4.7), trim)            # aro de arriba
    b = G('body', (0, 24, 0))
    b.box((-4.5, 12.4, -2.6), (4.5, 24.2, 2.6), base)
    b.box((-4.6, 13.0, -2.8), (4.6, 14.0, 2.8), trim); b.box((-4.6, 22.6, -2.75), (4.6, 23.4, 2.75), trim)
    core = b.g('core_pulse', (0, 19.0, -3.0)); gem(core, (0, 19.0, -3.0), 2.0, 'diamond')
    for sx in (-1, 1):
        b.cbox((sx * 2.6, 18.4, -2.75), (1.2, 6.0, 0.3), eyem, rot=(0, 0, sx * 16))
    for k in range(4): b.cbox((0, 22.0 - k * 2.2, 3.1), (1.0, 1.8, 1.0), 'diamond', rot=(35, 0, 45))
    b.box((-4.7, 15.0, -2.9), (4.7, 16.2, 2.9), trim)            # cinturón
    b.cbox((0, 15.6, -3.0), (1.6, 1.4, 0.4), 'gold_plain')       # hebilla
    for sx in (-1, 1):
        b.box((sx * 3.2 - 0.6, 16.2, -2.85), (sx * 3.2 + 0.6, 24.2, -2.6), trim)   # correas
        b.cbox((sx * 3.0, 24.4, 0), (2.6, 0.8, 5.4), trim)                         # cuello
        b.cbox((sx * 2.2, 13.4, -2.9), (0.6, 0.6, 0.3), 'sapphire')
    ar = G('right_arm', (-5, 22, 0))
    ar.box((-8.5, 12.3, -2.5), (-3.5, 20.0, 2.5), base)
    ar.box((-8.7, 12.0, -2.7), (-3.4, 14.4, 2.7), trim)
    gem(ar, (-8.9, 13.2, 0), 0.8, 'sapphire')
    sh = ar.g('pauldron', (-6, 24, 0))
    sh.box((-9.4, 21.0, -3.2), (-3.4, 24.8, 3.2), base); sh.box((-9.6, 20.4, -3.3), (-3.6, 21.2, 3.3), trim)
    for k in range(3): sh.cbox((-8.4 + k * 1.7, 25.4 + (1 - abs(k - 1)) * 0.9, 0), (0.9, 2.6 + (1 - abs(k - 1)), 0.9), 'diamond', rot=(0, 0, 18 - k * 18))
    al = mirror_x(ar, 'right_arm', 'left_arm')
    lr = G('right_leg', (-1.9, 12, 0))
    lr.box((-4.4, 3.5, -2.5), (0.4, 12.2, 2.5), base)
    lr.box((-4.6, 0.0, -3.2), (0.6, 3.6, 2.6), trim)
    lr.box((-4.6, 7.0, -2.75), (0.6, 8.0, 2.7), trim)
    lr.cbox((-2.0, 9.6, -2.7), (2.2, 2.2, 0.4), 'diamond', rot=(0, 0, 45))
    lr.cbox((-2.0, 9.6, -2.95), (0.9, 0.9, 0.3), 'sapphire', rot=(0, 0, 45))   # gema de la rodillera
    lr.box((-2.5, 4.0, -2.8), (-1.5, 6.8, -2.5), 'diamond')                  # cresta de la espinillera
    lr.box((-4.7, 0.0, -3.6), (0.7, 1.4, -3.1), trim)                         # puntera
    lr.cbox((-4.6, 5.5, 0), (0.4, 3.0, 3.0), trim)                            # placa del costado
    lr.cbox((-2.0, 2.2, 2.7), (1.6, 1.2, 0.3), 'gold_plain')                  # talonera
    ll = mirror_x(lr, 'right_leg', 'left_leg')
    return h, b, (ar, al), (lr, ll)

D['armor_glacier_knight_head'] = ((lambda: [glacier_set()[0]]), 'PULSE')
D['armor_glacier_knight_chest'] = ((lambda: [glacier_set()[1]]), 'PULSE')
D['armor_glacier_knight_arm'] = ((lambda: list(glacier_set()[2])), 'PULSE')
D['armor_glacier_knight_leg'] = ((lambda: list(glacier_set()[3])), 'PULSE')
