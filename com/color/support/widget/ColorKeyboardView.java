package com.color.support.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import color.support.v7.appcompat.R;
import com.color.support.widget.help.KeyboardHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyboardView extends LinearLayout implements View.OnClickListener {
    private static final String TAG = "ColorKeyBoardView";
    private String mAccessClose;
    private String mAccessDetail;
    private ImageView mCloseButton;
    private Context mContext;
    private int mDefaultType;
    private ImageView mDetailButton;
    private KeyboardHelper mHelper;
    private SecurityKeyboardView mKeyboardView;
    private OnClickButtonListener mOnClickButtonListener;
    private OnClickSwitchListener mOnClickSwitchListener;
    private boolean mSecureType;
    private String mTitleName;
    private TextView mTitleNameTextView;
    private RelativeLayout mTopView;
    private int mWidthOffset;

    public interface OnClickButtonListener {
        void onClickButton();
    }

    public interface OnClickSwitchListener {
        void onClickSwitch();
    }

    public ColorKeyboardView(Context context) {
        this(context, null);
    }

    public ColorKeyboardView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorKeyboardView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mDefaultType = 0;
        this.mOnClickButtonListener = null;
        this.mOnClickSwitchListener = null;
        this.mContext = context;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorKeyboardView, i, R.style.ColorKeyBoardView);
        this.mSecureType = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorKeyboardView_colorKeyboardViewType, true);
        this.mWidthOffset = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorKeyboardView_colorWidthOffset, 0);
        this.mTitleName = typedArrayObtainStyledAttributes.getString(R.styleable.ColorKeyboardView_colorTitleName);
        LayoutInflater.from(context).inflate(this.mSecureType ? R.layout.color_security_keybord_view : R.layout.color_unlock_keybord_view, (ViewGroup) this, true);
        this.mCloseButton = (ImageView) findViewById(R.id.color_keyboard_view_close);
        this.mDetailButton = (ImageView) findViewById(R.id.color_keyboard_view_detail);
        this.mKeyboardView = (SecurityKeyboardView) findViewById(R.id.keyboardview);
        this.mTopView = (RelativeLayout) findViewById(R.id.color_keyboard_view_top);
        this.mTitleNameTextView = (TextView) findViewById(R.id.color_keyboard_view_text);
        this.mTopView.setVisibility(this.mSecureType ? 0 : 8);
        this.mCloseButton.setOnClickListener(this);
        this.mDetailButton.setOnClickListener(this);
        this.mKeyboardView.setProximityCorrectionEnabled(true);
        this.mTitleNameTextView.setText(this.mTitleName);
        this.mAccessClose = context.getResources().getString(R.string.color_keyboard_view_access_close_button);
        this.mAccessDetail = context.getResources().getString(R.string.color_keyboard_view_access_detail_button);
        ImageView imageView = this.mCloseButton;
        if (imageView != null) {
            imageView.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.color.support.widget.ColorKeyboardView.1
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                    if (ColorKeyboardView.this.mAccessClose != null) {
                        accessibilityNodeInfo.setContentDescription(ColorKeyboardView.this.mAccessClose);
                    }
                    accessibilityNodeInfo.setClassName(Button.class.getName());
                }
            });
        }
        ImageView imageView2 = this.mDetailButton;
        if (imageView2 != null) {
            imageView2.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.color.support.widget.ColorKeyboardView.2
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                    if (ColorKeyboardView.this.mAccessDetail != null) {
                        accessibilityNodeInfo.setContentDescription(ColorKeyboardView.this.mAccessDetail);
                    }
                    accessibilityNodeInfo.setClassName(Button.class.getName());
                }
            });
        }
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        adjustSizeChange(View.MeasureSpec.getSize(i));
        super.onMeasure(i, i2);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        OnClickSwitchListener onClickSwitchListener;
        OnClickButtonListener onClickButtonListener;
        if (view.getId() == R.id.color_keyboard_view_close && (onClickButtonListener = this.mOnClickButtonListener) != null) {
            onClickButtonListener.onClickButton();
        }
        if (view.getId() != R.id.color_keyboard_view_detail || (onClickSwitchListener = this.mOnClickSwitchListener) == null) {
            return;
        }
        onClickSwitchListener.onClickSwitch();
    }

    public SecurityKeyboardView getKeyboardView() {
        SecurityKeyboardView securityKeyboardView = this.mKeyboardView;
        if (securityKeyboardView != null) {
            return securityKeyboardView;
        }
        return null;
    }

    public void setOnClickButtonListener(OnClickButtonListener onClickButtonListener) {
        this.mOnClickButtonListener = onClickButtonListener;
    }

    public void setOnClickSwitchListener(OnClickSwitchListener onClickSwitchListener) {
        this.mOnClickSwitchListener = onClickSwitchListener;
    }

    public void setKeyBoardType(int i) {
        this.mDefaultType = i;
    }

    public void setKeyboardHelper(KeyboardHelper keyboardHelper) {
        this.mHelper = keyboardHelper;
    }

    public KeyboardHelper getKeyboardHelper() {
        return this.mHelper;
    }

    public void adjustSizeChange(int i) {
        if (getKeyboardView().getKeyboard() != null) {
            int minWidth = (i - getKeyboardView().getKeyboard().getMinWidth()) / 2;
            SecurityKeyboardView securityKeyboardView = this.mKeyboardView;
            securityKeyboardView.setPadding(minWidth, securityKeyboardView.getPaddingTop(), minWidth, this.mKeyboardView.getPaddingBottom());
            ImageView imageView = this.mCloseButton;
            imageView.setPaddingRelative(imageView.getPaddingStart(), this.mCloseButton.getPaddingTop(), this.mWidthOffset + minWidth, this.mCloseButton.getPaddingBottom());
            ImageView imageView2 = this.mDetailButton;
            imageView2.setPaddingRelative(minWidth + this.mWidthOffset, imageView2.getPaddingTop(), this.mDetailButton.getPaddingEnd(), this.mDetailButton.getPaddingBottom());
            this.mKeyboardView.invalidateAllKeys();
        }
    }

    public View getTopView() {
        return this.mTopView;
    }
}
