package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.SystemProperties;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialMessageView extends LinearLayout implements View.OnClickListener {
    private static final float CONSTANT_FLOAT_1 = 1.0f;
    private static final int RESOLUTION_BASE_VALUE = 1080;
    private static final String TAG = "PictorialMessageView";
    private ActivityStarter mActivityStarter;
    private int mAdTagMargin;
    private TextView mAdTagTextView;
    private double mBaseDisplayScreenWidth;
    private StateListDrawable mClickMoreDrawable;
    private int mClickMoreMargin;
    private TextView mClickMoreTextView;
    private int mClickMoreWidth;
    private String mContentString;
    private PictorialWallpaperInfo mCurrentInfo;
    private int mDescribeMaxLength;
    private int mFirstContentMaxWidth;
    private boolean mIsHide;
    private int mPaddingLeftRight;
    private double mPhysicScreenWidth;
    private PictorialMediator mPictorialMediator;
    private QuickAppRouter.QuickAppOpenCallback mQuickAppOpenCallback;
    private String mSpace;
    private TextView mTvDescribeContent;
    private KeyguardUpdateMonitor mUpdateMonitor;

    private boolean isRTL() {
        return false;
    }

    public PictorialMessageView(Context context) {
        this(context, null);
    }

    public PictorialMessageView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public PictorialMessageView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, -1, -1);
    }

    public PictorialMessageView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i, i2);
        this.mQuickAppOpenCallback = new QuickAppRouter.QuickAppOpenCallback() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMessageView.1
            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.QuickAppRouter.QuickAppOpenCallback
            public void onSuccess() {
                KgdLogUtil.normal(PictorialMessageView.TAG, "onSuccess");
                PictorialMessageView.this.mPictorialMediator.actionOpenQuickApp(PictorialMessageView.this.mCurrentInfo, 1);
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.QuickAppRouter.QuickAppOpenCallback
            public void onFailed() {
                KgdLogUtil.normal(PictorialMessageView.TAG, "onFailed");
                PictorialMessageView.this.mPictorialMediator.actionOpenQuickApp(PictorialMessageView.this.mCurrentInfo, 0);
            }
        };
        init(context);
    }

    private void init(Context context) {
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mPictorialMediator = PictorialMediator.getInstance(this.mContext);
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        initViews();
        initData();
        initInLowScreenFingerPrint();
    }

    private void initViews() {
        this.mAdTagTextView = (TextView) findViewById(R.id.ad_tag_text);
        this.mTvDescribeContent = (TextView) findViewById(R.id.tv_describe_content);
        this.mClickMoreTextView = (TextView) findViewById(R.id.click_more_text);
        this.mClickMoreTextView.setOnClickListener(this);
    }

    private void initData() {
        Resources resources = getContext().getResources();
        this.mClickMoreMargin = (int) resources.getDimension(R.dimen.kgd_pictorial_click_more_view_margin_start);
        this.mPaddingLeftRight = (int) resources.getDimension(R.dimen.kgd_pictorial_click_more_padding_left_right);
        this.mAdTagMargin = (int) resources.getDimension(R.dimen.kgd_pictorial_message_ad_margin_end);
        this.mSpace = this.mContext.getString(R.string.kgd_pictorial_space);
        this.mBaseDisplayScreenWidth = ScreenSizeHelper.getInstance(this.mContext).getBaseDisplayWidthSize();
        this.mPhysicScreenWidth = ScreenSizeHelper.getInstance(this.mContext).getStableDisplayWidthSize();
        this.mDescribeMaxLength = (int) ((this.mBaseDisplayScreenWidth - ((double) resources.getDimension(R.dimen.keyguard_affordance_width))) - ((double) resources.getDimension(R.dimen.kgd_pictorial_content_margin_left)));
    }

    private void initInLowScreenFingerPrint() {
        Resources resources = getContext().getResources();
        if (isLowScreenFingerPrint()) {
            this.mTvDescribeContent.setTextSize(resources.getDimension(R.dimen.kgd_pictorial_text_size_small));
        }
    }

    private boolean isLowScreenFingerPrint() {
        try {
            String str = SystemProperties.get(AodConstants.AOD_FINGERPRINT_ICON_LOCATION);
            KgdLogUtil.normal(TAG, "iconlocation =" + str);
            return Integer.parseInt(str) < 278;
        } catch (Exception unused) {
            return false;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view != null && view.getId() == R.id.click_more_text) {
            clickDetail(PictorialUtils.ACTION_MORE);
        }
    }

    public void applyWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo, boolean z) {
        if (keyguardWallpaperInfo == null) {
            setGoneAndClearState();
            return;
        }
        if (!keyguardWallpaperInfo.isPictorialType()) {
            setGoneAndClearState();
            return;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = (PictorialWallpaperInfo) keyguardWallpaperInfo;
        if (PictorialUtils.isSameImage(pictorialWallpaperInfo, this.mCurrentInfo) && !z) {
            KgdLogUtil.normal(TAG, "applyWallpaperChange is same info, no need to update!");
            return;
        }
        this.mCurrentInfo = pictorialWallpaperInfo;
        setVisibility(0);
        applyContentView(pictorialWallpaperInfo);
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCurrentInfo;
        if (pictorialWallpaperInfo == null) {
            super.setVisibility(8);
        } else if (!pictorialWallpaperInfo.isPictorialType()) {
            super.setVisibility(8);
        } else {
            super.setVisibility(i);
        }
    }

    private void setGoneAndClearState() {
        setVisibility(8);
        this.mCurrentInfo = null;
        this.mContentString = null;
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
    }

    private void applyContentView(PictorialWallpaperInfo pictorialWallpaperInfo) {
        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(pictorialWallpaperInfo.getTextTitle())) {
            sb.append(pictorialWallpaperInfo.getTextTitle());
            sb.append(this.mSpace);
        }
        if (!TextUtils.isEmpty(pictorialWallpaperInfo.getTextContent())) {
            sb.append(pictorialWallpaperInfo.getTextContent());
        }
        this.mTvDescribeContent.setTextColor(pictorialWallpaperInfo.getContentColor());
        this.mTvDescribeContent.setTextSize(0, pictorialWallpaperInfo.getContentSize());
        this.mClickMoreTextView.setTextColor(pictorialWallpaperInfo.getMoreButtonColor());
        this.mClickMoreTextView.setTextSize(0, pictorialWallpaperInfo.getMoreButtonSize());
        initClickMoreBgDrawable();
        this.mClickMoreTextView.setBackground(this.mClickMoreDrawable);
        updateTextView(sb.toString(), pictorialWallpaperInfo);
    }

    private SpannableString getContentSpannableString(String str, PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (TextUtils.isEmpty(str)) {
            return new SpannableString("");
        }
        int length = str.length();
        SpannableString spannableString = new SpannableString(str);
        String textTitle = pictorialWallpaperInfo.getTextTitle();
        if (!TextUtils.isEmpty(textTitle)) {
            spannableString.setSpan(new ForegroundColorSpan(pictorialWallpaperInfo.getTitleColor()), 0, Math.min(textTitle.length(), length), 17);
            spannableString.setSpan(new AbsoluteSizeSpan(pictorialWallpaperInfo.getTitleSize()), 0, Math.min(textTitle.length(), length), 17);
        }
        return spannableString;
    }

    private void updateTextView(String str, PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (TextUtils.isEmpty(str)) {
            this.mContentString = null;
            return;
        }
        this.mContentString = str;
        updateAdTagView(pictorialWallpaperInfo);
        setDescribeText();
    }

    private void setDescribeText() {
        if (TextUtils.isEmpty(this.mContentString) || this.mCurrentInfo == null) {
            return;
        }
        TextPaint paint = this.mTvDescribeContent.getPaint();
        if (paint == null) {
            KgdLogUtil.wraning(TAG, "text paint is null, why?");
            return;
        }
        paint.setTextSize(this.mTvDescribeContent.getTextSize());
        this.mTvDescribeContent.setText(getContentSpannableString(this.mContentString, this.mCurrentInfo));
        LogUtil.internal(LogUtil.TAG_KEYGUARD, TAG, "mCurrentInfo = " + this.mCurrentInfo + "\n, content.length() = " + this.mContentString.length() + "\n, mAdTagTextView.getMeasuredWidth() = " + this.mAdTagTextView.getMeasuredWidth());
        updateViewsLp(this.mCurrentInfo);
    }

    private void updateViewsLp(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        if (pictorialWallpaperInfo.getClickDetailIntent() == null || TextUtils.isEmpty(pictorialWallpaperInfo.getClickText())) {
            this.mClickMoreTextView.setVisibility(8);
            this.mClickMoreWidth = 0;
        } else {
            int intExtra = pictorialWallpaperInfo.getClickDetailIntent().getIntExtra("type", -1);
            if (((intExtra == 3 || intExtra == 2) && ChildrenModeObserver.getInstance().isChildrenMode()) || FocusModeSettingsObserver.getsInstance().isFocusMode()) {
                this.mClickMoreTextView.setVisibility(8);
                this.mClickMoreWidth = 0;
            } else {
                this.mClickMoreTextView.setVisibility(0);
                this.mClickMoreTextView.setText(pictorialWallpaperInfo.getClickText());
                if (this.mBaseDisplayScreenWidth >= 1080.0d) {
                    this.mBaseDisplayScreenWidth = 1080.0d;
                }
                this.mClickMoreWidth = (int) (((this.mPhysicScreenWidth / this.mBaseDisplayScreenWidth) * ((double) this.mClickMoreTextView.getPaint().measureText(pictorialWallpaperInfo.getClickText()))) + ((double) (this.mPaddingLeftRight * 2)));
            }
        }
        this.mFirstContentMaxWidth = getMeasuredWidth() != 0 ? getMeasuredWidth() : this.mDescribeMaxLength;
        if (this.mAdTagTextView.getVisibility() == 0) {
            this.mFirstContentMaxWidth = (this.mFirstContentMaxWidth - this.mAdTagMargin) - this.mAdTagTextView.getMeasuredWidth();
        }
        if (this.mClickMoreTextView.getVisibility() == 0) {
            this.mFirstContentMaxWidth = (this.mFirstContentMaxWidth - this.mClickMoreWidth) - this.mClickMoreMargin;
        }
        ((LinearLayout.LayoutParams) this.mTvDescribeContent.getLayoutParams()).width = -2;
        this.mTvDescribeContent.setMaxWidth(this.mFirstContentMaxWidth);
    }

    private void updateAdTagView(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo.isAd() && !TextUtils.isEmpty(pictorialWallpaperInfo.getCopyrightDesc())) {
            this.mAdTagTextView.setVisibility(0);
            this.mAdTagTextView.setText(pictorialWallpaperInfo.getCopyrightDesc());
        } else {
            this.mAdTagTextView.setVisibility(8);
        }
    }

    private void initClickMoreBgDrawable() {
        if (this.mCurrentInfo == null) {
            return;
        }
        this.mClickMoreDrawable = new StateListDrawable();
        Drawable moreButtonBg = this.mCurrentInfo.getMoreButtonBg();
        Drawable moreButtonPressedBg = this.mCurrentInfo.getMoreButtonPressedBg();
        if (moreButtonBg == null || moreButtonPressedBg == null) {
            return;
        }
        this.mClickMoreDrawable.addState(new int[]{android.R.attr.state_pressed}, moreButtonPressedBg);
        this.mClickMoreDrawable.addState(new int[]{-16842919}, moreButtonBg);
    }

    public void clickDetail(String str) {
        if (isForbidClick()) {
            KgdLogUtil.normal(TAG, "clickDetail : isForbidClick, return");
            return;
        }
        PictorialWallpaperInfo pictorialWallpaperInfo = this.mCurrentInfo;
        if (pictorialWallpaperInfo == null || pictorialWallpaperInfo.getClickDetailIntent() == null) {
            return;
        }
        actionClickDetail(this.mCurrentInfo, str);
    }

    private void actionClickDetail(PictorialWallpaperInfo pictorialWallpaperInfo, String str) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        int intExtra = pictorialWallpaperInfo.getClickDetailIntent().getIntExtra("type", -1);
        if (intExtra != 1) {
            if (intExtra == 2) {
                this.mPictorialMediator.notifyPictorialFinish(false);
                PictorialUtils.openQuickApp(getContext(), this.mActivityStarter, pictorialWallpaperInfo, this.mQuickAppOpenCallback);
                this.mPictorialMediator.clickDetail(this.mCurrentInfo, intExtra);
                return;
            } else if (intExtra != 3) {
                return;
            }
        }
        this.mPictorialMediator.notifyPictorialFinish(false);
        PictorialUtils.seePictorialDetails(getContext(), pictorialWallpaperInfo.getClickDetailIntent(), this.mActivityStarter);
        this.mPictorialMediator.clickDetail(this.mCurrentInfo, intExtra);
    }

    private boolean isForbidClick() {
        if (getAlpha() != 1.0f) {
            KgdLogUtil.normal(TAG, "isForbidClick : alpha is not 1, return");
            return true;
        }
        if (this.mUpdateMonitor.isKeyguardOccluded()) {
            KgdLogUtil.normal(TAG, "isForbidClick : isOccluded state, return");
            return true;
        }
        if (!this.mIsHide) {
            return false;
        }
        KgdLogUtil.normal(TAG, "isForbidClick is Hide, return");
        return true;
    }

    public void reset() {
        setAlpha(1.0f);
    }

    public void destroy() {
        this.mCurrentInfo = null;
        this.mContentString = null;
        this.mIsHide = false;
    }

    public void hide() {
        this.mIsHide = true;
    }

    public void show() {
        this.mIsHide = false;
    }
}
