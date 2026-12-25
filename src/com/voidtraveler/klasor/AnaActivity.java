package com.voidtraveler.klasor;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayDeque;
import java.util.Set;

/** Klasörlerin listesi ve onları ana ekrana koyma. */
public class AnaActivity extends Activity {
    private static final int W = ViewGroup.LayoutParams.MATCH_PARENT, H = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Uygulamalar u;
    private LinearLayout satirlar, anahtarlar;
    private TextView hepsi;
    private final TextView[] tarzlar = new TextView[Tarz.AD.length];

    /** Sırayla ana ekrana konacak klasörler; her birini telefon ayrıca onaylatır. */
    private final ArrayDeque<Integer> sira = new ArrayDeque<Integer>();
    private int beklenen = -1;
    private boolean pencereAcildi;
    private long istek, dondu;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.hazirla(this);
        u = Uygulamalar.al(this);
        TazeleIsi.kur(this);
        u.is.execute(new Runnable() { public void run() { Cekmece.esitle(u.c); } });

        LinearLayout k = Ui.dizi(this, true);
        k.setPadding(Ui.dp(20), Ui.dp(20), Ui.dp(20), Ui.dp(24));
        k.addView(Ui.yazi(this, "Klasörler", 30, Ui.BEYAZ, true));
        k.addView(Ui.yazi(this, "Uygulamaların kendiliğinden ayrıldı. Klasörleri ana ekranına koy, yeni kurdukların da içine girer. Adını değiştirmek için klasörü aç.",
                14, Ui.GRI, false), Ui.lp(W, H, 0, 0, 6));
        hepsi = Ui.dugme(this, "Hepsini ana ekrana koy", Ui.KIRMIZI);
        hepsi.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { hepsiniKoy(); } });
        k.addView(hepsi, Ui.lp(W, H, 0, 0, 16));
        satirlar = Ui.dizi(this, true);
        k.addView(satirlar, Ui.lp(W, H, 0, 0, 8));
        TextView yeni = Ui.dugme(this, "Yeni klasör", Ui.ACIK);
        yeni.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pencere(-1); } });
        k.addView(yeni, Ui.lp(W, H, 0, 0, 12));
        k.addView(Ui.yazi(this, "Görünüm", 22, Ui.BEYAZ, true), Ui.lp(W, H, 0, 0, 28));
        k.addView(Ui.yazi(this, "Klasör penceresi ve klasör simgeleri bu tarzda olur. Değiştirince uygulamalar kısmındaki simgelerin yeri değişebilir.", 14, Ui.GRI, false),
                Ui.lp(W, H, 0, 0, 6));
        LinearLayout g = Ui.dizi(this, false);
        for (int i = 0; i < Tarz.AD.length; i++) {
            final int t = i;
            tarzlar[i] = Ui.dugme(this, Tarz.AD[i], Ui.ACIK);
            tarzlar[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { tarzSec(t); } });
            g.addView(tarzlar[i], Ui.lp(0, H, 1, i == 0 ? 0 : 8, 0));
        }
        k.addView(g, Ui.lp(W, H, 0, 0, 12));
        tarziGoster();
        k.addView(Ui.yazi(this, "Uygulamalar kısmı", 22, Ui.BEYAZ, true), Ui.lp(W, H, 0, 0, 28));
        k.addView(Ui.yazi(this, "Klasörler telefonunun uygulamalar kısmında da ayrı birer simge olarak durur. İstemediğini kapat.",
                14, Ui.GRI, false), Ui.lp(W, H, 0, 0, 6));
        anahtarlar = Ui.dizi(this, true);
        k.addView(anahtarlar);
        ScrollView s = new ScrollView(this);
        s.setOverScrollMode(View.OVER_SCROLL_NEVER);
        s.addView(k);
        setContentView(s);
    }

    @Override protected void onResume() {
        super.onResume();
        ciz();
        u.tazele(new Runnable() { public void run() { if (!isDestroyed()) ciz(); } });
    }

    @Override protected void onDestroy() {
        u.ana.removeCallbacks(yokla);
        super.onDestroy();
    }

    private void ciz() {
        satirlar.removeAllViews();
        anahtarlar.removeAllViews();
        Set<String> var = Kisayol.ekrandakiler(this);
        boolean eksik = false;
        for (int k : Klasorler.hepsi(this)) {
            anahtarlar.addView(anahtar(k), Ui.lp(W, H, 0, 0, 4));
            int n = u.klasor(k).size();
            boolean ekranda = var.contains(Kisayol.no(k));
            if (n > 0 && !ekranda) eksik = true;
            if (n > 0 || ekranda || Klasorler.kullanicinin(k)) satirlar.addView(satir(k, n, ekranda), Ui.lp(W, H, 0, 0, 8));
        }
        hepsi.setVisibility(eksik ? View.VISIBLE : View.GONE);
        if (u.hepsi.isEmpty())
            satirlar.addView(Ui.yazi(this, "Uygulamalara bakılıyor", 14, Ui.GRI, false), Ui.lp(W, H, 0, 0, 16));
    }

    private View satir(final int k, int n, boolean ekranda) {
        LinearLayout s = Ui.dizi(this, false);
        s.setGravity(Gravity.CENTER_VERTICAL);
        s.setPadding(Ui.dp(12), Ui.dp(12), Ui.dp(12), Ui.dp(12));
        s.setBackground(Ui.basilir(Ui.KUTU, 24));
        final ImageView r = new ImageView(this);
        s.addView(r, Ui.lp(Ui.dp(56), Ui.dp(56), 0, 0, 0));
        u.is.execute(new Runnable() { public void run() {
            final Bitmap b = Kisayol.resim(u, k, false);
            u.ana.post(new Runnable() { public void run() { r.setImageBitmap(b); } });
        } });
        LinearLayout y = Ui.dizi(this, true);
        TextView ad = Ui.yazi(this, Klasorler.ad(this, k), 20, Ui.BEYAZ, true);
        ad.setSingleLine();
        ad.setEllipsize(TextUtils.TruncateAt.END);
        y.addView(ad);
        y.addView(Ui.yazi(this, n + " uygulama", 13, Ui.GRI, false));
        s.addView(y, Ui.lp(0, H, 1, 14, 0));
        if (ekranda) {
            TextView t = Ui.yazi(this, "Ana ekranda", 13, Ui.GRI, false);
            t.setPadding(Ui.dp(8), 0, Ui.dp(8), 0);
            s.addView(t);
        } else {
            TextView t = Ui.dugme(this, "Koy", Ui.ACIK);
            t.setContentDescription(Klasorler.ad(this, k) + " klasörünü ana ekrana koy");
            t.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
                if (beklenen >= 0) return;
                sira.clear();
                sira.add(k);
                siradaki();
            } });
            s.addView(t, Ui.lp(H, H, 0, 8, 0));
        }
        s.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            pencere(k);
        } });
        return s;
    }

    /** Klasörü açar; k -1 ise yeni klasör penceresini. */
    private void pencere(int k) {
        startActivity(new Intent(this, KlasorActivity.class).putExtra(k < 0 ? "yeni" : "klasor", k)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    private void tarzSec(int t) {
        if (t == Tarz.al(this)) return;
        Tarz.koy(this, t);
        Cekmece.esitle(this);
        tarziGoster();
        ciz();
        u.tazele(null); // ana ekrandaki resimler de değişsin
    }

    private void tarziGoster() {
        for (int i = 0; i < tarzlar.length; i++) {
            boolean secili = i == Tarz.al(this);
            tarzlar[i].setBackground(Ui.basilir(secili ? Ui.KIRMIZI : Ui.ACIK, 24));
            tarzlar[i].setSelected(secili);
        }
    }

    /** Klasörün uygulamalar kısmındaki simgesini açıp kapatır. */
    private View anahtar(final int k) {
        Switch a = new Switch(this);
        a.setText(Klasorler.ad(this, k));
        a.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        a.setTextColor(Ui.BEYAZ);
        a.setMinHeight(Ui.dp(48));
        a.setPadding(Ui.dp(4), 0, Ui.dp(4), 0);
        a.setChecked(Cekmece.acik(this, k));
        a.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean acik) { Cekmece.ayarla(AnaActivity.this, k, acik); }
        });
        return a;
    }

    private void hepsiniKoy() {
        if (beklenen >= 0) return;
        sira.clear();
        Set<String> var = Kisayol.ekrandakiler(this);
        for (int k : Klasorler.hepsi(this))
            if (!u.klasor(k).isEmpty() && !var.contains(Kisayol.no(k))) sira.add(k);
        siradaki();
    }

    private void siradaki() {
        final Integer k = sira.poll();
        if (k == null) { beklenen = -1; ciz(); return; }
        if (!Kisayol.yonetici(this).isRequestPinShortcutSupported()) {
            dur("Ana ekranın kısayol eklemeye izin vermiyor");
            return;
        }
        beklenen = k;
        u.is.execute(new Runnable() { public void run() {
            final ShortcutInfo i = Kisayol.yap(u, k);
            u.ana.post(new Runnable() { public void run() { iste(i); } });
        } });
    }

    private void iste(ShortcutInfo i) {
        if (isDestroyed()) return;
        pencereAcildi = false;
        dondu = 0;
        istek = SystemClock.elapsedRealtime();
        boolean oldu = false;
        try { oldu = Kisayol.yonetici(this).requestPinShortcut(i, null); }
        catch (RuntimeException e) { /* uygulama öne gelmeden istenmiş */ }
        if (oldu) u.ana.postDelayed(yokla, 400);
        else dur("Klasör konamadı, yeniden dene");
    }

    private void dur(String neden) {
        sira.clear();
        beklenen = -1;
        if (neden != null) Toast.makeText(this, neden, Toast.LENGTH_LONG).show();
        ciz();
    }

    /** Telefonun onay penceresi kapanınca klasör konmuşsa sıradakine geçer, vazgeçilmişse durur. */
    private final Runnable yokla = new Runnable() { public void run() {
        if (beklenen < 0) return;
        long an = SystemClock.elapsedRealtime();
        if (!hasWindowFocus()) {
            pencereAcildi = true;
            dondu = 0;
        } else if (Kisayol.ekrandakiler(AnaActivity.this).contains(Kisayol.no(beklenen))) {
            siradaki();
            return;
        } else {
            if (dondu == 0) dondu = an;
            if (pencereAcildi && an - dondu > 1500) { dur(null); return; }
            if (!pencereAcildi && an - istek > 6000) {
                dur("Klasör konamadı. Telefonunun ayarlarında Void's Folder için ana ekran kısayolu iznini aç");
                return;
            }
        }
        u.ana.postDelayed(this, 400);
    } };
}
