package androidx.slice.builders;

import android.app.PendingIntent;
import android.graphics.drawable.Icon;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.remotecallback.RemoteCallback;
import androidx.slice.Slice;
import androidx.slice.core.SliceActionImpl;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public class SliceAction implements androidx.slice.core.SliceAction {
    private SliceActionImpl mSliceAction;

    @RequiresApi(23)
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull Icon icon, @NonNull CharSequence charSequence) {
        this(pendingIntent, icon, 0, charSequence);
    }

    @RequiresApi(23)
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull Icon icon, int i, @NonNull CharSequence charSequence) {
        this(pendingIntent, IconCompat.createFromIcon(icon), i, charSequence);
    }

    @RequiresApi(23)
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull Icon icon, @NonNull CharSequence charSequence, boolean z) {
        this(pendingIntent, IconCompat.createFromIcon(icon), charSequence, z);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence) {
        this(pendingIntent, iconCompat, 0, charSequence);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        this.mSliceAction = new SliceActionImpl(pendingIntent, iconCompat, i, charSequence);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence, boolean z) {
        this.mSliceAction = new SliceActionImpl(pendingIntent, iconCompat, charSequence, z);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceAction(@NonNull PendingIntent pendingIntent, @NonNull CharSequence charSequence, boolean z) {
        this.mSliceAction = new SliceActionImpl(pendingIntent, charSequence, z);
    }

    public static SliceAction create(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        return new SliceAction(pendingIntent, iconCompat, i, charSequence);
    }

    public static SliceAction create(@NonNull RemoteCallback remoteCallback, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        return new SliceAction(remoteCallback.toPendingIntent(), iconCompat, i, charSequence);
    }

    public static SliceAction createDeeplink(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        SliceAction sliceAction = new SliceAction(pendingIntent, iconCompat, i, charSequence);
        sliceAction.mSliceAction.setActivity(true);
        return sliceAction;
    }

    public static SliceAction createDeeplink(@NonNull RemoteCallback remoteCallback, @NonNull IconCompat iconCompat, int i, @NonNull CharSequence charSequence) {
        SliceAction sliceAction = new SliceAction(remoteCallback.toPendingIntent(), iconCompat, i, charSequence);
        sliceAction.mSliceAction.setActivity(true);
        return sliceAction;
    }

    public static SliceAction createToggle(@NonNull PendingIntent pendingIntent, @NonNull CharSequence charSequence, boolean z) {
        return new SliceAction(pendingIntent, charSequence, z);
    }

    public static SliceAction createToggle(@NonNull RemoteCallback remoteCallback, @NonNull CharSequence charSequence, boolean z) {
        return new SliceAction(remoteCallback.toPendingIntent(), charSequence, z);
    }

    public static SliceAction createToggle(@NonNull PendingIntent pendingIntent, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence, boolean z) {
        return new SliceAction(pendingIntent, iconCompat, charSequence, z);
    }

    public static SliceAction createToggle(@NonNull RemoteCallback remoteCallback, @NonNull IconCompat iconCompat, @NonNull CharSequence charSequence, boolean z) {
        return new SliceAction(remoteCallback.toPendingIntent(), iconCompat, charSequence, z);
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public SliceAction setContentDescription(@NonNull CharSequence charSequence) {
        this.mSliceAction.setContentDescription(charSequence);
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public SliceAction setChecked(boolean z) {
        this.mSliceAction.setChecked(z);
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public SliceAction setPriority(@IntRange(from = 0) int i) {
        this.mSliceAction.setPriority(i);
        return this;
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public PendingIntent getAction() {
        return this.mSliceAction.getAction();
    }

    @Override // androidx.slice.core.SliceAction
    @Nullable
    public IconCompat getIcon() {
        return this.mSliceAction.getIcon();
    }

    @Override // androidx.slice.core.SliceAction
    @NonNull
    public CharSequence getTitle() {
        return this.mSliceAction.getTitle();
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isActivity() {
        return this.mSliceAction.isActivity();
    }

    @Override // androidx.slice.core.SliceAction
    @Nullable
    public CharSequence getContentDescription() {
        return this.mSliceAction.getContentDescription();
    }

    @Override // androidx.slice.core.SliceAction
    public int getPriority() {
        return this.mSliceAction.getPriority();
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isToggle() {
        return this.mSliceAction.isToggle();
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isChecked() {
        return this.mSliceAction.isChecked();
    }

    @Override // androidx.slice.core.SliceAction
    public int getImageMode() {
        return this.mSliceAction.getImageMode();
    }

    @Override // androidx.slice.core.SliceAction
    public boolean isDefaultToggle() {
        return this.mSliceAction.isDefaultToggle();
    }

    @NonNull
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public Slice buildSlice(@NonNull Slice.Builder builder) {
        return this.mSliceAction.buildSlice(builder);
    }

    @NonNull
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceActionImpl getImpl() {
        return this.mSliceAction;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public void setPrimaryAction(@NonNull Slice.Builder builder) {
        builder.addAction(this.mSliceAction.getAction(), this.mSliceAction.buildPrimaryActionSlice(builder), this.mSliceAction.getSubtype());
    }
}
