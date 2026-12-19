package com.coloros.systemui.notification.envelope;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.os.PowerManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.PrivacyHelper;
import com.coloros.systemui.notification.helper.SmartDriverHelper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class EnvelopeHandler {
    protected static final String TAG = "Envelope";
    CallBack mCallBack;

    public interface CallBack {
        void onKeyguardStatus(Notification notification);

        void onScreenOff(Notification notification);

        void onShowHeadUpView(Notification notification, int i, int i2, boolean z, boolean z2);
    }

    protected abstract void sendEnvelopeNotification(Context context, int i, int i2, Notification notification, int i3, String str, boolean z, boolean z2);

    public EnvelopeHandler() {
        this(null);
    }

    public EnvelopeHandler(CallBack callBack) {
        this.mCallBack = callBack;
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0047  */
    /* JADX WARN: Code duplicated, block: B:13:0x004f  */
    /* JADX WARN: Code duplicated, block: B:16:0x0055  */
    /* JADX WARN: Code duplicated, block: B:23:? A[RETURN, SYNTHETIC] */
    public void handleEnvelopeNotification(Context context, int i, int i2, Notification notification, int i3, int i4, String str, int i5, boolean z) {
        boolean z2;
        boolean zNeedEncrypted;
        PrivacyHelper privacyHelper = (PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class);
        if (i3 == 1) {
            zNeedEncrypted = privacyHelper.needEncrypted(AodConstants.PACKAGE_NAME_MM, UserHandle.getUserId(i4));
        } else {
            if (i3 == 2) {
                zNeedEncrypted = privacyHelper.needEncrypted(AodConstants.PACKAGE_NAME_QQ, UserHandle.getUserId(i4));
            } else {
                z2 = false;
            }
            sendEnvelopeNotification(context, i, i2, notification, i4, str, z, z2);
            if (i5 == 1) {
                openNotification(context, notification);
            }
            if (this.mCallBack != null) {
                if (i5 == 1 || SystemProperties.getBoolean("debug.gamemode.value", false) || ((SmartDriverHelper) NotificationCenterManager.getInstance().getHelper(SmartDriverHelper.class)).getSmartDriverBannerBlocked(AodConstants.PACKAGE_NAME_MM)) {
                    this.mCallBack.onShowHeadUpView(notification, i3, i4, z, z2);
                }
                return;
            }
        }
        z2 = zNeedEncrypted;
        sendEnvelopeNotification(context, i, i2, notification, i4, str, z, z2);
        if (i5 == 1) {
            openNotification(context, notification);
        }
        if (this.mCallBack != null) {
            if (i5 == 1) {
            }
            this.mCallBack.onShowHeadUpView(notification, i3, i4, z, z2);
        }
    }

    public void openNotification(Context context, Notification notification) {
        if (((SmartDriverHelper) NotificationCenterManager.getInstance().getHelper(SmartDriverHelper.class)).getSmartDriverBannerBlocked(AodConstants.PACKAGE_NAME_MM)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open envelope because driver mode");
            EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 0, "driver_mode");
            return;
        }
        if (SystemProperties.getBoolean("debug.gamemode.value", false)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open envelope because game mode");
            EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 0, "game_mode");
            return;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--enqueueEnvelopeNotification:close envelope feature because current state is children mode");
            EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 0, "children_mode");
            return;
        }
        PowerManager powerManager = (PowerManager) context.getSystemService("power");
        KeyguardManager keyguardManager = (KeyguardManager) context.getSystemService("keyguard");
        if (powerManager.isInteractive()) {
            if (!keyguardManager.inKeyguardRestrictedInputMode() && notification != null) {
                try {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--openNotification: auto open envelope notification");
                    notification.contentIntent.send();
                    EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 1, null);
                    return;
                } catch (PendingIntent.CanceledException unused) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open notification");
                    return;
                }
            }
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open envelope because keyguard_show");
            EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 0, "keyguard_show");
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--Can't open envelope because power off");
        EnvelopeStatisticUtil.collectEnvelopeAutoOpen(context, 0, "power_off");
    }
}
