package com.coloros.systemui.qs.privacy;

import android.content.Context;
import android.graphics.drawable.Drawable;
import com.android.systemui.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: PrivacyDialogBuilder.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001b\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0002\u0010\u0007J\u0014\u0010\u0014\u001a\u0010\u0012\f\u0012\n \u0010*\u0004\u0018\u00010\u00150\u00150\u0005J\u001a\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00150\u00052\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0005J\u0006\u0010\u0017\u001a\u00020\u000fJ\u001c\u0010\u0018\u001a\u00060\u0019j\u0002`\u001a\"\u0004\b\u0000\u0010\u001b*\b\u0012\u0004\u0012\u0002H\u001b0\u0005H\u0002R)\u0010\b\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020\n\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\u00050\t0\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000e\u001a\n \u0010*\u0004\u0018\u00010\u000f0\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0011\u001a\n \u0010*\u0004\u0018\u00010\u000f0\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\r¨\u0006\u001c"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyDialogBuilder;", "", "context", "Landroid/content/Context;", "itemsList", "", "Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "(Landroid/content/Context;Ljava/util/List;)V", "appsAndTypes", "Lkotlin/Pair;", "Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "Lcom/coloros/systemui/qs/privacy/PrivacyType;", "getAppsAndTypes", "()Ljava/util/List;", "lastSeparator", "", "kotlin.jvm.PlatformType", "separator", "types", "getTypes", "generateIcons", "Landroid/graphics/drawable/Drawable;", "generateIconsForApp", "joinTypes", "joinWithAnd", "Ljava/lang/StringBuilder;", "Lkotlin/text/StringBuilder;", "T", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class PrivacyDialogBuilder {

    @NotNull
    private final List<Pair<PrivacyApplication, List<PrivacyType>>> appsAndTypes;
    private final Context context;
    private final String lastSeparator;
    private final String separator;

    @NotNull
    private final List<PrivacyType> types;

    public PrivacyDialogBuilder(@NotNull Context context, @NotNull List<PrivacyItem> itemsList) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        Intrinsics.checkParameterIsNotNull(itemsList, "itemsList");
        this.context = context;
        this.separator = this.context.getString(R.string.ongoing_privacy_dialog_separator);
        this.lastSeparator = this.context.getString(R.string.ongoing_privacy_dialog_last_separator);
        List<PrivacyItem> list = itemsList;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (PrivacyItem privacyItem : list) {
            PrivacyApplication application = privacyItem.getApplication();
            Object arrayList = linkedHashMap.get(application);
            if (arrayList == null) {
                arrayList = new ArrayList();
                linkedHashMap.put(application, arrayList);
            }
            ((List) arrayList).add(privacyItem.getPrivacyType());
        }
        this.appsAndTypes = CollectionsKt.sortedWith(MapsKt.toList(linkedHashMap), ComparisonsKt.compareBy(new Function1<Pair<? extends PrivacyApplication, ? extends List<? extends PrivacyType>>, Integer>() { // from class: com.coloros.systemui.qs.privacy.PrivacyDialogBuilder.3
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Integer invoke(Pair<? extends PrivacyApplication, ? extends List<? extends PrivacyType>> pair) {
                return Integer.valueOf(invoke2((Pair<PrivacyApplication, ? extends List<? extends PrivacyType>>) pair));
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2(@NotNull Pair<PrivacyApplication, ? extends List<? extends PrivacyType>> it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                return -it.getSecond().size();
            }
        }, new Function1<Pair<? extends PrivacyApplication, ? extends List<? extends PrivacyType>>, PrivacyType>() { // from class: com.coloros.systemui.qs.privacy.PrivacyDialogBuilder.4
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ PrivacyType invoke(Pair<? extends PrivacyApplication, ? extends List<? extends PrivacyType>> pair) {
                return invoke2((Pair<PrivacyApplication, ? extends List<? extends PrivacyType>>) pair);
            }

            @Nullable
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final PrivacyType invoke2(@NotNull Pair<PrivacyApplication, ? extends List<? extends PrivacyType>> it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                return (PrivacyType) CollectionsKt.min((Iterable) it.getSecond());
            }
        }));
        ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList2.add(((PrivacyItem) it.next()).getPrivacyType());
        }
        this.types = CollectionsKt.sorted(CollectionsKt.distinct(arrayList2));
    }

    @NotNull
    public final List<Pair<PrivacyApplication, List<PrivacyType>>> getAppsAndTypes() {
        return this.appsAndTypes;
    }

    @NotNull
    public final List<PrivacyType> getTypes() {
        return this.types;
    }

    @NotNull
    public final List<Drawable> generateIconsForApp(@NotNull List<? extends PrivacyType> types) {
        Intrinsics.checkParameterIsNotNull(types, "types");
        List listSorted = CollectionsKt.sorted(types);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSorted, 10));
        Iterator it = listSorted.iterator();
        while (it.hasNext()) {
            arrayList.add(((PrivacyType) it.next()).getIcon(this.context));
        }
        return arrayList;
    }

    @NotNull
    public final List<Drawable> generateIcons() {
        List<PrivacyType> list = this.types;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(((PrivacyType) it.next()).getIcon(this.context));
        }
        return arrayList;
    }

    private final <T> StringBuilder joinWithAnd(@NotNull List<? extends T> list) {
        List<? extends T> listSubList = list.subList(0, list.size() - 1);
        StringBuilder sb = new StringBuilder();
        String separator = this.separator;
        Intrinsics.checkExpressionValueIsNotNull(separator, "separator");
        StringBuilder sb2 = (StringBuilder) CollectionsKt.joinTo(listSubList, sb, (124 & 2) != 0 ? ", " : separator, (124 & 4) != 0 ? "" : null, (124 & 8) != 0 ? "" : null, (124 & 16) != 0 ? -1 : 0, (124 & 32) != 0 ? "..." : null, (124 & 64) != 0 ? (Function1) null : null);
        sb2.append(this.lastSeparator);
        sb2.append(CollectionsKt.last((List) list));
        return sb2;
    }

    @NotNull
    public final String joinTypes() {
        int size = this.types.size();
        if (size == 0) {
            return "";
        }
        if (size == 1) {
            String name = this.types.get(0).getName(this.context);
            Intrinsics.checkExpressionValueIsNotNull(name, "types[0].getName(context)");
            return name;
        }
        List<PrivacyType> list = this.types;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(((PrivacyType) it.next()).getName(this.context));
        }
        String string = joinWithAnd(arrayList).toString();
        Intrinsics.checkExpressionValueIsNotNull(string, "types.map { it.getName(c….joinWithAnd().toString()");
        return string;
    }
}
