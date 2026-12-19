package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class ExceptionBean implements StatisticBean {
    private int mCount;
    private long mEventTime;
    private String mException;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 5;
    }

    public long getEventTime() {
        return this.mEventTime;
    }

    public void setEventTime(long j) {
        this.mEventTime = j;
    }

    public String getException() {
        return this.mException;
    }

    public void setException(String str) {
        this.mException = str;
    }

    public int getCount() {
        return this.mCount;
    }

    public void setCount(int i) {
        this.mCount = i;
    }

    public String toString() {
        return "exception is :" + getException() + "\ncount is :" + getCount() + "\ntime is :" + getEventTime() + "\n";
    }
}
