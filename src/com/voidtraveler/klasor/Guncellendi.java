package com.voidtraveler.klasor;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Uygulama güncellenince simgeleri seçili görünüme uydurur. */
public class Guncellendi extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) Cekmece.esitle(c);
    }
}
