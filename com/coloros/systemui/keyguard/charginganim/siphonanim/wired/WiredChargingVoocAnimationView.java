package com.coloros.systemui.keyguard.charginganim.siphonanim.wired;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.R;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class WiredChargingVoocAnimationView extends ChargingBaseAnimationView {
    private ChargingAnimationImpl mChargingAnimationImpl;

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        return null;
    }

    public WiredChargingVoocAnimationView(Context context) {
        this(context, null);
    }

    public WiredChargingVoocAnimationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "WiredChargingVoocAnimationView";
        this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(context);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_vooc_siphon_loop_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_vooc_siphon_loop_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_vooc_siphon_loop_anim_rate), false);
        }
        if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_supervooc_siphon_loop_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_supervooc_siphon_loop_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_supervooc_siphon_loop_anim_rate), false);
        }
        if (!this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology()) {
            return null;
        }
        String string = this.mContext.getResources().getString(R.string.charging_anim_alita_name);
        int integer = this.mContext.getResources().getInteger(R.integer.charging_anim_alita_frames);
        int integer2 = this.mContext.getResources().getInteger(R.integer.charging_anim_alita_rate);
        if (KeyguardFeatureOption.isSupportGundamAnimation()) {
            string = this.mContext.getResources().getString(R.string.charging_anim_gundam_name);
            integer = this.mContext.getResources().getInteger(R.integer.charging_anim_gundam_frames);
            integer2 = this.mContext.getResources().getInteger(R.integer.charging_anim_gundam_rate);
        }
        return new ColorAnimationDrawable.Options(string, integer, integer2, false);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        if (this.mChargingAnimationImpl.isWiredVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_vooc_siphon_fadeout_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_vooc_siphon_fadeout_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_vooc_siphon_fadeout_anim_rate));
        }
        if (this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) {
            return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_supervooc_siphon_fadeout_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_supervooc_siphon_fadeout_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_supervooc_siphon_fadeout_anim_rate));
        }
        return null;
    }
}
