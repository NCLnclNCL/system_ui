package com.coloros.systemui.aod.aodclock.settings.style;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: loaded from: classes2.dex */
public class ClockStyleFragment extends Fragment {
    private static final int CLOCK_SIZE = 6;
    public static final String KEY_A0D_FRAGMENT_STYLE = "KEY_A0D_FRAGMENT_STYLE";
    public static final String KEY_CLOCK_SIZE = "KEY_CLOCK_SIZE";
    public static final String KEY_PAGER_POSITION = "KEY_PAGER_POSITION";
    private int mAodFragmentStyle;
    private ClockDigitalLayout mClockDigitalLayout;
    private int mClockSize;
    private int mPagerPosition;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(@NotNull LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.aod_page_indicator_pager, viewGroup, false);
        this.mClockDigitalLayout = (ClockDigitalLayout) viewInflate.findViewById(R.id.v_clock);
        Context contextUpdateDisplayConfiguration = KeyguardUtils.updateDisplayConfiguration(getContext());
        ((ViewPager.LayoutParams) this.mClockDigitalLayout.getLayoutParams()).height = (int) CommonUtils.dpToPixels(contextUpdateDisplayConfiguration, 254.0f);
        initBundle();
        initView();
        return viewInflate;
    }

    private void initBundle() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return;
        }
        this.mAodFragmentStyle = arguments.getInt(KEY_A0D_FRAGMENT_STYLE);
        this.mClockSize = arguments.getInt(KEY_CLOCK_SIZE);
        this.mPagerPosition = arguments.getInt(KEY_PAGER_POSITION);
    }

    private void initView() {
        int i = this.mClockSize;
        if (this.mAodFragmentStyle == 2) {
            this.mClockDigitalLayout.setCurrentPagerPosition(this.mPagerPosition);
            this.mClockDigitalLayout.setCurrentTabPosition(2);
            ClockDigitalLayout clockDigitalLayout = this.mClockDigitalLayout;
            if (i > 6) {
                i = 6;
            }
            clockDigitalLayout.setClockSize(i);
            this.mClockDigitalLayout.addClockView();
            return;
        }
        this.mClockDigitalLayout.setCurrentPagerPosition(this.mPagerPosition);
        this.mClockDigitalLayout.setCurrentTabPosition(1);
        ClockDigitalLayout clockDigitalLayout2 = this.mClockDigitalLayout;
        if (i > 6) {
            i = 6;
        }
        clockDigitalLayout2.setClockSize(i);
        this.mClockDigitalLayout.addClockView();
    }

    public void updateSelectedBg(int i) {
        ClockDigitalLayout clockDigitalLayout = this.mClockDigitalLayout;
        if (clockDigitalLayout != null) {
            clockDigitalLayout.updateSelectedBg(i);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        ClockDigitalLayout clockDigitalLayout = this.mClockDigitalLayout;
        if (clockDigitalLayout != null) {
            clockDigitalLayout.clear();
        }
        super.onDestroy();
    }
}
