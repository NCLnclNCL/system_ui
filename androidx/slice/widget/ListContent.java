package androidx.slice.widget;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import androidx.slice.SliceMetadata;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceAction;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceHints;
import androidx.slice.core.SliceQuery;
import com.android.systemui.pip.phone.PipMenuActivityController;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
public class ListContent extends SliceContent {
    private RowContent mHeaderContent;
    private SliceAction mPrimaryAction;
    private ArrayList<SliceContent> mRowItems;
    private RowContent mSeeMoreContent;
    private List<SliceAction> mSliceActions;

    public ListContent(@NonNull Slice slice) {
        super(slice);
        this.mRowItems = new ArrayList<>();
        if (this.mSliceItem == null) {
            return;
        }
        populate(slice);
    }

    @Deprecated
    public ListContent(Context context, @NonNull Slice slice) {
        super(slice);
        this.mRowItems = new ArrayList<>();
        if (this.mSliceItem == null) {
            return;
        }
        populate(slice);
    }

    private void populate(Slice slice) {
        if (slice == null) {
            return;
        }
        this.mSliceActions = SliceMetadata.getSliceActions(slice);
        SliceItem sliceItemFindHeaderItem = findHeaderItem(slice);
        if (sliceItemFindHeaderItem != null) {
            this.mHeaderContent = new RowContent(sliceItemFindHeaderItem, 0);
            this.mRowItems.add(this.mHeaderContent);
        }
        SliceItem seeMoreItem = getSeeMoreItem(slice);
        if (seeMoreItem != null) {
            this.mSeeMoreContent = new RowContent(seeMoreItem, -1);
        }
        List<SliceItem> items = slice.getItems();
        for (int i = 0; i < items.size(); i++) {
            SliceItem sliceItem = items.get(i);
            String format = sliceItem.getFormat();
            if (!sliceItem.hasAnyHints(PipMenuActivityController.EXTRA_ACTIONS, "see_more", ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, "ttl", "last_updated") && ("action".equals(format) || SliceProviderCompat.EXTRA_SLICE.equals(format))) {
                if (this.mHeaderContent == null && !sliceItem.hasHint("list_item")) {
                    this.mHeaderContent = new RowContent(sliceItem, 0);
                    this.mRowItems.add(0, this.mHeaderContent);
                } else if (sliceItem.hasHint("list_item")) {
                    if (sliceItem.hasHint("horizontal")) {
                        this.mRowItems.add(new GridContent(sliceItem, i));
                    } else {
                        this.mRowItems.add(new RowContent(sliceItem, i));
                    }
                }
            }
        }
        if (this.mHeaderContent == null && this.mRowItems.size() >= 1) {
            this.mHeaderContent = (RowContent) this.mRowItems.get(0);
            this.mHeaderContent.setIsHeader(true);
        }
        if (this.mRowItems.size() > 0) {
            ArrayList<SliceContent> arrayList = this.mRowItems;
            if (arrayList.get(arrayList.size() - 1) instanceof GridContent) {
                ArrayList<SliceContent> arrayList2 = this.mRowItems;
                ((GridContent) arrayList2.get(arrayList2.size() - 1)).setIsLastIndex(true);
            }
        }
        this.mPrimaryAction = findPrimaryAction();
    }

    @Override // androidx.slice.widget.SliceContent
    public int getHeight(SliceStyle sliceStyle, SliceViewPolicy sliceViewPolicy) {
        return sliceStyle.getListHeight(this, sliceViewPolicy);
    }

    public ArrayList<SliceContent> getRowItems(int i, SliceStyle sliceStyle, SliceViewPolicy sliceViewPolicy) {
        if (sliceViewPolicy.getMode() == 1) {
            return new ArrayList<>(Arrays.asList(getHeader()));
        }
        if (!sliceViewPolicy.isScrollable() && i > 0) {
            return sliceStyle.getListItemsForNonScrollingList(this, i, sliceViewPolicy);
        }
        return getRowItems();
    }

    @Override // androidx.slice.widget.SliceContent
    public boolean isValid() {
        return super.isValid() && this.mRowItems.size() > 0;
    }

    @Nullable
    public RowContent getHeader() {
        return this.mHeaderContent;
    }

    @Nullable
    public List<SliceAction> getSliceActions() {
        return this.mSliceActions;
    }

    @NonNull
    public ArrayList<SliceContent> getRowItems() {
        return this.mRowItems;
    }

    public SliceContent getSeeMoreItem() {
        return this.mSeeMoreContent;
    }

    public int getHeaderTemplateType() {
        return getRowType(this.mHeaderContent, true, this.mSliceActions);
    }

