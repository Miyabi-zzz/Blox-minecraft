"""Tao model cuboid va texture rieng cho 42 trai, kem anh xem truoc."""
import json, os, random, math
from PIL import Image, ImageDraw
A="src/main/resources/assets/dondevilfruits/"
def box(x1,y1,z1,x2,y2,z2,c=0): return (x1,y1,z1,x2,y2,z2,c)
def ball(r=4,c=0,cy=6):
    return [box(8-r,cy-r+1,8-r+1,8+r,cy+r-1,8+r-1,c),box(8-r+1,cy-r,8-r+1,8+r-1,cy+r,8+r-1,c),box(8-r+1,cy-r+1,8-r,8+r-1,cy+r-1,8+r,c)]
def stem(y=10,c=3): return [box(7.5,y,7.5,8.5,y+2.5,8.5,c),box(8.5,y+1.5,7,11,y+2,9,3)]
def ring(y,r,c,t=1): return [box(8-r,y,8-r,8+r,y+t,8-r+1,c),box(8-r,y,8+r-1,8+r,y+t,8+r,c),box(8-r,y,8-r+1,8-r+1,y+t,8+r-1,c),box(8+r-1,y,8-r+1,8+r,y+t,8+r-1,c)]
def four(x1,y1,y2,w,c):  # 4 phia
    return [box(x1,y1,8-w,x1+2,y2,8+w,c),box(14-x1,y1,8-w,16-x1,y2,8+w,c),box(8-w,y1,x1,8+w,y2,x1+2,c),box(8-w,y1,14-x1,8+w,y2,16-x1,c)]
def spikes(c,y=5): return four(2,y,y+2,1,c)+[box(7,11,7,9,14,9,c),box(7,0,7,9,2,9,c)]
def wings(c,y=6): return [box(1,y,7.5,4,y+2,8.5,c),box(0,y+2,7.5,3,y+5,8.5,c),box(12,y,7.5,15,y+2,8.5,c),box(13,y+2,7.5,16,y+5,8.5,c)]
def ears(c): return [box(4,10,7,6,13,9,c),box(10,10,7,12,13,9,c),box(4.5,13,7.5,5.5,14,8.5,2),box(10.5,13,7.5,11.5,14,8.5,2)]
def face(c=2): return [box(5.5,6,3.5,7,8,4,c),box(9,6,3.5,10.5,8,4,c)]
def stack(sizes,c=(0,1)):
    out=[];y=1
    for i,(w,h) in enumerate(sizes):
        out.append(box(8-w/2,y,8-w/2,8+w/2,y+h,8+w/2,c[i%len(c)]));y+=h
    return out
