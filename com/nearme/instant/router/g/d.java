package com.nearme.instant.router.g;

import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class d {
    private static boolean a = false;

    public static void a() {
        a = true;
    }

    public static void a(String str, String str2) {
        if (a) {
            Log.d(str, str2);
        }
    }

    public static void b(String str, String str2) {
        if (a) {
            Log.i(str, str2);
        }
    }

    public static void c(String str, String str2) {
        Log.w(str, str2);
    }

    public static void d(String str, String str2) {
        Log.e(str, str2);
    }
}
