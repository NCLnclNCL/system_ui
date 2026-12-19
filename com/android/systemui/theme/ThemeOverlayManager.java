package com.android.systemui.theme;

import android.content.om.OverlayInfo;
import android.content.om.OverlayManager;
import android.os.UserHandle;
import android.util.ArrayMap;
import androidx.annotation.VisibleForTesting;
import com.google.android.collect.Lists;
import com.google.android.collect.Sets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes2.dex */
class ThemeOverlayManager {

    @VisibleForTesting
    static final String ANDROID_PACKAGE = "android";
    private static final boolean DEBUG = false;

    @VisibleForTesting
    static final String SETTINGS_PACKAGE = "com.android.settings";

    @VisibleForTesting
    static final String SYSUI_PACKAGE = "com.android.systemui";
    private static final String TAG = "ThemeOverlayManager";
    private final Executor mExecutor;
    private final String mLauncherPackage;
    private final OverlayManager mOverlayManager;
    private final String mThemePickerPackage;

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_ICON_LAUNCHER = "android.theme.customization.icon_pack.launcher";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_SHAPE = "android.theme.customization.adaptive_icon_shape";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_FONT = "android.theme.customization.font";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_COLOR = "android.theme.customization.accent_color";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_ICON_ANDROID = "android.theme.customization.icon_pack.android";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_ICON_SYSUI = "android.theme.customization.icon_pack.systemui";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_ICON_SETTINGS = "android.theme.customization.icon_pack.settings";

    @VisibleForTesting
    static final String OVERLAY_CATEGORY_ICON_THEME_PICKER = "android.theme.customization.icon_pack.themepicker";
    static final List<String> THEME_CATEGORIES = Lists.newArrayList(new String[]{OVERLAY_CATEGORY_ICON_LAUNCHER, OVERLAY_CATEGORY_SHAPE, OVERLAY_CATEGORY_FONT, OVERLAY_CATEGORY_COLOR, OVERLAY_CATEGORY_ICON_ANDROID, OVERLAY_CATEGORY_ICON_SYSUI, OVERLAY_CATEGORY_ICON_SETTINGS, OVERLAY_CATEGORY_ICON_THEME_PICKER});

    @VisibleForTesting
    static final Set<String> SYSTEM_USER_CATEGORIES = Sets.newHashSet(new String[]{OVERLAY_CATEGORY_COLOR, OVERLAY_CATEGORY_FONT, OVERLAY_CATEGORY_SHAPE, OVERLAY_CATEGORY_ICON_ANDROID, OVERLAY_CATEGORY_ICON_SYSUI});
    private final Map<String, Set<String>> mTargetPackageToCategories = new ArrayMap();
    private final Map<String, String> mCategoryToTargetPackage = new ArrayMap();

