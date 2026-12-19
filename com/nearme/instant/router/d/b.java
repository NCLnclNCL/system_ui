package com.nearme.instant.router.d;

import android.text.TextUtils;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.nearme.instant.router.Instant;
import com.nearme.instant.router.callback.Callback;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class b extends Instant.Builder {
    Map<String, String> a = new HashMap();
    Map<String, String> b = new HashMap();
    Map<String, String> c = null;
    Map<String, String> d = null;
    Callback e;
    String f;

    public b(String str, String str2) {
        b(str);
        a(str2);
    }

    private Instant.Builder a(String str) {
        this.b.put("secret", str);
        return this;
    }

    private Instant.Builder b(String str) {
        this.b.put("origin", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Req build() {
        return (TextUtils.isEmpty(this.f) || this.f.startsWith("oaps://instant/app")) ? new d(this) : new e(this);
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder putExtra(String str, String str2) {
        if (this.d == null) {
            this.d = new HashMap();
        }
        this.d.put(str, str2);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder putStat(String str, String str2) {
        if (this.c == null) {
            this.c = new HashMap();
        }
        this.c.put(str, str2);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder setCallback(Callback callback) {
        this.e = callback;
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder setExtra(String str) {
        this.a.put("ext", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder setFrom(String str) {
        this.a.put("f", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    @Deprecated
    public Instant.Builder setPackage(String str) {
        this.a.put("pkg", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    @Deprecated
    public Instant.Builder setPage(String str) {
        this.a.put("page", str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    @Deprecated
    public Instant.Builder setPath(String str) {
        this.a.put(Constants.MessagerConstants.PATH_KEY, str);
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder setRequestUrl(String str) {
        this.f = str;
        return this;
    }

    @Override // com.nearme.instant.router.Instant.Builder
    public Instant.Builder signAsPlatform() {
        this.b.put("sgtp", "1");
        return this;
    }
}
