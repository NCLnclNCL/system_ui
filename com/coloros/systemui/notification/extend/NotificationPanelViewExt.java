package com.coloros.systemui.notification.extend;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.NotificationViewHierarchyManager;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.helper.KeyguardHelper;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationPanelViewExt {
    public static final float NOTIFICATION_CLOSE_BUTTON_GONE_FRACTION = 0.2f;
    public static final String TAG = "NotificationPanelViewEXT";
    private int mCloseButtonMarginTopRelative;
    private int mCloseButtonPaddingHorizontal;
    private int mCloseButtonPaddingVertical;
    private CharSequence mCloseText;
    private Context mContext;
    private boolean mLastButtonShowVisible;
    private Button mNotificationCloseBtn;
    private IObserverListener mFocusModeListener = new IObserverListener() { // from class: com.coloros.systemui.notification.extend.-$$Lambda$NotificationPanelViewExt$8AoVPkmOKwBAhfAlMGomigS2Txc
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$NotificationPanelViewExt(z);
        }
    };
    private View.OnClickListener mButtonClickListener = new View.OnClickListener() { // from class: com.coloros.systemui.notification.extend.NotificationPanelViewExt.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (NotificationPanelViewExt.this.mViewHierarchyManager != null) {
                NotificationPanelViewExt.this.updateAllNotificationsClose(true);
                NotificationPanelViewExt.this.mViewHierarchyManager.updateNotificationViews();
            }
        }
    };
    private NotificationViewHierarchyManager mViewHierarchyManager = (NotificationViewHierarchyManager) Dependency.get(NotificationViewHierarchyManager.class);
    private NotificationEntryManager mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
    private boolean mIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();

    public /* synthetic */ void lambda$new$0$NotificationPanelViewExt(boolean z) {
        onFocusModeChanged();
    }

    public NotificationPanelViewExt(Context context) {
        this.mContext = context;
        FocusModeSettingsObserver.getsInstance().addListener(this.mFocusModeListener);
    }

    public void setNotificationCloseButton(Button button) {
        this.mNotificationCloseBtn = button;
        if (this.mNotificationCloseBtn != null) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                initCloseButtonAttributeValue();
                this.mNotificationCloseBtn.setOnClickListener(this.mButtonClickListener);
            } else if (this.mNotificationCloseBtn.getVisibility() != 8) {
                this.mNotificationCloseBtn.setVisibility(8);
            }
        }
    }

    public void updateKeyguardNotificationState(boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle() && z != this.mLastButtonShowVisible) {
            this.mLastButtonShowVisible = z;
            if (this.mNotificationCloseBtn != null) {
                if ((!KeyguardHelper.isDefaultKeyguardInSettings(this.mContext)) && this.mLastButtonShowVisible && !this.mIsFocusMode) {
                    this.mNotificationCloseBtn.setVisibility(0);
                } else {
                    this.mNotificationCloseBtn.setVisibility(8);
                }
            }
        }
    }

    public void setNotificationCloseButtonAlpha(float f) {
        Button button = this.mNotificationCloseBtn;
        if (button == null || button.getAlpha() == f) {
            return;
        }
        this.mNotificationCloseBtn.setAlpha(f);
    }

    public void updateNotificationCloseButtonPosition(int i) {
        if (this.mNotificationCloseBtn == null || !ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        int i2 = i + this.mCloseButtonMarginTopRelative;
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mNotificationCloseBtn.getLayoutParams();
        if (i2 != marginLayoutParams.topMargin) {
            marginLayoutParams.topMargin = i2;
            this.mNotificationCloseBtn.setLayoutParams(marginLayoutParams);
            marginLayoutParams.rightMargin = this.mNotificationCloseBtn.getResources().getDimensionPixelOffset(R.dimen.notification_background_side_padding_max);
            marginLayoutParams.leftMargin = marginLayoutParams.rightMargin;
            this.mNotificationCloseBtn.setLayoutParams(marginLayoutParams);
        }
        if (!this.mCloseText.equals(this.mNotificationCloseBtn.getText())) {
            this.mNotificationCloseBtn.setText(this.mCloseText);
            this.mNotificationCloseBtn.setContentDescription(this.mCloseText);
        }
        if (this.mCloseButtonPaddingHorizontal == this.mNotificationCloseBtn.getPaddingStart() && this.mCloseButtonPaddingVertical == this.mNotificationCloseBtn.getPaddingTop()) {
            return;
        }
        Button button = this.mNotificationCloseBtn;
        int i3 = this.mCloseButtonPaddingHorizontal;
        int i4 = this.mCloseButtonPaddingVertical;
        button.setPaddingRelative(i3, i4, i3, i4);
    }

    public void initCloseButtonAttributeValue() {
        Button button = this.mNotificationCloseBtn;
        if (button != null) {
            Resources resources = button.getResources();
            this.mCloseButtonMarginTopRelative = resources.getDimensionPixelSize(R.dimen.notification_close_margin_top_relative);
            this.mCloseText = resources.getString(R.string.notification_close_text);
            this.mNotificationCloseBtn.setTextColor(resources.getColor(R.color.notification_close_btn_text_color, null));
            if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(this.mContext)) {
                this.mNotificationCloseBtn.setBackground(resources.getDrawable(R.drawable.notification_close_ripple_bg_compass, null));
            } else {
                this.mNotificationCloseBtn.setBackground(resources.getDrawable(R.drawable.notification_close_ripple_bg, null));
            }
            this.mCloseButtonPaddingHorizontal = resources.getDimensionPixelSize(R.dimen.notification_close_padding_horizontal);
            this.mCloseButtonPaddingVertical = resources.getDimensionPixelSize(R.dimen.notification_close_padding_vertical);
        }
    }

    public void updateAllNotificationsClose(boolean z) {
        NotificationEntryManager notificationEntryManager;
        ArrayList<NotificationEntry> activeNotifications;
        if (!ColorOSFeatureOption.isColorOSStyle() || (notificationEntryManager = this.mEntryManager) == null || (activeNotifications = notificationEntryManager.getNotificationData().getActiveNotifications()) == null) {
            return;
        }
        for (NotificationEntry notificationEntry : activeNotifications) {
            if (notificationEntry != null) {
                notificationEntry.setClose(z);
            }
        }
    }

    private void onFocusModeChanged() {
        this.mIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mIsFocusMode = " + this.mIsFocusMode);
    }
}
