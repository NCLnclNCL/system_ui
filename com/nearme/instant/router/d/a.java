package com.nearme.instant.router.d;

import com.nearme.instant.router.Instant;
import com.nearme.instant.router.callback.Callback;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class a extends Instant.Req {
    Map<String, String> a;
    Map<String, String> b;
    Map<String, String> c;
    Map<String, String> d;
    Callback e;
    String f;

    a(b bVar) {
        this.a = bVar.a;
        this.b = bVar.b;
        this.c = bVar.c;
        this.d = bVar.d;
        this.e = bVar.e;
        this.f = bVar.f;
    }
}
