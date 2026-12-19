package androidx.slice.widget;

import android.R;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.slice.SliceItem;
import androidx.slice.core.SliceActionImpl;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class SliceActionView extends FrameLayout implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    static final int[] CHECKED_STATE_SET = {R.attr.state_checked};
    private static final String TAG = "SliceActionView";
    private View mActionView;
    private EventInfo mEventInfo;
    private int mIconSize;
    private int mImageSize;
    private SliceActionLoadingListener mLoadingListener;
    private SliceView.OnSliceActionListener mObserver;
    private ProgressBar mProgressView;
    private SliceActionImpl mSliceAction;

    interface SliceActionLoadingListener {
        void onSliceActionLoading(SliceItem sliceItem, int i);
    }

    public SliceActionView(Context context) {
        super(context);
        Resources resources = getContext().getResources();
        this.mIconSize = resources.getDimensionPixelSize(androidx.slice.view.R.dimen.abc_slice_icon_size);
        this.mImageSize = resources.getDimensionPixelSize(androidx.slice.view.R.dimen.abc_slice_small_image_size);
    }

    public void setAction(@NonNull SliceActionImpl sliceActionImpl, EventInfo eventInfo, SliceView.OnSliceActionListener onSliceActionListener, int i, SliceActionLoadingListener sliceActionLoadingListener) {
        CharSequence title;
        View view = this.mActionView;
        if (view != null) {
            removeView(view);
            this.mActionView = null;
        }
        View view2 = this.mProgressView;
        if (view2 != null) {
            removeView(view2);
            this.mProgressView = null;
        }
        this.mSliceAction = sliceActionImpl;
        this.mEventInfo = eventInfo;
        this.mObserver = onSliceActionListener;
        this.mActionView = null;
        this.mLoadingListener = sliceActionLoadingListener;
        if (sliceActionImpl.isDefaultToggle()) {
            Switch r7 = (Switch) LayoutInflater.from(getContext()).inflate(androidx.slice.view.R.layout.abc_slice_switch, (ViewGroup) this, false);
            addView(r7);
            r7.setChecked(sliceActionImpl.isChecked());
            r7.setOnCheckedChangeListener(this);
            r7.setMinimumHeight(this.mImageSize);
            r7.setMinimumWidth(this.mImageSize);
            if (i != -1) {
                ColorStateList colorStateList = new ColorStateList(new int[][]{CHECKED_STATE_SET, EMPTY_STATE_SET}, new int[]{i, SliceViewUtil.getColorAttr(getContext(), R.attr.colorForeground)});
                Drawable drawableWrap = DrawableCompat.wrap(r7.getTrackDrawable());
                DrawableCompat.setTintList(drawableWrap, colorStateList);
                r7.setTrackDrawable(drawableWrap);
                int colorAttr = SliceViewUtil.getColorAttr(getContext(), androidx.appcompat.R.attr.colorSwitchThumbNormal);
                if (colorAttr == 0) {
                    colorAttr = ContextCompat.getColor(getContext(), androidx.slice.view.R.color.switch_thumb_normal_material_light);
                }
                ColorStateList colorStateList2 = new ColorStateList(new int[][]{CHECKED_STATE_SET, EMPTY_STATE_SET}, new int[]{i, colorAttr});
                Drawable drawableWrap2 = DrawableCompat.wrap(r7.getThumbDrawable());
                DrawableCompat.setTintList(drawableWrap2, colorStateList2);
                r7.setThumbDrawable(drawableWrap2);
            }
            this.mActionView = r7;
        } else if (sliceActionImpl.getIcon() != null) {
            if (sliceActionImpl.isToggle()) {
                ImageToggle imageToggle = new ImageToggle(getContext());
                imageToggle.setChecked(sliceActionImpl.isChecked());
                this.mActionView = imageToggle;
            } else {
                this.mActionView = new ImageView(getContext());
            }
            addView(this.mActionView);
            Drawable drawableLoadDrawable = this.mSliceAction.getIcon().loadDrawable(getContext());
            ((ImageView) this.mActionView).setImageDrawable(drawableLoadDrawable);
            if (i != -1 && this.mSliceAction.getImageMode() == 0 && drawableLoadDrawable != null) {
                DrawableCompat.setTint(drawableLoadDrawable, i);
            }
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mActionView.getLayoutParams();
            int i2 = this.mImageSize;
            layoutParams.width = i2;
            layoutParams.height = i2;
            this.mActionView.setLayoutParams(layoutParams);
            int i3 = sliceActionImpl.getImageMode() == 0 ? this.mIconSize / 2 : 0;
            this.mActionView.setPadding(i3, i3, i3, i3);
            int i4 = R.attr.selectableItemBackground;
            if (Build.VERSION.SDK_INT >= 21) {
                i4 = R.attr.selectableItemBackgroundBorderless;
            }
            this.mActionView.setBackground(SliceViewUtil.getDrawable(getContext(), i4));
            this.mActionView.setOnClickListener(this);
        }
        if (this.mActionView != null) {
            if (sliceActionImpl.getContentDescription() != null) {
                title = sliceActionImpl.getContentDescription();
            } else {
                title = sliceActionImpl.getTitle();
            }
            this.mActionView.setContentDescription(title);
        }
    }

    public void setLoading(boolean z) {
        if (z) {
            if (this.mProgressView == null) {
                this.mProgressView = (ProgressBar) LayoutInflater.from(getContext()).inflate(androidx.slice.view.R.layout.abc_slice_progress_view, (ViewGroup) this, false);
                addView(this.mProgressView);
            }
            SliceViewUtil.tintIndeterminateProgressBar(getContext(), this.mProgressView);
        }
        this.mActionView.setVisibility(z ? 8 : 0);
        this.mProgressView.setVisibility(z ? 0 : 8);
    }

    public void toggle() {
        SliceActionImpl sliceActionImpl;
        if (this.mActionView == null || (sliceActionImpl = this.mSliceAction) == null || !sliceActionImpl.isToggle()) {
            return;
        }
        ((Checkable) this.mActionView).toggle();
    }

    @Nullable
    public SliceActionImpl getAction() {
        return this.mSliceAction;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.mSliceAction == null || this.mActionView == null) {
            return;
        }
        sendActionInternal();
    }

    @Override // android.widget.CompoundButton.OnCheckedChangeListener
    public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
        if (this.mSliceAction == null || this.mActionView == null) {
            return;
        }
        sendActionInternal();
    }

    public void sendAction() {
        SliceActionImpl sliceActionImpl = this.mSliceAction;
        if (sliceActionImpl == null) {
            return;
        }
        if (sliceActionImpl.isToggle()) {
            toggle();
        } else {
            sendActionInternal();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void sendActionInternal() {
        SliceActionImpl sliceActionImpl = this.mSliceAction;
        if (sliceActionImpl == null || sliceActionImpl.getActionItem() == null) {
            return;
        }
        Intent intent = null;
        try {
            if (this.mSliceAction.isToggle()) {
                boolean zIsChecked = ((Checkable) this.mActionView).isChecked();
                Intent intentPutExtra = new Intent().addFlags(268435456).putExtra("android.app.slice.extra.TOGGLE_STATE", zIsChecked);
                if (this.mEventInfo != null) {
                    this.mEventInfo.state = zIsChecked ? 1 : 0;
                }
                intent = intentPutExtra;
            }
            if (this.mSliceAction.getActionItem().fireActionInternal(getContext(), intent)) {
                setLoading(true);
                if (this.mLoadingListener != null) {
                    this.mLoadingListener.onSliceActionLoading(this.mSliceAction.getSliceItem(), this.mEventInfo != null ? this.mEventInfo.rowIndex : -1);
                }
            }
            if (this.mObserver == null || this.mEventInfo == null) {
                return;
            }
            this.mObserver.onSliceAction(this.mEventInfo, this.mSliceAction.getSliceItem());
        } catch (PendingIntent.CanceledException e) {
            View view = this.mActionView;
            if (view instanceof Checkable) {
                view.setSelected(true ^ ((Checkable) view).isChecked());
            }
            Log.e(TAG, "PendingIntent for slice cannot be sent", e);
        }
    }

    private static class ImageToggle extends ImageView implements Checkable, View.OnClickListener {
        private boolean mIsChecked;
        private View.OnClickListener mListener;

        ImageToggle(Context context) {
            super(context);
            super.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            toggle();
        }

        @Override // android.widget.Checkable
        public void toggle() {
            setChecked(!isChecked());
        }

        @Override // android.widget.Checkable
        public void setChecked(boolean z) {
            if (this.mIsChecked != z) {
                this.mIsChecked = z;
                refreshDrawableState();
                View.OnClickListener onClickListener = this.mListener;
                if (onClickListener != null) {
                    onClickListener.onClick(this);
                }
            }
        }

        @Override // android.view.View
        public void setOnClickListener(View.OnClickListener onClickListener) {
            this.mListener = onClickListener;
        }

        @Override // android.widget.Checkable
        public boolean isChecked() {
            return this.mIsChecked;
        }

        @Override // android.widget.ImageView, android.view.View
        public int[] onCreateDrawableState(int i) {
            int[] iArrOnCreateDrawableState = super.onCreateDrawableState(i + 1);
            if (this.mIsChecked) {
                mergeDrawableStates(iArrOnCreateDrawableState, SliceActionView.CHECKED_STATE_SET);
            }
            return iArrOnCreateDrawableState;
        }
    }
}
