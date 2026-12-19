package com.coloros.systemui.statusbar.phone;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.statusbar.phone.StatusBarWindowView;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.ThemeReceiver;
import java.util.HashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: StatusBarWindowViewEx.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u00012\u00020\u0002B\u0019\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007J\u0018\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0016J\u0018\u0010\f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\t2\u0006\u0010\u000e\u001a\u00020\tH\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0014J\b\u0010\u0011\u001a\u00020\u0010H\u0014J\u001c\u0010\u0012\u001a\u00020\u00102\b\u0010\u0003\u001a\u0004\u0018\u00010\u00042\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016¨\u0006\u0015"}, d2 = {"Lcom/coloros/systemui/statusbar/phone/StatusBarWindowViewEx;", "Lcom/android/systemui/statusbar/phone/StatusBarWindowView;", "Lcom/coloros/systemui/common/receiver/IReceiverListener;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "getLeftInset", "", "leftInset", "leftCutout", "getRightInset", "rightInset", "rightCutout", "onAttachedToWindow", "", "onDetachedFromWindow", "onReceive", Constants.MessagerConstants.INTENT_KEY, "Landroid/content/Intent;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class StatusBarWindowViewEx extends StatusBarWindowView implements IReceiverListener {
    private HashMap _$_findViewCache;

    public void _$_clearFindViewByIdCache() {
        HashMap map = this._$_findViewCache;
        if (map != null) {
            map.clear();
        }
    }

    public View _$_findCachedViewById(int i) {
        if (this._$_findViewCache == null) {
            this._$_findViewCache = new HashMap();
        }
        View view = (View) this._$_findViewCache.get(Integer.valueOf(i));
        if (view != null) {
            return view;
        }
        View viewFindViewById = findViewById(i);
        this._$_findViewCache.put(Integer.valueOf(i), viewFindViewById);
        return viewFindViewById;
    }

    @Override // com.coloros.systemui.statusbar.phone.IStatusBarWindowViewEx
    public int getLeftInset(int leftInset, int leftCutout) {
        if (leftCutout != 0) {
            return 0;
        }
        return leftInset;
    }

    @Override // com.coloros.systemui.statusbar.phone.IStatusBarWindowViewEx
    public int getRightInset(int rightInset, int rightCutout) {
        if (rightCutout != 0) {
            return 0;
        }
        return rightInset;
    }

    public StatusBarWindowViewEx(@Nullable Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // com.android.systemui.statusbar.phone.StatusBarWindowView, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ThemeReceiver.getInstance().addListener(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ThemeReceiver.getInstance().removeListener(this);
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public void onReceive(@Nullable Context context, @Nullable Intent intent) {
        if (Intrinsics.areEqual("oppo.intent.action.SKIN_CHANGED", intent != null ? intent.getAction() : null)) {
            FragmentHostManager.get(this).reloadFragments();
            this.mService.onOverlayChanged();
        }
    }
}
