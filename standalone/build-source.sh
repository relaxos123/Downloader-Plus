#!/bin/sh
set -eu
: "${ANDROID_JAR:?Set ANDROID_JAR to the Android 36 platform jar}"
: "${SIGNING_KEY:?Set SIGNING_KEY to your local keystore}"
: "${PASSWORD_FILE:?Set PASSWORD_FILE to the local password file}"
VCODE=$(sed -n 's/^versionCode=//p' app.properties | head -1)
VNAME=$(sed -n 's/^versionName=//p' app.properties | head -1)
VCODE=${VCODE:-1}
VNAME=${VNAME:-1.0}
mkdir -p build/gen build/classes build/dex
aapt2 compile --dir res -o build/res.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --min-sdk-version 29 --target-sdk-version 36 --version-code "$VCODE" --version-name "$VNAME" --java build/gen -o build/aligned.apk build/res.zip
javac --release 8 -cp "$ANDROID_JAR" -d build/classes java/com/buddyapps/downloaderplus/*.java build/gen/com/buddyapps/downloaderplus/R.java
d8 --release --min-api 29 --lib "$ANDROID_JAR" --output build/dex build/classes/com/buddyapps/downloaderplus/*.class
python3 -c 'import zipfile; z=zipfile.ZipFile("build/aligned.apk","a"); z.write("build/dex/classes.dex","classes.dex",zipfile.ZIP_DEFLATED); z.close()'
python3 package.py
zipalign -P 16 4 build/native.apk build/ready.apk
apksigner sign --ks "$SIGNING_KEY" --ks-pass "file:$PASSWORD_FILE" --out build/DownloaderPlus.apk build/ready.apk
apksigner verify build/DownloaderPlus.apk
