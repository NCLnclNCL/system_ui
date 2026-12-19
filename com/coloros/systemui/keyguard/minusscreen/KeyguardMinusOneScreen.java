package com.coloros.systemui.keyguard.minusscreen;

import android.content.Context;
import android.view.View;
import androidx.viewpager.widget.ViewPager;
import com.coloros.systemui.keyguard.slider.IKeyguardSliderPager;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardMinusOneScreen extends View implements IKeyguardSliderPager {
    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void attached() {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void detached() {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int direction() {
        return 0;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public View getView() {
        return this;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void hide() {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrollStateChanged(int i) {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrolled(float f, int i) {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageSelected(boolean z) {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int pagerType() {
        return 101;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public boolean readyToShow() {
        return true;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void show() {
    }

    public KeyguardMinusOneScreen(Context context) {
        super(context);
        init();
    }

    private void init() {
        ViewPager.LayoutParams layoutParams = new ViewPager.LayoutParams();
        setBackgroundColor(-16776961);
        setLayoutParams(layoutParams);
        setTag(Integer.valueOf(pagerType()));
    }
}
