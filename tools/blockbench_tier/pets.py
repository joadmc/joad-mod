"""Mascotas Común a Mítica como proyectos de Blockbench (grupo raíz 'pet', ~8 bloques de alto, mira hacia -Z)."""
import math
from bb2 import G, ring, gem, card, xcard, sphere, cloud, bolt
from common import add, tier

def PET(): return G('pet', (0, 4, 0))
def eyes(g, y, z, x=0.9, s=0.8, mat='pupil'):
    for sx in (-1, 1): g.cbox((sx * x, y, z), (s, s, 0.1), mat)
def bonus(p, t, mat, top=9.0):
    if t >= 2:
        s = p.g('sparkles_spin', (0, 5, 0))
        for k in range(2 + t): a = 2 * math.pi * k / (2 + t); card(s, (math.cos(a) * 5.2, 4 + 1.6 * math.sin(k * 1.7), math.sin(a) * 5.2), 0.8, mat, rot=(0, -math.degrees(a), 0))
    if t >= 3: h = p.g('halo_spin_bob', (0, top + 1.6, 0)); ring(h, (0, top + 1.6, 0), 1.8, 10, 0.3, 0.4, 'e:FFE680' if t == 3 else 'e:FFFFFF')
    if t >= 4:
        for i in range(5): a = 2 * math.pi * i / 5; p.cbox((math.cos(a) * 1.1, top + 0.4, math.sin(a) * 1.1), (0.5, 0.9, 0.3), 'metal:E8B530', rot=(0, -math.degrees(a) - 90, 0))
def pet(id, glow, spark='star:FFF6C0', top=9.0):
    def deco(fn):
        def build():
            t = tier(id); p = PET(); fn(p, t); bonus(p, t, spark, top); return [p]
        add('body', id, glow, build); return fn
    return deco

# ------------------------------------------------ arquetipos
def slime(p, t, mat, inner, eye='pupil', size=5.0, crown=None):
    b = p.g('body_pulse', (0, 0, 0)); s = size
    b.cbox((0, s / 2, 0), (s, s, s), mat); b.cbox((0, s / 2, 0), (s * 0.6, s * 0.6, s * 0.6), inner)
    eyes(b, s * 0.62, -s / 2 - 0.06, s * 0.2, s * 0.18, eye); b.cbox((0, s * 0.35, -s / 2 - 0.06), (s * 0.14, s * 0.1, 0.1), 'flat:1A1A1A')
def ghost(p, t, mat, eye='flat:1A1A2A'):
    b = p.g('body_bob', (0, 4, 0)); b.cbox((0, 5, 0), (4.2, 4.6, 4.2), mat)
    for k in range(4): x = -1.6 + k * 1.05; b.cbox((x, 2.2 - (k % 2) * 0.4, 0), (1.0, 1.6, 4.0), mat)
    eyes(b, 5.6, -2.16, 0.9, 0.9, eye); b.cbox((0, 4.3, -2.16), (1.0, 0.8, 0.1), eye)
    for sx in (-1, 1): b.cbox((sx * 2.6, 4.2, 0), (1.0, 1.0, 1.2), mat, rot=(0, 0, sx * 30))
def quad(p, t, fur, belly, ear, tail, eye='pupil', snout=None, ears='cat', tail_len=4, fluffy=False):
    p.cbox((0, 3.0, 0.4), (3.0, 2.6, 5.0), fur); p.cbox((0, 2.2, 0.4), (2.4, 0.8, 4.4), belly)
    for sx in (-1, 1):
        for z in (-1.4, 2.2): p.cbox((sx * 0.9, 0.9, z), (1.0, 1.8, 1.0), fur)
    hd = p.g('head_bob', (0, 4.6, -2.0))
    hd.cbox((0, 5.0, -2.8), (3.2, 2.8, 2.8), fur)
    if snout: hd.cbox((0, 4.3, -4.5), (1.6, 1.2, 1.0), snout); hd.cbox((0, 4.7, -5.05), (0.6, 0.4, 0.1), 'flat:1A1A1A')
    eyes(hd, 5.4, -4.25, 0.8, 0.6, eye)
    for sx in (-1, 1):
        if ears == 'cat': hd.cbox((sx * 1.0, 6.9, -2.6), (0.9, 1.2, 0.5), ear, rot=(0, 0, -sx * 15))
        elif ears == 'fox': hd.cbox((sx * 1.0, 7.1, -2.6), (1.1, 1.6, 0.5), ear, rot=(0, 0, -sx * 15))
        elif ears == 'bunny': hd.cbox((sx * 0.7, 8.0, -2.2), (0.8, 3.2, 0.5), ear, rot=(-10, 0, -sx * 8))
        elif ears == 'wolf': hd.cbox((sx * 1.0, 7.0, -2.4), (1.0, 1.3, 0.6), ear)
    tl = p.g('tail_sway', (0, 3.6, 2.8))
    for k in range(tail_len): w = (1.2 if fluffy else 0.7) * (1 + (0.25 * k if fluffy else 0)); tl.cbox((0, 3.8 + k * 0.6, 3.2 + k * 0.6), (w, w, 1.0), tail if k == tail_len - 1 else fur, rot=(-30, 0, 0))
