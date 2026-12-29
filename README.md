# Don Devil Fruits 0.3.0 
Minecraft 1.21.1, Fabric Loader >= 0.20.1, Fabric API 0.116.19+1.21.1, Java 21 để chơi.

## Build
- Trên máy: cài JDK 25 (để chạy Gradle), mở thư mục dự án, chạy `gradlew.bat build` (Windows) hoặc `./gradlew build`.
  Lần đầu cần mạng và mất khá lâu. JAR: `build/libs/don-devil-fruits-0.3.0.jar`.
- Không cài gì: đẩy thư mục lên một repo GitHub, mở tab Actions, tải artifact `jar`.

Chép JAR và Fabric API vào thư mục `mods`.

## Điều khiển
R bật/tắt năng lực; Z X C V F là chiêu (đổi trong Controls). Chuột phải để ăn trái.

## Thử nhanh (cần quyền OP)
`/devilfruit give @s flame`, bấm R, nhìn quái và bấm Z.
Khác: `/devilfruit mastery @s 500`, `energy @s 100`, `reset @s`.

Config: `config/dondevilfruits.json`.

Thức tỉnh: chế Pha Lê Thức Tỉnh (nether star, kim cương, mảnh thạch anh tím), cần Mastery 500; hoặc `/devilfruit awaken @s`.
