package com.coloros.systemui.qs.helper;

import com.android.systemui.qs.ColorQSAnimator;
import com.android.systemui.qs.QSFragment;
import com.coloros.systemui.qs.ColorQSBottomImpl;
import com.coloros.systemui.qs.ColorQSContainerImpl;
import com.coloros.systemui.qs.ColorQSExpandImpl;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class QSFragmentHelperImpl implements IQSFragmentHelper {
    private static volatile IQSFragmentHelper sInstance;
    private final CopyOnWriteArrayList<EndClosingCallback> mCallbacks = new CopyOnWriteArrayList<>();
    private ColorQSAnimator mColorQSAnimator;
    private ColorQSContainerImpl mContainer;
    private ColorQSBottomImpl mQSBottom;
    private ColorQSExpandImpl mQSExpand;
    private QSFragment mQs;

    public interface EndClosingCallback {
        void onClosingFinished();
    }

    private QSFragmentHelperImpl() {
    }

    public static IQSFragmentHelper getInstance() {
        if (sInstance == null) {
            synchronized (QSFragmentHelperImpl.class) {
                if (sInstance == null) {
                    sInstance = new QSFragmentHelperImpl();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void setQsBottom(ColorQSBottomImpl colorQSBottomImpl) {
        this.mQSBottom = colorQSBottomImpl;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void setQsAnimator(ColorQSAnimator colorQSAnimator) {
        this.mColorQSAnimator = colorQSAnimator;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void setQsContainer(ColorQSContainerImpl colorQSContainerImpl) {
        this.mContainer = colorQSContainerImpl;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void setQsExpand(ColorQSExpandImpl colorQSExpandImpl) {
        this.mQSExpand = colorQSExpandImpl;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void setQsFragment(QSFragment qSFragment) {
        this.mQs = qSFragment;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public ColorQSBottomImpl getQSBottom() {
        return this.mQSBottom;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public ColorQSAnimator getQSAnimator() {
        return this.mColorQSAnimator;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public ColorQSContainerImpl getQsContainer() {
        return this.mContainer;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public ColorQSExpandImpl getQsExpand() {
        return this.mQSExpand;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public QSFragment getQsFragment() {
        return this.mQs;
    }

    @Override // com.coloros.systemui.qs.helper.IQSFragmentHelper
    public void updateBrightnessVisible(boolean z, boolean z2) {
        ColorQSExpandImpl colorQSExpandImpl = this.mQSExpand;
        if (colorQSExpandImpl == null || this.mQSBottom == null) {
            return;
        }
        colorQSExpandImpl.setVisibility((z || z2) ? 4 : 0);
        this.mQSBottom.setVisibility(z2 ? 4 : 0);
    }

    private void updateDetailShowing() {
        if (this.mQs.isShowingDetail()) {
            this.mQs.closeDetail();
        }
    }

    public void onQsClosingFinished() {
        updateDetailShowing();
        Iterator<EndClosingCallback> it = this.mCallbacks.iterator();
        while (it.hasNext()) {
            it.next().onClosingFinished();
        }
    }

    public void addEndClosingCallback(EndClosingCallback endClosingCallback) {
        if (this.mCallbacks.contains(endClosingCallback)) {
            return;
        }
        this.mCallbacks.add(endClosingCallback);
    }

    public void removeEndClosingCallback(EndClosingCallback endClosingCallback) {
        this.mCallbacks.remove(endClosingCallback);
    }
}
