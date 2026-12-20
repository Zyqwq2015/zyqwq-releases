set -euo pipefail
version=$(node -p "require('./src-tauri/tauri.conf.json').version")
IFS=. read -r major minor patch <<< "$version"
(( minor < 1000 && patch < 1000 ))
code=$((major*1000000+minor*1000+patch))
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p out "$work/res/drawable" "$work/classes"
cp src-tauri/icons/icon.png "$work/res/drawable/icon.png"
aapt2 compile --dir "$work/res" -o "$work/res.zip"
aapt2 link -I "$jar" --manifest android/AndroidManifest.xml --version-code "$code" --version-name "$version" -o "$work/raw.apk" "$work/res.zip"
javac --release 8 -classpath "$jar" -d "$work/classes" android/Main.java
d8 --lib "$jar" --min-api 26 --output "$work" "$work"/classes/cn/zyqwq/app/*.class
zip -jq "$work/raw.apk" "$work/classes.dex"
zipalign -f 4 "$work/raw.apk" "$work/aligned.apk"
printf %s "$APK_KEY" | base64 -d > "$work/key.p12"
apksigner sign --ks "$work/key.p12" --ks-pass env:APK_PASS --out out/zyqwq-universal.apk "$work/aligned.apk"
apksigner verify out/zyqwq-universal.apk
