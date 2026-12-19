package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.support.annotation.Nullable;
import android.text.Layout;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.color.util.ColorUnitConversionUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkSpeedView extends FrameLayout {
    private static final String B_S = "B/s";
    private static final String KB_S = "KB/s";
    private static final int NETWORK_SPEED_SPIT_SIZE = 2;
    private static final String TAG = "NetworkSpeedView";
    private Context mContext;
    private Typeface mDefaultBoldFont;
    private Typeface mDefaultFont;
    private View mEarSpeedRoot;
    private long mSpeed;
    private TextView mSpeedNumber;
    private TextView mSpeedUnit;
    private ColorUnitConversionUtils mUtils;
    private boolean mVisible;

    public NetworkSpeedView(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContext = context;
        this.mUtils = new ColorUnitConversionUtils(this.mContext);
        this.mDefaultFont = Typeface.createFromFile("system/fonts/Roboto-Regular.ttf");
        this.mDefaultBoldFont = Typeface.createFromFile("system/fonts/Roboto-Bold.ttf");
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mEarSpeedRoot = findViewById(R.id.ear_network_speed_root);
        this.mSpeedNumber = (TextView) findViewById(R.id.number);
        this.mSpeedUnit = (TextView) findViewById(R.id.unit);
        this.mSpeedNumber.setTypeface(this.mDefaultBoldFont);
        this.mSpeedUnit.setTypeface(this.mDefaultBoldFont);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateNetworkSpeed, reason: merged with bridge method [inline-methods] */
    public void lambda$speedChanged$0$NetworkSpeedView(String str, String[] strArr) {
        if (strArr == null || strArr.length < 2) {
            return;
        }
        TextView textView = this.mSpeedNumber;
        if (textView != null) {
            textView.setText(strArr[0]);
        }
        TextView textView2 = this.mSpeedUnit;
        if (textView2 != null) {
            textView2.setText(strArr[1].toUpperCase());
        }
        StatusBarUtils.setContentDescription(this, this.mContext.getString(R.string.accessibility_networkspeed), this.mContext.getString(R.string.accessibility_type_statubar), str);
    }

    public void speedChanged(long j) {
        this.mSpeed = j;
        final String speedValue = this.mUtils.getSpeedValue(j);
        final String[] speed = formatSpeed(speedValue, "##0.00", true);
        post(new Runnable() { // from class: com.coloros.systemui.statusbar.widget.-$$Lambda$NetworkSpeedView$5b1_KyfO0nhJFe7xkFIKIy25tIs
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$speedChanged$0$NetworkSpeedView(speedValue, speed);
            }
        });
    }

    private String[] formatSpeed(String str, String str2, boolean z) {
        double dDoubleValue;
        String str3;
        String[] strArrSplit = str.split(" ");
        if (strArrSplit == null || strArrSplit.length != 2) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateNetworkSpeed error " + strArrSplit.length);
            return null;
        }
        String str4 = strArrSplit[1];
        try {
            if (strArrSplit[1].equals(B_S)) {
                double dDoubleValue2 = Double.valueOf(strArrSplit[0]).doubleValue() / ((double) 1024);
                str3 = KB_S;
                dDoubleValue = dDoubleValue2;
            } else {
                dDoubleValue = Double.valueOf(strArrSplit[0]).doubleValue();
                str3 = str4;
            }
            DecimalFormat decimalFormat = new DecimalFormat(str2, new DecimalFormatSymbols(Locale.CHINA));
            if (!z) {
                decimalFormat.setRoundingMode(RoundingMode.FLOOR);
            } else {
                decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
            }
            String str5 = decimalFormat.format(Double.valueOf(dDoubleValue));
            if (Double.valueOf(dDoubleValue).doubleValue() >= 100) {
                strArrSplit[0] = str5.substring(0, 3);
            } else {
                strArrSplit[0] = str5.substring(0, 4);
            }
            strArrSplit[1] = str3;
            return strArrSplit;
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "NetworkSpeed display exception " + e.getMessage());
            return formatLocalSpeed(strArrSplit);
        }
    }

    public TextView getSpeedUnit() {
        return this.mSpeedUnit;
    }

    private String[] formatLocalSpeed(String[] strArr) {
        long j = 1024;
        if (this.mSpeed < j) {
            strArr[0] = new DecimalFormat("0", new DecimalFormatSymbols(this.mContext.getResources().getConfiguration().locale)).format(this.mSpeed / j);
            strArr[1] = KB_S;
        }
        return strArr;
    }

    public void setIconTint(int i, float f, Rect rect) {
        TextView textView = this.mSpeedNumber;
        textView.setTextColor(DarkIconDispatcher.getTint(rect, textView, i));
        TextView textView2 = this.mSpeedUnit;
        textView2.setTextColor(DarkIconDispatcher.getTint(rect, textView2, i));
    }

    public int getUnlimitedViewWidth() {
        TextView textView = this.mSpeedNumber;
        if (textView == null || this.mSpeedUnit == null) {
            return 0;
        }
        float desiredWidth = Layout.getDesiredWidth(textView.getText(), this.mSpeedNumber.getPaint());
        float desiredWidth2 = Layout.getDesiredWidth(this.mSpeedUnit.getText(), this.mSpeedUnit.getPaint());
        return desiredWidth > desiredWidth2 ? (int) desiredWidth : (int) desiredWidth2;
    }
}
