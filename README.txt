Data FM: файловый менеджер для Android/data через Shizuku

1. Android Studio -> New Project -> Empty Views Activity, язык Kotlin,
   package/applicationId: com.azetlix.datafm, minSdk 24.
2. Скопируй из этого архива в проект: папку aidl, FileService.kt, MainActivity.kt
   (замени созданный MainActivity). В AndroidManifest.xml добавь блок <provider>
   (остальное в шаблоне можно оставить).
3. В app/build.gradle.kts добавь:

   android {
       buildFeatures { aidl = true }
   }
   dependencies {
       implementation("dev.rikka.shizuku:api:13.1.5")
       implementation("dev.rikka.shizuku:provider:13.1.5")
   }

4. Build -> Build APK(s), установи на телефон.
5. Запусти Shizuku (на Android 11+ через беспроводную отладку), открой Data FM
   и выдай ему разрешение Shizuku.
