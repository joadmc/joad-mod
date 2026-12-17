"""Sombreros y accesorios de cabeza Común a Mítica como proyectos de Blockbench (grupo raíz 'head')."""
import math
from bb2 import G, ring, gem, card, xcard, vring, sphere, star3
from common import add, tier

TOP = 32.0
def H(): return G('head', (0, 24, 0))

def disc(g, c, r, h, mat, n=12):
    """Disco macizo hecho con capas cruzadas (ala de sombrero, platillo)."""
    for k in range(3):
        g.cbox(c, (2 * r, h, 2 * r * 0.42), mat, rot=(0, k * 60, 0))
    g.cbox(c, (2 * r * 0.72, h, 2 * r * 0.72), mat); g.cbox(c, (2 * r * 0.72, h, 2 * r * 0.72), mat, rot=(0, 45, 0))
def cone(g, base_y, r, h, mat, n=6, tilt=0.0, mat2=None):
    for i in range(n):
        f = i / n; rr = r * (1 - f) + 0.25; y = base_y + h * f + h / n / 2
        g.cbox((tilt * f * f * 3, y, tilt * f * f * 2), (2 * rr, h / n + 0.05, 2 * rr), (mat2 if (mat2 and i % 2) else mat), rot=(0, i * 7, -tilt * f * 18))
def dome(g, y, r, mat, n=4):
    for i in range(n):
        f = i / n; rr = r * math.cos(f * math.pi / 2); g.cbox((0, y + r * math.sin(f * math.pi / 2) * 0.8, 0), (2 * rr, r * 0.8 / n + 0.1, 2 * rr), mat)

# ------------------------------------------------ extras por rareza
def sparkles(g, mat, n, y=36.0, r=5.0, nm='spin_sparkles'):
    s = g.g(nm, (0, y, 0))
    for k in range(n): a = 2 * math.pi * k / n; card(s, (math.cos(a) * r, y + 0.8 * math.sin(k * 2.1), math.sin(a) * r), 0.9, mat, rot=(0, -math.degrees(a), 0))
def halo(g, y, r, mat, nm='halo_spin_bob', tilt=(0, 0, 0)):
    h = g.g(nm, (0, y, 0), tilt); ring(h, (0, y, 0), r, 14, 0.45, 0.6, mat); return h
def orbit_gems(g, mats, n, y, r, nm='spin_orbit'):
    o = g.g(nm, (0, y, 0))
    for k in range(n): a = 2 * math.pi * k / n; gem(o, (math.cos(a) * r, y + 0.5 * math.sin(k * 2.3), math.sin(a) * r), 0.9, mats[k % len(mats)])
def bonus(g, t, glow, y=36.0):
    if t >= 3: sparkles(g, glow, 4 + 2 * (t - 3), y, 5.2)
    if t >= 4: halo(g, y + 1.6, 3.0, glow if glow.startswith('e:') else 'e:FFE680', 'halo2_spinr_bob', (12, 0, 0))

def item(id, glow, spark='star:FFF6C0'):
    def deco(fn):
        def build():
            t = tier(id); g = H(); fn(g, t); bonus(g, t, spark); return [g]
        add('body', id, glow, build); return fn
    return deco

# ------------------------------------------------ v3.4: piezas de dragón vivas
TEETH = 'metal:F4ECD8'; MOUTH = 'flat:5A0E16'; DARK = 'flat:0A0A0A'
def seg(g, p, q, w, mat, h=None):
    """Un cubo que va del punto p al q (cuernos, púas, huesos)."""
    d = [q[k] - p[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d)) or 0.01
    a = math.degrees(math.asin(max(-1.0, min(1.0, -d[1] / L)))); b = math.degrees(math.atan2(d[0], d[2]))
    g.cbox([(p[k] + q[k]) / 2 for k in range(3)], (w, h if h is not None else w, L + w * 0.3), mat, rot=(a, b, 0))
