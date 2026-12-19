package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.qs.ColorQSCarrierTextController;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOperatorNameView extends TextView implements ColorQSCarrierTextController.CarrierTextCallback, DarkIconDispatcher.DarkReceiver {
    private CharSequence mCarrierText;
    private ColorQSCarrierTextController mCarrierTextController;
    private Locale mLocal;

    @Override // android.view.View
    public boolean isFocused() {
        return true;
    }

    public ColorOperatorNameView(Context context) {
        this(context, null);
    }

    public ColorOperatorNameView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorOperatorNameView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCarrierText = "";
        String string = getResources().getString(R.string.qs_carrier_separator);
        String string2 = getResources().getString(R.string.qs_carrier_separator);
        this.mCarrierTextController = ColorQSCarrierTextController.getInstance(this.mContext);
        this.mCarrierTextController.setListening(this);
        this.mCarrierTextController.setSeparator(string2, string);
        setTypeface(CommonUtils.getCommonNumFont(this.mContext));
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        ColorQSCarrierTextController colorQSCarrierTextController = this.mCarrierTextController;
        if (colorQSCarrierTextController != null) {
            colorQSCarrierTextController.updateCarrierTextInBgThread();
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mCarrierTextController.setListening(null);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mCarrierTextController.setListening(this);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (configuration.locale != this.mLocal) {
            this.mLocal = configuration.locale;
            setTypeface(CommonUtils.getCommonNumFont(this.mContext));
        }
    }

    @Override // com.coloros.systemui.qs.ColorQSCarrierTextController.CarrierTextCallback
    public void updateCarrierInfo(ColorQSCarrierTextController.ColorCarrierTextCallbackInfo colorCarrierTextCallbackInfo) {
        if (!this.mCarrierText.equals(colorCarrierTextCallbackInfo.carrierText)) {
            setText(colorCarrierTextCallbackInfo.carrierText);
        }
        this.mCarrierText = colorCarrierTextCallbackInfo.carrierText;
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        setTextColor(DarkIconDispatcher.getTint(rect, this, i));
    }
}
