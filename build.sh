#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

JAVA_HOME="$PWD/tools/jdk"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
BT="$PWD/tools/android/android-14"
ANDROID_JAR="$PWD/tools/android/android-34/android.jar"
SRC="$PWD/app/src/main"
BUILD="$PWD/build"
OUT="$HOME/workspace/your_files/FyreBlack-Monitor.apk"

rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/dex" "$BUILD/gen"

"$BT/aapt2" compile --dir "$SRC/res" -o "$BUILD/compiled-res.zip"
"$BT/aapt2" link \
  -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$SRC/AndroidManifest.xml" \
  --java "$BUILD/gen" \
  "$BUILD/compiled-res.zip"

javac -encoding UTF-8 --release 11 -cp "$ANDROID_JAR" -d "$BUILD/classes" \
  "$SRC/java/com/fyreblack/monitor/MainActivity.java" \
  "$SRC/java/com/fyreblack/monitor/UpdateProvider.java" \
  "$BUILD/gen/com/fyreblack/monitor/R.java"

"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class')

cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/with-dex.apk" classes.dex)

"$BT/zipalign" -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

KEYSTORE="$PWD/fyreblack-debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -alias fyreblack \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass fyreblack -keypass fyreblack \
    -dname "CN=FyreBlack Monitor, O=FyreBlack, C=BR" >/dev/null
fi

mkdir -p "$(dirname "$OUT")"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass pass:fyreblack \
  --key-pass pass:fyreblack \
  --out "$OUT" \
  "$BUILD/aligned.apk"

"$BT/apksigner" verify --verbose "$OUT"
"$BT/aapt2" dump badging "$OUT" > "$BUILD/badging.txt"
head -8 "$BUILD/badging.txt"
ls -lh "$OUT"
sha256sum "$OUT"
