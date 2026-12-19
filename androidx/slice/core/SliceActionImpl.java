package androidx.slice.core;

import android.app.PendingIntent;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.oppo.music.utils.OnlineUtils;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
public class SliceActionImpl implements SliceAction {
    private PendingIntent mAction;
    private SliceItem mActionItem;
    private CharSequence mContentDescription;
    private IconCompat mIcon;
    private int mImageMode;
    private boolean mIsActivity;
    private boolean mIsChecked;
    private boolean mIsToggle;
    private int mPriority;
    private SliceItem mSliceItem;
    private CharSequence mTitle;

    public SliceActionImpl(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence) {
        this(pendingIntent, iconCompat, 0, charSequence);
    }

    public SliceActionImpl(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        this.mImageMode = 3;
        this.mPriority = -1;
        this.mAction = pendingIntent;
        this.mIcon = iconCompat;
        this.mTitle = charSequence;
        this.mImageMode = i;
    }

    public SliceActionImpl(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence, boolean z) {
        this(pendingIntent, iconCompat, 0, charSequence);
        this.mIsChecked = z;
        this.mIsToggle = true;
    }

    public SliceActionImpl(@NonNull PendingIntent pendingIntent, @NonNull CharSequence charSequence, boolean z) {
        this.mImageMode = 3;
        this.mPriority = -1;
        this.mAction = pendingIntent;
        this.mTitle = charSequence;
        this.mIsToggle = true;
        this.mIsChecked = z;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceActionImpl(SliceItem sliceItem) {
        int i;
        this.mImageMode = 3;
        this.mPriority = -1;
        this.mSliceItem = sliceItem;
        SliceItem sliceItemFind = SliceQuery.find(sliceItem, "action");
        if (sliceItemFind == null) {
            return;
        }
        this.mActionItem = sliceItemFind;
        this.mAction = sliceItemFind.getAction();
        SliceItem sliceItemFind2 = SliceQuery.find(sliceItemFind.getSlice(), OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME);
        if (sliceItemFind2 != null) {
            this.mIcon = sliceItemFind2.getIcon();
            if (sliceItemFind2.hasHint("no_tint")) {
                i = sliceItemFind2.hasHint("large") ? 2 : 1;
            } else {
                i = 0;
            }
            this.mImageMode = i;
        }
        SliceItem sliceItemFind3 = SliceQuery.find(sliceItemFind.getSlice(), "text", ColorSearchIndexablesContract.RawData.COLUMN_TITLE, (String) null);
        if (sliceItemFind3 != null) {
            this.mTitle = sliceItemFind3.getSanitizedText();
        }
        SliceItem sliceItemFindSubtype = SliceQuery.findSubtype(sliceItemFind.getSlice(), "text", "content_description");
        if (sliceItemFindSubtype != null) {
            this.mContentDescription = sliceItemFindSubtype.getText();
        }
        this.mIsToggle = "toggle".equals(sliceItemFind.getSubType());
        if (this.mIsToggle) {
            this.mIsChecked = sliceItemFind.hasHint("selected");
        }
        this.mIsActivity = this.mSliceItem.hasHint(SliceHints.HINT_ACTIVITY);
        SliceItem sliceItemFindSubtype2 = SliceQuery.findSubtype(sliceItemFind.getSlice(), "int", SmallApp.PRIORITY);
        this.mPriority = sliceItemFindSubtype2 != null ? sliceItemFindSubtype2.getInt() : -1;
    }

    @Override // androidx.slice.core.SliceAction
    @Nullable
    public SliceActionImpl setContentDescription(@NonNull CharSequence charSequence) {
        this.mContentDescription = charSequence;
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    public SliceActionImpl setChecked(boolean z) {
        this.mIsChecked = z;
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    public SliceActionImpl setPriority(@IntRange(from = 0) int i) {
        this.mPriority = i;
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public PendingIntent getAction() {
        PendingIntent pendingIntent = this.mAction;
        return pendingIntent != null ? pendingIntent : this.mActionItem.getAction();
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public SliceItem getActionItem() {
        return this.mActionItem;
    }

    @Override // androidx.slice.core.SliceAction
    @Nullable
    public IconCompat getIcon() {
        return this.mIcon;
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public CharSequence getTitle() {
        return this.mTitle;
    }

    @Override // androidx.slice.core.SliceAction
    @Nullable
    public CharSequence getContentDescription() {
        return this.mContentDescription;
    }

    @Override // androidx.slice.core.SliceAction
    public int getPriority() {
        return this.mPriority;
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isToggle() {
        return this.mIsToggle;
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isChecked() {
        return this.mIsChecked;
    }

    @Override // androidx.slice.core.SliceAction
    public int getImageMode() {
        return this.mImageMode;
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isDefaultToggle() {
        return this.mIsToggle && this.mIcon == null;
    }

    @Nullable
    public SliceItem getSliceItem() {
        return this.mSliceItem;
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isActivity() {
        return this.mIsActivity;
    }

    @NonNull
    public Slice buildSlice(@NonNull Slice.Builder builder) {
        return builder.addHints("shortcut").addAction(this.mAction, buildSliceContent(builder).build(), getSubtype()).build();
    }

    @NonNull
    public Slice buildPrimaryActionSlice(@NonNull Slice.Builder builder) {
        return buildSliceContent(builder).addHints("shortcut", ColorSearchIndexablesContract.RawData.COLUMN_TITLE).build();
    }

    private Slice.Builder buildSliceContent(@NonNull Slice.Builder builder) {
        Slice.Builder builder2 = new Slice.Builder(builder);
        if (this.mIcon != null) {
            builder2.addIcon(this.mIcon, (String) null, this.mImageMode == 0 ? new String[0] : new String[]{"no_tint"});
        }
        CharSequence charSequence = this.mTitle;
        if (charSequence != null) {
            builder2.addText(charSequence, (String) null, ColorSearchIndexablesContract.RawData.COLUMN_TITLE);
        }
        CharSequence charSequence2 = this.mContentDescription;
        if (charSequence2 != null) {
            builder2.addText(charSequence2, "content_description", new String[0]);
        }
        if (this.mIsToggle && this.mIsChecked) {
            builder2.addHints("selected");
        }
        int i = this.mPriority;
        if (i != -1) {
            builder2.addInt(i, SmallApp.PRIORITY, new String[0]);
        }
        if (this.mIsActivity) {
            builder.addHints(SliceHints.HINT_ACTIVITY);
        }
        return builder2;
    }

    @Nullable
    public String getSubtype() {
        if (this.mIsToggle) {
            return "toggle";
        }
        return null;
    }

    public void setActivity(boolean z) {
        this.mIsActivity = z;
    }
}