def dk(mat):
    """Versión oscura de un material (escamas del lomo, cejas)."""
    p = mat.split(':')
    if p[0] in ('scale', 'mem', 'memv') and len(p) >= 3: return 'scale:%s:%s' % (p[2], p[2])
    if len(p) >= 2 and len(p[1]) == 6:
        c = int(p[1], 16); c = ((c >> 16 & 255) * 6 // 10) << 16 | ((c >> 8 & 255) * 6 // 10) << 8 | (c & 255) * 6 // 10
        return '%s:%06X' % (p[0], c)
    return mat
def bez(p0, p1, p2, f):
    return tuple((1 - f) ** 2 * p0[k] + 2 * (1 - f) * f * p1[k] + f * f * p2[k] for k in range(3))
def curved_horn(g, p0, p1, p2, w0, w1, mat, tip, n=7, ring=None):
    """Cuerno curvo hecho de n tramos que se afinan; 'ring' pone anillos (grietas de lava, estrías)."""
    for i in range(n):
        a = bez(p0, p1, p2, i / n); b = bez(p0, p1, p2, (i + 1) / n); w = w0 + (w1 - w0) * i / (n - 1)
        seg(g, a, b, w, tip if i == n - 1 else mat)
        if ring and 0 < i < n - 1 and i % 3 == 1: seg(g, a, bez(p0, p1, p2, (i + 0.14) / n), w + 0.12, ring)
def spine_row(g, pts, mat, h0=1.6, h1=0.6):
    """Cresta de púas a lo largo de una línea (lomo, nuca)."""
    for i, (p, up) in enumerate(pts):
        h = h0 + (h1 - h0) * i / max(1, len(pts) - 1)
        seg(g, p, (p[0], p[1] + up[1] * h, p[2] + up[2] * h), 0.45 + 0.25 * (1 - i / max(1, len(pts) - 1)), mat, h=0.3)
def slit_eyes(g, xs, y, z, eye, brow, side=False, w=1.6, h=0.95):
    """Ojos de reptil que parpadean, con ceja de escama encima."""
    e = g.g('eyes_blink', (0, y, z))
    for sx in xs:
        e.cbox((sx, y, z), (w, h, 0.1), eye)
        g.cbox((sx, y + h * 0.75, z - 0.2), (w + 0.7, 0.55, 0.9), brow, rot=(0, 0, -math.copysign(14, sx)))

def dragon_hood(g, t, scale, belly, horn, eye, tip=None):
    """Capucha de cabeza de dragón: la cara del jugador asoma por la boca abierta."""
    d = dk(scale); tip = tip or horn
    # cráneo/capucha abierta por delante
    g.box((-4.9, 31.4, -4.9), (4.9, 33.2, 4.9), scale)                    # techo
    g.box((-4.9, 22.8, 4.0), (4.9, 31.4, 4.9), scale)                     # nuca
    for sx in (-1, 1):
        g.box((sx * 4.0, 22.8, -4.9), (sx * 4.9, 31.4, 4.0), scale)       # lados
        g.box((sx * 4.0, 22.8, -4.95), (sx * 4.95, 30.6, -4.5), belly)    # borde de la cara
    for k in range(5): g.cbox((0, 33.3, -3.6 + k * 1.9), (8.2 - k * 0.3, 0.35, 1.7), d, rot=(-10, 0, 0))   # placas del cráneo
    # hocico superior que se afina
    g.box((-4.1, 30.2, -7.2), (4.1, 33.4, -4.6), scale)
    g.box((-3.3, 30.4, -9.6), (3.3, 32.6, -7.0), scale)
    g.box((-2.5, 30.6, -11.0), (2.5, 31.9, -9.4), scale)
    g.box((-3.0, 32.55, -9.5), (3.0, 32.9, -7.1), d)                      # puente de la nariz
    g.box((-2.2, 31.85, -10.9), (2.2, 32.1, -9.5), d)
    g.box((-3.1, 30.2, -9.4), (3.1, 30.5, -4.7), MOUTH)                    # paladar
    br = g.g('breathe', (0, 31.4, -11.0))
    for sx in (-1, 1):
        br.cbox((sx * 1.1, 31.45, -11.05), (0.7, 0.45, 0.1), DARK); br.cbox((sx * 1.1, 31.45, -11.1), (0.3, 0.15, 0.1), 'flat:3A0A08')
    # dientes: colmillos grandes y fila de dientes
    for sx in (-1, 1):
        g.cbox((sx * 2.0, 29.6, -10.3), (0.45, 1.6, 0.45), TEETH, rot=(0, 0, sx * 6))
        for k in range(4): g.cbox((sx * (2.9 - k * 0.05), 29.9, -9.0 + k * 1.1), (0.3, 0.9 - k * 0.1, 0.3), TEETH)
        g.cbox((sx * 0.8, 30.0, -10.8), (0.3, 0.7, 0.3), TEETH)
    # ojos de reptil y cejas
    slit_eyes(g, (-3.6, 3.6), 32.4, -7.25, eye, d, w=0.9, h=1.1)
    for sx in (-1, 1): g.cbox((sx * 4.15, 32.2, -6.0), (0.1, 1.0, 1.9), eye)
    # mandíbula inferior bajo la barbilla, se abre y se cierra
    jw = g.g('jaw', (0, 23.4, -4.6))
    jw.box((-3.7, 22.4, -9.6), (3.7, 23.5, -4.6), scale); jw.box((-3.3, 22.2, -9.4), (3.3, 22.45, -4.8), belly)
    jw.box((-3.0, 23.45, -9.3), (3.0, 23.7, -4.8), MOUTH)
    for sx in (-1, 1):
        jw.cbox((sx * 2.2, 24.2, -9.2), (0.4, 1.2, 0.4), TEETH)
        for k in range(3): jw.cbox((sx * 2.9, 24.0, -8.0 + k * 1.1), (0.3, 0.7, 0.3), TEETH)
    # aletas de las mejillas: púas en abanico con membrana
    for sx in (-1, 1):
        for k in range(4):
            a = math.radians(-30 + k * 26); p = (sx * 4.9, 27.0 + k * 0.6, -1.5 + k * 0.5)
            q = (sx * (6.8 + 0.3 * k), p[1] + math.sin(a) * 2.6, p[2] + 2.0 + math.cos(a) * 0.6)
            seg(g, p, q, 0.45, horn, h=0.45); g.cbox(((p[0] + q[0]) / 2, (p[1] + q[1]) / 2, p[2] + 0.5), (0.12, 1.2, 1.6), d)
    # cuernos curvos hacia atrás y cuernitos laterales
    for sx in (-1, 1):
        curved_horn(g, (sx * 2.9, 32.9, -0.5), (sx * 4.6, 37.0, 1.8), (sx * 5.4, 36.0, 7.4), 1.9, 0.5, horn, tip, 8, ring=d if horn == tip else tip)
        curved_horn(g, (sx * 4.6, 31.5, -2.0), (sx * 6.2, 32.8, 0.6), (sx * 6.8, 31.8, 3.4), 0.9, 0.35, horn, tip, 4)
    # cresta: púas por el centro del cráneo y bajando por la nuca
    spine_row(g, [((0, 33.3, -6.0 + k * 2.4), (0, 1, 0.5)) for k in range(5)], horn, 1.4, 2.0)
    spine_row(g, [((0, 31.0 - k * 2.0, 4.9), (0, 0.4, 1)) for k in range(4)], horn, 1.8, 0.8)

def dragon_skull(g, t):
    """Calavera de dragón: cráneo con grietas, cuencas huecas con brasas, hocico con fosas y mandíbula suelta."""
    B = 'bone'; C = 'flat:6A5E48'; HN = 'pmetal:2A2420'; GL = 'e:FF6A2A'
    g.box((-4.8, 28.2, -4.8), (4.8, 33.4, 4.8), B)                       # cráneo
    g.box((-4.4, 33.3, -3.8), (4.4, 33.9, 3.6), B)
    for z in (-2.0, 1.2): g.cbox((0.6, 33.95, z), (0.25, 0.1, 2.6), C, rot=(0, 25, 0))   # grietas
    g.cbox((-3.0, 31.0, -4.85), (0.1, 2.2, 0.25), C, rot=(0, 0, 20))
    for sx in (-1, 1):                                                   # pómulos
        g.box((sx * 4.6, 27.6, -6.8), (sx * 5.4, 29.4, -1.0), B)
    g.box((-3.8, 27.8, -7.6), (3.8, 31.0, -4.6), B)                     # hocico
    g.box((-3.0, 28.0, -10.4), (3.0, 30.4, -7.4), B)
    g.box((-2.2, 28.2, -11.8), (2.2, 29.8, -10.2), B)
    for sx in (-1, 1):                                                   # fosas nasales y cuencas
        g.cbox((sx * 1.0, 29.3, -11.85), (0.7, 0.5, 0.1), DARK)
        g.box((sx * 1.2, 30.4, -8.0), (sx * 3.6, 31.4, -4.5), B)         # ceja ósea
        g.box((sx * 1.3, 29.2, -4.9), (sx * 3.5, 30.9, -4.75), DARK)    # cuenca
    e = g.g('eyes_blink', (0, 30.0, -4.9))
    for sx in (-1, 1): e.cbox((sx * 2.4, 30.0, -4.95), (0.9, 0.7, 0.1), GL)
    for sx in (-1, 1):                                                   # dientes de arriba
        g.cbox((sx * 1.9, 27.0, -10.8), (0.45, 1.6, 0.45), TEETH, rot=(0, 0, sx * 6))
        for k in range(4): g.cbox((sx * 2.7, 27.4, -9.6 + k * 1.2), (0.3, 0.9, 0.3), TEETH)
    jw = g.g('jaw', (0, 27.6, -3.6))                                     # mandíbula
    for sx in (-1, 1):
        jw.box((sx * 2.6, 25.6, -10.4), (sx * 3.6, 27.0, -3.6), B)
        for k in range(4): jw.cbox((sx * 2.9, 27.4, -9.6 + k * 1.3), (0.3, 0.8, 0.3), TEETH)
    jw.box((-2.6, 25.6, -10.4), (2.6, 26.2, -9.0), B)
    for sx in (-1, 1):                                                   # cuernos curvos con estrías
        curved_horn(g, (sx * 3.4, 33.0, 0.5), (sx * 6.0, 36.5, 2.6), (sx * 6.2, 34.0, 8.2), 1.8, 0.45, HN, HN, 8, ring='pmetal:4A3E34')
        for k in range(3): seg(g, (sx * 4.8, 29.0 - k * 0.6, 1.0 + k * 1.4), (sx * 6.6, 28.6 - k * 0.8, 2.6 + k * 1.6), 0.4, B)
    spine_row(g, [((0, 33.8, -3.0 + k * 2.2), (0, 1, 0.4)) for k in range(4)], B, 1.2, 1.8)
    em = g.g('flicker_embers', (0, 31, -5))                              # brasas que salen de las cuencas
    for k, (x, y) in enumerate(((-2.4, 31.6), (2.6, 31.9), (-1.8, 32.6), (2.2, 33.1))): em.cbox((x, y, -5.0 - k * 0.2), (0.3, 0.3, 0.3), GL)

# =========================================================== SOMBREROS
def top_hat(g, t, body, band, gemm=None, h=7.0):
    disc(g, (0, TOP + 0.2, 0), 6.0, 0.6, body)
    g.box((-3.6, TOP + 0.4, -3.6), (3.6, TOP + 0.4 + h, 3.6), body); g.box((-3.7, TOP + 0.6, -3.7), (3.7, TOP + 1.8, 3.7), band)
    if gemm: gem(g, (0, TOP + 1.2, -3.9), 1.0, gemm)
@item('acc_top_hat', 'GOLD')
def _(g, t): top_hat(g, t, 'cloth:1A1A1E', 'cloth:A01818')
def wizard(g, t, body, band, star='star:FFE860', tilt=1.0, rim=5.6):
    disc(g, (0, TOP + 0.2, 0), rim, 0.5, body); cone(g, TOP + 0.3, 4.0, 10.0, body, 7, tilt)
    g.box((-4.2, TOP + 0.4, -4.2), (4.2, TOP + 1.6, 4.2), band)
    for k in range(2 + t): a = k * 2.2; card(g, (math.cos(a) * 3.2, TOP + 2.5 + k * 1.4, -2.6 + math.sin(a)), 1.3, star)
@item('acc_wizard_hat', 'PULSE')
def _(g, t): wizard(g, t, 'cloth:3A2A9A', 'metal:E8B530')
@item('acc_santa_hat', 'GOLD')
def _(g, t):
    g.box((-4.5, TOP - 0.5, -4.5), (4.5, TOP + 1.2, 4.5), 'fur:F4F0E8'); cone(g, TOP + 1.0, 3.9, 7.5, 'cloth:C01818', 6, 1.6)
    sphere(g, (4.8, TOP + 6.0, 3.0), 1.1, 'fur:F4F0E8')
@item('acc_chef_hat', 'GOLD')
def _(g, t):
    g.box((-4.3, TOP, -4.3), (4.3, TOP + 3.0, 4.3), 'cloth:F6F6F6')
    for x, z in ((-2, -2), (2, -2), (-2, 2), (2, 2), (0, 0)): sphere(g, (x, TOP + 4.4, z), 2.6, 'cloth:FFFFFF')
def tricorn(g, t, body, trim, emblem='skull'):
    g.box((-4.3, TOP, -4.3), (4.3, TOP + 2.6, 4.3), body)
    for k in range(3):
        a = k * 120 + 90; rad = math.radians(a); g.cbox((math.cos(rad) * 3.4, TOP + 1.8, math.sin(rad) * 3.4 - 0.6), (7.6, 2.8, 0.5), body, rot=(-15, -a + 90, 0))
        g.cbox((math.cos(rad) * 3.7, TOP + 3.1, math.sin(rad) * 3.7 - 0.6), (7.6, 0.4, 0.6), trim, rot=(-15, -a + 90, 0))
    g.cbox((0, TOP + 1.8, -4.65), (2.2, 2.2, 0.1), emblem)
@item('acc_pirate_hat', 'GOLD')
def _(g, t): tricorn(g, t, 'leather:2A1A14', 'metal:E8B530'); g.cbox((3.0, TOP + 4.4, 0.5), (0.6, 3.8, 1.4), 'fea:F0F0F0', rot=(0, 0, -20))
def cowboy(g, t, body, band, gemm=None):
    disc(g, (0, TOP + 0.5, 0), 7.0, 0.5, body)
    for sx in (-1, 1): g.cbox((sx * 6.3, TOP + 1.4, 0), (1.6, 0.5, 9.0), body, rot=(0, 0, -sx * 35))
    g.box((-3.8, TOP + 0.6, -3.8), (3.8, TOP + 4.4, 3.8), body); g.box((-1.0, TOP + 3.8, -3.9), (1.0, TOP + 4.5, 3.9), body.replace('leather:8A5A30', 'leather:6A4020'))
    g.box((-3.9, TOP + 0.8, -3.9), (3.9, TOP + 1.6, 3.9), band)
    if gemm: gem(g, (0, TOP + 1.2, -4.1), 0.9, gemm)
@item('acc_cowboy_hat', 'GOLD')
def _(g, t): cowboy(g, t, 'leather:8A5A30', 'leather:3A2010')
def viking(g, t, metal, horn, fur=None):
    dome(g, TOP - 1.0, 4.8, metal, 4); g.box((-4.85, TOP - 1.2, -4.85), (4.85, TOP + 0.2, 4.85), 'metal:8A6A40')
    g.box((-0.5, TOP - 4.0, -5.0), (0.5, TOP - 0.2, -4.7), metal)
    for sx in (-1, 1):
        for k in range(4): g.cbox((sx * (4.8 + k * 0.9), TOP + 0.4 + k * 1.2 - k * k * 0.08, 0), (1.4 - k * 0.22, 1.5, 1.4 - k * 0.22), horn, rot=(0, 0, -sx * (40 - k * 12)))
    if fur: g.box((-5.0, TOP - 2.0, 3.5), (5.0, TOP - 0.4, 5.0), fur)
@item('acc_viking_helmet', 'GOLD')
def _(g, t): viking(g, t, 'metal:B8BEC8', 'bone')
@item('acc_witch_hat', 'PULSE')
def _(g, t):
    wizard(g, t, 'cloth:2A1A3A', 'cloth:7A3AC0', 'moon:B0FF6A', 1.8, 6.4); gem(g, (0, TOP + 1.0, -4.3), 1.0, 'gem:9AFF5A')
@item('hat_beanie', 'GOLD')
def _(g, t):
    dome(g, TOP - 1.0, 4.7, 'cloth:3A6AC0', 4); g.box((-4.8, TOP - 1.4, -4.8), (4.8, TOP + 0.4, 4.8), 'stripe:2A4A9A:4A7AD0')
@item('hat_winter_beanie', 'GOLD')
def _(g, t):
    dome(g, TOP - 1.0, 4.7, 'stripe:C02020:F4F4F4', 4); g.box((-4.8, TOP - 1.4, -4.8), (4.8, TOP + 0.4, 4.8), 'fur:F4F0E8'); sphere(g, (0, TOP + 4.6, 0), 1.3, 'fur:F4F0E8')
def cap(g, t, body, bill, logo=None):
    dome(g, TOP - 0.6, 4.6, body, 3); g.box((-4.7, TOP - 0.8, -4.7), (4.7, TOP + 0.6, 4.7), body)
    g.box((-3.6, TOP - 0.3, -8.4), (3.6, TOP + 0.1, -4.4), bill)
    if logo: g.cbox((0, TOP + 1.2, -4.75), (1.8, 1.8, 0.1), logo)
@item('hat_cap', 'GOLD')
def _(g, t): cap(g, t, 'cloth:C02020', 'cloth:A01818', 'star:FFFFFF')
@item('hat_baseball', 'GOLD')
def _(g, t): cap(g, t, 'cloth:1A3A8A', 'cloth:F4F4F4', 'flat:F4F4F4')
@item('hat_fedora', 'GOLD')
def _(g, t):
    disc(g, (0, TOP + 0.3, 0), 6.2, 0.45, 'cloth:3A3028'); g.box((-3.8, TOP + 0.4, -3.8), (3.8, TOP + 4.2, 3.8), 'cloth:3A3028')
    g.box((-1.0, TOP + 3.6, -3.9), (1.0, TOP + 4.3, 3.9), 'cloth:2A2018'); g.box((-3.9, TOP + 0.6, -3.9), (3.9, TOP + 1.5, 3.9), 'cloth:1A1410')
    g.cbox((3.9, TOP + 1.8, -1), (0.2, 2.4, 0.8), 'fea:C04A2A', rot=(0, 0, -15))
@item('hat_sombrero', 'GOLD')
def _(g, t):
    disc(g, (0, TOP + 0.6, 0), 9.0, 0.6, 'straw:E0B860'); ring(g, (0, TOP + 1.0, 0), 8.6, 18, 0.6, 0.6, 'cloth:C02020')
    cone(g, TOP + 0.8, 3.8, 6.0, 'straw:E0B860', 5); ring(g, (0, TOP + 1.6, 0), 3.9, 12, 0.8, 0.4, 'stripe:2AA040:C02020')
@item('hat_party', 'GOLD')
def _(g, t): cone(g, TOP, 3.2, 8.0, 'stripe:FF5AA0:5AC8FF', 6); sphere(g, (0, TOP + 8.4, 0), 0.9, 'fur:FFE040')
@item('hat_party_star', 'GOLD', 'star:FFE860')
def _(g, t):
    cone(g, TOP, 3.2, 8.0, 'stripe:9A4AFF:FFE040', 6); s = g.g('spin_star', (0, TOP + 9.6, 0)); star3(s, (0, TOP + 9.6, 0), 2.6, 0.5, 'metal:FFE040', 'gem:FFE860')
@item('hat_jester', 'GOLD')
def _(g, t):
    g.box((-4.5, TOP - 0.5, -4.5), (4.5, TOP + 1.5, 4.5), 'check:C02020:2A4AC0')
    for k, (sx, sz, col) in enumerate(((-1, 0, 'cloth:C02020'), (1, 0, 'cloth:2A4AC0'), (0, 1, 'cloth:2AA040'))):
        a = g.g('jester%d_sway' % k, (sx * 2, TOP + 1, sz * 2))
        for i in range(4): a.cbox((sx * (3.0 + i * 1.2), TOP + 2.2 + i * 1.0 - i * i * 0.25, sz * (2.4 + i * 1.0)), (1.8 - i * 0.3, 1.8, 1.8 - i * 0.3), col, rot=(sz * -30, 0, -sx * (30 + i * 15)))
        sphere(a, (sx * 7.4, TOP + 3.2, sz * 6.8 + (0 if sz else 0)), 0.7, 'metal:FFE040')
@item('hat_kasa', 'GOLD')
def _(g, t): cone(g, TOP - 0.4, 7.4, 4.0, 'straw:D8B060', 6, 0, 'straw:C09A48'); g.cbox((0, TOP + 3.8, 0), (1.0, 0.8, 1.0), 'wood:6A4A2A')
@item('hat_graduation', 'GOLD')
def _(g, t):
    g.box((-4.4, TOP - 0.5, -4.4), (4.4, TOP + 1.6, 4.4), 'cloth:1A1A1E'); g.cbox((0, TOP + 1.9, 0), (10.0, 0.5, 10.0), 'cloth:1A1A1E', rot=(0, 45, 0))
    t1 = g.g('tassel_sway', (0, TOP + 2.2, 0)); t1.cbox((2.6, TOP + 2.2, -2.6), (0.3, 0.2, 3.6), 'cloth:FFE040', rot=(0, 45, 0)); t1.cbox((4.0, TOP + 0.4, -4.0), (0.5, 3.4, 0.5), 'cloth:FFE040')
def mushroom(g, t, cap_mat, dots):
    dome(g, TOP - 0.6, 6.4, cap_mat, 4); g.box((-6.3, TOP - 0.8, -6.3), (6.3, TOP + 0.3, 6.3), 'cloth:F4E8D0')
    for k in range(6 + t): a = k * 1.9; r = 2.5 + (k % 3) * 1.2; g.cbox((math.cos(a) * r, TOP + 4.2 - r * 0.45, math.sin(a) * r), (1.5, 0.3, 1.5), dots)
@item('hat_mushroom', 'GOLD')
def _(g, t): mushroom(g, t, 'cloth:B07A4A', 'flat:F0E0C0')
@item('hat_red_mushroom', 'PULSE', 'glow:FFF0A0')
def _(g, t):
    mushroom(g, t, 'cloth:D01818', 'flat:FFFFFF'); s = g.g('spores_bob', (0, TOP + 6, 0))
    for k in range(5): card(s, (math.cos(k * 1.3) * 5, TOP + 5 + k * 0.6, math.sin(k * 1.3) * 5), 0.5, 'glow:FFF0A0')
def frog(g, t, skin, big=False):
    s = 1.3 if big else 1.0
    g.box((-4.6 * s, TOP - 0.5, -4.6), (4.6 * s, TOP + 2.6 * s, 4.6), skin)
    for sx in (-1, 1):
        g.cbox((sx * 2.6 * s, TOP + 3.4 * s, -2.4), (2.4 * s, 2.0 * s, 2.4 * s), skin); g.cbox((sx * 2.6 * s, TOP + 3.6 * s, -3.65 * s + 0.1), (1.6 * s, 1.4 * s, 0.1), 'pupil')
    g.box((-3.2 * s, TOP + 0.4, -4.75), (3.2 * s, TOP + 0.8, -4.6), 'flat:7A1A2A')
@item('hat_frog', 'GOLD')
def _(g, t): frog(g, t, 'skin:5AB040')
@item('hat_big_frog', 'GOLD')
def _(g, t): frog(g, t, 'skin:4AA030', True)
@item('hat_propeller', 'GOLD')
def _(g, t):
    cap(g, t, 'check:FF3A3A:FFE040', 'cloth:3A8AFF'); g.box((-0.3, TOP + 3.4, -0.3), (0.3, TOP + 5.0, 0.3), 'metal:C8CED8')
    p = g.g('prop_spin_fast', (0, TOP + 5.0, 0)); [p.cbox((0, TOP + 5.0, 0), (8.0, 0.2, 1.0), m, rot=(0, a, 0)) for a, m in ((0, 'cloth:3A8AFF'), (90, 'cloth:FF3A3A'))]
@item('hat_pumpkin', 'FLICKER')
def _(g, t):
    g.box((-4.8, 23.6, -4.8), (4.8, 33.0, 4.8), 'solid:E07A1A'); g.box((-4.5, 24.2, -4.9), (4.5, 32.4, -4.8), 'face:E07A1A:FFD040:glow'); g.cbox((0, 33.8, 0), (1.0, 1.8, 1.0), 'wood:3A6A20', rot=(0, 0, 10))
@item('hat_bear', 'GOLD')
def _(g, t):
    dome(g, TOP - 1.0, 4.9, 'fur:7A4A2A', 4); g.box((-4.95, TOP - 3.0, -4.95), (4.95, TOP + 0.4, 4.95), 'fur:7A4A2A')
    for sx in (-1, 1): g.cbox((sx * 3.4, TOP + 3.2, 0), (2.2, 2.2, 1.0), 'fur:7A4A2A'); g.cbox((sx * 3.4, TOP + 3.2, -0.55), (1.2, 1.2, 0.1), 'fur:C08A6A')
def kabuto(g, t, body, front, glow=None):
    dome(g, TOP - 1.0, 4.9, body, 4); g.box((-6.2, 25.8, -3.5), (6.2, 27.0, 5.4), body, origin=(0, 27, 0), rot=(-8, 0, 0))
    for sx in (-1, 1): g.cbox((sx * 2.6, TOP + 3.4, -4.6), (0.7, 5.0, 0.3), front, rot=(0, 0, -sx * 30))
    g.cbox((0, TOP + 0.6, -5.0), (1.8, 1.8, 0.3), glow or front, rot=(0, 0, 45))
@item('hat_samurai_kabuto', 'GOLD')
def _(g, t): kabuto(g, t, 'pmetal:2A2A2E', 'metal:E8B530', 'gem:FF2E4C')
def crown(g, t, metal, gems, n=6, r=3.8, spike=2.0, y=TOP):
    ring(g, (0, y + 0.8, 0), r, 14, 1.4, 0.5, metal)
    for i in range(n):
        a = 2 * math.pi * i / n; x, z = r * math.cos(a), r * math.sin(a); h = spike * (1.2 if i % 2 == 0 else 0.8)
        g.cbox((x, y + 1.5 + h / 2, z), (1.0, h, 0.5), metal, rot=(0, -math.degrees(a) - 90, 0)); gem(g, (x * 1.02, y + 1.8 + h, z * 1.02), 0.8, gems[i % len(gems)])
@item('hat_ice_crown', 'PULSE', 'flake:E0FFFF')
def _(g, t):
    crown(g, t, 'ice:BFEFFF', ('crys:7AF0FF',), 8, 3.9, 2.6)
    for k in range(4): a = k * math.pi / 2 + 0.4; g.cbox((math.cos(a) * 3.9, TOP + 4.0, math.sin(a) * 3.9), (0.7, 3.4, 0.7), 'crys:BFEFFF', rot=(0, 45, 0))
@item('hat_fire_crown', 'FLICKER', 'glow:FFB040')
def _(g, t):
    crown(g, t, 'metal:E8B530', ('gem:FF5A1A',), 6); f = g.g('flicker_flames', (0, TOP + 3, 0))
    for k in range(6): a = 2 * math.pi * k / 6 + 0.5; xcard(f, (math.cos(a) * 3.4, TOP + 3.6, math.sin(a) * 3.4), 2.6, 'flame:FFF6A0:FF4A1A')
@item('hat_coin_crown', 'GOLD', 'coin')
def _(g, t):
    crown(g, t, 'metal:F2C232', ('coin',), 8, 3.9, 2.4); o = g.g('spin_coins', (0, TOP + 5, 0))
    for k in range(5): a = 2 * math.pi * k / 5; o.cbox((math.cos(a) * 5.2, TOP + 5 + 0.4 * (k % 2), math.sin(a) * 5.2), (1.6, 1.6, 0.2), 'coin', rot=(0, -math.degrees(a), 0))
@item('hat_emperor_crown', 'GOLD', 'star:FFF6C0')
def _(g, t):
    g.box((-4.0, TOP + 0.5, -4.0), (4.0, TOP + 3.6, 4.0), 'cloth:A01830'); crown(g, t, 'metal:E8B530', ('gem:FF2E4C', 'gem:3A6AFF', 'gem:2EE07A'), 8, 4.1, 2.8)
    for k in range(4): g.cbox((0, TOP + 4.6, 0), (0.7, 0.7, 8.4), 'metal:E8B530', rot=(0, k * 45, 0))
    g.cbox((0, TOP + 5.6, 0), (1.0, 2.2, 1.0), 'metal:E8B530'); g.cbox((0, TOP + 6.4, 0), (2.2, 0.7, 0.7), 'metal:E8B530'); gem(g, (0, TOP + 7.4, 0), 1.0, 'gem:FF2E4C')
    ring(g, (0, TOP + 0.4, 0), 4.6, 14, 1.0, 0.8, 'fur:F4F0E8')
@item('hat_halo_crown', 'RAINBOW', 'star:FFFFFF')
def _(g, t):
    crown(g, t, 'metal:F4F4FA', ('gem:FFE680', 'gem:7AF0FF'), 8, 3.9, 2.4); halo(g, TOP + 6.0, 3.4, 'e:FFF6C0'); halo(g, TOP + 6.8, 2.2, 'e:FFFFFF', 'halo_spinr_bob')
@item('hat_ufo', 'PULSE', 'glow:7AFF9A')
def _(g, t):
    b = g.g('ufo_bob', (0, TOP + 3, 0)); disc(b, (0, TOP + 2.6, 0), 6.6, 1.0, 'metal:B8C0CC'); dome(b, TOP + 3.0, 3.2, 'glass:7AFF9A', 3)
    for k in range(8): a = 2 * math.pi * k / 8; b.cbox((math.cos(a) * 5.6, TOP + 2.3, math.sin(a) * 5.6), (0.8, 0.5, 0.8), 'e:FFE040' if k % 2 else 'e:7AFF9A')
    b.cbox((0, TOP + 5.2, 0), (1.2, 1.2, 1.2), 'skin:7ACF6A')
@item('hat_astronaut', 'PULSE')
def _(g, t):
    g.box((-5.0, 23.0, -5.0), (5.0, 33.4, 5.0), 'metal:F0F0F4'); g.box((-4.0, 25.0, -5.2), (4.0, 31.0, -4.9), 'glass:3A5ACF')
    g.box((-5.2, 22.6, -5.2), (5.2, 24.0, 5.2), 'pmetal:8A92A0'); g.cbox((5.2, 29, 0), (0.6, 2.4, 2.4), 'pmetal:8A92A0'); g.box((3.6, 33.4, 2.0), (4.0, 36.4, 2.4), 'pmetal:8A92A0'); sphere(g, (3.8, 36.8, 2.2), 0.5, 'e:FF3A3A')
@item('hat_dragon_skull', 'FLICKER', 'glow:FF6A2A')
def _(g, t): dragon_skull(g, t)
@item('hat_dragon', 'FLICKER', 'glow:FFA040')
def _(g, t): dragon_hood(g, t, 'scale:C0283A:5A0C14', 'cloth:E8B060', 'pmetal:1A1414', 'eye:FFC020', 'e:FF6A1A')
@item('hat_dragon_hood', 'FLICKER', 'glow:9AFF5A')
def _(g, t): dragon_hood(g, t, 'scale:2A7A3A:0A2A14', 'cloth:C8E0A0', 'bone', 'eye:9AFF3A', 'e:9AFF5A')
@item('hat_nightmare_raider', 'PULSE', 'glow:FF3A3A')
def _(g, t):
    g.box((-4.8, 24.0, -4.8), (4.8, 33.0, 4.8), 'pmetal:1A1418'); g.box((-3.6, 28.6, -5.0), (3.6, 29.6, -4.7), 'flat:0A0A0A')
    for sx in (-1, 1): g.cbox((sx * 1.8, 29.1, -5.05), (1.4, 0.6, 0.1), 'e:FF2A2A')
    for k in range(5): g.cbox((-3.6 + k * 1.8, 33.8 + (1 - abs(k - 2) / 2) * 1.4, -1), (0.7, 2.2 + (2 - abs(k - 2)) * 0.8, 0.7), 'pmetal:3A2A30', rot=(0, 0, (k - 2) * 12))
    for sx in (-1, 1): g.cbox((sx * 5.6, 30, 0), (0.6, 3.0, 0.6), 'bone', rot=(0, 0, -sx * 40))
@item('hat_arcane_wizard', 'PULSE', 'star:BFE8FF')
def _(g, t):
    wizard(g, t, 'cloth:1A2A7A', 'metal:E8B530', 'star:BFE8FF', 1.2, 6.0); o = g.g('spinz_runes', (0, TOP + 8, -4.2))
    vring(o, (0, TOP + 5, -4.4), 1.6, 10, 0.2, 0.2, 'e:5AD8FF')
@item('hat_witch_moon', 'PULSE', 'star:E0C0FF')
def _(g, t): wizard(g, t, 'cloth:2A1A40', 'cloth:9A4AFF', 'moon:FFF0A0', 1.8, 6.4); m = g.g('moon_bob', (0, TOP + 11, 0)); card(m, (2, TOP + 11.5, 0), 2.6, 'moon:FFF0A0')
@item('hat_void_wizard', 'PULSE', 'star:E0C0FF')
def _(g, t):
    wizard(g, t, 'stars:140A2A:B060FF', 'crys:B25CFF', 'star:E0C0FF', 1.4, 6.4); orbit_gems(g, ('crys:B25CFF', 'gem:FF3AD8'), 4, TOP + 6, 5.0)
@item('hat_thunder_helm', 'FLICKER', 'bolt2:FFF27A')
def _(g, t):
    viking(g, t, 'metal:3A4058', 'metal:E8D040')
    for sx, nm in ((-1, 'w_flapr'), (1, 'w_flapl')):
        w = g.g(nm, (sx * 4.8, TOP - 1, 0))
        for k in range(3): w.cbox((sx * (5.4 + k * 0.6), TOP + 0.2 + k * 1.0, 1.2 + k * 0.4), (2.6, 0.6, 1.0), 'metal:F4F4FA', rot=(0, 0, sx * (25 + k * 15)))
    f = g.g('flicker_bolts', (0, TOP + 5, 0)); card(f, (0, TOP + 5.6, -0.5), 3.0, 'bolt2:FFF27A')
@item('hat_viking', 'GOLD')
def _(g, t): viking(g, t, 'metal:9AA0AA', 'bone', 'fur:8A6A4A')
@item('hat_chef', 'GOLD')
def _(g, t):
    g.box((-4.3, TOP, -4.3), (4.3, TOP + 2.0, 4.3), 'cloth:F6F6F6'); [sphere(g, (x, TOP + 3.6, z), 2.4, 'cloth:FFFFFF') for x, z in ((-1.6, -1.6), (1.6, -1.6), (-1.6, 1.6), (1.6, 1.6))]
    g.box((-4.35, TOP + 0.3, -4.35), (4.35, TOP + 0.9, 4.35), 'cloth:3A6AC0')
@item('hat_cowboy', 'GOLD')
def _(g, t): cowboy(g, t, 'leather:5A3A20', 'metal:C8CED8', 'gem:3A6AFF'); g.cbox((0, TOP + 1.2, -4.0), (1.6, 1.6, 0.2), 'star:E8E8F0')
@item('hat_pirate', 'GOLD')
def _(g, t): tricorn(g, t, 'leather:1A1414', 'metal:E8B530', 'skull'); g.cbox((-3.2, TOP + 4.6, 0.4), (0.6, 4.2, 1.6), 'fea:C02020', rot=(0, 0, 25))

# =========================================================== ACCESORIOS
def ears(g, mat, inner, h=2.6, w=2.0, x=2.8, tilt=12, nm='ears'):
    for sx in (-1, 1):
        e = g.g('%s%s_sway' % (nm, 'r' if sx < 0 else 'l'), (sx * x, TOP, 0.5))
        e.cbox((sx * x, TOP + h / 2, 0.5), (w, h, 0.7), mat, rot=(0, 0, -sx * tilt)); e.cbox((sx * x, TOP + h / 2 - 0.1, 0.1), (w * 0.55, h * 0.72, 0.1), inner, rot=(0, 0, -sx * tilt))
@item('acc_cat_ears', 'GOLD')
def _(g, t): ears(g, 'fur:E08A3A', 'fur:FFC0C0'); 
@item('acc_black_cat_ears', 'GOLD')
def _(g, t): ears(g, 'fur:1A1A1E', 'fur:FF9AB0')
@item('acc_fox_ears', 'GOLD')
def _(g, t): ears(g, 'fur:E0601A', 'fur:F4F0E8', 3.2, 2.4, 2.8, 18)
@item('acc_bunny_ears', 'GOLD')
def _(g, t): ears(g, 'fur:F4F0E8', 'fur:FFB0C8', 6.0, 1.6, 1.8, 6)
@item('acc_snow_bunny_ears', 'GOLD', 'flake:FFFFFF')
def _(g, t): ears(g, 'fur:FFFFFF', 'fur:BFE8FF', 6.0, 1.6, 1.8, 6); g.cbox((0, TOP + 0.4, 0), (8.6, 0.6, 8.6), 'cloth:7AC8FF')
def headset(g, t, band, cup, light=None, mic=True):
    g.box((-4.9, TOP - 0.2, -0.6), (4.9, TOP + 0.8, 0.6), band)
    for sx in (-1, 1): g.box((sx * 4.4, TOP - 0.2, -0.6), (sx * 5.0, TOP + 0.6, 0.6), band); g.box((sx * 4.4, 26.6, -1.8), (sx * 5.6, 30.0, 1.8), cup)
    if light:
        for sx in (-1, 1): g.box((sx * 5.6, 27.2, -1.2), (sx * 5.75, 29.4, 1.2), light)
    if mic: g.cbox((-4.9, 26.2, -3.0), (0.4, 0.4, 3.6), band, rot=(0, -20, 0)); g.cbox((-3.6, 26.0, -4.6), (0.8, 0.8, 0.8), cup)
@item('acc_cat_headset', 'GOLD')
def _(g, t): headset(g, t, 'cloth:FF8AC0', 'cloth:F4F0F4', 'e:FF8AC0', False); ears(g, 'cloth:FF8AC0', 'cloth:FFFFFF')
@item('acc_headphones', 'GOLD')
def _(g, t): headset(g, t, 'pmetal:2A2A30', 'cloth:3A3A44', None, False)
@item('acc_rgb_headphones', 'RAINBOW')
def _(g, t): headset(g, t, 'pmetal:1A1A20', 'pmetal:2A2A30', 'rainbow', False)
@item('acc_storm_headset', 'FLICKER', 'bolt2:FFF27A')
def _(g, t):
    headset(g, t, 'metal:3A4058', 'metal:E8D040', 'e:FFF27A', True); f = g.g('flicker_bolts', (0, 28, 0))
    for sx in (-1, 1): card(f, (sx * 6.8, 29, 0), 2.4, 'bolt2:FFF27A', rot=(0, 90, 0))
def glasses(g, lens, frame, shape='rect', y=28.6, w=3.0, h=1.6):
    for sx in (-1, 1):
        cx = sx * 2.1
        if shape == 'heart': g.cbox((cx, y, -4.75), (w, w, 0.12), lens)
        elif shape == 'round': g.cbox((cx, y, -4.75), (w, w, 0.12), 'ink:' + lens.split(':')[1] if ':' in lens else lens)
        else: g.box((cx - w / 2, y - h / 2, -4.8), (cx + w / 2, y + h / 2, -4.65), lens); g.box((cx - w / 2 - 0.2, y + h / 2, -4.85), (cx + w / 2 + 0.2, y + h / 2 + 0.3, -4.6), frame)
    g.box((-0.6, y + 0.3, -4.85), (0.6, y + 0.6, -4.6), frame)
    for sx in (-1, 1): g.box((sx * 4.55, y + 0.2, -4.6), (sx * 4.75, y + 0.6, 0.5), frame)
@item('acc_cool_shades', 'GOLD')
def _(g, t): glasses(g, 'glass:1A1A2A', 'pmetal:1A1A1E')
@item('acc_sunglasses', 'GOLD')
def _(g, t): glasses(g, 'glass:3A2A1A', 'metal:E8B530')
@item('acc_heart_glasses', 'GOLD')
def _(g, t): glasses(g, 'heart:FF4A8A', 'metal:FF8AB0', 'heart', w=2.8)
@item('acc_nerd_glasses', 'GOLD')
def _(g, t): glasses(g, 'glass:DDEEFF', 'pmetal:1A1A1E', w=2.8, h=2.2); 
@item('acc_monocle', 'GOLD')
def _(g, t):
    g.cbox((2.1, 28.6, -4.75), (2.6, 2.6, 0.1), 'glass:DDEEFF'); ring_v = g.g('m', (2.1, 28.6, -4.8)); vring(ring_v, (2.1, 28.6, -4.8), 1.4, 10, 0.2, 0.2, 'metal:E8B530')
    g.cbox((3.4, 25.6, -4.7), (0.15, 4.4, 0.15), 'metal:E8B530', rot=(0, 0, 10))
@item('acc_steam_goggles', 'GOLD')
def _(g, t):
    g.box((-4.85, 30.0, -4.85), (4.85, 31.0, 4.85), 'leather:5A3A1A')
    for sx in (-1, 1):
        g.box((sx * 0.6, 29.4, -5.6), (sx * 3.8, 31.6, -4.7), 'metal:C08A40'); g.box((sx * 0.9, 29.7, -5.7), (sx * 3.5, 31.3, -5.6), 'glass:FFB040')
    g.cbox((4.3, 30.5, -3.0), (0.5, 1.6, 1.6), 'gear:C08A40', rot=(0, 90, 0))
def visor(g, mat, frame, y=28.8, h=1.8):
    g.box((-4.85, y - h / 2, -4.95), (4.85, y + h / 2, -4.6), mat); g.box((-4.95, y + h / 2, -5.0), (4.95, y + h / 2 + 0.3, 0), frame); g.box((-4.95, y - 0.3, -4.7), (-4.6, y + 0.3, 0.5), frame); g.box((4.6, y - 0.3, -4.7), (4.95, y + 0.3, 0.5), frame)
@item('acc_cyber_visor', 'PULSE')
def _(g, t): visor(g, 'e:3AD8FF', 'pmetal:2A2A34')
@item('acc_scanner_visor', 'PULSE')
def _(g, t):
    visor(g, 'e:FF3A3A', 'pmetal:2A2A34'); s = g.g('scan_flicker', (0, 28.8, -5.1)); s.box((-4.0, 28.6, -5.1), (4.0, 28.9, -5.0), 'e:FFFFFF')
    g.cbox((-5.2, 29.6, -2.0), (0.6, 2.4, 0.6), 'pmetal:2A2A34'); gem(g, (-5.2, 31.2, -2.0), 0.7, 'gem:FF3A3A')
@item('acc_dragon_eyes', 'PULSE')
def _(g, t):
    S = 'scale:C0283A:5A0C14'; D = dk(S)
    slit_eyes(g, (-2.2, 2.2), 28.6, -4.72, 'eye:FFB020', D, w=2.2, h=1.3)
    for sx in (-1, 1):
        g.cbox((sx * 2.2, 28.6, -4.66), (2.6, 1.7, 0.1), S)                                  # párpado de escama
        for k in range(4): g.cbox((sx * (4.2 - k * 0.15), 28.9 - k * 0.8, -4.2 + k * 0.55), (0.35, 0.8 - k * 0.1, 0.9), D if k % 2 else S, rot=(40, 0, 0))
        for k in range(3): g.cbox((sx * (3.3 + k * 0.4), 27.2 - k * 0.3, -4.75), (0.6, 0.5, 0.1), S, rot=(0, 0, sx * 30))
        seg(g, (sx * 3.6, 30.2, -4.7), (sx * 5.0, 31.4, -3.6), 0.4, 'pmetal:1A1414')         # espolón de la ceja
def horns(g, mat, tip, n=5, up=1.0, spread=30, x=3.0, fwd=0.5, s=1.0, nm='horn'):
    for sx in (-1, 1):
        for k in range(n): g.cbox((sx * (x + k * 0.8 * s), TOP + 0.4 + k * up * s - k * k * 0.06, fwd * k * 0.6), ((1.4 - k * 0.2) * s, 1.3 * s, (1.4 - k * 0.2) * s), mat if k < n - 1 else tip, rot=(-15, 0, -sx * spread))
@item('acc_demon_horns', 'GOLD')
def _(g, t): horns(g, 'pmetal:3A1A1A', 'pmetal:6A2A2A', 5, 1.1, 20)
@item('acc_devil_horns', 'PULSE')
def _(g, t): horns(g, 'pmetal:C01818', 'e:FF5A3A', 5, 1.2, 15); g.cbox((0, 24.8, 4.9), (0.5, 0.5, 0.5), 'pmetal:C01818')
@item('acc_crystal_horns', 'PULSE')
def _(g, t): horns(g, 'crys:7AF0FF', 'crys:DFFFFF', 5, 1.2, 18)
@item('acc_dragon_horns', 'FLICKER', 'glow:FF8A2A')
def _(g, t):
    H_ = 'pmetal:2A1A1A'; L = 'e:FF6A1A'
    for sx in (-1, 1):
        curved_horn(g, (sx * 2.6, TOP + 0.2, -0.5), (sx * 4.8, TOP + 6.8, 0.4), (sx * 6.2, TOP + 7.4, 5.6), 2.0, 0.55, H_, L, 9, ring='flat:FF5A10')
        curved_horn(g, (sx * 4.2, TOP - 1.2, -1.6), (sx * 6.2, TOP + 0.4, 0.4), (sx * 7.0, TOP - 0.6, 3.4), 0.9, 0.35, H_, L, 4)
        for k in range(3): seg(g, (sx * 4.0, TOP - 0.2, -2.6 + k * 1.6), (sx * 4.9, TOP + 1.0, -2.0 + k * 1.6), 0.4, H_)
    spine_row(g, [((0, TOP + 0.3, -2.4 + k * 1.6), (0, 1, 0.5)) for k in range(5)], 'scale:C0283A:5A0C14', 0.7, 1.1)
    em = g.g('flicker_embers', (0, TOP + 4, 3))
    for k, (x, y, z) in enumerate(((-6.0, TOP + 6.0, 5.0), (6.4, TOP + 5.4, 6.0), (-5.0, TOP + 7.0, 2.0), (5.2, TOP + 7.4, 3.0))): em.cbox((x, y, z), (0.35, 0.35, 0.35), L)
@item('acc_antlers', 'GOLD', 'leaf:9AE070')
def _(g, t):
    for sx in (-1, 1):
        a = g.g('antler', (sx * 2.6, TOP, 0)); a.cbox((sx * 3.0, TOP + 2.0, 0), (0.7, 4.0, 0.7), 'wood:8A6A40', rot=(0, 0, -sx * 20))
        a.cbox((sx * 4.6, TOP + 3.8, 0), (3.0, 0.6, 0.6), 'wood:8A6A40', rot=(0, 0, sx * 25)); a.cbox((sx * 3.6, TOP + 5.2, 0), (0.6, 2.2, 0.6), 'wood:8A6A40')
        a.cbox((sx * 5.8, TOP + 5.0, 0), (0.6, 2.2, 0.6), 'wood:8A6A40', rot=(0, 0, -sx * 15))
        for k in range(3): a.cbox((sx * (3.4 + k * 1.1), TOP + 4.4 + k * 0.6, 0.4), (1.2, 1.4, 0.1), 'leaf:5AB040', rot=(0, 0, sx * 30 * k))
        a.cbox((sx * 3.0, TOP + 6.2, 0.3), (1.2, 1.2, 0.1), 'flower:FF9AC0')
def tiara(g, metal, gems, y=TOP - 0.6):
    g.box((-4.7, y, -4.7), (4.7, y + 0.6, -4.5), metal)
    for sx in (-1, 1): g.box((sx * 4.5, y, -4.7), (sx * 4.7, y + 0.6, 0.5), metal)
    for k in range(5): x = -2.4 + k * 1.2; h = 1.6 - abs(k - 2) * 0.4; g.cbox((x, y + 0.6 + h / 2, -4.6), (0.5, h, 0.3), metal); gem(g, (x, y + 0.9 + h, -4.6), 0.6 + (0.3 if k == 2 else 0), gems[k % len(gems)])
@item('acc_crystal_tiara', 'PULSE')
def _(g, t): tiara(g, 'metal:D6DCE8', ('crys:7AF0FF', 'crys:FF8AE0'))
@item('acc_crown', 'GOLD')
def _(g, t): crown(g, t, 'metal:E8B530', ('gem:FF2E4C', 'gem:3A6AFF'))
@item('acc_flame_crown', 'FLICKER', 'glow:FFB040')
def _(g, t):
    crown(g, t, 'pmetal:2A1A14', ('gem:FF6A1A',), 6); f = g.g('flicker_flames', (0, TOP + 3, 0))
    for k in range(6): a = 2 * math.pi * k / 6; xcard(f, (math.cos(a) * 3.6, TOP + 4.0, math.sin(a) * 3.6), 2.8, 'flame:FFF6A0:FF4A1A')
@item('acc_void_crown', 'PULSE', 'star:E0C0FF')
def _(g, t): crown(g, t, 'pmetal:1A1424', ('crys:B25CFF', 'gem:FF3AD8'), 8, 3.9, 2.8); orbit_gems(g, ('crys:B25CFF',), 4, TOP + 5.5, 5.2)
@item('acc_demon_crown', 'FLICKER', 'glow:FF3A3A')
def _(g, t):
    crown(g, t, 'pmetal:2A0A10', ('gem:FF2E4C',), 6, 3.9, 2.0); horns(g, 'pmetal:1A0A0E', 'e:FF2A3A', 6, 1.2, 25, 3.4, 1.0, 1.1)
    halo(g, TOP + 6.0, 3.2, 'e:FF3A3A', 'halo_spinr_bob')
@item('acc_flower_crown', 'GOLD')
def _(g, t):
    ring(g, (0, TOP + 0.2, 0), 4.4, 14, 0.6, 0.6, 'leaf:3A8A30')
    for k in range(8): a = 2 * math.pi * k / 8; g.cbox((math.cos(a) * 4.5, TOP + 0.7, math.sin(a) * 4.5), (1.4, 1.4, 0.1), ('flower:FF9AC0', 'flower:FFE040', 'flower:9AC0FF')[k % 3], rot=(0, -math.degrees(a) - 90, 0))
@item('acc_flower_band', 'GOLD')
def _(g, t):
    g.box((-4.75, TOP - 1.4, -4.75), (4.75, TOP - 0.6, 4.75), 'cloth:FFB0D0')
    for k in range(3): g.cbox((2.6 + k * 0.9, TOP - 0.4 + (k % 2) * 0.6, -4.8), (1.4, 1.4, 0.1), ('flower:FF6AA0', 'flower:FFFFFF', 'flower:FFE040')[k])
@item('acc_ninja_band', 'GOLD')
def _(g, t):
    g.box((-4.75, 29.6, -4.75), (4.75, 30.8, 4.75), 'cloth:C01818'); g.cbox((0, 30.2, -4.85), (2.2, 1.0, 0.1), 'metal:C8CED8')
    tl = g.g('tails_sway', (1, 30, 4.8)); tl.cbox((1.2, 28.6, 5.6), (0.8, 3.0, 0.15), 'cloth:C01818', rot=(30, 0, 15)); tl.cbox((2.4, 28.8, 5.4), (0.8, 2.6, 0.15), 'cloth:C01818', rot=(25, 0, 35))
def mask(g, base, detail=None, y0=24.4, y1=31.0, eye='flat:0A0A0A'):
    g.box((-4.1, y0, -4.85), (4.1, y1, -4.55), base)
    for sx in (-1, 1): g.cbox((sx * 1.8, 28.8, -4.9), (1.6, 1.0, 0.1), eye)
    if detail: detail(g)
@item('acc_skull_mask', 'GOLD')
def _(g, t): mask(g, 'bone', lambda g: [g.cbox((x, 25.4, -4.9), (0.5, 1.0, 0.1), 'flat:2A2A2A') for x in (-1.5, -0.5, 0.5, 1.5)] and g.cbox((0, 27.2, -4.9), (0.8, 0.8, 0.1), 'flat:1A1A1A', rot=(0, 0, 45)), eye='flat:0A0A0A')
@item('acc_ninja_mask', 'GOLD')
def _(g, t):
    g.box((-4.7, 24.0, -4.7), (4.7, 28.2, 4.7), 'cloth:1A1A22'); g.box((-4.75, 30.0, -4.75), (4.75, 31.0, 4.75), 'cloth:1A1A22'); g.cbox((0, 30.5, -4.85), (2.0, 0.8, 0.1), 'metal:C8CED8')
    tl = g.g('tails_sway', (1, 30, 4.8)); tl.cbox((1.2, 28.6, 5.6), (0.8, 3.0, 0.15), 'cloth:1A1A22', rot=(30, 0, 15)); tl.cbox((2.4, 28.8, 5.4), (0.8, 2.6, 0.15), 'cloth:1A1A22', rot=(25, 0, 35))
@item('acc_oni_mask', 'FLICKER', 'glow:FF3A3A')
def _(g, t):
    mask(g, 'pmetal:C01818', lambda g: [g.cbox((x, 25.0, -5.0), (0.6, 1.4, 0.3), 'fang', rot=(0, 0, 0)) for x in (-1.8, 1.8)], eye='e:FFE040')
    horns(g, 'metal:E8B530', 'metal:FFF0A0', 4, 1.2, 10, 2.2, -0.5, 0.9); g.box((-4.1, 30.6, -4.95), (4.1, 31.4, -4.8), 'flat:1A1A1A')
@item('acc_fox_mask', 'PULSE')
def _(g, t):
    mask(g, 'flat:F4F4F4', lambda g: (g.box((-1.6, 25.0, -6.4), (1.6, 27.4, -4.8), 'flat:F4F4F4'), g.cbox((0, 27.0, -6.5), (0.8, 0.6, 0.1), 'flat:1A1A1A')), eye='e:FF3A3A')
    for sx in (-1, 1): g.cbox((sx * 1.8, 29.6, -4.95), (1.6, 0.3, 0.1), 'e:FF3A3A', rot=(0, 0, sx * 20))
    ears(g, 'flat:F4F4F4', 'flat:FF4A4A', 2.6, 2.0, 2.6, 15)
@item('acc_dragon_mask', 'FLICKER', 'glow:FFA040')
def _(g, t):
    S = 'scale:C0283A:5A0C14'; D = dk(S); HN = 'pmetal:2A1A1A'
    g.box((-4.3, 25.6, -5.2), (4.3, 31.2, -4.55), S)                                          # placa de la cara
    g.box((-3.0, 24.6, -7.4), (3.0, 28.2, -5.1), S); g.box((-2.2, 24.8, -8.8), (2.2, 27.4, -7.2), S)   # hocico
    g.box((-2.6, 28.1, -7.3), (2.6, 28.5, -5.1), D); g.box((-1.8, 27.3, -8.7), (1.8, 27.6, -7.3), D)
    for sx in (-1, 1):
        g.cbox((sx * 0.9, 26.6, -8.85), (0.6, 0.4, 0.1), DARK); None
        g.cbox((sx * 1.7, 24.0, -8.0), (0.4, 1.2, 0.4), TEETH); g.cbox((sx * 2.6, 24.3, -6.4), (0.3, 0.8, 0.3), TEETH)
        g.cbox((sx * 2.1, 30.3, -5.3), (2.8, 0.6, 1.0), D, rot=(0, 0, -sx * 14))                   # ceja
        for k in range(3):                                                                    # aletas de las mejillas
            p = (sx * 4.3, 28.6 - k * 1.3, -4.9); q = (sx * (6.2 - k * 0.3), 29.4 - k * 1.6, -3.4)
            seg(g, p, q, 0.4, HN, h=0.4); g.cbox(((p[0] + q[0]) / 2, (p[1] + q[1]) / 2 - 0.3, -4.1), (1.4, 0.9, 0.1), D, rot=(0, -sx * 40, 0))
    slit_eyes(g, (-2.0, 2.0), 29.2, -5.25, 'eye:FFB020', D, w=1.7, h=0.95)
    for sx in (-1, 1): curved_horn(g, (sx * 2.6, 31.0, -4.9), (sx * 4.2, 34.2, -4.0), (sx * 5.2, 34.6, -0.6), 1.2, 0.4, HN, 'e:FF6A1A', 6)
    spine_row(g, [((0, 31.2, -5.0 + k * 0.1), (0, 1, 0.6)) for k in range(1)], HN, 1.6, 1.6)
@item('acc_mustache', 'GOLD')
def _(g, t):
    for sx in (-1, 1): g.cbox((sx * 1.4, 25.9, -4.75), (2.6, 0.9, 0.3), 'fur:3A2414', rot=(0, 0, sx * 12)); g.cbox((sx * 2.9, 26.4, -4.75), (0.9, 0.9, 0.3), 'fur:3A2414', rot=(0, 0, sx * 40))
def halo_item(g, t, mat, y=TOP + 3.4, r=3.2):
    halo(g, y, r, mat); g.box((-0.15, TOP + 0.2, 3.0), (0.15, y - 0.2, 3.3), 'metal:E8B530') if False else None
@item('acc_halo_gold', 'GOLD', 'star:FFF6C0')
def _(g, t): halo(g, TOP + 3.4, 3.2, 'e:FFE680')
@item('acc_soul_halo', 'FLICKER', 'ink:5AD8FF')
def _(g, t):
    halo(g, TOP + 3.4, 3.4, 'e:5AD8FF'); f = g.g('flicker_flames', (0, TOP + 4, 0))
    for k in range(6): a = 2 * math.pi * k / 6; xcard(f, (math.cos(a) * 3.4, TOP + 4.4, math.sin(a) * 3.4), 1.4, 'flame:CFFFFF:2AA8FF')
@item('acc_fire_halo', 'FLICKER', 'glow:FFB040')
def _(g, t):
    halo(g, TOP + 3.4, 3.4, 'e:FFB040'); f = g.g('flicker_flames', (0, TOP + 4, 0))
    for k in range(8): a = 2 * math.pi * k / 8; xcard(f, (math.cos(a) * 3.4, TOP + 4.4, math.sin(a) * 3.4), 1.6, 'flame:FFF6A0:FF4A1A')
@item('acc_gyro_halo', 'PULSE')
def _(g, t):
    for k, (tilt, mat) in enumerate((((0, 0, 0), 'e:3AD8FF'), ((70, 0, 0), 'metal:D6DCE8'), ((0, 0, 70), 'e:FF3AD8'))):
        h = g.g('gyro%d_%s' % (k, 'spin' if k == 0 else ('spinx' if k == 1 else 'spinz')), (0, TOP + 4.0, 0), tilt); ring(h, (0, TOP + 4.0, 0), 2.8 - k * 0.5, 12, 0.3, 0.3, mat)
    gem(g, (0, TOP + 4.0, 0), 0.9, 'gem:3AD8FF')
@item('acc_angel_wings_head', 'RAINBOW')
def _(g, t):
    for sx, nm in ((-1, 'wr_flapr'), (1, 'wl_flapl')):
        w = g.g(nm, (sx * 4.6, 29.0, 1.0))
        for k in range(4): w.cbox((sx * (5.6 + k * 0.7), 29.8 + k * 0.9, 1.2 + k * 0.3), (3.0 - k * 0.3, 0.8, 1.0), 'fea:FFFFFF', rot=(0, 0, sx * (20 + k * 14)))
    halo(g, TOP + 3.0, 2.8, 'e:FFF6C0')
@item('acc_orbit_gems', 'PULSE')
def _(g, t): orbit_gems(g, ('gem:FF2E4C', 'gem:3A6AFF', 'gem:2EE07A', 'gem:FFC83A'), 4, TOP + 2.0, 5.4)
@item('acc_coin_orbit', 'GOLD', 'coin')
def _(g, t):
    for k, (y, r, nm) in enumerate(((TOP + 1.6, 5.6, 'spin_coins'), (TOP + 4.0, 4.0, 'spinr_coins2'))):
        o = g.g(nm, (0, y, 0))
        for i in range(6 - k): a = 2 * math.pi * i / (6 - k); o.cbox((math.cos(a) * r, y, math.sin(a) * r), (1.8, 1.8, 0.25), 'coin', rot=(0, -math.degrees(a), 0))
