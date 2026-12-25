package com.voidtraveler.klasor;

import android.content.pm.ApplicationInfo;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Bir uygulamanın hangi klasöre gireceğine karar verir. */
class Ayir {
    static final int OYUN = 0, SOSYAL = 1, OKUL = 2, ARAC = 3, MEDYA = 4, DIGER = 5;
    static final String[] AD = {"Oyun", "Sosyal", "Okul", "Araçlar", "Medya", "Diğer"};

    /** Paket adı bunlardan biriyse ya da "bu." ile başlıyorsa klasörü kesindir. Uzun (özel) olan kazanır. */
    private static final String[][] PAKET = {
        { // Oyun
            "com.mojang", "com.roblox", "com.supercell", "com.king", "com.tencent.ig", "com.pubg", "com.dts.freefireth",
            "com.dts.freefiremax", "com.activision", "com.ea.gp", "com.ea.game", "com.epicgames", "com.innersloth",
            "com.miHoYo", "com.HoYoverse", "com.kiloo", "com.gameloft", "com.miniclip", "com.voodoo", "com.outfit7",
            "com.chess", "org.lichess", "com.valvesoftware.android.steam.community", "com.google.android.play.games",
            "com.samsung.android.game.gamehome", "com.xbox", "com.microsoft.xboxone.smartglass", "com.aternos",
            "net.kdt.pojavlaunch", "com.playstation", "com.scee.psxandroid"},
        { // Sosyal
            "com.whatsapp", "org.telegram", "org.thunderdog.challegram", "com.instagram", "com.facebook", "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill", "com.snapchat.android", "com.twitter.android", "com.discord", "com.reddit",
            "com.pinterest", "com.linkedin", "com.bereal.ft", "com.tumblr", "org.thoughtcrime.securesms", "com.skype",
            "com.turkcell.bip", "com.viber", "tv.twitch", "com.kick.mobile", "com.google.android.apps.messaging", "com.samsung.android.messaging",
            "com.google.android.dialer", "com.android.dialer", "com.samsung.android.dialer", "com.google.android.contacts",
            "com.android.contacts", "com.samsung.android.app.contacts", "com.android.mms", "com.google.android.gm",
            "com.microsoft.office.outlook", "com.samsung.android.email.provider", "com.google.android.apps.tachyon"},
        { // Okul
            "com.google.android.apps.classroom", "com.google.android.apps.docs", "com.duolingo", "com.eba", "tr.gov.eba",
            "tr.gov.meb", "com.google.android.apps.meetings", "us.zoom.videomeetings", "com.microsoft.teams",
            "com.microsoft.office", "com.google.android.calendar", "com.samsung.android.calendar",
            "com.samsung.android.app.notes", "com.google.android.keep", "com.photomath", "com.khanacademy.android",
            "com.google.android.apps.translate", "com.microblink.photomath", "no.mobitroll.kahoot.android", "com.quizlet",
            "org.geogebra", "notion.id", "com.anthropic.claude", "com.openai.chatgpt", "com.google.android.apps.bard",
            "com.brainly", "co.brainly", "com.cambly", "com.adobe.reader"},
        { // Araçlar
            "com.android.settings", "com.android.chrome", "org.mozilla", "com.opera", "com.brave", "com.microsoft.emmx",
            "com.sec.android.app.sbrowser", "com.google.android.googlequicksearchbox", "com.google.android.apps.maps",
            "com.waze", "com.termux", "com.tailscale", "com.server.auditor.ssh.client", "org.fdroid", "com.android.vending",
            "com.sec.android.app.samsungapps", "com.google.android.apps.nbu.files", "com.sec.android.app.myfiles",
            "com.google.android.calculator", "com.sec.android.app.popupcalculator", "com.google.android.deskclock",
            "com.sec.android.app.clockpackage", "com.google.chromeremotedesktop", "com.teamviewer", "com.anydesk",
            "com.github", "tr.gov.turkiye.edevlet", "com.samsung.android.app.watchmanager", "com.google.android.apps.authenticator2",
            "com.voidtraveler"},
        { // Medya
            "com.google.android.youtube", "com.google.android.apps.youtube", "com.spotify", "com.netflix",
            "com.google.android.apps.photos", "com.sec.android.gallery3d", "com.sec.android.app.camera", "com.android.camera",
            "com.google.android.GoogleCamera", "com.disney", "com.amazon.avod", "org.videolan.vlc", "com.lemon.lvoverseas",
            "com.camerasideas.instashot", "com.exxen", "com.gain", "com.blutv", "com.fizy", "com.soundcloud", "com.shazam",
            "com.sec.android.app.voicenote", "com.canva.editor", "com.adobe.lrmobile", "com.kinemasterfree", "com.nexstreaming"},
        {}, // Diğer
    };

