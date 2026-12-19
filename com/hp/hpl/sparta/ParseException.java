package com.hp.hpl.sparta;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes.dex */
public class ParseException extends Exception {
    private Throwable cause_;
    private int lineNumber_;

    public ParseException(ParseCharStream parseCharStream, char c, char c2) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("got '");
        stringBuffer.append(c);
        stringBuffer.append("' instead of expected '");
        stringBuffer.append(c2);
        stringBuffer.append("'");
        this(parseCharStream, stringBuffer.toString());
    }

    public ParseException(ParseCharStream parseCharStream, char c, String str) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("got '");
        stringBuffer.append(c);
        stringBuffer.append("' instead of ");
        stringBuffer.append(str);
        stringBuffer.append(" as expected");
        this(parseCharStream, stringBuffer.toString());
    }

    public ParseException(ParseCharStream parseCharStream, char c, char[] cArr) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("got '");
        stringBuffer.append(c);
        stringBuffer.append("' instead of ");
        stringBuffer.append(toString(cArr));
        this(parseCharStream, stringBuffer.toString());
    }

    public ParseException(ParseCharStream parseCharStream, String str) {
        this(parseCharStream.getLog(), parseCharStream.getSystemId(), parseCharStream.getLineNumber(), parseCharStream.getLastCharRead(), parseCharStream.getHistory(), str);
    }

    public ParseException(ParseCharStream parseCharStream, String str, String str2) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("got \"");
        stringBuffer.append(str);
        stringBuffer.append("\" instead of \"");
        stringBuffer.append(str2);
        stringBuffer.append("\" as expected");
        this(parseCharStream, stringBuffer.toString());
    }

    public ParseException(ParseCharStream parseCharStream, String str, char[] cArr) {
        this(parseCharStream, str, new String(cArr));
    }

    public ParseException(ParseLog parseLog, String str, int i, int i2, String str2, String str3) {
        this(str, i, i2, str2, str3);
        parseLog.error(str3, str, i);
    }

    public ParseException(String str) {
        super(str);
        this.lineNumber_ = -1;
        this.cause_ = null;
    }

    public ParseException(String str, int i, int i2, String str2, String str3) {
        super(toMessage(str, i, i2, str2, str3));
        this.lineNumber_ = -1;
        this.cause_ = null;
        this.lineNumber_ = i;
    }

    public ParseException(String str, Throwable th) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(str);
        stringBuffer.append(" ");
        stringBuffer.append(th);
        super(stringBuffer.toString());
        this.lineNumber_ = -1;
        this.cause_ = null;
        this.cause_ = th;
    }

    static String charRepr(int i) {
        if (i == -1) {
            return "EOF";
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("");
        stringBuffer.append((char) i);
        return stringBuffer.toString();
    }

    private static String toMessage(String str, int i, int i2, String str2, String str3) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(str);
        stringBuffer.append(NavigationBarInflaterView.KEY_CODE_START);
        stringBuffer.append(i);
        stringBuffer.append("): \n");
        stringBuffer.append(str2);
        stringBuffer.append("\nLast character read was '");
        stringBuffer.append(charRepr(i2));
        stringBuffer.append("'\n");
        stringBuffer.append(str3);
        return stringBuffer.toString();
    }

    private static String toString(char[] cArr) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(cArr[0]);
        for (int i = 1; i < cArr.length; i++) {
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("or ");
            stringBuffer2.append(cArr[i]);
            stringBuffer.append(stringBuffer2.toString());
        }
        return stringBuffer.toString();
    }

    @Override // java.lang.Throwable
    public Throwable getCause() {
        return this.cause_;
    }

    public int getLineNumber() {
        return this.lineNumber_;
    }
}
