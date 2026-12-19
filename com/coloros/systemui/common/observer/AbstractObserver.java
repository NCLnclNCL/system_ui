package com.coloros.systemui.common.observer;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbstractObserver {
    private boolean mHasRegister;
    protected String mKey;
    private ContentObserver mObserver;
    protected Uri mUri;
    protected WeakReference<Context> mWeakCtx;
    protected final String TAG = getClass().getSimpleName();
    protected final List<IObserverListener> mListeners = new CopyOnWriteArrayList();

    protected Handler getHandler() {
        return null;
    }

    protected abstract String getKey();

    protected abstract Uri getUri(Context context);

    public void register(Context context, boolean z) {
        register(context, -2, false, z);
    }

    public void register(Context context, int i, boolean z) {
        register(context, i, false, z);
    }

    public void registerWithOnChange(Context context, boolean z) {
        unregister(context);
        onChange(false);
        register(context, z);
    }

    public void registerWithOnChange(Context context, int i, boolean z) {
        unregister(context);
        onChange(false);
        register(context, i, z);
    }

    public void registerForUserSwitch(Context context, boolean z) {
        register(context, -2, true, z);
    }

    public void registerForUserSwitch(Context context, int i, boolean z) {
        register(context, i, true, z);
    }

    private void register(Context context, int i, boolean z, boolean z2) {
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "register() userId = " + i);
        if (this.mHasRegister) {
            return;
        }
        this.mWeakCtx = new WeakReference<>(context);
        this.mKey = getKey();
        this.mUri = getUri(context);
        if (this.mUri == null) {
            return;
        }
        Handler handler = getHandler();
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        if (this.mObserver == null) {
            this.mObserver = new ContentObserver(handler) { // from class: com.coloros.systemui.common.observer.AbstractObserver.1
                @Override // android.database.ContentObserver
                public void onChange(boolean z3) {
                    super.onChange(z3);
                    LogUtil.normal(LogUtil.TAG_COMMON, AbstractObserver.this.TAG, "onChange() selfChange = " + z3);
                    AbstractObserver.this.onChange(z3);
                }
            };
        }
        if (z) {
            MultiUserContentHelper.registerForUserSwitch(context, this.mUri, z2, this.mObserver, i);
        } else {
            MultiUserContentHelper.register(context, this.mUri, z2, this.mObserver, i);
        }
        this.mHasRegister = true;
        onRegister(context);
    }

    public void unregister(Context context) {
        ContentObserver contentObserver;
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "unregister()");
        if (!this.mHasRegister || (contentObserver = this.mObserver) == null) {
            return;
        }
        MultiUserContentHelper.unregister(context, contentObserver);
        this.mHasRegister = false;
    }

    public void addListener(@NonNull IObserverListener iObserverListener) {
        this.mListeners.add(iObserverListener);
    }

    public void removeListener(@NonNull IObserverListener iObserverListener) {
        this.mListeners.remove(iObserverListener);
    }

    protected void onRegister(Context context) {
        Log.d(this.TAG, "onRegister()");
    }

    protected void onChange(final boolean z) {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.observer.-$$Lambda$AbstractObserver$zi_N1qAoqYC5tej-84uQ_6oLrGY
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IObserverListener) obj).onChange(z);
            }
        });
    }

    public static void unregister(Context context, AbstractObserver... abstractObserverArr) {
        for (AbstractObserver abstractObserver : abstractObserverArr) {
            if (abstractObserver != null) {
                abstractObserver.unregister(context);
            }
        }
    }
}
