package com.android.systemui.statusbar;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.UserHandle;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.DisplayCutout;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.util.ContrastColorUtil;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.notification.NotificationUtils;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.HeadsUpStatusBarViewBase;
import com.coloros.systemui.notification.usb.Utils;
import java.util.List;
import oppo.util.OppoMultiLauncherUtil;

/* JADX INFO: loaded from: classes2.dex */
public class HeadsUpStatusBarView extends HeadsUpStatusBarViewBase {
    private static final String ALPHA = "alpha";
    private static final String FIRST_LAYOUT = "first_layout";
    private static final float FONT_SCALE_LARGE = 1.33f;
    private static final String HEADS_UP_STATUS_BAR_VIEW_SUPER_PARCELABLE = "heads_up_status_bar_view_super_parcelable";
    private static final String PUBLIC_MODE = "public_mode";
    public static final String TAG = "HeadsUpStatusBarView";
    private static final String VISIBILITY = "visibility";
    private float defaultTextSize;
    private int mAbsoluteStartPadding;
    private ContrastColorUtil mContrastColorUtil;
    private List<Rect> mCutOutBounds;
    private int mCutOutInset;
    private Point mDisplaySize;
    private Drawable mDrawable;
    private int mEndMargin;
    private boolean mFirstLayout;
    private Rect mIconDrawingRect;
    private View mIconPlaceholder;
    private Rect mLayoutedIconRect;
    private int mMaxWidth;
    private Runnable mOnDrawingRectChangedListener;
    private boolean mPublicMode;
    private View mRootView;
    private NotificationEntry mShowingEntry;
    private int mSysWinInset;
    private TextView mTextView;
    private int mTint;
    private int[] mTmpPosition;

    public HeadsUpStatusBarView(Context context) {
        this(context, null);
    }

