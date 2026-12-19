package androidx.slice;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.core.SliceAction;
import androidx.slice.core.SliceActionImpl;
import androidx.slice.core.SliceHints;
import androidx.slice.core.SliceQuery;
import androidx.slice.widget.ListContent;
import androidx.versionedparcelable.ParcelUtils;
import com.android.systemui.pip.phone.PipMenuActivityController;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.oppo.music.utils.OnlineUtils;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public class SliceUtils {

    public interface SliceActionListener {
        void onSliceAction(Uri uri, Context context, Intent intent);
    }

    private SliceUtils() {
    }

    @NonNull
    public static Slice stripSlice(@NonNull Slice slice, int i, boolean z) {
        SliceAction shortcut;
        ListContent listContent = new ListContent(slice);
        if (!listContent.isValid()) {
            return slice;
        }
        Slice.Builder builderCopyMetadata = copyMetadata(slice);
        if (i != 1) {
            return (i == 3 && (shortcut = listContent.getShortcut(null)) != null) ? ((SliceActionImpl) shortcut).buildSlice(builderCopyMetadata) : slice;
        }
        builderCopyMetadata.addItem(listContent.getHeader().getSliceItem());
        List<SliceAction> sliceActions = listContent.getSliceActions();
        if (sliceActions != null && sliceActions.size() > 0) {
            Slice.Builder builder = new Slice.Builder(builderCopyMetadata);
            Iterator<SliceAction> it = sliceActions.iterator();
            while (it.hasNext()) {
                builder.addSubSlice(((SliceActionImpl) it.next()).buildSlice(new Slice.Builder(builder).addHints(PipMenuActivityController.EXTRA_ACTIONS)));
            }
            builderCopyMetadata.addSubSlice(builder.addHints(PipMenuActivityController.EXTRA_ACTIONS).build());
        }
        return builderCopyMetadata.build();
    }

    private static Slice.Builder copyMetadata(@NonNull Slice slice) {
        Slice.Builder builder = new Slice.Builder(slice.getUri());
        SliceItem sliceItemFindTopLevelItem = SliceQuery.findTopLevelItem(slice, "long", "ttl", null, null);
        if (sliceItemFindTopLevelItem != null) {
            builder.addLong(sliceItemFindTopLevelItem.getLong(), SliceHints.SUBTYPE_MILLIS, "ttl");
        }
        SliceItem sliceItemFindTopLevelItem2 = SliceQuery.findTopLevelItem(slice, "long", "last_updated", null, null);
        if (sliceItemFindTopLevelItem2 != null) {
            builder.addLong(sliceItemFindTopLevelItem2.getLong(), SliceHints.SUBTYPE_MILLIS, "last_updated");
        }
        SliceItem sliceItemFindTopLevelItem3 = SliceQuery.findTopLevelItem(slice, "int", "color", null, null);
        if (sliceItemFindTopLevelItem3 != null) {
            builder.addInt(sliceItemFindTopLevelItem3.getInt(), "color", new String[0]);
        }
        SliceItem sliceItemFindTopLevelItem4 = SliceQuery.findTopLevelItem(slice, "int", "layout_direction", null, null);
        if (sliceItemFindTopLevelItem4 != null) {
            builder.addInt(sliceItemFindTopLevelItem4.getInt(), "layout_direction", new String[0]);
        }
        List<String> sliceKeywords = SliceMetadata.from(null, slice).getSliceKeywords();
        if (sliceKeywords != null && sliceKeywords.size() > 0) {
            Slice.Builder builder2 = new Slice.Builder(builder);
            Iterator<String> it = sliceKeywords.iterator();
            while (it.hasNext()) {
                builder2.addText(it.next(), (String) null, new String[0]);
            }
            builder.addSubSlice(builder2.addHints(ColorSearchIndexablesContract.RawData.COLUMN_KEYWORDS).build());
        }
        List<String> hints = slice.getHints();
        if (hints.size() > 0) {
            builder.addHints(hints);
        }
        return builder;
    }

    public static void serializeSlice(@NonNull Slice slice, @NonNull final Context context, @NonNull OutputStream outputStream, @NonNull final SerializeOptions serializeOptions) throws IllegalArgumentException {
        synchronized (SliceItemHolder.sSerializeLock) {
            SliceItemHolder.sHandler = new SliceItemHolder.HolderHandler() { // from class: androidx.slice.SliceUtils.1
                @Override // androidx.slice.SliceItemHolder.HolderHandler
                public void handle(SliceItemHolder sliceItemHolder, String str) {
                    SliceUtils.handleOptions(context, sliceItemHolder, str, serializeOptions);
                }
            };
            ParcelUtils.toOutputStream(slice, outputStream);
            SliceItemHolder.sHandler = null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:18:0x0034  */
    static void handleOptions(Context context, SliceItemHolder sliceItemHolder, String str, SerializeOptions serializeOptions) {
        byte b;
        int iHashCode = str.hashCode();
        if (iHashCode != -1422950858) {
            if (iHashCode != 100313435) {
                if (iHashCode == 100358090 && str.equals("input")) {
                    b = 1;
                } else {
                    b = -1;
                }
            } else if (str.equals(OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME)) {
                b = 0;
            } else {
                b = -1;
            }
        } else if (str.equals("action")) {
            b = 2;
        } else {
            b = -1;
        }
        if (b == 0) {
            int imageMode = serializeOptions.getImageMode();
            if (imageMode == 0) {
                throw new IllegalArgumentException("Cannot serialize icon");
            }
            if (imageMode == 1) {
                sliceItemHolder.mVersionedParcelable = null;
                return;
            } else {
                if (imageMode != 2) {
                    return;
                }
                sliceItemHolder.mVersionedParcelable = convert(context, (IconCompat) sliceItemHolder.mVersionedParcelable, serializeOptions);
                return;
            }
        }
        if (b == 1) {
            if (serializeOptions.getActionMode() == 0) {
                throw new IllegalArgumentException("Cannot serialize action");
            }
            sliceItemHolder.mParcelable = null;
        } else {
            if (b != 2) {
                return;
            }
            int actionMode = serializeOptions.getActionMode();
            if (actionMode == 0) {
                throw new IllegalArgumentException("Cannot serialize action");
            }
            if (actionMode == 1) {
                sliceItemHolder.mVersionedParcelable = null;
            } else {
                if (actionMode != 2) {
                    return;
                }
                sliceItemHolder.mParcelable = null;
            }
        }
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static IconCompat convert(Context context, IconCompat iconCompat, SerializeOptions serializeOptions) {
        if (iconCompat.getType() == 2) {
            return iconCompat;
        }
        byte[] bArrConvertToBytes = SliceXml.convertToBytes(iconCompat, context, serializeOptions);
        return IconCompat.createWithData(bArrConvertToBytes, 0, bArrConvertToBytes.length);
    }

    @NonNull
    public static Slice parseSlice(@NonNull final Context context, @NonNull InputStream inputStream, @NonNull String str, @NonNull final SliceActionListener sliceActionListener) throws SliceParseException, IOException {
        Slice slice;
        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        String name = Slice.class.getName();
        bufferedInputStream.mark(name.length() + 4);
        boolean zDoesStreamStartWith = doesStreamStartWith(name, bufferedInputStream);
        bufferedInputStream.reset();
        if (zDoesStreamStartWith) {
            final SliceItem.ActionHandler actionHandler = new SliceItem.ActionHandler() { // from class: androidx.slice.SliceUtils.2
                @Override // androidx.slice.SliceItem.ActionHandler
                public void onAction(SliceItem sliceItem, Context context2, Intent intent) {
                    sliceActionListener.onSliceAction(sliceItem.getSlice().getUri(), context2, intent);
                }
            };
            synchronized (SliceItemHolder.sSerializeLock) {
                SliceItemHolder.sHandler = new SliceItemHolder.HolderHandler() { // from class: androidx.slice.SliceUtils.3
                    @Override // androidx.slice.SliceItemHolder.HolderHandler
                    public void handle(SliceItemHolder sliceItemHolder, String str2) {
                        SliceUtils.setActionsAndUpdateIcons(sliceItemHolder, actionHandler, context, str2);
                    }
                };
                slice = (Slice) ParcelUtils.fromInputStream(bufferedInputStream);
                slice.mHints = (String[]) ArrayUtils.appendElement(String.class, slice.mHints, SliceHints.HINT_CACHED);
                SliceItemHolder.sHandler = null;
            }
            return slice;
        }
        Slice slice2 = SliceXml.parseSlice(context, bufferedInputStream, str, sliceActionListener);
        slice2.mHints = (String[]) ArrayUtils.appendElement(String.class, slice2.mHints, SliceHints.HINT_CACHED);
        return slice2;
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0024  */
    static void setActionsAndUpdateIcons(SliceItemHolder sliceItemHolder, SliceItem.ActionHandler actionHandler, Context context, String str) {
        byte b;
        int iHashCode = str.hashCode();
        if (iHashCode != -1422950858) {
            if (iHashCode == 100313435 && str.equals(OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME)) {
                b = 0;
            } else {
                b = -1;
            }
        } else if (str.equals("action")) {
            b = 1;
        } else {
            b = -1;
        }
        if (b != 0) {
            if (b != 1) {
                return;
            }
            sliceItemHolder.mCallback = actionHandler;
        } else if (sliceItemHolder.mVersionedParcelable instanceof IconCompat) {
            ((IconCompat) sliceItemHolder.mVersionedParcelable).checkResource(context);
        }
    }

    private static boolean doesStreamStartWith(String str, BufferedInputStream bufferedInputStream) {
        byte[] bArr = new byte[str.getBytes(Charset.forName("UTF-16")).length];
        try {
            if (bufferedInputStream.read(bArr, 0, 4) >= 0 && bufferedInputStream.read(bArr, 0, bArr.length) >= 0) {
                return str.equals(new String(bArr, "UTF-16"));
            }
            return false;
        } catch (IOException unused) {
            return false;
        }
    }

    public static class SerializeOptions {
        public static final int MODE_CONVERT = 2;
        public static final int MODE_REMOVE = 1;
        public static final int MODE_THROW = 0;
        private int mActionMode = 0;
        private int mImageMode = 0;
        private int mMaxWidth = 1000;
        private int mMaxHeight = 1000;
        private Bitmap.CompressFormat mFormat = Bitmap.CompressFormat.PNG;
        private int mQuality = 100;

        /* JADX WARN: Code duplicated, block: B:18:0x0034  */
        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public void checkThrow(String str) {
            byte b;
            int iHashCode = str.hashCode();
            if (iHashCode != -1422950858) {
                if (iHashCode != 100313435) {
                    if (iHashCode == 100358090 && str.equals("input")) {
                        b = 1;
                    } else {
                        b = -1;
                    }
                } else if (str.equals(OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME)) {
                    b = 2;
                } else {
                    b = -1;
                }
            } else if (str.equals("action")) {
                b = 0;
            } else {
                b = -1;
            }
            if (b == 0 || b == 1) {
                if (this.mActionMode != 0) {
                    return;
                }
            } else if (b != 2 || this.mImageMode != 0) {
                return;
            }
            throw new IllegalArgumentException(str + " cannot be serialized");
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public int getActionMode() {
            return this.mActionMode;
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public int getImageMode() {
            return this.mImageMode;
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public int getMaxWidth() {
            return this.mMaxWidth;
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public int getMaxHeight() {
            return this.mMaxHeight;
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public Bitmap.CompressFormat getFormat() {
            return this.mFormat;
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public int getQuality() {
            return this.mQuality;
        }

        public SerializeOptions setActionMode(int i) {
            this.mActionMode = i;
            return this;
        }

        public SerializeOptions setImageMode(int i) {
            this.mImageMode = i;
            return this;
        }

        public SerializeOptions setMaxImageWidth(int i) {
            this.mMaxWidth = i;
            return this;
        }

        public SerializeOptions setMaxImageHeight(int i) {
            this.mMaxHeight = i;
            return this;
        }

        public SerializeOptions setImageConversionFormat(Bitmap.CompressFormat compressFormat, int i) {
            this.mFormat = compressFormat;
            this.mQuality = i;
            return this;
        }
    }

    public static class SliceParseException extends Exception {
        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public SliceParseException(String str, Throwable th) {
            super(str, th);
        }

        @RestrictTo({RestrictTo.Scope.LIBRARY})
        public SliceParseException(String str) {
            super(str);
        }
    }
}
