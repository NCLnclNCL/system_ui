package com.android.systemui.statusbar.phone;

import android.app.ActivityManager;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class AppButtonData {
    public final AppInfo appInfo;
    public boolean pinned;
    public ArrayList<ActivityManager.RecentTaskInfo> tasks;

    public AppButtonData(AppInfo appInfo, boolean z) {
        this.appInfo = appInfo;
        this.pinned = z;
    }

    public int getTaskCount() {
        ArrayList<ActivityManager.RecentTaskInfo> arrayList = this.tasks;
        if (arrayList == null) {
            return 0;
        }
        return arrayList.size();
    }

    public boolean isEmpty() {
        return !this.pinned && getTaskCount() == 0;
    }

    public void addTask(ActivityManager.RecentTaskInfo recentTaskInfo) {
        if (this.tasks == null) {
            this.tasks = new ArrayList<>();
        }
        this.tasks.add(recentTaskInfo);
    }

    public void clearTasks() {
        ArrayList<ActivityManager.RecentTaskInfo> arrayList = this.tasks;
        if (arrayList != null) {
            arrayList.clear();
        }
    }
}
