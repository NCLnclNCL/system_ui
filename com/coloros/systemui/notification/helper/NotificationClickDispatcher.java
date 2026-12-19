package com.coloros.systemui.notification.helper;

import androidx.annotation.NonNull;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationClickDispatcher {
    private static final String TAG = "NotificationClickDispatcher";
    private static final NotificationClickDispatcher sInstance = new NotificationClickDispatcher();
    private final Set<OnClickListener> mListeners = Collections.synchronizedSet(new HashSet());

    public interface OnClickListener {
        void onClick(boolean z);
    }

    public static NotificationClickDispatcher getInstance() {
        return sInstance;
    }

    public void addListener(@NonNull OnClickListener onClickListener) {
        this.mListeners.add(onClickListener);
    }

    public void removeListener(@NonNull OnClickListener onClickListener) {
        this.mListeners.remove(onClickListener);
    }

    public void dispatchOnClick(final boolean z) {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationClickDispatcher$j8idOc0MpOxdtnNTQcTVYfNhXQw
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                NotificationClickDispatcher.lambda$dispatchOnClick$0(z, (NotificationClickDispatcher.OnClickListener) obj);
            }
        });
    }

    static /* synthetic */ void lambda$dispatchOnClick$0(boolean z, OnClickListener onClickListener) {
        if (onClickListener != null) {
            onClickListener.onClick(z);
        }
    }
}
