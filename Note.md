# Note tiến độ — App lưu ảnh ôn tập theo môn

> Cập nhật lần cuối: 2026-12-20
> Thư mục dự án: `C:\Users\ASUS\Downloads\App lưu nội dung học\`

## Mục tiêu
Web lưu ảnh tài liệu theo từng môn học (mỗi môn = 1 thư mục riêng), xem lại để ôn thi.
Chạy trên **Android** dưới dạng **PWA** (cài vào màn hình chính, chạy offline như app).
Sau này: đưa ảnh cho AI đọc để tổng hợp nội dung ôn cuối kì (chưa làm).

## Quyết định kỹ thuật
- **PWA thuần, không framework, không build step**: 1 file `index.html` chứa HTML+CSS+JS, + `manifest.webmanifest`, `sw.js`, 2 icon PNG.
- **Dữ liệu lưu hoàn toàn trong máy** bằng IndexedDB (DB `kho-anh-on-tap`, 2 store: `subjects` {id,name,createdAt}, `images` {id,subjectId,blob,name,note,createdAt}). Không server, không tài khoản, ảnh không rời khỏi máy.
- Ảnh giữ nguyên file gốc (không nén) để sau này AI đọc chữ rõ.
- Điều hướng bằng hash: `#s/<id>` = màn hình 1 môn; hash rỗng = trang chủ.
- Offline: service worker cache-first. **Khi sửa `index.html` phải tăng `V` trong `sw.js`** để điện thoại nhận bản mới.

## Đã làm
- [x] Khảo sát thư mục, xác nhận `Note.md` trống, Node v24.19.0 có sẵn.
- [x] Chốt yêu cầu với user: PWA (không APK), v1 chỉ lưu + xem + ghi chú, AI để sau.
- [x] Viết `index.html`: 
  - Trang chủ: danh sách môn (thumbnail ảnh mới nhất, số ảnh), nút "＋ Môn mới", nút ✏️ đổi tên, 🗑 xóa môn (xóa luôn ảnh trong môn, có confirm).
  - Trong môn: lưới 3 cột ảnh, nút "←" về trang chủ, nút "＋ Ảnh" tải nhiều ảnh cùng lúc (có màn hình chờ tiến độ).
  - Xem ảnh toàn màn hình: ‹ › chuyển ảnh, ghi chú tự lưu sau 400ms, Tải xuống, Chia sẻ (Web Share nếu máy hỗ trợ), Xóa ảnh.
  - Xin quyền lưu trữ bền (`navigator.storage.persist()`).
- [x] Viết `manifest.webmanifest` (standalone, theme `#4f46e5`, icon 192/512 any + maskable).
- [x] Viết `sw.js` cache-first, xóa cache cũ khi đổi version.
- [x] Tạo `icon-192.png`, `icon-512.png` (nền tím, hình cuốn sách) bằng PowerShell System.Drawing.

- [x] Chạy thử local: `python -m http.server 8080 --bind 127.0.0.1` → 200 OK.
- [x] Test tự động bằng Chrome headless 159 (profile tạm `%TEMP%\opencode\pwa-test-profile`, cổng CDP 9222, script `%TEMP%\pwa-test\flow.py` + `run.mjs`) — **tất cả PASS**:
  - Trang chủ rỗng hiện đúng hướng dẫn; tạo môn "Giai tich 2" → vào đúng `#s/<id>`.
  - Up 3 ảnh PNG 900×1200 → lưới 3 ảnh, thumbnail load đủ (`naturalWidth=900`), hết màn hình chờ.
  - Mở viewer: ảnh hiển thị, tên "1/3 · bai-3.png"; ghi chú tự lưu vào IndexedDB sau ~1s (kiểm tra trực tiếp DB: `bai-3.png: "On dao ham, tich phan tung phan"`).
  - ‹ › chuyển ảnh đúng, quay lại ảnh cũ vẫn còn ghi chú.
  - Reload trang: vẫn ở trong môn, còn đủ 3 ảnh (IndexedDB bền).
  - Đóng Chrome, mở lại cùng profile: dữ liệu vẫn còn (bền qua restart).
  - Nút ← về trang chủ: hiện "Giai tich 2 / 3 ảnh / ✏️ 🗑", thumbnail bìa là ảnh mới nhất.
  - Xóa 1 ảnh trong viewer → tự nhảy sang ảnh kế (1/2), lưới còn 2 ảnh; về home báo "2 ảnh".
  - Xóa môn → về trạng thái rỗng ban đầu.
  - `window.__errs` rỗng (không lỗi JS), service worker đăng ký 1 bản, manifest trả 200 `application/manifest+json`.
  - Đã chụp 3 ảnh màn hình (home / lưới ảnh / viewer) xem bằng mắt: bố cục mobile ổn.
- [x] Cập nhật Note.md sau từng bước theo yêu cầu user.

- [x] Deploy **GitHub Pages** (repo public `hlovet2910-droid/on-tap-anh`, nhánh `main`, thư mục gốc `/`):
  - Link chạy thật: **https://hlovet2910-droid.github.io/on-tap-anh/**
  - Kiểm tra live: `/`, `manifest.webmanifest`, `sw.js`, `icon-192.png`, `icon-512.png` đều 200; mở bằng Chrome headless: title đúng, service worker active tại `.../on-tap-anh/sw.js`, manifest 0 lỗi, `Page.getInstallabilityErrors` = `[]` (cài PWA được).
  - Đã dọn: tắt Chrome test (cổng 9222), tắt python http.server (8080), xóa profile test tạm.
- [x] Viết hướng dẫn cài lên Android (bên dưới).

## Đang làm — TỐI ƯU (2026-12-20, tiếp 8): song song theo RAM/kích thước ảnh, tối đa 3 (web v9)
User: "nhanh hơn thật nhưng cho thêm xử lý đi thay vì 2 tại sao ko phải nhiều hơn".
### Đo thực tế (PC 12 core/16GB, 16 ảnh 4000×3000 ~5MB)
- step1 2.57s · step2 2.04s · step3 **1.74s** · step4 1.65s · step6 1.55s → hiệu năng tắt dần sau 3–4.
- RAM giải mã ≈ 10× kích thước JPEG (5MB → ~50MB/ảnh; 19MB → ~190MB/ảnh). Nhiều hơn nữa dễ OOM WebView trên điện thoại.
### Chọn
- Song song **tối đa 3**, tự tính: `estMB = max(24, avgBytes/1e5)`; `budgetMB = deviceMemory >= 6 ? 240 : 170`; `step = clamp(floor(budget/estMB), 1, 3)`.
  - Ảnh ~5MB, RAM ≥6GB → 3; RAM 4GB → 3 (170/50=3); ảnh ~8MB → 3 (≥6GB) / 2 (4GB); ảnh 19MB → 1; ảnh nhỏ (≤2.4MB) → 3.
