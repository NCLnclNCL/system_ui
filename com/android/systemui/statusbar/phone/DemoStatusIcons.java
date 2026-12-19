package com.android.systemui.statusbar.phone;

import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.UserHandle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.core.app.NotificationCompat;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.DemoMode;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.StatusBarIconView;
import com.android.systemui.statusbar.StatusBarMobileView;
import com.android.systemui.statusbar.StatusBarWifiView;
import com.android.systemui.statusbar.StatusIconDisplayable;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.notification.smallApp.SmallApp;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class DemoStatusIcons extends StatusIconContainer implements DemoMode, DarkIconDispatcher.DarkReceiver {
    private static final String TAG = "DemoStatusIcons";
    private int mColor;
    private boolean mDemoMode;
    private final int mIconSize;
    private final ArrayList<StatusBarMobileView> mMobileViews;
    private final LinearLayout mStatusIcons;
    private StatusBarWifiView mWifiView;

    public DemoStatusIcons(LinearLayout linearLayout, int i) {
        super(linearLayout.getContext());
        this.mMobileViews = new ArrayList<>();
        this.mStatusIcons = linearLayout;
        this.mIconSize = i;
        this.mColor = -1;
        if (linearLayout instanceof StatusIconContainer) {
            setShouldRestrictIcons(((StatusIconContainer) linearLayout).isRestrictingIcons());
        } else {
            setShouldRestrictIcons(false);
        }
        setLayoutParams(this.mStatusIcons.getLayoutParams());
        setPadding(this.mStatusIcons.getPaddingLeft(), this.mStatusIcons.getPaddingTop(), this.mStatusIcons.getPaddingRight(), this.mStatusIcons.getPaddingBottom());
        setOrientation(this.mStatusIcons.getOrientation());
        setGravity(16);
        ViewGroup viewGroup = (ViewGroup) this.mStatusIcons.getParent();
        viewGroup.addView(this, viewGroup.indexOfChild(this.mStatusIcons));
    }

    public void remove() {
        this.mMobileViews.clear();
        ((ViewGroup) getParent()).removeView(this);
    }

    public void setColor(int i) {
        this.mColor = i;
        updateColors();
    }

    private void updateColors() {
        for (int i = 0; i < getChildCount(); i++) {
            StatusIconDisplayable statusIconDisplayable = (StatusIconDisplayable) getChildAt(i);
            statusIconDisplayable.setStaticDrawableColor(this.mColor);
            statusIconDisplayable.setDecorColor(this.mColor);
        }
    }

    @Override // com.android.systemui.DemoMode
    public void dispatchDemoCommand(String str, Bundle bundle) {
        int i;
        if (!this.mDemoMode && str.equals(DemoMode.COMMAND_ENTER)) {
            this.mDemoMode = true;
            this.mStatusIcons.setVisibility(8);
            setVisibility(0);
            return;
        }
        if (this.mDemoMode && str.equals(DemoMode.COMMAND_EXIT)) {
            this.mDemoMode = false;
            this.mStatusIcons.setVisibility(0);
            setVisibility(8);
            return;
        }
        if (this.mDemoMode && str.equals("status")) {
            String string = bundle.getString("volume");
            if (string != null) {
                boolean zIsRealme = RealmeFeatureOption.isRealme();
                if (string.equals(SmallApp.VIBRATE)) {
                    i = zIsRealme ? R.drawable.realme_stat_sys_ringer_vibrate : R.drawable.stat_sys_ringer_vibrate;
                } else {
                    i = 0;
                }
                updateSlot("volume", null, i);
            }
            String string2 = bundle.getString("zen");
            if (string2 != null) {
                updateSlot("zen", null, string2.equals("dnd") ? R.drawable.stat_sys_dnd : 0);
            }
            String string3 = bundle.getString("bluetooth");
            if (string3 != null) {
                updateSlot("bluetooth", null, string3.equals("connected") ? R.drawable.stat_sys_data_bluetooth_connected : 0);
            }
            String string4 = bundle.getString("location");
            if (string4 != null) {
                updateSlot("location", null, string4.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? R.drawable.stat_sys_location : 0);
            }
            String string5 = bundle.getString(NotificationCompat.CATEGORY_ALARM);
            if (string5 != null) {
                updateSlot("alarm_clock", null, string5.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? R.drawable.stat_sys_alarm : 0);
            }
            String string6 = bundle.getString("tty");
            if (string6 != null) {
                updateSlot("tty", null, string6.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? R.drawable.stat_sys_tty_mode : 0);
            }
            String string7 = bundle.getString("mute");
            if (string7 != null) {
                updateSlot("mute", null, string7.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? android.R.drawable.stat_notify_call_mute : 0);
            }
            String string8 = bundle.getString("speakerphone");
            if (string8 != null) {
                updateSlot("speakerphone", null, string8.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? android.R.drawable.stat_sys_speakerphone : 0);
            }
            String string9 = bundle.getString(AutoTileManager.CAST);
            if (string9 != null) {
                updateSlot(AutoTileManager.CAST, null, string9.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? R.drawable.stat_sys_cast : 0);
            }
            String string10 = bundle.getString(AutoTileManager.HOTSPOT);
            if (string10 != null) {
                updateSlot(AutoTileManager.HOTSPOT, null, string10.equals(TestModeReceiver.EXTRA_TEST_MODE_SHOW) ? R.drawable.stat_sys_hotspot : 0);
            }
        }
    }

    private void updateSlot(String str, String str2, int i) {
        if (this.mDemoMode) {
            if (str2 == null) {
                str2 = this.mContext.getPackageName();
            }
            String str3 = str2;
            int i2 = 0;
            while (true) {
                if (i2 >= getChildCount()) {
                    i2 = -1;
                    break;
                }
                View childAt = getChildAt(i2);
                if (childAt instanceof StatusBarIconView) {
                    StatusBarIconView statusBarIconView = (StatusBarIconView) childAt;
                    if (str.equals(statusBarIconView.getTag())) {
                        if (i == 0) {
                            break;
                        }
                        StatusBarIcon statusBarIcon = statusBarIconView.getStatusBarIcon();
                        statusBarIcon.visible = true;
                        statusBarIcon.icon = Icon.createWithResource(statusBarIcon.icon.getResPackage(), i);
                        statusBarIconView.set(statusBarIcon);
                        statusBarIconView.updateDrawable();
                        return;
                    }
                }
                i2++;
            }
            if (i == 0) {
                if (i2 != -1) {
                    removeViewAt(i2);
                    return;
                }
                return;
            }
            StatusBarIcon statusBarIcon2 = new StatusBarIcon(str3, UserHandle.SYSTEM, i, 0, 0, "Demo");
            statusBarIcon2.visible = true;
            StatusBarIconView statusBarIconView2 = new StatusBarIconView(getContext(), str, null, false);
            statusBarIconView2.setTag(str);
            statusBarIconView2.set(statusBarIcon2);
            statusBarIconView2.setStaticDrawableColor(this.mColor);
            statusBarIconView2.setDecorColor(this.mColor);
            addView(statusBarIconView2, 0, createLayoutParams());
        }
    }

    public void addDemoWifiView(StatusBarSignalPolicy.WifiIconState wifiIconState) {
        Log.d(TAG, "addDemoWifiView: ");
        StatusBarWifiView statusBarWifiViewFromContext = StatusBarWifiView.fromContext(this.mContext, wifiIconState.slot);
        int childCount = getChildCount();
        for (int i = 0; i < getChildCount(); i++) {
            if (getChildAt(i) instanceof StatusBarMobileView) {
                childCount = i;
                break;
            }
        }
        this.mWifiView = statusBarWifiViewFromContext;
        this.mWifiView.applyWifiState(wifiIconState);
        this.mWifiView.setStaticDrawableColor(this.mColor);
        addView(statusBarWifiViewFromContext, childCount, createLayoutParams());
    }

    public void updateWifiState(StatusBarSignalPolicy.WifiIconState wifiIconState) {
        Log.d(TAG, "updateWifiState: ");
        StatusBarWifiView statusBarWifiView = this.mWifiView;
        if (statusBarWifiView == null) {
            addDemoWifiView(wifiIconState);
        } else {
            statusBarWifiView.applyWifiState(wifiIconState);
        }
    }

    public void addMobileView(StatusBarSignalPolicy.MobileIconState mobileIconState) {
        Log.d(TAG, "addMobileView: ");
        StatusBarMobileView statusBarMobileViewFromContext = StatusBarMobileView.fromContext(this.mContext, mobileIconState.slot);
        statusBarMobileViewFromContext.applyMobileState(mobileIconState);
        statusBarMobileViewFromContext.setStaticDrawableColor(this.mColor);
        this.mMobileViews.add(statusBarMobileViewFromContext);
        addView(statusBarMobileViewFromContext, getChildCount(), createLayoutParams());
    }

    public void updateMobileState(StatusBarSignalPolicy.MobileIconState mobileIconState) {
        Log.d(TAG, "updateMobileState: ");
        for (int i = 0; i < this.mMobileViews.size(); i++) {
            StatusBarMobileView statusBarMobileView = this.mMobileViews.get(i);
            if (statusBarMobileView.getState().subId == mobileIconState.subId) {
                statusBarMobileView.applyMobileState(mobileIconState);
                return;
            }
        }
        addMobileView(mobileIconState);
    }

    public void onRemoveIcon(StatusIconDisplayable statusIconDisplayable) {
        if (statusIconDisplayable.getSlot().equals("wifi")) {
            removeView(this.mWifiView);
            this.mWifiView = null;
            return;
        }
        StatusBarMobileView statusBarMobileViewMatchingMobileView = matchingMobileView(statusIconDisplayable);
        if (statusBarMobileViewMatchingMobileView != null) {
            removeView(statusBarMobileViewMatchingMobileView);
            this.mMobileViews.remove(statusBarMobileViewMatchingMobileView);
        }
    }

    private StatusBarMobileView matchingMobileView(StatusIconDisplayable statusIconDisplayable) {
        if (!(statusIconDisplayable instanceof StatusBarMobileView)) {
            return null;
        }
        StatusBarMobileView statusBarMobileView = (StatusBarMobileView) statusIconDisplayable;
        for (StatusBarMobileView statusBarMobileView2 : this.mMobileViews) {
            if (statusBarMobileView2.getState().subId == statusBarMobileView.getState().subId) {
                return statusBarMobileView2;
            }
        }
        return null;
    }

    private LinearLayout.LayoutParams createLayoutParams() {
        return new LinearLayout.LayoutParams(-2, this.mIconSize);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        setColor(DarkIconDispatcher.getTint(rect, this.mStatusIcons, i));
        StatusBarWifiView statusBarWifiView = this.mWifiView;
        if (statusBarWifiView != null) {
            statusBarWifiView.onDarkChanged(rect, f, i);
        }
        Iterator<StatusBarMobileView> it = this.mMobileViews.iterator();
        while (it.hasNext()) {
            it.next().onDarkChanged(rect, f, i);
        }
    }
}
