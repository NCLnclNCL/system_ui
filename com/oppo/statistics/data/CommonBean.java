package com.oppo.statistics.data;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes.dex */
public class CommonBean implements StatisticBean {
    private String mAppId;
    private String mEventID;
    private String mLogMap;
    private String mLogTag;
    private boolean mUploadNow;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 9;
    }

    public CommonBean(String str, String str2, String str3) {
        this.mAppId = "";
        this.mLogTag = "";
        this.mEventID = "";
        this.mLogMap = "";
        this.mUploadNow = false;
        this.mLogTag = str;
        this.mEventID = str2;
        this.mLogMap = str3;
    }

    public CommonBean(String str, String str2, String str3, boolean z) {
        this.mAppId = "";
        this.mLogTag = "";
        this.mEventID = "";
        this.mLogMap = "";
        this.mUploadNow = false;
        this.mLogTag = str;
        this.mLogMap = str3;
        this.mEventID = str2;
        this.mUploadNow = z;
    }

    public String getEventID() {
        return this.mEventID;
    }

    public void setEventID(String str) {
        this.mEventID = str;
    }

    public String getLogTag() {
        return this.mLogTag;
    }

    public void setLogTag(String str) {
        this.mLogTag = str;
    }

    public String getLogMap() {
        return this.mLogMap;
    }

    public void setLogMap(String str) {
        this.mLogMap = str;
    }

    public boolean getUploadNow() {
        return this.mUploadNow;
    }

    public void setUploadNow(boolean z) {
        this.mUploadNow = z;
    }

    public String getAppId() {
        return this.mAppId;
    }

    public void setAppId(String str) {
        this.mAppId = str;
    }

    public String toString() {
        return " type is :" + getDataType() + NavigationBarInflaterView.BUTTON_SEPARATOR + " uploadNow is :" + getUploadNow() + NavigationBarInflaterView.BUTTON_SEPARATOR + " tag is :" + getLogTag() + NavigationBarInflaterView.BUTTON_SEPARATOR + " eventID is :" + getEventID() + NavigationBarInflaterView.BUTTON_SEPARATOR + " map is :" + getLogMap();
    }
}
