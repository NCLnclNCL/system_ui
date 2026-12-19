package com.android.systemui.statusbar.notification.row.wrapper;

import android.content.Context;
import android.content.res.ColorStateList;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.metrics.LogMaker;
import android.os.Handler;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import java.util.Timer;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationMediaTemplateViewWrapper extends NotificationTemplateViewWrapper {
    private static final String COMPACT_MEDIA_TAG = "media";
    private static final long PROGRESS_UPDATE_INTERVAL = 1000;
    private static final String TAG = "NotificationMediaTemplateViewWrapper";
    private View mActions;
    private Context mContext;
    private long mDuration;
    private final Handler mHandler;
    private MediaController.Callback mMediaCallback;
    private MediaController mMediaController;
    private NotificationMediaManager mMediaManager;
    private MediaMetadata mMediaMetadata;
    private MetricsLogger mMetricsLogger;
    protected final Runnable mOnUpdateTimerTick;
    private boolean mPlaying;
    private SeekBar mSeekBar;
    private TextView mSeekBarElapsedTime;
    private Timer mSeekBarTimer;
    private TextView mSeekBarTotalTime;
    private View mSeekBarView;

    @VisibleForTesting
    protected SeekBar.OnSeekBarChangeListener mSeekListener;

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public boolean isNeedUpdatePadding() {
        return true;
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationTemplateViewWrapper, com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public boolean shouldClipToRounding(boolean z, boolean z2) {
        return true;
    }

    protected NotificationMediaTemplateViewWrapper(Context context, View view, ExpandableNotificationRow expandableNotificationRow) {
        super(context, view, expandableNotificationRow);
        this.mHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        this.mDuration = 0L;
        this.mSeekListener = new SeekBar.OnSeekBarChangeListener() { // from class: com.android.systemui.statusbar.notification.row.wrapper.NotificationMediaTemplateViewWrapper.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (NotificationMediaTemplateViewWrapper.this.mMediaController != null) {
                    NotificationMediaTemplateViewWrapper.this.mMediaController.getTransportControls().seekTo(NotificationMediaTemplateViewWrapper.this.mSeekBar.getProgress());
                    NotificationMediaTemplateViewWrapper.this.mMetricsLogger.write(NotificationMediaTemplateViewWrapper.this.newLog(6));
                }
            }
        };
        this.mMediaCallback = new MediaController.Callback() { // from class: com.android.systemui.statusbar.notification.row.wrapper.NotificationMediaTemplateViewWrapper.2
            @Override // android.media.session.MediaController.Callback
            public void onSessionDestroyed() {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    LogUtil.internal(LogUtil.TAG_NOTIFICATION, NotificationMediaTemplateViewWrapper.TAG, "onSessionDestroyed");
                }
                NotificationMediaTemplateViewWrapper.this.clearTimer();
                NotificationMediaTemplateViewWrapper.this.mMediaController.unregisterCallback(this);
            }

            @Override // android.media.session.MediaController.Callback
            public void onPlaybackStateChanged(PlaybackState playbackState) {
                if (playbackState == null) {
                    return;
                }
                if (playbackState.getState() != 3) {
                    NotificationMediaTemplateViewWrapper.this.updatePlaybackUi(playbackState);
                    NotificationMediaTemplateViewWrapper.this.clearTimer();
                    return;
                }
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    if (NotificationMediaTemplateViewWrapper.this.mPlaying || NotificationMediaTemplateViewWrapper.this.mSeekBarTimer != null || NotificationMediaTemplateViewWrapper.this.mSeekBarView == null || NotificationMediaTemplateViewWrapper.this.mSeekBarView.getVisibility() == 8) {
                        return;
                    }
                    NotificationMediaTemplateViewWrapper.this.startTimer();
                    return;
                }
                if (NotificationMediaTemplateViewWrapper.this.mSeekBarTimer != null || NotificationMediaTemplateViewWrapper.this.mSeekBarView == null || NotificationMediaTemplateViewWrapper.this.mSeekBarView.getVisibility() == 8) {
                    return;
                }
                NotificationMediaTemplateViewWrapper.this.startTimer();
            }

            @Override // android.media.session.MediaController.Callback
            public void onMetadataChanged(MediaMetadata mediaMetadata) {
                if (NotificationMediaTemplateViewWrapper.this.mMediaMetadata == null || !NotificationMediaTemplateViewWrapper.this.mMediaMetadata.equals(mediaMetadata)) {
                    NotificationMediaTemplateViewWrapper.this.mMediaMetadata = mediaMetadata;
                    NotificationMediaTemplateViewWrapper.this.updateDuration();
                }
            }
        };
        this.mOnUpdateTimerTick = new Runnable() { // from class: com.android.systemui.statusbar.notification.row.wrapper.NotificationMediaTemplateViewWrapper.4
            @Override // java.lang.Runnable
            public void run() {
                if (NotificationMediaTemplateViewWrapper.this.mMediaController == null || NotificationMediaTemplateViewWrapper.this.mSeekBar == null) {
                    NotificationMediaTemplateViewWrapper.this.clearTimer();
                    return;
                }
                PlaybackState playbackState = NotificationMediaTemplateViewWrapper.this.mMediaController.getPlaybackState();
                NotificationMediaTemplateViewWrapper.this.updateSeekBarView();
                if (playbackState != null) {
                    NotificationMediaTemplateViewWrapper.this.updatePlaybackUi(playbackState);
                } else {
                    NotificationMediaTemplateViewWrapper.this.clearTimer();
                }
            }
        };
        this.mContext = context;
        this.mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        this.mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);
    }

    private void resolveViews() {
        boolean z;
        this.mActions = this.mView.findViewById(ResourceUtil.android_id_media_actions);
        MediaSession.Token token = (MediaSession.Token) this.mRow.getEntry().notification.getNotification().extras.getParcelable(NotificationCompat.EXTRA_MEDIA_SESSION);
        boolean showCompactMediaSeekbar = this.mMediaManager.getShowCompactMediaSeekbar();
        if (token == null || (COMPACT_MEDIA_TAG.equals(this.mView.getTag()) && !showCompactMediaSeekbar)) {
            View view = this.mSeekBarView;
            if (view != null) {
                view.setVisibility(8);
                return;
            }
            return;
        }
        MediaController mediaController = this.mMediaController;
        if (mediaController == null || !mediaController.getSessionToken().equals(token)) {
            MediaController mediaController2 = this.mMediaController;
            if (mediaController2 != null) {
                mediaController2.unregisterCallback(this.mMediaCallback);
            }
            this.mMediaController = new MediaController(this.mContext, token);
            z = true;
        } else {
            z = false;
        }
        MediaController mediaController3 = this.mMediaController;
        if (mediaController3 == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mMediaController is null");
            return;
        }
        this.mMediaMetadata = mediaController3.getMetadata();
        MediaMetadata mediaMetadata = this.mMediaMetadata;
        if (mediaMetadata != null) {
            if (mediaMetadata.getLong("android.media.metadata.DURATION") <= 0) {
                View view2 = this.mSeekBarView;
                if (view2 != null && view2.getVisibility() != 8) {
                    this.mSeekBarView.setVisibility(8);
                    this.mMetricsLogger.write(newLog(2));
                    clearTimer();
                    return;
                } else {
                    if (this.mSeekBarView == null && z) {
                        this.mMetricsLogger.write(newLog(2));
                        return;
                    }
                    return;
                }
            }
            View view3 = this.mSeekBarView;
            if (view3 != null && view3.getVisibility() == 8) {
                this.mSeekBarView.setVisibility(0);
                this.mMetricsLogger.write(newLog(1));
                updateDuration();
                startTimer();
                initPlaybackUi();
            }
        }
        ViewStub viewStub = (ViewStub) this.mView.findViewById(ResourceUtil.android_id_notification_media_seekbar_container);
        if (viewStub instanceof ViewStub) {
            viewStub.setLayoutInflater(LayoutInflater.from(viewStub.getContext()));
            viewStub.setLayoutResource(ResourceUtil.android_layout_notification_material_media_seekbar);
            this.mSeekBarView = viewStub.inflate();
            this.mMetricsLogger.write(newLog(1));
            this.mSeekBar = (SeekBar) this.mSeekBarView.findViewById(ResourceUtil.android_id_notification_media_progress_bar);
            this.mSeekBar.setOnSeekBarChangeListener(this.mSeekListener);
            this.mSeekBarElapsedTime = (TextView) this.mSeekBarView.findViewById(ResourceUtil.android_id_notification_media_elapsed_time);
            this.mSeekBarTotalTime = (TextView) this.mSeekBarView.findViewById(ResourceUtil.android_id_notification_media_total_time);
            if (this.mSeekBarTimer == null) {
                MediaController mediaController4 = this.mMediaController;
                if (mediaController4 != null && canSeekMedia(mediaController4.getPlaybackState())) {
                    this.mMetricsLogger.write(newLog(3, 1));
                } else {
                    setScrubberVisible(false);
                }
                updateDuration();
                startTimer();
                this.mMediaController.registerCallback(this.mMediaCallback);
                initPlaybackUi();
            }
        }
        updateSeekBarTint(this.mSeekBarView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimer() {
        clearTimer();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mPlaying = true;
        }
        updateSeekBarView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSeekBarView() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (this.mPlaying) {
                this.mHandler.postDelayed(this.mOnUpdateTimerTick, 1000L);
                return;
            }
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "updateSeekBarView mPlaying:" + this.mPlaying);
            return;
        }
        this.mSeekBarView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.notification.row.wrapper.NotificationMediaTemplateViewWrapper.3
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                NotificationMediaTemplateViewWrapper.this.mSeekBarView.getViewTreeObserver().removeOnPreDrawListener(this);
                NotificationMediaTemplateViewWrapper.this.mHandler.postDelayed(NotificationMediaTemplateViewWrapper.this.mOnUpdateTimerTick, 1000L);
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearTimer() {
        if (ColorOSFeatureOption.isColorOSStyle() && this.mPlaying) {
            this.mPlaying = false;
            if (this.mHandler.hasCallbacks(this.mOnUpdateTimerTick)) {
                this.mHandler.removeCallbacks(this.mOnUpdateTimerTick);
            }
        }
        Timer timer = this.mSeekBarTimer;
        if (timer != null) {
            timer.cancel();
            this.mSeekBarTimer.purge();
            this.mSeekBarTimer = null;
        }
    }

    private boolean canSeekMedia(PlaybackState playbackState) {
        return (playbackState == null || (playbackState.getActions() & 256) == 0) ? false : true;
    }

    private void setScrubberVisible(boolean z) {
        SeekBar seekBar = this.mSeekBar;
        if (seekBar == null || seekBar.isEnabled() == z) {
            return;
        }
        this.mSeekBar.getThumb().setAlpha(z ? 255 : 0);
        this.mSeekBar.setEnabled(z);
        this.mMetricsLogger.write(newLog(3, z ? 1 : 0));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDuration() {
        MediaMetadata mediaMetadata = this.mMediaMetadata;
        if (mediaMetadata == null || this.mSeekBar == null) {
            return;
        }
        long j = mediaMetadata.getLong("android.media.metadata.DURATION");
        if (this.mDuration != j) {
            this.mDuration = j;
            this.mSeekBar.setMax((int) this.mDuration);
            this.mSeekBarTotalTime.setText(millisecondsToTimeString(j));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePlaybackUi(PlaybackState playbackState) {
        long position = playbackState.getPosition();
        this.mSeekBar.setProgress((int) position);
        this.mSeekBarElapsedTime.setText(millisecondsToTimeString(position));
        setScrubberVisible(canSeekMedia(playbackState));
    }

    private String millisecondsToTimeString(long j) {
        return DateUtils.formatElapsedTime(j / 1000);
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationTemplateViewWrapper, com.coloros.systemui.notification.base.NotificationTemplateViewWrapperBase, com.android.systemui.statusbar.notification.row.wrapper.NotificationHeaderViewWrapper, com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public void onContentUpdated(ExpandableNotificationRow expandableNotificationRow) {
        resolveViews();
        super.onContentUpdated(expandableNotificationRow);
    }

    private void updateSeekBarTint(View view) {
        if (view == null || getNotificationHeader() == null) {
            return;
        }
        int originalIconColor = getNotificationHeader().getOriginalIconColor();
        this.mSeekBarElapsedTime.setTextColor(originalIconColor);
        this.mSeekBarTotalTime.setTextColor(originalIconColor);
        this.mSeekBarTotalTime.setShadowLayer(1.5f, 1.5f, 1.5f, this.mBackgroundColor);
        ColorStateList colorStateListValueOf = ColorStateList.valueOf(originalIconColor);
        this.mSeekBar.setThumbTintList(colorStateListValueOf);
        ColorStateList colorStateListWithAlpha = colorStateListValueOf.withAlpha(192);
        this.mSeekBar.setProgressTintList(colorStateListWithAlpha);
        this.mSeekBar.setProgressBackgroundTintList(colorStateListWithAlpha.withAlpha(128));
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationTemplateViewWrapper, com.android.systemui.statusbar.notification.row.wrapper.NotificationHeaderViewWrapper
    protected void updateTransformedTypes() {
        super.updateTransformedTypes();
        if (this.mActions != null) {
            this.mTransformationHelper.addTransformedView(5, this.mActions);
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public boolean isDimmable() {
        return getCustomBackgroundColor() == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public LogMaker newLog(int i) {
        return new LogMaker(1743).setType(i).setPackageName(this.mRow.getEntry().notification.getPackageName());
    }

    private LogMaker newLog(int i, int i2) {
        return new LogMaker(1743).setType(i).setSubtype(i2).setPackageName(this.mRow.getEntry().notification.getPackageName());
    }

    private void initPlaybackUi() {
        PlaybackState playbackState = this.mMediaController.getPlaybackState();
        if (playbackState != null) {
            updatePlaybackUi(playbackState);
        }
    }
}
