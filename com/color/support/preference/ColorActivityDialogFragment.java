package com.color.support.preference;

import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDialog;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import androidx.preference.ListPreferenceDialogFragmentCompat;
import color.support.design.widget.ColorAppBarLayout;
import color.support.v7.appcompat.R;
import color.support.v7.widget.Toolbar;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorOSVersionUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorActivityDialogFragment extends ListPreferenceDialogFragmentCompat {
    private int mColorClickedDialogEntryIndex;
    private AppCompatDialog mDialog;

    public static ColorActivityDialogFragment newInstance(String str) {
        ColorActivityDialogFragment colorActivityDialogFragment = new ColorActivityDialogFragment();
        Bundle bundle = new Bundle(1);
        bundle.putString("key", str);
        colorActivityDialogFragment.setArguments(bundle);
        return colorActivityDialogFragment;
    }

    private ColorActivityDialogPreference getListPreference() {
        return (ColorActivityDialogPreference) getPreference();
    }

    @Override // androidx.preference.PreferenceDialogFragmentCompat, androidx.fragment.app.DialogFragment
    @NonNull
    public Dialog onCreateDialog(Bundle bundle) {
        int i;
        this.mColorClickedDialogEntryIndex = getListPreference().findIndexOfValue(getListPreference().getValue());
        final AppCompatDialog appCompatDialog = new AppCompatDialog(getActivity(), R.style.Theme_ColorSupport_ActivityDialog) { // from class: com.color.support.preference.ColorActivityDialogFragment.1
            @Override // android.app.Dialog, android.view.Window.Callback
            public boolean onMenuItemSelected(int i2, MenuItem menuItem) {
                if (menuItem.getItemId() == 16908332) {
                    dismiss();
                    return true;
                }
                return super.onMenuItemSelected(i2, menuItem);
            }
        };
        this.mDialog = appCompatDialog;
        if (appCompatDialog.getWindow() != null) {
            Window window = appCompatDialog.getWindow();
            View decorView = window.getDecorView();
            if (Build.VERSION.SDK_INT >= 21) {
                decorView.setSystemUiVisibility(1024);
                window.setStatusBarColor(0);
                window.setNavigationBarColor(getResources().getColor(R.color.color_dialog_fragment_navigation_bar_color));
            }
            int systemUiVisibility = decorView.getSystemUiVisibility();
            int colorOSVersionCode = ColorOSVersionUtil.getColorOSVersionCode();
            boolean z = getResources().getBoolean(R.bool.list_status_white_enabled);
            if (colorOSVersionCode >= 6 || colorOSVersionCode == 0) {
                window.addFlags(Integer.MIN_VALUE);
                if (ColorDarkModeUtil.isNightMode(appCompatDialog.getContext())) {
                    i = systemUiVisibility & (-8193) & (-17);
                } else if (Build.VERSION.SDK_INT >= 23) {
                    i = !z ? systemUiVisibility | 8192 : systemUiVisibility | 256;
                } else {
                    i = systemUiVisibility | 16;
                }
                decorView.setSystemUiVisibility(i);
            }
        }
        View viewInflate = LayoutInflater.from(getActivity()).inflate(R.layout.color_preference_listview, (ViewGroup) null);
        Toolbar toolbar = (Toolbar) viewInflate.findViewById(R.id.toolbar);
        toolbar.setTitle(getListPreference().getDialogTitle());
        toolbar.setNavigationIcon(ContextCompat.getDrawable(toolbar.getContext(), R.drawable.color_back_arrow));
        toolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.color.support.preference.ColorActivityDialogFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ColorActivityDialogFragment.this.mDialog.dismiss();
            }
        });
        final ColorAppBarLayout colorAppBarLayout = (ColorAppBarLayout) viewInflate.findViewById(R.id.abl);
        final ListView listView = (ListView) viewInflate.findViewById(R.id.color_preference_listview);
        View viewFindViewById = viewInflate.findViewById(R.id.divider_line);
        if (getResources().getBoolean(R.bool.is_dialog_preference_immersive)) {
            viewFindViewById.setVisibility(8);
        }
        ViewCompat.setNestedScrollingEnabled(listView, true);
        View statusBarView = getStatusBarView(colorAppBarLayout.getContext());
        colorAppBarLayout.addView(statusBarView, 0, statusBarView.getLayoutParams());
        colorAppBarLayout.post(new Runnable() { // from class: com.color.support.preference.ColorActivityDialogFragment.3
            @Override // java.lang.Runnable
            public void run() {
                int measuredHeight = colorAppBarLayout.getMeasuredHeight() + ColorActivityDialogFragment.this.getResources().getDimensionPixelSize(R.dimen.support_preference_listview_margin_top);
                View view = new View(colorAppBarLayout.getContext());
                view.setVisibility(4);
                view.setLayoutParams(new AbsListView.LayoutParams(-1, measuredHeight));
                listView.addHeaderView(view);
            }
        });
        listView.setAdapter((ListAdapter) new CheckedItemAdapter(getActivity(), R.layout.color_preference_listview_item, R.id.checkedtextview, getListPreference().getEntries()) { // from class: com.color.support.preference.ColorActivityDialogFragment.4
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i2, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i2, view, viewGroup);
                if (i2 == ColorActivityDialogFragment.this.mColorClickedDialogEntryIndex) {
                    ListView listView2 = listView;
                    listView2.setItemChecked(listView2.getHeaderViewsCount() + i2, true);
                }
                View viewFindViewById2 = view2.findViewById(R.id.coloritemdiver);
                int count = getCount();
                if (viewFindViewById2 != null) {
                    if (count == 1 || i2 == count - 1) {
                        viewFindViewById2.setVisibility(8);
                    } else {
                        viewFindViewById2.setBackgroundResource(R.drawable.color_divider_preference_default);
                    }
                }
                return view2;
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.color.support.preference.ColorActivityDialogFragment.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i2, long j) {
                ColorActivityDialogFragment.this.mColorClickedDialogEntryIndex = i2 - listView.getHeaderViewsCount();
                ColorActivityDialogFragment.this.onClick(null, -1);
                appCompatDialog.dismiss();
            }
        });
        listView.setChoiceMode(1);
        appCompatDialog.setContentView(viewInflate);
        return appCompatDialog;
    }

    private View getStatusBarView(Context context) {
        int statusBarHeight = getStatusBarHeight(context);
        ImageView imageView = new ImageView(context);
        imageView.setBackground(getResources().getDrawable(R.drawable.color_list_statusbar_bg));
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        imageView.setLayoutParams(new ViewGroup.LayoutParams(-1, statusBarHeight));
        return imageView;
    }

    private static class CheckedItemAdapter extends ArrayAdapter<CharSequence> {
        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return true;
        }

        CheckedItemAdapter(Context context, int i, int i2, CharSequence[] charSequenceArr) {
            super(context, i, i2, charSequenceArr);
        }
    }

    public static int getStatusBarHeight(Context context) {
        int identifier = context.getApplicationContext().getResources().getIdentifier("status_bar_height", "dimen", SystemMediaRouteProvider.PACKAGE_NAME);
        if (identifier > 0) {
            try {
                return context.getApplicationContext().getResources().getDimensionPixelSize(identifier);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return -1;
    }

    @Override // androidx.preference.ListPreferenceDialogFragmentCompat, androidx.preference.PreferenceDialogFragmentCompat
    public void onDialogClosed(boolean z) {
        ColorActivityDialogPreference listPreference = getListPreference();
        if (!z || this.mColorClickedDialogEntryIndex < 0) {
            return;
        }
        String string = getListPreference().getEntryValues()[this.mColorClickedDialogEntryIndex].toString();
        if (listPreference.callChangeListener(string)) {
            listPreference.setValue(string);
        }
    }
}
