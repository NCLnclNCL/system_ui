package com.android.systemui.qs.tiles;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.settingslib.Utils;
import com.android.settingslib.net.DataUsageController;
import com.android.systemui.FontSizeUtils;
import com.android.systemui.qs.DataUsageGraph;
import java.text.DecimalFormat;

/* JADX INFO: loaded from: classes2.dex */
public class DataUsageDetailView extends LinearLayout {
    private static final double GB = 1.073741824E9d;
    private static final double KB = 1024.0d;
    private static final double MB = 1048576.0d;
    private final DecimalFormat FORMAT;

    public DataUsageDetailView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.FORMAT = new DecimalFormat("#.##");
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        FontSizeUtils.updateFontSize(this, R.id.title, com.android.systemui.R.dimen.qs_data_usage_text_size);
        FontSizeUtils.updateFontSize(this, com.android.systemui.R.id.usage_text, com.android.systemui.R.dimen.qs_data_usage_usage_text_size);
        FontSizeUtils.updateFontSize(this, com.android.systemui.R.id.usage_carrier_text, com.android.systemui.R.dimen.qs_data_usage_text_size);
        FontSizeUtils.updateFontSize(this, com.android.systemui.R.id.usage_info_top_text, com.android.systemui.R.dimen.qs_data_usage_text_size);
        FontSizeUtils.updateFontSize(this, com.android.systemui.R.id.usage_period_text, com.android.systemui.R.dimen.qs_data_usage_text_size);
        FontSizeUtils.updateFontSize(this, com.android.systemui.R.id.usage_info_bottom_text, com.android.systemui.R.dimen.qs_data_usage_text_size);
    }

    public void bind(DataUsageController.DataUsageInfo dataUsageInfo) {
        int i;
        long j;
        String string;
        String string2;
        Resources resources = this.mContext.getResources();
        ColorStateList colorAccent = null;
        if (dataUsageInfo.usageLevel < dataUsageInfo.warningLevel || dataUsageInfo.limitLevel <= 0) {
            i = com.android.systemui.R.string.quick_settings_cellular_detail_data_usage;
            j = dataUsageInfo.usageLevel;
            string = resources.getString(com.android.systemui.R.string.quick_settings_cellular_detail_data_warning, formatBytes(dataUsageInfo.warningLevel));
            string2 = null;
        } else if (dataUsageInfo.usageLevel <= dataUsageInfo.limitLevel) {
            i = com.android.systemui.R.string.quick_settings_cellular_detail_remaining_data;
            j = dataUsageInfo.limitLevel - dataUsageInfo.usageLevel;
            string = resources.getString(com.android.systemui.R.string.quick_settings_cellular_detail_data_used, formatBytes(dataUsageInfo.usageLevel));
            string2 = resources.getString(com.android.systemui.R.string.quick_settings_cellular_detail_data_limit, formatBytes(dataUsageInfo.limitLevel));
        } else {
            i = com.android.systemui.R.string.quick_settings_cellular_detail_over_limit;
            j = dataUsageInfo.usageLevel - dataUsageInfo.limitLevel;
            string = resources.getString(com.android.systemui.R.string.quick_settings_cellular_detail_data_used, formatBytes(dataUsageInfo.usageLevel));
            String string3 = resources.getString(com.android.systemui.R.string.quick_settings_cellular_detail_data_limit, formatBytes(dataUsageInfo.limitLevel));
            colorAccent = Utils.getColorError(this.mContext);
            string2 = string3;
        }
        if (colorAccent == null) {
            colorAccent = Utils.getColorAccent(this.mContext);
        }
        ((TextView) findViewById(R.id.title)).setText(i);
        TextView textView = (TextView) findViewById(com.android.systemui.R.id.usage_text);
        textView.setText(formatBytes(j));
        textView.setTextColor(colorAccent);
        DataUsageGraph dataUsageGraph = (DataUsageGraph) findViewById(com.android.systemui.R.id.usage_graph);
        dataUsageGraph.setLevels(dataUsageInfo.limitLevel, dataUsageInfo.warningLevel, dataUsageInfo.usageLevel);
        ((TextView) findViewById(com.android.systemui.R.id.usage_carrier_text)).setText(dataUsageInfo.carrier);
        ((TextView) findViewById(com.android.systemui.R.id.usage_period_text)).setText(dataUsageInfo.period);
        TextView textView2 = (TextView) findViewById(com.android.systemui.R.id.usage_info_top_text);
        textView2.setVisibility(string != null ? 0 : 8);
        textView2.setText(string);
        TextView textView3 = (TextView) findViewById(com.android.systemui.R.id.usage_info_bottom_text);
        textView3.setVisibility(string2 != null ? 0 : 8);
        textView3.setText(string2);
        boolean z = dataUsageInfo.warningLevel > 0 || dataUsageInfo.limitLevel > 0;
        dataUsageGraph.setVisibility(z ? 0 : 8);
        if (z) {
            return;
        }
        textView2.setVisibility(8);
    }

    private String formatBytes(long j) {
        double d;
        String str;
        double dAbs = Math.abs(j);
        if (dAbs > 1.048576E8d) {
            d = dAbs / GB;
            str = "GB";
        } else if (dAbs > 102400.0d) {
            d = dAbs / MB;
            str = "MB";
        } else {
            d = dAbs / KB;
            str = "KB";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(this.FORMAT.format(d * ((double) (j < 0 ? -1 : 1))));
        sb.append(" ");
        sb.append(str);
        return sb.toString();
    }
}
