package com.nearme.instant.router.d;

import android.content.Context;
import android.text.TextUtils;
import com.nearme.instant.router.Instant;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class d extends a {
    d(b bVar) {
        super(bVar);
    }

    private Map<String, Object> a() {
        HashMap map = new HashMap();
        if (!TextUtils.isEmpty(this.f)) {
            map.putAll(com.nearme.instant.router.a.a.a(this.f));
        }
        if (this.c != null && this.c.size() > 0 && this.a.containsKey("f")) {
            try {
                JSONObject jSONObject = new JSONObject(this.a.get("f"));
                for (String str : this.c.keySet()) {
                    jSONObject.put(str, this.c.get(str));
                }
                this.a.put("f", jSONObject.toString());
            } catch (Exception unused) {
            }
        }
        map.putAll(this.a);
        if (!map.containsKey("scheme")) {
            map.put("scheme", Instant.SCHEME_OAPS);
        }
        if (!map.containsKey("host")) {
            map.put("host", Instant.HOST_INSTANT);
        }
        return map;
    }

    @Override // com.nearme.instant.router.Instant.Req
    public void preload(Context context) {
        com.nearme.instant.router.g.e.b(context, com.nearme.instant.router.a.a.a(a()), this.a, this.b, this.c, this.d, this.e);
    }

    @Override // com.nearme.instant.router.Instant.Req
    public void request(Context context) {
        com.nearme.instant.router.g.e.a(context.getApplicationContext(), com.nearme.instant.router.a.a.a(a()), this.a, this.b, this.c, this.d, this.e);
    }
}
