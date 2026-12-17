"""v3.4 dragones vivos: las 3 capas dragón Divinas (dragon_divine, celestial_dragon_divine, rainbow_dragon_divine).
Se construyen con las mismas piezas que las capas tier (capes.py) pero cada una sale con su propia textura de
512x512 (capes_bb/<nombre>.png y _glow.png), como el resto de capas divinas. Así DivineCapes las carga igual."""
import base64, io, json, os, zlib
import numpy as np
from PIL import Image
import bb2, common
from common import art
import art as ART
from capes import (cape_model, o_high_collar, o_dragon_spine, o_dragon_head, o_dragon_claws, o_hem_spikes, o_falling,
                   o_bob_cards, o_eyes, o_runering)
from bb2 import G, gem

T = 5   # una rareza por encima de Mítica: púas más grandes y más detalle
GOLD = 'metal:E8B530'

def o_wing_shoulders(mem, bone, claw):
    """Dos alitas plegadas en los hombros de la capa (solo en las divinas)."""
    from heads import seg
    def f(cape, rows, t):
        r = rows[0]; Z = 3.8
        for sx in (-1, 1):
            base = (sx * 4.9, 23.6, Z + 0.4)
            tips = [(sx * 7.6, 27.4, Z + 1.6), (sx * 8.0, 24.6, Z + 1.8), (sx * 7.2, 21.6, Z + 1.4)]
            for k, tp in enumerate(tips):
                seg(r, base, tp, 0.42 - 0.06 * k, bone)
                seg(r, tp, (tp[0] + sx * 0.4, tp[1] + 0.6 - k * 0.4, tp[2] + 0.2), 0.26, claw)
            for k in range(2):
                a, b = tips[k], tips[k + 1]
                for j in range(4):
                    f0 = (j + 0.5) / 4; p = (a[0] + (b[0] - a[0]) * f0, a[1] + (b[1] - a[1]) * f0, a[2] + (b[2] - a[2]) * f0)
                    seg(r, base, (base[0] + (p[0] - base[0]) * 0.92, base[1] + (p[1] - base[1]) * 0.92, p[2]), 1.4, mem, h=0.12)
    return f

SPECS = {
    'dragon_divine': dict(
        art=dict(base=('C8901A', '5A3A06'), pattern=[('dscales', 'F2C232', '4A2A04', 'FFF6B0', 1), ('spine', '3A2204')], points=5),
        trim='metal:FFE06A', lining='cloth:3A2206',
        orn=lambda: [o_high_collar('dscaleG:F2C232:4A2A04:FFF6B0', 'cloth:3A2206'), o_dragon_spine('metal:E8B530', 'gem:FFFFFF'),
                     o_dragon_head('dscaleG:F2C232:4A2A04:FFF6B0', 'metal:FFE06A', 'glow:FFFFFF', 'scale:FFF0B0:C8A040', 'gem:FFFFFF'),
                     o_dragon_claws(('dscale:C8901A:3A2204:FFF0A0', 'metal:FFF6D0'), 'gem:FF2E4C'), o_hem_spikes('metal:FFE06A'),
                     o_wing_shoulders('dmemv:A0700A:FFF6B0:FFE06A', 'metal:E8B530', 'gem:FFFFFF'),
                     o_bob_cards('star:FFF6C0', 6, 1.1, 'flicker_stars'), o_falling('glow:FFE06A', 6, 0.5)]),
    'celestial_dragon_divine': dict(
        art=dict(base=('E8EEF8', '9AA8C8'), pattern=[('dscales', 'F4F8FF', '6A7AA0', 'FFFFFF', 1), ('spine', '8A9AC0'), ('stars', 30)], points=5),
        trim='metal:D6DCE8', lining='cloth:2A3460',
        orn=lambda: [o_high_collar('dscaleG:F4F8FF:6A7AA0:FFFFFF', 'cloth:2A3460'), o_dragon_spine('crys:CFE8FF', 'gem:FFFFFF'),
                     o_dragon_head('dscaleG:F4F8FF:6A7AA0:FFFFFF', 'crys:CFE8FF', 'glow:7AF0FF', 'scale:FFFFFF:C0C8E0', 'gem:FFFFFF'),
                     o_dragon_claws(('dscale:D0DAF0:5A6A90:FFFFFF', 'crys:CFE8FF'), 'gem:7AF0FF'), o_hem_spikes('crys:CFE8FF'),
                     o_wing_shoulders('dmemv:C8D4F0:FFFFFF:F4F8FF', 'metal:D6DCE8', 'crys:CFE8FF'),
                     o_eyes('eye:7AF0FF'), o_runering('e:CFE8FF'), o_bob_cards('star:FFFFFF', 6, 1.1, 'flicker_stars')]),
    'rainbow_dragon_divine': dict(
        art=dict(base=('FFFFFF', 'C0C0C0'), pattern=[('dscales', 'E8E8E8', '303030', 'FFFFFF', 1), ('hue', 1.0), ('spine', '201028')], points=5),
        trim='metal:FFFFFF', lining='cloth:1A0A2A',
        orn=lambda: [o_high_collar('dscaleG:FF5AA0:3A0A2A:FFF0FF', 'cloth:1A0A2A'), o_dragon_spine('crys:B25CFF', 'gem:FFFFFF'),
                     o_dragon_head('dscaleG:7A5AFF:1A0A4A:F0E0FF', 'crys:7AF0FF', 'glow:FFF27A', 'scale:FFE0F0:C0A0C0', 'gem:FFFFFF'),
                     o_dragon_claws(('dscale:5AD0FF:0A2A4A:E0FFFF', 'crys:FF7AD0'), 'gem:2EE07A'), o_hem_spikes('crys:FFE07A'),
                     o_wing_shoulders('dmemv:7A3AC0:7AF0FF:FF9AE0', 'crys:FF7AD0', 'gem:FFFFFF'),
                     o_eyes('eye:FFF27A'), o_bob_cards('star:FFFFFF', 6, 1.1, 'flicker_stars'), o_falling('glow:FF9AE0', 6, 0.5)]),
}

