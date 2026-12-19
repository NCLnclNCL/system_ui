package com.coloros.systemui.common.settings.others;

import android.R;
import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceGroupAdapter;
import androidx.preference.PreferenceScreen;
import androidx.preference.PreferenceViewHolder;
import androidx.recyclerview.widget.RecyclerView;

/* JADX INFO: loaded from: classes2.dex */
public class HighlightablePreferenceGroupAdapter extends PreferenceGroupAdapter {
    static final long DELAY_HIGHLIGHT_DURATION_MILLIS = 300;
    private static final int DELAY_TIME = 200;
    public static final String EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key";
    private static final long HIGHLIGHT_DURATION = 1000;
    private static final int HIGHT_LIGHT_COLOR_PREFERENCE_DEFAULT = -1776412;
    private static final int LAST_TIME = 500;
    private static final int START_TIME = 100;
    private static final int STOP_TIME = 250;
    private static final String TAG = "HighlightableAdapter";
    boolean mFadeInAnimated;
    final int mHighlightColor;
    private final String mHighlightKey;
    private int mHighlightPosition;
    private boolean mHighlightRequested;
    private final int mNormalBackgroundRes;

    public static void adjustInitialExpandedChildCount(PreferenceFragmentCompat preferenceFragmentCompat) {
        PreferenceScreen preferenceScreen;
        Bundle arguments;
        if (preferenceFragmentCompat == null || (preferenceScreen = preferenceFragmentCompat.getPreferenceScreen()) == null || (arguments = preferenceFragmentCompat.getArguments()) == null || TextUtils.isEmpty(arguments.getString(":settings:fragment_args_key"))) {
            return;
        }
        preferenceScreen.setInitialExpandedChildrenCount(Integer.MAX_VALUE);
    }

    public HighlightablePreferenceGroupAdapter(PreferenceGroup preferenceGroup, String str, boolean z) {
        super(preferenceGroup);
        this.mHighlightPosition = -1;
        this.mHighlightKey = str;
        this.mHighlightRequested = z;
        Context context = preferenceGroup.getContext();
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(R.attr.selectableItemBackground, typedValue, true);
        this.mNormalBackgroundRes = typedValue.resourceId;
        this.mHighlightColor = -1776412;
    }

    @Override // androidx.preference.PreferenceGroupAdapter, androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder, int i) {
        super.onBindViewHolder(preferenceViewHolder, i);
        updateBackground(preferenceViewHolder, i);
    }

    void updateBackground(PreferenceViewHolder preferenceViewHolder, int i) {
        View view = preferenceViewHolder.itemView;
        if (i == this.mHighlightPosition) {
            addHighlightBackground(view, !this.mFadeInAnimated);
        } else if (Boolean.TRUE.equals(view.getTag(com.android.systemui.R.id.preference_highlighted))) {
            removeHighlightBackground(view, false);
        }
    }

    public void requestHighlight(View view, RecyclerView recyclerView) {
        final int preferenceAdapterPosition;
        if (this.mHighlightRequested || recyclerView == null || TextUtils.isEmpty(this.mHighlightKey) || (preferenceAdapterPosition = getPreferenceAdapterPosition(this.mHighlightKey)) < 0) {
            return;
        }
        Preference item = getItem(preferenceAdapterPosition);
        if (item != null && (item instanceof PreferenceCategory) && preferenceAdapterPosition > 0) {
            recyclerView.scrollToPosition(preferenceAdapterPosition - 1);
            return;
        }
        if (preferenceAdapterPosition > 0) {
            recyclerView.scrollToPosition(preferenceAdapterPosition - 1);
        }
        view.postDelayed(new Runnable() { // from class: com.coloros.systemui.common.settings.others.-$$Lambda$HighlightablePreferenceGroupAdapter$pTl-LD2fwpUxEa2zukNDoHQFJo0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$requestHighlight$0$HighlightablePreferenceGroupAdapter(preferenceAdapterPosition);
            }
        }, 300L);
    }

    public /* synthetic */ void lambda$requestHighlight$0$HighlightablePreferenceGroupAdapter(int i) {
        this.mHighlightRequested = true;
        this.mHighlightPosition = i;
        notifyItemChanged(i);
    }

    public boolean isHighlightRequested() {
        return this.mHighlightRequested;
    }

    void requestRemoveHighlightDelayed(final View view) {
        view.postDelayed(new Runnable() { // from class: com.coloros.systemui.common.settings.others.-$$Lambda$HighlightablePreferenceGroupAdapter$ldexX2SwV18VRigVT57gjmhVNbM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$requestRemoveHighlightDelayed$1$HighlightablePreferenceGroupAdapter(view);
            }
        }, 1000L);
    }

    public /* synthetic */ void lambda$requestRemoveHighlightDelayed$1$HighlightablePreferenceGroupAdapter(View view) {
        this.mHighlightPosition = -1;
        removeHighlightBackground(view, true);
    }

    private void addHighlightBackground(View view, boolean z) {
        view.setTag(com.android.systemui.R.id.preference_highlighted, true);
        if (this.mFadeInAnimated) {
            return;
        }
        this.mFadeInAnimated = true;
        AnimationDrawable animationDrawable = getAnimationDrawable(this.mHighlightColor, view.getBackground());
        view.setBackgroundDrawable(animationDrawable);
        animationDrawable.start();
        Log.d(TAG, "AddHighlight: starting fade in animation");
        requestRemoveHighlightDelayed(view);
    }

    private static AnimationDrawable getAnimationDrawable(int i, Drawable drawable) {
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
                    animationDrawable.addFrame(new ColorDrawable(0), 400);
                }
            }
            i3++;
            d = 0.0d;
        }
        if (drawable != null) {
            animationDrawable.addFrame(drawable, 400);
        }
        animationDrawable.setOneShot(true);
        return animationDrawable;
    }

    private void removeHighlightBackground(View view, boolean z) {
        view.setBackgroundResource(this.mNormalBackgroundRes);
        Log.d(TAG, "Starting fade out animation");
    }
}
