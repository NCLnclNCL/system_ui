package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Intent;
import android.widget.Button;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.qs.helper.QSFragmentHelperImpl;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ChildrenModeTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String CHILDREN_MOD_ACTION = "oppo.intent.action.SWITCH_CHILDREN_MODE";
    private final ActivityStarter mActivityStarter;
    private final Callback mCallback;
    private QSFragmentHelperImpl.EndClosingCallback mEndClosingCallback;
    private Runnable mFullClosingRunnable;
    private final KeyguardMonitor mKeyguard;
    private LockPatternUtils mLockPatternUtils;
    private QSFragmentHelperImpl mQsFragmentHelper;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Inject
    public ChildrenModeTile(QSHost qSHost, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
        super(qSHost);
        this.mCallback = new Callback();
        this.mFullClosingRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.ChildrenModeTile.1
            @Override // java.lang.Runnable
            public void run() {
                ChildrenModeTile.this.enterChildrenMode();
            }
        };
        this.mEndClosingCallback = new QSFragmentHelperImpl.EndClosingCallback() { // from class: com.coloros.systemui.qs.tiles.ChildrenModeTile.2
            @Override // com.coloros.systemui.qs.helper.QSFragmentHelperImpl.EndClosingCallback
            public void onClosingFinished() {
                if (ChildrenModeTile.this.mClicked && !ChildrenModeTile.this.mKeyguard.isShowing()) {
                    ChildrenModeTile.this.mFullClosingRunnable.run();
                }
                ChildrenModeTile.this.mClicked = false;
            }
        };
        this.mUpdateMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.qs.tiles.ChildrenModeTile.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                super.onKeyguardVisibilityChanged(z);
                if (z && ChildrenModeTile.this.mClicked) {
                    ChildrenModeTile.this.mFullClosingRunnable.run();
                }
                ChildrenModeTile.this.mClicked = false;
            }
        };
        this.mActivityStarter = activityStarter;
        this.mKeyguard = keyguardMonitor;
        this.mLockPatternUtils = KeyguardUpdateMonitor.getInstance(this.mContext).getLockPatternUtils();
        this.mQsFragmentHelper = (QSFragmentHelperImpl) QSFragmentHelperImpl.getInstance();
        this.mQsFragmentHelper.addEndClosingCallback(this.mEndClosingCallback);
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_childrenmode);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return this.mLockPatternUtils.isSecure(KeyguardUpdateMonitor.getCurrentUser()) && StatusBarFeatureOption.isChildrenModeSupport() && !FeatureOption.isOppoBusinessCustomSupport() && ActivityManager.getCurrentUser() == 0 && !StatusBarFeatureOption.isChildrenModeSupportHide();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        this.mClicked = true;
        this.mHost.collapsePanels();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (!this.mLockPatternUtils.isSecure(KeyguardUpdateMonitor.getCurrentUser())) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Keyguard is secure false!");
            this.mHost.removeTile("childrenmode");
        }
        if (z) {
            this.mKeyguard.addCallback(this.mCallback);
        } else {
            this.mKeyguard.removeCallback(this.mCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enterChildrenMode() {
        Intent intent = new Intent();
        intent.setAction(CHILDREN_MOD_ACTION);
        intent.addFlags(268468224);
        this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_childrenmode);
        booleanState.value = !this.mKeyguard.isShowing();
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_childrenmode);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "isLocked=" + this.mKeyguard.isShowing());
        booleanState.state = booleanState.value ? 1 : 0;
        booleanState.icon = QSTileImpl.ResourceIcon.get(booleanState.state == 0 ? R.drawable.status_bar_qs_children_unavailable : R.drawable.status_bar_qs_children_inactive);
    }

    private final class Callback implements KeyguardMonitor.Callback {
        private Callback() {
        }

        @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
        public void onKeyguardShowingChanged() {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ChildrenModeTile.this.TAG, "onKeyguardShowingChanged");
            ChildrenModeTile.this.refreshState();
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_children_inactive);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleDestroy() {
        super.handleDestroy();
        this.mQsFragmentHelper.removeEndClosingCallback(this.mEndClosingCallback);
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
    }
}
