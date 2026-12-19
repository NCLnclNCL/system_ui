package com.coloros.systemui.keyguard.charginganim.siphonanim.realme;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class WiredChargingNormalAnimationViewRealme extends ChargingBaseAnimationViewRealme {
    public WiredChargingNormalAnimationViewRealme(Context context) {
        this(context, null);
    }

    public WiredChargingNormalAnimationViewRealme(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "WiredChargingNormalAnimationView";
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_fadein_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_fadein_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_fadein_anim_rate_realme));
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_loop_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_loop_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_loop_anim_rate_realme), false);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_fadeout_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_fadeout_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_fadeout_anim_rate_realme));
    }
}
