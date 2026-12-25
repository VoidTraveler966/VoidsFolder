package androidx.test.runner.intent;
public class IntentMonitorRegistry {
static IntentMonitor i;public static void registerInstance(IntentMonitor x){i=x;}public static IntentMonitor getInstance(){return i;}
}
