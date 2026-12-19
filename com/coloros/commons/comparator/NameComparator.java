package com.coloros.commons.comparator;

import android.util.Log;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/* JADX INFO: loaded from: classes2.dex */
public class NameComparator implements Comparator<IOrderInfo> {
    public static final NameComparator COMPARATOR = new NameComparator();
    public static final NameComparator COMPLEX_COMPARATOR = new NameComparator(true);
    private static final String TAG = "SettingsComparator";
    private static final int TYPE_CHINESE = 3;
    private static final int TYPE_LETTER = 2;
    private static final int TYPE_NUMBER = 1;
    private static final int TYPE_OTHER = 4;
    private final char[] mDuoyin = {38271, 24120};
    private final Collator collator = Collator.getInstance(Locale.CHINA);
    private final boolean mComplex = false;

    public interface IOrderInfo {
        String getOrderInfo();
    }

    private int getType(IOrderInfo iOrderInfo) {
        return iOrderInfo != null ? 1 : 2;
    }

    private boolean isLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private boolean isNum(char c) {
        return c >= '0' && c <= '9';
    }

    private NameComparator() {
    }

    private NameComparator(boolean z) {
    }

    @Override // java.util.Comparator
    public int compare(IOrderInfo iOrderInfo, IOrderInfo iOrderInfo2) {
        int type = getType(iOrderInfo);
        int type2 = getType(iOrderInfo2);
        if (type != type2) {
            return type - type2;
        }
        if (this.mComplex) {
            return complexCompare(iOrderInfo, iOrderInfo2);
        }
        return compare1(iOrderInfo, iOrderInfo2);
    }

    public int compare1(IOrderInfo iOrderInfo, IOrderInfo iOrderInfo2) {
        String orderInfo = iOrderInfo.getOrderInfo();
        String orderInfo2 = iOrderInfo2.getOrderInfo();
        if (orderInfo.length() != 0) {
            char cCharAt = orderInfo.charAt(0);
            if (orderInfo2.length() != 0) {
                char cCharAt2 = orderInfo2.charAt(0);
                int letterType = getLetterType(cCharAt);
                int letterType2 = getLetterType(cCharAt2);
                if (letterType != letterType2) {
                    return letterType - letterType2;
                }
                if (letterType == letterType2 && letterType == 2) {
                    char lowerCase = Character.toLowerCase(cCharAt);
                    char lowerCase2 = Character.toLowerCase(cCharAt2);
                    if (lowerCase != lowerCase2 || cCharAt == cCharAt2) {
                        return lowerCase == lowerCase2 ? compare2(orderInfo, orderInfo2) : lowerCase - lowerCase2;
                    }
                    return cCharAt2 - cCharAt;
                }
                return compare2(orderInfo, orderInfo2);
            }
            Log.d(TAG, "baseNameWithExt2.length==0");
            return 1;
        }
        Log.d(TAG, "baseNameWithExt1.length==0");
        return -1;
    }

    private int getLetterType(char c) {
        if (c >= 19968 && c <= 40869) {
            return 3;
        }
        if (isNum(c)) {
            return 1;
        }
        return isLetter(c) ? 2 : 4;
    }

    private int compare2(String str, String str2) {
        char[] charArray = str.toCharArray();
        char[] charArray2 = str2.toCharArray();
        int length = charArray.length;
        int length2 = charArray2.length;
        int iMin = Math.min(length, length2);
        for (int i = 0; i < iMin; i++) {
            char c = charArray[i];
            char c2 = charArray2[i];
            int letterType = getLetterType(c);
            int letterType2 = getLetterType(c2);
            if (letterType != letterType2) {
                return letterType - letterType2;
            }
            if (letterType == 3) {
                if (c != c2) {
                    return this.collator.compare(str, str2);
                }
            } else if (letterType == 1) {
                int number = getNumber(str.substring(i));
                int number2 = getNumber(str2.substring(i));
                if (number != number2) {
                    if (number == -1) {
                        return 1;
                    }
                    if (number2 == -1) {
                        return -1;
                    }
                    return number - number2;
                }
            } else if (letterType == 2) {
                char lowerCase = Character.toLowerCase(c);
                char lowerCase2 = Character.toLowerCase(c2);
                if (lowerCase == lowerCase2 && c != c2) {
                    return c2 - c;
                }
                if (lowerCase != lowerCase2) {
                    return lowerCase - lowerCase2;
                }
            } else if (c != c2) {
                return c - c2;
            }
        }
        return length - length2;
    }

