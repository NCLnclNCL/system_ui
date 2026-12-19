package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class AppLogBean implements StatisticBean {
    private String mBody;
    private String mType;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 4;
    }

    public AppLogBean(String str, String str2) {
        this.mType = "";
        this.mBody = "";
        this.mType = str;
        this.mBody = str2;
    }

    public String getType() {
        return this.mType;
    }

    public void setType(String str) {
        this.mType = str;
    }

    public String getBody() {
        return this.mBody;
    }

    public void setAppLog(String str) {
        this.mBody = str;
    }

    public String toString() {
        return "type is :" + getDataType() + "\nbody is :" + getBody() + "\n";
    }
}
