package androidx.slice.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.annotation.ColorInt;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import androidx.slice.SliceStructure;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceAction;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceHints;
import androidx.slice.core.SliceQuery;
import androidx.slice.view.R;
import com.coloros.systemui.common.CommonConst;
import com.oppo.music.utils.OnlineUtils;
import com.oppo.statistics.util.TimeInfoUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class RowView extends SliceChildView implements View.OnClickListener, AdapterView.OnItemSelectedListener {
    private static final int MAX_END_ITEMS = 3;
    private static final int SLIDER_INTERVAL = 200;
    private static final String TAG = "RowView";
    private static final boolean sCanSpecifyLargerRangeBarHeight;
    private View mActionDivider;
    private ProgressBar mActionSpinner;
    private ArrayMap<SliceActionImpl, SliceActionView> mActions;
    private boolean mAllowTwoLines;
    private View mBottomDivider;
    private LinearLayout mContent;
    private LinearLayout mEndContainer;
    Handler mHandler;
    private List<SliceAction> mHeaderActions;
    private int mIconSize;
    private int mImageSize;
    private boolean mIsHeader;
    boolean mIsRangeSliding;
    long mLastSentRangeUpdate;
    private TextView mLastUpdatedText;
    protected Set<SliceItem> mLoadingActions;
    private int mMeasuredRangeHeight;
    private TextView mPrimaryText;
    private ProgressBar mRangeBar;
    boolean mRangeHasPendingUpdate;
    private SliceItem mRangeItem;
    int mRangeMaxValue;
    int mRangeMinValue;
    Runnable mRangeUpdater;
    boolean mRangeUpdaterRunning;
    int mRangeValue;
    private LinearLayout mRootView;
    private SliceActionImpl mRowAction;
    RowContent mRowContent;
    int mRowIndex;
    private TextView mSecondaryText;
    private View mSeeMoreView;
    private SeekBar.OnSeekBarChangeListener mSeekBarChangeListener;
    private SliceItem mSelectionItem;
    private ArrayList<String> mSelectionOptionKeys;
    private ArrayList<CharSequence> mSelectionOptionValues;
    private Spinner mSelectionSpinner;
    boolean mShowActionSpinner;
    private LinearLayout mStartContainer;
    private SliceItem mStartItem;
    private ArrayMap<SliceActionImpl, SliceActionView> mToggles;

    @Override // android.widget.AdapterView.OnItemSelectedListener
    public void onNothingSelected(AdapterView<?> adapterView) {
    }

    static {
        sCanSpecifyLargerRangeBarHeight = Build.VERSION.SDK_INT >= 23;
    }

    public RowView(Context context) {
        super(context);
        this.mToggles = new ArrayMap<>();
        this.mActions = new ArrayMap<>();
        this.mLoadingActions = new HashSet();
        this.mRangeUpdater = new Runnable() { // from class: androidx.slice.widget.RowView.2
            @Override // java.lang.Runnable
            public void run() {
                RowView.this.sendSliderValue();
                RowView.this.mRangeUpdaterRunning = false;
            }
        };
        this.mSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() { // from class: androidx.slice.widget.RowView.3
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                RowView rowView = RowView.this;
                rowView.mRangeValue = i + rowView.mRangeMinValue;
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (RowView.this.mLastSentRangeUpdate != 0 && jCurrentTimeMillis - RowView.this.mLastSentRangeUpdate > 200) {
                    RowView rowView2 = RowView.this;
                    rowView2.mRangeUpdaterRunning = false;
                    rowView2.mHandler.removeCallbacks(RowView.this.mRangeUpdater);
                    RowView.this.sendSliderValue();
                    return;
                }
                if (RowView.this.mRangeUpdaterRunning) {
                    return;
                }
                RowView rowView3 = RowView.this;
                rowView3.mRangeUpdaterRunning = true;
                rowView3.mHandler.postDelayed(RowView.this.mRangeUpdater, 200L);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                RowView.this.mIsRangeSliding = true;
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                RowView rowView = RowView.this;
                rowView.mIsRangeSliding = false;
                if (rowView.mRangeUpdaterRunning || RowView.this.mRangeHasPendingUpdate) {
                    RowView rowView2 = RowView.this;
                    rowView2.mRangeUpdaterRunning = false;
                    rowView2.mRangeHasPendingUpdate = false;
                    rowView2.mHandler.removeCallbacks(RowView.this.mRangeUpdater);
                    RowView.this.mRangeValue = seekBar.getProgress() + RowView.this.mRangeMinValue;
                    RowView.this.sendSliderValue();
                }
            }
        };
        this.mIconSize = getContext().getResources().getDimensionPixelSize(R.dimen.abc_slice_icon_size);
        this.mImageSize = getContext().getResources().getDimensionPixelSize(R.dimen.abc_slice_small_image_size);
        this.mRootView = (LinearLayout) LayoutInflater.from(context).inflate(R.layout.abc_slice_small_template, (ViewGroup) this, false);
        addView(this.mRootView);
        this.mStartContainer = (LinearLayout) findViewById(R.id.icon_frame);
        this.mContent = (LinearLayout) findViewById(android.R.id.content);
        this.mPrimaryText = (TextView) findViewById(android.R.id.title);
        this.mSecondaryText = (TextView) findViewById(android.R.id.summary);
        this.mLastUpdatedText = (TextView) findViewById(R.id.last_updated);
        this.mBottomDivider = findViewById(R.id.bottom_divider);
        this.mActionDivider = findViewById(R.id.action_divider);
        this.mActionSpinner = (ProgressBar) findViewById(R.id.action_sent_indicator);
        SliceViewUtil.tintIndeterminateProgressBar(getContext(), this.mActionSpinner);
        this.mEndContainer = (LinearLayout) findViewById(android.R.id.widget_frame);
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setStyle(SliceStyle sliceStyle) {
        super.setStyle(sliceStyle);
        applyRowStyle();
    }

    private void applyRowStyle() {
        if (this.mSliceStyle == null || this.mSliceStyle.getRowStyle() == null) {
            return;
        }
        RowStyle rowStyle = this.mSliceStyle.getRowStyle();
        setViewPaddingEnd(this.mStartContainer, rowStyle.getTitleItemEndPadding());
        setViewSidePaddings(this.mContent, rowStyle.getContentStartPadding(), rowStyle.getContentEndPadding());
        setViewSidePaddings(this.mEndContainer, rowStyle.getEndItemStartPadding(), rowStyle.getEndItemEndPadding());
        setViewSideMargins(this.mBottomDivider, rowStyle.getBottomDividerStartPadding(), rowStyle.getBottomDividerEndPadding());
        setViewHeight(this.mActionDivider, rowStyle.getActionDividerHeight());
    }

    private void setViewPaddingEnd(View view, int i) {
        if (view == null || i < 0) {
            return;
        }
        view.setPaddingRelative(view.getPaddingStart(), view.getPaddingTop(), i, view.getPaddingBottom());
    }

    private void setViewSidePaddings(View view, int i, int i2) {
        if (view == null || i < 0 || i2 < 0) {
            return;
        }
        view.setPaddingRelative(i, view.getPaddingTop(), i2, view.getPaddingBottom());
    }

    private void setViewSideMargins(View view, int i, int i2) {
        if (view == null || i < 0 || i2 < 0) {
            return;
        }
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        marginLayoutParams.setMarginStart(i);
        marginLayoutParams.setMarginEnd(i2);
        this.mBottomDivider.setLayoutParams(marginLayoutParams);
    }

    private void setViewHeight(View view, int i) {
        if (view == null || i < 0) {
            return;
        }
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.height = i;
        view.setLayoutParams(layoutParams);
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setInsets(int i, int i2, int i3, int i4) {
        super.setInsets(i, i2, i3, i4);
        setPadding(i, i2, i3, i4);
    }

    private int getRowContentHeight() {
        int height = this.mRowContent.getHeight(this.mSliceStyle, this.mViewPolicy);
        if (this.mRangeBar != null) {
            height -= this.mSliceStyle.getRowRangeHeight();
        }
        return this.mSelectionSpinner != null ? height - this.mSliceStyle.getRowSelectionHeight() : height;
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setTint(@ColorInt int i) {
        super.setTint(i);
        if (this.mRowContent != null) {
            populateViews(true);
        }
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setSliceActions(List<SliceAction> list) {
        this.mHeaderActions = list;
        if (this.mRowContent != null) {
            updateEndItems();
        }
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setShowLastUpdated(boolean z) {
        super.setShowLastUpdated(z);
        if (this.mRowContent != null) {
            populateViews(true);
        }
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setAllowTwoLines(boolean z) {
        this.mAllowTwoLines = z;
        if (this.mRowContent != null) {
            populateViews(true);
        }
    }

    private void measureChildWithExactHeight(View view, int i, int i2) {
        measureChild(view, i, View.MeasureSpec.makeMeasureSpec(i2 + this.mInsetTop + this.mInsetBottom, CommonConst.MATCH_OPPO_FREEZE_APP));
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        int iMax;
        int rowContentHeight = getRowContentHeight();
        if (rowContentHeight != 0) {
            this.mRootView.setVisibility(0);
            measureChildWithExactHeight(this.mRootView, i, rowContentHeight);
            iMax = this.mRootView.getMeasuredWidth();
        } else {
            this.mRootView.setVisibility(8);
            iMax = 0;
        }
        ProgressBar progressBar = this.mRangeBar;
        if (progressBar != null) {
            if (sCanSpecifyLargerRangeBarHeight) {
                measureChildWithExactHeight(progressBar, i, this.mSliceStyle.getRowRangeHeight());
            } else {
                measureChild(progressBar, i, View.MeasureSpec.makeMeasureSpec(0, 0));
            }
            this.mMeasuredRangeHeight = this.mRangeBar.getMeasuredHeight();
            iMax = Math.max(iMax, this.mRangeBar.getMeasuredWidth());
        } else {
            Spinner spinner = this.mSelectionSpinner;
            if (spinner != null) {
                measureChildWithExactHeight(spinner, i, this.mSliceStyle.getRowSelectionHeight());
                iMax = Math.max(iMax, this.mSelectionSpinner.getMeasuredWidth());
            }
        }
        int iMax2 = Math.max(iMax + this.mInsetStart + this.mInsetEnd, getSuggestedMinimumWidth());
        RowContent rowContent = this.mRowContent;
        setMeasuredDimension(resolveSizeAndState(iMax2, i, 0), (rowContent != null ? rowContent.getHeight(this.mSliceStyle, this.mViewPolicy) : 0) + this.mInsetTop + this.mInsetBottom);
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int paddingLeft = getPaddingLeft();
        this.mRootView.layout(paddingLeft, this.mInsetTop, this.mRootView.getMeasuredWidth() + paddingLeft, getRowContentHeight() + this.mInsetTop);
        if (this.mRangeBar != null) {
            int rowContentHeight = getRowContentHeight() + ((this.mSliceStyle.getRowRangeHeight() - this.mMeasuredRangeHeight) / 2) + this.mInsetTop;
            int i5 = this.mMeasuredRangeHeight + rowContentHeight;
            ProgressBar progressBar = this.mRangeBar;
            progressBar.layout(paddingLeft, rowContentHeight, progressBar.getMeasuredWidth() + paddingLeft, i5);
            return;
        }
        if (this.mSelectionSpinner != null) {
            int rowContentHeight2 = getRowContentHeight() + this.mInsetTop;
            int measuredHeight = this.mSelectionSpinner.getMeasuredHeight() + rowContentHeight2;
            Spinner spinner = this.mSelectionSpinner;
            spinner.layout(paddingLeft, rowContentHeight2, spinner.getMeasuredWidth() + paddingLeft, measuredHeight);
        }
    }

    /* JADX WARN: Code duplicated, block: B:28:0x0056  */
    @Override // androidx.slice.widget.SliceChildView
    public void setSliceItem(SliceContent sliceContent, boolean z, int i, int i2, SliceView.OnSliceActionListener onSliceActionListener) {
        boolean z2;
        RowContent rowContent;
        setSliceActionListener(onSliceActionListener);
        if (sliceContent != null && (rowContent = this.mRowContent) != null && rowContent.isValid()) {
            RowContent rowContent2 = this.mRowContent;
            SliceStructure sliceStructure = rowContent2 != null ? new SliceStructure(rowContent2.getSliceItem()) : null;
            SliceStructure sliceStructure2 = new SliceStructure(sliceContent.getSliceItem().getSlice());
            z2 = (sliceStructure != null && sliceStructure.getUri() != null && sliceStructure.getUri().equals(sliceStructure2.getUri())) && (sliceStructure != null && sliceStructure.equals(sliceStructure2));
        }
        this.mShowActionSpinner = false;
        this.mIsHeader = z;
        this.mRowContent = (RowContent) sliceContent;
        this.mRowIndex = i;
        populateViews(z2);
    }

    private void populateViews(boolean z) {
        int titleSize;
        boolean z2 = z && this.mIsRangeSliding;
        if (!z2) {
            resetViewState();
        }
        if (this.mRowContent.getLayoutDir() != -1) {
            setLayoutDirection(this.mRowContent.getLayoutDir());
        }
        if (this.mRowContent.isDefaultSeeMore()) {
            showSeeMore();
            return;
        }
        CharSequence contentDescription = this.mRowContent.getContentDescription();
        if (contentDescription != null) {
            this.mContent.setContentDescription(contentDescription);
        }
        this.mStartItem = this.mRowContent.getStartItem();
        boolean zAddItem = this.mStartItem != null && (this.mRowIndex > 0 || this.mRowContent.hasTitleItems());
        if (zAddItem) {
            zAddItem = addItem(this.mStartItem, this.mTintColor, true);
        }
        this.mStartContainer.setVisibility(zAddItem ? 0 : 8);
        SliceItem titleItem = this.mRowContent.getTitleItem();
        if (titleItem != null) {
            this.mPrimaryText.setText(titleItem.getSanitizedText());
        }
        if (this.mSliceStyle != null) {
            TextView textView = this.mPrimaryText;
            if (this.mIsHeader) {
                titleSize = this.mSliceStyle.getHeaderTitleSize();
            } else {
                titleSize = this.mSliceStyle.getTitleSize();
            }
            textView.setTextSize(0, titleSize);
            this.mPrimaryText.setTextColor(this.mSliceStyle.getTitleColor());
        }
        this.mPrimaryText.setVisibility(titleItem != null ? 0 : 8);
        addSubtitle(titleItem != null);
        this.mBottomDivider.setVisibility(this.mRowContent.hasBottomDivider() ? 0 : 8);
        SliceItem primaryAction = this.mRowContent.getPrimaryAction();
        if (primaryAction != null && primaryAction != this.mStartItem) {
            this.mRowAction = new SliceActionImpl(primaryAction);
            if (this.mRowAction.isToggle()) {
                addAction(this.mRowAction, this.mTintColor, this.mEndContainer, false);
                setViewClickable(this.mRootView, true);
                return;
            }
        }
        SliceItem range = this.mRowContent.getRange();
        if (range != null) {
            if (this.mRowAction != null) {
                setViewClickable(this.mRootView, true);
            }
            this.mRangeItem = range;
            if (z2) {
                return;
            }
            setRangeBounds();
            addRange();
            return;
        }
        SliceItem selection = this.mRowContent.getSelection();
        if (selection != null) {
            this.mSelectionItem = selection;
            addSelection(selection);
        } else {
            updateEndItems();
            updateActionSpinner();
        }
    }

    private void updateEndItems() {
        SliceItem sliceItem;
        if (this.mRowContent == null) {
            return;
        }
        this.mEndContainer.removeAllViews();
        List endItems = this.mRowContent.getEndItems();
        List<SliceAction> list = this.mHeaderActions;
        if (list != null) {
            endItems = list;
        }
        if (this.mRowIndex == 0 && this.mStartItem != null && endItems.isEmpty() && !this.mRowContent.hasTitleItems()) {
            endItems.add(this.mStartItem);
        }
        boolean z = false;
        SliceItem sliceItem2 = null;
        int i = 0;
        int i2 = 0;
        boolean z2 = false;
        boolean z3 = false;
        while (true) {
            if (i >= endItems.size()) {
                break;
            }
            if (endItems.get(i) instanceof SliceItem) {
                sliceItem = (SliceItem) endItems.get(i);
            } else {
                sliceItem = ((SliceActionImpl) endItems.get(i)).getSliceItem();
            }
            if (i2 < 3 && addItem(sliceItem, this.mTintColor, false)) {
                if (sliceItem2 == null && SliceQuery.find(sliceItem, "action") != null) {
                    sliceItem2 = sliceItem;
                }
                i2++;
                if (i2 == 1) {
                    z2 = !this.mToggles.isEmpty() && SliceQuery.find(sliceItem.getSlice(), OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME) == null;
                    z3 = endItems.size() == 1 && SliceQuery.find(sliceItem, "action") != null;
                }
            }
            i++;
        }
        int i3 = 8;
        this.mEndContainer.setVisibility(i2 > 0 ? 0 : 8);
        View view = this.mActionDivider;
        if (this.mRowAction != null && (z2 || (this.mRowContent.hasActionDivider() && z3))) {
            i3 = 0;
        }
        view.setVisibility(i3);
        SliceItem sliceItem3 = this.mStartItem;
        boolean z4 = (sliceItem3 == null || SliceQuery.find(sliceItem3, "action") == null) ? false : true;
        boolean z5 = sliceItem2 != null;
        if (this.mRowAction != null) {
            setViewClickable(this.mRootView, true);
        } else if (z5 != z4 && (i2 == 1 || z4)) {
            if (!this.mToggles.isEmpty()) {
                this.mRowAction = this.mToggles.keySet().iterator().next();
            } else if (!this.mActions.isEmpty() && this.mActions.size() == 1) {
                this.mRowAction = this.mActions.valueAt(0).getAction();
            }
            setViewClickable(this.mRootView, true);
            z = true;
        }
        SliceActionImpl sliceActionImpl = this.mRowAction;
        if (sliceActionImpl == null || z || !this.mLoadingActions.contains(sliceActionImpl.getSliceItem())) {
            return;
        }
        this.mShowActionSpinner = true;
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setLastUpdated(long j) {
        super.setLastUpdated(j);
        RowContent rowContent = this.mRowContent;
        if (rowContent != null) {
            addSubtitle(rowContent.getTitleItem() != null && TextUtils.isEmpty(this.mRowContent.getTitleItem().getSanitizedText()));
        }
    }

    private void addSubtitle(boolean z) {
        SliceItem subtitleItem;
        int subtitleSize;
        int verticalTextPadding;
        CharSequence relativeTimeString;
        if (this.mRowContent == null) {
            return;
        }
        if (getMode() == 1) {
            subtitleItem = this.mRowContent.getSummaryItem();
        } else {
            subtitleItem = this.mRowContent.getSubtitleItem();
        }
        String string = (!this.mShowLastUpdated || this.mLastUpdated == -1 || (relativeTimeString = getRelativeTimeString(this.mLastUpdated)) == null) ? null : getResources().getString(R.string.abc_slice_updated, relativeTimeString);
        CharSequence sanitizedText = subtitleItem != null ? subtitleItem.getSanitizedText() : null;
        boolean z2 = !TextUtils.isEmpty(sanitizedText) || (subtitleItem != null && subtitleItem.hasHint("partial"));
        if (z2) {
            this.mSecondaryText.setText(sanitizedText);
            if (this.mSliceStyle != null) {
                TextView textView = this.mSecondaryText;
                if (this.mIsHeader) {
                    subtitleSize = this.mSliceStyle.getHeaderSubtitleSize();
                } else {
                    subtitleSize = this.mSliceStyle.getSubtitleSize();
                }
                textView.setTextSize(0, subtitleSize);
                this.mSecondaryText.setTextColor(this.mSliceStyle.getSubtitleColor());
                if (this.mIsHeader) {
                    verticalTextPadding = this.mSliceStyle.getVerticalHeaderTextPadding();
                } else {
                    verticalTextPadding = this.mSliceStyle.getVerticalTextPadding();
                }
                this.mSecondaryText.setPadding(0, verticalTextPadding, 0, 0);
            }
        }
        if (string != null) {
            if (!TextUtils.isEmpty(sanitizedText)) {
                string = " · " + ((Object) string);
            }
            SpannableString spannableString = new SpannableString(string);
            spannableString.setSpan(new StyleSpan(2), 0, string.length(), 0);
            this.mLastUpdatedText.setText(spannableString);
            if (this.mSliceStyle != null) {
                this.mLastUpdatedText.setTextSize(0, this.mIsHeader ? this.mSliceStyle.getHeaderSubtitleSize() : this.mSliceStyle.getSubtitleSize());
                this.mLastUpdatedText.setTextColor(this.mSliceStyle.getSubtitleColor());
            }
        }
        this.mLastUpdatedText.setVisibility(TextUtils.isEmpty(string) ? 8 : 0);
        this.mSecondaryText.setVisibility(z2 ? 0 : 8);
        int i = ((this.mRowIndex > 0 || this.mAllowTwoLines) && !z && z2 && TextUtils.isEmpty(string)) ? 2 : 1;
        this.mSecondaryText.setSingleLine(i == 1);
        this.mSecondaryText.setMaxLines(i);
        this.mSecondaryText.requestLayout();
        this.mLastUpdatedText.requestLayout();
    }

    private CharSequence getRelativeTimeString(long j) {
        long jCurrentTimeMillis = System.currentTimeMillis() - j;
        if (jCurrentTimeMillis > 31449600000L) {
            int i = (int) (jCurrentTimeMillis / 31449600000L);
            return getResources().getQuantityString(R.plurals.abc_slice_duration_years, i, Integer.valueOf(i));
        }
        if (jCurrentTimeMillis > TimeInfoUtil.MILLISECOND_OF_A_DAY) {
            int i2 = (int) (jCurrentTimeMillis / TimeInfoUtil.MILLISECOND_OF_A_DAY);
            return getResources().getQuantityString(R.plurals.abc_slice_duration_days, i2, Integer.valueOf(i2));
        }
        if (jCurrentTimeMillis <= 60000) {
            return null;
        }
        int i3 = (int) (jCurrentTimeMillis / 60000);
        return getResources().getQuantityString(R.plurals.abc_slice_duration_min, i3, Integer.valueOf(i3));
    }

    private void setRangeBounds() {
        SliceItem sliceItemFindSubtype = SliceQuery.findSubtype(this.mRangeItem, "int", SliceHints.SUBTYPE_MIN);
        int i = sliceItemFindSubtype != null ? sliceItemFindSubtype.getInt() : 0;
        this.mRangeMinValue = i;
        SliceItem sliceItemFindSubtype2 = SliceQuery.findSubtype(this.mRangeItem, "int", "max");
        this.mRangeMaxValue = sliceItemFindSubtype2 != null ? sliceItemFindSubtype2.getInt() : 100;
        SliceItem sliceItemFindSubtype3 = SliceQuery.findSubtype(this.mRangeItem, "int", "value");
        this.mRangeValue = sliceItemFindSubtype3 != null ? sliceItemFindSubtype3.getInt() - i : 0;
    }

    private void addRange() {
        ProgressBar progressBar;
        Drawable drawableLoadDrawable;
        if (this.mHandler == null) {
            this.mHandler = new Handler();
        }
        boolean zEquals = "action".equals(this.mRangeItem.getFormat());
        if (zEquals) {
            progressBar = new SeekBar(getContext());
        } else {
            progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        }
        Drawable drawableWrap = DrawableCompat.wrap(progressBar.getProgressDrawable());
        if (this.mTintColor != -1 && drawableWrap != null) {
            DrawableCompat.setTint(drawableWrap, this.mTintColor);
            progressBar.setProgressDrawable(drawableWrap);
        }
        progressBar.setMax(this.mRangeMaxValue - this.mRangeMinValue);
        progressBar.setProgress(this.mRangeValue);
        progressBar.setVisibility(0);
        addView(progressBar);
        this.mRangeBar = progressBar;
        if (zEquals) {
            SliceItem inputRangeThumb = this.mRowContent.getInputRangeThumb();
            SeekBar seekBar = (SeekBar) this.mRangeBar;
            if (inputRangeThumb != null && inputRangeThumb.getIcon() != null && (drawableLoadDrawable = inputRangeThumb.getIcon().loadDrawable(getContext())) != null) {
                seekBar.setThumb(drawableLoadDrawable);
            }
            Drawable drawableWrap2 = DrawableCompat.wrap(seekBar.getThumb());
            if (this.mTintColor != -1 && drawableWrap2 != null) {
                DrawableCompat.setTint(drawableWrap2, this.mTintColor);
                seekBar.setThumb(drawableWrap2);
            }
            seekBar.setOnSeekBarChangeListener(this.mSeekBarChangeListener);
        }
    }

    void sendSliderValue() {
        if (this.mRangeItem == null) {
            return;
        }
        try {
            this.mLastSentRangeUpdate = System.currentTimeMillis();
            this.mRangeItem.fireAction(getContext(), new Intent().addFlags(268435456).putExtra("android.app.slice.extra.RANGE_VALUE", this.mRangeValue));
            if (this.mObserver != null) {
                EventInfo eventInfo = new EventInfo(getMode(), 2, 4, this.mRowIndex);
                eventInfo.state = this.mRangeValue;
                this.mObserver.onSliceAction(eventInfo, this.mRangeItem);
            }
        } catch (PendingIntent.CanceledException e) {
            Log.e(TAG, "PendingIntent for slice cannot be sent", e);
        }
    }

    private void addSelection(SliceItem sliceItem) {
        if (this.mHandler == null) {
            this.mHandler = new Handler();
        }
        this.mSelectionOptionKeys = new ArrayList<>();
        this.mSelectionOptionValues = new ArrayList<>();
        List<SliceItem> items = sliceItem.getSlice().getItems();
        for (int i = 0; i < items.size(); i++) {
            SliceItem sliceItem2 = items.get(i);
            if (sliceItem2.hasHint(SliceHints.HINT_SELECTION_OPTION)) {
                SliceItem sliceItemFindSubtype = SliceQuery.findSubtype(sliceItem2, "text", SliceHints.SUBTYPE_SELECTION_OPTION_KEY);
                SliceItem sliceItemFindSubtype2 = SliceQuery.findSubtype(sliceItem2, "text", SliceHints.SUBTYPE_SELECTION_OPTION_VALUE);
                if (sliceItemFindSubtype != null && sliceItemFindSubtype2 != null) {
                    this.mSelectionOptionKeys.add(sliceItemFindSubtype.getText().toString());
                    this.mSelectionOptionValues.add(sliceItemFindSubtype2.getSanitizedText());
                }
            }
        }
        this.mSelectionSpinner = (Spinner) LayoutInflater.from(getContext()).inflate(R.layout.abc_slice_row_selection, (ViewGroup) this, false);
        ArrayAdapter arrayAdapter = new ArrayAdapter(getContext(), R.layout.abc_slice_row_selection_text, this.mSelectionOptionValues);
        arrayAdapter.setDropDownViewResource(R.layout.abc_slice_row_selection_dropdown_text);
        this.mSelectionSpinner.setAdapter((SpinnerAdapter) arrayAdapter);
        addView(this.mSelectionSpinner);
        this.mSelectionSpinner.setOnItemSelectedListener(this);
    }

    private void addAction(SliceActionImpl sliceActionImpl, int i, ViewGroup viewGroup, boolean z) {
        SliceActionView sliceActionView = new SliceActionView(getContext());
        viewGroup.addView(sliceActionView);
        if (viewGroup.getVisibility() == 8) {
            viewGroup.setVisibility(0);
        }
        boolean zIsToggle = sliceActionImpl.isToggle();
        EventInfo eventInfo = new EventInfo(getMode(), !zIsToggle ? 1 : 0, zIsToggle ? 3 : 0, this.mRowIndex);
        if (z) {
            eventInfo.setPosition(0, 0, 1);
        }
        sliceActionView.setAction(sliceActionImpl, eventInfo, this.mObserver, i, this.mLoadingListener);
        if (this.mLoadingActions.contains(sliceActionImpl.getSliceItem())) {
            sliceActionView.setLoading(true);
        }
        if (zIsToggle) {
            this.mToggles.put(sliceActionImpl, sliceActionView);
        } else {
            this.mActions.put(sliceActionImpl, sliceActionView);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v1, types: [android.view.ViewGroup] */
    /* JADX WARN: Type inference failed for: r0v3 */
    /* JADX WARN: Type inference failed for: r0v4 */
    /* JADX WARN: Type inference failed for: r1v6 */
    /* JADX WARN: Type inference failed for: r1v7, types: [android.view.View, android.widget.TextView] */
    /* JADX WARN: Type inference failed for: r1v8 */
    /* JADX WARN: Type inference failed for: r1v9, types: [android.view.View, android.widget.ImageView] */
    /* JADX WARN: Type inference failed for: r6v0, types: [androidx.slice.widget.RowView] */
    private boolean addItem(SliceItem sliceItem, int i, boolean z) {
        IconCompat icon;
        SliceItem sliceItem2;
        boolean zHasHint;
        ?? r0 = z ? this.mStartContainer : this.mEndContainer;
        if (SliceProviderCompat.EXTRA_SLICE.equals(sliceItem.getFormat()) || "action".equals(sliceItem.getFormat())) {
            if (sliceItem.hasHint("shortcut")) {
                addAction(new SliceActionImpl(sliceItem), i, r0, z);
                return true;
            }
            if (sliceItem.getSlice().getItems().size() == 0) {
                return false;
            }
            sliceItem = sliceItem.getSlice().getItems().get(0);
        }
        ?? textView = 0;
        if (OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(sliceItem.getFormat())) {
            icon = sliceItem.getIcon();
            zHasHint = sliceItem.hasHint("no_tint");
            sliceItem2 = null;
        } else {
            if ("long".equals(sliceItem.getFormat())) {
                sliceItem2 = sliceItem;
                icon = null;
            } else {
                icon = null;
                sliceItem2 = null;
            }
            zHasHint = false;
        }
        if (icon != null) {
            boolean z2 = !zHasHint;
            textView = new ImageView(getContext());
            textView.setImageDrawable(icon.loadDrawable(getContext()));
            if (z2 && i != -1) {
                textView.setColorFilter(i);
            }
            r0.addView(textView);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
            int i2 = this.mImageSize;
            layoutParams.width = i2;
            layoutParams.height = i2;
            textView.setLayoutParams(layoutParams);
            int i3 = z2 ? this.mIconSize / 2 : 0;
            textView.setPadding(i3, i3, i3, i3);
        } else if (sliceItem2 != null) {
            textView = new TextView(getContext());
            textView.setText(SliceViewUtil.getTimestampString(getContext(), sliceItem.getLong()));
            if (this.mSliceStyle != null) {
                textView.setTextSize(0, this.mSliceStyle.getSubtitleSize());
                textView.setTextColor(this.mSliceStyle.getSubtitleColor());
            }
            r0.addView(textView);
        }
        return textView != 0;
    }

    private void showSeeMore() {
        final Button button = (Button) LayoutInflater.from(getContext()).inflate(R.layout.abc_slice_row_show_more, (ViewGroup) this, false);
        button.setOnClickListener(new View.OnClickListener() { // from class: androidx.slice.widget.RowView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    if (RowView.this.mObserver != null) {
                        RowView.this.mObserver.onSliceAction(new EventInfo(RowView.this.getMode(), 4, 0, RowView.this.mRowIndex), RowView.this.mRowContent.getSliceItem());
                    }
                    RowView.this.mShowActionSpinner = RowView.this.mRowContent.getSliceItem().fireActionInternal(RowView.this.getContext(), null);
                    if (RowView.this.mShowActionSpinner) {
                        if (RowView.this.mLoadingListener != null) {
                            RowView.this.mLoadingListener.onSliceActionLoading(RowView.this.mRowContent.getSliceItem(), RowView.this.mRowIndex);
                        }
                        RowView.this.mLoadingActions.add(RowView.this.mRowContent.getSliceItem());
                        button.setVisibility(8);
                    }
                    RowView.this.updateActionSpinner();
                } catch (PendingIntent.CanceledException e) {
                    Log.e(RowView.TAG, "PendingIntent for slice cannot be sent", e);
                }
            }
        });
        if (this.mTintColor != -1) {
            button.setTextColor(this.mTintColor);
        }
        this.mSeeMoreView = button;
        this.mRootView.addView(this.mSeeMoreView);
        if (this.mLoadingActions.contains(this.mRowContent.getSliceItem())) {
            this.mShowActionSpinner = true;
            button.setVisibility(8);
            updateActionSpinner();
        }
    }

    void updateActionSpinner() {
        this.mActionSpinner.setVisibility(this.mShowActionSpinner ? 0 : 8);
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setLoadingActions(Set<SliceItem> set) {
        if (set == null) {
            this.mLoadingActions.clear();
            this.mShowActionSpinner = false;
        } else {
            this.mLoadingActions = set;
        }
        updateEndItems();
        updateActionSpinner();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        SliceActionView sliceActionView;
        SliceActionImpl sliceActionImpl = this.mRowAction;
        if (sliceActionImpl == null || sliceActionImpl.getActionItem() == null) {
            return;
        }
        if (this.mRowAction.isToggle()) {
            sliceActionView = this.mToggles.get(this.mRowAction);
        } else {
            sliceActionView = this.mActions.get(this.mRowAction);
        }
        if (sliceActionView != null && !(view instanceof SliceActionView)) {
            sliceActionView.sendAction();
            return;
        }
        if (this.mRowIndex == 0) {
            performClick();
            return;
        }
        try {
            this.mShowActionSpinner = this.mRowAction.getActionItem().fireActionInternal(getContext(), null);
            if (this.mObserver != null) {
                this.mObserver.onSliceAction(new EventInfo(getMode(), 3, 0, this.mRowIndex), this.mRowAction.getSliceItem());
            }
            if (this.mShowActionSpinner && this.mLoadingListener != null) {
                this.mLoadingListener.onSliceActionLoading(this.mRowAction.getSliceItem(), this.mRowIndex);
                this.mLoadingActions.add(this.mRowAction.getSliceItem());
            }
            updateActionSpinner();
        } catch (PendingIntent.CanceledException e) {
            Log.e(TAG, "PendingIntent for slice cannot be sent", e);
        }
    }

    @Override // android.widget.AdapterView.OnItemSelectedListener
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
        if (this.mSelectionItem == null || adapterView != this.mSelectionSpinner || i < 0 || i >= this.mSelectionOptionKeys.size()) {
            return;
        }
        if (this.mObserver != null) {
            this.mObserver.onSliceAction(new EventInfo(getMode(), 5, 6, this.mRowIndex), this.mSelectionItem);
        }
        try {
            if (this.mSelectionItem.fireActionInternal(getContext(), new Intent().addFlags(268435456).putExtra(Slice.EXTRA_SELECTION, this.mSelectionOptionKeys.get(i)))) {
                this.mShowActionSpinner = true;
                if (this.mLoadingListener != null) {
                    this.mLoadingListener.onSliceActionLoading(this.mRowAction.getSliceItem(), this.mRowIndex);
                    this.mLoadingActions.add(this.mRowAction.getSliceItem());
                }
                updateActionSpinner();
            }
        } catch (PendingIntent.CanceledException e) {
            Log.e(TAG, "PendingIntent for slice cannot be sent", e);
        }
    }

    private void setViewClickable(View view, boolean z) {
        view.setOnClickListener(z ? this : null);
        view.setBackground(z ? SliceViewUtil.getDrawable(getContext(), android.R.attr.selectableItemBackground) : null);
        view.setClickable(z);
    }

    @Override // androidx.slice.widget.SliceChildView
    public void resetView() {
        this.mRowContent = null;
        this.mLoadingActions.clear();
        resetViewState();
    }

    private void resetViewState() {
        this.mRootView.setVisibility(0);
        setLayoutDirection(2);
        setViewClickable(this.mRootView, false);
        setViewClickable(this.mContent, false);
        this.mStartContainer.removeAllViews();
        this.mEndContainer.removeAllViews();
        this.mEndContainer.setVisibility(8);
        this.mPrimaryText.setText((CharSequence) null);
        this.mSecondaryText.setText((CharSequence) null);
        this.mLastUpdatedText.setText((CharSequence) null);
        this.mLastUpdatedText.setVisibility(8);
        this.mToggles.clear();
        this.mActions.clear();
        this.mRowAction = null;
        this.mStartItem = null;
        this.mBottomDivider.setVisibility(8);
        this.mActionDivider.setVisibility(8);
        View view = this.mSeeMoreView;
        if (view != null) {
            this.mRootView.removeView(view);
            this.mSeeMoreView = null;
        }
        this.mIsRangeSliding = false;
        this.mRangeHasPendingUpdate = false;
        this.mRangeItem = null;
        this.mRangeMinValue = 0;
        this.mRangeMaxValue = 0;
        this.mRangeValue = 0;
        this.mLastSentRangeUpdate = 0L;
        this.mHandler = null;
        ProgressBar progressBar = this.mRangeBar;
        if (progressBar != null) {
            removeView(progressBar);
            this.mRangeBar = null;
        }
        this.mActionSpinner.setVisibility(8);
        Spinner spinner = this.mSelectionSpinner;
        if (spinner != null) {
            removeView(spinner);
            this.mSelectionSpinner = null;
        }
        this.mSelectionItem = null;
    }
}
