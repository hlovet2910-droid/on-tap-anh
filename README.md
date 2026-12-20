# Ôn tập — kho ảnh bài giảng theo môn (PWA + APK Android)

Web app lưu ảnh bài giảng theo từng môn, ghi chú từng ảnh, xuất cả môn thành 1 file PDF để đưa AI tóm tắt. Dữ liệu nằm hoàn toàn trên máy (IndexedDB), không server, không tài khoản.

- **Dùng ngay (PWA):** https://hlovet2910-droid.github.io/on-tap-anh/
- **APK Android (mới nhất v1.6):** https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.6/OnTap-v1.6.apk
- **Nhật ký tiến độ / quyết định kỹ thuật:** [Note.md](Note.md)

## Tính năng

- Tạo / đổi tên / xóa **môn học**, mỗi môn là một thư mục ảnh riêng.
- **＋ Ảnh**: chọn nhiều ảnh từ thư viện. **📷**: chụp ảnh trực tiếp bằng camera (trong APK mở thẳng app camera của máy).
- Ảnh tự thu nhỏ cạnh dài **1600px** và tạo **thumbnail 360px** cho lưới → nhẹ máy, cuộn mượt; lưu nhiều ảnh song song tối đa 3 ảnh.
- **Ghi chú** cho từng ảnh, tự động lưu.
- **⤓ PDF**: xuất toàn bộ ảnh của một môn thành **1 file PDF** (mỗi ảnh 1 trang, kèm ghi chú) để đưa ChatGPT/Gemini đọc một lần. Trong APK bấm *Lưu về máy* → `Downloads/OnTap-<môn>-<ngày>-<N>anh.pdf`.
- Offline (service worker); APK vẫn tải web mới nhất nên sửa web không cần cài lại APK.

## Cấu trúc

```
index.html            Toàn bộ web app (UI, IndexedDB, PDF export) — không framework, không build
sw.js                 Service worker (cache vN, network-first cho trang)
manifest.webmanifest  Manifest PWA
icon-192.png / 512    Icon
android/
  AndroidManifest.xml
  build.ps1           Build APK không Gradle (aapt2 → javac → d8 → apksigner)
  src/.../MainActivity.java   WebView + bridge AndroidSave (lưu PDF, camera, phiên bản APK)
  src/.../PhotoProvider.java  ContentProvider cho ảnh chụp tạm
apk/                  APK đã build (OnTap-v1.6.apk)
Note.md               Nhật ký phát triển + các quyết định + hướng dẫn cài đặt cho người dùng
```

## Build APK (Windows)

Cần Android SDK (`platforms;android-35`, `build-tools;35.0.0`) và keystore ký ở `C:\Users\ASUS\android-keys\ontap.keystore` (không nằm trong repo).

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 7 -VersionName 1.6
```

Ký cùng keystore để cài đè giữ nguyên dữ liệu; đổi keystore thì phải gỡ app (mất ảnh trong app).

## Lưu ý

- Dữ liệu chỉ nằm trong app/trình duyệt: **gỡ app hoặc xóa dữ liệu ứng dụng là mất ảnh** (chưa có tính năng sao lưu).
- Dữ liệu của APK (WebView) và bản Chrome PWA tách riêng nhau — chỉ nên dùng một trong hai để up ảnh.
- Cần mạng ở lần mở đầu để tải web; sau đó chạy offline.
