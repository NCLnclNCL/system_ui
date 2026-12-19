package com.color.support.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSlideMenuItem {
    private Drawable mBackground;
    int[] mBackgroundStyleId;
    private Context mContext;
    private Drawable mIcon;
    private CharSequence mText;
    private int mWidth;

    public void setContentDescription(String str) {
    }

    public ColorSlideMenuItem(Context context, CharSequence charSequence, Drawable drawable) {
        this.mBackgroundStyleId = new int[]{R.drawable.color_slide_delete_background, R.drawable.color_slide_copy_background, R.drawable.color_slide_rename_background};
        this.mWidth = 54;
        this.mContext = context;
        this.mBackground = drawable;
        this.mText = charSequence;
        this.mWidth = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_slideview_menuitem_width);
    }

    public ColorSlideMenuItem(Context context, int i, int i2) {
        this(context, context.getResources().getString(i), context.getResources().getDrawable(i2));
    }

    public ColorSlideMenuItem(Context context, int i, Drawable drawable) {
        this(context, context.getResources().getString(i), drawable);
    }

    public ColorSlideMenuItem(Context context, CharSequence charSequence, int i) {
        this(context, charSequence, context.getResources().getDrawable(i));
    }

    public ColorSlideMenuItem(Context context, int i) {
        this(context, i, R.drawable.color_slide_copy_background);
    }

    public ColorSlideMenuItem(Context context, CharSequence charSequence) {
        this(context, charSequence, R.drawable.color_slide_copy_background);
    }

    public ColorSlideMenuItem(Context context, Drawable drawable) {
        this.mBackgroundStyleId = new int[]{R.drawable.color_slide_delete_background, R.drawable.color_slide_copy_background, R.drawable.color_slide_rename_background};
        this.mWidth = 54;
        this.mContext = context;
        this.mIcon = drawable;
        this.mBackground = context.getResources().getDrawable(R.drawable.color_slide_copy_background);
        this.mText = null;
        this.mWidth = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_slideview_menuitem_width);
    }

    public Drawable getBackground() {
        return this.mBackground;
    }

    public void setBackground(Drawable drawable) {
        this.mBackground = drawable;
    }

    public void setBackground(int i) {
        setBackground(this.mContext.getResources().getDrawable(i));
    }

    public void setBackgroundStyle(int i) {
        setBackground(this.mContext.getResources().getDrawable(this.mBackgroundStyleId[i]));
    }

    public CharSequence getText() {
        return this.mText;
    }

    public void setText(CharSequence charSequence) {
        this.mText = charSequence;
    }

    public void setText(int i) {
        setText(this.mContext.getText(i));
    }

    public void setWidth(int i) {
        this.mWidth = i;
    }

    public int getWidth() {
        return this.mWidth;
    }

    public void setIcon(Drawable drawable) {
        this.mIcon = drawable;
    }

    public void setIcon(int i) {
        this.mIcon = this.mContext.getResources().getDrawable(i);
    }

    public Drawable getIcon() {
        return this.mIcon;
    }
}
