package com.coloros.systemui.qs.privacy;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.core.view.GravityCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.qs.widget.ColorPrivacyIconContainer;
import java.util.HashMap;
import java.util.List;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: OngoingPrivacyChip.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\b\u0010,\u001a\u00020-H\u0002J\b\u0010.\u001a\u00020-H\u0014J\b\u0010/\u001a\u00020-H\u0002R\u000e\u0010\n\u001a\u00020\u000bX\u0082.¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n \u000e*\u0004\u0018\u00010\r0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u00020\u0010X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u000e\u0010\u0015\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R$\u0010\u0018\u001a\u00020\u00172\u0006\u0010\u0016\u001a\u00020\u0017@FX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082.¢\u0006\u0002\n\u0000R0\u0010&\u001a\b\u0012\u0004\u0012\u00020%0$2\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020%0$@FX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b'\u0010(\"\u0004\b)\u0010*R\u000e\u0010+\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00060"}, d2 = {"Lcom/coloros/systemui/qs/privacy/OngoingPrivacyChip;", "Landroid/widget/LinearLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttrs", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", NavigationBarInflaterView.BACK, "Landroid/widget/FrameLayout;", "backgroundDrawable", "Landroid/graphics/drawable/Drawable;", "kotlin.jvm.PlatformType", "builder", "Lcom/coloros/systemui/qs/privacy/PrivacyDialogBuilder;", "getBuilder", "()Lcom/coloros/systemui/qs/privacy/PrivacyDialogBuilder;", "setBuilder", "(Lcom/coloros/systemui/qs/privacy/PrivacyDialogBuilder;)V", "colorosIconColor", "value", "", "expanded", "getExpanded", "()Z", "setExpanded", "(Z)V", "iconColor", "iconMarginCollapsed", "iconMarginExpanded", "iconMarginStart", "iconSize", "iconsContainer", "Lcom/coloros/systemui/qs/widget/ColorPrivacyIconContainer;", "", "Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "privacyList", "getPrivacyList", "()Ljava/util/List;", "setPrivacyList", "(Ljava/util/List;)V", "sidePadding", "generateContentDescription", "", "onFinishInflate", "updateView", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class OngoingPrivacyChip extends LinearLayout {
    private HashMap _$_findViewCache;
    private FrameLayout back;
    private final Drawable backgroundDrawable;

    @NotNull
    private PrivacyDialogBuilder builder;
    private final int colorosIconColor;
    private boolean expanded;
    private final int iconColor;
    private final int iconMarginCollapsed;
    private final int iconMarginExpanded;
    private final int iconMarginStart;
    private final int iconSize;
    private ColorPrivacyIconContainer iconsContainer;

    @NotNull
    private List<PrivacyItem> privacyList;
    private final int sidePadding;

    @JvmOverloads
    public OngoingPrivacyChip(@NotNull Context context) {
        this(context, null, 0, 0, 14, null);
    }

    @JvmOverloads
    public OngoingPrivacyChip(@NotNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
    }

    @JvmOverloads
    public OngoingPrivacyChip(@NotNull Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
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
    public /* synthetic */ OngoingPrivacyChip(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? (AttributeSet) null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    @JvmOverloads
    public OngoingPrivacyChip(@NotNull Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        Intrinsics.checkParameterIsNotNull(context, "context");
        this.iconMarginExpanded = context.getResources().getDimensionPixelSize(R.dimen.ongoing_appops_chip_icon_margin_expanded);
        this.iconMarginCollapsed = context.getResources().getDimensionPixelSize(R.dimen.ongoing_appops_chip_icon_margin_collapsed);
        this.iconSize = context.getResources().getDimensionPixelSize(R.dimen.ongoing_appops_chip_icon_size);
        this.iconColor = context.getResources().getColor(R.color.status_bar_clock_color, context.getTheme());
        this.colorosIconColor = context.getResources().getColor(R.color.quick_settings_privacy_icon_color, context.getTheme());
        this.iconMarginStart = context.getResources().getDimensionPixelSize(R.dimen.ongoing_appops_chip_icon_margin_start);
        this.sidePadding = context.getResources().getDimensionPixelSize(R.dimen.ongoing_appops_chip_side_padding);
        this.backgroundDrawable = context.getDrawable(R.drawable.privacy_chip_bg);
        this.builder = new PrivacyDialogBuilder(context, CollectionsKt.emptyList());
        this.privacyList = CollectionsKt.emptyList();
    }

    public final boolean getExpanded() {
        return this.expanded;
    }

    public final void setExpanded(boolean z) {
        if (z != this.expanded) {
            this.expanded = z;
            updateView();
        }
    }

    @NotNull
    public final PrivacyDialogBuilder getBuilder() {
        return this.builder;
    }

    public final void setBuilder(@NotNull PrivacyDialogBuilder privacyDialogBuilder) {
        Intrinsics.checkParameterIsNotNull(privacyDialogBuilder, "<set-?>");
        this.builder = privacyDialogBuilder;
    }

    @NotNull
    public final List<PrivacyItem> getPrivacyList() {
        return this.privacyList;
    }

    public final void setPrivacyList(@NotNull List<PrivacyItem> value) {
        Intrinsics.checkParameterIsNotNull(value, "value");
        this.privacyList = value;
        Context context = getContext();
        Intrinsics.checkExpressionValueIsNotNull(context, "context");
        this.builder = new PrivacyDialogBuilder(context, value);
        updateView();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            View viewFindViewById = findViewById(R.id.background);
            Intrinsics.checkExpressionValueIsNotNull(viewFindViewById, "findViewById(R.id.background)");
            this.back = (FrameLayout) viewFindViewById;
        }
        View viewFindViewById2 = findViewById(R.id.icons_container);
        Intrinsics.checkExpressionValueIsNotNull(viewFindViewById2, "findViewById(R.id.icons_container)");
        this.iconsContainer = (ColorPrivacyIconContainer) viewFindViewById2;
    }

    private final void updateView() {
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            FrameLayout frameLayout = this.back;
            if (frameLayout == null) {
                Intrinsics.throwUninitializedPropertyAccessException(NavigationBarInflaterView.BACK);
            }
            frameLayout.setBackground(this.expanded ? this.backgroundDrawable : null);
            int i = this.expanded ? this.sidePadding : 0;
            FrameLayout frameLayout2 = this.back;
            if (frameLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException(NavigationBarInflaterView.BACK);
            }
            frameLayout2.setPaddingRelative(i, 0, i, 0);
        }
        Function2<PrivacyDialogBuilder, ViewGroup, Unit> function2 = new Function2<PrivacyDialogBuilder, ViewGroup, Unit>() { // from class: com.coloros.systemui.qs.privacy.OngoingPrivacyChip.updateView.1
            {
                super(2);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(PrivacyDialogBuilder privacyDialogBuilder, ViewGroup viewGroup) {
                invoke2(privacyDialogBuilder, viewGroup);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(@NotNull PrivacyDialogBuilder dialogBuilder, @NotNull ViewGroup iconsContainer) {
                Intrinsics.checkParameterIsNotNull(dialogBuilder, "dialogBuilder");
                Intrinsics.checkParameterIsNotNull(iconsContainer, "iconsContainer");
                iconsContainer.removeAllViews();
                int i2 = 0;
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    for (Object obj : dialogBuilder.generateIcons()) {
                        int i3 = i2 + 1;
                        if (i2 < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        Drawable drawable = (Drawable) obj;
                        drawable.mutate();
                        drawable.setTint(OngoingPrivacyChip.this.iconColor);
                        ImageView imageView = new ImageView(OngoingPrivacyChip.this.getContext());
                        imageView.setBackground(OngoingPrivacyChip.this.backgroundDrawable);
                        imageView.setImageDrawable(drawable);
                        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        iconsContainer.addView(imageView, OngoingPrivacyChip.this.iconSize, OngoingPrivacyChip.this.iconSize);
                        if (i2 != 0) {
                            ViewGroup.LayoutParams layoutParams = imageView.getLayoutParams();
                            if (layoutParams == null) {
                                throw new TypeCastException("null cannot be cast to non-null type android.view.ViewGroup.MarginLayoutParams");
                            }
                            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                            marginLayoutParams.setMarginStart(OngoingPrivacyChip.this.getExpanded() ? OngoingPrivacyChip.this.iconMarginExpanded : OngoingPrivacyChip.this.iconMarginCollapsed);
                            imageView.setLayoutParams(marginLayoutParams);
                        }
                        i2 = i3;
                    }
                    return;
                }
                for (Object obj2 : dialogBuilder.generateIcons()) {
                    int i4 = i2 + 1;
                    if (i2 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    Drawable drawable2 = (Drawable) obj2;
                    drawable2.mutate();
                    drawable2.setTint(OngoingPrivacyChip.this.colorosIconColor);
                    ImageView imageView2 = new ImageView(OngoingPrivacyChip.this.getContext());
                    imageView2.setBackground(OngoingPrivacyChip.this.backgroundDrawable);
                    imageView2.setImageDrawable(drawable2);
                    imageView2.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                    imageView2.setPaddingRelative(OngoingPrivacyChip.this.sidePadding, OngoingPrivacyChip.this.sidePadding, OngoingPrivacyChip.this.sidePadding, OngoingPrivacyChip.this.sidePadding);
                    iconsContainer.addView(imageView2, OngoingPrivacyChip.this.iconSize, OngoingPrivacyChip.this.iconSize);
                    if (i2 != 0) {
                        ViewGroup.LayoutParams layoutParams2 = imageView2.getLayoutParams();
                        if (layoutParams2 != null) {
                            ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) layoutParams2;
                            marginLayoutParams2.setMarginStart(OngoingPrivacyChip.this.iconMarginStart);
                            imageView2.setLayoutParams(marginLayoutParams2);
                        } else {
                            throw new TypeCastException("null cannot be cast to non-null type android.view.ViewGroup.MarginLayoutParams");
                        }
                    }
                    i2 = i4;
                }
            }
        };
        if (!this.privacyList.isEmpty()) {
            generateContentDescription();
            PrivacyDialogBuilder privacyDialogBuilder = this.builder;
            ColorPrivacyIconContainer colorPrivacyIconContainer = this.iconsContainer;
            if (colorPrivacyIconContainer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("iconsContainer");
            }
            function2.invoke2(privacyDialogBuilder, (ViewGroup) colorPrivacyIconContainer);
            ColorPrivacyIconContainer colorPrivacyIconContainer2 = this.iconsContainer;
            if (colorPrivacyIconContainer2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("iconsContainer");
            }
            ViewGroup.LayoutParams layoutParams = colorPrivacyIconContainer2.getLayoutParams();
            if (layoutParams == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.widget.FrameLayout.LayoutParams");
            }
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                layoutParams2.gravity = (this.expanded ? 1 : GravityCompat.END) | 16;
            }
            ColorPrivacyIconContainer colorPrivacyIconContainer3 = this.iconsContainer;
            if (colorPrivacyIconContainer3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("iconsContainer");
            }
            colorPrivacyIconContainer3.setLayoutParams(layoutParams2);
        } else {
            ColorPrivacyIconContainer colorPrivacyIconContainer4 = this.iconsContainer;
            if (colorPrivacyIconContainer4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("iconsContainer");
            }
            colorPrivacyIconContainer4.removeAllViews();
        }
        requestLayout();
    }

    private final void generateContentDescription() {
        String strJoinTypes = this.builder.joinTypes();
        ColorPrivacyIconContainer colorPrivacyIconContainer = this.iconsContainer;
        if (colorPrivacyIconContainer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("iconsContainer");
        }
        colorPrivacyIconContainer.setContentDescription(getContext().getString(R.string.ongoing_privacy_chip_content_multiple_apps, strJoinTypes));
    }
}