    private int getNumber(String str) {
        int i = 0;
        for (int i2 = 0; i2 < str.length() && str.charAt(i2) >= '0' && str.charAt(i2) <= '9'; i2++) {
            i++;
        }
        if (i > 8) {
            return -3;
        }
        if (i > 0) {
            return Integer.parseInt(str.substring(0, i));
        }
        return Integer.MAX_VALUE;
    }

    public int complexCompare(IOrderInfo iOrderInfo, IOrderInfo iOrderInfo2) {
        String orderInfo = iOrderInfo.getOrderInfo();
        String orderInfo2 = iOrderInfo2.getOrderInfo();
        char cCharAt = orderInfo.charAt(0);
        char[] cArr = this.mDuoyin;
        if (cCharAt == cArr[0]) {
            orderInfo = orderInfo.replace(cArr[0], cArr[1]);
        }
        char cCharAt2 = orderInfo2.charAt(0);
        char[] cArr2 = this.mDuoyin;
        if (cCharAt2 == cArr2[0]) {
            orderInfo2 = orderInfo2.replace(cArr2[0], cArr2[1]);
        }
        if (orderInfo != null && orderInfo.length() != 0) {
            char cCharAt3 = orderInfo.charAt(0);
            if (orderInfo2 != null && orderInfo2.length() != 0) {
                char cCharAt4 = orderInfo2.charAt(0);
                int letterType = getLetterType(cCharAt3);
                int letterType2 = getLetterType(cCharAt4);
                if (letterType == 3) {
                    Log.i(TAG, "type1 == TYPE_CHINESE c1=" + cCharAt3);
                    cCharAt3 = getFirstSpell(cCharAt3);
                    Log.i(TAG, "FirstSpell c1=" + cCharAt3);
                }
                if (letterType2 == 3) {
                    Log.i(TAG, "type2 == TYPE_CHINESE c2=" + cCharAt4);
                    cCharAt4 = getFirstSpell(cCharAt4);
                    Log.i(TAG, "FirstSpell c2=" + cCharAt4);
                }
                if (letterType == 3 && letterType2 == 3) {
                    this.collator.compare(orderInfo, orderInfo2);
                } else {
                    if (letterType == 2 && letterType2 == 3) {
                        char lowerCase = Character.toLowerCase(cCharAt3);
                        char lowerCase2 = Character.toLowerCase(cCharAt4);
                        if (lowerCase2 == lowerCase) {
                            return -1;
                        }
                        return lowerCase - lowerCase2;
                    }
                    if (letterType == 3 && letterType2 == 2) {
                        char lowerCase3 = Character.toLowerCase(cCharAt3);
                        char lowerCase4 = Character.toLowerCase(cCharAt4);
                        if (lowerCase4 == lowerCase3) {
                            return 1;
                        }
                        return lowerCase3 - lowerCase4;
                    }
                    if (letterType != letterType2) {
                        return letterType - letterType2;
                    }
                    if (letterType == letterType2 && letterType == 2) {
                        char lowerCase5 = Character.toLowerCase(cCharAt3);
                        char lowerCase6 = Character.toLowerCase(cCharAt4);
                        if (lowerCase5 != lowerCase6 || cCharAt3 == cCharAt4) {
                            return lowerCase5 == lowerCase6 ? compare2(orderInfo, orderInfo2) : lowerCase5 - lowerCase6;
                        }
                        return cCharAt4 - cCharAt3;
                    }
                }
                return compare2(orderInfo, orderInfo2);
            }
            Log.d(TAG, "baseName2=" + orderInfo2);
            return 1;
        }
        Log.d(TAG, "baseName1=" + orderInfo);
        return -1;
    }

    public char getFirstSpell(char c) {
        HanyuPinyinOutputFormat hanyuPinyinOutputFormat = new HanyuPinyinOutputFormat();
        hanyuPinyinOutputFormat.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        hanyuPinyinOutputFormat.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        try {
            String[] hanyuPinyinStringArray = PinyinHelper.toHanyuPinyinStringArray(c, hanyuPinyinOutputFormat);
            if (hanyuPinyinStringArray != null && hanyuPinyinStringArray.length != 0) {
                return hanyuPinyinStringArray[0].charAt(0);
            }
            return '0';
        } catch (BadHanyuPinyinOutputFormatCombination e) {
            e.printStackTrace();
            return '0';
        }
    }
}
