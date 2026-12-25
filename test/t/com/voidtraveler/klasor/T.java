package com.voidtraveler.klasor;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import android.app.*; import android.app.job.*; import android.content.*; import android.content.pm.*; import android.graphics.*; import android.graphics.drawable.*;
import android.os.*; import android.view.*; import android.widget.*;
import org.junit.*; import org.junit.runner.RunWith; import org.robolectric.*; import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController; import org.robolectric.shadows.ShadowPackageManager;
import java.util.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=33, qualifiers="tr-w360dp-h712dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class T {
  static final int Y=-1; // kategori yok
  static final Object[][] U={{"com.whatsapp","WhatsApp",4,1},{"com.google.android.youtube","YouTube",2,4},{"com.mojang.minecraftpe","Minecraft",Y,0},
    {"x.oyun1","Çok Uzun Adlı Bir Yarış",0,0},{"x.oyun2","Satranç",Y,0},{"com.android.settings","Ayarlar",Y,3},{"com.google.android.apps.docs.editors.docs","Dokümanlar",7,2},
    {"com.google.android.apps.classroom","Classroom",7,2},{"x.banka","Bankam",Y,5},{"x.kamera","Kamera",Y,4},{"com.microsoft.emmx","Edge",7,3},{"com.microsoft.office.outlook","Outlook",7,1},
    {"x.unity","Kule",Y,0},{"com.kick.mobile","Kick",2,1},{"com.gainsight","Rapor",Y,5},{"x.haber","Gündem",5,5},{"x.o3","Blok",0,0},{"x.o4","Koşu",0,0},{"x.o5","Zıpla",0,0},{"x.o6","Araba",0,0},{"x.o7","Futbol",0,0},{"x.o8","Basket",0,0}};
  Context x; ShadowPackageManager pm; int n=0; Uygulamalar u; int B=720,E=1424;
  void idle(){for(int i=0;i<8;i++){try{Thread.sleep(40);}catch(Exception e){}shadowOf(Looper.getMainLooper()).idle();}}
  void sure(long ms){for(long t=0;t<ms;t+=200){shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(200));try{Thread.sleep(20);}catch(Exception e){}}}
  void kur(String p,String ad,int kat) throws Exception{ComponentName k=new ComponentName(p,p+".Ana");PackageInfo pi=new PackageInfo();pi.packageName=p;pi.applicationInfo=new ApplicationInfo();pi.applicationInfo.packageName=p;pi.applicationInfo.name=ad;pi.applicationInfo.nonLocalizedLabel=ad;pi.applicationInfo.category=kat;
    if(p.equals("x.unity")){java.io.File f=java.io.File.createTempFile("unity",".apk");java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(f));z.putNextEntry(new java.util.zip.ZipEntry("lib/arm64-v8a/libunity.so"));z.close();pi.applicationInfo.sourceDir=f.getPath();}
    ActivityInfo ai=new ActivityInfo();ai.packageName=p;ai.name=p+".Ana";ai.nonLocalizedLabel=ad;ai.applicationInfo=pi.applicationInfo;ai.exported=true;pi.activities=new ActivityInfo[]{ai};pm.addActivityIfNotPresent(k);pm.installPackage(pi);
    IntentFilter f=new IntentFilter(Intent.ACTION_MAIN);f.addCategory(Intent.CATEGORY_LAUNCHER);pm.addIntentFilterForActivity(k,f);
    GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(Color.HSVToColor(new float[]{n++*47%360,.8f,.9f}));pm.addActivityIcon(k,g);}
  @Before public void once() throws Exception{x=RuntimeEnvironment.getApplication();java.lang.reflect.Field f=Uygulamalar.class.getDeclaredField("tek");f.setAccessible(true);f.set(null,null);
    pm=shadowOf(x.getPackageManager());for(Object[] a:U)kur((String)a[0],(String)a[1],(Integer)a[2]);u=Uygulamalar.al(x);}
  void cek(Activity a,String ad) throws Exception{idle();View v=a.getWindow().getDecorView();for(int i=0;i<2;i++){v.measure(View.MeasureSpec.makeMeasureSpec(B,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(E,View.MeasureSpec.EXACTLY));v.layout(0,0,B,E);idle();}
    Bitmap b=Bitmap.createBitmap(B,E,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);if(a instanceof KlasorActivity)c.drawColor(0xFF24405a);v.draw(c);java.io.FileOutputStream o=new java.io.FileOutputStream("/tmp/k"+Build.VERSION.SDK_INT+"_"+ad+".png");b.compress(Bitmap.CompressFormat.PNG,100,o);o.close();}
  static View bul(View v,String s){if(v instanceof TextView&&s.contentEquals(((TextView)v).getText())&&v.isShown())return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View r=bul(((ViewGroup)v).getChildAt(i),s);if(r!=null)return r;}return null;}
  static Switch sw(View v,String s){if(v instanceof Switch&&s.contentEquals(((Switch)v).getText()))return(Switch)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){Switch r=sw(((ViewGroup)v).getChildAt(i),s);if(r!=null)return r;}return null;}
  static GridView izg(View v){if(v instanceof GridView)return(GridView)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){GridView r=izg(((ViewGroup)v).getChildAt(i));if(r!=null)return r;}return null;}
  View kok(Activity a){return a.getWindow().getDecorView();}
  @Test public void ayirma(){u.tazele(null);idle();assertEquals(U.length,u.hepsi.size());
    for(Object[] a:U)for(Uygulamalar.Uyg q:u.hepsi)if(q.paket.equals(a[0]))assertEquals((String)a[1],Ayir.AD[(Integer)a[3]],Ayir.AD[u.klasoru(q)]);}
  @Test public void ekranaKoyma() throws Exception{ActivityController<AnaActivity> c=Robolectric.buildActivity(AnaActivity.class).setup();AnaActivity a=c.get();idle();c.windowFocusChanged(true);cek(a,"ana");
    assertNotNull(((JobScheduler)x.getSystemService("jobscheduler")).getPendingJob(1));
    bul(kok(a),"Hepsini ana ekrana koy").performClick();for(int i=0;i<12;i++){idle();sure(600);}
    assertEquals(6,Kisayol.ekrandakiler(x).size());assertNull(bul(kok(a),"Hepsini ana ekrana koy"));cek(a,"ana2");}
  @Test public void yeniUygulama() throws Exception{u.tazele(null);idle();Kisayol.yonetici(x).requestPinShortcut(Kisayol.yap(u,0),null);u.tazele(null);idle();
    SharedPreferences s=x.getSharedPreferences("resim",0);String once=s.getString("klasor0","");assertTrue(once.length()>0);
    kur("x.yeni","Aaa Yeni",0);u.tazele(null);idle();assertNotEquals(once,s.getString("klasor0",""));assertEquals("Aaa Yeni",u.klasor(0).get(0).ad);
    x.getPackageManager();pm.deletePackage("x.yeni");u.tazele(null);idle();assertEquals(once,s.getString("klasor0",""));}
  @Test public void vazgecme() throws Exception{ShadowPackageManager q=pm;shadowOf(Kisayol.yonetici(x)).setIsRequestPinShortcutSupported(false);AnaActivity a=Robolectric.buildActivity(AnaActivity.class).setup().get();idle();
    bul(kok(a),"Koy").performClick();idle();assertEquals(0,Kisayol.ekrandakiler(x).size());assertNotNull(org.robolectric.shadows.ShadowToast.getLatestToast());}
  KlasorActivity pencere(int k){return Robolectric.buildActivity(KlasorActivity.class,Kisayol.yap(u,k).getIntent()).setup().get();}
  @Test public void pencereVeTasima() throws Exception{u.tazele(null);idle();KlasorActivity a=pencere(0);cek(a,"oyun");GridView g=izg(kok(a));assertEquals(10,g.getCount());
    Uygulamalar.Uyg w=(Uygulamalar.Uyg)g.getItemAtPosition(0);
    g.getOnItemLongClickListener().onItemLongClick(g,null,0,0);cek(a,"tasi");a.onBackPressed();assertFalse(a.isFinishing());idle();
    g=izg(kok(a));g.getOnItemLongClickListener().onItemLongClick(g,null,0,0);bul(kok(a),"Okul").performClick();idle();
    assertEquals(9,izg(kok(a)).getCount());assertEquals(3,u.klasor(2).size());
    // elle seçim süreç yeniden başlayınca da durur
    java.lang.reflect.Field f=Uygulamalar.class.getDeclaredField("tek");f.setAccessible(true);f.set(null,null);Uygulamalar y=Uygulamalar.al(x);assertEquals(3,y.klasor(2).size());y.tazele(null);idle();assertEquals(3,y.klasor(2).size());
    g=izg(kok(a));Uygulamalar.Uyg o=(Uygulamalar.Uyg)g.getItemAtPosition(1);cek(a,"sonra");g.performItemClick(null,1,1);Intent i=shadowOf(a).getNextStartedActivity();assertEquals(o.kimlik,i.getComponent().flattenToString());assertTrue(a.isFinishing());}
  @Test public void kapanma() throws Exception{KlasorActivity a=pencere(5);cek(a,"diger");((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0).performClick();assertTrue(a.isFinishing());}
  @Test @Config(qualifiers="tr-w712dp-h360dp-land-xhdpi") public void yatay() throws Exception{B=1424;E=720;u.tazele(null);idle();cek(pencere(0),"yatay");}
  @Test public void kisayolResmi() throws Exception{u.tazele(null);idle();java.io.FileOutputStream o=new java.io.FileOutputStream("/tmp/k"+Build.VERSION.SDK_INT+"_kisayol.png");Kisayol.resim(u,0,true).compress(Bitmap.CompressFormat.PNG,100,o);o.close();
    android.graphics.drawable.Drawable d=x.getDrawable(R.mipmap.ikon);Bitmap b=Bitmap.createBitmap(216,216,Bitmap.Config.ARGB_8888);d.setBounds(0,0,216,216);d.draw(new Canvas(b));o=new java.io.FileOutputStream("/tmp/k"+Build.VERSION.SDK_INT+"_ikon.png");b.compress(Bitmap.CompressFormat.PNG,100,o);o.close();}
  @Test public void cekmece() throws Exception{u.tazele(null);idle();PackageManager m=x.getPackageManager();
    for(int t=0;t<2;t++)for(int k=0;k<6;k++){ActivityInfo ai=m.getActivityInfo(Cekmece.simge(x,t,k),PackageManager.MATCH_DISABLED_COMPONENTS);assertEquals(Ayir.AD[k],ai.loadLabel(m).toString());assertTrue(ai.exported);assertTrue((ai.flags&ActivityInfo.FLAG_EXCLUDE_FROM_RECENTS)!=0);
      KlasorActivity a=Robolectric.buildActivity(KlasorActivity.class,new Intent(Intent.ACTION_MAIN).setComponent(Cekmece.simge(x,t,k))).setup().get();idle();assertNotNull(Ayir.AD[k],bul(kok(a),Ayir.AD[k]));}
    int gorunen=0;for(ResolveInfo r:m.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(x.getPackageName()),0))gorunen++;assertEquals(7,gorunen);
    AnaActivity a=Robolectric.buildActivity(AnaActivity.class).setup().get();E=2200;cek(a,"anahtar");sw(kok(a),"Medya").setChecked(false);assertFalse(Cekmece.acik(x,4));assertTrue(Cekmece.acik(x,3));sw(kok(a),"Medya").setChecked(true);assertTrue(Cekmece.acik(x,4));
    int[] r={R.mipmap.ikon,R.mipmap.ikon_oyun,R.mipmap.ikon_sosyal,R.mipmap.ikon_okul,R.mipmap.ikon_arac,R.mipmap.ikon_medya,R.mipmap.ikon_diger};r=Arrays.copyOf(r,13);System.arraycopy(new int[]{R.mipmap.android_oyun,R.mipmap.android_sosyal,R.mipmap.android_okul,R.mipmap.android_arac,R.mipmap.android_medya,R.mipmap.android_diger},0,r,7,6);Bitmap b=Bitmap.createBitmap(13*220,216,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(0xFF555555);
    for(int i=0;i<13;i++){android.graphics.drawable.Drawable d=x.getDrawable(r[i]);d.setBounds(0,0,216,216);d.draw(c);c.translate(220,0);}java.io.FileOutputStream o=new java.io.FileOutputStream("/tmp/k"+Build.VERSION.SDK_INT+"_ikonlar.png");b.compress(Bitmap.CompressFormat.PNG,100,o);o.close();}
  @Test public void arkadaKalmaz(){ActivityController<KlasorActivity> c=Robolectric.buildActivity(KlasorActivity.class,Kisayol.yap(u,0).getIntent()).setup();c.pause().stop();assertTrue(c.get().isFinishing());}
  @Test public void androidTarzi() throws Exception{u.tazele(null);idle();Kisayol.yonetici(x).requestPinShortcut(Kisayol.yap(u,0),null);u.tazele(null);idle();SharedPreferences r=x.getSharedPreferences("resim",0);String once=r.getString("klasor0","");
    AnaActivity a=Robolectric.buildActivity(AnaActivity.class).setup().get();idle();bul(kok(a),"Android").performClick();idle();assertEquals(Tarz.ANDROID,Tarz.al(x));assertNotEquals(once,r.getString("klasor0",""));E=2600;cek(a,"tarz");E=1424;
    KlasorActivity k=pencere(0);cek(k,"and_oyun");GridView g=izg(kok(k));g.getOnItemLongClickListener().onItemLongClick(g,null,0,0);cek(k,"and_tasi");
    java.io.FileOutputStream o=new java.io.FileOutputStream("/tmp/k"+Build.VERSION.SDK_INT+"_and_kisayol.png");Kisayol.resim(u,0,true).compress(Bitmap.CompressFormat.PNG,100,o);o.close();
    bul(kok(a),"Noktalı").performClick();idle();assertEquals(once,r.getString("klasor0",""));}
  Set<String> simgeler(){Set<String> l=new TreeSet<>();for(ResolveInfo r:x.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(x.getPackageName()),0))l.add(r.activityInfo.name.substring("com.voidtraveler.klasor.".length()));return l;}
  @Test public void simgeTakimi(){assertEquals(new TreeSet<>(Arrays.asList("AnaActivity","Klasor0","Klasor1","Klasor2","Klasor3","Klasor4","Klasor5")),simgeler());
    Cekmece.ayarla(x,4,false);Tarz.koy(x,1);new Guncellendi().onReceive(x,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));
    Set<String> b=new TreeSet<>(Arrays.asList("AnaActivity","KlasorAndroid0","KlasorAndroid1","KlasorAndroid2","KlasorAndroid3","KlasorAndroid5"));assertEquals(b,simgeler());Cekmece.esitle(x);assertEquals(b,simgeler());
    Cekmece.ayarla(x,0,false);Cekmece.ayarla(x,4,true);Tarz.koy(x,0);Cekmece.esitle(x);assertEquals(new TreeSet<>(Arrays.asList("AnaActivity","Klasor1","Klasor2","Klasor3","Klasor4","Klasor5")),simgeler());}
  static EditText kutu(View v){if(v instanceof EditText)return(EditText)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){EditText r=kutu(((ViewGroup)v).getChildAt(i));if(r!=null)return r;}return null;}
  @Test public void etiketler() throws Exception{PackageManager m=x.getPackageManager();for(String on:new String[]{"Klasor","KlasorAndroid"}){
    for(int i=0;i<Cekmece.HAZIR.length;i++)assertEquals(Cekmece.HAZIR[i],m.getActivityInfo(new ComponentName(x.getPackageName(),"com.voidtraveler.klasor."+on+i),PackageManager.MATCH_DISABLED_COMPONENTS).loadLabel(m).toString());
    for(int i=0;i<Klasorler.EN_COK;i++){ActivityInfo a=m.getActivityInfo(new ComponentName(x.getPackageName(),"com.voidtraveler.klasor."+on+"Bos"+i),PackageManager.MATCH_DISABLED_COMPONENTS);assertEquals("Klasör "+(i+1),a.loadLabel(m).toString());assertNotNull(a.loadIcon(m));}}}
  @Test public void yeniKlasor() throws Exception{u.tazele(null);idle();AnaActivity a=Robolectric.buildActivity(AnaActivity.class).setup().get();idle();shadowOf(a).getNextStartedActivity();
    bul(kok(a),"Yeni klasör").performClick();Intent it=shadowOf(a).getNextStartedActivity();ActivityController<KlasorActivity> c=Robolectric.buildActivity(KlasorActivity.class,it).setup();KlasorActivity k=c.get();cek(k,"yeni");
    kutu(kok(k)).setText("oyun");bul(kok(k),"Oluştur").performClick();assertEquals("ayni ad olmaz",6,Klasorler.hepsi(x).size());
    kutu(kok(k)).setText("  ");bul(kok(k),"Oluştur").performClick();assertEquals(6,Klasorler.hepsi(x).size());
    kutu(kok(k)).setText("Yarış");bul(kok(k),"Oluştur").performClick();idle();assertEquals("Yarış",Klasorler.ad(x,6));cek(k,"ekle");
    GridView g=izg(kok(k));int n=g.getCount();assertEquals(u.hepsi.size(),n);String p0=((Uygulamalar.Uyg)g.getItemAtPosition(0)).ad;g.performItemClick(null,0,0);g.performItemClick(null,0,0);assertEquals(n-2,g.getCount());
    bul(kok(k),"Bitti").performClick();idle();assertEquals(2,izg(kok(k)).getCount());assertEquals(p0,u.klasor(6).get(0).ad);cek(k,"yarisi");
    assertTrue(simgeler().contains("KlasorBos6"));KlasorActivity y=Robolectric.buildActivity(KlasorActivity.class,new Intent(Intent.ACTION_MAIN).setComponent(new ComponentName(x.getPackageName(),"com.voidtraveler.klasor.KlasorBos6"))).setup().get();idle();assertNotNull(bul(kok(y),"Yarış"));
    // hazir ada cevir: uygulamalar kisminda kendi adiyla
    bul(kok(k),"Düzenle").performClick();cek(k,"duzen");bul(kok(k),"Spor").performClick();bul(kok(k),"Kaydet").performClick();idle();assertNotNull(bul(kok(k),"Spor"));assertFalse(simgeler().contains("KlasorBos6"));assertTrue(simgeler().contains("Klasor12"));
    Tarz.koy(x,1);Cekmece.esitle(x);assertTrue(simgeler().contains("KlasorAndroid12"));assertEquals(8,simgeler().size());
    a=Robolectric.buildActivity(AnaActivity.class).setup().get();E=3000;cek(a,"ana5");E=1424;
    // sil
    bul(kok(k),"Düzenle").performClick();bul(kok(k),"Klasörü sil").performClick();assertEquals(7,Klasorler.hepsi(x).size());bul(kok(k),"Silmek için bir daha dokun").performClick();idle();assertTrue(k.isFinishing());assertEquals(6,Klasorler.hepsi(x).size());assertEquals(7,simgeler().size());
    int t=0;for(int i:Klasorler.hepsi(x))t+=u.klasor(i).size();assertEquals(u.hepsi.size(),t);}
  @Test public void adDegistir() throws Exception{u.tazele(null);idle();Kisayol.yonetici(x).requestPinShortcut(Kisayol.yap(u,0),null);KlasorActivity k=pencere(0);bul(kok(k),"Düzenle").performClick();assertNull(bul(kok(k),"Klasörü sil"));kutu(kok(k)).setText("Oyunlar");bul(kok(k),"Kaydet").performClick();idle();
    assertEquals("Oyunlar",Kisayol.yonetici(x).getPinnedShortcuts().get(0).getShortLabel().toString());assertTrue(simgeler().contains("Klasor6"));assertFalse(simgeler().contains("Klasor0"));assertEquals(10,u.klasor(0).size());
    KlasorActivity y=Robolectric.buildActivity(KlasorActivity.class,new Intent(Intent.ACTION_MAIN).setComponent(new ComponentName(x.getPackageName(),"com.voidtraveler.klasor.Klasor6"))).setup().get();idle();assertNotNull(bul(kok(y),"Oyunlar"));
    for(int i=0;i<10;i++){assertNull(Klasorler.sorun(x,-1,"K"+i));Klasorler.ac(x,"K"+i);}assertNotNull(Klasorler.sorun(x,-1,"Fazla"));Cekmece.esitle(x);assertEquals(17,simgeler().size());}
  @Test public void eskiSurumden(){String o="com.voidtraveler.klasor.";PackageManager m=x.getPackageManager();Tarz.koy(x,1);for(int i=0;i<6;i++){m.setComponentEnabledSetting(new ComponentName(x.getPackageName(),o+"Klasor"+i),2,1);if(i!=5)m.setComponentEnabledSetting(new ComponentName(x.getPackageName(),o+"KlasorAndroid"+i),1,1);}
    Set<String> b=simgeler();new Guncellendi().onReceive(x,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));assertEquals(b,simgeler());assertFalse(Cekmece.acik(x,5));assertTrue(Cekmece.acik(x,0));}
}
