package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class DebugBean implements StatisticBean {
    private boolean mFlag;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 12;
    }

    public DebugBean(boolean z) {
        this.mFlag = false;
        this.mFlag = z;
    }

    public boolean getFlag() {
        return this.mFlag;
    }

    public void setFlag(boolean z) {
        this.mFlag = z;
    }

    public String toString() {
        return "type is :" + getDataType() + "\nflag is :" + getFlag() + "\n";
    }
}
