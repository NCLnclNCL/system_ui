package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.systemui.statusbar.network.ColorCuSignalIcons;

/* JADX INFO: loaded from: classes2.dex */
public class CuMobileSignalGroupView extends MobileSignalGroupView {
    private ImageView mMobileNumber;
    private ColorCuSignalIcons mTelecom;

    public CuMobileSignalGroupView(Context context, int i) {
        ViewGroup viewGroup = (ViewGroup) LayoutInflater.from(context).inflate(R.layout.oppo_status_bar_mobile_signal_group_cu, (ViewGroup) null);
        this.mContext = context;
        this.mSubId = i;
        this.mTelecom = new ColorCuSignalIcons();
        setViews(viewGroup);
    }

    public CuMobileSignalGroupView(Context context, int i, int i2) {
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
        this.mMobileNumber = (ImageView) viewGroup.findViewById(R.id.mobile_number);
    }

    @Override // com.coloros.systemui.statusbar.widget.MobileSignalGroupView
    public boolean apply(boolean z, boolean z2) {
        if (!z2) {
            if (this.mLastMobileStrengthId != this.mMobileStrengthId || z) {
                setIconForView(this.mMobile, this.mMobileStrengthId);
                this.mLastMobileStrengthId = this.mMobileStrengthId;
            }
            if (this.mLastMobileTypeId != this.mMobileTypeId || z) {
                setIconForView(this.mMobileType, this.mMobileTypeId);
                this.mLastMobileTypeId = this.mMobileTypeId;
            }
            setIconForView(this.mDataActivity, this.mDataActivityId);
            setIconForView(this.mMobileRoaming, this.mTelecom.getRoamingIcon(this.mContext, this.mSlotId));
            setIconForView(this.mMobileNumber, this.mTelecom.getMobileNumber(this.mSlotId));
            this.mMobileGroup.setContentDescription(this.mMobileTypeDescription + " " + this.mMobileDescription);
            this.mMobileGroup.setVisibility(0);
        } else {
            this.mMobileGroup.setVisibility(8);
        }
        this.mMobileType.setVisibility(this.mMobileTypeId != 0 ? 0 : 8);
        this.mMobileRoaming.setVisibility(this.mRoaming ? 0 : 8);
        this.mDataActivity.setVisibility(this.mDataActivityId != 0 ? 0 : 8);
        this.mMobileNumber.setVisibility((z2 || !hasService()) ? 8 : 0);
        this.mMobileRoaming.setVisibility(this.mRoaming ? 0 : 8);
        return this.mMobileVisible;
    }

    @Override // com.coloros.systemui.statusbar.widget.MobileSignalGroupView
    public void setIconTint(int i, float f, Rect rect) {
        setTint(this.mMobile, DarkIconDispatcher.getTint(rect, this.mMobile, i));
        setTint(this.mMobileType, DarkIconDispatcher.getTint(rect, this.mMobileType, i));
        setTint(this.mDataActivity, DarkIconDispatcher.getTint(rect, this.mDataActivity, i));
        setTint(this.mMobileRoaming, DarkIconDispatcher.getTint(rect, this.mMobileRoaming, i));
        ImageView imageView = this.mMobileNumber;
        setTint(imageView, DarkIconDispatcher.getTint(rect, imageView, i));
    }

    private void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    public boolean hasService() {
        return this.mTelecom.getNoServiceIcon(this.mContext, this.mSlotId) != this.mMobileStrengthId;
    }
}