- `WEB_V='v9'`, `sw.js` V='v9'. APK giữ v1.6.
### Các bước (XONG)
- [x] Cập nhật Note.
- [x] Sửa `saveFiles()`: `step = clamp(floor(budget / max(24, avg/1e5)), 1, 3)`, `budget = deviceMemory >= 6 ? 240 : 170`; bump `WEB_V='v9'`, `sw.js` v9.
- [x] Test headless (`%TEMP%\pwa-test\v9-test.mjs`) — PASS: footer "Web v9"; công thức: 5MB→3, 8MB→3 (RAM ≥6GB), 19MB→1, ảnh nhỏ→3; 16 ảnh ~5MB: **2.0s**, đủ 16 record, tất cả có thumb, max 259KB; lưới 16 ảnh thumb 360px; ảnh 19MB → 1600px/793KB + thumb; không banner lỗi.
- [x] Commit + push; Pages build xong; live `WEB_V = 'v9'`, `navigator.deviceMemory`, `sw.js` v9.
- [x] User xác nhận (2026-12-20): **"ok mọi thứ ngon rồi"** — camera, lưu song song, resize/thumb đều chạy trên OPPO Reno4 với web v9 + APK v1.6.
- [x] **CHỐT (2026-12-20): user dừng ở đây — "khỏi đi v9 quá đủ dùng với ý tưởng của t rồi".** Không làm thêm tính năng (backup, dọn ảnh cũ, zoom, tải ảnh trong APK...) trừ khi user mở lời lại. Bản chạy ổn định cuối cùng: **web v9 + APK v1.6** (hash cert `f906...3309`).
- [x] (2026-12-20) Hoàn thiện repo cá nhân: thêm `README.md` (giới thiệu, tính năng, cấu trúc, lệnh build), đặt homepage repo = https://hlovet2910-droid.github.io/on-tap-anh/, description + topics (`pwa`, `android`, `indexeddb`, `pdf-export`). Repo đã ở trạng thái public dưới tài khoản `hlovet2910-droid`.

