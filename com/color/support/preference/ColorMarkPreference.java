package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Checkable;
import android.widget.TextView;
import androidx.preference.CheckBoxPreference;
import androidx.preference.PreferenceViewHolder;
import color.support.v7.appcompat.R;
import com.color.support.widget.ColorRoundImageView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorMarkPreference extends CheckBoxPreference {
    public static final int HEAD_MARK = 1;
    public static final int TAIL_MARK = 0;
    private Drawable mDividerDrawable;
    private boolean mHasBorder;
    private boolean mIsEnableClickSpan;
    int mMarkStyle;
    private int mMaxRadius;
    private int mMinRadius;
    private int mRadius;
    private float mScale;
    private boolean mShowDivider;

    public int getBorderRectRadius(int i) {
        return (i == 1 || i == 2 || i != 3) ? 14 : 16;
    }

    public ColorMarkPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i);
        this.mMarkStyle = 0;
        this.mShowDivider = true;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorMarkPreference, i, 0);
        this.mMarkStyle = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorMarkPreference_colorMarkStyle, 0);
        typedArrayObtainStyledAttributes.recycle();
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPreference, i, 0);
        this.mShowDivider = typedArrayObtainStyledAttributes2.getBoolean(R.styleable.ColorPreference_colorShowDivider, this.mShowDivider);
        this.mDividerDrawable = typedArrayObtainStyledAttributes2.getDrawable(R.styleable.ColorPreference_colorDividerDrawable);
        this.mHasBorder = typedArrayObtainStyledAttributes2.getBoolean(R.styleable.ColorPreference_hasBorder, false);
        this.mRadius = typedArrayObtainStyledAttributes2.getDimensionPixelSize(R.styleable.ColorPreference_preference_icon_radius, 14);
        this.mIsEnableClickSpan = typedArrayObtainStyledAttributes2.getBoolean(R.styleable.ColorPreference_colorEnalbeClickSpan, false);
        typedArrayObtainStyledAttributes2.recycle();
        setChecked(true);
        this.mScale = context.getResources().getDisplayMetrics().density;
        float f = this.mScale;
        this.mMinRadius = (int) ((14.0f * f) / 3.0f);
        this.mMaxRadius = (int) ((f * 36.0f) / 3.0f);
    }

    public ColorMarkPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorMarkPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorMarkPreferenceStyle);
    }

    public ColorMarkPreference(Context context) {
        this(context, null);
    }

    public void setMarkStyle(int i) {
        this.mMarkStyle = i;
    }

    public int getMarkStyle() {
        return this.mMarkStyle;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.preference.CheckBoxPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        final TextView textView;
        Drawable drawable;
        super.onBindViewHolder(preferenceViewHolder);
        View viewFindViewById = preferenceViewHolder.findViewById(R.id.color_tail_mark);
        if (viewFindViewById != 0 && (viewFindViewById instanceof Checkable)) {
            if (this.mMarkStyle == 0) {
                viewFindViewById.setVisibility(0);
                ((Checkable) viewFindViewById).setChecked(isChecked());
            } else {
                viewFindViewById.setVisibility(8);
            }
        }
        View viewFindViewById2 = preferenceViewHolder.findViewById(R.id.color_head_mark);
        if (viewFindViewById2 != 0 && (viewFindViewById2 instanceof Checkable)) {
            if (this.mMarkStyle == 1) {
                viewFindViewById2.setVisibility(0);
                ((Checkable) viewFindViewById2).setChecked(isChecked());
            } else {
                viewFindViewById2.setVisibility(8);
            }
        }
        View viewFindViewById3 = preferenceViewHolder.findViewById(android.R.id.icon);
        if (viewFindViewById3 != null && (viewFindViewById3 instanceof ColorRoundImageView)) {
            if (viewFindViewById3.getHeight() != 0 && (drawable = ((ColorRoundImageView) viewFindViewById3).getDrawable()) != null) {
                this.mRadius = drawable.getIntrinsicHeight() / 6;
                int i = this.mRadius;
                int i2 = this.mMinRadius;
                if (i < i2) {
                    this.mRadius = i2;
                } else {
                    int i3 = this.mMaxRadius;
                    if (i > i3) {
                        this.mRadius = i3;
                    }
                }
            }
            ColorRoundImageView colorRoundImageView = (ColorRoundImageView) viewFindViewById3;
            colorRoundImageView.setHasBorder(this.mHasBorder);
            colorRoundImageView.setBorderRectRadius(this.mRadius);
        }
        if (!this.mIsEnableClickSpan || (textView = (TextView) preferenceViewHolder.findViewById(android.R.id.summary)) == null) {
            return;
        }
        textView.setHighlightColor(getContext().getResources().getColor(android.R.color.transparent));
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.preference.ColorMarkPreference.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                int selectionStart = textView.getSelectionStart();
                int selectionEnd = textView.getSelectionEnd();
                int offsetForPosition = textView.getOffsetForPosition(motionEvent.getX(), motionEvent.getY());
                boolean z = selectionStart == selectionEnd || offsetForPosition <= selectionStart || offsetForPosition >= selectionEnd;
                if (actionMasked != 0) {
                    if (actionMasked == 1 || actionMasked == 3) {
                        textView.setPressed(false);
                        textView.postInvalidateDelayed(70L);
                    }
                } else {
                    if (z) {
                        return false;
                    }
                    textView.setPressed(true);
                    textView.invalidate();
                }
                return false;
            }
        });
    }

    public void setShowDivider(boolean z) {
        if (this.mShowDivider != z) {
            this.mShowDivider = z;
            notifyChanged();
        }
    }

    public void setDividerDrawable(Drawable drawable) {
        if (drawable != null) {
            this.mDividerDrawable = drawable;
            notifyChanged();
        }
    }
}
