package com.coloros.systemui.navbar.viewcontroller;

import android.content.Context;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.util.Size;
import android.view.View;
import androidx.annotation.NonNull;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbstractNavController<T extends View> implements IController {
    protected final String TAG = getClass().getSimpleName();
    protected final Context mContext;
    protected final T mView;

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
    }

    public AbstractNavController(@NonNull T t, @NonNull Context context) {
        this.mContext = context;
        this.mView = t;
        updateScreenSize();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void setVisible(boolean z) {
        if (z) {
            this.mView.setVisibility(0);
        } else {
            this.mView.setVisibility(8);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void setVisibility(int i) {
        this.mView.setVisibility(i);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public boolean isVisible() {
        return this.mView.getVisibility() == 0;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public T getView() {
        return this.mView;
    }

    private void updateScreenSize() {
        Point point = new Point();
        ((DisplayManager) this.mContext.getSystemService(DisplayManager.class)).getDisplay(this.mContext.getDisplayId()).getRealSize(point);
        if (point.y > point.x) {
            ScreenSizeHelper.getInstance(this.mContext).setScreenSize(new Size(point.x, point.y));
        } else {
            ScreenSizeHelper.getInstance(this.mContext).setScreenSize(new Size(point.y, point.x));
        }
    }

    public void updateScreenSize(int i, int i2) {
        if (i > i2) {
            ScreenSizeHelper.getInstance(this.mContext).setScreenSize(new Size(i2, i));
        } else {
            ScreenSizeHelper.getInstance(this.mContext).setScreenSize(new Size(i, i2));
        }
    }

    protected Size getScreenSize() {
        return ScreenSizeHelper.getInstance(this.mContext).getScreenSize();
    }
}
