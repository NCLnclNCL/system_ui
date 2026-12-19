package com.coloros.common.util;

import android.animation.Animator;
import android.app.Activity;
import android.app.Application;
import android.app.Fragment;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ContentProvider;
import android.content.Context;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.animation.Animation;
import dalvik.system.VMDebug;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TreeSet;

/* JADX INFO: loaded from: classes2.dex */
public class MemoryUtil {
    private static final int CONSTANT_1000 = 1000;
    private static final int CONSTANT_100KB = 100000;
    private static final String DIVIDER = "-------------------------------------------------------------------------------------";

    public static void dump(PrintWriter printWriter) {
        try {
            dumpCoreObjectAmounts(printWriter);
            dumpsysActivity(printWriter);
            dumpsysService(printWriter);
            dumpsysFragment(printWriter);
            dumpWindowViews(printWriter);
            dumpView(printWriter);
            dumpBitmap(printWriter);
            dumpDrawable(printWriter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void dumpCoreObjectAmounts(PrintWriter printWriter) {
        printWriter.println("\nDump core object amounts : ");
        countInstancesOfClass(printWriter, Application.class);
        countInstancesOfClass(printWriter, BroadcastReceiver.class);
        countInstancesOfClass(printWriter, ContentProvider.class);
        countInstancesOfClass(printWriter, ContentObserver.class);
        countInstancesOfClass(printWriter, Context.class);
        countInstancesOfClass(printWriter, Animator.class);
        countInstancesOfClass(printWriter, Animation.class);
    }

    private static void countInstancesOfClass(PrintWriter printWriter, Class cls) {
        printWriter.println("Dump " + cls.getCanonicalName() + " amount in SystemUi : " + VMDebug.countInstancesOfClass(cls, true));
    }

    private static void dumpsysActivity(PrintWriter printWriter) {
        printWriter.println("");
        countInstancesOfClass(printWriter, Activity.class);
        HashMap map = new HashMap();
        for (Object[] objArr : VMDebug.getInstancesOfClasses(new Class[]{Activity.class}, true)) {
            for (Object obj : objArr) {
                if (obj instanceof Activity) {
                    Activity activity = (Activity) obj;
                    map.put(activity.getComponentName().toShortString(), activity);
                }
            }
        }
        Iterator it = new TreeSet(map.keySet()).iterator();
        while (it.hasNext()) {
            Activity activity2 = (Activity) map.get((String) it.next());
            printWriter.println(DIVIDER);
            printWriter.println(activity2.getClass().getCanonicalName() + " ComponentName=" + activity2.getComponentName().toString() + " Window=" + ((Object) activity2.getWindow().getAttributes().getTitle()));
            try {
                activity2.dump(null, null, printWriter, null);
            } catch (Exception unused) {
                printWriter.println("\tDump activity exception");
            }
            printWriter.println(DIVIDER);
        }
    }

    private static void dumpsysService(PrintWriter printWriter) {
        printWriter.println("");
        countInstancesOfClass(printWriter, Service.class);
        ArrayList arrayList = new ArrayList();
        for (Object[] objArr : VMDebug.getInstancesOfClasses(new Class[]{Service.class}, true)) {
            for (Object obj : objArr) {
                arrayList.add(obj.getClass().getCanonicalName());
            }
        }
        Iterator it = new TreeSet(arrayList).iterator();
        while (it.hasNext()) {
            printWriter.println("\t" + ((String) it.next()));
        }
    }

    private static void dumpsysFragment(PrintWriter printWriter) {
        printWriter.println("");
        countInstancesOfClass(printWriter, Fragment.class);
        HashMap map = new HashMap();
        for (Object[] objArr : VMDebug.getInstancesOfClasses(new Class[]{Fragment.class}, true)) {
            for (Object obj : objArr) {
                if (obj instanceof Fragment) {
                    Fragment fragment = (Fragment) obj;
                    String resourceEntryName = "Unknow_" + fragment.hashCode();
                    try {
                        resourceEntryName = fragment.getResources().getResourceEntryName(fragment.getId());
                    } catch (Exception unused) {
                    }
                    map.put(resourceEntryName, fragment);
                }
            }
        }
        for (String str : new TreeSet(map.keySet())) {
            Fragment fragment2 = (Fragment) map.get(str);
            printWriter.println(DIVIDER);
            StringBuilder sb = new StringBuilder();
            sb.append(fragment2.getClass().getCanonicalName());
            sb.append(" : ");
            sb.append(fragment2.toString());
            sb.append(" : ");
            sb.append(str != null ? " idString=" + str : " cannot get idString. ");
            printWriter.println(sb.toString());
            printWriter.println("");
            try {
                fragment2.dump(null, null, printWriter, null);
            } catch (Exception unused2) {
            }
            printWriter.println(DIVIDER);
        }
    }

    private static void dumpWindowViews(PrintWriter printWriter) {
        ArrayList<View> windowViews = WindowManagerGlobal.getInstance().getWindowViews();
        HashMap map = new HashMap();
        for (View view : windowViews) {
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            if (layoutParams != null && (layoutParams instanceof WindowManager.LayoutParams)) {
                map.put(((WindowManager.LayoutParams) layoutParams).getTitle().toString(), view);
            }
        }
        Iterator it = new TreeSet(map.keySet()).iterator();
        while (it.hasNext()) {
            dumpViewRoot(printWriter, (View) map.get((String) it.next()));
        }
    }

    private static void dumpViewRoot(PrintWriter printWriter, View view) {
        WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) view.getLayoutParams();
        printWriter.println("\nDump Winow : " + ((Object) layoutParams.getTitle()));
        printWriter.println(layoutParams.toString());
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        collectViews(view, map, map2);
        Iterator it = map.values().iterator();
        int iIntValue = 0;
        while (it.hasNext()) {
            iIntValue += ((Integer) it.next()).intValue();
        }
        printWriter.println("\tChildren amount in this window : " + iIntValue);
        for (String str : new TreeSet(map.keySet())) {
            printWriter.println("\t\tChildren-Class: " + str + " ---- amount:" + map.get(str));
        }
        for (String str2 : new TreeSet(map2.keySet())) {
            printWriter.println("\t\tView-ID: " + str2 + " ---- child-amount:" + map2.get(str2));
        }
    }

    private static void collectViews(View view, HashMap<String, Integer> map, HashMap<String, Integer> map2) {
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                collectViews(viewGroup.getChildAt(i), map, map2);
            }
        } else {
            String canonicalName = view.getClass().getCanonicalName();
            if (TextUtils.isEmpty(canonicalName)) {
                canonicalName = "Unknown-Object";
            }
            map.put(canonicalName, Integer.valueOf(Integer.parseInt(map.getOrDefault(canonicalName, 0).toString()) + 1));
        }
        String parentName = getParentName(view);
        if (parentName != null) {
            map2.put(parentName, Integer.valueOf(Integer.parseInt(map2.getOrDefault(parentName, 0).toString()) + 1));
        }
    }

