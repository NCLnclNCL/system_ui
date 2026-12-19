package com.coloros.systemui.statusbar.phone;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.WindowConfiguration;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.core.app.NotificationCompat;
import com.android.keyguard.AlphaOptimizedLinearLayout;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.PhoneStatusBarView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.ScreenUtils;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import com.coloros.systemui.statusbar.utils.Anim5GController;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import com.coloros.systemui.statusbar.widget.CircleBatteryView;
import java.util.HashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: PhoneStatusBarViewEx.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000m\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0017\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0003*\u0001\f\u0018\u0000 W2\u00020\u00012\u00020\u00022\u00020\u0003:\u0001WB\u0015\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010=\u001a\u00020>H\u0016J\b\u0010?\u001a\u00020>H\u0002J\b\u0010@\u001a\u00020\nH\u0016J\b\u0010A\u001a\u00020\nH\u0002J\b\u0010B\u001a\u00020>H\u0014J\b\u0010C\u001a\u00020>H\u0016J\u0010\u0010D\u001a\u00020>2\u0006\u0010E\u001a\u00020FH\u0014J\b\u0010G\u001a\u00020>H\u0014J\u0010\u0010H\u001a\u00020\n2\u0006\u0010I\u001a\u00020JH\u0016J\b\u0010K\u001a\u00020>H\u0002J\b\u0010L\u001a\u00020>H\u0016J\b\u0010M\u001a\u00020>H\u0002J\u0010\u0010N\u001a\u00020>2\u0006\u0010O\u001a\u00020\u000fH\u0016J\u0010\u0010P\u001a\u00020>2\u0006\u0010O\u001a\u00020\u000fH\u0002J\b\u0010Q\u001a\u00020>H\u0002J\b\u0010R\u001a\u00020>H\u0002J\u0018\u0010S\u001a\u00020>2\u0006\u0010T\u001a\u00020U2\u0006\u0010O\u001a\u00020\u000fH\u0016J\b\u0010V\u001a\u00020>H\u0002R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\rR\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u0011\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0014\u0010\u0015\u001a\u0004\b\u0012\u0010\u0013R\u001b\u0010\u0016\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0018\u0010\u0015\u001a\u0004\b\u0017\u0010\u0013R\u001b\u0010\u0019\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u001b\u0010\u0015\u001a\u0004\b\u001a\u0010\u0013R\u001b\u0010\u001c\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u001e\u0010\u0015\u001a\u0004\b\u001d\u0010\u0013R\u000e\u0010\u001f\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u0004\u0018\u00010'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010*\u001a\u00020\u000f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b,\u0010\u0015\u001a\u0004\b+\u0010\u0013R\u001b\u0010-\u001a\u00020.8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b1\u0010\u0015\u001a\u0004\b/\u00100R\u001b\u00102\u001a\u0002038BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b6\u0010\u0015\u001a\u0004\b4\u00105R\u001b\u00107\u001a\u00020.8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b9\u0010\u0015\u001a\u0004\b8\u00100R\u001b\u0010:\u001a\u0002038BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b<\u0010\u0015\u001a\u0004\b;\u00105¨\u0006X"}, d2 = {"Lcom/coloros/systemui/statusbar/phone/PhoneStatusBarViewEx;", "Lcom/android/systemui/statusbar/phone/PhoneStatusBarView;", "Lcom/coloros/systemui/statusbar/utils/Anim5GController$Callback;", "Lcom/coloros/systemui/statusbar/widget/CircleBatteryView$BatteryChangeListener;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "mAnimRunning", "", "mAnimatorListener", "com/coloros/systemui/statusbar/phone/PhoneStatusBarViewEx$mAnimatorListener$1", "Lcom/coloros/systemui/statusbar/phone/PhoneStatusBarViewEx$mAnimatorListener$1;", "mBaseScreenHeight", "", "mBaseScreenWidth", "mHoleHeight", "getMHoleHeight", "()I", "mHoleHeight$delegate", "Lkotlin/Lazy;", "mHoleLeft", "getMHoleLeft", "mHoleLeft$delegate", "mHoleRight", "getMHoleRight", "mHoleRight$delegate", "mHoleTop", "getMHoleTop", "mHoleTop$delegate", "mLastBaseScreenWidth", "mLastDirection", "mLastOrientation", "mLastRotation", "mLayoutParamsLeftMargin", "mLayoutParamsRightMargin", "mLeftMargin", "mObjAnimSet", "Landroid/animation/AnimatorSet;", "mPhysicScreenWidth", "mRightMargin", "mStatusBarHeight", "getMStatusBarHeight", "mStatusBarHeight$delegate", "mUIHandler", "Landroid/os/Handler;", "getMUIHandler", "()Landroid/os/Handler;", "mUIHandler$delegate", "mUIRunnable", "Ljava/lang/Runnable;", "getMUIRunnable", "()Ljava/lang/Runnable;", "mUIRunnable$delegate", "mWorkHandler", "getMWorkHandler", "mWorkHandler$delegate", "mWorkRunnable", "getMWorkRunnable", "mWorkRunnable$delegate", "cancelAnimation", "", "initObjAnimation", "isColorOS", "isRtl", "onAttachedToWindow", "onBatteryVisibilityChanged", "onConfigurationChanged", "newConfig", "Landroid/content/res/Configuration;", "onDetachedFromWindow", "onTouchEvent", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "resetState", "startAnimation", "startObjAnimation", "updateContentsPadding", "orientation", "updateHolePadding", "updateLandscapePadding", "updatePortraitPadding", "updateSafeInsets", "layoutParams", "Landroid/widget/FrameLayout$LayoutParams;", "updateViewParams", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class PhoneStatusBarViewEx extends PhoneStatusBarView implements Anim5GController.Callback, CircleBatteryView.BatteryChangeListener {
    static final /* synthetic */ KProperty[] $$delegatedProperties = {Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mStatusBarHeight", "getMStatusBarHeight()I")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mHoleHeight", "getMHoleHeight()I")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mHoleRight", "getMHoleRight()I")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mHoleLeft", "getMHoleLeft()I")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mHoleTop", "getMHoleTop()I")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mWorkHandler", "getMWorkHandler()Landroid/os/Handler;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mUIHandler", "getMUIHandler()Landroid/os/Handler;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mWorkRunnable", "getMWorkRunnable()Ljava/lang/Runnable;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PhoneStatusBarViewEx.class), "mUIRunnable", "getMUIRunnable()Ljava/lang/Runnable;"))};
    private static final String TAG = "PhoneStatusBarViewEx";
    private HashMap _$_findViewCache;
    private boolean mAnimRunning;
    private final PhoneStatusBarViewEx$mAnimatorListener$1 mAnimatorListener;
    private int mBaseScreenHeight;
    private int mBaseScreenWidth;

    /* JADX INFO: renamed from: mHoleHeight$delegate, reason: from kotlin metadata */
    private final Lazy mHoleHeight;

    /* JADX INFO: renamed from: mHoleLeft$delegate, reason: from kotlin metadata */
    private final Lazy mHoleLeft;

    /* JADX INFO: renamed from: mHoleRight$delegate, reason: from kotlin metadata */
    private final Lazy mHoleRight;

    /* JADX INFO: renamed from: mHoleTop$delegate, reason: from kotlin metadata */
    private final Lazy mHoleTop;
    private int mLastBaseScreenWidth;
    private int mLastDirection;
    private int mLastOrientation;
    private int mLastRotation;
    private int mLayoutParamsLeftMargin;
    private int mLayoutParamsRightMargin;
    private int mLeftMargin;
    private AnimatorSet mObjAnimSet;
    private int mPhysicScreenWidth;
    private int mRightMargin;

    /* JADX INFO: renamed from: mStatusBarHeight$delegate, reason: from kotlin metadata */
    private final Lazy mStatusBarHeight;

    /* JADX INFO: renamed from: mUIHandler$delegate, reason: from kotlin metadata */
    private final Lazy mUIHandler;

    /* JADX INFO: renamed from: mUIRunnable$delegate, reason: from kotlin metadata */
    private final Lazy mUIRunnable;

    /* JADX INFO: renamed from: mWorkHandler$delegate, reason: from kotlin metadata */
    private final Lazy mWorkHandler;

    /* JADX INFO: renamed from: mWorkRunnable$delegate, reason: from kotlin metadata */
    private final Lazy mWorkRunnable;

    private final int getMHoleHeight() {
        Lazy lazy = this.mHoleHeight;
        KProperty kProperty = $$delegatedProperties[1];
        return ((Number) lazy.getValue()).intValue();
    }

    private final int getMHoleLeft() {
        Lazy lazy = this.mHoleLeft;
        KProperty kProperty = $$delegatedProperties[3];
        return ((Number) lazy.getValue()).intValue();
    }

    private final int getMHoleRight() {
        Lazy lazy = this.mHoleRight;
        KProperty kProperty = $$delegatedProperties[2];
        return ((Number) lazy.getValue()).intValue();
    }

    private final int getMHoleTop() {
        Lazy lazy = this.mHoleTop;
        KProperty kProperty = $$delegatedProperties[4];
        return ((Number) lazy.getValue()).intValue();
    }

    private final int getMStatusBarHeight() {
        Lazy lazy = this.mStatusBarHeight;
        KProperty kProperty = $$delegatedProperties[0];
        return ((Number) lazy.getValue()).intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Handler getMUIHandler() {
        Lazy lazy = this.mUIHandler;
        KProperty kProperty = $$delegatedProperties[6];
        return (Handler) lazy.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getMUIRunnable() {
        Lazy lazy = this.mUIRunnable;
        KProperty kProperty = $$delegatedProperties[8];
        return (Runnable) lazy.getValue();
    }

    private final Handler getMWorkHandler() {
        Lazy lazy = this.mWorkHandler;
        KProperty kProperty = $$delegatedProperties[5];
        return (Handler) lazy.getValue();
    }

    private final Runnable getMWorkRunnable() {
        Lazy lazy = this.mWorkRunnable;
        KProperty kProperty = $$delegatedProperties[7];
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

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarViewEx
    public boolean isColorOS() {
        return true;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r2v30, types: [com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mAnimatorListener$1] */
    public PhoneStatusBarViewEx(@NotNull Context context, @NotNull AttributeSet attrs) {
        super(context, attrs);
        Intrinsics.checkParameterIsNotNull(context, "context");
        Intrinsics.checkParameterIsNotNull(attrs, "attrs");
        this.mStatusBarHeight = LazyKt.lazy(new Function0<Integer>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mStatusBarHeight$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Integer invoke() {
                return Integer.valueOf(invoke2());
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2() {
                return ScreenUtils.getStatusBarHeight(this.this$0.mContext);
            }
        });
        this.mHoleHeight = LazyKt.lazy(new Function0<Integer>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mHoleHeight$2
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Integer invoke() {
                return Integer.valueOf(invoke2());
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2() {
                return StatusBarUtils.getScreenHoleHeight();
            }
        });
        this.mHoleRight = LazyKt.lazy(new Function0<Integer>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mHoleRight$2
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Integer invoke() {
                return Integer.valueOf(invoke2());
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2() {
                return StatusBarUtils.getScreenHoleRight();
            }
        });
        this.mHoleLeft = LazyKt.lazy(new Function0<Integer>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mHoleLeft$2
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Integer invoke() {
                return Integer.valueOf(invoke2());
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2() {
                return StatusBarUtils.getScreenHoleLeft();
            }
        });
        this.mHoleTop = LazyKt.lazy(new Function0<Integer>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mHoleTop$2
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Integer invoke() {
                return Integer.valueOf(invoke2());
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2() {
                return StatusBarUtils.getScreenHoleTop();
            }
        });
        Object component = ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class);
        Intrinsics.checkExpressionValueIsNotNull(component, "ColorOSSystemUiManager.g…enSizeHelper::class.java)");
        this.mPhysicScreenWidth = ((ScreenSizeHelper) component).getStableDisplayWidthSize();
        Object component2 = ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class);
        Intrinsics.checkExpressionValueIsNotNull(component2, "ColorOSSystemUiManager.g…enSizeHelper::class.java)");
        this.mBaseScreenWidth = ((ScreenSizeHelper) component2).getBaseDisplayWidthSize();
        Object component3 = ColorOSSystemUiManager.getInstance().getComponent(ScreenSizeHelper.class);
        Intrinsics.checkExpressionValueIsNotNull(component3, "ColorOSSystemUiManager.g…enSizeHelper::class.java)");
        this.mBaseScreenHeight = ((ScreenSizeHelper) component3).getBaseDisplayHeightSize();
        this.mLastDirection = -1;
        this.mLastOrientation = 1;
        this.mAnimatorListener = new Animator.AnimatorListener() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mAnimatorListener$1
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(@NotNull Animator animator) {
                Intrinsics.checkParameterIsNotNull(animator, "animator");
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(@NotNull Animator animator) {
                Intrinsics.checkParameterIsNotNull(animator, "animator");
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(@NotNull Animator animator) {
                Intrinsics.checkParameterIsNotNull(animator, "animator");
                this.this$0.resetState();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(@NotNull Animator animator) {
                Intrinsics.checkParameterIsNotNull(animator, "animator");
                this.this$0.resetState();
            }
        };
        this.mWorkHandler = LazyKt.lazy(new Function0<Handler>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mWorkHandler$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Handler invoke() {
                return new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
            }
        });
        this.mUIHandler = LazyKt.lazy(new Function0<Handler>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mUIHandler$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Handler invoke() {
                return new Handler(Looper.getMainLooper());
            }
        });
        this.mWorkRunnable = LazyKt.lazy(new Function0<Runnable>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mWorkRunnable$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Runnable invoke() {
                return new Runnable() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mWorkRunnable$2.1
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhoneStatusBarViewEx$mWorkRunnable$2.this.this$0.initObjAnimation();
                        PhoneStatusBarViewEx$mWorkRunnable$2.this.this$0.getMUIHandler().removeCallbacks(PhoneStatusBarViewEx$mWorkRunnable$2.this.this$0.getMUIRunnable());
                        PhoneStatusBarViewEx$mWorkRunnable$2.this.this$0.getMUIHandler().post(PhoneStatusBarViewEx$mWorkRunnable$2.this.this$0.getMUIRunnable());
                    }
                };
            }
        });
        this.mUIRunnable = LazyKt.lazy(new Function0<Runnable>() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mUIRunnable$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final Runnable invoke() {
                return new Runnable() { // from class: com.coloros.systemui.statusbar.phone.PhoneStatusBarViewEx$mUIRunnable$2.1
                    @Override // java.lang.Runnable
                    public final void run() {
                        PhoneStatusBarViewEx$mUIRunnable$2.this.this$0.startObjAnimation();
                    }
                };
            }
        });
    }

    @Override // com.android.systemui.statusbar.phone.PhoneStatusBarView, com.android.systemui.statusbar.phone.PanelBar, android.view.View
    public boolean onTouchEvent(@NotNull MotionEvent event) {
        Intrinsics.checkParameterIsNotNull(event, "event");
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onTouchEvent: action = " + event.getAction());
        StatusBar mBar = this.mBar;
        Intrinsics.checkExpressionValueIsNotNull(mBar, "mBar");
        if (mBar.isKeyguardShowing()) {
            Object helper = NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class);
            Intrinsics.checkExpressionValueIsNotNull(helper, "NotificationCenterManage…elPullHelper::class.java)");
            if (((PanelPullHelper) helper).getDisablePullStatusBarOnShade()) {
                return false;
            }
        }
        return ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).onTouchEvent(event, this.mContext) || super.onTouchEvent(event);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarViewEx
    public void updateContentsPadding(int orientation) {
        if (orientation == 1) {
            updatePortraitPadding();
        } else {
            updateLandscapePadding();
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.CircleBatteryView.BatteryChangeListener
    public void onBatteryVisibilityChanged() {
        Context mContext = this.mContext;
        Intrinsics.checkExpressionValueIsNotNull(mContext, "mContext");
        Resources resources = mContext.getResources();
        Intrinsics.checkExpressionValueIsNotNull(resources, "mContext.resources");
        int i = resources.getConfiguration().orientation;
        if (i != 1) {
            return;
        }
        updateHolePadding(i);
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onBatteryVisibilityChanged: mLeftMargin = " + this.mLeftMargin + ",mRightMargin" + this.mRightMargin);
        updatePortraitPadding();
    }

    private final void updateHolePadding(int orientation) {
        int circleBatteryRight;
        int dimensionPixelSize;
        int dimensionPixelSize2;
        if (orientation != 1) {
            return;
        }
        Object component = ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class);
        Intrinsics.checkExpressionValueIsNotNull(component, "ColorOSSystemUiManager.g…ryController::class.java)");
        boolean zIsLeftHole = ((CirCleBatteryController) component).isLeftHole();
        if (zIsLeftHole) {
            Object component2 = ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class);
            Intrinsics.checkExpressionValueIsNotNull(component2, "ColorOSSystemUiManager.g…ryController::class.java)");
            circleBatteryRight = ((CirCleBatteryController) component2).getCircleBatteryRight();
            if (circleBatteryRight > getMHoleRight()) {
                dimensionPixelSize2 = getResources().getDimensionPixelSize(R.dimen.circle_power_view_margin) + circleBatteryRight;
            } else {
                dimensionPixelSize2 = this.mLayoutParamsLeftMargin;
            }
            this.mLeftMargin = dimensionPixelSize2;
        } else {
            Object component3 = ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class);
            Intrinsics.checkExpressionValueIsNotNull(component3, "ColorOSSystemUiManager.g…ryController::class.java)");
            int circleBatteryLeft = ((CirCleBatteryController) component3).getCircleBatteryLeft();
            Context mContext = this.mContext;
            Intrinsics.checkExpressionValueIsNotNull(mContext, "mContext");
            Resources resources = mContext.getResources();
            Intrinsics.checkExpressionValueIsNotNull(resources, "mContext.resources");
            circleBatteryRight = resources.getDisplayMetrics().widthPixels - circleBatteryLeft;
            if (circleBatteryRight > getMHoleLeft()) {
                dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.circle_power_view_margin) + circleBatteryRight;
            } else {
                dimensionPixelSize = this.mLayoutParamsLeftMargin;
            }
            this.mRightMargin = dimensionPixelSize;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateHolePadding :isLeftHole = " + zIsLeftHole + ",padding =" + circleBatteryRight + ",mRightMargin = " + this.mRightMargin + ",mLeftMargin = " + this.mLeftMargin);
    }

    @Override // com.coloros.systemui.statusbar.phone.IPhoneStatusBarViewEx
    public void updateSafeInsets(@NotNull FrameLayout.LayoutParams layoutParams, int orientation) {
        Intrinsics.checkParameterIsNotNull(layoutParams, "layoutParams");
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateSafeInsets(), leftMargin = " + layoutParams.leftMargin + ", rightMargin = " + layoutParams.rightMargin);
        this.mLeftMargin = layoutParams.leftMargin;
        this.mRightMargin = layoutParams.rightMargin;
        this.mLayoutParamsLeftMargin = this.mLeftMargin;
        this.mLayoutParamsRightMargin = this.mRightMargin;
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            updateHolePadding(orientation);
        }
        if (this.mLeftMargin > 0) {
            layoutParams.leftMargin = 0;
        }
        if (this.mRightMargin > 0) {
            layoutParams.rightMargin = 0;
        }
        if (orientation == 1) {
            updatePortraitPadding();
        }
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0068  */
    @Override // com.android.systemui.statusbar.phone.PhoneStatusBarView, android.view.View
    protected void onConfigurationChanged(@NotNull Configuration newConfig) {
        Intrinsics.checkParameterIsNotNull(newConfig, "newConfig");
        if (this.mLastOrientation == newConfig.orientation) {
            if (newConfig.orientation == 1) {
                WindowConfiguration windowConfiguration = newConfig.windowConfiguration;
                Intrinsics.checkExpressionValueIsNotNull(windowConfiguration, "newConfig.windowConfiguration");
                this.mBaseScreenWidth = windowConfiguration.getBounds().right;
                WindowConfiguration windowConfiguration2 = newConfig.windowConfiguration;
                Intrinsics.checkExpressionValueIsNotNull(windowConfiguration2, "newConfig.windowConfiguration");
                this.mBaseScreenHeight = windowConfiguration2.getBounds().bottom;
            } else {
                WindowConfiguration windowConfiguration3 = newConfig.windowConfiguration;
                Intrinsics.checkExpressionValueIsNotNull(windowConfiguration3, "newConfig.windowConfiguration");
                this.mBaseScreenHeight = windowConfiguration3.getBounds().right;
                WindowConfiguration windowConfiguration4 = newConfig.windowConfiguration;
                Intrinsics.checkExpressionValueIsNotNull(windowConfiguration4, "newConfig.windowConfiguration");
                this.mBaseScreenWidth = windowConfiguration4.getBounds().bottom;
            }
        }
        this.mLastOrientation = newConfig.orientation;
        if (updateOrientationAndCutout(newConfig.orientation) || newConfig.getLayoutDirection() != this.mLastDirection) {
            this.mLastDirection = newConfig.getLayoutDirection();
            WindowConfiguration windowConfiguration5 = newConfig.windowConfiguration;
            Intrinsics.checkExpressionValueIsNotNull(windowConfiguration5, "newConfig.windowConfiguration");
            this.mLastRotation = windowConfiguration5.getRotation();
            updateLayoutForCutout();
            updateContentsPadding(newConfig.orientation);
            requestLayout();
        } else {
            WindowConfiguration windowConfiguration6 = newConfig.windowConfiguration;
            Intrinsics.checkExpressionValueIsNotNull(windowConfiguration6, "newConfig.windowConfiguration");
            if (windowConfiguration6.getRotation() != this.mLastRotation) {
                this.mLastDirection = newConfig.getLayoutDirection();
                WindowConfiguration windowConfiguration7 = newConfig.windowConfiguration;
                Intrinsics.checkExpressionValueIsNotNull(windowConfiguration7, "newConfig.windowConfiguration");
                this.mLastRotation = windowConfiguration7.getRotation();
                updateLayoutForCutout();
                updateContentsPadding(newConfig.orientation);
                requestLayout();
            }
        }
        updateViewParams();
    }

    private final void updateViewParams() {
        if (getMHoleHeight() > 0) {
            int i = this.mLastBaseScreenWidth;
            int i2 = this.mBaseScreenWidth;
            if (i == i2) {
                return;
            }
            this.mLastBaseScreenWidth = i2;
            LinearLayout status_bar_contents = (LinearLayout) _$_findCachedViewById(R.id.status_bar_contents);
            Intrinsics.checkExpressionValueIsNotNull(status_bar_contents, "status_bar_contents");
            ViewGroup.LayoutParams layoutParams = status_bar_contents.getLayoutParams();
            if (layoutParams == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.widget.FrameLayout.LayoutParams");
            }
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
            if (this.mPhysicScreenWidth != this.mBaseScreenWidth) {
                layoutParams2.height = (getMHoleHeight() * this.mBaseScreenWidth) / this.mPhysicScreenWidth;
                layoutParams2.topMargin = (getMHoleTop() * this.mBaseScreenWidth) / this.mPhysicScreenWidth;
            } else {
                layoutParams2.height = getMHoleHeight();
                layoutParams2.topMargin = getMHoleTop();
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateViewParams :currentScreenWidth = " + this.mBaseScreenWidth + ",physicScreenWidth = " + this.mPhysicScreenWidth + ",height = " + layoutParams2.height + ",topMargin = " + layoutParams2.topMargin);
            layoutParams2.gravity = 48;
        }
    }

    private final void updatePortraitPadding() {
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.stat_padding_start);
        int dimensionPixelSize2 = getResources().getDimensionPixelSize(R.dimen.stat_padding_end);
        Resources resources = getResources();
        Intrinsics.checkExpressionValueIsNotNull(resources, "resources");
        WindowConfiguration windowConfiguration = resources.getConfiguration().windowConfiguration;
        Intrinsics.checkExpressionValueIsNotNull(windowConfiguration, "resources.configuration.windowConfiguration");
        if (windowConfiguration.getRotation() == 2) {
            ((LinearLayout) _$_findCachedViewById(R.id.status_bar_contents)).setPadding(dimensionPixelSize, 0, dimensionPixelSize2, 0);
        } else {
            LinearLayout linearLayout = (LinearLayout) _$_findCachedViewById(R.id.status_bar_contents);
            if (linearLayout != null) {
                int i = this.mLeftMargin;
                if (i <= 0) {
                    i = dimensionPixelSize;
                }
                int i2 = this.mRightMargin;
                if (i2 > 0) {
                    dimensionPixelSize2 = i2;
                }
                linearLayout.setPadding(i, 0, dimensionPixelSize2, 0);
            }
        }
        if (getMHoleHeight() > 0) {
            AlphaOptimizedLinearLayout system_icon_area = (AlphaOptimizedLinearLayout) _$_findCachedViewById(R.id.system_icon_area);
            Intrinsics.checkExpressionValueIsNotNull(system_icon_area, "system_icon_area");
            ViewGroup.LayoutParams layoutParams = system_icon_area.getLayoutParams();
            if (layoutParams == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            }
            ((LinearLayout.LayoutParams) layoutParams).width = (this.mBaseScreenWidth / 2) - dimensionPixelSize;
        }
    }

    private final boolean isRtl() {
        Resources resources = getResources();
        Intrinsics.checkExpressionValueIsNotNull(resources, "resources");
        Configuration configuration = resources.getConfiguration();
        Intrinsics.checkExpressionValueIsNotNull(configuration, "resources.configuration");
        return configuration.getLayoutDirection() == 1;
    }

    private final void updateLandscapePadding() {
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.stat_padding_end);
        int mStatusBarHeight = getMStatusBarHeight() + dimensionPixelSize;
        Resources resources = getResources();
        Intrinsics.checkExpressionValueIsNotNull(resources, "resources");
        WindowConfiguration windowConfiguration = resources.getConfiguration().windowConfiguration;
        Intrinsics.checkExpressionValueIsNotNull(windowConfiguration, "resources.configuration.windowConfiguration");
        int rotation = windowConfiguration.getRotation();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateLandscapePadding rotation= " + rotation + ", isRtl = " + isRtl());
        if (rotation == 1) {
            LinearLayout linearLayout = (LinearLayout) _$_findCachedViewById(R.id.status_bar_contents);
            if (linearLayout != null) {
                if (!FeatureOption.isEarScreen()) {
                    mStatusBarHeight = dimensionPixelSize;
                }
                linearLayout.setPadding(mStatusBarHeight, 0, dimensionPixelSize, 0);
            }
        } else {
            LinearLayout linearLayout2 = (LinearLayout) _$_findCachedViewById(R.id.status_bar_contents);
            if (linearLayout2 != null) {
                if (!FeatureOption.isEarScreen()) {
                    mStatusBarHeight = dimensionPixelSize;
                }
                linearLayout2.setPadding(dimensionPixelSize, 0, mStatusBarHeight, 0);
            }
        }
        if (getMHoleHeight() > 0) {
            AlphaOptimizedLinearLayout system_icon_area = (AlphaOptimizedLinearLayout) _$_findCachedViewById(R.id.system_icon_area);
            Intrinsics.checkExpressionValueIsNotNull(system_icon_area, "system_icon_area");
            ViewGroup.LayoutParams layoutParams = system_icon_area.getLayoutParams();
            if (layoutParams == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            }
            ((LinearLayout.LayoutParams) layoutParams).width = (this.mBaseScreenHeight / 2) - dimensionPixelSize;
        }
    }

    @Override // com.android.systemui.statusbar.phone.PhoneStatusBarView, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Anim5GController.INSTANCE.getInstance().initController();
        Anim5GController.INSTANCE.getInstance().addCallback(this);
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setBatteryChangeListener(this);
        }
        updateViewParams();
    }

    @Override // com.android.systemui.statusbar.phone.PhoneStatusBarView, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Anim5GController.INSTANCE.getInstance().removeCallback(this);
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).removeBatterChangeListener(this);
        }
        cancelAnimation();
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
            getMWorkHandler().removeCallbacks(getMWorkRunnable());
            getMUIHandler().removeCallbacks(getMUIRunnable());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startObjAnimation() {
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void initObjAnimation() {
        this.mObjAnimSet = new AnimatorSet();
        ObjectAnimator animOutAlpha = ObjectAnimator.ofFloat(this, "alpha", 1.0f, 0.0f);
        Intrinsics.checkExpressionValueIsNotNull(animOutAlpha, "animOutAlpha");
        animOutAlpha.setDuration(83L);
        animOutAlpha.setInterpolator(new PathInterpolator(0.17f, 0.17f, 0.58f, 1.0f));
        ObjectAnimator animInAlpha = ObjectAnimator.ofFloat(this, "alpha", 0.0f, 1.0f);
        Intrinsics.checkExpressionValueIsNotNull(animInAlpha, "animInAlpha");
        animInAlpha.setDuration(83L);
        animInAlpha.setInterpolator(new PathInterpolator(0.17f, 0.17f, 0.58f, 1.0f));
        animInAlpha.setStartDelay(2850L);
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.playTogether(animOutAlpha, animInAlpha);
        }
        AnimatorSet animatorSet2 = this.mObjAnimSet;
        if (animatorSet2 != null) {
            animatorSet2.addListener(this.mAnimatorListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void resetState() {
        setAlpha(1.0f);
        this.mAnimRunning = false;
        AnimatorSet animatorSet = this.mObjAnimSet;
        if (animatorSet != null) {
            animatorSet.removeAllListeners();
        }
        this.mObjAnimSet = (AnimatorSet) null;
    }
}
