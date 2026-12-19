package com.coloros.systemui.aod.aodclock.off.media;

import android.content.Context;
import android.media.MediaMetadata;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.helper.NotificationMediaHelper;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
public class AodMediaLayout extends LinearLayout implements NotificationMediaManager.MediaListener {
    private static final int MSG_UPDATE_LAYOUT = 0;
    private static final String TAG = "AodMediaLayout";
    private TextView mAuthorView;
    private TextView mContentView;
    private boolean mHasAddMetadataCallBack;
    private int mIconSize;
    private int mLayoutHeight;
    private String mMediaAuthor;
    private String mMediaDes;
    private ImageView mMediaIcon;
    private MediaMetadata mMediaMetadata;
    private int mMediaTextColor;
    private String mMediaTitle;
    private MediaVisibleListener mMediaVisibleListener;
    private LinearLayout mRootView;
    private AodMediaUpdateHandler mUpdateHandler;

    public interface MediaVisibleListener {
        void onMediaVisibleChanged(int i);
    }

    public AodMediaLayout(@NonNull Context context) {
        this(context, null);
    }

    public AodMediaLayout(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodMediaLayout(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        setOrientation(1);
        this.mUpdateHandler = new AodMediaUpdateHandler(this);
        if (!AodFeatureOptions.isSupportAod() || AodData.getInstance(context).isAodClose()) {
            return;
        }
        this.mIconSize = getContext().getResources().getDimensionPixelSize(R.dimen.aod_notification_icon_size);
        this.mLayoutHeight = getContext().getResources().getDimensionPixelSize(R.dimen.aod_music_height);
        if (AodData.getInstance(this.mContext).getAodEnableClockOnly() == 1 || AodFeatureOptions.isSupportRamLessAod()) {
            setVisibility(8);
            return;
        }
        this.mMediaTextColor = AodClockHelper.getInstance().getTextColorForLockScreen(this.mContext);
        this.mMediaMetadata = NotificationMediaHelper.getInstance().getMediaMetadata();
        if (this.mMediaMetadata != null) {
            addRootView();
            addMediaIcon();
            addMediaAuthor();
            addMediaContent();
            setVisibility(0);
        }
    }

    public void addMetadataCallBack() {
        if (this.mHasAddMetadataCallBack) {
            return;
        }
        this.mHasAddMetadataCallBack = true;
        NotificationMediaHelper.getInstance().addMetadataCallback(this);
    }

    public void onMediaLayoutDestroy() {
        if (this.mHasAddMetadataCallBack) {
            this.mHasAddMetadataCallBack = false;
            NotificationMediaHelper.getInstance().removeMetadataCallback(this);
        }
    }

    private static class AodMediaUpdateHandler extends Handler {
        private WeakReference<AodMediaLayout> mWeakReference;

        AodMediaUpdateHandler(AodMediaLayout aodMediaLayout) {
            this.mWeakReference = new WeakReference<>(aodMediaLayout);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            AodMediaLayout aodMediaLayout = this.mWeakReference.get();
            if (aodMediaLayout != null) {
                LogUtil.normal(LogUtil.TAG_AOD, AodMediaLayout.TAG, "AodMediaUpdateHandler: handleMessage,mMediaDes:" + aodMediaLayout.getMediaDes());
                if (TextUtils.isEmpty(aodMediaLayout.getMediaDes())) {
                    AodManager.getInstance(aodMediaLayout.getContext()).acquireWakeLock(1000L);
                    AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
                    aodMediaLayout.setVisibility(8);
                    AodClockHelper.getInstance().setAodSuspendState();
                }
            }
        }
    }

    public String getMediaDes() {
        return this.mMediaDes;
    }

    @Override // com.android.systemui.statusbar.NotificationMediaManager.MediaListener
    public void onMetadataOrStateChanged(MediaMetadata mediaMetadata, int i) {
        this.mUpdateHandler.removeMessages(0);
        if (mediaMetadata == null) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onMetadataChanged: metadata is null");
            this.mMediaDes = "";
            this.mUpdateHandler.sendEmptyMessageDelayed(0, 3000L);
            return;
        }
        if (this.mMediaMetadata == null) {
            this.mMediaMetadata = NotificationMediaHelper.getInstance().getMediaMetadata();
        }
        String strValueOf = String.valueOf(mediaMetadata.getDescription());
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onMetadataChanged: metadata " + strValueOf);
        if (TextUtils.equals(this.mMediaDes, strValueOf)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onMetadataChanged: media des is same to return. ");
            return;
        }
        setVisibility(0);
        this.mMediaDes = strValueOf;
        this.mMediaMetadata = mediaMetadata;
        updateMedia();
    }

