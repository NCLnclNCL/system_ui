package com.coloros.systemui.aod.aodclock.settings.signature.preference;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.preference.PreferenceViewHolder;
import com.android.systemui.R;
import com.color.support.widget.seekbar.ColorAbsorbSeekBar;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodFontSizePreference extends AodBasePreference {
    private int mCurrentFontSize;
    private ColorAbsorbSeekBar mSeekBar;

    public AodFontSizePreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        init(context);
    }

    public AodFontSizePreference(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        init(context);
    }

    public AodFontSizePreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodFontSizePreference(Context context) {
        this(context, null);
    }

    private void init(Context context) {
        setLayoutResource(R.layout.aod_font_size_layout);
        this.mCurrentFontSize = AodSignatureData.getInstance(getContext()).getPreviewSignatureTextSizeIndex();
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        this.mSeekBar = (ColorAbsorbSeekBar) preferenceViewHolder.itemView.findViewById(R.id.fontsize_seekbar);
        this.mSeekBar.setMax(4);
        this.mSeekBar.setOnSeekBarChangeListener(new ColorAbsorbSeekBar.OnSeekBarChangeListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.preference.AodFontSizePreference.1
            @Override // com.color.support.widget.seekbar.ColorAbsorbSeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(ColorAbsorbSeekBar colorAbsorbSeekBar) {
            }

            @Override // com.color.support.widget.seekbar.ColorAbsorbSeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(ColorAbsorbSeekBar colorAbsorbSeekBar) {
            }

            @Override // com.color.support.widget.seekbar.ColorAbsorbSeekBar.OnSeekBarChangeListener
            public void onProgressChanged(ColorAbsorbSeekBar colorAbsorbSeekBar, int i, boolean z) {
                AodFontSizePreference.this.putValue(i);
            }
        });
        this.mSeekBar.setProgress(this.mCurrentFontSize);
        preferenceViewHolder.itemView.setOnTouchListener(new View.OnTouchListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.preference.-$$Lambda$AodFontSizePreference$_JjL_p4DcwB20RCD6LRt3iS-6As
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.lambda$onBindViewHolder$0$AodFontSizePreference(view, motionEvent);
            }
        });
    }

    public /* synthetic */ boolean lambda$onBindViewHolder$0$AodFontSizePreference(View view, MotionEvent motionEvent) {
        float f;
        Rect rect = new Rect();
        int action = motionEvent.getAction();
        this.mSeekBar.getHitRect(rect);
        float x = motionEvent.getX() - rect.left;
        if (x < 0.0f) {
            f = 0.0f;
        } else {
            if (x > rect.width()) {
                x = rect.width();
            }
            f = x;
        }
        this.mSeekBar.dispatchTouchEvent(MotionEvent.obtain(motionEvent.getDownTime(), motionEvent.getEventTime(), action, f, (rect.top + rect.bottom) >> 1, motionEvent.getMetaState()));
        if (action == 1) {
            view.performClick();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putValue(int i) {
        this.mCurrentFontSize = i;
        AodSignatureData.getInstance(getContext()).setPreviewSignatureTextSizeIndex(i);
        AodSignatureData.getInstance(getContext()).notifyDataChange();
    }
}
