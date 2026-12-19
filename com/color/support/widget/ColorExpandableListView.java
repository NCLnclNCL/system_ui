package com.color.support.widget;

import android.R;
import android.animation.Animator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.database.DataSetObserver;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.AbsListView;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.HeterogeneousExpandableList;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.common.CommonConst;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorExpandableListView extends ExpandableListView {
    private static final String TAG = "ColorExpandableListView";
    private InnerExpandableListAdapter adapter;
    private ExpandableListView.OnGroupClickListener mGroupClickListener;

    public ColorExpandableListView(Context context) {
        this(context, null);
    }

    public ColorExpandableListView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.listViewStyle);
    }

    public ColorExpandableListView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    private void init() {
        setDivider(null);
        setChildDivider(null);
        setGroupIndicator(null);
        super.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() { // from class: com.color.support.widget.ColorExpandableListView.1
            @Override // android.widget.ExpandableListView.OnGroupClickListener
            public boolean onGroupClick(ExpandableListView expandableListView, View view, int i, long j) {
                if (ColorExpandableListView.this.mGroupClickListener == null || !ColorExpandableListView.this.mGroupClickListener.onGroupClick(expandableListView, view, i, j)) {
                    ColorExpandableListView colorExpandableListView = ColorExpandableListView.this;
                    if (ExpandableListView.getPackedPositionGroup(colorExpandableListView.getExpandableListPosition(colorExpandableListView.getLastVisiblePosition())) == i) {
                        ColorExpandableListView colorExpandableListView2 = ColorExpandableListView.this;
                        if (colorExpandableListView2.getChildAt(colorExpandableListView2.getChildCount() - 1).getBottom() >= ColorExpandableListView.this.getHeight() - ColorExpandableListView.this.getListPaddingBottom() && !expandableListView.isGroupExpanded(i)) {
                            return false;
                        }
                    }
                    ColorExpandableListView.this.playSoundEffect(0);
                    if (expandableListView.isGroupExpanded(i)) {
                        ColorExpandableListView.this.collapseGroup(i);
                    } else {
                        ColorExpandableListView.this.expandGroup(i);
                    }
                }
                return true;
            }
        });
    }

    @Override // android.view.View
    public void setLayoutParams(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams.height == -2) {
            throw new RuntimeException("cannot set wrap_content");
        }
        super.setLayoutParams(layoutParams);
    }

    @Override // android.widget.ListView
    public void setDivider(Drawable drawable) {
        if (drawable != null) {
            throw new RuntimeException("cannot set divider");
        }
        super.setDivider(null);
    }

    @Override // android.widget.ExpandableListView
    public void setChildDivider(Drawable drawable) {
        if (drawable != null) {
            throw new RuntimeException("cannot set childDivider.");
        }
        super.setChildDivider(null);
    }

    @Override // android.widget.ExpandableListView
    public void setGroupIndicator(Drawable drawable) {
        if (drawable != null) {
            throw new RuntimeException("cannot set groupIndicator.");
        }
        super.setGroupIndicator(null);
    }

    @Override // android.widget.ExpandableListView
    public void setOnGroupClickListener(ExpandableListView.OnGroupClickListener onGroupClickListener) {
        this.mGroupClickListener = onGroupClickListener;
    }

    @Override // android.widget.ExpandableListView
    public void setAdapter(ExpandableListAdapter expandableListAdapter) {
        this.adapter = new InnerExpandableListAdapter(expandableListAdapter, this);
        super.setAdapter(this.adapter);
    }

    @Override // android.widget.ExpandableListView
    public boolean expandGroup(int i) {
        if (!this.adapter.startExpandAnimation(i)) {
            return false;
        }
        boolean zExpandGroup = super.expandGroup(i);
        if (zExpandGroup) {
            return zExpandGroup;
        }
        this.adapter.stopAnimation(i);
        return zExpandGroup;
    }

    @Override // android.widget.ExpandableListView
    public boolean collapseGroup(int i) {
        boolean zStartCollapseAnimation = this.adapter.startCollapseAnimation(i);
        if (zStartCollapseAnimation) {
            this.adapter.notifyDataSetChanged();
        }
        return zStartCollapseAnimation;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void originCollapseGroup(int i) {
        super.collapseGroup(i);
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

    private static class InnerExpandableListAdapter extends BaseExpandableListAdapter {
        private static final long ANIMATION_DURATION = 400;
        private static final int EXPAND_THRESHOLD = 2;
        private static final int STATE_COLLAPSING = 2;
        private static final int STATE_EXPANDING = 1;
        private static final int STATE_IDLE = 0;
        private ColorExpandableListView expandableListView;
        private ExpandableListAdapter listAdapter;
        private SparseArray<GroupInfo> groupInfo = new SparseArray<>();
        private SparseArray<ExpandAnimator> animatorSparseArray = new SparseArray<>();
        private SparseArray<List<View>> cacheChildView = new SparseArray<>();
        private SparseArray<List<View>> showChildView = new SparseArray<>();
        private final DataSetObserver mDataSetObserver = new MyDataSetObserver();

        InnerExpandableListAdapter(ExpandableListAdapter expandableListAdapter, ColorExpandableListView colorExpandableListView) {
            this.expandableListView = colorExpandableListView;
            ExpandableListAdapter expandableListAdapter2 = this.listAdapter;
            if (expandableListAdapter2 != null) {
                expandableListAdapter2.unregisterDataSetObserver(this.mDataSetObserver);
            }
            this.listAdapter = expandableListAdapter;
            this.listAdapter.registerDataSetObserver(this.mDataSetObserver);
        }

        protected class MyDataSetObserver extends DataSetObserver {
            protected MyDataSetObserver() {
            }

            @Override // android.database.DataSetObserver
            public void onChanged() {
                InnerExpandableListAdapter.this.notifyDataSetChanged();
            }

            @Override // android.database.DataSetObserver
            public void onInvalidated() {
                InnerExpandableListAdapter.this.notifyDataSetInvalidated();
            }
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

        private boolean isGroupExpanded(int i) {
            GroupInfo groupInfo = getGroupInfo(i);
            return this.expandableListView.isGroupExpanded(i) && (!groupInfo.animating || groupInfo.expanding);
        }

        private boolean isAllAnimatorEnd() {
            int lastVisiblePosition = this.expandableListView.getLastVisiblePosition();
            for (int firstVisiblePosition = this.expandableListView.getFirstVisiblePosition(); firstVisiblePosition <= lastVisiblePosition; firstVisiblePosition++) {
                if (getGroupInfo(firstVisiblePosition).animating) {
                    return false;
                }
            }
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean startExpandAnimation(int i) {
            GroupInfo groupInfo = getGroupInfo(i);
            if (groupInfo.animating && groupInfo.expanding) {
                return false;
            }
            groupInfo.animating = true;
            groupInfo.expanding = true;
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean startCollapseAnimation(int i) {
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
            groupInfo.dummyHeight = -1;
            groupInfo.animating = false;
            resetCache();
        }

        private void resetCache() {
            for (int i = 0; i < this.showChildView.size(); i++) {
                List<View> listValueAt = this.showChildView.valueAt(i);
                int iKeyAt = this.showChildView.keyAt(i);
                List<View> arrayList = this.cacheChildView.get(iKeyAt);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    this.cacheChildView.put(iKeyAt, arrayList);
                }
                arrayList.addAll(listValueAt);
            }
            this.showChildView.clear();
        }

        @Override // android.widget.BaseExpandableListAdapter, android.widget.HeterogeneousExpandableList
        public final int getChildType(int i, int i2) {
            if (getGroupInfo(i).animating) {
                return Integer.MIN_VALUE;
            }
            return getRealChildType(i, i2);
        }

        private int getRealChildType(int i, int i2) {
            ExpandableListAdapter expandableListAdapter = this.listAdapter;
            if (!(expandableListAdapter instanceof HeterogeneousExpandableList)) {
                return 1;
            }
            int childType = ((HeterogeneousExpandableList) expandableListAdapter).getChildType(i, i2) + 1;
            if (childType >= 0) {
                return childType;
            }
            throw new RuntimeException("getChildType must is greater than 0");
        }

        @Override // android.widget.ExpandableListAdapter
        public int getGroupCount() {
            return this.listAdapter.getGroupCount();
        }

        @Override // android.widget.BaseExpandableListAdapter, android.widget.HeterogeneousExpandableList
        public final int getChildTypeCount() {
            ExpandableListAdapter expandableListAdapter = this.listAdapter;
            if (expandableListAdapter instanceof HeterogeneousExpandableList) {
                return ((HeterogeneousExpandableList) expandableListAdapter).getChildTypeCount() + 1;
            }
            return 2;
        }

        protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
            return new AbsListView.LayoutParams(-1, -2, 0);
        }

        @Override // android.widget.ExpandableListAdapter
        public final View getChildView(int i, int i2, boolean z, View view, ViewGroup viewGroup) {
            if (getGroupInfo(i).animating) {
                return getAnimationView(i, z && i == getGroupCount() - 1, view);
            }
            return this.listAdapter.getChildView(i, i2, z, view, viewGroup);
        }

        private View getAnimationView(int i, boolean z, View view) {
            GroupInfo groupInfo = getGroupInfo(i);
            if (!(view instanceof DummyView)) {
                view = new DummyView(this.expandableListView.getContext());
                view.setLayoutParams(new AbsListView.LayoutParams(-1, 0));
            }
            DummyView dummyView = (DummyView) view;
            dummyView.clearViews();
            dummyView.setDivider(this.expandableListView.getDivider(), this.expandableListView.getMeasuredWidth(), this.expandableListView.getDividerHeight());
            int childAllHeight = getChildAllHeight(groupInfo.expanding, i, dummyView);
            Object tag = dummyView.getTag();
            int iIntValue = tag != null ? ((Integer) tag).intValue() : 0;
            if (groupInfo.expanding && iIntValue != 1) {
                expandAnimationStart(dummyView, i, z, childAllHeight);
            } else if (!groupInfo.expanding && iIntValue != 2) {
                collapseAnimationStart(dummyView, i, z, childAllHeight);
            } else {
                Log.e(ColorExpandableListView.TAG, "getAnimationView: state is no match:" + iIntValue);
            }
            return view;
        }

        private void addCache(View view, int i, int i2) {
            int realChildType = getRealChildType(i, i2);
            List<View> arrayList = this.showChildView.get(realChildType);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
            }
            arrayList.add(view);
            this.showChildView.put(realChildType, arrayList);
        }

        private View getCacheView(int i, int i2) {
            List<View> list = this.cacheChildView.get(getRealChildType(i, i2));
            if (list == null || list.isEmpty()) {
                return null;
            }
            return list.remove(0);
        }

        private int getChildAllHeight(boolean z, int i, DummyView dummyView) {
            int bottom;
            if (this.expandableListView.getChildCount() > 0) {
                ColorExpandableListView colorExpandableListView = this.expandableListView;
                colorExpandableListView.getChildAt(colorExpandableListView.getChildCount() - 1).getBottom();
            }
            int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.expandableListView.getWidth(), CommonConst.MATCH_OPPO_FREEZE_APP);
            int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(0, 0);
            if (z && this.expandableListView.getLayoutParams().height == -2) {
                bottom = this.expandableListView.getContext().getResources().getDisplayMetrics().heightPixels;
            } else {
                bottom = this.expandableListView.getBottom();
            }
            int i2 = bottom;
            int childrenCount = this.listAdapter.getChildrenCount(i);
            int i3 = 0;
            int i4 = 0;
            while (i3 < childrenCount) {
                View childView = this.listAdapter.getChildView(i, i3, i3 == childrenCount + (-1), getCacheView(i, i3), this.expandableListView);
                addCache(childView, i, i3);
                AbsListView.LayoutParams layoutParams = (AbsListView.LayoutParams) childView.getLayoutParams();
                if (layoutParams == null) {
                    layoutParams = (AbsListView.LayoutParams) generateDefaultLayoutParams();
                    childView.setLayoutParams(layoutParams);
                }
                int i5 = layoutParams.height;
                int iMakeMeasureSpec3 = i5 > 0 ? View.MeasureSpec.makeMeasureSpec(i5, CommonConst.MATCH_OPPO_FREEZE_APP) : iMakeMeasureSpec2;
                childView.setLayoutDirection(this.expandableListView.getLayoutDirection());
                childView.measure(iMakeMeasureSpec, iMakeMeasureSpec3);
                int measuredHeight = i4 + childView.getMeasuredHeight();
                dummyView.addFakeView(childView);
                if ((!z && measuredHeight + 0 > i2) || (z && measuredHeight > (i2 + 0) * 2)) {
                    return measuredHeight;
                }
                i3++;
                i4 = measuredHeight;
            }
            return i4;
        }

        private void expandAnimationStart(final DummyView dummyView, final int i, boolean z, int i2) {
            GroupInfo groupInfo = getGroupInfo(i);
            ExpandAnimator expandAnimator = this.animatorSparseArray.get(i);
            if (expandAnimator == null) {
                expandAnimator = new ExpandAnimator(this.expandableListView, 400L, new PathInterpolator(0.3f, 0.0f, 0.0f, 1.0f));
                this.animatorSparseArray.put(i, expandAnimator);
            } else {
                expandAnimator.removeAllListeners();
                expandAnimator.cancel();
            }
            ExpandAnimator expandAnimator2 = expandAnimator;
            expandAnimator2.setParam(true, z, i, dummyView, groupInfo, groupInfo.dummyHeight == -1 ? 0 : groupInfo.dummyHeight, i2);
            expandAnimator2.addListener(new EndAnimatorListener() { // from class: com.color.support.widget.ColorExpandableListView.InnerExpandableListAdapter.1
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                {
                    super();
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    dummyView.clearViews();
                    InnerExpandableListAdapter.this.stopAnimation(i);
                    InnerExpandableListAdapter.this.notifyDataSetChanged();
                    dummyView.setTag(0);
                }
            });
            expandAnimator2.start();
            dummyView.setTag(1);
        }

        private void collapseAnimationStart(final DummyView dummyView, final int i, boolean z, int i2) {
            GroupInfo groupInfo = getGroupInfo(i);
            ExpandAnimator expandAnimator = this.animatorSparseArray.get(i);
            if (expandAnimator == null) {
                expandAnimator = new ExpandAnimator(this.expandableListView, 400L, new PathInterpolator(0.3f, 0.0f, 0.0f, 1.0f));
                this.animatorSparseArray.put(i, expandAnimator);
            } else {
                expandAnimator.removeAllListeners();
                expandAnimator.cancel();
            }
            ExpandAnimator expandAnimator2 = expandAnimator;
            if (groupInfo.dummyHeight != -1) {
                i2 = groupInfo.dummyHeight;
            }
            expandAnimator2.setParam(false, z, i, dummyView, groupInfo, i2, 0);
            expandAnimator2.addListener(new EndAnimatorListener() { // from class: com.color.support.widget.ColorExpandableListView.InnerExpandableListAdapter.2
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                {
                    super();
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    dummyView.clearViews();
                    InnerExpandableListAdapter.this.stopAnimation(i);
                    InnerExpandableListAdapter.this.expandableListView.originCollapseGroup(i);
                    dummyView.setTag(0);
                }
            });
            expandAnimator2.start();
            dummyView.setTag(2);
        }

        @Override // android.widget.ExpandableListAdapter
        public boolean isChildSelectable(int i, int i2) {
            if (getGroupInfo(i).animating) {
                return false;
            }
            return this.listAdapter.isChildSelectable(i, i2);
        }

        @Override // android.widget.ExpandableListAdapter
        public final int getChildrenCount(int i) {
            if (getGroupInfo(i).animating) {
                return 1;
            }
            return this.listAdapter.getChildrenCount(i);
        }

        @Override // android.widget.ExpandableListAdapter
        public Object getGroup(int i) {
            return this.listAdapter.getGroup(i);
        }

        @Override // android.widget.ExpandableListAdapter
        public Object getChild(int i, int i2) {
            return this.listAdapter.getChild(i, i);
        }

        @Override // android.widget.ExpandableListAdapter
        public long getGroupId(int i) {
            return this.listAdapter.getGroupId(i);
        }

        @Override // android.widget.ExpandableListAdapter
        public long getChildId(int i, int i2) {
            return this.listAdapter.getChildId(i, i2);
        }

        @Override // android.widget.ExpandableListAdapter
        public boolean hasStableIds() {
            return this.listAdapter.hasStableIds();
        }

        @Override // android.widget.ExpandableListAdapter
        public View getGroupView(int i, boolean z, View view, ViewGroup viewGroup) {
            return this.listAdapter.getGroupView(i, z, view, viewGroup);
        }
    }

    private static class DummyView extends View {
        private Drawable divider;
        private int dividerHeight;
        private int dividerWidth;
        private List<View> views;

        public DummyView(Context context) {
            super(context);
            this.views = new ArrayList();
        }

        public void setDivider(Drawable drawable, int i, int i2) {
            if (drawable != null) {
                this.divider = drawable;
                this.dividerWidth = i;
                this.dividerHeight = i2;
                drawable.setBounds(0, 0, i, i2);
            }
        }

        public void addFakeView(View view) {
            this.views.add(view);
        }

        @Override // android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            super.onLayout(z, i, i2, i3, i4);
            int i5 = i4 - i2;
            int size = this.views.size();
            int i6 = 0;
            for (int i7 = 0; i7 < size; i7++) {
                View view = this.views.get(i7);
                int measuredHeight = view.getMeasuredHeight();
                view.layout(i, i2, view.getMeasuredWidth() + i, measuredHeight + i2);
                i6 = i6 + measuredHeight + this.dividerHeight;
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
            Drawable drawable = this.divider;
            if (drawable != null) {
                drawable.setBounds(0, 0, this.dividerWidth, this.dividerHeight);
            }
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
                Drawable drawable2 = this.divider;
                if (drawable2 != null) {
                    i += this.dividerHeight;
                    drawable2.draw(canvas);
                    canvas.translate(0.0f, this.dividerHeight);
                }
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
        private WeakReference<ColorExpandableListView> reference;

        public ExpandAnimator(ColorExpandableListView colorExpandableListView, long j, TimeInterpolator timeInterpolator) {
            this.reference = new WeakReference<>(colorExpandableListView);
            setDuration(j);
            setInterpolator(timeInterpolator);
        }

        public void setParam(final boolean z, final boolean z2, final int i, final View view, final GroupInfo groupInfo, int i2, int i3) {
            this.isFirst = true;
            setIntValues(i2, i3);
            removeAllUpdateListeners();
            addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorExpandableListView.ExpandAnimator.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    int i4;
                    ColorExpandableListView colorExpandableListView = (ColorExpandableListView) ExpandAnimator.this.reference.get();
                    if (colorExpandableListView == null) {
                        Log.e(ColorExpandableListView.TAG, "onAnimationUpdate: expandable list is null");
                        ExpandAnimator.this.endAnimator();
                        return;
                    }
                    int packedPositionGroup = ExpandableListView.getPackedPositionGroup(colorExpandableListView.getExpandableListPosition(colorExpandableListView.getFirstVisiblePosition()));
                    long expandableListPosition = colorExpandableListView.getExpandableListPosition(colorExpandableListView.getLastVisiblePosition());
                    int packedPositionGroup2 = ExpandableListView.getPackedPositionGroup(expandableListPosition);
                    int packedPositionChild = ExpandableListView.getPackedPositionChild(expandableListPosition);
                    if (ExpandAnimator.this.isFirst || z2 || (packedPositionGroup <= (i4 = i) && packedPositionGroup2 >= i4)) {
                        if (ExpandAnimator.this.isFirst || z2 || !z || packedPositionGroup2 != i || packedPositionChild != 0) {
                            if (ExpandAnimator.this.isFirst || !z2 || !z || view.getBottom() <= colorExpandableListView.getBottom()) {
                                ExpandAnimator.this.isFirst = false;
                                int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                                groupInfo.dummyHeight = iIntValue;
                                view.getLayoutParams().height = iIntValue;
                                view.requestLayout();
                                return;
                            }
                            Log.d(ColorExpandableListView.TAG, "onAnimationUpdate3: " + view.getBottom() + NavigationBarInflaterView.BUTTON_SEPARATOR + colorExpandableListView.getBottom());
                            ExpandAnimator.this.endAnimator();
                            return;
                        }
                        Log.d(ColorExpandableListView.TAG, "onAnimationUpdate: expand is screen over, last:" + packedPositionGroup2);
                        ExpandAnimator.this.endAnimator();
                        return;
                    }
                    Log.d(ColorExpandableListView.TAG, "onAnimationUpdate: all is screen out, first:" + packedPositionGroup + ",groupPos:" + i + ",last:" + packedPositionGroup2);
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
}
