package com.android.systemui.colorextraction;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import androidx.core.view.ViewCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.internal.colorextraction.types.ExtractionType;
import com.android.internal.colorextraction.types.Tonal;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dumpable;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManager;
import com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.Arrays;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class SysuiColorExtractor extends ColorExtractor implements Dumpable, ConfigurationController.ConfigurationListener {
    private static final String TAG = "SysuiColorExtractor";
    private final ColorExtractor.GradientColors mBackdropColors;
    private Context mContext;
    private boolean mHasMediaArtwork;
    private boolean mIsPictorialShowing;
    private int mMainColor;
    private final ColorExtractor.GradientColors mNeutralColorsLock;
    private boolean mSupportsDarkText;
    private final Tonal mTonal;
    private final WallpaperChangeWatcher.Observer mWallpaperObserver;

    @Inject
    public SysuiColorExtractor(Context context, ConfigurationController configurationController) {
        this(context, new Tonal(context), configurationController, (WallpaperManager) context.getSystemService(WallpaperManager.class), false);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @VisibleForTesting
    public SysuiColorExtractor(Context context, ExtractionType extractionType, ConfigurationController configurationController, WallpaperManager wallpaperManager, boolean z) {
        super(context, extractionType, z, wallpaperManager);
        this.mMainColor = ViewCompat.MEASURED_STATE_MASK;
        this.mWallpaperObserver = new WallpaperChangeWatcher.Observer() { // from class: com.android.systemui.colorextraction.SysuiColorExtractor.1
            @Override // com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher.Observer
            public void onWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo) {
                if (keyguardWallpaperInfo == null) {
                    return;
                }
                if (keyguardWallpaperInfo.isPictorialType()) {
                    SysuiColorExtractor.this.mIsPictorialShowing = true;
                    WallpaperColorManager.getInstance().updateWallpaper(null);
                } else {
                    SysuiColorExtractor.this.mIsPictorialShowing = false;
                }
                SysuiColorExtractor.this.applyColors();
            }
        };
        this.mTonal = extractionType instanceof Tonal ? (Tonal) extractionType : new Tonal(context);
        this.mNeutralColorsLock = new ColorExtractor.GradientColors();
        configurationController.addCallback(this);
        this.mBackdropColors = new ColorExtractor.GradientColors();
        this.mBackdropColors.setMainColor(ViewCompat.MEASURED_STATE_MASK);
        if (wallpaperManager != null) {
            wallpaperManager.removeOnColorsChangedListener(this);
            wallpaperManager.addOnColorsChangedListener(this, null, -1);
        }
        this.mContext = context;
        WallpaperChangeWatcher.getInstance().addCallback(this.mWallpaperObserver);
    }

    protected void extractWallpaperColors() {
        super.extractWallpaperColors();
        Tonal tonal = this.mTonal;
        if (tonal == null) {
            return;
        }
        tonal.applyFallback(this.mLockColors == null ? this.mSystemColors : this.mLockColors, this.mNeutralColorsLock);
        this.mNeutralColorsLock.setSupportsDarkText(this.mSupportsDarkText);
        this.mNeutralColorsLock.setMainColor(this.mMainColor);
    }

    public void onColorsChanged(WallpaperColors wallpaperColors, int i, int i2) {
        if (i2 != KeyguardUpdateMonitor.getCurrentUser()) {
            return;
        }
        if ((i & 2) != 0) {
            this.mTonal.applyFallback(wallpaperColors, this.mNeutralColorsLock);
            this.mNeutralColorsLock.setSupportsDarkText(this.mSupportsDarkText);
            this.mNeutralColorsLock.setMainColor(this.mMainColor);
        }
        super.onColorsChanged(wallpaperColors, i);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        extractWallpaperColors();
        triggerColorsChanged(3);
    }

    public ColorExtractor.GradientColors getColors(int i, int i2) {
        if (this.mHasMediaArtwork && (i & 2) != 0) {
            return this.mBackdropColors;
        }
        return super.getColors(i, i2);
    }

    public ColorExtractor.GradientColors getNeutralColors() {
        return this.mHasMediaArtwork ? this.mBackdropColors : this.mNeutralColorsLock;
    }

    public void setHasMediaArtwork(boolean z) {
        if (this.mHasMediaArtwork != z) {
            this.mHasMediaArtwork = z;
            triggerColorsChanged(2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyColors() {
        boolean zIsLightWallpaper = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isLightWallpaper();
        boolean z = true;
        boolean z2 = zIsLightWallpaper && !this.mIsPictorialShowing;
        KgdLogUtil.normal(TAG, "isLightWallpaper = " + zIsLightWallpaper + " supportsDarkText = " + z2);
        if (this.mSupportsDarkText != z2) {
            this.mNeutralColorsLock.setSupportsDarkText(z2);
            this.mSupportsDarkText = z2;
            int i = z2 ? -1 : ViewCompat.MEASURED_STATE_MASK;
            this.mNeutralColorsLock.setMainColor(i);
            this.mMainColor = i;
        } else {
            z = false;
        }
        if (z) {
            triggerColorsChanged(2);
        }
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("SysuiColorExtractor:");
        printWriter.println("  Current wallpaper colors:");
        printWriter.println("    system: " + this.mSystemColors);
        printWriter.println("    lock: " + this.mLockColors);
        ColorExtractor.GradientColors[] gradientColorsArr = (ColorExtractor.GradientColors[]) this.mGradientColors.get(1);
        ColorExtractor.GradientColors[] gradientColorsArr2 = (ColorExtractor.GradientColors[]) this.mGradientColors.get(2);
        printWriter.println("  Gradients:");
        printWriter.println("    system: " + Arrays.toString(gradientColorsArr));
        printWriter.println("    lock: " + Arrays.toString(gradientColorsArr2));
        printWriter.println("  Neutral colors: " + this.mNeutralColorsLock);
        printWriter.println("  Has media backdrop: " + this.mHasMediaArtwork);
    }
}
