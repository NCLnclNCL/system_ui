package androidx.slice.builders.impl;

import android.app.PendingIntent;
import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.mediarouter.media.MediaRouteProviderProtocol;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import androidx.slice.SliceSpec;
import androidx.slice.builders.GridRowBuilder;
import androidx.slice.builders.SelectionBuilder;
import androidx.slice.builders.SliceAction;
import androidx.slice.core.SliceHints;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import java.time.Duration;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class ListBuilderBasicImpl extends TemplateBuilderImpl implements ListBuilder {
    private IconCompat mIconCompat;
    boolean mIsError;
    private Set<String> mKeywords;
    private SliceAction mSliceAction;
    private CharSequence mSubtitle;
    private CharSequence mTitle;

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addAction(SliceAction sliceAction) {
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setSeeMoreAction(PendingIntent pendingIntent) {
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setSeeMoreRow(androidx.slice.builders.ListBuilder.RowBuilder rowBuilder) {
    }

    public ListBuilderBasicImpl(Slice.Builder builder, SliceSpec sliceSpec) {
        super(builder, sliceSpec);
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addRow(androidx.slice.builders.ListBuilder.RowBuilder rowBuilder) {
        if (this.mTitle == null && rowBuilder.getTitle() != null) {
            this.mTitle = rowBuilder.getTitle();
        }
        if (this.mSubtitle == null && rowBuilder.getSubtitle() != null) {
            this.mSubtitle = rowBuilder.getSubtitle();
        }
        if (this.mSliceAction == null && rowBuilder.getPrimaryAction() != null) {
            this.mSliceAction = rowBuilder.getPrimaryAction();
        }
        if (this.mSliceAction == null && rowBuilder.getTitleAction() != null) {
            this.mSliceAction = rowBuilder.getTitleAction();
        }
        if (this.mIconCompat != null || rowBuilder.getTitleIcon() == null) {
            return;
        }
        this.mIconCompat = rowBuilder.getTitleIcon();
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addGridRow(GridRowBuilder gridRowBuilder) {
        for (GridRowBuilder.CellBuilder cellBuilder : gridRowBuilder.getCells()) {
            if (this.mTitle == null) {
                if (cellBuilder.getTitle() != null) {
                    this.mTitle = cellBuilder.getTitle();
                } else if (cellBuilder.getSubtitle() != null) {
                    this.mTitle = cellBuilder.getSubtitle();
                } else if (cellBuilder.getCellDescription() != null) {
                    this.mTitle = cellBuilder.getCellDescription();
                }
            }
            if (this.mSubtitle == null && cellBuilder.getSubtitle() != null) {
                this.mSubtitle = cellBuilder.getSubtitle();
            }
            if (this.mTitle != null && this.mSubtitle != null) {
                break;
            }
        }
        if (this.mSliceAction != null || gridRowBuilder.getPrimaryAction() == null) {
            return;
        }
        this.mSliceAction = gridRowBuilder.getPrimaryAction();
        if (this.mTitle != null || this.mSliceAction.getTitle() == null) {
            return;
        }
        this.mTitle = this.mSliceAction.getTitle();
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setHeader(androidx.slice.builders.ListBuilder.HeaderBuilder headerBuilder) {
        if (headerBuilder.getTitle() != null) {
            this.mTitle = headerBuilder.getTitle();
        }
        if (headerBuilder.getSubtitle() != null) {
            this.mSubtitle = headerBuilder.getSubtitle();
        }
        if (headerBuilder.getPrimaryAction() != null) {
            this.mSliceAction = headerBuilder.getPrimaryAction();
        }
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addInputRange(androidx.slice.builders.ListBuilder.InputRangeBuilder inputRangeBuilder) {
        if (this.mTitle == null && inputRangeBuilder.getTitle() != null) {
            this.mTitle = inputRangeBuilder.getTitle();
        }
        if (this.mSubtitle == null && inputRangeBuilder.getSubtitle() != null) {
            this.mSubtitle = inputRangeBuilder.getSubtitle();
        }
        if (this.mSliceAction == null && inputRangeBuilder.getPrimaryAction() != null) {
            this.mSliceAction = inputRangeBuilder.getPrimaryAction();
        }
        if (this.mIconCompat != null || inputRangeBuilder.getThumb() == null) {
            return;
        }
        this.mIconCompat = inputRangeBuilder.getThumb();
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addRange(androidx.slice.builders.ListBuilder.RangeBuilder rangeBuilder) {
        if (this.mTitle == null && rangeBuilder.getTitle() != null) {
            this.mTitle = rangeBuilder.getTitle();
        }
        if (this.mSubtitle == null && rangeBuilder.getSubtitle() != null) {
            this.mSubtitle = rangeBuilder.getSubtitle();
        }
        if (this.mSliceAction != null || rangeBuilder.getPrimaryAction() == null) {
            return;
        }
        this.mSliceAction = rangeBuilder.getPrimaryAction();
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void addSelection(SelectionBuilder selectionBuilder) {
        if (this.mTitle == null && selectionBuilder.getTitle() != null) {
            this.mTitle = selectionBuilder.getTitle();
        }
        if (this.mSubtitle == null && selectionBuilder.getSubtitle() != null) {
            this.mSubtitle = selectionBuilder.getSubtitle();
        }
        if (this.mSliceAction != null || selectionBuilder.getPrimaryAction() == null) {
            return;
        }
        this.mSliceAction = selectionBuilder.getPrimaryAction();
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setColor(@ColorInt int i) {
        getBuilder().addInt(i, "color", new String[0]);
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setKeywords(Set<String> set) {
        this.mKeywords = set;
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setTtl(long j) {
        getBuilder().addTimestamp(j != -1 ? getClock().currentTimeMillis() + j : -1L, SliceHints.SUBTYPE_MILLIS, "ttl");
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    @RequiresApi(26)
    public void setTtl(@Nullable Duration duration) {
        setTtl(duration == null ? -1L : duration.toMillis());
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setIsError(boolean z) {
        this.mIsError = z;
    }

    @Override // androidx.slice.builders.impl.ListBuilder
    public void setLayoutDirection(int i) {
        getBuilder().addInt(i, "layout_direction", new String[0]);
    }

    @Override // androidx.slice.builders.impl.TemplateBuilderImpl
    public void apply(Slice.Builder builder) {
        if (this.mIsError) {
            builder.addHints(MediaRouteProviderProtocol.SERVICE_DATA_ERROR);
        }
        if (this.mKeywords != null) {
            Slice.Builder builder2 = new Slice.Builder(getBuilder());
            Iterator<String> it = this.mKeywords.iterator();
            while (it.hasNext()) {
                builder2.addText(it.next(), (String) null, new String[0]);
            }
            builder.addSubSlice(builder2.addHints(ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS).build());
        }
        Slice.Builder builder3 = new Slice.Builder(getBuilder());
        SliceAction sliceAction = this.mSliceAction;
        if (sliceAction != null) {
            if (this.mTitle == null && sliceAction.getTitle() != null) {
                this.mTitle = this.mSliceAction.getTitle();
            }
            if (this.mIconCompat == null && this.mSliceAction.getIcon() != null) {
                this.mIconCompat = this.mSliceAction.getIcon();
            }
            this.mSliceAction.setPrimaryAction(builder3);
        }
        CharSequence charSequence = this.mTitle;
        if (charSequence != null) {
            builder3.addItem(new SliceItem(charSequence, "text", (String) null, new String[]{ColorSearchIndexablesContract.RawData.COLUMN_TITLE}));
        }
        CharSequence charSequence2 = this.mSubtitle;
        if (charSequence2 != null) {
            builder3.addItem(new SliceItem(charSequence2, "text", (String) null, new String[0]));
        }
        IconCompat iconCompat = this.mIconCompat;
        if (iconCompat != null) {
            builder.addIcon(iconCompat, (String) null, ColorSearchIndexablesContract.RawData.COLUMN_TITLE);
        }
        builder.addSubSlice(builder3.build());
    }
}
