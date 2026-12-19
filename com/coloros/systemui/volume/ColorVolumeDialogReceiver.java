package com.coloros.systemui.volume;

import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.coloros.systemui.common.receiver.AbstractReceiver;
import com.coloros.systemui.notification.usb.UsbService;

/* JADX INFO: loaded from: classes2.dex */
public class ColorVolumeDialogReceiver extends AbstractReceiver {
    private static final String ACTION_VOLUME_BOOST = "oppo.media.volume_boost";

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.VOLUME_CHANGED_ACTION, "android.media.STREAM_DEVICES_CHANGED_ACTION", "android.media.RINGER_MODE_CHANGED", "android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION", "android.media.STREAM_MUTE_CHANGED_ACTION", "android.os.action.ACTION_EFFECTS_SUPPRESSOR_CHANGED", UsbService.ACTION_CONFIGURATION_CHANGED, "android.intent.action.SCREEN_OFF", ACTION_VOLUME_BOOST, "android.intent.action.HEADSET_PLUG", "oppo.intent.action.SKIN_CHANGED", "android.intent.action.USER_SWITCHED"};
    }
}
