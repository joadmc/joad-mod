# Render de un .bbmodel del mod en Blender (Cycles), con la misma geometría que dibuja el juego.
import bpy, json, math, os, sys, random
from mathutils import Matrix, Vector
argv=sys.argv[sys.argv.index('--')+1:]
MODEL,TEX,GLOW,OUT=argv[:4]; KIND=argv[4] if len(argv)>4 else 'wings'
SAMP=int(os.environ.get('SAMP','64')); PCT=int(os.environ.get('PCT','50'))
bpy.ops.wm.read_factory_settings(use_empty=True); sc=bpy.context.scene
d=json.load(open(MODEL)); TW,TH=d['resolution']['width'],d['resolution']['height']
els={e['uuid']:e for e in d['elements'] if e.get('type','cube')=='cube'}
P=1/16
def R(r): # Blockbench: Z, luego Y, luego X (M = Rz*Ry*Rx)
    return Matrix.Rotation(math.radians(r[2]),4,'Z')@Matrix.Rotation(math.radians(r[1]),4,'Y')@Matrix.Rotation(math.radians(r[0]),4,'X')
def about(o,r): o=Vector(o); return Matrix.Translation(o)@R(r)@Matrix.Translation(-o)
# apertura de reposo como en el juego (open ~14 grados en Y para *_arm, 6 en *_hand)
def pose(name):
    side=-1 if name.startswith('left') else 1 if name.startswith('right') else 0
    if not side or KIND!='wings': return Matrix.Identity(4)
    if name.endswith('_arm') or '_arm_' in name: a=14
    elif name.endswith('_hand'): a=6
    else: return Matrix.Identity(4)
    # el juego gira Y por -side*a en espacio con Y invertida -> en Blockbench es +side*a? (Y no cambia de signo)
    return Matrix.Rotation(math.radians(-side*a),4,'Y')
verts=[];faces=[];uvs=[]
BB2BL=Matrix(((1,0,0,0),(0,0,-1,0),(0,1,0,0),(0,0,0,1)))
def corners(f,a,b):
    return {0:[(b[0],b[1],a[2]),(b[0],a[1],a[2]),(a[0],a[1],a[2]),(a[0],b[1],a[2])],
            1:[(a[0],b[1],b[2]),(a[0],a[1],b[2]),(b[0],a[1],b[2]),(b[0],b[1],b[2])],
            2:[(b[0],b[1],b[2]),(b[0],a[1],b[2]),(b[0],a[1],a[2]),(b[0],b[1],a[2])],
            3:[(a[0],b[1],a[2]),(a[0],a[1],a[2]),(a[0],a[1],b[2]),(a[0],b[1],b[2])],
            4:[(a[0],b[1],a[2]),(a[0],b[1],b[2]),(b[0],b[1],b[2]),(b[0],b[1],a[2])],
            5:[(a[0],a[1],b[2]),(a[0],a[1],a[2]),(b[0],a[1],a[2]),(b[0],a[1],b[2])]}[f]
FN=['north','south','east','west','up','down']
def add_cube(e,M):
    M=M@about(e.get('origin',[0,0,0]),e.get('rotation',[0,0,0]))
    a,b=e['from'],e['to']
    for f in range(6):
        fc=e['faces'].get(FN[f])
        if not fc or fc.get('texture') is None: continue
        u1,v1,u2,v2=fc['uv']; tuv=[(u1,v1),(u1,v2),(u2,v2),(u2,v1)]
        idx=[]
        for k,c in enumerate(corners(f,a,b)):
            p=BB2BL@M@Vector(c); verts.append(p*P); idx.append(len(verts)-1)
            uvs.append((tuv[k][0]/TW,1-tuv[k][1]/TH))
        faces.append(idx[::-1])
def walk(g,M):
    o=Vector(g['origin']); M=M@Matrix.Translation(o)@pose(g['name'])@R(g.get('rotation',[0,0,0]))@Matrix.Translation(-o)
    for c in g['children']:
        if isinstance(c,dict): walk(c,M)
        elif c in els: add_cube(els[c],M)
