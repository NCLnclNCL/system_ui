package com.coloros.systemui.qs.widget;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.os.UserManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.Prefs;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.DetailAdapter;
import com.android.systemui.qs.QSDetail;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.KeyguardUserSwitcher;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSMultiUserSwitch extends FrameLayout implements View.OnClickListener {
    private static final String TAG = "ColorMultiUserSwitch";
    private boolean mKeyguardMode;
    private KeyguardUserSwitcher mKeyguardUserSwitcher;
    protected QSDetail mQsDetail;
    protected QSPanel mQsPanel;
    public StatusBar mStatusBar;
    private final int[] mTmpInt2;
    private UserSwitcherController.BaseUserAdapter mUserListener;
    final UserManager mUserManager;
    protected UserSwitcherController mUserSwitcherController;

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public ColorQSMultiUserSwitch(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTmpInt2 = new int[2];
        this.mUserManager = UserManager.get(getContext());
        this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        setOnClickListener(this);
        refreshContentDescription();
    }

    public void setQsPanel(QSPanel qSPanel) {
        this.mQsPanel = qSPanel;
        setUserSwitcherController((UserSwitcherController) Dependency.get(UserSwitcherController.class));
    }

    public void setQsDetail(QSDetail qSDetail) {
        this.mQsDetail = qSDetail;
    }

    public boolean hasMultipleUsers() {
        UserSwitcherController.BaseUserAdapter baseUserAdapter = this.mUserListener;
        return (baseUserAdapter == null || baseUserAdapter.getUserCount() == 0 || !Prefs.getBoolean(getContext(), Prefs.Key.SEEN_MULTI_USER, false)) ? false : true;
    }

    public void setUserSwitcherController(UserSwitcherController userSwitcherController) {
        this.mUserSwitcherController = userSwitcherController;
        registerListener();
        refreshContentDescription();
    }

    public void setKeyguardUserSwitcher(KeyguardUserSwitcher keyguardUserSwitcher) {
        this.mKeyguardUserSwitcher = keyguardUserSwitcher;
    }

    public void setKeyguardMode(boolean z) {
        this.mKeyguardMode = z;
        registerListener();
    }

    public boolean isMultiUserEnabled() {
        boolean z = Settings.Global.getInt(this.mContext.getContentResolver(), "user_switcher_enabled", 0) != 0;
        if (!UserManager.supportsMultipleUsers() || this.mUserManager.hasUserRestriction("no_user_switch") || UserManager.isDeviceInDemoMode(this.mContext) || !z || this.mUserSwitcherController == null) {
            return false;
        }
        return this.mUserSwitcherController.getSwitchableUserCount() > 1 || ((((DevicePolicyManager) this.mContext.getSystemService(DevicePolicyManager.class)).getGuestUserDisabled(null) ^ true) && !this.mUserManager.hasUserRestriction("no_add_user")) || this.mContext.getResources().getBoolean(R.bool.qs_show_user_switcher_for_single_user);
    }

    private void registerListener() {
        UserSwitcherController userSwitcherController;
        if (this.mUserManager.isUserSwitcherEnabled() && this.mUserListener == null && (userSwitcherController = this.mUserSwitcherController) != null) {
            this.mUserListener = new UserSwitcherController.BaseUserAdapter(userSwitcherController) { // from class: com.coloros.systemui.qs.widget.ColorQSMultiUserSwitch.1
                @Override // android.widget.Adapter
                public View getView(int i, View view, ViewGroup viewGroup) {
                    return null;
                }

                @Override // android.widget.BaseAdapter
                public void notifyDataSetChanged() {
                    ColorQSMultiUserSwitch.this.refreshContentDescription();
                }
            };
            refreshContentDescription();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.mKeyguardMode) {
            KeyguardUserSwitcher keyguardUserSwitcher = this.mKeyguardUserSwitcher;
            if (keyguardUserSwitcher != null) {
                keyguardUserSwitcher.show(true);
                return;
            }
            return;
        }
        if (this.mQsPanel == null || this.mUserSwitcherController == null || this.mQsDetail.isClosingDetail()) {
            return;
        }
        View childAt = getChildCount() > 0 ? getChildAt(0) : this;
        childAt.getLocationInWindow(this.mTmpInt2);
        int[] iArr = this.mTmpInt2;
        iArr[0] = iArr[0] + (childAt.getWidth() / 2);
        int[] iArr2 = this.mTmpInt2;
        iArr2[1] = iArr2[1] + (childAt.getHeight() / 2);
        if (!KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardShowing()) {
            this.mQsPanel.showDetailAdapter(true, getUserDetailAdapter(), this.mTmpInt2);
        } else {
            ((ActivityStarter) Dependency.get(ActivityStarter.class)).postQSRunnableDismissingKeyguard(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSMultiUserSwitch$eSsMZanaJ4fRrQvLv2ZG4AVe3xU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onClick$0$ColorQSMultiUserSwitch();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onClick$0$ColorQSMultiUserSwitch() {
        this.mQsPanel.showDetailAdapter(true, getUserDetailAdapter(), this.mTmpInt2);
        OnScreenFingerprintControl.getInstanace(this.mContext).hideFingerprintIconTemporarily("ColorMultiUserSwitch, MultiUser Switch");
    }

    @Override // android.view.View
    public void setClickable(boolean z) {
        super.setClickable(z);
        refreshContentDescription();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshContentDescription() {
        UserSwitcherController userSwitcherController;
        String currentUserName = (!this.mUserManager.isUserSwitcherEnabled() || (userSwitcherController = this.mUserSwitcherController) == null) ? null : userSwitcherController.getCurrentUserName(this.mContext);
        String string = TextUtils.isEmpty(currentUserName) ? null : this.mContext.getString(R.string.accessibility_quick_settings_user, currentUserName);
        if (TextUtils.equals(getContentDescription(), string)) {
            return;
        }
        setContentDescription(string);
    }

    @Override // android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        accessibilityEvent.setClassName(Button.class.getName());
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        accessibilityNodeInfo.setClassName(Button.class.getName());
    }

    protected DetailAdapter getUserDetailAdapter() {
        return this.mUserSwitcherController.userDetailAdapter;
    }
}
