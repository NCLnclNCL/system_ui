package com.color.settingslib.provider;

import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.text.TextUtils;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSettingsSearchUtils {
    public static final String ARGS_COLOR_CATEGORY = ":settings:fragment_args_color_category";
    public static final String ARGS_COLOR_PREFERENCE = ":settings:fragment_args_color_preferece";
    public static final String ARGS_HIGHT_LIGHT_TIME = ":settings:fragment_args_light_time";
    public static final String ARGS_KEY = ":settings:fragment_args_key";
    public static final String ARGS_WAIT_TIME = ":settings:fragment_args_wait_time";
    private static final int DELAY_TIME = 150;
    public static final int HIGHT_LIGHT_COLOR_PREFERENCE_DEFAULT = -1776412;
    public static final int HIGH_LIGHT_TIME_DEFAULT = 1000;
    private static final int LAST_TIME = 500;
    public static final String RAW_RENAME_EXTRA_KEY = "_settings_extra_key";
    private static final int START_TIME = 100;
    private static final int STOP_TIME = 250;
    public static final int WAIT_TIME_DEFAULT = 300;

    public static void highlightListView(ListView listView, int i, boolean z, Intent intent) {
        highlightListView(listView, i, z, intent, 0);
    }

    public static void highlightListView(final ListView listView, final int i, final boolean z, Intent intent, final int i2) {
        if (listView == null || intent == null || TextUtils.isEmpty(intent.getStringExtra(":settings:fragment_args_key")) || listView == null) {
            return;
        }
        listView.post(new Runnable() { // from class: com.color.settingslib.provider.ColorSettingsSearchUtils.1
            @Override // java.lang.Runnable
            public void run() {
                int i3 = i;
                if (i3 >= 0) {
                    int i4 = i2;
                    if (i4 == 0) {
                        listView.setSelection(i3);
                    } else {
                        listView.setSelectionFromTop(i3, i4);
                    }
                    ColorSettingsSearchUtils.showHightlight(listView, i, ColorSettingsSearchUtils.HIGHT_LIGHT_COLOR_PREFERENCE_DEFAULT, z);
                }
            }
        });
    }

    public static void highlightPreference(PreferenceScreen preferenceScreen, ListView listView, Bundle bundle) {
        highlightPreference(preferenceScreen, listView, bundle, 0);
    }

    public static void highlightPreference(PreferenceScreen preferenceScreen, ListView listView, Bundle bundle, int i) {
        if (preferenceScreen == null || listView == null || bundle == null) {
            return;
        }
        String string = bundle.getString(":settings:fragment_args_key");
        if (TextUtils.isEmpty(string)) {
            return;
        }
        calculateHightlight(preferenceScreen, listView, string, HIGHT_LIGHT_COLOR_PREFERENCE_DEFAULT, i);
    }

    public static void highlightPreference(ListView listView, Bundle bundle) {
        highlightPreference(listView, bundle, 0);
    }

    public static void highlightPreference(ListView listView, Bundle bundle, int i) {
        if (listView == null || bundle == null) {
            return;
        }
        String string = bundle.getString(":settings:fragment_args_key");
        if (TextUtils.isEmpty(string)) {
            return;
        }
        calculateHightlight(listView, string, HIGHT_LIGHT_COLOR_PREFERENCE_DEFAULT, false, i);
    }

    private static void calculateHightlight(final ListView listView, final String str, final int i, final boolean z, final int i2) {
        if (listView != null) {
            listView.post(new Runnable() { // from class: com.color.settingslib.provider.ColorSettingsSearchUtils.2
                @Override // java.lang.Runnable
                public void run() {
                    int iCanUseListViewForHighLighting = ColorSettingsSearchUtils.canUseListViewForHighLighting(listView, str);
                    if (iCanUseListViewForHighLighting > 1) {
                        int i3 = i2;
                        if (i3 == 0) {
                            listView.setSelection(iCanUseListViewForHighLighting);
                        } else {
                            listView.setSelectionFromTop(iCanUseListViewForHighLighting, i3);
                        }
                    }
                    if (iCanUseListViewForHighLighting >= 0) {
                        ColorSettingsSearchUtils.showHightlight(listView, iCanUseListViewForHighLighting, i, z);
                    }
                }
            });
        }
    }

    private static void calculateHightlight(PreferenceScreen preferenceScreen, ListView listView, String str, int i, int i2) {
        Preference preferenceFindPreference = preferenceScreen.findPreference(str);
        if (preferenceFindPreference == null) {
            return;
        }
        calculateHightlight(listView, str, i, preferenceFindPreference instanceof PreferenceCategory, i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showHightlight(final ListView listView, final int i, final int i2, boolean z) {
        if (z) {
            return;
        }
        listView.postDelayed(new Runnable() { // from class: com.color.settingslib.provider.ColorSettingsSearchUtils.3
            @Override // java.lang.Runnable
            public void run() {
                final View childAt;
                int firstVisiblePosition = i - listView.getFirstVisiblePosition();
                if (firstVisiblePosition < 0 || firstVisiblePosition >= listView.getChildCount() || (childAt = listView.getChildAt(firstVisiblePosition)) == null) {
                    return;
                }
                final Drawable background = childAt.getBackground();
                AnimationDrawable animationDrawable = ColorSettingsSearchUtils.getAnimationDrawable(i2, background);
                childAt.setBackgroundDrawable(animationDrawable);
                animationDrawable.start();
                childAt.postDelayed(new Runnable() { // from class: com.color.settingslib.provider.ColorSettingsSearchUtils.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        childAt.setBackground(background);
                    }
                }, 1000L);
            }
        }, 300L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static AnimationDrawable getAnimationDrawable(int i, Drawable drawable) {
        double d;
        AnimationDrawable animationDrawable = new AnimationDrawable();
        int i2 = 0;
        while (true) {
            d = 0.0d;
            if (i2 >= 6) {
                break;
            }
            ColorDrawable colorDrawable = new ColorDrawable(i);
            colorDrawable.setAlpha((int) (((((double) i2) + 0.0d) * 255.0d) / ((double) 6)));
            if (drawable != null) {
                animationDrawable.addFrame(new LayerDrawable(new Drawable[]{drawable, colorDrawable}), 16);
            } else {
                animationDrawable.addFrame(colorDrawable, 16);
            }
            i2++;
        }
        animationDrawable.addFrame(new ColorDrawable(i), 250);
        int i3 = 0;
        while (i3 < 31) {
            double d2 = ((((double) (31 - i3)) - d) * 255.0d) / ((double) 31);
            ColorDrawable colorDrawable2 = new ColorDrawable(i);
            colorDrawable2.setAlpha((int) d2);
            if (drawable != null) {
                animationDrawable.addFrame(new LayerDrawable(new Drawable[]{drawable, colorDrawable2}), 16);
            } else {
                animationDrawable.addFrame(colorDrawable2, 16);
                if (i3 == 30) {
                    animationDrawable.addFrame(new ColorDrawable(0), 300);
                }
            }
            i3++;
            d = 0.0d;
        }
        if (drawable != null) {
            animationDrawable.addFrame(drawable, 150);
        }
        return animationDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int canUseListViewForHighLighting(ListView listView, String str) {
        String key;
        ListAdapter adapter = listView.getAdapter();
        if (adapter != null) {
            int count = adapter.getCount();
            for (int i = 0; i < count; i++) {
                Object item = adapter.getItem(i);
                if ((item instanceof Preference) && (key = ((Preference) item).getKey()) != null && key.equals(str)) {
                    return i;
                }
            }
        }
        return -1;
    }
}