    @Override // androidx.slice.widget.SliceContent
    @Nullable
    public SliceAction getShortcut(@Nullable Context context) {
        SliceAction sliceAction = this.mPrimaryAction;
        return sliceAction != null ? sliceAction : super.getShortcut(context);
    }

    public void showTitleItems(boolean z) {
        RowContent rowContent = this.mHeaderContent;
        if (rowContent != null) {
            rowContent.showTitleItems(z);
        }
    }

    public void showHeaderDivider(boolean z) {
        if (this.mHeaderContent == null || this.mRowItems.size() <= 1) {
            return;
        }
        this.mHeaderContent.showBottomDivider(z);
    }

    public void showActionDividers(boolean z) {
        for (SliceContent sliceContent : this.mRowItems) {
            if (sliceContent instanceof RowContent) {
                ((RowContent) sliceContent).showActionDivider(z);
            }
        }
    }

    @Nullable
    private SliceAction findPrimaryAction() {
        RowContent rowContent = this.mHeaderContent;
        SliceItem primaryAction = rowContent != null ? rowContent.getPrimaryAction() : null;
        if (primaryAction == null) {
            primaryAction = SliceQuery.find(this.mSliceItem, "action", new String[]{"shortcut", ColorSearchIndexablesContract.RawData.COLUMN_TITLE}, (String[]) null);
        }
        if (primaryAction == null) {
            primaryAction = SliceQuery.find(this.mSliceItem, "action", (String) null, (String) null);
        }
        if (primaryAction != null) {
            return new SliceActionImpl(primaryAction);
        }
        return null;
    }

    public static int getRowType(SliceContent sliceContent, boolean z, List<SliceAction> list) {
        if (sliceContent == null) {
            return 0;
        }
        if (sliceContent instanceof GridContent) {
            return 1;
        }
        RowContent rowContent = (RowContent) sliceContent;
        SliceItem primaryAction = rowContent.getPrimaryAction();
        SliceActionImpl sliceActionImpl = primaryAction != null ? new SliceActionImpl(primaryAction) : null;
        if (rowContent.getRange() != null) {
            return "action".equals(rowContent.getRange().getFormat()) ? 4 : 5;
        }
        if (rowContent.getSelection() != null) {
            return 6;
        }
        if (sliceActionImpl != null && sliceActionImpl.isToggle()) {
            return 3;
        }
        if (!z || list == null) {
            return rowContent.getToggleItems().size() > 0 ? 3 : 0;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).isToggle()) {
                return 3;
            }
        }
        return 0;
    }

    public static int getListHeight(List<SliceContent> list, SliceStyle sliceStyle, SliceViewPolicy sliceViewPolicy) {
        if (list == null) {
            return 0;
        }
        SliceContent sliceContent = list.isEmpty() ? null : list.get(0);
        if (list.size() == 1 && !sliceContent.getSliceItem().hasHint("horizontal")) {
            return sliceContent.getHeight(sliceStyle, sliceViewPolicy);
        }
        int height = 0;
        for (int i = 0; i < list.size(); i++) {
            height += list.get(i).getHeight(sliceStyle, sliceViewPolicy);
        }
        return height;
    }

    @Nullable
    private static SliceItem findHeaderItem(@NonNull Slice slice) {
        SliceItem sliceItemFind = SliceQuery.find(slice, SliceProviderCompat.EXTRA_SLICE, (String[]) null, new String[]{"list_item", "shortcut", PipMenuActivityController.EXTRA_ACTIONS, ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, "ttl", "last_updated", "horizontal", SliceHints.HINT_SELECTION_OPTION});
        if (sliceItemFind == null || !isValidHeader(sliceItemFind)) {
            return null;
        }
        return sliceItemFind;
    }

    @Nullable
    private static SliceItem getSeeMoreItem(@NonNull Slice slice) {
        SliceItem sliceItemFindTopLevelItem = SliceQuery.findTopLevelItem(slice, null, null, new String[]{"see_more"}, null);
        if (sliceItemFindTopLevelItem == null || !SliceProviderCompat.EXTRA_SLICE.equals(sliceItemFindTopLevelItem.getFormat())) {
            return null;
        }
        List<SliceItem> items = sliceItemFindTopLevelItem.getSlice().getItems();
        return (items.size() == 1 && "action".equals(items.get(0).getFormat())) ? items.get(0) : sliceItemFindTopLevelItem;
    }

    private static boolean isValidHeader(SliceItem sliceItem) {
        return (!SliceProviderCompat.EXTRA_SLICE.equals(sliceItem.getFormat()) || sliceItem.hasAnyHints(PipMenuActivityController.EXTRA_ACTIONS, ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, "see_more") || SliceQuery.find(sliceItem, "text", (String) null, (String) null) == null) ? false : true;
    }
}
