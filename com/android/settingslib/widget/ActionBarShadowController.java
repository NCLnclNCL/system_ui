package com.android.settingslib.widget;

import android.app.ActionBar;
import android.app.Activity;
import android.view.View;
import androidx.annotation.VisibleForTesting;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;

/* JADX INFO: loaded from: classes.dex */
public class ActionBarShadowController implements LifecycleObserver {

    @VisibleForTesting
    static final float ELEVATION_HIGH = 8.0f;

    @VisibleForTesting
    static final float ELEVATION_LOW = 0.0f;
    private boolean mIsScrollWatcherAttached;

    @VisibleForTesting
    ScrollChangeWatcher mScrollChangeWatcher;
    private View mScrollView;

    public static ActionBarShadowController attachToView(Activity activity, Lifecycle lifecycle, View view) {
        return new ActionBarShadowController(activity, lifecycle, view);
    }

    public static ActionBarShadowController attachToView(View view, Lifecycle lifecycle, View view2) {
        return new ActionBarShadowController(view, lifecycle, view2);
    }

    private ActionBarShadowController(Activity activity, Lifecycle lifecycle, View view) {
        this.mScrollChangeWatcher = new ScrollChangeWatcher(activity);
        this.mScrollView = view;
        attachScrollWatcher();
        lifecycle.addObserver(this);
    }

    private ActionBarShadowController(View view, Lifecycle lifecycle, View view2) {
        this.mScrollChangeWatcher = new ScrollChangeWatcher(view);
        this.mScrollView = view2;
        attachScrollWatcher();
        lifecycle.addObserver(this);
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    private void attachScrollWatcher() {
        if (this.mIsScrollWatcherAttached) {
            return;
        }
        this.mIsScrollWatcherAttached = true;
        this.mScrollView.setOnScrollChangeListener(this.mScrollChangeWatcher);
        this.mScrollChangeWatcher.updateDropShadow(this.mScrollView);
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    private void detachScrollWatcher() {
        this.mScrollView.setOnScrollChangeListener(null);
        this.mIsScrollWatcherAttached = false;
    }

    final class ScrollChangeWatcher implements View.OnScrollChangeListener {
        private final Activity mActivity;
        private final View mAnchorView;

        ScrollChangeWatcher(Activity activity) {
            this.mActivity = activity;
            this.mAnchorView = null;
        }

        ScrollChangeWatcher(View view) {
            this.mAnchorView = view;
            this.mActivity = null;
        }

        @Override // android.view.View.OnScrollChangeListener
        public void onScrollChange(View view, int i, int i2, int i3, int i4) {
            updateDropShadow(view);
        }

        public void updateDropShadow(View view) {
            ActionBar actionBar;
            boolean zCanScrollVertically = view.canScrollVertically(-1);
            View view2 = this.mAnchorView;
            float f = ActionBarShadowController.ELEVATION_HIGH;
            if (view2 != null) {
                if (!zCanScrollVertically) {
                    f = 0.0f;
                }
                view2.setElevation(f);
                return;
            }
            Activity activity = this.mActivity;
            if (activity == null || (actionBar = activity.getActionBar()) == null) {
                return;
            }
            if (!zCanScrollVertically) {
                f = 0.0f;
            }
            actionBar.setElevation(f);
        }
    }
}
