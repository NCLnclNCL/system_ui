package com.coloros.systemui.navbar;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.android.systemui.R;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;

/* JADX INFO: loaded from: classes2.dex */
public class GestureUpFirstGuideDialog extends Dialog {
    private static final int NAV_SHOW_BOTTOM = 0;
    private static final int NAV_SHOW_LEFT = 2;
    private static final int NAV_SHOW_RIGHT = 1;
    private static final int ROTATION_0 = 0;
    private static final int ROTATION_180 = 180;
    private Button mBtnEnsure;
    private Context mContext;
    private View.OnClickListener mEnsureListener;
    private int mRotation;
    private ImageView mTipImage;
    private TextView mTvGuideMessage;

    public GestureUpFirstGuideDialog(@NonNull Context context, int i) {
        super(context, i);
        this.mEnsureListener = new View.OnClickListener() { // from class: com.coloros.systemui.navbar.GestureUpFirstGuideDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                NavBarSettingsValueProxy.setUpGestureEnterLandScapeTipsNumber(GestureUpFirstGuideDialog.this.mContext, 0);
                GestureUpFirstGuideDialog.this.dismiss();
            }
        };
        setDefaultDisplay(context);
        init(context);
    }

    @Override // android.app.Dialog
    public void show() {
        updateDialog();
        super.show();
    }

    private void init(Context context) {
        setContentView(R.layout.landscape_gesture_specification);
        this.mContext = context;
        this.mBtnEnsure = (Button) findViewById(R.id.ensure);
        this.mTvGuideMessage = (TextView) findViewById(R.id.specification);
        this.mTipImage = (ImageView) findViewById(R.id.img_guide);
        this.mTvGuideMessage.setText(R.string.navigation_first_landscape_tips);
        this.mBtnEnsure.setText(R.string.screen_pinning_positive);
        this.mBtnEnsure.setOnClickListener(this.mEnsureListener);
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(ContextCompat.getColor(this.mContext, R.color.landscape_gesture_hint_background)));
        window.setFlags(1024, 1024);
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.privateFlags |= 16;
        window.setAttributes(attributes);
        window.setType(2314);
    }

    private void updateDialog() {
        int showPosition = getShowPosition(this.mRotation);
        if (showPosition == 0) {
            this.mTvGuideMessage.setText(R.string.navigation_first_landscape_tips);
            this.mTipImage.setImageDrawable(this.mContext.getDrawable(R.drawable.landscape_gesture_hint));
            this.mTipImage.setRotation(0.0f);
        } else {
            this.mTipImage.setImageDrawable(this.mContext.getDrawable(R.drawable.landscape_gesture_hint_pinned));
            this.mTipImage.setRotation(showPosition != 1 ? 180.0f : 0.0f);
            this.mTvGuideMessage.setText(R.string.navigation_first_pinned_landscape_tips);
        }
        this.mBtnEnsure.setText(R.string.screen_pinning_positive);
    }

    public void updateRotation(int i) {
        this.mRotation = i;
    }

    private int getShowPosition(int i) {
        if (!SwipeUpGestureFollowRotationObserver.getInstance().isGestureUpRangePinningMode()) {
            return 0;
        }
        if (i != 1) {
            return i != 3 ? 0 : 2;
        }
        return 1;
    }

    private static int getDefaultDisplayDensity(int i) {
        try {
            return WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(i);
        } catch (RemoteException unused) {
            return -1;
        }
    }

    private static void setDefaultDisplay(Context context) {
        if (Build.VERSION.SDK_INT > 23) {
            Configuration configuration = context.getResources().getConfiguration();
            configuration.densityDpi = getDefaultDisplayDensity(0);
            context.getResources().updateConfiguration(configuration, context.getResources().getDisplayMetrics());
        }
    }
}
