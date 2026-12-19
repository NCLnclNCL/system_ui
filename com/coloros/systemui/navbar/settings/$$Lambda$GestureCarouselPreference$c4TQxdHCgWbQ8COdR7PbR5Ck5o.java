package com.coloros.systemui.navbar.settings;

/* JADX INFO: renamed from: com.coloros.systemui.navbar.settings.-$$Lambda$GestureCarouselPreference$c4TQxdHCgWbQ8COdR7PbR5-Ck5o, reason: invalid class name */
/* JADX INFO: compiled from: lambda */
/* JADX INFO: loaded from: classes2.dex */
public final /* synthetic */ class $$Lambda$GestureCarouselPreference$c4TQxdHCgWbQ8COdR7PbR5Ck5o implements Runnable {
    private final /* synthetic */ GestureCarouselPreference f$0;

    public /* synthetic */ $$Lambda$GestureCarouselPreference$c4TQxdHCgWbQ8COdR7PbR5Ck5o(GestureCarouselPreference gestureCarouselPreference) {
        this.f$0 = gestureCarouselPreference;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.f$0.playAnimation();
    }
}
