package com.coloros.systemui.aod.aodclock.settings.clock;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.content.Context;
import android.database.ContentObserver;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import color.support.v7.widget.pageindicator.ColorPageIndicator;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.settings.RtlViewPager;
import com.coloros.systemui.aod.aodclock.settings.style.ClockStyleFragment;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: loaded from: classes2.dex */
public class ClockFrameLayout extends FrameLayout {
    private static final int TAB_BORDER = 1;
    private ContentObserver mAodClockModeObserver;
    private ArrayList<ClockStyleFragment> mClockStyleFragments;
    private Context mColorOSContext;
    private ColorPageIndicator mIndicator;
    private TabLayout mTabLayout;
    private RtlViewPager mViewPager;
    private int mVpCurPosition;
    private int mVpCurState;
    private int mVpStartPageIndex;

    public ClockFrameLayout(Context context) {
        this(context, null);
    }

    public ClockFrameLayout(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockFrameLayout(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mClockStyleFragments = new ArrayList<>();
        this.mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.settings.clock.ClockFrameLayout.3
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                ClockFrameLayout.this.updateSelectedBg();
            }
        };
        this.mColorOSContext = context;
        initViews();
        initTabView();
        initEvent();
    }

    @SuppressLint({"ResourceType"})
    private void initViews() {
        int iDpToPixels = (int) CommonUtils.dpToPixels(getContext(), 42.7f);
        this.mTabLayout = (TabLayout) LayoutInflater.from(getContext()).inflate(R.layout.aod_clock_tab_layout, (ViewGroup) null);
        addView(this.mTabLayout, new FrameLayout.LayoutParams(-1, iDpToPixels));
        this.mViewPager = new RtlViewPager(getContext());
        this.mViewPager.setId(R.color.aod_clock_viewpager_id);
        this.mViewPager.setBackgroundColor(Color.parseColor("#FF181818"));
        this.mViewPager.setOverScrollMode(2);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -1);
        layoutParams.topMargin = iDpToPixels;
        addView(this.mViewPager, layoutParams);
        this.mIndicator = (ColorPageIndicator) LayoutInflater.from(this.mColorOSContext).inflate(R.layout.aod_preview_bottom_indicator, (ViewGroup) null);
        int dimension = (int) getContext().getResources().getDimension(R.dimen.aod_clock_indicator_dot_size);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(dimension, dimension);
        layoutParams2.gravity = 81;
        layoutParams2.setMargins(0, 0, 0, (int) getContext().getResources().getDimension(R.dimen.aod_clock_indicator_margin_bottom));
        addView(this.mIndicator, layoutParams2);
    }

    private void initTabView() {
        int i;
        int i2 = 0;
        while (true) {
            int i3 = 1;
            if (i2 >= 3) {
                break;
            }
            int i4 = 12;
            if (i2 == 0) {
                i = 0;
            } else if (i2 != 1) {
                i4 = 6;
                i3 = 2;
                i = 0;
            } else {
                i = 1;
            }
            Bundle bundle = new Bundle();
            bundle.putInt(ClockStyleFragment.KEY_A0D_FRAGMENT_STYLE, i3);
            bundle.putInt(ClockStyleFragment.KEY_CLOCK_SIZE, i4);
            bundle.putInt(ClockStyleFragment.KEY_PAGER_POSITION, i);
            ClockStyleFragment clockStyleFragment = new ClockStyleFragment();
            clockStyleFragment.setArguments(bundle);
            this.mClockStyleFragments.add(clockStyleFragment);
            i2++;
        }
        String[] strArr = {getResources().getString(R.string.aod_clock_style_tab_number), getResources().getString(R.string.aod_tab_style_pointer)};
        int i5 = 0;
        while (i5 < strArr.length) {
            TabLayout.Tab tabNewTab = this.mTabLayout.newTab();
            tabNewTab.setText(strArr[i5]);
            this.mTabLayout.addTab(tabNewTab, i5, i5 == 0);
            i5++;
        }
    }

    private void initEvent() {
        this.mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.ClockFrameLayout.1
            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabReselected(TabLayout.Tab tab) {
            }

            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                int currentItem = ClockFrameLayout.this.mViewPager.getCurrentItem();
                if (position == 1 && currentItem <= 1) {
                    ClockFrameLayout.this.mViewPager.setCurrentItem(2);
                } else {
                    if (position != 0 || currentItem <= 1) {
                        return;
                    }
                    ClockFrameLayout.this.mViewPager.setCurrentItem(1);
                }
            }
        });
        this.mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.ClockFrameLayout.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int i, float f, int i2) {
                if (ClockFrameLayout.this.mVpCurState == 1) {
                    if (i != 1 || ClockFrameLayout.this.mVpCurPosition != i) {
                        if (i != 1 || ClockFrameLayout.this.mVpCurPosition - i != 1) {
                            if (i > 1 || ClockFrameLayout.this.mVpCurPosition > 1) {
                                return;
                            }
                            ClockFrameLayout.this.mIndicator.onPageScrolled(i, f, i2);
                            return;
                        }
                        ClockFrameLayout.this.mTabLayout.setScrollPosition(i - 1, f, true);
                        return;
                    }
                    ClockFrameLayout.this.mTabLayout.setScrollPosition(i - 1, f, true);
                    return;
                }
                if (ClockFrameLayout.this.mVpCurState == 2) {
                    if (i <= 1 && ClockFrameLayout.this.mVpCurPosition <= 1 && ClockFrameLayout.this.mVpStartPageIndex <= 1) {
                        ClockFrameLayout.this.mIndicator.onPageScrolled(i, f, i2);
                    }
                    if (i < 1 || ClockFrameLayout.this.mVpCurPosition < 1) {
                        return;
                    }
                    ClockFrameLayout.this.mTabLayout.setScrollPosition(i - 1, f, true);
                }
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int i) {
                if (i <= 1) {
                    ClockFrameLayout.this.mIndicator.setCurrentPosition(i);
                }
                ClockFrameLayout.this.mIndicator.setVisibility(i <= 1 ? 0 : 8);
                ClockFrameLayout.this.mTabLayout.getTabAt(i <= 1 ? 0 : 1).select();
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int i) {
                ClockFrameLayout.this.mVpCurState = i;
                ClockFrameLayout clockFrameLayout = ClockFrameLayout.this;
                clockFrameLayout.mVpCurPosition = clockFrameLayout.mViewPager.getCurrentItem();
                if (i == 1) {
                    ClockFrameLayout clockFrameLayout2 = ClockFrameLayout.this;
                    clockFrameLayout2.mVpStartPageIndex = clockFrameLayout2.mVpCurPosition;
                }
                ClockFrameLayout.this.mIndicator.onPageScrollStateChanged(i);
            }
        });
        this.mIndicator.setDotsCount(2);
        ColorPageIndicator colorPageIndicator = this.mIndicator;
        final RtlViewPager rtlViewPager = this.mViewPager;
        rtlViewPager.getClass();
        colorPageIndicator.setOnDotClickListener(new ColorPageIndicator.OnIndicatorDotClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.-$$Lambda$uufxrFBJqsNKMaq9l3tKfMm1Hb4
            @Override // color.support.v7.widget.pageindicator.ColorPageIndicator.OnIndicatorDotClickListener
            public final void onClick(int i) {
                rtlViewPager.setCurrentItem(i);
            }
        });
        MultiUserContentHelper.registerAsSecure(getContext(), AodConstants.AOD_PREVIEW_CLOCK_MODE, true, this.mAodClockModeObserver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSelectedBg() {
        int secureIntValue = MultiUserContentHelper.getSecureIntValue(getContext(), AodConstants.AOD_PREVIEW_CLOCK_MODE, 1000);
        if (this.mClockStyleFragments != null) {
            for (int i = 0; i < this.mClockStyleFragments.size(); i++) {
                this.mClockStyleFragments.get(i).updateSelectedBg(secureIntValue);
            }
        }
    }

    public void setPagerAdapter(FragmentManager fragmentManager) {
        this.mViewPager.setOffscreenPageLimit(2);
        this.mViewPager.setAdapter(new ViewPagerAdapter(fragmentManager, this.mClockStyleFragments));
    }

    public void animateVisiable() {
        setAlpha(0.0f);
        setVisibility(0);
        animate().alpha(1.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(getContext(), R.interpolator.oppo_curve_opacity_in)).setListener(null);
    }

    public void animateGone() {
        animate().alpha(0.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(getContext(), R.interpolator.oppo_curve_opacity_inout)).setListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.ClockFrameLayout.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                ClockFrameLayout.this.setVisibility(8);
            }
        });
    }

    public void unRegisterAodClockModeObserver() {
        if (this.mAodClockModeObserver != null) {
            MultiUserContentHelper.unregister(getContext(), this.mAodClockModeObserver);
        }
    }

    private class ViewPagerAdapter extends FragmentPagerAdapter {
        private ArrayList<ClockStyleFragment> mFragmentList;

        ViewPagerAdapter(FragmentManager fragmentManager, ArrayList<ClockStyleFragment> arrayList) {
            super(fragmentManager);
            this.mFragmentList = arrayList;
        }

        @Override // androidx.fragment.app.FragmentPagerAdapter
        @NotNull
        public Fragment getItem(int i) {
            if (this.mFragmentList.size() > i) {
                return this.mFragmentList.get(i);
            }
            throw new IllegalStateException("No fragment at position " + i);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return this.mFragmentList.size();
        }
    }
}
