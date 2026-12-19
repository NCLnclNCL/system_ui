package com.nearme.instant.router.g;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import com.nearme.instant.router.callback.Callback;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class c {

    private static class a extends Callback {
        private Callback a;
        private Context b;
        private String c;

        public a(Context context, String str, Callback callback) {
            this.a = callback;
            this.b = context;
            this.c = str;
        }

        @Override // com.nearme.instant.router.callback.Callback
        public void onResponse(Callback.Response response) {
            if (response != null && response.getCode() == 1) {
                try {
                    d.d("GameUtil", "wrapper onResponse " + response);
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName("com.nearme.instant.platform", "com.nearme.instant.quickgame.activity.GameTransferActivity"));
                    intent.putExtra("req_uri", this.c);
                    this.b.startActivity(intent);
                } catch (Exception e) {
                    d.d("GameUtil", "wrapper onResponse ex:" + e.getMessage());
                    response = new Callback.Response();
                    response.setCode(-4);
                    response.setMsg("start transform page failed");
                }
            }
            Callback callback = this.a;
            if (callback != null) {
                callback.onResponse(response);
            }
        }
    }

    public static Callback a(Context context, String str, Callback callback) {
        if (callback == null) {
            callback = new Callback() { // from class: com.nearme.instant.router.g.c.1
                @Override // com.nearme.instant.router.callback.Callback
                public void onResponse(Callback.Response response) {
                    d.a("GameUtil", "wrapCallback onResponse=" + response);
                }
            };
        }
        return new a(context, str, callback);
    }

    public static boolean a(Context context, String str, Map<String, String> map) {
        if (str == null || !str.startsWith("hap://game") || h.c(context) < 3100) {
            return false;
        }
        try {
            if ("1".equals(Uri.parse(str).getQueryParameter("in_one_task"))) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map != null && "1".equals(map.get("in_one_task"));
    }
}
