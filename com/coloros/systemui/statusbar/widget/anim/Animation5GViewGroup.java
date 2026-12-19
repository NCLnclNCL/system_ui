package com.coloros.systemui.statusbar.widget.anim;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;
import com.coloros.systemui.statusbar.utils.Anim5GController;
import java.util.HashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: Animation5GViewGroup.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\r\u0018\u0000 62\u00020\u00012\u00020\u0002:\u00016B%\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\b\u0010)\u001a\u00020*H\u0016J\b\u0010+\u001a\u00020*H\u0002J\b\u0010,\u001a\u00020*H\u0002J\b\u0010-\u001a\u00020*H\u0002J\b\u0010.\u001a\u00020*H\u0014J\b\u0010/\u001a\u00020*H\u0014J\b\u00100\u001a\u00020*H\u0002J\u0010\u00101\u001a\u00020*2\u0006\u00102\u001a\u00020\bH\u0016J\b\u00103\u001a\u00020*H\u0016J\b\u00104\u001a\u00020*H\u0002J\b\u00105\u001a\u00020*H\u0002R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u000e\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0012\u0010\u0013\u001a\u0004\b\u0010\u0010\u0011R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u001c\u001a\u00020\u001d8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b \u0010\u0013\u001a\u0004\b\u001e\u0010\u001fR\u001b\u0010!\u001a\u00020\u001d8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b#\u0010\u0013\u001a\u0004\b\"\u0010\u001fR\u001b\u0010$\u001a\u00020%8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b(\u0010\u0013\u001a\u0004\b&\u0010'¨\u00067"}, d2 = {"Lcom/coloros/systemui/statusbar/widget/anim/Animation5GViewGroup;", "Landroid/widget/FrameLayout;", "Lcom/coloros/systemui/statusbar/utils/Anim5GController$Callback;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "mAnimRunning", "", "mAnimation5GImageView", "Lcom/coloros/systemui/statusbar/widget/anim/Animation5GImageView;", "mAnimatorListener", "Landroid/animation/Animator$AnimatorListener;", "getMAnimatorListener", "()Landroid/animation/Animator$AnimatorListener;", "mAnimatorListener$delegate", "Lkotlin/Lazy;", "mBgView", "Landroid/view/View;", "mFrameAnimDrawable", "Lcom/coloros/systemui/keyguard/view/ColorAnimationDrawable;", "mObjAnimSet", "Landroid/animation/AnimatorSet;", "mTextView", "Landroid/widget/TextView;", "mUIHandler", "Landroid/os/Handler;", "getMUIHandler", "()Landroid/os/Handler;", "mUIHandler$delegate", "mWorkHandler", "getMWorkHandler", "mWorkHandler$delegate", "mWorkRunnable", "Ljava/lang/Runnable;", "getMWorkRunnable", "()Ljava/lang/Runnable;", "mWorkRunnable$delegate", "cancelAnimation", "", "initFrameAnimation", "initObjAnimation", "initViews", "onAttachedToWindow", "onDetachedFromWindow", "resetState", "setVisibility", "i", "startAnimation", "startFrameAnimation", "startObjAnimation", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class Animation5GViewGroup extends FrameLayout implements Anim5GController.Callback {
    static final /* synthetic */ KProperty[] $$delegatedProperties = {Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(Animation5GViewGroup.class), "mAnimatorListener", "getMAnimatorListener()Landroid/animation/Animator$AnimatorListener;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(Animation5GViewGroup.class), "mWorkHandler", "getMWorkHandler()Landroid/os/Handler;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(Animation5GViewGroup.class), "mWorkRunnable", "getMWorkRunnable()Ljava/lang/Runnable;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(Animation5GViewGroup.class), "mUIHandler", "getMUIHandler()Landroid/os/Handler;"))};
    private static final int FRAME_ANIMATION_START = 2;
    private static final int OBJ_ANIMATION_START = 1;
    private static final String TAG = "Animation5GViewGroup";
    private HashMap _$_findViewCache;
    private boolean mAnimRunning;
    private Animation5GImageView mAnimation5GImageView;

    /* JADX INFO: renamed from: mAnimatorListener$delegate, reason: from kotlin metadata */
    private final Lazy mAnimatorListener;
    private View mBgView;
    private ColorAnimationDrawable mFrameAnimDrawable;
    private AnimatorSet mObjAnimSet;
    private TextView mTextView;

    /* JADX INFO: renamed from: mUIHandler$delegate, reason: from kotlin metadata */
    private final Lazy mUIHandler;

    /* JADX INFO: renamed from: mWorkHandler$delegate, reason: from kotlin metadata */
    private final Lazy mWorkHandler;

    /* JADX INFO: renamed from: mWorkRunnable$delegate, reason: from kotlin metadata */
    private final Lazy mWorkRunnable;

    @JvmOverloads
    public Animation5GViewGroup(@NotNull Context context) {
        this(context, null, 0, 6, null);
    }

    @JvmOverloads
    public Animation5GViewGroup(@NotNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
    }

    private final Animator.AnimatorListener getMAnimatorListener() {
        Lazy lazy = this.mAnimatorListener;
        KProperty kProperty = $$delegatedProperties[0];
        return (Animator.AnimatorListener) lazy.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Handler getMUIHandler() {
        Lazy lazy = this.mUIHandler;
        KProperty kProperty = $$delegatedProperties[3];
        return (Handler) lazy.getValue();
    }

    private final Handler getMWorkHandler() {
        Lazy lazy = this.mWorkHandler;
        KProperty kProperty = $$delegatedProperties[1];
        return (Handler) lazy.getValue();
    }

    private final Runnable getMWorkRunnable() {
        Lazy lazy = this.mWorkRunnable;
        KProperty kProperty = $$delegatedProperties[2];
        return (Runnable) lazy.getValue();
    }

    public void _$_clearFindViewByIdCache() {
        HashMap map = this._$_findViewCache;
        if (map != null) {
            map.clear();
        }
    }

    public View _$_findCachedViewById(int i) {
        if (this._$_findViewCache == null) {
            this._$_findViewCache = new HashMap();
        }
        View view = (View) this._$_findViewCache.get(Integer.valueOf(i));
        if (view != null) {
            return view;
        }
        View viewFindViewById = findViewById(i);
        this._$_findViewCache.put(Integer.valueOf(i), viewFindViewById);
        return viewFindViewById;
    }

    @JvmOverloads
    public /* synthetic */ Animation5GViewGroup(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? (AttributeSet) null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    @JvmOverloads
    public Animation5GViewGroup(@NotNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkParameterIsNotNull(context, "context");
        this.mAnimatorListener = LazyKt.lazy(new Function0<Animation5GViewGroup$mAnimatorListener$2.AnonymousClass1>() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mAnimatorListener$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            /* JADX WARN: Type inference failed for: r0v0, types: [com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mAnimatorListener$2$1] */
            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final AnonymousClass1 invoke() {
                return new Animator.AnimatorListener() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mAnimatorListener$2.1
                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationRepeat(@NotNull Animator animation) {
                        Intrinsics.checkParameterIsNotNull(animation, "animation");
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationStart(@NotNull Animator animation) {
                        Intrinsics.checkParameterIsNotNull(animation, "animation");
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(@NotNull Animator animation) {
                        Intrinsics.checkParameterIsNotNull(animation, "animation");
                        Animation5GViewGroup$mAnimatorListener$2.this.this$0.resetState();
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(@NotNull Animator animation) {
                        Intrinsics.checkParameterIsNotNull(animation, "animation");
                        Animation5GViewGroup$mAnimatorListener$2.this.this$0.resetState();
                    }
                };
            }
        });
        this.mWorkHandler = LazyKt.lazy(new Function0<Handler>() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mWorkHandler$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Handler invoke() {
                return new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
            }
        });
        this.mWorkRunnable = LazyKt.lazy(new Function0<Runnable>() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mWorkRunnable$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Runnable invoke() {
                return new Runnable() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mWorkRunnable$2.1
                    @Override // java.lang.Runnable
                    public final void run() {
                        Animation5GViewGroup$mWorkRunnable$2.this.this$0.initObjAnimation();
                        Animation5GViewGroup$mWorkRunnable$2.this.this$0.initFrameAnimation();
                        Animation5GViewGroup$mWorkRunnable$2.this.this$0.getMUIHandler().removeCallbacksAndMessages(null);
                        Animation5GViewGroup$mWorkRunnable$2.this.this$0.getMUIHandler().sendEmptyMessage(1);
                        Animation5GViewGroup$mWorkRunnable$2.this.this$0.getMUIHandler().sendEmptyMessageDelayed(2, 167L);
                    }
                };
            }
        });
        this.mUIHandler = LazyKt.lazy(new Function0<Animation5GViewGroup$mUIHandler$2.AnonymousClass1>() { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mUIHandler$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            /* JADX WARN: Type inference failed for: r0v0, types: [com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mUIHandler$2$1] */
            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final AnonymousClass1 invoke() {
                return new Handler(Looper.getMainLooper()) { // from class: com.coloros.systemui.statusbar.widget.anim.Animation5GViewGroup$mUIHandler$2.1
                    @Override // android.os.Handler
                    public void handleMessage(@NotNull Message msg) {
                        Intrinsics.checkParameterIsNotNull(msg, "msg");
                        int i2 = msg.what;
                        if (i2 == 1) {
                            Animation5GViewGroup$mUIHandler$2.this.this$0.startObjAnimation();
                        } else {
                            if (i2 != 2) {
                                return;
                            }
                            Animation5GViewGroup$mUIHandler$2.this.this$0.startFrameAnimation();
                        }
                    }
                };
            }
        });
        initViews();
    }

    private final void initViews() {
        this.mBgView = new View(getContext());
        View view = this.mBgView;
        if (view != null) {
            view.setAlpha(0.0f);
        }
        Context context = getContext();
        Intrinsics.checkExpressionValueIsNotNull(context, "context");
        this.mAnimation5GImageView = new Animation5GImageView(context, null, 0, 6, null);
        Animation5GImageView animation5GImageView = this.mAnimation5GImageView;
        if (animation5GImageView != null) {
            animation5GImageView.setScaleType(ImageView.ScaleType.MATRIX);
        }
        Animation5GImageView animation5GImageView2 = this.mAnimation5GImageView;
        if (animation5GImageView2 != null) {
            animation5GImageView2.setVisibility(8);
        }
        this.mTextView = new TextView(getContext());
        TextView textView = this.mTextView;
        if (textView != null) {
            textView.setTextColor(getContext().getColor(R.color.light_mode_icon_color_single_tone));
        }
        TextView textView2 = this.mTextView;
        if (textView2 != null) {
            Context context2 = getContext();
            Intrinsics.checkExpressionValueIsNotNull(context2, "context");
            textView2.setTextSize(0, context2.getResources().getDimensionPixelSize(R.dimen.stat_anim_5g_text_size));
        }
        TextView textView3 = this.mTextView;
        if (textView3 != null) {
            textView3.setAlpha(0.0f);
        }
        TextView textView4 = this.mTextView;
        if (textView4 != null) {
            textView4.setScaleX(0.0f);
        }
        TextView textView5 = this.mTextView;
        if (textView5 != null) {
            textView5.setScaleY(0.0f);
        }
        addView(this.mBgView, new FrameLayout.LayoutParams(-1, -1));
        addView(this.mAnimation5GImageView, new FrameLayout.LayoutParams(-1, -1));
        addView(this.mTextView, new FrameLayout.LayoutParams(-2, -2, 17));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void resetState() {
        View view = this.mBgView;
        if (view != null) {
            view.setAlpha(0.0f);
        }
        View view2 = this.mBgView;
        if (view2 != null) {
            view2.setVisibility(8);
        }
        View view3 = this.mBgView;
        if (view3 != null) {
            view3.setBackground(null);
        }
        TextView textView = this.mTextView;
        if (textView != null) {
            textView.setAlpha(0.0f);
        }
        TextView textView2 = this.mTextView;
        if (textView2 != null) {
            textView2.setScaleX(0.0f);
        }
        TextView textView3 = this.mTextView;
        if (textView3 != null) {
            textView3.setScaleY(0.0f);
        }
        TextView textView4 = this.mTextView;
        if (textView4 != null) {
            textView4.setTranslationY(0.0f);
        }
        TextView textView5 = this.mTextView;
        if (textView5 != null) {
            textView5.setVisibility(8);
        }
        Animation5GImageView animation5GImageView = this.mAnimation5GImageView;
        if (animation5GImageView != null) {
            animation5GImageView.setVisibility(8);
        }
        this.mAnimRunning = false;
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.removeAllListeners();
        }
        this.mObjAnimSet = (AnimatorSet) null;
    }

    @Override // com.coloros.systemui.statusbar.utils.Anim5GController.Callback
    public void startAnimation() {
        if (this.mAnimRunning) {
            return;
        }
        this.mAnimRunning = true;
        getMWorkHandler().removeCallbacks(getMWorkRunnable());
        getMWorkHandler().post(getMWorkRunnable());
    }

    @Override // com.coloros.systemui.statusbar.utils.Anim5GController.Callback
    public void cancelAnimation() {
        if (this.mAnimRunning) {
            AnimatorSet animatorSet = this.mObjAnimSet;
            if (animatorSet != null) {
                animatorSet.cancel();
            }
            Animation5GImageView animation5GImageView = this.mAnimation5GImageView;
            if (animation5GImageView != null) {
                animation5GImageView.cancelAnimation(this.mFrameAnimDrawable);
            }
            this.mFrameAnimDrawable = (ColorAnimationDrawable) null;
            getMWorkHandler().removeCallbacks(getMWorkRunnable());
            getMUIHandler().removeCallbacksAndMessages(null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void initObjAnimation() {
        if (this.mBgView == null || this.mTextView == null) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "5g child view is null");
            return;
        }
        Context context = getContext();
        Intrinsics.checkExpressionValueIsNotNull(context, "context");
        float dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
        View view = this.mBgView;
        if (view == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animBgInAlpha = ObjectAnimator.ofFloat(view, "alpha", 0.0f, 0.8f);
        Intrinsics.checkExpressionValueIsNotNull(animBgInAlpha, "animBgInAlpha");
        animBgInAlpha.setDuration(167L);
        animBgInAlpha.setInterpolator(new PathInterpolator(0.17f, 0.17f, 0.58f, 1.0f));
        View view2 = this.mBgView;
        if (view2 == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animBgOutAlpha = ObjectAnimator.ofFloat(view2, "alpha", 0.8f, 0.0f);
        Intrinsics.checkExpressionValueIsNotNull(animBgOutAlpha, "animBgOutAlpha");
        animBgOutAlpha.setDuration(167L);
        animBgOutAlpha.setInterpolator(new PathInterpolator(0.17f, 0.17f, 0.58f, 1.0f));
        animBgOutAlpha.setStartDelay(2600L);
        TextView textView = this.mTextView;
        if (textView == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animTextInAlpha = ObjectAnimator.ofFloat(textView, "alpha", 0.0f, 1.0f);
        Intrinsics.checkExpressionValueIsNotNull(animTextInAlpha, "animTextInAlpha");
        animTextInAlpha.setDuration(167L);
        animTextInAlpha.setInterpolator(new PathInterpolator(0.17f, 0.17f, 0.24f, 1.0f));
        animTextInAlpha.setStartDelay(1267L);
        TextView textView2 = this.mTextView;
        if (textView2 == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animTextInScaleX = ObjectAnimator.ofFloat(textView2, "scaleX", 0.0f, 1.0f);
        Intrinsics.checkExpressionValueIsNotNull(animTextInScaleX, "animTextInScaleX");
        animTextInScaleX.setDuration(167L);
        animTextInScaleX.setInterpolator(new PathInterpolator(0.17f, 0.12f, 0.24f, 1.0f));
        animTextInScaleX.setStartDelay(1267L);
        TextView textView3 = this.mTextView;
        if (textView3 == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animTextInScaleY = ObjectAnimator.ofFloat(textView3, "scaleY", 0.0f, 1.0f);
        Intrinsics.checkExpressionValueIsNotNull(animTextInScaleY, "animTextInScaleY");
        animTextInScaleY.setDuration(167L);
        animTextInScaleY.setInterpolator(new PathInterpolator(0.17f, 0.12f, 0.24f, 1.0f));
        animTextInScaleY.setStartDelay(1267L);
        TextView textView4 = this.mTextView;
        if (textView4 == null) {
            Intrinsics.throwNpe();
        }
        ObjectAnimator animTextOutTranslationY = ObjectAnimator.ofFloat(textView4, "translationY", 0.0f, -dimensionPixelSize);
        Intrinsics.checkExpressionValueIsNotNull(animTextOutTranslationY, "animTextOutTranslationY");
        animTextOutTranslationY.setDuration(167L);
        animTextOutTranslationY.setInterpolator(new PathInterpolator(0.52f, 0.0f, 0.58f, 1.0f));
        animTextOutTranslationY.setStartDelay(2600L);
        this.mObjAnimSet = new AnimatorSet();
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.playTogether(animBgInAlpha, animTextInAlpha, animTextInScaleX, animTextInScaleY, animBgOutAlpha, animTextOutTranslationY);
        }
        AnimatorSet animatorSet2 = this.mObjAnimSet;
        if (animatorSet2 != null) {
            animatorSet2.addListener(getMAnimatorListener());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void initFrameAnimation() {
        Context mContext = this.mContext;
        Intrinsics.checkExpressionValueIsNotNull(mContext, "mContext");
        String string = mContext.getResources().getString(R.string.stat_5g_anim_name);
        Context mContext2 = this.mContext;
        Intrinsics.checkExpressionValueIsNotNull(mContext2, "mContext");
        int integer = mContext2.getResources().getInteger(R.integer.stat_5g_anim_frames);
        Context mContext3 = this.mContext;
        Intrinsics.checkExpressionValueIsNotNull(mContext3, "mContext");
        this.mFrameAnimDrawable = new ColorAnimationDrawable(this.mContext, new ColorAnimationDrawable.Options(string, integer, mContext3.getResources().getInteger(R.integer.stat_5g_anim_rate), true));
        ColorAnimationDrawable colorAnimationDrawable = this.mFrameAnimDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.setOneShot(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startObjAnimation() {
        TextView textView = this.mTextView;
        if (textView != null) {
            Context context = getContext();
            Intrinsics.checkExpressionValueIsNotNull(context, "context");
            textView.setText(context.getResources().getString(R.string.stat_anim_5g));
        }
        View view = this.mBgView;
        if (view != null) {
            view.setVisibility(0);
        }
        View view2 = this.mBgView;
        if (view2 != null) {
            view2.setBackgroundResource(R.drawable.stat_anim_5g_bg);
        }
        TextView textView2 = this.mTextView;
        if (textView2 != null) {
            textView2.setVisibility(0);
        }
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startFrameAnimation() {
        Animation5GImageView animation5GImageView = this.mAnimation5GImageView;
        if (animation5GImageView != null) {
            animation5GImageView.startAnimation(this.mFrameAnimDrawable);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Anim5GController.INSTANCE.getInstance().initController();
        Anim5GController.INSTANCE.getInstance().addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Anim5GController.INSTANCE.getInstance().removeCallback(this);
        cancelAnimation();
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (getVisibility() != i) {
            super.setVisibility(i);
        }
    }
}
