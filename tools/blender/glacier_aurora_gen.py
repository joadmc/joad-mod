# v3.7: alas "Glacier Aurora" (hielo y aurora). Misma técnica que Royal Eclipse: cubo por cubo, textura pixelada.
import json, math, random, uuid
from PIL import Image
random.seed(31)
RES=256
tex=Image.new('RGBA',(RES,RES),(0,0,0,0)); glow=Image.new('RGBA',(RES,RES),(0,0,0,0))
RAMP=[(10,22,46),(18,46,88),(30,84,140),(52,130,190),(90,180,225),(140,220,245),(190,240,255),(235,252,255)]
GOLD=(205,225,240); GOLD_D=(110,135,170); GOLD_L=(245,252,255); GEM=(120,255,220)
def ramp(t): return RAMP[max(0,min(len(RAMP)-1,int(t*len(RAMP))))]
def mul(c,k): return tuple(max(0,min(255,int(v*k))) for v in c)
cur=[0,0,0]  # atlas cursor x,y,rowh
def alloc(w,h):
    if cur[0]+w>RES: cur[0]=0; cur[1]+=cur[2]; cur[2]=0
    x,y=cur[0],cur[1]; cur[0]+=w; cur[2]=max(cur[2],h); assert y+h<=RES,'atlas lleno'; return x,y
# parches sólidos (oro, gema...) de 4x4 con ruido suave
patch={}
def solid(name,c,g=None):
    x,y=alloc(4,4)
    for i in range(4):
        for j in range(4):
            k=1.0+random.uniform(-0.07,0.07)
            if i==0 or j==0: k*=1.12
            if i==3 or j==3: k*=0.82
            tex.putpixel((x+i,y+j),(*mul(c,k),255))
            if g: glow.putpixel((x+i,y+j),(*g,255))
    patch[name]=(x,y)
solid('gold',GOLD); solid('gold_d',GOLD_D); solid('gold_l',GOLD_L); solid('gem',GEM,(255,120,235))
def feather_strip(W,L,kind):
    """Tira W x L: fila 0 = base, fila L-1 = punta."""
    x,y=alloc(W+1,L)  # +1 columna para los lados
    for v in range(L):
        t=v/(L-1)
        for u in range(W+1):
            uu=min(u,W-1)
            if kind=='p':
                c=ramp(0.05+t*0.95)
                if W>2 and uu==W//2 and v<L-2: c=mul(c,1.25)        # raquis
                if uu in (0,W-1) and W>2: c=mul(c,0.7)                 # borde
                if v>=L-1 and uu!=W//2: c=(0,0,0,0)                    # punta en pico
                if v>=L-3 and len(c)==3: c=(235,252,255)                # punta de cristal
            else:
                c=ramp(0.02+t*0.55)
                if v==L-1: c=(150,255,225)   # borde de aurora
                if uu==0: c=mul(c,0.75)
            if len(c)==4: continue
            c=mul(c,1+random.uniform(-0.05,0.05))
            tex.putpixel((x+u,y+v),(*c,255))
            if kind=='p' and t>0.66:
                a=int(255*min(1,((t-0.66)/0.34)**1.3*1.1))
                glow.putpixel((x+u,y+v),(150,255,235,a))
    return x,y
E=[]; 
def cube(frm,to,origin,rot,faces):
    e={'name':'cube','box_uv':False,'rescale':False,'locked':False,'render_order':'default','from':[round(v,3) for v in frm],'to':[round(v,3) for v in to],
       'autouv':0,'color':0,'origin':[round(v,3) for v in origin],'rotation':[round(v,2) for v in rot],'type':'cube','uuid':str(uuid.uuid4()),'faces':faces}
    E.append(e); return e['uuid']
def pface(name):
    x,y=patch[name]; f={'uv':[x,y,x+4,y+4],'texture':0}; return {k:dict(f) for k in ['north','south','east','west','up','down']}
def box(c,s,name,rot=(0,0,0),origin=None):
    frm=[c[i]-s[i]/2 for i in range(3)]; to=[c[i]+s[i]/2 for i in range(3)]
    return cube(frm,to,origin or c,rot,pface(name))
def feather(base,L,W,ang_deg,z,kind):
    """Pluma: un cubo W x L x 0.5 colgando de 'base' (BB: Y arriba), girado en Z."""
    x,y=feather_strip(W,L,kind)
    bx,by=base
    frm=[bx-W/2,by-L,z]; to=[bx+W/2,by,z+0.5]
    fr={'uv':[x,y,x+W,y+L],'texture':0}
    side={'uv':[x+W,y,x+W+1,y+L],'texture':0}
    tip={'uv':[x,y,x+W,y+1],'texture':0}
    faces={'north':fr,'south':dict(fr),'east':side,'west':dict(side),'up':tip,'down':{'uv':[x,y+L-1,x+W,y+L],'texture':0}}
    return cube(frm,to,[bx,by,z],[0,0,ang_deg],faces)
S=0.62
BZ=4.1
def P(px,pz):  # coords del script (x, altura) -> BB (x, y)
    return (px*S, 21+(pz-21)*S)
