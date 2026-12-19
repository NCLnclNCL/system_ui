package com.oppo.weatherservicesdk;

/* JADX INFO: loaded from: classes.dex */
public interface BaseCallBack<JsonResult> {
    void onFail(String str);

    void onSuccess(JsonResult jsonresult);
}
