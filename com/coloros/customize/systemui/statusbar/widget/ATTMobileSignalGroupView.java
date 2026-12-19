package com.coloros.customize.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.statusbar.network.ColorATTSignalIcons;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.widget.MobileSignalGroupView;

/* JADX INFO: loaded from: classes2.dex */
public class ATTMobileSignalGroupView extends MobileSignalGroupView {
    private ImageView mDataActiviyAlone;
    private ImageView mMobileTypeAlone;
    private ColorATTSignalIcons mTelecom;

    public ATTMobileSignalGroupView(Context context, int i) {
        ViewGroup viewGroup = (ViewGroup) LayoutInflater.from(context).inflate(R.layout.oppo_status_bar_mobile_signal_group_att, (ViewGroup) null);
        this.mContext = context;
        this.mSubId = i;
        this.mTelecom = new ColorATTSignalIcons();
        setViews(viewGroup);
    }

    public ATTMobileSignalGroupView(Context context, int i, int i2) {
        this(context, i2);
        this.mSlotId = i;
    }

    @Override // com.coloros.systemui.statusbar.widget.MobileSignalGroupView
    public void setViews(ViewGroup viewGroup) {
        this.mMobileGroup = viewGroup;
        this.mMobile = (ImageView) viewGroup.findViewById(R.id.mobile_signal);
        this.mMobileType = (ImageView) viewGroup.findViewById(R.id.mobile_type);
        this.mMobileRoaming = (ImageView) viewGroup.findViewById(R.id.mobile_roaming);
        this.mDataActivity = (ImageView) viewGroup.findViewById(R.id.data_inout);
        this.mMobileTypeAlone = (ImageView) viewGroup.findViewById(R.id.mobile_type_alone);
        this.mDataActiviyAlone = (ImageView) viewGroup.findViewById(R.id.data_inout_alone);
    }

    @Override // com.coloros.systemui.statusbar.widget.MobileSignalGroupView
    public boolean apply(boolean z, boolean z2) {
        boolean zIs4GLTEResIconId = is4GLTEResIconId();
        if (this.mMobileVisible && !z2) {
            if (this.mLastMobileStrengthId != this.mMobileStrengthId || z) {
                setIconForView(this.mMobile, this.mMobileStrengthId);
                this.mLastMobileStrengthId = this.mMobileStrengthId;
            }
            if (this.mLastMobileTypeId != this.mMobileTypeId || z) {
                if (zIs4GLTEResIconId) {
                    setIconForView(this.mMobileTypeAlone, this.mMobileTypeId);
                } else {
                    setIconForView(this.mMobileType, this.mMobileTypeId);
                }
                this.mLastMobileTypeId = this.mMobileTypeId;
            }
            if (this.mLastMobileActivityId != this.mDataActivityId || z) {
                if (zIs4GLTEResIconId) {
                    setIconForView(this.mDataActiviyAlone, this.mDataActivityId);
                } else {
                    setIconForView(this.mDataActivity, this.mDataActivityId);
                }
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
            this.mMobileTypeAlone.setImageDrawable(null);
            this.mDataActiviyAlone.setImageDrawable(null);
            this.mMobileGroup.setVisibility(8);
        }
        if (this.mMobileTypeId == 0 || this.mDataActivityId == 0) {
            this.mMobileType.setVisibility(8);
            this.mMobileTypeAlone.setVisibility(8);
        } else if (zIs4GLTEResIconId) {
            this.mMobileType.setVisibility(8);
            this.mMobileTypeAlone.setVisibility(0);
        } else {
            this.mMobileType.setVisibility(0);
            this.mMobileTypeAlone.setVisibility(8);
        }
        if (this.mDataActivityId == 0) {
            this.mDataActivity.setVisibility(8);
            this.mDataActiviyAlone.setVisibility(8);
        } else if (zIs4GLTEResIconId) {
            this.mDataActivity.setVisibility(8);
            this.mDataActiviyAlone.setVisibility(0);
        } else {
            this.mDataActivity.setVisibility(0);
            this.mDataActiviyAlone.setVisibility(8);
        }
        this.mMobile.setVisibility(this.mMobileStrengthId != 0 ? 0 : 8);
        this.mMobileRoaming.setVisibility(this.mRoaming ? 0 : 8);
        LogUtil.normal(LogUtil.TAG, "ATTMobile", " mSlotId=" + this.mSlotId + " mMobileTypeId=" + this.mMobileTypeId + " mRoaming=" + this.mRoaming);
        return this.mMobileVisible;
    }

    @Override // com.coloros.systemui.statusbar.widget.MobileSignalGroupView
    public void setIconTint(int i, float f, Rect rect) {
        setTint(this.mMobile, DarkIconDispatcher.getTint(rect, this.mMobile, i));
        setTint(this.mMobileType, DarkIconDispatcher.getTint(rect, this.mMobileType, i));
        setTint(this.mDataActivity, DarkIconDispatcher.getTint(rect, this.mDataActivity, i));
        setTint(this.mMobileRoaming, DarkIconDispatcher.getTint(rect, this.mMobileRoaming, i));
        ImageView imageView = this.mMobileTypeAlone;
        setTint(imageView, DarkIconDispatcher.getTint(rect, imageView, i));
        ImageView imageView2 = this.mDataActiviyAlone;
        setTint(imageView2, DarkIconDispatcher.getTint(rect, imageView2, i));
    }

    private void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    private void setIconForView(ImageView imageView, int i) {
        if (i == 0) {
            LogUtil.normal(LogUtil.TAG_COMMON, "MobileSignalGroupView", "iconId is 0 " + imageView.toString());
            return;
        }
        try {
            imageView.setImageDrawable(this.mContext.getDrawable(i).mutate());
        } catch (Resources.NotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, "MobileSignalGroupView", "Failed to get drawable of thie sorce:" + e.getMessage(), e);
        }
    }

    private boolean is4GLTEResIconId() {
        switch (this.mMobileTypeId) {
            case R.drawable.stat_signal_data_connected_cu_4g /* 2131234594 */:
            case R.drawable.stat_signal_data_connected_cu_4g_p /* 2131234595 */:
                return true;
            default:
                return false;
        }
    }
}
