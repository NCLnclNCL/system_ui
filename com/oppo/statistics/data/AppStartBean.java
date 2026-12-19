package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class AppStartBean implements StatisticBean {
    private String mTime;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 1;
    }

    public AppStartBean(String str) {
        this.mTime = "0";
        this.mTime = str;
    }

    public String getTime() {
        return this.mTime;
    }

    public void setTime(String str) {
        this.mTime = str;
    }

    public String toString() {
        return "loginTime is :" + getTime() + "\n";
    }
}
