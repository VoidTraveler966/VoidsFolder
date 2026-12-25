#!/bin/bash
# Void's Folder'ı derler. Gerekenler: aapt, dalvik-exchange, zipalign, apksigner, JDK ve ANDROID_JAR (Android 13 çerçevesi).
# İmza Nokta ile aynı: ../nokta-launcher/imza
set -e -o pipefail
cd "$(dirname "$0")"
J=${ANDROID_JAR:-$HOME/tools/android.jar}
K=${ANAHTAR:-$PWD/../nokta-launcher/imza/nokta.jks}
rm -rf cikti; mkdir -p cikti/{gen,cls}
aapt package -f -m -M AndroidManifest.xml -S res -A assets -I "$J" -J cikti/gen -F cikti/ham.apk
javac -nowarn -encoding UTF-8 --release 8 -cp "$J" -d cikti/cls $(find src cikti/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=cikti/classes.dex cikti/cls
(cd cikti && aapt add ham.apk classes.dex >/dev/null)
zipalign -f 4 cikti/ham.apk cikti/nokta-klasor.apk
apksigner sign --ks "$K" --ks-pass file:"$(dirname "$K")/parola.txt" --min-sdk-version 26 cikti/nokta-klasor.apk
apksigner verify --min-sdk-version 26 cikti/nokta-klasor.apk && ls -l cikti/nokta-klasor.apk
