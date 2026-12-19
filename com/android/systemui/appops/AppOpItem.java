package com.android.systemui.appops;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes2.dex */
public class AppOpItem {
    private int mCode;
    private String mPackageName;
    private String mState;
    private long mTimeStarted;
    private int mUid;

    public AppOpItem(int i, int i2, String str, long j) {
        this.mCode = i;
        this.mUid = i2;
        this.mPackageName = str;
        this.mTimeStarted = j;
        this.mState = "AppOpItem(Op code=" + i + ", UID=" + i2 + ", Package name=" + str + NavigationBarInflaterView.KEY_CODE_END;
    }

    public int getCode() {
        return this.mCode;
    }

    public int getUid() {
        return this.mUid;
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    public long getTimeStarted() {
        return this.mTimeStarted;
    }

    public String toString() {
        return this.mState;
    }
}
