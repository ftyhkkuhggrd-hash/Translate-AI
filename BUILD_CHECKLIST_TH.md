# เช็กลิสต์ Build TranslateAI

1. แตก ZIP นี้ จะเห็น `settings.gradle.kts`, `build.gradle.kts`, `app/` และ `.github/` ที่ระดับแรกทันที
2. สำหรับ GitHub: อัปโหลดเนื้อหาทั้งหมดใน ZIP ไปไว้ที่ Root ของ repository (ไม่ต้องสร้างโฟลเดอร์ TranslateAI_ReadyToBuild ซ้อน)
3. เปิดแท็บ Actions แล้วรัน `Build TranslateAI APK` หรือ push ไปที่ branch `main`/`master`
4. Workflow ติดตั้ง JDK 17, Gradle 8.9 และ Android SDK; สร้าง Gradle Wrapper แล้ว Build `assembleDebug`
5. ดาวน์โหลด artifact ชื่อ `TranslateAI-debug-apk` จาก run ที่สำเร็จ

ข้อควรทราบ: ไฟล์ ZIP ยังไม่มี wrapper binary ติดมาด้วย แต่ workflow สร้าง wrapper ก่อนใช้จริง การที่ workflow มีอยู่ไม่ได้แปลว่า Build ผ่านแล้ว ต้องดูสถานะ run และทดสอบ APK บนอุปกรณ์จริง
