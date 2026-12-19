package com.coloros.systemui.qs.customize;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class CustomizerToolBar extends RelativeLayout {
    private Context mContext;
    private ColorQSCustomizer mCustomizer;
    private PopupWindow mPop;

    private static int getX(int i, int i2) {
        return i == 1 ? i2 : -i2;
    }

    public CustomizerToolBar(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContext = context;
    }

    public void setCustomizer(ColorQSCustomizer colorQSCustomizer) {
        this.mCustomizer = colorQSCustomizer;
    }

    public void initClick() {
        findViewById(R.id.customizer_menu).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$CustomizerToolBar$9K5Y3Skl_7vusaagHqaVIbopoyw
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initClick$0$CustomizerToolBar(view);
            }
        });
    }

    /* JADX INFO: renamed from: showMenu, reason: merged with bridge method [inline-methods] */
    public void lambda$initClick$0$CustomizerToolBar(View view) {
        PopupWindow popupWindow = this.mPop;
        if (popupWindow == null || !popupWindow.isShowing()) {
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_width);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_height);
            int dimensionPixelSize3 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_location_y);
            int dimensionPixelSize4 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_location_x);
            View viewInflate = LayoutInflater.from(getContext()).inflate(R.layout.status_bar_qs_customizer_menu, (ViewGroup) null);
            this.mPop = new PopupWindow(viewInflate, dimensionPixelSize, dimensionPixelSize2);
            this.mPop.setElevation(getResources().getDimension(R.dimen.bubble_elevation));
            this.mPop.setAnimationStyle(android.R.style.Animation.Dialog);
            this.mPop.setClippingEnabled(false);
            this.mPop.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$CustomizerToolBar$_F9o65LIlPEwZBSF3dd3dUa_srk
                @Override // android.widget.PopupWindow.OnDismissListener
                public final void onDismiss() {
                    this.f$0.lambda$showMenu$1$CustomizerToolBar();
                }
            });
            this.mPop.setOutsideTouchable(true);
            this.mPop.setFocusable(true);
            this.mPop.setInputMethodMode(2);
            viewInflate.findViewById(R.id.reset).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.qs.customize.CustomizerToolBar.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    CustomizerToolBar.this.mCustomizer.initAdapter();
                    CustomizerToolBar.this.mCustomizer.reset();
                    CustomizerToolBar.this.dismissPopupMenus();
                }
            });
            this.mPop.showAsDropDown(view, getX(getLayoutDirection(), dimensionPixelSize4), dimensionPixelSize3);
            int dimensionPixelSize5 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_padding_top);
            int dimensionPixelSize6 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_padding_bottom);
            int dimensionPixelSize7 = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_menu_padding_horizontal);
            viewInflate.findViewById(R.id.customizer_menu_layout).setPadding(dimensionPixelSize7, dimensionPixelSize5, dimensionPixelSize7, dimensionPixelSize6);
        }
    }

    public /* synthetic */ void lambda$showMenu$1$CustomizerToolBar() {
        this.mPop = null;
    }

    public void dismissPopupMenus() {
        PopupWindow popupWindow = this.mPop;
        if (popupWindow != null) {
            popupWindow.dismiss();
        }
    }
}