def prebuild():
    out = {}
    for name, sp in SPECS.items():
        slot = art(ART.cape, sp['art'], zlib.crc32(name.encode()) % 10000)
        P = dict(trim=sp['trim'], lining=sp['lining'], torn=True, orn=sp['orn']())
        out[name] = [cape_model(T, slot, P)]
    return out

def _png(a):
    b = io.BytesIO(); Image.fromarray(a, 'RGBA').save(b, 'PNG', optimize=True); return b.getvalue()

def export(built, atlas, glow, A, R, save):
    for name, roots in built.items():
        d, n = bb2.project('cape_' + name, roots, '')
        tex = np.zeros((512, 512, 4), np.uint8); gtex = np.zeros_like(tex)
        slots = {}; nxt = [0]
        def place(key, src, w, h):
            if key not in slots:
                if w == 64:          # dibujo grande: arriba a la izquierda
                    k = sum(1 for kk in slots if kk[0] == 'a'); lx, ly = k * 64, 0
                else:
                    i = nxt[0]; nxt[0] += 1; lx, ly = (i % 16) * 32, 128 + (i // 16) * 32
                    assert ly + 32 <= 512, 'textura llena: ' + name
                sx, sy = src
                tex[ly:ly + h, lx:lx + w] = atlas[sy:sy + h, sx:sx + w]; gtex[ly:ly + h, lx:lx + w] = glow[sy:sy + h, sx:sx + w]
                slots[key] = (lx - sx, ly - sy)
            return slots[key]
        for e in d['elements']:
            for f in e['faces'].values():
                if f.get('texture') is None: continue
                u0, v0, u1, v1 = f['uv']; um, vm = min(u0, u1), min(v0, v1)
                if vm >= bb2.ART_Y:
                    s = (int(um // 64), int((vm - bb2.ART_Y) // 128)); dx, dy = place(('a',) + s, (s[0] * 64, bb2.ART_Y + s[1] * 128), 64, 128)
                else:
                    s = (int(um // 32), int(vm // 32)); dx, dy = place(('t',) + s, (s[0] * 32, s[1] * 32), 32, 32)
                f['uv'] = [u0 + dx, v0 + dy, u1 + dx, v1 + dy]
        d['resolution'] = dict(width=512, height=512)
        d['name'] = d['model_identifier'] = 'cape_' + name
        base, gl = _png(tex), _png(gtex)
        texdir = A + '/textures/cosmetics/capes_bb/'
        open(texdir + name + '.png', 'wb').write(base); open(texdir + name + '_glow.png', 'wb').write(gl)
        d['textures'] = []
        for i, (nm, data, mode) in enumerate(((name, base, 'default'), (name + '_glow', gl, 'emissive'))):
            d['textures'].append(dict(path='', name=nm + '.png', folder='', namespace='joad', id=str(i), particle=i == 0,
                                      render_mode=mode, visible=True, mode='bitmap', saved=True,
                                      uuid=bb2.uid(), relative_path='', width=512, height=512, uv_width=512, uv_height=512,
                                      source='data:image/png;base64,' + base64.b64encode(data).decode()))
        save(A + '/bbmodels/capes/' + name + '.bbmodel', d)
        save(R + '/blockbench/capes/' + name + '.bbmodel', d)
        print(name, n, 'cubos', len(slots), 'casillas')
