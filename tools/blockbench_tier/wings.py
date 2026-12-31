"""Las alas Común, Rara, Épica, Legendaria y Mítica como proyectos de Blockbench.
Mismo esqueleto que las divinas: right_arm / right_hand (y right2_* en las míticas de dos pares) que el mod
anima, más grupos spin / spinz / bob / flicker."""
import math
import zlib
from bb2 import G, ring, vring, gem, sphere, card, xcard, mirror_x, bolt, cloud
from common import add, art, artmat, tier
import art as ART

def feathers(g, x0, x1, yb, z, n, L0, L1, a0, a1, mat, w=1.8, nm='f'):
    for i in range(n):
        t = i / max(1, n - 1); x = x0 + (x1 - x0) * t; L = L0 + (L1 - L0) * t; a = a0 + (a1 - a0) * t
        g.box((x - w / 2, yb - L, z + (i % 2) * 0.06), (x + w / 2, yb, z + 0.12 + (i % 2) * 0.06), mat, origin=(x, yb, z), rot=(0, 0, a), name='%s_%d' % (nm, i + 1))

def bone_bar(g, x0, x1, y, z, th, mat):
    g.box((x0, y - th / 2, z - th / 2), (x1, y + th / 2, z + th / 2), mat, name='bone')

# ------------------------------------------------------------------ alas de plumas
def feather_wing(t, P, pair=1, scale=1.0, y0=23.5, z0=2.0):
    """Ala de plumas llena (3.7.0): brazo y mano con plumas largas en abanico y dos filas de coberteras,
    como las alas divinas rehechas en Blender. Las de más rareza son más grandes y tienen más plumas."""
    nm = 'right' if pair == 1 else 'right%d' % pair
    s = scale * (0.82 + 0.06 * t)
    La = 7.2 * s; Lh = 7.6 * s
    arm = G(nm + '_arm', (1.0, y0, z0), (0, 0, P.get('raise', 30) - (pair - 1) * 30))
    bone_bar(arm, 1.0, 1.0 + La, y0, z0, 0.9, P['bone'])
    feathers(arm, 1.4, 0.6 + La, y0, z0 - 0.3, 5 + t // 2, 7.0 * s, 9.6 * s, 0, 10, P['sec'], w=2.2, nm='secondary')
    feathers(arm, 1.6, 0.4 + La, y0, z0 + 0.1, 5 + t // 2, 3.8 * s, 4.6 * s, 2, 9, P['cov'], w=1.9, nm='covert')
    feathers(arm, 2.0, La, y0 + 0.2, z0 + 0.45, 4 + t // 2, 1.8 * s, 2.2 * s, 4, 9, P.get('cov2', P['cov']), w=1.6, nm='scapular')
    hand = arm.g(nm + '_hand', (1.0 + La, y0, z0), (0, 0, P.get('fold', -6)))
    bone_bar(hand, 1.0 + La, 1.0 + La + Lh, y0, z0, 0.75, P['bone'])
    feathers(hand, 1.2 + La, 0.9 + La + Lh, y0, z0 - 0.6, 6 + t, 10.0 * s, (12.6 + t * 0.5) * s, 10, 52 + t * 2, P['pri'], w=2.3, nm='primary')
    feathers(hand, 1.4 + La, 0.6 + La + Lh, y0, z0 + 0.1, 5 + t // 2, 3.6 * s, 4.2 * s, 10, 40, P['cov'], w=1.8, nm='hcovert')
    if P.get('bonegem'): gem(hand, (1.0 + La, y0, z0 + 0.5), 0.9, P['bonegem'])
    if P.get('tipgem') and t >= 1: gem(hand, (1.0 + La + Lh, y0, z0 + 0.3), 1.0, P['tipgem'])
    for ex in P.get('hand_extra', []): ex(hand, 1.0 + La, 1.0 + La + Lh, y0, z0, t, s)
    for ex in P.get('arm_extra', []): ex(arm, 1.0, 1.0 + La, y0, z0, t, s)
    return arm

def pair(r):
    return [r, mirror_x(r, r.name, r.name.replace('right', 'left'))]

# ------------------------------------------------------------------ alas de dragón / murciélago
def membrane_wing(t, P):
    s = 1.0 + 0.08 * t
    y0, z0 = 21.0, 2.0; La = 7.0 * s
    arm = G('right_arm', (1.0, y0, z0), (0, 0, P.get('raise', 34)))
    arm.box((1.0, y0 - 0.65, z0 - 0.65), (1.0 + La, y0 + 0.65, z0 + 0.65), P['bone'], name='arm_bone')
    for i in range(1 + t // 2 + (1 if t >= 1 else 0)):
        x = 2.2 + i * (La - 2) / max(1, (1 + t // 2)); arm.cbox((x, y0 + 1.1, z0), (0.6, 1.5 + t * 0.15, 0.6), P.get('spike', P['bone']), rot=(0, 0, -25), name='spike')
    arm.box((0.3, y0 - 7 * s, z0 - 0.15), (4.9 * s, y0, z0 + 0.15), P['mem'], origin=(2.5, y0, z0), rot=(0, 0, 4), name='arm_membrane_1')
    arm.box((3.9 * s, y0 - 8 * s, z0 - 0.09), (8.5 * s, y0, z0 + 0.21), P['mem'], origin=(6, y0, z0), rot=(0, 0, 8), name='arm_membrane_2')
    hand = arm.g('right_hand', (1.0 + La, y0, z0), (0, 0, -18))
    angs = [18, -16, -48, -80] + ([-104] if t >= 3 else [])
    lens = [14, 13, 11.5, 9.5, 7.5]
    hx = 1.0 + La
    for i, a in enumerate(angs):
        L = lens[i] * s * P.get('len', 1.0)
        hand.box((hx, y0 - 0.38, z0 - 0.38), (hx + L, y0 + 0.38, z0 + 0.38), P['bone'], origin=(hx, y0, z0), rot=(0, 0, a), name='finger_%d' % (i + 1))
        hand.box((hx + L, y0 - 0.35, z0 - 0.35), (hx + L + 1.6, y0 + 0.35, z0 + 0.35), P.get('claw', 'bone'), origin=(hx, y0, z0), rot=(0, 0, a), name='claw_%d' % (i + 1))
    for i in range(len(angs)):
        a0 = angs[i]; a1 = angs[i + 1] if i + 1 < len(angs) else angs[i] - 30
        am = (a0 + a1) / 2; L = lens[min(i + 1, len(lens) - 1)] * s * 0.95 * P.get('len', 1.0)
        span = abs(a0 - a1) * math.pi / 180 * L * 0.9 + 2
        if P.get('torn') and i % 2 == 1: L *= 0.7
        hand.box((hx - span / 2, y0 - L, z0 - 0.15 + (i % 2) * 0.05), (hx + span / 2, y0, z0 + 0.15 + (i % 2) * 0.05), P['mem'],
                 origin=(hx, y0, z0), rot=(0, 0, am + 90), name='membrane_%d' % (i + 1))
    for ex in P.get('hand_extra', []): ex(hand, hx, hx + 10 * s, y0, z0, t, s)
    for ex in P.get('arm_extra', []): ex(arm, 1.0, 1.0 + La, y0, z0, t, s)
    return arm


# ------------------------------------------------------------------ v3.4 dragones vivos: alas de dragón articuladas
def _seg(g, p, q, w, mat, h=None, name=None):
    d = [q[k] - p[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d)) or 0.01
    a = math.degrees(math.asin(max(-1.0, min(1.0, -d[1] / L)))); b = math.degrees(math.atan2(d[0], d[2]))
    g.cbox([(p[k] + q[k]) / 2 for k in range(3)], (w, h if h is not None else w, L + w * 0.25), mat, rot=(a, b, 0), name=name)

def _pol(o, ang, L):
    a = math.radians(ang); return (o[0] + math.cos(a) * L, o[1] + math.sin(a) * L, o[2])

def dragon_wing(t, P):
    """Ala de dragón de verdad: hombro con espolón, brazo con púas en el borde de arriba, muñeca con pulgar
    en garra, 4-5 dedos de hueso con nudillos que se curvan, garra en cada punta y membrana en tiras con el
    borde recortado en picos (las tiras de cada hueco se acortan hacia el centro)."""
    s = 1.0 + 0.08 * t; L0 = P.get('len', 1.0)
    y0, z0 = 21.0, 2.0; La = 7.2 * s
    bone, sc, mem, claw = P['bone'], P['scale'], P['mem'], P.get('claw', 'horn:3A3030')
    spike = P.get('spike', bone); edge = P.get('edge', sc)
    arm = G('right_arm', (1.0, y0, z0), (0, 0, P.get('raise', 32)))
    # hombro y espolón
    arm.cbox((1.5, y0, z0), (2.0, 2.0, 1.8), sc, name='shoulder')
    _seg(arm, (1.9, y0 + 0.7, z0 + 0.4), (2.4, y0 + 2.6, z0 + 1.0), 0.7, spike, name='shoulder_spur')
    _seg(arm, (2.4, y0 + 2.5, z0 + 1.0), (2.2, y0 + 3.4, z0 + 1.5), 0.4, claw, name='spur_tip')
    # húmero: grueso en el hombro, más fino hacia la muñeca, con placas de escama encima y vientre claro debajo
    arm.box((1.0, y0 - 0.8, z0 - 0.8), (1.0 + La * 0.55, y0 + 0.8, z0 + 0.8), bone, name='arm_bone')
    arm.box((1.0 + La * 0.5, y0 - 0.6, z0 - 0.6), (1.0 + La, y0 + 0.6, z0 + 0.6), bone, name='forearm_bone')
    arm.box((1.4, y0 - 1.0, z0 - 0.5), (1.0 + La * 0.9, y0 - 0.55, z0 + 0.5), P.get('belly', edge), name='arm_belly')
    n = 3 + t
    for i in range(n):
        f = (i + 0.5) / n; x = 1.6 + f * (La - 1.4); h = (1.3 - 0.6 * f) * (1 + 0.1 * t)
        arm.cbox((x, y0 + 0.75 - 0.15 * f, z0 + 0.1), (1.3, 0.4, 1.5 - 0.4 * f), sc, rot=(0, 0, -10), name='plate')
        _seg(arm, (x, y0 + 0.8 - 0.15 * f, z0), (x + 0.7, y0 + 0.8 + h, z0 + 0.25), 0.45 - 0.1 * f, spike, name='edge_spike')
    # membrana del brazo: columnas que cuelgan hasta el costado; el borde de abajo baja en una curva recortada
    nb = 6 + t
    for i in range(nb):
        f = (i + 0.5) / nb; x = 0.7 + f * (La + 0.3); w = (La + 0.3) / nb + 0.12
        D = (5.6 + 4.0 * f) * s - 1.4 * math.sin(min(1.0, f * 1.6) * math.pi)
        z = z0 - 0.1 + (i % 2) * 0.04
        arm.box((x - w / 2, y0 - D, z), (x + w / 2, y0 - 0.4, z + 0.2), mem, name='arm_membrane_%d' % (i + 1))
        arm.box((x - w / 2, y0 - D - 0.1, z - 0.04), (x + w / 2, y0 - D + 0.3, z + 0.24), edge, name='arm_edge_%d' % (i + 1))
    # muñeca, pulgar y dedos
    hx = 1.0 + La; hub = (hx, y0, z0)
    hand = arm.g('right_hand', hub, (0, 0, P.get('fold', -18)))
    hand.cbox(hub, (1.6, 1.6, 1.6), sc, rot=(0, 0, 45), name='wrist')
    th = _pol(hub, 112, 1.9); th = (th[0], th[1], z0 - 0.4)
    _seg(hand, hub, th, 0.6, bone, name='thumb')
    th2 = (th[0] - 0.3, th[1] + 0.9, th[2] - 0.5); _seg(hand, th, th2, 0.45, claw, name='thumb_claw')
    _seg(hand, th2, (th2[0] - 0.6, th2[1] + 0.1, th2[2] - 0.4), 0.3, claw, name='thumb_hook')
    angs = [24, -6, -36, -64] + ([-90] if t >= 3 else [])
    lens = [14.5, 13.5, 12.0, 10.0, 8.0]
    tips = []
    for i, a in enumerate(angs):
        L = lens[i] * s * L0; p = hub; ang = a; w = 0.75
        for k in range(3):                                   # tres falanges que se curvan hacia abajo
            q = _pol(p, ang, L / 3); _seg(hand, p, q, w, bone, name='finger_%d_%d' % (i + 1, k + 1))
            if k < 2: hand.cbox(q, (w + 0.35, w + 0.35, w + 0.35), sc, rot=(0, 0, ang + 45), name='knuckle')
            p = q; ang -= 4 + i; w *= 0.8
        c1 = _pol(p, ang, 1.2); _seg(hand, p, c1, 0.42, claw, name='claw_%d' % (i + 1))
        c2 = _pol(c1, ang - 55, 0.8); _seg(hand, c1, c2, 0.28, claw, name='claw_hook_%d' % (i + 1))
        tips.append((math.hypot(p[0] - hx, p[1] - y0), math.degrees(math.atan2(p[1] - y0, p[0] - hx))))
        if i == 0:                                           # púas por el borde de ataque del primer dedo
            for k in range(2 + t // 2):
                f = (k + 0.7) / (2.5 + t // 2); b = _pol(hub, a - f * 6, L * f)
                _seg(hand, (b[0], b[1], z0), _pol((b[0], b[1], z0 + 0.2), a + 70, 0.9 + 0.2 * t), 0.35, spike, name='finger_spike')
    # membrana entre dedos: tiras paralelas al borde de cada hueco (una lámina sin huecos); cerca del borde el
    # centro se recorta en curva -> el borde queda en picos que terminan en cada dedo
    cut = P.get('cut', 0.24)
    rays = [(R, A) for R, A in tips] + [(7.0 * s * L0, tips[-1][1] - 30)]
    for i in range(len(rays) - 1):
        (R0, A0), (R1, A1) = rays[i], rays[i + 1]
        P0 = _pol(hub, A0, R0); P1 = _pol(hub, A1, R1)
        def at(u, f): return (hx + ((P0[0] - hx) * (1 - f) + (P1[0] - hx) * f) * u, y0 + ((P0[1] - y0) * (1 - f) + (P1[1] - y0) * f) * u)
        ns = 7 + t
        tear = P.get('torn') and i % 2 == 1
        for k in range(ns):
            u0, u1 = 0.06 + 0.94 * k / ns, 0.06 + 0.94 * (k + 1) / ns; u = (u0 + u1) / 2
            c = cut * (1.5 if tear else 1.0)
            if u <= 1 - c: pieces = [(0.0, 1.0)]
            else:
                f1 = math.asin(min(1.0, (1 - u) / c)) / math.pi; pieces = [(0.0, f1), (1 - f1, 1.0)]
            for (fa, fb) in pieces:
                A = at(u, fa); B = at(u, fb); L = math.hypot(B[0] - A[0], B[1] - A[1])
                if L < 0.15: continue
                ang = math.degrees(math.atan2(B[1] - A[1], B[0] - A[0])); m = ((A[0] + B[0]) / 2, (A[1] + B[1]) / 2)
                hgt = (u1 - u0) * math.hypot((P0[0] + P1[0]) / 2 - hx, (P0[1] + P1[1]) / 2 - y0) * 1.15 + 0.1
                z = z0 - 0.12 + (k % 2) * 0.04
                hand.cbox((m[0], m[1], z + 0.1), (L + 0.5, hgt, 0.2), mem, rot=(0, 0, ang), name='membrane_%d_%d' % (i + 1, k + 1))
        prev = None                                              # borde recortado (más oscuro)
        for q in range(9):
            f = q / 8; u = 1 - (c if False else cut * (1.5 if tear else 1.0)) * math.sin(f * math.pi); p = at(u, f)
            if prev is not None: _seg(hand, (prev[0], prev[1], z0 - 0.05), (p[0], p[1], z0 - 0.05), 0.32, edge, h=0.28, name='edge_%d' % (i + 1))
            prev = p
    for ex in P.get('hand_extra', []): ex(hand, hx, hx + 10 * s, y0, z0, t, s)
    for ex in P.get('tip_extra', []):
        for i, (R, A) in enumerate(tips): ex(hand, _pol(hub, A, R + 1.2), i, t)
    for ex in P.get('arm_extra', []): ex(arm, 1.0, 1.0 + La, y0, z0, t, s)
    return arm

def DW(id, glow, **P):
    add('wings', id, glow, lambda: pair(dragon_wing(tier(id), P)))

def tip_cards(mat, nm, size=1.2, every=1):
    def f(g, p, i, t):
        if i % every: return
        b = g.g('%s%d' % (nm, i), (p[0], p[1] - 1, p[2])); card(b, (p[0], p[1] - 1.4, p[2] + 0.3), size, mat)
    return f
def icicles(mat='ice:DFF8FF'):
    def f(g, p, i, t):
        for k in range(2): g.cbox((p[0] - 0.4 + k * 0.7, p[1] - 1.0 - k * 0.3, p[2]), (0.35, 1.6 - k * 0.5, 0.35), mat, rot=(0, 45, 0), name='icicle')
    return f
def ex_veinglow(mat, n=5):
    """Brasas o chispas que flotan pegadas a la membrana."""
    def f(g, x0, x1, y, z, t, s):
        e = g.g('flicker_veins', (x1, y - 6, z))
        for i in range(n + t * 2):
            a = math.radians(-20 - i * 13); r = (4 + (i * 3.7) % 9) * s
            e.cbox((x0 + math.cos(a) * r, y + math.sin(a) * r, z + 0.35), (0.35, 0.35, 0.35), mat, name='ember')
    return f

# ------------------------------------------------------------------ mariposa (dibujo grande)
def butterfly_wing(t, slot, P):
    S = (13.5 + t * 1.2) * P.get('size', 1.0)
    y0, z0 = 22.0, 2.0
    arm = G('right_arm', (0.6, y0, z0), (0, 0, P.get('raise', 14)))
    if P.get('shape') == 'long':
        arm.box((0.6, y0 + 0.2, z0), (0.6 + S * 1.5, y0 + 0.2 + S * 0.5, z0 + 0.1), artmat(slot, 0, 0, 64, 64), name='upper_wing')
    else:
        arm.box((0.6, y0 - 0.6, z0), (0.6 + S, y0 - 0.6 + S * 1.0, z0 + 0.1), artmat(slot, 0, 0, 64, 64), name='upper_wing')
    hand = arm.g('right_hand', (0.6, y0, z0), (0, 0, P.get('lower', -10)))
    if P.get('shape') == 'long':
        hand.box((0.6, y0 - 0.3 - S * 0.45, z0 + 0.15), (0.6 + S * 1.35, y0 - 0.3, z0 + 0.25), artmat(slot, 0, 64, 64, 128), name='lower_wing')
    else:
        hand.box((0.6, y0 - S * 0.85, z0 + 0.15), (0.6 + S * 0.8, y0 + 0.15, z0 + 0.25), artmat(slot, 0, 64, 64, 128), name='lower_wing')
    for ex in P.get('hand_extra', []): ex(hand, 0.6, 0.6 + S, y0, z0, t, S / 10)
    for ex in P.get('arm_extra', []): ex(arm, 0.6, 0.6 + S, y0 + S * 0.4, z0, t, S / 10)
    return arm

def butterfly(id, glow, spec, P=None, extras=()):
    P = P or {}
    def f():
        t = tier(id); slot = art(ART.butterfly, spec, zlib.crc32(id.encode()) % 10000)
        P2 = dict(P); P2['shape'] = spec.get('shape')
        roots = pair(butterfly_wing(t, slot, P2))
        c = G('clasp', (0, 22, 2.4)); gem(c, (0, 22.2, 2.5), 1.1 + 0.1 * t, 'gem:' + spec['c2'])
        c.cbox((0, 22.2, 2.3), (1.2, 3.4, 0.6), 'pmetal:' + spec.get('edge', '303030'))
        roots.append(c)
        for e in extras: roots += e(t)
        return roots
    add('wings', id, glow, f)

# ------------------------------------------------------------------ mecánicas
def mech_wing(t, P):
    s = 1.0 + 0.07 * t
    y0, z0 = 22.5, 2.0; La = 5.5 * s; Lh = 4.5 * s
    arm = G('right_arm', (1.0, y0, z0), (0, 0, P.get('raise', 28)))
    arm.box((1.0, y0 - 0.8, z0 - 0.8), (1.0 + La, y0 + 0.8, z0 + 0.8), P['frame'], name='arm_frame')
    arm.box((1.0, y0 - 0.3, z0 - 1.0), (1.0 + La, y0 + 0.3, z0 + 1.0), P['trim'], name='arm_trim')
    arm.cbox((1.0, y0, z0), (2.0, 2.0, 2.0), P['joint'], rot=(0, 0, 45), name='shoulder')
    for i in range(3 + t // 2):
        x = 1.8 + i * 1.3; L = (4.0 + i * 0.4) * s
        arm.box((x - 0.5, y0 - L, z0 - 0.2), (x + 0.5, y0, z0 + 0.2), P['blade2'], origin=(x, y0, z0), rot=(0, 0, 4 + i * 4), name='plate')
    hand = arm.g('right_hand', (1.0 + La, y0, z0), (0, 0, -25))
    hand.box((1.0 + La, y0 - 0.65, z0 - 0.65), (1.0 + La + Lh, y0 + 0.65, z0 + 0.65), P['frame'], name='hand_frame')
    hand.cbox((1.0 + La, y0, z0), (1.6, 1.6, 1.6), P['joint'], rot=(0, 0, 45), name='elbow')
    n = 5 + t
    for i in range(n):
        a = 10 + i * (60 + t * 4) / max(1, n - 1); L = (8.0 + i * 0.35 + t * 0.6) * s; x = 1.6 + La + i * Lh / n
        hand.box((x - 0.45, y0 - L, z0 - 0.4), (x + 0.45, y0, z0 - 0.1), P['blade'], origin=(x, y0, z0), rot=(0, 0, a), name='blade_%d' % (i + 1))
        if t >= 2: hand.box((x - 0.2, y0 - L * 0.95, z0 - 0.05), (x + 0.2, y0 - 0.6, z0 + 0.05), P['edge'], origin=(x, y0, z0), rot=(0, 0, a), name='edge_%d' % (i + 1))
    for ex in P.get('hand_extra', []): ex(hand, 1.0 + La, 1.0 + La + Lh, y0, z0, t, s)
    for ex in P.get('arm_extra', []): ex(arm, 1.0, 1.0 + La, y0, z0, t, s)
    return arm

# ------------------------------------------------------------------ extras
def halo(mat='e:FFD34A', y=34.0, r=3.4):
    def f(t):
        h = G('spin_bob_halo', (0, y, 0.5), (-10, 0, 0)); ring(h, (0, y, 0.5), r, 16, 0.6, 0.8, mat); return [h]
    return f

def ex_gems(mat, n=3):
    def f(g, x0, x1, y, z, t, s):
        for i in range(n + t // 2): gem(g, (x0 + (x1 - x0) * (i + 0.5) / (n + t // 2), y + 0.3, z + 0.6), 0.7, mat)
    return f

def ex_tipgems(mat):
    def f(g, x0, x1, y, z, t, s):
        b = g.g('bob_crystals', (x1 + 2, y - 6, z))
        for i in range(1 + t // 2):
            b.cbox((x1 + 1 + i * 1.5, y - 4 - i * 3.0, z + 0.4), (0.9, 2.2, 0.9), mat, rot=(0, 45, 10 * i), name='crystal')
    return f

def ex_flames(mat, n=5):
    def f(g, x0, x1, y, z, t, s):
        fl = g.g('flames', (x1, y - 8, z))
        for i in range(n + t):
            a = math.radians(-60 - i * 9); r = (8 + t) * s
            xcard(fl, (x0 + math.cos(a) * r * 0.6 + 2 + i * 0.8, y - 3 - i * 1.6, z - 0.2), 2.0 + 0.2 * t, mat, rot=(0, 0, 0))
    return f

def ex_embers(mat, n=6):
    def f(g, x0, x1, y, z, t, s):
        e = g.g('flicker_embers', (x1, y - 6, z))
        for i in range(n + t * 2):
            e.cbox((x0 + (i * 1.7) % (x1 - x0 + 4), y - 3 - (i * 2.3) % 9, z + 0.6), (0.4, 0.4, 0.4), mat, name='ember')
    return f

def ex_sparks(mat='bolt2:FFF27A', n=3):
    def f(g, x0, x1, y, z, t, s):
        e = g.g('flicker_sparks', (x1, y - 6, z))
        for i in range(n + t):
            card(e, (x0 + 1 + (i * 2.9) % (x1 - x0 + 3), y - 2 - (i * 3.1) % 9, z + 0.7), 2.4, mat, rot=(0, 0, (i * 37) % 60 - 30))
    return f

def ex_cards(mat, n=4, nm='bob_bits', size=1.6):
    def f(g, x0, x1, y, z, t, s):
        e = g.g(nm, (x1, y - 6, z))
        for i in range(n + t):
            card(e, (x0 + 1 + (i * 2.3) % (x1 - x0 + 3), y - 2 - (i * 2.7) % 10, z + 0.8), size, mat, rot=(0, 0, (i * 41) % 90))
    return f

def ex_coins(n=3):
    def f(g, x0, x1, y, z, t, s):
        for i in range(n + t // 2):
            c = g.g('spin_coin%d' % i, (x0 + 2 + i * 2.6, y - 3 - i * 2.2, z + 0.9))
            c.cbox((x0 + 2 + i * 2.6, y - 3 - i * 2.2, z + 0.9), (1.8, 1.8, 0.2), 'coin')
    return f

def ex_gears(mat='gear:C89A40', n=3):
    def f(g, x0, x1, y, z, t, s):
        for i in range(n + t // 2):
            gx, gy = x0 + 1 + i * 2.2, y - 1.5 - (i % 2) * 2.0
            c = g.g('spinz_gear%d' % i, (gx, gy, z + 0.9)); c.cbox((gx, gy, z + 0.9), (2.6 - (i % 2) * 0.8, 2.6 - (i % 2) * 0.8, 0.25), mat)
    return f

def ex_thruster(mat='pmetal:6A5A48', fl='flame:FFF6A0:FF7A1A'):
    def f(g, x0, x1, y, z, t, s):
        g.box((x0 + 0.5, y - 2.5, z + 0.8), (x0 + 2.5, y + 0.5, z + 2.6), mat, name='thruster')
        g.box((x0 + 0.8, y - 3.0, z + 1.1), (x0 + 2.2, y - 2.4, z + 2.3), 'pmetal:3A3430', name='nozzle')
        fx = g.g('flicker_jet', (x0 + 1.5, y - 4, z + 1.7)); xcard(fx, (x0 + 1.5, y - 4.6, z + 1.7), 2.4, fl, rot=(0, 0, 180))
    return f

def ex_rings(mat):
    def f(g, x0, x1, y, z, t, s):
        r = g.g('spinz_holo', ((x0 + x1) / 2 + 3, y - 4, z + 0.6))
        vring(r, ((x0 + x1) / 2 + 3, y - 4, z + 0.6), 3.0 + t * 0.4, 14, 0.15, 0.3, mat)
        if t >= 2: vring(r, ((x0 + x1) / 2 + 3, y - 4, z + 0.6), 2.0, 10, 0.15, 0.2, mat)
    return f

def ex_skull(g, x0, x1, y, z, t, s):
    g.cbox((x0 + 0.5, y + 0.5, z + 0.9), (2.4, 2.4, 0.15), 'skull:FF5A1A', name='skull')

def root_skull(t):
    h = G('bob_skull', (0, 25.5, 3.4)); h.cbox((0, 25.5, 3.4), (3.4, 3.4, 0.2), 'skull:FF5A1A'); return [h]

def root_runes(mat='rune:2A1A48:C070FF', y=27, r=7):
    def f(t):
        o = G('spinz_runes', (0, y, 3.5))
        for i in range(6 + t):
            a = 2 * math.pi * i / (6 + t); o.cbox((math.cos(a) * r, y + math.sin(a) * r, 3.5), (1.4, 1.4, 0.3), mat, rot=(0, 0, math.degrees(a)))
        return [o]
    return f

def root_cloud(mat='cloud:6A7488'):
    def f(t):
        c = G('bob_cloud', (0, 22, 4.5)); cloud(c, (0, 22, 4.5), 2.4, mat); return [c]
    return f

# ================================================================== CATÁLOGO
def F(id, glow, sec, pri, cov, bone, extras=(), **kw):
    P = dict(sec=sec, pri=pri, cov=cov, bone=bone, **kw)
    def f():
        t = tier(id); roots = pair(feather_wing(t, P))
        if t >= 4 and not kw.get('single'):   # las míticas llevan un segundo par más pequeño
            roots += pair(feather_wing(t - 2, dict(P), pair=2, scale=0.62, y0=19.5, z0=2.6))
        for e in extras: roots += e(t)
        return roots
    add('wings', id, glow, f)

def M(id, glow, mem, bone, extras=(), **kw):
    P = dict(mem=mem, bone=bone, **kw)
    def f():
        t = tier(id); roots = pair(membrane_wing(t, P))
        for e in extras: roots += e(t)
        return roots
    add('wings', id, glow, f)

def K(id, glow, frame, trim, joint, blade, blade2, edge, extras=(), **kw):
    P = dict(frame=frame, trim=trim, joint=joint, blade=blade, blade2=blade2, edge=edge, **kw)
    def f():
        t = tier(id); roots = pair(mech_wing(t, P))
        for e in extras: roots += e(t)
        return roots
    add('wings', id, glow, f)

W = 'fea:FFFFFF:D8E0F0'
# --- plumas
F('wings_angel', 'GOLD', W, 'fea:FFFFFF:C8D4EE', 'fea:FFFFFF:EEF2FF', 'pmetal:F0EEE8', bonegem='gem:FFF4FA')
F('wings_swan', 'GOLD', W, 'fea:FFFFFF:B8C0D0', 'fea:FFFFFF:F4F6FF', 'pmetal:E8E8EC')
F('wings_owl', 'GOLD', 'fea:9A6A3A:5A3A1A:E8D0A0', 'fea:8A5A2A:4A2A10:E8D0A0', 'fea:B8885A:7A5030', 'wood:5A3A20')
F('wings_snow_owl', 'GOLD', 'fea:FFFFFF:E0E0E0:707070', 'fea:F4F4F4:C8C8C8:606060', 'fea:FFFFFF:EEEEEE:808080', 'pmetal:D8D8D8')
F('wings_parrot', 'GOLD', 'fea:2A6AE0:1A3AA0', 'fea:E02A2A:A01A1A', 'fea:F0D02A:E0A020', 'pmetal:3A8A3A')
F('wings_raven', 'PULSE', 'fea:1A1A24:2A3A70', 'fea:141420:3050A0', 'fea:202030:2A2A48', 'pmetal:2A2A34', extras=(), tipgem='gem:3A6AFF')
F('wings_hawk', 'GOLD', 'fea:8A5A2A:3A2410', 'fea:7A4A20:2A1A0A', 'fea:C8963A:8A5A20', 'pmetal:6A4A2A', tipgem='gem:FFC83A')
F('wings_flamingo', 'GOLD', 'fea:FF9AC8:FF6AA8', 'fea:FF8AC0:1A1A1A', 'fea:FFB8D8:FF8AC0', 'pmetal:F0C0D0')
F('wings_emerald', 'GOLD', 'fea:2EC06A:0A6A30', 'fea:3AE07A:0A5A2A', 'fea:7AF0A8:2EC06A', 'metal:C8A040', bonegem='gem:2EE07A', tipgem='gem:2EE07A', hand_extra=[ex_tipgems('crys:2EE07A')])
F('wings_sapphire', 'GOLD', 'fea:3A6AFF:1A2A90', 'fea:4A7AFF:1A2A80', 'fea:8AB0FF:3A6AFF', 'metal:D6DCE8', bonegem='gem:3A6AFF', tipgem='gem:3A6AFF', hand_extra=[ex_tipgems('crys:5A8AFF')])
F('wings_amethyst', 'PULSE', 'fea:9A5ADF:4A1A8A', 'fea:B06AFF:5A2AA0', 'fea:D0A0FF:9A5ADF', 'metal:C8A040', bonegem='gem:B25CFF', tipgem='gem:B25CFF', hand_extra=[ex_tipgems('crys:B25CFF')], arm_extra=[ex_gems('gem:B25CFF')])
F('wings_peacock', 'GOLD', 'fea:1AA080:0A5A6A', 'fea:2A60D0:E0B030', 'fea:3AD0A0:1A70B0', 'metal:E8B530', hand_extra=[ex_cards('peye', 5, 'peacock_eyes', 2.0)], tipgem='gem:FFC83A')
F('wings_frost', 'PULSE', 'fea:CFF4FF:7AC8F0', 'fea:E0FAFF:5AB0E8', 'fea:FFFFFF:A0E0FF', 'ice:BFEFFF', hand_extra=[ex_cards('flake:DFF8FF', 4, 'bob_flakes', 1.8), ex_tipgems('crys:9AE8FF')], tipgem='gem:7AF0FF')
F('wings_crystal', 'PULSE', 'shard:9AF0FF', 'shard:7AE0FF', 'shard:C0F8FF', 'ice:BFEFFF', hand_extra=[ex_cards('star:E0FFFF', 4, 'flicker_glints', 1.4)], tipgem='gem:7AF0FF', bonegem='gem:7AF0FF')
F('wings_thunderbird', 'FLICKER', 'fea:2A4AA0:F0D02A', 'fea:1A2A70:FFE040', 'fea:4A6AD0:2A4AA0', 'metal:E8B530', hand_extra=[ex_sparks()], arm_extra=[ex_sparks()], tipgem='gem:FFC83A')
F('wings_phoenix', 'FLICKER', 'feaG:FF7A1A:FFE040', 'feaG:FF4A1A:FFD040', 'feaG:FFB040:FF6A1A', 'metal:E8B530', hand_extra=[ex_flames('flame:FFF6A0:FF4A1A'), ex_embers('glow:FFB040')], tipgem='gem:FF2E4C')
F('wings_golden_eagle', 'GOLD', 'fea:F0C040:A07010', 'fea:E8B530:8A5A10', 'fea:FFE08A:E0A020', 'metal:E8B530', hand_extra=[ex_coins()], tipgem='gem:FFC83A', bonegem='gem:FFC83A', arm_extra=[ex_gems('gem:FFC83A', 2)])
F('wings_coin', 'GOLD', 'fea:FFE08A:E0A020', 'fea:F0C040:C08010', 'fea:FFF0B0:F0C040', 'metal:E8B530', hand_extra=[ex_coins(4)], arm_extra=[ex_coins(2)], tipgem='gem:FFC83A', extras=(halo('e:FFD34A'),))
F('wings_blood', 'PULSE', 'feaG:C01828:5A0810', 'feaG:A01020:400008', 'fea:D82838:8A1018', 'pmetal:3A0A10', hand_extra=[ex_embers('glow:FF3A3A', 8)], tipgem='gem:FF2E4C', bonegem='gem:FF2E4C')
F('wings_shadow', 'PULSE', 'fea:2A1A3A:6A3AA0', 'fea:1A1028:8A4AD0', 'fea:3A2A4A:5A3A80', 'pmetal:1A1424', hand_extra=[ex_cards('ink:9A40FF', 5, 'bob_souls', 1.4)], arm_extra=[ex_cards('ink:6A30C0', 3, 'bob_smoke', 2.0)], tipgem='gem:B25CFF')
F('wings_storm', 'FLICKER', 'cloudp:E8EEF8', 'cloudp:C8D0E0', 'cloudp:F4F6FF', 'cloud:9AA4B8', hand_extra=[ex_sparks('bolt2:FFF27A', 4)], extras=(root_cloud('cloud:5A6478'),), single=True)
F('wings_glacier', 'PULSE', 'shard:BFEFFF', 'shard:9AE8FF', 'ice:DFF8FF', 'ice:BFEFFF', hand_extra=[ex_tipgems('crys:9AE8FF'), ex_cards('flake:FFFFFF', 4, 'bob_flakes', 1.6)], tipgem='gem:7AF0FF')
# --- membrana
DW('wings_dragon', 'FLICKER', mem='dmemv:6A0E12:FF7A1A:C83A2A', scale='dscale:B0242A:2A0606:FF9A60', bone='dscale:A8323A:2A0606:FFB080', edge='dscale:3A0808:120202:A03020', belly='scale:E8A070:8A4A30', spike='horn:4A2A24', claw='horn:2A2020', hand_extra=[ex_embers('glow:FF8A2A', 5), ex_veinglow('glow:FFB04A', 4)])
M('wings_wyvern', 'GOLD', 'mem:2A6A2A:1A4A1A', 'scale:3A8A3A:1A4A1A', spike='bone', claw='fang')
M('wings_bat', 'PULSE', 'memv:3A2A2A:C02020', 'leather:2A2020', claw='fang', len=0.8)
M('wings_void', 'PULSE', 'stars:1A1040:9A40FF', 'pmetal:2A2236', spike='crys:B25CFF', claw='crys:B25CFF', hand_extra=[ex_cards('star:E0C0FF', 4, 'flicker_stars', 1.2)])
DW('wings_dragon_ender', 'PULSE', mem='dmemv:1A1028:B040FF:5A3A7A', scale='dscaleG:2A2236:0A0612:C07AFF', bone='dscale:1A1424:06040A:8A5AC0', edge='dscale:3A2A50:0A0612:B07AFF', belly='scale:4A3A60:2A1A3A', spike='crys:B25CFF', claw='crys:B25CFF', hand_extra=[ex_cards('ink:B040FF', 4, 'bob_particles', 1.0)], tip_extra=[tip_cards('star:E0A0FF', 'bob_tip', 1.0, 2)])
DW('wings_dragon_frost', 'GOLD', mem='dmemv:6AA8D8:DFF8FF:C8EEFF', scale='dscale:9AD8F8:2A5A8A:F4FFFF', bone='dscale:7AB8E0:2A4A7A:E8FAFF', edge='ice:DFF8FF', belly='scale:E8F8FF:A0C8E8', spike='ice:DFF8FF', claw='crys:9AE8FF', hand_extra=[ex_cards('flake:FFFFFF', 3, 'bob_flakes', 1.4)], tip_extra=[icicles()])
DW('wings_toxic_dragon', 'PULSE', mem='dmemv:24501A:7AFF3A:5AB02A', scale='dscaleG:3A7A24:0E2A06:A8FF5A', bone='dscale:2A5A1A:0A1A04:7ACF4A', edge='dscale:1A3A0A:061004:5A9A2A', belly='scale:C8E870:7A9A30', spike='horn:2A3A1A', claw='horn:1A2414', hand_extra=[ex_cards('drop:7AFF3A', 4, 'bob_venom', 1.2)], tip_extra=[tip_cards('drop:9AFF4A', 'bob_drip', 0.9)])
DW('wings_lava_dragon', 'FLICKER', mem='lava:FF7A1A', scale='dscaleG:3A2A28:120808:FF8A2A', bone='rock:3A2A28', edge='dscaleG:2A1A18:0A0404:FFB04A', belly='rock:4A3430', spike='horn:2A1A18', claw='horn:1A1010', cut=0.3, hand_extra=[ex_embers('glow:FF8A2A', 8), ex_veinglow('glow:FFD04A', 6)])
DW('wings_soul_dragon', 'FLICKER', mem='dmemv:14222E:3AD8FF:2A6A8A', scale='dscaleG:2A3A4A:080E14:7AF0FF', bone='dscale:1E2A36:06080C:5AA8C8', edge='dscale:0E1820:040608:3AB8E0', belly='scale:4A6A7A:2A3A4A', spike='horn:2A3440', claw='horn:3AB8E0', torn=True, hand_extra=[ex_flames('flame:CFFFFF:2AA8FF', 3)], tip_extra=[tip_cards('flame:CFFFFF:2AA8FF', 'flicker_tip', 1.4)])
M('wings_magma', 'FLICKER', 'lava:FF6A1A', 'rock:4A3A34', spike='rock:3A2A24', claw='rock:2A1A18', hand_extra=[ex_embers('glow:FF6A1A', 6)], len=0.85)
M('wings_inferno_demon', 'FLICKER', 'memv:140A0A:FF4A1A', 'pmetal:1A1414', spike='fang', claw='fang', hand_extra=[ex_flames('flame:FFE080:FF2A0A', 5), ex_embers('glow:FF5A1A', 8)], extras=(halo('flame:FFE080:FF2A0A', 34, 3.0),))
M('wings_warden', 'PULSE', 'sculk:3AF0F0', 'pmetal:0E2A30', spike='bone', claw='bone')
M('wings_sculk', 'PULSE', 'sculk:5AFFF0', 'pmetal:0A1A20', spike='crys:3AF0F0', claw='crys:3AF0F0', hand_extra=[ex_cards('ink:3AF0F0', 5, 'bob_pulses', 1.2)])
M('wings_bone', 'FLICKER', 'mem:6A5A48:3A2A20', 'bone', torn=True, claw='fang', hand_extra=[ex_embers('glow:FF6A1A', 5)], extras=(root_skull,))
# --- mariposas y alas con dibujo
butterfly('wings_heart', 'PULSE', dict(c1='5AA0FF', c2='9A5AFF', edge='2A1060', vein='3A1A80', shape='heart', glow_veins=1))
butterfly('wings_moth', 'GOLD', dict(c1='C8B090', c2='8A7058', edge='5A4838', vein='6A5440', spots=[(0.6, 0.28, 0.12, '3A2A1A'), (0.5, 0.75, 0.1, '3A2A1A')]))
butterfly('wings_fairy', 'GOLD', dict(c1='FFC0E8', c2='FF8AD0', edge='FFE0F4', vein='FFFFFF', alpha=200, glow_all=0, stars=1))
butterfly('wings_monarch', 'GOLD', dict(c1='FF9A1A', c2='E06A0A', edge='141010', vein='141010', edge_dots=1))
butterfly('wings_sakura', 'GOLD', dict(c1='FFD0E4', c2='FF8AB8', edge='C04A7A', vein='FFFFFF', edge_dots=1), P=dict(hand_extra=[ex_cards('petal:FFB0D0:FF7AB0', 4, 'bob_petals', 1.5)]))
butterfly('wings_aurora', 'RAINBOW', dict(c1='3AFFB0', c2='9A4AFF', edge='0A1A3A', vein='C0FFE8', glow_veins=1, glow_all=1, stars=1), P=dict(hand_extra=[ex_cards('star:E0FFF0', 5, 'flicker_stars', 1.2)]))
butterfly('wings_ice_butterfly', 'PULSE', dict(c1='DFF8FF', c2='7AC8F0', edge='3A7AB0', vein='FFFFFF', edge_dots=1, glow_veins=1), P=dict(hand_extra=[ex_cards('flake:FFFFFF', 3, 'bob_flakes', 1.4)]))
butterfly('wings_ember_butterfly', 'FLICKER', dict(c1='FFD040', c2='FF3A0A', edge='2A0A04', vein='FFE080', glow_all=1), P=dict(hand_extra=[ex_embers('glow:FF8A2A', 6)]))
butterfly('wings_moon_moth', 'PULSE', dict(c1='B8FFD8', c2='6AD8A8', edge='E0FFF0', vein='FFFFFF', spots=[(0.62, 0.3, 0.09, 'FFF4C0'), (0.45, 0.78, 0.08, 'FFF4C0')], glow_spots=1))
butterfly('wings_nebula', 'RAINBOW', dict(c1='3A1A8A', c2='FF4AD8', edge='0A0A1A', vein='C080FF', stars=1, glow_veins=1, glow_all=1), P=dict(hand_extra=[ex_cards('star:FFFFFF', 6, 'flicker_stars', 1.3)]), extras=(halo('e:C070FF', 33.5, 3.0),))
butterfly('wings_dragonfly', 'GOLD', dict(c1='DFF8FF', c2='A0E0F0', edge='5AA0C0', vein='5AA0C0', alpha=170, shape='long'))
butterfly('wings_cherry_fairy', 'PULSE', dict(c1='FFE0F0', c2='FF7AB8', edge='FFFFFF', vein='FFFFFF', alpha=215, stars=1, glow_veins=1), P=dict(hand_extra=[ex_cards('petal:FFC0DC:FF7AB0', 6, 'bob_petals', 1.6), ex_cards('star:FFFFFF', 3, 'flicker_glints', 1.0)]))
butterfly('wings_koi', 'GOLD', dict(c1='FFFFFF', c2='FF6A1A', edge='FF9A3A', vein='FFB070', shape='fin', spots=[(0.5, 0.25, 0.12, 'FF5A10'), (0.4, 0.7, 0.1, 'FF5A10')]))
# --- hojas y pétalos
F('wings_leaf', 'GOLD', 'leaf:4AA040', 'leaf:3A8A30', 'leaf:6AC050', 'wood:5A3A20')
F('wings_lotus', 'PULSE', 'petal:FFC0DC:FF6AB0', 'petal:FFB0D0:E04A90', 'petal:FFE0EE:FF9AC8', 'pmetal:3A8A3A', hand_extra=[ex_cards('star:FFF0F8', 3, 'flicker_glints', 1.0)], extras=(halo('e:FF9AD8', 33.5, 2.8),))
# --- mecánicas
K('wings_cyber', 'PULSE', 'pmetal:2A2E3A', 'neon:1A1E28:3AF0FF', 'gem:5AF0FF', 'e:3AF0FF', 'neon:20242C:3AF0FF', 'e:FFFFFF', hand_extra=[ex_rings('e:3AF0FF')])
K('wings_neon', 'PULSE', 'pmetal:1A1A22', 'neon:1A1A22:FF4AD8', 'gem:FF4AD8', 'e:FF4AD8', 'neon:1A1A22:3AF0FF', 'e:3AF0FF', hand_extra=[ex_rings('e:FF4AD8')])
K('wings_mecha_angel', 'GOLD', 'metal:F0F0F4', 'metal:E8B530', 'gem:7AF0FF', 'metal:FFFFFF', 'metal:E8E8F0', 'e:FFD34A', extras=(halo('e:FFD34A'),))
K('wings_gold', 'GOLD', 'metal:E8B530', 'metal:FFF0B0', 'gem:FFC83A', 'e:FFD34A', 'metal:F0C040', 'e:FFFFFF', extras=(halo('e:FFE080'),), hand_extra=[ex_cards('star:FFF0B0', 3, 'flicker_glints', 1.2)])
K('wings_steam', 'GOLD', 'pmetal:8A6A3A', 'metal:C89A40', 'gem:FFC83A', 'metal:C89A40', 'pmetal:A07A40', 'metal:E8C060', arm_extra=[ex_gears(), ex_thruster()], hand_extra=[ex_cards('cloudp:E0E0E0', 3, 'bob_steam', 2.0)])
K('wings_clockwork', 'GOLD', 'metal:B08A3A', 'metal:E8C060', 'gem:FFC83A', 'fea:D8A848:8A6020', 'metal:C89A40', 'metal:FFE8A0', arm_extra=[ex_gears('gear:C89A40', 4)], hand_extra=[ex_gears('gear:E8C060', 2)])

def sovereign():
    def f():
        t = tier('wings_abyss_sovereign')
        P = dict(frame='e:9A40FF', trim='pmetal:1A1424', joint='gem:B25CFF', blade='e:C070FF', blade2='stars:1A1040', edge='e:FFFFFF',
                 hand_extra=[ex_cards('ink:9A40FF', 5, 'bob_souls', 1.4)])
        roots = pair(mech_wing(t, P))
        roots += halo('e:C070FF', 34, 3.6)(t) + root_runes()(t)
        tn = G('tentacles', (0, 18, 3))
        for i, sx in enumerate((-2.5, -1, 1, 2.5)):
            for k in range(6):
                tn.cbox((sx * (1 + k * 0.25), 17 - k * 1.4, 3.6 + k * 0.5), (1.0 - k * 0.1, 1.6, 1.0 - k * 0.1), 'stars:1A1040' if k % 2 == 0 else 'e:9A40FF', rot=(20 + k * 6, 0, sx * 8))
        roots.append(tn)
        return roots
    add('wings', 'wings_abyss_sovereign', 'PULSE', f)
sovereign()
