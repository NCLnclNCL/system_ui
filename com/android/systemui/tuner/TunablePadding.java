package com.android.systemui.tuner;

import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import com.android.systemui.Dependency;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
public class TunablePadding implements TunerService.Tunable {
    public static final int FLAG_BOTTOM = 8;
    public static final int FLAG_END = 2;
    public static final int FLAG_START = 1;
    public static final int FLAG_TOP = 4;
    private final int mDefaultSize;
    private final float mDensity;
    private final int mFlags;
    private final TunerService mTunerService;
    private final View mView;

    private TunablePadding(String str, int i, int i2, View view, TunerService tunerService) {
        this.mDefaultSize = i;
        this.mFlags = i2;
        this.mView = view;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) view.getContext().getSystemService(WindowManager.class)).getDefaultDisplay().getMetrics(displayMetrics);
        this.mDensity = displayMetrics.density;
        this.mTunerService = tunerService;
        this.mTunerService.addTunable(this, str);
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        int i = this.mDefaultSize;
        if (str2 != null) {
            try {
                i = (int) (Integer.parseInt(str2) * this.mDensity);
            } catch (NumberFormatException unused) {
            }
        }
        this.mView.setPadding(getPadding(i, this.mView.isLayoutRtl() ? 2 : 1), getPadding(i, 4), getPadding(i, this.mView.isLayoutRtl() ? 1 : 2), getPadding(i, 8));
    }

    private int getPadding(int i, int i2) {
        if ((this.mFlags & i2) != 0) {
            return i;
        }
        return 0;
    }

    public void destroy() {
        this.mTunerService.removeTunable(this);
    }

    @Singleton
    public static class TunablePaddingService {
        private final TunerService mTunerService;

        @Inject
        public TunablePaddingService(TunerService tunerService) {
            this.mTunerService = tunerService;
        }

        public TunablePadding add(View view, String str, int i, int i2) {
            if (view == null) {
                throw new IllegalArgumentException();
            }
            return new TunablePadding(str, i, i2, view, this.mTunerService);
        }
    }

    public static TunablePadding addTunablePadding(View view, String str, int i, int i2) {
        return ((TunablePaddingService) Dependency.get(TunablePaddingService.class)).add(view, str, i, i2);
    }
}
