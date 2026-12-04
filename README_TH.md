# TranslateAI — โปรเจกต์ Android พร้อม Build

โปรเจกต์นี้เป็นแอป Android ภาษา Kotlin + Jetpack Compose มีระบบแชต Gemini, สวิตช์ Google Search Grounding, การ์ดแหล่งข้อมูล, เปิดลิงก์ผ่าน Android และคัดลอกลิงก์

## สร้าง APK
1. เปิดโฟลเดอร์ `TranslateAI_ReadyToBuild` ด้วย Android Studio รุ่นที่รองรับ Android Gradle Plugin 8.7.3
2. ให้ Android Studio ติดตั้ง Android SDK Platform 35 และ JDK 17 หากยังไม่มี
3. รอ Gradle Sync แล้วเลือก **Build > Build Bundle(s) / APK(s) > Build APK(s)**
4. APK จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`

## ใช้งาน
- ติดตั้ง APK
- เปิดแอป แล้วใส่ Gemini API Key ในหน้าตั้งค่า
- เปิดหรือปิด Google Search Grounding ตามต้องการ

## ข้อจำกัดที่ต้องทราบ
- โปรเจกต์ไม่ต้องแก้ซอร์สโค้ดหรือแก้ค่าการตั้งค่าในไฟล์ก่อน Build แต่ต้องมี Android Studio/Android SDK และเชื่อมต่ออินเทอร์เน็ตเพื่อดาวน์โหลด dependencies
- ต้องใส่ Gemini API Key ของผู้ใช้เองในแอปก่อนใช้งานแชตและค้นหา
- API key เก็บใน SharedPreferences ของแอปเพื่อความสะดวก ไม่ใช่ secure vault ระดับ production; ไม่ควรนำ APK ที่มีคีย์ส่วนตัวไปแจกจ่าย
- Google Search ใช้ Gemini Google Search Grounding API; ผลลัพธ์/แหล่งที่มาแสดงตามข้อมูล grounding ที่ API ส่งกลับ
- ในสภาพแวดล้อมที่สร้างไฟล์นี้ไม่มี Android SDK/Gradle จึงยัง Build และทดสอบ APK จริงไม่ได้ และไม่สามารถรับรองว่า APK นี้ผ่านการทดสอบบนอุปกรณ์จริงแล้ว


## หมายเหตุเรื่อง Gradle Wrapper และตำแหน่งไฟล์
- ZIP ฉบับนี้จัดไฟล์โปรเจกต์ไว้ที่ Root ของ ZIP แล้ว เมื่อแตกไฟล์จะเห็น `settings.gradle.kts`, `build.gradle.kts` และโฟลเดอร์ `app/` ทันที ไม่ต้องอัปโหลดโฟลเดอร์ชั้นนอกซ้อนเข้า GitHub
- ใน ZIP ไม่ได้แนบ `gradlew`, `gradlew.bat` หรือ `gradle/wrapper/gradle-wrapper.jar` เพราะไฟล์ JAR ต้องมาจากการสร้าง Wrapper ด้วย Gradle จริง
- GitHub Actions จะติดตั้ง Gradle 8.9 แล้วสร้าง Wrapper ในขั้นตอน `Generate Gradle Wrapper` ก่อนสั่ง `./gradlew assembleDebug` จึงไม่ต้องมี Wrapper อยู่ใน repository ตั้งแต่ต้นสำหรับ workflow นี้
- การ Build ผ่าน GitHub Actions ยังต้องรัน workflow บน GitHub และตรวจผล Build จริงก่อนถือว่า APK ใช้งานได้
