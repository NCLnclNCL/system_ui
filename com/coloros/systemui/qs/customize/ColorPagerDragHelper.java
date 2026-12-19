package com.coloros.systemui.qs.customize;

import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.coloros.common.util.LogUtil;
import java.text.MessageFormat;
import java.util.Observable;
import java.util.Observer;

/* JADX INFO: loaded from: classes2.dex */
public class ColorPagerDragHelper extends Observable implements View.OnDragListener, Observer {
    private static final int SHOW_PAGE_DURATION = 800;
    private static final int TURN_PAGE_THRESHOLD = 100;
    private ColorTileAdapter mAdapter;
    private Callback mCallback;
    private ColorPagerGridLayoutManager mLayoutManager;
    private RecyclerView mOriginView;
    String mTag = "";
    private int mStartDragPosition = -1;
    private int mInsertPosition = -1;
    private boolean mIsReadyToShowPage = false;
    private ShowPageRunnable mShowPageRunnable = new ShowPageRunnable();
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private String mClassName = getClass().getSimpleName();
    private View.DragShadowBuilder mTransparentShadowBuilder = new View.DragShadowBuilder() { // from class: com.coloros.systemui.qs.customize.ColorPagerDragHelper.1
        @Override // android.view.View.DragShadowBuilder
        public void onDrawShadow(Canvas canvas) {
        }
    };

    public interface Callback {
        boolean canReceiveItem();

        default void onDragEnd() {
        }

        default void onMinCountDrag(boolean z) {
        }
    }

    public ColorPagerDragHelper(@NonNull Callback callback) {
        this.mCallback = callback;
    }

