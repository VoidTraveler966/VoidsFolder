package androidx.test.runner.lifecycle;
public class ApplicationLifecycleMonitorRegistry {
static ApplicationLifecycleMonitor i;public static void registerInstance(ApplicationLifecycleMonitor x){i=x;}public static ApplicationLifecycleMonitor getInstance(){return i;}
}
