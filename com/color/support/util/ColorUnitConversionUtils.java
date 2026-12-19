package com.color.support.util;

import android.content.Context;
import android.support.v4.media.session.PlaybackStateCompat;
import color.support.v7.appcompat.R;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorUnitConversionUtils {
    private static final double HUNDRED = 100.0d;
    private static final double MILLION = 1000000.0d;
    private static final String NOPOINT = "0";
    private static final String ONEPOINT = "0.0";
    private static final String SIXPOINT = "0.00000";
    private static final double SPECIAL = 1024.0d;
    private static final int SQUARE_FIVE = 5;
    private static final int SQUARE_FOUR = 4;
    private static final int SQUARE_THREE = 3;
    private static final String TAG = "ColorUnitConversionUtils";
    private static final double TEN = 10.0d;
    private static final double THOUSAND = 1000.0d;
    private static final String TWOPOINT = "0.00";
    private String mByteShort;
    private String mByteSpeed;
    private Context mContext;
    private String mGigaByteShort;
    private String mGigaByteSpeed;
    private String mKiloByteShort;
    private String mKiloByteSpeed;
    private String mMegaByteShort;
    private String mMegaByteSpeed;
    private String mMoreDownLoad;
    private String mMostDownLoad;
    private String mPetaByteShort;
    private String mPetaByteSpeed;
    private String mSpecialPoint;
    private String mTeraByteShort;
    private String mTeraByteSpeed;

    public ColorUnitConversionUtils(Context context) {
        this.mMoreDownLoad = null;
        this.mMostDownLoad = null;
        this.mSpecialPoint = "0.98";
        this.mContext = context;
        this.mMoreDownLoad = context.getResources().getString(R.string.more_time_download);
        this.mMostDownLoad = context.getResources().getString(R.string.most_time_download);
        this.mSpecialPoint = formatLocaleNumber(0.98d, TWOPOINT);
        this.mByteShort = this.mContext.getResources().getString(R.string.byteShort);
        this.mKiloByteShort = this.mContext.getResources().getString(R.string.kilobyteShort);
        this.mMegaByteShort = this.mContext.getResources().getString(R.string.megabyteShort);
        this.mGigaByteShort = this.mContext.getResources().getString(R.string.gigabyteShort);
        this.mTeraByteShort = this.mContext.getResources().getString(R.string.terabyteShort);
        this.mPetaByteShort = this.mContext.getResources().getString(R.string.petabyteShort);
        this.mByteSpeed = this.mContext.getResources().getString(R.string.byteSpeed);
        this.mKiloByteSpeed = this.mContext.getResources().getString(R.string.kiloByteSpeed);
        this.mMegaByteSpeed = this.mContext.getResources().getString(R.string.megaByteSpeed);
        this.mGigaByteSpeed = this.mContext.getResources().getString(R.string.gigaByteSpeed);
        this.mTeraByteSpeed = this.mContext.getResources().getString(R.string.teraByteSpeed);
        this.mPetaByteSpeed = this.mContext.getResources().getString(R.string.petaByteSpeed);
    }

    private boolean isChinese() {
        String country = this.mContext.getResources().getConfiguration().locale.getCountry();
        if (country != null) {
            return country.equalsIgnoreCase("CN") || country.equalsIgnoreCase("TW") || country.equalsIgnoreCase("HK");
        }
        return false;
    }

    private String formatNumber(double d, String str, boolean z) {
        DecimalFormat decimalFormat = new DecimalFormat(str, new DecimalFormatSymbols(Locale.CHINA));
        if (!z) {
            decimalFormat.setRoundingMode(RoundingMode.FLOOR);
        } else {
            decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        }
        return decimalFormat.format(d);
    }

    private String formatLocaleNumber(double d, String str) {
        return new DecimalFormat(str, new DecimalFormatSymbols(this.mContext.getResources().getConfiguration().locale)).format(d);
    }

    private String getChineseDownloadValue(long j) {
        if (0 <= j && j < 10000.0d) {
            if (j == 0) {
                j++;
            }
            return j + " ";
        }
        double d = j;
        if (10000.0d <= d && d < 100000.0d) {
            double dDoubleValue = Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue();
            int i = (int) dDoubleValue;
            if (dDoubleValue == i) {
                return i + this.mMoreDownLoad;
            }
            return dDoubleValue + this.mMoreDownLoad;
        }
        if (100000.0d <= d && d < MILLION) {
            double dDoubleValue2 = Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue();
            int i2 = (int) dDoubleValue2;
            if (dDoubleValue2 == i2) {
                return i2 + this.mMoreDownLoad;
            }
            return dDoubleValue2 + this.mMoreDownLoad;
        }
        if (MILLION <= d && d < 1.0E7d) {
            return ((int) Double.valueOf(formatNumber(d / 10000.0d, TWOPOINT, true)).doubleValue()) + this.mMoreDownLoad;
        }
        if (1.0E7d <= d && d < 1.0E8d) {
            return ((int) Double.valueOf(formatNumber(d / 10000.0d, TWOPOINT, true)).doubleValue()) + this.mMoreDownLoad;
        }
        if (d >= 1.0E8d) {
            return formatNumber(Double.valueOf(formatNumber(d / 1.0E8d, SIXPOINT, true)).doubleValue(), ONEPOINT, false) + this.mMostDownLoad;
        }
        throw new IllegalArgumentException("the value of the incoming is wrong");
    }

    private String getEnglishDownloadValue(long j) {
        if (0 <= j && j < 10000.0d) {
            if (j == 0) {
                j++;
            }
            return j + " ";
        }
        double d = j;
        if (10000.0d <= d && d < 100000.0d) {
            return ((int) (Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue() * TEN)) + this.mMoreDownLoad;
        }
        if (100000.0d <= d && d < MILLION) {
            return ((int) (Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue() * TEN)) + this.mMoreDownLoad;
        }
        if (MILLION <= d && d < 1.0E7d) {
            String number = formatNumber(d / 10000.0d, TWOPOINT, true);
            double dDoubleValue = Double.valueOf(number).doubleValue() / HUNDRED;
            int i = (int) dDoubleValue;
            if (dDoubleValue == i) {
                return i + this.mMostDownLoad;
            }
            return Double.valueOf(number) + this.mMostDownLoad;
        }
        if (1.0E7d > d || d >= 1.0E8d) {
            if (d >= 1.0E8d) {
                return ((int) (Double.valueOf(formatNumber(Double.valueOf(formatNumber(d / 1.0E8d, SIXPOINT, true)).doubleValue(), ONEPOINT, false)).doubleValue() * HUNDRED)) + this.mMostDownLoad;
            }
            throw new IllegalArgumentException("the value of the incoming is wrong");
        }
        String number2 = formatNumber(d / 10000.0d, TWOPOINT, true);
        double dDoubleValue2 = Double.valueOf(number2).doubleValue() / HUNDRED;
        int i2 = (int) dDoubleValue2;
        if (dDoubleValue2 == i2) {
            return i2 + this.mMostDownLoad;
        }
        return Double.valueOf(number2) + this.mMostDownLoad;
    }

    private String getChineseStripValue(long j) {
        if (0 <= j && j < 10000.0d) {
            return j + " ";
        }
        double d = j;
        if (10000.0d > d || d >= MILLION) {
            if (MILLION <= d && d < 1.0E8d) {
                return formatNumber(d / 10000.0d, "0", true) + this.mMoreDownLoad;
            }
            throw new IllegalArgumentException("the value of the incoming is wrong");
        }
        double dDoubleValue = Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue();
        int i = (int) dDoubleValue;
        if (dDoubleValue == i) {
            return i + this.mMoreDownLoad;
        }
        return dDoubleValue + this.mMoreDownLoad;
    }

    private String getEnglishStripValue(long j) {
        if (0 <= j && j < 10000.0d) {
            return j + " ";
        }
        double d = j;
        if (10000.0d <= d && d < MILLION) {
            return ((int) (Double.valueOf(formatNumber(d / 10000.0d, ONEPOINT, true)).doubleValue() * TEN)) + this.mMoreDownLoad;
        }
        if (MILLION <= d && d < 1.0E8d) {
            return ((int) (Double.valueOf(formatNumber(d / 10000.0d, "0", true)).doubleValue() * TEN)) + this.mMoreDownLoad;
        }
        throw new IllegalArgumentException("the value of the incoming is wrong");
    }

    public String getUnitValue(long j) {
        return getTransformUnitValue(j, SPECIAL);
    }

    public String getUnitThousandValue(long j) {
        return getTransformUnitValue(j, THOUSAND);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x035d  */
    /* JADX WARN: Code duplicated, block: B:102:0x0365  */
    /* JADX WARN: Code duplicated, block: B:104:0x0369  */
    /* JADX WARN: Code duplicated, block: B:105:0x039b  */
    /* JADX WARN: Code duplicated, block: B:107:0x03a1  */
    /* JADX WARN: Code duplicated, block: B:109:0x03ab  */
    /* JADX WARN: Code duplicated, block: B:111:0x03b5  */
    /* JADX WARN: Code duplicated, block: B:112:0x03ca  */
    /* JADX WARN: Code duplicated, block: B:113:0x03cc A[PHI: r8
  0x03cc: PHI (r8v7 double) = (r8v6 double), (r8v24 double) binds: [B:99:0x035b, B:112:0x03ca] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:115:0x03d4  */
    /* JADX WARN: Code duplicated, block: B:117:0x03df  */
    /* JADX WARN: Code duplicated, block: B:119:0x0410  */
    /* JADX WARN: Code duplicated, block: B:124:0x0432  */
    /* JADX WARN: Code duplicated, block: B:127:0x0440  */
    /* JADX WARN: Code duplicated, block: B:129:0x044a  */
    /* JADX WARN: Code duplicated, block: B:131:0x047a  */
    /* JADX WARN: Code duplicated, block: B:136:0x04a0  */
    /* JADX WARN: Code duplicated, block: B:139:0x04ae  */
    /* JADX WARN: Code duplicated, block: B:141:0x04bd  */
    /* JADX WARN: Code duplicated, block: B:143:0x04f1  */
    /* JADX WARN: Code duplicated, block: B:148:0x0511  */
    /* JADX WARN: Code duplicated, block: B:151:0x0522  */
    /* JADX WARN: Code duplicated, block: B:153:0x052a  */
    /* JADX WARN: Code duplicated, block: B:155:0x052e  */
    /* JADX WARN: Code duplicated, block: B:156:0x0560  */
    /* JADX WARN: Code duplicated, block: B:158:0x0566  */
    /* JADX WARN: Code duplicated, block: B:160:0x0570  */
    /* JADX WARN: Code duplicated, block: B:162:0x057a  */
    /* JADX WARN: Code duplicated, block: B:164:0x0592  */
    /* JADX WARN: Code duplicated, block: B:165:0x0595  */
    /* JADX WARN: Code duplicated, block: B:168:0x059e  */
    /* JADX WARN: Code duplicated, block: B:179:0x0605  */
    /* JADX WARN: Code duplicated, block: B:190:0x066c  */
    /* JADX WARN: Code duplicated, block: B:64:0x0214  */
    /* JADX WARN: Code duplicated, block: B:66:0x021e  */
    /* JADX WARN: Code duplicated, block: B:73:0x026f  */
    /* JADX WARN: Code duplicated, block: B:76:0x027b  */
    /* JADX WARN: Code duplicated, block: B:78:0x0285  */
    /* JADX WARN: Code duplicated, block: B:85:0x02db  */
    /* JADX WARN: Code duplicated, block: B:88:0x02e9  */
    /* JADX WARN: Code duplicated, block: B:90:0x02f8  */
    /* JADX WARN: Code duplicated, block: B:97:0x034c  */
    /* JADX WARN: Instruction removed from duplicated block: B:104:0x0369, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:111:0x03b5, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:155:0x052e, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:162:0x057a, please report this as an issue */
    public String getTransformUnitValue(long j, double d) throws IllegalArgumentException {
        double d2;
        double d3;
        double d4;
        double d5;
        double d6;
        double d7;
        double d8;
        if (0 <= j) {
            double d9 = j;
            if (d9 < THOUSAND) {
                String number = formatNumber(d9, "0", true);
                long jLongValue = Long.valueOf(number).longValue();
                String localeNumber = formatLocaleNumber(Double.valueOf(number).doubleValue(), "0");
                double d10 = jLongValue;
                if (THOUSAND <= d10 && d10 < SPECIAL) {
                    return getUnitValue(jLongValue);
                }
                return localeNumber + this.mByteShort;
            }
        }
        double d11 = j;
        if (THOUSAND <= d11 && d11 < 1024000.0d) {
            String number2 = formatNumber(d11 / d, "0", true);
            long jLongValue2 = Long.valueOf(number2).longValue() * ((long) d);
            String localeNumber2 = formatLocaleNumber(Double.valueOf(number2).doubleValue(), "0");
            double d12 = jLongValue2;
            if (1024000.0d <= d12 && d12 < Math.pow(SPECIAL, 2.0d) * HUNDRED) {
                return getTransformUnitValue(jLongValue2, d);
            }
            return localeNumber2 + this.mKiloByteShort;
        }
        if (1024000.0d <= d11 && d11 < Math.pow(SPECIAL, 2.0d) * HUNDRED) {
            String number3 = formatNumber(d11 / Math.pow(d, 2.0d), ONEPOINT, true);
            long jDoubleValue = (long) (Double.valueOf(number3).doubleValue() * Math.pow(d, 2.0d));
            String localeNumber3 = formatLocaleNumber(Double.valueOf(number3).doubleValue(), ONEPOINT);
            double d13 = jDoubleValue;
            if (Math.pow(SPECIAL, 2.0d) * HUNDRED <= d13 && d13 < Math.pow(SPECIAL, 2.0d) * THOUSAND) {
                return getTransformUnitValue(jDoubleValue, d);
            }
            return localeNumber3 + this.mMegaByteShort;
        }
        double d14 = SPECIAL;
        if (Math.pow(SPECIAL, 2.0d) * HUNDRED <= d11) {
            if (d11 < Math.pow(SPECIAL, 2.0d) * THOUSAND) {
                String number4 = formatNumber(d11 / Math.pow(d, 2.0d), "0", true);
                long jDoubleValue2 = (long) (Double.valueOf(number4).doubleValue() * Math.pow(d, 2.0d));
                String localeNumber4 = formatLocaleNumber(Double.valueOf(number4).doubleValue(), "0");
                double d15 = jDoubleValue2;
                if (Math.pow(SPECIAL, 2.0d) * THOUSAND <= d15 && d15 < Math.pow(SPECIAL, 3.0d)) {
                    return getTransformUnitValue(jDoubleValue2, d);
                }
                return localeNumber4 + this.mMegaByteShort;
            }
            d14 = SPECIAL;
        }
        if (Math.pow(d14, 2.0d) * THOUSAND > d11) {
            if (Math.pow(d14, 3.0d) <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * TEN) {
                    String number5 = formatNumber(d11 / Math.pow(d, 3.0d), TWOPOINT, true);
                    long jDoubleValue3 = (long) (Double.valueOf(number5).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber5 = formatLocaleNumber(Double.valueOf(number5).doubleValue(), TWOPOINT);
                    d8 = jDoubleValue3;
                    if (Math.pow(SPECIAL, 3.0d) * TEN > d8 && d8 < Math.pow(SPECIAL, 3.0d) * HUNDRED) {
                        return getTransformUnitValue(jDoubleValue3, d);
                    }
                    return localeNumber5 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * TEN <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * HUNDRED) {
                    String number6 = formatNumber(d11 / Math.pow(d, 3.0d), ONEPOINT, true);
                    long jDoubleValue4 = (long) (Double.valueOf(number6).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber6 = formatLocaleNumber(Double.valueOf(number6).doubleValue(), ONEPOINT);
                    d7 = jDoubleValue4;
                    if (Math.pow(SPECIAL, 3.0d) * HUNDRED > d7 && d7 < Math.pow(SPECIAL, 3.0d) * THOUSAND) {
                        return getTransformUnitValue(jDoubleValue4, d);
                    }
                    return localeNumber6 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * HUNDRED <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * THOUSAND) {
                    String number7 = formatNumber(d11 / Math.pow(d, 3.0d), "0", true);
                    long jDoubleValue5 = (long) (Double.valueOf(number7).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber7 = formatLocaleNumber(Double.valueOf(number7).doubleValue(), "0");
                    d6 = jDoubleValue5;
                    if (Math.pow(SPECIAL, 3.0d) * THOUSAND > d6 && d6 < Math.pow(SPECIAL, 4.0d)) {
                        return getTransformUnitValue(jDoubleValue5, d);
                    }
                    return localeNumber7 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * THOUSAND > d11) {
                if (Math.pow(d14, 4.0d) <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * TEN) {
                        String number8 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                        long jDoubleValue6 = (long) (Double.valueOf(number8).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber8 = formatLocaleNumber(Double.valueOf(number8).doubleValue(), TWOPOINT);
                        d5 = jDoubleValue6;
                        if (Math.pow(SPECIAL, 4.0d) * TEN > d5 && d5 < Math.pow(SPECIAL, 4.0d) * HUNDRED) {
                            return getTransformUnitValue(jDoubleValue6, d);
                        }
                        return localeNumber8 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * TEN <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * HUNDRED) {
                        String number9 = formatNumber(d11 / Math.pow(d, 4.0d), ONEPOINT, true);
                        long jDoubleValue7 = (long) (Double.valueOf(number9).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber9 = formatLocaleNumber(Double.valueOf(number9).doubleValue(), ONEPOINT);
                        d4 = jDoubleValue7;
                        if (Math.pow(SPECIAL, 4.0d) * HUNDRED > d4 && d4 < Math.pow(SPECIAL, 4.0d) * THOUSAND) {
                            return getTransformUnitValue(jDoubleValue7, d);
                        }
                        return localeNumber9 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * HUNDRED <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * THOUSAND) {
                        String number10 = formatNumber(d11 / Math.pow(d, 4.0d), "0", true);
                        long jDoubleValue8 = (long) (Double.valueOf(number10).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber10 = formatLocaleNumber(Double.valueOf(number10).doubleValue(), "0");
                        d3 = jDoubleValue8;
                        if (Math.pow(SPECIAL, 4.0d) * THOUSAND > d3 && d3 < Math.pow(SPECIAL, 5.0d)) {
                            return getTransformUnitValue(jDoubleValue8, d);
                        }
                        return localeNumber10 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * THOUSAND <= d11) {
                    d2 = d14;
                } else if (d11 < Math.pow(d14, 5.0d)) {
                    d2 = SPECIAL;
                } else {
                    if (d == THOUSAND) {
                        String number11 = formatNumber(d11 / Math.pow(d, 5.0d), TWOPOINT, true);
                        Double.valueOf(number11).doubleValue();
                        Math.pow(d, 5.0d);
                        return formatLocaleNumber(Double.valueOf(number11).doubleValue(), TWOPOINT) + this.mPetaByteShort;
                    }
                    if (d == SPECIAL) {
                        if (d11 > Math.pow(SPECIAL, 4.0d) * 1023.0d) {
                            return getUnitValue((long) Math.pow(SPECIAL, 5.0d));
                        }
                        return this.mSpecialPoint + this.mPetaByteShort;
                    }
                }
                if (Math.pow(d2, 5.0d) > d11 && d11 < Math.pow(d2, 5.0d) * TEN) {
                    String number12 = formatNumber(d11 / Math.pow(d2, 5.0d), TWOPOINT, true);
                    long jDoubleValue9 = (long) (Double.valueOf(number12).doubleValue() * Math.pow(d2, 5.0d));
                    String localeNumber11 = formatLocaleNumber(Double.valueOf(number12).doubleValue(), TWOPOINT);
                    double d16 = jDoubleValue9;
                    if (Math.pow(d2, 5.0d) * TEN <= d16 && d16 < Math.pow(d2, 5.0d) * HUNDRED) {
                        return getUnitValue(jDoubleValue9);
                    }
                    return localeNumber11 + this.mPetaByteShort;
                }
                if (Math.pow(d2, 5.0d) * TEN <= d11 || d11 >= Math.pow(d2, 5.0d) * HUNDRED) {
                    if (Math.pow(d2, 5.0d) * HUNDRED > d11 && d11 < Math.pow(d2, 5.0d) * THOUSAND) {
                        return formatLocaleNumber(d11 / Math.pow(d2, 5.0d), "0") + this.mPetaByteShort;
                    }
                    throw new IllegalArgumentException("the value of the incoming is wrong");
                }
                String number13 = formatNumber(d11 / Math.pow(d2, 5.0d), ONEPOINT, true);
                long jDoubleValue10 = (long) (Double.valueOf(number13).doubleValue() * Math.pow(d2, 5.0d));
                String localeNumber12 = formatLocaleNumber(Double.valueOf(number13).doubleValue(), ONEPOINT);
                double d17 = jDoubleValue10;
                if (Math.pow(d2, 5.0d) * HUNDRED <= d17 && d17 < Math.pow(d2, 5.0d) * THOUSAND) {
                    return getUnitValue(jDoubleValue10);
                }
                return localeNumber12 + this.mPetaByteShort;
            }
            if (d11 < Math.pow(d14, 4.0d)) {
                d14 = SPECIAL;
                if (Math.pow(d14, 4.0d) <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * TEN) {
                        String number14 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                        long jDoubleValue11 = (long) (Double.valueOf(number14).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber13 = formatLocaleNumber(Double.valueOf(number14).doubleValue(), TWOPOINT);
                        d5 = jDoubleValue11;
                        if (Math.pow(SPECIAL, 4.0d) * TEN > d5) {
                        }
                        return localeNumber13 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * TEN <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * HUNDRED) {
                        String number15 = formatNumber(d11 / Math.pow(d, 4.0d), ONEPOINT, true);
                        long jDoubleValue12 = (long) (Double.valueOf(number15).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber14 = formatLocaleNumber(Double.valueOf(number15).doubleValue(), ONEPOINT);
                        d4 = jDoubleValue12;
                        if (Math.pow(SPECIAL, 4.0d) * HUNDRED > d4) {
                        }
                        return localeNumber14 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * HUNDRED <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * THOUSAND) {
                        String number16 = formatNumber(d11 / Math.pow(d, 4.0d), "0", true);
                        long jDoubleValue13 = (long) (Double.valueOf(number16).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber15 = formatLocaleNumber(Double.valueOf(number16).doubleValue(), "0");
                        d3 = jDoubleValue13;
                        if (Math.pow(SPECIAL, 4.0d) * THOUSAND > d3) {
                        }
                        return localeNumber15 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * THOUSAND <= d11) {
                    d2 = d14;
                } else if (d11 < Math.pow(d14, 5.0d)) {
                    d2 = SPECIAL;
                } else {
                    if (d == THOUSAND) {
                        String number17 = formatNumber(d11 / Math.pow(d, 5.0d), TWOPOINT, true);
                        Double.valueOf(number17).doubleValue();
                        Math.pow(d, 5.0d);
                        return formatLocaleNumber(Double.valueOf(number17).doubleValue(), TWOPOINT) + this.mPetaByteShort;
                    }
                    if (d == SPECIAL) {
                        if (d11 > Math.pow(SPECIAL, 4.0d) * 1023.0d) {
                            return getUnitValue((long) Math.pow(SPECIAL, 5.0d));
                        }
                        return this.mSpecialPoint + this.mPetaByteShort;
                    }
                }
                if (Math.pow(d2, 5.0d) > d11) {
                }
                if (Math.pow(d2, 5.0d) * TEN <= d11) {
                }
                if (Math.pow(d2, 5.0d) * HUNDRED > d11) {
                }
                throw new IllegalArgumentException("the value of the incoming is wrong");
            }
            if (d == THOUSAND) {
                String number18 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                Double.valueOf(number18).doubleValue();
                Math.pow(d, 4.0d);
                return formatLocaleNumber(Double.valueOf(number18).doubleValue(), TWOPOINT) + this.mTeraByteShort;
            }
            if (d == SPECIAL) {
                if (d11 > Math.pow(SPECIAL, 3.0d) * 1023.0d) {
                    return getUnitValue((long) Math.pow(SPECIAL, 4.0d));
                }
                return this.mSpecialPoint + this.mTeraByteShort;
            }
        } else if (d11 >= Math.pow(d14, 3.0d)) {
            d14 = SPECIAL;
            if (Math.pow(d14, 3.0d) <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * TEN) {
                    String number19 = formatNumber(d11 / Math.pow(d, 3.0d), TWOPOINT, true);
                    long jDoubleValue14 = (long) (Double.valueOf(number19).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber16 = formatLocaleNumber(Double.valueOf(number19).doubleValue(), TWOPOINT);
                    d8 = jDoubleValue14;
                    if (Math.pow(SPECIAL, 3.0d) * TEN > d8) {
                    }
                    return localeNumber16 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * TEN <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * HUNDRED) {
                    String number20 = formatNumber(d11 / Math.pow(d, 3.0d), ONEPOINT, true);
                    long jDoubleValue15 = (long) (Double.valueOf(number20).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber17 = formatLocaleNumber(Double.valueOf(number20).doubleValue(), ONEPOINT);
                    d7 = jDoubleValue15;
                    if (Math.pow(SPECIAL, 3.0d) * HUNDRED > d7) {
                    }
                    return localeNumber17 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * HUNDRED <= d11) {
                if (d11 < Math.pow(d14, 3.0d) * THOUSAND) {
                    String number21 = formatNumber(d11 / Math.pow(d, 3.0d), "0", true);
                    long jDoubleValue16 = (long) (Double.valueOf(number21).doubleValue() * Math.pow(d, 3.0d));
                    String localeNumber18 = formatLocaleNumber(Double.valueOf(number21).doubleValue(), "0");
                    d6 = jDoubleValue16;
                    if (Math.pow(SPECIAL, 3.0d) * THOUSAND > d6) {
                    }
                    return localeNumber18 + this.mGigaByteShort;
                }
                d14 = SPECIAL;
            }
            if (Math.pow(d14, 3.0d) * THOUSAND > d11) {
                if (Math.pow(d14, 4.0d) <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * TEN) {
                        String number110 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                        long jDoubleValue17 = (long) (Double.valueOf(number110).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber19 = formatLocaleNumber(Double.valueOf(number110).doubleValue(), TWOPOINT);
                        d5 = jDoubleValue17;
                        if (Math.pow(SPECIAL, 4.0d) * TEN > d5) {
                        }
                        return localeNumber19 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * TEN <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * HUNDRED) {
                        String number111 = formatNumber(d11 / Math.pow(d, 4.0d), ONEPOINT, true);
                        long jDoubleValue18 = (long) (Double.valueOf(number111).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber110 = formatLocaleNumber(Double.valueOf(number111).doubleValue(), ONEPOINT);
                        d4 = jDoubleValue18;
                        if (Math.pow(SPECIAL, 4.0d) * HUNDRED > d4) {
                        }
                        return localeNumber110 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * HUNDRED <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * THOUSAND) {
                        String number112 = formatNumber(d11 / Math.pow(d, 4.0d), "0", true);
                        long jDoubleValue19 = (long) (Double.valueOf(number112).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber111 = formatLocaleNumber(Double.valueOf(number112).doubleValue(), "0");
                        d3 = jDoubleValue19;
                        if (Math.pow(SPECIAL, 4.0d) * THOUSAND > d3) {
                        }
                        return localeNumber111 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * THOUSAND <= d11) {
                    d2 = d14;
                } else if (d11 < Math.pow(d14, 5.0d)) {
                    d2 = SPECIAL;
                } else {
                    if (d == THOUSAND) {
                        String number113 = formatNumber(d11 / Math.pow(d, 5.0d), TWOPOINT, true);
                        Double.valueOf(number113).doubleValue();
                        Math.pow(d, 5.0d);
                        return formatLocaleNumber(Double.valueOf(number113).doubleValue(), TWOPOINT) + this.mPetaByteShort;
                    }
                    if (d == SPECIAL) {
                        if (d11 > Math.pow(SPECIAL, 4.0d) * 1023.0d) {
                            return getUnitValue((long) Math.pow(SPECIAL, 5.0d));
                        }
                        return this.mSpecialPoint + this.mPetaByteShort;
                    }
                }
                if (Math.pow(d2, 5.0d) > d11) {
                }
                if (Math.pow(d2, 5.0d) * TEN <= d11) {
                }
                if (Math.pow(d2, 5.0d) * HUNDRED > d11) {
                }
                throw new IllegalArgumentException("the value of the incoming is wrong");
            }
            if (d11 < Math.pow(d14, 4.0d)) {
                d14 = SPECIAL;
                if (Math.pow(d14, 4.0d) <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * TEN) {
                        String number114 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                        long jDoubleValue110 = (long) (Double.valueOf(number114).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber112 = formatLocaleNumber(Double.valueOf(number114).doubleValue(), TWOPOINT);
                        d5 = jDoubleValue110;
                        if (Math.pow(SPECIAL, 4.0d) * TEN > d5) {
                        }
                        return localeNumber112 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * TEN <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * HUNDRED) {
                        String number115 = formatNumber(d11 / Math.pow(d, 4.0d), ONEPOINT, true);
                        long jDoubleValue111 = (long) (Double.valueOf(number115).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber113 = formatLocaleNumber(Double.valueOf(number115).doubleValue(), ONEPOINT);
                        d4 = jDoubleValue111;
                        if (Math.pow(SPECIAL, 4.0d) * HUNDRED > d4) {
                        }
                        return localeNumber113 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * HUNDRED <= d11) {
                    if (d11 < Math.pow(d14, 4.0d) * THOUSAND) {
                        String number116 = formatNumber(d11 / Math.pow(d, 4.0d), "0", true);
                        long jDoubleValue112 = (long) (Double.valueOf(number116).doubleValue() * Math.pow(d, 4.0d));
                        String localeNumber114 = formatLocaleNumber(Double.valueOf(number116).doubleValue(), "0");
                        d3 = jDoubleValue112;
                        if (Math.pow(SPECIAL, 4.0d) * THOUSAND > d3) {
                        }
                        return localeNumber114 + this.mTeraByteShort;
                    }
                    d14 = SPECIAL;
                }
                if (Math.pow(d14, 4.0d) * THOUSAND <= d11) {
                    d2 = d14;
                } else if (d11 < Math.pow(d14, 5.0d)) {
                    d2 = SPECIAL;
                } else {
                    if (d == THOUSAND) {
                        String number117 = formatNumber(d11 / Math.pow(d, 5.0d), TWOPOINT, true);
                        Double.valueOf(number117).doubleValue();
                        Math.pow(d, 5.0d);
                        return formatLocaleNumber(Double.valueOf(number117).doubleValue(), TWOPOINT) + this.mPetaByteShort;
                    }
                    if (d == SPECIAL) {
                        if (d11 > Math.pow(SPECIAL, 4.0d) * 1023.0d) {
                            return getUnitValue((long) Math.pow(SPECIAL, 5.0d));
                        }
                        return this.mSpecialPoint + this.mPetaByteShort;
                    }
                }
                if (Math.pow(d2, 5.0d) > d11) {
                }
                if (Math.pow(d2, 5.0d) * TEN <= d11) {
                }
                if (Math.pow(d2, 5.0d) * HUNDRED > d11) {
                }
                throw new IllegalArgumentException("the value of the incoming is wrong");
            }
            if (d == THOUSAND) {
                String number118 = formatNumber(d11 / Math.pow(d, 4.0d), TWOPOINT, true);
                Double.valueOf(number118).doubleValue();
                Math.pow(d, 4.0d);
                return formatLocaleNumber(Double.valueOf(number118).doubleValue(), TWOPOINT) + this.mTeraByteShort;
            }
            if (d == SPECIAL) {
                if (d11 > Math.pow(SPECIAL, 3.0d) * 1023.0d) {
                    return getUnitValue((long) Math.pow(SPECIAL, 4.0d));
                }
                return this.mSpecialPoint + this.mTeraByteShort;
            }
        } else {
            if (d == THOUSAND) {
                String number22 = formatNumber(d11 / Math.pow(d, 3.0d), TWOPOINT, true);
                Double.valueOf(number22).doubleValue();
                Math.pow(d, 3.0d);
                return formatLocaleNumber(Double.valueOf(number22).doubleValue(), TWOPOINT) + this.mGigaByteShort;
            }
            if (d == SPECIAL) {
                if (d11 > Math.pow(SPECIAL, 2.0d) * 1023.0d) {
                    return getUnitValue((long) Math.pow(SPECIAL, 3.0d));
                }
                return this.mSpecialPoint + this.mGigaByteShort;
            }
        }
        return null;
    }

    public String getSpeedValue(long j) throws IllegalArgumentException {
        if (0 <= j) {
            double d = j;
            if (d < THOUSAND) {
                String number = formatNumber(d, "0", true);
                long jLongValue = Long.valueOf(number).longValue();
                String localeNumber = formatLocaleNumber(Double.valueOf(number).doubleValue(), "0");
                double d2 = jLongValue;
                if (THOUSAND <= d2 && d2 < SPECIAL) {
                    return getUnitValue(jLongValue);
                }
                return localeNumber + this.mByteSpeed;
            }
        }
        double d3 = j;
        if (THOUSAND <= d3 && d3 < 1024000.0d) {
            String number2 = formatNumber(d3 / SPECIAL, "0", true);
            long jLongValue2 = Long.valueOf(number2).longValue() * PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID;
            String localeNumber2 = formatLocaleNumber(Double.valueOf(number2).doubleValue(), "0");
            double d4 = jLongValue2;
            if (1024000.0d <= d4 && d4 < Math.pow(SPECIAL, 2.0d) * HUNDRED) {
                return getUnitValue(jLongValue2);
            }
            return localeNumber2 + this.mKiloByteSpeed;
        }
        if (1024000.0d <= d3 && d3 < Math.pow(SPECIAL, 2.0d) * HUNDRED) {
            String number3 = formatNumber(d3 / Math.pow(SPECIAL, 2.0d), ONEPOINT, true);
            long jDoubleValue = (long) (Double.valueOf(number3).doubleValue() * Math.pow(SPECIAL, 2.0d));
            String localeNumber3 = formatLocaleNumber(Double.valueOf(number3).doubleValue(), ONEPOINT);
            double d5 = jDoubleValue;
            if (Math.pow(SPECIAL, 2.0d) * HUNDRED <= d5 && d5 < Math.pow(SPECIAL, 2.0d) * THOUSAND) {
                return getUnitValue(jDoubleValue);
            }
            return localeNumber3 + this.mMegaByteSpeed;
        }
        if (Math.pow(SPECIAL, 2.0d) * HUNDRED <= d3 && d3 < Math.pow(SPECIAL, 2.0d) * THOUSAND) {
            String number4 = formatNumber(d3 / Math.pow(SPECIAL, 2.0d), "0", true);
            long jDoubleValue2 = (long) (Double.valueOf(number4).doubleValue() * Math.pow(SPECIAL, 2.0d));
            String localeNumber4 = formatLocaleNumber(Double.valueOf(number4).doubleValue(), "0");
            double d6 = jDoubleValue2;
            if (Math.pow(SPECIAL, 2.0d) * THOUSAND <= d6 && d6 < Math.pow(SPECIAL, 3.0d)) {
                return getUnitValue(jDoubleValue2);
            }
            return localeNumber4 + this.mMegaByteSpeed;
        }
        if (Math.pow(SPECIAL, 2.0d) * THOUSAND <= d3 && d3 < Math.pow(SPECIAL, 3.0d)) {
            if (d3 > Math.pow(SPECIAL, 2.0d) * 1023.0d) {
                return getUnitValue((long) Math.pow(SPECIAL, 3.0d));
            }
            return this.mSpecialPoint + this.mGigaByteSpeed;
        }
        if (Math.pow(SPECIAL, 3.0d) <= d3 && d3 < Math.pow(SPECIAL, 3.0d) * TEN) {
            String number5 = formatNumber(d3 / Math.pow(SPECIAL, 3.0d), TWOPOINT, true);
            long jDoubleValue3 = (long) (Double.valueOf(number5).doubleValue() * Math.pow(SPECIAL, 3.0d));
            String localeNumber5 = formatLocaleNumber(Double.valueOf(number5).doubleValue(), TWOPOINT);
            double d7 = jDoubleValue3;
            if (Math.pow(SPECIAL, 3.0d) * TEN <= d7 && d7 < Math.pow(SPECIAL, 3.0d) * HUNDRED) {
                return getUnitValue(jDoubleValue3);
            }
            return localeNumber5 + this.mGigaByteSpeed;
        }
        if (Math.pow(SPECIAL, 3.0d) * TEN <= d3 && d3 < Math.pow(SPECIAL, 3.0d) * HUNDRED) {
            String number6 = formatNumber(d3 / Math.pow(SPECIAL, 3.0d), ONEPOINT, true);
            long jDoubleValue4 = (long) (Double.valueOf(number6).doubleValue() * Math.pow(SPECIAL, 3.0d));
            String localeNumber6 = formatLocaleNumber(Double.valueOf(number6).doubleValue(), ONEPOINT);
            double d8 = jDoubleValue4;
            if (Math.pow(SPECIAL, 3.0d) * HUNDRED <= d8 && d8 < Math.pow(SPECIAL, 3.0d) * THOUSAND) {
                return getUnitValue(jDoubleValue4);
            }
            return localeNumber6 + this.mGigaByteSpeed;
        }
        if (Math.pow(SPECIAL, 3.0d) * HUNDRED <= d3 && d3 < Math.pow(SPECIAL, 3.0d) * THOUSAND) {
            String number7 = formatNumber(d3 / Math.pow(SPECIAL, 3.0d), "0", true);
            long jDoubleValue5 = (long) (Double.valueOf(number7).doubleValue() * Math.pow(SPECIAL, 3.0d));
            String localeNumber7 = formatLocaleNumber(Double.valueOf(number7).doubleValue(), "0");
            double d9 = jDoubleValue5;
            if (Math.pow(SPECIAL, 3.0d) * THOUSAND <= d9 && d9 < Math.pow(SPECIAL, 4.0d)) {
                return getUnitValue(jDoubleValue5);
            }
            return localeNumber7 + this.mGigaByteSpeed;
        }
        if (Math.pow(SPECIAL, 3.0d) * THOUSAND <= d3 && d3 < Math.pow(SPECIAL, 4.0d)) {
            if (d3 > Math.pow(SPECIAL, 3.0d) * 1023.0d) {
                return getUnitValue((long) Math.pow(SPECIAL, 4.0d));
            }
            return this.mSpecialPoint + this.mTeraByteSpeed;
        }
        if (Math.pow(SPECIAL, 4.0d) <= d3 && d3 < Math.pow(SPECIAL, 4.0d) * TEN) {
            String number8 = formatNumber(d3 / Math.pow(SPECIAL, 4.0d), TWOPOINT, true);
            long jDoubleValue6 = (long) (Double.valueOf(number8).doubleValue() * Math.pow(SPECIAL, 4.0d));
            String localeNumber8 = formatLocaleNumber(Double.valueOf(number8).doubleValue(), TWOPOINT);
            double d10 = jDoubleValue6;
            if (Math.pow(SPECIAL, 4.0d) * TEN <= d10 && d10 < Math.pow(SPECIAL, 4.0d) * HUNDRED) {
                return getUnitValue(jDoubleValue6);
            }
            return localeNumber8 + this.mTeraByteSpeed;
        }
        if (Math.pow(SPECIAL, 4.0d) * TEN <= d3 && d3 < Math.pow(SPECIAL, 4.0d) * HUNDRED) {
            String number9 = formatNumber(d3 / Math.pow(SPECIAL, 4.0d), ONEPOINT, true);
            long jDoubleValue7 = (long) (Double.valueOf(number9).doubleValue() * Math.pow(SPECIAL, 4.0d));
            String localeNumber9 = formatLocaleNumber(Double.valueOf(number9).doubleValue(), ONEPOINT);
            double d11 = jDoubleValue7;
            if (Math.pow(SPECIAL, 4.0d) * HUNDRED <= d11 && d11 < Math.pow(SPECIAL, 4.0d) * THOUSAND) {
                return getUnitValue(jDoubleValue7);
            }
            return localeNumber9 + this.mTeraByteSpeed;
        }
        if (Math.pow(SPECIAL, 4.0d) * HUNDRED <= d3 && d3 < Math.pow(SPECIAL, 4.0d) * THOUSAND) {
            String number10 = formatNumber(d3 / Math.pow(SPECIAL, 4.0d), "0", true);
            long jDoubleValue8 = (long) (Double.valueOf(number10).doubleValue() * Math.pow(SPECIAL, 4.0d));
            double d12 = jDoubleValue8;
            if (Math.pow(SPECIAL, 4.0d) * THOUSAND <= d12 && d12 < Math.pow(SPECIAL, 5.0d)) {
                return getUnitValue(jDoubleValue8);
            }
            return number10 + this.mTeraByteSpeed;
        }
        if (Math.pow(SPECIAL, 4.0d) * THOUSAND <= d3 && d3 < Math.pow(SPECIAL, 5.0d)) {
            if (d3 > Math.pow(SPECIAL, 4.0d) * 1023.0d) {
                return getUnitValue((long) Math.pow(SPECIAL, 5.0d));
            }
            return this.mSpecialPoint + this.mPetaByteSpeed;
        }
        if (Math.pow(SPECIAL, 5.0d) <= d3 && d3 < Math.pow(SPECIAL, 5.0d) * TEN) {
            String number11 = formatNumber(d3 / Math.pow(SPECIAL, 5.0d), TWOPOINT, true);
            long jDoubleValue9 = (long) (Double.valueOf(number11).doubleValue() * Math.pow(SPECIAL, 5.0d));
            String localeNumber10 = formatLocaleNumber(Double.valueOf(number11).doubleValue(), TWOPOINT);
            double d13 = jDoubleValue9;
            if (Math.pow(SPECIAL, 5.0d) * TEN <= d13 && d13 < Math.pow(SPECIAL, 5.0d) * HUNDRED) {
                return getUnitValue(jDoubleValue9);
            }
            return localeNumber10 + this.mPetaByteSpeed;
        }
        if (Math.pow(SPECIAL, 5.0d) * TEN > d3 || d3 >= Math.pow(SPECIAL, 5.0d) * HUNDRED) {
            if (Math.pow(SPECIAL, 5.0d) * HUNDRED <= d3 && d3 < Math.pow(SPECIAL, 5.0d) * THOUSAND) {
                return formatLocaleNumber(d3 / Math.pow(SPECIAL, 5.0d), "0") + this.mPetaByteSpeed;
            }
            throw new IllegalArgumentException("the value of the incoming is wrong");
        }
        String number12 = formatNumber(d3 / Math.pow(SPECIAL, 5.0d), ONEPOINT, true);
        long jDoubleValue10 = (long) (Double.valueOf(number12).doubleValue() * Math.pow(SPECIAL, 5.0d));
        String localeNumber11 = formatLocaleNumber(Double.valueOf(number12).doubleValue(), ONEPOINT);
        double d14 = jDoubleValue10;
        if (Math.pow(SPECIAL, 5.0d) * HUNDRED <= d14 && d14 < Math.pow(SPECIAL, 5.0d) * THOUSAND) {
            return getUnitValue(jDoubleValue10);
        }
        return localeNumber11 + this.mPetaByteSpeed;
    }

    public String getDownLoadValue(long j) throws IllegalArgumentException {
        if (isChinese()) {
            return getChineseDownloadValue(j);
        }
        return getEnglishDownloadValue(j);
    }

    public String getStripValue(long j) throws IllegalArgumentException {
        if (isChinese()) {
            return getChineseStripValue(j);
        }
        return getEnglishStripValue(j);
    }

    public String getDownLoadValue(long j, Locale locale) throws IllegalArgumentException {
        String country = locale != null ? locale.getCountry() : null;
        if (country != null && (country.equalsIgnoreCase("CN") || country.equalsIgnoreCase("TW") || country.equalsIgnoreCase("HK"))) {
            return getChineseDownloadValue(j);
        }
        if (country != null) {
            return getEnglishDownloadValue(j);
        }
        return null;
    }

    public String getStripValue(long j, Locale locale) throws IllegalArgumentException {
        String country = locale != null ? locale.getCountry() : null;
        if (country != null && (country.equalsIgnoreCase("CN") || country.equalsIgnoreCase("TW") || country.equalsIgnoreCase("HK"))) {
            return getChineseStripValue(j);
        }
        if (country != null) {
            return getEnglishStripValue(j);
        }
        return null;
    }
}
