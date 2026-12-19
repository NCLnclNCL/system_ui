package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Property;
import android.view.MotionEvent;
import android.widget.ImageView;
import androidx.core.app.NotificationCompat;
import com.android.settingslib.wifi.AccessPoint;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintIcon extends ImageView {
    private static final String ACTION_UPDATE_UI = "com.oppo.systemui.osfp.updateui";
    private static final float ICON_RESTORE_RATE = 1.0416667f;
    private static final float ICON_SCALE_RATE = 0.96f;
    private static final String TAG = "OnScreenFingerprintIcon";
    private static final int UI_UPDATE_DURATION = 120000;
    private AlarmManager mAlarmManager;
    private int mIconAlpha;
    private OnScreenFingerprintOpticalAnimCtrl mOnFingerprintOpticalAnimCtrl;
    private OnScreenBrightnessUtils mOnScreenBrightnessUtils;
    private boolean mPreventionShow;
    private long mStartTime;
    private Animator mSwitchAnim;
    private float mTargetScaleRate;
    private PendingIntent mUIUpdatePendingIntent;
    private final BroadcastReceiver mUIUpdateReceiver;
    private int mVisibility;

    @Override // android.widget.ImageView, android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return true;
    }

    public OnScreenFingerprintIcon(Context context) {
        this(context, null);
    }

    public OnScreenFingerprintIcon(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OnScreenFingerprintIcon(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mVisibility = -1;
        this.mStartTime = 0L;
        this.mTargetScaleRate = 1.0f;
        this.mUIUpdateReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintIcon.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                OnScreenFingerprintIcon onScreenFingerprintIcon = OnScreenFingerprintIcon.this;
                onScreenFingerprintIcon.mPreventionShow = !onScreenFingerprintIcon.mPreventionShow;
                OnScreenFingerprintIcon.this.startSwitchAnim();
                LogUtil.normal(LogUtil.TAG_KEYGUARD, OnScreenFingerprintIcon.TAG, "UI update, mPreventionShow=" + OnScreenFingerprintIcon.this.mPreventionShow);
                if (OnScreenFingerprintIcon.this.mVisibility == 0) {
                    OnScreenFingerprintIcon.this.mAlarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + 120000, OnScreenFingerprintIcon.this.mUIUpdatePendingIntent);
                }
            }
        };
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        Intent intent = new Intent(ACTION_UPDATE_UI);
        intent.setPackage(this.mContext.getPackageName());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(intent.getAction());
        this.mContext.registerReceiver(this.mUIUpdateReceiver, intentFilter);
        this.mUIUpdatePendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456);
        setScaleType(ImageView.ScaleType.CENTER);
        this.mOnFingerprintOpticalAnimCtrl = OnScreenFingerprintOpticalAnimCtrl.getInstance(context);
        this.mOnFingerprintOpticalAnimCtrl.setOnScreenFingerprintIcon(this);
        this.mOnScreenBrightnessUtils = OnScreenBrightnessUtils.getInstance(context);
        this.mOnScreenBrightnessUtils.setOnScreenFingerprintIcon(this);
        OnScreenBrightnessUtils onScreenBrightnessUtils = this.mOnScreenBrightnessUtils;
        onScreenBrightnessUtils.updateFingerprintIconAlpha(onScreenBrightnessUtils.getScreenBrightness());
        setLayerType(0, null);
    }

    @Override // android.widget.ImageView, android.view.View
    public void setVisibility(int i) {
        if (this.mVisibility != i) {
            this.mVisibility = i;
            StringBuilder sb = new StringBuilder();
            sb.append("setVisibility ");
            sb.append(i == 0 ? "VISIBLE" : "INVISIBLE");
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, sb.toString());
            this.mAlarmManager.cancel(this.mUIUpdatePendingIntent);
            if (i == 0) {
                OnScreenFingerprintControl.sWorkerHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintIcon$OAMlIeijx87C7BJQ5lGknLvBlrI
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$setVisibility$0$OnScreenFingerprintIcon();
                    }
                });
            } else {
                stopSwitchAnim();
            }
            super.setVisibility(i);
            OnScreenFingerprintControl.getInstanace(this.mContext).setPressedIconTouchable(i == 0);
            updateUserDataCollectionForFp();
        }
    }

    public /* synthetic */ void lambda$setVisibility$0$OnScreenFingerprintIcon() {
        this.mAlarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + 120000, this.mUIUpdatePendingIntent);
    }

    @Override // android.widget.ImageView
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        setIconAlpha(this.mIconAlpha);
    }

    public void setVisibilityInAOD(boolean z) {
        this.mAlarmManager.cancel(this.mUIUpdatePendingIntent);
        if (z) {
            this.mAlarmManager.setExactAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + 120000, this.mUIUpdatePendingIntent);
        }
    }

    private void stopSwitchAnim() {
        Animator animator = this.mSwitchAnim;
        if (animator != null) {
            if (animator.isRunning()) {
                setScaleX(this.mTargetScaleRate);
                setScaleY(this.mTargetScaleRate);
            }
            this.mSwitchAnim.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startSwitchAnim() {
        stopSwitchAnim();
        OnScreenFingerprintControl.getInstanace(this.mContext).requestDraw(AccessPoint.HIGHER_FREQ_24GHZ);
        float scaleX = getScaleX();
        float f = ICON_RESTORE_RATE * scaleX;
        float f2 = ICON_SCALE_RATE * scaleX;
        if (this.mPreventionShow) {
            f = f2;
        }
        this.mTargetScaleRate = f;
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, (Property<OnScreenFingerprintIcon, Float>) SCALE_X, scaleX, this.mTargetScaleRate);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(this, (Property<OnScreenFingerprintIcon, Float>) SCALE_Y, scaleX, this.mTargetScaleRate);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        animatorSet.setDuration(800L);
        animatorSet.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintIcon.2
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }
        });
        this.mSwitchAnim = animatorSet;
        this.mSwitchAnim.start();
    }

    public void setIconAlpha(int i) {
        this.mIconAlpha = i;
        Drawable drawable = getDrawable();
        if (drawable != null) {
            drawable.setAlpha(i);
        }
    }

    public void updateUserDataCollectionForFp() {
        boolean screenTurnedOff = this.mOnFingerprintOpticalAnimCtrl.getScreenTurnedOff();
        if (!screenTurnedOff && this.mStartTime != 0) {
            writeFpToUserDataCollection();
        }
        if (screenTurnedOff && this.mStartTime != 0 && this.mVisibility != 0) {
            writeFpToUserDataCollection();
        }
        if (screenTurnedOff && this.mVisibility == 0 && this.mStartTime == 0) {
            this.mStartTime = SystemClock.elapsedRealtime();
        }
    }

    private void writeFpToUserDataCollection() {
        long jElapsedRealtime = SystemClock.elapsedRealtime() - this.mStartTime;
        this.mStartTime = 0L;
        OnScreenFpStatistic.writeFpScreenOffShowTotalTime(this.mContext, jElapsedRealtime);
    }
}
