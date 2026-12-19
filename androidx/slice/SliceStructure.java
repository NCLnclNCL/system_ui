package androidx.slice;

import android.net.Uri;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.compat.SliceProviderCompat;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public class SliceStructure {
    private final String mStructure;
    private final Uri mUri;

    public SliceStructure(Slice slice) {
        StringBuilder sb = new StringBuilder();
        getStructure(slice, sb);
        this.mStructure = sb.toString();
        this.mUri = slice.getUri();
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceStructure(SliceItem sliceItem) {
        StringBuilder sb = new StringBuilder();
        getStructure(sliceItem, sb);
        this.mStructure = sb.toString();
        if ("action".equals(sliceItem.getFormat()) || SliceProviderCompat.EXTRA_SLICE.equals(sliceItem.getFormat())) {
            this.mUri = sliceItem.getSlice().getUri();
        } else {
            this.mUri = null;
        }
    }

    @Nullable
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public Uri getUri() {
        return this.mUri;
    }

    public int hashCode() {
        return this.mStructure.hashCode();
    }

    public boolean equals(Object obj) {
        if (obj instanceof SliceStructure) {
            return this.mStructure.equals(((SliceStructure) obj).mStructure);
        }
        return false;
    }

    private static void getStructure(Slice slice, StringBuilder sb) {
        sb.append("s{");
        Iterator<SliceItem> it = slice.getItems().iterator();
        while (it.hasNext()) {
            getStructure(it.next(), sb);
        }
        sb.append("}");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:29:0x005f  */
    private static void getStructure(SliceItem sliceItem, StringBuilder sb) {
        byte b;
        switch (sliceItem.getFormat()) {
            case "action":
                b = 1;
                break;
            case "bundle":
                b = 7;
                break;
            case "int":
                b = 4;
                break;
            case "long":
                b = 5;
                break;
            case "text":
                b = 2;
                break;
            case "image":
                b = 3;
                break;
            case "input":
                b = 6;
                break;
            case "slice":
                b = 0;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            getStructure(sliceItem.getSlice(), sb);
            return;
        }
        if (b == 1) {
            sb.append('a');
            if ("range".equals(sliceItem.getSubType())) {
                sb.append('r');
            }
            getStructure(sliceItem.getSlice(), sb);
            return;
        }
        if (b == 2) {
            sb.append('t');
        } else {
            if (b != 3) {
                return;
            }
            sb.append('i');
        }
    }
}