def diag(c,n=5): return [box(2+i*2.4,1+i*2.4,3,4.4+i*2.4,3.4+i*2.4,4,c) for i in range(n)]
M={
"rocket":stack([(4,2),(6,6),(4,2),(2,2)])+[box(2,0,7,5,4,9,2),box(11,0,7,14,4,9,2),box(7,0,2,9,4,5,2),box(7,0,11,9,4,14,2)],
"spin":ball(4)+ring(3,6,1)+ring(8,5,2)+stem(),
"blade":ball(3,0)+diag(1,6)+[box(3,2,7,5,3,9,2)]+stem(9),
"spring":ring(1,4,1)+ring(3.5,4,2)+ring(6,4,1)+ring(8.5,4,2)+stack([(2,9)])+stem(10),
"bomb":ball(5,0)+[box(6.5,11,6.5,9.5,12,9.5,1),box(7.5,12,7.5,8.5,14,8.5,3),box(7,14,7,9,16,9,2)],
"spike":ball(4)+spikes(1)+spikes(1,8),
"diamond":stack([(2,2),(6,2),(10,3),(8,2),(4,2)],(1,0))+[box(7,12,7,9,14,9,2)],
"rubber":ball(5)+ring(5,6,1,2)+stem(11),
"ghost":[box(4,4,5,12,12,11,0),box(5,12,6,11,13,10,0),box(4,1,6,6,4,10,0),box(7,2,6,9,4,10,0),box(10,1,6,12,4,10,0),box(5.5,8,4.5,7,10,5,2),box(9,8,4.5,10.5,10,5,2)],
"quake":ball(4)+[box(3,5,7,13,6,9,2),box(7,2,3,9,10,4,2),box(5,7,3.5,7,8,4,2),box(9,3,3.5,11,4,4,2)]+stem(),
"love":[box(3,7,6,7,11,10,0),box(9,7,6,13,11,10,0),box(4,5,6,12,8,10,0),box(5.5,3,6,10.5,5,10,0),box(7,1,6.5,9,3,9.5,1)]+stem(11),
"creation":stack([(8,4)])+[box(4,5,4,8,9,8,1),box(8,5,8,12,9,12,2),box(5,9,7,9,13,11,0),box(9,9,4,12,12,7,1)],
"spider":ball(4)+[box(1,y,7.5,15,y+.6,8.5,1) for y in (4,7)]+[box(7.5,y,1,8.5,y+.6,15,1) for y in (4,7)]+stem(),
"sound":ball(3)+ring(5,5,1)+ring(5,7,2)+stem(9),
"portal":ring(1,5,0,2)+ring(11,5,0,2)+[box(3,3,7,5,11,9,1),box(11,3,7,13,11,9,1),box(6,4,7.5,10,10,8.5,2)],
"pain":ball(4)+four(1,5,7,2,2)+stem(),
"gravity":ball(3,0)+ring(5,7,1)+[box(1,9,7,3,11,9,2),box(13,2,7,15,4,9,2),box(7,12,2,9,14,4,2),box(7,0,12,9,2,14,2)],
"shadow":ball(4,0)+face()+[box(3,9,7,5,14,9,1),box(11,9,7,13,14,9,1),box(7,9,10,9,13,12,1)],
"venom":ball(4)+[box(4,0,6,5.5,3,8,2),box(10,1,9,11.5,3,11,2),box(7,0,4,9,2,6,2),box(5,10,5,7,12,7,2),box(10,9,8,12,11,10,2)]+stem(),
"spirit":stack([(5,3),(7,3),(5,2),(3,2),(1,3)],(0,1))+[box(2,8,7,3.5,9.5,9,2),box(12.5,5,7,14,6.5,9,2)],
"magnet":[box(3,4,6,6,12,10,0),box(10,4,6,13,12,10,1),box(5,2,6,11,5,10,2),box(3,12,6,6,14,10,3),box(10,12,6,13,14,10,3)],
"control":[box(5,4,5,11,10,11,0)]+ring(1,6,1)+ring(12,6,1)+[box(x,2,z,x+1,12,z+1,2) for x in (2,13) for z in (2,13)],
"smoke":ball(3,0,4)+ball(3,1,8)+[box(9,9,7,13,13,11,0),box(4,11,6,7,14,9,1),box(10,3,4,13,6,7,2)],
"flame":stack([(8,3),(10,3),(7,3),(4,2),(2,3)],(0,0,1,1,2))+[box(3,8,7,5,12,9,1),box(11,7,7,13,11,9,1)],
"ice":stack([(7,3)],(0,))+[box(6,4,6,10,14,10,1),box(2,2,7,5,10,10,0),box(11,2,6,14,8,9,2),box(7,2,2,9,9,5,2)],
"sand":stack([(12,2),(10,2),(8,2),(6,2),(4,2),(2,2)],(0,1))+[box(2,8,7,3,9,8,2),box(13,11,8,14,12,9,2)],
"dark":ball(4,0)+ring(2,6,1)+[box(6,5,3.5,10,9,4,1),box(1,11,7,3,13,9,2),box(13,10,7,15,12,9,2)],
"light":ball(3,0)+four(0,5.5,6.5,.5,1)+[box(7.5,11,7.5,8.5,16,8.5,1),box(7.5,0,7.5,8.5,1,8.5,1)]+[box(x,y,7.5,x+1.5,y+1.5,8.5,2) for x in (3,11.5) for y in (1,10)],
"magma":ball(5,0)+[box(3,6,3,13,7,13,1),box(6,1,2.8,7,11,3.2,2),box(9.5,4,2.8,10.5,9,3.2,2),box(6.5,11,6.5,9.5,13,9.5,2)],
"lightning":[box(8,11,6,12,15,10,0),box(6,8,6,10,11,10,1),box(5,7,6,12,9,10,0),box(7,4,6,10,7,10,1),box(5,1,6,8,4,10,2),box(3,10,7,5,12,9,2),box(12,3,7,14,5,9,2)],
"blizzard":ball(3)+[box(1,5.5,7.5,15,6.5,8.5,1),box(7.5,0,7.5,8.5,13,8.5,1),box(7.5,5.5,1,8.5,6.5,15,1)]+[box(x,y,7,x+2,y+2,9,2) for x in (2,12) for y in (1,10)],
"dough":[box(3,1,4,13,6,12,0),box(4,6,5,12,9,11,0),box(5,9,6,11,11,10,1),box(2,2,6,3,5,10,1),box(13,2,6,14,5,10,1),box(7,11,7,9,13,9,2)],
"gas":ball(3,0,7)+[box(1,9,6,4,12,9,1),box(11,11,8,14,14,11,1),box(11,1,4,14,4,7,2),box(2,1,9,5,4,12,2),box(7,12,7,9,14,9,1)],
"eagle":ball(4)+wings(1)+[box(7,5,2,9,7,4,2),box(7,4,2,9,5,3,2)]+face(3)+stem(),
"buddha":[box(2,0,3,14,2,13,2),box(4,2,5,12,9,11,0),box(5,9,6,11,13,10,0),box(6.5,13,7,9.5,15,9,1),box(3,9,10.5,13,14,11.5,2)],
"phoenix":ball(3)+wings(1,5)+wings(2,8)+[box(7,9,7,9,13,9,1),box(7,13,8,9,16,10,2),box(7,0,10,9,3,14,2)],
"mammoth":ball(5)+[box(3,2,1,4.5,6,4,2),box(11.5,2,1,13,6,4,2),box(7,1,1,9,7,3,0),box(1,5,6,3,10,10,1),box(13,5,6,15,10,10,1)]+face(3),
"trex":[box(4,6,3,12,12,12,0),box(5,3,3,11,5,10,1),box(5,5,3,6,6,4,2),box(7,5,3,8,6,4,2),box(9,5,3,10,6,4,2),box(5,1,9,7,3,11,0),box(9,1,9,11,3,11,0),box(7,7,12,9,9,15,1),box(5,10,2.6,6.5,11.5,3,2),box(9.5,10,2.6,11,11.5,3,2)],
"tiger":ball(4)+ears(0)+face(3)+[box(3.8,y,6,12.2,y+1,7,1) for y in (4,7)]+[box(6,3,3.6,10,5,4,2)],
"yeti":ball(5)+[box(3,9,7,5,13,9,2),box(11,9,7,13,13,9,2),box(5,4,2.6,11,9,3,1),box(6,6,2.3,7,7,2.6,3),box(9,6,2.3,10,7,2.6,3)],
"kitsune":ball(3)+ears(0)+face(3)+[box(x,y,11,x+1.5,y+4,12.5,1) for x,y in ((2,5),(4.5,8),(7.3,9),(10,8),(12.5,5))],
"dragon":ball(4)+[box(4,10,6,5.5,14,7.5,2),box(10.5,10,6,12,14,7.5,2)]+[box(7.25,y,11,8.75,y+1.5,13,1) for y in (3,6,9)]+wings(1,4)+face(2),
}
def rgb(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))
def shade(c,f): return tuple(max(0,min(255,int(v*f))) for v in c)
def mix(a,b,t): return tuple(int(x*(1-t)+y*t) for x,y in zip(a,b))
PAL=dict(rocket="d9534f e8e8e8 ffb300",spin="4db6ac e0f2f1 00796b",blade="78909c eceff1 c62828",spring="e57373 b0bec5 ffd54f",bomb="37474f 78909c ff7043",spike="8d6e63 efebe9 d84315",diamond="4dd0e1 b2ebf2 ffffff",rubber="ab47bc e1bee7 ffee58",ghost="d1c4e9 9575cd 311b92",quake="eceff1 90a4ae 29b6f6",love="f06292 f8bbd0 c2185b",creation="ffca28 42a5f5 66bb6a",spider="eeeeee bdbdbd 880e4f",sound="5c6bc0 ffee58 ff4081",portal="1e88e5 fb8c00 e1f5fe",pain="7b1fa2 ce93d8 ff1744",gravity="4527a0 7c4dff ffd180",shadow="263238 4a148c ff1744",venom="8e24aa 558b2f aeea00",spirit="80deea e0f7fa ff80ab",magnet="e53935 1e88e5 90a4ae",control="00838f 80deea b388ff",smoke="9e9e9e cfcfcf 616161",flame="e64a19 ff9800 ffeb3b",ice="81d4fa e1f5fe 0288d1",sand="d7b56d c8a152 f5deb3",dark="1a1a24 5e35b1 b39ddb",light="fff176 fffde7 ffb300",magma="3e2723 ff5722 ffc107",lightning="ffee58 fff9c4 40c4ff",blizzard="b3e5fc ffffff 4fc3f7",dough="efd9b4 f5e6cc bcaaa4",gas="a5d6a7 dcedc8 7e57c2",eagle="6d4c41 bcaaa4 ffb300",buddha="ffc107 fff176 ff8f00",phoenix="1e88e5 29b6f6 ffd740",mammoth="6d4c41 8d6e63 fff3e0",trex="558b2f c5a880 fafafa",tiger="fb8c00 3e2723 fff3e0",yeti="eceff1 90caf9 546e7a",kitsune="f5f5f5 4fc3f7 e53935",dragon="c62828 2e7d32 ffd54f")
def texture(i,p):
    random.seed(i); im=Image.new("RGBA",(32,32)); cols=[rgb(h) for h in p.split()]+[(93,64,55)]
    k=list(M).index(i)
    for q,c in enumerate(cols):
        for y in range(16):
            for x in range(16):
                pat=[(x+y)%5==0,(x*x+y*y)%11<3,y%4==0,(x//2+y//2)%3==0,int(math.hypot(x-8,y-8)+math.atan2(y-8,x-8)*2)%4==0,(x*3+y*5)%13<3,(x+(y//4)*3)%6==0][k%7]
                f=1.12-y*0.016+random.uniform(-.06,.06)
                px=shade(c,f*(0.82 if pat and q<3 else 1))
                im.putpixel(((q%2)*16+x,(q//2)*16+y),px+(255,))
    return im
def model(i,els):
    out=[]
    for x1,y1,z1,x2,y2,z2,c in els:
        u,v=(c%2)*8,(c//2)*8
        faces={}
        for n,w,h in (("north",x2-x1,y2-y1),("south",x2-x1,y2-y1),("east",z2-z1,y2-y1),("west",z2-z1,y2-y1),("up",x2-x1,z2-z1),("down",x2-x1,z2-z1)):
            faces[n]={"uv":[u,v,u+min(8,w/2+1),v+min(8,h/2+1)],"texture":"#0"}
        out.append({"from":[x1,y1,z1],"to":[x2,y2,z2],"faces":faces})
    t="dondevilfruits:item/"+i
    return {"parent":"minecraft:block/block","gui_light":"side","textures":{"0":t,"particle":t},"elements":out}
def preview(path):
    W=200;sheet=Image.new("RGB",(W*7,W*6),(40,42,54));d=ImageDraw.Draw(sheet)
    for n,(i,els) in enumerate(M.items()):
        ox,oy=(n%7)*W+W//2,(n//7)*W+105;cols=[rgb(h) for h in PAL[i].split()]+[(93,64,55)];quads=[]
        def sp(a,b): m=max(1,int(math.ceil(b-a)));return [(a+(b-a)*k/m,a+(b-a)*(k+1)/m) for k in range(m)]
        def Q(pts,col):
            cx,cy,cz=[sum(p[k] for p in pts)/4 for k in range(3)]
            quads.append((cx+cz+cy*1.2247,[(ox+(x-z)*5.6,oy+(x+z-16)*3.23-(y-7)*6.47) for x,y,z in pts],col))
        for x1,y1,z1,x2,y2,z2,c in els:
            x1,x2,z1,z2=16-x2,16-x1,16-z2,16-z1   # xoay de mat truoc huong ve nguoi xem
            for a,b in sp(x1,x2):
                for e,f in sp(z1,z2): Q([(a,y2,e),(b,y2,e),(b,y2,f),(a,y2,f)],shade(cols[c],1.12))
                for g,h in sp(y1,y2): Q([(a,g,z2),(b,g,z2),(b,h,z2),(a,h,z2)],shade(cols[c],.9))
            for g,h in sp(y1,y2):
                for e,f in sp(z1,z2): Q([(x2,g,e),(x2,g,f),(x2,h,f),(x2,h,e)],shade(cols[c],.7))
        for _,pts,col in sorted(quads,key=lambda q:q[0]): d.polygon(pts,fill=col)
        d.text((ox-25,(n//7)*W+180),i,fill=(255,255,255))
    sheet.save(path)
if __name__=="__main__":
    assert len(M)==42 and set(M)==set(PAL)
    os.makedirs(A+"textures/item",exist_ok=True)
    for i,e in M.items():
        texture(i,PAL[i]).save(A+f"textures/item/{i}.png")
        json.dump(model(i,e),open(A+f"models/item/{i}_fruit.json","w"),separators=(",",":"))
    preview("/mnt/user-data/outputs/xem-truoc-42-model.png")
    print(len({json.dumps(e) for e in M.values()}),"model khac nhau")
