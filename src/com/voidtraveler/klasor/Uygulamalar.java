package com.voidtraveler.klasor;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;

/** Kurulu uygulamalar, klasörleri ve simgeleri. Süreç boyunca tek örnek. */
class Uygulamalar {
    static class Uyg {
        String ad, kimlik, paket, surum;
        int oto; // kendiliğinden seçilen klasör
    }

    static final int KURAL_SURUMU = 2; // Ayir'daki kurallar değişince artır
    private static Uygulamalar tek;
    static synchronized Uygulamalar al(Context c) {
        if (tek == null) tek = new Uygulamalar(c.getApplicationContext());
        return tek;
    }

    final Context c;
    private final PackageManager pm;
    final Handler ana = new Handler(Looper.getMainLooper());
    final ExecutorService is = Executors.newSingleThreadExecutor();
    private final LruCache<String, Bitmap> simgeler = new LruCache<String, Bitmap>(120);
    private final int px;
    private final File simgeYeri;
    /** liste: son bilinen uygulamalar. elle: paket -> kullanıcının seçtiği klasör. */
    private final SharedPreferences liste, elle;
    volatile List<Uyg> hepsi = new ArrayList<Uyg>();

    private Uygulamalar(Context c) {
        this.c = c;
        pm = c.getPackageManager();
        px = Math.round(48 * c.getResources().getDisplayMetrics().density);
        simgeYeri = new File(c.getCacheDir(), "simge" + Integer.toHexString(Build.FINGERPRINT.hashCode()));
        liste = c.getSharedPreferences("liste", Context.MODE_PRIVATE);
        elle = c.getSharedPreferences("elle", Context.MODE_PRIVATE);
        // Kurallar değiştiyse kayıtlı liste atılır, herkes baştan ayrılır
        if (liste.getInt("kural", 0) != KURAL_SURUMU)
            liste.edit().remove("l").putInt("kural", KURAL_SURUMU).apply();
        kayittanOku();
    }

    private void kayittanOku() {
        List<Uyg> l = new ArrayList<Uyg>();
        try {
            JSONArray a = new JSONArray(liste.getString("l", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONArray o = a.getJSONArray(i);
                Uyg x = new Uyg();
                x.ad = o.getString(0); x.kimlik = o.getString(1); x.paket = o.getString(2);
                x.surum = o.getString(3); x.oto = o.getInt(4);
                l.add(x);
            }
        } catch (Exception e) { l.clear(); }
        hepsi = l;
    }

    private static String yaziya(List<Uyg> l) {
        JSONArray a = new JSONArray();
        for (Uyg x : l) a.put(new JSONArray().put(x.ad).put(x.kimlik).put(x.paket).put(x.surum).put(x.oto));
        return a.toString();
    }

    int klasoru(Uyg x) {
        int k = elle.getInt(x.paket, x.oto);
        return Klasorler.var(c, k) ? k : x.oto; // klasörü silinmişse kendi yerine döner
    }

    void tasi(Uyg x, int k) {
        if (k == x.oto) elle.edit().remove(x.paket).apply();
        else elle.edit().putInt(x.paket, k).apply();
    }

    /** Silinen klasörün uygulamaları kendiliğinden seçilen klasörlerine döner. */
    void bosalt(int k) {
        SharedPreferences.Editor e = elle.edit();
        for (Map.Entry<String, ?> x : elle.getAll().entrySet()) if (Integer.valueOf(k).equals(x.getValue())) e.remove(x.getKey());
        e.apply();
    }

    List<Uyg> klasor(int k) {
        List<Uyg> l = new ArrayList<Uyg>();
        for (Uyg x : hepsi) if (klasoru(x) == k) l.add(x);
        return l;
    }

    /** Listeyi arka planda tazeler; yeni kurulanlar burada klasörüne girer. bitince ana iş parçacığında çalışır. */
    void tazele(final Runnable bitince) {
        is.execute(new Runnable() { public void run() {
            boolean oldu = oku();
            if (oldu) Kisayol.tazele(Uygulamalar.this);
            if (bitince != null) ana.post(bitince);
        } });
    }

    private boolean oku() {
        final List<Uyg> l = new ArrayList<Uyg>();
        Map<String, Uyg> eski = new HashMap<String, Uyg>();
        for (Uyg x : hepsi) eski.put(x.kimlik, x);
        try {
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo r : pm.queryIntentActivities(i, 0)) {
                ActivityInfo a = r.activityInfo;
                if (a.packageName.equals(c.getPackageName())) continue;
                Uyg x = new Uyg();
                x.paket = a.packageName;
                x.kimlik = new ComponentName(a.packageName, a.name).flattenToString();
                x.surum = String.valueOf(a.applicationInfo.sourceDir);
                x.ad = String.valueOf(r.loadLabel(pm)).trim();
                Uyg e = eski.get(x.kimlik);
                // Değişmeyen uygulamanın dosyasına yeniden bakılmaz
                x.oto = e != null && e.surum.equals(x.surum) && e.ad.equals(x.ad)
                        ? e.oto : Ayir.karar(x.paket, x.ad, a.applicationInfo);
                l.add(x);
            }
        } catch (RuntimeException e) { return false; /* paket servisi meşgul: eldeki liste kalsın */ }
        if (l.isEmpty()) return false;
        final Collator s = Collator.getInstance(new Locale("tr"));
        Collections.sort(l, new Comparator<Uyg>() {
            public int compare(Uyg a, Uyg b) { return s.compare(a.ad, b.ad); }
        });
        hepsi = l;
        String yeni = yaziya(l);
        if (!yeni.equals(liste.getString("l", ""))) {
            liste.edit().putString("l", yeni).apply();
            eskiSimgeleriSil(l);
        }
        return true;
    }

