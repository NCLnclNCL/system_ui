package com.coloros.systemui.provider.Cursor;

import android.content.Context;
import android.database.AbstractCursor;
import androidx.slice.core.SliceHints;
import com.coloros.systemui.provider.Dao.GestureExclusionDao;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class GestureExclusionCursor extends AbstractCursor {
    private static final String DELIMITER = ",";
    private Context mContext;
    private List<String> mCurLineData;
    private GestureExclusionDao mDao;
    private String[] mColumnNames = {"pkg", SliceHints.HINT_ACTIVITY};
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

    public GestureExclusionCursor(Context context) {
        this.mContext = context;
        transDataFromDao();
    }

    public void transDataFromDao() {
        this.mDao = GestureExclusionDao.getInstance();
        this.mDao.setContest(this.mContext);
        for (GestureExclusionDao.GestureExclusionInfo gestureExclusionInfo : this.mDao.getGestureExclusionInfoList()) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(gestureExclusionInfo.mPkg);
            if (gestureExclusionInfo.mActivityDisableList != null && !gestureExclusionInfo.mActivityDisableList.isEmpty()) {
                arrayList.add(String.join(",", gestureExclusionInfo.mActivityDisableList));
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
