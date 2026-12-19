package com.coloros.systemui.keyguard.charginganim.siphonanim.wired;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class WiredChargingNormalAnimationView extends ChargingBaseAnimationView {
    public WiredChargingNormalAnimationView(Context context) {
        this(context, null);
    }

    public WiredChargingNormalAnimationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "WiredChargingNormalAnimationView";
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_siphon_fadein_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_fadein_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_fadein_anim_rate));
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_siphon_loop_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_loop_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_loop_anim_rate), false);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wired_charging_normal_siphon_fadeout_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_fadeout_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wired_charging_normal_siphon_fadeout_anim_rate));
    }
}
