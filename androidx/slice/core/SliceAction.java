package androidx.slice.core;

import android.app.PendingIntent;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.graphics.drawable.IconCompat;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public interface SliceAction {
    @NonNull
    PendingIntent getAction();

    @Nullable
    CharSequence getContentDescription();

    @Nullable
    IconCompat getIcon();

    int getImageMode();

    int getPriority();

    @NonNull
    CharSequence getTitle();

    boolean isActivity();

    boolean isChecked();

    boolean isDefaultToggle();

    boolean isToggle();

    SliceAction setChecked(boolean z);

    @Nullable
    SliceAction setContentDescription(@NonNull CharSequence charSequence);

    SliceAction setPriority(@IntRange(from = 0) int i);
}
