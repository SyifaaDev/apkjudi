# Pohon Toge — Base APK

- Package: `com.pohontoge`
- minSdk 21 (Android 5.0) → targetSdk 34
- Launcher: `Main.java` (WebView). `MainActivity.java` sengaja dikosongkan.
- Ganti website: edit `HOME_URL` di `app/src/main/java/com/pohontoge/Main.java`.
- Link yang keluar dari domain utama (dan redirect ke domain lain) ditahan, user tetap di app.
- Build: push ke GitHub → workflow `Build APK` → download artifact `pohon-toge-apk`.
