package com.coloros.systemui.provider.Cursor;

import android.content.Context;
import android.database.AbstractCursor;
import com.coloros.systemui.provider.Dao.NavigationBarColorDao;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarColorCursor extends AbstractCursor {
    private static final String DELIMITER = ",";
    private Context mContext;
    private List<String> mCurLineData;
    private NavigationBarColorDao mDao;
    private String[] mColumnNames = {"pkg", "default_color", "is_need_palette", StackDividerStatisticUtils.KEY_ID_ACTIVITY_NAME, "activityColor"};
    private List<List<String>> mDataList = new ArrayList();

    @Override // android.database.AbstractCursor, android.database.Cursor
    public double getDouble(int i) {
        return 0.0d;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public float getFloat(int i) {
        return 0.0f;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public int getInt(int i) {
        return 0;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public long getLong(int i) {
        return 0L;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public short getShort(int i) {
        return (short) 0;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public boolean isNull(int i) {
        return false;
    }

    public NavigationBarColorCursor(Context context) {
        this.mContext = context;
        transDataFromDao();
    }

    public void transDataFromDao() {
        this.mDao = NavigationBarColorDao.getInstance();
        this.mDao.setContext(this.mContext);
        for (NavigationBarColorDao.NavigationBarColorInfo navigationBarColorInfo : this.mDao.getNavigationBarColorInfoList()) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(navigationBarColorInfo.mPkg);
            arrayList.add(navigationBarColorInfo.mDefColor);
            arrayList.add(navigationBarColorInfo.mPalette);
            if (navigationBarColorInfo.mActivityList != null && !navigationBarColorInfo.mActivityList.isEmpty()) {
                arrayList.add(String.join(",", navigationBarColorInfo.mActivityList));
            }
            if (navigationBarColorInfo.mActivityColorList != null && !navigationBarColorInfo.mActivityColorList.isEmpty()) {
                arrayList.add(String.join(",", navigationBarColorInfo.mActivityColorList));
            }
            this.mDataList.add(arrayList);
        }
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public int getCount() {
        if (this.mDataList.size() == 0) {
            transDataFromDao();
        }
        return this.mDataList.size();
    }

    @Override // android.database.AbstractCursor, android.database.CrossProcessCursor
    public boolean onMove(int i, int i2) {
        if (i2 < 0 || i2 >= getCount()) {
            this.mCurLineData = null;
            return false;
        }
        this.mCurLineData = this.mDataList.get(i2);
        return super.onMove(i, i2);
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public String[] getColumnNames() {
        return this.mColumnNames;
    }

    @Override // android.database.AbstractCursor, android.database.Cursor
    public String getString(int i) {
        List<String> list = this.mCurLineData;
        if (list == null || list.size() <= i) {
            return null;
        }
        return this.mCurLineData.get(i);
    }
}
