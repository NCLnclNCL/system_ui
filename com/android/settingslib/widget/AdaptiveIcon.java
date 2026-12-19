package com.android.settingslib.widget;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import com.android.settingslib.drawer.Tile;
import com.android.settingslib.drawer.TileUtils;

/* JADX INFO: loaded from: classes.dex */
public class AdaptiveIcon extends LayerDrawable {
    private static final String TAG = "AdaptiveHomepageIcon";
    private AdaptiveConstantState mAdaptiveConstantState;

    @VisibleForTesting(otherwise = 5)
    int mBackgroundColor;

    public AdaptiveIcon(Context context, Drawable drawable) {
        super(new Drawable[]{new AdaptiveIconShapeDrawable(context.getResources()), drawable});
        this.mBackgroundColor = -1;
        int dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.dashboard_tile_foreground_image_inset);
        setLayerInset(1, dimensionPixelSize, dimensionPixelSize, dimensionPixelSize, dimensionPixelSize);
        this.mAdaptiveConstantState = new AdaptiveConstantState(context, drawable);
    }

    public void setBackgroundColor(Context context, Tile tile) {
        int i;
        Bundle metaData = tile.getMetaData();
        if (metaData != null) {
            try {
                int color2 = metaData.getInt(TileUtils.META_DATA_PREFERENCE_ICON_BACKGROUND_ARGB, 0);
                if (color2 == 0 && (i = metaData.getInt(TileUtils.META_DATA_PREFERENCE_ICON_BACKGROUND_HINT, 0)) != 0) {
                    color2 = context.getPackageManager().getResourcesForApplication(tile.getPackageName()).getColor(i, null);
                }
                if (color2 != 0) {
                    setBackgroundColor(color2);
                    return;
                }
            } catch (PackageManager.NameNotFoundException unused) {
                Log.e(TAG, "Failed to set background color for " + tile.getPackageName());
            }
        }
        setBackgroundColor(context.getColor(R.color.homepage_generic_icon_background));
    }

    public void setBackgroundColor(int i) {
        this.mBackgroundColor = i;
        getDrawable(0).setColorFilter(i, PorterDuff.Mode.SRC_ATOP);
        Log.d(TAG, "Setting background color " + this.mBackgroundColor);
        this.mAdaptiveConstantState.mColor = i;
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public Drawable.ConstantState getConstantState() {
        return this.mAdaptiveConstantState;
    }

    @VisibleForTesting
    static class AdaptiveConstantState extends Drawable.ConstantState {
        int mColor;
        Context mContext;
        Drawable mDrawable;

        @Override // android.graphics.drawable.Drawable.ConstantState
        public int getChangingConfigurations() {
            return 0;
        }

        AdaptiveConstantState(Context context, Drawable drawable) {
            this.mContext = context;
            this.mDrawable = drawable;
        }

        @Override // android.graphics.drawable.Drawable.ConstantState
        public Drawable newDrawable() {
            AdaptiveIcon adaptiveIcon = new AdaptiveIcon(this.mContext, this.mDrawable);
            adaptiveIcon.setBackgroundColor(this.mColor);
            return adaptiveIcon;
        }
    }
}
