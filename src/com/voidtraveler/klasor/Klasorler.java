package com.voidtraveler.klasor;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

/**
 * Hangi klasörler var ve adları ne? 0..5 hazır klasörlerdir (Ayir), silinemez ama adları değişir.
 * 6 ve sonrası kullanıcının açtıklarıdır.
 */
class Klasorler {
    static final int EN_COK = 16, AD_UZUNLUK = 20;

    private static SharedPreferences kayit(Context c) { return c.getSharedPreferences("klasorler", Context.MODE_PRIVATE); }

    static boolean kullanicinin(int k) { return k >= Ayir.AD.length; }

    static boolean var(Context c, int k) {
        return k >= 0 && (k < Ayir.AD.length || k < EN_COK && kayit(c).contains("ad" + k));
    }

    static List<Integer> hepsi(Context c) {
        List<Integer> l = new ArrayList<Integer>();
        for (int k = 0; k < EN_COK; k++) if (var(c, k)) l.add(k);
        return l;
    }

    static String ad(Context c, int k) {
        return kayit(c).getString("ad" + k, k < Ayir.AD.length ? Ayir.AD[k] : "");
    }

    /** Bu adı taşıyan klasör, yoksa -1. Büyük küçük harf fark etmez. */
    static int bul(Context c, String ad) {
        String s = Ayir.sade(ad.trim());
        for (int k : hepsi(c)) if (Ayir.sade(ad(c, k)).equals(s)) return k;
        return -1;
    }

    /** Ad kullanılamıyorsa nedeni, kullanılabiliyorsa null. k: adı değişen klasör, yeniyse -1. */
    static String sorun(Context c, int k, String ad) {
        if (ad.trim().isEmpty()) return "Bir ad yaz";
        int o = bul(c, ad);
        if (o >= 0 && o != k) return "Bu adda bir klasör var";
        if (k < 0 && hepsi(c).size() >= EN_COK) return "En çok " + EN_COK + " klasör olabilir";
        return null;
    }

    static void adla(Context c, int k, String ad) { kayit(c).edit().putString("ad" + k, ad.trim()).apply(); }

    /** Yeni klasörün numarası. Önce sorun() ile bakılmış olmalı. */
    static int ac(Context c, String ad) {
        for (int k = Ayir.AD.length; k < EN_COK; k++)
            if (!var(c, k)) { adla(c, k, ad); return k; }
        return -1;
    }

    static void sil(Context c, int k) { if (kullanicinin(k)) kayit(c).edit().remove("ad" + k).apply(); }
}