for g in d['outliner']:
    if isinstance(g,dict): walk(g,Matrix.Identity(4))
    elif g in els: add_cube(els[g],Matrix.Identity(4))
me=bpy.data.meshes.new('cos'); me.from_pydata([tuple(v) for v in verts],[],faces); me.update()
uvl=me.uv_layers.new(name='UV')
for poly in me.polygons:
    for li in poly.loop_indices: uvl.data[li].uv=uvs[me.loops[li].vertex_index]
ob=bpy.data.objects.new('cos',me); sc.collection.objects.link(ob)
mat=bpy.data.materials.new('m'); nt=mat.node_tree if mat.node_tree else None
mat.use_nodes=True; nt=mat.node_tree; bs=nt.nodes['Principled BSDF']
def img(path):
    t=nt.nodes.new('ShaderNodeTexImage'); t.image=bpy.data.images.load(path); t.interpolation='Closest'; return t
T=img(TEX); nt.links.new(T.outputs['Color'],bs.inputs['Base Color']); nt.links.new(T.outputs['Alpha'],bs.inputs['Alpha'])
bs.inputs['Roughness'].default_value=0.45
# oro metálico donde el color es amarillo-naranja
sep=nt.nodes.new('ShaderNodeSeparateColor'); sep.mode='HSV'; nt.links.new(T.outputs['Color'],sep.inputs[0])
mr=nt.nodes.new('ShaderNodeMapRange'); mr.inputs[1].default_value=0.05; mr.inputs[2].default_value=0.17; mr.inputs[3].default_value=1; mr.inputs[4].default_value=0
mr.clamp=True; nt.links.new(sep.outputs[0],mr.inputs[0])
sat=nt.nodes.new('ShaderNodeMath'); sat.operation='GREATER_THAN'; sat.inputs[1].default_value=0.4; nt.links.new(sep.outputs[1],sat.inputs[0])
hl=nt.nodes.new('ShaderNodeMath'); hl.operation='LESS_THAN'; hl.inputs[1].default_value=0.2; nt.links.new(sep.outputs[0],hl.inputs[0])
m1=nt.nodes.new('ShaderNodeMath'); m1.operation='MULTIPLY'; nt.links.new(sat.outputs[0],m1.inputs[0]); nt.links.new(hl.outputs[0],m1.inputs[1])
nt.links.new(m1.outputs[0],bs.inputs['Metallic'])
if os.path.exists(GLOW):
    G=img(GLOW); mm=nt.nodes.new('ShaderNodeMath'); mm.operation='MULTIPLY'; mm.inputs[1].default_value=float(os.environ.get('GLOWK','2.5'))
    nt.links.new(G.outputs['Alpha'],mm.inputs[0]); nt.links.new(G.outputs['Color'],bs.inputs['Emission Color']); nt.links.new(mm.outputs[0],bs.inputs['Emission Strength'])
mat.blend_method='CLIP' if hasattr(mat,'blend_method') else None
me.materials.append(mat)
# jugador de bloques visto de espaldas (gris oscuro neutro, no es una skin real)
random.seed(3)
def bx(x0,x1,y0,y1,z0,z1,c):
    bpy.ops.mesh.primitive_cube_add(size=1,location=((x0+x1)/2*P,-(z0+z1)/2*P,(y0+y1)/2*P)); o=bpy.context.object
    o.scale=((x1-x0)*P,(z1-z0)*P,(y1-y0)*P); m=bpy.data.materials.new('p'); m.use_nodes=True
    m.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*c,1); m.node_tree.nodes['Principled BSDF'].inputs['Roughness'].default_value=0.8
    o.data.materials.append(m)