    private static String getParentName(View view) {
        Object parent = view.getParent();
        if (parent == null || !(parent instanceof View)) {
            return null;
        }
        View view2 = (View) parent;
        try {
            return view2.getResources().getResourceEntryName(view2.getId());
        } catch (Exception unused) {
            return null;
        }
    }

    private static void dumpView(PrintWriter printWriter) {
        printWriter.println("\nDump view objects. Begin");
        countInstancesOfClass(printWriter, View.class);
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        Object[][] instancesOfClasses = VMDebug.getInstancesOfClasses(new Class[]{View.class}, true);
        int length = instancesOfClasses.length;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (i < length) {
            int i4 = i3;
            int i5 = i2;
            for (Object obj : instancesOfClasses[i]) {
                if (obj instanceof View) {
                    String canonicalName = obj.getClass().getCanonicalName();
                    if (TextUtils.isEmpty(canonicalName)) {
                        canonicalName = "Unknown-Class";
                    }
                    if (!((View) obj).isAttachedToWindow()) {
                        map2.put(canonicalName, Integer.valueOf(Integer.parseInt(((Integer) map2.getOrDefault(canonicalName, 0)).toString()) + 1));
                        i4++;
                    } else {
                        map.put(canonicalName, Integer.valueOf(Integer.parseInt(((Integer) map.getOrDefault(canonicalName, 0)).toString()) + 1));
                        i5++;
                    }
                }
            }
            i++;
            i2 = i5;
            i3 = i4;
        }
        printWriter.println("");
        printWriter.println("\tView amount which has been attached to window : " + i2);
        for (String str : new TreeSet(map.keySet())) {
            printWriter.println("\t\tAttach to window, View-Class: " + str + " ---- amount:" + map.get(str));
        }
        printWriter.println("");
        printWriter.println("\tView amount which does not attached to window : " + i3);
        for (String str2 : new TreeSet(map2.keySet())) {
            printWriter.println("\t\tNot attach to window, View-Class: " + str2 + " ---- amount:" + map2.get(str2));
        }
        printWriter.println("Dump view objects. End");
    }

