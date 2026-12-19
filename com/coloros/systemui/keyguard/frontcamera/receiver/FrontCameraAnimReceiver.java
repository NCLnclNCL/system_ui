package com.coloros.systemui.keyguard.frontcamera.receiver;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.receiver.AbstractReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.keyguard.frontcamera.ColorCameraAnimController;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class FrontCameraAnimReceiver extends AbstractReceiver {
    private static final String PACKAGE_ATTENTION = "com.oppo.attention";
    private static volatile FrontCameraAnimReceiver sInstance;

    public static FrontCameraAnimReceiver getInstance() {
        if (sInstance == null) {
            synchronized (FrontCameraAnimReceiver.class) {
                if (sInstance == null) {
                    sInstance = new FrontCameraAnimReceiver();
                }
            }
        }
        return sInstance;
    }

    private FrontCameraAnimReceiver() {
        if (ColorCameraAnimController.isSupportFrontCameraAnim()) {
            addListener(new IReceiverListener() { // from class: com.coloros.systemui.keyguard.frontcamera.receiver.-$$Lambda$FrontCameraAnimReceiver$-m_o_g3O2pZl2AwW49iaNYcEm2k
                @Override // com.coloros.systemui.common.receiver.IReceiverListener
                public final void onReceive(Context context, Intent intent) {
                    this.f$0.lambda$new$0$FrontCameraAnimReceiver(context, intent);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: showOrCancelFrontCameraAnim, reason: merged with bridge method [inline-methods] */
    public void lambda$new$0$FrontCameraAnimReceiver(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        if (KeyguardFeatureOption.isBoldPinholeFrontCamera()) {
            if (intent.getAction().equals(ColorCameraAnimController.NEW_ACTION_FRONT_CAMERA)) {
                String str = (String) intent.getExtra("packageName");
                String str2 = (String) intent.getExtra("cameraState");
                KgdLogUtil.normal("FrontCameraAnimReceiver", "packageName=" + str + ", cameraState=" + str2);
                if (PACKAGE_ATTENTION.equals(str)) {
                    return;
                }
                if ("openCamera".equals(str2)) {
                    ColorCameraAnimController.getInstance(context).showFrontCameraAnim(str);
                    return;
                } else {
                    if (ColorCameraAnimController.isBoldAnimation(str)) {
                        ColorCameraAnimController.getInstance(context).cancelFrontCameraAnim();
                        return;
                    }
                    return;
                }
            }
            return;
        }
        String action = intent.getAction();
        byte b = -1;
        int iHashCode = action.hashCode();
        if (iHashCode != -1819902155) {
            if (iHashCode != -1710966979) {
                if (iHashCode == 1918973673 && action.equals(ColorCameraAnimController.ACTION_MOTOR_UPING)) {
                    b = 0;
                }
            } else if (action.equals(ColorCameraAnimController.ACTION_STOP_PINHOLE_ANIM)) {
                b = 2;
            }
        } else if (action.equals(ColorCameraAnimController.ACTION_START_PINHOLE_ANIM)) {
            b = 1;
        }
        if (b == 0 || b == 1) {
            ColorCameraAnimController.getInstance(context).showFrontCameraAnim("");
        } else {
            if (b != 2) {
                return;
            }
            ColorCameraAnimController.getInstance(context).cancelFrontCameraAnim();
        }
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        if (!ColorCameraAnimController.isSupportFrontCameraAnim()) {
            return null;
        }
        String startAnimAction = ColorCameraAnimController.getStartAnimAction();
        String stopAnimAction = ColorCameraAnimController.getStopAnimAction();
        String newAnimAction = ColorCameraAnimController.getNewAnimAction();
        if (TextUtils.isEmpty(startAnimAction)) {
            return null;
        }
        if (!TextUtils.isEmpty(newAnimAction)) {
            return new String[]{startAnimAction, stopAnimAction, newAnimAction};
        }
        if (!TextUtils.isEmpty(stopAnimAction)) {
            return new String[]{startAnimAction, stopAnimAction};
        }
        return new String[]{startAnimAction};
    }
}
