package com.color.commons.view;

import android.content.Context;
import android.text.Editable;
import android.text.Layout;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.util.AttributeSet;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class LinkedEditText extends EditText {
    public static final Pattern NAME_ADDR_EMAIL_PATTERN = Pattern.compile("\\s*(\"[^\"]*\"|[^<>\"]+)\\s*<([^<>]+)>\\s*");
    public static final Pattern PHONE = Pattern.compile("(\\+[0-9]+[\\- \\.]*)?([^0-9\\+][0-9]+[\\- \\.]*)?(\\([0-9]+\\)[\\- \\.]*)?([0-9][0-9\\- \\.]+[0-9])");
    private boolean mAllowLink;
    private boolean mHasPerformedLongPress;
    private boolean mHasTouchSuperLink;
    private OnSuperLinkClickListener mLinkClickListener;
    private String mSuperLinkString;

    public enum LINK_TYPE {
        TYPE_PHONE,
        TYPE_EMAIL,
        TYPE_WEB
    }

    public interface OnSuperLinkClickListener {
        void onSuperLinkClick(Enum<?> r1, String str);
    }

    public LinkedEditText(Context context) {
        super(context);
        this.mSuperLinkString = null;
        this.mHasPerformedLongPress = false;
        this.mAllowLink = true;
        this.mHasTouchSuperLink = false;
        setLongClickListener();
    }

    public LinkedEditText(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mSuperLinkString = null;
        this.mHasPerformedLongPress = false;
        this.mAllowLink = true;
        this.mHasTouchSuperLink = false;
        setLongClickListener();
    }

    public LinkedEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSuperLinkString = null;
        this.mHasPerformedLongPress = false;
        this.mAllowLink = true;
        this.mHasTouchSuperLink = false;
        setLongClickListener();
    }

    private void setLongClickListener() {
        setOnLongClickListener(new View.OnLongClickListener() { // from class: com.color.commons.view.LinkedEditText.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                LinkedEditText.this.mHasPerformedLongPress = true;
                return false;
            }
        });
    }

    public void setOnSuperLinkClickListener(OnSuperLinkClickListener onSuperLinkClickListener) {
        this.mLinkClickListener = onSuperLinkClickListener;
    }

    public void setAutoLinkFlag(boolean z) {
        this.mAllowLink = z;
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        Editable text = getText();
        if (text instanceof Spannable) {
            this.mHasTouchSuperLink = touchEvent(this, text, motionEvent);
            if (this.mHasTouchSuperLink) {
                LINK_TYPE link_type = LINK_TYPE.TYPE_PHONE;
                if (isEmailAddress(this.mSuperLinkString)) {
                    link_type = LINK_TYPE.TYPE_EMAIL;
                } else if (isWebUrl(this.mSuperLinkString)) {
                    link_type = LINK_TYPE.TYPE_WEB;
                }
                OnSuperLinkClickListener onSuperLinkClickListener = this.mLinkClickListener;
                if (onSuperLinkClickListener == null) {
                    return true;
                }
                onSuperLinkClickListener.onSuperLinkClick(link_type, this.mSuperLinkString);
                return true;
            }
            return super.onTouchEvent(motionEvent);
        }
        return super.onTouchEvent(motionEvent);
    }

    public static boolean isWebUrl(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        return Linkify.WEB_URL.matcher(str).matches();
    }

    public static boolean isEmailAddress(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(extractAddrSpec(str)).matches();
    }

    public static String extractAddrSpec(String str) {
        Matcher matcher = NAME_ADDR_EMAIL_PATTERN.matcher(str);
        return matcher.matches() ? matcher.group(2) : str;
    }

    private boolean touchEvent(TextView textView, Spannable spannable, MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        if (action == 1 || action == 0) {
            int x = (int) motionEvent.getX();
            int y = (int) motionEvent.getY();
            int totalPaddingLeft = x - textView.getTotalPaddingLeft();
            int totalPaddingTop = y - textView.getTotalPaddingTop();
            int scrollX = totalPaddingLeft + textView.getScrollX();
            int scrollY = totalPaddingTop + textView.getScrollY();
            Layout layout = textView.getLayout();
            int lineForVertical = layout.getLineForVertical(scrollY);
            float f = scrollX;
            int offsetForHorizontal = layout.getOffsetForHorizontal(lineForVertical, f);
            if (f > layout.getLineRight(lineForVertical) || scrollY > layout.getLineBottom(lineForVertical)) {
                return false;
            }
            ClickableSpan[] clickableSpanArr = (ClickableSpan[]) spannable.getSpans(offsetForHorizontal, offsetForHorizontal, ClickableSpan.class);
            if (clickableSpanArr.length != 0 && action == 1) {
                String strSubstring = spannable.toString().substring(spannable.getSpanStart(clickableSpanArr[0]), spannable.getSpanEnd(clickableSpanArr[0]));
                if (strSubstring.length() != 0 && !this.mHasPerformedLongPress) {
                    this.mSuperLinkString = strSubstring;
                    return true;
                }
            }
            this.mHasPerformedLongPress = false;
        }
        return false;
    }

    @Override // android.widget.EditText, android.widget.TextView
    public void setText(CharSequence charSequence, TextView.BufferType bufferType) {
        super.setText(charSequence, bufferType);
        Linkify.addLinks(getEditableText(), this.mAllowLink);
    }
}
