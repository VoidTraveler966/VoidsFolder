# Void's Folder

Uygulamalarını kendiliğinden klasörlere ayıran Android uygulaması. Ana ekranını (launcher) değiştirmez. [English below](#english)

**[Tanıtım ve indirme sayfası](https://voidtraveler966.github.io/VoidsFolder/)**

![Ekran görüntüleri](docs/ekran.png)

## Ne yapar?

- Uygulamaları Oyun, Sosyal, Okul, Araçlar, Medya ve Diğer klasörlerine ayırır. Yeni kurdukların da içine girer.
- Klasörleri ana ekrana kısayol olarak koyar, uygulamalar listesinde de ayrı simge olarak gösterir.
- Yanlış yere giren uygulamayı basılı tutup başka klasöre taşıyabilirsin.
- Kendi klasörünü açabilir, klasörlerin adını değiştirebilirsin.
- İki görünümü var: Noktalı ve Android.
- İnternet izni yoktur, hiçbir bilgi telefondan çıkmaz.

Android 8 ve üstünde çalışır.

## Bilinmesi gerekenler

- Android, başka uygulamaların ana ekranda gerçek klasör açmasına izin vermez. Bunlar klasör gibi çalışan kısayollardır.
- Uygulamalar listesindeki simgelerin resmi sabittir, yalnızca görünüm seçilince değişir. Hazır adlardan biri olmayan klasör orada "Klasör 7" gibi görünür. Ana ekrandakiler içindeki uygulamaları gösterir, yenilenmeleri birkaç saat sürebilir.

## Derleme

Gerekenler: JDK, `aapt`, `dalvik-exchange`, `zipalign`, `apksigner` ve bir Android 13 `android.jar`. Kendi imza anahtarını kullan; parolası anahtarın yanındaki `parola.txt` dosyasından okunur.

```
ANDROID_JAR=/yol/android.jar ANAHTAR=/yol/anahtar.jks ./derle.sh
```

## English

An Android app that sorts your installed apps into folders automatically, without replacing your launcher. The interface is in Turkish.

- Sorts apps into Games, Social, School, Tools, Media and Other. Newly installed apps are added too.
- Puts each folder on the home screen as a shortcut and in the app drawer as its own icon.
- Long-press an app inside a folder to move it to another one.
- Create your own folders and rename any folder.
- Two looks: dotted and Android-like.
- No internet permission. Nothing leaves your phone.

Requires Android 8 or later. Android does not let apps create real launcher folders, so these are shortcuts that open a folder window. To build, see the command above; the signing key password is read from `parola.txt` next to your key.

## Lisans / License

[MIT](LICENSE). The Doto font is under its own license: [assets/doto-LICENSE.txt](assets/doto-LICENSE.txt).
