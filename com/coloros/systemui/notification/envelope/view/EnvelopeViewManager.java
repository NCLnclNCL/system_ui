package com.coloros.systemui.notification.envelope.view;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.os.UserHandle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.animation.AccelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.StatusBar;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.color.zoomwindow.ColorZoomWindowManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.envelope.WeChatEnvelopeHandler;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeViewManager {
    private static final long ANIM_TIME = 200;
    private static final int DEFAULT_DISPLAY_DENSITY_DPI = 480;
    private static final int DELAY_REMOVE_HEAD_UP_VIEW_TIME = 5000;
    private static final float MAX_TRANSLATION = 500.0f;
    private static final String TAG = "EnvelopeViewManager";
    private String mContent;
    private Context mCurrentContext;
    private int mCurrentUid;
    private FrameLayout mEnvelopeFrame;
    private Handler mHandler;
    private EnvelopeHeadUpView mHeadUpView;
    private EnvelopeHeadUpView mHeadUpViewLand;
    private ValueAnimator mInAlphaAnim;
    private AnimatorSet mInAnimatorSet;
    private ValueAnimator mInTranslateAnim;
    private Context mOriginContext;
    private ValueAnimator mOutAlphaAnim;
    private AnimatorSet mOutAnimatorSet;
    private ValueAnimator mOutLandTranslateAnim;
    private ValueAnimator mOutTranslateAnim;
    private String mPackageName;
    private PendingIntent mPendingIntent;
    private int mPortraitScreenHeight;
    private int mPortraitScreenWidth;
    private Resources mResources;
    private StatusBar mStatusBar;
    private String mTitle;
    private WindowManager mWindowManager;
    private WindowManager.LayoutParams mWindowParams;
    private boolean mEnvelopeHeadUpVisible = false;
    private boolean mIsLandScapeWindow = false;
    private Object mLock = new Object();
    private boolean mInAnimatorRunning = false;
    private boolean mOutAnimatorRunning = false;
    private boolean mEncrypted = false;
    private boolean mRegistered = false;
    private boolean mClicked = false;
    private boolean mIsLandOutAnimation = false;
    private boolean mIsChangingDensity = false;
    private int mInitialDisplayDensity = 0;
    private Runnable mShowHeadUpViewRunnable = new Runnable() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.1
        @Override // java.lang.Runnable
        public void run() {
            ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).setEnvelopeShow(true);
            EnvelopeViewManager.this.addWindow();
            EnvelopeViewManager.this.playInAnimation();
        }
    };
    private Runnable mRemoveHeadUpViewRunnable = new Runnable() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.2
        @Override // java.lang.Runnable
        public void run() {
            ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).setEnvelopeShow(false);
            EnvelopeViewManager.this.playOutAnimation();
        }
    };
    private Runnable mUpdateHeadUpViewRunnable = new Runnable() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.3
        @Override // java.lang.Runnable
        public void run() {
            synchronized (EnvelopeViewManager.this.mLock) {
                int i = EnvelopeViewManager.this.mCurrentContext.getResources().getConfiguration().orientation;
                if (EnvelopeViewManager.this.mEnvelopeHeadUpVisible) {
                    EnvelopeViewManager.this.mHandler.removeCallbacks(EnvelopeViewManager.this.mRemoveHeadUpViewRunnable);
                    EnvelopeViewManager.this.mHandler.postDelayed(EnvelopeViewManager.this.mRemoveHeadUpViewRunnable, 5000L);
                    EnvelopeViewManager.this.applyViewAndParams(i);
                    EnvelopeViewManager.this.mWindowManager.updateViewLayout(EnvelopeViewManager.this.mEnvelopeFrame, EnvelopeViewManager.this.mWindowParams);
                    EnvelopeViewManager.this.updateViewVisibility(i);
                    EnvelopeViewManager.this.playInAnimation();
                }
            }
        }
    };
    private EnvelopeHeadUpView.CallBack mCallBack = new EnvelopeHeadUpView.CallBack() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.13
        @Override // com.coloros.systemui.notification.envelope.view.EnvelopeHeadUpView.CallBack
        public void onSwipeUp() {
            EnvelopeViewManager.this.removeHeadUpViewImmediately();
        }

        @Override // com.coloros.systemui.notification.envelope.view.EnvelopeHeadUpView.CallBack
        public void onSwipeRight() {
            EnvelopeViewManager.this.mIsLandOutAnimation = true;
            EnvelopeViewManager.this.removeHeadUpViewImmediately();
        }

        @Override // com.coloros.systemui.notification.envelope.view.EnvelopeHeadUpView.CallBack
        public void onClick() {
            EnvelopeViewManager.this.setClicked(true);
            try {
                EnvelopeViewManager.this.removeHeadUpViewImmediately();
                EnvelopeViewManager.this.mPendingIntent.send();
            } catch (PendingIntent.CanceledException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, EnvelopeViewManager.TAG, "Envelop--error when open envelope");
            }
        }
    };
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.14
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                EnvelopeViewManager.this.removeHeadUpViewImmediately();
            } else if (EnvelopeHelper.DENSITY_CHANGED_ACTION.equals(action)) {
                EnvelopeViewManager.this.onDensityChanged();
            }
        }
    };

    public EnvelopeViewManager(Context context, Handler handler, StatusBar statusBar) {
        this.mCurrentContext = context;
        this.mOriginContext = context;
        this.mResources = context.getResources();
        this.mPackageName = context.getPackageName();
        this.mHandler = handler;
        this.mStatusBar = statusBar;
        this.mWindowManager = (WindowManager) this.mCurrentContext.getSystemService("window");
        initViewAndParams();
        initAnimation();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addWindow() {
        synchronized (this.mLock) {
            if (!this.mEnvelopeHeadUpVisible) {
                this.mEnvelopeHeadUpVisible = true;
                int i = this.mCurrentContext.getResources().getConfiguration().orientation;
                updateViewVisibility(i);
                applyViewAndParams(i);
                this.mWindowManager.addView(this.mEnvelopeFrame, this.mWindowParams);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeWindow() {
        synchronized (this.mLock) {
            if (this.mEnvelopeHeadUpVisible) {
                this.mEnvelopeHeadUpVisible = false;
                this.mWindowManager.removeView(this.mEnvelopeFrame);
            }
        }
    }

    private void initViewAndParams() {
        synchronized (this.mLock) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            this.mWindowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
            this.mPortraitScreenWidth = displayMetrics.widthPixels;
            this.mPortraitScreenHeight = displayMetrics.heightPixels;
            this.mWindowParams = new WindowManager.LayoutParams();
            this.mWindowParams.type = 2014;
            this.mWindowParams.format = 1;
            this.mWindowParams.flags = 25429800;
            this.mWindowParams.setTitle("ColorOSEnvelopeHeadUpView");
            applyOriginContext();
        }
    }

    private void applyOriginContext() {
        if (this.mInitialDisplayDensity <= 0) {
            try {
                this.mInitialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--setDefaultDisplay getInitialDisplayDensity, e ", e);
                this.mInitialDisplayDensity = DEFAULT_DISPLAY_DENSITY_DPI;
            }
        }
        Configuration configuration = this.mCurrentContext.getResources().getConfiguration();
        configuration.densityDpi = this.mInitialDisplayDensity;
        this.mOriginContext = this.mCurrentContext.createConfigurationContext(configuration);
        this.mEnvelopeFrame = (FrameLayout) LayoutInflater.from(this.mOriginContext).inflate(this.mResources.getIdentifier("notification_envelope_frame", "layout", this.mPackageName), (ViewGroup) null);
        this.mHeadUpView = (EnvelopeHeadUpView) this.mEnvelopeFrame.findViewById(this.mResources.getIdentifier("envelope_head_up_view", "id", this.mPackageName));
        this.mHeadUpView.setCallBack(this.mCallBack);
        this.mHeadUpViewLand = (EnvelopeHeadUpView) this.mEnvelopeFrame.findViewById(this.mResources.getIdentifier("envelope_head_up_view_land", "id", this.mPackageName));
        this.mHeadUpViewLand.setCallBack(this.mCallBack);
        this.mIsChangingDensity = false;
    }

    private void initAnimation() {
        this.mInTranslateAnim = ValueAnimator.ofFloat(-100.0f, 0.0f);
        this.mInTranslateAnim.setDuration(200L);
        this.mInTranslateAnim.setInterpolator(new AccelerateInterpolator());
        this.mInTranslateAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$tXmP1JhXnFAS0EeROm_EtjHZtaU
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initAnimation$0$EnvelopeViewManager(valueAnimator);
            }
        });
        this.mInTranslateAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationY(-100.0f);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationY(0.0f);
            }
        });
        this.mInAlphaAnim = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mInAlphaAnim.setDuration(200L);
        this.mInAlphaAnim.setInterpolator(new AccelerateInterpolator());
        this.mInAlphaAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$sBeAWigN00k29Lt-brfVxign99U
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initAnimation$1$EnvelopeViewManager(valueAnimator);
            }
        });
        this.mInAlphaAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setAlpha(0.0f);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setAlpha(1.0f);
            }
        });
        this.mInAnimatorSet = new AnimatorSet();
        this.mInAnimatorSet.play(this.mInTranslateAnim).with(this.mInAlphaAnim);
        this.mInAnimatorSet.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.6
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mInAnimatorRunning = true;
                EnvelopeViewManager.this.mEnvelopeFrame.setVisibility(0);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mInAnimatorRunning = false;
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                EnvelopeViewManager.this.mInAnimatorRunning = false;
            }
        });
        this.mOutTranslateAnim = ValueAnimator.ofFloat(0.0f, -100.0f);
        this.mOutTranslateAnim.setDuration(200L);
        this.mOutTranslateAnim.setInterpolator(new AccelerateInterpolator());
        this.mOutTranslateAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$agiA9ZwYXvHVXTbS9dffw0kTTJI
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initAnimation$2$EnvelopeViewManager(valueAnimator);
            }
        });
        this.mOutTranslateAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.7
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationY(0.0f);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationY(-100.0f);
            }
        });
        this.mOutLandTranslateAnim = ValueAnimator.ofFloat(0.0f, MAX_TRANSLATION);
        this.mOutLandTranslateAnim.setDuration(200L);
        this.mOutLandTranslateAnim.setInterpolator(new AccelerateInterpolator());
        this.mOutLandTranslateAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$u4msNfJBpmfzw1b6fLkmvXuFe3I
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initAnimation$3$EnvelopeViewManager(valueAnimator);
            }
        });
        this.mOutLandTranslateAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.8
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationX(0.0f);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setTranslationX(0.0f);
            }
        });
        this.mOutAlphaAnim = ValueAnimator.ofFloat(1.0f, 0.0f);
        this.mOutAlphaAnim.setDuration(200L);
        this.mOutAlphaAnim.setInterpolator(new AccelerateInterpolator());
        this.mOutAlphaAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$UtZkuFkTJ7VcBt4G_846WU0N4Qw
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initAnimation$4$EnvelopeViewManager(valueAnimator);
            }
        });
        this.mOutAlphaAnim.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.9
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setAlpha(1.0f);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                EnvelopeViewManager.this.mEnvelopeFrame.setAlpha(0.0f);
            }
        });
        this.mOutAnimatorSet = new AnimatorSet();
        this.mOutAnimatorSet.play(this.mOutTranslateAnim).with(this.mOutAlphaAnim);
        this.mOutAnimatorSet.addListener(new AnonymousClass10());
    }

    public /* synthetic */ void lambda$initAnimation$0$EnvelopeViewManager(ValueAnimator valueAnimator) {
        this.mEnvelopeFrame.setTranslationY(((Float) this.mInTranslateAnim.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$initAnimation$1$EnvelopeViewManager(ValueAnimator valueAnimator) {
        this.mEnvelopeFrame.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$initAnimation$2$EnvelopeViewManager(ValueAnimator valueAnimator) {
        this.mEnvelopeFrame.setTranslationY(((Float) this.mOutTranslateAnim.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$initAnimation$3$EnvelopeViewManager(ValueAnimator valueAnimator) {
        this.mEnvelopeFrame.setTranslationX(((Float) this.mOutLandTranslateAnim.getAnimatedValue()).floatValue());
    }

    public /* synthetic */ void lambda$initAnimation$4$EnvelopeViewManager(ValueAnimator valueAnimator) {
        this.mEnvelopeFrame.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager$10, reason: invalid class name */
    class AnonymousClass10 implements Animator.AnimatorListener {
        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationRepeat(Animator animator) {
        }

        AnonymousClass10() {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
            EnvelopeViewManager.this.mOutAnimatorRunning = true;
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            EnvelopeViewManager.this.mOutAnimatorRunning = false;
            EnvelopeViewManager.this.mEnvelopeFrame.setVisibility(8);
            EnvelopeViewManager.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.envelope.view.-$$Lambda$EnvelopeViewManager$10$2gV_wtLVNnBiHTMVWSAf1h1XIXE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onAnimationEnd$0$EnvelopeViewManager$10();
                }
            });
        }

        public /* synthetic */ void lambda$onAnimationEnd$0$EnvelopeViewManager$10() {
            EnvelopeViewManager.this.removeWindow();
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationCancel(Animator animator) {
            EnvelopeViewManager.this.mOutAnimatorRunning = false;
        }
    }

    public void onReceiveEnvelope(Notification notification, int i, int i2, boolean z, boolean z2) {
        boolean z3;
        String string;
        String string2;
        setClicked(false);
        if (shouldSuppress()) {
            return;
        }
        String string3 = notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE).toString();
        String string4 = notification.extras.getCharSequence(NotificationCompat.EXTRA_TEXT).toString();
        if (i != 1) {
            z3 = z2;
            string = string3;
            string2 = string4;
        } else if (z2 || WeChatEnvelopeHandler.isWechatEncrypted(string4)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--onReceiveEnvelope: needEncrypted:" + z2 + ", WechatEncrypted:" + WeChatEnvelopeHandler.isWechatEncrypted(string4));
            string = this.mCurrentContext.getString(R.string.wechat_envelope_head_up_hidden_title);
            string2 = this.mCurrentContext.getString(R.string.wechat_envelope_head_up_hidden_content);
            z3 = true;
        } else {
            if (z) {
                string4 = WeChatEnvelopeHandler.extractUserName(string4) + ": " + WeChatEnvelopeHandler.extractContent(string4);
            } else {
                string4 = WeChatEnvelopeHandler.extractContent(string4);
            }
            z3 = z2;
            string = string3;
            string2 = string4;
        }
        showHeadUpView(string, i, string2, notification.contentIntent, i2, z3);
    }

    private void showHeadUpView(String str, int i, String str2, PendingIntent pendingIntent, int i2, boolean z) {
        NotificationCenterManager.getInstance().getHeadsUpManager().releaseAllImmediately();
        synchronized (this.mLock) {
            this.mEncrypted = z;
            this.mTitle = str;
            this.mContent = str2;
            this.mCurrentUid = i2;
            this.mPendingIntent = pendingIntent;
            if (this.mEnvelopeHeadUpVisible) {
                updateHeadUpView();
            } else {
                this.mHandler.post(this.mShowHeadUpViewRunnable);
                this.mHandler.postDelayed(this.mRemoveHeadUpViewRunnable, 5000L);
            }
        }
    }

    private void updateHeadUpView() {
        this.mHandler.post(this.mUpdateHeadUpViewRunnable);
    }

    public void removeHeadUpViewImmediately() {
        if (this.mHandler.hasCallbacks(this.mRemoveHeadUpViewRunnable)) {
            this.mHandler.removeCallbacks(this.mRemoveHeadUpViewRunnable);
        }
        this.mHandler.post(this.mRemoveHeadUpViewRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyViewAndParams(int i) {
        if (i == 1) {
            TextView textView = (TextView) this.mHeadUpView.findViewById(this.mResources.getIdentifier(ColorSearchIndexablesContract.RawData.COLUMN_TITLE, "id", this.mPackageName));
            TextView textView2 = (TextView) this.mHeadUpView.findViewById(this.mResources.getIdentifier("content", "id", this.mPackageName));
            textView.setVisibility(0);
            textView.setText(this.mTitle);
            if (this.mEncrypted) {
                textView.setVisibility(8);
            }
            textView2.setText(this.mContent);
            WindowManager.LayoutParams layoutParams = this.mWindowParams;
            layoutParams.width = -2;
            layoutParams.height = this.mOriginContext.getResources().getDimensionPixelSize(R.dimen.envelope_head_up_view_height);
            WindowManager.LayoutParams layoutParams2 = this.mWindowParams;
            layoutParams2.x = 0;
            layoutParams2.y = this.mOriginContext.getResources().getDimensionPixelSize(R.dimen.envelope_head_up_view_top_margin);
            this.mWindowParams.gravity = 49;
            return;
        }
        LinearLayout linearLayout = (LinearLayout) this.mHeadUpViewLand.findViewById(this.mResources.getIdentifier("button_layout", "id", this.mPackageName));
        TextView textView3 = (TextView) this.mHeadUpViewLand.findViewById(this.mResources.getIdentifier(ColorSearchIndexablesContract.RawData.COLUMN_TITLE, "id", this.mPackageName));
        TextView textView4 = (TextView) this.mHeadUpViewLand.findViewById(this.mResources.getIdentifier("content", "id", this.mPackageName));
        Button button = (Button) this.mHeadUpViewLand.findViewById(this.mResources.getIdentifier("button", "id", this.mPackageName));
        textView3.setVisibility(0);
        textView3.setText(this.mTitle);
        textView4.setText(this.mContent);
        if (this.mEncrypted) {
            textView3.setVisibility(8);
        }
        updateReplyButton(button, linearLayout);
        WindowManager.LayoutParams layoutParams3 = this.mWindowParams;
        layoutParams3.width = -2;
        layoutParams3.height = this.mOriginContext.getResources().getDimensionPixelSize(R.dimen.envelope_head_up_view_height);
        WindowManager.LayoutParams layoutParams4 = this.mWindowParams;
        layoutParams4.x = 0;
        layoutParams4.y = this.mOriginContext.getResources().getDimensionPixelSize(R.dimen.envelope_head_up_view_top_margin_land);
        this.mWindowParams.gravity = 49;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateViewVisibility(int i) {
        if (i == 1) {
            this.mHeadUpView.setVisibility(0);
            this.mHeadUpViewLand.setVisibility(8);
        } else {
            this.mHeadUpView.setVisibility(8);
            this.mHeadUpViewLand.setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playInAnimation() {
        if (this.mInAnimatorRunning) {
            this.mInAnimatorSet.cancel();
        }
        this.mInAnimatorSet.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playOutAnimation() {
        if (this.mOutAnimatorRunning) {
            this.mOutAnimatorSet.cancel();
        }
        if (this.mIsLandOutAnimation) {
            this.mOutAnimatorSet.play(this.mOutLandTranslateAnim).with(this.mOutAlphaAnim);
        } else {
            this.mOutAnimatorSet.play(this.mOutTranslateAnim).with(this.mOutAlphaAnim);
        }
        this.mIsLandOutAnimation = false;
        this.mOutAnimatorSet.start();
    }

    public boolean isClickHeadUp() {
        return this.mClicked;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setClicked(boolean z) {
        synchronized (this.mLock) {
            this.mClicked = z;
        }
    }

    private void updateReplyButton(Button button, LinearLayout linearLayout) {
        linearLayout.setVisibility(0);
        if (shouldShowFloatReply()) {
            button.setText(R.string.perform_pip_reply);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.11
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    EnvelopeViewManager.this.removeHeadUpViewImmediately();
                    EnvelopeViewManager.this.pipReply();
                }
            });
        } else if (((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).shouldEnvelopeShowSplitReply(AodConstants.PACKAGE_NAME_MM, this.mCurrentUid)) {
            button.setText(R.string.perform_split_screen);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.envelope.view.EnvelopeViewManager.12
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    EnvelopeViewManager.this.removeHeadUpViewImmediately();
                    EnvelopeViewManager.this.splitScreenReply(AodConstants.PACKAGE_NAME_MM);
                }
            });
        } else {
            button.setText((CharSequence) null);
            button.setOnClickListener(null);
            linearLayout.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pipReply() {
        try {
            Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
            intent.setPackage(AodConstants.PACKAGE_NAME_MM);
            intent.addCategory("android.intent.category.LAUNCHER");
            intent.addFlags(268435456);
            List<ResolveInfo> listQueryIntentActivities = this.mCurrentContext.getPackageManager().queryIntentActivities(intent, 0);
            if (listQueryIntentActivities == null || listQueryIntentActivities.size() <= 0) {
                return;
            }
            Intent intent2 = this.mPendingIntent.getIntent();
            Bundle bundle = new Bundle();
            bundle.putInt("extra_window_mode", ColorZoomWindowManager.WINDOWING_MODE_ZOOM);
            ColorZoomWindowManager.getInstance().startZoomWindow(intent2, bundle, UserHandle.getUserId(this.mCurrentUid), AodConstants.PACKAGE_NAME_MM);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "pipReply wrong", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void splitScreenReply(String str) {
    }

    private boolean shouldShowFloatReply() {
        PendingIntent pendingIntent = this.mPendingIntent;
        return pendingIntent != null && pendingIntent.isActivity();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDensityChanged() {
        this.mIsChangingDensity = true;
        if (this.mHandler.hasCallbacks(this.mRemoveHeadUpViewRunnable)) {
            this.mHandler.removeCallbacks(this.mRemoveHeadUpViewRunnable);
        }
        ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).setEnvelopeShow(false);
        this.mEnvelopeFrame.setVisibility(8);
        removeWindow();
        applyOriginContext();
    }

    private boolean shouldSuppress() {
        if (((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).suppressForCall()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for call");
            return true;
        }
        if (((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).suppressForClock()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for clock");
            return true;
        }
        if (!((PowerManager) this.mCurrentContext.getSystemService("power")).isInteractive()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for screen off");
            return true;
        }
        if (NotificationCenterManager.getInstance().getStatusBar().isKeyguardShowing()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for keyguard");
            return true;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for children mode");
            return true;
        }
        if (!this.mIsChangingDensity) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelop--suppress for density changed");
        return true;
    }

    public void registerReceiver() {
        synchronized (this.mLock) {
            if (!this.mRegistered) {
                this.mRegistered = true;
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction("android.intent.action.SCREEN_OFF");
                intentFilter.addAction(EnvelopeHelper.DENSITY_CHANGED_ACTION);
                this.mCurrentContext.registerReceiver(this.mReceiver, intentFilter);
            }
        }
    }

    public void unRegisterReceiver() {
        synchronized (this.mLock) {
            if (this.mRegistered) {
                this.mRegistered = false;
                this.mCurrentContext.unregisterReceiver(this.mReceiver);
            }
        }
    }
}
