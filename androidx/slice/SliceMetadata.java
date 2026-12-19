package androidx.slice;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.math.MathUtils;
import androidx.core.util.Pair;
import androidx.mediarouter.media.MediaRouteProviderProtocol;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceAction;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceHints;
import androidx.slice.core.SliceQuery;
import androidx.slice.widget.ListContent;
import androidx.slice.widget.RowContent;
import com.android.systemui.pip.phone.PipMenuActivityController;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public class SliceMetadata {
    public static final int LOADED_ALL = 2;
    public static final int LOADED_NONE = 0;
    public static final int LOADED_PARTIAL = 1;
    private Context mContext;
    private long mExpiry;
    private RowContent mHeaderContent;
    private long mLastUpdated;
    private ListContent mListContent;
    private SliceAction mPrimaryAction;
    private Slice mSlice;
    private List<SliceAction> mSliceActions;
    private int mTemplateType;

    @Retention(RetentionPolicy.SOURCE)
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public @interface SliceLoadingState {
    }

    public static SliceMetadata from(@NonNull Context context, @NonNull Slice slice) {
        return new SliceMetadata(context, slice);
    }

    private SliceMetadata(@NonNull Context context, @NonNull Slice slice) {
        RowContent rowContent;
        this.mSlice = slice;
        this.mContext = context;
        SliceItem sliceItemFind = SliceQuery.find(slice, "long", "ttl", (String) null);
        if (sliceItemFind != null) {
            this.mExpiry = sliceItemFind.getLong();
        }
        SliceItem sliceItemFind2 = SliceQuery.find(slice, "long", "last_updated", (String) null);
        if (sliceItemFind2 != null) {
            this.mLastUpdated = sliceItemFind2.getLong();
        }
        this.mListContent = new ListContent(slice);
        this.mHeaderContent = this.mListContent.getHeader();
        this.mTemplateType = this.mListContent.getHeaderTemplateType();
        this.mPrimaryAction = this.mListContent.getShortcut(this.mContext);
        this.mSliceActions = this.mListContent.getSliceActions();
        if (this.mSliceActions == null && (rowContent = this.mHeaderContent) != null && SliceQuery.hasHints(rowContent.getSliceItem(), "list_item")) {
            ArrayList<SliceItem> endItems = this.mHeaderContent.getEndItems();
            ArrayList arrayList = new ArrayList();
            for (int i = 0; i < endItems.size(); i++) {
                if (SliceQuery.find(endItems.get(i), "action") != null) {
                    arrayList.add(new SliceActionImpl(endItems.get(i)));
                }
            }
            if (arrayList.size() > 0) {
                this.mSliceActions = arrayList;
            }
        }
    }

    @Nullable
    public CharSequence getTitle() {
        SliceAction sliceAction;
        RowContent rowContent = this.mHeaderContent;
        CharSequence text = (rowContent == null || rowContent.getTitleItem() == null) ? null : this.mHeaderContent.getTitleItem().getText();
        return (!TextUtils.isEmpty(text) || (sliceAction = this.mPrimaryAction) == null) ? text : sliceAction.getTitle();
    }

    @Nullable
    public CharSequence getSubtitle() {
        RowContent rowContent = this.mHeaderContent;
        if (rowContent == null || rowContent.getSubtitleItem() == null) {
            return null;
        }
        return this.mHeaderContent.getSubtitleItem().getText();
    }

    @Nullable
    public CharSequence getSummary() {
        RowContent rowContent = this.mHeaderContent;
        if (rowContent == null || rowContent.getSummaryItem() == null) {
            return null;
        }
        return this.mHeaderContent.getSummaryItem().getText();
    }

    @Nullable
    public List<SliceAction> getSliceActions() {
        return this.mSliceActions;
    }

    @Nullable
    public SliceAction getPrimaryAction() {
        return this.mPrimaryAction;
    }

    public int getHeaderType() {
        return this.mTemplateType;
    }

    public boolean hasLargeMode() {
        return this.mListContent.getRowItems().size() > 1;
    }

    public List<SliceAction> getToggles() {
        ArrayList arrayList = new ArrayList();
        SliceAction sliceAction = this.mPrimaryAction;
        if (sliceAction != null && sliceAction.isToggle()) {
            arrayList.add(this.mPrimaryAction);
        } else {
            List<SliceAction> list = this.mSliceActions;
            if (list != null && list.size() > 0) {
                for (int i = 0; i < this.mSliceActions.size(); i++) {
                    SliceAction sliceAction2 = this.mSliceActions.get(i);
                    if (sliceAction2.isToggle()) {
                        arrayList.add(sliceAction2);
                    }
                }
            } else {
                RowContent rowContent = this.mHeaderContent;
                if (rowContent != null) {
                    arrayList.addAll(rowContent.getToggleItems());
                }
            }
        }
        return arrayList;
    }

    public boolean sendToggleAction(SliceAction sliceAction, boolean z) throws PendingIntent.CanceledException {
        if (sliceAction == null) {
            return false;
        }
        sliceAction.getAction().send(this.mContext, 0, new Intent().addFlags(268435456).putExtra("android.app.slice.extra.TOGGLE_STATE", z), null, null);
        return true;
    }

    @Nullable
    public PendingIntent getInputRangeAction() {
        SliceItem range;
        if (this.mTemplateType != 4 || (range = this.mHeaderContent.getRange()) == null) {
            return null;
        }
        return range.getAction();
    }

    public boolean sendInputRangeAction(int i) throws PendingIntent.CanceledException {
        SliceItem range;
        if (this.mTemplateType != 4 || (range = this.mHeaderContent.getRange()) == null) {
            return false;
        }
        Pair<Integer, Integer> range2 = getRange();
        range.fireAction(this.mContext, new Intent().addFlags(268435456).putExtra("android.app.slice.extra.RANGE_VALUE", MathUtils.clamp(i, range2.first.intValue(), range2.second.intValue())));
        return true;
    }

    @Nullable
    public Pair<Integer, Integer> getRange() {
        int i = this.mTemplateType;
        if (i != 4 && i != 5) {
            return null;
        }
        SliceItem range = this.mHeaderContent.getRange();
        SliceItem sliceItemFindSubtype = SliceQuery.findSubtype(range, "int", "max");
        SliceItem sliceItemFindSubtype2 = SliceQuery.findSubtype(range, "int", SliceHints.SUBTYPE_MIN);
        return new Pair<>(Integer.valueOf(sliceItemFindSubtype2 != null ? sliceItemFindSubtype2.getInt() : 0), Integer.valueOf(sliceItemFindSubtype != null ? sliceItemFindSubtype.getInt() : 100));
    }

    @NonNull
    public int getRangeValue() {
        SliceItem sliceItemFindSubtype;
        int i = this.mTemplateType;
        if ((i == 4 || i == 5) && (sliceItemFindSubtype = SliceQuery.findSubtype(this.mHeaderContent.getRange(), "int", "value")) != null) {
            return sliceItemFindSubtype.getInt();
        }
        return -1;
    }

    public boolean isSelection() {
        return this.mTemplateType == 6;
    }

    @Nullable
    public List<String> getSliceKeywords() {
        List<SliceItem> listFindAll;
        ArrayList arrayList = null;
        SliceItem sliceItemFind = SliceQuery.find(this.mSlice, SliceProviderCompat.EXTRA_SLICE, ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS, (String) null);
        if (sliceItemFind != null && (listFindAll = SliceQuery.findAll(sliceItemFind, "text")) != null) {
            arrayList = new ArrayList();
            for (int i = 0; i < listFindAll.size(); i++) {
                String str = (String) listFindAll.get(i).getText();
                if (!TextUtils.isEmpty(str)) {
                    arrayList.add(str);
                }
            }
        }
        return arrayList;
    }

    public int getLoadingState() {
        boolean z = SliceQuery.find(this.mSlice, (String) null, "partial", (String) null) != null;
        if (this.mListContent.isValid()) {
            return z ? 1 : 2;
        }
        return 0;
    }

    public long getExpiry() {
        return this.mExpiry;
    }

    public long getLastUpdatedTime() {
        return this.mLastUpdated;
    }

    public boolean isPermissionSlice() {
        return this.mSlice.hasHint("permission_request");
    }

    public boolean isErrorSlice() {
        return this.mSlice.hasHint(MediaRouteProviderProtocol.SERVICE_DATA_ERROR);
    }

    public boolean isCachedSlice() {
        return this.mSlice.hasHint(SliceHints.HINT_CACHED);
    }

    @Nullable
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static List<SliceAction> getSliceActions(@NonNull Slice slice) {
        SliceItem sliceItemFind = SliceQuery.find(slice, SliceProviderCompat.EXTRA_SLICE, PipMenuActivityController.EXTRA_ACTIONS, (String) null);
        List<SliceItem> listFindAll = sliceItemFind != null ? SliceQuery.findAll(sliceItemFind, SliceProviderCompat.EXTRA_SLICE, new String[]{PipMenuActivityController.EXTRA_ACTIONS, "shortcut"}, (String[]) null) : null;
        if (listFindAll == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList(listFindAll.size());
        for (int i = 0; i < listFindAll.size(); i++) {
            arrayList.add(new SliceActionImpl(listFindAll.get(i)));
        }
        return arrayList;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public boolean isExpired() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this.mExpiry;
        return (j == 0 || j == -1 || jCurrentTimeMillis <= j) ? false : true;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public boolean neverExpires() {
        return this.mExpiry == -1;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public long getTimeToExpiry() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this.mExpiry;
        if (j == 0 || j == -1 || jCurrentTimeMillis > j) {
            return 0L;
        }
        return j - jCurrentTimeMillis;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public ListContent getListContent() {
        return this.mListContent;
    }
}
