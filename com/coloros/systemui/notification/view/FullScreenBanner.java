package com.coloros.systemui.notification.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.systemui.R;
import com.coloros.systemui.notification.helper.NotificationClickDispatcher;
import java.util.LinkedHashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class FullScreenBanner extends LinearLayout {
    private static final int BANNER_BACKGROUND_PADDING = 18;
    private static final int BUTTON_MAX_LETTER_NUM = 4;
    private static final int HORIZONTAL_TOP_BUTTON_NUM = 2;
    private static final int LONG_CLICK_TIME = 1200;
    private static final int MAX_BUTTON_NUM = 4;
    private static final int MIN_BUTTON_NUM = 0;
    private static final String SEND_BUTTON_ACTION = "oppo.intent.action.fullscreen_send_btn";
    private static final int TOUCH_MOVE_THRESHOLD = 25;
    private static ReplySendListener sSendBtnListener;
    private LinearLayout mBottomBtnLayout;
    private LocalBroadcastManager mBroadcastManager;
    private int mBtnNum;
    private int mButtonPadding;
    private int mButtonTextSize;
    private ImageView mClonedIcon;
    private int mContentLayoutMaxWidth;
    private int mContentLayoutMinWidth;
    private ImageView mIvAppIcon;
    private int mOrientation;
    private String mPackageName;
    private final BroadcastReceiver mReceiver;
    private RemoteEditText mReplyEditText;
    private LinearLayout mReplyLayout;
    private Resources mResources;
    private int mStartPosY;
    private final TextPaint mTextPaint;
    private LinearLayout mTopBtnLayout;
    private RelativeLayout mTopLayout;
    private int mTopLayoutInnerMargin;
    private int mTopLayoutOuterMargin;
    private long mTouchDownTime;
    private BannerTouchListener mTouchListener;
    private TextView mTvAppName;
    private TextView mTvContent;

    public interface BannerTouchListener {
        void onClick();

        void onLongClick();

        void onMoveUp();
    }

    public interface ReplySendListener {
        void onSend(EditText editText);
    }

    public static class Builder {
        private final LinkedHashMap<String, View.OnClickListener> mBtnMap = new LinkedHashMap<>();
        private boolean mClonedApp;
        private String mContent;
        private Context mContext;
        private Drawable mIcon;
        private String mLabel;
        private ReplySendListener mSendListener;
        private BannerTouchListener mTouchListener;

        public Builder(Context context) {
            this.mContext = context;
        }

        public Builder setIcon(Drawable drawable) {
            this.mIcon = drawable;
            return this;
        }

        public Builder setLabel(String str) {
            this.mLabel = str;
            return this;
        }

        public Builder setContent(String str) {
            this.mContent = str;
            return this;
        }

        public Builder setCloned(boolean z) {
            this.mClonedApp = z;
            return this;
        }

        public Builder setButton(String str, View.OnClickListener onClickListener) {
            this.mBtnMap.put(str, onClickListener);
            return this;
        }

        public Builder setButton(String str, final View.OnClickListener onClickListener, ReplySendListener replySendListener) {
            this.mBtnMap.put(str, new View.OnClickListener() { // from class: com.coloros.systemui.notification.view.FullScreenBanner.Builder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    LocalBroadcastManager.getInstance(Builder.this.mContext).sendBroadcast(new Intent(FullScreenBanner.SEND_BUTTON_ACTION));
                    onClickListener.onClick(view);
                }
            });
            this.mSendListener = replySendListener;
            return this;
        }

        public Builder setTouchListener(BannerTouchListener bannerTouchListener) {
            this.mTouchListener = bannerTouchListener;
            return this;
        }

        public FullScreenBanner create() {
            FullScreenBanner fullScreenBanner = new FullScreenBanner(this.mContext);
            fullScreenBanner.setIcon(this.mIcon);
            fullScreenBanner.setCloned(this.mClonedApp);
            fullScreenBanner.setLabel(this.mLabel);
            fullScreenBanner.setContent(this.mContent);
            fullScreenBanner.setButtonPosition(this.mBtnMap);
            fullScreenBanner.setTouchListener(this.mTouchListener);
            fullScreenBanner.setSendListener(this.mSendListener);
            return fullScreenBanner;
        }
    }

    public void updateBanner(Builder builder) {
        setIcon(builder.mIcon);
        setCloned(builder.mClonedApp);
        setLabel(builder.mLabel);
        setContent(builder.mContent);
        setButtonPosition(builder.mBtnMap);
        setTouchListener(builder.mTouchListener);
        setSendListener(builder.mSendListener);
        if (this.mReplyLayout.getVisibility() == 0) {
            this.mBottomBtnLayout.setVisibility(8);
        }
        if (this.mBottomBtnLayout.getVisibility() == 0) {
            findViewById(this.mResources.getIdentifier("button_1", "id", this.mPackageName)).setVisibility(8);
            findViewById(this.mResources.getIdentifier("button_2", "id", this.mPackageName)).setVisibility(8);
        }
    }

    public FullScreenBanner(Context context) {
        this(context, null);
    }

    public FullScreenBanner(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTextPaint = new TextPaint();
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.view.FullScreenBanner.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                FullScreenBanner.this.mBottomBtnLayout.setVisibility(8);
                FullScreenBanner.this.mReplyLayout.setVisibility(0);
                Resources resources = context2.getResources();
                String packageName = context2.getPackageName();
                Button button = (Button) FullScreenBanner.this.findViewById(resources.getIdentifier("send_button", "id", packageName));
                FullScreenBanner fullScreenBanner = FullScreenBanner.this;
                fullScreenBanner.mReplyEditText = (RemoteEditText) fullScreenBanner.findViewById(resources.getIdentifier("reply_edit", "id", packageName));
                FullScreenBanner.this.mReplyEditText.showSoftInputFromWindow();
                FullScreenBanner.this.mReplyEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.coloros.systemui.notification.view.FullScreenBanner.1.1
                    @Override // android.widget.TextView.OnEditorActionListener
                    public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                        boolean z = keyEvent == null && (i == 6 || i == 5 || i == 4);
                        boolean z2 = keyEvent != null && KeyEvent.isConfirmKey(keyEvent.getKeyCode()) && keyEvent.getAction() == 0;
                        if (!z && !z2) {
                            return false;
                        }
                        if (FullScreenBanner.sSendBtnListener != null && FullScreenBanner.this.mReplyEditText.length() > 0) {
                            FullScreenBanner.sSendBtnListener.onSend(FullScreenBanner.this.mReplyEditText);
                        }
                        return true;
                    }
                });
                button.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.view.FullScreenBanner.1.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (FullScreenBanner.sSendBtnListener == null || FullScreenBanner.this.mReplyEditText.length() <= 0) {
                            return;
                        }
                        FullScreenBanner.sSendBtnListener.onSend(FullScreenBanner.this.mReplyEditText);
                    }
                });
                FullScreenBanner.this.post(new Runnable() { // from class: com.coloros.systemui.notification.view.FullScreenBanner.1.3
                    @Override // java.lang.Runnable
                    public void run() {
                        InputMethodManager inputMethodManager = InputMethodManager.getInstance();
                        inputMethodManager.viewClicked(FullScreenBanner.this.mReplyEditText);
                        inputMethodManager.showSoftInput(FullScreenBanner.this.mReplyEditText, 0);
                    }
                });
            }
        };
        this.mResources = context.getResources();
        this.mPackageName = context.getPackageName();
        this.mBroadcastManager = LocalBroadcastManager.getInstance(context);
        LayoutInflater.from(context).inflate(this.mResources.getIdentifier("notification_full_screen_banner", "layout", this.mPackageName), (ViewGroup) this, true);
        this.mIvAppIcon = (ImageView) findViewById(this.mResources.getIdentifier("app_icon", "id", this.mPackageName));
        this.mClonedIcon = (ImageView) findViewById(this.mResources.getIdentifier("app_cloned_indicator", "id", this.mPackageName));
        this.mTvAppName = (TextView) findViewById(this.mResources.getIdentifier("app_name", "id", this.mPackageName));
        this.mTvContent = (TextView) findViewById(this.mResources.getIdentifier("app_content", "id", this.mPackageName));
        this.mTopBtnLayout = (LinearLayout) findViewById(this.mResources.getIdentifier("button_layout_top", "id", this.mPackageName));
        this.mBottomBtnLayout = (LinearLayout) findViewById(this.mResources.getIdentifier("button_layout_bottom", "id", this.mPackageName));
        this.mReplyLayout = (LinearLayout) findViewById(this.mResources.getIdentifier("reply_layout", "id", this.mPackageName));
        this.mTopLayout = (RelativeLayout) findViewById(this.mResources.getIdentifier("top_layout", "id", this.mPackageName));
        this.mTopLayoutOuterMargin = getResources().getDimensionPixelSize(R.dimen.M6);
        this.mTopLayoutInnerMargin = getResources().getDimensionPixelSize(R.dimen.M11);
        this.mContentLayoutMaxWidth = getResources().getDimensionPixelSize(R.dimen.content_layout_max_width);
        this.mContentLayoutMinWidth = getResources().getDimensionPixelSize(R.dimen.content_layout_min_width);
        this.mButtonTextSize = getResources().getDimensionPixelSize(R.dimen.TF05);
        this.mButtonPadding = getResources().getDimensionPixelSize(R.dimen.M6);
        this.mOrientation = getResources().getConfiguration().orientation;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SEND_BUTTON_ACTION);
        this.mBroadcastManager.registerReceiver(this.mReceiver, intentFilter);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mBroadcastManager.unregisterReceiver(this.mReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setIcon(Drawable drawable) {
        this.mIvAppIcon.setImageDrawable(drawable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLabel(String str) {
        this.mTvAppName.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setContent(String str) {
        this.mTvContent.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCloned(boolean z) {
        this.mClonedIcon.setVisibility(z ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setButtonPosition(LinkedHashMap<String, View.OnClickListener> linkedHashMap) {
        int[] iArr;
        int size = linkedHashMap.size();
        this.mBtnNum = size;
        if (size <= 0 || size > 4) {
            return;
        }
        if (this.mOrientation == 1) {
            if (size == 1) {
                this.mTopBtnLayout.setVisibility(0);
                iArr = new int[]{this.mResources.getIdentifier("button_1", "id", this.mPackageName)};
            } else {
                this.mBottomBtnLayout.setVisibility(0);
                iArr = new int[]{this.mResources.getIdentifier("button_3", "id", this.mPackageName), this.mResources.getIdentifier("button_4", "id", this.mPackageName), this.mResources.getIdentifier("button_5", "id", this.mPackageName), this.mResources.getIdentifier("button_6", "id", this.mPackageName)};
            }
        } else if (size <= 2) {
            this.mTopBtnLayout.setVisibility(0);
            iArr = new int[]{this.mResources.getIdentifier("button_1", "id", this.mPackageName), this.mResources.getIdentifier("button_2", "id", this.mPackageName)};
        } else {
            this.mBottomBtnLayout.setVisibility(0);
            iArr = new int[]{this.mResources.getIdentifier("button_3", "id", this.mPackageName), this.mResources.getIdentifier("button_4", "id", this.mPackageName), this.mResources.getIdentifier("button_5", "id", this.mPackageName), this.mResources.getIdentifier("button_6", "id", this.mPackageName)};
        }
        int i = 0;
        for (Map.Entry<String, View.OnClickListener> entry : linkedHashMap.entrySet()) {
            Button button = (Button) findViewById(iArr[i]);
            button.setVisibility(0);
            button.setText(entry.getKey());
            button.setOnClickListener(entry.getValue());
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTouchListener(BannerTouchListener bannerTouchListener) {
        this.mTouchListener = bannerTouchListener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSendListener(ReplySendListener replySendListener) {
        sSendBtnListener = replySendListener;
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        Button button = (Button) findViewById(this.mResources.getIdentifier("button_1", "id", this.mPackageName));
        float fMeasureText = this.mTextPaint.measureText((String) button.getText()) * 3;
        measureChild(this.mTopBtnLayout, i, i2);
        measureChild(this.mIvAppIcon, i, i2);
        measureChild(this.mTvAppName, i, i2);
        measureChild(this.mTvContent, i, i2);
        int measuredWidth = this.mTopBtnLayout.getMeasuredWidth();
        int measuredWidth2 = (this.mTopLayoutOuterMargin * 2) + (this.mTopLayoutInnerMargin * 2) + this.mIvAppIcon.getMeasuredWidth() + this.mTvAppName.getMeasuredWidth() + this.mTvContent.getMeasuredWidth();
        int i3 = this.mButtonTextSize;
        if (fMeasureText > i3 * 4) {
            fMeasureText = i3 * 4;
        }
        button.getLayoutParams().width = (int) (fMeasureText + (this.mButtonPadding * 2) + this.mButtonTextSize);
        int i4 = this.mContentLayoutMinWidth;
        if (measuredWidth2 >= i4 && measuredWidth2 <= (i4 = this.mContentLayoutMaxWidth)) {
            i4 = measuredWidth2;
        }
        if (this.mBtnNum > 2) {
            i4 = this.mContentLayoutMaxWidth;
        }
        if (this.mOrientation == 2) {
            this.mTopLayout.getLayoutParams().width = i4 + measuredWidth;
            if (this.mBtnNum > 2) {
                this.mTopLayout.getLayoutParams().width = this.mContentLayoutMaxWidth;
            }
        }
        super.onMeasure(i, i2);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            NotificationClickDispatcher.getInstance().dispatchOnClick(true);
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int y = (int) motionEvent.getY();
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mTouchDownTime = System.currentTimeMillis();
            this.mStartPosY = y;
        } else if (action == 1) {
            int i = this.mStartPosY;
            if (y - i < 0 && Math.abs(y - i) > 25) {
                BannerTouchListener bannerTouchListener = this.mTouchListener;
                if (bannerTouchListener != null) {
                    bannerTouchListener.onMoveUp();
                    this.mStartPosY = 0;
                }
            } else if (y == this.mStartPosY && this.mTouchListener != null && y > 18 && y < getMeasuredHeight() - 18) {
                if (Math.abs(System.currentTimeMillis() - this.mTouchDownTime) <= 1200) {
                    this.mTouchListener.onClick();
                } else {
                    this.mTouchListener.onLongClick();
                }
            }
        }
        return true;
    }

    public void closeRemoteInput() {
        Button button = (Button) findViewById(this.mResources.getIdentifier("button_1", "id", this.mPackageName));
        Button button2 = (Button) findViewById(this.mResources.getIdentifier("button_2", "id", this.mPackageName));
        if (button.getVisibility() == 0 || button2.getVisibility() == 0) {
            this.mReplyLayout.setVisibility(8);
        } else {
            this.mBottomBtnLayout.setVisibility(0);
            this.mReplyLayout.setVisibility(8);
        }
    }

    public boolean isRemoteInputActive() {
        return this.mReplyLayout.getVisibility() == 0;
    }
}