    public void log(String str) {
        if (TextUtils.isEmpty(this.mTag)) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.mClassName + "-" + this.mTag, str);
    }

    public void logInternal(String str) {
        if (TextUtils.isEmpty(this.mTag)) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, this.mClassName + "-" + this.mTag, str);
    }

    @Override // android.view.View.OnDragListener
    public boolean onDrag(View view, DragEvent dragEvent) {
        Callback callback;
        Callback callback2;
        int i;
        this.mOriginView = (RecyclerView) view;
        this.mAdapter = (ColorTileAdapter) this.mOriginView.getAdapter();
        this.mLayoutManager = (ColorPagerGridLayoutManager) this.mOriginView.getLayoutManager();
        switch (dragEvent.getAction()) {
            case 1:
                this.mInsertPosition = getTouchUnderViewPositionByAdapter();
                int i2 = this.mInsertPosition;
                this.mStartDragPosition = i2;
                if (i2 != -1 && this.mAdapter.isMinCount() && (callback2 = this.mCallback) != null) {
                    callback2.onMinCountDrag(true);
                }
                log(MessageFormat.format("drag start:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                if (this.mInsertPosition == -1 && (callback = this.mCallback) != null && !callback.canReceiveItem()) {
                    return false;
                }
                break;
            case 2:
                logInternal(MessageFormat.format("drag location:{0}|{1} insertPos:", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                if (dragEvent.getX() > 0.0f && dragEvent.getX() < 100.0f && (!this.mLayoutManager.isShouldReverseLayout() || this.mLayoutManager.isCurrentPageFull())) {
                    readyShowPage(this.mOriginView, false);
                } else if (dragEvent.getX() > this.mOriginView.getWidth() - 100 && dragEvent.getX() < this.mOriginView.getWidth() && (this.mLayoutManager.isShouldReverseLayout() || this.mLayoutManager.isCurrentPageFull())) {
                    readyShowPage(this.mOriginView, true);
                } else {
                    cancelShowPage();
                    int touchUnderViewPosition = getTouchUnderViewPosition(this.mOriginView, dragEvent.getX(), dragEvent.getY(), true);
                    if (touchUnderViewPosition == -1 && (i = this.mInsertPosition) != -1 && this.mLayoutManager.getPageIndexByPos(i) != this.mLayoutManager.getPageIndexByOffset()) {
                        touchUnderViewPosition = this.mLayoutManager.getCurrentPageLastPos();
                    }
                    if (touchUnderViewPosition >= 0 && this.mInsertPosition != touchUnderViewPosition) {
                        log(MessageFormat.format("drag location swap tile:{0}|{1} insertPos:{2} fingerUnderPos:{3}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition), Integer.valueOf(touchUnderViewPosition)));
                        this.mAdapter.swapTile(this.mInsertPosition, touchUnderViewPosition);
                        this.mInsertPosition = touchUnderViewPosition;
                    }
                }
                break;
            case 3:
                log(MessageFormat.format("drag drop:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                int i3 = this.mInsertPosition;
                if (i3 != -1) {
                    this.mAdapter.setTileVisible(i3, true);
                }
                boolean z = this.mInsertPosition != this.mStartDragPosition;
                if (!z) {
                    view.updateDragShadow(this.mTransparentShadowBuilder);
                }
                this.mInsertPosition = -1;
                cancelShowPage();
                return z;
            case 4:
                log(MessageFormat.format("drag end:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                if (this.mCallback != null) {
                    if (this.mAdapter.isMinCount()) {
                        this.mCallback.onMinCountDrag(false);
                    }
                    this.mCallback.onDragEnd();
                }
                int i4 = this.mInsertPosition;
                if (i4 != -1) {
                    this.mAdapter.setTileVisible(i4, true);
                }
                this.mInsertPosition = -1;
                cancelShowPage();
                return dragEvent.getResult();
            case 5:
                log(MessageFormat.format("drag enter:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                if (this.mInsertPosition == -1) {
                    if (this.mLayoutManager.getItemCount() == 0) {
                        this.mInsertPosition = 0;
                    } else {
                        this.mInsertPosition = this.mLayoutManager.getCurrentPageLastPos();
                        if (this.mLayoutManager.getPageIndexByOffset() == this.mLayoutManager.getTotalPageCount() - 1) {
                            this.mInsertPosition++;
                        }
                    }
                    ColorTileQueryHelper.ColorTileInfo colorTileInfo = (ColorTileQueryHelper.ColorTileInfo) dragEvent.getLocalState();
                    colorTileInfo.visible = false;
                    this.mAdapter.addTile(colorTileInfo, this.mInsertPosition);
                    log(MessageFormat.format("drag enter add tile:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                    setChanged();
                    notifyObservers();
                }
                break;
            case 6:
                cancelShowPage();
                log(MessageFormat.format("drag exit:{0}|{1} insertPos:{2}", Float.valueOf(dragEvent.getX()), Float.valueOf(dragEvent.getY()), Integer.valueOf(this.mInsertPosition)));
                break;
        }
        return true;
    }

    @Override // java.util.Observer
    public void update(Observable observable, Object obj) {
        log("receive observable notify , now remove tile:" + this.mInsertPosition);
        int i = this.mInsertPosition;
        if (i != -1) {
            this.mAdapter.removeTile(i);
        }
        this.mInsertPosition = -1;
        cancelShowPage();
    }

    private int getTouchUnderViewPosition(RecyclerView recyclerView, float f, float f2, boolean z) {
        View viewFindChildViewUnder = recyclerView.findChildViewUnder(f, f2);
        if (viewFindChildViewUnder == null) {
            return -1;
        }
        if (!z || checkCover(viewFindChildViewUnder, f, f2)) {
            return recyclerView.getChildViewHolder(viewFindChildViewUnder).getAdapterPosition();
        }
        return -1;
    }

    private int getTouchUnderViewPositionByAdapter() {
        ColorTileAdapter colorTileAdapter = this.mAdapter;
        if (colorTileAdapter != null && colorTileAdapter.getTiles() != null && !this.mAdapter.getTiles().isEmpty()) {
            int size = this.mAdapter.getTiles().size();
            for (int i = 0; i < size; i++) {
                ColorTileQueryHelper.ColorTileInfo colorTileInfo = this.mAdapter.getTiles().get(i);
                if (colorTileInfo != null && !colorTileInfo.visible) {
                    return i;
                }
            }
        }
        return -1;
    }

    private boolean checkCover(View view, float f, float f2) {
        int width = view.getWidth() / 5;
        int height = view.getHeight() / 5;
        return f > ((float) (view.getLeft() + width)) && f < ((float) (view.getRight() - width)) && f2 > ((float) (view.getTop() + height)) && f2 < ((float) (view.getBottom() - height));
    }

    private void readyShowPage(RecyclerView recyclerView, boolean z) {
        if (this.mIsReadyToShowPage) {
            return;
        }
        this.mIsReadyToShowPage = true;
        ShowPageRunnable showPageRunnable = this.mShowPageRunnable;
        showPageRunnable.rv = recyclerView;
        showPageRunnable.nextPage = z;
        this.mHandler.postDelayed(showPageRunnable, 800L);
    }

    private void cancelShowPage() {
        this.mIsReadyToShowPage = false;
        this.mHandler.removeCallbacks(this.mShowPageRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPageInternal(RecyclerView recyclerView, boolean z) {
        if (recyclerView == null) {
            return;
        }
        log("show next page:" + z);
        if (recyclerView.getLayoutManager() instanceof ColorPagerGridLayoutManager) {
            ColorPagerGridLayoutManager colorPagerGridLayoutManager = (ColorPagerGridLayoutManager) recyclerView.getLayoutManager();
            if (colorPagerGridLayoutManager.isShouldReverseLayout()) {
                if (z) {
                    colorPagerGridLayoutManager.smoothPrePage();
                    return;
                } else {
                    colorPagerGridLayoutManager.smoothNextPage();
                    return;
                }
            }
            if (z) {
                colorPagerGridLayoutManager.smoothNextPage();
            } else {
                colorPagerGridLayoutManager.smoothPrePage();
            }
        }
    }

    private class ShowPageRunnable implements Runnable {
        public boolean nextPage;
        public RecyclerView rv;

        private ShowPageRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            ColorPagerDragHelper.this.showPageInternal(this.rv, this.nextPage);
            ColorPagerDragHelper.this.mIsReadyToShowPage = false;
        }
    }
}
