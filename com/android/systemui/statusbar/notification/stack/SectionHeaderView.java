package com.android.systemui.statusbar.notification.stack;

import android.content.Context;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.internal.util.Preconditions;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SectionHeaderView extends ActivatableNotificationView {
    private static final String TAG = "SectionHeaderView";
    private ImageView mClearAllButton;
    private ViewGroup mContents;
    private TextView mLabelView;
    private View.OnClickListener mOnClearClickListener;
    private final RectF mTmpRect;

    public SectionHeaderView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mOnClearClickListener = null;
        this.mTmpRect = new RectF();
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mContents = (ViewGroup) Preconditions.checkNotNull(findViewById(R.id.content));
        bindContents();
    }

    private void bindContents() {
        this.mLabelView = (TextView) Preconditions.checkNotNull(findViewById(R.id.header_label));
        this.mClearAllButton = (ImageView) Preconditions.checkNotNull(findViewById(R.id.btn_clear_all));
        View.OnClickListener onClickListener = this.mOnClearClickListener;
        if (onClickListener != null) {
            this.mClearAllButton.setOnClickListener(onClickListener);
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    protected View getContentView() {
        return this.mContents;
    }

    void reinflateContents() {
        this.mContents.removeAllViews();
        LayoutInflater.from(getContext()).inflate(R.layout.status_bar_notification_section_header_contents, this.mContents);
        bindContents();
    }

    void refreshContentLabel() {
        this.mLabelView = (TextView) findViewById(R.id.header_label);
        TextView textView = this.mLabelView;
        if (textView != null) {
            textView.setTypeface(Typeface.DEFAULT);
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "refresh ContentLabel font when config changes");
            }
        }
    }

    void onUiModeChanged() {
        updateBackgroundColors();
        this.mLabelView.setTextColor(getContext().getColor(R.color.notification_section_header_label_color));
        this.mClearAllButton.setImageResource(R.drawable.status_bar_notification_section_header_clear_btn);
    }

    void setAreThereDismissableGentleNotifs(boolean z) {
        this.mClearAllButton.setVisibility(z ? 0 : 8);
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    protected boolean disallowSingleClick(MotionEvent motionEvent) {
        this.mTmpRect.set(this.mClearAllButton.getLeft(), this.mClearAllButton.getTop(), this.mClearAllButton.getLeft() + this.mClearAllButton.getWidth(), this.mClearAllButton.getTop() + this.mClearAllButton.getHeight());
        return this.mTmpRect.contains(motionEvent.getX(), motionEvent.getY());
    }

    void setOnHeaderClickListener(View.OnClickListener onClickListener) {
        this.mContents.setOnClickListener(onClickListener);
    }

    void setOnClearAllClickListener(View.OnClickListener onClickListener) {
        this.mOnClearClickListener = onClickListener;
        this.mClearAllButton.setOnClickListener(onClickListener);
    }
}
