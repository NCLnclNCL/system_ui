package com.android.systemui.doze;

import androidx.annotation.VisibleForTesting;
import com.android.systemui.statusbar.phone.DozeParameters;

/* JADX INFO: loaded from: classes2.dex */
public class DozeSuspendScreenStatePreventingAdapter extends DozeMachine.Service.Delegate {
    @VisibleForTesting
    DozeSuspendScreenStatePreventingAdapter(DozeMachine.Service service) {
        super(service);
    }

    @Override // com.android.systemui.doze.DozeMachine.Service.Delegate, com.android.systemui.doze.DozeMachine.Service
    public void setDozeScreenState(int i) {
        if (i == 4) {
            i = 3;
        }
        super.setDozeScreenState(i);
    }

    public static DozeMachine.Service wrapIfNeeded(DozeMachine.Service service, DozeParameters dozeParameters) {
        return isNeeded(dozeParameters) ? new DozeSuspendScreenStatePreventingAdapter(service) : service;
    }

    private static boolean isNeeded(DozeParameters dozeParameters) {
        return !dozeParameters.getDozeSuspendDisplayStateSupported();
    }
}
