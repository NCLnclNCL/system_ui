package com.android.systemui.qs;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class QSDualTileLabel extends LinearLayout {
    private final Context mContext;
    private final TextView mFirstLine;
    private final ImageView mFirstLineCaret;
    private final int mHorizontalPaddingPx;
    private final TextView mSecondLine;
    private String mText;
    private final Runnable mUpdateText;

    public QSDualTileLabel(Context context) {
        super(context);
        this.mUpdateText = new Runnable() { // from class: com.android.systemui.qs.QSDualTileLabel.2
            @Override // java.lang.Runnable
            public void run() {
                QSDualTileLabel.this.updateText();
            }
        };
        this.mContext = context;
        setOrientation(1);
        this.mHorizontalPaddingPx = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_dual_tile_padding_horizontal);
        this.mFirstLine = initTextView();
        TextView textView = this.mFirstLine;
        int i = this.mHorizontalPaddingPx;
        textView.setPadding(i, 0, i, 0);
        LinearLayout linearLayout = new LinearLayout(this.mContext);
        linearLayout.setPadding(0, 0, 0, 0);
        linearLayout.setOrientation(0);
        linearLayout.setClickable(false);
        linearLayout.setBackground(null);
        linearLayout.addView(this.mFirstLine);
        this.mFirstLineCaret = new ImageView(this.mContext);
        this.mFirstLineCaret.setScaleType(ImageView.ScaleType.MATRIX);
        this.mFirstLineCaret.setClickable(false);
        linearLayout.addView(this.mFirstLineCaret);
        addView(linearLayout, newLinearLayoutParams());
        this.mSecondLine = initTextView();
        TextView textView2 = this.mSecondLine;
        int i2 = this.mHorizontalPaddingPx;
        textView2.setPadding(i2, 0, i2, 0);
        this.mSecondLine.setEllipsize(TextUtils.TruncateAt.END);
        this.mSecondLine.setVisibility(8);
        addView(this.mSecondLine, newLinearLayoutParams());
        addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.systemui.qs.QSDualTileLabel.1
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {
                if (i9 - i7 != i5 - i3) {
                    QSDualTileLabel.this.rescheduleUpdateText();
                }
            }
        });
    }

    private static LinearLayout.LayoutParams newLinearLayoutParams() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 1;
        return layoutParams;
    }

    public void setFirstLineCaret(Drawable drawable) {
        this.mFirstLineCaret.setImageDrawable(drawable);
        if (drawable != null) {
            this.mFirstLine.setMinHeight(drawable.getIntrinsicHeight());
            this.mFirstLine.setPadding(this.mHorizontalPaddingPx, 0, 0, 0);
        }
    }

    private TextView initTextView() {
        TextView textView = new TextView(this.mContext);
        textView.setPadding(0, 0, 0, 0);
        textView.setGravity(16);
        textView.setSingleLine(true);
        textView.setClickable(false);
        textView.setBackground(null);
        return textView;
    }

    public void setText(CharSequence charSequence) {
        String strTrim = charSequence == null ? null : charSequence.toString().trim();
        if (Objects.equals(strTrim, this.mText)) {
            return;
        }
        this.mText = strTrim;
        rescheduleUpdateText();
    }

    public String getText() {
        return this.mText;
    }

    public void setTextSize(int i, float f) {
        this.mFirstLine.setTextSize(i, f);
        this.mSecondLine.setTextSize(i, f);
        rescheduleUpdateText();
    }

    public void setTextColor(int i) {
        this.mFirstLine.setTextColor(i);
        this.mSecondLine.setTextColor(i);
        rescheduleUpdateText();
    }

    public void setTypeface(Typeface typeface) {
        this.mFirstLine.setTypeface(typeface);
        this.mSecondLine.setTypeface(typeface);
        rescheduleUpdateText();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rescheduleUpdateText() {
        removeCallbacks(this.mUpdateText);
        post(this.mUpdateText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateText() {
        if (getWidth() == 0) {
            return;
        }
        if (TextUtils.isEmpty(this.mText)) {
            this.mFirstLine.setText((CharSequence) null);
            this.mSecondLine.setText((CharSequence) null);
            this.mSecondLine.setVisibility(8);
            return;
        }
        float width = (((getWidth() - this.mFirstLineCaret.getWidth()) - this.mHorizontalPaddingPx) - getPaddingLeft()) - getPaddingRight();
        if (this.mFirstLine.getPaint().measureText(this.mText) <= width) {
            this.mFirstLine.setText(this.mText);
            this.mSecondLine.setText((CharSequence) null);
            this.mSecondLine.setVisibility(8);
            return;
        }
        int length = this.mText.length();
        int i = -1;
        int i2 = 1;
        boolean z = false;
        while (i2 < length) {
            boolean z2 = this.mFirstLine.getPaint().measureText(this.mText.substring(0, i2)) > width;
            if (Character.isWhitespace(this.mText.charAt(i2))) {
                if (!z && !z2) {
                    i = i2;
                }
                z = true;
            } else {
                z = false;
            }
            if (z2) {
                break;
            } else {
                i2++;
            }
        }
        if (i == -1) {
            i = i2 - 1;
        }
        this.mFirstLine.setText(this.mText.substring(0, i));
        this.mSecondLine.setText(this.mText.substring(i).trim());
        this.mSecondLine.setVisibility(0);
    }
}
