package com.coloros.systemui.volume;

import android.content.Context;
import android.media.AudioSystem;
import android.util.Log;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.plugins.ColorVolumeDialogController;
import com.coloros.systemui.notification.smallApp.SmallApp;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class Events {
    public static final int DISMISS_MSG_REASON_TIMEOUT = 10;
    public static final int DISMISS_REASON_CONFIGURATION_CHANGED = 11;
    public static final int DISMISS_REASON_DONE_CLICKED = 6;
    public static final int DISMISS_REASON_OUTPUT_CHOOSER = 8;
    public static final int DISMISS_REASON_SCREEN_OFF = 4;
    public static final int DISMISS_REASON_SETTINGS_CLICKED = 5;
    public static final int DISMISS_REASON_TIMEOUT = 3;
    public static final int DISMISS_REASON_TOUCH_OUTSIDE = 1;
    public static final int DISMISS_REASON_UNKNOWN = 0;
    public static final int DISMISS_REASON_USB_OVERHEAD_ALARM_CHANGED = 9;
    public static final int DISMISS_REASON_VOLUME_CONTROLLER = 2;
    public static final int DISMISS_STREAM_GONE = 7;
    public static final int EVENT_ACTIVE_STREAM_CHANGED = 2;
    public static final int EVENT_COLLECTION_STARTED = 5;
    public static final int EVENT_COLLECTION_STOPPED = 6;
    public static final int EVENT_DISMISS_DIALOG = 1;
    public static final int EVENT_DISMISS_USB_OVERHEAT_ALARM = 20;
    public static final int EVENT_EXPAND = 3;
    public static final int EVENT_EXTERNAL_RINGER_MODE_CHANGED = 12;
    public static final int EVENT_ICON_CLICK = 7;
    public static final int EVENT_INTERNAL_RINGER_MODE_CHANGED = 11;
    public static final int EVENT_KEY = 4;
    public static final int EVENT_LEVEL_CHANGED = 10;
    public static final int EVENT_MUTE_CHANGED = 15;
    public static final int EVENT_ODI_CAPTIONS_CLICK = 21;
    public static final int EVENT_ODI_CAPTIONS_TOOLTIP_CLICK = 22;
    public static final int EVENT_RINGER_TOGGLE = 18;
    public static final int EVENT_SETTINGS_CLICK = 8;
    public static final int EVENT_SHOW_DIALOG = 0;
    public static final int EVENT_SHOW_USB_OVERHEAT_ALARM = 19;
    public static final int EVENT_SUPPRESSOR_CHANGED = 14;
    public static final int EVENT_TOUCH_LEVEL_CHANGED = 9;
    public static final int EVENT_TOUCH_LEVEL_DONE = 16;
    public static final int EVENT_ZEN_CONFIG_CHANGED = 17;
    public static final int EVENT_ZEN_MODE_CHANGED = 13;
    public static final int ICON_STATE_MUTE = 2;
    public static final int ICON_STATE_UNKNOWN = 0;
    public static final int ICON_STATE_UNMUTE = 1;
    public static final int ICON_STATE_VIBRATE = 3;
    public static final int SHOW_REASON_REMOTE_VOLUME_CHANGED = 2;
    public static final int SHOW_REASON_UNKNOWN = 0;
    public static final int SHOW_REASON_USB_OVERHEAD_ALARM_CHANGED = 3;
    public static final int SHOW_REASON_VOLUME_CHANGED = 1;
    public static Callback sCallback;
    private static final String TAG = Util.logTag(Events.class);
    private static final String[] EVENT_TAGS = {"show_dialog", "dismiss_dialog", "active_stream_changed", "expand", "key", "collection_started", "collection_stopped", "icon_click", "settings_click", "touch_level_changed", "level_changed", "internal_ringer_mode_changed", "external_ringer_mode_changed", "zen_mode_changed", "suppressor_changed", "mute_changed", "touch_level_done", "zen_mode_config_changed", "ringer_toggle", "show_usb_overheat_alarm", "dismiss_usb_overheat_alarm", "odi_captions_click", "odi_captions_tooltip_click"};
    public static final String[] DISMISS_REASONS = {"unknown", "touch_outside", "volume_controller", "timeout", "screen_off", "settings_clicked", "done_clicked", "a11y_stream_changed", "output_chooser", "usb_temperature_below_threshold", "msg_timeout", "configuration_changed"};
    public static final String[] SHOW_REASONS = {"unknown", "volume_changed", "remote_volume_changed", "usb_temperature_above_threshold"};

    public interface Callback {
        void writeEvent(long j, int i, Object[] objArr);

        void writeState(long j, ColorVolumeDialogController.State state);
    }

    private static String ringerModeToString(int i) {
        if (i == 0) {
            return "silent";
        }
        if (i != 1) {
            return i != 2 ? "unknown" : "normal";
        }
        return SmallApp.VIBRATE;
    }

    private static String zenModeToString(int i) {
        if (i == 0) {
            return "off";
        }
        if (i == 1) {
            return "important_interruptions";
        }
        if (i != 2) {
            return i != 3 ? "unknown" : "alarms";
        }
        return "no_interruptions";
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static void writeEvent(Context context, int i, Object... objArr) {
        MetricsLogger metricsLogger = new MetricsLogger();
        long jCurrentTimeMillis = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder("writeEvent ");
        sb.append(EVENT_TAGS[i]);
        if (objArr != null && objArr.length > 0) {
            sb.append(" ");
            int iIntValue = 0;
            switch (i) {
                case 0:
                    MetricsLogger.visible(context, 207);
                    MetricsLogger.histogram(context, "volume_from_keyguard", ((Boolean) objArr[1]).booleanValue() ? 1 : 0);
                    if (((Integer) objArr[0]).intValue() >= 0 && ((Integer) objArr[0]).intValue() < SHOW_REASONS.length) {
                        iIntValue = ((Integer) objArr[0]).intValue();
                    }
                    sb.append(SHOW_REASONS[iIntValue]);
                    sb.append(" keyguard=");
                    sb.append(objArr[1]);
                    break;
                case 1:
                    MetricsLogger.hidden(context, 207);
                    if (((Integer) objArr[0]).intValue() >= 0 && ((Integer) objArr[0]).intValue() < DISMISS_REASONS.length) {
                        iIntValue = ((Integer) objArr[0]).intValue();
                    }
                    sb.append(DISMISS_REASONS[iIntValue]);
                    break;
                case 2:
                    MetricsLogger.action(context, 210, ((Integer) objArr[0]).intValue());
                    sb.append(AudioSystem.streamToString(((Integer) objArr[0]).intValue()));
                    break;
                case 3:
                    MetricsLogger.visibility(context, 208, ((Boolean) objArr[0]).booleanValue());
                    sb.append(objArr[0]);
                    break;
                case 4:
                    MetricsLogger.action(context, 211, ((Integer) objArr[0]).intValue());
                    sb.append(AudioSystem.streamToString(((Integer) objArr[0]).intValue()));
                    sb.append(' ');
                    sb.append(objArr[1]);
                    break;
                case 5:
                case 6:
                case 17:
                default:
                    sb.append(Arrays.asList(objArr));
                    break;
                case 7:
                    MetricsLogger.action(context, 212, ((Integer) objArr[0]).intValue());
                    sb.append(AudioSystem.streamToString(((Integer) objArr[0]).intValue()));
                    sb.append(' ');
                    sb.append(iconStateToString(((Integer) objArr[1]).intValue()));
                    break;
                case 8:
                    metricsLogger.action(1386);
                    break;
                case 9:
                case 10:
                case 15:
                    sb.append(AudioSystem.streamToString(((Integer) objArr[0]).intValue()));
                    sb.append(' ');
                    sb.append(objArr[1]);
                    break;
                case 11:
                    sb.append(ringerModeToString(((Integer) objArr[0]).intValue()));
                    break;
                case 12:
                    MetricsLogger.action(context, 213, ((Integer) objArr[0]).intValue());
                    sb.append(ringerModeToString(((Integer) objArr[0]).intValue()));
                    break;
                case 13:
                    sb.append(zenModeToString(((Integer) objArr[0]).intValue()));
                    break;
                case 14:
                    sb.append(objArr[0]);
                    sb.append(' ');
                    sb.append(objArr[1]);
                    break;
                case 16:
                    MetricsLogger.action(context, 209, ((Integer) objArr[1]).intValue());
                    sb.append(AudioSystem.streamToString(((Integer) objArr[0]).intValue()));
                    sb.append(' ');
                    sb.append(objArr[1]);
                    break;
                case 18:
                    metricsLogger.action(1385, ((Integer) objArr[0]).intValue());
                    break;
                case 19:
                    MetricsLogger.visible(context, 1457);
                    MetricsLogger.histogram(context, "show_usb_overheat_alarm", ((Boolean) objArr[1]).booleanValue() ? 1 : 0);
                    if (((Integer) objArr[0]).intValue() >= 0 && ((Integer) objArr[0]).intValue() < SHOW_REASONS.length) {
                        iIntValue = ((Integer) objArr[0]).intValue();
                    }
                    sb.append(SHOW_REASONS[iIntValue]);
                    sb.append(" keyguard=");
                    sb.append(objArr[1]);
                    break;
                case 20:
                    MetricsLogger.hidden(context, 1457);
                    MetricsLogger.histogram(context, "dismiss_usb_overheat_alarm", ((Boolean) objArr[1]).booleanValue() ? 1 : 0);
                    if (((Integer) objArr[0]).intValue() >= 0 && ((Integer) objArr[0]).intValue() < DISMISS_REASONS.length) {
                        iIntValue = ((Integer) objArr[0]).intValue();
                    }
                    sb.append(DISMISS_REASONS[iIntValue]);
                    sb.append(" keyguard=");
                    sb.append(objArr[1]);
                    break;
            }
        }
        Log.i(TAG, sb.toString());
        Callback callback = sCallback;
        if (callback != null) {
            callback.writeEvent(jCurrentTimeMillis, i, objArr);
        }
    }

    public static void writeState(long j, ColorVolumeDialogController.State state) {
        Callback callback = sCallback;
        if (callback != null) {
            callback.writeState(j, state);
        }
    }

    private static String iconStateToString(int i) {
        if (i == 1) {
            return "unmute";
        }
        if (i == 2) {
            return "mute";
        }
        if (i == 3) {
            return SmallApp.VIBRATE;
        }
        return "unknown_state_" + i;
    }
}
