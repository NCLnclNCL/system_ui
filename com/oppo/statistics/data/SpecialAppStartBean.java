package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class SpecialAppStartBean implements StatisticBean {
    private int mAppId;
    private String mSsoid;
    private String mTime;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 7;
    }

    public SpecialAppStartBean(String str, String str2, int i) {
        this.mSsoid = "0";
        this.mTime = "0";
        this.mAppId = 0;
        this.mSsoid = str;
        this.mTime = str2;
        this.mAppId = i;
    }

    public String getSsoid() {
        return this.mSsoid;
    }

    public void setSsoid(String str) {
        this.mSsoid = str;
    }

    public String getTime() {
        return this.mTime;
    }

    public void setTime(String str) {
        this.mTime = str;
    }

    public int getAppId() {
        return this.mAppId;
    }

    public void setAppId(int i) {
        this.mAppId = i;
    }
}
