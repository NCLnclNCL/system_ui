package com.coloros.systemui.navbar.settings;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.preference.PreferenceViewHolder;
import com.android.systemui.R;
import com.color.support.preference.ColorPreference;

/* JADX INFO: loaded from: classes2.dex */
public class VirtualKeyCombinationPreference extends ColorPreference {
    private CheckBox mCheckView;
    private boolean mChecked;
    private int mHideIconPosition;
    private int mLeftIcon;
    private ImageView mLeftImage;
    private int mMiddleIcon;
    private ImageView mMiddleImage;
    private int mNavigationKeyLayoutDesc;
    private int mRightIcon;
    private ImageView mRightImage;
    private boolean mShowDivider;

    public VirtualKeyCombinationPreference(Context context) {
        super(context);
        this.mShowDivider = true;
        this.mChecked = false;
        this.mLeftIcon = R.drawable.ic_navbar_recent;
        this.mMiddleIcon = R.drawable.ic_navbar_home;
        this.mRightIcon = R.drawable.ic_navbar_back;
        this.mHideIconPosition = -1;
        this.mNavigationKeyLayoutDesc = R.string.navigation_talkback_back_key_right_desc;
        init();
    }

    public VirtualKeyCombinationPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShowDivider = true;
        this.mChecked = false;
        this.mLeftIcon = R.drawable.ic_navbar_recent;
        this.mMiddleIcon = R.drawable.ic_navbar_home;
        this.mRightIcon = R.drawable.ic_navbar_back;
        this.mHideIconPosition = -1;
        this.mNavigationKeyLayoutDesc = R.string.navigation_talkback_back_key_right_desc;
        init();
    }

    public VirtualKeyCombinationPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mShowDivider = true;
        this.mChecked = false;
        this.mLeftIcon = R.drawable.ic_navbar_recent;
        this.mMiddleIcon = R.drawable.ic_navbar_home;
        this.mRightIcon = R.drawable.ic_navbar_back;
        this.mHideIconPosition = -1;
        this.mNavigationKeyLayoutDesc = R.string.navigation_talkback_back_key_right_desc;
        init();
    }

    private void init() {
        setLayoutResource(R.layout.navbar_navigation_bar_combination_preference);
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        initView(preferenceViewHolder.itemView);
    }

    private void initView(View view) {
        ImageView imageView;
        ImageView imageView2;
        this.mLeftImage = (ImageView) view.findViewById(R.id.preference_icon1);
        this.mMiddleImage = (ImageView) view.findViewById(R.id.preference_icon2);
        this.mRightImage = (ImageView) view.findViewById(R.id.preference_icon3);
        this.mCheckView = (CheckBox) view.findViewById(R.id.preference_check);
        if (this.mLeftImage != null) {
            Drawable drawable = getContext().getDrawable(this.mLeftIcon);
            drawable.setAutoMirrored(true);
            this.mLeftImage.setImageDrawable(drawable);
            this.mLeftImage.setAlpha(1.0f);
        }
        ImageView imageView3 = this.mMiddleImage;
        if (imageView3 != null) {
            imageView3.setImageResource(this.mMiddleIcon);
        }
        if (this.mRightImage != null) {
            Drawable drawable2 = getContext().getDrawable(this.mRightIcon);
            drawable2.setAutoMirrored(true);
            this.mRightImage.setImageDrawable(drawable2);
            this.mRightImage.setAlpha(1.0f);
        }
        CheckBox checkBox = this.mCheckView;
        if (checkBox != null) {
            checkBox.setChecked(this.mChecked);
        }
        View viewFindViewById = view.findViewById(R.id.navigation_key_layout);
        if (viewFindViewById != null) {
            viewFindViewById.setContentDescription(getContext().getString(this.mNavigationKeyLayoutDesc));
        }
        if (this.mHideIconPosition == 0 && (imageView2 = this.mLeftImage) != null) {
            imageView2.setAlpha(0.0f);
        } else {
            if (this.mHideIconPosition != 1 || (imageView = this.mRightImage) == null) {
                return;
            }
            imageView.setAlpha(0.0f);
        }
    }

    @Override // com.color.support.preference.ColorPreference
    public void setShowDivider(boolean z) {
        if (this.mShowDivider != z) {
            this.mShowDivider = z;
            notifyChanged();
        }
    }

    public void setLeftImageIcon(int i) {
        if (this.mLeftIcon != i) {
            this.mLeftIcon = i;
            ImageView imageView = this.mLeftImage;
            if (imageView != null) {
                imageView.setImageResource(this.mLeftIcon);
            }
        }
    }

    public void setMiddleImageIcon(int i) {
        if (this.mMiddleIcon != i) {
            this.mMiddleIcon = i;
            ImageView imageView = this.mMiddleImage;
            if (imageView != null) {
                imageView.setImageResource(this.mMiddleIcon);
            }
        }
    }

    public void setRightImageIcon(int i) {
        if (this.mRightIcon != i) {
            this.mRightIcon = i;
            ImageView imageView = this.mRightImage;
            if (imageView != null) {
                imageView.setImageResource(this.mRightIcon);
            }
        }
    }

    public void setChecked(boolean z) {
        if (this.mChecked != z) {
            this.mChecked = z;
            CheckBox checkBox = this.mCheckView;
            if (checkBox != null) {
                checkBox.setChecked(this.mChecked);
            }
        }
    }

    public void setContentDescription(boolean z) {
        if (z) {
            this.mNavigationKeyLayoutDesc = R.string.navigation_talkback_back_key_right_desc;
        } else {
            this.mNavigationKeyLayoutDesc = R.string.navigation_talkback_back_key_left_desc;
        }
        notifyChanged();
    }

    public void setHideIcon(int i) {
        this.mHideIconPosition = i;
    }
}
