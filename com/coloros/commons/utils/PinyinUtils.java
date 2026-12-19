package com.coloros.commons.utils;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/* JADX INFO: loaded from: classes2.dex */
public class PinyinUtils {
    private static String getEname(String str) {
        HanyuPinyinOutputFormat hanyuPinyinOutputFormat = new HanyuPinyinOutputFormat();
        hanyuPinyinOutputFormat.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        hanyuPinyinOutputFormat.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        hanyuPinyinOutputFormat.setVCharType(HanyuPinyinVCharType.WITH_V);
        try {
            return PinyinHelper.toHanyuPinyinString(str, hanyuPinyinOutputFormat, "");
        } catch (BadHanyuPinyinOutputFormatCombination unused) {
            return null;
        }
    }

    public static String getFirstPinyinOfName(String str) {
        char[] charArray = str.toCharArray();
        if (charArray.length == 2) {
            return getEname("" + charArray[0]).substring(0, 1) + getEname("" + charArray[1]).substring(0, 1);
        }
        if (charArray.length == 3) {
            return getEname("" + charArray[0]).substring(0, 1) + getEname("" + charArray[1]).substring(0, 1) + getEname("" + charArray[2]).substring(0, 1);
        }
        if (charArray.length == 4) {
            return getEname("" + charArray[0]).substring(0, 1) + getEname("" + charArray[1]).substring(0, 1) + ((Object) getEname("" + charArray[2]).subSequence(0, 1)) + ((Object) getEname("" + charArray[3]).subSequence(0, 1));
        }
        if (str.length() > 1) {
            return getEname(str).substring(0, 1);
        }
        return getEname(str);
    }

    public static String getNamePinyin(String str) {
        return getEname(str);
    }
}
