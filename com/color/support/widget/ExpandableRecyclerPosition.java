package com.color.support.widget;

import android.widget.ExpandableListView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class ExpandableRecyclerPosition {
    public static final int CHILD = 1;
    public static final int GROUP = 2;
    private static final int MAX_POOL_SIZE = 5;
    private static ArrayList<ExpandableRecyclerPosition> sPool = new ArrayList<>(5);
    public int childPos;
    int flatListPos;
    public int groupPos;
    public int type;

    private void resetState() {
        this.groupPos = 0;
        this.childPos = 0;
        this.flatListPos = 0;
        this.type = 0;
    }

    private ExpandableRecyclerPosition() {
    }

    long getPackedPosition() {
        if (this.type == 1) {
            return ExpandableListView.getPackedPositionForChild(this.groupPos, this.childPos);
        }
        return ExpandableListView.getPackedPositionForGroup(this.groupPos);
    }

    static ExpandableRecyclerPosition obtainGroupPosition(int i) {
        return obtain(2, i, 0, 0);
    }

    static ExpandableRecyclerPosition obtainChildPosition(int i, int i2) {
        return obtain(1, i, i2, 0);
    }

    static ExpandableRecyclerPosition obtainPosition(long j) {
        if (j == 4294967295L) {
            return null;
        }
        ExpandableRecyclerPosition recycledOrCreate = getRecycledOrCreate();
        recycledOrCreate.groupPos = ExpandableListView.getPackedPositionGroup(j);
        if (ExpandableListView.getPackedPositionType(j) == 1) {
            recycledOrCreate.type = 1;
            recycledOrCreate.childPos = ExpandableListView.getPackedPositionChild(j);
        } else {
            recycledOrCreate.type = 2;
        }
        return recycledOrCreate;
    }

    static ExpandableRecyclerPosition obtain(int i, int i2, int i3, int i4) {
        ExpandableRecyclerPosition recycledOrCreate = getRecycledOrCreate();
        recycledOrCreate.type = i;
        recycledOrCreate.groupPos = i2;
        recycledOrCreate.childPos = i3;
        recycledOrCreate.flatListPos = i4;
        return recycledOrCreate;
    }

    private static ExpandableRecyclerPosition getRecycledOrCreate() {
        synchronized (sPool) {
            if (sPool.size() > 0) {
                ExpandableRecyclerPosition expandableRecyclerPositionRemove = sPool.remove(0);
                expandableRecyclerPositionRemove.resetState();
                return expandableRecyclerPositionRemove;
            }
            return new ExpandableRecyclerPosition();
        }
    }

    public void recycle() {
        synchronized (sPool) {
            if (sPool.size() < 5) {
                sPool.add(this);
            }
        }
    }
}
