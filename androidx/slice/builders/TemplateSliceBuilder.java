package androidx.slice.builders;

import android.content.Context;
import android.net.Uri;
import android.util.Pair;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.Clock;
import androidx.slice.Slice;
import androidx.slice.SliceManager;
import androidx.slice.SliceProvider;
import androidx.slice.SliceSpec;
import androidx.slice.SystemClock;
import androidx.slice.builders.impl.TemplateBuilderImpl;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public abstract class TemplateSliceBuilder {
    private static final String TAG = "TemplateSliceBuilder";
    private final Slice.Builder mBuilder;
    private final Context mContext;
    private final TemplateBuilderImpl mImpl;
    private List<SliceSpec> mSpecs;

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected TemplateBuilderImpl selectImpl() {
        return null;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    abstract void setImpl(TemplateBuilderImpl templateBuilderImpl);

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected TemplateSliceBuilder(TemplateBuilderImpl templateBuilderImpl) {
        this.mContext = null;
        this.mBuilder = null;
        this.mImpl = templateBuilderImpl;
        setImpl(templateBuilderImpl);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public TemplateSliceBuilder(Context context, Uri uri) {
        this.mBuilder = new Slice.Builder(uri);
        this.mContext = context;
        this.mSpecs = getSpecs(uri);
        this.mImpl = selectImpl();
        TemplateBuilderImpl templateBuilderImpl = this.mImpl;
        if (templateBuilderImpl == null) {
            throw new IllegalArgumentException("No valid specs found");
        }
        setImpl(templateBuilderImpl);
    }

    @NonNull
    public Slice build() {
        return this.mImpl.build();
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected Slice.Builder getBuilder() {
        return this.mBuilder;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected boolean checkCompatible(SliceSpec sliceSpec) {
        int size = this.mSpecs.size();
        for (int i = 0; i < size; i++) {
            if (this.mSpecs.get(i).canRender(sliceSpec)) {
                return true;
            }
        }
        return false;
    }

    private List<SliceSpec> getSpecs(Uri uri) {
        if (SliceProvider.getCurrentSpecs() != null) {
            return new ArrayList(SliceProvider.getCurrentSpecs());
        }
        return new ArrayList(SliceManager.getInstance(this.mContext).getPinnedSpecs(uri));
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected Clock getClock() {
        if (SliceProvider.getClock() != null) {
            return SliceProvider.getClock();
        }
        return new SystemClock();
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    static <T> Pair<SliceSpec, Class<? extends TemplateBuilderImpl>> pair(SliceSpec sliceSpec, Class<T> cls) {
        return new Pair<>(sliceSpec, cls);
    }
}
