"""Dragón serpiente vivo para auras y hechizos (v3.5). Lo usan los dos generadores (tier y divino):
solo necesita grupos con .g() y .cbox(), y recibe los materiales en un diccionario.

El dragón sigue una espiral alrededor del jugador. Su grupo gira ('spin'), así que vuela con la cabeza
por delante: con 'spin' la cabeza va en el extremo de menor ángulo (los puntos bajan de ángulo al girar).
Cada tramo del cuerpo está en su propio grupo 'undN' que ondula arriba y abajo con un desfase, así la
ola viaja de la cabeza a la cola. La cabeza mira alrededor ('nod'), abre la boca ('jaw') y parpadea."""
import math

def bez(p0, p1, p2, f): return tuple((1 - f) ** 2 * p0[k] + 2 * (1 - f) * f * p1[k] + f * f * p2[k] for k in range(3))
def seg(g, p, q, w, mat, h=None):
    d = [q[k] - p[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d)) or 0.01
    a = math.degrees(math.asin(max(-1.0, min(1.0, -d[1] / L)))); b = math.degrees(math.atan2(d[0], d[2]))
    g.cbox([(p[k] + q[k]) / 2 for k in range(3)], (w, h if h is not None else w, L + w * 0.3), mat, rot=(a, b, 0))
def horn(g, p0, p1, p2, w0, w1, mat, tip, n=6):
    for i in range(n):
        a = bez(p0, p1, p2, i / n); b = bez(p0, p1, p2, (i + 1) / n); w = w0 + (w1 - w0) * i / (n - 1)
        seg(g, a, b, w, tip if i == n - 1 else mat)

def head(parent, nm, O, a, H, m, whiskers=False, mane=False):
    """Cabeza mirando hacia -Z en su marco propio; el grupo gira para mirar hacia donde vuela."""
    x0, y0, z0 = O
    hd = parent.g(nm + '_nod', O, (0, -math.degrees(a), 0))
    P = lambda x, y, z: (x0 + x * H, y0 + y * H, z0 + z * H)
    S = lambda x, y, z: (x * H, y * H, z * H)
    sc, dk, be = m['scale'], m['dark'], m['belly']
    hd.cbox(P(0, 0.15, 0.25), S(1.25, 1.0, 1.3), sc)                       # cráneo
    hd.cbox(P(0, 0.68, 0.2), S(1.0, 0.16, 1.05), dk)                       # placas del cráneo
    hd.cbox(P(0, 0.0, -0.75), S(0.95, 0.66, 1.05), sc)                     # hocico
    hd.cbox(P(0, -0.05, -1.4), S(0.78, 0.52, 0.6), sc)                     # punta del hocico
    hd.cbox(P(0, 0.36, -0.95), S(0.55, 0.12, 1.2), dk)                     # puente de la nariz
    hd.cbox(P(0, -0.3, -0.9), S(0.8, 0.08, 1.5), m['mouth'])               # paladar
    br = hd.g(nm + 'n_breathe', P(0, 0.05, -1.72))
    for sx in (-1, 1): br.cbox(P(sx * 0.2, 0.08, -1.71), S(0.16, 0.1, 0.02), m['pupil'])
    for sx in (-1, 1):                                                     # colmillos y fila de dientes
        hd.cbox(P(sx * 0.3, -0.46, -1.5), S(0.1, 0.36, 0.1), m['tooth'])
        for k in range(4): hd.cbox(P(sx * 0.38, -0.4, -1.15 + k * 0.28), S(0.07, 0.2, 0.07), m['tooth'])
    ey = hd.g(nm + 'e_blink', P(0, 0.4, -0.3))                             # ojos de reptil que brillan
    for sx in (-1, 1):
        ey.cbox(P(sx * 0.63, 0.4, -0.3), S(0.04, 0.24, 0.42), m['eye'])
        ey.cbox(P(sx * 0.645, 0.4, -0.3), S(0.03, 0.22, 0.07), m['pupil'])
        hd.cbox(P(sx * 0.55, 0.58, -0.3), S(0.32, 0.12, 0.62), dk, rot=(0, 0, sx * 12))   # cejas
    jw = hd.g(nm + 'j_jaw', P(0, -0.32, 0.35))                             # mandíbula que se abre
    jw.cbox(P(0, -0.45, -0.55), S(0.82, 0.24, 1.6), sc)
    jw.cbox(P(0, -0.58, -0.5), S(0.7, 0.06, 1.45), be)
    jw.cbox(P(0, -0.32, -0.6), S(0.68, 0.04, 1.4), m['mouth'])
    for sx in (-1, 1):
        jw.cbox(P(sx * 0.27, -0.22, -1.2), S(0.08, 0.26, 0.08), m['tooth'])
        for k in range(3): jw.cbox(P(sx * 0.33, -0.26, -0.9 + k * 0.28), S(0.06, 0.16, 0.06), m['tooth'])
    for sx in (-1, 1):                                                     # cuernos curvos hacia atrás
        horn(hd, P(sx * 0.35, 0.6, 0.4), P(sx * 0.62, 1.25, 0.95), P(sx * 0.7, 1.0, 2.0), 0.3 * H, 0.08 * H, m['horn'], m['tip'], 7)
        horn(hd, P(sx * 0.6, 0.3, 0.55), P(sx * 0.95, 0.5, 0.9), P(sx * 1.05, 0.35, 1.45), 0.16 * H, 0.05 * H, m['horn'], m['tip'], 4)
        for k in range(3):                                                 # aletas de las mejillas
            p = P(sx * 0.62, -0.1 + k * 0.18, 0.55 + k * 0.12); q = P(sx * (1.0 + 0.1 * k), 0.05 + k * 0.3, 0.95 + k * 0.2)
            seg(hd, p, q, 0.1 * H, m['horn'], h=0.08 * H)
            hd.cbox(((p[0] + q[0]) / 2, (p[1] + q[1]) / 2, (p[2] + q[2]) / 2), S(0.03, 0.28, 0.32), m['fin'])
    for k in range(4):                                                     # cresta por la nuca
        seg(hd, P(0, 0.72, -0.2 + k * 0.32), P(0, 1.05 - k * 0.05, 0.0 + k * 0.36), 0.12 * H, m['horn'], h=0.06 * H)
    if whiskers:                                                           # bigotes largos de dragón oriental
        for sx in (-1, 1):
            wg = hd.g(nm + 'w%d_sway' % (sx + 1), P(sx * 0.38, -0.05, -1.55))
            pts = [P(sx * (0.38 + 0.35 * i), -0.05 - 0.22 * i + 0.12 * math.sin(i * 1.3), -1.55 + 0.55 * i) for i in range(6)]
            for i in range(5): seg(wg, pts[i], pts[i + 1], 0.07 * H, m['whisker'])
    if mane:                                                               # melena que flota detrás de la cabeza
        for k in range(7):
            sx = -1 + k / 3.0; p = P(sx * 0.55, 0.45 - abs(sx) * 0.3, 0.85)
            seg(hd, p, P(sx * 0.95, 0.65 - abs(sx) * 0.5, 1.75 + 0.1 * (k % 2)), 0.2 * H, m['fin'], h=0.08 * H)
    return hd

