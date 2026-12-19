package com.coloros.systemui.common.helper;

import android.content.res.Configuration;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.color.compat.content.res.ConfigurationNative;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: ColorConfigurationHelper.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u0000 \u00152\u00020\u0001:\u0003\u0015\u0016\u0017B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\nJ\u0010\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u0012\u0010\u0013\u001a\u00020\u000e2\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\u000e\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\nR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/coloros/systemui/common/helper/ColorConfigurationHelper;", "Lcom/android/systemui/statusbar/policy/ConfigurationController$ConfigurationListener;", "()V", "mDensity", "", "mFontScale", "", "mLastFlipFont", "mListener", "Ljava/util/ArrayList;", "Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$OnConfigChangeListener;", "mResult", "Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$ConfigChangeResult;", "addListener", "", "listener", "notifyListener", "newConfig", "Landroid/content/res/Configuration;", "onConfigChanged", "removeListener", "Companion", "ConfigChangeResult", "OnConfigChangeListener", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class ColorConfigurationHelper implements ConfigurationController.ConfigurationListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @NotNull
    private static final Lazy instance$delegate = LazyKt.lazy(LazyThreadSafetyMode.SYNCHRONIZED, (Function0) new Function0<ColorConfigurationHelper>() { // from class: com.coloros.systemui.common.helper.ColorConfigurationHelper$Companion$instance$2
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        @NotNull
        public final ColorConfigurationHelper invoke() {
            return new ColorConfigurationHelper(null);
        }
    });
    private int mDensity;
    private float mFontScale;
    private int mLastFlipFont;
    private final ArrayList<OnConfigChangeListener> mListener;
    private final ConfigChangeResult mResult;

    /* JADX INFO: compiled from: ColorConfigurationHelper.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&¨\u0006\b"}, d2 = {"Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$OnConfigChangeListener;", "", "onConfigChanged", "", "newConfig", "Landroid/content/res/Configuration;", "result", "Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$ConfigChangeResult;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public interface OnConfigChangeListener {
        void onConfigChanged(@NotNull Configuration newConfig, @NotNull ConfigChangeResult result);
    }

    private ColorConfigurationHelper() {
        this.mListener = new ArrayList<>();
        this.mResult = new ConfigChangeResult();
        ConfigurationController configurationController = (ConfigurationController) Dependency.get(ConfigurationController.class);
        if (configurationController != null) {
            configurationController.addCallback(this);
        }
    }

    public /* synthetic */ ColorConfigurationHelper(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    public final void addListener(@NotNull OnConfigChangeListener listener) {
        Intrinsics.checkParameterIsNotNull(listener, "listener");
        this.mListener.add(listener);
    }

    public final void removeListener(@NotNull OnConfigChangeListener listener) {
        Intrinsics.checkParameterIsNotNull(listener, "listener");
        this.mListener.remove(listener);
    }

    private final void notifyListener(Configuration newConfig) {
        Iterator<OnConfigChangeListener> it = this.mListener.iterator();
        while (it.hasNext()) {
            it.next().onConfigChanged(newConfig, this.mResult);
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(@Nullable Configuration newConfig) {
        if (newConfig != null) {
            int flipFont = ConfigurationNative.getFlipFont(newConfig);
            if (flipFont != this.mLastFlipFont) {
                this.mLastFlipFont = flipFont;
                this.mResult.setFlipFontChanged(true);
            } else {
                this.mResult.setFlipFontChanged(false);
            }
            if (newConfig.densityDpi != this.mDensity) {
                this.mDensity = newConfig.densityDpi;
                this.mResult.setDensityChanged(true);
            } else {
                this.mResult.setDensityChanged(false);
            }
            if (newConfig.fontScale != this.mFontScale) {
                this.mFontScale = newConfig.fontScale;
                this.mResult.setFontScaleChanged(true);
            } else {
                this.mResult.setFontScaleChanged(false);
            }
            notifyListener(newConfig);
        }
    }

    /* JADX INFO: compiled from: ColorConfigurationHelper.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\b\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0003\u0010\u0005\"\u0004\b\u0006\u0010\u0007R\u001a\u0010\b\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\u0005\"\u0004\b\t\u0010\u0007R\u001a\u0010\n\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u0005\"\u0004\b\u000b\u0010\u0007¨\u0006\f"}, d2 = {"Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$ConfigChangeResult;", "", "()V", "isDensityChanged", "", "()Z", "setDensityChanged", "(Z)V", "isFlipFontChanged", "setFlipFontChanged", "isFontScaleChanged", "setFontScaleChanged", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class ConfigChangeResult {
        private boolean isDensityChanged;
        private boolean isFlipFontChanged;
        private boolean isFontScaleChanged;

        /* JADX INFO: renamed from: isFlipFontChanged, reason: from getter */
        public final boolean getIsFlipFontChanged() {
            return this.isFlipFontChanged;
        }

        public final void setFlipFontChanged(boolean z) {
            this.isFlipFontChanged = z;
        }

        /* JADX INFO: renamed from: isDensityChanged, reason: from getter */
        public final boolean getIsDensityChanged() {
            return this.isDensityChanged;
        }

        public final void setDensityChanged(boolean z) {
            this.isDensityChanged = z;
        }

        /* JADX INFO: renamed from: isFontScaleChanged, reason: from getter */
        public final boolean getIsFontScaleChanged() {
            return this.isFontScaleChanged;
        }

        public final void setFontScaleChanged(boolean z) {
            this.isFontScaleChanged = z;
        }
    }

    /* JADX INFO: compiled from: ColorConfigurationHelper.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u001b\u0010\u0003\u001a\u00020\u00048FX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\u0007\u0010\b\u001a\u0004\b\u0005\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/coloros/systemui/common/helper/ColorConfigurationHelper$Companion;", "", "()V", "instance", "Lcom/coloros/systemui/common/helper/ColorConfigurationHelper;", "getInstance", "()Lcom/coloros/systemui/common/helper/ColorConfigurationHelper;", "instance$delegate", "Lkotlin/Lazy;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        static final /* synthetic */ KProperty[] $$delegatedProperties = {Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(Companion.class), "instance", "getInstance()Lcom/coloros/systemui/common/helper/ColorConfigurationHelper;"))};

        @NotNull
        public final ColorConfigurationHelper getInstance() {
            Lazy lazy = ColorConfigurationHelper.instance$delegate;
            Companion companion = ColorConfigurationHelper.INSTANCE;
            KProperty kProperty = $$delegatedProperties[0];
            return (ColorConfigurationHelper) lazy.getValue();
        }

        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }
    }
}
