package com.android.systemui.settings;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.android.settingslib.RestrictedLockUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.BrightnessMirrorController;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class ToggleSliderView extends RelativeLayout implements ToggleSlider {
    private final CompoundButton.OnCheckedChangeListener mCheckListener;
    private float mDownX;
    private float mDownY;
    private RestrictedLockUtils.EnforcedAdmin mEnforcedAdmin;
    private TextView mLabel;
    private ToggleSlider.Listener mListener;
    private ToggleSliderView mMirror;
    private BrightnessMirrorController mMirrorController;
    private final View.OnTouchListener mOnTouchListener;
    private int mProgress;
    private final SeekBar.OnSeekBarChangeListener mSeekListener;
    private ToggleSeekBar mSlider;
    private CompoundButton mToggle;
    private boolean mTracking;
    private boolean mTrackingEnable;

    public ToggleSliderView(Context context) {
        this(context, null);
    }

    public ToggleSliderView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ToggleSliderView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCheckListener = new CompoundButton.OnCheckedChangeListener() { // from class: com.android.systemui.settings.ToggleSliderView.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                ToggleSliderView.this.mSlider.setEnabled(!z);
                if (ToggleSliderView.this.mListener != null) {
                    ToggleSlider.Listener listener = ToggleSliderView.this.mListener;
                    ToggleSliderView toggleSliderView = ToggleSliderView.this;
                    listener.onChanged(toggleSliderView, toggleSliderView.mTracking, z, ToggleSliderView.this.mSlider.getProgress(), false);
                }
                if (ToggleSliderView.this.mMirror != null) {
                    ToggleSliderView.this.mMirror.mToggle.setChecked(z);
                }
            }
        };
        this.mSeekListener = new SeekBar.OnSeekBarChangeListener() { // from class: com.android.systemui.settings.ToggleSliderView.2
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i2, boolean z) {
                if (ToggleSliderView.this.mListener != null) {
                    ToggleSlider.Listener listener = ToggleSliderView.this.mListener;
                    ToggleSliderView toggleSliderView = ToggleSliderView.this;
                    listener.onChanged(toggleSliderView, toggleSliderView.mTracking, ToggleSliderView.this.mToggle.isChecked(), i2, false);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                ToggleSliderView.this.mTracking = true;
                if (ToggleSliderView.this.mListener != null) {
                    ToggleSlider.Listener listener = ToggleSliderView.this.mListener;
                    ToggleSliderView toggleSliderView = ToggleSliderView.this;
                    listener.onChanged(toggleSliderView, toggleSliderView.mTracking, ToggleSliderView.this.mToggle.isChecked(), ToggleSliderView.this.mSlider.getProgress(), false);
                }
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    ToggleSliderView.this.mToggle.setChecked(false);
                }
                if (ToggleSliderView.this.mMirrorController != null) {
                    ToggleSliderView.this.mMirrorController.showMirror();
                    ToggleSliderView.this.mMirrorController.setLocation((View) ToggleSliderView.this.getParent());
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                ToggleSliderView.this.mTracking = false;
                if (ToggleSliderView.this.mListener != null) {
                    ToggleSlider.Listener listener = ToggleSliderView.this.mListener;
                    ToggleSliderView toggleSliderView = ToggleSliderView.this;
                    listener.onChanged(toggleSliderView, toggleSliderView.mTracking, ToggleSliderView.this.mToggle.isChecked(), ToggleSliderView.this.mSlider.getProgress(), true);
                }
                if (ToggleSliderView.this.mMirrorController != null) {
                    ToggleSliderView.this.mMirrorController.hideMirror();
                }
            }
        };
        this.mEnforcedAdmin = null;
        this.mOnTouchListener = new View.OnTouchListener() { // from class: com.android.systemui.settings.ToggleSliderView.3
            /* JADX WARN: Code duplicated, block: B:43:0x0123  */
            /* JADX WARN: Code duplicated, block: B:45:0x0135  */
            /* JADX WARN: Code duplicated, block: B:48:0x015c  */
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                float x;
                float x2;
                if (ToggleSliderView.this.mEnforcedAdmin != null) {
                    ((ActivityStarter) Dependency.get(ActivityStarter.class)).postStartActivityDismissingKeyguard(RestrictedLockUtils.getShowAdminSupportDetailsIntent(ToggleSliderView.this.mContext, ToggleSliderView.this.mEnforcedAdmin), 0);
                    return true;
                }
                if (!ToggleSliderView.this.isEnabled()) {
                    ToggleSliderView.this.setEnabled(true);
                }
                boolean z = ToggleSliderView.this.mContext.getResources().getConfiguration().getLayoutDirection() == 1;
                int width = ToggleSliderView.this.mSlider.getWidth();
                int action = motionEvent.getAction();
                if (action == 0) {
                    ToggleSliderView.this.mDownX = motionEvent.getX();
                    ToggleSliderView.this.mDownY = motionEvent.getY();
                    ToggleSliderView toggleSliderView = ToggleSliderView.this;
                    toggleSliderView.mProgress = toggleSliderView.mSlider.getProgress();
                    ToggleSliderView.this.mTrackingEnable = true;
                } else if (action == 1) {
                    ToggleSliderView.this.mTracking = false;
                    ToggleSliderView.this.mTrackingEnable = false;
                    if (ToggleSliderView.this.mListener != null) {
                        ToggleSlider.Listener listener = ToggleSliderView.this.mListener;
                        ToggleSliderView toggleSliderView2 = ToggleSliderView.this;
                        listener.onChanged(toggleSliderView2, false, toggleSliderView2.mToggle.isChecked(), ToggleSliderView.this.mSlider.getProgress(), true);
                    }
                    if (ToggleSliderView.this.mMirrorController != null) {
                        ToggleSliderView.this.mMirrorController.hideMirror();
                    }
                } else if (action == 2) {
                    if (z) {
                        x = ToggleSliderView.this.mDownX;
                        x2 = motionEvent.getX();
                    } else {
                        x = motionEvent.getX();
                        x2 = ToggleSliderView.this.mDownX;
                    }
                    float f = x - x2;
                    if ((Math.abs(f) > Math.abs(motionEvent.getY() - ToggleSliderView.this.mDownY) || ToggleSliderView.this.mTracking) && ToggleSliderView.this.mTrackingEnable) {
                        if (!ToggleSliderView.this.mTracking) {
                            ToggleSliderView.this.mTracking = true;
                            if (ToggleSliderView.this.mListener != null) {
                                ToggleSlider.Listener listener2 = ToggleSliderView.this.mListener;
                                ToggleSliderView toggleSliderView3 = ToggleSliderView.this;
                                listener2.onChanged(toggleSliderView3, true, toggleSliderView3.mToggle.isChecked(), ToggleSliderView.this.mSlider.getProgress(), false);
                            }
                            if (ToggleSliderView.this.mMirrorController != null) {
                                ToggleSliderView.this.mMirrorController.showMirror();
                                ToggleSliderView.this.mMirrorController.setLocation((View) ToggleSliderView.this.getParent());
                            }
                        }
                        int max = ((int) ((ToggleSliderView.this.mSlider.getMax() / width) * f)) + ToggleSliderView.this.mProgress;
                        ToggleSeekBar toggleSeekBar = ToggleSliderView.this.mSlider;
                        if (max <= 0) {
                            max = 0;
                        }
                        toggleSeekBar.setProgress(max);
                        ToggleSliderView.this.requestDisallowInterceptTouchEvent(true);
                    }
                } else if (action == 3) {
                    ToggleSliderView.this.mTracking = false;
                    ToggleSliderView.this.mTrackingEnable = false;
                    if (ToggleSliderView.this.mListener != null) {
                        ToggleSlider.Listener listener3 = ToggleSliderView.this.mListener;
                        ToggleSliderView toggleSliderView4 = ToggleSliderView.this;
                        listener3.onChanged(toggleSliderView4, false, toggleSliderView4.mToggle.isChecked(), ToggleSliderView.this.mSlider.getProgress(), true);
                    }
                    if (ToggleSliderView.this.mMirrorController != null) {
                        ToggleSliderView.this.mMirrorController.hideMirror();
                    }
                }
                return true;
            }
        };
        View.inflate(context, R.layout.status_bar_toggle_slider, this);
        context.getResources();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ToggleSliderView, i, 0);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mToggle = (CompoundButton) findViewById(R.id.toggle);
        } else {
            this.mToggle = (CompoundButton) findViewById(R.id.brightness_auto_icon);
            ((FrameLayout) findViewById(R.id.slider_container)).setOnTouchListener(this.mOnTouchListener);
        }
        this.mToggle.setOnCheckedChangeListener(this.mCheckListener);
        this.mSlider = (ToggleSeekBar) findViewById(R.id.slider);
        this.mSlider.setOnSeekBarChangeListener(this.mSeekListener);
        this.mLabel = (TextView) findViewById(R.id.label);
        this.mLabel.setText(typedArrayObtainStyledAttributes.getString(0));
        this.mSlider.setAccessibilityLabel(getContentDescription().toString());
        typedArrayObtainStyledAttributes.recycle();
    }

    public void setMirror(ToggleSliderView toggleSliderView) {
        this.mMirror = toggleSliderView;
        if (this.mMirror != null) {
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mMirror.mToggle.setSoundEffectsEnabled(false);
            }
            this.mMirror.setChecked(this.mToggle.isChecked());
            this.mMirror.setMax(this.mSlider.getMax());
            this.mMirror.setValue(this.mSlider.getProgress());
        }
    }

    public void setMirrorController(BrightnessMirrorController brightnessMirrorController) {
        this.mMirrorController = brightnessMirrorController;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ToggleSlider.Listener listener = this.mListener;
        if (listener != null) {
            listener.onInit(this);
        }
    }

    public void setEnforcedAdmin(RestrictedLockUtils.EnforcedAdmin enforcedAdmin) {
        this.mToggle.setEnabled(enforcedAdmin == null);
        this.mSlider.setEnabled(enforcedAdmin == null);
        this.mSlider.setEnforcedAdmin(enforcedAdmin);
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public void setOnChangedListener(ToggleSlider.Listener listener) {
        this.mListener = listener;
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public void setChecked(boolean z) {
        this.mToggle.setChecked(z);
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public boolean isChecked() {
        return this.mToggle.isChecked();
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public void setMax(int i) {
        this.mSlider.setMax(i);
        ToggleSliderView toggleSliderView = this.mMirror;
        if (toggleSliderView != null) {
            toggleSliderView.setMax(i);
        }
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public void setValue(int i) {
        this.mSlider.setProgress(i);
        ToggleSliderView toggleSliderView = this.mMirror;
        if (toggleSliderView != null) {
            toggleSliderView.setValue(i);
        }
    }

    @Override // com.android.systemui.settings.ToggleSlider
    public int getValue() {
        return this.mSlider.getProgress();
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (this.mMirror != null) {
            MotionEvent motionEventCopy = motionEvent.copy();
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mMirror.setValue(this.mSlider.getProgress());
            }
            this.mMirror.dispatchTouchEvent(motionEventCopy);
            motionEventCopy.recycle();
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // com.coloros.systemui.qs.IColorBaseToggleSlider
    public void setMirrorChecked(boolean z) {
        ToggleSliderView toggleSliderView = this.mMirror;
        if (toggleSliderView != null) {
            toggleSliderView.mToggle.setChecked(z);
        }
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        ToggleSlider.Listener listener = this.mListener;
        if (listener == null || z || !this.mTracking) {
            return;
        }
        this.mTrackingEnable = false;
        listener.onChanged(this, false, this.mToggle.isChecked(), this.mSlider.getProgress(), true);
    }
}
