package com.coloros.systemui.common.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.UserHandle;
import androidx.annotation.NonNull;
import com.coloros.common.util.LogUtil;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbstractReceiver {
    private boolean mHasRegister;
    protected final String TAG = getClass().getSimpleName();
    protected final List<IReceiverListener> mListeners = new CopyOnWriteArrayList();
    protected final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.common.receiver.AbstractReceiver.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            LogUtil.normal(LogUtil.TAG_COMMON, AbstractReceiver.this.TAG, "onReceive()");
            AbstractReceiver.this.onReceive(context, intent);
        }
    };

    protected void afterRegister(Context context) {
    }

    protected void beforeRegister(IntentFilter intentFilter) {
    }

    protected abstract String[] getActions();

    public void register(Context context) {
        register(context, UserHandle.CURRENT, null, false, false);
    }

    public void register(Context context, Handler handler) {
        register(context, UserHandle.CURRENT, handler, false, true);
    }

    public void register(Context context, UserHandle userHandle, Handler handler) {
        register(context, userHandle, handler, true, true);
    }

    private void register(Context context, UserHandle userHandle, Handler handler, boolean z, boolean z2) {
        String[] actions;
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "register()");
        if (this.mHasRegister || (actions = getActions()) == null || actions.length <= 0) {
            return;
        }
        IntentFilter intentFilter = new IntentFilter();
        for (String str : actions) {
            intentFilter.addAction(str);
        }
        beforeRegister(intentFilter);
        if (z) {
            context.registerReceiverAsUser(this.mReceiver, userHandle, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", handler);
        } else if (z2) {
            context.registerReceiver(this.mReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", handler);
        } else {
            context.registerReceiver(this.mReceiver, intentFilter);
        }
        this.mHasRegister = true;
        afterRegister(context);
    }

    public void unregister(Context context) {
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "unregister()");
        if (this.mHasRegister) {
            context.unregisterReceiver(this.mReceiver);
            this.mHasRegister = false;
        }
    }

    public void addListener(@NonNull IReceiverListener iReceiverListener) {
        this.mListeners.add(iReceiverListener);
    }

    public void removeListener(@NonNull IReceiverListener iReceiverListener) {
        this.mListeners.remove(iReceiverListener);
    }

    protected void onReceive(final Context context, final Intent intent) {
        this.mListeners.forEach(new Consumer() { // from class: com.coloros.systemui.common.receiver.-$$Lambda$AbstractReceiver$engrYrtNgNDJsn_Nh7DifB4j1J4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IReceiverListener) obj).onReceive(context, intent);
            }
        });
    }

    public static void unregister(Context context, AbstractReceiver... abstractReceiverArr) {
        for (AbstractReceiver abstractReceiver : abstractReceiverArr) {
            if (abstractReceiver != null) {
                abstractReceiver.unregister(context);
            }
        }
    }
}
