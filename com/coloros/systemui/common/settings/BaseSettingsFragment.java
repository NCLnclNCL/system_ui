package com.coloros.systemui.common.settings;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import color.support.design.widget.ColorAppBarLayout;
import color.support.v7.widget.Toolbar;
import com.android.systemui.R;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.coloros.systemui.common.util.WindowInsetsUtil;

/* JADX INFO: loaded from: classes2.dex */
public abstract class BaseSettingsFragment extends ColorSettingsHighlightableFragment {
    private Activity mActivity;

    protected abstract String getTitle();

    @Override // com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);
        this.mActivity = getActivity();
    }

    @Override // com.color.support.preference.ColorPreferenceFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewOnCreateView = super.onCreateView(layoutInflater, viewGroup, bundle);
        if (viewOnCreateView == null) {
            return null;
        }
        Toolbar toolbar = (Toolbar) viewOnCreateView.findViewById(R.id.toolbar);
        View viewFindViewById = viewOnCreateView.findViewById(R.id.divider_line);
        if (ThemeBundleUtils.getImmersiveTheme()) {
            viewFindViewById.setVisibility(8);
        }
        if (toolbar == null) {
            return viewOnCreateView;
        }
        toolbar.setNavigationIcon(R.drawable.color_back_arrow);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.common.settings.-$$Lambda$BaseSettingsFragment$Eky-V-g1Ey7V2O7VNZ2GPspGoEs
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreateView$0$BaseSettingsFragment(view);
            }
        });
        String title = getTitle();
        if (TextUtils.isEmpty(title)) {
            toolbar.setTitle(R.string.app_label);
        } else {
            toolbar.setTitle(title);
        }
        FragmentActivity activity = getActivity();
        if (activity instanceof AppCompatActivity) {
            ((AppCompatActivity) activity).setSupportActionBar(toolbar);
        } else {
            toolbar.setNavigationContentDescription(toolbar.getTitle());
        }
        RecyclerView listView = getListView();
        ViewCompat.setNestedScrollingEnabled(listView, true);
        listView.setPadding(0, WindowInsetsUtil.getAppBarHeight(this.mActivity), 0, 0);
        ColorAppBarLayout colorAppBarLayout = (ColorAppBarLayout) viewOnCreateView.findViewById(R.id.appBarLayout);
        View statusBarView = getStatusBarView();
        colorAppBarLayout.addView(statusBarView, 0, statusBarView.getLayoutParams());
        return viewOnCreateView;
    }

    public /* synthetic */ void lambda$onCreateView$0$BaseSettingsFragment(View view) {
        this.mActivity.finish();
    }

    private View getStatusBarView() {
        int statusBarHeight = WindowInsetsUtil.getStatusBarHeight(this.mActivity);
        ImageView imageView = new ImageView(getContext());
        imageView.setImageResource(R.drawable.color_statusbar_bg);
        imageView.setForceDarkAllowed(false);
        if (ColorDarkModeUtil.isNightMode(this.mActivity)) {
            imageView.setImageTintList(ColorStateList.valueOf(getResources().getColor(R.color.color_statusbar_bg_tint)));
        }
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        imageView.setLayoutParams(new ViewGroup.LayoutParams(-1, statusBarHeight));
        return imageView;
    }
}
