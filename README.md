# Kitab Klasik — Android WebView

Membungkus https://kitab.vaozee.workers.dev/ (Dashboard Kitab Klasik) menjadi aplikasi Android.

## Fitur
- Ikon dan splash zamrud-emas
- Seluruh situs (dashboard, kitab, Tanya Kitab, terjemahan) terbuka di dalam aplikasi
- Pilih file kitab untuk fitur "Indeks kitab" (Pengaturan)
- Tema, bahasa, dan ukuran huruf tersimpan di aplikasi
- Unduhan lewat Download Manager, tombol kembali mengikuti navigasi web
- Bila tanpa internet, memakai salinan tersimpan jika ada (hanya setelah pernah dibuka online)

## Membuat APK gratis (GitHub Actions)
1. Buat repository baru, misalnya `kitab-klasik-android`.
2. Unggah **isi** folder ini (bukan folder ZIP-nya) ke repository.
3. Tab **Actions** → **Build APK** → **Run workflow**.
4. Setelah hijau, unduh artifact `kitab-klasik-debug-apk`, ekstrak, lalu pasang `app-debug.apk`.

## Mengganti alamat situs
Ubah `START_URL` di `app/src/main/java/dev/vaozee/kitab/MainActivity.kt`.

## Catatan
- Aplikasi ini pembungkus WebView: konten dimuat dari internet. Terjemahan juga perlu internet.
- APK debug untuk pemakaian pribadi. Untuk Play Store diperlukan signing release.
- Nama paket: `dev.vaozee.kitab`.
