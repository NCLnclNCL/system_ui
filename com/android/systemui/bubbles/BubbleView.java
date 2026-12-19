package com.android.systemui.bubbles;

import android.animation.ValueAnimator;
import android.app.Notification;
import android.content.Context;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.InsetDrawable;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import androidx.core.view.ViewCompat;
import com.android.internal.graphics.ColorUtils;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;

/* JADX INFO: loaded from: classes2.dex */
public class BubbleView extends FrameLayout {
    private static final int DARK_ICON_ALPHA = 180;
    private static final int DEFAULT_BACKGROUND_COLOR = -3355444;
    private static final double ICON_MIN_CONTRAST = 4.1d;
    private static final String TAG = "BubbleView";
    private static final float WHITE_SCRIM_ALPHA = 0.54f;
    private int mBadgeColor;
    private BadgedImageView mBadgedImageView;
    private Context mContext;
    private NotificationEntry mEntry;
    private int mIconInset;
    private int mPadding;
    private boolean mSuppressDot;

    public BubbleView(Context context) {
        this(context, null);
    }

    public BubbleView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BubbleView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public BubbleView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mSuppressDot = false;
        this.mContext = context;
        this.mPadding = getResources().getDimensionPixelSize(R.dimen.bubble_view_padding);
        this.mIconInset = getResources().getDimensionPixelSize(R.dimen.bubble_icon_inset);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBadgedImageView = (BadgedImageView) findViewById(R.id.bubble_image);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    public void setNotif(NotificationEntry notificationEntry) {
        this.mEntry = notificationEntry;
        updateViews();
    }

    public NotificationEntry getEntry() {
        return this.mEntry;
    }

    public String getKey() {
        NotificationEntry notificationEntry = this.mEntry;
        if (notificationEntry != null) {
            return notificationEntry.key;
        }
        return null;
    }

    public void update(NotificationEntry notificationEntry) {
        this.mEntry = notificationEntry;
        updateViews();
    }

    public ExpandableNotificationRow getRowView() {
        NotificationEntry notificationEntry = this.mEntry;
        if (notificationEntry != null) {
            return notificationEntry.getRow();
        }
        return null;
    }

    void updateDotVisibility(boolean z) {
        updateDotVisibility(z, null);
    }

    void setSuppressDot(boolean z, boolean z2) {
        this.mSuppressDot = z;
        updateDotVisibility(z2);
    }

    void setDotPosition(final boolean z, boolean z2) {
        if (z2 && z != this.mBadgedImageView.getDotPosition() && !this.mSuppressDot) {
            animateDot(false, new Runnable() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleView$8ligGzJrQjv0I1bfTGAaM0-HpBQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setDotPosition$0$BubbleView(z);
                }
            });
        } else {
            this.mBadgedImageView.setDotPosition(z);
        }
    }

    public /* synthetic */ void lambda$setDotPosition$0$BubbleView(boolean z) {
        this.mBadgedImageView.setDotPosition(z);
        animateDot(true, null);
    }

    boolean getDotPositionOnLeft() {
        return this.mBadgedImageView.getDotPosition();
    }

    private void updateDotVisibility(boolean z, Runnable runnable) {
        boolean z2 = getEntry().showInShadeWhenBubble() && !this.mSuppressDot;
        if (z) {
            animateDot(z2, runnable);
        } else {
            this.mBadgedImageView.setShowDot(z2);
        }
    }

    private void animateDot(final boolean z, final Runnable runnable) {
        if (this.mBadgedImageView.isShowingDot() != z) {
            if (z) {
                this.mBadgedImageView.setShowDot(true);
            }
            this.mBadgedImageView.clearAnimation();
            this.mBadgedImageView.animate().setDuration(200L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleView$ZKBfBG7GijRplpU_8yCIB0NuyLk
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$animateDot$1$BubbleView(z, valueAnimator);
                }
            }).withEndAction(new Runnable() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleView$xA_RAS_mSp_JlDsmI3wc705YhoQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$animateDot$2$BubbleView(z, runnable);
                }
            }).start();
        }
    }

    public /* synthetic */ void lambda$animateDot$1$BubbleView(boolean z, ValueAnimator valueAnimator) {
        float animatedFraction = valueAnimator.getAnimatedFraction();
        if (!z) {
            animatedFraction = 1.0f - animatedFraction;
        }
        this.mBadgedImageView.setDotScale(animatedFraction);
    }

    public /* synthetic */ void lambda$animateDot$2$BubbleView(boolean z, Runnable runnable) {
        if (!z) {
            this.mBadgedImageView.setShowDot(false);
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    void updateViews() {
        Icon smallIcon;
        NotificationEntry notificationEntry = this.mEntry;
        if (notificationEntry == null) {
            return;
        }
        Notification.BubbleMetadata bubbleMetadata = notificationEntry.getBubbleMetadata();
        Notification notification = this.mEntry.notification.getNotification();
        boolean z = true;
        if (bubbleMetadata != null) {
            smallIcon = bubbleMetadata.getIcon();
            if (smallIcon.getType() == 5) {
                z = false;
            }
        } else {
            z = notification.getLargeIcon() == null;
            smallIcon = z ? notification.getSmallIcon() : notification.getLargeIcon();
        }
        Drawable drawableLoadDrawable = smallIcon.loadDrawable(this.mContext);
        if (z) {
            this.mBadgedImageView.setImageDrawable(buildIconWithTint(drawableLoadDrawable, notification.color));
        } else {
            this.mBadgedImageView.setImageDrawable(drawableLoadDrawable);
        }
        int iDetermineDominateColor = determineDominateColor(drawableLoadDrawable, notification.color);
        this.mBadgeColor = iDetermineDominateColor;
        this.mBadgedImageView.setDotColor(iDetermineDominateColor);
        animateDot(this.mEntry.showInShadeWhenBubble(), null);
    }

    int getBadgeColor() {
        return this.mBadgeColor;
    }

    private Drawable buildIconWithTint(Drawable drawable, int i) {
        return new AdaptiveIconDrawable(new ColorDrawable(i), new InsetDrawable(checkTint(drawable, i), this.mIconInset));
    }

    private Drawable checkTint(Drawable drawable, int i) {
        int alphaComponent = ColorUtils.setAlphaComponent(i, 255);
        if (alphaComponent == 0) {
            alphaComponent = DEFAULT_BACKGROUND_COLOR;
        }
        drawable.setTint(-1);
        if (ColorUtils.calculateContrast(-1, alphaComponent) < ICON_MIN_CONTRAST) {
            drawable.setTint(ColorUtils.setAlphaComponent(ViewCompat.MEASURED_STATE_MASK, 180));
        }
        return drawable;
    }

    private int determineDominateColor(Drawable drawable, int i) {
        return ColorUtils.blendARGB(i, -1, WHITE_SCRIM_ALPHA);
    }
}
