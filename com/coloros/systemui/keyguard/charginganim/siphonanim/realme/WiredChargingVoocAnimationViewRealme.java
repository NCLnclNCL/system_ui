package com.coloros.systemui.keyguard.charginganim.siphonanim.realme;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class WiredChargingVoocAnimationViewRealme extends ChargingBaseAnimationViewRealme {
    private ChargingAnimationImpl mChargingAnimationImpl;

    public WiredChargingVoocAnimationViewRealme(Context context) {
        this(context, null);
    }

    public WiredChargingVoocAnimationViewRealme(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "WiredChargingVoocAnimationView";
        this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(context);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_fast_fadein_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_fadein_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_fadein_anim_rate_realme));
        }
        if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_super_fadein_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_fadein_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_fadein_anim_rate_realme));
        }
        return null;
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_fast_loop_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_loop_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_loop_anim_rate_realme), false);
        }
        if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_super_loop_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_loop_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_loop_anim_rate_realme), false);
        }
        return null;
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme
    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_fast_fadeout_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_fadeout_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_fast_fadeout_anim_rate_realme));
        }
        if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_super_fadeout_anim_name_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_fadeout_anim_frames_realme), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_super_fadeout_anim_rate_realme));
        }
        return null;
    }
}