    private static String anahtar(Uyg x) {
        return Integer.toHexString(x.kimlik.hashCode()) + "_" + Integer.toHexString(x.surum.hashCode());
    }

    private void eskiSimgeleriSil(List<Uyg> l) {
        Set<String> gerekli = new HashSet<String>();
        for (Uyg x : l) gerekli.add(anahtar(x));
        String[] var = simgeYeri.list();
        if (var != null) for (String d : var) if (!gerekli.contains(d)) new File(simgeYeri, d).delete();
    }

    /** Arka planda çağrılır: önce bellek, sonra saklanan küçük resim, en son uygulamanın kendisi. */
    Bitmap getir(Uyg x) {
        String k = anahtar(x);
        Bitmap b = simgeler.get(k);
        if (b != null) return b;
        File f = new File(simgeYeri, k);
        b = BitmapFactory.decodeFile(f.getPath());
        if (b == null) {
            try {
                Drawable d = pm.getActivityIcon(ComponentName.unflattenFromString(x.kimlik));
                b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
                d.setBounds(0, 0, px, px);
                d.draw(new Canvas(b));
            } catch (Exception e) { return null; }
            sakla(b, f);
        }
        simgeler.put(k, b);
        return b;
    }

    private void sakla(Bitmap b, File f) {
        File g = new File(f.getPath() + ".yarim");
        try {
            simgeYeri.mkdirs();
            FileOutputStream o = new FileOutputStream(g);
            boolean oldu;
            try { oldu = b.compress(Bitmap.CompressFormat.PNG, 100, o); } finally { o.close(); }
            if (!oldu || !g.renameTo(f)) g.delete();
        } catch (IOException e) { g.delete(); /* yer yoksa her seferinde yeniden çizilir */ }
    }

    void simge(final Uyg x, final ImageView v) {
        v.setTag(x);
        Bitmap b = simgeler.get(anahtar(x));
        v.setImageBitmap(b);
        if (b != null) return;
        is.execute(new Runnable() { public void run() {
            if (v.getTag() != x) return; // hızlı kaydırmada ekrandan çıkmış
            final Bitmap son = getir(x);
            ana.post(new Runnable() { public void run() { if (v.getTag() == x) v.setImageBitmap(son); } });
        } });
    }
}
