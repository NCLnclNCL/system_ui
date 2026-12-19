package com.coloros.systemui.common.helper;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.systemui.R;
import com.color.support.widget.banner.UIUtil;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.gesture.sidegesture.ColorSideGestureConfiguration;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenDecorationsHelper {
    private static volatile ScreenDecorationsHelper sInstance;
    private int mBaseDensity;
    private int mStableDensity;
    private static final int[] ROTATION = {0, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY, 90, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA};
    private static boolean sIsHoleScreen = false;

    private ScreenDecorationsHelper() {
        sIsHoleScreen = StatusBarUtils.getScreenHoleWidth() > 0;
    }

    public static ScreenDecorationsHelper getInstance() {
        if (sInstance == null) {
            synchronized (StatusBarHelper.class) {
                if (sInstance == null) {
                    sInstance = new ScreenDecorationsHelper();
                }
            }
        }
        return sInstance;
    }

    public void setupDecorations(View view, View view2) {
        Resources resources = view.getResources();
        ImageView imageView = (ImageView) view.findViewById(R.id.left);
        ImageView imageView2 = (ImageView) view.findViewById(R.id.right);
        ImageView imageView3 = (ImageView) view2.findViewById(R.id.left);
        ImageView imageView4 = (ImageView) view2.findViewById(R.id.right);
        this.mBaseDensity = ((ScreenSizeHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class)).getBaseDisplayDensity();
        this.mStableDensity = ((ScreenSizeHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class)).getStableDisplayDensity();
        int identifier = resources.getIdentifier("oppo_rc_top_left", "drawable", "oppo");
        int identifier2 = resources.getIdentifier("oppo_rc_top_right", "drawable", "oppo");
        int identifier3 = resources.getIdentifier("oppo_rc_bottom_left", "drawable", "oppo");
        int identifier4 = resources.getIdentifier("oppo_rc_bottom_right", "drawable", "oppo");
        if (FeatureOption.isEarScreen() && !sIsHoleScreen) {
            int identifier5 = resources.getIdentifier("oppo_rc_cutout", "drawable", "oppo");
            ImageView imageView5 = (ImageView) view.findViewById(R.id.cutout);
            imageView5.setImageResource(identifier5);
            setupImageView(resources, identifier5, imageView5);
            imageView5.setVisibility(0);
        }
        setupImageView(resources, identifier, imageView);
        setupImageView(resources, identifier2, imageView2);
        setupImageView(resources, identifier4, imageView4);
        setupImageView(resources, identifier3, imageView3);
        LogUtil.internal(LogUtil.TAG_COMMON, "ScreenDecorationsHelper", "setupDecorations sIsHoleScreen = " + sIsHoleScreen + " earScreen = " + FeatureOption.isEarScreen() + " topLeft = " + identifier);
    }

    private void setupImageView(Resources resources, int i, ImageView imageView) {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(resources, i);
        if (bitmapDecodeResource != null) {
            int width = (bitmapDecodeResource.getWidth() * this.mStableDensity) / this.mBaseDensity;
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) imageView.getLayoutParams();
            layoutParams.width = width;
            layoutParams.height = width;
            imageView.setImageBitmap(bitmapDecodeResource);
        }
    }

    public void updateView(View view, View view2, int i) {
        View viewFindViewById = view.findViewById(R.id.left);
        View viewFindViewById2 = view.findViewById(R.id.right);
        View viewFindViewById3 = view2.findViewById(R.id.right);
        View viewFindViewById4 = view2.findViewById(R.id.left);
        View viewFindViewById5 = view.findViewById(R.id.cutout);
        if (i == 0) {
            updateView(viewFindViewById, 51, ROTATION[i]);
            updateView(viewFindViewById2, 53, ROTATION[i]);
            updateView(viewFindViewById4, 83, ROTATION[i]);
            updateView(viewFindViewById3, 85, ROTATION[i]);
            updateView(viewFindViewById5, 49, ROTATION[i]);
            return;
        }
        if (i == 1) {
            updateView(viewFindViewById, 83, ROTATION[i]);
            updateView(viewFindViewById2, 51, ROTATION[i]);
            updateView(viewFindViewById4, 85, ROTATION[i]);
            updateView(viewFindViewById3, 53, ROTATION[i]);
            updateView(viewFindViewById5, 19, ROTATION[i]);
            return;
        }
        if (i == 3) {
            updateView(viewFindViewById, 85, ROTATION[i]);
            updateView(viewFindViewById2, 83, ROTATION[i]);
            updateView(viewFindViewById4, 53, ROTATION[i]);
            updateView(viewFindViewById3, 51, ROTATION[i]);
            updateView(viewFindViewById5, 81, ROTATION[i]);
            return;
        }
        if (i == 2) {
            updateView(viewFindViewById, 53, ROTATION[i]);
            updateView(viewFindViewById2, 85, ROTATION[i]);
            updateView(viewFindViewById4, 51, ROTATION[i]);
            updateView(viewFindViewById3, 83, ROTATION[i]);
            updateView(viewFindViewById5, 21, ROTATION[i]);
        }
    }

    private void updateView(View view, int i, int i2) {
        ((FrameLayout.LayoutParams) view.getLayoutParams()).gravity = i;
        view.setRotation(i2);
    }
}
