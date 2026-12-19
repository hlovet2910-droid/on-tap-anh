# Note tiáº¿n Ä‘á»™ â€” App lÆ°u áº£nh Ã´n táº­p theo mÃ´n

> Cáº­p nháº­t láº§n cuá»‘i: 2026-12-20
> ThÆ° má»¥c dá»± Ã¡n: `C:\Users\ASUS\Downloads\App lÆ°u ná»™i dung há»c\`

## Má»¥c tiÃªu
Web lÆ°u áº£nh tÃ i liá»‡u theo tá»«ng mÃ´n há»c (má»—i mÃ´n = 1 thÆ° má»¥c riÃªng), xem láº¡i Ä‘á»ƒ Ã´n thi.
Cháº¡y trÃªn **Android** dÆ°á»›i dáº¡ng **PWA** (cÃ i vÃ o mÃ n hÃ¬nh chÃ­nh, cháº¡y offline nhÆ° app).
Sau nÃ y: Ä‘Æ°a áº£nh cho AI Ä‘á»c Ä‘á»ƒ tá»•ng há»£p ná»™i dung Ã´n cuá»‘i kÃ¬ (chÆ°a lÃ m).

## Quyáº¿t Ä‘á»‹nh ká»¹ thuáº­t
- **PWA thuáº§n, khÃ´ng framework, khÃ´ng build step**: 1 file `index.html` chá»©a HTML+CSS+JS, + `manifest.webmanifest`, `sw.js`, 2 icon PNG.
- **Dá»¯ liá»‡u lÆ°u hoÃ n toÃ n trong mÃ¡y** báº±ng IndexedDB (DB `kho-anh-on-tap`, 2 store: `subjects` {id,name,createdAt}, `images` {id,subjectId,blob,name,note,createdAt}). KhÃ´ng server, khÃ´ng tÃ i khoáº£n, áº£nh khÃ´ng rá»i khá»i mÃ¡y.
- áº¢nh giá»¯ nguyÃªn file gá»‘c (khÃ´ng nÃ©n) Ä‘á»ƒ sau nÃ y AI Ä‘á»c chá»¯ rÃµ.
- Äiá»u hÆ°á»›ng báº±ng hash: `#s/<id>` = mÃ n hÃ¬nh 1 mÃ´n; hash rá»—ng = trang chá»§.
- Offline: service worker cache-first. **Khi sá»­a `index.html` pháº£i tÄƒng `V` trong `sw.js`** Ä‘á»ƒ Ä‘iá»‡n thoáº¡i nháº­n báº£n má»›i.

## ÄÃ£ lÃ m
- [x] Kháº£o sÃ¡t thÆ° má»¥c, xÃ¡c nháº­n `Note.md` trá»‘ng, Node v24.19.0 cÃ³ sáºµn.
- [x] Chá»‘t yÃªu cáº§u vá»›i user: PWA (khÃ´ng APK), v1 chá»‰ lÆ°u + xem + ghi chÃº, AI Ä‘á»ƒ sau.
- [x] Viáº¿t `index.html`: 
  - Trang chá»§: danh sÃ¡ch mÃ´n (thumbnail áº£nh má»›i nháº¥t, sá»‘ áº£nh), nÃºt "ï¼‹ MÃ´n má»›i", nÃºt âœï¸ Ä‘á»•i tÃªn, ðŸ—‘ xÃ³a mÃ´n (xÃ³a luÃ´n áº£nh trong mÃ´n, cÃ³ confirm).
  - Trong mÃ´n: lÆ°á»›i 3 cá»™t áº£nh, nÃºt "â†" vá» trang chá»§, nÃºt "ï¼‹ áº¢nh" táº£i nhiá»u áº£nh cÃ¹ng lÃºc (cÃ³ mÃ n hÃ¬nh chá» tiáº¿n Ä‘á»™).
  - Xem áº£nh toÃ n mÃ n hÃ¬nh: â€¹ â€º chuyá»ƒn áº£nh, ghi chÃº tá»± lÆ°u sau 400ms, Táº£i xuá»‘ng, Chia sáº» (Web Share náº¿u mÃ¡y há»— trá»£), XÃ³a áº£nh.
  - Xin quyá»n lÆ°u trá»¯ bá»n (`navigator.storage.persist()`).
- [x] Viáº¿t `manifest.webmanifest` (standalone, theme `#4f46e5`, icon 192/512 any + maskable).
- [x] Viáº¿t `sw.js` cache-first, xÃ³a cache cÅ© khi Ä‘á»•i version.
- [x] Táº¡o `icon-192.png`, `icon-512.png` (ná»n tÃ­m, hÃ¬nh cuá»‘n sÃ¡ch) báº±ng PowerShell System.Drawing.

- [x] Cháº¡y thá»­ local: `python -m http.server 8080 --bind 127.0.0.1` â†’ 200 OK.
- [x] Test tá»± Ä‘á»™ng báº±ng Chrome headless 159 (profile táº¡m `%TEMP%\opencode\pwa-test-profile`, cá»•ng CDP 9222, script `%TEMP%\pwa-test\flow.py` + `run.mjs`) â€” **táº¥t cáº£ PASS**:
  - Trang chá»§ rá»—ng hiá»‡n Ä‘Ãºng hÆ°á»›ng dáº«n; táº¡o mÃ´n "Giai tich 2" â†’ vÃ o Ä‘Ãºng `#s/<id>`.
  - Up 3 áº£nh PNG 900Ã—1200 â†’ lÆ°á»›i 3 áº£nh, thumbnail load Ä‘á»§ (`naturalWidth=900`), háº¿t mÃ n hÃ¬nh chá».
  - Má»Ÿ viewer: áº£nh hiá»ƒn thá»‹, tÃªn "1/3 Â· bai-3.png"; ghi chÃº tá»± lÆ°u vÃ o IndexedDB sau ~1s (kiá»ƒm tra trá»±c tiáº¿p DB: `bai-3.png: "On dao ham, tich phan tung phan"`).
  - â€¹ â€º chuyá»ƒn áº£nh Ä‘Ãºng, quay láº¡i áº£nh cÅ© váº«n cÃ²n ghi chÃº.
  - Reload trang: váº«n á»Ÿ trong mÃ´n, cÃ²n Ä‘á»§ 3 áº£nh (IndexedDB bá»n).
  - ÄÃ³ng Chrome, má»Ÿ láº¡i cÃ¹ng profile: dá»¯ liá»‡u váº«n cÃ²n (bá»n qua restart).
  - NÃºt â† vá» trang chá»§: hiá»‡n "Giai tich 2 / 3 áº£nh / âœï¸ ðŸ—‘", thumbnail bÃ¬a lÃ  áº£nh má»›i nháº¥t.
  - XÃ³a 1 áº£nh trong viewer â†’ tá»± nháº£y sang áº£nh káº¿ (1/2), lÆ°á»›i cÃ²n 2 áº£nh; vá» home bÃ¡o "2 áº£nh".
  - XÃ³a mÃ´n â†’ vá» tráº¡ng thÃ¡i rá»—ng ban Ä‘áº§u.
  - `window.__errs` rá»—ng (khÃ´ng lá»—i JS), service worker Ä‘Äƒng kÃ½ 1 báº£n, manifest tráº£ 200 `application/manifest+json`.
  - ÄÃ£ chá»¥p 3 áº£nh mÃ n hÃ¬nh (home / lÆ°á»›i áº£nh / viewer) xem báº±ng máº¯t: bá»‘ cá»¥c mobile á»•n.
- [x] Cáº­p nháº­t Note.md sau tá»«ng bÆ°á»›c theo yÃªu cáº§u user.

- [x] Deploy **GitHub Pages** (repo public `hlovet2910-droid/on-tap-anh`, nhÃ¡nh `main`, thÆ° má»¥c gá»‘c `/`):
  - Link cháº¡y tháº­t: **https://hlovet2910-droid.github.io/on-tap-anh/**
  - Kiá»ƒm tra live: `/`, `manifest.webmanifest`, `sw.js`, `icon-192.png`, `icon-512.png` Ä‘á»u 200; má»Ÿ báº±ng Chrome headless: title Ä‘Ãºng, service worker active táº¡i `.../on-tap-anh/sw.js`, manifest 0 lá»—i, `Page.getInstallabilityErrors` = `[]` (cÃ i PWA Ä‘Æ°á»£c).
  - ÄÃ£ dá»n: táº¯t Chrome test (cá»•ng 9222), táº¯t python http.server (8080), xÃ³a profile test táº¡m.
- [x] Viáº¿t hÆ°á»›ng dáº«n cÃ i lÃªn Android (bÃªn dÆ°á»›i).

