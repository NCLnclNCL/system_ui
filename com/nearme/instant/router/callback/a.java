package com.nearme.instant.router.callback;

import com.nearme.instant.router.g.d;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class a extends Callback {
    private final String a = "router_response";
    private Callback b;

    public void a(Callback callback) {
        if (callback == null) {
            callback = new b();
        }
        this.b = callback;
    }

    @Override // com.nearme.instant.router.callback.Callback
    public void onResponse(Callback.Response response) {
        if (1 != response.getCode()) {
            HashMap map = new HashMap();
            map.put("failMsg", response.getMsg());
            com.nearme.instant.router.f.a.a().b().onStat(map);
        }
        d.b("router_response", response.toString());
        Callback callback = this.b;
        if (callback != null) {
            callback.onResponse(response);
            this.b = null;
        }
    }
}
