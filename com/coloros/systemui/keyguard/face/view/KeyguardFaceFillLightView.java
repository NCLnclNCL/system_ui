package com.coloros.systemui.keyguard.face.view;

import android.content.Context;
import android.content.res.Resources;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceFillLightView extends FrameLayout {
    private static final int FINGERPRINT_LOCATION_THRESHOLD = 375;
    private static final String TAG = "KeyguardFaceFillLightView";
    private static final float TEXT_AREA_MAX_WIDTH_SCALE = 0.8888889f;
    private TextView mContent;
    private Context mContext;
    private TextView mDismiss;
    private ImageView mFaceView;
    private String mLanguageTags;
    private TextView mTitle;
    private boolean mUpdateDisplaySize;

    public KeyguardFaceFillLightView(@NonNull Context context) {
        this(context, null);
    }

    public KeyguardFaceFillLightView(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public KeyguardFaceFillLightView(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public KeyguardFaceFillLightView(@NonNull Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mLanguageTags = "";
        this.mUpdateDisplaySize = true;
        this.mContext = context;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mTitle = (TextView) findViewById(R.id.keyguard_fill_light_title);
        this.mContent = (TextView) findViewById(R.id.keyguard_fill_light_content);
        this.mFaceView = (ImageView) findViewById(R.id.keyguard_fill_light_face);
        this.mDismiss = (TextView) findViewById(R.id.keyguard_fill_light_dismiss);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mUpdateDisplaySize) {
            this.mUpdateDisplaySize = false;
            updateDisplaySize();
        }
        String languageTags = this.mContext.getResources().getConfiguration().getLocales().toLanguageTags();
        if (languageTags == null || languageTags.equals(this.mLanguageTags)) {
            return;
        }
        this.mLanguageTags = languageTags;
        updateLocale();
    }

    public void handleResolutionChanged() {
        this.mUpdateDisplaySize = true;
    }

    private void updateLocale() {
        this.mTitle.setText(this.mContext.getResources().getString(R.string.keyguard_fill_light_title));
        this.mContent.setText(this.mContext.getResources().getString(R.string.keyguard_fill_light_content));
        this.mDismiss.setText(this.mContext.getResources().getString(R.string.keyguard_fill_light_button));
    }

    private void updateDisplaySize() {
        Context contextUpdateDisplayConfiguration = KeyguardUtils.updateDisplayConfiguration(this.mContext);
        this.mTitle.setTextSize(0, contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_title_font_size));
        this.mTitle.setMaxWidth((int) (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth() * TEXT_AREA_MAX_WIDTH_SCALE));
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mTitle.getLayoutParams();
        if (layoutParams != null) {
            layoutParams.topMargin = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_title_margintop);
            this.mTitle.setLayoutParams(layoutParams);
        }
        this.mContent.setTextSize(0, contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_content_font_size));
        this.mContent.setMaxWidth((int) (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth() * TEXT_AREA_MAX_WIDTH_SCALE));
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mContent.getLayoutParams();
        if (layoutParams2 != null) {
            layoutParams2.topMargin = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_content_margintop);
            this.mContent.setLayoutParams(layoutParams2);
        }
        FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) this.mFaceView.getLayoutParams();
        if (layoutParams3 != null) {
            layoutParams3.width = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_view_width);
            layoutParams3.height = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_view_height);
            layoutParams3.bottomMargin = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_view_marginbottom);
            this.mFaceView.setLayoutParams(layoutParams3);
        }
        this.mDismiss.setTextSize(0, contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_fill_light_button_font_size));
        updateLocation(contextUpdateDisplayConfiguration, this.mDismiss);
    }

    private void updateLocation(Context context, View view) {
        int iconLocation = KeyguardFeatureOption.isSupportOnScreenFingerprint() ? OnScreenFingerprintControl.getInstanace(this.mContext).getIconLocation() : -1;
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
            Resources resources = context.getResources();
            if (iconLocation >= FINGERPRINT_LOCATION_THRESHOLD) {
                layoutParams2.bottomMargin = resources.getDimensionPixelSize(R.dimen.keyguard_fill_light_button_marginbottom) - resources.getDimensionPixelSize(R.dimen.keyguard_fill_light_button_marginbottom_offset);
            } else {
                layoutParams2.bottomMargin = resources.getDimensionPixelSize(R.dimen.keyguard_fill_light_button_marginbottom);
            }
            view.setLayoutParams(layoutParams2);
        }
    }
}
