package com.coloros.systemui.navbar.settings;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import color.support.v7.widget.pageindicator.ColorPageIndicator;
import com.android.systemui.R;
import com.color.support.preference.ColorPreference;
import com.color.widget.ColorPagerAdapter;
import com.color.widget.ColorViewPager;
import com.coloros.anim.EffectiveAnimationView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class GestureCarouselPreference extends ColorPreference implements ColorViewPager.OnPageChangeListener, CarouselViewPager.OnViewChangedListener {
    private static final float BIG_FONT_THRESHOLD = 1.25f;
    private static final int DELAY_START = 100;
    private static final int PAGE_NUM = 4;
    private static final String TAG = "GestureCarouselPreference";
    private Handler mHandler;
    private ColorPageIndicator mIndicator;
    private LayoutInflater mInflater;
    private boolean mNeedAutoPlay;
    private CarouselPagerAdapter mPageAdapter;
    private CarouselViewPager mViewPager;
    private int mViewPagerIndex;
    private List<View> mViews;
    private static final String[] CAROUSEL_JSON = {"navbar_swipe_side_gesture_back_up.json", "navbar_swipe_side_gesture_back_to_desktop.json", "navbar_swipe_side_gesture_view_recent_tasks.json", "navbar_swipe_side_gesture_switch_to_the_recent_app.json"};
    private static final String[] CAROUSEL_IMG_FOLDER = {"navbar_swipe_side_gesture_back_up", "navbar_swipe_side_gesture_back_to_desktop", "navbar_swipe_side_gesture_view_recent_tasks", "navbar_swipe_side_gesture_switch_to_the_recent_app"};
    private static final String[] CAROUSEL_ACCESSIBLE_JSON = {"navbar_swipe_side_gesture_back_up_accessible.json", "navbar_swipe_side_gesture_back_to_desktop.json", "navbar_swipe_side_gesture_view_recent_tasks.json", "navbar_swipe_side_gesture_switch_to_the_recent_app.json"};
    private static final String[] CAROUSEL_IMG_ACCESSIBLE_FOLDER = {"navbar_swipe_side_gesture_back_up_accessible", "navbar_swipe_side_gesture_back_to_desktop", "navbar_swipe_side_gesture_view_recent_tasks", "navbar_swipe_side_gesture_switch_to_the_recent_app"};
    private static final String[] CAROUSEL_JSON_DARK = {"navbar_swipe_side_gesture_back_up_dark.json", "navbar_swipe_side_gesture_back_to_desktop_dark.json", "navbar_swipe_side_gesture_view_recent_tasks_dark.json", "navbar_swipe_side_gesture_switch_to_the_recent_app_dark.json"};
    private static final String[] CAROUSEL_IMG_FOLDER_DARK = {"navbar_swipe_side_gesture_back_up_dark", "navbar_swipe_side_gesture_back_to_desktop_dark", "navbar_swipe_side_gesture_view_recent_tasks_dark", "navbar_swipe_side_gesture_switch_to_the_recent_app_dark"};
    private static final int[] CAROUSEL_TITLE_ID = {R.string.oppo_navigation_gesture_guide_swipe_side_title_back, R.string.oppo_navigation_gesture_guide_swipe_side_title_desktop, R.string.oppo_navigation_gesture_guide_swipe_side_title_recent, R.string.oppo_navigation_gesture_guide_swipe_side_title_last};
    private static final int[] CAROUSEL_DESC_ID = {R.string.oppo_navigation_gesture_guide_swipe_side_desc_back, R.string.oppo_navigation_gesture_guide_swipe_side_desc_desktop, R.string.oppo_navigation_gesture_guide_swipe_side_desc_recent, R.string.oppo_navigation_gesture_guide_swipe_side_desc_last};

    public GestureCarouselPreference(Context context) {
        super(context);
        this.mViews = new ArrayList();
        this.mViewPager = null;
        this.mPageAdapter = null;
        this.mViewPagerIndex = 0;
        this.mNeedAutoPlay = false;
        this.mHandler = new Handler(Looper.getMainLooper());
        init(context);
    }

    public GestureCarouselPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mViews = new ArrayList();
        this.mViewPager = null;
        this.mPageAdapter = null;
        this.mViewPagerIndex = 0;
        this.mNeedAutoPlay = false;
        this.mHandler = new Handler(Looper.getMainLooper());
        init(context);
    }

    public GestureCarouselPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mViews = new ArrayList();
        this.mViewPager = null;
        this.mPageAdapter = null;
        this.mViewPagerIndex = 0;
        this.mNeedAutoPlay = false;
        this.mHandler = new Handler(Looper.getMainLooper());
        init(context);
    }

    private void init(Context context) {
        this.mInflater = LayoutInflater.from(context);
        setLayoutResource(R.layout.navbar_gesture_carousel_preference);
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onBindViewHolder() mNeedAutoPlay = " + this.mNeedAutoPlay);
        initView(preferenceViewHolder.itemView);
        this.mViewPagerIndex = 0;
        if (this.mNeedAutoPlay) {
            this.mHandler.removeCallbacksAndMessages(null);
            this.mHandler.postDelayed(new $$Lambda$GestureCarouselPreference$c4TQxdHCgWbQ8COdR7PbR5Ck5o(this), 100L);
            this.mNeedAutoPlay = false;
        } else {
            CarouselViewPager carouselViewPager = this.mViewPager;
            if (carouselViewPager != null) {
                carouselViewPager.setCurrentItem(this.mViewPagerIndex);
            }
        }
    }

    private void initView(View view) {
        this.mViews.clear();
        boolean z = CommonSettingsValueProxy.getAccessibleColorSettingOnState(getContext()) == 1;
        for (int i = 0; i < 4; i++) {
            View viewInflate = this.mInflater.inflate(R.layout.navbar_gesture_guide_view, (ViewGroup) null);
            EffectiveAnimationView effectiveAnimationView = (EffectiveAnimationView) viewInflate.findViewById(R.id.GuideAnimation);
            if (32 == (getContext().getResources().getConfiguration().uiMode & 48)) {
                effectiveAnimationView.setAnimation(CAROUSEL_JSON_DARK[i]);
                effectiveAnimationView.setImageAssetsFolder(CAROUSEL_IMG_FOLDER_DARK[i]);
                effectiveAnimationView.setForceDarkAllowed(false);
            } else {
                effectiveAnimationView.setAnimation(z ? CAROUSEL_ACCESSIBLE_JSON[i] : CAROUSEL_JSON[i]);
                effectiveAnimationView.setImageAssetsFolder(z ? CAROUSEL_IMG_ACCESSIBLE_FOLDER[i] : CAROUSEL_IMG_FOLDER[i]);
            }
            effectiveAnimationView.setRepeatMode(1);
            effectiveAnimationView.setRepeatCount(-1);
            ((TextView) viewInflate.findViewById(R.id.GuideTitle)).setText(CAROUSEL_TITLE_ID[i]);
            ((TextView) viewInflate.findViewById(R.id.GuideDesc)).setText(CAROUSEL_DESC_ID[i]);
            this.mViews.add(viewInflate);
        }
        this.mPageAdapter = new CarouselPagerAdapter(this.mViews);
        this.mViewPager = (CarouselViewPager) view.findViewById(R.id.guide_viewpager);
        this.mViewPager.setOnPageChangeListener(this);
        this.mViewPager.setViewChangedListener(this);
        CarouselViewPager carouselViewPager = this.mViewPager;
        carouselViewPager.setNestedParent((ViewGroup) carouselViewPager.getParent());
        this.mViewPager.setAdapter(this.mPageAdapter);
        this.mViewPager.setOffscreenPageLimit(3);
        this.mIndicator = (ColorPageIndicator) view.findViewById(R.id.color_page_indicator);
        this.mIndicator.setDotsCount(4);
        this.mIndicator.setOnDotClickListener(new ColorPageIndicator.OnIndicatorDotClickListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$GestureCarouselPreference$m4BR6fV9Uqi0-k8oqOxeLg-Vcik
            @Override // color.support.v7.widget.pageindicator.ColorPageIndicator.OnIndicatorDotClickListener
            public final void onClick(int i2) {
                this.f$0.lambda$initView$0$GestureCarouselPreference(i2);
            }
        });
    }

    public /* synthetic */ void lambda$initView$0$GestureCarouselPreference(int i) {
        this.mViewPager.setCurrentItem(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playAnimation() {
        View view;
        List<View> list = this.mViews;
        if (list == null || this.mViewPager == null || (view = list.get(this.mViewPagerIndex)) == null) {
            return;
        }
        this.mViewPager.setCurrentItem(this.mViewPagerIndex);
        EffectiveAnimationView effectiveAnimationView = (EffectiveAnimationView) view.findViewById(R.id.GuideAnimation);
        this.mHandler.removeCallbacksAndMessages(null);
        this.mHandler.postDelayed(new $$Lambda$GestureCarouselPreference$c4TQxdHCgWbQ8COdR7PbR5Ck5o(this), effectiveAnimationView.getDuration());
        effectiveAnimationView.playAnimation();
        this.mViewPagerIndex = (this.mViewPagerIndex + 1) % this.mViews.size();
    }

    public void startAnimation() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "startAnimation");
        this.mNeedAutoPlay = true;
    }

    public void stopAnimation() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "stopAnimation");
        this.mHandler.removeCallbacksAndMessages(null);
        List<View> list = this.mViews;
        if (list == null || list.size() <= 0) {
            return;
        }
        for (int i = 0; i < this.mViews.size(); i++) {
            View view = this.mViews.get(i);
            if (view != null) {
                ((EffectiveAnimationView) view.findViewById(R.id.GuideAnimation)).cancelAnimation();
            }
        }
        this.mIndicator.onPageSelected(0);
    }

    public void onPageSelected(int i) {
        ColorPageIndicator colorPageIndicator = this.mIndicator;
        if (colorPageIndicator != null) {
            colorPageIndicator.onPageSelected(i);
        }
        List<View> list = this.mViews;
        if (list == null || list.size() < i) {
            return;
        }
        for (int i2 = 0; i2 < this.mViews.size(); i2++) {
            View view = this.mViews.get(i2);
            if (view != null) {
                EffectiveAnimationView effectiveAnimationView = (EffectiveAnimationView) view.findViewById(R.id.GuideAnimation);
                this.mHandler.removeCallbacksAndMessages(null);
                if (i2 == i) {
                    effectiveAnimationView.playAnimation();
                } else {
                    effectiveAnimationView.cancelAnimation();
                }
            }
        }
    }

    public void onPageScrolled(int i, float f, int i2) {
        this.mIndicator.onPageScrolled(i, f, i2);
    }

    public void onPageScrollStateChanged(int i) {
        this.mIndicator.onPageScrollStateChanged(i);
    }

    @Override // com.coloros.systemui.navbar.settings.CarouselViewPager.OnViewChangedListener
    public void onViewMoved() {
        this.mHandler.removeCallbacksAndMessages(null);
    }

    public class CarouselPagerAdapter extends ColorPagerAdapter {
        private List<View> mViews = new ArrayList();

        public boolean isViewFromObject(View view, Object obj) {
            return view == obj;
        }

        public CarouselPagerAdapter(List<View> list) {
            this.mViews.addAll(list);
        }

        public Object instantiateItem(ViewGroup viewGroup, int i) {
            viewGroup.addView(this.mViews.get(i));
            return this.mViews.get(i);
        }

        public int getCount() {
            return this.mViews.size();
        }

        public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
            if (viewGroup.getChildCount() > 0) {
                viewGroup.removeView(this.mViews.get(i));
            } else {
                super.destroyItem(viewGroup, i, obj);
            }
        }
    }
}
