package com.android.systemui.settings;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/* JADX INFO: loaded from: classes2.dex */
public class CurrentUserObservable {
    private final MutableLiveData<Integer> mCurrentUser = new MutableLiveData<Integer>() { // from class: com.android.systemui.settings.CurrentUserObservable.1
        @Override // androidx.lifecycle.LiveData
        protected void onActive() {
            super.onActive();
            CurrentUserObservable.this.mTracker.startTracking();
        }

        @Override // androidx.lifecycle.LiveData
        protected void onInactive() {
            super.onInactive();
            CurrentUserObservable.this.mTracker.startTracking();
        }
    };
    private final CurrentUserTracker mTracker;

    public CurrentUserObservable(Context context) {
        this.mTracker = new CurrentUserTracker(context) { // from class: com.android.systemui.settings.CurrentUserObservable.2
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i) {
                CurrentUserObservable.this.mCurrentUser.setValue(Integer.valueOf(i));
            }
        };
    }

    public LiveData<Integer> getCurrentUser() {
        if (this.mCurrentUser.getValue() == null) {
            this.mCurrentUser.setValue(Integer.valueOf(this.mTracker.getCurrentUserId()));
        }
        return this.mCurrentUser;
    }
}
