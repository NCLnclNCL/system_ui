package com.nearme.instant.router.e;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import com.nearme.instant.router.callback.Callback;
import com.nearme.instant.router.g.e;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class a extends ContentObserver {
    private static Handler e;
    private static HandlerThread f;
    private static final Object g = new Object();
    private Context a;
    private Map<String, Object> b;
    private Callback c;
    private Uri d;

    public a(Context context, Map<String, Object> map, Callback callback, Uri uri) {
        super(a());
        this.a = context;
        this.b = map;
        this.c = callback;
        this.d = uri;
    }

    protected static Handler a() {
        Handler handler;
        synchronized (g) {
            if (f == null || !f.isAlive()) {
                f = new HandlerThread("instant_callback");
                f.start();
                Looper looper = f.getLooper();
                if (looper != null) {
                    e = new Handler(looper);
                } else {
                    e = new Handler();
                }
            }
            handler = e;
        }
        return handler;
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean z) {
        Uri uri = this.d;
        if (uri != null) {
            onChange(z, uri);
            return;
        }
        Context context = this.a;
        if (context != null) {
            context.getContentResolver().unregisterContentObserver(this);
        }
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean z, Uri uri) {
        Context context;
        Uri uri2 = this.d;
        if (uri2 == null || !uri2.equals(uri) || (context = this.a) == null) {
            return;
        }
        Callback callback = this.c;
        if (callback != null) {
            callback.onResponse(this.b, e.a(context, uri));
        }
        this.a.getContentResolver().unregisterContentObserver(this);
    }
}
