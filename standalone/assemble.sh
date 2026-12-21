set -eu
export PATH=/usr/lib/jvm/java-11-openjdk/bin:$PATH
bash /root/.agents/skills/android-app/build-apk.sh "$PWD"
python3 package.py
zipalign -P 16 4 build/native.apk build/ready.apk
apksigner sign --ks "$HOME/.buddy/keys/apps.jks" --ks-pass "file:$HOME/.buddy/keys/password" --out build/DownloaderPlus.apk build/ready.apk
apksigner verify build/DownloaderPlus.apk
