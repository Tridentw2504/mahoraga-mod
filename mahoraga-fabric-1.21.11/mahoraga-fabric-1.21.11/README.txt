HUONG DAN BUILD RA FILE .JAR (Minecraft Java 1.21.11 - Fabric)

1. Giai nen thu muc mahoraga-fabric-1.21.11.
2. Cai JDK 21 (khuyen nghi Eclipse Temurin 21).
3. Luu y truoc khi build: kiem tra lai so phien ban chinh xac cua yarn mappings, fabric-loader va fabric-api cho 1.21.11 tren trang https://fabricmc.net/develop/ trong file build.gradle neu Gradle bao khong tim thay phien ban.
4. Mo terminal tai thu muc mahoraga-fabric-1.21.11 va chay:
   - gradle build   (hoac mo bang IntelliJ IDEA de tu tai Gradle)
5. File .jar sau khi build se nam o: build/libs/mahoraga-adaptation-1.21.11-1.0.0.jar
6. Bo file .jar do cung voi Fabric API (ban 1.21.11) vao thu muc .minecraft/mods.
7. Vao game go lenh /mahoraga de bat/tat vong thich nghi.
