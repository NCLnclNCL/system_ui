package com.coloros.systemui.statusbar.policy;

import android.app.ActivityManagerNative;
import android.app.IProcessObserver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.transition.AutoTransition;
import android.transition.Transition;
import android.transition.TransitionManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView;

/* JADX INFO: loaded from: classes2.dex */
public class OppoSecurePaymentController implements OppoSecurePaymentIconView.CallBack {
    private static final long DURATION_HIDE_IGNORE_WARNING = 3000;
    private static final long DURATION_HIDE_TEXT_VIEW = 3000;
    private static final long DURATION_SHOW_PAYMENT_ICON = 3000;
    private static final long DURATION_TRANSLATE_PAYMENT_ICON = 200;
    private static final String KEY_RISK_DETECTION_RESULT = "oppo.key.result";
    private static final int MSG_HIDE_IGNORE_RISK_WARNING = 10000;
    private static final int MSG_HIDE_PAYMENT_TEXT_VIEW = 10001;
    private static final int MSG_RISK_DETECTION_COMPLETE = 1004;
    private static final int MSG_RISK_DETECTION_EXIT = 1005;
    private static final int MSG_RISK_DETECTION_RISK_DISCOVERY = 1001;
    private static final int MSG_RISK_DETECTION_RISK_IGNORED = 1003;
    private static final int MSG_RISK_DETECTION_RISK_RECOVERY = 1002;
    private static final int MSG_RISK_DETECTION_START = 1000;
    private static final int PAYMENT_STATE_DETECTED_NO_RISK = 2;
    private static final int PAYMENT_STATE_DETECTED_RISK = 3;
    private static final int PAYMENT_STATE_DETECTING = 1;
    private static final int PAYMENT_STATE_NONE = 0;
    private static final int PAYMENT_STATE_USER_IGNORE_RISK = 4;
    private static final String SECURE_PAY_PACKAGENAME = "com.coloros.securepay";
    public static final String TAG = "SecurePaymentController";
    private View mBatteryView;
    private Context mContext;
    private View mHighLightBgView;
    private TextView mIgnoreWarningTextView;
    private LinearLayout mIgnoreWarningView;
    private int mSecurePayPid;
    private int mSecurePayUid;
    private OppoSecurePaymentIconView mSecurePaymentIconView;
    private TextView mSecurePaymentTextView;
    private View mSignalClusterView;
    private View mStatusIconContainerView;
    private ViewGroup mSystemIconGroup;
    protected Handler mHandler = new Handler() { // from class: com.coloros.systemui.statusbar.policy.OppoSecurePaymentController.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 10000) {
                OppoSecurePaymentController.this.mIgnoreWarningView.setVisibility(8);
            } else if (i == 10001) {
                OppoSecurePaymentController.this.doTranslatePaymentIconAnimation();
            }
            OppoSecurePaymentController.this.updateHighlightStatus(message.what);
        }
    };
    private int mPaymentCheckState = 0;
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() { // from class: com.coloros.systemui.statusbar.policy.OppoSecurePaymentController.2
        public void onForegroundActivitiesChanged(int i, int i2, boolean z) throws RemoteException {
        }

        public void onForegroundServicesChanged(int i, int i2, int i3) throws RemoteException {
        }

        public void onProcessDied(int i, int i2) throws RemoteException {
            if (OppoSecurePaymentController.this.mSecurePayUid == i2 && OppoSecurePaymentController.this.mSecurePayPid == i) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, OppoSecurePaymentController.TAG, "com.coloros.securepay died uid:" + i2 + " pid:" + i);
                OppoSecurePaymentController.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.statusbar.policy.OppoSecurePaymentController.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        OppoSecurePaymentController.this.exitRiskDetection();
                        OppoSecurePaymentController.this.updateHighlightStatus(1005);
                    }
                });
                OppoSecurePaymentController.this.mSecurePayPid = -1;
            }
        }
    };

    @Override // com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.CallBack
    public void onAnimationClear() {
    }

    public OppoSecurePaymentController(Context context, View view) {
        this.mContext = context;
        this.mStatusIconContainerView = view.findViewById(R.id.statusIcons);
        this.mSignalClusterView = view.findViewById(R.id.signal_cluster);
        this.mBatteryView = view.findViewById(R.id.battery);
        this.mSecurePaymentIconView = (OppoSecurePaymentIconView) view.findViewById(R.id.oppo_secure_payment_icon);
        this.mSecurePaymentTextView = (TextView) view.findViewById(R.id.oppo_secure_payment_text);
        this.mSecurePaymentIconView.setSyncAnimationView(this.mSecurePaymentTextView);
        this.mSecurePaymentIconView.setCallBack(this);
        this.mIgnoreWarningView = (LinearLayout) view.findViewById(R.id.oppo_secure_payment_warning);
        this.mIgnoreWarningTextView = (TextView) view.findViewById(R.id.oppo_secure_payment_warning_text);
        this.mSystemIconGroup = (ViewGroup) view.findViewById(R.id.system_icon_area);
        this.mHighLightBgView = view.findViewById(R.id.highlight_background);
        Typeface typefaceCreateFromFile = Typeface.createFromFile("system/fonts/Roboto-Regular.ttf");
        this.mSecurePaymentTextView.setTypeface(typefaceCreateFromFile);
        this.mIgnoreWarningTextView.setTypeface(typefaceCreateFromFile);
        if (view.findViewById(R.id.cutout_space_view).getVisibility() != 8) {
            this.mIgnoreWarningView.setGravity(8388629);
        }
    }

    public void handlePaymentDetectionMessage(Message message) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handlePaymentDetectionMessage msg=" + message.what);
        switch (message.what) {
            case 1000:
                startRiskDetection();
                break;
            case 1001:
                riskDiscovery();
                break;
            case 1002:
                riskRecovery();
                break;
            case 1003:
                riskIgnore();
                break;
            case 1004:
                Bundle data = message.getData();
                if (data != null) {
                    data.getBoolean(KEY_RISK_DETECTION_RESULT, false);
                }
                noRiskDetected();
                break;
            case 1005:
                exitRiskDetection();
                break;
        }
        updateHighlightStatus(message.what);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHighlightStatus(int i) {
        int color2 = this.mContext.getColor(R.color.root_mode_color);
        int color3 = this.mContext.getColor(R.color.high_light_color_blue);
        if (i == 1001) {
            setBackgroundColor(true, color2);
            return;
        }
        if (i == 1002 || i == 1004) {
            setBackgroundColor(true, color3);
        } else if (i == 1005 || i == 10000 || i == 10001) {
            setBackgroundColor(false, 0);
        }
    }

    private void setBackgroundColor(boolean z, int i) {
        if (z) {
            this.mHighLightBgView.setBackgroundColor(i);
            this.mHighLightBgView.setVisibility(0);
        } else {
            this.mHighLightBgView.setVisibility(8);
        }
    }

    private void setPaymentCheckState(int i) {
        if (this.mPaymentCheckState != i) {
            this.mPaymentCheckState = i;
        }
    }

    public void startRiskDetection() {
        if (this.mPaymentCheckState == 1) {
            return;
        }
        setPaymentCheckState(1);
        setSystemIconVisible(8);
        this.mSecurePaymentIconView.setRiskState(1);
        this.mSecurePaymentIconView.startDetectingAnimation();
        registerProcessObserver();
    }

    public void riskDiscovery() {
        if (this.mPaymentCheckState == 3) {
            return;
        }
        setPaymentCheckState(3);
        updateTranslatePaymentIcon(R.string.oppo_secure_payment_start_checking, R.string.oppo_secure_payment_checked_unsafe, true);
        this.mSecurePaymentIconView.startRiskDiscoveryAnimation();
    }

    public void riskIgnore() {
        if (this.mPaymentCheckState == 4) {
            return;
        }
        setPaymentCheckState(4);
        this.mIgnoreWarningView.setVisibility(0);
        this.mHandler.sendEmptyMessageDelayed(10000, 3000L);
        setSystemIconVisible(0);
        this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(8);
    }

    public void riskRecovery() {
        if (this.mPaymentCheckState == 2) {
            return;
        }
        setPaymentCheckState(2);
        updateTranslatePaymentIcon(R.string.oppo_secure_payment_checked_unsafe, R.string.oppo_secure_payment_checked_safe, false);
        this.mSecurePaymentIconView.startRiskRecoveryAnimation();
    }

    public void noRiskDetected() {
        if (this.mPaymentCheckState == 2) {
            return;
        }
        setPaymentCheckState(2);
        updateTranslatePaymentIcon(R.string.oppo_secure_payment_start_checking, R.string.oppo_secure_payment_checked_safe, true);
        this.mSecurePaymentIconView.startNoRiskDiscoveryAnimation();
    }

    public void exitRiskDetection() {
        if (this.mPaymentCheckState == 0) {
            return;
        }
        setPaymentCheckState(0);
        this.mHandler.removeMessages(10000);
        this.mIgnoreWarningView.setVisibility(8);
        this.mHandler.removeMessages(10001);
        setPaymentCheckState(0);
        setSystemIconVisible(0);
        this.mSecurePaymentIconView.setRiskState(0);
        this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(8);
        unRegisterProcessObserver();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSystemIconVisible(int i) {
        this.mStatusIconContainerView.setVisibility(i);
        this.mSignalClusterView.setVisibility(i);
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            if (((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setCircleBatteryVisibleByHighlight(i == 0)) {
                return;
            }
        }
        this.mBatteryView.setVisibility(i);
    }

    private void updateTranslatePaymentIcon(final int i, final int i2, final boolean z) {
        TransitionManager.endTransitions(this.mSystemIconGroup);
        AutoTransition autoTransition = new AutoTransition();
        autoTransition.setDuration(200L);
        autoTransition.addListener(new Transition.TransitionListener() { // from class: com.coloros.systemui.statusbar.policy.OppoSecurePaymentController.3
            @Override // android.transition.Transition.TransitionListener
            public void onTransitionPause(Transition transition) {
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionResume(Transition transition) {
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionStart(Transition transition) {
                if (z) {
                    OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewText(i);
                }
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionEnd(Transition transition) {
                OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewText(i2);
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionCancel(Transition transition) {
                OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewText(i2);
            }
        });
        TransitionManager.beginDelayedTransition(this.mSystemIconGroup, autoTransition);
        this.mSecurePaymentIconView.setSyncAnimationTextViewText(i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doTranslatePaymentIconAnimation() {
        TransitionManager.endTransitions(this.mSystemIconGroup);
        AutoTransition autoTransition = new AutoTransition();
        autoTransition.setDuration(200L);
        autoTransition.addListener(new Transition.TransitionListener() { // from class: com.coloros.systemui.statusbar.policy.OppoSecurePaymentController.4
            @Override // android.transition.Transition.TransitionListener
            public void onTransitionPause(Transition transition) {
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionResume(Transition transition) {
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionStart(Transition transition) {
                OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(0);
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionEnd(Transition transition) {
                OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(8);
                OppoSecurePaymentController.this.setSystemIconVisible(0);
            }

            @Override // android.transition.Transition.TransitionListener
            public void onTransitionCancel(Transition transition) {
                OppoSecurePaymentController.this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(8);
                OppoSecurePaymentController.this.setSystemIconVisible(0);
            }
        });
        TransitionManager.beginDelayedTransition(this.mSystemIconGroup, autoTransition);
        this.mSecurePaymentIconView.setSyncAnimationTextViewVisibility(8);
        setSystemIconVisible(0);
    }

    public void updateResources() {
        this.mSecurePaymentIconView.updateTextResources();
        TextView textView = this.mIgnoreWarningTextView;
        if (textView != null) {
            textView.setText(R.string.stat_secure_payment_warning_text);
        }
    }

    public void updateTypeFace() {
        TextView textView = this.mSecurePaymentTextView;
        if (textView != null) {
            textView.setTypeface(Typeface.DEFAULT);
        }
        TextView textView2 = this.mIgnoreWarningTextView;
        if (textView2 != null) {
            textView2.setTypeface(Typeface.DEFAULT);
        }
    }

    private void registerProcessObserver() {
        try {
            this.mSecurePayUid = this.mContext.getPackageManager().getPackageUid(SECURE_PAY_PACKAGENAME, 0);
            this.mSecurePayPid = Util.getPid(this.mContext, SECURE_PAY_PACKAGENAME);
            ActivityManagerNative.getDefault().registerProcessObserver(this.mProcessObserver);
        } catch (PackageManager.NameNotFoundException | RemoteException unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "registerProcessObserver exception, ");
        }
    }

    private void unRegisterProcessObserver() {
        try {
            ActivityManagerNative.getDefault().unregisterProcessObserver(this.mProcessObserver);
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "unRegisterProcessObserver exception, " + e.getMessage());
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoSecurePaymentIconView.CallBack
    public void onAnimationEnd() {
        this.mHandler.sendEmptyMessageDelayed(10001, 3000L);
    }
}
