package com.coloros.systemui.qs.tiles;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import android.view.OppoScreenDragUtil;
import android.view.OppoWindowManager;
import android.view.WindowManagerGlobal;
import android.widget.Switch;
import com.android.systemui.DockedStackExistsListener;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.exserviceui.IDragControl;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.qs.QuickStatusBarHeaderExt;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import java.util.List;
import java.util.function.Consumer;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class SmallScreenTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String EXIT_DRAG_WINDOW_ACTION = "com.oppo.intent.action.EXIT_DRAG_WINDOW";
    private static final int RESET_STATE_DELAY_TIME = 3000;
    private static final String SUCCESS_DRAG_WINDOW_ACTION = "com.oppo.intent.action.SUCCESS_DRAG_WINDOW";
    private final Callback mCallback;
    private boolean mClickSuccessed;
    private boolean mClicked;
    private ServiceConnection mConn;
    private IReceiverListener mDragStateReceiver;
    private boolean mIsBind;
    private boolean mIsDocked;
    private boolean mIsInFreeFromMode;
    private final KeyguardMonitor mKeyguard;
    private boolean mListening;
    private int mOrientation;
    private Runnable mRunnable;
    private IDragControl mService;
    private Runnable mSetCircleBatteryRunnable;
    private Consumer<Boolean> mSplitScreenListener;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    public /* synthetic */ void lambda$new$0$SmallScreenTile(Boolean bool) {
        refreshState();
    }

    static /* synthetic */ void lambda$new$1() {
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setCircleBatteryViewVisibleBySmallWindow(false);
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setSmallScreenMode(true);
        }
    }

    @Inject
    public SmallScreenTile(QSHost qSHost, KeyguardMonitor keyguardMonitor) {
        super(qSHost);
        this.mCallback = new Callback();
        this.mSplitScreenListener = new Consumer() { // from class: com.coloros.systemui.qs.tiles.-$$Lambda$SmallScreenTile$EKjcTYzaancQdSDXd04345Od4Bc
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$0$SmallScreenTile((Boolean) obj);
            }
        };
        this.mDragStateReceiver = new IReceiverListener() { // from class: com.coloros.systemui.qs.tiles.SmallScreenTile.1
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, SmallScreenTile.this.TAG, "mDragWindowReceiver ---- action : " + action);
                if (action.equals("com.oppo.intent.action.EXIT_DRAG_WINDOW") || action.equals("com.oppo.intent.action.SUCCESS_DRAG_WINDOW")) {
                    SmallScreenTile.this.mClickSuccessed = true;
                    SmallScreenTile.this.refreshState(Boolean.valueOf(OppoScreenDragUtil.isDragState()));
                }
                SmallScreenTile.this.mHandler.removeCallbacks(SmallScreenTile.this.mRunnable);
            }
        };
        this.mClickSuccessed = true;
        this.mIsBind = false;
        this.mIsDocked = false;
        this.mIsInFreeFromMode = false;
        this.mOrientation = 0;
        this.mRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.SmallScreenTile.2
            @Override // java.lang.Runnable
            public void run() {
                if (SmallScreenTile.this.mClickSuccessed) {
                    return;
                }
                SmallScreenTile.this.mClickSuccessed = true;
                SmallScreenTile.this.refreshState();
            }
        };
        this.mSetCircleBatteryRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.-$$Lambda$SmallScreenTile$rHsX_Bbz850KA_gPMz6LAdd26cQ
            @Override // java.lang.Runnable
            public final void run() {
                SmallScreenTile.lambda$new$1();
            }
        };
        this.mClicked = false;
        this.mConn = new ServiceConnection() { // from class: com.coloros.systemui.qs.tiles.SmallScreenTile.3
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, SmallScreenTile.this.TAG, "mConn  onServiceDisconnected ---");
                SmallScreenTile.this.mService = null;
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, SmallScreenTile.this.TAG, "mConn  onServiceConnected ---");
                SmallScreenTile.this.mService = IDragControl.Stub.asInterface(iBinder);
            }
        };
        this.mKeyguard = keyguardMonitor;
        DockedStackExistsListener.register(this.mSplitScreenListener);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_smallscreen);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return StatusBarFeatureOption.isScreenHoveringSupport();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (this.mIsDocked || this.mIsInFreeFromMode || !this.mClickSuccessed || this.mKeyguard.isShowing() || this.mOrientation != 1) {
            Log.w(this.TAG, "handleTouchUp failure !! isDocked = " + this.mIsDocked + " mClickSuccessed " + this.mClickSuccessed + " KeyGuardisShowing= " + this.mKeyguard.isShowing() + " mOrientation " + this.mOrientation + "  mIsInFreeFromMode " + this.mIsInFreeFromMode);
            return;
        }
        this.mClickSuccessed = false;
        this.mClicked = true;
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        this.mUiHandler.post(this.mSetCircleBatteryRunnable);
        this.mHandler.postDelayed(this.mRunnable, 3000L);
        enterSmallScreenMode();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mClickSuccessed = true;
        this.mListening = z;
        if (this.mListening) {
            bindDragWindowService();
            this.mKeyguard.addCallback(this.mCallback);
        } else {
            unbindDragWindowService();
            this.mKeyguard.removeCallback(this.mCallback);
        }
    }

    private void enterSmallScreenMode() {
        IDragControl iDragControl = this.mService;
        if (iDragControl != null) {
            try {
                iDragControl.startDragWindow();
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_COMMON, this.TAG, "openSmallScreen ---" + e.getMessage(), e);
                this.mClickSuccessed = true;
            }
        } else {
            Log.w(this.TAG, " openSmallScreen ---mService == null ");
            this.mClickSuccessed = true;
            if (!this.mIsBind) {
                bindDragWindowService();
            }
        }
        refreshState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        this.mOrientation = this.mContext.getResources().getConfiguration().orientation;
        try {
            this.mIsDocked = WindowManagerGlobal.getWindowManagerService().getDockedStackSide() != -1;
            this.mIsInFreeFromMode = false;
            if (!this.mIsDocked) {
                this.mIsInFreeFromMode = new OppoWindowManager().isInFreeformMode();
            }
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "getDockedStackSide  isInFreeformMode  error " + e.getMessage());
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "SmallScreenTile isDocked = " + this.mIsDocked + " KeyGuardIsShowing= " + this.mKeyguard.isShowing() + " mOrientation " + this.mOrientation + "  mIsInFreeFromMode " + this.mIsInFreeFromMode);
        if (this.mKeyguard.isShowing() || this.mIsDocked || this.mIsInFreeFromMode || this.mOrientation == 2) {
            booleanState.state = 0;
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_smallscreen_unavailable);
        } else if (OppoScreenDragUtil.isDragState()) {
            booleanState.state = 2;
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_smallscreen_active);
        } else {
            booleanState.state = 1;
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_smallscreen_inactive);
        }
        if (booleanState.value != OppoScreenDragUtil.isDragState() && OppoScreenDragUtil.isDragState() && this.mClicked) {
            booleanState.doAnim = true;
            this.mClicked = false;
        }
        booleanState.animIcon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_smallscreen_anim);
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_smallscreen);
        booleanState.value = OppoScreenDragUtil.isDragState();
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_smallscreen);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
    }

    private void bindDragWindowService() {
        Intent intent = new Intent("action.Drag.OppoDragWindowService");
        List<ResolveInfo> listQueryIntentServices = this.mContext.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            this.mService = null;
            Log.w(this.TAG, " bindDragWindowService resolveInfo == null ");
            return;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        this.mIsBind = this.mContext.bindServiceAsUser(intent2, this.mConn, 1, new UserHandle(-2));
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "bindDragWindowService succeed !!");
        DragStateReceiver.getInstance().addListener(this.mDragStateReceiver);
    }

    private void unbindDragWindowService() {
        if (this.mService != null) {
            this.mContext.unbindService(this.mConn);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "unbindDragWindowService succeed !!");
            DragStateReceiver.getInstance().removeListener(this.mDragStateReceiver);
            this.mIsBind = false;
            this.mService = null;
        }
    }

    private final class Callback implements KeyguardMonitor.Callback {
        private Callback() {
        }

        @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
        public void onKeyguardShowingChanged() {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, SmallScreenTile.this.TAG, "onKeyguardShowingChanged");
            SmallScreenTile.this.refreshState();
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_smallscreen_inactive);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleDestroy() {
        super.handleDestroy();
        this.mHandler.removeCallbacks(this.mRunnable);
    }
}
