package androidx.slice.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceItem;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceAction;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceQuery;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.oppo.music.utils.OnlineUtils;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class SliceContent {
    protected SliceItem mColorItem;
    protected SliceItem mContentDescr;
    protected SliceItem mLayoutDirItem;
    protected int mRowIndex;
    protected SliceItem mSliceItem;

    public int getHeight(SliceStyle sliceStyle, SliceViewPolicy sliceViewPolicy) {
        return 0;
    }

    public SliceContent(Slice slice) {
        if (slice == null) {
            return;
        }
        init(new SliceItem(slice, SliceProviderCompat.EXTRA_SLICE, (String) null, slice.getHints()));
        this.mRowIndex = -1;
    }

    public SliceContent(SliceItem sliceItem, int i) {
        if (sliceItem == null) {
            return;
        }
        init(sliceItem);
        this.mRowIndex = i;
    }

    private void init(SliceItem sliceItem) {
        this.mSliceItem = sliceItem;
        if (SliceProviderCompat.EXTRA_SLICE.equals(sliceItem.getFormat()) || "action".equals(sliceItem.getFormat())) {
            this.mColorItem = SliceQuery.findTopLevelItem(sliceItem.getSlice(), "int", "color", null, null);
            this.mLayoutDirItem = SliceQuery.findTopLevelItem(sliceItem.getSlice(), "int", "layout_direction", null, null);
        }
        this.mContentDescr = SliceQuery.findSubtype(sliceItem, "text", "content_description");
    }

    @Nullable
    public SliceItem getSliceItem() {
        return this.mSliceItem;
    }

    public int getAccentColor() {
        SliceItem sliceItem = this.mColorItem;
        if (sliceItem != null) {
            return sliceItem.getInt();
        }
        return -1;
    }

    public int getLayoutDir() {
        SliceItem sliceItem = this.mLayoutDirItem;
        if (sliceItem != null) {
            return SliceViewUtil.resolveLayoutDirection(sliceItem.getInt());
        }
        return -1;
    }

    @Nullable
    public CharSequence getContentDescription() {
        SliceItem sliceItem = this.mContentDescr;
        if (sliceItem != null) {
            return sliceItem.getText();
        }
        return null;
    }

    public int getRowIndex() {
        return this.mRowIndex;
    }

    public boolean isValid() {
        return this.mSliceItem != null;
    }

    @Nullable
    public SliceAction getShortcut(@Nullable Context context) {
        SliceItem sliceItemFind;
        SliceItem sliceItemFind2;
        int i;
        int i2;
        SliceItem sliceItem = this.mSliceItem;
        if (sliceItem == null) {
            return null;
        }
        SliceItem sliceItemFind3 = SliceQuery.find(sliceItem, "action", new String[]{ColorSearchIndexablesContract.RawData.COLUMN_TITLE, "shortcut"}, (String[]) null);
        if (sliceItemFind3 != null) {
            sliceItemFind = SliceQuery.find(sliceItemFind3, OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME, ColorSearchIndexablesContract.RawData.COLUMN_TITLE, (String) null);
            sliceItemFind2 = SliceQuery.find(sliceItemFind3, "text", (String) null, (String) null);
        } else {
            sliceItemFind = null;
            sliceItemFind2 = null;
        }
        if (sliceItemFind3 == null) {
            sliceItemFind3 = SliceQuery.find(this.mSliceItem, "action", (String) null, (String) null);
        }
        SliceItem sliceItem2 = sliceItemFind3;
        if (sliceItemFind == null) {
            sliceItemFind = SliceQuery.find(this.mSliceItem, OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME, ColorSearchIndexablesContract.RawData.COLUMN_TITLE, (String) null);
        }
        if (sliceItemFind2 == null) {
            sliceItemFind2 = SliceQuery.find(this.mSliceItem, "text", ColorSearchIndexablesContract.RawData.COLUMN_TITLE, (String) null);
        }
        if (sliceItemFind == null) {
            sliceItemFind = SliceQuery.find(this.mSliceItem, OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME, (String) null, (String) null);
        }
        if (sliceItemFind2 == null) {
            sliceItemFind2 = SliceQuery.find(this.mSliceItem, "text", (String) null, (String) null);
        }
        if (sliceItemFind != null) {
            if (sliceItemFind.hasHint("no_tint")) {
                i2 = sliceItemFind.hasHint("large") ? 2 : 1;
            } else {
                i2 = 0;
            }
            i = i2;
        } else {
            i = 3;
        }
        if (context != null) {
            return fallBackToAppData(context, sliceItemFind2, sliceItemFind, i, sliceItem2);
        }
        if (sliceItemFind == null || sliceItem2 == null || sliceItemFind2 == null) {
            return null;
        }
        return new SliceActionImpl(sliceItem2.getAction(), sliceItemFind.getIcon(), i, sliceItemFind2.getText());
    }

    private SliceAction fallBackToAppData(Context context, SliceItem sliceItem, SliceItem sliceItem2, int i, SliceItem sliceItem3) {
        Intent launchIntentForPackage;
        SliceItem sliceItemFind = SliceQuery.find(this.mSliceItem, SliceProviderCompat.EXTRA_SLICE, (String) null, (String) null);
        if (sliceItemFind == null) {
            return null;
        }
        Uri uri = sliceItemFind.getSlice().getUri();
        IconCompat icon = sliceItem2 != null ? sliceItem2.getIcon() : null;
        CharSequence text = sliceItem != null ? sliceItem.getText() : null;
        if (context != null) {
            PackageManager packageManager = context.getPackageManager();
            ProviderInfo providerInfoResolveContentProvider = packageManager.resolveContentProvider(uri.getAuthority(), 0);
            ApplicationInfo applicationInfo = providerInfoResolveContentProvider != null ? providerInfoResolveContentProvider.applicationInfo : null;
            if (applicationInfo != null) {
                if (icon == null) {
                    icon = SliceViewUtil.createIconFromDrawable(packageManager.getApplicationIcon(applicationInfo));
                    i = 2;
                }
                if (text == null) {
                    text = packageManager.getApplicationLabel(applicationInfo);
                }
                if (sliceItem3 == null && (launchIntentForPackage = packageManager.getLaunchIntentForPackage(applicationInfo.packageName)) != null) {
                    sliceItem3 = new SliceItem(PendingIntent.getActivity(context, 0, launchIntentForPackage, 0), new Slice.Builder(uri).build(), "action", (String) null, new String[0]);
                }
            }
        }
        SliceItem sliceItem4 = sliceItem3 == null ? new SliceItem(PendingIntent.getActivity(context, 0, new Intent(), 0), (Slice) null, "action", (String) null, (String[]) null) : sliceItem3;
        if (text == null || icon == null || sliceItem4 == null) {
            return null;
        }
        return new SliceActionImpl(sliceItem4.getAction(), icon, i, text);
    }
}
