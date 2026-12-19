package com.android.systemui.tuner;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Prefs;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.android.systemui.volume.ZenModePanel;

/* JADX INFO: loaded from: classes2.dex */
public class TunerZenModePanel extends LinearLayout implements View.OnClickListener {
    private static final String TAG = "TunerZenModePanel";
    private View mButtons;
    private ZenModePanel.Callback mCallback;
    private ZenModeController mController;
    private View mDone;
    private View.OnClickListener mDoneListener;
    private boolean mEditing;
    private View mHeaderSwitch;
    private View mMoreSettings;
    private final Runnable mUpdate;
    private int mZenMode;
    private ZenModePanel mZenModePanel;

    public TunerZenModePanel(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mUpdate = new Runnable() { // from class: com.android.systemui.tuner.TunerZenModePanel.1
            @Override // java.lang.Runnable
            public void run() {
                TunerZenModePanel.this.updatePanel();
            }
        };
    }

    public void init(ZenModeController zenModeController) {
        this.mController = zenModeController;
        this.mHeaderSwitch = findViewById(R.id.tuner_zen_switch);
        this.mHeaderSwitch.setVisibility(0);
        this.mHeaderSwitch.setOnClickListener(this);
        ((TextView) this.mHeaderSwitch.findViewById(android.R.id.title)).setText(R.string.quick_settings_dnd_label);
        this.mZenModePanel = (ZenModePanel) findViewById(R.id.zen_mode_panel);
        this.mZenModePanel.init(zenModeController);
        this.mButtons = findViewById(R.id.tuner_zen_buttons);
        this.mMoreSettings = this.mButtons.findViewById(android.R.id.button2);
        this.mMoreSettings.setOnClickListener(this);
        ((TextView) this.mMoreSettings).setText(R.string.quick_settings_more_settings);
        this.mDone = this.mButtons.findViewById(android.R.id.button1);
        this.mDone.setOnClickListener(this);
        ((TextView) this.mDone).setText(R.string.quick_settings_done);
        ((ViewGroup) findViewById(R.id.tuner_zen_switch)).getChildAt(0).setVisibility(8);
        findViewById(R.id.edit_container).setBackground(null);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mEditing = false;
    }

    public void setCallback(ZenModePanel.Callback callback) {
        this.mCallback = callback;
        this.mZenModePanel.setCallback(callback);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mHeaderSwitch) {
            this.mEditing = true;
            if (this.mZenMode == 0) {
                this.mZenMode = Prefs.getInt(this.mContext, Prefs.Key.DND_FAVORITE_ZEN, 3);
                this.mController.setZen(this.mZenMode, null, TAG);
                postUpdatePanel();
                return;
            } else {
                this.mZenMode = 0;
                this.mController.setZen(0, null, TAG);
                postUpdatePanel();
                return;
            }
        }
        if (view == this.mMoreSettings) {
            Intent intent = new Intent("android.settings.ZEN_MODE_SETTINGS");
            intent.addFlags(268435456);
            getContext().startActivity(intent);
        } else if (view == this.mDone) {
            this.mEditing = false;
            setVisibility(8);
            this.mDoneListener.onClick(view);
        }
    }

    public boolean isEditing() {
        return this.mEditing;
    }

    public void setZenState(int i) {
        this.mZenMode = i;
        postUpdatePanel();
    }

    private void postUpdatePanel() {
        removeCallbacks(this.mUpdate);
        postDelayed(this.mUpdate, 40L);
    }

    public void setDoneListener(View.OnClickListener onClickListener) {
        this.mDoneListener = onClickListener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePanel() {
        boolean z = this.mZenMode != 0;
        ((Checkable) this.mHeaderSwitch.findViewById(android.R.id.toggle)).setChecked(z);
        this.mZenModePanel.setVisibility(z ? 0 : 8);
        this.mButtons.setVisibility(z ? 0 : 8);
    }
}
