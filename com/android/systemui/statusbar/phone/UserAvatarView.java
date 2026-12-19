package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import com.android.settingslib.drawable.UserIconDrawable;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class UserAvatarView extends View {
    private final UserIconDrawable mDrawable;

    public UserAvatarView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mDrawable = new UserIconDrawable();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.UserAvatarView, i, i2);
        int indexCount = typedArrayObtainStyledAttributes.getIndexCount();
        for (int i3 = 0; i3 < indexCount; i3++) {
            int index = typedArrayObtainStyledAttributes.getIndex(i3);
            if (index == 1) {
                setAvatarPadding(typedArrayObtainStyledAttributes.getDimension(index, 0.0f));
            } else if (index == 6) {
                setFrameWidth(typedArrayObtainStyledAttributes.getDimension(index, 0.0f));
            } else if (index == 5) {
                setFramePadding(typedArrayObtainStyledAttributes.getDimension(index, 0.0f));
            } else if (index == 4) {
                setFrameColor(typedArrayObtainStyledAttributes.getColorStateList(index));
            } else if (index == 2) {
                setBadgeDiameter(typedArrayObtainStyledAttributes.getDimension(index, 0.0f));
            } else if (index == 3) {
                setBadgeMargin(typedArrayObtainStyledAttributes.getDimension(index, 0.0f));
            }
        }
        typedArrayObtainStyledAttributes.recycle();
        setBackground(this.mDrawable);
    }

    public UserAvatarView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public UserAvatarView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public UserAvatarView(Context context) {
        this(context, null);
    }

    @Deprecated
    public void setBitmap(Bitmap bitmap) {
        setAvatar(bitmap);
    }

    public void setFrameColor(ColorStateList colorStateList) {
        this.mDrawable.setFrameColor(colorStateList);
    }

    public void setFrameWidth(float f) {
        this.mDrawable.setFrameWidth(f);
    }

    public void setFramePadding(float f) {
        this.mDrawable.setFramePadding(f);
    }

    public void setAvatarPadding(float f) {
        this.mDrawable.setPadding(f);
    }

    public void setBadgeDiameter(float f) {
        this.mDrawable.setBadgeRadius(f * 0.5f);
    }

    public void setBadgeMargin(float f) {
        this.mDrawable.setBadgeMargin(f);
    }

    public void setAvatar(Bitmap bitmap) {
        this.mDrawable.setIcon(bitmap);
        this.mDrawable.setBadge(null);
    }

    public void setAvatarWithBadge(Bitmap bitmap, int i) {
        this.mDrawable.setIcon(bitmap);
        this.mDrawable.setBadgeIfManagedUser(getContext(), i);
    }

    public void setDrawable(Drawable drawable) {
        if (drawable instanceof UserIconDrawable) {
            throw new RuntimeException("Recursively adding UserIconDrawable");
        }
        this.mDrawable.setIconDrawable(drawable);
        this.mDrawable.setBadge(null);
    }

    public void setDrawableWithBadge(Drawable drawable, int i) {
        if (drawable instanceof UserIconDrawable) {
            throw new RuntimeException("Recursively adding UserIconDrawable");
        }
        this.mDrawable.setIconDrawable(drawable);
        this.mDrawable.setBadgeIfManagedUser(getContext(), i);
    }
}