def leg(g, c, a, side, s, m):
    """Pata corta con muslo, pierna y tres garras; side=+1 por fuera de la espiral, -1 por dentro."""
    R = (math.cos(a), 0, math.sin(a)); F = (math.sin(a), 0, -math.cos(a))
    add = lambda p, v, k: tuple(p[i] + v[i] * k for i in range(3))
    p = add(c, R, side * s * 0.42); p = (p[0], p[1] - s * 0.15, p[2])
    kn = add(add(p, R, side * s * 0.55), F, s * 0.25); kn = (kn[0], kn[1] - s * 0.45, kn[2])
    ft = add(kn, F, s * 0.35); ft = (ft[0], ft[1] - s * 0.4, ft[2])
    seg(g, p, kn, s * 0.36, m['scale']); seg(g, kn, ft, s * 0.26, m['scale'])
    for k in (-1, 0, 1):
        tip = add(add(ft, F, s * 0.38), R, k * s * 0.14); tip = (tip[0], tip[1] - s * 0.12, tip[2])
        seg(g, ft, tip, s * 0.09, m['tip'])

def serpent(root, nm, m, R=8.5, y_head=30.0, y_tail=6.0, turns=1.2, n=30, S=2.6, a0=0.0, spin='spin',
            whiskers=False, mane=False, pearl=None, tail_flame=None, legs=(0.14, 0.5)):
    """Un dragón serpiente que da vueltas alrededor del jugador. Devuelve el grupo que gira."""
    sp = root.g('%s_%s' % (nm, spin), (0, (y_head + y_tail) / 2, 0))
    sgn = 1 if spin.startswith('spin') and not spin.startswith('spinr') else -1
    pts = []
    for i in range(n):
        f = i / (n - 1); a = a0 + sgn * f * turns * 2 * math.pi
        r = R * (1 + 0.05 * math.sin(f * 9.0)); y = y_head + (y_tail - y_head) * f + 0.8 * math.sin(f * 7.0)
        w = S * (0.72 + 0.28 * math.sin(min(f / 0.18, 1) * math.pi / 2)) if f < 0.18 else S * (1 - 0.8 * ((f - 0.18) / 0.82) ** 1.15)
        pts.append((r * math.cos(a), y, r * math.sin(a), a, w))
    step = 2 * math.pi * R * turns / (n - 1)
    for i in range(1, n):
        x, y, z, a, w = pts[i]; px, py, pz = pts[i - 1][:3]
        g = sp.g('%su%d_und%d' % (nm, i, i), (x, y, z))
        yaw = 90 - math.degrees(a) if sgn > 0 else -90 - math.degrees(a)
        L = math.dist((x, y, z), (px, py, pz)) * 1.45
        g.cbox((x, y, z), (L, w, w * 0.92), m['scale'], rot=(0, yaw, 0))                        # cuerpo
        g.cbox((x, y - w * 0.42, z), (L * 0.9, w * 0.24, w * 0.74), m['belly'], rot=(0, yaw, 0))  # placas de la panza
        g.cbox((x, y + w * 0.43, z), (L * 0.95, w * 0.18, w * 0.5), m['dark'], rot=(0, yaw, 0))   # lomo oscuro
        h = w * (0.75 if i % 2 else 0.45)                                                          # púas del lomo
        F = (math.sin(a) * sgn, 0, -math.cos(a) * sgn)
        seg(g, (x, y + w * 0.45, z), (x - F[0] * h * 0.5, y + w * 0.45 + h, z - F[2] * h * 0.5), max(0.25, w * 0.2), m['horn'], h=max(0.2, w * 0.1))
        if i % 3 == 0 and 'fin' in m:                                                              # membrana entre púas
            g.cbox((x, y + w * 0.62, z), (L * 0.8, w * 0.32, 0.12), m['fin'], rot=(0, yaw, 0))
        for lf in legs:
            if i == max(1, round(lf * (n - 1))):
                for side in (-1, 1): leg(g, (x, y, z), a, side, w, m)
    x, y, z, a, w = pts[-1]                                                                        # punta de la cola
    tg = sp.g('%st_und%d' % (nm, n), (x, y, z))
    F = (math.sin(a) * sgn, 0, -math.cos(a) * sgn); B = (-F[0], 0, -F[2])
    for k in (-1, 0, 1):
        R2 = (math.cos(a) * k * 0.6, 0.5 * (1 - abs(k)), math.sin(a) * k * 0.6)
        q = (x + B[0] * 2.4 + R2[0] * 2, y + R2[1] * 2 + 0.6, z + B[2] * 2.4 + R2[2] * 2)
        seg(tg, (x, y, z), q, 0.5, m['horn'], h=0.25)
        tg.cbox(((x + q[0]) / 2, (y + q[1]) / 2, (z + q[2]) / 2), (0.15, 1.1, 1.6), m['fin'], rot=(0, -math.degrees(a), 0))
    if tail_flame:
        fl = tg.g('%sf_flicker' % nm, (x + B[0] * 2.8, y + 0.6, z + B[2] * 2.8))
        for k in range(3): fl.cbox((x + B[0] * (2.6 + k * 0.9), y + 0.6 + k * 0.4, z + B[2] * (2.6 + k * 0.9)), (1.4 - k * 0.35,) * 3, tail_flame, rot=(45, 45 + k * 20, 0))
    x, y, z, a, w = pts[0]                                                                         # cabeza
    if sgn < 0: a = a + math.pi
    head(sp, nm + 'h', (x, y, z), a, w * 1.25, m, whiskers, mane)
    if pearl:                                                                                       # perla que persigue
        F = (math.sin(pts[0][3]) * sgn, 0, -math.cos(pts[0][3]) * sgn)
        c = (x + F[0] * w * 3.2, y + 0.5, z + F[2] * w * 3.2)
        pg = sp.g('%sp_bob_pulse' % nm, c)
        pg.cbox(c, (1.3, 1.3, 1.3), pearl[0], rot=(45, 45, 0)); pg.cbox(c, (1.8, 1.8, 1.8), pearl[1], rot=(0, 45, 45))
    return sp
