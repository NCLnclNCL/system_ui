package com.android.keyguard;

import android.app.ActivityOptions;
import android.app.ActivityTaskManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.UserHandle;
import android.telecom.TelecomManager;
import android.telephony.ServiceState;
import android.util.AttributeSet;
import android.util.Slog;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Button;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.util.EmergencyAffordanceManager;
import com.android.internal.widget.LockPatternUtils;
import com.android.systemui.R;
import com.android.systemui.util.EmergencyDialerConstants;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;

/* JADX INFO: loaded from: classes.dex */
public class EmergencyButton extends Button {
    private static final float BUTTON_ALPHA_DISABLE = 0.3f;
    private static final float BUTTON_ALPHA_NORMAL = 1.0f;
    private static final String LOG_TAG = "EmergencyButton";
    private int mDownX;
    private int mDownY;
    private final EmergencyAffordanceManager mEmergencyAffordanceManager;
    private EmergencyButtonCallback mEmergencyButtonCallback;
    private final boolean mEnableEmergencyCallWhileSimLocked;
    KeyguardUpdateMonitorCallback mInfoCallback;
    private final boolean mIsVoiceCapable;
    private LockPatternUtils mLockPatternUtils;
    private boolean mLongPressWasDragged;
    private boolean mNeedUpdateToVisible;
    private PowerManager mPowerManager;
    private static final Intent INTENT_EMERGENCY_DIAL = new Intent().setAction(EmergencyDialerConstants.ACTION_DIAL).setPackage(AodConstants.PACKAGE_NAME_PHONE).setFlags(343932928).putExtra(EmergencyDialerConstants.EXTRA_ENTRY_TYPE, 1);
    private static final Intent COLOROS_INTENT_EMERGENCY_DIAL = new Intent().setAction(EmergencyDialerConstants.ACTION_DIAL).setPackage(AodConstants.PACKAGE_NAME_CONTACTS).setFlags(343932928).putExtra(EmergencyDialerConstants.EXTRA_ENTRY_TYPE, 1);

    public interface EmergencyButtonCallback {
        void onEmergencyButtonClickedWhenInCall();
    }

    public EmergencyButton(Context context) {
        this(context, null);
    }

