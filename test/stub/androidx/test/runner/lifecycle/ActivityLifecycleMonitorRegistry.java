package androidx.test.runner.lifecycle;
public class ActivityLifecycleMonitorRegistry {
static ActivityLifecycleMonitor i;public static void registerInstance(ActivityLifecycleMonitor x){i=x;}public static ActivityLifecycleMonitor getInstance(){return i;}
}
