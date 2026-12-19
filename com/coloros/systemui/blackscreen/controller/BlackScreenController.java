package com.coloros.systemui.blackscreen.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.WindowManager;
import com.android.systemui.R;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.blackscreen.ui.BlackScreenGuideActivity;
import com.coloros.systemui.blackscreen.utils.BlackScreenStorageUtil;
import com.coloros.systemui.blackscreen.widget.BlackScreenOverlay;
import com.coloros.systemui.blackscreen.widget.IOverlay;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenController implements IBlackScreen {
    public static final boolean DEBUG_QS = false;
    public static final boolean DEBUG_SP = false;
    private static final String TAG = "BlackScreenController";
    private static volatile BlackScreenController sInstance;
    private Context mContext;
    private IOverlay mOverlay;
    private WindowManager mWm;
    private volatile boolean mBlackScreenEnable = false;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean mModeOn = false;

    public static BlackScreenController getInstance() {
        if (sInstance == null) {
            synchronized (BlackScreenController.class) {
                if (sInstance == null) {
                    sInstance = new BlackScreenController();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBlackScreen
    public void startBlackScreenMode(Context context) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startBlackScreenMode()");
        if (context.getUserId() != 0) {
            LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "Don't enable BlackScreen Mode with context of sub user!");
            return;
        }
        if (this.mContext == null) {
            this.mContext = context;
        }
        int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startBlackScreenMode() userId = " + currentUserId);
        if (!BlackScreenStorageUtil.hasGuideShownRecord(context) && currentUserId == 0) {
            BlackScreenGuideActivity.startActivity(context);
        } else {
            getInstance().enableBlackScreenMode();
        }
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBlackScreen
    public void enableBlackScreenMode() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "enableBlackScreenMode()");
        if (this.mContext == null) {
            return;
        }
        if (!Util.checkThread()) {
            this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.blackscreen.controller.-$$Lambda$63_MpLxtb63BtMnxVwtjcc3oNJk
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.enableBlackScreenMode();
                }
            });
        } else {
            if (this.mModeOn) {
                return;
            }
            addOverlay(this.mContext);
            this.mModeOn = true;
        }
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBlackScreen
    public void stopBlackScreenMode() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "stopBlackScreenMode()");
        if (this.mContext == null) {
            return;
        }
        if (!Util.checkThread()) {
            this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.blackscreen.controller.-$$Lambda$sIsb7Wn1VlA8QeyiPp5tful9Oeo
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.stopBlackScreenMode();
                }
            });
        } else if (this.mModeOn) {
            removeOverlay();
            this.mModeOn = false;
        }
    }

    public boolean isBlackScreenEnable() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isBlackScreenEnable() " + this.mBlackScreenEnable);
        return this.mBlackScreenEnable;
    }

    private void addOverlay(Context context) {
        this.mWm = (WindowManager) context.getSystemService("window");
        IOverlay iOverlay = this.mOverlay;
        if (iOverlay == null || !iOverlay.getComponent().isAttachedToWindow()) {
            this.mOverlay = (BlackScreenOverlay) LayoutInflater.from(context).inflate(R.layout.black_screen_overlay, (ViewGroup) null, false);
            this.mOverlay.init(this.mWm);
            this.mWm.addView(this.mOverlay.getComponent(), this.mOverlay.getWindowParams());
            this.mBlackScreenEnable = true;
        }
    }

    private void removeOverlay() {
        IOverlay iOverlay;
        if (this.mWm == null || (iOverlay = this.mOverlay) == null || !iOverlay.getComponent().isAttachedToWindow()) {
            return;
        }
        this.mWm.removeViewImmediate(this.mOverlay.getComponent());
        this.mBlackScreenEnable = false;
    }
}
