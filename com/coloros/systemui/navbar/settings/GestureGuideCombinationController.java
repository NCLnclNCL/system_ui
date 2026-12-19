package com.coloros.systemui.navbar.settings;

import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class GestureGuideCombinationController {
    private static final float ANIM_MAX = 1.0f;
    private static final float ANIM_MIN = -0.5f;
    private static final int DURATION = 500;
    private static final int IMGAE_ALPHA_MAX = 255;
    private ValueAnimator mAnimator;
    private CheckBox mCheckBox;
    private GestureGuideCombinationPreference.ItemInfo mData;
    private ImageView mGuideImage;
    private View.OnClickListener mOnClickListener;
    private ViewGroup mTipContainer;
    private boolean mViewHasShow = true;
    private CompoundButton.OnCheckedChangeListener mOnCheckedChangeListener = new CompoundButton.OnCheckedChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$GestureGuideCombinationController$QepnBmPaNiwBfZjLdjp7-MUqXfI
        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            this.f$0.lambda$new$0$GestureGuideCombinationController(compoundButton, z);
        }
    };

    public /* synthetic */ void lambda$new$0$GestureGuideCombinationController(CompoundButton compoundButton, boolean z) {
        if (compoundButton != null && (compoundButton instanceof CheckBox)) {
            compoundButton.setChecked(this.mData.mIsChecked);
            if (this.mData.mIsChecked) {
                ImageView imageView = this.mGuideImage;
                if (imageView != null) {
                    imageView.setVisibility(0);
                }
                ViewGroup viewGroup = this.mTipContainer;
                if (viewGroup != null) {
                    viewGroup.setVisibility(0);
                    return;
                }
                return;
            }
            ImageView imageView2 = this.mGuideImage;
            if (imageView2 != null) {
                imageView2.setVisibility(8);
            }
            ViewGroup viewGroup2 = this.mTipContainer;
            if (viewGroup2 != null) {
                viewGroup2.setVisibility(8);
            }
        }
    }

    public void setData(GestureGuideCombinationPreference.ItemInfo itemInfo) {
        this.mData = itemInfo;
    }

    public void initView(View view, View.OnClickListener onClickListener) {
        this.mOnClickListener = onClickListener;
        TextView textView = (TextView) view.findViewById(R.id.guide_mode_name);
        TextView textView2 = (TextView) view.findViewById(R.id.supplementary_explanation);
        this.mCheckBox = (CheckBox) view.findViewById(R.id.check_box);
        this.mGuideImage = (ImageView) view.findViewById(R.id.guide_Image);
        this.mTipContainer = (ViewGroup) view.findViewById(R.id.guide_tip_container);
        GestureGuideCombinationPreference.ItemInfo itemInfo = this.mData;
        if (itemInfo != null) {
            textView.setText(itemInfo.mNameRes);
            if (this.mData.mIsChecked && this.mData.mNameRes == R.string.guesture_mode_both_back) {
                textView2.setVisibility(0);
                textView2.setText(R.string.oppo_gesture_up_difference_supplementary_explanation);
            } else {
                textView2.setVisibility(8);
                textView2.setText("");
            }
            this.mCheckBox.setOnClickListener(this.mOnClickListener);
            view.setOnClickListener(this.mOnClickListener);
            view.setTag(this.mCheckBox);
            this.mCheckBox.setOnCheckedChangeListener(this.mOnCheckedChangeListener);
            this.mCheckBox.setTag(view);
            this.mCheckBox.setChecked(this.mData.mIsChecked);
        }
    }

    public void makeViewGone() {
        ImageView imageView;
        if (this.mTipContainer != null && (imageView = this.mGuideImage) != null) {
            imageView.setVisibility(8);
            this.mTipContainer.setVisibility(8);
        }
        this.mViewHasShow = false;
    }

    public void makeViewVisiable() {
        ImageView imageView;
        CheckBox checkBox = this.mCheckBox;
        if (checkBox != null) {
            checkBox.setChecked(this.mData.mIsChecked);
        }
        if (this.mTipContainer != null && (imageView = this.mGuideImage) != null) {
            imageView.setVisibility(0);
            this.mTipContainer.setVisibility(0);
        }
        if (this.mViewHasShow) {
            return;
        }
        this.mViewHasShow = true;
        if (this.mAnimator == null) {
            this.mAnimator = getAnimation();
        }
        if (this.mAnimator.isRunning()) {
            this.mAnimator.cancel();
        }
        this.mAnimator.start();
    }

    private ValueAnimator getAnimation() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(ANIM_MIN, 1.0f);
        valueAnimatorOfFloat.setDuration(500L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$GestureGuideCombinationController$SbOp7y3dWZT2zlWiixcoimXampQ
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getAnimation$1$GestureGuideCombinationController(valueAnimator);
            }
        });
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getAnimation$1$GestureGuideCombinationController(ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        if (fFloatValue > 0.0f) {
            this.mGuideImage.setImageAlpha((int) (255.0f * fFloatValue));
            this.mTipContainer.setAlpha(fFloatValue);
        } else {
            this.mGuideImage.setImageAlpha(0);
            this.mTipContainer.setAlpha(0.0f);
        }
    }
}
