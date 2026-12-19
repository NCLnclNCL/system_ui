package com.oppo.weatherservicesdk.model;

import java.io.Serializable;

/* JADX INFO: loaded from: classes.dex */
public class WeatherResponse<JsonResult> implements Serializable {
    private static final long serialVersionUID = 1;
    public JsonResult data;
    public int errorCode;
    public String errorMessage;
    public String mRequestID;

    public WeatherResponse(String str, int i, String str2, JsonResult jsonresult) {
        this.mRequestID = str;
        this.errorCode = i;
        this.errorMessage = str2;
        this.data = jsonresult;
    }

    public WeatherResponse() {
    }
}
