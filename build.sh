#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/android/jdk17}"
SDK="${ANDROID_SDK_ROOT:-$HOME/workspace/tools/android/sdk}"
BT="$SDK/build-tools/34.0.0"; ANDROID_JAR="$SDK/platforms/android-34/android.jar"
export PATH="$JAVA_HOME/bin:$PATH"
OUT="${1:-../Meowney-v1.5.apk}"; BUILD=build
rm -rf "$BUILD"; mkdir -p "$BUILD/compiled" "$BUILD/classes" "$BUILD/dex" "$BUILD/aar" "$BUILD/apkextra"
# extract AARs
for a in libs-deps/*.aar; do n=$(basename "$a" .aar); mkdir -p "$BUILD/aar/$n"; (cd "$BUILD/aar/$n" && unzip -qo "../../../$a"); done
# compile resources: app + AAR res
"$BT/aapt2" compile --dir res -o "$BUILD/compiled/app.zip"
RESZIPS="$BUILD/compiled/app.zip"
for d in "$BUILD"/aar/*/res; do if [ -d "$d" ]; then n=$(basename "$(dirname "$d")"); "$BT/aapt2" compile --dir "$d" -o "$BUILD/compiled/$n.zip" 2>/dev/null || true; [ -f "$BUILD/compiled/$n.zip" ] && RESZIPS="$RESZIPS $BUILD/compiled/$n.zip"; fi; done
"$BT/aapt2" link -o "$BUILD/unsigned.apk" -I "$ANDROID_JAR" --manifest AndroidManifest.xml $RESZIPS --auto-add-overlay --min-sdk-version 26 --target-sdk-version 34 --version-code 6 --version-name 1.5
# classpath
CP="$ANDROID_JAR"; for j in "$BUILD"/aar/*/classes.jar libs-deps/*.jar; do CP="$CP:$j"; done
find src -name "*.java" > "$BUILD/sources.txt"
javac --release 11 -encoding UTF-8 -cp "$CP" -d "$BUILD/classes" @"$BUILD/sources.txt"
# dex app + all jars
JARS=""; for j in "$BUILD"/aar/*/classes.jar libs-deps/*.jar; do JARS="$JARS $j"; done
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$BUILD/dex" $(find "$BUILD/classes" -name "*.class") $JARS
cd "$BUILD/dex" && zip -q ../unsigned.apk classes*.dex && cd ../..
# assets (font + mlkit models) and native libs
mkdir -p "$BUILD/apkextra/assets"
cp -r assets/* "$BUILD/apkextra/assets/" 2>/dev/null || true
for d in "$BUILD"/aar/*/assets; do [ -d "$d" ] && cp -r "$d"/* "$BUILD/apkextra/assets/" 2>/dev/null || true; done
for d in "$BUILD"/aar/*/jni; do if [ -d "$d" ]; then mkdir -p "$BUILD/apkextra/lib"; cp -r "$d"/arm64-v8a "$d"/x86_64 "$BUILD/apkextra/lib/" 2>/dev/null || true; fi; done
(cd "$BUILD/apkextra" && zip -qr ../unsigned.apk assets lib 2>/dev/null || zip -qr ../unsigned.apk assets)
"$BT/zipalign" -f 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
if [ ! -f release.keystore ]; then
  head -c 18 /dev/urandom | base64 | tr -d '/+=' > release-keystore.pass; chmod 600 release-keystore.pass
  PASS="$(cat release-keystore.pass)"
  keytool -genkeypair -keystore release.keystore -storepass "$PASS" -alias catatanstruk -keypass "$PASS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Catatan Struk,O=Zar,C=ID" >/dev/null 2>&1
fi
PASS="$(cat release-keystore.pass)"
"$BT/apksigner" sign --ks release.keystore --ks-pass "pass:$PASS" --key-pass "pass:$PASS" --out "$OUT" "$BUILD/aligned.apk"
ls -lh "$OUT"; "$BT/apksigner" verify --print-certs "$OUT" | head -3; "$BT/aapt2" dump badging "$OUT" | head -8
