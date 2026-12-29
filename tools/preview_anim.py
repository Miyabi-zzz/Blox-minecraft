import json, math, sys
from PIL import Image, ImageDraw
data=json.load(open(sys.argv[1]))
def rot(p,rx,ry,rz):
    x,y,z=p
    y,z=y*math.cos(rx)-z*math.sin(rx), y*math.sin(rx)+z*math.cos(rx)
    x,z=x*math.cos(ry)+z*math.sin(ry), -x*math.sin(ry)+z*math.cos(ry)
    x,y=x*math.cos(rz)-y*math.sin(rz), x*math.sin(rz)+y*math.cos(rz)
    return x,y,z
def faces(lo,hi):
    c=[(x,y,z) for x in (lo[0],hi[0]) for y in (lo[1],hi[1]) for z in (lo[2],hi[2])]
    for f in ((0,1,3,2),(4,5,7,6),(0,1,5,4),(2,3,7,6),(0,2,6,4),(1,3,7,5)): yield [c[i] for i in f]
def figure(d,ox,oy,f):
    w,rx,ry,rz,lx,ly,lz,body,rl,ll,sc=f
    if w<1: rx,ry,rz,lx,ly,lz,rl,ll=[v*w for v in (rx,ry,rz,lx,ly,lz,rl,ll)]; sc=1+(sc-1)*w
    c,s=math.cos(body),math.sin(body)
    parts=[((0,0,0),(0,body,0),(-4,0,-2),(4,12,2),(60,120,200)),((0,0,0),(0,0,0),(-4,-8,-4),(4,0,4),(224,172,140)),
      ((-5*c,2,5*s),(rx,ry+body,rz),(-3,-2,-2),(1,-2+12*sc,2),(235,120,90)),((5*c,2,-5*s),(lx,ly+body,lz),(-1,-2,-2),(3,10,2),(120,200,120)),
      ((-1.9,12,0),(rl,0,0),(-2,0,-2),(2,12,2),(80,80,120)),((1.9,12,0),(ll,0,0),(-2,0,-2),(2,12,2),(100,100,140))]
    quads=[]
    for piv,r,lo,hi,col in parts:
        for k,face in enumerate(faces(lo,hi)):
            pts=[]
            for p in face:
                q=rot(p,*r); x,y,z=q[0]+piv[0],q[1]+piv[1],q[2]+piv[2]
                a=math.radians(35); x,z=x*math.cos(a)-z*math.sin(a), x*math.sin(a)+z*math.cos(a)
                pts.append((x,y-z*0.3,z))
            sh=(0.65,0.95,1.1,0.55,0.8,0.8)[k]
            quads.append((sum(p[2] for p in pts)/4,[(ox+p[0]*3.6,oy+p[1]*3.6) for p in pts],tuple(min(255,int(v*sh)) for v in col)))
    for _,pts,col in sorted(quads,key=lambda q:-q[0]): d.polygon(pts,fill=col,outline=(25,25,30))
frames=[]
for n in range(60):
    im=Image.new("RGB",(1150,540),(40,42,54)); d=ImageDraw.Draw(im)
    for i,(name,fr) in enumerate(data.items()):
        ox,oy=115+(i%5)*230,(i//5)*180+55
        figure(d,ox,oy,fr[n%len(fr)]); d.text((ox-18,oy+100),name,fill=(255,255,255))
    frames.append(im)
frames[0].save("/mnt/user-data/outputs/xem-truoc-animation.gif",save_all=True,append_images=frames[1:],duration=50,loop=0)
frames[10].save("/tmp/frame.png")
