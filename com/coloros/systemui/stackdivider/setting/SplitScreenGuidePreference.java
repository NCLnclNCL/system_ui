package com.coloros.systemui.stackdivider.setting;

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
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenGuidePreference extends ColorPreference implements ColorViewPager.OnPageChangeListener {
    private static final float BIG_FONT_THRESHOLD = 1.25f;
    private static final int DELAY = 100;
    private static final int[] DESC_ID = {R.string.oppo_setting_split_screen_user_guide_tips_trible_finger, R.string.oppo_setting_split_screen_user_guide_tips_long_click, R.string.oppo_setting_split_screen_user_guide_tips_pull_click, R.string.oppo_setting_split_screen_user_guide_tips_side_bar};
    private static final String[] JSON_FILE = {"split_screen_setting_guide_finger.json", "split_screen_setting_guide_long_click.json", "split_screen_setting_guide_pull_click.json", "split_screen_setting_guide_side_bar.json"};
    private static final int PAGE_NUM = 4;
    private static final String TAG = "SplitScreenGuidePreference";
    private Context mContext;
    private Handler mHandler;
    private ColorPageIndicator mIndicator;
    private LayoutInflater mInflater;
    private GuidePagerAdapter mPageAdapter;
    private ColorDecoratorViewPager mViewPager;
    private List<View> mViews;

    public SplitScreenGuidePreference(Context context) {
        this(context, null);
    }

    public SplitScreenGuidePreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public SplitScreenGuidePreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mViews = new ArrayList();
        this.mViewPager = null;
        this.mPageAdapter = null;
        this.mContext = null;
        this.mHandler = new Handler(Looper.getMainLooper());
        this.mInflater = LayoutInflater.from(context);
        this.mContext = context;
        init();
    }

    private void init() {
        setLayoutResource(R.layout.oppo_split_screen_guide_preference);
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        initView(preferenceViewHolder);
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.stackdivider.setting.-$$Lambda$SplitScreenGuidePreference$q7a3OHFhRGiEpadsQnaXjsCIsmI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.playAnimation();
            }
        }, 100L);
    }

    private void initView(PreferenceViewHolder preferenceViewHolder) {
        String str = 32 == (this.mContext.getResources().getConfiguration().uiMode & 48) ? "split_screen_dark" : "split_screen_normal";
        this.mIndicator = (ColorPageIndicator) preferenceViewHolder.findViewById(R.id.guide_indicator);
        this.mViews.clear();
        for (int i = 0; i < 4; i++) {
            View viewInflate = this.mInflater.inflate(R.layout.oppo_page_guide_view, (ViewGroup) null);
            EffectiveAnimationView effectiveAnimationView = (EffectiveAnimationView) viewInflate.findViewById(R.id.GuidePicture);
            effectiveAnimationView.setAnimation(str + "/" + JSON_FILE[i]);
            effectiveAnimationView.setImageAssetsFolder(str);
            effectiveAnimationView.setRepeatMode(1);
            effectiveAnimationView.setRepeatCount(-1);
            ((TextView) viewInflate.findViewById(R.id.GuideText)).setText(DESC_ID[i]);
            this.mViews.add(viewInflate);
        }
        this.mPageAdapter = new GuidePagerAdapter(this.mViews);
        this.mViewPager = (ColorDecoratorViewPager) preferenceViewHolder.findViewById(R.id.guide_viewpager);
        this.mViewPager.setOnPageChangeListener(this);
        ColorDecoratorViewPager colorDecoratorViewPager = this.mViewPager;
        colorDecoratorViewPager.setNestedParent((ViewGroup) colorDecoratorViewPager.getParent());
        this.mViewPager.setAdapter(this.mPageAdapter);
        if (getContext().getResources().getConfiguration().fontScale > BIG_FONT_THRESHOLD) {
            ViewGroup.LayoutParams layoutParams = this.mViewPager.getLayoutParams();
            layoutParams.height = getContext().getResources().getDimensionPixelOffset(R.dimen.oppo_split_screen_guide_height_in_big_font);
            this.mViewPager.setLayoutParams(layoutParams);
        }
        this.mIndicator.setDotsCount(this.mPageAdapter.getCount());
        this.mIndicator.setOnDotClickListener(new ColorPageIndicator.OnIndicatorDotClickListener() { // from class: com.coloros.systemui.stackdivider.setting.SplitScreenGuidePreference.1
            @Override // color.support.v7.widget.pageindicator.ColorPageIndicator.OnIndicatorDotClickListener
            public void onClick(int i2) {
                SplitScreenGuidePreference.this.mViewPager.setCurrentItem(i2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playAnimation() {
        View view = this.mViews.get(0);
        if (view != null) {
            ((EffectiveAnimationView) view.findViewById(R.id.GuidePicture)).playAnimation();
        }
    }

    public void stopAnimation() {
        this.mHandler.removeCallbacksAndMessages(null);
        if (this.mViews.size() > 0) {
            for (int i = 0; i < this.mViews.size(); i++) {
                View view = this.mViews.get(i);
                if (view != null) {
                    ((EffectiveAnimationView) view.findViewById(R.id.GuidePicture)).cancelAnimation();
                }
            }
        }
    }

    public void onPageSelected(int i) {
        this.mIndicator.onPageSelected(i);
        if (this.mViews.size() >= i) {
            for (int i2 = 0; i2 < this.mViews.size(); i2++) {
                View view = this.mViews.get(i2);
                if (view != null) {
                    EffectiveAnimationView effectiveAnimationView = (EffectiveAnimationView) view.findViewById(R.id.GuidePicture);
                    if (i2 == i) {
                        effectiveAnimationView.playAnimation();
                    } else {
                        effectiveAnimationView.pauseAnimation();
                    }
                }
            }
        }
    }

    public void onPageScrolled(int i, float f, int i2) {
        this.mIndicator.onPageScrolled(i, f, i2);
        if (i == 0 && f == 0.0f && i2 == 0) {
            this.mIndicator.setCurrentPosition(i);
        }
    }

    public void onPageScrollStateChanged(int i) {
        this.mIndicator.onPageScrollStateChanged(i);
    }

    public class GuidePagerAdapter extends ColorPagerAdapter {
        private List<View> mViews = new ArrayList();

        public boolean isViewFromObject(View view, Object obj) {
            return view == obj;
        }

        public GuidePagerAdapter(List<View> list) {
            this.mViews.addAll(list);
        }

        public Object instantiateItem(ViewGroup viewGroup, int i) {
            ((ColorViewPager) viewGroup).addView(this.mViews.get(i));
            return this.mViews.get(i);
        }

        public int getCount() {
            return this.mViews.size();
        }

        public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
            if (viewGroup.getChildCount() > 0) {
                ((ColorViewPager) viewGroup).removeView(this.mViews.get(i));
            } else {
                super.destroyItem(viewGroup, i, obj);
            }
        }

        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
        }
    }
}
