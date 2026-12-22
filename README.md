# ماشین حساب مهندسی اندروید (Engineering Calculator)

یک ماشین حساب مهندسی مدرن، سریع و کاربرپسند برای اندروید با **تم تیره OLED** که با **Kotlin** و **Jetpack Compose** پیاده‌سازی شده است.

## ویژگی‌ها
- **تم تیره OLED (`#0B0E14`):** کنتراست بالا و رنگ‌بندی مجزا برای اعداد، عملگرها، توابع مهندسی، `AC` و `=`.
- **موتور محاسباتی دقیق ([`MathEngine.kt`](app/src/main/java/com/engineering/calculator/math/MathEngine.kt)):**
  - پشتیبانی از اولویت عملگرها، توان راست‌به‌چپ (`2^3^2 = 512`) و ضرب ضمنی (`2π`، `3sin(30)`، `2(3+4)`).
  - واحدهای زاویه **`DEG` / `RAD` / `GRAD`**.
  - قالب‌بندی عددی **`NORM` / `ENG` / `SCI`**.
  - توابع مثلثاتی، معکوس و هایپربولیک (`2nd` + `hyp`)، لگاریتم‌ها (`ln`، `log`، `log₂`)، ریشه‌ها (`√`، `∛`، `ⁿ√`)، فاکتوریل (`!`)، باقیمانده (`mod`)، درصد (`%`)، معکوس (`1/x`)، قدرمطلق و ثابت‌های `π`، `e` و `Ans`.
  - حذف هوشمند توابع چندکاراکتری و بستن خودکار پرانتزها.
- **تجربه کاربری:**
  - پیش‌نمایش زنده نتیجه حین تایپ.
  - پنل علمی باز و بسته‌شونده به‌همراه حافظه (`MC`، `MR`، `M+`، `M−`).
  - تاریخچه محاسبات با رابط فارسی (RTL) و نمایش صحیح معادلات ریاضی (LTR).
  - کپی سریع نتیجه و بازخورد لمسی (Haptic).

## دانلود APK
آخرین نسخه فایل نصبی APK را مستقیماً از لینک زیر دانلود کنید:

- **[دانلود EngineeringCalculator-v1.0.0-debug.apk (~15 MB)](https://github.com/navidtaji/EngineeringCalculator/raw/apk-releases/EngineeringCalculator-v1.0.0-debug.apk)**
- **SHA-256:** `ea53c3a25dc51d65d42b052b2db3cdc212e3d700cba3be33d3334fb4f6dbf147`
- صفحه انتشارها: **[Releases](https://github.com/navidtaji/EngineeringCalculator/releases)**

## ساخت پروژه (Android Studio)
1. پروژه را در Android Studio (پیشنهادی: Ladybug یا جدیدتر) باز کنید.
2. Gradle Sync را اجرا کنید و با `Build -> Build APK(s)` خروجی بگیرید.

برای اجرای تست‌های واحد از ترمینال:
```bash
gradle testDebugUnitTest assembleDebug
```
