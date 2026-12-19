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

## Đang làm
- (trống) — v1 đã xong và đang chạy online. Chờ user cài lên điện thoại và báo lỗi (nếu có).

## Sẽ làm
- [ ] User test trên điện thoại thật: cài PWA, tạo môn, up ảnh từ thư viện/camera, ghi chú, tắt mạng mở lại xem còn chạy không.
- [ ] (Sau) Tính năng AI: dán Gemini API key, bấm 1 nút đọc toàn bộ ảnh của môn → tóm tắt ôn thi. Ghi chú từng ảnh cũng đưa vào prompt. (Hướng: gọi `generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent` với inline_data base64 từ blob; key lưu localStorage.)
- [ ] (Sau) Xuất/nhập toàn bộ dữ liệu (backup) phòng khi xóa trình duyệt mất ảnh — nên làm trước khi dùng thật nhiều.
- [ ] (Sau) Nút Back Android khi đang mở ảnh to: chặn để chỉ đóng viewer thay vì về trang chủ (dùng `history.pushState` trong `openViewer` + `popstate`).

## Cách chạy local (PC)
```
cd "C:\Users\ASUS\Downloads\App lưu nội dung học"
python -m http.server 8080
```
Mở `http://localhost:8080` (localhost được tính là HTTPS nên service worker + cài PWA chạy được).

## Cách cài lên Android
1. Mở **https://hlovet2910-droid.github.io/on-tap-anh/** bằng **Chrome** trên điện thoại.
2. Menu ⋮ → **"Thêm vào màn hình chính"** → **"Cài đặt"** (hoặc "Cài đặt ứng dụng").
3. Mở app từ màn hình chính (icon cuốn sách tím) → bấm **"＋ Môn mới"** để tạo môn đầu tiên → **"＋ Ảnh"** để tải ảnh lên.
4. Dữ liệu lưu trong máy điện thoại đó. Dùng trên máy khác sẽ là kho trống riêng.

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
