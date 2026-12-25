package com.voidtraveler.klasor;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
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
    private TextView bos;
    private boolean menude, android;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.hazirla(this);
        u = Uygulamalar.al(this);
        klasor = Cekmece.klasoru(getIntent());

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
        klasoruGoster();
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
        if (!isChangingConfigurations()) finish();
    }

    @Override public void onBackPressed() {
        if (menude) klasoruGoster();
        else super.onBackPressed();
    }

    private int soluk() { return android ? 0xFFC8C8CC : Ui.GRI; }

    private void yenile() {
        liste = u.klasor(klasor);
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

    private void klasoruGoster() {
        menude = false;
        kart.removeAllViews();
        baslik(Ayir.AD[klasor]);
        GridView g = new GridView(this);
        g.setNumColumns(4);
        g.setVerticalSpacing(Ui.dp(6));
        g.setOverScrollMode(View.OVER_SCROLL_NEVER);
        g.setVerticalScrollBarEnabled(false);
        g.setSelector(Ui.basilir(0, 16));
        g.setAdapter(izgara);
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
        yenile();
    }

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
        for (int i = 0; i < Ayir.AD.length; i++) {
            if (i == klasor) continue;
            final int k = i;
            l.addView(secenek(Ayir.AD[i], new View.OnClickListener() { public void onClick(View v) {
                u.tasi(x, k);
                u.tazele(null); // ana ekrandaki resimler de değişsin
                klasoruGoster();
                Toast.makeText(KlasorActivity.this, x.ad + ": " + Ayir.AD[k], Toast.LENGTH_SHORT).show();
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
        public int getCount() { return liste.size(); }
        public Object getItem(int i) { return liste.get(i); }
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
            Uygulamalar.Uyg x = liste.get(i);
            u.simge(x, (ImageView) h.getChildAt(0));
            ((TextView) h.getChildAt(1)).setText(x.ad);
            return h;
        }
    }
}