## ĐÃ XONG (2026-12-20, tiếp 7): lưu 16 ảnh bị chậm (web v8)
User: "lưu 16 tấm ảnh và nó đang lưu khá lâu".
### Đo thực tế (headless Chrome, PC; 16 ảnh JPEG 4000×3000 ~4.96MB/tấm)
- Mỗi ảnh: decode `createImageBitmap` ~65ms, vẽ+nén JPEG 1600px ~90–150ms, thumb 360px ~5ms.
- `saveFiles` tuần tự 16 ảnh: **3.3s** (~208ms/ảnh trên PC). Trên OPPO Reno4 chậm 2–4× → **~10–20s** là bình thường, không phải treo.
- Chạy song song 2 ảnh: **2.4s** (~150ms/ảnh) → nhanh ~28%.
- Chi phí ẩn trên máy thật: WebView phải đọc đủ 16×5MB = 80MB qua SAF (content://) trước khi xử lý — phần này không song song hoá được.
### Thay đổi (v8)
- `saveFiles()`: xử lý **song song 2 ảnh** (`Promise.all` theo cặp) rồi ghi IndexedDB tuần tự; nếu có ảnh >8MB thì về tuần tự (giữ RAM an toàn cho ảnh 48MP).
- `WEB_V='v8'`, `sw.js` V='v8'. Không đổi APK.
### Các bước (XONG)
- [x] Cập nhật Note.
- [x] Sửa `saveFiles()`: `step = files.some(f => f.size > 8e6) ? 1 : 2`; `prep(f)` tách riêng; mỗi lượt `Promise.all` 2 ảnh rồi ghi IndexedDB tuần tự; bump `WEB_V='v8'`, `sw.js` v8.
- [x] Test headless (`%TEMP%\pwa-test\v8-test.mjs`) — 16 ảnh 4000×3000 ~5MB: **2.48s** (tuần tự trước đó 3.33s, nhanh ~26%), đủ 16 record, tất cả có thumb, không ảnh nào >600KB, lưới nạp ảnh 360px; ảnh 19MB (5000×4000) vẫn lưu đúng 1600px 793KB + thumb 360px.
- [x] Commit + push; Pages build xong; live có `WEB_V = 'v8'`, `const step = files.some`, `sw.js` v8.

## ĐÃ XONG (2026-12-20, tiếp 6): giới hạn kích thước ảnh + thumbnail cho lưới
User: ảnh OPPO 3–8MB/tấm, 200–300 tấm sẽ nặng RAM và lưới cuộn khựng; cần resize cạnh dài 1600–2000px khi lưu và tách thumbnail cho lưới.
### Thiết kế chốt (web v7)
- `downscale(file)`: `createImageBitmap(file, {imageOrientation:'from-image'})` (tự xoay theo EXIF) → nếu cạnh dài ≤1600 thì **giữ nguyên file gốc** (không nén lại — ảnh chụp từ app đã resize sẵn) → nếu lớn hơn thì canvas cạnh dài 1600 + `toBlob('image/jpeg', 0.85)`; luôn tạo thêm `thumb` cạnh dài 360.
- Record IndexedDB thêm field `thumb`. `saveFiles()` lưu `{blob, thumb}`; decode lỗi → dùng file gốc, không thumb.
- `renderGrid()` dùng `im.thumb || im.blob` → lưới chỉ nạp ảnh 360px; viewer và PDF vẫn dùng `im.blob` (1600px, khớp giới hạn PDF).
- Ảnh cũ (chưa có `thumb`) fallback `blob` — không cần migrate.
- `WEB_V='v7'`, `sw.js` V='v7'. APK giữ v1.6 (không đổi native).
### Các bước (XONG)
- [x] Cập nhật Note.
- [x] Sửa `index.html`: `downscale()` (MAX_SIDE 1600, THUMB_SIDE 360, `createImageBitmap` + `imageOrientation:'from-image'`, giữ nguyên file nếu ≤1600), `saveFiles()` lưu `{blob, thumb}`, `renderGrid()` dùng `im.thumb || im.blob`, `img.decoding='async'`, `WEB_V='v7'`; `sw.js` v7.
- [x] Test headless (`%TEMP%\pwa-test\v7-test.mjs`) — PASS: footer "Web v7"; ảnh 3000×2000 PNG 136KB → JPEG 1600×1067 **16KB** + thumb 360×240 2KB; lưới nạp ảnh 360px; viewer mở ảnh 1600px; ảnh 900px giữ **nguyên bytes gốc** (không nén lại) vẫn có thumb; không banner lỗi.
- [x] Commit + push; Pages build xong; live có `WEB_V = 'v7'`, `MAX_SIDE = 1600`, `im.thumb || im.blob`, `sw.js` v7.
- [ ] User: mở app 2 lần (hoặc bấm "Tải bản mới") đến khi footer ghi **"Web v7 · APK 1.6"**. Ảnh cũ vẫn xem được (fallback blob); ảnh mới thêm sẽ nhẹ hơn nhiều.

## ĐÃ XONG (2026-12-20, tiếp 5): APK v1.6 — <queries> + PhotoProvider.query()
Theo review: Android 11+ giới hạn package visibility (thiếu `<queries>` cho `ACTION_IMAGE_CAPTURE`) và `PhotoProvider.query()` trả `null` khiến vài app camera hỏi tên/dung lượng rồi crash im lặng.
### Đã sửa
- Manifest: thêm `<queries>` cho `android.media.action.IMAGE_CAPTURE` và `GET_CONTENT image/*`; versionCode 7 / 1.6.
- `PhotoProvider.query()`: trả `MatrixCursor` với `OpenableColumns.DISPLAY_NAME` + `SIZE` (thay vì `null`).
- `APP_VER="1.6"` (footer hiện "APK 1.6").
### Đã xác nhận trên máy thật (2026-12-20)
User (OPPO Reno4, APK): **"ngon chạy đc rồi"** → 📷 mở camera, chụp ảnh vào môn OK với **APK v1.6 + web v6**. Thủ phạm thật: thiếu `<queries>` + `PhotoProvider.query()` trả `null` (+ `MODE_TRUNCATE` ở v1.3/v1.4), cộng việc trước đó máy còn APK cũ nên chỉ rơi về thư viện.
### Còn lại (chưa làm)
- Backup/restore dữ liệu (rủi ro mất ảnh — ưu tiên cao nhất).
- Nén ảnh chọn từ thư viện (ảnh gốc 4–10MB/tấm).
- Nút "Tải xuống" từng ảnh (`#vdl`) trong APK (hiện chỉ chạy trên Chrome).

## ĐÃ XONG (2026-12-20, tiếp 4): APK v1.5 — sửa theo review
Review chỉ ra 3 lỗi thật trong luồng camera:
1. **`PhotoProvider.openFile` bỏ qua `mode`** → luôn `MODE_TRUNCATE`, nên ai mở URI để **đọc** cũng làm file về 0 byte → `f.length() > 0` fail âm thầm. Đã sửa: `mode.startsWith("r")` → `MODE_READ_ONLY`, còn lại mới truncate.
2. **`camUri` mất khi hệ thống dọn RAM** (ColorOS hay kill app khi mở camera) → đã lưu vào `onSaveInstanceState` (`out.putString("camUri", ...)`) và khôi phục trong `onCreate`.
3. **Nuốt lỗi im lặng** → thêm `Toast` nêu đúng bước: không mở được camera, camera ghi file rỗng, lỗi xử lý ảnh.
Thêm: **xoay theo EXIF** (`android.media.ExifInterface`, 90/180/270) trước khi nén → ảnh chụp dọc không còn nằm ngang; thu nhỏ đúng 1600px (sample + scale) trước khi base64.
- APK v1.5: versionCode 6, `APP_VER="1.5"`; web giữ nguyên v6 (không đổi gì phía web).
### Các bước
- [x] Sửa `PhotoProvider.openFile` (mode), `MainActivity` (EXIF + scale + Toast + camUri trong savedInstanceState), manifest versionCode 6 / 1.5.
- [x] Build `apk/OnTap-v1.5.apk` **25,384 bytes** — verify v2+v3 OK, cùng cert, badging versionCode 6/1.5, dex có `ExifInterface` + `Toast` + `camUri`.
- [x] Release **`apk-v1.5`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.5/OnTap-v1.5.apk — 200, hash trùng; đã commit + push.
- [ ] (Đề xuất tiếp, chưa làm) Backup/restore dữ liệu; nén ảnh thư viện khi lưu; nút "Tải xuống" từng ảnh trong APK.

## ĐÃ XONG (2026-12-20, tiếp 3): "ấn nút camera vẫn chỉ chọn ảnh" (OPPO Reno4, APK)
User: bấm 📷 vẫn ra trình chọn ảnh dù đã thấy "Web v5".
### Nguyên nhân
1. **Nghi số 1: máy chưa cài APK v1.3.** APK tải web live nên footer luôn ghi "Web v5" dù APK vẫn là v1.2 → nhìn tưởng đã cập nhật. Code camera nằm ở native (v1.3), web không tự thêm được.
2. Nghi số 2: WebView ColorOS trả `FileChooserParams.isCaptureEnabled() == false` với `capture="environment"` → rơi vào nhánh mở thư viện.
### Cách sửa (không phụ thuộc `capture` nữa)
- Nút 📷 gọi thẳng cầu nối native: `AndroidSave.openCamera()` (nếu có) → `startCamera()` → `ACTION_IMAGE_CAPTURE` + `PhotoProvider` (content://) → `onActivityResult` đọc file tạm, **thu nhỏ ≤1600px**, nén JPEG 88, base64 → `window.__onCam(b64)` → web dựng `File` rồi `saveFiles()` như ảnh thường. Không có bridge (browser/APK cũ) thì fallback `#pickCam.click()`.
- Footer hiện **phiên bản APK**: `AndroidSave.appVer()` → "Web v6 · APK 1.4 · Tải bản mới" (APK cũ không có hàm → chỉ hiện "Web v6") → phân biệt được ngay lỗi do chưa cài APK.
- Giữ nhánh `isCaptureEnabled()` làm dự phòng; nó cũng dùng chung `startCamera()`.
- APK v1.4: versionCode 5; web v6; sw v6.
### Các bước
- [x] Sửa `MainActivity.java`: `APP_VER="1.4"`, `startCamera()`, `sendPhotoToJs(File)` (BitmapFactory inSampleSize + Base64.NO_WRAP, xóa file tạm), `onActivityResult` REQ_CAPTURE chia 2 nhánh (input file ↔ bridge), Bridge thêm `appVer()` + `openCamera()` (runOnUiThread).
- [x] `index.html`: `WEB_V='v6'`, `APK_V` + footer, `window.__onCam`, `hasNativeCam()`, nút 📷 ưu tiên bridge.
- [x] `sw.js` V='v6'; manifest versionCode 5 / 1.4.
- [x] Build `apk/OnTap-v1.4.apk` **25,383 bytes** — verify v2+v3 OK, cùng cert, badging versionCode 5/1.4, dex có `openCamera`/`appVer`/`__onCam`/`sendPhotoToJs`/`IMAGE_CAPTURE`.
- [x] Test web headless (`%TEMP%\pwa-test\v6-test.mjs`) — PASS: footer "Web v6"; có `#camBtn` + `window.__onCam`; giả lập native gửi base64 → ảnh vào lưới, mở viewer được; `__onCam(null)` không lỗi; không banner lỗi.
- [x] Release **`apk-v1.4`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk — 200, 25,383 bytes, hash trùng.
- [x] Commit + push; Pages build xong; live có `WEB_V = 'v6'`, `AndroidSave.openCamera`, `AndroidSave.appVer`, `sw.js` v6.
- [ ] User test: cài APK v1.4 → footer phải ghi **"Web v6 · APK 1.4"** → vào môn → 📷 mở camera.
### Nhắc user
Cài **APK v1.4** (link release), mở app → footer phải ghi **"Web v6 · APK 1.4"**. Nếu chỉ ghi "Web v6" → APK chưa lên bản mới.


User: "thêm tính năng chụp luôn chứ không phải mỗi tải ảnh nữa".
### Thiết kế chốt
- Web (`index.html`): thêm `<input type="file" id="pickCam" accept="image/*" capture="environment" hidden>` + nút **📷** trên header màn hình môn (cạnh nút ＋ Ảnh). Tách hàm `saveFiles(files)` dùng chung cho cả 2 input (thư viện + camera). `WEB_V` → **v5**, `sw.js` V → **v5**. CSS: thu nhỏ nút header khi màn hẹp (`@media max-width:400px`) để đủ chỗ.
- Trên Chrome/PWA: `capture` mở thẳng camera của máy (Android Chrome) — không cần code native.
- APK (`MainActivity`): `onShowFileChooser` kiểm `params.isCaptureEnabled()` → nếu true mở `MediaStore.ACTION_IMAGE_CAPTURE` ghi vào file tạm trong `cacheDir/photos` qua **ContentProvider tự viết** (không dùng AndroidX FileProvider vì build raw không có AAR): thêm `PhotoProvider extends ContentProvider` (authority `com.hlovet.ontap.photo`, `openFile` map `cacheDir/photos/<name>`, `grantUriPermissions=true`, `exported=false`), intent thêm `FLAG_GRANT_WRITE_URI_PERMISSION|READ` + `EXTRA_OUTPUT`. `onActivityResult` mã 1002: OK → trả `[camUri]`, hủy → trả `null` (tránh treo callback). Xóa ảnh tạm cũ trong `cacheDir/photos` lúc `onCreate`.
- Không khai báo quyền `CAMERA` (dùng app camera hệ thống qua ACTION_IMAGE_CAPTURE) → không phải xin quyền runtime.
- Manifest: versionCode 4 / versionName 1.3. Release `apk-v1.3`.
### Các bước (XONG HẾT)
- [x] Cập nhật Note.
- [x] Sửa index.html: `#pickCam` (`accept="image/*" capture="environment"`), nút 📷 (`#camBtn`), hàm `saveFiles(files)` + `onPick(input)` dùng chung cho 2 input, `WEB_V='v5'`, CSS `@media (max-width:400px)` thu nhỏ nút header, text hướng dẫn môn rỗng có 📷.
- [x] `sw.js` V='v5'.
- [x] Test web headless (`%TEMP%\pwa-test\cam-test.mjs`) — PASS: footer "Web v5"; `#camBtn` ẩn ở trang chủ, hiện trong môn; header môn = `← | ＋ Ảnh | 📷`; giả lập ảnh từ `#pickCam` → lưới 1 ảnh, input được clear; thêm 2 ảnh qua `#pick` → lưới 3 ảnh; không banner lỗi; ảnh chụp header vừa đủ 420px (media query ăn).
- [x] APK: thêm `android/src/com/hlovet/ontap/PhotoProvider.java` (ContentProvider tự viết, authority `com.hlovet.ontap.photo`, ghi vào `cacheDir/photos`, `grantUriPermissions`); `MainActivity`: `REQ_CAPTURE=1002`, field `camUri`, nhánh `params.isCaptureEnabled()` → `ACTION_IMAGE_CAPTURE` + `EXTRA_OUTPUT` + grant flags, `onActivityResult` trả `[camUri]` nếu OK và file > 0 byte, dọn ảnh tạm > 1 ngày trong `onCreate`; manifest thêm `<provider>` + versionCode 4/1.3; `build.ps1` đổi javac sang glob toàn bộ `src/**/*.java` (trước hardcode chỉ MainActivity).
- [x] Build `apk/OnTap-v1.3.apk` **25,383 bytes** — verify v2+v3 OK, cùng cert, badging versionCode 4/1.3, manifest có provider `com.hlovet.ontap.photo` + `grantUriPermissions=true`, dex có `android.media.action.IMAGE_CAPTURE` + `PhotoProvider`.
- [x] Release **`apk-v1.3`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk — 200, tải về 25,383 bytes, hash trùng.
- [x] Commit + push (web v5 + android v1.3 + Note); Pages build xong; live đã có `WEB_V = 'v5'`, `pickCam`, `sw.js` v5.
- [ ] User test trên OPPO Reno4: cài đè APK v1.3 → mở app (2 lần nếu cần, thấy "Web v5" ở cuối trang chủ) → vào môn → **📷** → camera mở → chụp → ảnh tự vào môn. Nếu camera mở mà chụp xong không có ảnh → xin ảnh chụp màn hình.

### Hướng dẫn user (bản ngắn)
1. Tải **APK v1.3**: `https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk` → cài đè (dữ liệu còn nguyên).
2. Mở app khi có mạng → cuối trang chủ thấy **"Web v5"** là đã có nút 📷.
3. Vào môn → bấm **📷** để chụp bài giảng, hoặc **＋ Ảnh** để chọn nhiều ảnh trong thư viện.

## ĐÃ XONG (2026-12-20): BUG "thêm môn mới được rồi nhưng thêm ảnh vẫn không được" (OPPO Reno4, APK) — APK v1.2
### Nguyên nhân
- Web v4 đã tới máy (dialog chạy). Nút "＋ Ảnh" gọi `input[type=file].click()` → **Android WebView không mở trình chọn file nếu không có `WebChromeClient.onShowFileChooser`** (mặc định không làm gì → bấm không có phản ứng). Cùng họ với lỗi prompt/confirm trước đó. Bản Chrome PWA không bị.
### Cách sửa — chỉ sửa APK (web giữ nguyên, không cần đổi sw)
- `MainActivity.java`: thêm `WebChromeClient` override `onShowFileChooser`: lưu `ValueCallback<Uri[]>`, mở `Intent.ACTION_GET_CONTENT` + `CATEGORY_OPENABLE` + type `image/*` + `EXTRA_ALLOW_MULTIPLE=true` qua `Intent.createChooser(..., "Chọn ảnh")`, `startActivityForResult(..., 1001)`; trả `true`. Nếu đang có callback cũ thì trả `null` cho cái cũ trước.
- Override `onActivityResult`: requestCode 1001 → lấy `clipData` (nhiều ảnh) hoặc `data.getData()` (1 ảnh) → `fileCallback.onReceiveValue(uris)` → set callback = null.
- Manifest: versionCode 3, versionName 1.2. Build `OnTap-v1.2.apk`, verify, release `apk-v1.2`, kiểm link 200.
- Không thêm chụp ảnh trực tiếp bằng camera (cần FileProvider + quyền, phức tạp) — ghi vào "Sẽ làm"; nhiều máy cho chọn Camera trong trình chọn ảnh.
### Các bước
- [x] Cập nhật Note.
- [x] Sửa `MainActivity.java`: thêm `REQ_PICK_IMAGES = 1001`, field `ValueCallback<Uri[]> fileCallback`, `web.setWebChromeClient(new WebChromeClient() { onShowFileChooser(...) })` → `ACTION_GET_CONTENT` + `CATEGORY_OPENABLE` + `image/*` + `EXTRA_ALLOW_MULTIPLE=true` + `Intent.createChooser(..., "Chọn ảnh")`; `onActivityResult` lấy `clipData` (nhiều ảnh) hoặc `data.getData()` (1 ảnh) → `fileCallback.onReceiveValue(uris)`. Hủy chọn → `uris = null` (không treo callback).
- [x] Manifest: versionCode **3** / versionName **1.2**. Build `apk/OnTap-v1.2.apk` **25,384 bytes** — `apksigner verify -v` OK (v2+v3, cùng cert `f906...3309`), badging đúng `com.hlovet.ontap` 3/1.2; `classes.dex` có `onShowFileChooser`, `android.intent.action.GET_CONTENT`, `AndroidSave`, `onActivityResult`.
- [x] Release **`apk-v1.2`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.2/OnTap-v1.2.apk — kiểm 200, tải về 25,384 bytes, SHA-256 trùng file local.
- [x] Commit + push (`android/` + Note). Web KHÔNG đổi (vẫn v4), không cần đợi Pages.
- [ ] User test trên OPPO Reno4: cài đè APK v1.2 (link trên) → mở app → vào môn → **＋ Ảnh** → trình chọn ảnh hệ thống hiện ra → chọn nhiều ảnh → OK → lưới ảnh hiện. Nếu trình chọn ảnh mở ra mà chọn xong không thấy ảnh → xin ảnh chụp / thông tin máy.

## ĐÃ XONG (2026-12-20): BUG "vẫn chưa được" — web v4 network-first + phien ban + banner loi (user xác nhận: thêm môn mới chạy được rồi)
### Phân tích
- Web v3 đã live (kiểm bằng curl). Máy user vẫn chạy code cũ (v2: còn `prompt()` → WebView bỏ qua). Lý do nhiều khả năng nhất: **service worker cũ (v2) cache-first trả `index.html` cũ**; thêm nữa khi SW v3 cài, `cache.addAll` fetch theo HTTP cache mặc định → GitHub Pages `max-age=600` → có thể cache lại đúng bản HTML cũ vào cache v3 → kẹt vĩnh viễn vì sw.js không đổi nữa. (Test desktop trước đó dùng profile mới nên không gặp.)
- WebView OPPO Reno4 (Android 10/11, WebView Chromium mới) chắc chắn hỗ trợ `<dialog>`, không phải lỗi cú pháp JS (vì vẫn thấy nút "＋ Môn mới").
### Cách sửa (web v4 — KHÔNG cần cài lại APK)
- `sw.js` **v4**: chiến lược **network-first cho request `mode === 'navigate'`** (online luôn lấy HTML mới, offline fallback `caches.match('./index.html')`), cache-first cho file tĩnh; `install` dùng `new Request(u, { cache: 'reload' })` để bỏ qua HTTP cache; vẫn `skipWaiting` + `clients.claim` + xóa cache cũ.
- `index.html`: thêm hằng `WEB_V = 'v4'`; **footer trang chủ** hiện `Web v4 · Tải bản mới` (link "Tải bản mới" = xóa hết cache + unregister SW + reload → ép lấy bản mới khi có mạng). Thêm **auto-reload 1 lần** khi SW mới chiếm quyền (`controllerchange`, chặn bằng `sessionStorage`).
- Thêm **banner lỗi đỏ** đầu trang: script nhỏ trong `<head>` bắt `error` + `unhandledrejection` → hiện `LỖI: ...` (#errbar) để user chụp gửi nếu còn lỗi.
- Hướng dẫn user: mở app **có mạng** → vuốt tắt hẳn app → mở lại (2 lần mở) → trang chủ phải thấy dòng **"Web v4"** ở cuối; nếu thấy thì bấm ＋ Môn mới; nếu không thấy hoặc có banner đỏ → gửi ảnh chụp màn hình.
### Các bước
- [x] Cập nhật Note.
- [x] Sửa sw.js **v4** (network-first cho navigate + `cache: 'reload'` khi install + fallback cache khi offline).
- [x] Sửa index.html: `WEB_V = 'v4'`, `addFooter()` (footer trang chủ "Web v4 · Tải bản mới", link xóa cache + unregister SW + reload), auto-reload 1 lần khi `controllerchange` (chặn bằng `sessionStorage.sw_reloaded`), banner lỗi `#errbar` (script nhỏ trong `<head>` bắt `error` + `unhandledrejection`), CSS `.ver`, `#errbar`.
- [x] Test local headless (profile mới, `%TEMP%\pwa-test\v4-test.mjs`) — PASS:
  - Footer "Web v4 · Tải bản mới"; tự reload 1 lần khi SW mới chiếm quyền (`sw_reloaded=1`), không lặp; không có banner lỗi.
  - ＋ Môn mới → dialog mở → nhập "Vật lý đại cương" → Lưu → tạo môn, vào đúng môn; back về home còn 1 môn.
  - **Offline** (Network.emulateNetworkConditions offline) → reload vẫn load đủ trang chủ + 1 môn + footer từ cache.
  - Online lại → reload bình thường; bấm "Tải bản mới" → xóa cache, unregister, reload, SW cài lại (cache 'v4'), dữ liệu còn nguyên.
- [x] Commit + push web v4, đợi Pages build, kiểm live (`Web v4`, `navigate`, `cache: 'reload'`).
- [ ] User test trên OPPO Reno4: mở app CÓ MẠNG → vuốt tắt hẳn app → mở lại → cuối trang chủ phải thấy **"Web v4"**. Nếu không thấy hoặc thấy banner đỏ → xin ảnh chụp màn hình.

## ĐÃ XONG (2026-12-20): BUG "ấn Môn mới nó không chạy được" (v3 — nhưng máy user chưa nhận được, xem mục trên)
### Nguyên nhân (đã xác định)
- Trong APK (Android WebView), `window.prompt()` / `confirm()` / `alert()` **không hoạt động** nếu không gắn `WebChromeClient` override `onJsPrompt/onJsConfirm/onJsAlert` → `prompt()` trả `null` ngay lập tức → bấm "＋ Môn mới" không có gì xảy ra. `confirm()` trả `false` → nút xóa môn / xóa ảnh cũng không chạy. (Bản Chrome PWA thì không bị vì Chrome có dialog riêng.)
### Cách sửa (web-only, không cần build lại APK)
- Bỏ hẳn `prompt/confirm/alert`, thay bằng **dialog trong trang** `<dialog id="dlg">` + 2 hàm `askText(title, value)` (nhập tên) và `askConfirm(title, msg, okLabel)` (xác nhận xóa) trả Promise, có nút Hủy/OK, Enter để OK, Esc = hủy.
- Thay 4 chỗ: thêm môn, đổi tên môn, xóa môn, xóa ảnh. `alert` lỗi PDF → `hint()` (toast).
- Tăng `V` trong `sw.js` v2 → **v3**. APK v1.0/v1.1 load URL live nên tự nhận web mới (mở app 2 lần cho SW cập nhật); không cần build APK mới.
### Các bước
- [x] Cập nhật Note.
- [x] Sửa `index.html`: CSS `#dlg` + `::backdrop`, HTML `<dialog id="dlg">` (form method=dialog; nút Hủy `type=button` gọi `dlg.close('cancel')`, nút Lưu `type=submit value="ok"`; input `enterkeyhint="done"`), JS `askText(title, value)` / `askConfirm(title, msg, okLabel)` trả Promise (chỉ chấp nhận khi `dlg.returnValue === 'ok'`, Esc → '' → coi như hủy), thay 4 chỗ: thêm môn, đổi tên môn, xóa môn, xóa ảnh; `alert` lỗi PDF → `hint()`. `grep \b(prompt|confirm|alert)\(` = 0 kết quả.
- [x] `sw.js`: `V` → **'v3'**.
- [x] Test local Chrome headless (script `%TEMP%\pwa-test\dlg-test.mjs`, profile mới) — PASS hết:
  - Bấm ＋ Môn mới → dialog mở, title "Tên môn mới", input hiện; bấm Hủy → dialog đóng, 0 môn.
  - Nhập "Giải tích 2" → Lưu → vào môn, header "Giải tích 2", dialog đóng. (Tên có dấu OK.)
  - Tên toàn khoảng trắng → không tạo môn.
  - ✏️ đổi tên → dialog "Đổi tên môn", input điền sẵn tên cũ → sửa "Giải tích 3" → Lưu → tên đổi.
  - Xóa ảnh: viewer → Xóa ảnh → dialog "Xóa ảnh?" (input ẩn) → Hủy → ảnh còn; OK → ảnh bị xóa, viewer đóng, môn rỗng.
  - Xóa môn: dialog "Xóa môn?" msg có tên môn + số ảnh → OK → về trang chủ rỗng.
  - Ảnh chụp dialog: bố cục gọn (tiêu đề, ô nhập, Hủy / Lưu).
- [x] Commit + push web v3 (`ba17b70`, không đổi APK: APK tự nhận web mới). Đợi Pages build (~2-3 phút, có lúc lâu hơn) rồi kiểm live: `askConfirm` có, không còn `prompt(`, `sw.js` V='v3' → **đã live**. Ghi chú: nếu Pages kẹt "building" lâu, gọi `gh api -X POST repos/hlovet2910-droid/on-tap-anh/pages/builds` để rebuild.
- Lưu ý cho user: trên APK, sau khi web v3 lên Pages cần **mở app khi có mạng 2 lần** (lần 1 tải SW v3, lần 2 dùng index.html mới) hoặc vuốt tắt app rồi mở lại.

## ĐÃ XONG (2026-12-20): xuất toàn bộ ảnh 1 môn thành 1 file PDF để đưa AI đọc 1 lần
User: "có tính năng tải 1 lần toàn bộ ảnh thành 1 file để AI đọc toàn bộ 1 lần chưa" → ĐÃ CÓ (v1.1).
### Thiết kế chốt
- Xuất **1 file PDF nhiều trang** (AI chat nào cũng đọc được 1 file PDF: ChatGPT, Gemini, Claude), thay vì ZIP (nhiều AI không đọc được ZIP).
- Nút **"⤓ PDF"** trong header màn hình môn (chỉ hiện khi môn có ảnh).
- Mỗi ảnh = 1 trang PDF, **xếp theo thứ tự cũ → mới** (đúng thứ tự bài giảng). Ảnh scale tối đa rộng 1600px, JPEG quality 0.9 (đủ nét cho AI đọc chữ, file gọn).
- Ảnh nào có **ghi chú** → vẽ thêm phần ghi chú (chữ đen nền trắng, font sans-serif, tự xuống dòng, 26px) nối bên dưới ảnh **trong cùng trang JPEG** (khỏi phải nhúng font Unicode vào PDF).
- Tự viết PDF writer bằng JS thuần (không thư viện): PDF 1.4, mỗi trang 3 object (Page, Contents, Image DCTDecode), xref table chuẩn, `/Filter /DCTDecode`.
- Xuất xong hiện thanh dưới cùng: **"Lưu về máy"** + **"Chia sẻ"** (nếu máy hỗ trợ Web Share) + ✕. 
  - Web/Chrome: `a.download` blob.
  - APK (WebView): `a.download` blob KHÔNG chạy → thêm **JS bridge `AndroidSave`** trong `MainActivity.java`: `begin(name)` mở MediaStore Downloads (API 29+; API 24-28 ghi vào `Android/data/com.hlovet.ontap/files/Download/`), `write(base64)` ghi chunk 192KB, `end()` đóng và trả đường dẫn.
- Tên file: `OnTap-<tên môn đã bỏ dấu/ký tự lạ>-<yyyyMMdd>-<N>anh.pdf`.
- File tên có dấu tiếng Việt cho AI đọc vẫn được nhưng bỏ dấu cho chắc.

### Các bước (TẤT CẢ XONG)
- [x] Cập nhật Note.
- [x] Sửa `index.html`: nút `⤓ PDF` trong header (id `expPdf`, chỉ hiện khi môn có ảnh), `wrapLines`, `imgToJpeg`, `buildPdf`, `pdfName`, `exportPdf` (gán `$('#expPdf').onclick`), thanh `#pdfbar` (Lưu về máy / Chia sẻ / ✕), gọi bridge `AndroidSave.begin/write/end` (chunk base64 192KB) nếu có, không có thì `a.download` blob. CSS `#pdfbar` cố định dưới cùng. Ẩn `#expPdf`/`#pdfbar` khi về trang chủ hoặc đổi môn.
- [x] `sw.js`: `V` 'v1' → **'v2'** (điện thoại nhận bản web mới).
- [x] `MainActivity.java`: thêm `web.addJavascriptInterface(new Bridge(), "AndroidSave")`; `Bridge` có `begin(name)` (API 29+: MediaStore Downloads/RELATIVE_PATH Downloads; API 24-28: `getExternalFilesDir(DIRECTORY_DOWNLOADS)`), `write(base64)`, `end()` trả đường dẫn; tên file được lọc `[^A-Za-z0-9._-]` → `_`. Manifest: versionCode 2, versionName 1.1.
- [x] Test local bằng Chrome headless mới (script `%TEMP%\pwa-test\pdf-test.mjs` + `checkpdf.py`, profile tạm mới, `Browser.setDownloadBehavior` vào `%TEMP%\pwa-test\dl`):
  - Chưa có ảnh: nút PDF ẩn. Up 3 ảnh: nút PDF hiện.
  - Ghi chú cho `bai-2`, `bai-3` → bấm `⤓ PDF` → thanh "PDF xong: 3 ảnh · 0.1 MB", busy ẩn.
  - Bấm "Lưu về máy" → tải về `OnTap-Giai-tich-2-20261220-3anh.pdf` (133,790 bytes; tên môn có dấu → bỏ dấu thành `Giai-tich-2`).
  - Kiểm PDF bằng Python thuần + pypdf: header `%PDF-1.4`, có `%%EOF`, `startxref` trỏ đúng `xref`, **12 object, 0 offset sai**, **3 trang / 3 ảnh DCTDecode**, độ dài stream khớp, JPEG kết thúc `FFD9`, MediaBox trang không ghi chú 595.28×793.71, trang có ghi chú cao hơn (845.3). pypdf đọc được 3 trang.
  - Trích JPEG từng trang ra xem bằng mắt: trang 2 là ảnh `bai-2` + dòng ghi chú "Bai 2: gioi han va lien tuc" vẽ đúng dưới ảnh, nền trắng chữ đen. Thứ tự trang đúng cũ → mới (bai-1, bai-2, bai-3). Ảnh màn hình thanh pdfbar ổn.
- [x] Build lại APK: `OnTap-v1.1.apk` **25,386 bytes** (versionCode 2 / versionName 1.1, cùng cert SHA-256 `f906...3309`), `apksigner verify -v` OK (v2+v3), `aapt2 dump badging` đúng; `classes.dex` có chuỗi `AndroidSave`. Đã tạo release **`apk-v1.1`** (link trả 200).
- [x] Commit + push web v2 + android v1.1 + Note.md.

### Cách dùng tính năng xuất PDF (cho user)
1. Mở app (APK v1.1 hoặc bản web ít nhất v2) → vào môn → bấm **`⤓ PDF`**.
2. Đợi "Đang tạo PDF i/N…" → hiện thanh **"PDF xong: N ảnh · x MB"**.
3. Bấm **Lưu về máy** → APK lưu vào `Downloads/OnTap-<mon>-<ngày>-<N>anh.pdf`; trên Chrome thì tải về thư mục Downloads. (Ở Chrome Android còn có nút **Chia sẻ** để gửi thẳng file cho app AI.)
4. Mở app AI (ChatGPT / Gemini) → đính kèm file PDF vừa lưu → yêu cầu "tóm tắt nội dung ôn thi từ các ảnh bài giảng này".
- Ghi chú từng ảnh đã gõ trong app sẽ được in kèm ngay dưới ảnh tương ứng trong PDF.
- Ảnh trong PDF: rộng tối đa 1600px, JPEG q0.9 (ướt ~40-60KB/trang ảnh chụp slide; ảnh chụp điện thoại lớn hơn nhiều, ước 200-500KB/trang) → 50 ảnh ~ 10-25MB.
- Giới hạn: ảnh rất dài (screenshot dài) sẽ thành trang PDF rất dài; chưa có tùy chọn chia nhỏ PDF theo số trang; WebView APK không có nút Chia sẻ (tự ẩn) — phải Lưu về máy rồi đính kèm tay.

## ĐÃ XONG (2026-12-20): đóng gói thêm file APK, bên trong vẫn là web — tag `apk-v1.0`
User hỏi: "có cách nào trực tiếp tải file apk nhưng bên trong vẫn là web không" → CÓ: bọc web bằng **Android WebView** (1 Activity, load thẳng URL GitHub Pages).

### Phương án chốt
- APK = 1 `MainActivity` Java mở WebView load `https://hlovet2910-droid.github.io/on-tap-anh/` (JS + DOM storage + database bật). Web ưu tiên là URL live → sửa web trên GitHub là app tự cập nhật, không cần build lại APK. Offline nhờ service worker có sẵn. Nút Back Android: `webView.canGoBack()` → `goBack()`, hết thì thoát.
- **Không dùng Gradle** (nặng, cần tải nhiều). Build raw bằng SDK tools: `aapt2` (compile/link res + manifest + android.jar) → `javac` → `d8` → đóng gói classes.dex → `zipalign` → `apksigner`.
- Ký APK bằng **keystore riêng** (không phải debug key) để sau này cài đè bản mới giữ nguyên dữ liệu. Keystore + mật khẩu để **ngoài repo** (repo public!): `C:\Users\ASUS\android-keys\` (file `ontap.keystore` + `password.txt`).
- Môi trường: JDK 21 có sẵn (`JAVA_HOME`). Chưa có Android SDK → tải cmdline-tools vào `C:\Users\ASUS\AppData\Local\Android\Sdk`, cài `platforms;android-35` + `build-tools;35.0.0`. Không có Android Studio/emulator → không test chạy thật trên máy ảo được, chỉ kiểm bằng `aapt2 dump badging` + `apksigner verify` + xem cấu trúc zip.
- Ko dùng GitHub Actions vì token `gh` thiếu scope `workflow`.
- **Dữ liệu**: WebView có kho IndexedDB RIÊNG, tách khỏi Chrome (bản PWA cài từ Chrome không thấy ảnh của APK và ngược lại). Cài đè bản APK mới (cùng keystore) giữ dữ liệu; gỡ app là mất. Nên chọn 1 trong 2 (khuyên dùng APK) để up ảnh.
- Hạn chế WebView: `navigator.share` không có (nút Chia sẻ tự ẩn), nút "Tải xuống" (blob `a.download`) không chạy nếu không thêm DownloadListener → để sau, ghi nhận.
- Phát hành: đưa APK lên GitHub **Release** của repo `on-tap-anh` (tag `v1-apk`) để có link tải trực tiếp; đồng thời giữ file trong thư mục dự án (vd `apk/OnTap-v1.apk`, gitignore hay không tùy dung lượng — APK nhỏ thì để luôn cũng được; nếu commit APK thì mỗi lần build lại phải tăng version).

### Các bước
- [x] Cập nhật Note.md.
- [x] Cài Android SDK vào `C:\Users\ASUS\AppData\Local\Android\Sdk`: cmdline-tools latest (143MB, từ `dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip`), chấp nhận license, cài `platforms;android-35` + `build-tools;35.0.0` (có `aapt2.exe`, `d8.bat`, `zipalign.exe`, `apksigner.bat`, `lib/d8.jar`, `lib/apksigner.jar`, `platforms/android-35/android.jar`). JDK 21 sẵn có ở `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot`.
- [x] Tạo project raw trong `android/`: `AndroidManifest.xml` (package `com.hlovet.ontap`, versionCode 1 / versionName 1.0, minSdk 24, targetSdk 34 — cố ý không lên 35 vì Android 15 ép edge-to-edge làm WebView đè lên status bar), `src/com/hlovet/ontap/MainActivity.java`, `res/values/{strings,styles}.xml`, `res/mipmap-{mdpi..xxxhdpi}/ic_launcher.png` (48/72/96/144/192, resize từ icon-512.png), `android/.gitignore`.
  - `MainActivity`: WebView nền `#0f1117`, JS + DOM storage + database bật, tắt file/content access, link ngoài mở bằng trình duyệt; `onBackPressed` gọi JS: nếu `#viewer` đang mở thì bấm `#vclose` đóng viewer, không thì `web.goBack()`, hết thì thoát app; `onSaveInstanceState` lưu state WebView.
- [x] Keystore riêng: `C:\Users\ASUS\android-keys\ontap.keystore` (alias `ontap`, RSA 2048, hạn 10000 ngày, mật khẩu random ở `C:\Users\ASUS\android-keys\password.txt`, KHÔNG nằm trong repo). SHA-256 cert: `f906969da96fce6a560730a9f316937e42e118b588c8901c644588d778853309`.
- [x] `android/build.ps1`: aapt2 compile/link → javac (source/target 8) → d8 → `jar --update` thêm classes.dex → zipalign → apksigner sign → copy ra `apk/OnTap-v<VersionName>.apk`. Có tham số `-VersionCode`, `-VersionName`.
  - **Bẫy đã gặp:** `aapt2.exe` và `apksigner.bat` (Java) KHÔNG chịu đường dẫn có dấu tiếng Việt ("App lưu nội dung học") → script copy source sang `%TEMP%\ontap-android-build\proj` (ASCII) để build, ký ở `%TEMP%\ontap-android-build\out.apk` rồi `Copy-Item` ra `apk/` (PowerShell copy được Unicode).
- [x] Build thành công: `apk/OnTap-v1.0.apk` — **21 KB** (rất nhỏ vì không nhúng web, chỉ WebView load URL live).
  - `aapt2 dump badging`: package `com.hlovet.ontap` versionCode 1 versionName 1.0, minSdk 24, targetSdk 34, label "Ôn tập", launchable-activity `com.hlovet.ontap.MainActivity`, quyền INTERNET.
  - `apksigner verify -v`: Verifies; v2 true, v3 true (v1 false — không sao vì minSdk 24 dùng v2+). Lưu ý: verify/sign phải chạy trên bản copy ở đường dẫn ASCII (bản trong `apk/` có dấu tiếng Việt nên apksigner không đọc được).
  - Zip có: `AndroidManifest.xml`, `resources.arsc`, 5 icon mipmap, `classes.dex` (4992 bytes), META-INF signature.
- [x] Tạo GitHub Release tag **`apk-v1.0`** + upload `OnTap-v1.0.apk`:
  - Trang release: https://github.com/hlovet2910-droid/on-tap-anh/releases/tag/apk-v1.0
  - **Link tải trực tiếp APK:** https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.0/OnTap-v1.0.apk
  - Đã kiểm: `curl -sIL` → 200; tải về đủ 21,287 bytes, SHA-256 trùng khớp file local.
- [x] Commit + push `android/`, `.gitignore`, `Note.md` (commit "android: WebView APK wrapper (raw build script) + release v1.0"). Keystore + mật khẩu + `apk/` KHÔNG push.
- [x] **XONG v1 APK.** Chưa test cài trên điện thoại/emulator thật (máy không có Android Studio/emulator) → chờ user cài thử và báo lỗi.

### Cách build lại APK khi cần (vd sửa MainActivity, đổi version)
```
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\ASUS\Downloads\App lưu nội dung học\android\build.ps1" -VersionCode 2 -VersionName 1.1
```
→ ra `apk\OnTap-v1.1.apk`. Up release mới:
```
gh release create apk-v1.1 "apk\OnTap-v1.1.apk" --title "APK v1.1" --notes "..."
```
**Bắt buộc** dùng cùng keystore `C:\Users\ASUS\android-keys\ontap.keystore` (+ `password.txt`) để bản mới cài đè được và giữ dữ liệu. Mất keystore = không cập nhật đè được nữa (phải gỡ app → mất dữ liệu). Không đổi web thì không cần build lại APK: APK load URL live, sửa web trên GitHub Pages là app tự nhận.

## Sẽ làm
- [ ] User test trên điện thoại thật: cài PWA, tạo môn, up ảnh từ thư viện/camera, ghi chú, tắt mạng mở lại xem còn chạy không.
- [ ] (Sau, ưu tiên thấp) Tính năng AI trong app: dán Gemini API key, bấm 1 nút đọc toàn bộ ảnh của môn → tóm tắt ôn thi. **User đã có cách thay thế: xuất PDF (v1.1) rồi đưa file cho AI ngoài — chỉ làm nếu user vẫn muốn AI trong app.** (Hướng: gọi `generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent` với inline_data base64; key lưu localStorage.)
- [ ] (Sau) Xuất/nhập toàn bộ dữ liệu (backup) phòng khi xóa trình duyệt mất ảnh — nên làm trước khi dùng thật nhiều.
- [x] (Xong ở APK) Nút Back Android khi đang mở ảnh to: `onBackPressed` trong `MainActivity` gọi JS đóng `#viewer` trước, rồi `web.goBack()`, hết lịch sử mới thoát app. (Bản PWA Chrome thì vẫn về trang chủ — chấp nhận.)
- [x] (Xong ở APK v1.3 + web v5) Chụp ảnh trực tiếp trong app: nút 📷 → `ACTION_IMAGE_CAPTURE` + `PhotoProvider` (content:// tự viết, không cần AndroidX) → ảnh lưu vào môn đang mở; ảnh tạm trong `cacheDir/photos` tự dọn sau 1 ngày.
- [ ] (Sau) APK: nút "Tải xuống" 1 ảnh trong viewer (blob `a.download`) chưa chạy trong WebView — cần DownloadListener + bridge tương tự `AndroidSave`.

## Cách chạy local (PC)
```
cd "C:\Users\ASUS\Downloads\App lưu nội dung học"
python -m http.server 8080
```
Mở `http://localhost:8080` (localhost được tính là HTTPS nên service worker + cài PWA chạy được).

## Cách cài lên Android — CÁCH A: file APK (khuyên dùng)
1. Mở link tải trên điện thoại: **https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk** (bản mới nhất: chọn ảnh + **chụp ảnh bằng camera** + xuất PDF; nếu đã cài bản cũ thì cài đè lên, giữ nguyên dữ liệu) → tải về → mở file → cho phép "Cài đặt ứng dụng từ nguồn này" (Chrome/Files) → Cài đặt. (Android 7.0 trở lên.) Các bản cũ: `.../apk-v1.2/OnTap-v1.2.apk`, `.../apk-v1.1/OnTap-v1.1.apk`, `.../apk-v1.0/OnTap-v1.0.apk`.
2. Mở app **"Ôn tập"** (icon cuốn sách tím) — lần đầu cần có mạng để tải web; sau đó offline vẫn chạy nhờ service worker.
3. Bấm **"＋ Môn mới"** → nhập tên môn → **"＋ Ảnh"** để thêm ảnh (chọn nhiều ảnh, hoặc chụp ảnh mới).
4. **QUAN TRỌNG:** kho ảnh của APK nằm riêng trong app (WebView), KHÔNG dùng chung với bản Chrome PWA. Nên chọn 1 cách để up ảnh (khuyên dùng APK). Cài đè APK mới (cùng keystore) giữ nguyên dữ liệu; gỡ app/xóa dữ liệu app = mất ảnh.
5. Trong APK: nút Back Android khi đang xem ảnh sẽ **đóng ảnh** (không thoát app); nút "Chia sẻ" tự ẩn (WebView không hỗ trợ); nút "Tải xuống" từng ảnh chưa hoạt động trong APK (nút **⤓ PDF → Lưu về máy** thì chạy được nhờ bridge `AndroidSave`).
6. Xuất PDF để đưa AI: vào môn → **⤓ PDF** → **Lưu về máy** → file ở `Downloads/OnTap-<mon>-<ngày>-<N>anh.pdf` → mở ChatGPT/Gemini đính kèm file đó.

## Cách cài lên Android — CÁCH B: PWA qua Chrome (bản cũ, vẫn dùng được)
1. Mở **https://hlovet2910-droid.github.io/on-tap-anh/** bằng **Chrome** trên điện thoại.
2. Menu ⋮ → **"Thêm vào màn hình chính"** → **"Cài đặt"** (hoặc "Cài đặt ứng dụng").
3. Mở app từ màn hình chính → bấm **"＋ Môn mới"** để tạo môn đầu tiên → **"＋ Ảnh"** để tải ảnh lên.
4. Dữ liệu lưu trong Chrome của máy điện thoại đó (tách riêng khỏi APK). Dùng trên máy khác sẽ là kho trống riêng.

## Cách cập nhật code sau này
```
cd "C:\Users\ASUS\Downloads\App lưu nội dung học"
# sửa index.html ... rồi TĂNG V trong sw.js (vd 'v1' -> 'v2')
git add -A
git commit -m "mo ta thay doi"
git push
```
Pages tự build lại sau ~1 phút. Trên điện thoại: mở app 2 lần (hoặc đóng hẳn rồi mở lại) để nhận bản mới.
Lệnh test nhanh: mở local bằng python http.server rồi kiểm tra; hoặc đợi 1 phút rồi mở link live.

## Lưu ý / rủi ro
- Ảnh nằm trong IndexedDB của trình duyệt: nếu user xóa dữ liệu Chrome / gỡ app thì mất ảnh. Chưa có backup → nằm trong "Sẽ làm".
- Nút Back của Android khi đang mở ảnh to: hiện sẽ về trang chủ (chưa chặn) — chấp nhận ở v1.
- SW là cache-first: sau khi deploy bản mới, điện thoại có thể cần mở app 2 lần (lần 1 cài SW mới, lần 2 nhận code mới) trừ khi tăng `V` đúng cách.
- Repo GitHub là **public** → code và file `Note.md` ai cũng xem được. Không để API key hay dữ liệu cá nhân vào Note.md. (Ảnh học tập không nằm trên GitHub, chỉ nằm trong máy user.)
- `git` trên Windows cảnh báo LF→CRLF khi commit, vô hại, bỏ qua.
