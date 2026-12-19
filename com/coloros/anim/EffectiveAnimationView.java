package com.coloros.anim;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.ColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.JsonReader;
import android.view.View;
import androidx.annotation.FloatRange;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.appcompat.widget.AppCompatImageView;
import com.coloros.anim.model.KeyPath;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.value.EffectiveFrameInfo;
import com.coloros.anim.value.EffectiveValueCallback;
import com.coloros.anim.value.SimpleValueCallback;
import java.io.StringReader;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveAnimationView extends AppCompatImageView {
    private static final String TAG = "EffectiveAnimationView";
    private String animationName;

    @RawRes
    private int animationResId;
    private boolean autoPlay;

    @Nullable
    private EffectiveAnimationComposition composition;

    @Nullable
    private EffectiveAnimationTask<EffectiveAnimationComposition> compositionTask;
    private final EffectiveAnimationDrawable effectiveAnimationDrawable;
    private final EffectiveAnimationListener<Throwable> failureListener;
    private final EffectiveAnimationListener<EffectiveAnimationComposition> loadedListener;
    private Set<OnCompositionLoadedListener> onCompositionLoadedListeners;
    private RenderMode renderMode;
    private boolean wasAnimatingWhenDetached;
    private boolean wasAnimatingWhenVisibilityChanged;

    public EffectiveAnimationView(Context context) {
        super(context);
        this.failureListener = new EffectiveAnimationListener<Throwable>() { // from class: com.coloros.anim.EffectiveAnimationView.1
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(Throwable th) {
                throw new IllegalStateException("Unable to parse composition", th);
            }
        };
        this.effectiveAnimationDrawable = new EffectiveAnimationDrawable();
        this.wasAnimatingWhenVisibilityChanged = false;
        this.wasAnimatingWhenDetached = false;
        this.autoPlay = false;
        this.renderMode = RenderMode.AUTOMATIC;
        this.onCompositionLoadedListeners = new HashSet();
        this.loadedListener = new EffectiveAnimationListener<EffectiveAnimationComposition>() { // from class: com.coloros.anim.EffectiveAnimationView.2
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(EffectiveAnimationComposition effectiveAnimationComposition) {
                EffectiveAnimationView.this.setComposition(effectiveAnimationComposition);
            }
        };
        init(null);
    }

    public EffectiveAnimationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.failureListener = new EffectiveAnimationListener<Throwable>() { // from class: com.coloros.anim.EffectiveAnimationView.1
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(Throwable th) {
                throw new IllegalStateException("Unable to parse composition", th);
            }
        };
        this.effectiveAnimationDrawable = new EffectiveAnimationDrawable();
        this.wasAnimatingWhenVisibilityChanged = false;
        this.wasAnimatingWhenDetached = false;
        this.autoPlay = false;
        this.renderMode = RenderMode.AUTOMATIC;
        this.onCompositionLoadedListeners = new HashSet();
        this.loadedListener = new EffectiveAnimationListener<EffectiveAnimationComposition>() { // from class: com.coloros.anim.EffectiveAnimationView.2
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(EffectiveAnimationComposition effectiveAnimationComposition) {
                EffectiveAnimationView.this.setComposition(effectiveAnimationComposition);
            }
        };
        init(attributeSet);
    }

    public EffectiveAnimationView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.failureListener = new EffectiveAnimationListener<Throwable>() { // from class: com.coloros.anim.EffectiveAnimationView.1
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(Throwable th) {
                throw new IllegalStateException("Unable to parse composition", th);
            }
        };
        this.effectiveAnimationDrawable = new EffectiveAnimationDrawable();
        this.wasAnimatingWhenVisibilityChanged = false;
        this.wasAnimatingWhenDetached = false;
        this.autoPlay = false;
        this.renderMode = RenderMode.AUTOMATIC;
        this.onCompositionLoadedListeners = new HashSet();
        this.loadedListener = new EffectiveAnimationListener<EffectiveAnimationComposition>() { // from class: com.coloros.anim.EffectiveAnimationView.2
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(EffectiveAnimationComposition effectiveAnimationComposition) {
                EffectiveAnimationView.this.setComposition(effectiveAnimationComposition);
            }
        };
        init(attributeSet);
    }

    private void init(@Nullable AttributeSet attributeSet) {
        String string;
        TypedArray typedArrayObtainStyledAttributes = getContext().obtainStyledAttributes(attributeSet, R.styleable.EffectiveAnimationView);
        if (!isInEditMode()) {
            boolean zHasValue = typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_rawRes);
            boolean zHasValue2 = typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_fileName);
            boolean zHasValue3 = typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_url);
            if (zHasValue && zHasValue2) {
                throw new IllegalArgumentException("rawRes and fileName cannot be used at the same time. Please use only one at once.");
            }
            if (zHasValue) {
                int resourceId = typedArrayObtainStyledAttributes.getResourceId(R.styleable.EffectiveAnimationView_anim_rawRes, 0);
                if (resourceId != 0) {
                    setAnimation(resourceId);
                }
            } else if (zHasValue2) {
                String string2 = typedArrayObtainStyledAttributes.getString(R.styleable.EffectiveAnimationView_anim_fileName);
                if (string2 != null) {
                    setAnimation(string2);
                }
            } else if (zHasValue3 && (string = typedArrayObtainStyledAttributes.getString(R.styleable.EffectiveAnimationView_anim_url)) != null) {
                setAnimationFromUrl(string);
            }
        }
        if (typedArrayObtainStyledAttributes.getBoolean(R.styleable.EffectiveAnimationView_anim_autoPlay, false)) {
            this.wasAnimatingWhenDetached = true;
            this.autoPlay = true;
        }
        if (typedArrayObtainStyledAttributes.getBoolean(R.styleable.EffectiveAnimationView_anim_loop, false)) {
            this.effectiveAnimationDrawable.setRepeatCount(-1);
        }
        if (typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_repeatMode)) {
            setRepeatMode(typedArrayObtainStyledAttributes.getInt(R.styleable.EffectiveAnimationView_anim_repeatMode, 1));
        }
        if (typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_repeatCount)) {
            setRepeatCount(typedArrayObtainStyledAttributes.getInt(R.styleable.EffectiveAnimationView_anim_repeatCount, -1));
        }
        if (typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_speed)) {
            setSpeed(typedArrayObtainStyledAttributes.getFloat(R.styleable.EffectiveAnimationView_anim_speed, 1.0f));
        }
        setImageAssetsFolder(typedArrayObtainStyledAttributes.getString(R.styleable.EffectiveAnimationView_anim_imageAssetsFolder));
        setProgress(typedArrayObtainStyledAttributes.getFloat(R.styleable.EffectiveAnimationView_anim_progress, 0.0f));
        enableMergePathsForKitKatAndAbove(typedArrayObtainStyledAttributes.getBoolean(R.styleable.EffectiveAnimationView_anim_enableMergePathsForKitKatAndAbove, false));
        if (typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_colorFilter)) {
            addValueCallback(new KeyPath("**"), EffectiveAnimationProperty.COLOR_FILTER, (EffectiveValueCallback<ColorFilter>) new EffectiveValueCallback(new SimpleColorFilter(typedArrayObtainStyledAttributes.getColor(R.styleable.EffectiveAnimationView_anim_colorFilter, 0))));
        }
        if (typedArrayObtainStyledAttributes.hasValue(R.styleable.EffectiveAnimationView_anim_scale)) {
            this.effectiveAnimationDrawable.setScale(typedArrayObtainStyledAttributes.getFloat(R.styleable.EffectiveAnimationView_anim_scale, 1.0f));
        }
        typedArrayObtainStyledAttributes.recycle();
        enableOrDisableHardwareLayer();
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.widget.ImageView
    public void setImageResource(int i) {
        cancelLoaderTask();
        super.setImageResource(i);
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.widget.ImageView
    public void setImageDrawable(Drawable drawable) {
        cancelLoaderTask();
        super.setImageDrawable(drawable);
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.widget.ImageView
    public void setImageBitmap(Bitmap bitmap) {
        cancelLoaderTask();
        super.setImageBitmap(bitmap);
    }

    @Override // android.widget.ImageView, android.view.View, android.graphics.drawable.Drawable.Callback
    public void invalidateDrawable(@NonNull Drawable drawable) {
        Drawable drawable2 = getDrawable();
        EffectiveAnimationDrawable effectiveAnimationDrawable = this.effectiveAnimationDrawable;
        if (drawable2 == effectiveAnimationDrawable) {
            super.invalidateDrawable(effectiveAnimationDrawable);
        } else {
            super.invalidateDrawable(drawable);
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        savedState.animationName = this.animationName;
        savedState.animationResId = this.animationResId;
        savedState.progress = this.effectiveAnimationDrawable.getProgress();
        savedState.isAnimating = this.effectiveAnimationDrawable.isAnimating();
        savedState.imageAssetsFolder = this.effectiveAnimationDrawable.getImageAssetsFolder();
        savedState.repeatMode = this.effectiveAnimationDrawable.getRepeatMode();
        savedState.repeatCount = this.effectiveAnimationDrawable.getRepeatCount();
        return savedState;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.getSuperState());
        this.animationName = savedState.animationName;
        if (!TextUtils.isEmpty(this.animationName)) {
            setAnimation(this.animationName);
        }
        this.animationResId = savedState.animationResId;
        int i = this.animationResId;
        if (i != 0) {
            setAnimation(i);
        }
        setProgress(savedState.progress);
        if (savedState.isAnimating) {
            playAnimation();
        }
        this.effectiveAnimationDrawable.setImagesAssetsFolder(savedState.imageAssetsFolder);
        setRepeatMode(savedState.repeatMode);
        setRepeatCount(savedState.repeatCount);
    }

    @Override // android.view.View
    protected void onVisibilityChanged(@NonNull View view, int i) {
        if (i == 0) {
            if (this.wasAnimatingWhenVisibilityChanged) {
                resumeAnimation();
            }
        } else {
            this.wasAnimatingWhenVisibilityChanged = isAnimating();
            if (isAnimating()) {
                pauseAnimation();
            }
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.autoPlay && this.wasAnimatingWhenDetached) {
            playAnimation();
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        if (isAnimating()) {
            cancelAnimation();
            this.wasAnimatingWhenDetached = true;
        }
        super.onDetachedFromWindow();
    }

    public void enableMergePathsForKitKatAndAbove(boolean z) {
        this.effectiveAnimationDrawable.enableMergePathsForKitKatAndAbove(z);
    }

    public boolean isMergePathsEnabledForKitKatAndAbove() {
        return this.effectiveAnimationDrawable.isMergePathsEnabledForKitKatAndAbove();
    }

    public void setAnimation(@RawRes int i) {
        this.animationResId = i;
        this.animationName = null;
        setCompositionTask(EffectiveCompositionFactory.fromRawRes(getContext(), i));
    }

    public void setAnimation(String str) {
        this.animationName = str;
        this.animationResId = 0;
        setCompositionTask(EffectiveCompositionFactory.fromAsset(getContext(), str));
    }

    @Deprecated
    public void setAnimationFromJson(String str) {
        setAnimationFromJson(str, null);
    }

    public void setAnimationFromJson(String str, @Nullable String str2) {
        setAnimation(new JsonReader(new StringReader(str)), str2);
    }

    public void setAnimation(JsonReader jsonReader, @Nullable String str) {
        setCompositionTask(EffectiveCompositionFactory.fromJsonReader(jsonReader, str));
    }

    public void setAnimationFromUrl(String str) {
        setCompositionTask(EffectiveCompositionFactory.fromUrl(getContext(), str));
    }

    private void setCompositionTask(EffectiveAnimationTask<EffectiveAnimationComposition> effectiveAnimationTask) {
        clearComposition();
        cancelLoaderTask();
        this.compositionTask = effectiveAnimationTask.addListener(this.loadedListener).addFailureListener(this.failureListener);
    }

    private void cancelLoaderTask() {
        EffectiveAnimationTask<EffectiveAnimationComposition> effectiveAnimationTask = this.compositionTask;
        if (effectiveAnimationTask != null) {
            effectiveAnimationTask.removeListener(this.loadedListener);
            this.compositionTask.removeFailureListener(this.failureListener);
        }
    }

    @Nullable
    public EffectiveAnimationComposition getComposition() {
        return this.composition;
    }

    public void setComposition(@NonNull EffectiveAnimationComposition effectiveAnimationComposition) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("Set Composition \n" + effectiveAnimationComposition);
        }
        this.effectiveAnimationDrawable.setCallback(this);
        this.composition = effectiveAnimationComposition;
        boolean composition = this.effectiveAnimationDrawable.setComposition(effectiveAnimationComposition);
        enableOrDisableHardwareLayer();
        if (getDrawable() != this.effectiveAnimationDrawable || composition) {
            setImageDrawable(null);
            setImageDrawable(this.effectiveAnimationDrawable);
            requestLayout();
            Iterator<OnCompositionLoadedListener> it = this.onCompositionLoadedListeners.iterator();
            while (it.hasNext()) {
                it.next().onCompositionLoaded(effectiveAnimationComposition);
            }
        }
    }

    public boolean hasMasks() {
        return this.effectiveAnimationDrawable.hasMasks();
    }

    public boolean hasMatte() {
        return this.effectiveAnimationDrawable.hasMatte();
    }

    @MainThread
    public void playAnimation() {
        this.effectiveAnimationDrawable.playAnimation();
        enableOrDisableHardwareLayer();
    }

    @MainThread
    public void resumeAnimation() {
        this.effectiveAnimationDrawable.resumeAnimation();
        enableOrDisableHardwareLayer();
    }

    public void setMinFrame(int i) {
        this.effectiveAnimationDrawable.setMinFrame(i);
    }

    public float getMinFrame() {
        return this.effectiveAnimationDrawable.getMinFrame();
    }

    public void setMinFrame(String str) {
        this.effectiveAnimationDrawable.setMinFrame(str);
    }

    public void setMinProgress(float f) {
        this.effectiveAnimationDrawable.setMinProgress(f);
    }

    public void setMaxFrame(int i) {
        this.effectiveAnimationDrawable.setMaxFrame(i);
    }

    public float getMaxFrame() {
        return this.effectiveAnimationDrawable.getMaxFrame();
    }

    public void setMaxFrame(String str) {
        this.effectiveAnimationDrawable.setMaxFrame(str);
    }

    public void setMaxProgress(@FloatRange(from = 0.0d, to = 1.0d) float f) {
        this.effectiveAnimationDrawable.setMaxProgress(f);
    }

    public void setMinAndMaxFrame(String str) {
        this.effectiveAnimationDrawable.setMinAndMaxFrame(str);
    }

    public void setMinAndMaxFrame(int i, int i2) {
        this.effectiveAnimationDrawable.setMinAndMaxFrame(i, i2);
    }

    public void setMinAndMaxProgress(@FloatRange(from = 0.0d, to = 1.0d) float f, @FloatRange(from = 0.0d, to = 1.0d) float f2) {
        this.effectiveAnimationDrawable.setMinAndMaxProgress(f, f2);
    }

    public void reverseAnimationSpeed() {
        this.effectiveAnimationDrawable.reverseAnimationSpeed();
    }

    public float getSpeed() {
        return this.effectiveAnimationDrawable.getSpeed();
    }

    public void setSpeed(float f) {
        this.effectiveAnimationDrawable.setSpeed(f);
    }

    public void addAnimatorUpdateListener(ValueAnimator.AnimatorUpdateListener animatorUpdateListener) {
        this.effectiveAnimationDrawable.addAnimatorUpdateListener(animatorUpdateListener);
    }

    public void removeUpdateListener(ValueAnimator.AnimatorUpdateListener animatorUpdateListener) {
        this.effectiveAnimationDrawable.removeAnimatorUpdateListener(animatorUpdateListener);
    }

    public void removeAllUpdateListeners() {
        this.effectiveAnimationDrawable.removeAllUpdateListeners();
    }

    public void addAnimatorListener(Animator.AnimatorListener animatorListener) {
        this.effectiveAnimationDrawable.addAnimatorListener(animatorListener);
    }

    public void removeAnimatorListener(Animator.AnimatorListener animatorListener) {
        this.effectiveAnimationDrawable.removeAnimatorListener(animatorListener);
    }

    public void removeAllAnimatorListeners() {
        this.effectiveAnimationDrawable.removeAllAnimatorListeners();
    }

    @Deprecated
    public void loop(boolean z) {
        this.effectiveAnimationDrawable.setRepeatCount(z ? -1 : 0);
    }

    public int getRepeatMode() {
        return this.effectiveAnimationDrawable.getRepeatMode();
    }

    public void setRepeatMode(int i) {
        this.effectiveAnimationDrawable.setRepeatMode(i);
    }

    public int getRepeatCount() {
        return this.effectiveAnimationDrawable.getRepeatCount();
    }

    public void setRepeatCount(int i) {
        this.effectiveAnimationDrawable.setRepeatCount(i);
    }

    public boolean isAnimating() {
        return this.effectiveAnimationDrawable.isAnimating();
    }

    @Nullable
    public String getImageAssetsFolder() {
        return this.effectiveAnimationDrawable.getImageAssetsFolder();
    }

    public void setImageAssetsFolder(String str) {
        this.effectiveAnimationDrawable.setImagesAssetsFolder(str);
    }

    @Nullable
    public Bitmap updateBitmap(String str, @Nullable Bitmap bitmap) {
        return this.effectiveAnimationDrawable.updateBitmap(str, bitmap);
    }

    public void setImageAssetDelegate(ImageAssetDelegate imageAssetDelegate) {
        this.effectiveAnimationDrawable.setImageAssetDelegate(imageAssetDelegate);
    }

    public void setFontAssetDelegate(FontAssetDelegate fontAssetDelegate) {
        this.effectiveAnimationDrawable.setFontAssetDelegate(fontAssetDelegate);
    }

    public void setTextDelegate(TextDelegate textDelegate) {
        this.effectiveAnimationDrawable.setTextDelegate(textDelegate);
    }

    public List<KeyPath> resolveKeyPath(KeyPath keyPath) {
        return this.effectiveAnimationDrawable.resolveKeyPath(keyPath);
    }

    public <T> void addValueCallback(KeyPath keyPath, T t, EffectiveValueCallback<T> effectiveValueCallback) {
        this.effectiveAnimationDrawable.addValueCallback(keyPath, t, effectiveValueCallback);
    }

    public <T> void addValueCallback(KeyPath keyPath, T t, final SimpleValueCallback<T> simpleValueCallback) {
        this.effectiveAnimationDrawable.addValueCallback(keyPath, t, new EffectiveValueCallback<T>() { // from class: com.coloros.anim.EffectiveAnimationView.3
            @Override // com.coloros.anim.value.EffectiveValueCallback
            public T getValue(EffectiveFrameInfo<T> effectiveFrameInfo) {
                return (T) simpleValueCallback.getValue(effectiveFrameInfo);
            }
        });
    }

    public float getScale() {
        return this.effectiveAnimationDrawable.getScale();
    }

    public void setScale(float f) {
        this.effectiveAnimationDrawable.setScale(f);
        if (getDrawable() == this.effectiveAnimationDrawable) {
            setImageDrawable(null);
            setImageDrawable(this.effectiveAnimationDrawable);
        }
    }

    @MainThread
    public void cancelAnimation() {
        this.effectiveAnimationDrawable.cancelAnimation();
        enableOrDisableHardwareLayer();
    }

    @MainThread
    public void pauseAnimation() {
        this.effectiveAnimationDrawable.pauseAnimation();
        enableOrDisableHardwareLayer();
    }

    public int getFrame() {
        return this.effectiveAnimationDrawable.getFrame();
    }

    public void setFrame(int i) {
        this.effectiveAnimationDrawable.setFrame(i);
    }

    @FloatRange(from = 0.0d, to = 1.0d)
    public float getProgress() {
        return this.effectiveAnimationDrawable.getProgress();
    }

    public void setProgress(@FloatRange(from = 0.0d, to = 1.0d) float f) {
        this.effectiveAnimationDrawable.setProgress(f);
    }

    public long getDuration() {
        EffectiveAnimationComposition effectiveAnimationComposition = this.composition;
        if (effectiveAnimationComposition != null) {
            return (long) effectiveAnimationComposition.getDuration();
        }
        return 0L;
    }

    public void setPerformanceTrackingEnabled(boolean z) {
        this.effectiveAnimationDrawable.setPerformanceTrackingEnabled(z);
    }

    @Nullable
    public PerformanceTracker getPerformanceTracker() {
        return this.effectiveAnimationDrawable.getPerformanceTracker();
    }

    private void clearComposition() {
        this.composition = null;
        this.effectiveAnimationDrawable.clearComposition();
    }

    public void setRenderMode(RenderMode renderMode) {
        this.renderMode = renderMode;
        enableOrDisableHardwareLayer();
    }

    /* JADX INFO: renamed from: com.coloros.anim.EffectiveAnimationView$4, reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$com$coloros$anim$RenderMode = new int[RenderMode.values().length];

        static {
            try {
                $SwitchMap$com$coloros$anim$RenderMode[RenderMode.HARDWARE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$coloros$anim$RenderMode[RenderMode.SOFTWARE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$coloros$anim$RenderMode[RenderMode.AUTOMATIC.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private void enableOrDisableHardwareLayer() {
        EffectiveAnimationComposition effectiveAnimationComposition;
        int i = AnonymousClass4.$SwitchMap$com$coloros$anim$RenderMode[this.renderMode.ordinal()];
        if (i == 1) {
            setLayerType(2, null);
            return;
        }
        if (i == 2) {
            setLayerType(1, null);
            return;
        }
        if (i != 3) {
            return;
        }
        EffectiveAnimationComposition effectiveAnimationComposition2 = this.composition;
        boolean z = false;
        if ((effectiveAnimationComposition2 == null || !effectiveAnimationComposition2.hasDashPattern() || Build.VERSION.SDK_INT >= 28) && ((effectiveAnimationComposition = this.composition) == null || effectiveAnimationComposition.getMaskAndMatteCount() <= 4)) {
            z = true;
        }
        setLayerType(z ? 2 : 1, null);
    }

    public boolean addOnCompositionLoadedListener(@NonNull OnCompositionLoadedListener onCompositionLoadedListener) {
        return this.onCompositionLoadedListeners.add(onCompositionLoadedListener);
    }

    public boolean removeOnCompositionLoadedListener(@NonNull OnCompositionLoadedListener onCompositionLoadedListener) {
        return this.onCompositionLoadedListeners.remove(onCompositionLoadedListener);
    }

    public void removeAllOnCompositionLoadedListener() {
        this.onCompositionLoadedListeners.clear();
    }

    public List<String> resolveLayers() {
        return this.effectiveAnimationDrawable.resolveLayers();
    }

    public void setDynamicLayerVisibility(String str, boolean z) {
        this.effectiveAnimationDrawable.setDynamicLayerVisibility(str, z);
    }

    public void enableKeyPathDebug() {
        this.effectiveAnimationDrawable.enableKeyPathDebug();
    }

    public void enableCompositionDebug() {
        this.effectiveAnimationDrawable.enableCompositionDebug();
    }

    public void enableDrawDebug() {
        this.effectiveAnimationDrawable.enableDrawDebug();
    }

    public void enableBuildLayerDebug() {
        this.effectiveAnimationDrawable.enableBuildLayerDebug();
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.coloros.anim.EffectiveAnimationView.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel parcel) {
                return new SavedState(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int i) {
                return new SavedState[i];
            }
        };
        String animationName;
        int animationResId;
        String imageAssetsFolder;
        boolean isAnimating;
        float progress;
        int repeatCount;
        int repeatMode;

        SavedState(Parcelable parcelable) {
            super(parcelable);
        }

        private SavedState(Parcel parcel) {
            super(parcel);
            this.animationName = parcel.readString();
            this.progress = parcel.readFloat();
            this.isAnimating = parcel.readInt() == 1;
            this.imageAssetsFolder = parcel.readString();
            this.repeatMode = parcel.readInt();
            this.repeatCount = parcel.readInt();
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            super.writeToParcel(parcel, i);
            parcel.writeString(this.animationName);
            parcel.writeFloat(this.progress);
            parcel.writeInt(this.isAnimating ? 1 : 0);
            parcel.writeString(this.imageAssetsFolder);
            parcel.writeInt(this.repeatMode);
            parcel.writeInt(this.repeatCount);
        }
    }
}
