package com.voidtraveler.klasor;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

class Ui {
    static final int BEYAZ = 0xFFFFFFFF, GRI = 0xFF9A9A9A, KUTU = 0xFF141414, ACIK = 0xFF262626, KIRMIZI = 0xFFE5262B;
    static float d = 2;
    static Typeface nokta;

    static void hazirla(Context c) {
        d = c.getResources().getDisplayMetrics().density;
        if (nokta == null) {
            try { nokta = Typeface.createFromAsset(c.getAssets(), "doto.ttf"); }
            catch (RuntimeException e) { nokta = Typeface.MONOSPACE; }
        }
    }

    static int dp(float x) { return Math.round(x * d); }

    static GradientDrawable kutu(int renk, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(renk);
        g.setCornerRadius(r * d);
        return g;
    }

    /** Dokununca parlayan kutu. */
    static Drawable basilir(int renk, float r) {
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), kutu(renk, r), kutu(BEYAZ, r));
    }

    static TextView yazi(Context c, String s, float boy, int renk, boolean noktali) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, boy);
        t.setTextColor(renk);
        if (noktali) t.setTypeface(nokta);
        return t;
    }

    static TextView dugme(Context c, String s, int renk) {
        TextView t = yazi(c, s, 14, BEYAZ, false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(16), dp(8), dp(16), dp(8));
        t.setMinHeight(dp(48));
        t.setBackground(basilir(renk, 24));
        return t;
    }

    static LinearLayout dizi(Context c, boolean dikey) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(dikey ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h, float agirlik, int sol, int ust) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, agirlik);
        p.leftMargin = dp(sol);
        p.topMargin = dp(ust);
        return p;
    }
}
