package com.voidtraveler.klasor;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

/** Birkaç saatte bir yeni uygulamalara bakar ve ana ekrandaki klasör resimlerini yeniler. */
public class TazeleIsi extends JobService {
    private static final int NO = 1;

    static void kur(Context c) {
        JobScheduler j = c.getSystemService(JobScheduler.class);
        if (j.getPendingJob(NO) != null) return;
        j.schedule(new JobInfo.Builder(NO, new ComponentName(c, TazeleIsi.class))
                .setPeriodic(3 * 60 * 60 * 1000L).setPersisted(true).build());
    }

    @Override public boolean onStartJob(final JobParameters p) {
        Uygulamalar.al(this).tazele(new Runnable() { public void run() { jobFinished(p, false); } });
        return true;
    }

    @Override public boolean onStopJob(JobParameters p) { return false; }
}