    private static void dumpBitmap(PrintWriter printWriter) {
        printWriter.println("");
        countInstancesOfClass(printWriter, Bitmap.class);
        HashMap map = new HashMap();
        Object[][] instancesOfClasses = VMDebug.getInstancesOfClasses(new Class[]{Bitmap.class}, true);
        int length = instancesOfClasses.length;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (i < length) {
            int byteCount = i3;
            int i4 = i2;
            for (Object obj : instancesOfClasses[i]) {
                if (obj instanceof Bitmap) {
                    Bitmap bitmap = (Bitmap) obj;
                    int allocationByteCount = bitmap.getAllocationByteCount();
                    i4 += allocationByteCount;
                    byteCount += bitmap.getByteCount();
                    if (bitmap.getAllocationByteCount() > CONSTANT_100KB) {
                        map.put(Integer.valueOf(allocationByteCount), "\t\twidth=" + bitmap.getWidth() + " height=" + bitmap.getHeight() + " format=" + bitmap.getConfig() + " size=" + (allocationByteCount / 1000) + "KB");
                    }
                }
            }
            i++;
            i2 = i4;
            i3 = byteCount;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\tallocationByteCount=");
        sb.append(i2);
        sb.append("bytes | ");
        int i5 = i2 / 1000;
        sb.append(i5);
        sb.append("KB | ");
        sb.append(i5 / 1000);
        sb.append("MB");
        printWriter.println(sb.toString());
        StringBuilder sb2 = new StringBuilder();
        sb2.append("\tbyteCount=");
        sb2.append(i3);
        sb2.append("bytes | ");
        int i6 = i3 / 1000;
        sb2.append(i6);
        sb2.append("KB | ");
        sb2.append(i6 / 1000);
        sb2.append("MB");
        printWriter.println(sb2.toString());
        printWriter.println("\tlarge bitmap objects:");
        Iterator it = new TreeSet(map.keySet()).iterator();
        while (it.hasNext()) {
            printWriter.println((String) map.get((Integer) it.next()));
        }
    }

    private static void dumpDrawable(PrintWriter printWriter) {
        printWriter.println("");
        countInstancesOfClass(printWriter, Drawable.class);
        HashMap map = new HashMap();
        ArrayList arrayList = new ArrayList();
        Object[][] instancesOfClasses = VMDebug.getInstancesOfClasses(new Class[]{Drawable.class}, true);
        int length = instancesOfClasses.length;
        int i = 0;
        int i2 = 0;
        while (i < length) {
            int allocationByteCount = i2;
            for (Object obj : instancesOfClasses[i]) {
                String canonicalName = obj.getClass().getCanonicalName();
                if (TextUtils.isEmpty(canonicalName)) {
                    canonicalName = "Unknown-Class";
                }
                map.put(canonicalName, Integer.valueOf(Integer.parseInt(((Integer) map.getOrDefault(canonicalName, 0)).toString()) + 1));
                if (obj instanceof AnimationDrawable) {
                    arrayList.add(getMemorySizeOfAnimationDrawable((AnimationDrawable) obj));
                } else if (obj instanceof BitmapDrawable) {
                    allocationByteCount += ((BitmapDrawable) obj).getBitmap().getAllocationByteCount();
                }
            }
            i++;
            i2 = allocationByteCount;
        }
        for (String str : new TreeSet(map.keySet())) {
            printWriter.println("\tDrawable-Class: " + str + " ---- amount:" + map.get(str));
            if (AnimationDrawable.class.getCanonicalName().equals(str)) {
                Iterator it = arrayList.iterator();
                while (it.hasNext()) {
                    printWriter.println((String) it.next());
                }
            } else if (BitmapDrawable.class.getCanonicalName().equals(str)) {
                StringBuilder sb = new StringBuilder();
                sb.append("\t\testimate memory size of BitmapDrawable ");
                sb.append(i2);
                sb.append("bytes | ");
                int i3 = i2 / 1000;
                sb.append(i3);
                sb.append("KB | ");
                sb.append(i3 / 1000);
                sb.append("MB");
                printWriter.println(sb.toString());
            }
        }
    }

    private static String getMemorySizeOfAnimationDrawable(AnimationDrawable animationDrawable) {
        int numberOfFrames = animationDrawable.getNumberOfFrames();
        int allocationByteCount = 0;
        int i = 0;
        for (int i2 = 0; i2 < numberOfFrames; i2++) {
            Drawable frame = animationDrawable.getFrame(i2);
            if (frame instanceof BitmapDrawable) {
                allocationByteCount += ((BitmapDrawable) frame).getBitmap().getAllocationByteCount();
                i++;
            }
        }
        return "\t\t" + animationDrawable.hashCode() + " frame-count=" + animationDrawable.getNumberOfFrames() + " estimate-memory-size=" + allocationByteCount + " BitmapDrawable-amount=" + i;
    }
}
