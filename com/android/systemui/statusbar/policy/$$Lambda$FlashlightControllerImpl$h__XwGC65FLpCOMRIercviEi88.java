package com.android.systemui.statusbar.policy;

/* JADX INFO: renamed from: com.android.systemui.statusbar.policy.-$$Lambda$FlashlightControllerImpl$h__XwGC65FLpCOMRIercv-iEi88, reason: invalid class name */
/* JADX INFO: compiled from: lambda */
/* JADX INFO: loaded from: classes2.dex */
public final /* synthetic */ class $$Lambda$FlashlightControllerImpl$h__XwGC65FLpCOMRIercviEi88 implements Runnable {
    private final /* synthetic */ FlashlightControllerImpl f$0;

    public /* synthetic */ $$Lambda$FlashlightControllerImpl$h__XwGC65FLpCOMRIercviEi88(FlashlightControllerImpl flashlightControllerImpl) {
        this.f$0 = flashlightControllerImpl;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.f$0.tryInitCamera();
    }
}
