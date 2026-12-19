package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Space;
import androidx.core.view.GravityCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.statusbar.policy.KeyButtonView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.navbar.observer.VirtualKeyCombinationTypeObserver;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarInflaterView extends FrameLayout implements NavigationModeController.ModeChangedListener {
    private static final String ABSOLUTE_SUFFIX = "A";
    private static final String ABSOLUTE_VERTICAL_CENTERED_SUFFIX = "C";
    public static final String BACK = "back";
    public static final String BUTTON_SEPARATOR = ",";
    public static final String CLIPBOARD = "clipboard";
    public static final String CONTEXTUAL = "contextual";
    public static final String GRAVITY_SEPARATOR = ";";
    public static final String HOME = "home";
    public static final String HOME_HANDLE = "home_handle";
    public static final String IME_SWITCHER = "ime_switcher";
    public static final String KEY = "key";
    public static final String KEY_CODE_END = ")";
    public static final String KEY_CODE_START = "(";
    public static final String KEY_IMAGE_DELIM = ":";
    public static final String LEFT = "left";
    public static final String MENU_IME_ROTATE = "menu_ime";
    public static final String NAVSPACE = "space";
    public static final String NAV_BAR_LEFT = "sysui_nav_bar_left";
    public static final String NAV_BAR_RIGHT = "sysui_nav_bar_right";
    public static final String NAV_BAR_VIEWS = "sysui_nav_bar";
    public static final String NAV_HIDE = "hide";
    public static final String RECENT = "recent";
    public static final String RIGHT = "right";
    public static final String SIZE_MOD_END = "]";
    public static final String SIZE_MOD_START = "[";
    private static final String TAG = "NavBarInflater";
    private static final String WEIGHT_CENTERED_SUFFIX = "WC";
    private static final String WEIGHT_SUFFIX = "W";
    private boolean mAlternativeOrder;

    @VisibleForTesting
    SparseArray<ButtonDispatcher> mButtonDispatchers;
    private String mCurrentLayout;
    protected FrameLayout mHorizontal;
    private boolean mIsVertical;
    protected LayoutInflater mLandscapeInflater;
    private View mLastLandscape;
    private View mLastPortrait;
    protected LayoutInflater mLayoutInflater;
    private NavigationBarView mNavBar;
    private int mNavBarMode;
    private OverviewProxyService mOverviewProxyService;
    private boolean mUsingCustomLayout;
    protected FrameLayout mVertical;
    private final IObserverListener mVirtualKeyCombinationTypeListener;

    public /* synthetic */ void lambda$new$0$NavigationBarInflaterView(boolean z) {
        if (this.mHorizontal == null || this.mVertical == null) {
            return;
        }
        setVisibility(4);
        clearViews();
        inflateLayout(getDefaultLayout());
        if (!ColorOSNavigationBarManager.getInstance().isNavGestureMode()) {
            setVisibility(0);
        }
        this.mNavBar.updateStates();
    }

    public NavigationBarInflaterView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mNavBarMode = 0;
        this.mVirtualKeyCombinationTypeListener = new IObserverListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarInflaterView$UzZr7tVywbFOi8xxUKGq3Dm2uF8
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$NavigationBarInflaterView(z);
            }
        };
        createInflaters();
        this.mOverviewProxyService = (OverviewProxyService) Dependency.get(OverviewProxyService.class);
        this.mNavBarMode = ((NavigationModeController) Dependency.get(NavigationModeController.class)).addListener(this);
    }

    @VisibleForTesting
    void createInflaters() {
        this.mLayoutInflater = LayoutInflater.from(this.mContext);
        Configuration configuration = new Configuration();
        configuration.setTo(this.mContext.getResources().getConfiguration());
        configuration.orientation = 2;
        this.mLandscapeInflater = LayoutInflater.from(this.mContext.createConfigurationContext(configuration));
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        inflateChildren();
        clearViews();
        inflateLayout(getDefaultLayout());
    }

    private void inflateChildren() {
        removeAllViews();
        this.mHorizontal = (FrameLayout) this.mLayoutInflater.inflate(R.layout.navigation_layout, (ViewGroup) this, false);
        addView(this.mHorizontal);
        this.mVertical = (FrameLayout) this.mLayoutInflater.inflate(R.layout.navigation_layout_vertical, (ViewGroup) this, false);
        addView(this.mVertical);
        updateAlternativeOrder();
    }

    protected String getDefaultLayout() {
        boolean zIsOppoSystemuiNavigationBarUi = ColorOSFeatureOption.isOppoSystemuiNavigationBarUi();
        int i = R.string.config_navBarLayoutQuickstep;
        if (!zIsOppoSystemuiNavigationBarUi) {
            if (QuickStepContract.isGesturalMode(this.mNavBarMode)) {
                i = R.string.config_navBarLayoutHandle;
            } else if (!this.mOverviewProxyService.shouldShowSwipeUpUI()) {
                i = R.string.config_navBarLayout;
            }
            return getContext().getString(i);
        }
        int virtualKeyCombinationType = VirtualKeyCombinationTypeObserver.getInstance().getVirtualKeyCombinationType();
        if (virtualKeyCombinationType == 0) {
            return this.mContext.getString(R.string.oppo_config_navBarLayout_recent_left);
        }
        if (virtualKeyCombinationType == 1) {
            return this.mContext.getString(R.string.oppo_config_navBarLayout_recent_right);
        }
        if (virtualKeyCombinationType == 2) {
            return this.mContext.getString(R.string.oppo_config_navBarLayoutQuickstep);
        }
        if (virtualKeyCombinationType == 3) {
            return this.mContext.getString(R.string.config_navBarLayoutQuickstep);
        }
        return this.mContext.getString(R.string.oppo_config_navBarLayout_recent_left);
    }

    @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
    public void onNavigationModeChanged(int i) {
        this.mNavBarMode = i;
        onLikelyDefaultLayoutChange();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        VirtualKeyCombinationTypeObserver.getInstance().addListener(this.mVirtualKeyCombinationTypeListener);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        ((NavigationModeController) Dependency.get(NavigationModeController.class)).removeListener(this);
        super.onDetachedFromWindow();
        VirtualKeyCombinationTypeObserver.getInstance().removeListener(this.mVirtualKeyCombinationTypeListener);
    }

    public void setNavigationBarLayout(String str) {
        if (Objects.equals(this.mCurrentLayout, str)) {
            return;
        }
        this.mUsingCustomLayout = str != null;
        clearViews();
        inflateLayout(str);
    }

    public void onLikelyDefaultLayoutChange() {
        if (this.mUsingCustomLayout) {
            return;
        }
        String defaultLayout = getDefaultLayout();
        if (Objects.equals(this.mCurrentLayout, defaultLayout)) {
            return;
        }
        clearViews();
        inflateLayout(defaultLayout);
    }

    public void setButtonDispatchers(SparseArray<ButtonDispatcher> sparseArray) {
        this.mButtonDispatchers = sparseArray;
        for (int i = 0; i < sparseArray.size(); i++) {
            initiallyFill(sparseArray.valueAt(i));
        }
    }

    void updateButtonDispatchersCurrentView() {
        if (this.mButtonDispatchers != null) {
            FrameLayout frameLayout = this.mIsVertical ? this.mVertical : this.mHorizontal;
            for (int i = 0; i < this.mButtonDispatchers.size(); i++) {
                this.mButtonDispatchers.valueAt(i).setCurrentView(frameLayout);
            }
        }
    }

    void setVertical(boolean z) {
        if (z != this.mIsVertical) {
            this.mIsVertical = z;
        }
    }

    void setAlternativeOrder(boolean z) {
        if (z != this.mAlternativeOrder) {
            this.mAlternativeOrder = z;
            updateAlternativeOrder();
        }
    }

    private void updateAlternativeOrder() {
        updateAlternativeOrder(this.mHorizontal.findViewById(R.id.ends_group));
        updateAlternativeOrder(this.mHorizontal.findViewById(R.id.center_group));
        updateAlternativeOrder(this.mVertical.findViewById(R.id.ends_group));
        updateAlternativeOrder(this.mVertical.findViewById(R.id.center_group));
    }

    private void updateAlternativeOrder(View view) {
        if (view instanceof ReverseLinearLayout) {
            ((ReverseLinearLayout) view).setAlternativeOrder(this.mAlternativeOrder);
        }
    }

    private void initiallyFill(ButtonDispatcher buttonDispatcher) {
        addAll(buttonDispatcher, (ViewGroup) this.mHorizontal.findViewById(R.id.ends_group));
        addAll(buttonDispatcher, (ViewGroup) this.mHorizontal.findViewById(R.id.center_group));
        addAll(buttonDispatcher, (ViewGroup) this.mVertical.findViewById(R.id.ends_group));
        addAll(buttonDispatcher, (ViewGroup) this.mVertical.findViewById(R.id.center_group));
    }

    private void addAll(ButtonDispatcher buttonDispatcher, ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            if (viewGroup.getChildAt(i).getId() == buttonDispatcher.getId()) {
                buttonDispatcher.addView(viewGroup.getChildAt(i));
            }
            if (viewGroup.getChildAt(i) instanceof ViewGroup) {
                addAll(buttonDispatcher, (ViewGroup) viewGroup.getChildAt(i));
            }
        }
    }

    protected void inflateLayout(String str) {
        this.mCurrentLayout = str;
        if (str == null) {
            str = getDefaultLayout();
        }
        String[] strArrSplit = str.split(";", 3);
        if (strArrSplit.length != 3) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Invalid layout.");
            strArrSplit = getDefaultLayout().split(";", 3);
        }
        String[] strArrSplit2 = strArrSplit[0].split(BUTTON_SEPARATOR);
        String[] strArrSplit3 = strArrSplit[1].split(BUTTON_SEPARATOR);
        String[] strArrSplit4 = strArrSplit[2].split(BUTTON_SEPARATOR);
        inflateButtons(strArrSplit2, (ViewGroup) this.mHorizontal.findViewById(R.id.ends_group), false, true);
        inflateButtons(strArrSplit2, (ViewGroup) this.mVertical.findViewById(R.id.ends_group), true, true);
        inflateButtons(strArrSplit3, (ViewGroup) this.mHorizontal.findViewById(R.id.center_group), false, false);
        inflateButtons(strArrSplit3, (ViewGroup) this.mVertical.findViewById(R.id.center_group), true, false);
        addGravitySpacer((LinearLayout) this.mHorizontal.findViewById(R.id.ends_group));
        addGravitySpacer((LinearLayout) this.mVertical.findViewById(R.id.ends_group));
        inflateButtons(strArrSplit4, (ViewGroup) this.mHorizontal.findViewById(R.id.ends_group), false, false);
        inflateButtons(strArrSplit4, (ViewGroup) this.mVertical.findViewById(R.id.ends_group), true, false);
        updateButtonDispatchersCurrentView();
    }

    private void addGravitySpacer(LinearLayout linearLayout) {
        linearLayout.addView(new Space(this.mContext), new LinearLayout.LayoutParams(0, 0, 86.0f));
    }

    private void inflateButtons(String[] strArr, ViewGroup viewGroup, boolean z, boolean z2) {
        for (String str : strArr) {
            inflateButton(str, viewGroup, z, z2);
        }
    }

    private ViewGroup.LayoutParams copy(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof LinearLayout.LayoutParams) {
            return new LinearLayout.LayoutParams(layoutParams.width, layoutParams.height, ((LinearLayout.LayoutParams) layoutParams).weight);
        }
        return new FrameLayout.LayoutParams(layoutParams.width, layoutParams.height);
    }

    protected View inflateButton(String str, ViewGroup viewGroup, boolean z, boolean z2) {
        View viewCreateView = createView(str, viewGroup, z ? this.mLandscapeInflater : this.mLayoutInflater);
        if (viewCreateView == null) {
            return null;
        }
        View viewApplySize = applySize(viewCreateView, str, z, z2);
        viewGroup.addView(viewApplySize);
        addToDispatchers(viewApplySize);
        View view = z ? this.mLastLandscape : this.mLastPortrait;
        View childAt = viewApplySize instanceof ReverseLinearLayout.ReverseRelativeLayout ? ((ReverseLinearLayout.ReverseRelativeLayout) viewApplySize).getChildAt(0) : viewApplySize;
        if (view != null) {
            childAt.setAccessibilityTraversalAfter(view.getId());
        }
        if (z) {
            this.mLastLandscape = childAt;
        } else {
            this.mLastPortrait = childAt;
        }
        return viewApplySize;
    }

    private View applySize(View view, String str, boolean z, boolean z2) {
        int i;
        String strExtractSize = extractSize(str);
        if (strExtractSize == null) {
            return view;
        }
        if (strExtractSize.contains(WEIGHT_SUFFIX) || strExtractSize.contains(ABSOLUTE_SUFFIX)) {
            ReverseLinearLayout.ReverseRelativeLayout reverseRelativeLayout = new ReverseLinearLayout.ReverseRelativeLayout(this.mContext);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(view.getLayoutParams());
            if (z) {
                i = z2 ? 48 : 80;
            } else {
                i = z2 ? 8388611 : GravityCompat.END;
            }
            if (strExtractSize.endsWith(WEIGHT_CENTERED_SUFFIX)) {
                i = 17;
            } else if (strExtractSize.endsWith(ABSOLUTE_VERTICAL_CENTERED_SUFFIX)) {
                i = 16;
            }
            reverseRelativeLayout.setDefaultGravity(i);
            reverseRelativeLayout.setGravity(i);
            reverseRelativeLayout.addView(view, layoutParams);
            if (strExtractSize.contains(WEIGHT_SUFFIX)) {
                reverseRelativeLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -1, Float.parseFloat(strExtractSize.substring(0, strExtractSize.indexOf(WEIGHT_SUFFIX)))));
            } else {
                reverseRelativeLayout.setLayoutParams(new LinearLayout.LayoutParams((int) convertDpToPx(this.mContext, Float.parseFloat(strExtractSize.substring(0, strExtractSize.indexOf(ABSOLUTE_SUFFIX)))), -1));
            }
            reverseRelativeLayout.setClipChildren(false);
            reverseRelativeLayout.setClipToPadding(false);
            return reverseRelativeLayout;
        }
        float f = Float.parseFloat(strExtractSize);
        ViewGroup.LayoutParams layoutParams2 = view.getLayoutParams();
        layoutParams2.width = (int) (layoutParams2.width * f);
        return view;
    }

    private View createView(String str, ViewGroup viewGroup, LayoutInflater layoutInflater) {
        String strExtractButton = extractButton(str);
        if ("left".equals(strExtractButton)) {
            strExtractButton = extractButton(NAVSPACE);
        } else if ("right".equals(strExtractButton)) {
            strExtractButton = extractButton(MENU_IME_ROTATE);
        }
        if (HOME.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.home, viewGroup, false);
        }
        if (BACK.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.back, viewGroup, false);
        }
        if (RECENT.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.recent_apps, viewGroup, false);
        }
        if (MENU_IME_ROTATE.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.menu_ime, viewGroup, false);
        }
        if (NAVSPACE.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.nav_key_space, viewGroup, false);
        }
        if (CLIPBOARD.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.clipboard, viewGroup, false);
        }
        if (NAV_HIDE.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.navbar_hide, viewGroup, false);
        }
        if (CONTEXTUAL.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.contextual, viewGroup, false);
        }
        if (HOME_HANDLE.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.home_handle, viewGroup, false);
        }
        if (IME_SWITCHER.equals(strExtractButton)) {
            return layoutInflater.inflate(R.layout.ime_switcher, viewGroup, false);
        }
        if (!strExtractButton.startsWith("key")) {
            return null;
        }
        String strExtractImage = extractImage(strExtractButton);
        int iExtractKeycode = extractKeycode(strExtractButton);
        View viewInflate = layoutInflater.inflate(R.layout.custom_key, viewGroup, false);
        KeyButtonView keyButtonView = (KeyButtonView) viewInflate;
        keyButtonView.setCode(iExtractKeycode);
        if (strExtractImage != null) {
            if (strExtractImage.contains(":")) {
                keyButtonView.loadAsync(Icon.createWithContentUri(strExtractImage));
            } else if (strExtractImage.contains("/")) {
                int iIndexOf = strExtractImage.indexOf(47);
                keyButtonView.loadAsync(Icon.createWithResource(strExtractImage.substring(0, iIndexOf), Integer.parseInt(strExtractImage.substring(iIndexOf + 1))));
            }
        }
        return viewInflate;
    }

    public static String extractImage(String str) {
        if (str.contains(":")) {
            return str.substring(str.indexOf(":") + 1, str.indexOf(KEY_CODE_END));
        }
        return null;
    }

    public static int extractKeycode(String str) {
        if (str.contains(KEY_CODE_START)) {
            return Integer.parseInt(str.substring(str.indexOf(KEY_CODE_START) + 1, str.indexOf(":")));
        }
        return 1;
    }

    public static String extractSize(String str) {
        if (str.contains(SIZE_MOD_START)) {
            return str.substring(str.indexOf(SIZE_MOD_START) + 1, str.indexOf(SIZE_MOD_END));
        }
        return null;
    }

    public static String extractButton(String str) {
        return !str.contains(SIZE_MOD_START) ? str : str.substring(0, str.indexOf(SIZE_MOD_START));
    }

    private void addToDispatchers(View view) {
        SparseArray<ButtonDispatcher> sparseArray = this.mButtonDispatchers;
        if (sparseArray != null) {
            int iIndexOfKey = sparseArray.indexOfKey(view.getId());
            if (iIndexOfKey >= 0) {
                this.mButtonDispatchers.valueAt(iIndexOfKey).addView(view);
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    addToDispatchers(viewGroup.getChildAt(i));
                }
            }
        }
    }

    private void clearViews() {
        if (this.mButtonDispatchers != null) {
            for (int i = 0; i < this.mButtonDispatchers.size(); i++) {
                this.mButtonDispatchers.valueAt(i).clear();
            }
        }
        clearAllChildren((ViewGroup) this.mHorizontal.findViewById(R.id.nav_buttons));
        clearAllChildren((ViewGroup) this.mVertical.findViewById(R.id.nav_buttons));
    }

    private void clearAllChildren(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            ((ViewGroup) viewGroup.getChildAt(i)).removeAllViews();
        }
    }

    private static float convertDpToPx(Context context, float f) {
        return f * context.getResources().getDisplayMetrics().density;
    }

    public void setNavigationBarView(NavigationBarView navigationBarView) {
        this.mNavBar = navigationBarView;
    }
}
