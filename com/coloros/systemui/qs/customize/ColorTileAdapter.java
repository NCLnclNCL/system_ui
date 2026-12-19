package com.coloros.systemui.qs.customize;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.android.systemui.R;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.customize.CustomizeTileView;
import com.android.systemui.qs.tileimpl.QSIconViewImpl;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTileAdapter extends RecyclerView.Adapter<Holder> {
    public static final long CHANGE_DURATION = 300;
    public static final long MOVE_DURATION = 150;
    private static final String TAG = "ColorTileAdapter";
    private List<String> mCurrentSpecs;
    private final RecyclerView.ItemDecoration mDecoration;
    private QSTileHost mHost;
    private final List<ColorTileQueryHelper.ColorTileInfo> mTiles = new ArrayList();
    private boolean mHasChanged = false;
    private int mMinCount = -1;
    private boolean mNeedShowAppLabel = false;

    public ColorTileAdapter(Context context) {
        this.mDecoration = new ColorTileItemDecoration(context);
    }

    public void updateMinCount(int i) {
        this.mMinCount = i;
    }

    public boolean isMinCount() {
        return this.mMinCount != -1 && this.mTiles.size() <= this.mMinCount;
    }

    public void setNeedShowAppLabel(boolean z) {
        this.mNeedShowAppLabel = z;
    }

    public void onTilesChanged(@NonNull List<ColorTileQueryHelper.ColorTileInfo> list) {
        if (this.mHasChanged) {
            ArrayList arrayList = new ArrayList();
            Iterator<ColorTileQueryHelper.ColorTileInfo> it = this.mTiles.iterator();
            while (it.hasNext()) {
                arrayList.add(it.next().spec);
            }
            for (ColorTileQueryHelper.ColorTileInfo colorTileInfo : list) {
                if (!arrayList.contains(colorTileInfo.spec)) {
                    this.mTiles.add(colorTileInfo);
                    notifyItemChanged(this.mTiles.size() - 1);
                }
            }
            Log.d(TAG, "Changed before Tiles is ready");
            return;
        }
        this.mTiles.clear();
        this.mTiles.addAll(list);
        notifyDataSetChanged();
    }

    public void setTilesChanged(boolean z) {
        this.mHasChanged = z;
    }

    public void addTile(ColorTileQueryHelper.ColorTileInfo colorTileInfo, int i) {
        int size;
        if (i > this.mTiles.size() - 1) {
            this.mTiles.add(colorTileInfo);
            size = this.mTiles.size() - 1;
        } else {
            int iMax = Math.max(0, i);
            this.mTiles.add(iMax, colorTileInfo);
            size = iMax;
        }
        notifyItemInserted(size);
    }

    public void removeTile(int i) {
        if (this.mTiles.size() > i) {
            this.mTiles.remove(i);
            notifyItemRemoved(i);
        }
    }

    public void swapTile(int i, int i2) {
        if (i < i2) {
            int i3 = i;
            while (i3 < i2) {
                int i4 = i3 + 1;
                Collections.swap(this.mTiles, i3, i4);
                i3 = i4;
            }
        } else {
            for (int i5 = i; i5 > i2; i5--) {
                Collections.swap(this.mTiles, i5, i5 - 1);
            }
        }
        notifyItemMoved(i, i2);
    }

    public void setTileVisible(int i, boolean z) {
        if (i < 0 || i >= this.mTiles.size() || getTile(i) == null) {
            return;
        }
        getTile(i).visible = z;
        notifyItemChanged(i);
    }

    public ColorTileQueryHelper.ColorTileInfo getTile(int i) {
        if (i < 0 || i >= this.mTiles.size()) {
            return null;
        }
        return this.mTiles.get(i);
    }

    public List<ColorTileQueryHelper.ColorTileInfo> getTiles() {
        return this.mTiles;
    }

    public RecyclerView.ItemDecoration getItemDecoration() {
        return this.mDecoration;
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
    }

    public void saveSpecs(QSTileHost qSTileHost) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < this.mTiles.size() && this.mTiles.get(i) != null; i++) {
            arrayList.add(this.mTiles.get(i).spec);
        }
        qSTileHost.changeTiles(this.mCurrentSpecs, arrayList);
        this.mCurrentSpecs = arrayList;
    }

    public void resetTileSpecs(QSTileHost qSTileHost, List<String> list) {
        qSTileHost.changeTiles(this.mCurrentSpecs, list);
        setTileSpecs(list);
    }

    public void setTileSpecs(List<String> list) {
        if (list.equals(this.mCurrentSpecs)) {
            return;
        }
        this.mCurrentSpecs = list;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    @NonNull
    public Holder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        Context context = viewGroup.getContext();
        FrameLayout frameLayout = (FrameLayout) LayoutInflater.from(context).inflate(R.layout.qs_customize_tile_frame, viewGroup, false);
        frameLayout.addView(new CustomizeTileView(context, new QSIconViewImpl(context)));
        return new Holder(frameLayout);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(@NonNull Holder holder, int i) {
        holder.bind(this.mTiles.get(i), this.mNeedShowAppLabel);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mTiles.size();
    }

    public static class Holder extends RecyclerView.ViewHolder {
        private ColorTileQueryHelper.ColorTileInfo mTileInfo;
        private CustomizeTileView mTileView;

        public Holder(final View view) {
            super(view);
            if (view instanceof FrameLayout) {
                this.mTileView = (CustomizeTileView) ((FrameLayout) view).getChildAt(0);
                this.mTileView.setBackground(null);
                this.mTileView.getIcon().disableAnimation();
                this.mTileView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileAdapter$Holder$vHREdTWoCSkW-9x9QcANGpG-Zw0
                    @Override // android.view.View.OnLongClickListener
                    public final boolean onLongClick(View view2) {
                        return this.f$0.lambda$new$0$ColorTileAdapter$Holder(view, view2);
                    }
                });
            }
        }

        public /* synthetic */ boolean lambda$new$0$ColorTileAdapter$Holder(View view, View view2) {
            if (this.mTileInfo == null) {
                return true;
            }
            view.setVisibility(4);
            this.mTileInfo.visible = false;
            view2.startDragAndDrop(null, new View.DragShadowBuilder(view), this.mTileInfo, 0);
            view2.performHapticFeedback(0, 2);
            return true;
        }

        public void bind(ColorTileQueryHelper.ColorTileInfo colorTileInfo, boolean z) {
            this.mTileInfo = colorTileInfo;
            this.mTileView.handleStateChanged(colorTileInfo.state);
            this.mTileView.setShowAppLabel(z && !colorTileInfo.isSystem);
            this.itemView.setVisibility(colorTileInfo.visible ? 0 : 4);
        }
    }
}
