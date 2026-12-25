package com.voidtraveler.klasor;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/**
 * Telefonun uygulamalar kısmındaki klasör simgeleri. Android bir simgenin resmini sonradan değiştirtmez;
 * bu yüzden AndroidManifest'te her görünüm için ayrı takım var ve yalnızca seçili görünümünki açık durur.
 */
class Cekmece {
    /** Sıra Tarz ile aynı. */
    private static final String[] ON = {"com.voidtraveler.klasor.Klasor", "com.voidtraveler.klasor.KlasorAndroid"};

    static ComponentName simge(Context c, int tarz, int k) { return new ComponentName(c.getPackageName(), ON[tarz] + k); }

    /** Pencereyi açan kısayol ya da simge hangi klasör için? */
    static int klasoru(Intent i) {
        int k = i.getIntExtra("klasor", -1);
        ComponentName a = i.getComponent();
        if (k < 0 && a != null)
            for (int j = 0; j < Ayir.AD.length; j++)
                for (String on : ON) if (a.getClassName().equals(on + j)) k = j;
        return k >= 0 && k < Ayir.AD.length ? k : Ayir.DIGER;
    }

    private static boolean gorunur(Context c, int tarz, int k) {
        int d = c.getPackageManager().getComponentEnabledSetting(simge(c, tarz, k));
        // Manifest'te noktalı takım açık, Android takımı kapalı başlar
        return d == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ? tarz == Tarz.NOKTALI
                : d == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
    }

    private static void goster(Context c, int tarz, int k, boolean acik) {
        if (gorunur(c, tarz, k) == acik) return;
        c.getPackageManager().setComponentEnabledSetting(simge(c, tarz, k), acik ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
    }

    /** Klasör, görünümü ne olursa olsun uygulamalar kısmında duruyor mu? */
    static boolean acik(Context c, int k) {
        for (int t = 0; t < ON.length; t++) if (gorunur(c, t, k)) return true;
        return false;
    }

    static void ayarla(Context c, int k, boolean acik) {
        int secili = Tarz.al(c);
        goster(c, secili, k, acik);
        for (int t = 0; t < ON.length; t++) if (t != secili) goster(c, t, k, false);
    }

    /** Açık klasörlerin simgelerini seçili görünümünkilerle değiştirir. */
    static void esitle(Context c) {
        for (int k = 0; k < Ayir.AD.length; k++) ayarla(c, k, acik(c, k));
    }
}