    ThemeOverlayManager(OverlayManager overlayManager, Executor executor, String str, String str2) {
        this.mOverlayManager = overlayManager;
        this.mExecutor = executor;
        this.mLauncherPackage = str;
        this.mThemePickerPackage = str2;
        this.mTargetPackageToCategories.put("android", Sets.newHashSet(new String[]{OVERLAY_CATEGORY_COLOR, OVERLAY_CATEGORY_FONT, OVERLAY_CATEGORY_SHAPE, OVERLAY_CATEGORY_ICON_ANDROID}));
        this.mTargetPackageToCategories.put("com.android.systemui", Sets.newHashSet(new String[]{OVERLAY_CATEGORY_ICON_SYSUI}));
        this.mTargetPackageToCategories.put(SETTINGS_PACKAGE, Sets.newHashSet(new String[]{OVERLAY_CATEGORY_ICON_SETTINGS}));
        this.mTargetPackageToCategories.put(this.mLauncherPackage, Sets.newHashSet(new String[]{OVERLAY_CATEGORY_ICON_LAUNCHER}));
        this.mTargetPackageToCategories.put(this.mThemePickerPackage, Sets.newHashSet(new String[]{OVERLAY_CATEGORY_ICON_THEME_PICKER}));
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_COLOR, "android");
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_FONT, "android");
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_SHAPE, "android");
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_ICON_ANDROID, "android");
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_ICON_SYSUI, "com.android.systemui");
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_ICON_SETTINGS, SETTINGS_PACKAGE);
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_ICON_LAUNCHER, this.mLauncherPackage);
        this.mCategoryToTargetPackage.put(OVERLAY_CATEGORY_ICON_THEME_PICKER, this.mThemePickerPackage);
    }

    void applyCurrentUserOverlays(Map<String, String> map, Set<UserHandle> set) {
        final HashSet hashSet = new HashSet(THEME_CATEGORIES);
        hashSet.removeAll(map.keySet());
        Set set2 = (Set) hashSet.stream().map(new Function() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$XHd3K8Vp7fhFb4ucZudIi42URZk
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return this.f$0.lambda$applyCurrentUserOverlays$0$ThemeOverlayManager((String) obj);
            }
        }).collect(Collectors.toSet());
        final ArrayList arrayList = new ArrayList();
        set2.forEach(new Consumer() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$Ce247HGCsGLtUA2wdEQCGlPUIx4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$applyCurrentUserOverlays$1$ThemeOverlayManager(arrayList, (String) obj);
            }
        });
        Map map2 = (Map) arrayList.stream().filter(new Predicate() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$FzQkanwY8TEeM97QNlP4yjS7F4s
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return this.f$0.lambda$applyCurrentUserOverlays$2$ThemeOverlayManager((OverlayInfo) obj);
            }
        }).filter(new Predicate() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$rD72NeWKvvYjih6pAWlvN555mFM
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return hashSet.contains(((OverlayInfo) obj).category);
            }
        }).filter(new Predicate() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$vK2aROqMaNCgMb7ixs5bp0NF79c
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((OverlayInfo) obj).isEnabled();
            }
        }).collect(Collectors.toMap(new Function() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$tpreaivLMVK4R3Uf26BCg27-Af8
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((OverlayInfo) obj).category;
            }
        }, new Function() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$GlioDk646gj_04NkaTcsRN_awI4
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((OverlayInfo) obj).packageName;
            }
        }));
        for (String str : THEME_CATEGORIES) {
            if (map.containsKey(str)) {
                setEnabled(map.get(str), str, set, true);
            } else if (map2.containsKey(str)) {
                setEnabled((String) map2.get(str), str, set, false);
            }
        }
    }

    public /* synthetic */ String lambda$applyCurrentUserOverlays$0$ThemeOverlayManager(String str) {
        return this.mCategoryToTargetPackage.get(str);
    }

    public /* synthetic */ void lambda$applyCurrentUserOverlays$1$ThemeOverlayManager(List list, String str) {
        list.addAll(this.mOverlayManager.getOverlayInfosForTarget(str, UserHandle.SYSTEM));
    }

    public /* synthetic */ boolean lambda$applyCurrentUserOverlays$2$ThemeOverlayManager(OverlayInfo overlayInfo) {
        return this.mTargetPackageToCategories.get(overlayInfo.targetPackageName).contains(overlayInfo.category);
    }

    private void setEnabled(String str, String str2, Set<UserHandle> set, boolean z) {
        Iterator<UserHandle> it = set.iterator();
        while (it.hasNext()) {
            setEnabledAsync(str, it.next(), z);
        }
        if (set.contains(UserHandle.SYSTEM) || !SYSTEM_USER_CATEGORIES.contains(str2)) {
            return;
        }
        setEnabledAsync(str, UserHandle.SYSTEM, z);
    }

    private void setEnabledAsync(final String str, final UserHandle userHandle, final boolean z) {
        this.mExecutor.execute(new Runnable() { // from class: com.android.systemui.theme.-$$Lambda$ThemeOverlayManager$Za-49vHyQK-Yiveq0XqQrGRFGHg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setEnabledAsync$7$ThemeOverlayManager(str, userHandle, z);
            }
        });
    }

    public /* synthetic */ void lambda$setEnabledAsync$7$ThemeOverlayManager(String str, UserHandle userHandle, boolean z) {
        if (z) {
            this.mOverlayManager.setEnabledExclusiveInCategory(str, userHandle);
        } else {
            this.mOverlayManager.setEnabled(str, false, userHandle);
        }
    }
}
