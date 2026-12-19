package com.coloros.systemui.common.multiluser;

import android.app.ActivityManager;
import android.os.Handler;
import androidx.annotation.NonNull;
import com.coloros.common.util.LogUtil;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class MultiUserManager {
    private static final boolean DEBUG_FOR_USER_SWITCH = false;
    private static final int DELAY_DEBUG = 60000;
    private static final String TAG = "MultiUserManager";
    private static volatile MultiUserManager sInstance;
    private List<IMultiUserListener> mListeners = new CopyOnWriteArrayList();

    private MultiUserManager() {
    }

    public static MultiUserManager getInstance() {
        if (sInstance == null) {
            synchronized (MultiUserManager.class) {
                if (sInstance == null) {
                    sInstance = new MultiUserManager();
                }
            }
        }
        return sInstance;
    }

    public void addListener(@NonNull IMultiUserListener iMultiUserListener) {
        this.mListeners.add(iMultiUserListener);
    }

    public void removeListener(@NonNull IMultiUserListener iMultiUserListener) {
        this.mListeners.remove(iMultiUserListener);
    }

    public void dispatchAdded() {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$P7gN5uenZoQtn_Gnb8yug3JyqUY
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IMultiUserListener) obj).onAdded();
            }
        });
    }

    public void dispatchSwitched(final int i) {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$MultiUserManager$EajiGpS9xAR1x_QRYJBAK5ZuulQ
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IMultiUserListener) obj).onSwitched(i);
            }
        });
    }

    public void dispatchUnlocked() {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$5LqluFBdeS93Dnmt3ErqBdEkuQ0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IMultiUserListener) obj).onUnlocked();
            }
        });
    }

    public void dispatchPresent() {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$L_kSVHOk5JYXh1dTK63suS2Oo_I
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IMultiUserListener) obj).onPresent();
            }
        });
    }

    private void debug() {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "debug()");
        new Handler().postDelayed(new Runnable() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$MultiUserManager$rcgo7xpsfKBZzILEUaKOTlYk0Ls
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$debug$1$MultiUserManager();
            }
        }, 60000L);
    }

    public /* synthetic */ void lambda$debug$1$MultiUserManager() {
        dispatchSwitched(ActivityManager.getCurrentUser());
    }
}
