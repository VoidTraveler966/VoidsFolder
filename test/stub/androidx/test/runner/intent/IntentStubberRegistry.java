package androidx.test.runner.intent;
public class IntentStubberRegistry {
static IntentStubber i;public static void registerInstance(IntentStubber x){i=x;}public static IntentStubber getInstance(){return i;}public static boolean isLoaded(){return false;}
}