    public EmergencyButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mInfoCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.keyguard.EmergencyButton.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
                EmergencyButton.this.updateEmergencyCallButton();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onPhoneStateChanged(int i) {
                EmergencyButton.this.updateEmergencyCallButton();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onServiceStateChanged(int i, ServiceState serviceState) {
                EmergencyButton.this.updateEmergencyCallButton();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onRefreshCarrierInfo() {
                EmergencyButton.this.updateEmergencyCallButton();
            }
        };
        this.mNeedUpdateToVisible = true;
        this.mIsVoiceCapable = context.getResources().getBoolean(ResourceUtil.android_bool_config_voice_capable);
        this.mEnableEmergencyCallWhileSimLocked = this.mContext.getResources().getBoolean(ResourceUtil.android_bool_config_enable_emergency_call_while_sim_locked);
        this.mEmergencyAffordanceManager = new EmergencyAffordanceManager(context);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mInfoCallback);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mInfoCallback);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mLockPatternUtils = new LockPatternUtils(this.mContext);
        this.mPowerManager = (PowerManager) this.mContext.getSystemService("power");
        setOnClickListener(new View.OnClickListener() { // from class: com.android.keyguard.EmergencyButton.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    KeyguardSecurityStatistic.sendOnClickEmergencyButton(EmergencyButton.this.mContext);
                }
                EmergencyButton.this.takeEmergencyCallAction();
            }
        });
        setOnLongClickListener(new View.OnLongClickListener() { // from class: com.android.keyguard.EmergencyButton.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                if (EmergencyButton.this.mLongPressWasDragged || !EmergencyButton.this.mEmergencyAffordanceManager.needsEmergencyAffordance()) {
                    return false;
                }
                EmergencyButton.this.mEmergencyAffordanceManager.performEmergencyCall();
                return true;
            }
        });
        updateEmergencyCallButton();
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        if (motionEvent.getActionMasked() == 0) {
            this.mDownX = x;
            this.mDownY = y;
            this.mLongPressWasDragged = false;
        } else {
            int iAbs = Math.abs(x - this.mDownX);
            int iAbs2 = Math.abs(y - this.mDownY);
            int scaledTouchSlop = ViewConfiguration.get(this.mContext).getScaledTouchSlop();
            if (Math.abs(iAbs2) > scaledTouchSlop || Math.abs(iAbs) > scaledTouchSlop) {
                this.mLongPressWasDragged = true;
            }
        }
        return super.onTouchEvent(motionEvent);
    }

    @Override // android.widget.TextView, android.view.View
    public boolean performLongClick() {
        return super.performLongClick();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateEmergencyCallButton();
    }

    public void takeEmergencyCallAction() {
        MetricsLogger.action(this.mContext, 200);
        this.mPowerManager.userActivity(SystemClock.uptimeMillis(), true);
        try {
            ActivityTaskManager.getService().stopSystemLockTaskMode();
        } catch (RemoteException unused) {
            Slog.w(LOG_TAG, "Failed to stop app pinning");
        }
        if (isInCall()) {
            resumeCall();
            EmergencyButtonCallback emergencyButtonCallback = this.mEmergencyButtonCallback;
            if (emergencyButtonCallback != null) {
                emergencyButtonCallback.onEmergencyButtonClickedWhenInCall();
                return;
            }
            return;
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).reportEmergencyCallAction(true);
        Intent intent = ColorOSFeatureOption.isColorOSStyle() ? COLOROS_INTENT_EMERGENCY_DIAL : INTENT_EMERGENCY_DIAL;
        if (CustomizeFeatureOption.isSupportShowGoogleEmergencydiale() || !KeyguardFeatureOption.isIsOppoContactsEnabled()) {
            intent = INTENT_EMERGENCY_DIAL;
        }
        getContext().startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(getContext(), 0, 0).toBundle(), new UserHandle(KeyguardUpdateMonitor.getCurrentUser()));
    }

    /* JADX WARN: Code duplicated, block: B:24:0x005a  */
    /* JADX WARN: Code duplicated, block: B:6:0x000c  */
    public void updateEmergencyCallButton() {
        boolean z;
        int i;
        int i2;
        boolean z2 = true;
        if (!this.mIsVoiceCapable) {
            z = false;
        } else if (isInCall()) {
            z = true;
        } else {
            if (KeyguardUpdateMonitor.getInstance(this.mContext).isSimPinVoiceSecure()) {
                z = this.mEnableEmergencyCallWhileSimLocked;
            } else {
                z = this.mLockPatternUtils.isSecure(KeyguardUpdateMonitor.getCurrentUser()) || this.mContext.getResources().getBoolean(R.bool.config_showEmergencyButton);
            }
            if (this.mContext.getResources().getBoolean(R.bool.kg_hide_emgcy_btn_when_oos)) {
                KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
                if (!z || keyguardUpdateMonitor.isOOS()) {
                    z = false;
                } else {
                    z = true;
                }
            }
        }
        if (z) {
            if (this.mNeedUpdateToVisible) {
                setVisibility(0);
            }
            if (!ColorOSFeatureOption.isColorOSStyle()) {
                if (isInCall()) {
                    i2 = ResourceUtil.android_string_lockscreen_return_to_call;
                } else {
                    i2 = ResourceUtil.android_string_lockscreen_emergency_call;
                }
                setText(i2);
                return;
            }
            if (isInCall()) {
                i = ResourceUtil.android_string_lockscreen_return_to_call;
            } else if (SimStateHelper.getInstance(this.mContext).hasService() || SimStateHelper.getInstance(this.mContext).isAirPlaneMode()) {
                i = R.string.kg_emergency_call_label;
            } else {
                i = R.string.kg_no_network;
                z2 = false;
            }
            setText(i);
            updateClickState(z2);
            return;
        }
        setVisibility(8);
    }

    public void setCallback(EmergencyButtonCallback emergencyButtonCallback) {
        this.mEmergencyButtonCallback = emergencyButtonCallback;
    }

    private void resumeCall() {
        getTelecommManager().showInCallScreen(false);
    }

    private boolean isInCall() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return KeyguardUpdateMonitor.getInstance(this.mContext).getPhoneState() != 0;
        }
        return getTelecommManager().isInCall();
    }

    private TelecomManager getTelecommManager() {
        return (TelecomManager) this.mContext.getSystemService("telecom");
    }

    private void updateClickState(boolean z) {
        float f = z ? 1.0f : 0.3f;
        setEnabled(z);
        setAlpha(f);
    }

    public void setNeedUpdateToVisible(boolean z) {
        this.mNeedUpdateToVisible = z;
    }
}
