import json
# id|noi tai|hieu ung them khi thuc tinh|Z|X|C|V|F   (ten;thanh phan, noi nhieu thanh phan bang +)
T='''rocket|nofall|zone 3 3 burn 3|Đạn phản lực;bolt 24 6 none+nova@aim 2 3 none|Luồng xung kích;cone 8 6 none+push 8 0|Loạt đạn truy đuổi;chain 5 5 none|Bổ nhào bộc phá;leap 1.1 6 14 burn|Đẩy phản lực;dash 1.8 0
spin|nofall,jump 0|pull 7 2|Tay xoáy;cone 4 6 none|Lốc đẩy;push 9 4|Thân lốc xoáy;aura 4 3 none 4|Đại vòi rồng;zone 6 4 lift 6+pull 9 0|Bay xoáy;glide 3
blade|resist 0|chain 3 6 wither|Tay đao;cone 4 8 none|Sóng chém;bolt 20 8 none+cone 6 3 none|Vòng đao;aura 3 4 none 5|Đại trảm;cone 10 18 wither|Lướt đao;dash 2.0 6
spring|nofall,jump 2|nova 4 4 lift|Quyền đàn hồi;bolt 8 7 none+push 4 0|Bật nén;dash 2.2 8|Nảy liên hoàn;chain 4 6 stun|Giáng lò xo;leap 1.4 7 13 lift|Siêu bật;leap 1.6 2 2 none
bomb|noexplosion|rain 4 4 5 burn|Bom ném;nova@aim 3 7 burn|Bẫy năng lượng;trap 3 10 none|Chuỗi nổ;rain 3 6 5 none|Đại bộc phá;nova 8 18 burn+push 8 0|Phản lực nổ;nova 3 3 none+dash 2.0 0
spike|thorns|zone 4 3 slow 4|Gai phóng;fan 3 4 none|Hàng gai;cone 10 7 lift|Giáp gai;shield 8 10+counter 10|Rừng gai;zone 6 4 slow 7|Cầu gai;dash 1.5 7+shield 4 3
diamond|resist 1|fan 7 5 none|Quyền tinh thể;cone 3.5 9 stun|Mảnh tinh thể;fan 5 4 glow|Giáp tinh thể;shield 12 15+buff resist 1 8|Cột tinh thể;rain 5 8 8 lift|Thân cường hóa;dash 1.6 8+shield 4 3
rubber|nolightning,nofall|chain 4 5 stun|Tay dài;bolt 14 7 none|Liên hoàn quyền;cone 5 3 none+cone 5 3 none+cone 5 4 stun|Thân phản đòn;counter 6+shield 6 6|Cự quyền;bolt 18 12 stun+nova@aim 4 8 none|Đu tay;dash 1.9 0
ghost|revive|turret 6 3|Đạn linh thể;bolt 22 6 slow|Phân hồn;turret 8 3|Bán hư ảo;buff invis 0 8+buff speed 1 8|Đàn oan hồn;chain 8 6 wither|Lơ lửng;glide 5
quake|strength 0|zone 6 3 stun 3|Đấm nứt không;cone 6 9 weak|Sóng địa chấn;nova 6 7 lift|Chấn hình nón;cone 12 10 slow|Đại địa chấn;zone 12 4 stun 5|Phản chấn;nova 3 2 none+dash 1.9 0
love|regen|heal 6 8|Tia cảm xúc;bolt 20 6 glow|Mê hoặc;cone 9 2 slow|Vùng bối rối;zone 6 1 blind 7+zone 6 1 weak 7|Trường yêu thương;heal 8 10+buff strength 0 12|Đôi cánh;glide 5
creation|resist 0|turret 8 4|Khí giới tạm;buff strength 1 12+cone 4 5 none|Kết giới;aura 3 1 none 6+shield 8 8|Tháp năng lượng;turret 12 4|Pháo đài;zone 7 2 slow 12+shield 10 12+turret 12 3|Bậc không trung;leap 1.2 1 1 none+buff slowfall 0 5
spider|climb,nofall|zone 4 2 slow 5|Bắn tơ;bolt 20 5 slow|Trói tơ;bolt 16 4 stun+pull 6 0|Lưới tơ;zone 5 3 slow 6|Vạn tơ;fan 9 6 slow|Đu tơ;blink 16
sound|speed 0|nova 5 5 weak|Sóng âm;bolt 24 6 none+cone 5 2 none|Âm bạo;nova@aim 4 9 blind|Cộng hưởng;buff strength 1 10+buff speed 1 10|Trường âm;aura 8 4 weak 6|Lướt âm;dash 2.1 3
portal|resist 0|blink 12+nova 4 5 none|Cổng tập kích;blink 10+cone 4 8 none|Dịch chuyển;blink 28|Cổng đôi;pull@aim 6 2+blink 16|Không gian méo;zone 7 5 lift 6+pull 9 0|Nhảy cổng;blink 18
pain|resist 0,thorns|nova 6 7 none|Cầu áp lực;bolt 22 8 none|Chưởng đẩy;push 8 5|Hấp thụ;counter 8+shield 10 8|Giải phóng tích tụ;nova 10 20 none+push 10 0|Phản áp;dash 2.0 0
gravity|nofall|pull 10 4|Trọng áp;bolt 20 7 stun|Vùng nặng;zone 6 2 slow 7|Nâng vật;nova 6 5 lift|Gọi thiên thạch;rain 6 7 10 burn+pull@aim 8 0|Phản trọng;buff levitate 1 2+buff slowfall 0 7
shadow|night,nightvision|turret 8 4|Dao bóng;fan 3 5 blind|Sinh vật bóng;turret 10 4|Vùng tối;zone 6 3 blind 7|Bão bóng;aura 9 5 wither 7|Hóa bóng;blink 14+buff invis 0 3
venom|poisonimmune|zone 5 3 poison 5|Phun độc;bolt 20 5 poison|Vũng độc;zone 4 3 poison 8|Mây độc;cone 9 4 poison+zone 4 2 weak 5|Độc thể khổng lồ;turret 12 5+aura 5 3 poison 8|Dòng độc;dash 1.7 4+aura 2 2 poison 3
spirit|regen|heal 4 8|Linh công;chain 2 5 none|Linh hộ;turret 8 2+heal 4 6|Hồn bạo;nova 6 9 wither|Hợp linh;turret 12 6+buff resist 1 12|Linh phi;glide 4+buff speed 1 4
magnet|resist 0|chain 6 4 stun|Mảnh sắt;fan 4 5 none|Lực hút;pull 14 4|Giáp từ;shield 10 12+push 4 2|Cự thể kim loại;turret 12 7+shield 12 12|Đẩy từ;dash 2.1 4
control|resist 0,strength 0|turret 6 4|Lập miền;zone 8 2 glow 10|Hoán vị;pull@aim 4 2+blink 12|Khiển năng;turret 8 4+turret 8 4|Phẫu miền;chain 10 9 weak|Chuyển điểm;blink 24
smoke|dodge|zone 5 2 blind 4|Khói nén;bolt 18 5 blind|Màn khói;zone 6 1 blind 8+buff invis 0 5|Lốc khói;pull@aim 6 2+zone 4 2 slow 4|Bão khói;aura 9 3 blind 9|Hóa khói;glide 4+buff invis 0 4
flame|fireres|zone 5 4 burn 6|Cầu lửa;bolt 22 7 burn+nova@aim 2 3 burn|Xoáy lửa;aura 4 4 burn 4|Quạt lửa;cone 10 8 burn|Thiên thạch lửa;rain 6 8 9 burn|Phản lực lửa;glide 4+aura 2 2 burn 4
ice|nofreeze,resist 0|zone 7 2 freeze 4|Tên băng;bolt 24 6 slow|Đóng băng;bolt 14 4 freeze+nova@aim 2 2 freeze|Hàng cột băng;cone 11 8 freeze|Bão tuyết;aura 10 4 slow 10|Lướt băng;dash 2.0 0+buff speed 2 6
sand|resist 0|pull 8 3|Luồng cát;cone 9 6 blind|Cát lún;zone 4 2 stun 6+pull@aim 5 0|Lốc cát;zone 5 4 lift 5|Bão cát;aura 9 4 blind 9|Hóa cát;dash 1.6 3+buff invis 0 3
dark|night,resist 0|pull 9 3|Cầu hắc ám;bolt 18 8 wither|Vùng hút;pull@aim 7 3+zone 5 2 slow 3|Xúc tu;chain 4 6 stun|Hố đen;zone 8 6 wither 7+pull@aim 12 0|Lướt tối;blink 14
light|speed 1|rain 4 5 5 glow|Tia sáng;bolt 32 7 glow|Kiếm quang;cone 5 10 glow|Mưa quang;rain 4 9 5 none|Quang bạo;nova@aim 8 17 blind|Tốc quang;blink 30
magma|fireres|zone 4 4 burn 8|Đạn dung nham;bolt 18 9 burn|Vũng magma;zone 4 4 burn 7|Cột magma;rain 2 3 11 lift|Phun trào;nova 7 12 burn+rain 8 10 8 burn|Trượt dung nham;dash 1.5 6+buff fireres 0 10
lightning|speed 1,nolightning|chain 6 6 stun|Tia điện;bolt 26 7 stun|Chuỗi sét;chain 5 6 none|Cột sét;rain 1 3 10 stun|Giông bão;rain 10 14 8 stun|Lôi bộ;blink 20+nova 3 4 stun
blizzard|nofreeze|zone 6 3 freeze 4|Gió buốt;cone 9 6 slow|Lốc tuyết;pull@aim 5 2+zone 4 3 slow 4|Vùng đông;zone 6 2 freeze 6|Bão kéo dài;zone 11 3 slow 14+aura 6 2 freeze 14|Cưỡi gió;glide 5
dough|dodge,resist 0|chain 3 6 slow|Quyền bột;bolt 12 8 slow|Trói bột;bolt 16 4 stun+zone 2 2 slow 4|Bách thủ;fan 7 5 none|Liên hoàn cự kích;rain 5 12 7 stun|Cầu bột lăn;dash 1.5 7+buff resist 1 4
gas|poisonimmune|nova 5 6 poison|Khí nén;cone 7 6 none+push 7 0|Khí suy yếu;zone 5 1 weak 8|Nén nổ;trap 4 11 lift+nova@aim 4 6 none|Cự khí;turret 12 4+aura 6 3 poison 10|Khí phi;glide 4
eagle|nofall,speed 0,nightvision|fan 7 4 none|Móng vuốt;cone 4 7 wither|Lông vũ;fan 5 4 glow|Cuồng phong;push 12 5+cone 12 3 none|Ưng thần;buff strength 1 20+buff speed 1 20+glide 6|Bổ nhào;glide 3+dash 2.2 8
buddha|resist 1|nova 6 6 stun|Kim quyền;cone 6 9 none|Kim chấn;nova 7 8 lift|Kim trường;shield 12 12+push 5 0|Cự nhân (cường hóa);buff resist 2 30+buff strength 2 30+shield 20 30|Xung kích;dash 1.8 9
phoenix|regen,fireres|heal 6 10|Thánh hỏa;bolt 24 7 burn+heal 1 0|Tái sinh;heal 10 10|Vòng lửa;aura 4 3 burn 8+shield 6 8|Phượng hỏa (cường hóa);buff regen 2 20+buff strength 1 20+nova 7 10 burn+glide 6|Hỏa dực;glide 5+aura 3 2 burn 5
mammoth|resist 1|nova 7 7 slow|Ngà húc;cone 5 9 lift|Giẫm đất;nova 6 9 slow|Húc thẳng;dash 1.8 12+shield 4 3|Mammoth (cường hóa);buff resist 1 30+buff strength 2 30+shield 16 30+nova 8 8 lift|Chạy nước rút;dash 2.2 6
trex|strength 0,regen|nova 8 4 weak|Vuốt;cone 4 8 none|Cắn xé;cone 3 13 wither|Gầm;nova 8 4 weak+push 8 0|Bạo chúa (cường hóa);buff strength 3 25+buff speed 1 25+heal 8 0|Vồ mồi;leap 1.1 4 10 stun
tiger|speed 1,strength 0|chain 4 5 wither|Hổ trảo;cone 4 7 wither|Liên trảo;cone 4 3 none+chain 3 4 none+cone 4 4 none|Hổ vồ;leap 0.9 3 10 lift|Mãnh hổ (cường hóa);buff strength 2 25+buff speed 3 25+buff jump 1 25|Hổ chạy;dash 2.3 4+buff speed 2 5
yeti|nofreeze,resist 0|zone 6 3 freeze 4|Băng quyền;cone 4 8 freeze|Ném đá băng;bolt 20 9 slow+nova@aim 3 5 slow|Chấn tuyết;nova 7 7 freeze|Tuyết nhân (cường hóa);buff resist 1 25+buff strength 2 25+aura 5 2 slow 20|Nhảy xa;leap 1.3 6 9 slow
kitsune|speed 1,dodge|turret 8 4|Hồ hỏa;fan 3 5 burn|Xuyên ảnh;dash 2.4 9|Đuôi linh;turret 10 3+turret 10 3+turret 10 3|Cửu vĩ (cường hóa);buff speed 3 25+buff strength 1 25+aura 6 3 burn 12|Linh tốc;blink 16+buff speed 2 4
dragon|resist 1,fireres,nofall|rain 6 10 8 burn|Long tức;cone 12 9 burn|Long trảo;cone 5 12 wither|Long hống;nova 10 8 weak+push 10 0|Long hóa (cường hóa);buff resist 2 30+buff strength 2 30+shield 20 30+glide 8|Long phi;glide 7+buff slowfall 0 10'''
SLOTS="ZXCVF"
def build():
    out={}
    for line in T.split("\n"):
        i,passive,awaken,*sk=line.split("|")
        assert len(sk)==5,i
        out[i]=dict(passive=passive.split(","),awaken=awaken,skills=[dict(zip(("name","ops"),s.split(";"))) for s in sk])
    return out
