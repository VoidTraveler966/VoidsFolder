package com.voidtraveler.klasor;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

/** Klasörlerin görünümü: noktalı (ana tarz) ya da telefonun kendi klasörlerine benzeyen. */
class Tarz {
    static final int NOKTALI = 0, ANDROID = 1;
    static final String[] AD = {"Noktalı", "Android"};

    private static SharedPreferences ayar(Context c) { return c.getSharedPreferences("ayar", Context.MODE_PRIVATE); }

    static int al(Context c) { return ayar(c).getInt("tarz", NOKTALI) == ANDROID ? ANDROID : NOKTALI; }
    static void koy(Context c, int t) { ayar(c).edit().putInt("tarz", t).apply(); }

    /** Klasör resminde bir sıradaki uygulama sayısı (2x2 ya da 3x3). */
    static int sira(int tarz) { return tarz == ANDROID ? 3 : 2; }

    /** Android tarzında arkayı bulandırır (Android 12+, telefon izin veriyorsa). Bulanıksa true. */
    static boolean bulandir(Window w) {
        if (Build.VERSION.SDK_INT < 31 || !w.getWindowManager().isCrossWindowBlurEnabled()) return false;
        WindowManager.LayoutParams p = w.getAttributes();
        p.setBlurBehindRadius(Ui.dp(24));
        p.dimAmount = .3f;
        w.setAttributes(p);
        w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        return true;
    }
}