if os.environ.get('PLAYER','1')=='1':
    HOOD=(0.035,0.03,0.06); PANT=(0.02,0.022,0.035); SKIN=(0.55,0.27,0.15); HAIR=(0.05,0.022,0.01)
    bx(-4,4,12,24,-2,2,HOOD); bx(-4,0,0,12,-2,2,PANT); bx(0,4,0,12,-2,2,PANT)
    bx(-8,-4,12,24,-2,2,HOOD); bx(4,8,12,24,-2,2,HOOD); bx(-4,4,24,32,-4,4,HAIR)
ICON=os.environ.get('ICON')=='1'
# estudio
if not ICON:
  pass
if not ICON:
  bpy.ops.mesh.primitive_plane_add(size=40); fl=bpy.context.object; fm=bpy.data.materials.new('f'); fm.use_nodes=True
  fb=fm.node_tree.nodes['Principled BSDF']; fb.inputs['Base Color'].default_value=(0.012,0.008,0.022,1); fb.inputs['Roughness'].default_value=0.2; fl.data.materials.append(fm)
  bpy.ops.mesh.primitive_plane_add(size=40,location=(0,7,10),rotation=(math.radians(90),0,0)); bd=bpy.context.object
  bm_=bpy.data.materials.new('b'); bm_.use_nodes=True; bm_.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(0.02,0.012,0.04,1); bd.data.materials.append(bm_)
w=bpy.data.worlds.new('w'); sc.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(0.004,0.003,0.01,1)
zs=[v.z for v in verts] or [1]; xs=[abs(v.x) for v in verts] or [1]
cz=(min(zs)+max(zs))/2; span=max(max(xs)*2,max(zs)-min(min(zs),0))
tgt=bpy.data.objects.new('t',None); PL=os.environ.get('PLAYER','1')=='1'; tgt.location=(0,0,max(cz,1.1) if PL else cz); sc.collection.objects.link(tgt)
def light(n,loc,en,col,size):
    L=bpy.data.lights.new(n,'AREA'); L.energy=en; L.color=col; L.size=size
    o=bpy.data.objects.new(n,L); o.location=loc; sc.collection.objects.link(o)
    c=o.constraints.new('TRACK_TO'); c.target=tgt; c.track_axis='TRACK_NEGATIVE_Z'; c.up_axis='UP_Y'
light('key',(-3.5,-4.5,4.5),900,(1,0.92,0.85),2.5); light('fill',(4,-4,2),220,(0.7,0.75,1),4)
light('rimL',(-3.5,3,3),1200,(0.8,0.4,1),1.5); light('rimR',(3.5,3,3),1200,(1,0.45,0.8),1.5); light('top',(0,0.5,6),450,(1,0.9,0.95),2)
cd=bpy.data.cameras.new('c'); cd.lens=40; cam=bpy.data.objects.new('c',cd); sc.collection.objects.link(cam); sc.camera=cam
dist=max(5.2,span*1.9) if PL else max(0.9,span*2.1); cam.location=(-0.12*dist,-dist,tgt.location.z+0.08*dist) if PL else (0.4*dist,dist,tgt.location.z+0.2*dist)
c=cam.constraints.new('TRACK_TO'); c.target=tgt; c.track_axis='TRACK_NEGATIVE_Z'; c.up_axis='UP_Y'
sc.render.engine='CYCLES'; sc.cycles.device='CPU'; sc.cycles.samples=SAMP; sc.cycles.use_denoising=True
sc.render.resolution_x=1920; sc.render.resolution_y=1080; sc.render.resolution_percentage=PCT
try: sc.view_settings.view_transform='AgX'; sc.view_settings.look='AgX - Punchy'
except Exception as ex: print(ex)
if ICON:
    sc.render.film_transparent=True; sc.render.resolution_x=512; sc.render.resolution_y=512; sc.render.resolution_percentage=100
    cd.type='ORTHO'; cd.ortho_scale=span*1.08; cam.location=(0,-6,tgt.location.z)
sc.render.filepath=OUT; bpy.ops.render.render(write_still=True)
print('CUBES',len(els),'FACES',len(faces))
