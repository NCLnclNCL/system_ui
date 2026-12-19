package color.support.design.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import androidx.appcompat.widget.TintTypedArray;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes.dex */
public final class TabItem extends View {
    final int mCustomLayout;
    final Drawable mIcon;
    final CharSequence mText;

    public TabItem(Context context) {
        this(context, null);
    }

    public TabItem(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        TintTypedArray tintTypedArrayObtainStyledAttributes = TintTypedArray.obtainStyledAttributes(context, attributeSet, R.styleable.ColorTabItem);
        this.mText = tintTypedArrayObtainStyledAttributes.getText(R.styleable.ColorTabItem_android_text);
        this.mIcon = tintTypedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorTabItem_android_icon);
        this.mCustomLayout = tintTypedArrayObtainStyledAttributes.getResourceId(R.styleable.ColorTabItem_android_layout, 0);
        tintTypedArrayObtainStyledAttributes.recycle();
    }
}
