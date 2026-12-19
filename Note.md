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

## Đang làm
- (trống) — bước tiếp theo: deploy GitHub Pages.

## Sẽ làm
- [ ] Đưa lên host HTTPS miễn phí để điện thoại cài được PWA (HTTPS là bắt buộc để cài PWA; mở qua LAN http:// thì chỉ xem được, không cài được). Máy có sẵn `gh` đã đăng nhập (`hlovet2910-droid`) và `git` → dùng **GitHub Pages**: tạo repo public, push 4 file + sw.js, bật Pages, lấy link `https://<user>.github.io/<repo>/`.
- [ ] Viết hướng dẫn cài lên Android (Chrome → menu → "Thêm vào màn hình chính" / "Cài đặt ứng dụng").
- [ ] (Sau) Tính năng AI: dán Gemini API key, bấm 1 nút đọc toàn bộ ảnh của môn → tóm tắt ôn thi. Ghi chú từng ảnh cũng đưa vào prompt.
- [ ] (Sau) Xuất/nhập toàn bộ dữ liệu (backup) phòng khi xóa trình duyệt mất ảnh.

## Cách chạy local (PC)
```
cd "C:\Users\ASUS\Downloads\App lưu nội dung học"
python -m http.server 8080
```
Mở `http://localhost:8080` (localhost được tính là HTTPS nên service worker + cài PWA chạy được).

## Cách cài lên Android (sau khi có link HTTPS)
1. Mở link bằng Chrome trên điện thoại.
2. Menu ⋮ → "Thêm vào màn hình chính" / "Cài đặt ứng dụng".
3. Mở app từ màn hình chính → bấm "＋ Môn mới" để tạo môn đầu tiên.

## Lưu ý / rủi ro
- Ảnh nằm trong IndexedDB của trình duyệt: nếu user xóa dữ liệu Chrome / gỡ app thì mất ảnh. Chưa có backup → nằm trong "Sẽ làm".
- Nút Back của Android khi đang mở ảnh to: hiện sẽ về trang chủ (chưa chặn) — chấp nhận ở v1.
- SW là cache-first: sau khi deploy bản mới, điện thoại có thể cần mở app 2 lần (lần 1 cài SW mới, lần 2 nhận code mới) trừ khi tăng `V` đúng cách.
