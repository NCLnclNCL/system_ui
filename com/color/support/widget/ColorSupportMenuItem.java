package com.color.support.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSupportMenuItem {
    public static final int ITEM_EIGHTH = 7;
    public static final int ITEM_FIFTH = 4;
    public static final int ITEM_FIRST = 0;
    public static final int ITEM_FOURTH = 3;
    public static final int ITEM_NINTH = 8;
    public static final int ITEM_SECOND = 1;
    public static final int ITEM_SEVENTH = 6;
    public static final int ITEM_SIXTH = 5;
    public static final int ITEM_TENTH = 9;
    public static final int ITEM_THIRD = 2;
    private Drawable mBackgroud;
    private Context mContext;
    private Drawable mIcon;
    private OnItemClickListener mOnItemClickListener;
    private String mText;

    public interface OnItemClickListener {
        void onColorMenuItemClick(int i);
    }

    protected ColorSupportMenuItem() {
    }

    public static class Builder {
        private ColorSupportMenuItem mCi = new ColorSupportMenuItem();

        public Builder(Context context) {
            this.mCi.mContext = context;
        }

        public Builder setText(String str) {
            this.mCi.mText = str;
            return this;
        }

        public Builder setText(int i) {
            ColorSupportMenuItem colorSupportMenuItem = this.mCi;
            colorSupportMenuItem.mText = colorSupportMenuItem.getContext().getString(i);
            return this;
        }

        public Builder setIcon(Drawable drawable) {
            this.mCi.mIcon = drawable;
            return this;
        }

        public Builder setIcon(int i) {
            ColorSupportMenuItem colorSupportMenuItem = this.mCi;
            colorSupportMenuItem.mIcon = colorSupportMenuItem.getContext().getResources().getDrawable(i);
            return this;
        }

        public Builder setBackgroud(Drawable drawable) {
            this.mCi.mBackgroud = drawable;
            return this;
        }

        public Builder setBackgroud(int i) {
            ColorSupportMenuItem colorSupportMenuItem = this.mCi;
            colorSupportMenuItem.mBackgroud = colorSupportMenuItem.getContext().getResources().getDrawable(i);
            return this;
        }

        public Builder setOnItemClickListener(OnItemClickListener onItemClickListener) {
            this.mCi.mOnItemClickListener = onItemClickListener;
            return this;
        }

        public ColorSupportMenuItem create() {
            return this.mCi;
        }
    }

    public String getText() {
        return this.mText;
    }

    public void setText(String str) {
        this.mText = str;
    }

    public Drawable getIcon() {
        return this.mIcon;
    }

    public void setIcon(Drawable drawable) {
        this.mIcon = drawable;
    }

    public Drawable getBackgroud() {
        return this.mBackgroud;
    }

    public void setBackgroud(Drawable drawable) {
        this.mBackgroud = drawable;
    }

    public Context getContext() {
        return this.mContext;
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    public OnItemClickListener getOnItemClickListener() {
        return this.mOnItemClickListener;
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.mOnItemClickListener = onItemClickListener;
    }
}
