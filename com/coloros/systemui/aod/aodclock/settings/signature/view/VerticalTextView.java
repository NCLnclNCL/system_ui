package com.coloros.systemui.aod.aodclock.settings.signature.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import com.color.support.widget.banner.UIUtil;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.gesture.sidegesture.ColorSideGestureConfiguration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class VerticalTextView extends View {
    private static final boolean DEBUG = false;
    private static final String NOT_SHOW_ALL_STRING = "...";
    private float mChineseWordWdth;
    private AodSignatureData.RealmeGradientColor mColor;
    private Paint mDebugPaint;
    private LinkedList<String> mDrawText;
    private Paint.FontMetrics mFontMetrics;
    private int mGravity;
    private boolean mIsHorizontal;
    private HashMap<Integer, Integer> mLengthRecord;
    private LinesrGradientDirect mLinesrGradientDirect;
    private float mPadding;
    private Paint mPaint;
    private float mSpacing;
    private WordsSplitWatch mSplitWatch;
    private String mText;
    private float mVerticalwordHeight;
    private int mViewHeight;
    private int mViewHeightMode;
    private int mViewMaxHeight;
    private int mViewMaxWidth;
    private int mViewWidth;
    private int mViewWidthMode;
    private float mWordHeight;

    public VerticalTextView(Context context) {
        super(context);
        this.mIsHorizontal = false;
        this.mDrawText = new LinkedList<>();
        this.mGravity = 8388611;
        this.mChineseWordWdth = -1.0f;
        init();
    }

    public VerticalTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsHorizontal = false;
        this.mDrawText = new LinkedList<>();
        this.mGravity = 8388611;
        this.mChineseWordWdth = -1.0f;
        init();
    }

    public VerticalTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIsHorizontal = false;
        this.mDrawText = new LinkedList<>();
        this.mGravity = 8388611;
        this.mChineseWordWdth = -1.0f;
        init();
    }

    public VerticalTextView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet);
        this.mIsHorizontal = false;
        this.mDrawText = new LinkedList<>();
        this.mGravity = 8388611;
        this.mChineseWordWdth = -1.0f;
        init();
    }

    private void init() {
        this.mSplitWatch = new WordsSplitWatch();
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setTextSize(60.0f);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
        this.mColor = new AodSignatureData.RealmeGradientColor(-1);
        this.mLinesrGradientDirect = new LinesrGradientDirect();
        this.mDebugPaint = new Paint();
        this.mDebugPaint.setStyle(Paint.Style.STROKE);
        this.mDebugPaint.setColor(-7829368);
    }

    public void setFontSize(int i) {
        this.mPaint.setTextSize(i);
    }

    public void setTypeface(Typeface typeface) {
        this.mPaint.setTypeface(typeface);
    }

    public void setColor(AodSignatureData.RealmeGradientColor realmeGradientColor) {
        this.mColor = realmeGradientColor;
    }

    public void setText(String str) {
        this.mText = str;
    }

    public void setGravity(int i) {
        this.mGravity = i;
    }

    public void setHorizontal(boolean z) {
        this.mIsHorizontal = z;
    }

    public boolean isHorizontal() {
        return this.mIsHorizontal;
    }

    public void update() {
        requestLayout();
        invalidate();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        String[] strArrSplit;
        super.onMeasure(i, i2);
        this.mDrawText.clear();
        if (!TextUtils.isEmpty(this.mText) && (strArrSplit = this.mText.split("\n")) != null && strArrSplit.length > 0) {
            for (String str : strArrSplit) {
                this.mDrawText.add(str);
            }
        }
        this.mFontMetrics = this.mPaint.getFontMetrics();
        this.mWordHeight = this.mFontMetrics.descent - this.mFontMetrics.ascent;
        this.mVerticalwordHeight = this.mFontMetrics.descent - this.mFontMetrics.ascent;
        this.mPadding = this.mWordHeight / 5.0f;
        this.mSpacing = 0.0f;
        this.mViewMaxWidth = View.MeasureSpec.getSize(i);
        this.mViewMaxHeight = View.MeasureSpec.getSize(i2);
        this.mViewWidthMode = View.MeasureSpec.getMode(i);
        this.mViewHeightMode = View.MeasureSpec.getMode(i2);
        if (this.mIsHorizontal) {
            measureHorizontalWords();
            measureHorizontal();
        } else {
            measureVerticalWords();
            measureVertical();
        }
        setMeasuredDimension(this.mViewWidth, this.mViewHeight);
    }

    private void measureVerticalWords() {
        boolean z;
        LinkedList linkedList = new LinkedList();
        if (TextUtils.isEmpty(this.mText)) {
            return;
        }
        float f = this.mViewMaxHeight - (this.mPadding * 2.0f);
        int i = 0;
        int i2 = 0;
        boolean z2 = false;
        while (true) {
            z = true;
            if (i >= this.mDrawText.size()) {
                z = z2;
                break;
            }
            String string = this.mDrawText.get(i);
            while (true) {
                int iSpliteVerticalString = spliteVerticalString(string, this.mViewMaxHeight);
                if (iSpliteVerticalString >= getTextLength(string) || iSpliteVerticalString < 1) {
                    break;
                }
                i2 = (int) (i2 + this.mWordHeight);
                if (i2 > f) {
                    z2 = true;
                    break;
                } else {
                    linkedList.add(subSequence(string, 0, iSpliteVerticalString).toString());
                    string = subSequence(string, iSpliteVerticalString, getTextLength(string)).toString();
                }
            }
            if (z2) {
                break;
            }
            if (getTextLength(string) != 0) {
                i2 = (int) (i2 + this.mWordHeight);
                if (i2 > f) {
                    break;
                } else {
                    linkedList.add(string);
                }
            }
            i++;
        }
        if (z) {
            String str = (String) linkedList.getLast();
            linkedList.removeLast();
            int iSpliteVerticalString2 = spliteVerticalString(str, (int) ((this.mViewMaxHeight - (this.mPadding * 2.0f)) - this.mPaint.measureText(NOT_SHOW_ALL_STRING)));
            if (iSpliteVerticalString2 >= getTextLength(str)) {
                linkedList.addLast(str + NOT_SHOW_ALL_STRING);
            } else {
                linkedList.addLast(subSequence(str, 0, iSpliteVerticalString2).toString() + NOT_SHOW_ALL_STRING);
            }
        }
        this.mDrawText.clear();
        this.mDrawText.addAll(linkedList);
    }

    private int getTextLength(CharSequence charSequence) {
        return EmojiReader.INSTANCE.getTextLength(charSequence);
    }

    private CharSequence subSequence(CharSequence charSequence, int i, int i2) {
        return EmojiReader.INSTANCE.subSequence(charSequence, i, i2);
    }

    private int spliteVerticalString(String str, int i) {
        int textLength = 0;
        if (TextUtils.isEmpty(str)) {
            return 0;
        }
        float f = this.mPadding * 2.0f;
        this.mSplitWatch.setString(str);
        while (true) {
            String strNextString = this.mSplitWatch.nextString();
            if (strNextString == null) {
                return textLength;
            }
            if (this.mSplitWatch.wordType == 0) {
                textLength++;
                f += this.mVerticalwordHeight;
                float f2 = i;
                if (f > f2) {
                    return textLength - 1;
                }
                if (f == f2) {
                    return textLength;
                }
            } else {
                float fMeasureText = this.mPaint.measureText(strNextString);
                float f3 = fMeasureText + f;
                float f4 = i;
                if (f3 >= f4) {
                    return fMeasureText > f4 ? textLength + spliteHorizontalString(strNextString, f4 - f) : textLength;
                }
                textLength += getTextLength(strNextString);
                f = f3;
            }
        }
    }

    private void measureHorizontalWords() {
        LinkedList linkedList = new LinkedList();
        if (TextUtils.isEmpty(this.mText)) {
            return;
        }
        float f = this.mViewMaxWidth;
        float f2 = this.mPadding;
        float f3 = f - (f2 * 2.0f);
        StringBuilder sb = new StringBuilder();
        float f4 = f2 * 2.0f;
        boolean z = false;
        for (int i = 0; i < this.mDrawText.size(); i++) {
            String str = this.mDrawText.get(i);
            if (!TextUtils.isEmpty(str)) {
                this.mSplitWatch.setString(str);
                sb.setLength(0);
                float fMeasureText = f3;
                while (true) {
                    String strNextString = this.mSplitWatch.nextString();
                    if (strNextString == null) {
                        break;
                    }
                    while (!z) {
                        int iSpliteHorizontalString = spliteHorizontalString(strNextString, fMeasureText);
                        if (iSpliteHorizontalString < getTextLength(strNextString)) {
                            if (this.mPaint.measureText(strNextString) <= f3) {
                                f4 += this.mWordHeight + this.mSpacing;
                                if (f4 <= this.mViewMaxHeight) {
                                    linkedList.add(sb.toString());
                                    sb.setLength(0);
                                    sb.append(strNextString);
                                    fMeasureText = f3 - this.mPaint.measureText(strNextString);
                                    break;
                                }
                            } else {
                                f4 += this.mWordHeight + this.mSpacing;
                                if (f4 <= this.mViewMaxHeight) {
                                    sb.append(subSequence(strNextString, 0, iSpliteHorizontalString).toString());
                                    linkedList.add(sb.toString());
                                    strNextString = subSequence(strNextString, iSpliteHorizontalString, getTextLength(strNextString)).toString();
                                    sb.setLength(0);
                                    fMeasureText = f3;
                                }
                            }
                            z = true;
                            break;
                        }
                        sb.append(strNextString);
                        fMeasureText -= this.mPaint.measureText(strNextString);
                        break;
                    }
                }
                if (z) {
                    break;
                }
                f4 += this.mWordHeight + this.mSpacing;
                if (f4 > this.mViewMaxHeight) {
                    z = true;
                    break;
                }
                linkedList.add(sb.toString());
            }
        }
        String str2 = (String) linkedList.getLast();
        if (z || this.mPaint.measureText(str2) >= this.mViewMaxWidth - (this.mPadding * 2.0f)) {
            int iSpliteHorizontalString2 = spliteHorizontalString(str2, (this.mViewMaxWidth - (this.mPadding * 2.0f)) - this.mPaint.measureText(NOT_SHOW_ALL_STRING));
            String str3 = iSpliteHorizontalString2 < getTextLength(str2) ? ((Object) subSequence(str2, 0, iSpliteHorizontalString2)) + NOT_SHOW_ALL_STRING : str2 + NOT_SHOW_ALL_STRING;
            linkedList.removeLast();
            linkedList.addLast(str3);
        }
        this.mDrawText.clear();
        this.mDrawText.addAll(linkedList);
    }

    public int spliteHorizontalString(String str, float f) {
        int textLength = getTextLength(str);
        for (int i = 1; i <= textLength; i++) {
            float fMeasureText = this.mPaint.measureText(subSequence(str, 0, i).toString());
            if (fMeasureText > f) {
                return i - 1;
            }
            if (fMeasureText == f) {
                return i;
            }
        }
        return textLength;
    }

    public void measureHorizontal() {
        this.mViewHeight = this.mViewMaxHeight;
        this.mViewWidth = this.mViewMaxWidth;
        LinkedList<String> linkedList = this.mDrawText;
        int iMax = linkedList != null ? Math.max(1, linkedList.size()) : 1;
        if (this.mViewWidthMode == Integer.MIN_VALUE) {
            this.mViewWidth = 0;
            float f = 0.0f;
            if (!TextUtils.isEmpty(this.mText) && this.mDrawText != null) {
                for (int i = 0; i < iMax; i++) {
                    float fMeasureText = this.mPaint.measureText(this.mDrawText.get(i));
                    if (f < fMeasureText) {
                        f = fMeasureText;
                    }
                }
            }
            this.mViewWidth = (int) (f + (this.mPadding * 2.0f));
        }
        if (this.mViewHeightMode == Integer.MIN_VALUE) {
            this.mViewHeight = (int) (((this.mWordHeight + this.mSpacing) * iMax) + (this.mPadding * 2.0f));
        }
    }

    public void measureVertical() {
        int i;
        float f;
        float fMeasureText;
        this.mViewHeight = this.mViewMaxHeight;
        this.mViewWidth = this.mViewMaxWidth;
        if (this.mLengthRecord == null) {
            this.mLengthRecord = new HashMap<>();
        }
        if (this.mViewWidthMode == Integer.MIN_VALUE) {
            this.mViewWidth = 0;
            LinkedList<String> linkedList = this.mDrawText;
            this.mViewWidth = (int) ((this.mWordHeight * ((linkedList == null || linkedList.size() <= 0) ? 1 : this.mDrawText.size())) + (this.mPadding * 2.0f));
        }
        this.mChineseWordWdth = -1.0f;
        this.mViewHeight = 0;
        LinkedList<String> linkedList2 = this.mDrawText;
        if (linkedList2 == null || linkedList2.size() <= 0) {
            i = 0;
        } else {
            i = 0;
            for (int size = this.mDrawText.size() - 1; size >= 0; size--) {
                this.mSplitWatch.setString(this.mDrawText.get(size));
                int i2 = 0;
                while (true) {
                    String strNextString = this.mSplitWatch.nextString();
                    if (strNextString == null) {
                        break;
                    }
                    if (this.mSplitWatch.wordType == 0) {
                        if (this.mChineseWordWdth == -1.0f) {
                            this.mChineseWordWdth = this.mPaint.measureText(strNextString);
                        }
                        f = i2;
                        fMeasureText = this.mVerticalwordHeight;
                    } else {
                        f = i2;
                        fMeasureText = this.mPaint.measureText(strNextString);
                    }
                    i2 = (int) (f + fMeasureText);
                }
                this.mLengthRecord.put(Integer.valueOf(size), Integer.valueOf(i2));
                if (i < i2) {
                    i = i2;
                }
            }
        }
        float f2 = this.mChineseWordWdth;
        if (f2 != -1.0f) {
            this.mViewWidth = (int) (this.mViewWidth - (this.mVerticalwordHeight - f2));
        }
        if (this.mViewHeightMode == Integer.MIN_VALUE) {
            this.mViewHeight = (int) (i + (this.mPadding * 2.0f));
        }
        int i3 = this.mViewMaxWidth;
        if (i3 < this.mViewWidth) {
            this.mViewWidth = i3;
        }
        int i4 = this.mViewMaxHeight;
        if (i4 < this.mViewHeight) {
            this.mViewHeight = i4;
        }
    }

    public LinearGradient createrotateLinearGradient(int i, int i2) {
        int angle = this.mLinesrGradientDirect.getAngle(this.mColor.getOrientation()) + 90;
        int i3 = i - i2;
        int i4 = i + i2;
        int i5 = this.mViewWidth;
        int i6 = i4 - i5;
        this.mLinesrGradientDirect.setLocation(i3, i6, this.mViewHeight + i3, i5 + i6);
        this.mLinesrGradientDirect.rotate(angle);
        return new LinearGradient(this.mLinesrGradientDirect.startX, this.mLinesrGradientDirect.startY, this.mLinesrGradientDirect.stopX, this.mLinesrGradientDirect.stopY, this.mColor.getColors(), (float[]) null, Shader.TileMode.REPEAT);
    }

    public LinearGradient createLinearGradient() {
        this.mLinesrGradientDirect.setLocation(0, 0, this.mViewWidth, this.mViewHeight);
        this.mLinesrGradientDirect.rotate(this.mLinesrGradientDirect.getAngle(this.mColor.getOrientation()));
        return new LinearGradient(this.mLinesrGradientDirect.startX, this.mLinesrGradientDirect.startY, this.mLinesrGradientDirect.stopX, this.mLinesrGradientDirect.stopY, this.mColor.getColors(), (float[]) null, Shader.TileMode.REPEAT);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (TextUtils.isEmpty(this.mText)) {
            return;
        }
        if (this.mIsHorizontal) {
            drawHorizontal(canvas);
        } else {
            drawVertical(canvas);
        }
    }

    /* JADX WARN: Code duplicated, block: B:16:0x005a  */
    private void drawVertical(Canvas canvas) {
        int iMeasureText;
        float f = this.mPadding;
        int i = (int) f;
        int i2 = (int) f;
        for (int size = this.mDrawText.size() - 1; size >= 0; size--) {
            this.mSplitWatch.setString(this.mDrawText.get(size));
            HashMap<Integer, Integer> map = this.mLengthRecord;
            if (map == null || !map.containsKey(Integer.valueOf(size))) {
                iMeasureText = i2;
            } else {
                int iIntValue = this.mLengthRecord.get(Integer.valueOf(size)).intValue();
                int i3 = this.mGravity;
                if (i3 == 17) {
                    iMeasureText = (this.mViewHeight - iIntValue) >> 1;
                } else if (i3 == 8388613 || i3 == 5) {
                    iMeasureText = (int) ((this.mViewHeight - (this.mPadding * 2.0f)) - iIntValue);
                } else {
                    iMeasureText = i2;
                }
            }
            LinearGradient linearGradientCreateLinearGradient = createLinearGradient();
            while (true) {
                String strNextString = this.mSplitWatch.nextString();
                if (strNextString != null) {
                    if (this.mSplitWatch.wordType == 0) {
                        iMeasureText = (int) (iMeasureText + this.mVerticalwordHeight);
                        this.mPaint.setShader(linearGradientCreateLinearGradient);
                        canvas.drawText(strNextString, i, iMeasureText - this.mFontMetrics.descent, this.mPaint);
                    } else {
                        float f2 = this.mChineseWordWdth;
                        float f3 = f2 != -1.0f ? (float) (((double) (this.mVerticalwordHeight - f2)) * 0.5d) : 0.0f;
                        canvas.save();
                        float f4 = i;
                        float f5 = iMeasureText;
                        canvas.rotate(90.0f, f4, f5);
                        this.mPaint.setShader(createrotateLinearGradient(i, iMeasureText));
                        canvas.drawText(strNextString, f4, (f5 - this.mFontMetrics.descent) + f3, this.mPaint);
                        canvas.restore();
                        iMeasureText = (int) (f5 + this.mPaint.measureText(strNextString));
                    }
                }
            }
            i = (int) (i + this.mWordHeight);
        }
    }

    private void drawHorizontal(Canvas canvas) {
        int i;
        int i2 = (int) (this.mPadding - this.mFontMetrics.ascent);
        this.mPaint.setShader(createLinearGradient());
        for (String str : this.mDrawText) {
            float fMeasureText = this.mPaint.measureText(str);
            int i3 = this.mGravity;
            if (i3 == 8388611 || i3 == 3) {
                i = (int) this.mPadding;
            } else if (i3 == 8388613 || i3 == 5) {
                i = (int) ((this.mViewWidth - this.mPadding) - fMeasureText);
            } else {
                i = ((int) (this.mViewWidth - fMeasureText)) >> 1;
            }
            float f = i2;
            canvas.drawText(str, i, f, this.mPaint);
            i2 = (int) (f + this.mWordHeight + this.mSpacing);
        }
    }

    private void drawDebugLine(Canvas canvas, float f, float f2, float f3) {
        canvas.drawRect(f, f2 + this.mFontMetrics.ascent, f + f3, f2 + this.mFontMetrics.descent, this.mDebugPaint);
    }

    public static class LinesrGradientDirect {
        public int startX;
        public int startY;
        public int stopX;
        public int stopY;
        private int x0;
        private int x1;
        private int y0;
        private int y1;

        public void setLocation(int i, int i2, int i3, int i4) {
            this.x0 = i;
            this.y0 = i2;
            this.x1 = i3;
            this.y1 = i4;
            this.startX = i;
            this.startY = i2;
            this.stopX = i3;
            this.stopY = i4;
        }

        public int getAngle(GradientDrawable.Orientation orientation) {
            switch (AnonymousClass1.$SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[orientation.ordinal()]) {
                case 1:
                    return UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY;
                case 2:
                    return 225;
                case 3:
                    return ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA;
                case 4:
                    return 135;
                case 5:
                    return 90;
                case 6:
                    return 45;
                case 7:
                    return 0;
                case 8:
                    return 315;
                default:
                    return 0;
            }
        }

        public void rotate(int i) {
            if (i > 360) {
                i %= 360;
            }
            if (i < 0) {
                i = (i % 360) + 360;
            }
            if (i == 45) {
                this.startX = this.x0;
                this.startY = this.y1;
                this.stopX = this.x1;
                this.stopY = this.y0;
                return;
            }
            if (i == 90) {
                int i2 = this.x0;
                this.startX = i2;
                this.startY = this.y1;
                this.stopX = i2;
                this.stopY = this.y0;
                return;
            }
            if (i == 135) {
                this.startX = this.x1;
                this.startY = this.y1;
                this.stopX = this.x0;
                this.stopY = this.y0;
                return;
            }
            if (i == 180) {
                this.startX = this.x1;
                int i3 = this.y0;
                this.startY = i3;
                this.stopX = this.x0;
                this.stopY = i3;
                return;
            }
            if (i == 225) {
                this.startX = this.x1;
                this.startY = this.y0;
                this.stopX = this.x0;
                this.stopY = this.y1;
                return;
            }
            if (i == 270) {
                int i4 = this.x0;
                this.startX = i4;
                this.startY = this.y0;
                this.stopX = i4;
                this.stopY = this.y1;
                return;
            }
            if (i == 315) {
                this.startX = this.x0;
                this.startY = this.y0;
                this.stopX = this.x1;
                this.stopY = this.y1;
                return;
            }
            int i5 = this.x1;
            this.startX = i5;
            this.startY = this.y0;
            this.stopX = i5;
            this.stopY = this.y1;
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.aod.aodclock.settings.signature.view.VerticalTextView$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation = new int[GradientDrawable.Orientation.values().length];

        static {
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.TOP_BOTTOM.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.TR_BL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.RIGHT_LEFT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.BR_TL.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.BOTTOM_TOP.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.BL_TR.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.LEFT_RIGHT.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$android$graphics$drawable$GradientDrawable$Orientation[GradientDrawable.Orientation.TL_BR.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    public static class WordsSplitWatch {
        public static final int TYPE_CH = 0;
        public static final int TYPE_EMOJI = 3;
        public static final int TYPE_OTHER = 2;
        public static final int TYPE_SPACE = 1;
        public static final int TYPE_UNKOWN = -1;
        private int index;
        private String mWatchString;
        private List<EmojiReader.Node> nodeList;
        private int startX;
        private int stopX;
        private int wordType = -1;

        public int getWordType(char c) {
            if (c == ' ') {
                return 1;
            }
            return (c < 19968 || c > 40869) ? 2 : 0;
        }

        public void setString(String str) {
            this.mWatchString = str;
            this.startX = 0;
            this.stopX = 0;
            this.index = 0;
            if (this.nodeList == null) {
                this.nodeList = new ArrayList();
            }
            this.nodeList.clear();
            this.nodeList.addAll(EmojiReader.INSTANCE.analyzeText(str));
        }

        public String nextString() {
            String strSubstring;
            this.stopX = this.startX;
            this.wordType = -1;
            while (this.index < this.nodeList.size()) {
                EmojiReader.Node node = this.nodeList.get(this.index);
                int wordType = node.isEmoji() ? 3 : getWordType(this.mWatchString.charAt(this.stopX));
                int i = this.wordType;
                if (i != wordType && i != -1) {
                    break;
                }
                if (wordType == 0) {
                    this.wordType = wordType;
                    this.index++;
                    this.stopX += node.getLength();
                    break;
                }
                this.wordType = wordType;
                this.index++;
                this.stopX += node.getLength();
            }
            int i2 = this.startX;
            int i3 = this.stopX;
            if (i2 == i3) {
                strSubstring = null;
            } else {
                String str = this.mWatchString;
                strSubstring = str.substring(i2, Math.min(i3, str.length()));
            }
            this.startX = this.stopX;
            return strSubstring;
        }
    }
}
