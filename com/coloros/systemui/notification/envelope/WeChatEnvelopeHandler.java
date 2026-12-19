package com.coloros.systemui.notification.envelope;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.UserHandle;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.helper.ColorNotificationChannels;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.oppo.statistics.util.TimeInfoUtil;

/* JADX INFO: loaded from: classes2.dex */
public class WeChatEnvelopeHandler extends EnvelopeHandler {
    public WeChatEnvelopeHandler(EnvelopeHandler.CallBack callBack) {
        this.mCallBack = callBack;
    }

    @Override // com.coloros.systemui.notification.envelope.EnvelopeHandler
    protected void sendEnvelopeNotification(Context context, int i, int i2, Notification notification, int i3, String str, boolean z, boolean z2) {
        String strAddCountToText;
        Bundle bundle = new Bundle();
        Resources resources = context.getResources();
        String packageName = context.getPackageName();
        bundle.putString("android.substName", context.getString(R.string.oppo_envelope_assit_name));
        bundle.putString(EnvelopeHelper.NOTIFICATION_SOURCE, EnvelopeHelper.SOURCE_FROM_WECHAT);
        bundle.putString(WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_USER_FIELD), str);
        bundle.putInt(EnvelopeHelper.ENVELOPE_RELATED_UID, i3);
        CharSequence charSequence = notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE);
        String string = notification.extras.getCharSequence(NotificationCompat.EXTRA_TEXT).toString();
        Uri uri = Uri.parse("android.resource://" + context.getPackageName() + "/" + R.raw.envelope_notification);
        if (isWechatEncrypted(string)) {
            charSequence = null;
            strAddCountToText = context.getString(R.string.wechat_envelope_hidden_text);
        } else {
            strAddCountToText = addCountToText(i2, string, z);
        }
        NotificationManager.from(context).notifyAsUser(WeChatEnvelopeHandler.class.getName(), i, new Notification.Builder(context, ColorNotificationChannels.ENVELOPE_CHANNEL).setSmallIcon(resources.getIdentifier("envelope_notification_icon", "drawable", packageName)).setContentTitle(charSequence).setContentText(strAddCountToText).setContentIntent(notification.contentIntent).setAutoCancel(true).setExtras(bundle).setWhen(notification.when).setShowWhen(true).setGroup(String.valueOf(i)).setVisibility(0).setTimeoutAfter(TimeInfoUtil.MILLISECOND_OF_A_DAY).setSound(uri).build(), UserHandle.CURRENT);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "Envelope", "Envelope--sendEnvelopeNotification: title:" + ((Object) charSequence) + ",content:" + strAddCountToText);
    }

    private String addCountToText(int i, String str, boolean z) {
        String envelopeInfo = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_USER_NAME_TAG_LAST);
        String envelopeInfo2 = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_CONTENT_TAG);
        if (z) {
            String strExtractUserName = extractUserName(str);
            String strExtractContent = extractContent(str);
            if (i == 1) {
                return strExtractUserName + envelopeInfo + strExtractContent;
            }
            return (NavigationBarInflaterView.SIZE_MOD_START + String.valueOf(i) + NavigationBarInflaterView.SIZE_MOD_END) + strExtractUserName + envelopeInfo + strExtractContent;
        }
        int iIndexOf = str.indexOf(envelopeInfo);
        if (iIndexOf == 0 || iIndexOf == -1) {
            return str;
        }
        String strExtractContent2 = extractContent(str);
        if (i != 1) {
            envelopeInfo2 = NavigationBarInflaterView.SIZE_MOD_START + String.valueOf(i) + NavigationBarInflaterView.SIZE_MOD_END + envelopeInfo2;
        }
        return envelopeInfo2 + strExtractContent2;
    }

    public static String extractUserName(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String envelopeInfo = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_USER_NAME_TAG_FIRST);
        String envelopeInfo2 = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_USER_NAME_TAG_LAST);
        int iIndexOf = str.indexOf(envelopeInfo);
        int iIndexOf2 = str.indexOf(envelopeInfo2);
        if (iIndexOf == -1 && iIndexOf2 == -1) {
            return str;
        }
        if (iIndexOf > iIndexOf2) {
            iIndexOf = -1;
        }
        if (iIndexOf != -1) {
            return str.substring(iIndexOf + envelopeInfo.length(), iIndexOf2);
        }
        return iIndexOf2 != -1 ? str.substring(0, iIndexOf2) : str;
    }

    public static String extractContent(String str) {
        String envelopeInfo;
        int iIndexOf;
        return (str == null || str.isEmpty() || (iIndexOf = str.indexOf((envelopeInfo = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_CONTENT_TAG)))) == -1) ? str : str.substring(iIndexOf + envelopeInfo.length());
    }

    public static boolean isWechatEncrypted(String str) {
        return (str == null || str.isEmpty() || str.indexOf(WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_CONTENT_TAG)) != -1) ? false : true;
    }
}
