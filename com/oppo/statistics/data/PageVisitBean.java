package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class PageVisitBean implements StatisticBean {
    private String mActivities;
    private long mDuration;
    private String mTime;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 3;
    }

    public String getTime() {
        return this.mTime;
    }

    public void setTime(String str) {
        this.mTime = str;
    }

    public long getDuration() {
        return this.mDuration;
    }

    public void setDuration(long j) {
        this.mDuration = j;
    }

    public String getActivities() {
        return this.mActivities;
    }

    public void setActivities(String str) {
        this.mActivities = str;
    }

    public String toString() {
        return "time is :" + getTime() + "\nduration is :" + getDuration() + "\nactivities is :" + getActivities() + "\n";
    }
}
