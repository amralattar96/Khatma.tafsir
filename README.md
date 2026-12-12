# ختمة التفسير الميسر — رجب وشعبان

تطبيق أندرويد (Kotlin + Jetpack Compose) بشاشة واحدة لمتابعة ختمة التفسير الميسر.

## التشغيل
1. افتح المجلد في Android Studio (Ladybug أو أحدث) — هيعمل Gradle sync تلقائي.
2. (اختياري) حط الخطوط في `app/src/main/assets/fonts/`:
   `Cairo-Regular.ttf` و `Amiri-Bold.ttf` (مجانية من fonts.google.com). لو مش موجودة بيستخدم خط النظام العربي.
3. Run ▶ أو Build › Build APK(s).

## الملفات
- `data/Schedule.kt` — توليد الجدول بالتقويم الهجري (أم القرى) وتقسيم ٦٠٤ صفحة وأرقام الأجزاء.
- `data/ProgressStore.kt` — حفظ العلامات في DataStore بمفتاح التاريخ الهجري.
- `data/ArabicFormat.kt` — الأرقام العربية وأسماء الأيام والشهور.
- `ui/TrackerScreen.kt` — الشاشة الوحيدة: الهيدر والتقدم وكروت الأيام.
- `ui/Theme.kt`, `ui/GeometricPattern.kt` — ألوان الحصون الخمسة والنجمة الثمانية.
- `src/test/.../ScheduleTest.kt` — اختبارات الجدول.
