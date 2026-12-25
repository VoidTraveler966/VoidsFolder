package com.voidtraveler.klasor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Ana ekrandaki klasör kısayolları. */
class Kisayol {
    static String no(int k) { return "klasor" + k; }

    static ShortcutManager yonetici(Context c) { return c.getSystemService(ShortcutManager.class); }

    /** Şu an ana ekranda duran klasörler. */
    static Set<String> ekrandakiler(Context c) {
        Set<String> s = new HashSet<String>();
        try {
            for (ShortcutInfo i : yonetici(c).getPinnedShortcuts()) s.add(i.getId());
        } catch (RuntimeException e) { /* telefon henüz açılıyor */ }
        return s;
    }

    /** Arka planda çağrılır (simgeleri yükler). */
    static ShortcutInfo yap(Uygulamalar u, int k) {
        Intent i = new Intent(u.c, KlasorActivity.class).setAction(Intent.ACTION_VIEW).putExtra("klasor", k)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return new ShortcutInfo.Builder(u.c, no(k)).setShortLabel(Klasorler.ad(u.c, k))
                .setIcon(Icon.createWithAdaptiveBitmap(resim(u, k, true))).setIntent(i).build();
    }

    /**
     * Klasörün içindeki ilk uygulamalardan küçük resim. uyarlanir: kenarları ana ekranın kendi
     * biçimiyle kesileceği için içerik ortadaki güvenli alanda kalır.
     */
    static Bitmap resim(Uygulamalar u, int k, boolean uyarlanir) {
        float d = u.c.getResources().getDisplayMetrics().density;
        int b = Math.round((uyarlanir ? 108 : 56) * d);
        Bitmap r = Bitmap.createBitmap(b, b, Bitmap.Config.ARGB_8888);
        Canvas t = new Canvas(r);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        int tarz = Tarz.al(u.c), n = Tarz.sira(tarz), zemin = tarz == Tarz.ANDROID ? 0xFF3D3D42 : 0xFF1C1C1C;
        p.setColor(zemin);
        if (uyarlanir) t.drawColor(zemin);
        else t.drawRoundRect(new RectF(0, 0, b, b), 16 * d, 16 * d, p);
        float ara = (n == 3 ? 3 : 4) * d, kare = ((uyarlanir ? 46 : 40) * d - (n - 1) * ara) / n, bas = (b - n * kare - (n - 1) * ara) / 2;
        p.setColor(0xFFFFFFFF);
        List<Uygulamalar.Uyg> l = u.klasor(k);
        for (int i = 0; i < Math.min(n * n, l.size()); i++) {
            Bitmap s = u.getir(l.get(i));
            float x = bas + (i % n) * (kare + ara), y = bas + (i / n) * (kare + ara);
            if (s != null) t.drawBitmap(s, null, new RectF(x, y, x + kare, y + kare), p);
        }
        return r;
    }

    /**
     * İçeriği değişen klasörlerin ana ekrandaki resmini yeniler. Android arka planda günlük sınır
     * koyduğu için yalnızca değişenler gönderilir; reddedilirse sonraki seferde yeniden denenir.
     */
    static void tazele(Uygulamalar u) {
        SharedPreferences s = u.c.getSharedPreferences("resim", Context.MODE_PRIVATE);
        Set<String> var = ekrandakiler(u.c);
        List<ShortcutInfo> l = new ArrayList<ShortcutInfo>();
        SharedPreferences.Editor e = s.edit();
        for (int k : Klasorler.hepsi(u.c)) {
            if (!var.contains(no(k))) { e.remove(no(k)); continue; }
            String iz = iz(u, k);
            if (iz.equals(s.getString(no(k), null))) continue;
            l.add(yap(u, k));
            e.putString(no(k), iz);
        }
        try {
            if (l.isEmpty() || yonetici(u.c).updateShortcuts(l)) e.apply();
        } catch (RuntimeException x) { /* sonraki tazelemede yeniden denenir */ }
    }

    /** Silinen klasörün ana ekrandaki kısayolu soluk kalır, dokununca nedenini söyler. */
    static void kapat(Context c, int k) {
        c.getSharedPreferences("resim", Context.MODE_PRIVATE).edit().remove(no(k)).apply();
        try { yonetici(c).disableShortcuts(Collections.singletonList(no(k)), "Bu klasör silindi"); }
        catch (RuntimeException e) { /* kısayol yok */ }
    }

    /** Aynı numarayla yeniden açılan klasör eski kapalı kısayola takılmasın. */
    static void ac(Context c, int k) {
        try { yonetici(c).enableShortcuts(Collections.singletonList(no(k))); }
        catch (RuntimeException e) { /* kısayol yok */ }
    }

    private static String iz(Uygulamalar u, int k) {
        int tarz = Tarz.al(u.c), n = Tarz.sira(tarz);
        StringBuilder b = new StringBuilder(Klasorler.ad(u.c, k)).append('\n').append(tarz).append('\n');
        List<Uygulamalar.Uyg> l = u.klasor(k);
        for (int i = 0; i < Math.min(n * n, l.size()); i++) b.append(l.get(i).kimlik).append(l.get(i).surum).append('\n');
        return b.toString();
    }
}
