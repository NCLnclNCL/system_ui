package com.nearme.instant.router.g;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.text.TextUtils;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig;
import com.nearme.instant.router.Instant;
import com.nearme.instant.router.callback.Callback;
import com.nearme.instant.router.ui.UpdateActivity;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class e {
    private static Handler a;
    private static Handler b;
    private static com.nearme.instant.router.callback.a c = new com.nearme.instant.router.callback.a();

    private static ContentValues a(String str, Map<String, String> map, Map<String, String> map2, Map<String, String> map3, Map<String, String> map4, String str2, String str3) {
        ContentValues contentValues = new ContentValues();
        a(contentValues, "sgtp", map.get("sgtp"));
        a(contentValues, "req_url", b.a(str2, str));
        a(contentValues, "from", "ins_sdk");
        a(contentValues, "origin", str3);
        a(contentValues, "EXTRA_DEEPLINK_PARAMS", map2);
        a(contentValues, "EXTRA_STAT_PARAMS", map3);
        a(contentValues, "EXTRA_EXTEND_PARAMS", map4);
        return contentValues;
    }

    public static Cursor a(Context context, Uri uri) {
        try {
            return context.getContentResolver().query(uri, null, null, null, null);
        } catch (Throwable th) {
            th.printStackTrace();
            return null;
        }
    }

    private static Uri a(String str, String str2) {
        Uri uri = Uri.parse(str);
        return Uri.parse("content://" + uri.getScheme() + "_" + uri.getHost() + "/" + str2);
    }

    public static com.nearme.instant.router.callback.a a() {
        return c;
    }

    private static String a(Map<String, ?> map) {
        StringBuilder sb = new StringBuilder();
        for (String str : map.keySet()) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(str);
            sb.append("=");
            sb.append(map.get(str));
        }
        return sb.toString();
    }

    private static void a(ContentValues contentValues, String str, String str2) {
        if (TextUtils.isEmpty(str2)) {
            return;
        }
        contentValues.put(str, str2);
    }

    private static void a(ContentValues contentValues, String str, Map<String, ?> map) {
        if (map == null || map.size() <= 0) {
            return;
        }
        contentValues.put(str, a(map));
    }

    private static void a(Context context, String str) throws com.nearme.instant.router.c.a {
        if (!h.b(context)) {
            throw new com.nearme.instant.router.c.a(104, str);
        }
    }

    public static synchronized void a(final Context context, final String str, final Map<String, String> map, final Map<String, String> map2, final Map<String, String> map3, final Map<String, String> map4, Callback callback) {
        c();
        if (c.a(context, str, map4)) {
            callback = c.a(context, str, callback);
        }
        c.a(callback);
        a.post(new Runnable() { // from class: com.nearme.instant.router.g.e.1
            @Override // java.lang.Runnable
            public void run() {
                if (h.c(context) >= 1100) {
                    e.c(str, context, map2, map, map3, map4);
                    return;
                }
                Intent intent = new Intent(context, (Class<?>) UpdateActivity.class);
                intent.addFlags(268435456);
                context.startActivity(intent);
            }
        });
    }

    private static void a(Exception exc, final Context context, String str, final Callback callback) {
        final Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
        if (intent.resolveActivity(context.getPackageManager()) == null) {
            c(callback, exc);
            return;
        }
        if (b == null) {
            b = new Handler(Looper.getMainLooper());
        }
        b.post(new Runnable() { // from class: com.nearme.instant.router.g.e.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    context.startActivity(intent);
                    e.a.post(new Runnable() { // from class: com.nearme.instant.router.g.e.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            e.b(callback);
                        }
                    });
                } catch (Exception e) {
                    e.c(callback, e);
                }
            }
        });
    }

    private static void a(Map<String, String> map, String str) throws com.nearme.instant.router.c.a {
        if (!map.containsKey("origin")) {
            throw new com.nearme.instant.router.c.a(102, str);
        }
        if (!map.containsKey("secret")) {
            throw new com.nearme.instant.router.c.a(103, str);
        }
    }

    public static boolean a(String str) {
        Uri uri;
        if (TextUtils.isEmpty(str) || (uri = Uri.parse(str)) == null) {
            return false;
        }
        if (!Instant.SCHEME_OAPS.equals(uri.getScheme()) && !"hap".equals(uri.getScheme())) {
            return false;
        }
        if (!Instant.SCHEME_OAPS.equals(uri.getScheme()) || Instant.HOST_INSTANT.equals(uri.getHost())) {
            return !TextUtils.isEmpty(uri.getPath());
        }
        return false;
    }

    private static Uri b(String str, String str2) {
        Uri uri = Uri.parse(str);
        return Uri.parse("content://preload_" + uri.getScheme() + "_" + uri.getHost() + "/" + str2);
    }

    private static Map<String, Object> b(Map<String, String> map) {
        HashMap map2 = new HashMap();
        map2.putAll(map);
        map2.put("ts", String.valueOf(System.currentTimeMillis()));
        map2.put(BRPluginConfig.VERSION, h.a());
        return map2;
    }

    public static void b(final Context context, final String str, final Map<String, String> map, final Map<String, String> map2, final Map<String, String> map3, final Map<String, String> map4, Callback callback) {
        c();
        c.a(callback);
        a.post(new Runnable() { // from class: com.nearme.instant.router.g.e.2
            @Override // java.lang.Runnable
            public void run() {
                e.d(str, context, map2, map, map3, map4);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void b(Callback callback) {
        Callback.Response response = new Callback.Response();
        response.setCode(1);
        response.setMsg("success");
        callback.onResponse(response);
    }

    private static synchronized void c() {
        if (a == null || a.getLooper() == null) {
            HandlerThread handlerThread = new HandlerThread("instant-req");
            handlerThread.start();
            if (handlerThread.getLooper() != null) {
                a = new Handler(handlerThread.getLooper());
            } else {
                a = new Handler();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void c(final Callback callback, final Throwable th) {
        if (g.a()) {
            a.post(new Runnable() { // from class: com.nearme.instant.router.g.e.4
                @Override // java.lang.Runnable
                public void run() {
                    e.d(callback, th);
                }
            });
        } else {
            d(callback, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x0076, code lost:
    
        if (r10.startsWith("hap://") != false) goto L17;
     */
    /* JADX WARN: Code restructure failed: missing block: B:17:0x0078, code lost:
    
        a(r12, r11, r10, com.nearme.instant.router.g.e.c);
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0095, code lost:
    
        if (r10.startsWith("hap://") != false) goto L17;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:?, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void c(java.lang.String r10, android.content.Context r11, java.util.Map<java.lang.String, java.lang.String> r12, java.util.Map<java.lang.String, java.lang.String> r13, java.util.Map<java.lang.String, java.lang.String> r14, java.util.Map<java.lang.String, java.lang.String> r15) {
        /*
            java.lang.String r0 = "hap://"
            java.lang.String r1 = "pkg"
            java.lang.String r2 = ""
            if (r10 == 0) goto L16
            boolean r3 = r10.contains(r1)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            if (r3 == 0) goto L16
            android.net.Uri r3 = android.net.Uri.parse(r10)     // Catch: java.lang.Exception -> L16 java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.lang.String r2 = r3.getQueryParameter(r1)     // Catch: java.lang.Exception -> L16 java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
        L16:
            a(r11, r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            a(r12, r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.util.Map r1 = b(r12)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.lang.String r2 = "secret"
            java.lang.Object r2 = r1.get(r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r8 = r2
            java.lang.String r8 = (java.lang.String) r8     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.lang.String r2 = "origin"
            java.lang.Object r2 = r1.get(r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r9 = r2
            java.lang.String r9 = (java.lang.String) r9     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.lang.String r2 = a(r1)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            java.lang.String r2 = com.nearme.instant.router.g.b.a(r8, r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            android.net.Uri r2 = a(r10, r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r3 = r10
            r4 = r12
            r5 = r13
            r6 = r14
            r7 = r15
            android.content.ContentValues r12 = a(r3, r4, r5, r6, r7, r8, r9)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            com.nearme.instant.router.e.a r13 = new com.nearme.instant.router.e.a     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            com.nearme.instant.router.callback.a r14 = com.nearme.instant.router.g.e.c     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r13.<init>(r11, r1, r14, r2)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            android.content.ContentResolver r14 = r11.getContentResolver()     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r15 = 0
            r14.registerContentObserver(r2, r15, r13)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            android.content.ContentResolver r13 = r11.getContentResolver()     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            r13.insert(r2, r12)     // Catch: java.lang.Throwable -> L5e java.lang.SecurityException -> L65 java.lang.IllegalArgumentException -> L84
            goto L98
        L5e:
            r10 = move-exception
            com.nearme.instant.router.callback.a r11 = com.nearme.instant.router.g.e.c
            c(r11, r10)
            goto L98
        L65:
            r12 = move-exception
            java.lang.String r13 = r12.getMessage()
            java.lang.String r14 = "Failed to find provider hap_app"
            boolean r13 = r13.contains(r14)
            if (r13 == 0) goto L7e
            boolean r13 = r10.startsWith(r0)
            if (r13 == 0) goto L7e
        L78:
            com.nearme.instant.router.callback.a r13 = com.nearme.instant.router.g.e.c
            a(r12, r11, r10, r13)
            goto L98
        L7e:
            com.nearme.instant.router.callback.a r10 = com.nearme.instant.router.g.e.c
            c(r10, r12)
            goto L98
        L84:
            r12 = move-exception
            java.lang.String r13 = r12.getMessage()
            java.lang.String r14 = "Unknown URL content"
            boolean r13 = r13.contains(r14)
            if (r13 == 0) goto L7e
            boolean r13 = r10.startsWith(r0)
            if (r13 == 0) goto L7e
            goto L78
        L98:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.nearme.instant.router.g.e.c(java.lang.String, android.content.Context, java.util.Map, java.util.Map, java.util.Map, java.util.Map):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void d(Callback callback, Throwable th) {
        Callback.Response response = new Callback.Response();
        response.setCode(-8);
        response.setMsg(th.getMessage());
        callback.onResponse(response);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void d(String str, Context context, Map<String, String> map, Map<String, String> map2, Map<String, String> map3, Map<String, String> map4) {
        String queryParameter = "";
        if (str != null) {
            try {
                if (str.contains("pkg")) {
                    try {
                        queryParameter = Uri.parse(str).getQueryParameter("pkg");
                    } catch (Exception unused) {
                    }
                }
            } catch (Throwable th) {
                c(c, th);
                return;
            }
        }
        a(context, queryParameter);
        a(map, queryParameter);
        Map<String, Object> mapB = b(map);
        String str2 = (String) mapB.get("secret");
        String str3 = (String) mapB.get("origin");
        Uri uriB = b(str, b.a(str2, a((Map<String, ?>) mapB)));
        ContentValues contentValuesA = a(str, map, map2, map3, map4, str2, str3);
        context.getContentResolver().registerContentObserver(uriB, false, new com.nearme.instant.router.e.a(context, mapB, c, uriB));
        context.getContentResolver().insert(uriB, contentValuesA);
    }
}
