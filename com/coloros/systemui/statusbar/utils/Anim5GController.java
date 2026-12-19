package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import com.android.systemui.Dependency;
import com.android.systemui.Prefs;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.NetworkController;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: Anim5GController.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u0000 '2\u00020\u00012\u00020\u00022\u00020\u0003:\u0002&'B\u0007\b\u0002¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\nJ\u0016\u0010\u0012\u001a\u00020\u00132\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\n0\tH\u0002J\b\u0010\u0015\u001a\u00020\u000eH\u0002J\u0006\u0010\u0016\u001a\u00020\u0013J\b\u0010\u0017\u001a\u00020\fH\u0002J\u0010\u0010\u0018\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\fH\u0016J\u0010\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u001b\u001a\u00020\u001cH\u0016J\u0006\u0010\u001d\u001a\u00020\u0013J\u001c\u0010\u001e\u001a\u00020\u00132\b\u0010\u001f\u001a\u0004\u0018\u00010 2\b\u0010!\u001a\u0004\u0018\u00010\"H\u0016J\u000e\u0010#\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\nJ\u0016\u0010#\u001a\u00020\u00132\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\n0\tH\u0002J\b\u0010$\u001a\u00020\u0013H\u0002J\b\u0010%\u001a\u00020\u0013H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/coloros/systemui/statusbar/utils/Anim5GController;", "Lcom/android/systemui/statusbar/policy/NetworkController$SignalCallback;", "Lcom/android/systemui/statusbar/policy/ConfigurationController$ConfigurationListener;", "Lcom/coloros/systemui/common/receiver/IReceiverListener;", "()V", "mAnimCnt", "", "mCallbacks", "", "Ljava/lang/ref/WeakReference;", "Lcom/coloros/systemui/statusbar/utils/Anim5GController$Callback;", "mDisable", "", "mLastAnimTime", "", "mLastConnected", "mRusDisable", "mTestMode", "addCallback", "", "callback", "getIntervalTimeMillis", "initController", "isAnimCntEnable", "on5gConnected", "connected", "onConfigChanged", "newConfig", "Landroid/content/res/Configuration;", "onDestroy", "onReceive", "context", "Landroid/content/Context;", Constants.MessagerConstants.INTENT_KEY, "Landroid/content/Intent;", "removeCallback", "resetAnimCnt", "setLastAnimTime", "Callback", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class Anim5GController implements NetworkController.SignalCallback, ConfigurationController.ConfigurationListener, IReceiverListener {
    private static final long ONE_DAY = 86400000;
    private static final int SHOW_TIMES_LIMIT = 1;
    private static final String SP_ANIM_CNT = "Anim5GShowCount";
    private static final String SP_ANIM_LAST_TIME = "Anim5GShowLastTime";
    private static final String TAG = "Anim5GController";
    private int mAnimCnt;
    private final List<WeakReference<Callback>> mCallbacks = new ArrayList();
    private boolean mDisable;
    private long mLastAnimTime;
    private boolean mLastConnected;
    private boolean mRusDisable;
    private boolean mTestMode;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Anim5GController instance = new Anim5GController();

    /* JADX INFO: compiled from: Anim5GController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\b\u0010\u0004\u001a\u00020\u0003H&¨\u0006\u0005"}, d2 = {"Lcom/coloros/systemui/statusbar/utils/Anim5GController$Callback;", "", "cancelAnimation", "", "startAnimation", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public interface Callback {
        void cancelAnimation();

        void startAnimation();
    }

    private Anim5GController() {
        ((NetworkController) Dependency.get(NetworkController.class)).addCallback((NetworkController.SignalCallback) this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        TestModeReceiver.INSTANCE.getInstance().addListener(this);
    }

    /* JADX INFO: compiled from: Anim5GController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\r\u001a\u00020\fR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/coloros/systemui/statusbar/utils/Anim5GController$Companion;", "", "()V", "ONE_DAY", "", "SHOW_TIMES_LIMIT", "", "SP_ANIM_CNT", "", "SP_ANIM_LAST_TIME", "TAG", "instance", "Lcom/coloros/systemui/statusbar/utils/Anim5GController;", "getInstance", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @NotNull
        public final Anim5GController getInstance() {
            return Anim5GController.instance;
        }
    }

    public final void initController() {
        ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
        Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
        Context context = colorOSSystemUiManager.getContext();
        if (context != null) {
            this.mAnimCnt = Prefs.getInt(context, SP_ANIM_CNT, 0);
            this.mLastAnimTime = Prefs.getLong(context, SP_ANIM_LAST_TIME, 0L);
        }
    }

    private final void resetAnimCnt() {
        StringBuilder sb = new StringBuilder();
        sb.append("getIntervalTimeMillis() > ONE_DAY = ");
        sb.append(getIntervalTimeMillis() > 86400000);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
        if (getIntervalTimeMillis() > 86400000) {
            this.mAnimCnt = 0;
            ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
            Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
            Context context = colorOSSystemUiManager.getContext();
            if (context != null) {
                Prefs.putInt(context, SP_ANIM_CNT, this.mAnimCnt);
            }
        }
    }

    private final void setLastAnimTime() {
        if (this.mAnimCnt == 0) {
            this.mLastAnimTime = System.currentTimeMillis();
            ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
            Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
            Context context = colorOSSystemUiManager.getContext();
            if (context != null) {
                Prefs.putLong(context, SP_ANIM_LAST_TIME, this.mLastAnimTime);
            }
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "mAnimCnt = " + this.mAnimCnt + ", mLastAnimTime = " + this.mLastAnimTime);
    }

    private final boolean isAnimCntEnable() {
        return this.mAnimCnt < 1;
    }

    private final long getIntervalTimeMillis() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "currentTime = " + jCurrentTimeMillis + ", mLastAnimTime = " + this.mLastAnimTime);
        if (jCurrentTimeMillis - this.mLastAnimTime < 0) {
            this.mLastAnimTime = jCurrentTimeMillis;
            ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
            Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
            Context context = colorOSSystemUiManager.getContext();
            if (context != null) {
                Prefs.putLong(context, SP_ANIM_LAST_TIME, this.mLastAnimTime);
            }
        }
        return jCurrentTimeMillis - this.mLastAnimTime;
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(@NotNull Configuration newConfig) {
        Intrinsics.checkParameterIsNotNull(newConfig, "newConfig");
        if (newConfig.orientation != 2) {
            if (this.mDisable) {
                this.mDisable = false;
                return;
            }
            return;
        }
        Iterator<T> it = this.mCallbacks.iterator();
        while (it.hasNext()) {
            Callback callback = (Callback) ((WeakReference) it.next()).get();
            if (callback != null) {
                callback.cancelAnimation();
            }
        }
        if (this.mDisable) {
            return;
        }
        this.mDisable = true;
    }

    @Override // com.coloros.systemui.statusbar.policy.ISignalCallbackEx
    public void on5gConnected(boolean connected) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "on5gConnected = " + connected + ", mTestMode = " + this.mTestMode + ", mDisable = " + this.mDisable);
        if (!StatusBarFeatureOption.isStatusbar5gAnimEnable() || this.mTestMode || this.mDisable || connected == this.mLastConnected) {
            return;
        }
        this.mRusDisable = StatusBarAnimBlackList.INSTANCE.isBlackListValue("anim_5g");
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "mRusDisable = " + this.mRusDisable);
        if (this.mRusDisable) {
            return;
        }
        this.mLastConnected = connected;
        if (connected) {
            resetAnimCnt();
            setLastAnimTime();
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isAnimCntEnable = " + isAnimCntEnable());
            if (isAnimCntEnable()) {
                this.mAnimCnt++;
                ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
                Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
                Context context = colorOSSystemUiManager.getContext();
                if (context != null) {
                    Prefs.putInt(context, SP_ANIM_CNT, this.mAnimCnt);
                }
                Iterator<T> it = this.mCallbacks.iterator();
                while (it.hasNext()) {
                    Callback callback = (Callback) ((WeakReference) it.next()).get();
                    if (callback != null) {
                        callback.startAnimation();
                    }
                }
                return;
            }
            return;
        }
        Iterator<T> it2 = this.mCallbacks.iterator();
        while (it2.hasNext()) {
            Callback callback2 = (Callback) ((WeakReference) it2.next()).get();
            if (callback2 != null) {
                callback2.cancelAnimation();
            }
        }
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public void onReceive(@Nullable Context context, @Nullable Intent intent) {
        if (Intrinsics.areEqual(TestModeReceiver.ACTION_TEST_MODE, intent != null ? intent.getAction() : null) && Intrinsics.areEqual("anim_5g", intent.getStringExtra("type"))) {
            this.mTestMode = Intrinsics.areEqual(intent.getStringExtra(TestModeReceiver.EXTRA_TEST_MODE_TEST), "1");
            this.mRusDisable = StatusBarAnimBlackList.INSTANCE.isBlackListValue("anim_5g");
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "StatusBarAnimBlackList = " + StatusBarAnimBlackList.INSTANCE.getStatusBarAnimBlackList().toString());
            if (!StatusBarFeatureOption.isStatusbar5gAnimEnable() || !this.mTestMode || this.mDisable || this.mRusDisable) {
                return;
            }
            if (Intrinsics.areEqual(intent.getStringExtra(TestModeReceiver.EXTRA_TEST_MODE_SHOW), "1")) {
                resetAnimCnt();
                setLastAnimTime();
                LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isAnimCntEnable = " + isAnimCntEnable());
                if (isAnimCntEnable()) {
                    this.mAnimCnt++;
                    ColorOSSystemUiManager colorOSSystemUiManager = ColorOSSystemUiManager.getInstance();
                    Intrinsics.checkExpressionValueIsNotNull(colorOSSystemUiManager, "ColorOSSystemUiManager.getInstance()");
                    Context context2 = colorOSSystemUiManager.getContext();
                    if (context2 != null) {
                        Prefs.putInt(context2, SP_ANIM_CNT, this.mAnimCnt);
                    }
                    Iterator<T> it = this.mCallbacks.iterator();
                    while (it.hasNext()) {
                        Callback callback = (Callback) ((WeakReference) it.next()).get();
                        if (callback != null) {
                            callback.startAnimation();
                        }
                    }
                    return;
                }
                return;
            }
            Iterator<T> it2 = this.mCallbacks.iterator();
            while (it2.hasNext()) {
                Callback callback2 = (Callback) ((WeakReference) it2.next()).get();
                if (callback2 != null) {
                    callback2.cancelAnimation();
                }
            }
        }
    }

    private final void addCallback(WeakReference<Callback> callback) {
        this.mCallbacks.add(callback);
    }

    private final void removeCallback(final WeakReference<Callback> callback) {
        this.mCallbacks.removeIf(new Predicate<WeakReference<Callback>>() { // from class: com.coloros.systemui.statusbar.utils.Anim5GController.removeCallback.1
            @Override // java.util.function.Predicate
            public final boolean test(@NotNull WeakReference<Callback> it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                Callback callback2 = it.get();
                if (callback2 != null) {
                    return callback2.equals(callback.get());
                }
                return true;
            }
        });
    }

    public final void addCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        addCallback(new WeakReference<>(callback));
    }

    public final void removeCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        removeCallback(new WeakReference<>(callback));
    }

    public final void onDestroy() {
        this.mCallbacks.clear();
        ((NetworkController) Dependency.get(NetworkController.class)).removeCallback((NetworkController.SignalCallback) this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        TestModeReceiver.INSTANCE.getInstance().removeListener(this);
    }
}
