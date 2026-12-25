package com.voidtraveler.klasor;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** Ana ekranın üstünde açılan klasör penceresi. */
public class KlasorActivity extends Activity {
    private static final int W = ViewGroup.LayoutParams.MATCH_PARENT, H = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Uygulamalar u;
    private int klasor;
    private LinearLayout kart;
    private List<Uygulamalar.Uyg> liste = new ArrayList<Uygulamalar.Uyg>();
    private final Izgara izgara = new Izgara();
    /** Klasöre eklenebilecek uygulamalar ("Uygulama ekle" açıkken). */
    private List<Uygulamalar.Uyg> disarida = new ArrayList<Uygulamalar.Uyg>();
    private TextView bos;
    private boolean menude, android, degisti;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.hazirla(this);
        u = Uygulamalar.al(this);
        boolean yeni = getIntent().hasExtra("yeni");
        klasor = Cekmece.klasoru(this, getIntent());

        FrameLayout zemin = new FrameLayout(this);
        zemin.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
        kart = new Kart(this);
        kart.setClickable(true); // kartın boş yerine dokunmak pencereyi kapatmasın
        android = Tarz.al(this) == Tarz.ANDROID;
        // Arka bulanıksa panel yarı saydam, değilse yazılar okunsun diye daha koyu
        kart.setBackground(Ui.kutu(!android ? 0xFF000000 : Tarz.bulandir(getWindow()) ? 0xB3303034 : 0xF0303034, 32));
        kart.setPadding(Ui.dp(12), Ui.dp(18), Ui.dp(12), Ui.dp(14));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(W, H, Gravity.CENTER);
        p.setMargins(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
        zemin.addView(kart, p);
        setContentView(zemin);
        if (yeni) duzenle(true);
        else klasoruGoster();
    }

    @Override protected void onStart() {
        super.onStart();
        // Önce kayıtlı liste ve simgeler görünsün; yeni uygulamalara yarım saniye sonra bakılır
        u.ana.postDelayed(new Runnable() { public void run() {
            u.tazele(new Runnable() { public void run() { if (!isDestroyed()) yenile(); } });
        } }, u.hepsi.isEmpty() ? 0 : 500);
    }

    /** Ana ekrana dönülünce arkada açık pencere kalmasın. */
    @Override protected void onStop() {
        super.onStop();
        kaydet();
        if (!isChangingConfigurations()) finish();
    }

    @Override public void onBackPressed() {
        if (menude) { kaydet(); klasoruGoster(); }
        else super.onBackPressed();
    }

    private int soluk() { return android ? 0xFFC8C8CC : Ui.GRI; }

