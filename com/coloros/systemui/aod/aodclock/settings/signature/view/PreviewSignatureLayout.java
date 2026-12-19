package com.coloros.systemui.aod.aodclock.settings.signature.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewSignatureLayout extends FrameLayout {
    private VerticalTextView mPreviewView;

    public PreviewSignatureLayout(Context context) {
        this(context, null);
    }

    public PreviewSignatureLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewSignatureLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPreviewView = new VerticalTextView(context);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 16;
        addView(this.mPreviewView, layoutParams);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateSignature();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    public void updateSignature() {
        AodSignatureData aodSignatureData = AodSignatureData.getInstance(getContext());
        String previewSignatureText = aodSignatureData.getPreviewSignatureText();
        AodSignatureData.RealmeGradientColor signatureColorByIndex = aodSignatureData.getSignatureColorByIndex(aodSignatureData.getPreviewSignatureColorIndex());
        int signatureTextSize = aodSignatureData.getSignatureTextSize(aodSignatureData.getPreviewSignatureTextSizeIndex());
        Typeface typefaceLoadTypeFace = aodSignatureData.loadTypeFace(getContext(), aodSignatureData.getPreviewFontTypefaceIndex());
        int previewAlignType = aodSignatureData.getPreviewAlignType();
        this.mPreviewView.setText(previewSignatureText);
        this.mPreviewView.setColor(signatureColorByIndex);
        this.mPreviewView.setFontSize(signatureTextSize);
        if (typefaceLoadTypeFace != null) {
            this.mPreviewView.setTypeface(typefaceLoadTypeFace);
        }
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mPreviewView.getLayoutParams();
        if (previewAlignType == 0) {
            layoutParams.gravity = 19;
            this.mPreviewView.setGravity(3);
            this.mPreviewView.setHorizontal(false);
        } else if (previewAlignType == 1) {
            layoutParams.gravity = 17;
            this.mPreviewView.setGravity(3);
            this.mPreviewView.setHorizontal(false);
        } else if (previewAlignType == 2) {
            layoutParams.gravity = 21;
            this.mPreviewView.setGravity(3);
            this.mPreviewView.setHorizontal(false);
        } else if (previewAlignType == 3) {
            layoutParams.gravity = 19;
            this.mPreviewView.setGravity(3);
            this.mPreviewView.setHorizontal(true);
        } else if (previewAlignType == 4) {
            layoutParams.gravity = 17;
            this.mPreviewView.setGravity(17);
            this.mPreviewView.setHorizontal(true);
        } else if (previewAlignType == 5) {
            layoutParams.gravity = 21;
            this.mPreviewView.setGravity(5);
            this.mPreviewView.setHorizontal(true);
        }
        updateViewLayout(this.mPreviewView, layoutParams);
        this.mPreviewView.update();
        requestLayout();
    }
}
