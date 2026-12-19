package com.oppo.statistics.data;

/* JADX INFO: loaded from: classes.dex */
public class UserActionBean implements StatisticBean {
    private int mAmount;
    private int mCode;
    private String mDate;

    @Override // com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 2;
    }

    public UserActionBean(int i, String str, int i2) {
        this.mCode = 0;
        this.mDate = "0";
        this.mAmount = 0;
        this.mCode = i;
        this.mDate = str;
        this.mAmount = i2;
    }

    public int getActionCode() {
        return this.mCode;
    }

    public void setActionCode(int i) {
        this.mCode = i;
    }

    public String getActionDate() {
        return this.mDate;
    }

    public void setActionDate(String str) {
        this.mDate = str;
    }

    public int getActionAmount() {
        return this.mAmount;
    }

    public void setActionAmount(int i) {
        this.mAmount = i;
    }

    public String toString() {
        return "action code is: " + getActionCode() + "\naction amount is: " + getActionAmount() + "\naction date is: " + getActionDate() + "\n";
    }
}
