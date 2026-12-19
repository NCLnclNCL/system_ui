package com.color.support.widget;

import android.animation.Animator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.OppoHook;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.AbsListView;
import androidx.recyclerview.widget.ColorLinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.common.CommonConst;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ExpandableRecyclerConnector extends RecyclerView.Adapter {
    private static final long ANIMATION_DURATION = 400;
    private static final int ANIMATION_TYPE = Integer.MIN_VALUE;
    private static final int EXPAND_THRESHOLD = 2;
    private static final int STATE_COLLAPSING = 2;
    private static final int STATE_EXPANDING = 1;
    private static final int STATE_IDLE = 0;
    private static final String TAG = "ExpandableRecyclerConnector";
    private ColorExpandableRecyclerView expandableRecyclerView;
    private ColorExpandableRecyclerAdapter mExpandableListAdapter;
    private int mTotalExpChildrenCount;
    private SparseArray<GroupInfo> groupInfo = new SparseArray<>();
    private SparseArray<ExpandAnimator> animatorSparseArray = new SparseArray<>();
    private SparseArray<List<RecyclerView.ViewHolder>> cacheChildView = new SparseArray<>();
    private SparseArray<List<RecyclerView.ViewHolder>> showChildView = new SparseArray<>();
    private int mMaxExpGroupCount = Integer.MAX_VALUE;
    private final RecyclerView.AdapterDataObserver mDataSetObserver = new MyDataSetObserver();
    private SparseArray<Integer> typeMap = new SparseArray<>();
    private ArrayList<GroupMetadata> mExpGroupMetadataList = new ArrayList<>();

    public ExpandableRecyclerConnector(ColorExpandableRecyclerAdapter colorExpandableRecyclerAdapter, ColorExpandableRecyclerView colorExpandableRecyclerView) {
        this.expandableRecyclerView = colorExpandableRecyclerView;
        setExpandableListAdapter(colorExpandableRecyclerAdapter);
    }

    public void setExpandableListAdapter(ColorExpandableRecyclerAdapter colorExpandableRecyclerAdapter) {
        ColorExpandableRecyclerAdapter colorExpandableRecyclerAdapter2 = this.mExpandableListAdapter;
        if (colorExpandableRecyclerAdapter2 != null) {
            colorExpandableRecyclerAdapter2.unregisterAdapterDataObserver(this.mDataSetObserver);
        }
        this.mExpandableListAdapter = colorExpandableRecyclerAdapter;
        colorExpandableRecyclerAdapter.registerAdapterDataObserver(this.mDataSetObserver);
    }

    private GroupInfo getGroupInfo(int i) {
        GroupInfo groupInfo = this.groupInfo.get(i);
        if (groupInfo != null) {
            return groupInfo;
        }
        GroupInfo groupInfo2 = new GroupInfo();
        this.groupInfo.put(i, groupInfo2);
        return groupInfo2;
    }

    private boolean startExpandAnimation(int i) {
        GroupInfo groupInfo = getGroupInfo(i);
        if (groupInfo.animating && groupInfo.expanding) {
            return false;
        }
        groupInfo.animating = true;
        groupInfo.expanding = true;
        return true;
    }

    public boolean startCollapseAnimation(int i) {
        ExpandableRecyclerPosition expandableRecyclerPositionObtain = ExpandableRecyclerPosition.obtain(2, i, -1, -1);
        PositionMetadata flattenedPos = getFlattenedPos(expandableRecyclerPositionObtain);
        expandableRecyclerPositionObtain.recycle();
        View viewFindViewByPosition = ((ColorLinearLayoutManager) this.expandableRecyclerView.getLayoutManager()).findViewByPosition(flattenedPos.position.flatListPos);
        if (flattenedPos != null && viewFindViewByPosition != null && viewFindViewByPosition.getBottom() >= this.expandableRecyclerView.getHeight() - this.expandableRecyclerView.getPaddingBottom()) {
            int i2 = flattenedPos.groupMetadata.flPos;
            this.mExpGroupMetadataList.remove(flattenedPos.groupMetadata);
            refreshExpGroupMetadataList(false, false);
            notifyItemChanged(i2);
            this.mExpandableListAdapter.onGroupCollapsed(flattenedPos.groupMetadata.gPos);
            return false;
        }
        GroupInfo groupInfo = getGroupInfo(i);
        if (groupInfo.animating && !groupInfo.expanding) {
            return false;
        }
        groupInfo.animating = true;
        groupInfo.expanding = false;
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopAnimation(int i) {
        GroupInfo groupInfo = getGroupInfo(i);
        groupInfo.animating = false;
        groupInfo.dummyHeight = -1;
        resetCache();
    }

    private void resetCache() {
        for (int i = 0; i < this.showChildView.size(); i++) {
            List<RecyclerView.ViewHolder> listValueAt = this.showChildView.valueAt(i);
            int iKeyAt = this.showChildView.keyAt(i);
            List<RecyclerView.ViewHolder> arrayList = this.cacheChildView.get(iKeyAt);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
                this.cacheChildView.put(iKeyAt, arrayList);
            }
            arrayList.addAll(listValueAt);
        }
        this.showChildView.clear();
    }

    PositionMetadata getUnflattenedPos(int i) {
        int i2;
        ArrayList<GroupMetadata> arrayList = this.mExpGroupMetadataList;
        int size = arrayList.size();
        int i3 = size - 1;
        if (size == 0) {
            return PositionMetadata.obtain(i, 2, i, -1, null, 0);
        }
        int i4 = 0;
        int i5 = 0;
        while (i4 <= i3) {
            int i6 = ((i3 - i4) / 2) + i4;
            GroupMetadata groupMetadata = arrayList.get(i6);
            if (i > groupMetadata.lastChildFlPos) {
                i4 = i6 + 1;
            } else if (i < groupMetadata.flPos) {
                i3 = i6 - 1;
            } else {
                if (i == groupMetadata.flPos) {
                    return PositionMetadata.obtain(i, 2, groupMetadata.gPos, -1, groupMetadata, i6);
                }
                if (i <= groupMetadata.lastChildFlPos) {
                    return PositionMetadata.obtain(i, 1, groupMetadata.gPos, i - (groupMetadata.flPos + 1), groupMetadata, i6);
                }
            }
            i5 = i6;
        }
        if (i4 > i5) {
            GroupMetadata groupMetadata2 = arrayList.get(i4 - 1);
            i2 = (i - groupMetadata2.lastChildFlPos) + groupMetadata2.gPos;
        } else if (i3 < i5) {
            i4 = i3 + 1;
            GroupMetadata groupMetadata3 = arrayList.get(i4);
            i2 = groupMetadata3.gPos - (groupMetadata3.flPos - i);
        } else {
            throw new RuntimeException("Unknown state");
        }
        return PositionMetadata.obtain(i, 2, i2, -1, null, i4);
    }

    PositionMetadata getFlattenedPos(ExpandableRecyclerPosition expandableRecyclerPosition) {
        ArrayList<GroupMetadata> arrayList = this.mExpGroupMetadataList;
        int size = arrayList.size();
        int i = size - 1;
        if (size == 0) {
            return PositionMetadata.obtain(expandableRecyclerPosition.groupPos, expandableRecyclerPosition.type, expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos, null, 0);
        }
        int i2 = 0;
        int i3 = 0;
        while (i3 <= i) {
            int i4 = ((i - i3) / 2) + i3;
            GroupMetadata groupMetadata = arrayList.get(i4);
            if (expandableRecyclerPosition.groupPos > groupMetadata.gPos) {
                i3 = i4 + 1;
            } else if (expandableRecyclerPosition.groupPos < groupMetadata.gPos) {
                i = i4 - 1;
            } else if (expandableRecyclerPosition.groupPos == groupMetadata.gPos) {
                if (expandableRecyclerPosition.type == 2) {
                    return PositionMetadata.obtain(groupMetadata.flPos, expandableRecyclerPosition.type, expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos, groupMetadata, i4);
                }
                if (expandableRecyclerPosition.type == 1) {
                    return PositionMetadata.obtain(groupMetadata.flPos + expandableRecyclerPosition.childPos + 1, expandableRecyclerPosition.type, expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos, groupMetadata, i4);
                }
                return null;
            }
            i2 = i4;
        }
        if (expandableRecyclerPosition.type != 2) {
            return null;
        }
        if (i3 > i2) {
            GroupMetadata groupMetadata2 = arrayList.get(i3 - 1);
            return PositionMetadata.obtain(groupMetadata2.lastChildFlPos + (expandableRecyclerPosition.groupPos - groupMetadata2.gPos), expandableRecyclerPosition.type, expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos, null, i3);
        }
        if (i >= i2) {
            return null;
        }
        int i5 = i + 1;
        GroupMetadata groupMetadata3 = arrayList.get(i5);
        return PositionMetadata.obtain(groupMetadata3.flPos - (groupMetadata3.gPos - expandableRecyclerPosition.groupPos), expandableRecyclerPosition.type, expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos, null, i5);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mExpandableListAdapter.getGroupCount() + this.mTotalExpChildrenCount;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        long combinedChildId;
        PositionMetadata unflattenedPos = getUnflattenedPos(i);
        long groupId = this.mExpandableListAdapter.getGroupId(unflattenedPos.position.groupPos);
        if (unflattenedPos.position.type == 2) {
            combinedChildId = this.mExpandableListAdapter.getCombinedGroupId(groupId);
        } else if (unflattenedPos.position.type == 1) {
            combinedChildId = this.mExpandableListAdapter.getCombinedChildId(groupId, this.mExpandableListAdapter.getChildId(unflattenedPos.position.groupPos, unflattenedPos.position.childPos));
        } else {
            throw new RuntimeException("Flat list position is of unknown type");
        }
        unflattenedPos.recycle();
        return combinedChildId;
    }

    protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new AbsListView.LayoutParams(-1, -2, 0);
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, final int i) {
        PositionMetadata unflattenedPos = getUnflattenedPos(i);
        int i2 = unflattenedPos.position.groupPos;
        GroupInfo groupInfo = getGroupInfo(i2);
        viewHolder.itemView.setOnClickListener(null);
        if (unflattenedPos.position.type == 2) {
            this.mExpandableListAdapter.onBindGroupView(i2, unflattenedPos.isExpanded(), viewHolder);
            viewHolder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.widget.ExpandableRecyclerConnector.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ExpandableRecyclerConnector.this.expandableRecyclerView.handleClick(view, i);
                }
            });
        } else {
            if (groupInfo.animating) {
                DummyView dummyView = (DummyView) viewHolder.itemView;
                dummyView.clearViews();
                int childAllHeight = getChildAllHeight(groupInfo.expanding, i2, dummyView);
                Object tag = dummyView.getTag();
                int iIntValue = tag != null ? ((Integer) tag).intValue() : 0;
                if (groupInfo.expanding && iIntValue != 1) {
                    expandAnimationStart(dummyView, i, i2, childAllHeight);
                } else if (!groupInfo.expanding && iIntValue != 2) {
                    collapseAnimationStart(dummyView, i, i2, childAllHeight);
                } else {
                    Log.e(TAG, "onBindViewHolder: state is no match:" + iIntValue);
                }
            } else if (unflattenedPos.position.type == 1) {
                this.mExpandableListAdapter.onBindChildView(i2, unflattenedPos.position.childPos, unflattenedPos.groupMetadata.lastChildFlPos == i, viewHolder);
                if (this.mExpandableListAdapter.isChildSelectable(i2, unflattenedPos.position.childPos)) {
                    viewHolder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.widget.ExpandableRecyclerConnector.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            ExpandableRecyclerConnector.this.expandableRecyclerView.handleClick(view, i);
                        }
                    });
                }
            } else {
                throw new RuntimeException("Flat list position is of unknown type");
            }
        }
        unflattenedPos.recycle();
    }

    int getChildCount(int i) {
        if (getGroupInfo(i).animating) {
            return 1;
        }
        return this.mExpandableListAdapter.getChildrenCount(i);
    }

    private void addCache(RecyclerView.ViewHolder viewHolder, int i, int i2) {
        int realChildType = getRealChildType(i, i2);
        List<RecyclerView.ViewHolder> arrayList = this.showChildView.get(realChildType);
        if (arrayList == null) {
            arrayList = new ArrayList<>();
        }
        arrayList.add(viewHolder);
        this.showChildView.put(realChildType, arrayList);
    }

    private RecyclerView.ViewHolder getCacheViewHolder(int i, int i2) {
        List<RecyclerView.ViewHolder> list = this.cacheChildView.get(getRealChildType(i, i2));
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.remove(0);
    }

    private int getChildAllHeight(boolean z, int i, DummyView dummyView) {
        int bottom;
        int childCount = this.expandableRecyclerView.getLayoutManager().getChildCount();
        int bottom2 = childCount > 0 ? this.expandableRecyclerView.getLayoutManager().getChildAt(childCount - 1).getBottom() : 0;
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.expandableRecyclerView.getWidth(), CommonConst.MATCH_OPPO_FREEZE_APP);
        int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(0, 0);
        if (z && this.expandableRecyclerView.getLayoutParams().height == -2) {
            bottom = this.expandableRecyclerView.getContext().getResources().getDisplayMetrics().heightPixels;
        } else {
            bottom = this.expandableRecyclerView.getBottom();
        }
        int childrenCount = this.mExpandableListAdapter.getChildrenCount(i);
        int measuredHeight = 0;
        for (int i2 = 0; i2 < childrenCount; i2++) {
            RecyclerView.ViewHolder cacheViewHolder = getCacheViewHolder(i, i2);
            if (cacheViewHolder == null) {
                cacheViewHolder = this.mExpandableListAdapter.onCreateChildView(this.expandableRecyclerView, getRealChildType(i, i2));
            }
            addCache(cacheViewHolder, i, i2);
            View view = cacheViewHolder.itemView;
            this.mExpandableListAdapter.onBindChildView(i, i2, false, cacheViewHolder);
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            if (layoutParams == null) {
                layoutParams = generateDefaultLayoutParams();
                view.setLayoutParams(layoutParams);
            }
            int i3 = layoutParams.height;
            int iMakeMeasureSpec3 = i3 > 0 ? View.MeasureSpec.makeMeasureSpec(i3, CommonConst.MATCH_OPPO_FREEZE_APP) : iMakeMeasureSpec2;
            view.setLayoutDirection(this.expandableRecyclerView.getLayoutDirection());
            view.measure(iMakeMeasureSpec, iMakeMeasureSpec3);
            measuredHeight += view.getMeasuredHeight();
            dummyView.addFakeView(view);
            if ((!z && measuredHeight + bottom2 > bottom) || (z && measuredHeight > (bottom - bottom2) * 2)) {
                break;
            }
        }
        return measuredHeight;
    }

    private void expandAnimationStart(final DummyView dummyView, final int i, final int i2, int i3) {
        Log.d(TAG, "expandAnimationStart:" + i + " ,groupPos:" + i2 + " , height:" + i3);
        GroupInfo groupInfo = getGroupInfo(i2);
        ExpandAnimator expandAnimator = this.animatorSparseArray.get(i2);
        if (expandAnimator == null) {
            expandAnimator = new ExpandAnimator(this.expandableRecyclerView, 400L, new PathInterpolator(0.3f, 0.0f, 0.0f, 1.0f));
            this.animatorSparseArray.put(i2, expandAnimator);
        } else {
            expandAnimator.removeAllListeners();
            expandAnimator.cancel();
        }
        expandAnimator.setParam(true, i == getItemCount() - 1, i, dummyView, groupInfo, groupInfo.dummyHeight == -1 ? 0 : groupInfo.dummyHeight, i3);
        expandAnimator.addListener(new EndAnimatorListener() { // from class: com.color.support.widget.ExpandableRecyclerConnector.3
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                dummyView.clearViews();
                ExpandableRecyclerConnector.this.stopAnimation(i2);
                ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
                ExpandableRecyclerConnector expandableRecyclerConnector = ExpandableRecyclerConnector.this;
                expandableRecyclerConnector.notifyItemRangeChanged(i - 1, (expandableRecyclerConnector.getItemCount() - i) + 1);
                dummyView.setTag(0);
            }
        });
        expandAnimator.start();
        dummyView.setTag(1);
    }

    private void collapseAnimationStart(final DummyView dummyView, int i, final int i2, int i3) {
        Log.d(TAG, "collapseAnimationStart:" + i + " ,groupPos:" + i2 + " , height:" + i3);
        GroupInfo groupInfo = getGroupInfo(i2);
        ExpandAnimator expandAnimator = this.animatorSparseArray.get(i2);
        if (expandAnimator == null) {
            expandAnimator = new ExpandAnimator(this.expandableRecyclerView, 400L, new PathInterpolator(0.3f, 0.0f, 0.0f, 1.0f));
            this.animatorSparseArray.put(i2, expandAnimator);
        } else {
            expandAnimator.removeAllListeners();
            expandAnimator.cancel();
        }
        boolean z = i == getItemCount() - 1;
        if (groupInfo.dummyHeight != -1) {
            i3 = groupInfo.dummyHeight;
        }
        expandAnimator.setParam(false, z, i, dummyView, groupInfo, i3, 0);
        expandAnimator.addListener(new EndAnimatorListener() { // from class: com.color.support.widget.ExpandableRecyclerConnector.4
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                dummyView.clearViews();
                ExpandableRecyclerConnector.this.stopAnimation(i2);
                ExpandableRecyclerConnector.this.collapseGroup(i2);
                dummyView.setTag(0);
            }
        });
        expandAnimator.start();
        dummyView.setTag(2);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        if (i == Integer.MIN_VALUE) {
            return new AnimationViewHolder(new DummyView(viewGroup.getContext()));
        }
        if (this.typeMap.get(i).intValue() == 2) {
            return this.mExpandableListAdapter.onCreateGroupView(viewGroup, i);
        }
        if (this.typeMap.get(i).intValue() == 1) {
            return this.mExpandableListAdapter.onCreateChildView(viewGroup, i);
        }
        throw new RuntimeException("Flat list position is of unknown type");
    }

    public void collapseGroupAnimator() {
        refreshExpGroupMetadataList(true, true);
        notifyItemRangeChanged(0, getItemCount());
    }

    static class AnimationViewHolder extends RecyclerView.ViewHolder {
        public AnimationViewHolder(View view) {
            super(view);
            view.setLayoutParams(new AbsListView.LayoutParams(-1, 0));
        }
    }

    private static class DummyView extends View {
        private List<View> views;

        public DummyView(Context context) {
            super(context);
            this.views = new ArrayList();
        }

        public void addFakeView(View view) {
            this.views.add(view);
        }

        @Override // android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            int i5 = i4 - i2;
            int size = this.views.size();
            int i6 = 0;
            for (int i7 = 0; i7 < size; i7++) {
                View view = this.views.get(i7);
                int measuredHeight = view.getMeasuredHeight();
                i6 += measuredHeight;
                view.layout(i, i2, view.getMeasuredWidth() + i, measuredHeight + i2);
                if (i6 > i5) {
                    return;
                }
            }
        }

        public void clearViews() {
            this.views.clear();
        }

        @Override // android.view.View
        public void dispatchDraw(Canvas canvas) {
            canvas.save();
            int size = this.views.size();
            int i = 0;
            for (int i2 = 0; i2 < size; i2++) {
                View view = this.views.get(i2);
                canvas.save();
                int measuredHeight = view.getMeasuredHeight();
                i += measuredHeight;
                canvas.clipRect(0, 0, getWidth(), measuredHeight);
                view.draw(canvas);
                canvas.restore();
                canvas.translate(0.0f, measuredHeight);
                if (i > canvas.getHeight()) {
                    break;
                }
            }
            canvas.restore();
        }
    }

    private static class ExpandAnimator extends ValueAnimator {
        private boolean isFirst;
        private WeakReference<ColorExpandableRecyclerView> reference;

        public ExpandAnimator(ColorExpandableRecyclerView colorExpandableRecyclerView, long j, TimeInterpolator timeInterpolator) {
            this.reference = new WeakReference<>(colorExpandableRecyclerView);
            setDuration(j);
            setInterpolator(timeInterpolator);
        }

        public void setParam(final boolean z, final boolean z2, final int i, final View view, final GroupInfo groupInfo, int i2, int i3) {
            Log.d(ExpandableRecyclerConnector.TAG, "setParam: " + z + ", isLastChild:" + z2 + " ,flatPos:" + i + " ,start:" + i2 + " ,end:" + i3);
            this.isFirst = true;
            setIntValues(i2, i3);
            removeAllUpdateListeners();
            addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ExpandableRecyclerConnector.ExpandAnimator.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    int i4;
                    ColorExpandableRecyclerView colorExpandableRecyclerView = (ColorExpandableRecyclerView) ExpandAnimator.this.reference.get();
                    if (colorExpandableRecyclerView == null) {
                        ExpandAnimator.this.endAnimator();
                        return;
                    }
                    int iFindFirstVisibleItemPosition = ((ColorLinearLayoutManager) colorExpandableRecyclerView.getLayoutManager()).findFirstVisibleItemPosition();
                    int iFindLastVisibleItemPosition = ((ColorLinearLayoutManager) colorExpandableRecyclerView.getLayoutManager()).findLastVisibleItemPosition();
                    if (ExpandAnimator.this.isFirst || z2 || (iFindFirstVisibleItemPosition <= (i4 = i) && iFindLastVisibleItemPosition >= i4)) {
                        if (ExpandAnimator.this.isFirst || z2 || !z || i != iFindLastVisibleItemPosition) {
                            if (ExpandAnimator.this.isFirst || !z2 || !z || view.getBottom() <= colorExpandableRecyclerView.getBottom()) {
                                ExpandAnimator.this.isFirst = false;
                                int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                                groupInfo.dummyHeight = iIntValue;
                                view.getLayoutParams().height = iIntValue;
                                colorExpandableRecyclerView.requestLayout();
                                return;
                            }
                            Log.d(ExpandableRecyclerConnector.TAG, "onAnimationUpdate3: " + view.getBottom() + NavigationBarInflaterView.BUTTON_SEPARATOR + colorExpandableRecyclerView.getBottom());
                            ExpandAnimator.this.endAnimator();
                            return;
                        }
                        Log.d(ExpandableRecyclerConnector.TAG, "onAnimationUpdate2: " + iFindLastVisibleItemPosition + NavigationBarInflaterView.BUTTON_SEPARATOR + i);
                        ExpandAnimator.this.endAnimator();
                        return;
                    }
                    Log.d(ExpandableRecyclerConnector.TAG, "onAnimationUpdate1: " + iFindFirstVisibleItemPosition + NavigationBarInflaterView.BUTTON_SEPARATOR + iFindLastVisibleItemPosition + NavigationBarInflaterView.BUTTON_SEPARATOR + i);
                    ExpandAnimator.this.endAnimator();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void endAnimator() {
            removeAllUpdateListeners();
            end();
        }
    }

    private static abstract class EndAnimatorListener implements Animator.AnimatorListener {
        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationCancel(Animator animator) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationRepeat(Animator animator) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
        }

        private EndAnimatorListener() {
        }
    }

    private int getRealChildType(int i, int i2) {
        return this.mExpandableListAdapter.getChildType(i, i2) + this.mExpandableListAdapter.getGroupTypeCount();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        int realChildType;
        PositionMetadata unflattenedPos = getUnflattenedPos(i);
        ExpandableRecyclerPosition expandableRecyclerPosition = unflattenedPos.position;
        if (expandableRecyclerPosition.type == 2) {
            realChildType = this.mExpandableListAdapter.getGroupType(expandableRecyclerPosition.groupPos);
        } else {
            realChildType = getGroupInfo(expandableRecyclerPosition.groupPos).animating ? Integer.MIN_VALUE : getRealChildType(expandableRecyclerPosition.groupPos, expandableRecyclerPosition.childPos);
        }
        this.typeMap.put(realChildType, Integer.valueOf(expandableRecyclerPosition.type));
        unflattenedPos.recycle();
        return realChildType;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshExpGroupMetadataList(boolean z, boolean z2) {
        int childCount;
        ArrayList<GroupMetadata> arrayList = this.mExpGroupMetadataList;
        int size = arrayList.size();
        this.mTotalExpChildrenCount = 0;
        if (z2) {
            int i = size;
            boolean z3 = false;
            for (int i2 = size - 1; i2 >= 0; i2--) {
                GroupMetadata groupMetadata = arrayList.get(i2);
                int iFindGroupPosition = findGroupPosition(groupMetadata.gId, groupMetadata.gPos);
                if (iFindGroupPosition != groupMetadata.gPos) {
                    if (iFindGroupPosition == -1) {
                        arrayList.remove(i2);
                        i--;
                    }
                    groupMetadata.gPos = iFindGroupPosition;
                    if (!z3) {
                        z3 = true;
                    }
                }
            }
            if (z3) {
                Collections.sort(arrayList);
            }
            size = i;
        }
        int i3 = 0;
        int i4 = 0;
        for (int i5 = 0; i5 < size; i5++) {
            GroupMetadata groupMetadata2 = arrayList.get(i5);
            if (groupMetadata2.lastChildFlPos == -1 || z) {
                childCount = getChildCount(groupMetadata2.gPos);
            } else {
                childCount = groupMetadata2.lastChildFlPos - groupMetadata2.flPos;
            }
            this.mTotalExpChildrenCount += childCount;
            int i6 = i4 + (groupMetadata2.gPos - i3);
            i3 = groupMetadata2.gPos;
            groupMetadata2.flPos = i6;
            i4 = i6 + childCount;
            groupMetadata2.lastChildFlPos = i4;
        }
    }

    @OppoHook(level = OppoHook.OppoHookType.CHANGE_CODE, note = "XiaoKang.Feng@ROM.SDK : 2015-06-24 : Modify for color style expandable list", property = OppoHook.OppoRomType.ROM)
    boolean collapseGroup(int i) {
        ExpandableRecyclerPosition expandableRecyclerPositionObtain = ExpandableRecyclerPosition.obtain(2, i, -1, -1);
        PositionMetadata flattenedPos = getFlattenedPos(expandableRecyclerPositionObtain);
        expandableRecyclerPositionObtain.recycle();
        if (flattenedPos == null) {
            return false;
        }
        return collapseGroup(flattenedPos);
    }

    @OppoHook(level = OppoHook.OppoHookType.CHANGE_CODE, note = "XiaoKang.Feng@ROM.SDK : 2015-06-24 : Modify for color style expandable list", property = OppoHook.OppoRomType.ROM)
    boolean collapseGroup(PositionMetadata positionMetadata) {
        if (positionMetadata.groupMetadata == null) {
            return false;
        }
        this.mExpGroupMetadataList.remove(positionMetadata.groupMetadata);
        refreshExpGroupMetadataList(false, false);
        notifyItemRangeChanged(0, getItemCount());
        this.mExpandableListAdapter.onGroupCollapsed(positionMetadata.groupMetadata.gPos);
        return true;
    }

    boolean expandGroup(int i) {
        ExpandableRecyclerPosition expandableRecyclerPositionObtain = ExpandableRecyclerPosition.obtain(2, i, -1, -1);
        PositionMetadata flattenedPos = getFlattenedPos(expandableRecyclerPositionObtain);
        expandableRecyclerPositionObtain.recycle();
        if (flattenedPos == null) {
            return false;
        }
        return expandGroup(flattenedPos);
    }

    @OppoHook(level = OppoHook.OppoHookType.CHANGE_CODE, note = "XiaoKang.Feng@ROM.SDK : 2015-06-24 : Modify for color style expandable list", property = OppoHook.OppoRomType.ROM)
    boolean expandGroup(PositionMetadata positionMetadata) {
        if (positionMetadata.position.groupPos < 0) {
            throw new RuntimeException("Need group");
        }
        if (this.mMaxExpGroupCount == 0 || positionMetadata.groupMetadata != null) {
            return false;
        }
        if (this.mExpGroupMetadataList.size() >= this.mMaxExpGroupCount) {
            GroupMetadata groupMetadata = this.mExpGroupMetadataList.get(0);
            int iIndexOf = this.mExpGroupMetadataList.indexOf(groupMetadata);
            collapseGroup(groupMetadata.gPos);
            if (positionMetadata.groupInsertIndex > iIndexOf) {
                positionMetadata.groupInsertIndex--;
            }
        }
        GroupMetadata groupMetadataObtain = GroupMetadata.obtain(-1, -1, positionMetadata.position.groupPos, this.mExpandableListAdapter.getGroupId(positionMetadata.position.groupPos));
        View viewFindViewByPosition = ((ColorLinearLayoutManager) this.expandableRecyclerView.getLayoutManager()).findViewByPosition(positionMetadata.position.flatListPos);
        if (viewFindViewByPosition != null && viewFindViewByPosition.getBottom() >= this.expandableRecyclerView.getHeight() - this.expandableRecyclerView.getPaddingBottom()) {
            this.mExpGroupMetadataList.add(positionMetadata.groupInsertIndex, groupMetadataObtain);
            refreshExpGroupMetadataList(false, false);
            this.mExpandableListAdapter.onGroupExpanded(groupMetadataObtain.gPos);
            notifyItemChanged(groupMetadataObtain.flPos);
            return false;
        }
        if (!startExpandAnimation(groupMetadataObtain.gPos)) {
            return false;
        }
        this.mExpGroupMetadataList.add(positionMetadata.groupInsertIndex, groupMetadataObtain);
        refreshExpGroupMetadataList(false, false);
        notifyItemRangeChanged(0, getItemCount());
        this.mExpandableListAdapter.onGroupExpanded(groupMetadataObtain.gPos);
        return true;
    }

    public boolean isGroupExpanded(int i) {
        GroupInfo groupInfo = getGroupInfo(i);
        for (int size = this.mExpGroupMetadataList.size() - 1; size >= 0; size--) {
            if (this.mExpGroupMetadataList.get(size).gPos == i && (!groupInfo.animating || groupInfo.expanding)) {
                return true;
            }
        }
        return false;
    }

    boolean isAllAnimatorEnd() {
        int iFindLastVisibleItemPosition = ((ColorLinearLayoutManager) this.expandableRecyclerView.getLayoutManager()).findLastVisibleItemPosition();
        for (int iFindFirstVisibleItemPosition = ((ColorLinearLayoutManager) this.expandableRecyclerView.getLayoutManager()).findFirstVisibleItemPosition(); iFindFirstVisibleItemPosition <= iFindLastVisibleItemPosition; iFindFirstVisibleItemPosition++) {
            if (getGroupInfo(iFindFirstVisibleItemPosition).animating) {
                return false;
            }
        }
        return true;
    }

    public void setMaxExpGroupCount(int i) {
        this.mMaxExpGroupCount = i;
    }

    ArrayList<GroupMetadata> getExpandedGroupMetadataList() {
        return this.mExpGroupMetadataList;
    }

    void setExpandedGroupMetadataList(ArrayList<GroupMetadata> arrayList) {
        ColorExpandableRecyclerAdapter colorExpandableRecyclerAdapter;
        if (arrayList == null || (colorExpandableRecyclerAdapter = this.mExpandableListAdapter) == null) {
            return;
        }
        int groupCount = colorExpandableRecyclerAdapter.getGroupCount();
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            if (arrayList.get(size).gPos >= groupCount) {
                return;
            }
        }
        this.mExpGroupMetadataList = arrayList;
        refreshExpGroupMetadataList(true, false);
    }

    int findGroupPosition(long j, int i) {
        int groupCount = this.mExpandableListAdapter.getGroupCount();
        if (groupCount == 0 || j == Long.MIN_VALUE) {
            return -1;
        }
        int i2 = groupCount - 1;
        int iMin = Math.min(i2, Math.max(0, i));
        long jUptimeMillis = SystemClock.uptimeMillis() + 100;
        ColorExpandableRecyclerAdapter colorExpandableRecyclerAdapter = this.mExpandableListAdapter;
        if (colorExpandableRecyclerAdapter == null) {
            return -1;
        }
        int i3 = iMin;
        int i4 = i3;
        boolean z = false;
        while (SystemClock.uptimeMillis() <= jUptimeMillis) {
            if (colorExpandableRecyclerAdapter.getGroupId(iMin) != j) {
                boolean z2 = i3 == i2;
                boolean z3 = i4 == 0;
                if (z2 && z3) {
                    break;
                }
                if (z3 || (z && !z2)) {
                    i3++;
                    z = false;
                    iMin = i3;
                } else if (z2 || (!z && !z3)) {
                    i4--;
                    z = true;
                    iMin = i4;
                }
            } else {
                return iMin;
            }
        }
        return -1;
    }

    protected class MyDataSetObserver extends RecyclerView.AdapterDataObserver {
        protected MyDataSetObserver() {
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onChanged() {
            ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
            ExpandableRecyclerConnector.this.notifyDataSetChanged();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onItemRangeChanged(int i, int i2) {
            ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
            ExpandableRecyclerConnector.this.notifyItemRangeChanged(i, i2);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onItemRangeChanged(int i, int i2, Object obj) {
            onItemRangeChanged(i, i2);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onItemRangeInserted(int i, int i2) {
            ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
            ExpandableRecyclerConnector.this.notifyItemRangeInserted(i, i2);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onItemRangeRemoved(int i, int i2) {
            ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
            ExpandableRecyclerConnector.this.notifyItemRangeRemoved(i, i2);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
        public void onItemRangeMoved(int i, int i2, int i3) {
            ExpandableRecyclerConnector.this.refreshExpGroupMetadataList(true, true);
            ExpandableRecyclerConnector.this.notifyItemMoved(i, i2);
        }
    }

    static class GroupMetadata implements Parcelable, Comparable<GroupMetadata> {
        public static final Parcelable.Creator<GroupMetadata> CREATOR = new Parcelable.Creator<GroupMetadata>() { // from class: com.color.support.widget.ExpandableRecyclerConnector.GroupMetadata.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GroupMetadata createFromParcel(Parcel parcel) {
                return GroupMetadata.obtain(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readLong());
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GroupMetadata[] newArray(int i) {
                return new GroupMetadata[i];
            }
        };
        static final int REFRESH = -1;
        int flPos;
        long gId;
        int gPos;
        int lastChildFlPos;

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        private GroupMetadata() {
        }

        static GroupMetadata obtain(int i, int i2, int i3, long j) {
            GroupMetadata groupMetadata = new GroupMetadata();
            groupMetadata.flPos = i;
            groupMetadata.lastChildFlPos = i2;
            groupMetadata.gPos = i3;
            groupMetadata.gId = j;
            return groupMetadata;
        }

        @Override // java.lang.Comparable
        public int compareTo(GroupMetadata groupMetadata) {
            if (groupMetadata == null) {
                throw new IllegalArgumentException();
            }
            return this.gPos - groupMetadata.gPos;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            parcel.writeInt(this.flPos);
            parcel.writeInt(this.lastChildFlPos);
            parcel.writeInt(this.gPos);
            parcel.writeLong(this.gId);
        }
    }

    public static class PositionMetadata {
        private static final int MAX_POOL_SIZE = 5;
        private static ArrayList<PositionMetadata> sPool = new ArrayList<>(5);
        public int groupInsertIndex;
        public GroupMetadata groupMetadata;
        public ExpandableRecyclerPosition position;

        private void resetState() {
            ExpandableRecyclerPosition expandableRecyclerPosition = this.position;
            if (expandableRecyclerPosition != null) {
                expandableRecyclerPosition.recycle();
                this.position = null;
            }
            this.groupMetadata = null;
            this.groupInsertIndex = 0;
        }

        private PositionMetadata() {
        }

        static PositionMetadata obtain(int i, int i2, int i3, int i4, GroupMetadata groupMetadata, int i5) {
            PositionMetadata recycledOrCreate = getRecycledOrCreate();
            recycledOrCreate.position = ExpandableRecyclerPosition.obtain(i2, i3, i4, i);
            recycledOrCreate.groupMetadata = groupMetadata;
            recycledOrCreate.groupInsertIndex = i5;
            return recycledOrCreate;
        }

        private static PositionMetadata getRecycledOrCreate() {
            synchronized (sPool) {
                if (sPool.size() > 0) {
                    PositionMetadata positionMetadataRemove = sPool.remove(0);
                    positionMetadataRemove.resetState();
                    return positionMetadataRemove;
                }
                return new PositionMetadata();
            }
        }

        public void recycle() {
            resetState();
            synchronized (sPool) {
                if (sPool.size() < 5) {
                    sPool.add(this);
                }
            }
        }

        public boolean isExpanded() {
            return this.groupMetadata != null;
        }
    }

    private static class GroupInfo {
        boolean animating;
        int dummyHeight;
        boolean expanding;

        private GroupInfo() {
            this.animating = false;
            this.expanding = false;
            this.dummyHeight = -1;
        }
    }
}
