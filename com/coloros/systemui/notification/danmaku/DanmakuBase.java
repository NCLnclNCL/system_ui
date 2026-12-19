package com.coloros.systemui.notification.danmaku;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.systemui.notification.smallApp.SmallApp;

/* JADX INFO: loaded from: classes2.dex */
public class DanmakuBase extends LinearLayout {
    private static final String TAG = "DanmakuBase";
    private int mBgDrawable;
    private ImageView mImIcon;
    private boolean mIsPre;
    private String mPackageName;
    private Resources mResources;
    private int mRow;
    private boolean mShow;
    private StrokeTextView mTvContent;
    private StrokeTextView mTvTitle;

    public DanmakuBase(Context context) {
        this(context, null);
    }

    public DanmakuBase(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mResources = context.getResources();
        this.mPackageName = context.getPackageName();
        this.mBgDrawable = this.mResources.getIdentifier("notification_damaku_base_bg", "drawable", this.mPackageName);
        View viewInflate = LayoutInflater.from(context).inflate(this.mResources.getIdentifier("notification_danmaku_base", "layout", this.mPackageName), (ViewGroup) null);
        addView(viewInflate);
        this.mImIcon = (ImageView) viewInflate.findViewById(this.mResources.getIdentifier(SmallApp.ICON, "id", this.mPackageName));
        this.mTvTitle = (StrokeTextView) viewInflate.findViewById(this.mResources.getIdentifier(ColorSearchIndexablesContract.RawData.COLUMN_TITLE, "id", this.mPackageName));
        this.mTvContent = (StrokeTextView) viewInflate.findViewById(this.mResources.getIdentifier("content", "id", this.mPackageName));
    }

    public void setTitle(String str) {
        this.mTvTitle.setText(str);
    }

    public void setContent(String str) {
        this.mTvContent.setText(str);
    }

    public void setIcon(Drawable drawable) {
        this.mImIcon.setImageDrawable(drawable);
    }

    public void setBackground(boolean z) {
        if (z) {
            setBackground(this.mResources.getDrawable(this.mBgDrawable, null));
        } else {
            setBackground((Drawable) null);
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        measureChild(this.mImIcon, i, i2);
        measureChild(this.mTvTitle, i, i2);
        measureChild(this.mTvContent, i, i2);
        super.onMeasure(i, i2);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
    }

    public void setRow(int i) {
        this.mRow = i;
    }

    public int getRow() {
        return this.mRow;
    }

    public void setShow(boolean z) {
        this.mShow = z;
    }

    public boolean isShowing() {
        return this.mShow;
    }

    public boolean isPreviewBase() {
        return this.mIsPre;
    }

    public void setPre(boolean z) {
        this.mIsPre = z;
    }
}