    private void yenile() {
        liste = u.klasor(klasor);
        izgara.goster(liste);
        izgara.notifyDataSetChanged();
        if (bos != null) bos.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void baslik(String s) {
        TextView t = Ui.yazi(this, s, android ? 22 : 26, Ui.BEYAZ, !android);
        if (android) t.setGravity(Gravity.CENTER);
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setPadding(Ui.dp(10), 0, Ui.dp(10), 0);
        kart.addView(t, Ui.lp(W, H, 0, 0, 0));
    }

    private GridView izgaraYap(Izgara z) {
        GridView g = new GridView(this);
        g.setNumColumns(4);
        g.setVerticalSpacing(Ui.dp(6));
        g.setOverScrollMode(View.OVER_SCROLL_NEVER);
        g.setVerticalScrollBarEnabled(false);
        g.setSelector(Ui.basilir(0, 16));
        g.setAdapter(z);
        return g;
    }

    /** Taşınan uygulamalardan sonra ana ekrandaki klasör resimlerini yeniler. */
    private void kaydet() {
        if (!degisti) return;
        degisti = false;
        u.tazele(null);
    }

    private void klasoruGoster() {
        menude = false;
        kart.removeAllViews();
        baslik(Klasorler.ad(this, klasor));
        GridView g = izgaraYap(izgara);
        g.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> a, View v, int i, long id) { ac(liste.get(i)); }
        });
        g.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            public boolean onItemLongClick(AdapterView<?> a, View v, int i, long id) { menu(liste.get(i)); return true; }
        });
        kart.addView(g, Ui.lp(W, H, 1, 0, 12));
        bos = Ui.yazi(this, "Bu klasör boş", 14, soluk(), false);
        bos.setPadding(Ui.dp(10), Ui.dp(8), Ui.dp(10), Ui.dp(16));
        kart.addView(bos);
        TextView ipucu = Ui.yazi(this, "Taşımak için uygulamaya basılı tut", 12, soluk(), false);
        ipucu.setGravity(Gravity.CENTER);
        kart.addView(ipucu, Ui.lp(W, H, 0, 0, 10));
        LinearLayout alt = Ui.dizi(this, false);
        TextView ekle = ortala(secenek("Uygulama ekle", new View.OnClickListener() { public void onClick(View v) { ekle(); } }));
        TextView duzen = ortala(secenek("Düzenle", new View.OnClickListener() { public void onClick(View v) { duzenle(false); } }));
        alt.addView(ekle, Ui.lp(0, H, 1, 0, 0));
        alt.addView(duzen, Ui.lp(0, H, 1, 8, 0));
        kart.addView(alt, Ui.lp(W, H, 0, 0, 10));
        yenile();
    }

    /** Diğer klasörlerdeki uygulamalar; dokunulan bu klasöre geçer. */
    private void ekle() {
        menude = true;
        kart.removeAllViews();
        baslik("Uygulama ekle");
        final TextView bilgi = Ui.yazi(this, "Dokunduğun uygulama " + Klasorler.ad(this, klasor) + " klasörüne geçer", 13, soluk(), false);
        bilgi.setPadding(Ui.dp(10), Ui.dp(4), Ui.dp(10), 0);
        kart.addView(bilgi);
        disarida = new ArrayList<Uygulamalar.Uyg>();
        for (Uygulamalar.Uyg x : u.hepsi) if (u.klasoru(x) != klasor) disarida.add(x);
        final Izgara z = new Izgara();
        z.goster(disarida);
        GridView g = izgaraYap(z);
        g.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> a, View v, int i, long id) {
                Uygulamalar.Uyg x = disarida.get(i);
                u.tasi(x, klasor);
                degisti = true;
                // Aynı uygulamanın birden çok simgesi varsa hepsi birlikte taşınır
                for (int j = disarida.size() - 1; j >= 0; j--) if (disarida.get(j).paket.equals(x.paket)) disarida.remove(j);
                z.notifyDataSetChanged();
                bilgi.setText(x.ad + " eklendi");
            }
        });
        kart.addView(g, Ui.lp(W, H, 1, 0, 10));
        kart.addView(ortala(secenek("Bitti", new View.OnClickListener() { public void onClick(View v) { onBackPressed(); } })),
                Ui.lp(W, H, 0, 0, 10));
    }

    /** Klasörün adı; yeniyse kaydedince klasör açılır. */
    private void duzenle(final boolean yeni) {
        menude = !yeni; // yeni klasörden geri dönünce pencere kapanır
        kart.removeAllViews();
        baslik(yeni ? "Yeni klasör" : "Düzenle");
        // Klavye açıkken ya da ekran yatayken sığmazsa kayar
        LinearLayout ic = Ui.dizi(this, true);
        ScrollView kayan = new ScrollView(this);
        kayan.addView(ic);
        kart.addView(kayan, Ui.lp(W, H, 1, 0, 0));
        final EditText ad = new EditText(this);
        ad.setSingleLine();
        ad.setTextColor(Ui.BEYAZ);
        ad.setHintTextColor(soluk());
        ad.setHint("Klasörün adı");
        ad.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        ad.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        ad.setFilters(new InputFilter[] {new InputFilter.LengthFilter(Klasorler.AD_UZUNLUK)});
        ad.setBackground(Ui.kutu(android ? 0x1FFFFFFF : Ui.KUTU, 24));
        ad.setPadding(Ui.dp(16), 0, Ui.dp(16), 0);
        ad.setMinHeight(Ui.dp(48));
        ic.addView(ad, Ui.lp(W, H, 0, 0, 12));
        final TextView not = Ui.yazi(this, "", 13, soluk(), false);
        not.setPadding(Ui.dp(10), 0, Ui.dp(10), 0);
        ic.addView(not, Ui.lp(W, H, 0, 0, 8));
        ad.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable e) { not.setText(adNotu(yeni, e.toString())); }
        });
        ad.setText(yeni ? "" : Klasorler.ad(this, klasor));
        ad.setSelection(ad.length());
        not.setText(adNotu(yeni, ad.getText().toString()));

        LinearLayout adlar = Ui.dizi(this, false);
        for (final String h : Cekmece.HAZIR) {
            int o = Klasorler.bul(this, h);
            if (o >= 0 && (yeni || o != klasor)) continue;
            adlar.addView(secenek(h, new View.OnClickListener() { public void onClick(View v) {
                ad.setText(h);
                ad.setSelection(ad.length());
            } }), Ui.lp(H, H, 0, adlar.getChildCount() == 0 ? 0 : 6, 0));
        }
        HorizontalScrollView yan = new HorizontalScrollView(this);
        yan.setHorizontalScrollBarEnabled(false);
        yan.addView(adlar);
        ic.addView(yan, Ui.lp(W, H, 0, 0, 10));

        TextView tamam = ortala(secenek(yeni ? "Oluştur" : "Kaydet", new View.OnClickListener() { public void onClick(View v) {
            String s = ad.getText().toString().trim(), sorun = Klasorler.sorun(KlasorActivity.this, yeni ? -1 : klasor, s);
            if (sorun != null) { Toast.makeText(KlasorActivity.this, sorun, Toast.LENGTH_SHORT).show(); return; }
            klavyeyiKapat(ad);
            if (yeni) {
                klasor = Klasorler.ac(KlasorActivity.this, s);
                Kisayol.ac(KlasorActivity.this, klasor);
            } else Klasorler.adla(KlasorActivity.this, klasor, s);
            degisti = true;
            Cekmece.esitle(KlasorActivity.this);
            kaydet();
            if (yeni) ekle();
            else klasoruGoster();
        } }));
        tamam.setBackground(Ui.basilir(Ui.KIRMIZI, 24));
        ic.addView(tamam, Ui.lp(W, H, 0, 0, 16));
        if (!yeni && Klasorler.kullanicinin(klasor)) {
            final TextView sil = ortala(secenek("Klasörü sil", null));
            sil.setOnClickListener(new View.OnClickListener() {
                private boolean emin;
                public void onClick(View v) {
                    if (!emin) { emin = true; sil.setText("Silmek için bir daha dokun"); return; }
                    klavyeyiKapat(ad);
                    int k = klasor;
                    Cekmece.ayarla(KlasorActivity.this, k, true); // bu numara yeniden kullanılırsa gizli başlamasın
                    Klasorler.sil(KlasorActivity.this, k);
                    u.bosalt(k);
                    Kisayol.kapat(KlasorActivity.this, k);
                    Cekmece.esitle(KlasorActivity.this);
                    u.tazele(null);
                    Toast.makeText(KlasorActivity.this, "Klasör silindi, uygulamalar eski yerlerine döndü", Toast.LENGTH_LONG).show();
                    finish();
                }
            });
            ic.addView(sil, Ui.lp(W, H, 0, 0, 8));
        }
    }

    /** Uygulamalar kısmındaki simgenin adı hazır adlardan olmak zorunda; kullanıcı bunu yazarken görsün. */
    private String adNotu(boolean yeni, String ad) {
        if (ad.trim().isEmpty()) return "Aşağıdaki hazır adlar uygulamalar kısmında da aynen görünür.";
        if (Cekmece.hazir(ad) >= 0) return "Uygulamalar kısmında da bu adla görünür.";
        return yeni ? "Uygulamalar kısmında bu ad yerine \"Klasör\" ve bir numara yazar. Aşağıdaki hazır adlar aynen görünür."
                : "Uygulamalar kısmında \"" + Cekmece.etiket(klasor, ad) + "\" yazar. Aşağıdaki hazır adlar aynen görünür.";
    }

    private void klavyeyiKapat(View v) {
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private static TextView ortala(TextView t) { t.setGravity(Gravity.CENTER); return t; }

    private void ac(Uygulamalar.Uyg x) {
        try {
            startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(ComponentName.unflattenFromString(x.kimlik))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            finish();
        } catch (RuntimeException e) {
            Toast.makeText(this, x.ad + " açılamadı", Toast.LENGTH_SHORT).show();
        }
    }

    /** Uygulamaya basılı tutunca: hangi klasöre taşınacağı. */
    private void menu(final Uygulamalar.Uyg x) {
        menude = true;
        kart.removeAllViews();
        baslik("Taşı");
        TextView ad = Ui.yazi(this, x.ad + " hangi klasöre gitsin?", 14, soluk(), false);
        ad.setPadding(Ui.dp(10), Ui.dp(4), Ui.dp(10), 0);
        kart.addView(ad);
        LinearLayout l = Ui.dizi(this, true);
        for (int i : Klasorler.hepsi(this)) {
            if (i == klasor) continue;
            final int k = i;
            l.addView(secenek(Klasorler.ad(this, i), new View.OnClickListener() { public void onClick(View v) {
                u.tasi(x, k);
                u.tazele(null); // ana ekrandaki resimler de değişsin
                klasoruGoster();
                Toast.makeText(KlasorActivity.this, x.ad + ": " + Klasorler.ad(KlasorActivity.this, k), Toast.LENGTH_SHORT).show();
            } }), Ui.lp(W, H, 0, 0, 6));
        }
        l.addView(secenek("Uygulama bilgisi", new View.OnClickListener() { public void onClick(View v) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", x.paket, null))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                finish();
            } catch (RuntimeException e) { klasoruGoster(); }
        } }), Ui.lp(W, H, 0, 0, 18));
        ScrollView s = new ScrollView(this);
        s.addView(l);
        kart.addView(s, Ui.lp(W, H, 1, 0, 8));
    }

    private TextView secenek(String s, View.OnClickListener o) {
        TextView t = Ui.dugme(this, s, android ? 0x1FFFFFFF : Ui.KUTU);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setOnClickListener(o);
        return t;
    }

    /** En çok 400dp genişlikte ve ekranın dörtte üçü yükseklikte kart. */
    private static class Kart extends LinearLayout {
        Kart(Context c) { super(c); setOrientation(VERTICAL); }

        @Override protected void onMeasure(int w, int h) {
            int en = Math.min(MeasureSpec.getSize(w), Ui.dp(400));
            int boy = MeasureSpec.getSize(h) * 3 / 4;
            super.onMeasure(MeasureSpec.makeMeasureSpec(en, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(boy, MeasureSpec.AT_MOST));
        }
    }

    private class Izgara extends BaseAdapter {
        private List<Uygulamalar.Uyg> l = new ArrayList<Uygulamalar.Uyg>();

        void goster(List<Uygulamalar.Uyg> yeni) { l = yeni; }

        public int getCount() { return l.size(); }
        public Object getItem(int i) { return l.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int i, View v, ViewGroup g) {
            LinearLayout h = (LinearLayout) v;
            if (h == null) {
                h = Ui.dizi(KlasorActivity.this, true);
                h.setGravity(Gravity.CENTER_HORIZONTAL);
                h.setPadding(Ui.dp(4), Ui.dp(8), Ui.dp(4), Ui.dp(8));
                h.addView(new ImageView(KlasorActivity.this), Ui.lp(Ui.dp(48), Ui.dp(48), 0, 0, 0));
                TextView t = Ui.yazi(KlasorActivity.this, "", 12, Ui.BEYAZ, false);
                t.setGravity(Gravity.CENTER);
                t.setSingleLine();
                t.setEllipsize(TextUtils.TruncateAt.END);
                h.addView(t, Ui.lp(W, H, 0, 0, 6));
            }
            Uygulamalar.Uyg x = l.get(i);
            u.simge(x, (ImageView) h.getChildAt(0));
            ((TextView) h.getChildAt(1)).setText(x.ad);
            return h;
        }
    }
}
