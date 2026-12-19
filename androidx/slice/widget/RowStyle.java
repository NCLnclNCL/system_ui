package androidx.slice.widget;

import android.content.Context;
import android.content.res.TypedArray;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.view.R;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class RowStyle {
    private int mActionDividerHeight;
    private int mBottomDividerEndPadding;
    private int mBottomDividerStartPadding;
    private int mContentEndPadding;
    private int mContentStartPadding;
    private int mEndItemEndPadding;
    private int mEndItemStartPadding;
    private int mTitleItemEndPadding;

    public RowStyle(Context context, int i) {
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(i, R.styleable.RowStyle);
        try {
            this.mTitleItemEndPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_titleItemEndPadding, -1.0f);
            this.mContentStartPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_contentStartPadding, -1.0f);
            this.mContentEndPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_contentEndPadding, -1.0f);
            this.mEndItemStartPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_endItemStartPadding, -1.0f);
            this.mEndItemEndPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_endItemEndPadding, -1.0f);
            this.mBottomDividerStartPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_bottomDividerStartPadding, -1.0f);
            this.mBottomDividerEndPadding = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_bottomDividerEndPadding, -1.0f);
            this.mActionDividerHeight = (int) typedArrayObtainStyledAttributes.getDimension(R.styleable.RowStyle_actionDividerHeight, -1.0f);
        } finally {
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    public int getTitleItemEndPadding() {
        return this.mTitleItemEndPadding;
    }

    public int getContentStartPadding() {
        return this.mContentStartPadding;
    }

    public int getContentEndPadding() {
        return this.mContentEndPadding;
    }

    public int getEndItemStartPadding() {
        return this.mEndItemStartPadding;
    }

    public int getEndItemEndPadding() {
        return this.mEndItemEndPadding;
    }

    public int getBottomDividerStartPadding() {
        return this.mBottomDividerStartPadding;
    }

    public int getBottomDividerEndPadding() {
        return this.mBottomDividerEndPadding;
    }

    public int getActionDividerHeight() {
        return this.mActionDividerHeight;
    }
}