    private void addRootView() {
        this.mRootView = new LinearLayout(getContext());
        this.mRootView.setOrientation(0);
        this.mRootView.setGravity(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, this.mLayoutHeight);
        layoutParams.gravity = 1;
        this.mRootView.setLayoutParams(layoutParams);
        addView(this.mRootView);
    }

    private void addMediaIcon() {
        this.mMediaIcon = new ImageView(getContext());
        int i = this.mIconSize;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i);
        layoutParams.gravity = 16;
        this.mMediaIcon.setLayoutParams(layoutParams);
        this.mMediaIcon.setImageDrawable(ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_clock_music_icon), this.mMediaTextColor));
        this.mRootView.addView(this.mMediaIcon, layoutParams);
    }

    private void addMediaAuthor() {
        this.mAuthorView = new TextView(getContext());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginStart(15);
        layoutParams.gravity = 16;
        this.mAuthorView.setLayoutParams(layoutParams);
        this.mAuthorView.setGravity(16);
        updateMediaAuthor();
        this.mRootView.addView(this.mAuthorView, layoutParams);
    }

    private void updateMediaAuthor() {
        MediaMetadata mediaMetadata = this.mMediaMetadata;
        if (mediaMetadata == null || this.mAuthorView == null) {
            return;
        }
        this.mMediaAuthor = mediaMetadata.getString("android.media.metadata.ARTIST");
        this.mAuthorView.setText(this.mMediaAuthor);
        this.mAuthorView.setEllipsize(TextUtils.TruncateAt.valueOf("END"));
        this.mAuthorView.setTextSize(1, 14.0f);
        this.mAuthorView.setSingleLine(true);
        this.mAuthorView.setTextColor(this.mMediaTextColor);
    }

    private void addMediaContent() {
        this.mContentView = new TextView(getContext());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginStart(15);
        layoutParams.gravity = 16;
        this.mContentView.setLayoutParams(layoutParams);
        this.mContentView.setGravity(16);
        updateMediaContent();
        this.mRootView.addView(this.mContentView, layoutParams);
    }

    private void updateMediaContent() {
        MediaMetadata mediaMetadata;
        if (this.mContentView == null || (mediaMetadata = this.mMediaMetadata) == null) {
            return;
        }
        this.mMediaTitle = mediaMetadata.getString("android.media.metadata.TITLE");
        this.mContentView.setText(this.mMediaTitle);
        this.mContentView.setEllipsize(TextUtils.TruncateAt.valueOf("END"));
        this.mContentView.setTextSize(1, 14.0f);
        this.mContentView.setSingleLine(true);
        this.mContentView.setTextColor(this.mMediaTextColor);
    }

    private void updateMedia() {
        AodManager.getInstance(this.mContext).acquireWakeLock(1000L);
        AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
        updateMediaAuthor();
        updateMediaContent();
        AodClockHelper.getInstance().setAodSuspendState();
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        super.setVisibility(i);
        MediaVisibleListener mediaVisibleListener = this.mMediaVisibleListener;
        if (mediaVisibleListener != null) {
            mediaVisibleListener.onMediaVisibleChanged(i);
        }
    }

    public void setMediaVisibleListener(MediaVisibleListener mediaVisibleListener) {
        this.mMediaVisibleListener = mediaVisibleListener;
    }
}
