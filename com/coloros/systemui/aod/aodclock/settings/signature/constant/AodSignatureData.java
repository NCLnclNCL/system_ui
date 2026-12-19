package com.coloros.systemui.aod.aodclock.settings.signature.constant;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AodSignatureData {
    public static final int ALIGN_TYPE_HORIZONTAL_CENTER = 4;
    public static final int ALIGN_TYPE_HORIZONTAL_LEFT = 3;
    public static final int ALIGN_TYPE_HORIZONTAL_RIGHT = 5;
    public static final int ALIGN_TYPE_VERTICAL_CENTER = 1;
    public static final int ALIGN_TYPE_VERTICAL_LEFT = 0;
    public static final int ALIGN_TYPE_VERTICAL_RIGHT = 2;
    public static final int DEF_ALIGNTYPE = 4;
    public static final int DEF_FONTSIZE_INDEX = 4;
    public static final int DEF_FONTTYPE_INDEX = 0;
    public static final int DEF_SIGNCOLOR_INDEX = 9;
    public static final int FONT_SIZE_BIG = 160;
    public static final int FONT_SIZE_DEAUL = 80;
    public static final int FONT_SIZE_EXTRA_BIG = 200;
    public static final int FONT_SIZE_MIDDLE = 120;
    public static final int FONT_SIZE_SMALL = 40;
    public static final String TAG = "AodSignatureSettingProxy";
    private static AodSignatureData sAodSignatureData;
    private int mAlignType;
    private Context mContext;
    private int mFontSizeIndex;
    private List<Integer> mFontSzie;
    private int mFontTypefaceindex;
    private boolean mHasInitAodData;
    private boolean mIsShowBattery;
    private boolean mIsShowClock;
    private boolean mIsShowDate;
    private boolean mIsShowNotification;
    private boolean mIsShowSignature;
    private int mPreviewAlignType;
    private int mPreviewFontSizeIndex;
    private int mPreviewFontTypefaceindex;
    private int mPreviewSignColorIndex;
    private String mPreviewSignatureText;
    private int mShowDateWay;
    private int mSignColorIndex;
    private List<RealmeGradientColor> mSignatureColor;
    private String mSignatureText;
    private List<String> mTypefacePath;
    public final String SIGNATURE_TEXT_DEFAULT = "Dare\nto\nLeap";
    private List<String> mBlackList = new ArrayList();
    private boolean mIsSameProcessWithSystemUI = true;
    private SignatureListener mListener = new SignatureListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData.1
        @Override // com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData.SignatureListener
        public void signatureChnage() {
            LogUtil.normal(LogUtil.TAG_AOD, AodSignatureData.TAG, "signatureChnage ,but you dont know");
        }
    };

    public interface SignatureListener {
        void signatureChnage();
    }

    public static AodSignatureData getInstance(Context context) {
        if (sAodSignatureData == null) {
            sAodSignatureData = new AodSignatureData(context);
        }
        return sAodSignatureData;
    }

    public void initAodData() {
        String[] strArrSplit;
        this.mHasInitAodData = true;
        this.mSignatureText = "Dare\nto\nLeap";
        this.mSignColorIndex = 9;
        this.mSignatureColor = new ArrayList();
        this.mSignatureColor.add(new RealmeGradientColor(-1));
        this.mSignatureColor.add(new RealmeGradientColor(-1814191));
        this.mSignatureColor.add(new RealmeGradientColor(-12721));
        this.mSignatureColor.add(new RealmeGradientColor(-11534488));
        this.mSignatureColor.add(new RealmeGradientColor(-11996161));
        this.mSignatureColor.add(new RealmeGradientColor(-13522946));
        this.mSignatureColor.add(new RealmeGradientColor(-6402049));
        this.mSignatureColor.add(new RealmeGradientColor(-12984833, -10969345, -4370433));
        this.mSignatureColor.add(new RealmeGradientColor(-28282, -39882));
        this.mSignatureColor.add(new RealmeGradientColor(-25811, -15073306));
        this.mSignatureColor.add(new RealmeGradientColor(-9022977, -52943));
        this.mSignatureColor.add(new RealmeGradientColor(-8431105, -10366721, -11665542));
        this.mSignatureColor.add(new RealmeGradientColor(-48933, -1129945));
        this.mSignatureColor.add(new RealmeGradientColor(GradientDrawable.Orientation.BOTTOM_TOP, -12517560, -53504));
        this.mSignatureColor.add(new RealmeGradientColor(GradientDrawable.Orientation.BOTTOM_TOP, -17088, -9116929));
        this.mAlignType = 4;
        this.mFontTypefaceindex = 0;
        this.mTypefacePath = new ArrayList();
        this.mTypefacePath.add(AodSignatureConstants.FONT_GILROY_BOLD_PATH);
        this.mTypefacePath.add(AodSignatureConstants.FONT_GILROY_LIGHT_PATH);
        this.mTypefacePath.add(AodSignatureConstants.FONT_GILROY_MEDIUM_PATH);
        this.mTypefacePath.add(AodSignatureConstants.FONT_GILROY_SEMIBOLD_PATH);
        this.mFontSzie = new ArrayList();
        this.mFontSizeIndex = 4;
        this.mFontSzie.add(40);
        this.mFontSzie.add(80);
        this.mFontSzie.add(120);
        this.mFontSzie.add(Integer.valueOf(FONT_SIZE_BIG));
        this.mFontSzie.add(200);
        this.mIsShowSignature = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_SETTING, 0) == 1;
        this.mIsShowDate = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_DATE_SETTING, 0) == 1;
        this.mShowDateWay = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_DATE_SELECT_SETTING, 0);
        this.mIsShowNotification = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_SETTING, 0) == 1;
        this.mIsShowClock = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_CLOCK_SETTING, 0) == 1;
        this.mIsShowBattery = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_BETTERY_SETTING, 0) == 1;
        String secureStringValue = MultiUserContentHelper.getSecureStringValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_PACKAGE_SETTING, -2);
        if (this.mIsShowClock) {
            this.mIsShowSignature = false;
        }
        this.mBlackList.clear();
        if (!TextUtils.isEmpty(secureStringValue) && secureStringValue.length() > 0 && (strArrSplit = secureStringValue.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) != null && strArrSplit.length > 0) {
            for (String str : strArrSplit) {
                this.mBlackList.add(str);
            }
        }
        this.mSignatureText = MultiUserContentHelper.getSecureStringValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT, -2);
        if (TextUtils.isEmpty(this.mSignatureText)) {
            if (MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_FIRST_LAUNCHE, 0) == 0) {
                this.mSignatureText = "Dare\nto\nLeap";
                MultiUserContentHelper.setSecureStringValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT, this.mSignatureText, -2);
                MultiUserContentHelper.setSecureIntValue(this.mContext, AodSignatureConstants.KEY_FIRST_LAUNCHE, 1);
            } else {
                this.mSignatureText = "";
            }
        }
        this.mSignColorIndex = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_COLOR_INDEX, 9);
        this.mAlignType = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_ALIGN_TYPE_INDEX, 4);
        this.mFontSizeIndex = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_FONT_SZIE_INDEX, 4);
        this.mFontTypefaceindex = MultiUserContentHelper.getSecureIntValue(this.mContext, AodSignatureConstants.KEY_AOD_REALME_TYPE_FACE_INDEX, 0);
        initPreviewData();
    }

    public void initPreviewData() {
        this.mPreviewFontSizeIndex = this.mFontSizeIndex;
        this.mPreviewSignatureText = this.mSignatureText;
        this.mPreviewAlignType = this.mAlignType;
        this.mPreviewSignColorIndex = this.mSignColorIndex;
        this.mPreviewFontTypefaceindex = this.mFontTypefaceindex;
    }

    public boolean isShowSignature() {
        return this.mIsShowSignature;
    }

    public void enableShowSignature(boolean z) {
        this.mIsShowSignature = z;
    }

    public int showDateWay() {
        return this.mShowDateWay;
    }

    public void setShowDateWay(int i) {
        this.mShowDateWay = i;
    }

    public boolean isShowDate() {
        return this.mIsShowDate;
    }

    public void enableShowDate(boolean z) {
        this.mIsShowDate = z;
    }

    public boolean isShowBattery() {
        return this.mIsShowBattery;
    }

    public void enableShowBattery(boolean z) {
        this.mIsShowBattery = z;
    }

    public boolean isShowNotification() {
        return this.mIsShowNotification;
    }

    public void enableShowNotification(boolean z) {
        this.mIsShowNotification = z;
    }

    public boolean isShowClock() {
        return this.mIsShowClock;
    }

    public void enableShowClock(boolean z) {
        this.mIsShowClock = z;
    }

    public List<String> getBlackList() {
        return this.mBlackList;
    }

    public void setBlackList(List<String> list) {
        this.mBlackList.clear();
        this.mBlackList.addAll(list);
    }

    public void settingApply(Context context) {
        if (!TextUtils.isEmpty(this.mPreviewSignatureText)) {
            MultiUserContentHelper.setSecureStringValue(context, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT, this.mPreviewSignatureText, -2);
        } else {
            MultiUserContentHelper.setSecureStringValue(context, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT, "", -2);
        }
        MultiUserContentHelper.setSecureIntValue(context, AodSignatureConstants.KEY_AOD_REALME_COLOR_INDEX, this.mPreviewSignColorIndex);
        MultiUserContentHelper.setSecureIntValue(context, AodSignatureConstants.KEY_AOD_REALME_ALIGN_TYPE_INDEX, this.mPreviewAlignType);
        MultiUserContentHelper.setSecureIntValue(context, AodSignatureConstants.KEY_AOD_REALME_FONT_SZIE_INDEX, this.mPreviewFontSizeIndex);
        MultiUserContentHelper.setSecureIntValue(context, AodSignatureConstants.KEY_AOD_REALME_TYPE_FACE_INDEX, this.mPreviewFontTypefaceindex);
        if (this.mIsSameProcessWithSystemUI) {
            return;
        }
        this.mFontSizeIndex = this.mPreviewFontSizeIndex;
        this.mAlignType = this.mPreviewAlignType;
        this.mSignColorIndex = this.mPreviewSignColorIndex;
        this.mFontTypefaceindex = this.mPreviewFontTypefaceindex;
        if (!TextUtils.isEmpty(this.mPreviewSignatureText)) {
            this.mSignatureText = this.mPreviewSignatureText;
        } else {
            this.mSignatureText = "";
        }
    }

    private AodSignatureData(Context context) {
        this.mContext = context;
    }

    public String getSignatureText() {
        if (this.mSignatureText == null) {
            this.mSignatureText = "";
        }
        return this.mSignatureText;
    }

    public String getPreviewSignatureText() {
        if (this.mPreviewSignatureText == null) {
            this.mPreviewSignatureText = "";
        }
        return this.mPreviewSignatureText;
    }

    public void setSignatureText(String str) {
        this.mSignatureText = str;
    }

    public void setPreviewSignatureText(String str) {
        this.mPreviewSignatureText = str;
    }

    public int getSignatureColorIndex() {
        return this.mSignColorIndex;
    }

    public int getPreviewSignatureColorIndex() {
        return this.mPreviewSignColorIndex;
    }

    public void setSignatureColorIndex(int i) {
        this.mSignColorIndex = i;
    }

    public void setPreviewSignatureColorIndex(int i) {
        this.mPreviewSignColorIndex = i;
    }

    public RealmeGradientColor getSignatureColorByIndex() {
        return this.mSignatureColor.get(this.mSignColorIndex);
    }

    public RealmeGradientColor getSignatureColorByIndex(int i) {
        return this.mSignatureColor.get(i);
    }

    public int getSignatureColorSize() {
        return this.mSignatureColor.size();
    }

    public int getAlignType() {
        return this.mAlignType;
    }

    public int getPreviewAlignType() {
        return this.mPreviewAlignType;
    }

    public void setAlignType(int i) {
        this.mAlignType = i;
    }

    public void setPreviewAlignType(int i) {
        this.mPreviewAlignType = i;
    }

    public Typeface loadTypeFace(Context context) {
        return Typeface.createFromAsset(context.getAssets(), "fonts/" + this.mTypefacePath.get(this.mFontTypefaceindex));
    }

    public Typeface loadTypeFace(Context context, int i) {
        if (i >= this.mTypefacePath.size()) {
            i = this.mTypefacePath.size() - 1;
        } else if (i < 0) {
            i = 0;
        }
        return Typeface.createFromAsset(context.getAssets(), "fonts/" + this.mTypefacePath.get(i));
    }

    public int getFontTypefaceIndex() {
        return this.mFontTypefaceindex;
    }

    public int getPreviewFontTypefaceIndex() {
        return this.mPreviewFontTypefaceindex;
    }

    public void setFontTypeface(int i) {
        this.mFontTypefaceindex = i;
    }

    public void setPreviewFontTypeface(int i) {
        this.mPreviewFontTypefaceindex = i;
    }

    public int getSignatureTextSize() {
        return this.mFontSzie.get(this.mFontSizeIndex).intValue();
    }

    public int getSignatureTextSize(int i) {
        if (i >= this.mFontSzie.size()) {
            i = this.mFontSzie.size() - 1;
        } else if (i < 0) {
            i = 0;
        }
        return this.mFontSzie.get(i).intValue();
    }

    public int getSignatureTextSizeIndex() {
        return this.mFontSizeIndex;
    }

    public int getPreviewSignatureTextSizeIndex() {
        return this.mPreviewFontSizeIndex;
    }

    public void setSignatureTextSizeIndex(int i) {
        this.mFontSizeIndex = i;
    }

    public void setPreviewSignatureTextSizeIndex(int i) {
        this.mPreviewFontSizeIndex = i;
    }

    public void notifyDataChange() {
        this.mListener.signatureChnage();
    }

    public void setSignatureChangeListener(SignatureListener signatureListener) {
        this.mListener = signatureListener;
    }

    public void checkInitAodData() {
        if (this.mHasInitAodData) {
            return;
        }
        this.mIsSameProcessWithSystemUI = false;
        initAodData();
    }

    public static class RealmeGradientColor {
        private int[] colors;
        private GradientDrawable.Orientation orientation;

        public RealmeGradientColor(int... iArr) {
            this.orientation = GradientDrawable.Orientation.BL_TR;
            this.colors = iArr;
        }

        public RealmeGradientColor(int i) {
            this.orientation = GradientDrawable.Orientation.BL_TR;
            this.colors = new int[]{i, i};
        }

        public RealmeGradientColor(GradientDrawable.Orientation orientation, int... iArr) {
            this.orientation = GradientDrawable.Orientation.BL_TR;
            this.orientation = orientation;
            this.colors = iArr;
        }

        public GradientDrawable.Orientation getOrientation() {
            return this.orientation;
        }

        public int[] getColors() {
            return this.colors;
        }
    }
}
