package androidx.slice.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.ColorInt;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.SliceItem;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceQuery;
import androidx.slice.view.R;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.systemui.common.CommonConst;
import com.oppo.music.utils.OnlineUtils;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class GridRowView extends SliceChildView implements View.OnClickListener, View.OnTouchListener {
    private static final int MAX_CELL_IMAGES = 1;
    private static final int MAX_CELL_TEXT = 2;
    private static final int MAX_CELL_TEXT_SMALL = 1;
    private static final String TAG = "GridRowView";
    private View mForeground;
    private GridContent mGridContent;
    private int mGutter;
    private int mIconSize;
    private int mLargeImageHeight;
    private int[] mLoc;
    boolean mMaxCellUpdateScheduled;
    int mMaxCells;
    private ViewTreeObserver.OnPreDrawListener mMaxCellsUpdater;
    private int mRowCount;
    private int mRowIndex;
    private int mSmallImageMinWidth;
    private int mSmallImageSize;
    private int mTextPadding;
    private LinearLayout mViewContainer;
    private static final int TITLE_TEXT_LAYOUT = R.layout.abc_slice_title;
    private static final int TEXT_LAYOUT = R.layout.abc_slice_secondary_text;

    public GridRowView(Context context) {
        this(context, null);
    }

    public GridRowView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mMaxCells = -1;
        this.mLoc = new int[2];
        this.mMaxCellsUpdater = new ViewTreeObserver.OnPreDrawListener() { // from class: androidx.slice.widget.GridRowView.1
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                GridRowView gridRowView = GridRowView.this;
                gridRowView.mMaxCells = gridRowView.getMaxCells();
                GridRowView.this.populateViews();
                GridRowView.this.getViewTreeObserver().removeOnPreDrawListener(this);
                GridRowView.this.mMaxCellUpdateScheduled = false;
                return true;
            }
        };
        Resources resources = getContext().getResources();
        this.mViewContainer = new LinearLayout(getContext());
        this.mViewContainer.setOrientation(0);
        addView(this.mViewContainer, new FrameLayout.LayoutParams(-1, -1));
        this.mViewContainer.setGravity(16);
        this.mIconSize = resources.getDimensionPixelSize(R.dimen.abc_slice_icon_size);
        this.mSmallImageSize = resources.getDimensionPixelSize(R.dimen.abc_slice_small_image_size);
        this.mLargeImageHeight = resources.getDimensionPixelSize(R.dimen.abc_slice_grid_image_only_height);
        this.mSmallImageMinWidth = resources.getDimensionPixelSize(R.dimen.abc_slice_grid_image_min_width);
        this.mGutter = resources.getDimensionPixelSize(R.dimen.abc_slice_grid_gutter);
        this.mTextPadding = resources.getDimensionPixelSize(R.dimen.abc_slice_grid_text_padding);
        this.mForeground = new View(getContext());
        addView(this.mForeground, new FrameLayout.LayoutParams(-1, -1));
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setInsets(int i, int i2, int i3, int i4) {
        super.setInsets(i, i2, i3, i4);
        this.mViewContainer.setPadding(i, i2 + getExtraTopPadding(), i3, i4 + getExtraBottomPadding());
    }

    private int getExtraTopPadding() {
        GridContent gridContent = this.mGridContent;
        if (gridContent == null || !gridContent.isAllImages() || this.mRowIndex != 0 || this.mSliceStyle == null) {
            return 0;
        }
        return this.mSliceStyle.getGridTopPadding();
    }

    private int getExtraBottomPadding() {
        GridContent gridContent = this.mGridContent;
        if (gridContent == null || !gridContent.isAllImages()) {
            return 0;
        }
        if ((this.mRowIndex == this.mRowCount - 1 || getMode() == 1) && this.mSliceStyle != null) {
            return this.mSliceStyle.getGridBottomPadding();
        }
        return 0;
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        int height = this.mGridContent.getHeight(this.mSliceStyle, this.mViewPolicy) + this.mInsetTop + this.mInsetBottom;
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(height, CommonConst.MATCH_OPPO_FREEZE_APP);
        this.mViewContainer.getLayoutParams().height = height;
        super.onMeasure(i, iMakeMeasureSpec);
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setTint(@ColorInt int i) {
        super.setTint(i);
        if (this.mGridContent != null) {
            resetView();
            populateViews();
        }
    }

    @Override // androidx.slice.widget.SliceChildView
    public void setSliceItem(SliceContent sliceContent, boolean z, int i, int i2, SliceView.OnSliceActionListener onSliceActionListener) {
        resetView();
        setSliceActionListener(onSliceActionListener);
        this.mRowIndex = i;
        this.mRowCount = i2;
        this.mGridContent = (GridContent) sliceContent;
        if (!scheduleMaxCellsUpdate()) {
            populateViews();
        }
        this.mViewContainer.setPadding(this.mInsetStart, this.mInsetTop + getExtraTopPadding(), this.mInsetEnd, this.mInsetBottom + getExtraBottomPadding());
    }

    private boolean scheduleMaxCellsUpdate() {
        GridContent gridContent = this.mGridContent;
        if (gridContent == null || !gridContent.isValid()) {
            return true;
        }
        if (getWidth() == 0) {
            this.mMaxCellUpdateScheduled = true;
            getViewTreeObserver().addOnPreDrawListener(this.mMaxCellsUpdater);
            return true;
        }
        this.mMaxCells = getMaxCells();
        return false;
    }

    int getMaxCells() {
        GridContent gridContent = this.mGridContent;
        if (gridContent == null || !gridContent.isValid() || getWidth() == 0) {
            return -1;
        }
        if (this.mGridContent.getGridContent().size() > 1) {
            return getWidth() / ((this.mGridContent.getLargestImageMode() == 2 ? this.mLargeImageHeight : this.mSmallImageMinWidth) + this.mGutter);
        }
        return 1;
    }

    void populateViews() {
        GridContent gridContent = this.mGridContent;
        if (gridContent == null || !gridContent.isValid()) {
            resetView();
            return;
        }
        if (scheduleMaxCellsUpdate()) {
            return;
        }
        if (this.mGridContent.getLayoutDir() != -1) {
            setLayoutDirection(this.mGridContent.getLayoutDir());
        }
        if (this.mGridContent.getContentIntent() != null) {
            this.mViewContainer.setTag(new Pair(this.mGridContent.getContentIntent(), new EventInfo(getMode(), 3, 1, this.mRowIndex)));
            makeEntireGridClickable(true);
        }
        CharSequence contentDescription = this.mGridContent.getContentDescription();
        if (contentDescription != null) {
            this.mViewContainer.setContentDescription(contentDescription);
        }
        ArrayList<GridContent.CellContent> gridContent2 = this.mGridContent.getGridContent();
        if (this.mGridContent.getLargestImageMode() == 2) {
            this.mViewContainer.setGravity(48);
        } else {
            this.mViewContainer.setGravity(16);
        }
        int i = this.mMaxCells;
        boolean z = this.mGridContent.getSeeMoreItem() != null;
        for (int i2 = 0; i2 < gridContent2.size(); i2++) {
            if (this.mViewContainer.getChildCount() >= i) {
                if (z) {
                    addSeeMoreCount(gridContent2.size() - i);
                    return;
                }
                return;
            }
            addCell(gridContent2.get(i2), i2, Math.min(gridContent2.size(), i));
        }
    }

    private void addSeeMoreCount(int i) {
        ViewGroup viewGroup;
        TextView textView;
        LinearLayout linearLayout = this.mViewContainer;
        View childAt = linearLayout.getChildAt(linearLayout.getChildCount() - 1);
        this.mViewContainer.removeView(childAt);
        SliceItem seeMoreItem = this.mGridContent.getSeeMoreItem();
        int childCount = this.mViewContainer.getChildCount();
        int i2 = this.mMaxCells;
        if ((SliceProviderCompat.EXTRA_SLICE.equals(seeMoreItem.getFormat()) || "action".equals(seeMoreItem.getFormat())) && seeMoreItem.getSlice().getItems().size() > 0) {
            addCell(new GridContent.CellContent(seeMoreItem), childCount, i2);
            return;
        }
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(getContext());
        if (this.mGridContent.isAllImages()) {
            viewGroup = (FrameLayout) layoutInflaterFrom.inflate(R.layout.abc_slice_grid_see_more_overlay, (ViewGroup) this.mViewContainer, false);
            viewGroup.addView(childAt, 0, new FrameLayout.LayoutParams(-1, -1));
            textView = (TextView) viewGroup.findViewById(R.id.text_see_more_count);
        } else {
            viewGroup = (LinearLayout) layoutInflaterFrom.inflate(R.layout.abc_slice_grid_see_more, (ViewGroup) this.mViewContainer, false);
            textView = (TextView) viewGroup.findViewById(R.id.text_see_more_count);
            TextView textView2 = (TextView) viewGroup.findViewById(R.id.text_see_more);
            if (this.mSliceStyle != null) {
                textView2.setTextSize(0, this.mSliceStyle.getGridTitleSize());
                textView2.setTextColor(this.mSliceStyle.getTitleColor());
            }
        }
        this.mViewContainer.addView(viewGroup, new LinearLayout.LayoutParams(0, -1, 1.0f));
        textView.setText(getResources().getString(R.string.abc_slice_more_content, Integer.valueOf(i)));
        EventInfo eventInfo = new EventInfo(getMode(), 4, 1, this.mRowIndex);
        eventInfo.setPosition(2, childCount, i2);
        viewGroup.setTag(new Pair(seeMoreItem, eventInfo));
        makeClickable(viewGroup, true);
    }

    private void addCell(GridContent.CellContent cellContent, int i, int i2) {
        ArrayList arrayList;
        int i3;
        int i4;
        SliceItem sliceItem;
        int i5;
        ArrayList arrayList2;
        String str;
        int i6 = (getMode() == 1 && this.mGridContent.hasImage()) ? 1 : 2;
        LinearLayout linearLayout = new LinearLayout(getContext());
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        ArrayList<SliceItem> cellItems = cellContent.getCellItems();
        SliceItem contentIntent = cellContent.getContentIntent();
        boolean z = cellItems.size() == 1;
        String str2 = "text";
        if (z || getMode() != 1) {
            arrayList = null;
        } else {
            ArrayList arrayList3 = new ArrayList();
            for (SliceItem sliceItem2 : cellItems) {
                if ("text".equals(sliceItem2.getFormat())) {
                    arrayList3.add(sliceItem2);
                }
            }
            Iterator it = arrayList3.iterator();
            while (arrayList3.size() > i6) {
                if (!((SliceItem) it.next()).hasAnyHints(ColorSearchIndexablesContract.RawData.COLUMN_TITLE, "large")) {
                    it.remove();
                }
            }
            arrayList = arrayList3;
        }
        int i7 = 0;
        int i8 = 0;
        SliceItem sliceItem3 = null;
        int i9 = 0;
        boolean z2 = false;
        while (i9 < cellItems.size()) {
            sliceItem3 = cellItems.get(i9);
            String format = sliceItem3.getFormat();
            int iDeterminePadding = determinePadding(sliceItem3);
            if (i8 < i6 && (str2.equals(format) || "long".equals(format))) {
                if (arrayList == null || arrayList.contains(sliceItem3)) {
                    i3 = i7;
                    i4 = i8;
                    sliceItem = sliceItem3;
                    i5 = i9;
                    arrayList2 = arrayList;
                    str = str2;
                    if (addItem(sliceItem3, this.mTintColor, linearLayout, iDeterminePadding, z)) {
                        i8 = i4 + 1;
                        i7 = i3;
                        z2 = true;
                    }
                } else {
                    i3 = i7;
                    i4 = i8;
                    sliceItem = sliceItem3;
                    i5 = i9;
                    arrayList2 = arrayList;
                    str = str2;
                }
                i7 = i3;
                i8 = i4;
                sliceItem3 = sliceItem;
            } else {
                i3 = i7;
                i4 = i8;
                sliceItem = sliceItem3;
                i5 = i9;
                arrayList2 = arrayList;
                str = str2;
                if (i3 < 1 && OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(sliceItem3.getFormat()) && addItem(sliceItem3, this.mTintColor, linearLayout, 0, z)) {
                    i7 = i3 + 1;
                    i8 = i4;
                    z2 = true;
                } else {
                    i7 = i3;
                    i8 = i4;
                    sliceItem3 = sliceItem;
                }
            }
            i9 = i5 + 1;
            str2 = str;
            arrayList = arrayList2;
        }
        if (z2) {
            CharSequence contentDescription = cellContent.getContentDescription();
            if (contentDescription != null) {
                linearLayout.setContentDescription(contentDescription);
            }
            this.mViewContainer.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (i != i2 - 1) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) linearLayout.getLayoutParams();
                marginLayoutParams.setMarginEnd(this.mGutter);
                linearLayout.setLayoutParams(marginLayoutParams);
            }
            if (contentIntent != null) {
                EventInfo eventInfo = new EventInfo(getMode(), 1, 1, this.mRowIndex);
                eventInfo.setPosition(2, i, i2);
                linearLayout.setTag(new Pair(contentIntent, eventInfo));
                makeClickable(linearLayout, true);
            }
        }
    }

    private boolean addItem(SliceItem sliceItem, int i, ViewGroup viewGroup, int i2, boolean z) {
        CharSequence sanitizedText;
        Drawable drawableLoadDrawable;
        ViewGroup.LayoutParams layoutParams;
        String format = sliceItem.getFormat();
        Object obj = null;
        obj = null;
        obj = null;
        if ("text".equals(format) || "long".equals(format)) {
            boolean zHasAnyHints = SliceQuery.hasAnyHints(sliceItem, "large", ColorSearchIndexablesContract.RawData.COLUMN_TITLE);
            TextView textView = (TextView) LayoutInflater.from(getContext()).inflate(zHasAnyHints ? TITLE_TEXT_LAYOUT : TEXT_LAYOUT, (ViewGroup) null);
            if (this.mSliceStyle != null) {
                textView.setTextSize(0, zHasAnyHints ? this.mSliceStyle.getGridTitleSize() : this.mSliceStyle.getGridSubtitleSize());
                textView.setTextColor(zHasAnyHints ? this.mSliceStyle.getTitleColor() : this.mSliceStyle.getSubtitleColor());
            }
            if ("long".equals(format)) {
                sanitizedText = SliceViewUtil.getTimestampString(getContext(), sliceItem.getLong());
            } else {
                sanitizedText = sliceItem.getSanitizedText();
            }
            textView.setText(sanitizedText);
            viewGroup.addView(textView);
            textView.setPadding(0, i2, 0, 0);
            obj = textView;
        } else if (OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(format) && sliceItem.getIcon() != null && (drawableLoadDrawable = sliceItem.getIcon().loadDrawable(getContext())) != null) {
            ImageView imageView = new ImageView(getContext());
            imageView.setImageDrawable(drawableLoadDrawable);
            if (sliceItem.hasHint("large")) {
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                layoutParams = new LinearLayout.LayoutParams(-1, z ? -1 : this.mLargeImageHeight);
            } else {
                boolean z2 = !sliceItem.hasHint("no_tint");
                int i3 = z2 ? this.mIconSize : this.mSmallImageSize;
                imageView.setScaleType(z2 ? ImageView.ScaleType.CENTER_INSIDE : ImageView.ScaleType.CENTER_CROP);
                layoutParams = new LinearLayout.LayoutParams(i3, i3);
            }
            if (i != -1 && !sliceItem.hasHint("no_tint")) {
                imageView.setColorFilter(i);
            }
            viewGroup.addView(imageView, layoutParams);
            obj = imageView;
        }
        return obj != null;
    }

    private int determinePadding(SliceItem sliceItem) {
        if (sliceItem == null) {
            return 0;
        }
        if (OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(sliceItem.getFormat())) {
            return this.mTextPadding;
        }
        if (("text".equals(sliceItem.getFormat()) || "long".equals(sliceItem.getFormat())) && this.mSliceStyle != null) {
            return this.mSliceStyle.getVerticalGridTextPadding();
        }
        return 0;
    }

    private void makeEntireGridClickable(boolean z) {
        this.mViewContainer.setOnTouchListener(z ? this : null);
        this.mViewContainer.setOnClickListener(z ? this : null);
        this.mForeground.setBackground(z ? SliceViewUtil.getDrawable(getContext(), android.R.attr.selectableItemBackground) : null);
        this.mViewContainer.setClickable(z);
    }

    private void makeClickable(View view, boolean z) {
        view.setOnClickListener(z ? this : null);
        int i = android.R.attr.selectableItemBackground;
        if (Build.VERSION.SDK_INT >= 21) {
            i = android.R.attr.selectableItemBackgroundBorderless;
        }
        view.setBackground(z ? SliceViewUtil.getDrawable(getContext(), i) : null);
        view.setClickable(z);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        SliceItem sliceItemFind;
        Pair pair = (Pair) view.getTag();
        SliceItem sliceItem = (SliceItem) pair.first;
        EventInfo eventInfo = (EventInfo) pair.second;
        if (sliceItem == null || (sliceItemFind = SliceQuery.find(sliceItem, "action", (String) null, (String) null)) == null) {
            return;
        }
        try {
            sliceItemFind.fireAction(null, null);
            if (this.mObserver != null) {
                this.mObserver.onSliceAction(eventInfo, sliceItemFind);
            }
        } catch (PendingIntent.CanceledException e) {
            Log.e(TAG, "PendingIntent for slice cannot be sent", e);
        }
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        onForegroundActivated(motionEvent);
        return false;
    }

    private void onForegroundActivated(MotionEvent motionEvent) {
        if (Build.VERSION.SDK_INT >= 21) {
            this.mForeground.getLocationOnScreen(this.mLoc);
            this.mForeground.getBackground().setHotspot((int) (motionEvent.getRawX() - this.mLoc[0]), (int) (motionEvent.getRawY() - this.mLoc[1]));
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mForeground.setPressed(true);
        } else if (actionMasked == 3 || actionMasked == 1 || actionMasked == 2) {
            this.mForeground.setPressed(false);
        }
    }

    @Override // androidx.slice.widget.SliceChildView
    public void resetView() {
        if (this.mMaxCellUpdateScheduled) {
            this.mMaxCellUpdateScheduled = false;
            getViewTreeObserver().removeOnPreDrawListener(this.mMaxCellsUpdater);
        }
        this.mViewContainer.removeAllViews();
        setLayoutDirection(2);
        makeEntireGridClickable(false);
    }
}
