package com.coloros.systemui.stackdivider;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Message;
import android.view.Display;
import android.view.DisplayInfo;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.stackdivider.DividerHandleView;
import com.android.systemui.stackdivider.DividerView;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.stackdivider.util.ColorActivityManagerWrapper;
import com.coloros.systemui.stackdivider.util.ColorWindowManagerWrapper;
import com.coloros.systemui.stackdivider.util.StackDividerSharedPreferenceHelper;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;

/* JADX INFO: loaded from: classes2.dex */
public class DividerMenu {
    private static final long DELAY_TIME_200 = 200;
    private static final long DELAY_TIME_300 = 300;
    private static final long DELAY_TIME_800 = 800;
    private static final String KEY_MINIMIZED_DIVIDER_MENU = "minimized_divider_menu";
    public static final int MENU_BOTTOM = 2;
    public static final int MENU_LEFT_270 = 6;
    public static final int MENU_LEFT_90 = 5;
    public static final int MENU_RIGHT_270 = 4;
    public static final int MENU_RIGHT_90 = 3;
    public static final int MENU_TOP = 1;
    private static final int MINIMIZED_DIVIDER_MENU_NUM = 3;
    private static final int MSG_HIDE_DIVIDER_MENU = 2;
    private static final int MSG_SHOW_DIVIDER_MENU = 1;
    private static final String TAG = "DividerMenu";
    private Context mContext;
    private int mCurrentState;
    private final Display mDefaultDisplay;
    private int mDisplayHeight;
    private DisplayManager mDisplayManager;
    private int mDisplayWidth;
    private Divider mDivider;
    private View mDividerMenuBg;
    private DividerMenuCallback mDividerMenuCallback;
    private DividerMenuView mDividerMenuView;
    private boolean mDockedStackExited;
    private boolean mDockedStackMinimized;
    private boolean mDockedStackVisible;
    private boolean mIsShowing;
    private DividerMenuWindowManager mMenuWindowManager;
    private long mMinimizedAnimDuration;
    private boolean mMinimizedShowing;
    private int mRotation;
    private int mFocusWindow = -1;
    private Rect mStableInsets = new Rect();
    private Handler mHandler = new Handler() { // from class: com.coloros.systemui.stackdivider.DividerMenu.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            int i = message.what;
            if (i == 1) {
                LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, DividerMenu.TAG, "show divider menu:isShowing = " + DividerMenu.this.mIsShowing);
                if (!DividerMenu.this.mIsShowing) {
                    DividerMenu.this.showDividerMenu();
                    return;
                } else {
                    DividerMenu.this.hideMenu();
                    return;
                }
            }
            if (i != 2) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, DividerMenu.TAG, "hide divider menu");
            if (DividerMenu.this.mDividerMenuView != null) {
                DividerMenu.this.mDividerMenuView.hideMenu();
            }
            DividerMenu.this.mIsShowing = false;
            if (DividerMenu.this.mDividerMenuCallback != null) {
                DividerMenu.this.mDividerMenuCallback.onDividerMenuVisibilityChanged(false);
            }
        }
    };
    private View.OnTouchListener mDividerViewMenuTouchListener = new View.OnTouchListener() { // from class: com.coloros.systemui.stackdivider.DividerMenu.3
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction() & 255;
            if (action == 0 || action == 3) {
                if (DividerMenu.this.mDividerMenuBg != null && DividerMenu.this.mDividerMenuView != null) {
                    if (DividerMenu.this.mHandler.hasMessages(1)) {
                        DividerMenu.this.mHandler.removeMessages(1);
                    }
                    DividerMenu.this.hideMenu();
                }
            } else if (action == 4 && !DividerMenu.this.calculateHandleViewScreenLocation().contains(motionEvent.getRawX(), motionEvent.getRawY())) {
                DividerMenu.this.hideMenu();
            }
            return true;
        }
    };
    private DisplayManager.DisplayListener mDisplayListener = new DisplayManager.DisplayListener() { // from class: com.coloros.systemui.stackdivider.DividerMenu.4
        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            DividerMenu.this.updateForRotation();
        }
    };

    public interface DividerMenuCallback {
        void onDividerMenuVisibilityChanged(boolean z);
    }

    public void onDraggingStart() {
    }

    public DividerMenu(Context context) {
        this.mContext = context;
        this.mMenuWindowManager = new DividerMenuWindowManager(context);
        this.mDivider = (Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class);
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        this.mDisplayManager.registerDisplayListener(this.mDisplayListener, this.mHandler);
        this.mDefaultDisplay = this.mDisplayManager.getDisplay(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDividerMenu() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "showDividerMenu: mDockedStackVisible=" + this.mDockedStackVisible);
        if (!this.mDockedStackVisible && !this.mDockedStackExited) {
            this.mIsShowing = false;
            this.mMinimizedShowing = false;
            return;
        }
        this.mRotation = ColorWindowManagerWrapper.getInstance().getRotation(this.mContext);
        this.mCurrentState = getCurrentState(this.mRotation);
        DisplayInfo displayInfo = new DisplayInfo();
        this.mDefaultDisplay.getDisplayInfo(displayInfo);
        this.mDisplayWidth = displayInfo.logicalWidth;
        this.mDisplayHeight = displayInfo.logicalHeight;
        updateStableInset();
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        calculatePosition(iArr, iArr2);
        int iCalculateWidth = calculateWidth(iArr2);
        int iCalculateHeight = calculateHeight(iArr2);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "position:[" + iArr[0] + NavigationBarInflaterView.BUTTON_SEPARATOR + iArr[1] + "];  dividerViewAdjustedPosition:[" + iArr2[0] + NavigationBarInflaterView.BUTTON_SEPARATOR + iArr2[1] + "]; width:" + iCalculateWidth + "; height:" + iCalculateHeight);
        if (this.mDividerMenuView == null) {
            this.mDividerMenuView = (DividerMenuView) LayoutInflater.from(this.mContext).inflate(R.layout.docked_stack_divider_menu, (ViewGroup) null);
            this.mDividerMenuBg = this.mDividerMenuView.findViewById(R.id.divider_menu_view_bg);
            this.mDividerMenuBg.setOnTouchListener(this.mDividerViewMenuTouchListener);
            this.mDividerMenuView.setOnTouchListener(this.mDividerViewMenuTouchListener);
            this.mDividerMenuView.setVisibility(0);
            this.mDividerMenuView.initDividerMeun(this, iCalculateWidth, iCalculateHeight);
            this.mMenuWindowManager.addView(this.mDividerMenuView, iCalculateWidth, iCalculateHeight, iArr[0], iArr[1], this.mRotation);
            this.mDividerMenuView.showMenu(this.mCurrentState, this.mDockedStackMinimized);
        } else {
            this.mDividerMenuView.initDividerMeun(this, iCalculateWidth, iCalculateHeight);
            this.mDividerMenuView.setVisibility(0);
            this.mDividerMenuView.showMenu(this.mCurrentState, this.mDockedStackMinimized);
            this.mMenuWindowManager.updatePosition(iCalculateWidth, iCalculateHeight, iArr);
        }
        this.mIsShowing = true;
        DividerMenuCallback dividerMenuCallback = this.mDividerMenuCallback;
        if (dividerMenuCallback != null) {
            dividerMenuCallback.onDividerMenuVisibilityChanged(true);
        }
    }

    public void showMenuIfNeed() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "showMenuIfNeed");
        if (this.mHandler.hasMessages(1)) {
            this.mHandler.removeMessages(1);
        }
        this.mHandler.sendEmptyMessage(1);
        StackDividerStatisticUtils.getmSplitScreenMenuOperationInfo().setOpenSplitMenuTriggered();
    }

    public void hideMenu() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "hideMenu");
        if (this.mHandler.hasMessages(2)) {
            this.mHandler.removeMessages(2);
        }
        if (this.mHandler.hasMessages(1)) {
            this.mHandler.removeMessages(1);
        }
        this.mHandler.sendEmptyMessage(2);
        StackDividerStatisticUtils.onSplitScreenMenuOperation(this.mContext);
    }

    public void removeMenu() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "removeMenu");
        this.mMenuWindowManager.removeView();
        this.mIsShowing = false;
        this.mDividerMenuView = null;
        DividerMenuCallback dividerMenuCallback = this.mDividerMenuCallback;
        if (dividerMenuCallback != null) {
            dividerMenuCallback.onDividerMenuVisibilityChanged(false);
        }
        StackDividerStatisticUtils.onSplitScreenMenuOperation(this.mContext);
    }

    public void onMinimizedDockStackResizeEnd() {
        showMenuForMinimizedDockStack(800L);
    }

    public void setFocusWindow(int i) {
        this.mFocusWindow = i;
    }

    public void setDockedStackMinimized(boolean z, long j) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "setDockedStackMinimized:" + z);
        hideMenu();
        if (this.mHandler.hasMessages(1)) {
            this.mHandler.removeMessages(1);
        }
        if (!z) {
            this.mMinimizedShowing = false;
        }
        this.mMinimizedAnimDuration = j;
        this.mDockedStackMinimized = z;
    }

    public void setDockedStackExistsState(boolean z) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "setDockedStackExistsState: exit=" + z);
        if (!z) {
            removeMenu();
        }
        this.mDockedStackExited = z;
    }

    public void setDockeStackVisible(boolean z) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "setDockeStackVisible: visible = " + z);
        if (!z) {
            hideMenu();
        }
        this.mDockedStackVisible = z;
    }

    public void onDraggingEnd() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "onDraggingEnd: mMinimizedAnimDuration = " + this.mMinimizedAnimDuration);
        long j = this.mMinimizedAnimDuration;
        if (j == 0) {
            j = 300;
        }
        showMenuForMinimizedDockStack(j);
    }

    private void showMenuForMinimizedDockStack(long j) {
        int intPref = StackDividerSharedPreferenceHelper.getInstance(this.mContext).getIntPref(KEY_MINIMIZED_DIVIDER_MENU, 0);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "showMenuForMinimizedDockStack: dockedStackMinimized = " + this.mDockedStackMinimized + ";minimizedShowing = " + this.mMinimizedShowing + ";delay = " + j + ";num = " + intPref);
        if (!this.mDockedStackMinimized || this.mMinimizedShowing || intPref >= 3) {
            return;
        }
        StackDividerSharedPreferenceHelper.getInstance(this.mContext).putIntPref(KEY_MINIMIZED_DIVIDER_MENU, intPref + 1);
        this.mMinimizedShowing = true;
        this.mHandler.sendEmptyMessageDelayed(1, j);
    }

    public void setDividerMenuCallback(DividerMenuCallback dividerMenuCallback) {
        this.mDividerMenuCallback = dividerMenuCallback;
    }

    public void swapDockedStack() {
        StackDividerStatisticUtils.swapDockedStack(this.mContext);
        hideMenu();
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.stackdivider.DividerMenu.2
            @Override // java.lang.Runnable
            public void run() {
                ColorActivityManagerWrapper.getInstance().swapDockedAndFullscreen();
            }
        }, 200L);
    }

    public void undockingDockedStack() {
        StackDividerStatisticUtils.getmSplitScreenMenuOperationInfo().setCloseSplitMenuTriggered();
        hideMenu();
        this.mDivider.onUndockingTask(3);
    }

    private void calculatePosition(int[] iArr, int[] iArr2) {
        int dimensionPixelSize;
        int[] iArr3 = new int[2];
        DividerView view = this.mDivider.getView();
        if (view == null) {
            return;
        }
        view.getLocationOnScreen(iArr3);
        int rotation = ColorWindowManagerWrapper.getInstance().getRotation(this.mContext);
        if (this.mDockedStackMinimized) {
            if (3 != rotation) {
                dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.docked_stack_divider_bg_lower_edge_offset);
            } else {
                dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.docked_stack_divider_bg_upper_edge_offset);
            }
        } else if ((this.mFocusWindow == 0 && 3 != rotation) || (this.mFocusWindow == 64 && 3 == rotation)) {
            dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.docked_stack_divider_bg_upper_edge_offset);
        } else {
            dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.docked_stack_divider_bg_lower_edge_offset);
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "dividerPositions[" + iArr3[0] + NavigationBarInflaterView.BUTTON_SEPARATOR + iArr3[1] + "], offset = " + dimensionPixelSize);
        if (rotation == 0 || 2 == rotation) {
            if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
                iArr[1] = 0;
            } else {
                iArr[1] = iArr3[1] + dimensionPixelSize;
            }
            iArr2[1] = iArr3[1] + dimensionPixelSize;
            return;
        }
        if (1 == rotation) {
            if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
                iArr[0] = 0;
            } else {
                iArr[0] = iArr3[0] + dimensionPixelSize;
            }
            iArr2[0] = iArr3[0] + dimensionPixelSize;
            return;
        }
        if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
            iArr[0] = (iArr3[0] + dimensionPixelSize) - this.mStableInsets.left;
        } else {
            iArr[0] = 0;
        }
        iArr2[0] = (iArr3[0] + dimensionPixelSize) - this.mStableInsets.left;
    }

    private int calculateHeight(int[] iArr) {
        if (this.mContext.getResources().getConfiguration().orientation == 2) {
            return -1;
        }
        if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
            return iArr[1];
        }
        return (this.mDisplayHeight - iArr[1]) - this.mStableInsets.bottom;
    }

    private int calculateWidth(int[] iArr) {
        int i;
        int i2;
        if (!(this.mContext.getResources().getConfiguration().orientation == 2)) {
            return -1;
        }
        if (this.mRotation == 3) {
            if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
                i = this.mDisplayWidth - iArr[0];
                i2 = this.mStableInsets.left;
            } else {
                return iArr[0];
            }
        } else {
            if (this.mFocusWindow == 0 && !this.mDockedStackMinimized) {
                return iArr[0];
            }
            i = this.mDisplayWidth - iArr[0];
            i2 = this.mStableInsets.right;
        }
        return i - i2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateForRotation() {
        if (ColorWindowManagerWrapper.getInstance().getRotation(this.mContext) != this.mRotation) {
            removeMenu();
        }
    }

    private int getCurrentState(int i) {
        if (i == 0 || 2 == i) {
            return (this.mFocusWindow != 0 || this.mDockedStackMinimized) ? 2 : 1;
        }
        if (1 == i) {
            return (this.mFocusWindow != 0 || this.mDockedStackMinimized) ? 3 : 5;
        }
        return (this.mFocusWindow != 0 || this.mDockedStackMinimized) ? 6 : 4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RectF calculateHandleViewScreenLocation() {
        DividerHandleView dividerHandlerView = this.mDivider.getDividerHandlerView();
        RectF rectF = new RectF();
        if (dividerHandlerView == null) {
            return rectF;
        }
        int[] iArr = new int[2];
        dividerHandlerView.getLocationOnScreen(iArr);
        rectF.set(iArr[0], iArr[1], iArr[0] + dividerHandlerView.getWidth(), iArr[1] + dividerHandlerView.getHeight());
        return rectF;
    }

    private void updateStableInset() {
        boolean zHasSoftNavigationBar = WindowManagerWrapper.getInstance().hasSoftNavigationBar(this.mContext.getDisplayId());
        boolean zIsNavGestureMode = ColorOSNavigationBarManager.getInstance().isNavGestureMode();
        if (zHasSoftNavigationBar && !zIsNavGestureMode) {
            WindowManagerWrapper.getInstance().getStableInsets(this.mStableInsets);
        } else {
            this.mStableInsets.setEmpty();
        }
    }
}
