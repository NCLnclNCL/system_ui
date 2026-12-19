package com.nearme.instant.router.d;

import com.nearme.instant.router.Instant;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class c extends Instant.FromBuilder {
    private Map<String, String> a = new HashMap();

    @Override // com.nearme.instant.router.Instant.FromBuilder
    public String build() {
        JSONObject jSONObject = new JSONObject();
        try {
            for (String str : this.a.keySet()) {
                jSONObject.put(str, this.a.get(str));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jSONObject.toString();
    }

    @Override // com.nearme.instant.router.Instant.FromBuilder
    public Instant.FromBuilder set(String str, String str2) {
        this.a.put(str, str2);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.FromBuilder
    public Instant.FromBuilder setScene(String str) {
        this.a.put("m", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.FromBuilder
    public Instant.FromBuilder setTraceId(String str) {
        this.a.put("t", str);
        return this;
    }
}
