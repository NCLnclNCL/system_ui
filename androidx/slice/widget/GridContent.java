package androidx.slice.widget;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.SliceItem;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceQuery;
import com.android.systemui.pip.phone.PipMenuActivityController;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.oppo.music.utils.OnlineUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
public class GridContent extends SliceContent {
    private boolean mAllImages;
    private ArrayList<CellContent> mGridContent;
    private boolean mHasImage;
    private boolean mIsLastIndex;
    private int mLargestImageMode;
    private int mMaxCellLineCount;
    private SliceItem mPrimaryAction;
    private SliceItem mSeeMoreItem;
    private SliceItem mTitleItem;

    public GridContent(SliceItem sliceItem, int i) {
        super(sliceItem, i);
        this.mGridContent = new ArrayList<>();
        this.mLargestImageMode = 3;
        populate(sliceItem);
    }

    private boolean populate(SliceItem sliceItem) {
        List<SliceItem> items;
        this.mSeeMoreItem = SliceQuery.find(sliceItem, (String) null, "see_more", (String) null);
        SliceItem sliceItem2 = this.mSeeMoreItem;
        if (sliceItem2 != null && SliceProviderCompat.EXTRA_SLICE.equals(sliceItem2.getFormat()) && (items = this.mSeeMoreItem.getSlice().getItems()) != null && items.size() > 0) {
            this.mSeeMoreItem = items.get(0);
        }
        this.mPrimaryAction = SliceQuery.find(sliceItem, SliceProviderCompat.EXTRA_SLICE, new String[]{"shortcut", ColorSearchIndexablesContract.RawData.COLUMN_TITLE}, new String[]{PipMenuActivityController.EXTRA_ACTIONS});
        this.mAllImages = true;
        if (SliceProviderCompat.EXTRA_SLICE.equals(sliceItem.getFormat())) {
            List<SliceItem> listFilterAndProcessItems = filterAndProcessItems(sliceItem.getSlice().getItems());
            for (int i = 0; i < listFilterAndProcessItems.size(); i++) {
                SliceItem sliceItem3 = listFilterAndProcessItems.get(i);
                if (!"content_description".equals(sliceItem3.getSubType())) {
                    processContent(new CellContent(sliceItem3));
                }
            }
        } else {
            processContent(new CellContent(sliceItem));
        }
        return isValid();
    }

    private void processContent(CellContent cellContent) {
        int iMax;
        if (cellContent.isValid()) {
            if (this.mTitleItem == null && cellContent.getTitleItem() != null) {
                this.mTitleItem = cellContent.getTitleItem();
            }
            this.mGridContent.add(cellContent);
            if (!cellContent.isImageOnly()) {
                this.mAllImages = false;
            }
            this.mMaxCellLineCount = Math.max(this.mMaxCellLineCount, cellContent.getTextCount());
            this.mHasImage |= cellContent.hasImage();
            int i = this.mLargestImageMode;
            if (i == 3) {
                iMax = cellContent.getImageMode();
            } else {
                iMax = Math.max(i, cellContent.getImageMode());
            }
            this.mLargestImageMode = iMax;
        }
    }

    @Nullable
    public CharSequence getTitle() {
        SliceItem sliceItem = this.mTitleItem;
        if (sliceItem != null) {
            return sliceItem.getSanitizedText();
        }
        SliceItem sliceItem2 = this.mPrimaryAction;
        if (sliceItem2 != null) {
            return new SliceActionImpl(sliceItem2).getTitle();
        }
        return null;
    }

    @NonNull
    public ArrayList<CellContent> getGridContent() {
        return this.mGridContent;
    }

    @Nullable
    public SliceItem getContentIntent() {
        return this.mPrimaryAction;
    }

    @Nullable
    public SliceItem getSeeMoreItem() {
        return this.mSeeMoreItem;
    }

    @Override // androidx.slice.widget.SliceContent
    public boolean isValid() {
        return super.isValid() && this.mGridContent.size() > 0;
    }

    public boolean isAllImages() {
        return this.mAllImages;
    }

    public int getLargestImageMode() {
        return this.mLargestImageMode;
    }

