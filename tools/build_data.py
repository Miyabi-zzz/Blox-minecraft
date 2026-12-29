import json, sys
sys.path.insert(0,"tools")
from gen_skills import build, SLOTS
from gen_models import PAL
A="src/main/resources/assets/dondevilfruits/"; D="src/main/resources/"
sk=build(); fruits=json.load(open(D+"fruits.json",encoding="utf-8"))
assert set(sk)=={f["id"] for f in fruits}
for f in fruits: f["color"]=next(h for h in PAL[f["id"]].split() if sum(int(h[i:i+2],16) for i in (0,2,4))>250)
def w(p,o): json.dump(o,open(p,"w",encoding="utf-8"),ensure_ascii=False,indent=1)
w(D+"fruits.json",fruits); w(D+"skills.json",sk)
for k,code in enumerate(("vi_vn","en_us")):
    L=json.load(open(A+f"lang/{code}.json",encoding="utf-8"))
    for f in fruits:
        for s,x in zip(SLOTS,sk[f["id"]]["skills"]):
            L[f"skill.dondevilfruits.{f['id']}.{s.lower()}"]=x["name"] if k==0 else f"{f['en'].replace(' Fruit','')} {s}"
    L["item.dondevilfruits.awakening_crystal"]=("Pha Lê Thức Tỉnh","Awakening Crystal")[k]
    for key,v in {"awakened":("Đã thức tỉnh chiêu %s","Skill %s awakened"),"awaken_fail":("Cần Mastery 500 và còn chiêu chưa thức tỉnh","Needs Mastery 500 and a skill left to awaken"),
                  "water":("Nước làm bạn mất sức","Water blocks your power"),"revived":("Linh hồn giữ bạn lại","Your spirit held on")}.items():
        L["msg.dondevilfruits."+key]=v[k]
    w(A+f"lang/{code}.json",L)
w(A+"models/item/awakening_crystal.json",{"parent":"minecraft:item/generated","textures":{"layer0":"minecraft:item/nether_star"}})
import os; os.makedirs(D+"data/dondevilfruits/recipe",exist_ok=True)
w(D+"data/dondevilfruits/recipe/awakening_crystal.json",{"type":"minecraft:crafting_shaped","pattern":["ADA","DND","ADA"],
 "key":{"A":{"item":"minecraft:amethyst_shard"},"D":{"item":"minecraft:diamond"},"N":{"item":"minecraft:nether_star"}},
 "result":{"id":"dondevilfruits:awakening_crystal","count":1}})
