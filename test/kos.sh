#!/bin/bash
# Android 13 ve 8 denemeleri aynı anda. ~/rt/lib: pom.xml bağımlılıkları, ~/tools: android-all jar'ları
K=$(cd "$(dirname "$0")/.." && pwd); cd ~/rt; mkdir -p dep
ln -sf ~/tools/aa-13-robolectric-9030017.jar dep/android-all-13-robolectric-9030017.jar
ln -sf ~/tools/aa-8.0.0_r4-robolectric-r1.jar dep/android-all-8.0.0_r4-robolectric-r1.jar
ln -sf ~/tools/aa-14-robolectric-10818077.jar dep/android-all-14-robolectric-10818077.jar
rm -rf o; mkdir o; J=~/tools/android.jar
javac -nowarn -d o -cp "$J:lib/*:$K/cikti/cls" $(find $K/test/stub $K/test/t -name '*.java') 2>&1 | grep -E 'error|\.java:'
mkdir -p o/com/android/tools
printf 'android_resource_apk=%s\nandroid_merged_manifest=%s\nandroid_merged_assets=%s\nandroid_custom_package=com.voidtraveler.klasor\n' \
  "$K/cikti/ham.apk" "$K/AndroidManifest.xml" "$K/assets" > o/com/android/tools/test_config.properties
for S in T T26; do
timeout 280 java -Drobolectric.offline=true -Drobolectric.dependency.dir=$PWD/dep -Drobolectric.usePreinstrumentedJars=false -cp "o:$K/cikti/cls:lib/*:$J" org.junit.runner.JUnitCore com.voidtraveler.klasor.$S >$S.log 2>&1 &
done; wait
for S in T T26; do echo "== $S"; grep -vE 'JAVA_|at (org.junit|java\.|jdk|org.robo)' $S.log | cut -c1-300 | head -40; done
