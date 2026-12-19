package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class DynamicEventBean implements StatisticBean {
    private String mBody;
    private int mUploadMode;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 10;
    }

    public DynamicEventBean(int i, String str) {
        this.mBody = "";
        this.mUploadMode = 0;
        this.mUploadMode = i;
        this.mBody = str;
    }

    public int getUploadMode() {
        return this.mUploadMode;
    }

    public void setUploadMode(int i) {
        this.mUploadMode = i;
    }

    public String getBody() {
        return this.mBody;
    }

    public void setBody(String str) {
        this.mBody = str;
    }

    public String toString() {
        return "uploadMode is :" + this.mUploadMode + "\nbody is :" + getBody() + "\n";
    }
}
