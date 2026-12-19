package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;

/* JADX INFO: loaded from: classes2.dex */
public class MobileSignalGroupView {
    protected static final String TAG = "MobileSignalGroupView";
    protected boolean mActivityIn;
    protected boolean mActivityOut;
    protected Context mContext;
    protected ImageView mDataActivity;
    protected boolean mIsMobileTypeIconWide;
    protected ImageView mMobile;
    protected String mMobileDescription;
    protected ViewGroup mMobileGroup;
    protected ImageView mMobileRoaming;
    protected ImageView mMobileType;
    protected String mMobileTypeDescription;
    protected String mNetworkName;
    protected boolean mRoaming;
    protected int mSlotId;
    protected int mSubId;
    private ColorSignalIcons mTelecom;
    protected boolean mMobileVisible = false;
    protected int mMobileStrengthId = 0;
    protected int mMobileTypeId = 0;
    protected int mLastMobileStrengthId = -1;
    protected int mLastMobileTypeId = -1;
    protected int mLastMobileActivityId = -1;
    protected int mDataActivityId = 0;
    protected int mStackedDataId = 0;
    protected int mStackedVoiceId = 0;

    public MobileSignalGroupView() {
    }

    public MobileSignalGroupView(Context context, int i, int i2) {
        ViewGroup viewGroup = (ViewGroup) LayoutInflater.from(context).inflate(R.layout.oppo_status_bar_mobile_signal_group, (ViewGroup) null);
        this.mContext = context;
        this.mSlotId = i;
        this.mSubId = i2;
        this.mTelecom = new ColorSignalIcons();
        setViews(viewGroup);
    }

    public void setViews(ViewGroup viewGroup) {
        this.mMobileGroup = viewGroup;
        this.mMobile = (ImageView) viewGroup.findViewById(R.id.mobile_signal);
        this.mMobileType = (ImageView) viewGroup.findViewById(R.id.mobile_type);
        this.mMobileRoaming = (ImageView) viewGroup.findViewById(R.id.mobile_roaming);
        this.mDataActivity = (ImageView) viewGroup.findViewById(R.id.data_inout);
    }

    public boolean apply(boolean z, boolean z2) {
        if (this.mMobileVisible && !z2) {
            if (this.mLastMobileStrengthId != this.mMobileStrengthId || z) {
                setIconForView(this.mMobile, this.mMobileStrengthId);
                this.mLastMobileStrengthId = this.mMobileStrengthId;
            }
            if (this.mLastMobileTypeId != this.mMobileTypeId || z) {
                setIconForView(this.mMobileType, this.mMobileTypeId);
                this.mLastMobileTypeId = this.mMobileTypeId;
            }
            if (this.mLastMobileActivityId != this.mDataActivityId || z) {
                setIconForView(this.mDataActivity, this.mDataActivityId);
                this.mLastMobileActivityId = this.mDataActivityId;
            }
            setIconForView(this.mMobileRoaming, this.mTelecom.getRoamingIcon(this.mContext, this.mSlotId));
            StatusBarUtils.setContentDescription(this.mMobileGroup, this.mMobileDescription, this.mContext.getString(R.string.accessibility_type_statubar), null);
            this.mMobileGroup.setVisibility(0);
        } else {
            this.mLastMobileStrengthId = 0;
            this.mLastMobileTypeId = 0;
            this.mLastMobileActivityId = 0;
            this.mMobile.setImageDrawable(null);
            this.mMobileType.setImageDrawable(null);
            this.mDataActivity.setImageDrawable(null);
            this.mMobileGroup.setVisibility(8);
        }
        if (FeatureOption.isOppoVersionExp()) {
            this.mMobileType.setVisibility((this.mMobileTypeId == 0 || this.mDataActivityId == 0) ? 8 : 0);
        } else {
            this.mMobileType.setVisibility(this.mMobileTypeId != 0 ? 0 : 8);
        }
        this.mMobile.setVisibility(this.mMobileStrengthId != 0 ? 0 : 8);
        this.mMobileRoaming.setVisibility(this.mRoaming ? 0 : 8);
        this.mDataActivity.setVisibility(this.mDataActivityId != 0 ? 0 : 8);
        return this.mMobileVisible;
    }

    public void populateAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        ViewGroup viewGroup;
        if (!this.mMobileVisible || (viewGroup = this.mMobileGroup) == null || viewGroup.getContentDescription() == null) {
            return;
        }
        accessibilityEvent.getText().add(this.mMobileGroup.getContentDescription());
    }

    public void setIconTint(int i, float f, Rect rect) {
        ImageView imageView = this.mMobile;
        setTint(imageView, DarkIconDispatcher.getTint(rect, imageView, i));
        ImageView imageView2 = this.mMobileType;
        setTint(imageView2, DarkIconDispatcher.getTint(rect, imageView2, i));
        ImageView imageView3 = this.mDataActivity;
        setTint(imageView3, DarkIconDispatcher.getTint(rect, imageView3, i));
        ImageView imageView4 = this.mMobileRoaming;
        setTint(imageView4, DarkIconDispatcher.getTint(rect, imageView4, i));
    }

    private void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    void setIconForView(ImageView imageView, int i) {
        if (i == 0) {
            Log.e(TAG, "iconId is 0" + imageView.toString());
            return;
        }
        imageView.setImageDrawable(this.mContext.getDrawable(i).mutate());
    }
}
