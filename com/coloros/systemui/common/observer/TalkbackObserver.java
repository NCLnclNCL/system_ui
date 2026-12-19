package com.coloros.systemui.common.observer;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.settingslib.accessibility.AccessibilityUtils;
import com.android.systemui.R;
import com.android.systemui.SysUIToast;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class TalkbackObserver extends AbstractObserver {
    public static final String ACTION_TALKBACK_SWITCH_CHAGNED = "app.intent.action.TALKBACK_SWITCH_CHAGNED";
    public static final String EXTRA_TALKBACK_ENABLED = "talkback_enabled";
    private static final String TAG = "TalkbackObserver";
    private static final String TALKBACK_PACKAGE = "com.google.android.marvin.talkback";
    private static volatile TalkbackObserver sInstance;
    private final IObserverListener mNavListener = new IObserverListener() { // from class: com.coloros.systemui.common.observer.-$$Lambda$TalkbackObserver$8wuWqCRfa7TevHzoY4yLRW3QNN0
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$TalkbackObserver(z);
        }
    };

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return "enabled_accessibility_services";
    }

    public /* synthetic */ void lambda$new$0$TalkbackObserver(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        Context context = this.mWeakCtx.get();
        Context currentUserContext = MultiUserContentHelper.getCurrentUserContext(context);
        if (currentUserContext == null) {
            currentUserContext = context;
        }
        if (isTalkbackEnabled(currentUserContext)) {
            broadcastTalkbackSwitch(context, true);
            int navType = NavBarSettingsValueProxy.getNavType(context);
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onChange, navType=" + navType);
            NavBarSettingsValueProxy.setVirtualKeyHideEnable(context, 0);
            if (navType != 0) {
                if (navType == 1) {
                    SysUIToast.showToastInMainThread(context, R.string.navigation_talkback_change_nav_bar_toast_gesture_up, 1);
                } else if (navType == 2) {
                    SysUIToast.showToastInMainThread(context, R.string.navigation_talkback_change_nav_bar_toast_gesture_side, 1);
                }
            }
            NavBarSettingsValueProxy.setNavState(context, 0);
        }
    }

    private TalkbackObserver() {
        addListener(this.mNavListener);
    }

    public static TalkbackObserver getInstance() {
        if (sInstance == null) {
            synchronized (TalkbackObserver.class) {
                if (sInstance == null) {
                    sInstance = new TalkbackObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    public static boolean isTalkbackEnabled(Context context) {
        Set<ComponentName> enabledServicesFromSettings = AccessibilityUtils.getEnabledServicesFromSettings(context, context.getUserId());
        if (enabledServicesFromSettings != null && !enabledServicesFromSettings.isEmpty()) {
            Iterator<ComponentName> it = enabledServicesFromSettings.iterator();
            while (it.hasNext()) {
                if (TextUtils.equals(it.next().getPackageName(), TALKBACK_PACKAGE)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void broadcastTalkbackSwitch(Context context, boolean z) {
        Intent intent = new Intent(ACTION_TALKBACK_SWITCH_CHAGNED);
        intent.putExtra(EXTRA_TALKBACK_ENABLED, z);
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }
}
