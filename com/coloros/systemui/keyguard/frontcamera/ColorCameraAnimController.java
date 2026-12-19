package com.coloros.systemui.keyguard.frontcamera;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.frontcamera.view.BoldFrontCameraAnimView;
import com.coloros.systemui.keyguard.frontcamera.view.ColorBaseFrontCameraAnimView;
import com.coloros.systemui.keyguard.frontcamera.view.ColorCameraDoublePinholeAnimView;
import com.coloros.systemui.keyguard.frontcamera.view.ColorCameraMotorUpAnimView;
import com.coloros.systemui.keyguard.frontcamera.view.ColorCameraPinholeAnimView;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCameraAnimController {
    public static final String ACTION_MOTOR_UPING = "oppo.intent.action.MOTOR_UPING";
    public static final String ACTION_START_PINHOLE_ANIM = "oppo.intent.action.start.PINHOLE";
    public static final String ACTION_STOP_PINHOLE_ANIM = "oppo.intent.action.stop.PINHOLE";
    public static final String NEW_ACTION_FRONT_CAMERA = "oppo.intent.action.frontcamera";
    private static final String TAG = "ColorCameraAnimController";
    private static volatile ColorCameraAnimController sInstance;
    private Context mContext;
    private Handler mMainHandler = new Handler(Looper.getMainLooper());
    private Runnable mShowRunnable;
    private WeakReference<ColorBaseFrontCameraAnimView> mWeakAnimView;

    public static ColorCameraAnimController getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ColorCameraAnimController.class) {
                if (sInstance == null) {
                    sInstance = new ColorCameraAnimController(context);
                }
            }
        }
        return sInstance;
    }

    private ColorCameraAnimController(Context context) {
        this.mContext = context;
    }

    public static boolean isSupportFrontCameraAnim() {
        return (KeyguardFeatureOption.isSupportMotorHardWare() && !KeyguardFeatureOption.isNotUsedCameraMotorUpAnim()) || KeyguardFeatureOption.isSupportPinholeFrontCamera() || KeyguardFeatureOption.isSupportDoublePinholeFrontCamera();
    }

    public static String getStartAnimAction() {
        if (KeyguardFeatureOption.isSupportMotorHardWare()) {
            return ACTION_MOTOR_UPING;
        }
        return (KeyguardFeatureOption.isSupportPinholeFrontCamera() || KeyguardFeatureOption.isSupportDoublePinholeFrontCamera()) ? ACTION_START_PINHOLE_ANIM : "";
    }

    public static String getStopAnimAction() {
        return (KeyguardFeatureOption.isSupportPinholeFrontCamera() || KeyguardFeatureOption.isSupportDoublePinholeFrontCamera()) ? ACTION_STOP_PINHOLE_ANIM : "";
    }

    public static String getNewAnimAction() {
        return (KeyguardFeatureOption.isSupportPinholeFrontCamera() || KeyguardFeatureOption.isSupportDoublePinholeFrontCamera()) ? NEW_ACTION_FRONT_CAMERA : "";
    }

    public static boolean isBoldAnimation(String str) {
        return !SystemMediaRouteProvider.PACKAGE_NAME.equals(str);
    }

    private ColorBaseFrontCameraAnimView getFrontCameraAnimView(String str) {
        if (KeyguardFeatureOption.isSupportMotorHardWare()) {
            return new ColorCameraMotorUpAnimView(this.mContext);
        }
        if (KeyguardFeatureOption.isSupportPinholeFrontCamera()) {
            if (KeyguardFeatureOption.isBoldPinholeFrontCamera() && isBoldAnimation(str)) {
                Context context = this.mContext;
                return new BoldFrontCameraAnimView(context, new ColorCameraPinholeAnimView(context, false));
            }
            return new ColorCameraPinholeAnimView(this.mContext);
        }
        if (!KeyguardFeatureOption.isSupportDoublePinholeFrontCamera()) {
            return null;
        }
        if (KeyguardFeatureOption.isBoldPinholeFrontCamera() && isBoldAnimation(str)) {
            Context context2 = this.mContext;
            return new BoldFrontCameraAnimView(context2, new ColorCameraDoublePinholeAnimView(context2, false));
        }
        return new ColorCameraDoublePinholeAnimView(this.mContext);
    }

    public void showFrontCameraAnim(String str) {
        ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView;
        if (isSupportFrontCameraAnim()) {
            AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
            if (aonHelper != null && aonHelper.isCameraOpening()) {
                KgdLogUtil.normal(TAG, "aon camera is opening return");
                return;
            }
            if (!KeyguardFaceUnlockHelper.getInstance(this.mContext).canShowFrontCameraAnim()) {
                KgdLogUtil.normal(TAG, "combine unlock in screen off, not showing");
                return;
            }
            KgdLogUtil.normal(TAG, "showFrontCameraAnim");
            WeakReference<ColorBaseFrontCameraAnimView> weakReference = this.mWeakAnimView;
            if (weakReference != null && (colorBaseFrontCameraAnimView = weakReference.get()) != null) {
                KgdLogUtil.normal(TAG, "showFrontCameraAnim, anim already running");
                if (KeyguardFeatureOption.isSupportMotorHardWare()) {
                    return;
                } else {
                    colorBaseFrontCameraAnimView.stopAnimation(true);
                }
            }
            final ColorBaseFrontCameraAnimView frontCameraAnimView = getFrontCameraAnimView(str);
            if (frontCameraAnimView != null) {
                this.mMainHandler.removeCallbacks(this.mShowRunnable);
                frontCameraAnimView.initView(this.mContext);
                this.mWeakAnimView = new WeakReference<>(frontCameraAnimView);
                this.mShowRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.frontcamera.-$$Lambda$ColorCameraAnimController$xI2PyuKh7M22FF1KI3rXYXZfH7I
                    @Override // java.lang.Runnable
                    public final void run() {
                        frontCameraAnimView.addToWindow();
                    }
                };
                this.mMainHandler.post(this.mShowRunnable);
            }
        }
    }

    public void cancelFrontCameraAnim() {
        ColorBaseFrontCameraAnimView colorBaseFrontCameraAnimView;
        if (isSupportFrontCameraAnim()) {
            KgdLogUtil.normal(TAG, "cancelFrontCameraAnim");
            this.mMainHandler.removeCallbacks(this.mShowRunnable);
            WeakReference<ColorBaseFrontCameraAnimView> weakReference = this.mWeakAnimView;
            if (weakReference == null || (colorBaseFrontCameraAnimView = weakReference.get()) == null || !colorBaseFrontCameraAnimView.isAttachedToWindow()) {
                return;
            }
            colorBaseFrontCameraAnimView.cancelAnimation();
            KgdLogUtil.normal(TAG, "cancelFrontCameraAnim, view stop animation");
        }
    }
}
