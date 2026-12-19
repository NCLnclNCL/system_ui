package com.coloros.systemui.keyguard.charginganim.siphonanim.wireless;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class WirelessChargingAnimationView extends ChargingBaseAnimationView {
    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        return null;
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        return null;
    }

    public WirelessChargingAnimationView(Context context) {
        this(context, null);
    }

    public WirelessChargingAnimationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "WirelessChargingAnimationView";
    }

    @Override // com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingBaseAnimationView
    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        return new ColorAnimationDrawable.Options(this.mContext.getResources().getString(R.string.kgd_wireless_charging_anim_name), this.mContext.getResources().getInteger(R.integer.kgd_wireless_charging_anim_frames), this.mContext.getResources().getInteger(R.integer.kgd_wireless_charging_anim_rate), false);
    }
}