groups=[]
for side,pre in ((1,'right'),(-1,'left')):
    pts=[P(side*2.5,22),P(side*10,33),P(side*20,42),P(side*30,47)]  # arco más alto y afilado que Royal Eclipse
    def sample(s):
        seg=[math.dist(pts[i],pts[i+1]) for i in range(3)]; d=s*sum(seg)
        for i in range(3):
            if d<=seg[i] or i==2:
                t=min(1,d/seg[i]); return (pts[i][0]+(pts[i+1][0]-pts[i][0])*t, pts[i][1]+(pts[i+1][1]-pts[i][1])*t), i
            d-=seg[i]
    arm=[]; hand=[]
    # hueso dorado: 3 segmentos
    for i in range(3):
        a,b=pts[i],pts[i+1]; L=math.dist(a,b); ang=math.degrees(math.atan2(b[1]-a[1],b[0]-a[0]))
        c=((a[0]+b[0])/2,(a[1]+b[1])/2,BZ); sz=[1.6,1.4,1.2][i]
        (arm if i==0 else hand).append(box(c,(L+0.6,sz,sz),'gold',(0,0,ang)))
        for k in (0.3,0.7):
            p=(a[0]+(b[0]-a[0])*k,a[1]+(b[1]-a[1])*k,BZ)
            (arm if i==0 else hand).append(box(p,(0.5,sz+0.4,sz+0.4),'gold_d',(0,0,ang)))
    for i,p in enumerate(pts[:3]):
        s=[2.2,2.0,1.8][i]; tgt=arm if i==0 else hand
        tgt.append(box((p[0],p[1],BZ),(s,s,s),'gold_l'))
        tgt.append(box((p[0],p[1],BZ+s/2+0.2),(0.8,0.8,0.4),'gem'))
    # esquirlas de hielo sobre el hueso
    for k,(i,f) in enumerate(((0,0.5),(1,0.35),(1,0.75),(2,0.5))):
        a,b=pts[i],pts[i+1]; q=(a[0]+(b[0]-a[0])*f,a[1]+(b[1]-a[1])*f)
        (arm if i==0 else hand).append(box((q[0],q[1]+1.0,BZ+0.2),(0.9,1.9,0.9),'gem',(0,0,side*(20+k*8)+45)))
    # garra en la punta
    d=(pts[3][0]-pts[2][0],pts[3][1]-pts[2][1]); n=math.hypot(*d); ang=math.degrees(math.atan2(d[1],d[0]))
    hand.append(box((pts[3][0]+d[0]/n,pts[3][1]+d[1]/n,BZ),(2.0,0.9,0.9),'gold',(0,0,ang)))
    # plumas de vuelo (atrás) y dos filas de coberteras (delante)
    for row,(N,kind,z0) in enumerate([(13,'p',2.3),(9,'c',2.85),(7,'c',3.4)]):
        for i in range(N):
            s=0.04+0.92*i/(N-1)
            (bx,by),seg=sample(s)
            ang=-10+82*(s**1.25) if kind=='p' else -6+78*(s**1.2)
            if kind=='p':
                L=int(17+9*s) if s<0.55 else int(26+6*math.sin((s-0.55)/0.45*math.pi*0.85))
                L=max(6,round(L*S+random.uniform(-0.6,0.6))); W=3
            else:
                Lb=[11,6][row-1]; L=max(3,round((Lb+3*math.sin(s*math.pi))*S)); W=2
            u=feather((bx,by-0.3),L,W,side*ang,z0+i*0.012,kind)
            (arm if seg==0 else hand).append(u)
    groups.append({'name':f'{pre}_arm','origin':[side*1.0,23.5,2.0],'rotation':[0,0,0],'children':arm+[
        {'name':f'{pre}_hand','origin':[round(pts[1][0],3),round(pts[1][1],3),2.0],'rotation':[0,0,0],'children':hand}]})
# broche con corona entre los omóplatos (fijo)
br=[box((0,20,2.5),(3.2,2.0,0.6),'gold')]
for dx in (-1.2,0,1.2): br.append(box((dx,21.4,2.5),(0.7,1.0,0.6),'gold_l'))
br.append(box((0,20,2.95),(0.9,0.9,0.3),'gem'))
groups.append({'name':'brooch','origin':[0,20,2],'rotation':[0,0,0],'children':br})
def fix(g):
    g.update({'color':0,'uuid':str(uuid.uuid4()),'export':True,'isOpen':True,'locked':False,'visibility':True,'autouv':0})
    for c in g['children']:
        if isinstance(c,dict): fix(c)
for g in groups: fix(g)
import base64,io
def b64(im): bio=io.BytesIO(); im.save(bio,'PNG'); return 'data:image/png;base64,'+base64.b64encode(bio.getvalue()).decode()
model={'meta':{'format_version':'4.5','model_format':'modded_entity','box_uv':False},'name':'glacier_aurora','model_identifier':'glacier_aurora',
 'modded_entity_version':'Fabric 1.17+','modded_entity_flip_y':True,'visible_box':[1,1,0],'variable_placeholders':'','variable_placeholder_buttons':[],
 'timeline_setups':[],'unhandled_root_fields':{},'resolution':{'width':RES,'height':RES},'elements':E,'outliner':groups,
 'textures':[{'name':'glacier_aurora.png','id':'0','width':RES,'height':RES,'uv_width':RES,'uv_height':RES,'source':b64(tex),'uuid':str(uuid.uuid4())}],'animations':[]}
import sys; out=sys.argv[1]
json.dump(model,open(out+'/glacier_aurora.bbmodel','w'))
tex.save(out+'/glacier_aurora.png'); glow.save(out+'/glacier_aurora_glow.png')
print('cubos',len(E),'atlas usado hasta y',cur[1]+cur[2])