## Äang lÃ m â€” FIX (2026-12-20, tiáº¿p 3): "áº¥n nÃºt camera váº«n chá»‰ chá»n áº£nh" (OPPO Reno4, APK)
User: báº¥m ðŸ“· váº«n ra trÃ¬nh chá»n áº£nh dÃ¹ Ä‘Ã£ tháº¥y "Web v5".
### NguyÃªn nhÃ¢n
1. **Nghi sá»‘ 1: mÃ¡y chÆ°a cÃ i APK v1.3.** APK táº£i web live nÃªn footer luÃ´n ghi "Web v5" dÃ¹ APK váº«n lÃ  v1.2 â†’ nhÃ¬n tÆ°á»Ÿng Ä‘Ã£ cáº­p nháº­t. Code camera náº±m á»Ÿ native (v1.3), web khÃ´ng tá»± thÃªm Ä‘Æ°á»£c.
2. Nghi sá»‘ 2: WebView ColorOS tráº£ `FileChooserParams.isCaptureEnabled() == false` vá»›i `capture="environment"` â†’ rÆ¡i vÃ o nhÃ¡nh má»Ÿ thÆ° viá»‡n.
### CÃ¡ch sá»­a (khÃ´ng phá»¥ thuá»™c `capture` ná»¯a)
- NÃºt ðŸ“· gá»i tháº³ng cáº§u ná»‘i native: `AndroidSave.openCamera()` (náº¿u cÃ³) â†’ `startCamera()` â†’ `ACTION_IMAGE_CAPTURE` + `PhotoProvider` (content://) â†’ `onActivityResult` Ä‘á»c file táº¡m, **thu nhá» â‰¤1600px**, nÃ©n JPEG 88, base64 â†’ `window.__onCam(b64)` â†’ web dá»±ng `File` rá»“i `saveFiles()` nhÆ° áº£nh thÆ°á»ng. KhÃ´ng cÃ³ bridge (browser/APK cÅ©) thÃ¬ fallback `#pickCam.click()`.
- Footer hiá»‡n **phiÃªn báº£n APK**: `AndroidSave.appVer()` â†’ "Web v6 Â· APK 1.4 Â· Táº£i báº£n má»›i" (APK cÅ© khÃ´ng cÃ³ hÃ m â†’ chá»‰ hiá»‡n "Web v6") â†’ phÃ¢n biá»‡t Ä‘Æ°á»£c ngay lá»—i do chÆ°a cÃ i APK.
- Giá»¯ nhÃ¡nh `isCaptureEnabled()` lÃ m dá»± phÃ²ng; nÃ³ cÅ©ng dÃ¹ng chung `startCamera()`.
- APK v1.4: versionCode 5; web v6; sw v6.
### CÃ¡c bÆ°á»›c
- [x] Sá»­a `MainActivity.java`: `APP_VER="1.4"`, `startCamera()`, `sendPhotoToJs(File)` (BitmapFactory inSampleSize + Base64.NO_WRAP, xÃ³a file táº¡m), `onActivityResult` REQ_CAPTURE chia 2 nhÃ¡nh (input file â†” bridge), Bridge thÃªm `appVer()` + `openCamera()` (runOnUiThread).
- [x] `index.html`: `WEB_V='v6'`, `APK_V` + footer, `window.__onCam`, `hasNativeCam()`, nÃºt ðŸ“· Æ°u tiÃªn bridge.
- [x] `sw.js` V='v6'; manifest versionCode 5 / 1.4.
- [x] Build `apk/OnTap-v1.4.apk` **25,383 bytes** â€” verify v2+v3 OK, cÃ¹ng cert, badging versionCode 5/1.4, dex cÃ³ `openCamera`/`appVer`/`__onCam`/`sendPhotoToJs`/`IMAGE_CAPTURE`.
- [x] Test web headless (`%TEMP%\pwa-test\v6-test.mjs`) â€” PASS: footer "Web v6"; cÃ³ `#camBtn` vÃ  `window.__onCam`; giáº£ láº­p native gá»­i base64 â†’ áº£nh vÃ o lÆ°á»›i, má»Ÿ viewer Ä‘Æ°á»£c, `__onCam(null)` khÃ´ng lá»—i, khÃ´ng banner lá»—i.
- [x] Release **`apk-v1.4`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk â€” 200, 25,383 bytes, hash trÃ¹ng.
- [x] Commit + push; Pages build xong; live cÃ³ `WEB_V = 'v6'`, `AndroidSave.openCamera`, `AndroidSave.appVer`, `sw.js` v6.
- [ ] User test: cÃ i APK v1.4 â†’ footer pháº£i ghi **"Web v6 Â· APK 1.4"** â†’ vÃ o mÃ´n â†’ ðŸ“· má»Ÿ camera.
### Nháº¯c user
CÃ i **APK v1.4** (link release), má»Ÿ app â†’ footer pháº£i ghi **"Web v6 Â· APK 1.4"**. Náº¿u chá»‰ ghi "Web v6" â†’ APK chÆ°a lÃªn báº£n má»›i.


User: "thÃªm tÃ­nh nÄƒng chá»¥p luÃ´n chá»© khÃ´ng pháº£i má»—i táº£i áº£nh ná»¯a".
### Thiáº¿t káº¿ chá»‘t
- Web (`index.html`): thÃªm `<input type="file" id="pickCam" accept="image/*" capture="environment" hidden>` + nÃºt **ðŸ“·** trÃªn header mÃ n hÃ¬nh mÃ´n (cáº¡nh nÃºt ï¼‹ áº¢nh). TÃ¡ch hÃ m `saveFiles(files)` dÃ¹ng chung cho cáº£ 2 input (thÆ° viá»‡n + camera). `WEB_V` â†’ **v5**, `sw.js` V â†’ **v5**. CSS: thu nhá» nÃºt header khi mÃ n háº¹p (`@media max-width:400px`) Ä‘á»ƒ Ä‘á»§ chá»—.
- TrÃªn Chrome/PWA: `capture` má»Ÿ tháº³ng camera cá»§a mÃ¡y (Android Chrome) â€” khÃ´ng cáº§n code native.
- APK (`MainActivity`): `onShowFileChooser` kiá»ƒm `params.isCaptureEnabled()` â†’ náº¿u true má»Ÿ `MediaStore.ACTION_IMAGE_CAPTURE` ghi vÃ o file táº¡m trong `cacheDir/photos` qua **ContentProvider tá»± viáº¿t** (khÃ´ng dÃ¹ng AndroidX FileProvider vÃ¬ build raw khÃ´ng cÃ³ AAR): thÃªm `PhotoProvider extends ContentProvider` (authority `com.hlovet.ontap.photo`, `openFile` map `cacheDir/photos/<name>`, `grantUriPermissions=true`, `exported=false`), intent thÃªm `FLAG_GRANT_WRITE_URI_PERMISSION|READ` + `EXTRA_OUTPUT`. `onActivityResult` mÃ£ 1002: OK â†’ tráº£ `[camUri]`, há»§y â†’ tráº£ `null` (trÃ¡nh treo callback). XÃ³a áº£nh táº¡m cÅ© trong `cacheDir/photos` lÃºc `onCreate`.
- KhÃ´ng khai bÃ¡o quyá»n `CAMERA` (dÃ¹ng app camera há»‡ thá»‘ng qua ACTION_IMAGE_CAPTURE) â†’ khÃ´ng pháº£i xin quyá»n runtime.
- Manifest: versionCode 4 / versionName 1.3. Release `apk-v1.3`.
### CÃ¡c bÆ°á»›c (XONG Háº¾T)
- [x] Cáº­p nháº­t Note.
- [x] Sá»­a index.html: `#pickCam` (`accept="image/*" capture="environment"`), nÃºt ðŸ“· (`#camBtn`), hÃ m `saveFiles(files)` + `onPick(input)` dÃ¹ng chung cho 2 input, `WEB_V='v5'`, CSS `@media (max-width:400px)` thu nhá» nÃºt header, text hÆ°á»›ng dáº«n mÃ´n rá»—ng cÃ³ ðŸ“·.
- [x] `sw.js` V='v5'.
- [x] Test web headless (`%TEMP%\pwa-test\cam-test.mjs`) â€” PASS: footer "Web v5"; `#camBtn` áº©n á»Ÿ trang chá»§, hiá»‡n trong mÃ´n; header mÃ´n = `â† | ï¼‹ áº¢nh | ðŸ“·`; giáº£ láº­p áº£nh tá»« `#pickCam` â†’ lÆ°á»›i 1 áº£nh, input Ä‘Æ°á»£c clear; thÃªm 2 áº£nh qua `#pick` â†’ lÆ°á»›i 3 áº£nh; khÃ´ng banner lá»—i; áº£nh chá»¥p header vá»«a Ä‘á»§ 420px (media query Äƒn).
- [x] APK: thÃªm `android/src/com/hlovet/ontap/PhotoProvider.java` (ContentProvider tá»± viáº¿t, authority `com.hlovet.ontap.photo`, ghi vÃ o `cacheDir/photos`, `grantUriPermissions`); `MainActivity`: `REQ_CAPTURE=1002`, field `camUri`, nhÃ¡nh `params.isCaptureEnabled()` â†’ `ACTION_IMAGE_CAPTURE` + `EXTRA_OUTPUT` + grant flags, `onActivityResult` tráº£ `[camUri]` náº¿u OK vÃ  file > 0 byte, dá»n áº£nh táº¡m > 1 ngÃ y trong `onCreate`; manifest thÃªm `<provider>` + versionCode 4/1.3; `build.ps1` Ä‘á»•i javac sang glob toÃ n bá»™ `src/**/*.java` (trÆ°á»›c hardcode chá»‰ MainActivity).
- [x] Build `apk/OnTap-v1.3.apk` **25,383 bytes** â€” verify v2+v3 OK, cÃ¹ng cert, badging versionCode 4/1.3, manifest cÃ³ provider `com.hlovet.ontap.photo` + `grantUriPermissions=true`, dex cÃ³ `android.media.action.IMAGE_CAPTURE` + `PhotoProvider`.
- [x] Release **`apk-v1.3`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.3/OnTap-v1.3.apk â€” 200, táº£i vá» 25,383 bytes, hash trÃ¹ng.
- [x] Commit + push (web v5 + android v1.3 + Note); Pages build xong; live Ä‘Ã£ cÃ³ `WEB_V = 'v5'`, `pickCam`, `sw.js` v5.
- [ ] User test trÃªn OPPO Reno4: cÃ i Ä‘Ã¨ APK v1.3 â†’ má»Ÿ app (2 láº§n náº¿u cáº§n, tháº¥y "Web v5" á»Ÿ cuá»‘i trang chá»§) â†’ vÃ o mÃ´n â†’ **ðŸ“·** â†’ camera má»Ÿ â†’ chá»¥p â†’ áº£nh tá»± vÃ o mÃ´n. Náº¿u camera má»Ÿ mÃ  chá»¥p xong khÃ´ng cÃ³ áº£nh â†’ xin áº£nh chá»¥p mÃ n hÃ¬nh.

### HÆ°á»›ng dáº«n user (báº£n ngáº¯n)
1. Táº£i **APK v1.3**: `https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.3/OnTap-v1.3.apk` â†’ cÃ i Ä‘Ã¨ (dá»¯ liá»‡u cÃ²n nguyÃªn).
2. Má»Ÿ app khi cÃ³ máº¡ng â†’ cuá»‘i trang chá»§ tháº¥y **"Web v5"** lÃ  Ä‘Ã£ cÃ³ nÃºt ðŸ“·.
3. VÃ o mÃ´n â†’ báº¥m **ðŸ“·** Ä‘á»ƒ chá»¥p bÃ i giáº£ng, hoáº·c **ï¼‹ áº¢nh** Ä‘á»ƒ chá»n nhiá»u áº£nh trong thÆ° viá»‡n.

## ÄÃƒ XONG (2026-12-20): BUG "thÃªm mÃ´n má»›i Ä‘Æ°á»£c rá»“i nhÆ°ng thÃªm áº£nh váº«n khÃ´ng Ä‘Æ°á»£c" (OPPO Reno4, APK) â€” APK v1.2
### NguyÃªn nhÃ¢n
- Web v4 Ä‘Ã£ tá»›i mÃ¡y (dialog cháº¡y). NÃºt "ï¼‹ áº¢nh" gá»i `input[type=file].click()` â†’ **Android WebView khÃ´ng má»Ÿ trÃ¬nh chá»n file náº¿u khÃ´ng cÃ³ `WebChromeClient.onShowFileChooser`** (máº·c Ä‘á»‹nh khÃ´ng lÃ m gÃ¬ â†’ báº¥m khÃ´ng cÃ³ pháº£n á»©ng). CÃ¹ng há» vá»›i lá»—i prompt/confirm trÆ°á»›c Ä‘Ã³. Báº£n Chrome PWA khÃ´ng bá»‹.
### CÃ¡ch sá»­a â€” chá»‰ sá»­a APK (web giá»¯ nguyÃªn, khÃ´ng cáº§n Ä‘á»•i sw)
- `MainActivity.java`: thÃªm `WebChromeClient` override `onShowFileChooser`: lÆ°u `ValueCallback<Uri[]>`, má»Ÿ `Intent.ACTION_GET_CONTENT` + `CATEGORY_OPENABLE` + type `image/*` + `EXTRA_ALLOW_MULTIPLE=true` qua `Intent.createChooser(..., "Chá»n áº£nh")`, `startActivityForResult(..., 1001)`; tráº£ `true`. Náº¿u Ä‘ang cÃ³ callback cÅ© thÃ¬ tráº£ `null` cho cÃ¡i cÅ© trÆ°á»›c.
- Override `onActivityResult`: requestCode 1001 â†’ láº¥y `clipData` (nhiá»u áº£nh) hoáº·c `data.getData()` (1 áº£nh) â†’ `fileCallback.onReceiveValue(uris)` â†’ set callback = null.
- Manifest: versionCode 3, versionName 1.2. Build `OnTap-v1.2.apk`, verify, release `apk-v1.2`, kiá»ƒm link 200.
- KhÃ´ng thÃªm chá»¥p áº£nh trá»±c tiáº¿p báº±ng camera (cáº§n FileProvider + quyá»n, phá»©c táº¡p) â€” ghi vÃ o "Sáº½ lÃ m"; nhiá»u mÃ¡y cho chá»n Camera trong trÃ¬nh chá»n áº£nh.
### CÃ¡c bÆ°á»›c
- [x] Cáº­p nháº­t Note.
- [x] Sá»­a `MainActivity.java`: thÃªm `REQ_PICK_IMAGES = 1001`, field `ValueCallback<Uri[]> fileCallback`, `web.setWebChromeClient(new WebChromeClient() { onShowFileChooser(...) })` â†’ `ACTION_GET_CONTENT` + `CATEGORY_OPENABLE` + `image/*` + `EXTRA_ALLOW_MULTIPLE=true` + `Intent.createChooser(..., "Chá»n áº£nh")`; `onActivityResult` láº¥y `clipData` (nhiá»u áº£nh) hoáº·c `data.getData()` (1 áº£nh) â†’ `fileCallback.onReceiveValue(uris)`. Há»§y chá»n â†’ `uris = null` (khÃ´ng treo callback).
- [x] Manifest: versionCode **3** / versionName **1.2**. Build `apk/OnTap-v1.2.apk` **25,384 bytes** â€” `apksigner verify -v` OK (v2+v3, cÃ¹ng cert `f906...3309`), badging Ä‘Ãºng `com.hlovet.ontap` 3/1.2; `classes.dex` cÃ³ `onShowFileChooser`, `android.intent.action.GET_CONTENT`, `AndroidSave`, `onActivityResult`.
- [x] Release **`apk-v1.2`**: https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.2/OnTap-v1.2.apk â€” kiá»ƒm 200, táº£i vá» 25,384 bytes, SHA-256 trÃ¹ng file local.
- [x] Commit + push (`android/` + Note). Web KHÃ”NG Ä‘á»•i (váº«n v4), khÃ´ng cáº§n Ä‘á»£i Pages.
- [ ] User test trÃªn OPPO Reno4: cÃ i Ä‘Ã¨ APK v1.2 (link trÃªn) â†’ má»Ÿ app â†’ vÃ o mÃ´n â†’ **ï¼‹ áº¢nh** â†’ trÃ¬nh chá»n áº£nh há»‡ thá»‘ng hiá»‡n ra â†’ chá»n nhiá»u áº£nh â†’ OK â†’ lÆ°á»›i áº£nh hiá»‡n. Náº¿u trÃ¬nh chá»n áº£nh má»Ÿ ra mÃ  chá»n xong khÃ´ng tháº¥y áº£nh â†’ xin áº£nh chá»¥p / thÃ´ng tin mÃ¡y.

## ÄÃƒ XONG (2026-12-20): BUG "váº«n chÆ°a Ä‘Æ°á»£c" â€” web v4 network-first + phien ban + banner loi (user xÃ¡c nháº­n: thÃªm mÃ´n má»›i cháº¡y Ä‘Æ°á»£c rá»“i)
### PhÃ¢n tÃ­ch
- Web v3 Ä‘Ã£ live (kiá»ƒm báº±ng curl). MÃ¡y user váº«n cháº¡y code cÅ© (v2: cÃ²n `prompt()` â†’ WebView bá» qua). LÃ½ do nhiá»u kháº£ nÄƒng nháº¥t: **service worker cÅ© (v2) cache-first tráº£ `index.html` cÅ©**; thÃªm ná»¯a khi SW v3 cÃ i, `cache.addAll` fetch theo HTTP cache máº·c Ä‘á»‹nh â†’ GitHub Pages `max-age=600` â†’ cÃ³ thá»ƒ cache láº¡i Ä‘Ãºng báº£n HTML cÅ© vÃ o cache v3 â†’ káº¹t vÄ©nh viá»…n vÃ¬ sw.js khÃ´ng Ä‘á»•i ná»¯a. (Test desktop trÆ°á»›c Ä‘Ã³ dÃ¹ng profile má»›i nÃªn khÃ´ng gáº·p.)
- WebView OPPO Reno4 (Android 10/11, WebView Chromium má»›i) cháº¯c cháº¯n há»— trá»£ `<dialog>`, khÃ´ng pháº£i lá»—i cÃº phÃ¡p JS (vÃ¬ váº«n tháº¥y nÃºt "ï¼‹ MÃ´n má»›i").
### CÃ¡ch sá»­a (web v4 â€” KHÃ”NG cáº§n cÃ i láº¡i APK)
- `sw.js` **v4**: chiáº¿n lÆ°á»£c **network-first cho request `mode === 'navigate'`** (online luÃ´n láº¥y HTML má»›i, offline fallback `caches.match('./index.html')`), cache-first cho file tÄ©nh; `install` dÃ¹ng `new Request(u, { cache: 'reload' })` Ä‘á»ƒ bá» qua HTTP cache; váº«n `skipWaiting` + `clients.claim` + xÃ³a cache cÅ©.
- `index.html`: thÃªm háº±ng `WEB_V = 'v4'`; **footer trang chá»§** hiá»‡n `Web v4 Â· Táº£i báº£n má»›i` (link "Táº£i báº£n má»›i" = xÃ³a háº¿t cache + unregister SW + reload â†’ Ã©p láº¥y báº£n má»›i khi cÃ³ máº¡ng). ThÃªm **auto-reload 1 láº§n** khi SW má»›i chiáº¿m quyá»n (`controllerchange`, cháº·n báº±ng `sessionStorage`).
- ThÃªm **banner lá»—i Ä‘á»** Ä‘áº§u trang: script nhá» trong `<head>` báº¯t `error` + `unhandledrejection` â†’ hiá»‡n `Lá»–I: ...` (#errbar) Ä‘á»ƒ user chá»¥p gá»­i náº¿u cÃ²n lá»—i.
- HÆ°á»›ng dáº«n user: má»Ÿ app **cÃ³ máº¡ng** â†’ vuá»‘t táº¯t háº³n app â†’ má»Ÿ láº¡i (2 láº§n má»Ÿ) â†’ trang chá»§ pháº£i tháº¥y dÃ²ng **"Web v4"** á»Ÿ cuá»‘i; náº¿u tháº¥y thÃ¬ báº¥m ï¼‹ MÃ´n má»›i; náº¿u khÃ´ng tháº¥y hoáº·c cÃ³ banner Ä‘á» â†’ gá»­i áº£nh chá»¥p mÃ n hÃ¬nh.
### CÃ¡c bÆ°á»›c
- [x] Cáº­p nháº­t Note.
- [x] Sá»­a sw.js **v4** (network-first cho navigate + `cache: 'reload'` khi install + fallback cache khi offline).
- [x] Sá»­a index.html: `WEB_V = 'v4'`, `addFooter()` (footer trang chá»§ "Web v4 Â· Táº£i báº£n má»›i", link xÃ³a cache + unregister SW + reload), auto-reload 1 láº§n khi `controllerchange` (cháº·n báº±ng `sessionStorage.sw_reloaded`), banner lá»—i `#errbar` (script nhá» trong `<head>` báº¯t `error` + `unhandledrejection`), CSS `.ver`, `#errbar`.
- [x] Test local headless (profile má»›i, `%TEMP%\pwa-test\v4-test.mjs`) â€” PASS:
  - Footer "Web v4 Â· Táº£i báº£n má»›i"; tá»± reload 1 láº§n khi SW má»›i chiáº¿m quyá»n (`sw_reloaded=1`), khÃ´ng láº·p; khÃ´ng cÃ³ banner lá»—i.
  - ï¼‹ MÃ´n má»›i â†’ dialog má»Ÿ â†’ nháº­p "Váº­t lÃ½ Ä‘áº¡i cÆ°Æ¡ng" â†’ LÆ°u â†’ táº¡o mÃ´n, vÃ o Ä‘Ãºng mÃ´n; back vá» home cÃ²n 1 mÃ´n.
  - **Offline** (Network.emulateNetworkConditions offline) â†’ reload váº«n load Ä‘á»§ trang chá»§ + 1 mÃ´n + footer tá»« cache.
  - Online láº¡i â†’ reload bÃ¬nh thÆ°á»ng; báº¥m "Táº£i báº£n má»›i" â†’ xÃ³a cache, unregister, reload, SW cÃ i láº¡i (cache 'v4'), dá»¯ liá»‡u cÃ²n nguyÃªn.
- [x] Commit + push web v4, Ä‘á»£i Pages build, kiá»ƒm live (`Web v4`, `navigate`, `cache: 'reload'`).
- [ ] User test trÃªn OPPO Reno4: má»Ÿ app CÃ“ Máº NG â†’ vuá»‘t táº¯t háº³n app â†’ má»Ÿ láº¡i â†’ cuá»‘i trang chá»§ pháº£i tháº¥y **"Web v4"**. Náº¿u khÃ´ng tháº¥y hoáº·c tháº¥y banner Ä‘á» â†’ xin áº£nh chá»¥p mÃ n hÃ¬nh.

## ÄÃƒ XONG (2026-12-20): BUG "áº¥n MÃ´n má»›i nÃ³ khÃ´ng cháº¡y Ä‘Æ°á»£c" (v3 â€” nhÆ°ng mÃ¡y user chÆ°a nháº­n Ä‘Æ°á»£c, xem má»¥c trÃªn)
### NguyÃªn nhÃ¢n (Ä‘Ã£ xÃ¡c Ä‘á»‹nh)
- Trong APK (Android WebView), `window.prompt()` / `confirm()` / `alert()` **khÃ´ng hoáº¡t Ä‘á»™ng** náº¿u khÃ´ng gáº¯n `WebChromeClient` override `onJsPrompt/onJsConfirm/onJsAlert` â†’ `prompt()` tráº£ `null` ngay láº­p tá»©c â†’ báº¥m "ï¼‹ MÃ´n má»›i" khÃ´ng cÃ³ gÃ¬ xáº£y ra. `confirm()` tráº£ `false` â†’ nÃºt xÃ³a mÃ´n / xÃ³a áº£nh cÅ©ng khÃ´ng cháº¡y. (Báº£n Chrome PWA thÃ¬ khÃ´ng bá»‹ vÃ¬ Chrome cÃ³ dialog riÃªng.)
### CÃ¡ch sá»­a (web-only, khÃ´ng cáº§n build láº¡i APK)
- Bá» háº³n `prompt/confirm/alert`, thay báº±ng **dialog trong trang** `<dialog id="dlg">` + 2 hÃ m `askText(title, value)` (nháº­p tÃªn) vÃ  `askConfirm(title, msg, okLabel)` (xÃ¡c nháº­n xÃ³a) tráº£ Promise, cÃ³ nÃºt Há»§y/OK, Enter Ä‘á»ƒ OK, Esc = há»§y.
- Thay 4 chá»—: thÃªm mÃ´n, Ä‘á»•i tÃªn mÃ´n, xÃ³a mÃ´n, xÃ³a áº£nh. `alert` lá»—i PDF â†’ `hint()` (toast).
- TÄƒng `V` trong `sw.js` v2 â†’ **v3**. APK v1.0/v1.1 load URL live nÃªn tá»± nháº­n web má»›i (má»Ÿ app 2 láº§n cho SW cáº­p nháº­t); khÃ´ng cáº§n build APK má»›i.
### CÃ¡c bÆ°á»›c
- [x] Cáº­p nháº­t Note.
- [x] Sá»­a `index.html`: CSS `#dlg` + `::backdrop`, HTML `<dialog id="dlg">` (form method=dialog; nÃºt Há»§y `type=button` gá»i `dlg.close('cancel')`, nÃºt LÆ°u `type=submit value="ok"`; input `enterkeyhint="done"`), JS `askText(title, value)` / `askConfirm(title, msg, okLabel)` tráº£ Promise (chá»‰ cháº¥p nháº­n khi `dlg.returnValue === 'ok'`, Esc â†’ '' â†’ coi nhÆ° há»§y), thay 4 chá»—: thÃªm mÃ´n, Ä‘á»•i tÃªn mÃ´n, xÃ³a mÃ´n, xÃ³a áº£nh; `alert` lá»—i PDF â†’ `hint()`. `grep \b(prompt|confirm|alert)\(` = 0 káº¿t quáº£.
- [x] `sw.js`: `V` â†’ **'v3'**.
- [x] Test local Chrome headless (script `%TEMP%\pwa-test\dlg-test.mjs`, profile má»›i) â€” PASS háº¿t:
  - Báº¥m ï¼‹ MÃ´n má»›i â†’ dialog má»Ÿ, title "TÃªn mÃ´n má»›i", input hiá»‡n; báº¥m Há»§y â†’ dialog Ä‘Ã³ng, 0 mÃ´n.
  - Nháº­p "Giáº£i tÃ­ch 2" â†’ LÆ°u â†’ vÃ o mÃ´n, header "Giáº£i tÃ­ch 2", dialog Ä‘Ã³ng. (TÃªn cÃ³ dáº¥u OK.)
  - TÃªn toÃ n khoáº£ng tráº¯ng â†’ khÃ´ng táº¡o mÃ´n.
  - âœï¸ Ä‘á»•i tÃªn â†’ dialog "Äá»•i tÃªn mÃ´n", input Ä‘iá»n sáºµn tÃªn cÅ© â†’ sá»­a "Giáº£i tÃ­ch 3" â†’ LÆ°u â†’ tÃªn Ä‘á»•i.
  - XÃ³a áº£nh: viewer â†’ XÃ³a áº£nh â†’ dialog "XÃ³a áº£nh?" (input áº©n) â†’ Há»§y â†’ áº£nh cÃ²n; OK â†’ áº£nh bá»‹ xÃ³a, viewer Ä‘Ã³ng, mÃ´n rá»—ng.
  - XÃ³a mÃ´n: dialog "XÃ³a mÃ´n?" msg cÃ³ tÃªn mÃ´n + sá»‘ áº£nh â†’ OK â†’ vá» trang chá»§ rá»—ng.
  - áº¢nh chá»¥p dialog: bá»‘ cá»¥c gá»n (tiÃªu Ä‘á», Ã´ nháº­p, Há»§y / LÆ°u).
- [x] Commit + push web v3 (`ba17b70`, khÃ´ng Ä‘á»•i APK: APK tá»± nháº­n web má»›i). Äá»£i Pages build (~2-3 phÃºt, cÃ³ lÃºc lÃ¢u hÆ¡n) rá»“i kiá»ƒm live: `askConfirm` cÃ³, khÃ´ng cÃ²n `prompt(`, `sw.js` V='v3' â†’ **Ä‘Ã£ live**. Ghi chÃº: náº¿u Pages káº¹t "building" lÃ¢u, gá»i `gh api -X POST repos/hlovet2910-droid/on-tap-anh/pages/builds` Ä‘á»ƒ rebuild.
- LÆ°u Ã½ cho user: trÃªn APK, sau khi web v3 lÃªn Pages cáº§n **má»Ÿ app khi cÃ³ máº¡ng 2 láº§n** (láº§n 1 táº£i SW v3, láº§n 2 dÃ¹ng index.html má»›i) hoáº·c vuá»‘t táº¯t app rá»“i má»Ÿ láº¡i.

## ÄÃƒ XONG (2026-12-20): xuáº¥t toÃ n bá»™ áº£nh 1 mÃ´n thÃ nh 1 file PDF Ä‘á»ƒ Ä‘Æ°a AI Ä‘á»c 1 láº§n
User: "cÃ³ tÃ­nh nÄƒng táº£i 1 láº§n toÃ n bá»™ áº£nh thÃ nh 1 file Ä‘á»ƒ AI Ä‘á»c toÃ n bá»™ 1 láº§n chÆ°a" â†’ ÄÃƒ CÃ“ (v1.1).
### Thiáº¿t káº¿ chá»‘t
- Xuáº¥t **1 file PDF nhiá»u trang** (AI chat nÃ o cÅ©ng Ä‘á»c Ä‘Æ°á»£c 1 file PDF: ChatGPT, Gemini, Claude), thay vÃ¬ ZIP (nhiá»u AI khÃ´ng Ä‘á»c Ä‘Æ°á»£c ZIP).
- NÃºt **"â¤“ PDF"** trong header mÃ n hÃ¬nh mÃ´n (chá»‰ hiá»‡n khi mÃ´n cÃ³ áº£nh).
- Má»—i áº£nh = 1 trang PDF, **xáº¿p theo thá»© tá»± cÅ© â†’ má»›i** (Ä‘Ãºng thá»© tá»± bÃ i giáº£ng). áº¢nh scale tá»‘i Ä‘a rá»™ng 1600px, JPEG quality 0.9 (Ä‘á»§ nÃ©t cho AI Ä‘á»c chá»¯, file gá»n).
- áº¢nh nÃ o cÃ³ **ghi chÃº** â†’ váº½ thÃªm pháº§n ghi chÃº (chá»¯ Ä‘en ná»n tráº¯ng, font sans-serif, tá»± xuá»‘ng dÃ²ng, 26px) ná»‘i bÃªn dÆ°á»›i áº£nh **trong cÃ¹ng trang JPEG** (khá»i pháº£i nhÃºng font Unicode vÃ o PDF).
- Tá»± viáº¿t PDF writer báº±ng JS thuáº§n (khÃ´ng thÆ° viá»‡n): PDF 1.4, má»—i trang 3 object (Page, Contents, Image DCTDecode), xref table chuáº©n, `/Filter /DCTDecode`.
- Xuáº¥t xong hiá»‡n thanh dÆ°á»›i cÃ¹ng: **"LÆ°u vá» mÃ¡y"** + **"Chia sáº»"** (náº¿u mÃ¡y há»— trá»£ Web Share) + âœ•. 
  - Web/Chrome: `a.download` blob.
  - APK (WebView): `a.download` blob KHÃ”NG cháº¡y â†’ thÃªm **JS bridge `AndroidSave`** trong `MainActivity.java`: `begin(name)` má»Ÿ MediaStore Downloads (API 29+; API 24-28 ghi vÃ o `Android/data/com.hlovet.ontap/files/Download/`), `write(base64)` ghi chunk 192KB, `end()` Ä‘Ã³ng vÃ  tráº£ Ä‘Æ°á»ng dáº«n.
- TÃªn file: `OnTap-<tÃªn mÃ´n Ä‘Ã£ bá» dáº¥u/kÃ½ tá»± láº¡>-<yyyyMMdd>-<N>anh.pdf`.
- File tÃªn cÃ³ dáº¥u tiáº¿ng Viá»‡t cho AI Ä‘á»c váº«n Ä‘Æ°á»£c nhÆ°ng bá» dáº¥u cho cháº¯c.

### CÃ¡c bÆ°á»›c (Táº¤T Cáº¢ XONG)
- [x] Cáº­p nháº­t Note.
- [x] Sá»­a `index.html`: nÃºt `â¤“ PDF` trong header (id `expPdf`, chá»‰ hiá»‡n khi mÃ´n cÃ³ áº£nh), `wrapLines`, `imgToJpeg`, `buildPdf`, `pdfName`, `exportPdf` (gÃ¡n `$('#expPdf').onclick`), thanh `#pdfbar` (LÆ°u vá» mÃ¡y / Chia sáº» / âœ•), gá»i bridge `AndroidSave.begin/write/end` (chunk base64 192KB) náº¿u cÃ³, khÃ´ng cÃ³ thÃ¬ `a.download` blob. CSS `#pdfbar` cá»‘ Ä‘á»‹nh dÆ°á»›i cÃ¹ng. áº¨n `#expPdf`/`#pdfbar` khi vá» trang chá»§ hoáº·c Ä‘á»•i mÃ´n.
- [x] `sw.js`: `V` 'v1' â†’ **'v2'** (Ä‘iá»‡n thoáº¡i nháº­n báº£n web má»›i).
- [x] `MainActivity.java`: thÃªm `web.addJavascriptInterface(new Bridge(), "AndroidSave")`; `Bridge` cÃ³ `begin(name)` (API 29+: MediaStore Downloads/RELATIVE_PATH Downloads; API 24-28: `getExternalFilesDir(DIRECTORY_DOWNLOADS)`), `write(base64)`, `end()` tráº£ Ä‘Æ°á»ng dáº«n; tÃªn file Ä‘Æ°á»£c lá»c `[^A-Za-z0-9._-]` â†’ `_`. Manifest: versionCode 2, versionName 1.1.
- [x] Test local báº±ng Chrome headless má»›i (script `%TEMP%\pwa-test\pdf-test.mjs` + `checkpdf.py`, profile táº¡m má»›i, `Browser.setDownloadBehavior` vÃ o `%TEMP%\pwa-test\dl`):
  - ChÆ°a cÃ³ áº£nh: nÃºt PDF áº©n. Up 3 áº£nh: nÃºt PDF hiá»‡n.
  - Ghi chÃº cho `bai-2`, `bai-3` â†’ báº¥m `â¤“ PDF` â†’ thanh "PDF xong: 3 áº£nh Â· 0.1 MB", busy áº©n.
  - Báº¥m "LÆ°u vá» mÃ¡y" â†’ táº£i vá» `OnTap-Giai-tich-2-20261220-3anh.pdf` (133,790 bytes; tÃªn mÃ´n cÃ³ dáº¥u â†’ bá» dáº¥u thÃ nh `Giai-tich-2`).
  - Kiá»ƒm PDF báº±ng Python thuáº§n + pypdf: header `%PDF-1.4`, cÃ³ `%%EOF`, `startxref` trá» Ä‘Ãºng `xref`, **12 object, 0 offset sai**, **3 trang / 3 áº£nh DCTDecode**, Ä‘á»™ dÃ i stream khá»›p, JPEG káº¿t thÃºc `FFD9`, MediaBox trang khÃ´ng ghi chÃº 595.28Ã—793.71, trang cÃ³ ghi chÃº cao hÆ¡n (845.3). pypdf Ä‘á»c Ä‘Æ°á»£c 3 trang.
  - TrÃ­ch JPEG tá»«ng trang ra xem báº±ng máº¯t: trang 2 lÃ  áº£nh `bai-2` + dÃ²ng ghi chÃº "Bai 2: gioi han va lien tuc" váº½ Ä‘Ãºng dÆ°á»›i áº£nh, ná»n tráº¯ng chá»¯ Ä‘en. Thá»© tá»± trang Ä‘Ãºng cÅ© â†’ má»›i (bai-1, bai-2, bai-3). áº¢nh mÃ n hÃ¬nh thanh pdfbar á»•n.
- [x] Build láº¡i APK: `OnTap-v1.1.apk` **25,386 bytes** (versionCode 2 / versionName 1.1, cÃ¹ng cert SHA-256 `f906...3309`), `apksigner verify -v` OK (v2+v3), `aapt2 dump badging` Ä‘Ãºng; `classes.dex` cÃ³ chuá»—i `AndroidSave`. ÄÃ£ táº¡o release **`apk-v1.1`** (link tráº£ 200).
- [x] Commit + push web v2 + android v1.1 + Note.md.

### CÃ¡ch dÃ¹ng tÃ­nh nÄƒng xuáº¥t PDF (cho user)
1. Má»Ÿ app (APK v1.1 hoáº·c báº£n web Ã­t nháº¥t v2) â†’ vÃ o mÃ´n â†’ báº¥m **`â¤“ PDF`**.
2. Äá»£i "Äang táº¡o PDF i/Nâ€¦" â†’ hiá»‡n thanh **"PDF xong: N áº£nh Â· x MB"**.
3. Báº¥m **LÆ°u vá» mÃ¡y** â†’ APK lÆ°u vÃ o `Downloads/OnTap-<mon>-<ngÃ y>-<N>anh.pdf`; trÃªn Chrome thÃ¬ táº£i vá» thÆ° má»¥c Downloads. (á»ž Chrome Android cÃ²n cÃ³ nÃºt **Chia sáº»** Ä‘á»ƒ gá»­i tháº³ng file cho app AI.)
4. Má»Ÿ app AI (ChatGPT / Gemini) â†’ Ä‘Ã­nh kÃ¨m file PDF vá»«a lÆ°u â†’ yÃªu cáº§u "tÃ³m táº¯t ná»™i dung Ã´n thi tá»« cÃ¡c áº£nh bÃ i giáº£ng nÃ y".
- Ghi chÃº tá»«ng áº£nh Ä‘Ã£ gÃµ trong app sáº½ Ä‘Æ°á»£c in kÃ¨m ngay dÆ°á»›i áº£nh tÆ°Æ¡ng á»©ng trong PDF.
- áº¢nh trong PDF: rá»™ng tá»‘i Ä‘a 1600px, JPEG q0.9 (Æ°á»›t ~40-60KB/trang áº£nh chá»¥p slide; áº£nh chá»¥p Ä‘iá»‡n thoáº¡i lá»›n hÆ¡n nhiá»u, Æ°á»›c 200-500KB/trang) â†’ 50 áº£nh ~ 10-25MB.
- Giá»›i háº¡n: áº£nh ráº¥t dÃ i (screenshot dÃ i) sáº½ thÃ nh trang PDF ráº¥t dÃ i; chÆ°a cÃ³ tÃ¹y chá»n chia nhá» PDF theo sá»‘ trang; WebView APK khÃ´ng cÃ³ nÃºt Chia sáº» (tá»± áº©n) â€” pháº£i LÆ°u vá» mÃ¡y rá»“i Ä‘Ã­nh kÃ¨m tay.

## ÄÃƒ XONG (2026-12-20): Ä‘Ã³ng gÃ³i thÃªm file APK, bÃªn trong váº«n lÃ  web â€” tag `apk-v1.0`
User há»i: "cÃ³ cÃ¡ch nÃ o trá»±c tiáº¿p táº£i file apk nhÆ°ng bÃªn trong váº«n lÃ  web khÃ´ng" â†’ CÃ“: bá»c web báº±ng **Android WebView** (1 Activity, load tháº³ng URL GitHub Pages).

### PhÆ°Æ¡ng Ã¡n chá»‘t
- APK = 1 `MainActivity` Java má»Ÿ WebView load `https://hlovet2910-droid.github.io/on-tap-anh/` (JS + DOM storage + database báº­t). Web Æ°u tiÃªn lÃ  URL live â†’ sá»­a web trÃªn GitHub lÃ  app tá»± cáº­p nháº­t, khÃ´ng cáº§n build láº¡i APK. Offline nhá» service worker cÃ³ sáºµn. NÃºt Back Android: `webView.canGoBack()` â†’ `goBack()`, háº¿t thÃ¬ thoÃ¡t.
- **KhÃ´ng dÃ¹ng Gradle** (náº·ng, cáº§n táº£i nhiá»u). Build raw báº±ng SDK tools: `aapt2` (compile/link res + manifest + android.jar) â†’ `javac` â†’ `d8` â†’ Ä‘Ã³ng gÃ³i classes.dex â†’ `zipalign` â†’ `apksigner`.
- KÃ½ APK báº±ng **keystore riÃªng** (khÃ´ng pháº£i debug key) Ä‘á»ƒ sau nÃ y cÃ i Ä‘Ã¨ báº£n má»›i giá»¯ nguyÃªn dá»¯ liá»‡u. Keystore + máº­t kháº©u Ä‘á»ƒ **ngoÃ i repo** (repo public!): `C:\Users\ASUS\android-keys\` (file `ontap.keystore` + `password.txt`).
- MÃ´i trÆ°á»ng: JDK 21 cÃ³ sáºµn (`JAVA_HOME`). ChÆ°a cÃ³ Android SDK â†’ táº£i cmdline-tools vÃ o `C:\Users\ASUS\AppData\Local\Android\Sdk`, cÃ i `platforms;android-35` + `build-tools;35.0.0`. KhÃ´ng cÃ³ Android Studio/emulator â†’ khÃ´ng test cháº¡y tháº­t trÃªn mÃ¡y áº£o Ä‘Æ°á»£c, chá»‰ kiá»ƒm báº±ng `aapt2 dump badging` + `apksigner verify` + xem cáº¥u trÃºc zip.
- Ko dÃ¹ng GitHub Actions vÃ¬ token `gh` thiáº¿u scope `workflow`.
- **Dá»¯ liá»‡u**: WebView cÃ³ kho IndexedDB RIÃŠNG, tÃ¡ch khá»i Chrome (báº£n PWA cÃ i tá»« Chrome khÃ´ng tháº¥y áº£nh cá»§a APK vÃ  ngÆ°á»£c láº¡i). CÃ i Ä‘Ã¨ báº£n APK má»›i (cÃ¹ng keystore) giá»¯ dá»¯ liá»‡u; gá»¡ app lÃ  máº¥t. NÃªn chá»n 1 trong 2 (khuyÃªn dÃ¹ng APK) Ä‘á»ƒ up áº£nh.
- Háº¡n cháº¿ WebView: `navigator.share` khÃ´ng cÃ³ (nÃºt Chia sáº» tá»± áº©n), nÃºt "Táº£i xuá»‘ng" (blob `a.download`) khÃ´ng cháº¡y náº¿u khÃ´ng thÃªm DownloadListener â†’ Ä‘á»ƒ sau, ghi nháº­n.
- PhÃ¡t hÃ nh: Ä‘Æ°a APK lÃªn GitHub **Release** cá»§a repo `on-tap-anh` (tag `v1-apk`) Ä‘á»ƒ cÃ³ link táº£i trá»±c tiáº¿p; Ä‘á»“ng thá»i giá»¯ file trong thÆ° má»¥c dá»± Ã¡n (vd `apk/OnTap-v1.apk`, gitignore hay khÃ´ng tÃ¹y dung lÆ°á»£ng â€” APK nhá» thÃ¬ Ä‘á»ƒ luÃ´n cÅ©ng Ä‘Æ°á»£c; náº¿u commit APK thÃ¬ má»—i láº§n build láº¡i pháº£i tÄƒng version).

### CÃ¡c bÆ°á»›c
- [x] Cáº­p nháº­t Note.md.
- [x] CÃ i Android SDK vÃ o `C:\Users\ASUS\AppData\Local\Android\Sdk`: cmdline-tools latest (143MB, tá»« `dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip`), cháº¥p nháº­n license, cÃ i `platforms;android-35` + `build-tools;35.0.0` (cÃ³ `aapt2.exe`, `d8.bat`, `zipalign.exe`, `apksigner.bat`, `lib/d8.jar`, `lib/apksigner.jar`, `platforms/android-35/android.jar`). JDK 21 sáºµn cÃ³ á»Ÿ `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot`.
- [x] Táº¡o project raw trong `android/`: `AndroidManifest.xml` (package `com.hlovet.ontap`, versionCode 1 / versionName 1.0, minSdk 24, targetSdk 34 â€” cá»‘ Ã½ khÃ´ng lÃªn 35 vÃ¬ Android 15 Ã©p edge-to-edge lÃ m WebView Ä‘Ã¨ lÃªn status bar), `src/com/hlovet/ontap/MainActivity.java`, `res/values/{strings,styles}.xml`, `res/mipmap-{mdpi..xxxhdpi}/ic_launcher.png` (48/72/96/144/192, resize tá»« icon-512.png), `android/.gitignore`.
  - `MainActivity`: WebView ná»n `#0f1117`, JS + DOM storage + database báº­t, táº¯t file/content access, link ngoÃ i má»Ÿ báº±ng trÃ¬nh duyá»‡t; `onBackPressed` gá»i JS: náº¿u `#viewer` Ä‘ang má»Ÿ thÃ¬ báº¥m `#vclose` Ä‘Ã³ng viewer, khÃ´ng thÃ¬ `web.goBack()`, háº¿t thÃ¬ thoÃ¡t app; `onSaveInstanceState` lÆ°u state WebView.
- [x] Keystore riÃªng: `C:\Users\ASUS\android-keys\ontap.keystore` (alias `ontap`, RSA 2048, háº¡n 10000 ngÃ y, máº­t kháº©u random á»Ÿ `C:\Users\ASUS\android-keys\password.txt`, KHÃ”NG náº±m trong repo). SHA-256 cert: `f906969da96fce6a560730a9f316937e42e118b588c8901c644588d778853309`.
- [x] `android/build.ps1`: aapt2 compile/link â†’ javac (source/target 8) â†’ d8 â†’ `jar --update` thÃªm classes.dex â†’ zipalign â†’ apksigner sign â†’ copy ra `apk/OnTap-v<VersionName>.apk`. CÃ³ tham sá»‘ `-VersionCode`, `-VersionName`.
  - **Báº«y Ä‘Ã£ gáº·p:** `aapt2.exe` vÃ  `apksigner.bat` (Java) KHÃ”NG chá»‹u Ä‘Æ°á»ng dáº«n cÃ³ dáº¥u tiáº¿ng Viá»‡t ("App lÆ°u ná»™i dung há»c") â†’ script copy source sang `%TEMP%\ontap-android-build\proj` (ASCII) Ä‘á»ƒ build, kÃ½ á»Ÿ `%TEMP%\ontap-android-build\out.apk` rá»“i `Copy-Item` ra `apk/` (PowerShell copy Ä‘Æ°á»£c Unicode).
- [x] Build thÃ nh cÃ´ng: `apk/OnTap-v1.0.apk` â€” **21 KB** (ráº¥t nhá» vÃ¬ khÃ´ng nhÃºng web, chá»‰ WebView load URL live).
  - `aapt2 dump badging`: package `com.hlovet.ontap` versionCode 1 versionName 1.0, minSdk 24, targetSdk 34, label "Ã”n táº­p", launchable-activity `com.hlovet.ontap.MainActivity`, quyá»n INTERNET.
  - `apksigner verify -v`: Verifies; v2 true, v3 true (v1 false â€” khÃ´ng sao vÃ¬ minSdk 24 dÃ¹ng v2+). LÆ°u Ã½: verify/sign pháº£i cháº¡y trÃªn báº£n copy á»Ÿ Ä‘Æ°á»ng dáº«n ASCII (báº£n trong `apk/` cÃ³ dáº¥u tiáº¿ng Viá»‡t nÃªn apksigner khÃ´ng Ä‘á»c Ä‘Æ°á»£c).
  - Zip cÃ³: `AndroidManifest.xml`, `resources.arsc`, 5 icon mipmap, `classes.dex` (4992 bytes), META-INF signature.
- [x] Táº¡o GitHub Release tag **`apk-v1.0`** + upload `OnTap-v1.0.apk`:
  - Trang release: https://github.com/hlovet2910-droid/on-tap-anh/releases/tag/apk-v1.0
  - **Link táº£i trá»±c tiáº¿p APK:** https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.0/OnTap-v1.0.apk
  - ÄÃ£ kiá»ƒm: `curl -sIL` â†’ 200; táº£i vá» Ä‘á»§ 21,287 bytes, SHA-256 trÃ¹ng khá»›p file local.
- [x] Commit + push `android/`, `.gitignore`, `Note.md` (commit "android: WebView APK wrapper (raw build script) + release v1.0"). Keystore + máº­t kháº©u + `apk/` KHÃ”NG push.
- [x] **XONG v1 APK.** ChÆ°a test cÃ i trÃªn Ä‘iá»‡n thoáº¡i/emulator tháº­t (mÃ¡y khÃ´ng cÃ³ Android Studio/emulator) â†’ chá» user cÃ i thá»­ vÃ  bÃ¡o lá»—i.

### CÃ¡ch build láº¡i APK khi cáº§n (vd sá»­a MainActivity, Ä‘á»•i version)
```
powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\ASUS\Downloads\App lÆ°u ná»™i dung há»c\android\build.ps1" -VersionCode 2 -VersionName 1.1
```
â†’ ra `apk\OnTap-v1.1.apk`. Up release má»›i:
```
gh release create apk-v1.1 "apk\OnTap-v1.1.apk" --title "APK v1.1" --notes "..."
```
**Báº¯t buá»™c** dÃ¹ng cÃ¹ng keystore `C:\Users\ASUS\android-keys\ontap.keystore` (+ `password.txt`) Ä‘á»ƒ báº£n má»›i cÃ i Ä‘Ã¨ Ä‘Æ°á»£c vÃ  giá»¯ dá»¯ liá»‡u. Máº¥t keystore = khÃ´ng cáº­p nháº­t Ä‘Ã¨ Ä‘Æ°á»£c ná»¯a (pháº£i gá»¡ app â†’ máº¥t dá»¯ liá»‡u). KhÃ´ng Ä‘á»•i web thÃ¬ khÃ´ng cáº§n build láº¡i APK: APK load URL live, sá»­a web trÃªn GitHub Pages lÃ  app tá»± nháº­n.

## Sáº½ lÃ m
- [ ] User test trÃªn Ä‘iá»‡n thoáº¡i tháº­t: cÃ i PWA, táº¡o mÃ´n, up áº£nh tá»« thÆ° viá»‡n/camera, ghi chÃº, táº¯t máº¡ng má»Ÿ láº¡i xem cÃ²n cháº¡y khÃ´ng.
- [ ] (Sau, Æ°u tiÃªn tháº¥p) TÃ­nh nÄƒng AI trong app: dÃ¡n Gemini API key, báº¥m 1 nÃºt Ä‘á»c toÃ n bá»™ áº£nh cá»§a mÃ´n â†’ tÃ³m táº¯t Ã´n thi. **User Ä‘Ã£ cÃ³ cÃ¡ch thay tháº¿: xuáº¥t PDF (v1.1) rá»“i Ä‘Æ°a file cho AI ngoÃ i â€” chá»‰ lÃ m náº¿u user váº«n muá»‘n AI trong app.** (HÆ°á»›ng: gá»i `generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent` vá»›i inline_data base64; key lÆ°u localStorage.)
- [ ] (Sau) Xuáº¥t/nháº­p toÃ n bá»™ dá»¯ liá»‡u (backup) phÃ²ng khi xÃ³a trÃ¬nh duyá»‡t máº¥t áº£nh â€” nÃªn lÃ m trÆ°á»›c khi dÃ¹ng tháº­t nhiá»u.
- [x] (Xong á»Ÿ APK) NÃºt Back Android khi Ä‘ang má»Ÿ áº£nh to: `onBackPressed` trong `MainActivity` gá»i JS Ä‘Ã³ng `#viewer` trÆ°á»›c, rá»“i `web.goBack()`, háº¿t lá»‹ch sá»­ má»›i thoÃ¡t app. (Báº£n PWA Chrome thÃ¬ váº«n vá» trang chá»§ â€” cháº¥p nháº­n.)
- [x] (Xong á»Ÿ APK v1.3 + web v5) Chá»¥p áº£nh trá»±c tiáº¿p trong app: nÃºt ðŸ“· â†’ `ACTION_IMAGE_CAPTURE` + `PhotoProvider` (content:// tá»± viáº¿t, khÃ´ng cáº§n AndroidX) â†’ áº£nh lÆ°u vÃ o mÃ´n Ä‘ang má»Ÿ; áº£nh táº¡m trong `cacheDir/photos` tá»± dá»n sau 1 ngÃ y.
- [ ] (Sau) APK: nÃºt "Táº£i xuá»‘ng" 1 áº£nh trong viewer (blob `a.download`) chÆ°a cháº¡y trong WebView â€” cáº§n DownloadListener + bridge tÆ°Æ¡ng tá»± `AndroidSave`.

## CÃ¡ch cháº¡y local (PC)
```
cd "C:\Users\ASUS\Downloads\App lÆ°u ná»™i dung há»c"
python -m http.server 8080
```
Má»Ÿ `http://localhost:8080` (localhost Ä‘Æ°á»£c tÃ­nh lÃ  HTTPS nÃªn service worker + cÃ i PWA cháº¡y Ä‘Æ°á»£c).

## CÃ¡ch cÃ i lÃªn Android â€” CÃCH A: file APK (khuyÃªn dÃ¹ng)
1. Má»Ÿ link táº£i trÃªn Ä‘iá»‡n thoáº¡i: **https://github.com/hlovet2910-droid/on-tap-anh/releases/download/apk-v1.4/OnTap-v1.4.apk** (báº£n má»›i nháº¥t: chá»n áº£nh + **chá»¥p áº£nh báº±ng camera** + xuáº¥t PDF; náº¿u Ä‘Ã£ cÃ i báº£n cÅ© thÃ¬ cÃ i Ä‘Ã¨ lÃªn, giá»¯ nguyÃªn dá»¯ liá»‡u) â†’ táº£i vá» â†’ má»Ÿ file â†’ cho phÃ©p "CÃ i Ä‘áº·t á»©ng dá»¥ng tá»« nguá»“n nÃ y" (Chrome/Files) â†’ CÃ i Ä‘áº·t. (Android 7.0 trá»Ÿ lÃªn.) CÃ¡c báº£n cÅ©: `.../apk-v1.2/OnTap-v1.2.apk`, `.../apk-v1.1/OnTap-v1.1.apk`, `.../apk-v1.0/OnTap-v1.0.apk`.
2. Má»Ÿ app **"Ã”n táº­p"** (icon cuá»‘n sÃ¡ch tÃ­m) â€” láº§n Ä‘áº§u cáº§n cÃ³ máº¡ng Ä‘á»ƒ táº£i web; sau Ä‘Ã³ offline váº«n cháº¡y nhá» service worker.
3. Báº¥m **"ï¼‹ MÃ´n má»›i"** â†’ nháº­p tÃªn mÃ´n â†’ **"ï¼‹ áº¢nh"** Ä‘á»ƒ thÃªm áº£nh (chá»n nhiá»u áº£nh, hoáº·c chá»¥p áº£nh má»›i).
4. **QUAN TRá»ŒNG:** kho áº£nh cá»§a APK náº±m riÃªng trong app (WebView), KHÃ”NG dÃ¹ng chung vá»›i báº£n Chrome PWA. NÃªn chá»n 1 cÃ¡ch Ä‘á»ƒ up áº£nh (khuyÃªn dÃ¹ng APK). CÃ i Ä‘Ã¨ APK má»›i (cÃ¹ng keystore) giá»¯ nguyÃªn dá»¯ liá»‡u; gá»¡ app/xÃ³a dá»¯ liá»‡u app = máº¥t áº£nh.
5. Trong APK: nÃºt Back Android khi Ä‘ang xem áº£nh sáº½ **Ä‘Ã³ng áº£nh** (khÃ´ng thoÃ¡t app); nÃºt "Chia sáº»" tá»± áº©n (WebView khÃ´ng há»— trá»£); nÃºt "Táº£i xuá»‘ng" tá»«ng áº£nh chÆ°a hoáº¡t Ä‘á»™ng trong APK (nÃºt **â¤“ PDF â†’ LÆ°u vá» mÃ¡y** thÃ¬ cháº¡y Ä‘Æ°á»£c nhá» bridge `AndroidSave`).
6. Xuáº¥t PDF Ä‘á»ƒ Ä‘Æ°a AI: vÃ o mÃ´n â†’ **â¤“ PDF** â†’ **LÆ°u vá» mÃ¡y** â†’ file á»Ÿ `Downloads/OnTap-<mon>-<ngÃ y>-<N>anh.pdf` â†’ má»Ÿ ChatGPT/Gemini Ä‘Ã­nh kÃ¨m file Ä‘Ã³.

## CÃ¡ch cÃ i lÃªn Android â€” CÃCH B: PWA qua Chrome (báº£n cÅ©, váº«n dÃ¹ng Ä‘Æ°á»£c)
1. Má»Ÿ **https://hlovet2910-droid.github.io/on-tap-anh/** báº±ng **Chrome** trÃªn Ä‘iá»‡n thoáº¡i.
2. Menu â‹® â†’ **"ThÃªm vÃ o mÃ n hÃ¬nh chÃ­nh"** â†’ **"CÃ i Ä‘áº·t"** (hoáº·c "CÃ i Ä‘áº·t á»©ng dá»¥ng").
3. Má»Ÿ app tá»« mÃ n hÃ¬nh chÃ­nh â†’ báº¥m **"ï¼‹ MÃ´n má»›i"** Ä‘á»ƒ táº¡o mÃ´n Ä‘áº§u tiÃªn â†’ **"ï¼‹ áº¢nh"** Ä‘á»ƒ táº£i áº£nh lÃªn.
4. Dá»¯ liá»‡u lÆ°u trong Chrome cá»§a mÃ¡y Ä‘iá»‡n thoáº¡i Ä‘Ã³ (tÃ¡ch riÃªng khá»i APK). DÃ¹ng trÃªn mÃ¡y khÃ¡c sáº½ lÃ  kho trá»‘ng riÃªng.

## CÃ¡ch cáº­p nháº­t code sau nÃ y
```
cd "C:\Users\ASUS\Downloads\App lÆ°u ná»™i dung há»c"
# sá»­a index.html ... rá»“i TÄ‚NG V trong sw.js (vd 'v1' -> 'v2')
git add -A
git commit -m "mo ta thay doi"
git push
```
Pages tá»± build láº¡i sau ~1 phÃºt. TrÃªn Ä‘iá»‡n thoáº¡i: má»Ÿ app 2 láº§n (hoáº·c Ä‘Ã³ng háº³n rá»“i má»Ÿ láº¡i) Ä‘á»ƒ nháº­n báº£n má»›i.
Lá»‡nh test nhanh: má»Ÿ local báº±ng python http.server rá»“i kiá»ƒm tra; hoáº·c Ä‘á»£i 1 phÃºt rá»“i má»Ÿ link live.

## LÆ°u Ã½ / rá»§i ro
- áº¢nh náº±m trong IndexedDB cá»§a trÃ¬nh duyá»‡t: náº¿u user xÃ³a dá»¯ liá»‡u Chrome / gá»¡ app thÃ¬ máº¥t áº£nh. ChÆ°a cÃ³ backup â†’ náº±m trong "Sáº½ lÃ m".
- NÃºt Back cá»§a Android khi Ä‘ang má»Ÿ áº£nh to: hiá»‡n sáº½ vá» trang chá»§ (chÆ°a cháº·n) â€” cháº¥p nháº­n á»Ÿ v1.
- SW lÃ  cache-first: sau khi deploy báº£n má»›i, Ä‘iá»‡n thoáº¡i cÃ³ thá»ƒ cáº§n má»Ÿ app 2 láº§n (láº§n 1 cÃ i SW má»›i, láº§n 2 nháº­n code má»›i) trá»« khi tÄƒng `V` Ä‘Ãºng cÃ¡ch.
- Repo GitHub lÃ  **public** â†’ code vÃ  file `Note.md` ai cÅ©ng xem Ä‘Æ°á»£c. KhÃ´ng Ä‘á»ƒ API key hay dá»¯ liá»‡u cÃ¡ nhÃ¢n vÃ o Note.md. (áº¢nh há»c táº­p khÃ´ng náº±m trÃªn GitHub, chá»‰ náº±m trong mÃ¡y user.)
- `git` trÃªn Windows cáº£nh bÃ¡o LFâ†’CRLF khi commit, vÃ´ háº¡i, bá» qua.
