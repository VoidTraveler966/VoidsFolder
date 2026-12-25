package androidx.test.internal.runner.lifecycle;
public class ActivityLifecycleMonitorImpl implements androidx.test.runner.lifecycle.ActivityLifecycleMonitor {
java.util.Map<android.app.Activity,androidx.test.runner.lifecycle.Stage> m=new java.util.WeakHashMap<>();
public void signalLifecycleChange(androidx.test.runner.lifecycle.Stage s,android.app.Activity a){m.put(a,s);}
public void addLifecycleCallback(androidx.test.runner.lifecycle.ActivityLifecycleCallback c){}public void removeLifecycleCallback(androidx.test.runner.lifecycle.ActivityLifecycleCallback c){}
public androidx.test.runner.lifecycle.Stage getLifecycleStageOf(android.app.Activity a){return m.get(a);}
public java.util.Collection<android.app.Activity> getActivitiesInStage(androidx.test.runner.lifecycle.Stage s){java.util.List<android.app.Activity> l=new java.util.ArrayList<>();for(android.app.Activity a:m.keySet())if(m.get(a)==s)l.add(a);return l;}
}
