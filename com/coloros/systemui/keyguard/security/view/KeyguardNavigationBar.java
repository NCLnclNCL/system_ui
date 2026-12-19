package com.coloros.systemui.keyguard.security.view;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.keyguard.EmergencyButton;
import com.android.systemui.R;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.keyguard.security.ISecurityNavProxy;
import com.coloros.systemui.keyguard.security.SecurityTouchListener;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
@SuppressLint({"ClickableViewAccessibility"})
public class KeyguardNavigationBar extends FrameLayout implements ISecurityNavProxy {
    private static final String TAG = "KeyguardNavigationBar";
    private Button mBackBtn;
    private SecurityTouchListener mBackButtonTouchListener;
    private EmergencyButton mEmergencyBtn;
    private ISecurityNavProxy.NavAction mNavAction;
    private ISecurityNavProxy.OnNavClickListener mNavActionListener;
    private BroadcastReceiver mTalkbackChangeReceiver;

    public KeyguardNavigationBar(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTalkbackChangeReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.security.view.KeyguardNavigationBar.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (intent != null && TalkbackObserver.ACTION_TALKBACK_SWITCH_CHAGNED.equals(intent.getAction()) && intent.getBooleanExtra(TalkbackObserver.EXTRA_TALKBACK_ENABLED, false)) {
                    KeyguardNavigationBar.this.setBackBtnClickListener();
                }
            }
        };
        this.mNavAction = ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mEmergencyBtn = (EmergencyButton) findViewById(R.id.keyguard_navigation_emergency_button);
        this.mEmergencyBtn.setOnTouchListener(new SecurityTouchListener(null));
        this.mBackBtn = (Button) findViewById(R.id.keyguard_navigation_back_button);
        this.mBackBtn.setVisibility(0);
        this.mBackButtonTouchListener = new SecurityTouchListener(new AnonymousClass2());
        if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
            setBackBtnClickListener();
        }
        this.mBackBtn.setOnTouchListener(this.mBackButtonTouchListener);
        updateBackButtonState();
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.view.KeyguardNavigationBar$2, reason: invalid class name */
    class AnonymousClass2 implements SecurityTouchListener.OnRepeatListener {
        AnonymousClass2() {
        }

        @Override // com.coloros.systemui.keyguard.security.SecurityTouchListener.OnRepeatListener
        public void onTouchDown() {
            if (KeyguardNavigationBar.this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD || KeyguardNavigationBar.this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_STOP_ESIM) {
                KeyguardNavigationBar.this.mBackBtn.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardNavigationBar$2$xVFhO20CzEFkqc5Gkn-QwWSeN30
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        this.f$0.lambda$onTouchDown$0$KeyguardNavigationBar$2(view);
                    }
                });
            } else {
                KeyguardNavigationBar.this.mBackBtn.setOnClickListener(null);
            }
        }

        public /* synthetic */ void lambda$onTouchDown$0$KeyguardNavigationBar$2(View view) {
            if (KeyguardNavigationBar.this.mNavActionListener != null) {
                KeyguardNavigationBar.this.mNavActionListener.onBackActionClicked(2);
            }
        }

        @Override // com.coloros.systemui.keyguard.security.SecurityTouchListener.OnRepeatListener
        public void onRepeated() {
            if (KeyguardNavigationBar.this.mNavActionListener == null || KeyguardNavigationBar.this.mNavAction != ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT) {
                return;
            }
            KeyguardNavigationBar.this.mNavActionListener.onDeleteActionLongClickRepeated();
        }

        @Override // com.coloros.systemui.keyguard.security.SecurityTouchListener.OnRepeatListener
        public boolean needRepeat() {
            return KeyguardNavigationBar.this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT;
        }

        @Override // com.coloros.systemui.keyguard.security.SecurityTouchListener.OnRepeatListener
        public boolean consumeTouchEvent() {
            return KeyguardNavigationBar.this.mNavActionListener != null && KeyguardNavigationBar.this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBackBtnClickListener() {
        this.mBackBtn.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardNavigationBar$rYjjh80ENBlzJp8Ri5rsBKxUrqo
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$setBackBtnClickListener$0$KeyguardNavigationBar(view);
            }
        });
    }

    public /* synthetic */ void lambda$setBackBtnClickListener$0$KeyguardNavigationBar(View view) {
        if (this.mNavActionListener != null) {
            if (this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD || this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_STOP_ESIM) {
                this.mNavActionListener.onBackActionClicked(2);
            } else if (this.mNavAction == ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT) {
                this.mNavActionListener.onDeleteActionLongClickRepeated();
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy
    public void registerNavActionListener(ISecurityNavProxy.OnNavClickListener onNavClickListener) {
        this.mNavActionListener = onNavClickListener;
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy
    public void updateNavState(ISecurityNavProxy.NavAction navAction) {
        if (this.mBackBtn == null || this.mNavAction == navAction) {
            return;
        }
        this.mNavAction = navAction;
        KgdLogUtil.normal(TAG, "updateNavState, set action as " + navAction.name());
        if (AnonymousClass3.$SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction[navAction.ordinal()] == 1) {
            this.mBackBtn.setText(R.string.kg_delete_label);
            this.mBackBtn.setVisibility(0);
        } else {
            this.mBackBtn.setText(R.string.kg_back_label);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.view.KeyguardNavigationBar$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction = new int[ISecurityNavProxy.NavAction.values().length];

        static {
            try {
                $SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction[ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction[ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction[ISecurityNavProxy.NavAction.NAV_BACK_KEY_STOP_ESIM.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy
    public void forceUpdateNavState(ISecurityNavProxy.NavAction navAction, int i) {
        if (this.mBackBtn == null) {
            return;
        }
        this.mNavAction = navAction;
        KgdLogUtil.normal(TAG, "forceUpdateNavState, set action as " + navAction.name() + ", forceState=" + i);
        int i2 = AnonymousClass3.$SwitchMap$com$coloros$systemui$keyguard$security$ISecurityNavProxy$NavAction[navAction.ordinal()];
        if (i2 == 1) {
            this.mBackBtn.setText(R.string.kg_delete_label);
        } else if (i2 == 2) {
            this.mBackBtn.setText(R.string.kg_back_label);
            updateBackButtonState();
        } else if (i2 == 3) {
            this.mBackBtn.setText(R.string.keyguard_stop_esim);
        }
        this.mBackBtn.setVisibility(i);
    }

    public void updateBackButtonState() {
        if (KeyguardUtils.isSystemFbeMode(this.mContext)) {
            this.mBackBtn.setVisibility(4);
        } else {
            this.mBackBtn.setVisibility(0);
        }
    }

    public void updateNavStateToBack() {
        if (KeyguardUtils.isSystemFbeMode(this.mContext)) {
            forceUpdateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD, 4);
        } else {
            updateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD);
        }
    }

    @Override // android.view.View
    public void setClickable(boolean z) {
        this.mEmergencyBtn.setEnabled(z);
        this.mBackBtn.setEnabled(z);
    }

    public Button getEmergencyButton() {
        return this.mEmergencyBtn;
    }

    public Button getBackButton() {
        return this.mBackBtn;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LocalBroadcastManager.getInstance(this.mContext).registerReceiver(this.mTalkbackChangeReceiver, new IntentFilter(TalkbackObserver.ACTION_TALKBACK_SWITCH_CHAGNED));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        LocalBroadcastManager.getInstance(this.mContext).unregisterReceiver(this.mTalkbackChangeReceiver);
        this.mBackButtonTouchListener.removeCallbacksAndMessages();
    }

    public void clearPressedAnimatorState() {
        this.mEmergencyBtn.setAlpha(1.0f);
        this.mBackBtn.setAlpha(1.0f);
        this.mBackButtonTouchListener.removeCallbacksAndMessages();
    }
}