    private List<SliceItem> filterAndProcessItems(List<SliceItem> list) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < list.size(); i++) {
            SliceItem sliceItem = list.get(i);
            boolean z = true;
            if (!(SliceQuery.find(sliceItem, (String) null, "see_more", (String) null) != null) && !sliceItem.hasAnyHints("shortcut", "see_more", ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, "ttl", "last_updated")) {
                z = false;
            }
            if ("content_description".equals(sliceItem.getSubType())) {
                this.mContentDescr = sliceItem;
            } else if (!z) {
                arrayList.add(sliceItem);
            }
        }
        return arrayList;
    }

    public int getMaxCellLineCount() {
        return this.mMaxCellLineCount;
    }

    public boolean hasImage() {
        return this.mHasImage;
    }

    public boolean getIsLastIndex() {
        return this.mIsLastIndex;
    }

    public void setIsLastIndex(boolean z) {
        this.mIsLastIndex = z;
    }

    @Override // androidx.slice.widget.SliceContent
    public int getHeight(SliceStyle sliceStyle, SliceViewPolicy sliceViewPolicy) {
        return sliceStyle.getGridHeight(this, sliceViewPolicy);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public static class CellContent {
        private SliceItem mContentDescr;
        private SliceItem mContentIntent;
        private boolean mHasImage;
        private int mTextCount;
        private SliceItem mTitleItem;
        private ArrayList<SliceItem> mCellItems = new ArrayList<>();
        private int mImageMode = -1;

        public CellContent(SliceItem sliceItem) {
            populate(sliceItem);
        }

        public boolean populate(SliceItem sliceItem) {
            String format = sliceItem.getFormat();
            if (!sliceItem.hasHint("shortcut") && (SliceProviderCompat.EXTRA_SLICE.equals(format) || "action".equals(format))) {
                List<SliceItem> items = sliceItem.getSlice().getItems();
                if (items.size() == 1 && ("action".equals(items.get(0).getFormat()) || SliceProviderCompat.EXTRA_SLICE.equals(items.get(0).getFormat()))) {
                    this.mContentIntent = items.get(0);
                    items = items.get(0).getSlice().getItems();
                }
                if ("action".equals(format)) {
                    this.mContentIntent = sliceItem;
                }
                this.mTextCount = 0;
                int i = 0;
                for (int i2 = 0; i2 < items.size(); i2++) {
                    SliceItem sliceItem2 = items.get(i2);
                    String format2 = sliceItem2.getFormat();
                    if ("content_description".equals(sliceItem2.getSubType())) {
                        this.mContentDescr = sliceItem2;
                    } else if (this.mTextCount < 2 && ("text".equals(format2) || "long".equals(format2))) {
                        this.mTextCount++;
                        this.mCellItems.add(sliceItem2);
                        SliceItem sliceItem3 = this.mTitleItem;
                        if (sliceItem3 == null || (!sliceItem3.hasHint(ColorSearchIndexablesContract.RawData.COLUMN_TITLE) && sliceItem2.hasHint(ColorSearchIndexablesContract.RawData.COLUMN_TITLE))) {
                            this.mTitleItem = sliceItem2;
                        }
                    } else if (i < 1 && OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(sliceItem2.getFormat())) {
                        if (sliceItem2.hasHint("no_tint")) {
                            this.mImageMode = sliceItem2.hasHint("large") ? 2 : 1;
                        } else {
                            this.mImageMode = 0;
                        }
                        i++;
                        this.mHasImage = true;
                        this.mCellItems.add(sliceItem2);
                    }
                }
            } else if (isValidCellContent(sliceItem)) {
                this.mCellItems.add(sliceItem);
            }
            return isValid();
        }

        @Nullable
        public SliceItem getTitleItem() {
            return this.mTitleItem;
        }

        public SliceItem getContentIntent() {
            return this.mContentIntent;
        }

        public ArrayList<SliceItem> getCellItems() {
            return this.mCellItems;
        }

        private boolean isValidCellContent(SliceItem sliceItem) {
            String format = sliceItem.getFormat();
            if ("content_description".equals(sliceItem.getSubType()) || sliceItem.hasAnyHints(ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, "ttl", "last_updated")) {
                return false;
            }
            return "text".equals(format) || "long".equals(format) || OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(format);
        }

        public boolean isValid() {
            return this.mCellItems.size() > 0 && this.mCellItems.size() <= 3;
        }

        public boolean isImageOnly() {
            return this.mCellItems.size() == 1 && OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME.equals(this.mCellItems.get(0).getFormat());
        }

        public int getTextCount() {
            return this.mTextCount;
        }

        public boolean hasImage() {
            return this.mHasImage;
        }

        public int getImageMode() {
            return this.mImageMode;
        }

        @Nullable
        public CharSequence getContentDescription() {
            SliceItem sliceItem = this.mContentDescr;
            if (sliceItem != null) {
                return sliceItem.getText();
            }
            return null;
        }
    }
}