    public HeadsUpStatusBarView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public HeadsUpStatusBarView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public HeadsUpStatusBarView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mLayoutedIconRect = new Rect();
        this.mTmpPosition = new int[2];
        this.mFirstLayout = true;
        this.mIconDrawingRect = new Rect();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mContrastColorUtil = ContrastColorUtil.getInstance(context);
        }
        Resources resources = getResources();
        this.mAbsoluteStartPadding = resources.getDimensionPixelSize(R.dimen.notification_side_paddings) + resources.getDimensionPixelSize(ResourceUtil.android_dimen_notification_content_margin_start);
        this.mEndMargin = resources.getDimensionPixelSize(ResourceUtil.android_dimen_notification_content_margin_end);
        this.defaultTextSize = resources.getDimensionPixelSize(R.dimen.notification_heads_up_subtext_size);
        setPaddingRelative(this.mAbsoluteStartPadding, 0, this.mEndMargin, 0);
        updateMaxWidth();
    }

    private void updateMaxWidth() {
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.qs_panel_width);
        if (dimensionPixelSize != this.mMaxWidth) {
            this.mMaxWidth = dimensionPixelSize;
            requestLayout();
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        if (this.mMaxWidth > 0) {
            i = View.MeasureSpec.makeMeasureSpec(Math.min(View.MeasureSpec.getSize(i), this.mMaxWidth), View.MeasureSpec.getMode(i));
        }
        super.onMeasure(i, i2);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateMaxWidth();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.defaultTextSize = getResources().getDimensionPixelSize(R.dimen.notification_heads_up_subtext_size);
        }
    }

    @Override // android.view.View
    public Bundle onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(HEADS_UP_STATUS_BAR_VIEW_SUPER_PARCELABLE, super.onSaveInstanceState());
        bundle.putBoolean(FIRST_LAYOUT, this.mFirstLayout);
        bundle.putBoolean(PUBLIC_MODE, this.mPublicMode);
        bundle.putInt(VISIBILITY, getVisibility());
        bundle.putFloat(ALPHA, getAlpha());
        return bundle;
    }

    @Override // android.view.View
    public void onRestoreInstanceState(Parcelable parcelable) {
        if (parcelable == null || !(parcelable instanceof Bundle)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        Bundle bundle = (Bundle) parcelable;
        super.onRestoreInstanceState(bundle.getParcelable(HEADS_UP_STATUS_BAR_VIEW_SUPER_PARCELABLE));
        this.mFirstLayout = bundle.getBoolean(FIRST_LAYOUT, true);
        this.mPublicMode = bundle.getBoolean(PUBLIC_MODE, false);
        if (bundle.containsKey(VISIBILITY)) {
            setVisibility(bundle.getInt(VISIBILITY));
        }
        if (bundle.containsKey(ALPHA)) {
            setAlpha(bundle.getFloat(ALPHA));
        }
    }

    @VisibleForTesting
    public HeadsUpStatusBarView(Context context, View view, TextView textView) {
        this(context);
        this.mIconPlaceholder = view;
        this.mTextView = textView;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mIconPlaceholder = findViewById(R.id.icon_placeholder);
        this.mTextView = (TextView) findViewById(R.id.text);
    }

    public void setEntry(NotificationEntry notificationEntry) {
        String string;
        if (notificationEntry != null) {
            this.mShowingEntry = notificationEntry;
            StatusBarNotification statusBarNotification = notificationEntry.notification;
            String str = "";
            if (statusBarNotification != null) {
                int uid = statusBarNotification.getUid();
                String packageName = statusBarNotification.getPackageName();
                if (UserHandle.getUserId(uid) == 999) {
                    string = OppoMultiLauncherUtil.getInstance().getAliasByPackage(packageName);
                } else {
                    string = TextUtils.isEmpty(notificationEntry.headsUpStatusBarText) ? "" : notificationEntry.headsUpStatusBarText.toString();
                }
                if (!this.mPublicMode) {
                    str = string;
                } else if (!TextUtils.isEmpty(notificationEntry.headsUpStatusBarTextPublic)) {
                    string = notificationEntry.headsUpStatusBarTextPublic.toString();
                    str = string;
                }
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                adjustTitleTextSize();
            }
            this.mTextView.setText(str);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                View view = this.mIconPlaceholder;
                if (view instanceof ImageView) {
                    ImageView imageView = (ImageView) view;
                    if (notificationEntry.icon != null) {
                        int identifier = notificationEntry.icon.getStatusBarIcon().user.getIdentifier();
                        if (identifier == -1) {
                            identifier = 0;
                        }
                        this.mDrawable = notificationEntry.icon.getSourceIcon().loadDrawableAsUser(this.mContext, identifier);
                        if (this.mDrawable != null && (Utils.isCTSVersion() || NotificationUtils.isGrayscale(notificationEntry.icon, this.mContrastColorUtil))) {
                            this.mDrawable.mutate();
                            this.mDrawable.setTint(this.mTint);
                        }
                        imageView.setImageDrawable(this.mDrawable);
                        return;
                    }
                    return;
                }
                return;
            }
            return;
        }
        this.mShowingEntry = null;
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mIconPlaceholder.getLocationOnScreen(this.mTmpPosition);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (getTranslationX() > 0.0f && this.mLastVaildTranslationX == 0.0f) {
                this.mIsConsiderCutOut = false;
            } else if (getTranslationX() == 0.0f && this.mLastVaildTranslationX > 0.0f) {
                this.mIsConsiderCutOut = true;
            }
            this.mLastVaildTranslationX = getTranslationX();
        } else {
            this.mIsConsiderCutOut = false;
        }
        int translationX = (int) (this.mTmpPosition[0] - getTranslationX());
        int i5 = this.mTmpPosition[1];
        int width = this.mIconPlaceholder.getWidth() + translationX;
        int height = this.mIconPlaceholder.getHeight() + i5;
        this.mLayoutedIconRect.set(translationX, i5, width, height);
        updateDrawingRect();
        int i6 = this.mAbsoluteStartPadding + this.mSysWinInset + this.mCutOutInset;
        boolean zIsLayoutRtl = isLayoutRtl();
        int iWidth = zIsLayoutRtl ? this.mDisplaySize.x - width : translationX;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "--HeadsUpStatusBarView--onLayout: --mTmpPosition[0]: " + this.mTmpPosition[0] + "--mTmpPosition[1]: " + this.mTmpPosition[1] + "--getTranslationX(): " + getTranslationX() + "--mIconPlaceholder.getWidth(): " + this.mIconPlaceholder.getWidth() + "--mIconPlaceholder.getHeight(): " + this.mIconPlaceholder.getHeight() + "--left: " + translationX + "--top: " + i5 + "--right: " + width + "--bottom: " + height + "--mAbsoluteStartPadding: " + this.mAbsoluteStartPadding + "--mSysWinInset: " + this.mSysWinInset + "--mCutOutInset: " + this.mCutOutInset + "--targetPadding: " + i6 + "--isRtl: " + zIsLayoutRtl + "--start: " + iWidth + "--mCutOutBounds: " + this.mCutOutBounds + "--mLastVaildTranslationX: " + this.mLastVaildTranslationX + "--mIsConsiderCutOut: " + this.mIsConsiderCutOut);
        }
        if (iWidth != i6 || this.mIsConsiderCutOut) {
            List<Rect> list = this.mCutOutBounds;
            if (list != null) {
                for (Rect rect : list) {
                    if (iWidth > (zIsLayoutRtl ? this.mDisplaySize.x - rect.right : rect.left)) {
                        iWidth -= rect.width();
                        break;
                    }
                }
            }
            int paddingStart = (i6 - iWidth) + getPaddingStart();
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "--HeadsUpStatusBarView--onLayout: --targetPadding: " + i6 + "--start: " + iWidth + "--getPaddingStart(): " + getPaddingStart() + "--newPadding: " + paddingStart + "--mEndMargin: " + this.mEndMargin);
            }
            setPaddingRelative(paddingStart, 0, this.mEndMargin, 0);
        }
        if (this.mFirstLayout) {
            setVisibility(8);
            this.mFirstLayout = false;
        }
    }

    public void setPanelTranslation(float f) {
        setTranslationX(f);
        updateDrawingRect();
    }

    private void updateDrawingRect() {
        Runnable runnable;
        float f = this.mIconDrawingRect.left;
        this.mIconDrawingRect.set(this.mLayoutedIconRect);
        this.mIconDrawingRect.offset((int) getTranslationX(), 0);
        if (f == this.mIconDrawingRect.left || (runnable = this.mOnDrawingRectChangedListener) == null) {
            return;
        }
        runnable.run();
    }

    @Override // android.view.View
    protected boolean fitSystemWindows(Rect rect) {
        int safeInsetRight;
        boolean zIsLayoutRtl = isLayoutRtl();
        this.mSysWinInset = zIsLayoutRtl ? rect.right : rect.left;
        DisplayCutout displayCutout = getRootWindowInsets().getDisplayCutout();
        if (displayCutout != null) {
            safeInsetRight = zIsLayoutRtl ? displayCutout.getSafeInsetRight() : displayCutout.getSafeInsetLeft();
        } else {
            safeInsetRight = 0;
        }
        this.mCutOutInset = safeInsetRight;
        getDisplaySize();
        this.mCutOutBounds = null;
        if (displayCutout != null && displayCutout.getSafeInsetRight() == 0 && displayCutout.getSafeInsetLeft() == 0) {
            this.mCutOutBounds = displayCutout.getBoundingRects();
        }
        if (LogUtil.sInternal) {
            StringBuilder sb = new StringBuilder();
            sb.append("--HeadsUpStatusBarView--fitSystemWindows: --isRtl: ");
            sb.append(zIsLayoutRtl);
            sb.append("--- insets.right: ");
            sb.append(rect.right);
            sb.append("---insets.left: ");
            sb.append(rect.left);
            sb.append("---mSysWinInset: ");
            sb.append(this.mSysWinInset);
            sb.append("---displayCutout: ");
            sb.append(displayCutout);
            sb.append("---insetRight: ");
            sb.append(displayCutout == null ? null : Integer.valueOf(displayCutout.getSafeInsetRight()));
            sb.append("---insetLeft: ");
            sb.append(displayCutout != null ? Integer.valueOf(displayCutout.getSafeInsetLeft()) : null);
            sb.append("---mCutOutInset: ");
            sb.append(this.mCutOutInset);
            sb.append("---mCutOutBounds: ");
            sb.append(this.mCutOutBounds);
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, sb.toString());
        }
        if (this.mSysWinInset != 0) {
            this.mCutOutInset = 0;
        }
        return super.fitSystemWindows(rect);
    }

    public NotificationEntry getShowingEntry() {
        return this.mShowingEntry;
    }

    public Rect getIconDrawingRect() {
        return this.mIconDrawingRect;
    }

    private void adjustTitleTextSize() {
        float fontScale = NotificationCenterManager.getInstance().getFontScale();
        if (this.mLastFontScale != fontScale) {
            this.mLastFontScale = fontScale;
            this.defaultTextSize = getResources().getDimensionPixelSize(R.dimen.notification_heads_up_subtext_size);
        }
        if (fontScale > FONT_SCALE_LARGE) {
            this.mTextView.setTextSize(0, (this.defaultTextSize / fontScale) * FONT_SCALE_LARGE);
        } else {
            this.mTextView.setTextSize(0, this.defaultTextSize);
        }
    }

    public void onDarkChanged(Rect rect, float f, int i) {
        Drawable drawable;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mTint = i;
            NotificationEntry notificationEntry = this.mShowingEntry;
            if (notificationEntry != null && notificationEntry.icon != null && ((Utils.isCTSVersion() || NotificationUtils.isGrayscale(this.mShowingEntry.icon, this.mContrastColorUtil)) && (drawable = this.mDrawable) != null && (this.mIconPlaceholder instanceof ImageView))) {
                drawable.mutate();
                this.mDrawable.setTint(this.mTint);
                ((ImageView) this.mIconPlaceholder).setImageDrawable(this.mDrawable);
            }
        }
        this.mTextView.setTextColor(DarkIconDispatcher.getTint(rect, this, i));
    }

    public void setPublicMode(boolean z) {
        this.mPublicMode = z;
    }

    public void setOnDrawingRectChangedListener(Runnable runnable) {
        this.mOnDrawingRectChangedListener = runnable;
    }

    private void getDisplaySize() {
        if (this.mDisplaySize == null) {
            this.mDisplaySize = new Point();
        }
        getDisplay().getRealSize(this.mDisplaySize);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getDisplaySize();
    }
}
