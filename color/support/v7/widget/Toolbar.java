package color.support.v7.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Parcelable;
import android.text.Layout;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.view.CollapsibleActionView;
import androidx.appcompat.view.SupportMenuInflater;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuItemImpl;
import androidx.appcompat.view.menu.MenuPresenter;
import androidx.appcompat.view.menu.MenuView;
import androidx.appcompat.view.menu.SubMenuBuilder;
import androidx.appcompat.widget.ActionMenuView;
import androidx.appcompat.widget.DecorToolbar;
import androidx.appcompat.widget.TintTypedArray;
import androidx.appcompat.widget.ToolbarWidgetWrapper;
import androidx.appcompat.widget.ViewUtils;
import androidx.core.view.GravityCompat;
import androidx.core.view.MarginLayoutParamsCompat;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import color.support.design.widget.DividerHelper;
import color.support.v7.appcompat.R;
import color.support.v7.internal.widget.RtlSpacingHelper;
import color.support.v7.internal.widget.TintManager;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.systemui.common.CommonConst;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class Toolbar extends androidx.appcompat.widget.Toolbar {
    private static final int DEFAULT_TEXT_MAX = 24;
    private static final int DEFAULT_TEXT_MIN = 16;
    private static final String TAG = "Toolbar";
    public static final int TITLE_TYPE_HEAD = 0;
    public static final int TITLE_TYPE_SECONDARY = 1;
    private MenuPresenter.Callback mActionMenuPresenterCallback;
    private int mButtonGravity;
    private ImageButton mCollapseButtonView;
    private CharSequence mCollapseDescription;
    private Drawable mCollapseIcon;
    private boolean mCollapsible;
    private final RtlSpacingHelper mContentInsets;
    private DividerHelper mDividerHelper;
    private boolean mEatingHover;
    private boolean mEatingTouch;
    View mExpandedActionView;
    private ExpandedActionViewMenuPresenter mExpandedMenuPresenter;
    private int mGravity;
    boolean mHasSearchViewFlag;
    private boolean mIsShowDivider;
    private boolean mIsTitleCenterStyle;
    private ImageView mLogoView;
    private int mMaxButtonHeight;
    private MenuBuilder.Callback mMenuBuilderCallback;
    private ActionMenuView mMenuView;
    private final ActionMenuView.OnMenuItemClickListener mMenuViewItemClickListener;
    private int mMinHeight;
    private ImageButton mNavButtonView;
    private androidx.appcompat.widget.Toolbar.OnMenuItemClickListener mOnMenuItemClickListener;
    private Context mPopupContext;
    private int mPopupTheme;
    private final int[] mSearchCollapsingMargins;
    private final Runnable mShowOverflowMenuRunnable;
    private CharSequence mSubtitleText;
    private int mSubtitleTextAppearance;
    private int mSubtitleTextColor;
    private TextView mSubtitleTextView;
    private final int[] mTempMargins;
    private final ArrayList<View> mTempViews;
    private float mTextMaxSize;
    private float mTextMinSize;
    private final TintManager mTintManager;
    private int mTitleMarginBottom;
    private int mTitleMarginEnd;
    private int mTitleMarginStart;
    private int mTitleMarginTop;
    private int[] mTitlePosition;
    private CharSequence mTitleText;
    private int mTitleTextAppearance;
    private int mTitleTextColor;
    private float mTitleTextSize;
    private TextView mTitleTextView;
    private int mTitleType;
    private int mToolbarNormalPadding;
    private int mToolbarOverFlowPadding;
    private int mTotalScaleRange;
    private ToolbarWidgetWrapper mWrapper;

    public Toolbar(Context context) {
        this(context, null);
    }

    public Toolbar(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.toolbarStyle);
    }

    public Toolbar(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mContentInsets = new RtlSpacingHelper();
        this.mGravity = 8388627;
        this.mTempViews = new ArrayList<>();
        this.mTempMargins = new int[2];
        this.mMenuViewItemClickListener = new ActionMenuView.OnMenuItemClickListener() { // from class: color.support.v7.widget.Toolbar.1
            @Override // androidx.appcompat.widget.ActionMenuView.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem menuItem) {
                if (Toolbar.this.mOnMenuItemClickListener != null) {
                    return Toolbar.this.mOnMenuItemClickListener.onMenuItemClick(menuItem);
                }
                return false;
            }
        };
        this.mIsTitleCenterStyle = false;
        this.mTitlePosition = new int[2];
        this.mTitleTextSize = 0.0f;
        this.mSearchCollapsingMargins = new int[2];
        this.mShowOverflowMenuRunnable = new Runnable() { // from class: color.support.v7.widget.Toolbar.2
            @Override // java.lang.Runnable
            public void run() {
                Toolbar.this.showOverflowMenu();
            }
        };
        this.mHasSearchViewFlag = false;
        this.mTotalScaleRange = -1;
        this.mIsShowDivider = false;
        TintTypedArray tintTypedArrayObtainStyledAttributes = TintTypedArray.obtainStyledAttributes(getContext(), attributeSet, R.styleable.Toolbar, i, 0);
        if (tintTypedArrayObtainStyledAttributes.hasValue(R.styleable.Toolbar_titleType)) {
            this.mTitleType = tintTypedArrayObtainStyledAttributes.getInt(R.styleable.Toolbar_titleType, 0);
        }
        this.mTitleTextAppearance = tintTypedArrayObtainStyledAttributes.getResourceId(R.styleable.Toolbar_supportTitleTextAppearance, 0);
        this.mSubtitleTextAppearance = tintTypedArrayObtainStyledAttributes.getResourceId(R.styleable.Toolbar_supportSubtitleTextAppearance, 0);
        this.mGravity = tintTypedArrayObtainStyledAttributes.getInteger(R.styleable.Toolbar_android_gravity, this.mGravity);
        this.mButtonGravity = tintTypedArrayObtainStyledAttributes.getInteger(R.styleable.Toolbar_supportButtonGravity, 48);
        int dimensionPixelOffset = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportTitleMargins, 0);
        this.mTitleMarginBottom = dimensionPixelOffset;
        this.mTitleMarginTop = dimensionPixelOffset;
        this.mTitleMarginEnd = dimensionPixelOffset;
        this.mTitleMarginStart = dimensionPixelOffset;
        int dimensionPixelOffset2 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportTitleMarginStart, -1);
        if (dimensionPixelOffset2 >= 0) {
            this.mTitleMarginStart = dimensionPixelOffset2;
        }
        int dimensionPixelOffset3 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportTitleMarginEnd, -1);
        if (dimensionPixelOffset3 >= 0) {
            this.mTitleMarginEnd = dimensionPixelOffset3;
        }
        int dimensionPixelOffset4 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportTitleMarginTop, -1);
        if (dimensionPixelOffset4 >= 0) {
            this.mTitleMarginTop = dimensionPixelOffset4;
        }
        int dimensionPixelOffset5 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportTitleMarginBottom, -1);
        if (dimensionPixelOffset5 >= 0) {
            this.mTitleMarginBottom = dimensionPixelOffset5;
        }
        this.mMaxButtonHeight = tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.Toolbar_supportMaxButtonHeight, -1);
        int dimensionPixelOffset6 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportContentInsetStart, Integer.MIN_VALUE);
        int dimensionPixelOffset7 = tintTypedArrayObtainStyledAttributes.getDimensionPixelOffset(R.styleable.Toolbar_supportContentInsetEnd, Integer.MIN_VALUE);
        this.mContentInsets.setAbsolute(tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.Toolbar_supportContentInsetLeft, 0), tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.Toolbar_supportContentInsetRight, 0));
        if (dimensionPixelOffset6 != Integer.MIN_VALUE || dimensionPixelOffset7 != Integer.MIN_VALUE) {
            this.mContentInsets.setRelative(dimensionPixelOffset6, dimensionPixelOffset7);
        }
        this.mCollapseIcon = tintTypedArrayObtainStyledAttributes.getDrawable(R.styleable.Toolbar_supportCollapseIcon);
        this.mCollapseDescription = tintTypedArrayObtainStyledAttributes.getText(R.styleable.Toolbar_supportCollapseContentDescription);
        CharSequence text = tintTypedArrayObtainStyledAttributes.getText(R.styleable.Toolbar_supportTitle);
        if (!TextUtils.isEmpty(text)) {
            setTitle(text);
        }
        CharSequence text2 = tintTypedArrayObtainStyledAttributes.getText(R.styleable.Toolbar_supportSubtitle);
        if (!TextUtils.isEmpty(text2)) {
            setSubtitle(text2);
        }
        this.mPopupContext = getContext();
        setPopupTheme(tintTypedArrayObtainStyledAttributes.getResourceId(R.styleable.Toolbar_supportPopupTheme, 0));
        Drawable drawable = tintTypedArrayObtainStyledAttributes.getDrawable(R.styleable.Toolbar_supportNavigationIcon);
        if (drawable != null) {
            setNavigationIcon(drawable);
        }
        CharSequence text3 = tintTypedArrayObtainStyledAttributes.getText(R.styleable.Toolbar_supportNavigationContentDescription);
        if (!TextUtils.isEmpty(text3)) {
            setNavigationContentDescription(text3);
        }
        this.mMinHeight = tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.Toolbar_android_minHeight, 0);
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        this.mIsShowDivider = tintTypedArrayObtainStyledAttributes.getBoolean(R.styleable.Toolbar_showBottomDivider, false);
        if (tintTypedArrayObtainStyledAttributes.hasValue(R.styleable.Toolbar_minTitleTextSize)) {
            this.mTextMinSize = tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.Toolbar_minTitleTextSize, (int) (displayMetrics.scaledDensity * 16.0f));
        } else {
            this.mTextMinSize = displayMetrics.scaledDensity * 16.0f;
        }
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(this.mTitleTextAppearance, new int[]{android.R.attr.textSize});
        if (typedArrayObtainStyledAttributes != null) {
            this.mTextMaxSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(0, (int) (displayMetrics.scaledDensity * 24.0f));
            typedArrayObtainStyledAttributes.recycle();
        }
        if (this.mTitleType == 1) {
            this.mTextMaxSize = ColorChangeTextUtil.getSuitableFontSize(this.mTextMaxSize, getResources().getConfiguration().fontScale, 2);
            this.mTextMinSize = ColorChangeTextUtil.getSuitableFontSize(this.mTextMinSize, getResources().getConfiguration().fontScale, 2);
        }
        this.mToolbarNormalPadding = getContext().getResources().getDimensionPixelOffset(R.dimen.toolbar_normal_menu_padding);
        this.mToolbarOverFlowPadding = getContext().getResources().getDimensionPixelOffset(R.dimen.toolbar_overflow_menu_padding);
        this.mDividerHelper = new DividerHelper(this);
        if (tintTypedArrayObtainStyledAttributes.hasValue(R.styleable.Toolbar_dividerBackgroundColor)) {
            this.mDividerHelper.setDividerBackgroundColor(tintTypedArrayObtainStyledAttributes.getColor(R.styleable.Toolbar_dividerBackgroundColor, DividerHelper.DIVIDER_BACKGROUND_COLOR));
        }
        if (tintTypedArrayObtainStyledAttributes.hasValue(R.styleable.Toolbar_dividerColor)) {
            this.mDividerHelper.setDividerColor(tintTypedArrayObtainStyledAttributes.getColor(R.styleable.Toolbar_dividerColor, DividerHelper.DIVIDER_COLOR));
        }
        if (tintTypedArrayObtainStyledAttributes.hasValue(R.styleable.Toolbar_titleCenter)) {
            this.mIsTitleCenterStyle = tintTypedArrayObtainStyledAttributes.getBoolean(R.styleable.Toolbar_titleCenter, false);
        }
        setWillNotDraw(false);
        tintTypedArrayObtainStyledAttributes.recycle();
        this.mTintManager = TintManager.get(context);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setPopupTheme(int i) {
        if (this.mPopupTheme != i) {
            this.mPopupTheme = i;
            if (i == 0) {
                this.mPopupContext = getContext();
            } else {
                this.mPopupContext = new ContextThemeWrapper(getContext(), i);
            }
        }
    }

    public void setSearchView(View view) {
        setSearchView(view, view != null ? new LayoutParams(view.getLayoutParams()) : null);
    }

    public void setSearchView(View view, LayoutParams layoutParams) {
        if (view == null) {
            this.mHasSearchViewFlag = false;
            return;
        }
        this.mHasSearchViewFlag = view != null;
        LayoutParams layoutParams2 = new LayoutParams(layoutParams);
        layoutParams2.mTypeSearch = true;
        layoutParams2.mViewType = 0;
        addView(view, 0, layoutParams2);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public int getPopupTheme() {
        return this.mPopupTheme;
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.View
    public void onRtlPropertiesChanged(int i) {
        if (Build.VERSION.SDK_INT >= 17) {
            super.onRtlPropertiesChanged(i);
        }
        RtlSpacingHelper rtlSpacingHelper = this.mContentInsets;
        if (rtlSpacingHelper != null) {
            rtlSpacingHelper.setDirection(i == 1);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setLogo(int i) {
        setLogo(this.mTintManager.getDrawable(i));
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean canShowOverflowMenu() {
        ActionMenuView actionMenuView;
        return getVisibility() == 0 && (actionMenuView = this.mMenuView) != null && actionMenuView.isOverflowReserved();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean isOverflowMenuShowing() {
        ActionMenuView actionMenuView = this.mMenuView;
        return actionMenuView != null && actionMenuView.isOverflowMenuShowing();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean isOverflowMenuShowPending() {
        ActionMenuView actionMenuView = this.mMenuView;
        return actionMenuView != null && actionMenuView.isOverflowMenuShowPending();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean showOverflowMenu() {
        ActionMenuView actionMenuView = this.mMenuView;
        return actionMenuView != null && actionMenuView.showOverflowMenu();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean hideOverflowMenu() {
        ActionMenuView actionMenuView = this.mMenuView;
        return actionMenuView != null && actionMenuView.hideOverflowMenu();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void dismissPopupMenus() {
        ActionMenuView actionMenuView = this.mMenuView;
        if (actionMenuView != null) {
            actionMenuView.dismissPopupMenus();
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean isTitleTruncated() {
        Layout layout;
        TextView textView = this.mTitleTextView;
        if (textView == null || (layout = textView.getLayout()) == null) {
            return false;
        }
        int lineCount = layout.getLineCount();
        for (int i = 0; i < lineCount; i++) {
            if (layout.getEllipsisCount(i) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setLogo(Drawable drawable) {
        if (drawable != null) {
            ensureLogoView();
            if (this.mLogoView.getParent() == null) {
                addSystemView(this.mLogoView);
                updateChildVisibilityForExpandedActionView(this.mLogoView);
            }
        } else {
            ImageView imageView = this.mLogoView;
            if (imageView != null && imageView.getParent() != null) {
                removeView(this.mLogoView);
            }
        }
        ImageView imageView2 = this.mLogoView;
        if (imageView2 != null) {
            imageView2.setImageDrawable(drawable);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public Drawable getLogo() {
        ImageView imageView = this.mLogoView;
        if (imageView != null) {
            return imageView.getDrawable();
        }
        return null;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setLogoDescription(int i) {
        setLogoDescription(getContext().getText(i));
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setLogoDescription(CharSequence charSequence) {
        if (!TextUtils.isEmpty(charSequence)) {
            ensureLogoView();
        }
        ImageView imageView = this.mLogoView;
        if (imageView != null) {
            imageView.setContentDescription(charSequence);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public CharSequence getLogoDescription() {
        ImageView imageView = this.mLogoView;
        if (imageView != null) {
            return imageView.getContentDescription();
        }
        return null;
    }

    private void ensureLogoView() {
        if (this.mLogoView == null) {
            this.mLogoView = new ImageView(getContext());
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public boolean hasExpandedActionView() {
        ExpandedActionViewMenuPresenter expandedActionViewMenuPresenter = this.mExpandedMenuPresenter;
        return (expandedActionViewMenuPresenter == null || expandedActionViewMenuPresenter.mCurrentExpandedItem == null) ? false : true;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void collapseActionView() {
        ExpandedActionViewMenuPresenter expandedActionViewMenuPresenter = this.mExpandedMenuPresenter;
        MenuItemImpl menuItemImpl = expandedActionViewMenuPresenter == null ? null : expandedActionViewMenuPresenter.mCurrentExpandedItem;
        if (menuItemImpl != null) {
            menuItemImpl.collapseActionView();
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public CharSequence getTitle() {
        return this.mTitleText;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setTitle(int i) {
        setTitle(getContext().getText(i));
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setTitle(CharSequence charSequence) {
        if (!TextUtils.isEmpty(charSequence)) {
            if (this.mTitleTextView == null) {
                Context context = getContext();
                this.mTitleTextView = new TextView(context);
                LayoutParams layoutParamsGenerateDefaultLayoutParams = generateDefaultLayoutParams();
                layoutParamsGenerateDefaultLayoutParams.bottomMargin = this.mTitleMarginBottom;
                layoutParamsGenerateDefaultLayoutParams.gravity = 8388613 | (this.mButtonGravity & 112);
                this.mTitleTextView.setLayoutParams(layoutParamsGenerateDefaultLayoutParams);
                this.mTitleTextView.setSingleLine();
                this.mTitleTextView.setEllipsize(TextUtils.TruncateAt.END);
                int i = this.mTitleTextAppearance;
                if (i != 0) {
                    this.mTitleTextView.setTextAppearance(context, i);
                }
                int i2 = this.mTitleTextColor;
                if (i2 != 0) {
                    this.mTitleTextView.setTextColor(i2);
                }
                if (this.mTitleType == 1) {
                    this.mTitleTextView.setTextSize(0, ColorChangeTextUtil.getSuitableFontSize(this.mTitleTextView.getTextSize(), getContext().getResources().getConfiguration().fontScale, 2));
                }
            }
            if (this.mTitleTextView.getParent() == null) {
                addSystemView(this.mTitleTextView);
                updateChildVisibilityForExpandedActionView(this.mTitleTextView);
            }
        } else {
            TextView textView = this.mTitleTextView;
            if (textView != null && textView.getParent() != null) {
                removeView(this.mTitleTextView);
            }
        }
        if (this.mTitleTextView != null) {
            if (Build.VERSION.SDK_INT >= 17) {
                this.mTitleTextView.setTextAlignment(5);
            }
            this.mTitleTextView.setText(charSequence);
            this.mTitleTextSize = this.mTitleTextView.getTextSize();
        }
        this.mTitleText = charSequence;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public CharSequence getSubtitle() {
        return this.mSubtitleText;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setSubtitle(int i) {
        setSubtitle(getContext().getText(i));
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setSubtitle(CharSequence charSequence) {
        if (!TextUtils.isEmpty(charSequence)) {
            if (this.mSubtitleTextView == null) {
                Context context = getContext();
                this.mSubtitleTextView = new TextView(context);
                this.mSubtitleTextView.setSingleLine();
                this.mSubtitleTextView.setEllipsize(TextUtils.TruncateAt.END);
                int i = this.mSubtitleTextAppearance;
                if (i != 0) {
                    this.mSubtitleTextView.setTextAppearance(context, i);
                }
                int i2 = this.mSubtitleTextColor;
                if (i2 != 0) {
                    this.mSubtitleTextView.setTextColor(i2);
                }
            }
            if (this.mSubtitleTextView.getParent() == null) {
                addSystemView(this.mSubtitleTextView);
                updateChildVisibilityForExpandedActionView(this.mSubtitleTextView);
            }
        } else {
            TextView textView = this.mSubtitleTextView;
            if (textView != null && textView.getParent() != null) {
                removeView(this.mSubtitleTextView);
            }
        }
        if (this.mSubtitleTextView != null) {
            if (Build.VERSION.SDK_INT >= 17) {
                this.mSubtitleTextView.setTextAlignment(5);
            }
            this.mSubtitleTextView.setText(charSequence);
        }
        this.mSubtitleText = charSequence;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setTitleTextAppearance(Context context, int i) {
        this.mTitleTextAppearance = i;
        TextView textView = this.mTitleTextView;
        if (textView != null) {
            textView.setTextAppearance(context, i);
            if (this.mTitleType == 1) {
                this.mTitleTextView.setTextSize(0, ColorChangeTextUtil.getSuitableFontSize(this.mTitleTextView.getTextSize(), getContext().getResources().getConfiguration().fontScale, 2));
            }
            this.mTextMaxSize = this.mTitleTextView.getTextSize();
            this.mTitleTextSize = this.mTitleTextView.getTextSize();
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setSubtitleTextAppearance(Context context, int i) {
        this.mSubtitleTextAppearance = i;
        TextView textView = this.mSubtitleTextView;
        if (textView != null) {
            textView.setTextAppearance(context, i);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setTitleTextColor(int i) {
        this.mTitleTextColor = i;
        TextView textView = this.mTitleTextView;
        if (textView != null) {
            textView.setTextColor(i);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setSubtitleTextColor(int i) {
        this.mSubtitleTextColor = i;
        TextView textView = this.mSubtitleTextView;
        if (textView != null) {
            textView.setTextColor(i);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    @Nullable
    public CharSequence getNavigationContentDescription() {
        ImageButton imageButton = this.mNavButtonView;
        if (imageButton != null) {
            return imageButton.getContentDescription();
        }
        return null;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setNavigationContentDescription(int i) {
        setNavigationContentDescription(i != 0 ? getContext().getText(i) : null);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setNavigationContentDescription(@Nullable CharSequence charSequence) {
        if (!TextUtils.isEmpty(charSequence)) {
            ensureNavButtonView();
        }
        ImageButton imageButton = this.mNavButtonView;
        if (imageButton != null) {
            imageButton.setContentDescription(charSequence);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setNavigationIcon(int i) {
        setNavigationIcon(this.mTintManager.getDrawable(i));
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setNavigationIcon(@Nullable Drawable drawable) {
        if (drawable != null) {
            ensureNavButtonView();
            if (this.mNavButtonView.getParent() == null) {
                addSystemView(this.mNavButtonView);
                updateChildVisibilityForExpandedActionView(this.mNavButtonView);
            }
        } else {
            ImageButton imageButton = this.mNavButtonView;
            if (imageButton != null && imageButton.getParent() != null) {
                removeView(this.mNavButtonView);
            }
        }
        ImageButton imageButton2 = this.mNavButtonView;
        if (imageButton2 != null) {
            imageButton2.setImageDrawable(drawable);
        }
    }

    @Override // androidx.appcompat.widget.Toolbar
    @Nullable
    public Drawable getNavigationIcon() {
        ImageButton imageButton = this.mNavButtonView;
        if (imageButton != null) {
            return imageButton.getDrawable();
        }
        return null;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setNavigationOnClickListener(View.OnClickListener onClickListener) {
        ensureNavButtonView();
        this.mNavButtonView.setOnClickListener(onClickListener);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public Menu getMenu() {
        ensureMenu();
        return this.mMenuView.getMenu();
    }

    private void ensureMenu() {
        ensureMenuView();
        if (this.mMenuView.peekMenu() == null) {
            MenuBuilder menuBuilder = (MenuBuilder) this.mMenuView.getMenu();
            if (this.mExpandedMenuPresenter == null) {
                this.mExpandedMenuPresenter = new ExpandedActionViewMenuPresenter();
            }
            this.mMenuView.setExpandedActionViewsExclusive(true);
            menuBuilder.addMenuPresenter(this.mExpandedMenuPresenter, this.mPopupContext);
        }
    }

    private void ensureMenuView() {
        if (this.mMenuView == null) {
            this.mMenuView = new ColorActionMenuViewV6(getContext());
            this.mMenuView.setPopupTheme(this.mPopupTheme);
            this.mMenuView.setOnMenuItemClickListener(this.mMenuViewItemClickListener);
            this.mMenuView.setMenuCallbacks(this.mActionMenuPresenterCallback, this.mMenuBuilderCallback);
            ColorDarkModeUtil.setForceDarkAllow(this.mMenuView, false);
            LayoutParams layoutParamsGenerateDefaultLayoutParams = generateDefaultLayoutParams();
            if (this.mIsTitleCenterStyle) {
                layoutParamsGenerateDefaultLayoutParams.width = -1;
            } else {
                layoutParamsGenerateDefaultLayoutParams.width = -2;
            }
            layoutParamsGenerateDefaultLayoutParams.gravity = 8388613 | (this.mButtonGravity & 112);
            this.mMenuView.setLayoutParams(layoutParamsGenerateDefaultLayoutParams);
            addSystemView(this.mMenuView);
        }
    }

    private MenuInflater getMenuInflater() {
        return new SupportMenuInflater(getContext());
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void inflateMenu(int i) {
        getMenuInflater().inflate(i, getMenu());
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setOnMenuItemClickListener(androidx.appcompat.widget.Toolbar.OnMenuItemClickListener onMenuItemClickListener) {
        this.mOnMenuItemClickListener = onMenuItemClickListener;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setContentInsetsRelative(int i, int i2) {
        this.mContentInsets.setRelative(i, i2);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public int getContentInsetStart() {
        return this.mContentInsets.getStart();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public int getContentInsetEnd() {
        return this.mContentInsets.getEnd();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setContentInsetsAbsolute(int i, int i2) {
        this.mContentInsets.setAbsolute(i, i2);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public int getContentInsetLeft() {
        return this.mContentInsets.getLeft();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public int getContentInsetRight() {
        return this.mContentInsets.getRight();
    }

    private void ensureNavButtonView() {
        if (this.mNavButtonView == null) {
            this.mNavButtonView = new ImageButton(getContext(), null, R.attr.toolbarNavigationButtonStyle);
            LayoutParams layoutParamsGenerateDefaultLayoutParams = generateDefaultLayoutParams();
            layoutParamsGenerateDefaultLayoutParams.gravity = 8388611 | (this.mButtonGravity & 112);
            this.mNavButtonView.setLayoutParams(layoutParamsGenerateDefaultLayoutParams);
            this.mNavButtonView.setBackgroundResource(R.drawable.color_toolbar_menu_bg);
            ColorDarkModeUtil.setForceDarkAllow(this.mNavButtonView, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureCollapseButtonView() {
        if (this.mCollapseButtonView == null) {
            this.mCollapseButtonView = new ImageButton(getContext(), null, R.attr.toolbarNavigationButtonStyle);
            this.mCollapseButtonView.setImageDrawable(this.mCollapseIcon);
            this.mCollapseButtonView.setContentDescription(this.mCollapseDescription);
            LayoutParams layoutParamsGenerateDefaultLayoutParams = generateDefaultLayoutParams();
            layoutParamsGenerateDefaultLayoutParams.gravity = 8388611 | (this.mButtonGravity & 112);
            layoutParamsGenerateDefaultLayoutParams.mViewType = 2;
            this.mCollapseButtonView.setLayoutParams(layoutParamsGenerateDefaultLayoutParams);
            this.mCollapseButtonView.setOnClickListener(new View.OnClickListener() { // from class: color.support.v7.widget.Toolbar.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Toolbar.this.collapseActionView();
                }
            });
        }
    }

    private void addSystemView(View view) {
        LayoutParams layoutParamsGenerateLayoutParams;
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams == null) {
            layoutParamsGenerateLayoutParams = generateDefaultLayoutParams();
        } else if (!checkLayoutParams(layoutParams)) {
            layoutParamsGenerateLayoutParams = generateLayoutParams(layoutParams);
        } else {
            layoutParamsGenerateLayoutParams = (LayoutParams) layoutParams;
        }
        layoutParamsGenerateLayoutParams.mViewType = 1;
        addView(view, layoutParamsGenerateLayoutParams);
    }

    private void postShowOverflowMenu() {
        removeCallbacks(this.mShowOverflowMenuRunnable);
        post(this.mShowOverflowMenuRunnable);
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(this.mShowOverflowMenuRunnable);
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = MotionEventCompat.getActionMasked(motionEvent);
        if (actionMasked == 0) {
            this.mEatingTouch = false;
        }
        if (!this.mEatingTouch) {
            boolean zOnTouchEvent = super.onTouchEvent(motionEvent);
            if (actionMasked == 0 && !zOnTouchEvent) {
                this.mEatingTouch = true;
            }
        }
        if (actionMasked == 1 || actionMasked == 3) {
            this.mEatingTouch = false;
        }
        return true;
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.View
    public boolean onHoverEvent(MotionEvent motionEvent) {
        int actionMasked = MotionEventCompat.getActionMasked(motionEvent);
        if (actionMasked == 9) {
            this.mEatingHover = false;
        }
        if (!this.mEatingHover) {
            boolean zOnHoverEvent = super.onHoverEvent(motionEvent);
            if (actionMasked == 9 && !zOnHoverEvent) {
                this.mEatingHover = true;
            }
        }
        if (actionMasked == 10 || actionMasked == 3) {
            this.mEatingHover = false;
        }
        return true;
    }

    private void measureChildConstrained(View view, int i, int i2, int i3, int i4, int i5) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        int childMeasureSpec = getChildMeasureSpec(i, getPaddingLeft() + getPaddingRight() + marginLayoutParams.leftMargin + marginLayoutParams.rightMargin + i2, marginLayoutParams.width);
        int childMeasureSpec2 = getChildMeasureSpec(i3, getPaddingTop() + getPaddingBottom() + marginLayoutParams.topMargin + marginLayoutParams.bottomMargin + i4, marginLayoutParams.height);
        int mode = View.MeasureSpec.getMode(childMeasureSpec2);
        if (mode != 1073741824 && i5 >= 0) {
            if (mode != 0) {
                i5 = Math.min(View.MeasureSpec.getSize(childMeasureSpec2), i5);
            }
            childMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(i5, CommonConst.MATCH_OPPO_FREEZE_APP);
        }
        view.measure(childMeasureSpec, childMeasureSpec2);
    }

    private int measureChildCollapseMargins(View view, int i, int i2, int i3, int i4, int[] iArr) {
        int childMeasureSpec;
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        boolean z = false;
        int i5 = marginLayoutParams.leftMargin - iArr[0];
        int i6 = marginLayoutParams.rightMargin - iArr[1];
        int iMax = Math.max(0, i5) + Math.max(0, i6);
        iArr[0] = Math.max(0, -i5);
        iArr[1] = Math.max(0, -i6);
        if ((marginLayoutParams instanceof LayoutParams) && ((LayoutParams) marginLayoutParams).mTypeSearch && this.mHasSearchViewFlag) {
            z = true;
        }
        if (z) {
            childMeasureSpec = getChildMeasureSpec(i, getContentInsetStart() + iMax + getContentInsetStart(), marginLayoutParams.width);
        } else {
            childMeasureSpec = getChildMeasureSpec(i, getPaddingLeft() + getPaddingRight() + iMax + i2, marginLayoutParams.width);
        }
        view.measure(childMeasureSpec, getChildMeasureSpec(i3, getPaddingTop() + getPaddingBottom() + marginLayoutParams.topMargin + marginLayoutParams.bottomMargin + i4, marginLayoutParams.height));
        return z ? iMax : view.getMeasuredWidth() + iMax;
    }

    private boolean shouldCollapse() {
        if (!this.mCollapsible) {
            return false;
        }
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (shouldLayout(childAt) && childAt.getMeasuredWidth() > 0 && childAt.getMeasuredHeight() > 0) {
                return false;
            }
        }
        return true;
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.View
    protected void onMeasure(int i, int i2) {
        char c;
        char c2;
        int measuredWidth;
        int iMax;
        int iCombineMeasuredStates;
        int measuredWidth2;
        int i3;
        int iCombineMeasuredStates2;
        int iMax2;
        int measuredHeight;
        char c3;
        char c4;
        int measuredWidth3;
        int iCombineMeasuredStates3;
        int iMax3;
        int iCombineMeasuredStates4;
        int measuredHeight2;
        int iMax4;
        int iCombineMeasuredStates5;
        boolean z = ViewCompat.getLayoutDirection(this) == 1;
        if (this.mIsTitleCenterStyle) {
            int[] iArr = this.mTempMargins;
            if (ViewUtils.isLayoutRtl(this)) {
                c4 = 1;
                c3 = 0;
            } else {
                c3 = 1;
                c4 = 0;
            }
            int contentInsetStart = getContentInsetStart();
            int iMax5 = Math.max(contentInsetStart, 0) + 0;
            iArr[c4] = Math.max(0, contentInsetStart - 0);
            if (shouldLayout(this.mMenuView)) {
                changeToolbarPadding((MenuBuilder) this.mMenuView.getMenu(), z);
                measureChildConstrained(this.mMenuView, i, 0, i2, 0, this.mMaxButtonHeight);
                measuredWidth3 = this.mMenuView.getMeasuredWidth() + getHorizontalMargins(this.mMenuView);
                iMax3 = Math.max(0, this.mMenuView.getMeasuredHeight() + getVerticalMargins(this.mMenuView));
                iCombineMeasuredStates3 = View.combineMeasuredStates(0, ViewCompat.getMeasuredState(this.mMenuView));
            } else {
                measuredWidth3 = 0;
                iCombineMeasuredStates3 = 0;
                iMax3 = 0;
            }
            int contentInsetEnd = getContentInsetEnd();
            int iMax6 = iMax5 + Math.max(contentInsetEnd, measuredWidth3);
            iArr[c3] = Math.max(0, contentInsetEnd - measuredWidth3);
            if (shouldLayout(this.mExpandedActionView)) {
                iMax6 += measureChildCollapseMargins(this.mExpandedActionView, i, iMax6, i2, 0, iArr);
                iMax3 = Math.max(iMax3, this.mExpandedActionView.getMeasuredHeight() + getVerticalMargins(this.mExpandedActionView));
                iCombineMeasuredStates3 = View.combineMeasuredStates(iCombineMeasuredStates3, ViewCompat.getMeasuredState(this.mExpandedActionView));
            }
            int iCombineMeasuredStates6 = iCombineMeasuredStates3;
            int iMax7 = iMax3;
            int i4 = 0;
            for (int childCount = getChildCount(); i4 < childCount; childCount = childCount) {
                View childAt = getChildAt(i4);
                if (((LayoutParams) childAt.getLayoutParams()).mViewType == 0 && shouldLayout(childAt)) {
                    iMax6 += measureChildCollapseMargins(childAt, i, iMax6, i2, 0, iArr);
                    iMax7 = Math.max(iMax7, childAt.getMeasuredHeight() + getVerticalMargins(childAt));
                    iCombineMeasuredStates6 = View.combineMeasuredStates(iCombineMeasuredStates6, ViewCompat.getMeasuredState(childAt));
                } else {
                    iMax7 = iMax7;
                }
                i4++;
            }
            int i5 = iMax7;
            int i6 = this.mTitleMarginTop + this.mTitleMarginBottom;
            int i7 = this.mTitleMarginStart;
            int i8 = this.mTitleMarginEnd;
            if (shouldLayout(this.mTitleTextView)) {
                this.mTitleTextView.getLayoutParams().width = -2;
                this.mTitleTextView.setTextSize(0, this.mTitleTextSize);
                measureChildCollapseMargins(this.mTitleTextView, i, 0, i2, i6, iArr);
                int measuredWidth4 = this.mTitleTextView.getMeasuredWidth() + getHorizontalMargins(this.mTitleTextView);
                measuredHeight2 = this.mTitleTextView.getMeasuredHeight() + getVerticalMargins(this.mTitleTextView);
                iCombineMeasuredStates4 = View.combineMeasuredStates(iCombineMeasuredStates6, ViewCompat.getMeasuredState(this.mTitleTextView));
                iMax4 = measuredWidth4;
            } else {
                iCombineMeasuredStates4 = iCombineMeasuredStates6;
                measuredHeight2 = 0;
                iMax4 = 0;
            }
            if (shouldLayout(this.mSubtitleTextView)) {
                this.mSubtitleTextView.getLayoutParams().width = -2;
                iMax4 = Math.max(iMax4, measureChildCollapseMargins(this.mSubtitleTextView, i, 0, i2, measuredHeight2 + i6, iArr));
                iCombineMeasuredStates5 = View.combineMeasuredStates(iCombineMeasuredStates4, ViewCompat.getMeasuredState(this.mSubtitleTextView));
            } else {
                iCombineMeasuredStates5 = iCombineMeasuredStates4;
            }
            int iMax8 = Math.max(i5, measuredHeight2);
            int paddingLeft = iMax6 + iMax4 + getPaddingLeft() + getPaddingRight();
            int paddingTop = iMax8 + getPaddingTop() + getPaddingBottom();
            int iResolveSizeAndState = ViewCompat.resolveSizeAndState(Math.max(paddingLeft, getSuggestedMinimumWidth()), i, (-16777216) & iCombineMeasuredStates5);
            int iResolveSizeAndState2 = ViewCompat.resolveSizeAndState(Math.max(paddingTop, getSuggestedMinimumHeight()), i2, iCombineMeasuredStates5 << 16);
            if (this.mIsShowDivider) {
                iResolveSizeAndState2 += this.mDividerHelper.getCurrentHeight();
            }
            if (shouldCollapse()) {
                iResolveSizeAndState2 = 0;
            }
            setMeasuredDimension(iResolveSizeAndState, iResolveSizeAndState2);
            calculateTitlePosition(this.mTitlePosition);
            int[] iArr2 = this.mTitlePosition;
            int i9 = iArr2[1] - iArr2[0];
            if (shouldLayout(this.mTitleTextView)) {
                int measuredWidth5 = this.mTitleTextView.getMeasuredWidth();
                int[] iArr3 = this.mTitlePosition;
                if (measuredWidth5 > iArr3[1] - iArr3[0]) {
                    measureChildCollapseMargins(this.mTitleTextView, View.MeasureSpec.makeMeasureSpec(i9, Integer.MIN_VALUE), 0, i2, i6, iArr);
                }
            }
            if (shouldLayout(this.mSubtitleTextView)) {
                int measuredWidth6 = this.mSubtitleTextView.getMeasuredWidth();
                int[] iArr4 = this.mTitlePosition;
                if (measuredWidth6 > iArr4[1] - iArr4[0]) {
                    measureChildCollapseMargins(this.mSubtitleTextView, View.MeasureSpec.makeMeasureSpec(i9, Integer.MIN_VALUE), 0, i2, measuredHeight2 + i6, iArr);
                    return;
                }
                return;
            }
            return;
        }
        int[] iArr5 = this.mTempMargins;
        if (ViewUtils.isLayoutRtl(this)) {
            c2 = 1;
            c = 0;
        } else {
            c = 1;
            c2 = 0;
        }
        if (shouldLayout(this.mNavButtonView)) {
            measureChildConstrained(this.mNavButtonView, i, 0, i2, 0, this.mMaxButtonHeight);
            measuredWidth = this.mNavButtonView.getMeasuredWidth() + getHorizontalMargins(this.mNavButtonView);
            iMax = Math.max(0, this.mNavButtonView.getMeasuredHeight() + getVerticalMargins(this.mNavButtonView));
            iCombineMeasuredStates = View.combineMeasuredStates(0, ViewCompat.getMeasuredState(this.mNavButtonView));
        } else {
            measuredWidth = 0;
            iMax = 0;
            iCombineMeasuredStates = 0;
        }
        if (shouldLayout(this.mCollapseButtonView)) {
            measureChildConstrained(this.mCollapseButtonView, i, 0, i2, 0, this.mMaxButtonHeight);
            measuredWidth = this.mCollapseButtonView.getMeasuredWidth() + getHorizontalMargins(this.mCollapseButtonView);
            iMax = Math.max(iMax, this.mCollapseButtonView.getMeasuredHeight() + getVerticalMargins(this.mCollapseButtonView));
            iCombineMeasuredStates = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(this.mCollapseButtonView));
        }
        int contentInsetStart2 = getContentInsetStart();
        int iMax9 = 0 + Math.max(contentInsetStart2, measuredWidth);
        iArr5[c2] = Math.max(0, contentInsetStart2 - measuredWidth);
        if (shouldLayout(this.mMenuView)) {
            changeToolbarPadding((MenuBuilder) this.mMenuView.getMenu(), z);
            measureChildConstrained(this.mMenuView, i, iMax9, i2, 0, this.mMaxButtonHeight);
            measuredWidth2 = this.mMenuView.getMeasuredWidth() + getHorizontalMargins(this.mMenuView);
            iMax = Math.max(iMax, this.mMenuView.getMeasuredHeight() + getVerticalMargins(this.mMenuView));
            iCombineMeasuredStates = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(this.mMenuView));
        } else {
            measuredWidth2 = 0;
        }
        int contentInsetEnd2 = getContentInsetEnd();
        int iMax10 = iMax9 + Math.max(contentInsetEnd2, measuredWidth2);
        iArr5[c] = Math.max(0, contentInsetEnd2 - measuredWidth2);
        if (shouldLayout(this.mExpandedActionView)) {
            iMax10 += measureChildCollapseMargins(this.mExpandedActionView, i, iMax10, i2, 0, iArr5);
            iMax = Math.max(iMax, this.mExpandedActionView.getMeasuredHeight() + getVerticalMargins(this.mExpandedActionView));
            iCombineMeasuredStates = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(this.mExpandedActionView));
        }
        if (shouldLayout(this.mLogoView)) {
            iMax10 += measureChildCollapseMargins(this.mLogoView, i, iMax10, i2, 0, iArr5);
            iMax = Math.max(iMax, this.mLogoView.getMeasuredHeight() + getVerticalMargins(this.mLogoView));
            iCombineMeasuredStates = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(this.mLogoView));
        }
        int childCount2 = getChildCount();
        int iMeasureChildCollapseMargins = iMax10;
        for (int i10 = 0; i10 < childCount2; i10++) {
            View childAt2 = getChildAt(i10);
            if (((LayoutParams) childAt2.getLayoutParams()).mViewType == 0 && shouldLayout(childAt2)) {
                iMeasureChildCollapseMargins += measureChildCollapseMargins(childAt2, i, iMeasureChildCollapseMargins, i2, 0, iArr5);
                iMax = Math.max(iMax, childAt2.getMeasuredHeight() + getVerticalMargins(childAt2));
                iCombineMeasuredStates = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(childAt2));
            }
        }
        int i11 = this.mTitleMarginTop + this.mTitleMarginBottom;
        int i12 = this.mTitleMarginStart + this.mTitleMarginEnd;
        if (shouldLayout(this.mTitleTextView)) {
            this.mTitleTextView.getLayoutParams().width = -1;
            this.mTitleTextView.setTextSize(0, this.mTitleTextSize);
            i3 = 0;
            measureChildCollapseMargins(this.mTitleTextView, i, iMeasureChildCollapseMargins + i12, i2, i11, iArr5);
            int measuredWidth7 = this.mTitleTextView.getMeasuredWidth() + getHorizontalMargins(this.mTitleTextView);
            measuredHeight = this.mTitleTextView.getMeasuredHeight() + getVerticalMargins(this.mTitleTextView);
            iCombineMeasuredStates2 = View.combineMeasuredStates(iCombineMeasuredStates, ViewCompat.getMeasuredState(this.mTitleTextView));
            iMax2 = measuredWidth7;
        } else {
            i3 = 0;
            iCombineMeasuredStates2 = iCombineMeasuredStates;
            iMax2 = 0;
            measuredHeight = 0;
        }
        if (shouldLayout(this.mSubtitleTextView)) {
            this.mSubtitleTextView.getLayoutParams().width = -1;
            iMax2 = Math.max(iMax2, measureChildCollapseMargins(this.mSubtitleTextView, i, iMeasureChildCollapseMargins + i12, i2, measuredHeight + i11, iArr5));
            measuredHeight += this.mSubtitleTextView.getMeasuredHeight() + getVerticalMargins(this.mSubtitleTextView);
            iCombineMeasuredStates2 = View.combineMeasuredStates(iCombineMeasuredStates2, ViewCompat.getMeasuredState(this.mSubtitleTextView));
        }
        int iMax11 = Math.max(iMax, measuredHeight);
        int paddingLeft2 = iMeasureChildCollapseMargins + iMax2 + getPaddingLeft() + getPaddingRight();
        int paddingTop2 = iMax11 + getPaddingTop() + getPaddingBottom();
        int iResolveSizeAndState3 = ViewCompat.resolveSizeAndState(Math.max(paddingLeft2, getSuggestedMinimumWidth()), i, (-16777216) & iCombineMeasuredStates2);
        int iResolveSizeAndState4 = ViewCompat.resolveSizeAndState(Math.max(paddingTop2, getSuggestedMinimumHeight()), i2, iCombineMeasuredStates2 << 16);
        if (this.mIsShowDivider) {
            iResolveSizeAndState4 += this.mDividerHelper.getCurrentHeight();
        }
        int i13 = iResolveSizeAndState4;
        if (shouldCollapse()) {
            i13 = i3;
        }
        setMeasuredDimension(iResolveSizeAndState3, i13);
    }

    private void changeToolbarPadding(MenuBuilder menuBuilder, boolean z) {
        if (menuBuilder == null) {
            return;
        }
        if (menuBuilder.getNonActionItems().isEmpty()) {
            if (z) {
                setPadding(this.mToolbarNormalPadding, getPaddingTop(), this.mToolbarNormalPadding, getPaddingBottom());
                return;
            } else {
                setPadding(this.mToolbarNormalPadding, getPaddingTop(), this.mToolbarNormalPadding, getPaddingBottom());
                return;
            }
        }
        if (z) {
            setPadding(this.mToolbarOverFlowPadding, getPaddingTop(), getPaddingRight(), getPaddingBottom());
        } else {
            setPadding(getPaddingLeft(), getPaddingTop(), this.mToolbarOverFlowPadding, getPaddingBottom());
        }
    }

    private void calculateTitlePosition(int[] iArr) {
        int measuredWidth;
        int measuredWidth2;
        boolean z = ViewCompat.getLayoutDirection(this) == 1;
        int dimensionPixelSize = getResources().getDimensionPixelSize(R.dimen.color_actionbar_menuitemview_item_spacing);
        iArr[0] = Math.max(this.mContentInsets.getLeft(), getPaddingLeft());
        iArr[1] = getMeasuredWidth() - Math.max(this.mContentInsets.getRight(), getPaddingRight());
        if (!shouldLayout(this.mMenuView) || this.mMenuView.getChildCount() == 0) {
            return;
        }
        if (this.mMenuView.getChildCount() == 1) {
            measuredWidth2 = this.mMenuView.getChildAt(0).getMeasuredWidth() + dimensionPixelSize + 0;
            measuredWidth = 0;
        } else {
            measuredWidth = this.mMenuView.getChildAt(0).getMeasuredWidth() + dimensionPixelSize + 0;
            int measuredWidth3 = 0;
            for (int i = 1; i < this.mMenuView.getChildCount(); i++) {
                measuredWidth3 += this.mMenuView.getChildAt(i).getMeasuredWidth() + dimensionPixelSize;
            }
            measuredWidth2 = measuredWidth3;
        }
        if (z) {
            iArr[0] = iArr[0] + measuredWidth2;
            iArr[1] = iArr[1] - measuredWidth;
        } else {
            iArr[0] = iArr[0] + measuredWidth;
            iArr[1] = iArr[1] - measuredWidth2;
        }
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0285 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:101:0x0287 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:102:0x0289  */
    /* JADX WARN: Code duplicated, block: B:103:0x028d  */
    /* JADX WARN: Code duplicated, block: B:106:0x02a1  */
    /* JADX WARN: Code duplicated, block: B:107:0x02c5  */
    /* JADX WARN: Code duplicated, block: B:109:0x02c8  */
    /* JADX WARN: Code duplicated, block: B:110:0x02ee  */
    /* JADX WARN: Code duplicated, block: B:112:0x02f1  */
    /* JADX WARN: Code duplicated, block: B:113:0x02f7 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:114:0x02f9  */
    /* JADX WARN: Code duplicated, block: B:115:0x02fd  */
    /* JADX WARN: Code duplicated, block: B:118:0x0311  */
    /* JADX WARN: Code duplicated, block: B:119:0x0334  */
    /* JADX WARN: Code duplicated, block: B:121:0x0337  */
    /* JADX WARN: Code duplicated, block: B:122:0x035b  */
    /* JADX WARN: Code duplicated, block: B:124:0x035e  */
    /* JADX WARN: Code duplicated, block: B:127:0x0372  */
    /* JADX WARN: Code duplicated, block: B:129:0x0375  */
    /* JADX WARN: Code duplicated, block: B:131:0x0383  */
    /* JADX WARN: Code duplicated, block: B:136:0x03a4  */
    /* JADX WARN: Code duplicated, block: B:139:0x03bb  */
    /* JADX WARN: Code duplicated, block: B:141:0x03c0 A[LOOP:4: B:140:0x03be->B:141:0x03c0, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:144:0x03df  */
    /* JADX WARN: Code duplicated, block: B:146:0x03e2  */
    /* JADX WARN: Code duplicated, block: B:148:0x03f0  */
    /* JADX WARN: Code duplicated, block: B:153:0x0410  */
    /* JADX WARN: Code duplicated, block: B:156:0x0423  */
    /* JADX WARN: Code duplicated, block: B:158:0x0427 A[LOOP:3: B:157:0x0425->B:158:0x0427, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:162:0x0452 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:163:0x0454  */
    /* JADX WARN: Code duplicated, block: B:164:0x0458  */
    /* JADX WARN: Code duplicated, block: B:167:0x0461 A[LOOP:2: B:166:0x045f->B:167:0x0461, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:19:0x0062 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:20:0x0064  */
    /* JADX WARN: Code duplicated, block: B:21:0x006b  */
    /* JADX WARN: Code duplicated, block: B:24:0x0079 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:25:0x007b  */
    /* JADX WARN: Code duplicated, block: B:26:0x0082  */
    /* JADX WARN: Code duplicated, block: B:29:0x00ba A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:30:0x00bc  */
    /* JADX WARN: Code duplicated, block: B:31:0x00c3  */
    /* JADX WARN: Code duplicated, block: B:34:0x00d1 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:35:0x00d3  */
    /* JADX WARN: Code duplicated, block: B:36:0x00da  */
    /* JADX WARN: Code duplicated, block: B:39:0x00ee  */
    /* JADX WARN: Code duplicated, block: B:40:0x0107  */
    /* JADX WARN: Code duplicated, block: B:42:0x010c  */
    /* JADX WARN: Code duplicated, block: B:43:0x0124  */
    /* JADX WARN: Code duplicated, block: B:48:0x0133 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:49:0x0135  */
    /* JADX WARN: Code duplicated, block: B:50:0x0138  */
    /* JADX WARN: Code duplicated, block: B:52:0x013c  */
    /* JADX WARN: Code duplicated, block: B:53:0x013f  */
    /* JADX WARN: Code duplicated, block: B:56:0x014f  */
    /* JADX WARN: Code duplicated, block: B:58:0x0157 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:65:0x0172  */
    /* JADX WARN: Code duplicated, block: B:67:0x0176  */
    /* JADX WARN: Code duplicated, block: B:69:0x0185  */
    /* JADX WARN: Code duplicated, block: B:70:0x018c  */
    /* JADX WARN: Code duplicated, block: B:72:0x0197  */
    /* JADX WARN: Code duplicated, block: B:74:0x01a5  */
    /* JADX WARN: Code duplicated, block: B:75:0x01b1  */
    /* JADX WARN: Code duplicated, block: B:78:0x01c2 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:79:0x01c4  */
    /* JADX WARN: Code duplicated, block: B:80:0x01cb  */
    /* JADX WARN: Code duplicated, block: B:82:0x01ce  */
    /* JADX WARN: Code duplicated, block: B:83:0x01d5  */
    /* JADX WARN: Code duplicated, block: B:86:0x01fd  */
    /* JADX WARN: Code duplicated, block: B:88:0x021d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:89:0x021f  */
    /* JADX WARN: Code duplicated, block: B:90:0x022a  */
    /* JADX WARN: Code duplicated, block: B:93:0x0242  */
    /* JADX WARN: Code duplicated, block: B:95:0x0265 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:96:0x0267  */
    /* JADX WARN: Code duplicated, block: B:97:0x0270  */
    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int iLayoutChildLeft;
        int iLayoutChildRight;
        int iMax;
        int iMin;
        boolean zShouldLayout;
        boolean zShouldLayout2;
        int measuredHeight;
        TextView textView;
        TextView textView2;
        LayoutParams layoutParams;
        LayoutParams layoutParams2;
        boolean z2;
        int i5;
        int i6;
        int paddingTop;
        int i7;
        int i8;
        int iMax2;
        int i9;
        int i10;
        char c;
        int i11;
        int i12;
        int i13;
        int measuredWidth;
        int measuredWidth2;
        int iMax3;
        int width;
        int i14;
        int measuredWidth3;
        int width2;
        int i15;
        int measuredWidth4;
        int width3;
        int i16;
        int iMax4;
        int i17;
        int size;
        int i18;
        int i19;
        int size2;
        int i20;
        int i21;
        int i22;
        int i23;
        int size3;
        int i24;
        ViewGroup.LayoutParams layoutParams3;
        int iLayoutChildRight2;
        int i25;
        ViewGroup.LayoutParams layoutParams4;
        int i26;
        boolean z3 = ViewCompat.getLayoutDirection(this) == 1;
        int width4 = getWidth();
        int height = getHeight() - (this.mIsShowDivider ? this.mDividerHelper.getCurrentHeight() : 0);
        int paddingLeft = getPaddingLeft();
        int paddingRight = getPaddingRight();
        int paddingTop2 = getPaddingTop();
        int paddingBottom = getPaddingBottom();
        int i27 = width4 - paddingRight;
        int[] iArr = this.mTempMargins;
        iArr[1] = 0;
        iArr[0] = 0;
        int minimumHeightCompat = getMinimumHeightCompat();
        if (shouldLayout(this.mNavButtonView)) {
            if (z3) {
                iLayoutChildRight = layoutChildRight(this.mNavButtonView, i27, iArr, minimumHeightCompat);
                iLayoutChildLeft = paddingLeft;
            } else {
                iLayoutChildLeft = layoutChildLeft(this.mNavButtonView, paddingLeft, iArr, minimumHeightCompat);
            }
            if (shouldLayout(this.mCollapseButtonView)) {
                if (z3) {
                    iLayoutChildRight = layoutChildRight(this.mCollapseButtonView, iLayoutChildRight, iArr, minimumHeightCompat);
                } else {
                    iLayoutChildLeft = layoutChildLeft(this.mCollapseButtonView, iLayoutChildLeft, iArr, minimumHeightCompat);
                }
            }
            if (shouldLayout(this.mMenuView)) {
                if (z3) {
                    iLayoutChildLeft = layoutChildLeft(this.mMenuView, iLayoutChildLeft, iArr, minimumHeightCompat);
                } else {
                    iLayoutChildRight = layoutChildRight(this.mMenuView, iLayoutChildRight, iArr, minimumHeightCompat);
                }
            }
            iArr[0] = Math.max(0, getContentInsetLeft() - iLayoutChildLeft);
            iArr[1] = Math.max(0, getContentInsetRight() - (i27 - iLayoutChildRight));
            iMax = Math.max(iLayoutChildLeft, getContentInsetLeft());
            iMin = Math.min(iLayoutChildRight, i27 - getContentInsetRight());
            if (shouldLayout(this.mExpandedActionView)) {
                if (z3) {
                    iMin = layoutChildRight(this.mExpandedActionView, iMin, iArr, minimumHeightCompat);
                } else {
                    iMax = layoutChildLeft(this.mExpandedActionView, iMax, iArr, minimumHeightCompat);
                }
            }
            if (shouldLayout(this.mLogoView)) {
                if (z3) {
                    iMin = layoutChildRight(this.mLogoView, iMin, iArr, minimumHeightCompat);
                } else {
                    iMax = layoutChildLeft(this.mLogoView, iMax, iArr, minimumHeightCompat);
                }
            }
            zShouldLayout = shouldLayout(this.mTitleTextView);
            zShouldLayout2 = shouldLayout(this.mSubtitleTextView);
            if (zShouldLayout) {
                LayoutParams layoutParams5 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                measuredHeight = layoutParams5.topMargin + this.mTitleTextView.getMeasuredHeight() + layoutParams5.bottomMargin + 0;
            } else {
                measuredHeight = 0;
            }
            if (zShouldLayout2) {
                LayoutParams layoutParams6 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                measuredHeight += layoutParams6.topMargin + this.mSubtitleTextView.getMeasuredHeight() + layoutParams6.bottomMargin;
            }
            if (!zShouldLayout || zShouldLayout2) {
                if (zShouldLayout) {
                    textView = this.mTitleTextView;
                } else {
                    textView = this.mSubtitleTextView;
                }
                if (zShouldLayout2) {
                    textView2 = this.mSubtitleTextView;
                } else {
                    textView2 = this.mTitleTextView;
                }
                layoutParams = (LayoutParams) textView.getLayoutParams();
                layoutParams2 = (LayoutParams) textView2.getLayoutParams();
                z2 = (!zShouldLayout && this.mTitleTextView.getMeasuredWidth() > 0) || (zShouldLayout2 && this.mSubtitleTextView.getMeasuredWidth() > 0);
                i5 = this.mGravity & 112;
                i6 = minimumHeightCompat;
                if (i5 == 48) {
                    paddingTop = getPaddingTop() + layoutParams.topMargin + this.mTitleMarginTop;
                } else if (i5 != 80) {
                    iMax4 = (((height - paddingTop2) - paddingBottom) - measuredHeight) / 2;
                    if (iMax4 < layoutParams.topMargin + this.mTitleMarginTop) {
                        iMax4 = layoutParams.topMargin + this.mTitleMarginTop;
                    } else {
                        i17 = (((height - paddingBottom) - measuredHeight) - iMax4) - paddingTop2;
                        if (i17 < layoutParams.bottomMargin + this.mTitleMarginBottom) {
                            iMax4 = Math.max(0, iMax4 - ((layoutParams2.bottomMargin + this.mTitleMarginBottom) - i17));
                        }
                    }
                    paddingTop = paddingTop2 + iMax4;
                } else {
                    paddingTop = (((height - paddingBottom) - layoutParams2.bottomMargin) - this.mTitleMarginBottom) - measuredHeight;
                }
                if (this.mIsTitleCenterStyle) {
                    if (zShouldLayout) {
                        measuredWidth = this.mTitleTextView.getMeasuredWidth();
                    } else {
                        measuredWidth = 0;
                    }
                    if (zShouldLayout2) {
                        measuredWidth2 = this.mSubtitleTextView.getMeasuredWidth();
                    } else {
                        measuredWidth2 = 0;
                    }
                    iMax3 = Math.max(measuredWidth, measuredWidth2);
                    width = getWidth() - (Math.max(this.mTitlePosition[0], getWidth() - this.mTitlePosition[1]) * 2);
                    int[] iArr2 = this.mTitlePosition;
                    i14 = iArr2[1] - iArr2[0];
                    if (zShouldLayout) {
                        LayoutParams layoutParams7 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                        measuredWidth4 = this.mTitleTextView.getMeasuredWidth();
                        width3 = (getWidth() - measuredWidth4) / 2;
                        i16 = width3 + measuredWidth4;
                        int measuredHeight2 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                        if (width < iMax3) {
                            if (measuredWidth4 >= i14) {
                                int[] iArr3 = this.mTitlePosition;
                                width3 = iArr3[0];
                                i16 = iArr3[1];
                            } else {
                                width3 = this.mTitlePosition[0] + ((i14 - measuredWidth4) / 2);
                                i16 = width3 + measuredWidth4;
                            }
                        }
                        this.mTitleTextView.layout(width3, paddingTop, i16, measuredHeight2);
                        paddingTop = measuredHeight2 + layoutParams7.bottomMargin;
                    }
                    if (zShouldLayout2) {
                        int i28 = paddingTop + ((LayoutParams) this.mSubtitleTextView.getLayoutParams()).topMargin;
                        measuredWidth3 = this.mSubtitleTextView.getMeasuredWidth();
                        width2 = (getWidth() - measuredWidth3) / 2;
                        i15 = width2 + measuredWidth3;
                        int measuredHeight3 = this.mSubtitleTextView.getMeasuredHeight() + i28;
                        if (width < iMax3) {
                            if (measuredWidth3 >= i14) {
                                int[] iArr4 = this.mTitlePosition;
                                width2 = iArr4[0];
                                i15 = iArr4[1];
                            } else {
                                width2 = this.mTitlePosition[0] + ((i14 - measuredWidth3) / 2);
                                i15 = width2 + measuredWidth3;
                            }
                        }
                        this.mSubtitleTextView.layout(width2, i28, i15, measuredHeight3);
                    }
                } else {
                    if (z3) {
                        if (z2) {
                            i11 = this.mTitleMarginStart;
                            c = 1;
                        } else {
                            c = 1;
                            i11 = 0;
                        }
                        int i29 = i11 - iArr[c];
                        iMin -= Math.max(0, i29);
                        iArr[c] = Math.max(0, -i29);
                        if (zShouldLayout) {
                            LayoutParams layoutParams8 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                            int measuredWidth5 = iMin - this.mTitleTextView.getMeasuredWidth();
                            int measuredHeight4 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                            this.mTitleTextView.layout(measuredWidth5, paddingTop, iMin, measuredHeight4);
                            i12 = measuredWidth5 - this.mTitleMarginEnd;
                            paddingTop = measuredHeight4 + layoutParams8.bottomMargin;
                        } else {
                            i12 = iMin;
                        }
                        if (zShouldLayout2) {
                            LayoutParams layoutParams9 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                            int i30 = paddingTop + layoutParams9.topMargin;
                            this.mSubtitleTextView.layout(iMin - this.mSubtitleTextView.getMeasuredWidth(), i30, iMin, this.mSubtitleTextView.getMeasuredHeight() + i30);
                            i13 = iMin - this.mTitleMarginEnd;
                            int i31 = layoutParams9.bottomMargin;
                        } else {
                            i13 = iMin;
                        }
                        if (z2) {
                            iMin = Math.min(i12, i13);
                        }
                    } else {
                        if (z2) {
                            i8 = this.mTitleMarginStart;
                            i7 = 0;
                        } else {
                            i7 = 0;
                            i8 = 0;
                        }
                        int i32 = i8 - iArr[i7];
                        iMax2 = iMax + Math.max(i7, i32);
                        iArr[i7] = Math.max(i7, -i32);
                        if (zShouldLayout) {
                            LayoutParams layoutParams10 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                            int measuredWidth6 = this.mTitleTextView.getMeasuredWidth() + iMax2;
                            int measuredHeight5 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                            this.mTitleTextView.layout(iMax2, paddingTop, measuredWidth6, measuredHeight5);
                            i9 = measuredWidth6 + this.mTitleMarginEnd;
                            paddingTop = measuredHeight5 + layoutParams10.bottomMargin;
                        } else {
                            i9 = iMax2;
                        }
                        if (zShouldLayout2) {
                            LayoutParams layoutParams11 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                            int i33 = paddingTop + layoutParams11.topMargin;
                            int measuredWidth7 = this.mSubtitleTextView.getMeasuredWidth() + iMax2;
                            this.mSubtitleTextView.layout(iMax2, i33, measuredWidth7, this.mSubtitleTextView.getMeasuredHeight() + i33);
                            i10 = measuredWidth7 + this.mTitleMarginEnd;
                            int i34 = layoutParams11.bottomMargin;
                        } else {
                            i10 = iMax2;
                        }
                        if (z2) {
                            iMax2 = Math.max(i9, i10);
                        }
                    }
                    addCustomViewsWithGravity(this.mTempViews, 3);
                    size = this.mTempViews.size();
                    if (this.mHasSearchViewFlag) {
                        i25 = 0;
                        while (i25 < size) {
                            layoutParams4 = this.mTempViews.get(i25).getLayoutParams();
                            if (layoutParams4 == null && (layoutParams4 instanceof LayoutParams) && ((LayoutParams) layoutParams4).mTypeSearch) {
                                iMax2 = layoutChildLeft(this.mTempViews.get(i25), getContentInsetLeft(), this.mSearchCollapsingMargins, 0);
                                i26 = i6;
                            } else {
                                i26 = i6;
                                iMax2 = layoutChildLeft(this.mTempViews.get(i25), iMax2, iArr, i26);
                            }
                            i25++;
                            i6 = i26;
                        }
                        i18 = i6;
                    } else {
                        i18 = i6;
                        for (i19 = 0; i19 < size; i19++) {
                            iMax2 = layoutChildLeft(this.mTempViews.get(i19), iMax2, iArr, i18);
                        }
                    }
                    addCustomViewsWithGravity(this.mTempViews, 5);
                    size2 = this.mTempViews.size();
                    if (this.mHasSearchViewFlag) {
                        for (i24 = 0; i24 < size2; i24++) {
                            layoutParams3 = this.mTempViews.get(i24).getLayoutParams();
                            if (layoutParams3 == null && (layoutParams3 instanceof LayoutParams) && ((LayoutParams) layoutParams3).mTypeSearch) {
                                iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), width4 - getContentInsetRight(), this.mSearchCollapsingMargins, 0);
                            } else {
                                iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), iMin, iArr, i18);
                            }
                            iMin = iLayoutChildRight2;
                        }
                        i20 = 0;
                    } else {
                        i20 = 0;
                        for (i21 = 0; i21 < size2; i21++) {
                            iMin = layoutChildRight(this.mTempViews.get(i21), iMin, iArr, i18);
                        }
                    }
                    addCustomViewsWithGravity(this.mTempViews, 1);
                    int viewListMeasuredWidth = getViewListMeasuredWidth(this.mTempViews, iArr);
                    i22 = (paddingLeft + (((width4 - paddingLeft) - paddingRight) / 2)) - (viewListMeasuredWidth / 2);
                    i23 = viewListMeasuredWidth + i22;
                    if (i22 >= iMax2) {
                        if (i23 > iMin) {
                            iMax2 = i22 - (i23 - iMin);
                        } else {
                            iMax2 = i22;
                        }
                    }
                    size3 = this.mTempViews.size();
                    while (i20 < size3) {
                        iMax2 = layoutChildLeft(this.mTempViews.get(i20), iMax2, iArr, i18);
                        i20++;
                    }
                    this.mTempViews.clear();
                }
            } else {
                width4 = width4;
                i6 = minimumHeightCompat;
                iMax = iMax;
            }
            iMax2 = iMax;
            addCustomViewsWithGravity(this.mTempViews, 3);
            size = this.mTempViews.size();
            if (this.mHasSearchViewFlag) {
                i25 = 0;
                while (i25 < size) {
                    layoutParams4 = this.mTempViews.get(i25).getLayoutParams();
                    if (layoutParams4 == null) {
                        i26 = i6;
                        iMax2 = layoutChildLeft(this.mTempViews.get(i25), iMax2, iArr, i26);
                    } else {
                        i26 = i6;
                        iMax2 = layoutChildLeft(this.mTempViews.get(i25), iMax2, iArr, i26);
                    }
                    i25++;
                    i6 = i26;
                }
                i18 = i6;
            } else {
                i18 = i6;
                while (i19 < size) {
                    iMax2 = layoutChildLeft(this.mTempViews.get(i19), iMax2, iArr, i18);
                }
            }
            addCustomViewsWithGravity(this.mTempViews, 5);
            size2 = this.mTempViews.size();
            if (this.mHasSearchViewFlag) {
                while (i24 < size2) {
                    layoutParams3 = this.mTempViews.get(i24).getLayoutParams();
                    if (layoutParams3 == null) {
                        iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), iMin, iArr, i18);
                    } else {
                        iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), iMin, iArr, i18);
                    }
                    iMin = iLayoutChildRight2;
                }
                i20 = 0;
            } else {
                i20 = 0;
                while (i21 < size2) {
                    iMin = layoutChildRight(this.mTempViews.get(i21), iMin, iArr, i18);
                }
            }
            addCustomViewsWithGravity(this.mTempViews, 1);
            int viewListMeasuredWidth2 = getViewListMeasuredWidth(this.mTempViews, iArr);
            i22 = (paddingLeft + (((width4 - paddingLeft) - paddingRight) / 2)) - (viewListMeasuredWidth2 / 2);
            i23 = viewListMeasuredWidth2 + i22;
            if (i22 >= iMax2) {
                if (i23 > iMin) {
                    iMax2 = i22 - (i23 - iMin);
                } else {
                    iMax2 = i22;
                }
            }
            size3 = this.mTempViews.size();
            while (i20 < size3) {
                iMax2 = layoutChildLeft(this.mTempViews.get(i20), iMax2, iArr, i18);
                i20++;
            }
            this.mTempViews.clear();
        }
        iLayoutChildLeft = paddingLeft;
        iLayoutChildRight = i27;
        if (shouldLayout(this.mCollapseButtonView)) {
            if (z3) {
                iLayoutChildRight = layoutChildRight(this.mCollapseButtonView, iLayoutChildRight, iArr, minimumHeightCompat);
            } else {
                iLayoutChildLeft = layoutChildLeft(this.mCollapseButtonView, iLayoutChildLeft, iArr, minimumHeightCompat);
            }
        }
        if (shouldLayout(this.mMenuView)) {
            if (z3) {
                iLayoutChildLeft = layoutChildLeft(this.mMenuView, iLayoutChildLeft, iArr, minimumHeightCompat);
            } else {
                iLayoutChildRight = layoutChildRight(this.mMenuView, iLayoutChildRight, iArr, minimumHeightCompat);
            }
        }
        iArr[0] = Math.max(0, getContentInsetLeft() - iLayoutChildLeft);
        iArr[1] = Math.max(0, getContentInsetRight() - (i27 - iLayoutChildRight));
        iMax = Math.max(iLayoutChildLeft, getContentInsetLeft());
        iMin = Math.min(iLayoutChildRight, i27 - getContentInsetRight());
        if (shouldLayout(this.mExpandedActionView)) {
            if (z3) {
                iMin = layoutChildRight(this.mExpandedActionView, iMin, iArr, minimumHeightCompat);
            } else {
                iMax = layoutChildLeft(this.mExpandedActionView, iMax, iArr, minimumHeightCompat);
            }
        }
        if (shouldLayout(this.mLogoView)) {
            if (z3) {
                iMin = layoutChildRight(this.mLogoView, iMin, iArr, minimumHeightCompat);
            } else {
                iMax = layoutChildLeft(this.mLogoView, iMax, iArr, minimumHeightCompat);
            }
        }
        zShouldLayout = shouldLayout(this.mTitleTextView);
        zShouldLayout2 = shouldLayout(this.mSubtitleTextView);
        if (zShouldLayout) {
            LayoutParams layoutParams12 = (LayoutParams) this.mTitleTextView.getLayoutParams();
            measuredHeight = layoutParams12.topMargin + this.mTitleTextView.getMeasuredHeight() + layoutParams12.bottomMargin + 0;
        } else {
            measuredHeight = 0;
        }
        if (zShouldLayout2) {
            LayoutParams layoutParams13 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
            measuredHeight += layoutParams13.topMargin + this.mSubtitleTextView.getMeasuredHeight() + layoutParams13.bottomMargin;
        }
        if (zShouldLayout) {
            if (zShouldLayout) {
                textView = this.mTitleTextView;
            } else {
                textView = this.mSubtitleTextView;
            }
            if (zShouldLayout2) {
                textView2 = this.mSubtitleTextView;
            } else {
                textView2 = this.mTitleTextView;
            }
            layoutParams = (LayoutParams) textView.getLayoutParams();
            layoutParams2 = (LayoutParams) textView2.getLayoutParams();
            if (zShouldLayout) {
            }
            i5 = this.mGravity & 112;
            i6 = minimumHeightCompat;
            if (i5 == 48) {
                paddingTop = getPaddingTop() + layoutParams.topMargin + this.mTitleMarginTop;
            } else if (i5 != 80) {
                iMax4 = (((height - paddingTop2) - paddingBottom) - measuredHeight) / 2;
                if (iMax4 < layoutParams.topMargin + this.mTitleMarginTop) {
                    iMax4 = layoutParams.topMargin + this.mTitleMarginTop;
                } else {
                    i17 = (((height - paddingBottom) - measuredHeight) - iMax4) - paddingTop2;
                    if (i17 < layoutParams.bottomMargin + this.mTitleMarginBottom) {
                        iMax4 = Math.max(0, iMax4 - ((layoutParams2.bottomMargin + this.mTitleMarginBottom) - i17));
                    }
                }
                paddingTop = paddingTop2 + iMax4;
            } else {
                paddingTop = (((height - paddingBottom) - layoutParams2.bottomMargin) - this.mTitleMarginBottom) - measuredHeight;
            }
            if (this.mIsTitleCenterStyle) {
                if (zShouldLayout) {
                    measuredWidth = this.mTitleTextView.getMeasuredWidth();
                } else {
                    measuredWidth = 0;
                }
                if (zShouldLayout2) {
                    measuredWidth2 = this.mSubtitleTextView.getMeasuredWidth();
                } else {
                    measuredWidth2 = 0;
                }
                iMax3 = Math.max(measuredWidth, measuredWidth2);
                width = getWidth() - (Math.max(this.mTitlePosition[0], getWidth() - this.mTitlePosition[1]) * 2);
                int[] iArr5 = this.mTitlePosition;
                i14 = iArr5[1] - iArr5[0];
                if (zShouldLayout) {
                    LayoutParams layoutParams14 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    measuredWidth4 = this.mTitleTextView.getMeasuredWidth();
                    width3 = (getWidth() - measuredWidth4) / 2;
                    i16 = width3 + measuredWidth4;
                    int measuredHeight6 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    if (width < iMax3) {
                        if (measuredWidth4 >= i14) {
                            int[] iArr6 = this.mTitlePosition;
                            width3 = iArr6[0];
                            i16 = iArr6[1];
                        } else {
                            width3 = this.mTitlePosition[0] + ((i14 - measuredWidth4) / 2);
                            i16 = width3 + measuredWidth4;
                        }
                    }
                    this.mTitleTextView.layout(width3, paddingTop, i16, measuredHeight6);
                    paddingTop = measuredHeight6 + layoutParams14.bottomMargin;
                }
                if (zShouldLayout2) {
                    int i210 = paddingTop + ((LayoutParams) this.mSubtitleTextView.getLayoutParams()).topMargin;
                    measuredWidth3 = this.mSubtitleTextView.getMeasuredWidth();
                    width2 = (getWidth() - measuredWidth3) / 2;
                    i15 = width2 + measuredWidth3;
                    int measuredHeight7 = this.mSubtitleTextView.getMeasuredHeight() + i210;
                    if (width < iMax3) {
                        if (measuredWidth3 >= i14) {
                            int[] iArr7 = this.mTitlePosition;
                            width2 = iArr7[0];
                            i15 = iArr7[1];
                        } else {
                            width2 = this.mTitlePosition[0] + ((i14 - measuredWidth3) / 2);
                            i15 = width2 + measuredWidth3;
                        }
                    }
                    this.mSubtitleTextView.layout(width2, i210, i15, measuredHeight7);
                }
            } else if (z3) {
                if (z2) {
                    i11 = this.mTitleMarginStart;
                    c = 1;
                } else {
                    c = 1;
                    i11 = 0;
                }
                int i211 = i11 - iArr[c];
                iMin -= Math.max(0, i211);
                iArr[c] = Math.max(0, -i211);
                if (zShouldLayout) {
                    LayoutParams layoutParams15 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    int measuredWidth8 = iMin - this.mTitleTextView.getMeasuredWidth();
                    int measuredHeight8 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    this.mTitleTextView.layout(measuredWidth8, paddingTop, iMin, measuredHeight8);
                    i12 = measuredWidth8 - this.mTitleMarginEnd;
                    paddingTop = measuredHeight8 + layoutParams15.bottomMargin;
                } else {
                    i12 = iMin;
                }
                if (zShouldLayout2) {
                    LayoutParams layoutParams16 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                    int i35 = paddingTop + layoutParams16.topMargin;
                    this.mSubtitleTextView.layout(iMin - this.mSubtitleTextView.getMeasuredWidth(), i35, iMin, this.mSubtitleTextView.getMeasuredHeight() + i35);
                    i13 = iMin - this.mTitleMarginEnd;
                    int i36 = layoutParams16.bottomMargin;
                } else {
                    i13 = iMin;
                }
                if (z2) {
                    iMin = Math.min(i12, i13);
                }
            } else {
                if (z2) {
                    i8 = this.mTitleMarginStart;
                    i7 = 0;
                } else {
                    i7 = 0;
                    i8 = 0;
                }
                int i37 = i8 - iArr[i7];
                iMax2 = iMax + Math.max(i7, i37);
                iArr[i7] = Math.max(i7, -i37);
                if (zShouldLayout) {
                    LayoutParams layoutParams17 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    int measuredWidth9 = this.mTitleTextView.getMeasuredWidth() + iMax2;
                    int measuredHeight9 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    this.mTitleTextView.layout(iMax2, paddingTop, measuredWidth9, measuredHeight9);
                    i9 = measuredWidth9 + this.mTitleMarginEnd;
                    paddingTop = measuredHeight9 + layoutParams17.bottomMargin;
                } else {
                    i9 = iMax2;
                }
                if (zShouldLayout2) {
                    LayoutParams layoutParams18 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                    int i38 = paddingTop + layoutParams18.topMargin;
                    int measuredWidth10 = this.mSubtitleTextView.getMeasuredWidth() + iMax2;
                    this.mSubtitleTextView.layout(iMax2, i38, measuredWidth10, this.mSubtitleTextView.getMeasuredHeight() + i38);
                    i10 = measuredWidth10 + this.mTitleMarginEnd;
                    int i39 = layoutParams18.bottomMargin;
                } else {
                    i10 = iMax2;
                }
                if (z2) {
                    iMax2 = Math.max(i9, i10);
                }
            }
            iMax2 = iMax;
        } else {
            if (zShouldLayout) {
                textView = this.mTitleTextView;
            } else {
                textView = this.mSubtitleTextView;
            }
            if (zShouldLayout2) {
                textView2 = this.mSubtitleTextView;
            } else {
                textView2 = this.mTitleTextView;
            }
            layoutParams = (LayoutParams) textView.getLayoutParams();
            layoutParams2 = (LayoutParams) textView2.getLayoutParams();
            if (zShouldLayout) {
            }
            i5 = this.mGravity & 112;
            i6 = minimumHeightCompat;
            if (i5 == 48) {
                paddingTop = getPaddingTop() + layoutParams.topMargin + this.mTitleMarginTop;
            } else if (i5 != 80) {
                iMax4 = (((height - paddingTop2) - paddingBottom) - measuredHeight) / 2;
                if (iMax4 < layoutParams.topMargin + this.mTitleMarginTop) {
                    iMax4 = layoutParams.topMargin + this.mTitleMarginTop;
                } else {
                    i17 = (((height - paddingBottom) - measuredHeight) - iMax4) - paddingTop2;
                    if (i17 < layoutParams.bottomMargin + this.mTitleMarginBottom) {
                        iMax4 = Math.max(0, iMax4 - ((layoutParams2.bottomMargin + this.mTitleMarginBottom) - i17));
                    }
                }
                paddingTop = paddingTop2 + iMax4;
            } else {
                paddingTop = (((height - paddingBottom) - layoutParams2.bottomMargin) - this.mTitleMarginBottom) - measuredHeight;
            }
            if (this.mIsTitleCenterStyle) {
                if (zShouldLayout) {
                    measuredWidth = this.mTitleTextView.getMeasuredWidth();
                } else {
                    measuredWidth = 0;
                }
                if (zShouldLayout2) {
                    measuredWidth2 = this.mSubtitleTextView.getMeasuredWidth();
                } else {
                    measuredWidth2 = 0;
                }
                iMax3 = Math.max(measuredWidth, measuredWidth2);
                width = getWidth() - (Math.max(this.mTitlePosition[0], getWidth() - this.mTitlePosition[1]) * 2);
                int[] iArr8 = this.mTitlePosition;
                i14 = iArr8[1] - iArr8[0];
                if (zShouldLayout) {
                    LayoutParams layoutParams19 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    measuredWidth4 = this.mTitleTextView.getMeasuredWidth();
                    width3 = (getWidth() - measuredWidth4) / 2;
                    i16 = width3 + measuredWidth4;
                    int measuredHeight10 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    if (width < iMax3) {
                        if (measuredWidth4 >= i14) {
                            int[] iArr9 = this.mTitlePosition;
                            width3 = iArr9[0];
                            i16 = iArr9[1];
                        } else {
                            width3 = this.mTitlePosition[0] + ((i14 - measuredWidth4) / 2);
                            i16 = width3 + measuredWidth4;
                        }
                    }
                    this.mTitleTextView.layout(width3, paddingTop, i16, measuredHeight10);
                    paddingTop = measuredHeight10 + layoutParams19.bottomMargin;
                }
                if (zShouldLayout2) {
                    int i212 = paddingTop + ((LayoutParams) this.mSubtitleTextView.getLayoutParams()).topMargin;
                    measuredWidth3 = this.mSubtitleTextView.getMeasuredWidth();
                    width2 = (getWidth() - measuredWidth3) / 2;
                    i15 = width2 + measuredWidth3;
                    int measuredHeight11 = this.mSubtitleTextView.getMeasuredHeight() + i212;
                    if (width < iMax3) {
                        if (measuredWidth3 >= i14) {
                            int[] iArr10 = this.mTitlePosition;
                            width2 = iArr10[0];
                            i15 = iArr10[1];
                        } else {
                            width2 = this.mTitlePosition[0] + ((i14 - measuredWidth3) / 2);
                            i15 = width2 + measuredWidth3;
                        }
                    }
                    this.mSubtitleTextView.layout(width2, i212, i15, measuredHeight11);
                }
            } else if (z3) {
                if (z2) {
                    i11 = this.mTitleMarginStart;
                    c = 1;
                } else {
                    c = 1;
                    i11 = 0;
                }
                int i213 = i11 - iArr[c];
                iMin -= Math.max(0, i213);
                iArr[c] = Math.max(0, -i213);
                if (zShouldLayout) {
                    LayoutParams layoutParams110 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    int measuredWidth11 = iMin - this.mTitleTextView.getMeasuredWidth();
                    int measuredHeight12 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    this.mTitleTextView.layout(measuredWidth11, paddingTop, iMin, measuredHeight12);
                    i12 = measuredWidth11 - this.mTitleMarginEnd;
                    paddingTop = measuredHeight12 + layoutParams110.bottomMargin;
                } else {
                    i12 = iMin;
                }
                if (zShouldLayout2) {
                    LayoutParams layoutParams111 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                    int i310 = paddingTop + layoutParams111.topMargin;
                    this.mSubtitleTextView.layout(iMin - this.mSubtitleTextView.getMeasuredWidth(), i310, iMin, this.mSubtitleTextView.getMeasuredHeight() + i310);
                    i13 = iMin - this.mTitleMarginEnd;
                    int i311 = layoutParams111.bottomMargin;
                } else {
                    i13 = iMin;
                }
                if (z2) {
                    iMin = Math.min(i12, i13);
                }
            } else {
                if (z2) {
                    i8 = this.mTitleMarginStart;
                    i7 = 0;
                } else {
                    i7 = 0;
                    i8 = 0;
                }
                int i312 = i8 - iArr[i7];
                iMax2 = iMax + Math.max(i7, i312);
                iArr[i7] = Math.max(i7, -i312);
                if (zShouldLayout) {
                    LayoutParams layoutParams112 = (LayoutParams) this.mTitleTextView.getLayoutParams();
                    int measuredWidth12 = this.mTitleTextView.getMeasuredWidth() + iMax2;
                    int measuredHeight13 = this.mTitleTextView.getMeasuredHeight() + paddingTop;
                    this.mTitleTextView.layout(iMax2, paddingTop, measuredWidth12, measuredHeight13);
                    i9 = measuredWidth12 + this.mTitleMarginEnd;
                    paddingTop = measuredHeight13 + layoutParams112.bottomMargin;
                } else {
                    i9 = iMax2;
                }
                if (zShouldLayout2) {
                    LayoutParams layoutParams113 = (LayoutParams) this.mSubtitleTextView.getLayoutParams();
                    int i313 = paddingTop + layoutParams113.topMargin;
                    int measuredWidth13 = this.mSubtitleTextView.getMeasuredWidth() + iMax2;
                    this.mSubtitleTextView.layout(iMax2, i313, measuredWidth13, this.mSubtitleTextView.getMeasuredHeight() + i313);
                    i10 = measuredWidth13 + this.mTitleMarginEnd;
                    int i314 = layoutParams113.bottomMargin;
                } else {
                    i10 = iMax2;
                }
                if (z2) {
                    iMax2 = Math.max(i9, i10);
                }
            }
            iMax2 = iMax;
        }
        addCustomViewsWithGravity(this.mTempViews, 3);
        size = this.mTempViews.size();
        if (this.mHasSearchViewFlag) {
            i25 = 0;
            while (i25 < size) {
                layoutParams4 = this.mTempViews.get(i25).getLayoutParams();
                if (layoutParams4 == null) {
                    i26 = i6;
                    iMax2 = layoutChildLeft(this.mTempViews.get(i25), iMax2, iArr, i26);
                } else {
                    i26 = i6;
                    iMax2 = layoutChildLeft(this.mTempViews.get(i25), iMax2, iArr, i26);
                }
                i25++;
                i6 = i26;
            }
            i18 = i6;
        } else {
            i18 = i6;
            while (i19 < size) {
                iMax2 = layoutChildLeft(this.mTempViews.get(i19), iMax2, iArr, i18);
            }
        }
        addCustomViewsWithGravity(this.mTempViews, 5);
        size2 = this.mTempViews.size();
        if (this.mHasSearchViewFlag) {
            while (i24 < size2) {
                layoutParams3 = this.mTempViews.get(i24).getLayoutParams();
                if (layoutParams3 == null) {
                    iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), iMin, iArr, i18);
                } else {
                    iLayoutChildRight2 = layoutChildRight(this.mTempViews.get(i24), iMin, iArr, i18);
                }
                iMin = iLayoutChildRight2;
            }
            i20 = 0;
        } else {
            i20 = 0;
            while (i21 < size2) {
                iMin = layoutChildRight(this.mTempViews.get(i21), iMin, iArr, i18);
            }
        }
        addCustomViewsWithGravity(this.mTempViews, 1);
        int viewListMeasuredWidth3 = getViewListMeasuredWidth(this.mTempViews, iArr);
        i22 = (paddingLeft + (((width4 - paddingLeft) - paddingRight) / 2)) - (viewListMeasuredWidth3 / 2);
        i23 = viewListMeasuredWidth3 + i22;
        if (i22 >= iMax2) {
            if (i23 > iMin) {
                iMax2 = i22 - (i23 - iMin);
            } else {
                iMax2 = i22;
            }
        }
        size3 = this.mTempViews.size();
        while (i20 < size3) {
            iMax2 = layoutChildLeft(this.mTempViews.get(i20), iMax2, iArr, i18);
            i20++;
        }
        this.mTempViews.clear();
    }

    private int getViewListMeasuredWidth(List<View> list, int[] iArr) {
        int i = iArr[0];
        int i2 = iArr[1];
        int size = list.size();
        int i3 = i2;
        int i4 = i;
        int i5 = 0;
        int measuredWidth = 0;
        while (i5 < size) {
            View view = list.get(i5);
            LayoutParams layoutParams = (LayoutParams) view.getLayoutParams();
            int i6 = layoutParams.leftMargin - i4;
            int i7 = layoutParams.rightMargin - i3;
            int iMax = Math.max(0, i6);
            int iMax2 = Math.max(0, i7);
            int iMax3 = Math.max(0, -i6);
            int iMax4 = Math.max(0, -i7);
            measuredWidth += iMax + view.getMeasuredWidth() + iMax2;
            i5++;
            i3 = iMax4;
            i4 = iMax3;
        }
        return measuredWidth;
    }

    private int layoutChildLeft(View view, int i, int[] iArr, int i2) {
        LayoutParams layoutParams = (LayoutParams) view.getLayoutParams();
        int i3 = layoutParams.leftMargin - iArr[0];
        int iMax = i + Math.max(0, i3);
        iArr[0] = Math.max(0, -i3);
        int childTop = getChildTop(view, i2);
        int measuredWidth = view.getMeasuredWidth();
        view.layout(iMax, childTop, iMax + measuredWidth, view.getMeasuredHeight() + childTop);
        return iMax + measuredWidth + layoutParams.rightMargin;
    }

    private int layoutChildRight(View view, int i, int[] iArr, int i2) {
        LayoutParams layoutParams = (LayoutParams) view.getLayoutParams();
        int i3 = layoutParams.rightMargin - iArr[1];
        int iMax = i - Math.max(0, i3);
        iArr[1] = Math.max(0, -i3);
        int childTop = getChildTop(view, i2);
        int measuredWidth = view.getMeasuredWidth();
        view.layout(iMax - measuredWidth, childTop, iMax, view.getMeasuredHeight() + childTop);
        return iMax - (measuredWidth + layoutParams.leftMargin);
    }

    private int getChildTop(View view, int i) {
        LayoutParams layoutParams = (LayoutParams) view.getLayoutParams();
        int measuredHeight = view.getMeasuredHeight();
        int i2 = i > 0 ? (measuredHeight - i) / 2 : 0;
        int childVerticalGravity = getChildVerticalGravity(layoutParams.gravity);
        if (childVerticalGravity == 48) {
            return getPaddingTop() - i2;
        }
        if (childVerticalGravity == 80) {
            return ((((getHeight() - (this.mIsShowDivider ? this.mDividerHelper.getCurrentHeight() : 0)) - getPaddingBottom()) - measuredHeight) - layoutParams.bottomMargin) - i2;
        }
        int paddingTop = getPaddingTop();
        int paddingBottom = getPaddingBottom();
        int height = getHeight() - (this.mIsShowDivider ? this.mDividerHelper.getCurrentHeight() : 0);
        int iMax = (((height - paddingTop) - paddingBottom) - measuredHeight) / 2;
        if (iMax < layoutParams.topMargin) {
            iMax = layoutParams.topMargin;
        } else {
            int i3 = (((height - paddingBottom) - measuredHeight) - iMax) - paddingTop;
            if (i3 < layoutParams.bottomMargin) {
                iMax = Math.max(0, iMax - (layoutParams.bottomMargin - i3));
            }
        }
        return paddingTop + iMax;
    }

    private int getChildVerticalGravity(int i) {
        int i2 = i & 112;
        return (i2 == 16 || i2 == 48 || i2 == 80) ? i2 : this.mGravity & 112;
    }

    private void addCustomViewsWithGravity(List<View> list, int i) {
        boolean z = ViewCompat.getLayoutDirection(this) == 1;
        int childCount = getChildCount();
        int absoluteGravity = GravityCompat.getAbsoluteGravity(i, ViewCompat.getLayoutDirection(this));
        list.clear();
        if (!z) {
            for (int i2 = 0; i2 < childCount; i2++) {
                View childAt = getChildAt(i2);
                LayoutParams layoutParams = (LayoutParams) childAt.getLayoutParams();
                if (layoutParams.mViewType == 0 && shouldLayout(childAt) && getChildHorizontalGravity(layoutParams.gravity) == absoluteGravity) {
                    list.add(childAt);
                }
            }
            return;
        }
        for (int i3 = childCount - 1; i3 >= 0; i3--) {
            View childAt2 = getChildAt(i3);
            LayoutParams layoutParams2 = (LayoutParams) childAt2.getLayoutParams();
            if (layoutParams2.mViewType == 0 && shouldLayout(childAt2) && getChildHorizontalGravity(layoutParams2.gravity) == absoluteGravity) {
                list.add(childAt2);
            }
        }
    }

    private int getChildHorizontalGravity(int i) {
        int layoutDirection = ViewCompat.getLayoutDirection(this);
        int absoluteGravity = GravityCompat.getAbsoluteGravity(i, layoutDirection) & 7;
        if (absoluteGravity == 1 || absoluteGravity == 3 || absoluteGravity == 5) {
            return absoluteGravity;
        }
        return layoutDirection == 1 ? 5 : 3;
    }

    private boolean shouldLayout(View view) {
        return (view == null || view.getParent() != this || view.getVisibility() == 8) ? false : true;
    }

    private int getHorizontalMargins(View view) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        return MarginLayoutParamsCompat.getMarginStart(marginLayoutParams) + MarginLayoutParamsCompat.getMarginEnd(marginLayoutParams);
    }

    private int getVerticalMargins(View view) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        return marginLayoutParams.topMargin + marginLayoutParams.bottomMargin;
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup
    public LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new LayoutParams(getContext(), attributeSet);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup
    public LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof LayoutParams) {
            return new LayoutParams((LayoutParams) layoutParams);
        }
        if (layoutParams instanceof ActionBar.LayoutParams) {
            return new LayoutParams((ActionBar.LayoutParams) layoutParams);
        }
        if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
            return new LayoutParams((ViewGroup.MarginLayoutParams) layoutParams);
        }
        return new LayoutParams(layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup
    public LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(-2, -2);
    }

    @Override // androidx.appcompat.widget.Toolbar, android.view.ViewGroup
    protected boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return super.checkLayoutParams(layoutParams) && (layoutParams instanceof LayoutParams);
    }

    private static boolean isCustomView(View view) {
        return ((LayoutParams) view.getLayoutParams()).mViewType == 0;
    }

    @Override // androidx.appcompat.widget.Toolbar
    public DecorToolbar getWrapper() {
        if (this.mWrapper == null) {
            this.mWrapper = new ToolbarWidgetWrapper(this, true);
        }
        return this.mWrapper;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChildVisibilityForExpandedActionView(boolean z) {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (((LayoutParams) childAt.getLayoutParams()).mViewType != 2 && childAt != this.mMenuView) {
                childAt.setVisibility(z ? 8 : 0);
            }
        }
    }

    private void updateChildVisibilityForExpandedActionView(View view) {
        if (((LayoutParams) view.getLayoutParams()).mViewType == 2 || view == this.mMenuView) {
            return;
        }
        view.setVisibility(this.mExpandedActionView != null ? 8 : 0);
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setCollapsible(boolean z) {
        this.mCollapsible = z;
        requestLayout();
    }

    @Override // androidx.appcompat.widget.Toolbar
    public void setMenuCallbacks(MenuPresenter.Callback callback, MenuBuilder.Callback callback2) {
        this.mActionMenuPresenterCallback = callback;
        this.mMenuBuilderCallback = callback2;
    }

    @Override // android.view.View
    public void setMinimumHeight(int i) {
        this.mMinHeight = i;
        super.setMinimumHeight(i);
    }

    private int getMinimumHeightCompat() {
        if (Build.VERSION.SDK_INT >= 16) {
            return ViewCompat.getMinimumHeight(this);
        }
        return this.mMinHeight;
    }

    public static class LayoutParams extends androidx.appcompat.widget.Toolbar.LayoutParams {
        static final int CUSTOM = 0;
        static final int EXPANDED = 2;
        static final int SYSTEM = 1;
        boolean mTypeSearch;
        int mViewType;

        public LayoutParams(Context context, AttributeSet attributeSet) {
            super(context, attributeSet);
            this.mViewType = 0;
            this.mTypeSearch = false;
        }

        public LayoutParams(int i, int i2) {
            super(i, i2);
            this.mViewType = 0;
            this.mTypeSearch = false;
            this.gravity = 8388627;
        }

        public LayoutParams(int i, int i2, int i3) {
            super(i, i2);
            this.mViewType = 0;
            this.mTypeSearch = false;
            this.gravity = i3;
        }

        public LayoutParams(int i) {
            this(-2, -1, i);
        }

        public LayoutParams(LayoutParams layoutParams) {
            super((androidx.appcompat.widget.Toolbar.LayoutParams) layoutParams);
            this.mViewType = 0;
            this.mTypeSearch = false;
            this.mViewType = layoutParams.mViewType;
        }

        public LayoutParams(ActionBar.LayoutParams layoutParams) {
            super(layoutParams);
            this.mViewType = 0;
            this.mTypeSearch = false;
        }

        public LayoutParams(ViewGroup.MarginLayoutParams marginLayoutParams) {
            super(marginLayoutParams);
            this.mViewType = 0;
            this.mTypeSearch = false;
            copyMarginsFromCompat(marginLayoutParams);
        }

        public LayoutParams(ViewGroup.LayoutParams layoutParams) {
            super(layoutParams);
            this.mViewType = 0;
            this.mTypeSearch = false;
        }

        void copyMarginsFromCompat(ViewGroup.MarginLayoutParams marginLayoutParams) {
            this.leftMargin = marginLayoutParams.leftMargin;
            this.topMargin = marginLayoutParams.topMargin;
            this.rightMargin = marginLayoutParams.rightMargin;
            this.bottomMargin = marginLayoutParams.bottomMargin;
        }
    }

    private class ExpandedActionViewMenuPresenter implements MenuPresenter {
        MenuItemImpl mCurrentExpandedItem;
        MenuBuilder mMenu;

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public boolean flagActionItems() {
            return false;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public int getId() {
            return 0;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public MenuView getMenuView(ViewGroup viewGroup) {
            return null;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public void onCloseMenu(MenuBuilder menuBuilder, boolean z) {
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public void onRestoreInstanceState(Parcelable parcelable) {
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public Parcelable onSaveInstanceState() {
            return null;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public boolean onSubMenuSelected(SubMenuBuilder subMenuBuilder) {
            return false;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public void setCallback(MenuPresenter.Callback callback) {
        }

        private ExpandedActionViewMenuPresenter() {
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public void initForMenu(Context context, MenuBuilder menuBuilder) {
            MenuItemImpl menuItemImpl;
            MenuBuilder menuBuilder2 = this.mMenu;
            if (menuBuilder2 != null && (menuItemImpl = this.mCurrentExpandedItem) != null) {
                menuBuilder2.collapseItemActionView(menuItemImpl);
            }
            this.mMenu = menuBuilder;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public void updateMenuView(boolean z) {
            if (this.mCurrentExpandedItem != null) {
                MenuBuilder menuBuilder = this.mMenu;
                boolean z2 = false;
                if (menuBuilder != null) {
                    int size = menuBuilder.size();
                    for (int i = 0; i < size; i++) {
                        if (this.mMenu.getItem(i) == this.mCurrentExpandedItem) {
                            z2 = true;
                            break;
                        }
                    }
                }
                if (z2) {
                    return;
                }
                collapseItemActionView(this.mMenu, this.mCurrentExpandedItem);
            }
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public boolean expandItemActionView(MenuBuilder menuBuilder, MenuItemImpl menuItemImpl) {
            Toolbar.this.ensureCollapseButtonView();
            ViewParent parent = Toolbar.this.mCollapseButtonView.getParent();
            Toolbar toolbar = Toolbar.this;
            if (parent != toolbar) {
                toolbar.addView(toolbar.mCollapseButtonView);
            }
            Toolbar.this.mExpandedActionView = menuItemImpl.getActionView();
            this.mCurrentExpandedItem = menuItemImpl;
            ViewParent parent2 = Toolbar.this.mExpandedActionView.getParent();
            Toolbar toolbar2 = Toolbar.this;
            if (parent2 != toolbar2) {
                LayoutParams layoutParamsGenerateDefaultLayoutParams = toolbar2.generateDefaultLayoutParams();
                layoutParamsGenerateDefaultLayoutParams.gravity = 8388611 | (Toolbar.this.mButtonGravity & 112);
                layoutParamsGenerateDefaultLayoutParams.mViewType = 2;
                Toolbar.this.mExpandedActionView.setLayoutParams(layoutParamsGenerateDefaultLayoutParams);
                Toolbar toolbar3 = Toolbar.this;
                toolbar3.addView(toolbar3.mExpandedActionView);
            }
            Toolbar.this.setChildVisibilityForExpandedActionView(true);
            Toolbar.this.requestLayout();
            menuItemImpl.setActionViewExpanded(true);
            if (Toolbar.this.mExpandedActionView instanceof CollapsibleActionView) {
                ((CollapsibleActionView) Toolbar.this.mExpandedActionView).onActionViewExpanded();
            }
            return true;
        }

        @Override // androidx.appcompat.view.menu.MenuPresenter
        public boolean collapseItemActionView(MenuBuilder menuBuilder, MenuItemImpl menuItemImpl) {
            if (Toolbar.this.mExpandedActionView instanceof CollapsibleActionView) {
                ((CollapsibleActionView) Toolbar.this.mExpandedActionView).onActionViewCollapsed();
            }
            Toolbar toolbar = Toolbar.this;
            toolbar.removeView(toolbar.mExpandedActionView);
            Toolbar toolbar2 = Toolbar.this;
            toolbar2.removeView(toolbar2.mCollapseButtonView);
            Toolbar toolbar3 = Toolbar.this;
            toolbar3.mExpandedActionView = null;
            toolbar3.setChildVisibilityForExpandedActionView(false);
            this.mCurrentExpandedItem = null;
            Toolbar.this.requestLayout();
            menuItemImpl.setActionViewExpanded(false);
            return true;
        }
    }

    public void setIsTitleCenterStyle(boolean z) {
        ensureMenuView();
        this.mIsTitleCenterStyle = z;
        LayoutParams layoutParams = (LayoutParams) this.mMenuView.getLayoutParams();
        if (this.mIsTitleCenterStyle) {
            layoutParams.width = -1;
        } else {
            layoutParams.width = -2;
        }
        this.mMenuView.setLayoutParams(layoutParams);
        requestLayout();
    }

    public boolean getIsTitleCenterStyle() {
        return this.mIsTitleCenterStyle;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ensureDividerView();
    }

    public int getTotalScaleRange() {
        if (this.mTotalScaleRange < 0) {
            this.mTotalScaleRange = getMeasuredHeight() - ViewCompat.getMinimumHeight(this);
            if (this.mIsShowDivider) {
                this.mTotalScaleRange -= this.mDividerHelper.getDividerMaxHeight();
            }
        }
        return this.mTotalScaleRange;
    }

    public void setMinTitleTextSize(float f) {
        float f2 = this.mTextMaxSize;
        if (f > f2) {
            f = f2;
        }
        this.mTextMinSize = f;
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (this.mIsShowDivider) {
            this.mDividerHelper.draw(canvas);
        }
    }

    private void ensureDividerView() {
        DividerHelper dividerHelper = this.mDividerHelper;
        if (dividerHelper != null) {
            dividerHelper.setDrawDivider(this.mIsShowDivider);
        }
    }

    public void showDivider() {
        this.mIsShowDivider = true;
        this.mDividerHelper.setDrawDivider(true);
        this.mTotalScaleRange = -1;
        postInvalidate();
    }

    public void hideDivider() {
        this.mIsShowDivider = false;
        this.mDividerHelper.setDrawDivider(false);
        this.mTotalScaleRange = -1;
        postInvalidate();
    }

    public boolean hasShowDivider() {
        return this.mIsShowDivider;
    }

    public int getBottomDividerHeight() {
        if (this.mIsShowDivider) {
            return this.mDividerHelper.getCurrentHeight();
        }
        return 0;
    }

    public void setBottomDividerHeight(int i) {
        this.mDividerHelper.setCurrentHeight(i);
        postInvalidate();
    }

    public void setBottomDividerBackground(int i) {
        this.mDividerHelper.setDividerBackgroundColor(i);
        postInvalidate();
    }

    public void setDividerColor(int i) {
        this.mDividerHelper.setDividerColor(i);
        postInvalidate();
    }

    public void setDividerMaxHeight(int i) {
        this.mDividerHelper.setDividerMaxHeight(i);
        postInvalidate();
    }

    public void setDividerMinHeight(int i) {
        this.mDividerHelper.setDividerMinHeight(i);
        postInvalidate();
    }

    public void setDividerMargin(int i) {
        this.mDividerHelper.setDividerMargin(i);
        postInvalidate();
    }

    public void updateDividerByRange(float f) {
        this.mDividerHelper.updateCurrentRange(f);
        postInvalidate();
    }
}
