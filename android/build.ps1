# Build APK raw (không Gradle): aapt2 -> javac -> d8 -> dong goi -> zipalign -> apksigner.
# Dung: powershell -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 2 -VersionName 1.1
param([int]$VersionCode = 1, [string]$VersionName = "1.0")
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$root = Split-Path -Parent $here
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$bt = "$sdk\build-tools\35.0.0"
$androidJar = "$sdk\platforms\android-35\android.jar"
$keyDir = "$env:USERPROFILE\android-keys"
$ks = "$keyDir\ontap.keystore"
$pw = (Get-Content "$keyDir\password.txt" -Raw).Trim()

# aapt2 khong doc duoc duong dan co dau tieng Viet -> copy source sang thu muc tam ASCII de build.
$b = "$env:TEMP\ontap-android-build"
Remove-Item -Recurse -Force $b -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force "$b\proj", "$b\gen", "$b\classes", "$b\dex", "$root\apk" | Out-Null
Copy-Item -Recurse "$here\res", "$here\src", "$here\AndroidManifest.xml" "$b\proj"

# 1. resources
& "$bt\aapt2.exe" compile --dir "$b\proj\res" -o "$b\res.zip"
if ($LASTEXITCODE) { throw "aapt2 compile failed" }

# 2. link -> base apk + R.java
& "$bt\aapt2.exe" link -o "$b\base.apk" -I "$androidJar" --manifest "$b\proj\AndroidManifest.xml" `
  -R "$b\res.zip" --java "$b\gen" --min-sdk-version 24 --target-sdk-version 34 `
  --version-code $VersionCode --version-name $VersionName --auto-add-overlay
if ($LASTEXITCODE) { throw "aapt2 link failed" }

# 3. java -> class
$srcs = @("$b\gen\com\hlovet\ontap\R.java") + @(Get-ChildItem "$b\proj\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac -source 8 -target 8 -Xlint:-options -nowarn -classpath "$androidJar" -d "$b\classes" @srcs
if ($LASTEXITCODE) { throw "javac failed" }

# 4. dex
$classes = Get-ChildItem "$b\classes\com\hlovet\ontap" -Filter *.class | ForEach-Object { $_.FullName }
& "$bt\d8.bat" --release --min-api 24 --lib "$androidJar" --output "$b\dex" @classes
if ($LASTEXITCODE) { throw "d8 failed" }

# 5. add classes.dex vao apk, align, sign
Copy-Item "$b\base.apk" "$b\unsigned.apk"
& jar --update --file "$b\unsigned.apk" -C "$b\dex" classes.dex
if ($LASTEXITCODE) { throw "jar update failed" }
& "$bt\zipalign.exe" -f -p 4 "$b\unsigned.apk" "$b\aligned.apk"
if ($LASTEXITCODE) { throw "zipalign failed" }
# apksigner (Java) cung khong chiu duong dan co dau tieng Viet -> ky o thu muc tam roi copy ra.
& "$bt\apksigner.bat" sign --ks "$ks" --ks-pass "pass:$pw" --key-pass "pass:$pw" --out "$b\out.apk" "$b\aligned.apk"
if ($LASTEXITCODE) { throw "apksigner failed" }
& "$bt\apksigner.bat" verify --print-certs "$b\out.apk" | Select-Object -First 3
$out = "$root\apk\OnTap-v$VersionName.apk"
Copy-Item "$b\out.apk" $out -Force
Write-Output "APK: $out ($([math]::Round((Get-Item $out).Length/1KB)) KB)"