    /** Uygulamanın görünen adında tek başına geçen sözcükler. */
    private static final String[][] SOZCUK = {
        {"oyun", "oyunu", "oyunlari", "game", "games", "minecraft", "simulator", "satranc", "chess", "okey", "tavla", "sudoku", "puzzle"},
        {"kick", "mesaj", "mesajlar", "messages", "messenger", "sohbet", "chat", "telefon", "kisiler", "rehber", "eposta", "mail"},
        {"okul", "ders", "dersler", "eba", "sinav", "test", "sozluk", "ogren", "ogrenci", "egitim", "matematik", "lgs", "yks",
            "tyt", "ayt", "school", "learn", "dictionary", "takvim", "calendar", "notlar", "notes"},
        {"ayarlar", "settings", "dosyalar", "dosyalarim", "files", "saat", "clock", "hesap", "calculator", "pusula", "fener",
            "vpn", "tarayici", "browser", "internet", "hava", "weather", "market", "store", "klavye", "keyboard", "qr", "tools"},
        {"galeri", "gallery", "kamera", "camera", "muzik", "music", "video", "player", "tv", "radyo", "radio", "fotograf",
            "foto", "photo", "photos", "film"},
        {},
    };

    /** Oyun motorlarının dosyaları: bunlardan biri varsa uygulama büyük ihtimalle oyundur. */
    private static final Set<String> MOTOR = new HashSet<String>(Arrays.asList("libunity.so", "libUE4.so", "libUnreal.so",
            "libgodot_android.so", "libcocos2dcpp.so", "libcocos2djs.so", "libcocos.so", "libgdx.so", "libyoyo.so"));

    static int karar(String paket, String ad, ApplicationInfo bilgi) {
        int k = pakete(paket);
        if (k >= 0) return k;
        if (bilgi.category == ApplicationInfo.CATEGORY_GAME || (bilgi.flags & ApplicationInfo.FLAG_IS_GAME) != 0) return OYUN;
        k = ada(ad);
        if (k >= 0) return k;
        switch (bilgi.category) {
            case ApplicationInfo.CATEGORY_SOCIAL: return SOSYAL;
            case ApplicationInfo.CATEGORY_AUDIO:
            case ApplicationInfo.CATEGORY_VIDEO:
            case ApplicationInfo.CATEGORY_IMAGE: return MEDYA;
            case ApplicationInfo.CATEGORY_MAPS:
            case ApplicationInfo.CATEGORY_PRODUCTIVITY: return ARAC;
            case ApplicationInfo.CATEGORY_NEWS: return DIGER;
        }
        if ((bilgi.flags & ApplicationInfo.FLAG_SYSTEM) != 0) return ARAC;
        return oyunMotoru(bilgi) ? OYUN : DIGER;
    }

    static int pakete(String paket) {
        int en = -1, uzun = 0;
        for (int i = 0; i < PAKET.length; i++)
            for (String p : PAKET[i])
                if (p.length() > uzun && (paket.equals(p) || paket.startsWith(p + "."))) { en = i; uzun = p.length(); }
        return en;
    }

    static int ada(String ad) {
        List<String> s = Arrays.asList(sade(ad).split("[^a-z0-9]+"));
        for (int i = 0; i < SOZCUK.length; i++)
            for (String x : SOZCUK[i]) if (s.contains(x)) return i;
        return -1;
    }

    /** Küçük harf, Türkçe harfler sadeleşmiş. */
    static String sade(String s) {
        s = s.toLowerCase(new Locale("tr"));
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int j = "çğıöşüâîû".indexOf(c);
            b.append(j < 0 ? c : "cgiosuaiu".charAt(j));
        }
        return b.toString();
    }

    private static boolean oyunMotoru(ApplicationInfo b) {
        String[] acik = b.nativeLibraryDir == null ? null : new File(b.nativeLibraryDir).list();
        if (acik != null) for (String d : acik) if (MOTOR.contains(d)) return true;
        List<String> apk = new ArrayList<String>();
        if (b.sourceDir != null) apk.add(b.sourceDir);
        if (b.splitSourceDirs != null) apk.addAll(Arrays.asList(b.splitSourceDirs));
        for (String y : apk) {
            try {
                ZipFile z = new ZipFile(y);
                try {
                    Enumeration<? extends ZipEntry> e = z.entries();
                    while (e.hasMoreElements()) {
                        String d = e.nextElement().getName();
                        if (d.startsWith("lib/") && MOTOR.contains(d.substring(d.lastIndexOf('/') + 1))) return true;
                    }
                } finally { z.close(); }
            } catch (Exception e) { /* okunamayan dosya: oyun sayma */ }
        }
        return false;
    }
}
