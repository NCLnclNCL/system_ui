package com.android.systemui;

import java.util.ArrayList;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class InitController {
    private boolean mTasksExecuted = false;
    private final ArrayList<Runnable> mTasks = new ArrayList<>();

    @Inject
    public InitController() {
    }

    public void addPostInitTask(Runnable runnable) {
        if (this.mTasksExecuted) {
            throw new IllegalStateException("post init tasks have already been executed!");
        }
        this.mTasks.add(runnable);
    }

    public void executePostInitTasks() {
        while (!this.mTasks.isEmpty()) {
            this.mTasks.remove(0).run();
        }
        this.mTasksExecuted = true;
    }
}