def bird(p, t, body, belly, wing, beak, eye='pupil', crest=None, tail=None, size=1.0):
    s = size; p.cbox((0, 3.4 * s, 0), (3.0 * s, 3.4 * s, 3.2 * s), body); p.cbox((0, 3.0 * s, -1.65 * s), (2.2 * s, 2.4 * s, 0.1), belly)
    hd = p.g('head_bob', (0, 5.4 * s, 0)); hd.cbox((0, 6.0 * s, -0.3), (2.6 * s, 2.4 * s, 2.6 * s), body)
    hd.cbox((0, 5.6 * s, -1.9 * s), (0.8, 0.6, 0.9), beak); eyes(hd, 6.3 * s, -1.62 * s, 0.7 * s, 0.6, eye)
    if crest:
        for k in range(3): hd.cbox((0, 7.4 * s + k * 0.3, 0.2 + k * 0.6), (0.4, 1.2, 0.6), crest, rot=(-20 - k * 10, 0, 0))
    for sx in (-1, 1):
        w = p.g('wing%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 1.5 * s, 4.4 * s, 0))
        for k in range(3): w.cbox((sx * (2.2 + k * 0.9) * s, 4.0 * s + k * 0.4, 0.2), (1.4 * s, 2.6 * s - k * 0.4, 0.3), wing, rot=(0, 0, sx * (10 + k * 12)))
        p.cbox((sx * 0.7, 1.0, 0), (0.4, 1.4, 0.4), beak)
    if tail:
        tl = p.g('tail_sway', (0, 2.6 * s, 1.6 * s))
        for k in range(3): tl.cbox(((k - 1) * 0.7, 2.4 * s, 2.6 * s), (0.8, 0.3, 2.4 * s), tail, rot=(-20, (k - 1) * 20, 0))
def _seg(g, p, q, w, mat, h=None, name=None):
    """Un cubo que va del punto p al q (para huesos, cuernos y dedos)."""
    d = [q[k] - p[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d)) or 0.01
    a = math.degrees(math.asin(max(-1.0, min(1.0, -d[1] / L)))); b = math.degrees(math.atan2(d[0], d[2]))
    c = [(p[k] + q[k]) / 2 for k in range(3)]
    g.cbox(c, (w, h if h is not None else w, L + w * 0.3), mat, rot=(a, b, 0), name=name)

def _dk(mat):
    """Versión oscura de un material (escamas del lomo, cejas)."""
    p = mat.split(':')
    if p[0] in ('scale', 'mem', 'memv') and len(p) >= 3: return 'scale:%s:%s' % (p[2], p[2])
    if p[0] == 'lava': return 'rock:2A1A18'
    if len(p) >= 2 and len(p[1]) == 6:
        c = int(p[1], 16); c = ((c >> 16 & 255) * 6 // 10) << 16 | ((c >> 8 & 255) * 6 // 10) << 8 | (c & 255) * 6 // 10
        return '%s:%06X' % (p[0], c)
    return mat

TEETH = 'metal:F4ECD8'; CLAW = 'pmetal:1A1418'; MOUTH = 'flat:5A0E16'; DARK = 'flat:0A0A0A'

def mini_dragon(p, t, body, belly, wing, horn, eye, tip):
    """v3.4: dragoncito vivo. Respira, mira a los lados, abre la boca, parpadea, bate unas alas con dedos y garras
    y latiguea la cola. Grupos: body_breathe, head_nod, jaw, eyes_blink, wingX_flapX, tail_wag0..6."""
    dk = _dk(body)
    b = p.g('body_breathe', (0, 4.0, 0))
    # torso: pecho, caderas, panza con placas y púas del lomo
    b.cbox((0, 4.3, -0.9), (3.6, 3.2, 3.0), body); b.cbox((0, 4.0, 1.5), (3.2, 2.8, 2.6), body)
    b.cbox((0, 5.85, 0.2), (2.2, 0.4, 4.4), dk)
    for k in range(5): b.cbox((0, 2.72, -2.0 + k * 1.0), (2.5 - abs(k - 2) * 0.2, 0.35, 0.85), belly)
    for k in range(5): b.cbox((0, 6.2 - k * 0.12, -1.8 + k * 1.05), (0.3, 0.9 - k * 0.08, 0.9 - k * 0.08), horn, rot=(45, 0, 0))
    # cuello
    b.cbox((0, 5.6, -2.7), (2.3, 2.1, 1.6), body, rot=(-15, 0, 0)); b.cbox((0, 6.3, -3.4), (2.0, 1.9, 1.4), body, rot=(-25, 0, 0))
    b.cbox((0, 5.0, -3.0), (1.6, 0.3, 1.6), belly, rot=(-30, 0, 0))
    # cabeza
    hd = b.g('head_nod', (0, 6.8, -3.9))
    hd.cbox((0, 7.2, -5.0), (3.0, 2.4, 2.6), body)
    hd.cbox((0, 7.0, -7.0), (2.0, 1.2, 1.8), body); hd.cbox((0, 7.65, -6.7), (1.4, 0.2, 1.4), dk)
    for sx in (-1, 1):
        hd.cbox((sx * 0.5, 7.4, -7.92), (0.35, 0.25, 0.1), DARK)                                   # orificios de la nariz
        hd.cbox((sx * 0.95, 8.5, -5.7), (1.2, 0.4, 1.5), dk, rot=(0, 0, -sx * 12))                 # cejas
        hd.cbox((sx * 0.8, 6.25, -7.6), (0.25, 0.45, 0.25), TEETH)                                 # colmillos de arriba
        hd.cbox((sx * 0.95, 6.3, -6.7), (0.2, 0.3, 0.2), TEETH)
        hd.cbox((sx * 1.6, 7.0, -4.2), (0.15, 1.7, 1.5), wing, rot=(0, sx * 25, 0))                # aletas de las mejillas
        hd.cbox((sx * 1.55, 6.4, -4.9), (0.5, 0.5, 0.5), dk, rot=(45, 0, 45))
        # cuernos curvos hacia atrás, en 4 segmentos
        q = (sx * 0.9, 8.3, -4.4)
        for k in range(4):
            a = math.radians(50 - k * 18); n = (q[0] + sx * 0.18, q[1] + math.sin(a) * 0.85, q[2] + math.cos(a) * 0.9)
            _seg(hd, q, n, 0.75 - k * 0.14, horn if k < 3 else tip); q = n
        _seg(hd, (sx * 1.3, 7.6, -4.0), (sx * 1.7, 7.9, -2.9), 0.35, horn)                         # cuernito de atrás
    e = hd.g('eyes_blink', (0, 7.75, -5.9))
    for sx in (-1, 1):
        e.cbox((sx * 1.52, 7.75, -5.9), (0.12, 0.75, 0.95), eye); e.cbox((sx * 1.58, 7.75, -5.9), (0.08, 0.7, 0.22), DARK)
    jw = hd.g('jaw', (0, 6.4, -5.3))
    jw.cbox((0, 6.05, -6.6), (1.8, 0.6, 2.6), body); jw.cbox((0, 5.72, -6.4), (1.5, 0.15, 2.2), belly)
    jw.cbox((0, 6.38, -6.5), (1.4, 0.1, 2.1), MOUTH)
    for sx in (-1, 1): jw.cbox((sx * 0.6, 6.5, -7.6), (0.22, 0.35, 0.22), TEETH)
    # patas con muslo, pierna, pie y tres garras
    for sx in (-1, 1):
        for z, big in ((-1.6, 1.0), (1.9, 1.2)):
            b.cbox((sx * 1.65, 3.4, z), (1.1 * big, 1.8, 1.4 * big), body)
            b.cbox((sx * 1.7, 1.7, z + 0.25), (0.85, 1.7, 0.85), body)
            b.cbox((sx * 1.7, 0.45, z - 0.25), (1.15, 0.6, 1.5), dk)
            for k in (-1, 0, 1): b.cbox((sx * 1.7 + k * 0.38, 0.35, z - 1.15), (0.24, 0.32, 0.45), CLAW, rot=(20, 0, 0))
    # alas: brazo, antebrazo, muñeca con garra, tres dedos y membrana entre ellos
    for sx in (-1, 1):
        sd = 'r' if sx < 0 else 'l'
        w = b.g('wing%s_flap%s' % (sd, sd), (sx * 1.6, 5.7, -0.4))
        sh, el, wr = (sx * 1.6, 5.7, -0.4), (sx * 3.4, 7.7, 0.2), (sx * 5.1, 8.4, 0.7)
        _seg(w, sh, el, 0.55, horn); _seg(w, el, wr, 0.45, horn)
        w.cbox(el, (0.6, 0.6, 0.6), dk, rot=(45, 0, 45)); w.cbox(wr, (0.55, 0.55, 0.55), dk, rot=(45, 0, 45))
        _seg(w, wr, (sx * 5.4, 9.3, 0.6), 0.25, CLAW)                                               # garra del pulgar
        tips = [(sx * 9.0, 7.0, 1.2), (sx * 8.0, 4.6, 1.6), (sx * 6.0, 3.3, 1.8)]
        for tp in tips: _seg(w, wr, tp, 0.28, horn)
        # membrana: tiras finas en el plano del ala que tapan el hueco entre dedos (y del último dedo al cuerpo)
        pts = [wr] + tips + [(sx * 2.0, 4.2, 1.4)]
        fan = [(tips[0], tips[1]), (tips[1], tips[2]), (tips[2], (sx * 2.0, 4.2, 1.4))]
        for a2, b2 in fan:
            for f in (0.15, 0.38, 0.62, 0.85):
                m = tuple(a2[k] * (1 - f) + b2[k] * f for k in range(3))
                src = wr if a2 is not tips[2] else (sx * 3.4 * (1 - f) + sx * 5.1 * f, 7.7 * (1 - f) + 8.4 * f, 0.4)
                _seg(w, src, m, 0.14, wing, h=1.5)
        _seg(w, sh, (sx * 2.0, 4.2, 1.4), 0.14, wing, h=1.0)
    # cola: 7 segmentos encadenados; cada uno sigue al anterior con retraso, así ondula como un látigo
    parent = b; z = 2.8; y = 4.1; w0 = 1.7
    for k in range(7):
        tl = parent.g('tail_wag%d' % k, (0, y, z))
        L = 1.25; ny = y - 0.35 + k * 0.12; nz = z + L; wk = w0 - k * 0.2
        _seg(tl, (0, y, z), (0, ny, nz), wk, body, h=wk * 0.85)
        tl.cbox((0, (y + ny) / 2 - wk * 0.42, (z + nz) / 2), (wk * 0.7, 0.18, L * 0.8), belly)
        if k % 2 == 0: tl.cbox((0, (y + ny) / 2 + wk * 0.5, (z + nz) / 2), (0.25, 0.7 - k * 0.06, 0.7 - k * 0.06), horn, rot=(45, 0, 0))
        parent = tl; y = ny; z = nz
    for sx in (-1, 1): parent.cbox((sx * 0.55, y, z + 0.4), (1.2, 0.18, 1.3), horn, rot=(0, sx * 35, 0))
    gem(parent, (0, y, z + 0.9), 0.7, tip)
def jelly(p, t, bell, tent, inner):
    b = p.g('body_bob', (0, 5, 0))
    b.cbox((0, 6.0, 0), (4.4, 2.6, 4.4), bell); b.cbox((0, 7.4, 0), (3.0, 1.0, 3.0), bell); b.cbox((0, 5.8, 0), (2.4, 1.8, 2.4), inner)
    eyes(b, 6.0, -2.25, 0.9, 0.6)
    for k in range(6): a = 2 * math.pi * k / 6; tt = b.g('t%d_sway' % k, (math.cos(a) * 1.5, 4.6, math.sin(a) * 1.5)); tt.cbox((math.cos(a) * 1.5, 3.0, math.sin(a) * 1.5), (0.4, 3.4 + (k % 2), 0.4), tent)
def orb(p, t, core, shell, eye=None):
    b = p.g('orb_bob', (0, 5, 0)); sphere(b, (0, 5, 0), 1.9, core, shell)
    if eye: b.cbox((0, 5, -1.95), (2.2, 2.2, 0.1), eye)

# =========================================================== CATÁLOGO
@pet('pet_slime', 'GOLD', top=6)
def _(p, t): slime(p, t, 'slime:6AD84A', 'slime:3AA02A')
@pet('pet_green_slime', 'GOLD', top=6)
def _(p, t): slime(p, t, 'slime:4AC85A', 'slime:2A8A3A', size=4.4)
@pet('pet_gold_slime', 'GOLD', 'coin', top=6)
def _(p, t): slime(p, t, 'slime:F2C232', 'metal:E8B530'); gem(p, (0, 6.2, 0), 1.2, 'gem:FFC83A')
@pet('pet_lava_slime', 'FLICKER', 'glow:FFA040', top=6)
def _(p, t):
    slime(p, t, 'lava:FF7A1A', 'e:FFB040', 'e:FFE040'); f = p.g('flicker_flames', (0, 5.5, 0)); [xcard(f, (x, 6.0, z), 1.6, 'flame:FFF6A0:FF4A1A') for x, z in ((-1.4, -1), (1.2, 0.8), (0, 0))]
@pet('pet_ghost', 'PULSE', top=8)
def _(p, t): ghost(p, t, 'solid:E8EEFA')
@pet('pet_blue_ghost', 'PULSE', 'ink:7AD8FF', top=8)
def _(p, t): ghost(p, t, 'solid:9AD0F0', 'e:1A3A8A')
@pet('pet_cat', 'GOLD')
def _(p, t): quad(p, t, 'fur:8A8A90', 'fur:D0D0D4', 'fur:FFB0C0', 'fur:8A8A90', 'eye:5AD84A')
@pet('pet_orange_kitten', 'GOLD')
def _(p, t): quad(p, t, 'stripe:E08A3A:C06A1A', 'fur:F4E8D8', 'fur:FFB0C0', 'fur:F4E8D8', 'eye:5AD84A')
@pet('pet_shadow_cat', 'PULSE', 'ink:B060FF')
def _(p, t):
    quad(p, t, 'fur:1A1420', 'fur:2A2030', 'fur:6A3AA0', 'e:B060FF', 'e:B060FF'); s = p.g('smoke_bob', (0, 3, 3))
    for k in range(3): card(s, (0.6 * (k - 1), 2.4 + k * 1.2, 4.0 + k * 0.8), 1.2, 'ink:6A3AA0')
@pet('pet_fox', 'GOLD')
def _(p, t): quad(p, t, 'fur:E0601A', 'fur:F4F0E8', 'fur:E0601A', 'fur:F4F0E8', 'pupil', 'fur:F4F0E8', 'fox', 4, True)
@pet('pet_wolf', 'GOLD')
def _(p, t): quad(p, t, 'fur:C8C8CC', 'fur:F0F0F0', 'fur:A0A0A8', 'fur:C8C8CC', 'pupil', 'fur:E0E0E0', 'wolf', 3, True); p.cbox((0, 4.3, -2.6), (3.3, 0.6, 1.2), 'leather:C01818')
@pet('pet_bunny', 'GOLD')
def _(p, t): quad(p, t, 'fur:F4F0E8', 'fur:FFFFFF', 'fur:F4F0E8', 'fur:FFFFFF', 'pupil', 'fur:FFD0DC', 'bunny', 1, True)
@pet('pet_hop_bunny', 'GOLD')
def _(p, t): b = p.g('hop_bob', (0, 0, 0)); quad(b, t, 'fur:A07A5A', 'fur:F0E0D0', 'fur:A07A5A', 'fur:FFFFFF', 'pupil', 'fur:FFD0DC', 'bunny', 1, True)
@pet('pet_bee', 'GOLD')
def _(p, t):
    b = p.g('body_bob', (0, 5, 0)); b.cbox((0, 5, 0), (3.2, 3.0, 4.2), 'stripe:F2C232:1A1A1A'); eyes(b, 5.6, -2.12, 0.8, 0.8); b.cbox((0, 5, 2.4), (0.4, 0.4, 0.8), 'flat:1A1A1A')
    for sx in (-1, 1): w = b.g('w%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 0.8, 6.5, 0)); w.box((sx * 0.8, 6.5, -0.8), (sx * 3.6, 6.6, 1.4), 'mem:D8EEFF')
    for sx in (-1, 1): b.cbox((sx * 0.6, 7.0, -2.0), (0.2, 1.2, 0.2), 'flat:1A1A1A', rot=(-30, 0, 0))
@pet('pet_chick', 'GOLD')
def _(p, t): bird(p, t, 'fur:FFE040', 'fur:FFF0A0', 'fur:F0D030', 'flat:FF9A1A', size=0.85)
@pet('pet_penguin', 'GOLD')
def _(p, t): bird(p, t, 'fur:1A1A24', 'flat:F4F4F4', 'fur:1A1A24', 'flat:FF9A1A')
@pet('pet_baby_penguin', 'GOLD')
def _(p, t): bird(p, t, 'fur:8A8A98', 'flat:F4F4F4', 'fur:6A6A78', 'flat:1A1A1A', size=0.8)
@pet('pet_owl', 'GOLD')
def _(p, t): bird(p, t, 'fea:8A5A30', 'fur:E8D0A0', 'fea:6A4020', 'flat:E0A030', 'eye:FFC020', 'fea:6A4020')
@pet('pet_axolotl', 'GOLD')
def _(p, t):
    p.cbox((0, 1.6, 0), (2.6, 1.8, 5.0), 'skin:FF9AC0'); hd = p.g('head_bob', (0, 2, -2.5)); hd.cbox((0, 2.0, -3.4), (3.4, 2.0, 2.2), 'skin:FF9AC0')
    eyes(hd, 2.4, -4.55, 1.0, 0.5)
    for sx in (-1, 1):
        for k in range(3): hd.cbox((sx * 2.2, 2.0 + k * 0.6, -2.8 + k * 0.4), (1.4, 0.3, 0.3), 'skin:E04A8A', rot=(0, sx * 20, sx * (20 - k * 20)))
        p.cbox((sx * 1.6, 0.6, -1.4), (0.8, 0.4, 0.8), 'skin:FF9AC0'); p.cbox((sx * 1.6, 0.6, 1.4), (0.8, 0.4, 0.8), 'skin:FF9AC0')
    tl = p.g('tail_sway', (0, 1.6, 2.5)); tl.box((-0.2, 0.8, 2.5), (0.2, 2.6, 6.0), 'skin:FFB0D0')
@pet('pet_jellyfish', 'PULSE', 'bubble:BFE8FF')
def _(p, t): jelly(p, t, 'slime:7AB0F0', 'e:BFE8FF', 'e:FF9AE0')
@pet('pet_pink_jelly', 'PULSE', 'bubble:FFC0E0')
def _(p, t): jelly(p, t, 'slime:F08AC0', 'e:FFC0E0', 'e:FFFFFF')
@pet('pet_void_jelly', 'PULSE', 'star:E0C0FF')
def _(p, t): jelly(p, t, 'stars:140A2A:B060FF', 'e:B060FF', 'e:FF3AD8')
@pet('pet_drone', 'PULSE')
def _(p, t):
    b = p.g('body_bob', (0, 5, 0)); b.cbox((0, 5, 0), (3.4, 1.6, 3.4), 'metal:B8C0CC'); b.cbox((0, 4.6, -1.75), (1.4, 0.8, 0.1), 'e:3AD8FF')
    for sx in (-1, 1):
        for sz in (-1, 1):
            b.cbox((sx * 2.6, 5.4, sz * 2.6), (2.4, 0.3, 0.3), 'pmetal:3A4048', rot=(0, sx * sz * 45, 0))
            r = b.g('rotor_spin_fast', (sx * 3.4, 5.8, sz * 3.4)); r.cbox((sx * 3.4, 5.8, sz * 3.4), (2.4, 0.1, 0.4), 'pmetal:2A2A30')
@pet('pet_robot', 'PULSE')
def _(p, t):
    p.cbox((0, 3.2, 0), (3.2, 3.0, 2.4), 'metal:B8C0CC'); p.cbox((0, 3.4, -1.25), (1.2, 1.2, 0.1), 'e:3AD8FF')
    hd = p.g('head_bob', (0, 5, 0)); hd.cbox((0, 6.0, 0), (2.8, 2.2, 2.4), 'metal:D6DCE8'); hd.box((-1.2, 5.8, -1.25), (1.2, 6.5, -1.2), 'e:3AD8FF'); hd.box((-0.1, 7.1, -0.1), (0.1, 8.2, 0.1), 'pmetal:3A4048'); sphere(hd, (0, 8.4, 0), 0.35, 'e:FF3A3A')
    for sx in (-1, 1): p.cbox((sx * 2.0, 3.0, 0), (0.7, 2.4, 0.7), 'pmetal:3A4048'); p.cbox((sx * 0.8, 0.9, 0), (0.9, 1.8, 0.9), 'pmetal:3A4048')
@pet('pet_cube', 'RAINBOW')
def _(p, t):
    c = p.g('cube_spin_bob', (0, 5, 0)); c.cbox((0, 5, 0), (3.0, 3.0, 3.0), 'glass:BFE8FF', rot=(35, 45, 0)); c.cbox((0, 5, 0), (1.6, 1.6, 1.6), 'rainbow', rot=(35, 45, 0)); eyes(c, 5.3, -1.0, 0.5, 0.4)
    for k in range(4): o = p.g('cube_orbit_spinr', (0, 5, 0)); o.cbox((math.cos(k * 1.57) * 3.4, 5 + (k % 2) * 0.8, math.sin(k * 1.57) * 3.4), (0.7, 0.7, 0.7), ('e:FF7AE0', 'e:7AD8FF', 'e:FFE07A', 'e:7AFF9A')[k], rot=(45, 45, 0))
@pet('pet_eye', 'PULSE', 'ink:B060FF')
def _(p, t):
    orb(p, t, 'skin:F0E8E8', 'skin:E8D8D8', 'eye:B040FF'); b = p.children[-1]
    for k in range(4): a = 2 * math.pi * k / 4 + 0.4; tt = b.g('t%d_sway' % k, (0, 4, 0)); tt.cbox((math.cos(a) * 1.4, 2.4, math.sin(a) * 1.4 + 1), (0.4, 2.4, 0.4), 'skin:8A3A6A', rot=(math.sin(a) * 25, 0, -math.cos(a) * 25))
@pet('pet_coin', 'GOLD', 'coin')
def _(p, t): c = p.g('coin_spin_bob', (0, 5, 0)); c.cbox((0, 5, 0), (4.2, 4.2, 0.6), 'coin'); eyes(c, 5.4, -0.36, 0.8, 0.6)
@pet('pet_fairy', 'PULSE', 'star:FFE0F8')
def _(p, t):
    b = p.g('body_bob', (0, 5, 0)); sphere(b, (0, 5, 0), 1.2, 'e:FFF0FA')
    for sx in (-1, 1):
        w = b.g('w%s_flap%s' % ('r' if sx < 0 else 'l', 'r' if sx < 0 else 'l'), (sx * 0.6, 5.4, 0.6))
        w.box((sx * 0.6, 5.0, 0.6), (sx * 3.6, 8.0, 0.7), 'mem:FFB0E8'); w.box((sx * 0.6, 3.0, 0.6), (sx * 2.6, 5.0, 0.7), 'mem:A8D8FF')
@pet('pet_wisp', 'FLICKER', 'glow:9AE8FF')
def _(p, t):
    b = p.g('body_bob', (0, 5, 0)); sphere(b, (0, 5, 0), 1.3, 'e:CFF8FF'); f = b.g('flicker', (0, 5, 0)); xcard(f, (0, 6.6, 0), 2.6, 'flame:FFFFFF:5AD8FF')
    eyes(b, 5.2, -1.35, 0.5, 0.4, 'flat:1A3A6A')
@pet('pet_storm_wisp', 'FLICKER', 'bolt2:FFF27A')
def _(p, t):
    cloud(p, (0, 5.5, 0), 2.4, 'cloud:6A7088'); eyes(p, 5.6, -1.7, 0.8, 0.6, 'e:FFF27A'); f = p.g('flicker_bolt', (0, 3.5, 0)); bolt(f, (0, 3.8, 0), 3.6, 'e:FFF27A')
@pet('pet_fire', 'FLICKER', 'glow:FFA040')
def _(p, t):
    b = p.g('body_bob', (0, 4, 0)); sphere(b, (0, 4, 0), 1.6, 'e:FFB040'); f = b.g('flicker', (0, 5, 0))
    xcard(f, (0, 5.8, 0), 3.6, 'flame:FFF6A0:FF4A1A'); eyes(b, 4.3, -1.65, 0.6, 0.5, 'flat:3A0A04')
@pet('pet_amethyst', 'PULSE', 'star:E0C0FF')
def _(p, t):
    p.cbox((0, 2.6, 0), (3.0, 3.0, 2.6), 'rock:3A2A4A'); eyes(p, 3.2, -1.35, 0.7, 0.6, 'e:D090FF')
    for k, (x, z, h, r) in enumerate(((-0.8, 0, 2.6, 15), (0.9, 0.3, 3.2, -15), (0, 0.8, 2.2, 5), (-1.6, -0.6, 1.6, 40), (1.7, -0.4, 1.8, -40))):
        p.cbox((x, 4.2 + h / 2, z), (0.9, h, 0.9), 'crys:B25CFF', rot=(0, 45, r))
    for sx in (-1, 1): p.cbox((sx * 1.9, 2.4, 0), (0.8, 2.0, 0.8), 'rock:3A2A4A')
@pet('pet_dragon', 'FLICKER', 'glow:FF8A2A')
def _(p, t): mini_dragon(p, t, 'scale:C0283A:5A0C14', 'cloth:E8B060', 'mem:A01828', 'pmetal:2A1A1A', 'e:FFC020', 'gem:FF2E4C')
@pet('pet_frost_dragon', 'PULSE', 'flake:E0FFFF')
def _(p, t): mini_dragon(p, t, 'scale:BFEFFF:5A9AD0', 'cloth:E8F6FF', 'mem:7AC8E8', 'crys:7AF0FF', 'e:5AD8FF', 'crys:7AF0FF')
@pet('pet_ice_dragon', 'PULSE', 'flake:E0FFFF')
def _(p, t): mini_dragon(p, t, 'scale:DFF8FF:7AB8E0', 'ice:F0FAFF', 'mem:A8D8F0', 'ice:BFEFFF', 'e:3AD8FF', 'crys:BFEFFF')
@pet('pet_ender_dragon', 'PULSE', 'ink:B060FF')
def _(p, t): mini_dragon(p, t, 'scale:1A1424:06040A', 'pmetal:2A2236', 'mem:2A1A40', 'pmetal:3A3040', 'e:D060FF', 'crys:B25CFF')
@pet('pet_lava_dragon', 'FLICKER', 'glow:FFA040')
def _(p, t): mini_dragon(p, t, 'lava:FF7A1A', 'rock:5A3A28', 'memv:3A1A10:FF7A1A', 'rock:2A1A18', 'e:FFE040', 'gem:FF6A1A')
@pet('pet_gold_dragon', 'GOLD', 'coin')
def _(p, t): mini_dragon(p, t, 'scale:F2C232:A07A10', 'metal:FFF0A0', 'mem:E8B530:A07A10', 'metal:FFF6D0', 'e:FFE680', 'gem:FFC83A')
@pet('pet_phoenix', 'FLICKER', 'glow:FFB040')
def _(p, t):
    bird(p, t, 'feaG:FF6A1A:FFC040', 'e:FFE080', 'feaG:FF4A1A:FFE040', 'flat:FFE040', 'e:FFFFFF', 'flame:FFF6A0:FF4A1A', 'feaG:FF4A1A:FFE040', 1.1)
    f = p.g('flicker_flames', (0, 2, 2)); [xcard(f, (x, 2.0, 3.0), 2.0, 'flame:FFF6A0:FF4A1A') for x in (-0.8, 0.8)]
@pet('pet_phoenix_chick', 'FLICKER', 'glow:FFB040')
def _(p, t): bird(p, t, 'fur:FF8A2A', 'fur:FFE080', 'feaG:FF5A1A:FFE040', 'flat:FFE040', 'pupil', 'flame:FFF6A0:FF4A1A', None, 0.85)
