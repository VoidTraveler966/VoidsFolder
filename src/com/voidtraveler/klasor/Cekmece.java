package com.voidtraveler.klasor;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Telefonun uygulamalar kısmındaki klasör simgeleri. Android oradaki bir simgenin adını ve resmini
 * sonradan değiştirtmez; bu yüzden AndroidManifest'te her görünüm için hazır adlı simgeler ve
 * "Klasör 1..16" yuvaları var, yalnızca gerekenler açık durur.
 */
class Cekmece {
    /** Uygulamalar kısmında kendi adıyla görünebilen klasörler. Sıra AndroidManifest ile aynı, sona eklenir. */
    static final String[] HAZIR = {
            "Oyun", "Sosyal", "Okul", "Araçlar", "Medya", "Diğer", "Oyunlar", "Müzik", "Video", "Fotoğraf",
            "Alışveriş", "Banka", "Spor", "Haber", "Yemek", "Seyahat", "Sağlık", "İş", "Aile", "Favoriler",
            "İnternet", "Google", "Samsung", "Yapay Zeka", "Kitap", "Dil", "Tasarım", "Yazılım", "Minecraft",
            "Gizli"};
    /** Sıra Tarz ile aynı. */
    private static final String[] ON = {"com.voidtraveler.klasor.Klasor", "com.voidtraveler.klasor.KlasorAndroid"};
    private static final String BOS = "Bos";

    private static SharedPreferences gizli(Context c) { return c.getSharedPreferences("cekmece", Context.MODE_PRIVATE); }

    static int hazir(String ad) {
        String s = Ayir.sade(ad.trim());
        for (int i = 0; i < HAZIR.length; i++) if (Ayir.sade(HAZIR[i]).equals(s)) return i;
        return -1;
    }

    /** Bu adla klasörün uygulamalar kısmında görünecek adı. */
    static String etiket(int k, String ad) {
        int h = hazir(ad);
        return h >= 0 ? HAZIR[h] : "Klasör " + (k + 1);
    }

    private static String sinif(Context c, int tarz, int k) {
        int h = hazir(Klasorler.ad(c, k));
        return ON[tarz] + (h >= 0 ? "" + h : BOS + k);
    }

    /** Klasörün şu anki adına ve verilen görünüme uyan simge. */
    static ComponentName simge(Context c, int tarz, int k) { return new ComponentName(c.getPackageName(), sinif(c, tarz, k)); }

    /** Pencereyi açan kısayol ya da simge hangi klasör için? */
    static int klasoru(Context c, Intent i) {
        int k = i.getIntExtra("klasor", -1);
        ComponentName a = i.getComponent();
        if (k < 0 && a != null)
            for (int j : Klasorler.hepsi(c))
                for (int t = 0; t < ON.length; t++) if (a.getClassName().equals(sinif(c, t, j))) k = j;
        return Klasorler.var(c, k) ? k : Ayir.DIGER;
    }

    private static boolean gorunur(Context c, String sinif) {
        int d = c.getPackageManager().getComponentEnabledSetting(new ComponentName(c.getPackageName(), sinif));
        if (d != PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) return d == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        // Manifest'te yalnızca hazır altı klasörün noktalı simgesi açık başlar
        for (int k = 0; k < Ayir.AD.length; k++) if (sinif.equals(ON[Tarz.NOKTALI] + k)) return true;
        return false;
    }

    private static void goster(Context c, String sinif, boolean acik) {
        if (gorunur(c, sinif) == acik) return;
        c.getPackageManager().setComponentEnabledSetting(new ComponentName(c.getPackageName(), sinif),
                acik ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
    }

    /** 0.4 ve öncesinde kapatılan simgeler yalnızca bileşen durumundan anlaşılır; bir kez kayda geçirilir. */
    private static void eskiden(Context c) {
        if (gizli(c).getBoolean("tasindi", false)) return;
        SharedPreferences.Editor e = gizli(c).edit().putBoolean("tasindi", true);
        for (int k = 0; k < Ayir.AD.length; k++)
            if (!gorunur(c, ON[Tarz.NOKTALI] + k) && !gorunur(c, ON[Tarz.ANDROID] + k)) e.putBoolean("gizli" + k, true);
        e.apply();
    }

    static synchronized boolean acik(Context c, int k) {
        eskiden(c);
        return !gizli(c).getBoolean("gizli" + k, false);
    }

    static synchronized void ayarla(Context c, int k, boolean acik) {
        eskiden(c);
        if (acik) gizli(c).edit().remove("gizli" + k).apply();
        else gizli(c).edit().putBoolean("gizli" + k, true).apply();
        esitle(c);
    }

    /** Uygulamalar kısmını klasörlere, adlarına ve seçili görünüme uydurur. */
    static synchronized void esitle(Context c) {
        eskiden(c);
        Set<String> gerekli = new HashSet<String>();
        for (int k : Klasorler.hepsi(c)) if (acik(c, k)) gerekli.add(sinif(c, Tarz.al(c), k));
        List<String> hepsi = new ArrayList<String>();
        for (String on : ON) {
            for (int i = 0; i < HAZIR.length; i++) hepsi.add(on + i);
            for (int i = 0; i < Klasorler.EN_COK; i++) hepsi.add(on + BOS + i);
        }
        for (String s : hepsi) if (gerekli.contains(s)) goster(c, s, true);
        for (String s : hepsi) if (!gerekli.contains(s)) goster(c, s, false);
    }
}
