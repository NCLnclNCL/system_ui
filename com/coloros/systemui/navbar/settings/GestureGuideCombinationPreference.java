package com.coloros.systemui.navbar.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import com.android.systemui.R;
import com.color.support.preference.ColorPreference;
import com.coloros.common.feature.FeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class GestureGuideCombinationPreference extends ColorPreference {
    private ItemInfo mData;
    private GestureGuideCombinationController mGestureGuideCombinationController;
    private ImageView mGuideImage;
    private OnGestureModeChangeListener mListener;
    private View.OnClickListener mOnClickListener;
    private ViewGroup mTipContainer;

    public interface OnGestureModeChangeListener {
        void onGestureModeChange(String str);
    }

    @Override // androidx.preference.Preference
    public boolean isSelectable() {
        return false;
    }

    public void setData(ItemInfo itemInfo, OnGestureModeChangeListener onGestureModeChangeListener) {
        this.mData = itemInfo;
        this.mListener = onGestureModeChangeListener;
        if (FeatureOption.isGestureUpMore()) {
            this.mGestureGuideCombinationController.setData(itemInfo);
        }
    }

    public void setChecked(boolean z) {
        ItemInfo itemInfo = this.mData;
        if (itemInfo != null) {
            itemInfo.mIsChecked = z;
            notifyChanged();
        }
    }

    public GestureGuideCombinationPreference(Context context) {
        this(context, null);
    }

    public GestureGuideCombinationPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mOnClickListener = new View.OnClickListener() { // from class: com.coloros.systemui.navbar.settings.GestureGuideCombinationPreference.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (GestureGuideCombinationPreference.this.mData.mIsChecked) {
                    return;
                }
                if (view instanceof CheckBox) {
                    Object tag = view.getTag();
                    if (tag instanceof View) {
                        ((View) tag).setClickable(false);
                    }
                    CheckBox checkBox = (CheckBox) view;
                    checkBox.setChecked(true);
                    checkBox.setClickable(false);
                    GestureGuideCombinationPreference.this.mData.mIsChecked = true;
                    if (GestureGuideCombinationPreference.this.mListener != null) {
                        GestureGuideCombinationPreference.this.mListener.onGestureModeChange(GestureGuideCombinationPreference.this.mData.mKey);
                        return;
                    }
                    return;
                }
                view.setClickable(false);
                Object tag2 = view.getTag();
                if (tag2 instanceof CheckBox) {
                    CheckBox checkBox2 = (CheckBox) tag2;
                    checkBox2.setChecked(true);
                    checkBox2.setClickable(false);
                    GestureGuideCombinationPreference.this.mData.mIsChecked = true;
                    if (GestureGuideCombinationPreference.this.mListener != null) {
                        GestureGuideCombinationPreference.this.mListener.onGestureModeChange(GestureGuideCombinationPreference.this.mData.mKey);
                    }
                }
            }
        };
        if (FeatureOption.isGestureUpMore()) {
            this.mGestureGuideCombinationController = new GestureGuideCombinationController();
            setLayoutResource(R.layout.navbar_navigation_gesture_guide_item_shippedversion_below_os7);
        } else {
            setLayoutResource(R.layout.navbar_navigation_gesture_guide_item);
        }
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        initView(preferenceViewHolder.itemView);
    }

    private void initView(View view) {
        if (view == null) {
            return;
        }
        if (view.getParent() != null) {
            ((ViewGroup) view.getParent()).setMotionEventSplittingEnabled(false);
        }
        GestureGuideCombinationController gestureGuideCombinationController = this.mGestureGuideCombinationController;
        if (gestureGuideCombinationController != null) {
            gestureGuideCombinationController.initView(view, this.mOnClickListener);
        } else {
            view.setClickable(false);
        }
        this.mGuideImage = (ImageView) view.findViewById(R.id.guide_Image);
        this.mTipContainer = (ViewGroup) view.findViewById(R.id.guide_tip_container);
        ItemInfo itemInfo = this.mData;
        if (itemInfo != null) {
            this.mGuideImage.setImageResource(itemInfo.mImageRes);
            this.mGuideImage.setSelected(this.mData.mIsChecked);
            if (this.mData.mIsChecked) {
                GestureGuideCombinationController gestureGuideCombinationController2 = this.mGestureGuideCombinationController;
                if (gestureGuideCombinationController2 != null) {
                    gestureGuideCombinationController2.makeViewVisiable();
                } else {
                    this.mGuideImage.setVisibility(0);
                    this.mTipContainer.setVisibility(0);
                }
            } else {
                GestureGuideCombinationController gestureGuideCombinationController3 = this.mGestureGuideCombinationController;
                if (gestureGuideCombinationController3 != null) {
                    gestureGuideCombinationController3.makeViewGone();
                } else {
                    this.mGuideImage.setVisibility(8);
                    this.mTipContainer.setVisibility(8);
                }
            }
            view.setOnClickListener(this.mOnClickListener);
            for (int i = 0; i < this.mData.mTipsRes.length; i++) {
                View childAt = this.mTipContainer.getChildAt(i);
                if (childAt instanceof TextView) {
                    TextView textView = (TextView) childAt;
                    textView.setVisibility(0);
                    textView.setText(this.mData.mTipsRes[i]);
                }
            }
        }
    }

    static final class ItemInfo {
        int mImageRes;
        boolean mIsChecked;
        String mKey;
        int mNameRes;
        int[] mTipsRes;

        ItemInfo(String str, int i, int i2, int[] iArr, boolean z) {
            this.mKey = str;
            this.mNameRes = i;
            this.mImageRes = i2;
            this.mTipsRes = iArr;
            this.mIsChecked = z;
        }
    }
}
