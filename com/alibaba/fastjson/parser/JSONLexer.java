package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.android.settingslib.utils.StringUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import kotlin.text.Typography;

/* JADX INFO: loaded from: classes.dex */
public final class JSONLexer {
    public static final char[] CA;
    public static final int END = 4;
    public static final char EOI = 26;
    static final int[] IA;
    public static final int NOT_MATCH = -1;
    public static final int NOT_MATCH_NAME = -2;
    public static final int UNKNOWN = 0;
    private static boolean V6 = false;
    public static final int VALUE = 3;
    protected static final int[] digits;
    public static final boolean[] firstIdentifierFlags;
    public static final boolean[] identifierFlags;
    private static final ThreadLocal<char[]> sbufLocal;
    protected int bp;
    public Calendar calendar;
    protected char ch;
    public boolean disableCircularReferenceDetect;
    protected int eofPos;
    protected boolean exp;
    public int features;
    protected long fieldHash;
    protected boolean hasSpecial;
    protected boolean isDouble;
    protected final int len;
    public Locale locale;
    public int matchStat;
    protected int np;
    protected int pos;
    protected char[] sbuf;
    protected int sp;
    protected String stringDefaultValue;
    protected final String text;
    public TimeZone timeZone;
    protected int token;

    static boolean checkDate(char c, char c2, char c3, char c4, char c5, char c6, int i, int i2) {
        if (c >= '1' && c <= '3' && c2 >= '0' && c2 <= '9' && c3 >= '0' && c3 <= '9' && c4 >= '0' && c4 <= '9') {
            if (c5 == '0') {
                if (c6 < '1' || c6 > '9') {
                    return false;
                }
            } else if (c5 != '1' || (c6 != '0' && c6 != '1' && c6 != '2')) {
                return false;
            }
            if (i == 48) {
                return i2 >= 49 && i2 <= 57;
            }
            if (i != 49 && i != 50) {
                return i == 51 && (i2 == 48 || i2 == 49);
            }
            if (i2 >= 48 && i2 <= 57) {
                return true;
            }
        }
        return false;
    }

    static boolean checkTime(char c, char c2, char c3, char c4, char c5, char c6) {
        if (c == '0') {
            if (c2 < '0' || c2 > '9') {
                return false;
            }
        } else {
            if (c != '1') {
                if (c == '2' && c2 >= '0' && c2 <= '4') {
                }
                return false;
            }
            if (c2 < '0' || c2 > '9') {
                return false;
            }
        }
        if (c3 < '0' || c3 > '5') {
            if (c3 != '6' || c4 != '0') {
                return false;
            }
        } else if (c4 < '0' || c4 > '9') {
            return false;
        }
        if (c5 < '0' || c5 > '5') {
            return c5 == '6' && c6 == '0';
        }
        return c6 >= '0' && c6 <= '9';
    }

    static {
        int i;
        char c;
        char c2;
        try {
            i = Class.forName("android.os.Build$VERSION").getField("SDK_INT").getInt(null);
            while (true) {
                boolean[] zArr = firstIdentifierFlags;
                if (c2 >= zArr.length) {
                    break;
                }
                if (c2 >= 'A' && c2 <= 'Z') {
                    zArr[c2] = true;
                } else if (c2 >= 'a' && c2 <= 'z') {
                    firstIdentifierFlags[c2] = true;
                } else if (c2 == '_') {
                    firstIdentifierFlags[c2] = true;
                }
                c2 = (char) (c2 + 1);
            }
            while (true) {
                boolean[] zArr2 = identifierFlags;
                if (c >= zArr2.length) {
                    return;
                }
                if (c >= 'A' && c <= 'Z') {
                    zArr2[c] = true;
                } else if (c >= 'a' && c <= 'z') {
                    identifierFlags[c] = true;
                } else if (c == '_') {
                    identifierFlags[c] = true;
                } else if (c >= '0' && c <= '9') {
                    identifierFlags[c] = true;
                }
                c = (char) (c + 1);
            }
        } catch (Exception unused) {
            i = -1;
        }
        c = 0;
        V6 = i >= 23;
        sbufLocal = new ThreadLocal<>();
        digits = new int[103];
        for (int i2 = 48; i2 <= 57; i2++) {
            digits[i2] = i2 - 48;
        }
        for (int i3 = 97; i3 <= 102; i3++) {
            digits[i3] = (i3 - 97) + 10;
        }
        for (int i4 = 65; i4 <= 70; i4++) {
            digits[i4] = (i4 - 65) + 10;
        }
        CA = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();
        IA = new int[256];
        Arrays.fill(IA, -1);
        int length = CA.length;
        for (int i5 = 0; i5 < length; i5++) {
            IA[CA[i5]] = i5;
        }
        IA[61] = 0;
        firstIdentifierFlags = new boolean[256];
        c2 = 0;
        identifierFlags = new boolean[256];
    }

    public JSONLexer(String str) {
        this(str, JSON.DEFAULT_PARSER_FEATURE);
    }

    public JSONLexer(char[] cArr, int i) {
        this(cArr, i, JSON.DEFAULT_PARSER_FEATURE);
    }

    public JSONLexer(char[] cArr, int i, int i2) {
        this(new String(cArr, 0, i), i2);
    }

    public JSONLexer(String str, int i) {
        this.features = JSON.DEFAULT_PARSER_FEATURE;
        this.exp = false;
        this.isDouble = false;
        this.timeZone = JSON.defaultTimeZone;
        this.locale = JSON.defaultLocale;
        this.calendar = null;
        this.matchStat = 0;
        this.sbuf = sbufLocal.get();
        if (this.sbuf == null) {
            this.sbuf = new char[512];
        }
        this.features = i;
        this.text = str;
        this.len = this.text.length();
        this.bp = -1;
        int i2 = this.bp + 1;
        this.bp = i2;
        this.ch = i2 >= this.len ? EOI : this.text.charAt(i2);
        if (this.ch == 65279) {
            next();
        }
        this.stringDefaultValue = (Feature.InitStringFieldAsEmpty.mask & i) != 0 ? "" : null;
        this.disableCircularReferenceDetect = (Feature.DisableCircularReferenceDetect.mask & i) != 0;
    }

    public final int token() {
        return this.token;
    }

    public void close() {
        char[] cArr = this.sbuf;
        if (cArr.length <= 8196) {
            sbufLocal.set(cArr);
        }
        this.sbuf = null;
    }

    public char next() {
        int i = this.bp + 1;
        this.bp = i;
        char cCharAt = i >= this.len ? EOI : this.text.charAt(i);
        this.ch = cCharAt;
        return cCharAt;
    }

    public final void config(Feature feature, boolean z) {
        if (z) {
            this.features |= feature.mask;
        } else {
            this.features &= ~feature.mask;
        }
        if (feature == Feature.InitStringFieldAsEmpty) {
            this.stringDefaultValue = z ? "" : null;
        }
        this.disableCircularReferenceDetect = (this.features & Feature.DisableCircularReferenceDetect.mask) != 0;
    }

    public final boolean isEnabled(Feature feature) {
        return (this.features & feature.mask) != 0;
    }

    public final void nextTokenWithChar(char c) {
        this.sp = 0;
        while (true) {
            char c2 = this.ch;
            if (c2 == c) {
                int i = this.bp + 1;
                this.bp = i;
                this.ch = i >= this.len ? EOI : this.text.charAt(i);
                nextToken();
                return;
            }
            if (c2 == ' ' || c2 == '\n' || c2 == '\r' || c2 == '\t' || c2 == '\f' || c2 == '\b') {
                next();
            } else {
                throw new JSONException("not match " + c + " - " + this.ch);
            }
        }
    }

    public final String numberString() {
        char cCharAt = this.text.charAt((this.np + this.sp) - 1);
        int i = this.sp;
        if (cCharAt == 'L' || cCharAt == 'S' || cCharAt == 'B' || cCharAt == 'F' || cCharAt == 'D') {
            i--;
        }
        return subString(this.np, i);
    }

    protected char charAt(int i) {
        return i >= this.len ? EOI : this.text.charAt(i);
    }

    public final void nextToken() {
        char c;
        int i = 0;
        this.sp = 0;
        while (true) {
            this.pos = this.bp;
            char c2 = this.ch;
            if (c2 == '/') {
                skipComment();
            } else {
                if (c2 == '\"') {
                    scanString();
                    return;
                }
                if ((c2 >= '0' && c2 <= '9') || (c = this.ch) == '-') {
                    scanNumber();
                    return;
                }
                if (c == ',') {
                    next();
                    this.token = 16;
                    return;
                }
                if (c != '\f' && c != '\r' && c != ' ') {
                    if (c == ':') {
                        next();
                        this.token = 17;
                        return;
                    }
                    char cCharAt = EOI;
                    if (c == '[') {
                        int i2 = this.bp + 1;
                        this.bp = i2;
                        if (i2 < this.len) {
                            cCharAt = this.text.charAt(i2);
                        }
                        this.ch = cCharAt;
                        this.token = 14;
                        return;
                    }
                    if (c == ']') {
                        next();
                        this.token = 15;
                        return;
                    }
                    if (c == 'f') {
                        if (this.text.startsWith("false", this.bp)) {
                            this.bp += 5;
                            this.ch = charAt(this.bp);
                            char c3 = this.ch;
                            if (c3 == ' ' || c3 == ',' || c3 == '}' || c3 == ']' || c3 == '\n' || c3 == '\r' || c3 == '\t' || c3 == 26 || c3 == '\f' || c3 == '\b' || c3 == ':') {
                                this.token = 7;
                                return;
                            }
                        }
                        throw new JSONException("scan false error");
                    }
                    if (c == 'n') {
                        if (this.text.startsWith(PictorialWallpaperInfo.NULL, this.bp)) {
                            this.bp += 4;
                            i = 8;
                        } else if (this.text.startsWith("new", this.bp)) {
                            this.bp += 3;
                            i = 9;
                        }
                        if (i != 0) {
                            this.ch = charAt(this.bp);
                            char c4 = this.ch;
                            if (c4 == ' ' || c4 == ',' || c4 == '}' || c4 == ']' || c4 == '\n' || c4 == '\r' || c4 == '\t' || c4 == 26 || c4 == '\f' || c4 == '\b') {
                                this.token = i;
                                return;
                            }
                        }
                        throw new JSONException("scan null/new error");
                    }
                    if (c == '{') {
                        int i3 = this.bp + 1;
                        this.bp = i3;
                        if (i3 < this.len) {
                            cCharAt = this.text.charAt(i3);
                        }
                        this.ch = cCharAt;
                        this.token = 12;
                        return;
                    }
                    if (c != '}') {
                        if (c != 'S' && c != 'T') {
                            if (c == 't') {
                                if (this.text.startsWith("true", this.bp)) {
                                    this.bp += 4;
                                    this.ch = charAt(this.bp);
                                    char c5 = this.ch;
                                    if (c5 == ' ' || c5 == ',' || c5 == '}' || c5 == ']' || c5 == '\n' || c5 == '\r' || c5 == '\t' || c5 == 26 || c5 == '\f' || c5 == '\b' || c5 == ':') {
                                        this.token = 6;
                                        return;
                                    }
                                }
                                throw new JSONException("scan true error");
                            }
                            if (c != 'u') {
                                switch (c) {
                                    case '\b':
                                    case '\t':
                                    case '\n':
                                        break;
                                    default:
                                        switch (c) {
                                            case '\'':
                                                scanString();
                                                return;
                                            case '(':
                                                next();
                                                this.token = 10;
                                                return;
                                            case ')':
                                                next();
                                                this.token = 11;
                                                return;
                                            default:
                                                int i4 = this.bp;
                                                int i5 = this.len;
                                                if (i4 == i5 || (c == 26 && i4 + 1 == i5)) {
                                                    if (this.token == 20) {
                                                        throw new JSONException("EOF error");
                                                    }
                                                    this.token = 20;
                                                    int i6 = this.eofPos;
                                                    this.bp = i6;
                                                    this.pos = i6;
                                                    return;
                                                }
                                                char c6 = this.ch;
                                                if (c6 <= 31 || c6 == 127) {
                                                    next();
                                                    continue;
                                                } else {
                                                    this.token = 1;
                                                    next();
                                                    return;
                                                }
                                                break;
                                        }
                                        break;
                                }
                            }
                        }
                        scanIdent();
                        return;
                    }
                    int i7 = this.bp + 1;
                    this.bp = i7;
                    if (i7 < this.len) {
                        cCharAt = this.text.charAt(i7);
                    }
                    this.ch = cCharAt;
                    this.token = 13;
                    return;
                }
                next();
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:126:0x00a3 A[SYNTHETIC] */
    public final void nextToken(int i) {
        this.sp = 0;
        while (true) {
            if (i != 2) {
                char cCharAt = EOI;
                if (i == 4) {
                    char c = this.ch;
                    if (c == '\"') {
                        this.pos = this.bp;
                        scanString();
                        return;
                    }
                    if (c >= '0' && c <= '9') {
                        this.pos = this.bp;
                        scanNumber();
                        return;
                    } else if (this.ch == '{') {
                        this.token = 12;
                        int i2 = this.bp + 1;
                        this.bp = i2;
                        if (i2 < this.len) {
                            cCharAt = this.text.charAt(i2);
                        }
                        this.ch = cCharAt;
                        return;
                    }
                } else if (i == 12) {
                    char c2 = this.ch;
                    if (c2 == '{') {
                        this.token = 12;
                        int i3 = this.bp + 1;
                        this.bp = i3;
                        if (i3 < this.len) {
                            cCharAt = this.text.charAt(i3);
                        }
                        this.ch = cCharAt;
                        return;
                    }
                    if (c2 == '[') {
                        this.token = 14;
                        int i4 = this.bp + 1;
                        this.bp = i4;
                        if (i4 < this.len) {
                            cCharAt = this.text.charAt(i4);
                        }
                        this.ch = cCharAt;
                        return;
                    }
                } else {
                    if (i == 18) {
                        nextIdent();
                        return;
                    }
                    if (i != 20) {
                        switch (i) {
                            case 14:
                                char c3 = this.ch;
                                if (c3 == '[') {
                                    this.token = 14;
                                    next();
                                } else if (c3 == '{') {
                                    this.token = 12;
                                    next();
                                }
                                break;
                            case 15:
                                if (this.ch == ']') {
                                    this.token = 15;
                                    next();
                                }
                                if (this.ch == 26) {
                                    this.token = 20;
                                }
                                break;
                            case 16:
                                char c4 = this.ch;
                                if (c4 == ',') {
                                    this.token = 16;
                                    int i5 = this.bp + 1;
                                    this.bp = i5;
                                    if (i5 < this.len) {
                                        cCharAt = this.text.charAt(i5);
                                    }
                                    this.ch = cCharAt;
                                } else if (c4 == '}') {
                                    this.token = 13;
                                    int i6 = this.bp + 1;
                                    this.bp = i6;
                                    if (i6 < this.len) {
                                        cCharAt = this.text.charAt(i6);
                                    }
                                    this.ch = cCharAt;
                                } else if (c4 == ']') {
                                    this.token = 15;
                                    int i7 = this.bp + 1;
                                    this.bp = i7;
                                    if (i7 < this.len) {
                                        cCharAt = this.text.charAt(i7);
                                    }
                                    this.ch = cCharAt;
                                } else if (c4 == 26) {
                                    this.token = 20;
                                }
                                break;
                        }
                        return;
                    }
                    if (this.ch == 26) {
                        this.token = 20;
                        return;
                    }
                }
            } else {
                char c5 = this.ch;
                if (c5 >= '0' && c5 <= '9') {
                    this.pos = this.bp;
                    scanNumber();
                    return;
                }
                char c6 = this.ch;
                if (c6 == '\"') {
                    this.pos = this.bp;
                    scanString();
                    return;
                } else if (c6 == '[') {
                    this.token = 14;
                    next();
                    return;
                } else if (c6 == '{') {
                    this.token = 12;
                    next();
                    return;
                }
            }
            char c7 = this.ch;
            if (c7 == ' ' || c7 == '\n' || c7 == '\r' || c7 == '\t' || c7 == '\f' || c7 == '\b') {
                next();
            } else {
                nextToken();
                return;
            }
        }
    }

    public final void nextIdent() {
        while (true) {
            char c = this.ch;
            if (!(c <= ' ' && (c == ' ' || c == '\n' || c == '\r' || c == '\t' || c == '\f' || c == '\b'))) {
                break;
            } else {
                next();
            }
        }
        char c2 = this.ch;
        if (c2 == '_' || Character.isLetter(c2)) {
            scanIdent();
        } else {
            nextToken();
        }
    }

    public final Number integerValue() throws NumberFormatException {
        char c;
        long j;
        boolean z;
        long j2;
        int i = this.np;
        int i2 = this.sp + i;
        int i3 = i2 - 1;
        char cCharAt = i3 >= this.len ? EOI : this.text.charAt(i3);
        if (cCharAt == 'B') {
            i2--;
            c = 'B';
        } else if (cCharAt == 'L') {
            i2--;
            c = 'L';
        } else if (cCharAt != 'S') {
            c = ' ';
        } else {
            i2--;
            c = 'S';
        }
        int i4 = this.np;
        if ((i4 >= this.len ? EOI : this.text.charAt(i4)) == '-') {
            j = Long.MIN_VALUE;
            i++;
            z = true;
        } else {
            j = -9223372036854775807L;
            z = false;
        }
        if (i < i2) {
            int i5 = i + 1;
            j2 = -((i >= this.len ? EOI : this.text.charAt(i)) - '0');
            i = i5;
        } else {
            j2 = 0;
        }
        while (i < i2) {
            int i6 = i + 1;
            int iCharAt = (i >= this.len ? EOI : this.text.charAt(i)) - '0';
            if (j2 < -922337203685477580L) {
                return new BigInteger(numberString());
            }
            long j3 = j2 * 10;
            long j4 = iCharAt;
            if (j3 < j + j4) {
                return new BigInteger(numberString());
            }
            j2 = j3 - j4;
            i = i6;
        }
        if (!z) {
            long j5 = -j2;
            if (j5 > 2147483647L || c == 'L') {
                return Long.valueOf(j5);
            }
            if (c == 'S') {
                return Short.valueOf((short) j5);
            }
            if (c == 'B') {
                return Byte.valueOf((byte) j5);
            }
            return Integer.valueOf((int) j5);
        }
        if (i <= this.np + 1) {
            throw new NumberFormatException(numberString());
        }
        if (j2 < -2147483648L || c == 'L') {
            return Long.valueOf(j2);
        }
        if (c == 'S') {
            return Short.valueOf((short) j2);
        }
        if (c == 'B') {
            return Byte.valueOf((byte) j2);
        }
        return Integer.valueOf((int) j2);
    }

    public final String scanSymbol(SymbolTable symbolTable) {
        char c;
        while (true) {
            c = this.ch;
            if (c != ' ' && c != '\n' && c != '\r' && c != '\t' && c != '\f' && c != '\b') {
                break;
            }
            next();
        }
        if (c == '\"') {
            return scanSymbol(symbolTable, Typography.quote);
        }
        if (c == '\'') {
            return scanSymbol(symbolTable, '\'');
        }
        if (c == '}') {
            next();
            this.token = 13;
            return null;
        }
        if (c == ',') {
            next();
            this.token = 16;
            return null;
        }
        if (c == 26) {
            this.token = 20;
            return null;
        }
        return scanSymbolUnQuoted(symbolTable);
    }

    public String scanSymbol(SymbolTable symbolTable, char c) {
        String string;
        int i = this.bp + 1;
        int iIndexOf = this.text.indexOf(c, i);
        if (iIndexOf == -1) {
            throw new JSONException("unclosed str, " + info());
        }
        int i2 = iIndexOf - i;
        char[] cArrSub_chars = sub_chars(this.bp + 1, i2);
        int i3 = iIndexOf;
        boolean z = false;
        while (i2 > 0 && cArrSub_chars[i2 - 1] == '\\') {
            int i4 = 1;
            for (int i5 = i2 - 2; i5 >= 0 && cArrSub_chars[i5] == '\\'; i5--) {
                i4++;
            }
            if (i4 % 2 == 0) {
                break;
            }
            int iIndexOf2 = this.text.indexOf(c, i3 + 1);
            int i6 = (iIndexOf2 - i3) + i2;
            if (i6 >= cArrSub_chars.length) {
                int length = (cArrSub_chars.length * 3) / 2;
                if (length < i6) {
                    length = i6;
                }
                char[] cArr = new char[length];
                System.arraycopy(cArrSub_chars, 0, cArr, 0, cArrSub_chars.length);
                cArrSub_chars = cArr;
            }
            this.text.getChars(i3, iIndexOf2, cArrSub_chars, i2);
            i3 = iIndexOf2;
            i2 = i6;
            z = true;
        }
        if (z) {
            string = readString(cArrSub_chars, i2);
        } else {
            int i7 = 0;
            for (int i8 = 0; i8 < i2; i8++) {
                char c2 = cArrSub_chars[i8];
                i7 = (i7 * 31) + c2;
                if (c2 == '\\') {
                    z = true;
                }
            }
            if (z) {
                string = readString(cArrSub_chars, i2);
            } else {
                string = i2 < 20 ? symbolTable.addSymbol(cArrSub_chars, 0, i2, i7) : new String(cArrSub_chars, 0, i2);
            }
        }
        this.bp = i3 + 1;
        int i9 = this.bp;
        this.ch = i9 >= this.len ? EOI : this.text.charAt(i9);
        return string;
    }

    /* JADX WARN: Code duplicated, block: B:46:0x00e8  */
    private static String readString(char[] cArr, int i) {
        int i2;
        char[] cArr2 = new char[i];
        int i3 = 0;
        int i4 = 0;
        while (i3 < i) {
            char c = cArr[i3];
            if (c != '\\') {
                cArr2[i4] = c;
                i4++;
            } else {
                i3++;
                char c2 = cArr[i3];
                if (c2 == '\"') {
                    i2 = i4 + 1;
                    cArr2[i4] = Typography.quote;
                } else if (c2 == '\'') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\'';
                } else if (c2 == 'F') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\f';
                } else if (c2 == '\\') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\\';
                } else if (c2 == 'b') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\b';
                } else if (c2 == 'f') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\f';
                } else if (c2 == 'n') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\n';
                } else if (c2 == 'r') {
                    i2 = i4 + 1;
                    cArr2[i4] = '\r';
                } else if (c2 != 'x') {
                    switch (c2) {
                        case '/':
                            i2 = i4 + 1;
                            cArr2[i4] = '/';
                            break;
                        case '0':
                            i2 = i4 + 1;
                            cArr2[i4] = 0;
                            break;
                        case '1':
                            i2 = i4 + 1;
                            cArr2[i4] = 1;
                            break;
                        case '2':
                            i2 = i4 + 1;
                            cArr2[i4] = 2;
                            break;
                        case '3':
                            i2 = i4 + 1;
                            cArr2[i4] = 3;
                            break;
                        case '4':
                            i2 = i4 + 1;
                            cArr2[i4] = 4;
                            break;
                        case '5':
                            i2 = i4 + 1;
                            cArr2[i4] = 5;
                            break;
                        case '6':
                            i2 = i4 + 1;
                            cArr2[i4] = 6;
                            break;
                        case '7':
                            i2 = i4 + 1;
                            cArr2[i4] = 7;
                            break;
                        default:
                            switch (c2) {
                                case 't':
                                    i2 = i4 + 1;
                                    cArr2[i4] = '\t';
                                    break;
                                case 'u':
                                    i2 = i4 + 1;
                                    int i5 = i3 + 1;
                                    int i6 = i5 + 1;
                                    int i7 = i6 + 1;
                                    i3 = i7 + 1;
                                    cArr2[i4] = (char) Integer.parseInt(new String(new char[]{cArr[i5], cArr[i6], cArr[i7], cArr[i3]}), 16);
                                    break;
                                case 'v':
                                    i2 = i4 + 1;
                                    cArr2[i4] = 11;
                                    break;
                                default:
                                    throw new JSONException("unclosed.str.lit");
                            }
                            break;
                    }
                } else {
                    i2 = i4 + 1;
                    int[] iArr = digits;
                    int i8 = i3 + 1;
                    int i9 = iArr[cArr[i8]] * 16;
                    i3 = i8 + 1;
                    cArr2[i4] = (char) (i9 + iArr[cArr[i3]]);
                }
                i4 = i2;
            }
            i3++;
        }
        return new String(cArr2, 0, i4);
    }

    public String info() {
        StringBuilder sb = new StringBuilder();
        sb.append("pos ");
        sb.append(this.bp);
        sb.append(", json : ");
        sb.append(this.len < 65536 ? this.text : this.text.substring(0, 65536));
        return sb.toString();
    }

    protected void skipComment() {
        next();
        char c = this.ch;
        if (c == '/') {
            do {
                next();
            } while (this.ch != '\n');
            next();
        } else if (c == '*') {
            next();
            while (true) {
                char c2 = this.ch;
                if (c2 == 26) {
                    return;
                }
                if (c2 == '*') {
                    next();
                    if (this.ch == '/') {
                        next();
                        return;
                    }
                } else {
                    next();
                }
            }
        } else {
            throw new JSONException("invalid comment");
        }
    }

    public final String scanSymbolUnQuoted(SymbolTable symbolTable) {
        int i = this.ch;
        boolean[] zArr = firstIdentifierFlags;
        if (!(i >= zArr.length || zArr[i])) {
            throw new JSONException("illegal identifier : " + this.ch + ", " + info());
        }
        this.np = this.bp;
        this.sp = 1;
        while (true) {
            char next = next();
            boolean[] zArr2 = identifierFlags;
            if (next < zArr2.length && !zArr2[next]) {
                break;
            }
            i = (i * 31) + next;
            this.sp++;
        }
        this.ch = charAt(this.bp);
        this.token = 18;
        if (this.sp == 4 && this.text.startsWith(PictorialWallpaperInfo.NULL, this.np)) {
            return null;
        }
        return symbolTable.addSymbol(this.text, this.np, this.sp, i);
    }

    public final void scanString() {
        char c = this.ch;
        int i = this.bp + 1;
        int iIndexOf = this.text.indexOf(c, i);
        if (iIndexOf == -1) {
            throw new JSONException("unclosed str, " + info());
        }
        int i2 = iIndexOf - i;
        char[] cArrSub_chars = sub_chars(this.bp + 1, i2);
        boolean z = false;
        while (i2 > 0 && cArrSub_chars[i2 - 1] == '\\') {
            int i3 = 1;
            for (int i4 = i2 - 2; i4 >= 0 && cArrSub_chars[i4] == '\\'; i4--) {
                i3++;
            }
            if (i3 % 2 == 0) {
                break;
            }
            int iIndexOf2 = this.text.indexOf(c, iIndexOf + 1);
            int i5 = (iIndexOf2 - iIndexOf) + i2;
            if (i5 >= cArrSub_chars.length) {
                int length = (cArrSub_chars.length * 3) / 2;
                if (length < i5) {
                    length = i5;
                }
                char[] cArr = new char[length];
                System.arraycopy(cArrSub_chars, 0, cArr, 0, cArrSub_chars.length);
                cArrSub_chars = cArr;
            }
            this.text.getChars(iIndexOf, iIndexOf2, cArrSub_chars, i2);
            iIndexOf = iIndexOf2;
            i2 = i5;
            z = true;
        }
        if (!z) {
            for (int i6 = 0; i6 < i2; i6++) {
                if (cArrSub_chars[i6] == '\\') {
                    z = true;
                }
            }
        }
        this.sbuf = cArrSub_chars;
        this.sp = i2;
        this.np = this.bp;
        this.hasSpecial = z;
        this.bp = iIndexOf + 1;
        int i7 = this.bp;
        this.ch = i7 >= this.len ? EOI : this.text.charAt(i7);
        this.token = 4;
    }

    public String scanStringValue(char c) {
        String str;
        int i = this.bp + 1;
        int iIndexOf = this.text.indexOf(c, i);
        if (iIndexOf == -1) {
            throw new JSONException("unclosed str, " + info());
        }
        if (V6) {
            str = this.text.substring(i, iIndexOf);
        } else {
            int i2 = iIndexOf - i;
            str = new String(sub_chars(this.bp + 1, i2), 0, i2);
        }
        if (str.indexOf(92) != -1) {
            while (true) {
                int i3 = 0;
                for (int i4 = iIndexOf - 1; i4 >= 0 && this.text.charAt(i4) == '\\'; i4--) {
                    i3++;
                }
                if (i3 % 2 == 0) {
                    break;
                }
                iIndexOf = this.text.indexOf(c, iIndexOf + 1);
            }
            int i5 = iIndexOf - i;
            str = readString(sub_chars(this.bp + 1, i5), i5);
        }
        this.bp = iIndexOf + 1;
        int i6 = this.bp;
        this.ch = i6 >= this.len ? EOI : this.text.charAt(i6);
        return str;
    }

    public final int intValue() {
        int i;
        boolean z;
        int i2 = this.np;
        int i3 = this.sp + i2;
        int i4 = 0;
        if ((i2 >= this.len ? (char) 26 : this.text.charAt(i2)) == '-') {
            i = Integer.MIN_VALUE;
            i2++;
            z = true;
        } else {
            i = -2147483647;
            z = false;
        }
        if (i2 < i3) {
            int i5 = i2 + 1;
            i4 = -((i2 >= this.len ? (char) 26 : this.text.charAt(i2)) - '0');
            i2 = i5;
        }
        while (i2 < i3) {
            int i6 = i2 + 1;
            char cCharAt = i2 >= this.len ? (char) 26 : this.text.charAt(i2);
            if (cCharAt == 'L' || cCharAt == 'S' || cCharAt == 'B') {
                i2 = i6;
                break;
            }
            int i7 = cCharAt - '0';
            if (i4 < -214748364) {
                throw new NumberFormatException(numberString());
            }
            int i8 = i4 * 10;
            if (i8 < i + i7) {
                throw new NumberFormatException(numberString());
            }
            i4 = i8 - i7;
            i2 = i6;
        }
        if (!z) {
            return -i4;
        }
        if (i2 > this.np + 1) {
            return i4;
        }
        throw new NumberFormatException(numberString());
    }

    public byte[] bytesValue() {
        return decodeFast(this.text, this.np + 1, this.sp);
    }

    private void scanIdent() {
        this.np = this.bp - 1;
        this.hasSpecial = false;
        do {
            this.sp++;
            next();
        } while (Character.isLetterOrDigit(this.ch));
        String strStringVal = stringVal();
        if (strStringVal.equals(PictorialWallpaperInfo.NULL)) {
            this.token = 8;
            return;
        }
        if (strStringVal.equals("true")) {
            this.token = 6;
            return;
        }
        if (strStringVal.equals("false")) {
            this.token = 7;
            return;
        }
        if (strStringVal.equals("new")) {
            this.token = 9;
            return;
        }
        if (strStringVal.equals("undefined")) {
            this.token = 23;
            return;
        }
        if (strStringVal.equals("Set")) {
            this.token = 21;
        } else if (strStringVal.equals("TreeSet")) {
            this.token = 22;
        } else {
            this.token = 18;
        }
    }

    public final String stringVal() {
        if (this.hasSpecial) {
            return readString(this.sbuf, this.sp);
        }
        return subString(this.np + 1, this.sp);
    }

    private final String subString(int i, int i2) {
        char[] cArr = this.sbuf;
        if (i2 < cArr.length) {
            this.text.getChars(i, i + i2, cArr, 0);
            return new String(this.sbuf, 0, i2);
        }
        char[] cArr2 = new char[i2];
        this.text.getChars(i, i2 + i, cArr2, 0);
        return new String(cArr2);
    }

    final char[] sub_chars(int i, int i2) {
        char[] cArr = this.sbuf;
        if (i2 < cArr.length) {
            this.text.getChars(i, i2 + i, cArr, 0);
            return this.sbuf;
        }
        char[] cArr2 = new char[i2];
        this.sbuf = cArr2;
        this.text.getChars(i, i2 + i, cArr2, 0);
        return cArr2;
    }

    public final boolean isBlankInput() {
        int i = 0;
        while (true) {
            char cCharAt = charAt(i);
            boolean z = true;
            if (cCharAt == 26) {
                return true;
            }
            if (cCharAt > ' ' || (cCharAt != ' ' && cCharAt != '\n' && cCharAt != '\r' && cCharAt != '\t' && cCharAt != '\f' && cCharAt != '\b')) {
                z = false;
            }
            if (!z) {
                return false;
            }
            i++;
        }
    }

    final void skipWhitespace() {
        while (true) {
            char c = this.ch;
            if (c > '/') {
                return;
            }
            if (c == ' ' || c == '\r' || c == '\n' || c == '\t' || c == '\f' || c == '\b') {
                next();
            } else if (c != '/') {
                return;
            } else {
                skipComment();
            }
        }
    }

    public final void scanNumber() {
        int i = this.bp;
        this.np = i;
        this.exp = false;
        if (this.ch == '-') {
            this.sp++;
            int i2 = i + 1;
            this.bp = i2;
            this.ch = i2 >= this.len ? (char) 26 : this.text.charAt(i2);
        }
        while (true) {
            char c = this.ch;
            if (c < '0' || c > '9') {
                break;
            }
            this.sp++;
            int i3 = this.bp + 1;
            this.bp = i3;
            this.ch = i3 >= this.len ? (char) 26 : this.text.charAt(i3);
        }
        this.isDouble = false;
        if (this.ch == '.') {
            this.sp++;
            int i4 = this.bp + 1;
            this.bp = i4;
            this.ch = i4 >= this.len ? (char) 26 : this.text.charAt(i4);
            this.isDouble = true;
            while (true) {
                char c2 = this.ch;
                if (c2 < '0' || c2 > '9') {
                    break;
                }
                this.sp++;
                int i5 = this.bp + 1;
                this.bp = i5;
                this.ch = i5 >= this.len ? (char) 26 : this.text.charAt(i5);
            }
        }
        char c3 = this.ch;
        if (c3 == 'L' || c3 == 'S' || c3 == 'B') {
            this.sp++;
            next();
        } else if (c3 == 'F' || c3 == 'D') {
            this.sp++;
            next();
            this.isDouble = true;
        } else if (c3 == 'e' || c3 == 'E') {
            this.sp++;
            int i6 = this.bp + 1;
            this.bp = i6;
            this.ch = i6 >= this.len ? (char) 26 : this.text.charAt(i6);
            char c4 = this.ch;
            if (c4 == '+' || c4 == '-') {
                this.sp++;
                int i7 = this.bp + 1;
                this.bp = i7;
                this.ch = i7 >= this.len ? (char) 26 : this.text.charAt(i7);
            }
            while (true) {
                char c5 = this.ch;
                if (c5 < '0' || c5 > '9') {
                    break;
                }
                this.sp++;
                int i8 = this.bp + 1;
                this.bp = i8;
                this.ch = i8 >= this.len ? (char) 26 : this.text.charAt(i8);
            }
            char c6 = this.ch;
            if (c6 == 'D' || c6 == 'F') {
                this.sp++;
                next();
            }
            this.exp = true;
            this.isDouble = true;
        }
        if (this.isDouble) {
            this.token = 3;
        } else {
            this.token = 2;
        }
    }

    public boolean scanBoolean() {
        boolean z = false;
        int i = 1;
        if (this.text.startsWith("false", this.bp)) {
            i = 5;
        } else if (this.text.startsWith("true", this.bp)) {
            z = true;
            i = 4;
        } else {
            char c = this.ch;
            if (c == '1') {
                z = true;
            } else if (c != '0') {
                this.matchStat = -1;
                return false;
            }
        }
        this.bp += i;
        this.ch = charAt(this.bp);
        return z;
    }

    public final Number scanNumberValue() {
        long j;
        boolean z;
        int i;
        char c;
        boolean z2;
        int i2;
        char c2;
        char c3;
        boolean z3;
        char[] cArr;
        char c4;
        int i3;
        int i4;
        char[] cArr2;
        Number bigInteger;
        long j2;
        long j3;
        long j4;
        long j5;
        int i5 = this.bp;
        this.np = 0;
        if (this.ch == '-') {
            j = Long.MIN_VALUE;
            this.np++;
            int i6 = i5 + 1;
            this.bp = i6;
            this.ch = i6 >= this.len ? EOI : this.text.charAt(i6);
            z = true;
        } else {
            j = -9223372036854775807L;
            z = false;
        }
        boolean z4 = false;
        long j6 = 0;
        int i7 = 1;
        while (true) {
            char c5 = this.ch;
            i = 18;
            c = '0';
            if (c5 < '0' || c5 > '9') {
                break;
            }
            int i8 = c5 - '0';
            if (i7 < 18) {
                j4 = j6 * 10;
                j5 = i8;
            } else {
                if (j6 < -922337203685477580L) {
                    z4 = true;
                }
                j4 = j6 * 10;
                j5 = i8;
                if (j4 < j + j5) {
                    z4 = true;
                }
            }
            j6 = j4 - j5;
            this.np++;
            int i9 = this.bp + 1;
            this.bp = i9;
            this.ch = i9 >= this.len ? EOI : this.text.charAt(i9);
            i7++;
        }
        Number numberValueOf = null;
        if (this.ch == '.') {
            this.np++;
            int i10 = this.bp + 1;
            this.bp = i10;
            this.ch = i10 >= this.len ? EOI : this.text.charAt(i10);
            boolean z5 = z4;
            int i11 = i7;
            i2 = 0;
            while (true) {
                char c6 = this.ch;
                if (c6 < c || c6 > '9') {
                    break;
                }
                i2++;
                int i12 = c6 - '0';
                if (i11 < i) {
                    j2 = j6 * 10;
                    j3 = i12;
                } else {
                    if (j6 < -922337203685477580L) {
                        z5 = true;
                    }
                    j2 = j6 * 10;
                    j3 = i12;
                    if (j2 < j + j3) {
                        z5 = true;
                    }
                }
                j6 = j2 - j3;
                this.np++;
                int i13 = this.bp + 1;
                this.bp = i13;
                this.ch = i13 >= this.len ? EOI : this.text.charAt(i13);
                i11++;
                c = '0';
                i = 18;
            }
            if (!z) {
                j6 = -j6;
            }
            z2 = true;
            z4 = z5;
        } else {
            if (!z) {
                j6 = -j6;
            }
            char c7 = this.ch;
            if (c7 == 'L') {
                this.np++;
                next();
                numberValueOf = Long.valueOf(j6);
            } else if (c7 == 'S') {
                this.np++;
                next();
                numberValueOf = Short.valueOf((short) j6);
            } else if (c7 == 'B') {
                this.np++;
                next();
                numberValueOf = Byte.valueOf((byte) j6);
            } else if (c7 == 'F') {
                this.np++;
                next();
                numberValueOf = Float.valueOf(j6);
            } else if (c7 == 'D') {
                this.np++;
                next();
                numberValueOf = Double.valueOf(j6);
            }
            z2 = false;
            i2 = 0;
        }
        char c8 = this.ch;
        if (c8 == 'e' || c8 == 'E') {
            this.np++;
            int i14 = this.bp + 1;
            this.bp = i14;
            this.ch = i14 >= this.len ? EOI : this.text.charAt(i14);
            char c9 = this.ch;
            if (c9 == '+' || c9 == '-') {
                this.np++;
                int i15 = this.bp + 1;
                this.bp = i15;
                this.ch = i15 >= this.len ? EOI : this.text.charAt(i15);
            }
            while (true) {
                char c10 = this.ch;
                if (c10 < '0' || c10 > '9') {
                    break;
                }
                this.np++;
                int i16 = this.bp + 1;
                this.bp = i16;
                this.ch = i16 >= this.len ? EOI : this.text.charAt(i16);
            }
            char c11 = this.ch;
            if (c11 == 'D' || c11 == 'F') {
                this.np++;
                c2 = this.ch;
                next();
            } else {
                c2 = 0;
            }
            c3 = c2;
            z3 = true;
        } else {
            z3 = false;
            c3 = 0;
        }
        if (!z2 && !z3) {
            if (z4) {
                int i17 = this.bp;
                char[] cArr3 = new char[i17 - i5];
                this.text.getChars(i5, i17, cArr3, 0);
                bigInteger = new BigInteger(new String(cArr3));
            } else {
                bigInteger = numberValueOf;
            }
            if (bigInteger != null) {
                return bigInteger;
            }
            if (j6 > -2147483648L && j6 < 2147483647L) {
                return Integer.valueOf((int) j6);
            }
            return Long.valueOf(j6);
        }
        int i18 = this.bp - i5;
        if (c3 != 0) {
            i18--;
        }
        if (!z3 && (this.features & Feature.UseBigDecimal.mask) != 0) {
            if (!z4) {
                return BigDecimal.valueOf(j6, i2);
            }
            char[] cArr4 = this.sbuf;
            if (i18 < cArr4.length) {
                i4 = 0;
                this.text.getChars(i5, i5 + i18, cArr4, 0);
                cArr2 = this.sbuf;
            } else {
                i4 = 0;
                char[] cArr5 = new char[i18];
                this.text.getChars(i5, i5 + i18, cArr5, 0);
                cArr2 = cArr5;
            }
            return new BigDecimal(cArr2, i4, i18);
        }
        char[] cArr6 = this.sbuf;
        if (i18 < cArr6.length) {
            this.text.getChars(i5, i5 + i18, cArr6, 0);
            cArr = this.sbuf;
        } else {
            char[] cArr7 = new char[i18];
            this.text.getChars(i5, i5 + i18, cArr7, 0);
            cArr = cArr7;
        }
        try {
            if (i18 <= 9 && !z3) {
                char c12 = cArr[0];
                if (c12 == '-' || c12 == '+') {
                    c4 = '0';
                    i3 = 2;
                    c12 = cArr[1];
                } else {
                    i3 = 1;
                    c4 = '0';
                }
                int i19 = c12 - c4;
                int i20 = 0;
                while (i3 < i18) {
                    char c13 = cArr[i3];
                    if (c13 == '.') {
                        i20 = 1;
                    } else {
                        i19 = (i19 * 10) + (c13 - '0');
                        if (i20 != 0) {
                            i20 *= 10;
                        }
                    }
                    i3++;
                }
                if (c3 == 'F') {
                    float f = i19 / i20;
                    if (z) {
                        f = -f;
                    }
                    return Float.valueOf(f);
                }
                double d = ((double) i19) / ((double) i20);
                if (z) {
                    d = -d;
                }
                return Double.valueOf(d);
            }
            String str = new String(cArr, 0, i18);
            if (c3 == 'F') {
                return Float.valueOf(str);
            }
            return Double.valueOf(Double.parseDouble(str));
        } catch (NumberFormatException e) {
            throw new JSONException(e.getMessage() + ", " + info(), e);
        }
    }

    public final long scanLongValue() {
        boolean z;
        long j;
        this.np = 0;
        if (this.ch == '-') {
            j = Long.MIN_VALUE;
            this.np++;
            int i = this.bp + 1;
            this.bp = i;
            if (i >= this.len) {
                throw new JSONException("syntax error, " + info());
            }
            this.ch = this.text.charAt(i);
            z = true;
        } else {
            z = false;
            j = -9223372036854775807L;
        }
        long j2 = 0;
        while (true) {
            char c = this.ch;
            if (c < '0' || c > '9') {
                break;
            }
            int i2 = c - '0';
            if (j2 < -922337203685477580L) {
                throw new JSONException("error long value, " + j2 + ", " + info());
            }
            long j3 = j2 * 10;
            long j4 = i2;
            if (j3 < j + j4) {
                throw new JSONException("error long value, " + j3 + ", " + info());
            }
            j2 = j3 - j4;
            this.np++;
            int i3 = this.bp + 1;
            this.bp = i3;
            this.ch = i3 >= this.len ? EOI : this.text.charAt(i3);
        }
        return !z ? -j2 : j2;
    }

    /* JADX WARN: Code duplicated, block: B:11:0x002c  */
    /* JADX WARN: Code duplicated, block: B:13:0x0032  */
    /* JADX WARN: Code duplicated, block: B:14:0x0035  */
    /* JADX WARN: Code duplicated, block: B:33:0x0076  */
    /* JADX WARN: Code duplicated, block: B:35:0x007b A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:36:0x007c  */
    /* JADX WARN: Code duplicated, block: B:38:0x0086  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:26:0x005d -> B:8:0x0026). Please report as a decompilation issue!!! */
    public final long longValue() throws NumberFormatException {
        long j;
        boolean z;
        long j2;
        int i;
        char cCharAt;
        int i2 = this.np;
        int i3 = this.sp + i2;
        if (charAt(i2) == '-') {
            j = Long.MIN_VALUE;
            i2++;
            z = true;
        } else {
            j = -9223372036854775807L;
            z = false;
        }
        if (i2 >= i3) {
            j2 = 0;
            if (i2 < i3) {
                i = i2 + 1;
                if (i2 >= this.len) {
                    cCharAt = EOI;
                } else {
                    cCharAt = this.text.charAt(i2);
                }
                if (cCharAt != 'L' || cCharAt == 'S' || cCharAt == 'B') {
                    i2 = i;
                } else {
                    int i4 = cCharAt - '0';
                    if (j2 < -922337203685477580L) {
                        throw new NumberFormatException(numberString());
                    }
                    long j3 = j2 * 10;
                    long j4 = i4;
                    if (j3 < j + j4) {
                        throw new NumberFormatException(numberString());
                    }
                    j2 = j3 - j4;
                }
            }
            if (z) {
                return -j2;
            }
            if (i2 > this.np + 1) {
                return j2;
            }
            throw new NumberFormatException(numberString());
        }
        i = i2 + 1;
        j2 = -(charAt(i2) - '0');
        i2 = i;
        if (i2 < i3) {
            i = i2 + 1;
            if (i2 >= this.len) {
                cCharAt = EOI;
            } else {
                cCharAt = this.text.charAt(i2);
            }
            if (cCharAt != 'L') {
            }
            i2 = i;
        }
        if (z) {
            return -j2;
        }
        if (i2 > this.np + 1) {
            return j2;
        }
        throw new NumberFormatException(numberString());
    }

    public final Number decimalValue(boolean z) {
        char[] cArr;
        boolean z2;
        int i = (this.np + this.sp) - 1;
        char cCharAt = i >= this.len ? EOI : this.text.charAt(i);
        try {
            if (cCharAt == 'F') {
                return Float.valueOf(Float.parseFloat(numberString()));
            }
            if (cCharAt == 'D') {
                return Double.valueOf(Double.parseDouble(numberString()));
            }
            if (z) {
                return decimalValue();
            }
            char cCharAt2 = this.text.charAt((this.np + this.sp) - 1);
            int i2 = this.sp;
            if (cCharAt2 == 'L' || cCharAt2 == 'S' || cCharAt2 == 'B' || cCharAt2 == 'F' || cCharAt2 == 'D') {
                i2--;
            }
            int i3 = this.np;
            int i4 = 0;
            if (i2 < this.sbuf.length) {
                this.text.getChars(i3, i3 + i2, this.sbuf, 0);
                cArr = this.sbuf;
            } else {
                char[] cArr2 = new char[i2];
                this.text.getChars(i3, i3 + i2, cArr2, 0);
                cArr = cArr2;
            }
            if (i2 <= 9 && !this.exp) {
                char c = cArr[0];
                int i5 = 2;
                if (c == '-') {
                    c = cArr[1];
                    z2 = true;
                } else {
                    if (c == '+') {
                        c = cArr[1];
                    } else {
                        i5 = 1;
                    }
                    z2 = false;
                }
                int i6 = c - '0';
                while (i5 < i2) {
                    char c2 = cArr[i5];
                    if (c2 == '.') {
                        i4 = 1;
                    } else {
                        i6 = (i6 * 10) + (c2 - '0');
                        if (i4 != 0) {
                            i4 *= 10;
                        }
                    }
                    i5++;
                }
                double d = ((double) i6) / ((double) i4);
                if (z2) {
                    d = -d;
                }
                return Double.valueOf(d);
            }
            return Double.valueOf(Double.parseDouble(new String(cArr, 0, i2)));
        } catch (NumberFormatException e) {
            throw new JSONException(e.getMessage() + ", " + info());
        }
    }

    public final BigDecimal decimalValue() {
        char cCharAt = this.text.charAt((this.np + this.sp) - 1);
        int i = this.sp;
        if (cCharAt == 'L' || cCharAt == 'S' || cCharAt == 'B' || cCharAt == 'F' || cCharAt == 'D') {
            i--;
        }
        int i2 = this.np;
        char[] cArr = this.sbuf;
        if (i < cArr.length) {
            this.text.getChars(i2, i2 + i, cArr, 0);
            return new BigDecimal(this.sbuf, 0, i);
        }
        char[] cArr2 = new char[i];
        this.text.getChars(i2, i + i2, cArr2, 0);
        return new BigDecimal(cArr2);
    }

    public boolean matchField(long j) {
        char cCharAt = this.ch;
        int i = this.bp + 1;
        int i2 = 1;
        while (cCharAt != '\"' && cCharAt != '\'') {
            if (cCharAt <= ' ' && (cCharAt == ' ' || cCharAt == '\n' || cCharAt == '\r' || cCharAt == '\t' || cCharAt == '\f' || cCharAt == '\b')) {
                int i3 = i2 + 1;
                int i4 = this.bp + i2;
                cCharAt = i4 >= this.len ? EOI : this.text.charAt(i4);
                i2 = i3;
            } else {
                this.fieldHash = 0L;
                this.matchStat = -2;
                return false;
            }
        }
        long j2 = -3750763034362895579L;
        for (int i5 = i; i5 < this.len; i5++) {
            char cCharAt2 = this.text.charAt(i5);
            if (cCharAt2 == cCharAt) {
                i2 += (i5 - i) + 1;
                break;
            }
            j2 = 1099511628211L * (j2 ^ ((long) cCharAt2));
        }
        if (j2 != j) {
            this.matchStat = -2;
            this.fieldHash = j2;
            return false;
        }
        int i6 = i2 + 1;
        int i7 = this.bp + i2;
        char cCharAt3 = i7 >= this.len ? EOI : this.text.charAt(i7);
        while (cCharAt3 != ':') {
            if (cCharAt3 <= ' ' && (cCharAt3 == ' ' || cCharAt3 == '\n' || cCharAt3 == '\r' || cCharAt3 == '\t' || cCharAt3 == '\f' || cCharAt3 == '\b')) {
                int i8 = i6 + 1;
                int i9 = this.bp + i6;
                cCharAt3 = i9 >= this.len ? EOI : this.text.charAt(i9);
                i6 = i8;
            } else {
                throw new JSONException("match feild error expect ':'");
            }
        }
        int i10 = this.bp + i6;
        char cCharAt4 = i10 >= this.len ? EOI : this.text.charAt(i10);
        if (cCharAt4 == '{') {
            this.bp = i10 + 1;
            int i11 = this.bp;
            this.ch = i11 >= this.len ? EOI : this.text.charAt(i11);
            this.token = 12;
        } else if (cCharAt4 == '[') {
            this.bp = i10 + 1;
            int i12 = this.bp;
            this.ch = i12 >= this.len ? EOI : this.text.charAt(i12);
            this.token = 14;
        } else {
            this.bp = i10;
            int i13 = this.bp;
            this.ch = i13 >= this.len ? EOI : this.text.charAt(i13);
            nextToken();
        }
        return true;
    }

    private int matchFieldHash(long j) {
        char cCharAt = this.ch;
        int i = this.bp;
        int i2 = 1;
        while (cCharAt != '\"' && cCharAt != '\'') {
            if (cCharAt == ' ' || cCharAt == '\n' || cCharAt == '\r' || cCharAt == '\t' || cCharAt == '\f' || cCharAt == '\b') {
                int i3 = i2 + 1;
                int i4 = this.bp + i2;
                cCharAt = i4 >= this.len ? EOI : this.text.charAt(i4);
                i2 = i3;
            } else {
                this.fieldHash = 0L;
                this.matchStat = -2;
                return 0;
            }
        }
        long j2 = -3750763034362895579L;
        for (int i5 = this.bp + i2; i5 < this.len; i5++) {
            char cCharAt2 = this.text.charAt(i5);
            if (cCharAt2 == cCharAt) {
                i2 += (i5 - this.bp) - i2;
                break;
            }
            j2 = 1099511628211L * (((long) cCharAt2) ^ j2);
        }
        if (j2 != j) {
            this.fieldHash = j2;
            this.matchStat = -2;
            return 0;
        }
        int i6 = i2 + 1;
        int i7 = this.bp + i6;
        char cCharAt3 = i7 >= this.len ? EOI : this.text.charAt(i7);
        while (cCharAt3 != ':') {
            if (cCharAt3 <= ' ' && (cCharAt3 == ' ' || cCharAt3 == '\n' || cCharAt3 == '\r' || cCharAt3 == '\t' || cCharAt3 == '\f' || cCharAt3 == '\b')) {
                int i8 = i6 + 1;
                int i9 = this.bp + i6;
                cCharAt3 = i9 >= this.len ? EOI : this.text.charAt(i9);
                i6 = i8;
            } else {
                throw new JSONException("match feild error expect ':'");
            }
        }
        return i6 + 1;
    }

    public int scanFieldInt(long j) {
        int i;
        char cCharAt;
        char cCharAt2;
        int i2;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return 0;
        }
        int i3 = iMatchFieldHash + 1;
        int i4 = this.bp + iMatchFieldHash;
        int i5 = this.len;
        char cCharAt3 = EOI;
        char cCharAt4 = i4 >= i5 ? (char) 26 : this.text.charAt(i4);
        boolean z = cCharAt4 == '\"';
        if (z) {
            int i6 = i3 + 1;
            int i7 = this.bp + i3;
            cCharAt4 = i7 >= this.len ? (char) 26 : this.text.charAt(i7);
            i3 = i6;
            z = true;
        }
        boolean z2 = cCharAt4 == '-';
        if (z2) {
            int i8 = i3 + 1;
            int i9 = this.bp + i3;
            cCharAt4 = i9 >= this.len ? (char) 26 : this.text.charAt(i9);
            i3 = i8;
        }
        if (cCharAt4 < '0' || cCharAt4 > '9') {
            this.matchStat = -1;
            return 0;
        }
        int i10 = cCharAt4 - '0';
        while (true) {
            i = i3 + 1;
            int i11 = this.bp + i3;
            cCharAt = i11 >= this.len ? (char) 26 : this.text.charAt(i11);
            if (cCharAt < '0' || cCharAt > '9') {
                break;
            }
            i10 = (i10 * 10) + (cCharAt - '0');
            i3 = i;
        }
        if (cCharAt == '.') {
            this.matchStat = -1;
            return 0;
        }
        if (cCharAt != '\"') {
            cCharAt2 = cCharAt;
            i2 = i;
        } else {
            if (!z) {
                this.matchStat = -1;
                return 0;
            }
            i2 = i + 1;
            int i12 = this.bp + i;
            cCharAt2 = i12 >= this.len ? (char) 26 : this.text.charAt(i12);
        }
        if (i10 < 0) {
            this.matchStat = -1;
            return 0;
        }
        while (cCharAt2 != ',') {
            if (cCharAt2 > ' ' || !(cCharAt2 == ' ' || cCharAt2 == '\n' || cCharAt2 == '\r' || cCharAt2 == '\t' || cCharAt2 == '\f' || cCharAt2 == '\b')) {
                if (cCharAt2 == '}') {
                    int i13 = i2 + 1;
                    char cCharAt5 = charAt(this.bp + i2);
                    if (cCharAt5 == ',') {
                        this.token = 16;
                        this.bp += i13 - 1;
                        int i14 = this.bp + 1;
                        this.bp = i14;
                        if (i14 < this.len) {
                            cCharAt3 = this.text.charAt(i14);
                        }
                        this.ch = cCharAt3;
                    } else if (cCharAt5 == ']') {
                        this.token = 15;
                        this.bp += i13 - 1;
                        int i15 = this.bp + 1;
                        this.bp = i15;
                        if (i15 < this.len) {
                            cCharAt3 = this.text.charAt(i15);
                        }
                        this.ch = cCharAt3;
                    } else if (cCharAt5 == '}') {
                        this.token = 13;
                        this.bp += i13 - 1;
                        int i16 = this.bp + 1;
                        this.bp = i16;
                        if (i16 < this.len) {
                            cCharAt3 = this.text.charAt(i16);
                        }
                        this.ch = cCharAt3;
                    } else if (cCharAt5 == 26) {
                        this.token = 20;
                        this.bp += i13 - 1;
                        this.ch = EOI;
                    } else {
                        this.matchStat = -1;
                        return 0;
                    }
                    this.matchStat = 4;
                    return z2 ? -i10 : i10;
                }
                this.matchStat = -1;
                return 0;
            }
            int i17 = i2 + 1;
            int i18 = this.bp + i2;
            cCharAt2 = i18 >= this.len ? (char) 26 : this.text.charAt(i18);
            i2 = i17;
        }
        this.bp += i2 - 1;
        int i19 = this.bp + 1;
        this.bp = i19;
        if (i19 < this.len) {
            cCharAt3 = this.text.charAt(i19);
        }
        this.ch = cCharAt3;
        this.matchStat = 3;
        this.token = 16;
        return z2 ? -i10 : i10;
    }

    public final int[] scanFieldIntArray(long j) {
        int[] iArr;
        int i;
        boolean z;
        int[] iArr2;
        int i2;
        char cCharAt;
        int i3;
        int i4;
        char cCharAt2;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        int[] iArr3 = null;
        if (iMatchFieldHash == 0) {
            return null;
        }
        int i5 = iMatchFieldHash + 1;
        int i6 = this.bp + iMatchFieldHash;
        byte b = -1;
        if ((i6 >= this.len ? (char) 26 : this.text.charAt(i6)) != '[') {
            this.matchStat = -1;
            return null;
        }
        int i7 = i5 + 1;
        int i8 = this.bp + i5;
        char cCharAt3 = i8 >= this.len ? (char) 26 : this.text.charAt(i8);
        int[] iArr4 = new int[16];
        if (cCharAt3 != ']') {
            iArr = iArr4;
            int i9 = 0;
            while (true) {
                if (cCharAt3 == '-') {
                    i = i7 + 1;
                    int i10 = this.bp + i7;
                    cCharAt3 = i10 >= this.len ? (char) 26 : this.text.charAt(i10);
                    z = true;
                } else {
                    i = i7;
                    z = false;
                }
                if (cCharAt3 < '0') {
                    iArr2 = iArr3;
                } else if (cCharAt3 <= '9') {
                    int i11 = cCharAt3 - '0';
                    while (true) {
                        i2 = i + 1;
                        int i12 = this.bp + i;
                        cCharAt = i12 >= this.len ? (char) 26 : this.text.charAt(i12);
                        if (cCharAt < '0' || cCharAt > '9') {
                            break;
                        }
                        i11 = (i11 * 10) + (cCharAt - '0');
                        i = i2;
                    }
                    if (i9 >= iArr.length) {
                        int[] iArr5 = new int[(iArr.length * 3) / 2];
                        System.arraycopy(iArr, 0, iArr5, 0, i9);
                        iArr = iArr5;
                    }
                    i3 = i9 + 1;
                    if (z) {
                        i11 = -i11;
                    }
                    iArr[i9] = i11;
                    if (cCharAt == ',') {
                        int i13 = i2 + 1;
                        int i14 = this.bp + i2;
                        cCharAt = i14 >= this.len ? (char) 26 : this.text.charAt(i14);
                        i2 = i13;
                    } else if (cCharAt == ']') {
                        i4 = i2 + 1;
                        int i15 = this.bp + i2;
                        if (i15 < this.len) {
                            cCharAt2 = this.text.charAt(i15);
                            break;
                        }
                        cCharAt2 = 26;
                        break;
                    }
                    i9 = i3;
                    iArr3 = null;
                    i7 = i2;
                    char c = cCharAt;
                    b = -1;
                    cCharAt3 = c;
                } else {
                    iArr2 = null;
                }
                this.matchStat = b;
                return iArr2;
            }
        }
        int i16 = i7 + 1;
        int i17 = this.bp + i7;
        cCharAt2 = i17 >= this.len ? (char) 26 : this.text.charAt(i17);
        i3 = 0;
        i4 = i16;
        iArr = iArr4;
        if (i3 != iArr.length) {
            int[] iArr6 = new int[i3];
            System.arraycopy(iArr, 0, iArr6, 0, i3);
            iArr = iArr6;
        }
        if (cCharAt2 == ',') {
            this.bp += i4 - 1;
            next();
            this.matchStat = 3;
            this.token = 16;
            return iArr;
        }
        if (cCharAt2 == '}') {
            int i18 = i4 + 1;
            char cCharAt4 = charAt(this.bp + i4);
            if (cCharAt4 == ',') {
                this.token = 16;
                this.bp += i18 - 1;
                next();
            } else if (cCharAt4 == ']') {
                this.token = 15;
                this.bp += i18 - 1;
                next();
            } else if (cCharAt4 == '}') {
                this.token = 13;
                this.bp += i18 - 1;
                next();
            } else if (cCharAt4 == 26) {
                this.bp += i18 - 1;
                this.token = 20;
                this.ch = EOI;
            } else {
                this.matchStat = -1;
                return null;
            }
            this.matchStat = 4;
            return iArr;
        }
        this.matchStat = -1;
        return null;
    }

    public long scanFieldLong(long j) {
        int i;
        char cCharAt;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return 0L;
        }
        int i2 = iMatchFieldHash + 1;
        int i3 = this.bp + iMatchFieldHash;
        char cCharAt2 = i3 >= this.len ? EOI : this.text.charAt(i3);
        boolean z = cCharAt2 == '\"';
        if (z) {
            int i4 = i2 + 1;
            int i5 = this.bp + i2;
            cCharAt2 = i5 >= this.len ? EOI : this.text.charAt(i5);
            i2 = i4;
        }
        boolean z2 = cCharAt2 == '-';
        if (z2) {
            int i6 = i2 + 1;
            int i7 = this.bp + i2;
            cCharAt2 = i7 >= this.len ? EOI : this.text.charAt(i7);
            i2 = i6;
        }
        if (cCharAt2 < '0' || cCharAt2 > '9') {
            this.matchStat = -1;
            return 0L;
        }
        long j2 = cCharAt2 - '0';
        while (true) {
            i = i2 + 1;
            int i8 = this.bp + i2;
            cCharAt = i8 >= this.len ? EOI : this.text.charAt(i8);
            if (cCharAt < '0' || cCharAt > '9') {
                break;
            }
            j2 = (j2 * 10) + ((long) (cCharAt - '0'));
            i2 = i;
        }
        if (cCharAt == '.') {
            this.matchStat = -1;
            return 0L;
        }
        if (cCharAt == '\"') {
            if (!z) {
                this.matchStat = -1;
                return 0L;
            }
            int i9 = i + 1;
            int i10 = this.bp + i;
            cCharAt = i10 >= this.len ? EOI : this.text.charAt(i10);
            i = i9;
        }
        if (j2 < 0) {
            this.matchStat = -1;
            return 0L;
        }
        if (cCharAt == ',') {
            this.bp += i - 1;
            int i11 = this.bp + 1;
            this.bp = i11;
            this.ch = i11 >= this.len ? EOI : this.text.charAt(i11);
            this.matchStat = 3;
            this.token = 16;
            return z2 ? -j2 : j2;
        }
        if (cCharAt == '}') {
            int i12 = i + 1;
            char cCharAt3 = charAt(this.bp + i);
            if (cCharAt3 == ',') {
                this.token = 16;
                this.bp += i12 - 1;
                int i13 = this.bp + 1;
                this.bp = i13;
                this.ch = i13 >= this.len ? EOI : this.text.charAt(i13);
            } else if (cCharAt3 == ']') {
                this.token = 15;
                this.bp += i12 - 1;
                int i14 = this.bp + 1;
                this.bp = i14;
                this.ch = i14 >= this.len ? EOI : this.text.charAt(i14);
            } else if (cCharAt3 == '}') {
                this.token = 13;
                this.bp += i12 - 1;
                int i15 = this.bp + 1;
                this.bp = i15;
                this.ch = i15 >= this.len ? EOI : this.text.charAt(i15);
            } else if (cCharAt3 == 26) {
                this.token = 20;
                this.bp += i12 - 1;
                this.ch = EOI;
            } else {
                this.matchStat = -1;
                return 0L;
            }
            this.matchStat = 4;
            return z2 ? -j2 : j2;
        }
        this.matchStat = -1;
        return 0L;
    }

    public String scanFieldString(long j) {
        String str;
        boolean z;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return null;
        }
        int i = iMatchFieldHash + 1;
        int i2 = this.bp + iMatchFieldHash;
        if (i2 >= this.len) {
            throw new JSONException("unclosed str, " + info());
        }
        if (this.text.charAt(i2) != '\"') {
            this.matchStat = -1;
            return this.stringDefaultValue;
        }
        int i3 = this.bp + i;
        int iIndexOf = this.text.indexOf(34, i3);
        if (iIndexOf == -1) {
            throw new JSONException("unclosed str, " + info());
        }
        if (V6) {
            str = this.text.substring(i3, iIndexOf);
        } else {
            int i4 = iIndexOf - i3;
            str = new String(sub_chars(this.bp + i, i4), 0, i4);
        }
        if (str.indexOf(92) != -1) {
            boolean z2 = false;
            while (true) {
                int i5 = iIndexOf - 1;
                z = z2;
                int i6 = 0;
                while (i5 >= 0 && this.text.charAt(i5) == '\\') {
                    i6++;
                    i5--;
                    z = true;
                }
                if (i6 % 2 == 0) {
                    break;
                }
                iIndexOf = this.text.indexOf(34, iIndexOf + 1);
                z2 = z;
            }
            int i7 = iIndexOf - i3;
            char[] cArrSub_chars = sub_chars(this.bp + i, i7);
            if (z) {
                str = readString(cArrSub_chars, i7);
            } else {
                str = new String(cArrSub_chars, 0, i7);
                if (str.indexOf(92) != -1) {
                    str = readString(cArrSub_chars, i7);
                }
            }
        }
        int i8 = iIndexOf + 1;
        int i9 = this.len;
        char cCharAt = EOI;
        char cCharAt2 = i8 >= i9 ? (char) 26 : this.text.charAt(i8);
        if (cCharAt2 == ',') {
            this.bp = i8;
            int i10 = this.bp + 1;
            this.bp = i10;
            if (i10 < this.len) {
                cCharAt = this.text.charAt(i10);
            }
            this.ch = cCharAt;
            this.matchStat = 3;
            this.token = 16;
            return str;
        }
        if (cCharAt2 == '}') {
            int i11 = i8 + 1;
            char cCharAt3 = i11 >= this.len ? (char) 26 : this.text.charAt(i11);
            if (cCharAt3 == ',') {
                this.token = 16;
                this.bp = i11;
                next();
            } else if (cCharAt3 == ']') {
                this.token = 15;
                this.bp = i11;
                next();
            } else if (cCharAt3 == '}') {
                this.token = 13;
                this.bp = i11;
                next();
            } else if (cCharAt3 == 26) {
                this.token = 20;
                this.bp = i11;
                this.ch = EOI;
            } else {
                this.matchStat = -1;
                return this.stringDefaultValue;
            }
            this.matchStat = 4;
            return str;
        }
        this.matchStat = -1;
        return this.stringDefaultValue;
    }

    public Date scanFieldDate(long j) {
        int i;
        char cCharAt;
        char cCharAt2;
        int i2;
        Date date;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return null;
        }
        int i3 = this.bp;
        char c = this.ch;
        int i4 = iMatchFieldHash + 1;
        int i5 = iMatchFieldHash + i3;
        int i6 = this.len;
        char cCharAt3 = EOI;
        char cCharAt4 = i5 >= i6 ? (char) 26 : this.text.charAt(i5);
        if (cCharAt4 == '\"') {
            int i7 = this.bp;
            int i8 = i7 + i4;
            int i9 = i4 + 1;
            int i10 = i7 + i4;
            if (i10 < this.len) {
                this.text.charAt(i10);
            }
            int iIndexOf = this.text.indexOf(34, this.bp + i9);
            if (iIndexOf == -1) {
                throw new JSONException("unclosed str");
            }
            int i11 = iIndexOf - i8;
            this.bp = i8;
            if (scanISO8601DateIfMatch(false, i11)) {
                date = this.calendar.getTime();
                int i12 = i9 + i11;
                i2 = i12 + 1;
                cCharAt2 = charAt(i12 + i3);
                this.bp = i3;
            } else {
                this.bp = i3;
                this.matchStat = -1;
                return null;
            }
        } else {
            if (cCharAt4 < '0' || cCharAt4 > '9') {
                this.matchStat = -1;
                return null;
            }
            long j2 = cCharAt4 - '0';
            while (true) {
                i = i4 + 1;
                int i13 = this.bp + i4;
                cCharAt = i13 >= this.len ? (char) 26 : this.text.charAt(i13);
                if (cCharAt < '0' || cCharAt > '9') {
                    break;
                }
                j2 = (j2 * 10) + ((long) (cCharAt - '0'));
                i4 = i;
            }
            if (cCharAt == '.') {
                this.matchStat = -1;
                return null;
            }
            if (cCharAt == '\"') {
                int i14 = i + 1;
                int i15 = this.bp + i;
                cCharAt2 = i15 >= this.len ? (char) 26 : this.text.charAt(i15);
                i2 = i14;
            } else {
                cCharAt2 = cCharAt;
                i2 = i;
            }
            if (j2 < 0) {
                this.matchStat = -1;
                return null;
            }
            date = new Date(j2);
        }
        if (cCharAt2 == ',') {
            this.bp += i2 - 1;
            int i16 = this.bp + 1;
            this.bp = i16;
            if (i16 < this.len) {
                cCharAt3 = this.text.charAt(i16);
            }
            this.ch = cCharAt3;
            this.matchStat = 3;
            this.token = 16;
            return date;
        }
        if (cCharAt2 == '}') {
            int i17 = i2 + 1;
            char cCharAt5 = charAt(this.bp + i2);
            if (cCharAt5 == ',') {
                this.token = 16;
                this.bp += i17 - 1;
                int i18 = this.bp + 1;
                this.bp = i18;
                if (i18 < this.len) {
                    cCharAt3 = this.text.charAt(i18);
                }
                this.ch = cCharAt3;
            } else if (cCharAt5 == ']') {
                this.token = 15;
                this.bp += i17 - 1;
                int i19 = this.bp + 1;
                this.bp = i19;
                if (i19 < this.len) {
                    cCharAt3 = this.text.charAt(i19);
                }
                this.ch = cCharAt3;
            } else if (cCharAt5 == '}') {
                this.token = 13;
                this.bp += i17 - 1;
                int i20 = this.bp + 1;
                this.bp = i20;
                if (i20 < this.len) {
                    cCharAt3 = this.text.charAt(i20);
                }
                this.ch = cCharAt3;
            } else if (cCharAt5 == 26) {
                this.token = 20;
                this.bp += i17 - 1;
                this.ch = EOI;
            } else {
                this.bp = i3;
                this.ch = c;
                this.matchStat = -1;
                return null;
            }
            this.matchStat = 4;
            return date;
        }
        this.bp = i3;
        this.ch = c;
        this.matchStat = -1;
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0097  */
    /* JADX WARN: Code duplicated, block: B:34:0x0099  */
    /* JADX WARN: Code duplicated, block: B:62:0x00f3  */
    /* JADX WARN: Code duplicated, block: B:64:0x00fe  */
    /* JADX WARN: Code duplicated, block: B:67:0x0110  */
    /* JADX WARN: Code duplicated, block: B:69:0x0119  */
    /* JADX WARN: Code duplicated, block: B:71:0x011d  */
    /* JADX WARN: Code duplicated, block: B:74:0x0131  */
    /* JADX WARN: Code duplicated, block: B:76:0x013a A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:77:0x013c  */
    /* JADX WARN: Code duplicated, block: B:80:0x014e  */
    /* JADX WARN: Code duplicated, block: B:82:0x0157 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:83:0x0159  */
    /* JADX WARN: Code duplicated, block: B:86:0x0168  */
    /* JADX WARN: Code duplicated, block: B:88:0x016b  */
    public boolean scanFieldBoolean(long j) {
        int i;
        boolean z;
        int i2;
        int i3;
        int i4;
        char cCharAt;
        char cCharAt2;
        int i5;
        char cCharAt3;
        int i6;
        int i7;
        int i8;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return false;
        }
        if (!this.text.startsWith("false", this.bp + iMatchFieldHash)) {
            if (this.text.startsWith("true", this.bp + iMatchFieldHash)) {
                i = iMatchFieldHash + 4;
            } else if (this.text.startsWith("\"false\"", this.bp + iMatchFieldHash)) {
                i = iMatchFieldHash + 7;
            } else if (this.text.startsWith("\"true\"", this.bp + iMatchFieldHash)) {
                i = iMatchFieldHash + 6;
            } else if (this.text.charAt(this.bp + iMatchFieldHash) == '1') {
                i = iMatchFieldHash + 1;
            } else if (this.text.charAt(this.bp + iMatchFieldHash) == '0') {
                i = iMatchFieldHash + 1;
            } else if (this.text.startsWith("\"1\"", this.bp + iMatchFieldHash)) {
                i = iMatchFieldHash + 3;
            } else {
                if (!this.text.startsWith("\"0\"", this.bp + iMatchFieldHash)) {
                    this.matchStat = -1;
                    return false;
                }
                i = iMatchFieldHash + 3;
            }
            z = true;
            i2 = i + 1;
            i3 = this.bp + i;
            i4 = this.len;
            cCharAt = EOI;
            if (i3 >= i4) {
                cCharAt2 = 26;
            } else {
                cCharAt2 = this.text.charAt(i3);
            }
            while (cCharAt2 != ',') {
                if (cCharAt2 != '}' || (cCharAt2 != ' ' && cCharAt2 != '\n' && cCharAt2 != '\r' && cCharAt2 != '\t' && cCharAt2 != '\f' && cCharAt2 != '\b')) {
                    break;
                    if (cCharAt2 == '}') {
                        i5 = i2 + 1;
                        cCharAt3 = charAt(this.bp + i2);
                        if (cCharAt3 == ',') {
                            this.token = 16;
                            this.bp += i5 - 1;
                            i8 = this.bp + 1;
                            this.bp = i8;
                            if (i8 < this.len) {
                                cCharAt = this.text.charAt(i8);
                            }
                            this.ch = cCharAt;
                        } else if (cCharAt3 == ']') {
                            this.token = 15;
                            this.bp += i5 - 1;
                            i7 = this.bp + 1;
                            this.bp = i7;
                            if (i7 < this.len) {
                                cCharAt = this.text.charAt(i7);
                            }
                            this.ch = cCharAt;
                        } else if (cCharAt3 == '}') {
                            this.token = 13;
                            this.bp += i5 - 1;
                            i6 = this.bp + 1;
                            this.bp = i6;
                            if (i6 < this.len) {
                                cCharAt = this.text.charAt(i6);
                            }
                            this.ch = cCharAt;
                        } else if (cCharAt3 == 26) {
                            this.token = 20;
                            this.bp += i5 - 1;
                            this.ch = EOI;
                        } else {
                            this.matchStat = -1;
                            return false;
                        }
                        this.matchStat = 4;
                        return z;
                    }
                    this.matchStat = -1;
                    return false;
                }
                int i9 = i2 + 1;
                int i10 = this.bp + i2;
                cCharAt2 = i10 >= this.len ? (char) 26 : this.text.charAt(i10);
                i2 = i9;
            }
            this.bp += i2 - 1;
            int i11 = this.bp + 1;
            this.bp = i11;
            if (i11 < this.len) {
                cCharAt = this.text.charAt(i11);
            }
            this.ch = cCharAt;
            this.matchStat = 3;
            this.token = 16;
            return z;
        }
        i = iMatchFieldHash + 5;
        z = false;
        i2 = i + 1;
        i3 = this.bp + i;
        i4 = this.len;
        cCharAt = EOI;
        if (i3 >= i4) {
            cCharAt2 = 26;
        } else {
            cCharAt2 = this.text.charAt(i3);
        }
        while (true) {
            if (cCharAt2 != '}') {
                break;
            }
            i2 = i9;
        }
        if (cCharAt2 == '}') {
            i5 = i2 + 1;
            cCharAt3 = charAt(this.bp + i2);
            if (cCharAt3 == ',') {
                this.token = 16;
                this.bp += i5 - 1;
                i8 = this.bp + 1;
                this.bp = i8;
                if (i8 < this.len) {
                    cCharAt = this.text.charAt(i8);
                }
                this.ch = cCharAt;
            } else if (cCharAt3 == ']') {
                this.token = 15;
                this.bp += i5 - 1;
                i7 = this.bp + 1;
                this.bp = i7;
                if (i7 < this.len) {
                    cCharAt = this.text.charAt(i7);
                }
                this.ch = cCharAt;
            } else if (cCharAt3 == '}') {
                this.token = 13;
                this.bp += i5 - 1;
                i6 = this.bp + 1;
                this.bp = i6;
                if (i6 < this.len) {
                    cCharAt = this.text.charAt(i6);
                }
                this.ch = cCharAt;
            } else if (cCharAt3 == 26) {
                this.token = 20;
                this.bp += i5 - 1;
                this.ch = EOI;
            } else {
                this.matchStat = -1;
                return false;
            }
            this.matchStat = 4;
            return z;
        }
        this.matchStat = -1;
        return false;
    }

    public final float scanFieldFloat(long j) {
        int i;
        char cCharAt;
        int i2;
        float f;
        int i3;
        char cCharAt2;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return 0.0f;
        }
        int i4 = iMatchFieldHash + 1;
        char cCharAt3 = charAt(this.bp + iMatchFieldHash);
        int i5 = (this.bp + i4) - 1;
        boolean z = cCharAt3 == '-';
        if (z) {
            cCharAt3 = charAt(this.bp + i4);
            i4++;
        }
        if (cCharAt3 >= '0' && cCharAt3 <= '9') {
            int i6 = cCharAt3 - '0';
            while (true) {
                i = i4 + 1;
                cCharAt = charAt(this.bp + i4);
                if (cCharAt < '0' || cCharAt > '9') {
                    break;
                }
                i6 = (i6 * 10) + (cCharAt - '0');
                i4 = i;
            }
            if (cCharAt == '.') {
                int i7 = i + 1;
                char cCharAt4 = charAt(this.bp + i);
                if (cCharAt4 < '0' || cCharAt4 > '9') {
                    this.matchStat = -1;
                    return 0.0f;
                }
                i6 = (i6 * 10) + (cCharAt4 - '0');
                int i8 = 10;
                while (true) {
                    i3 = i7 + 1;
                    cCharAt2 = charAt(this.bp + i7);
                    if (cCharAt2 < '0' || cCharAt2 > '9') {
                        break;
                    }
                    i6 = (i6 * 10) + (cCharAt2 - '0');
                    i8 *= 10;
                    i7 = i3;
                }
                i = i3;
                i2 = i8;
                cCharAt = cCharAt2;
            } else {
                i2 = 1;
            }
            boolean z2 = cCharAt == 'e' || cCharAt == 'E';
            if (z2) {
                int i9 = i + 1;
                cCharAt = charAt(this.bp + i);
                if (cCharAt == '+' || cCharAt == '-') {
                    int i10 = i9 + 1;
                    cCharAt = charAt(this.bp + i9);
                    i = i10;
                } else {
                    i = i9;
                }
                while (cCharAt >= '0' && cCharAt <= '9') {
                    int i11 = i + 1;
                    cCharAt = charAt(this.bp + i);
                    i = i11;
                }
            }
            int i12 = ((this.bp + i) - i5) - 1;
            if (z2 || i12 >= 10) {
                f = Float.parseFloat(subString(i5, i12));
            } else {
                f = i6 / i2;
                if (z) {
                    f = -f;
                }
            }
            if (cCharAt == ',') {
                this.bp += i - 1;
                next();
                this.matchStat = 3;
                this.token = 16;
                return f;
            }
            if (cCharAt == '}') {
                int i13 = i + 1;
                char cCharAt5 = charAt(this.bp + i);
                if (cCharAt5 == ',') {
                    this.token = 16;
                    this.bp += i13 - 1;
                    next();
                } else if (cCharAt5 == ']') {
                    this.token = 15;
                    this.bp += i13 - 1;
                    next();
                } else if (cCharAt5 == '}') {
                    this.token = 13;
                    this.bp += i13 - 1;
                    next();
                } else if (cCharAt5 == 26) {
                    this.bp += i13 - 1;
                    this.token = 20;
                    this.ch = EOI;
                } else {
                    this.matchStat = -1;
                    return 0.0f;
                }
                this.matchStat = 4;
                return f;
            }
            this.matchStat = -1;
            return 0.0f;
        }
        this.matchStat = -1;
        return 0.0f;
    }

    /* JADX WARN: Code duplicated, block: B:82:0x0109 A[PHI: r6
  0x0109: PHI (r6v22 int) = (r6v21 int), (r6v26 int) binds: [B:81:0x0107, B:88:0x0121] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:86:0x0117 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:90:0x0124  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:84:0x0112 -> B:85:0x0115). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final float[] scanFieldFloatArray(long r19) {
        /*
            Method dump skipped, instruction units count: 538
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.JSONLexer.scanFieldFloatArray(long):float[]");
    }

    /* JADX WARN: Code duplicated, block: B:86:0x0127 A[PHI: r6
  0x0127: PHI (r6v28 int) = (r6v27 int), (r6v32 int) binds: [B:85:0x0125, B:92:0x013f] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:90:0x0135 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:94:0x0142  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:88:0x0130 -> B:89:0x0133). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final float[][] scanFieldFloatArray2(long r21) {
        /*
            Method dump skipped, instruction units count: 676
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.JSONLexer.scanFieldFloatArray2(long):float[][]");
    }

    public final double scanFieldDouble(long j) {
        int i;
        char cCharAt;
        char cCharAt2;
        int i2;
        double d;
        int i3;
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return 0.0d;
        }
        int i4 = iMatchFieldHash + 1;
        char cCharAt3 = charAt(this.bp + iMatchFieldHash);
        int i5 = (this.bp + i4) - 1;
        boolean z = cCharAt3 == '-';
        if (z) {
            cCharAt3 = charAt(this.bp + i4);
            i4++;
        }
        if (cCharAt3 >= '0' && cCharAt3 <= '9') {
            int i6 = cCharAt3 - '0';
            while (true) {
                i = i4 + 1;
                cCharAt = charAt(this.bp + i4);
                if (cCharAt < '0' || cCharAt > '9') {
                    break;
                }
                i6 = (i6 * 10) + (cCharAt - '0');
                i4 = i;
            }
            if (cCharAt == '.') {
                int i7 = i + 1;
                char cCharAt4 = charAt(this.bp + i);
                if (cCharAt4 < '0' || cCharAt4 > '9') {
                    this.matchStat = -1;
                    return 0.0d;
                }
                i6 = (i6 * 10) + (cCharAt4 - '0');
                i2 = 10;
                while (true) {
                    i3 = i7 + 1;
                    cCharAt2 = charAt(this.bp + i7);
                    if (cCharAt2 < '0' || cCharAt2 > '9') {
                        break;
                    }
                    i6 = (i6 * 10) + (cCharAt2 - '0');
                    i2 *= 10;
                    i7 = i3;
                }
                i = i3;
            } else {
                cCharAt2 = cCharAt;
                i2 = 1;
            }
            boolean z2 = cCharAt2 == 'e' || cCharAt2 == 'E';
            if (z2) {
                int i8 = i + 1;
                char cCharAt5 = charAt(this.bp + i);
                if (cCharAt5 == '+' || cCharAt5 == '-') {
                    int i9 = i8 + 1;
                    cCharAt2 = charAt(this.bp + i8);
                    i = i9;
                } else {
                    i = i8;
                    cCharAt2 = cCharAt5;
                }
                while (cCharAt2 >= '0' && cCharAt2 <= '9') {
                    int i10 = i + 1;
                    cCharAt2 = charAt(this.bp + i);
                    i = i10;
                }
            }
            int i11 = ((this.bp + i) - i5) - 1;
            if (z2 || i11 >= 10) {
                d = Double.parseDouble(subString(i5, i11));
            } else {
                d = ((double) i6) / ((double) i2);
                if (z) {
                    d = -d;
                }
            }
            if (cCharAt2 == ',') {
                this.bp += i - 1;
                next();
                this.matchStat = 3;
                this.token = 16;
                return d;
            }
            if (cCharAt2 == '}') {
                int i12 = i + 1;
                char cCharAt6 = charAt(this.bp + i);
                if (cCharAt6 == ',') {
                    this.token = 16;
                    this.bp += i12 - 1;
                    next();
                } else if (cCharAt6 == ']') {
                    this.token = 15;
                    this.bp += i12 - 1;
                    next();
                } else if (cCharAt6 == '}') {
                    this.token = 13;
                    this.bp += i12 - 1;
                    next();
                } else if (cCharAt6 == 26) {
                    this.bp += i12 - 1;
                    this.token = 20;
                    this.ch = EOI;
                } else {
                    this.matchStat = -1;
                    return 0.0d;
                }
                this.matchStat = 4;
                return d;
            }
            this.matchStat = -1;
            return 0.0d;
        }
        this.matchStat = -1;
        return 0.0d;
    }

    /* JADX WARN: Code duplicated, block: B:82:0x0109 A[PHI: r6
  0x0109: PHI (r6v22 int) = (r6v21 int), (r6v26 int) binds: [B:81:0x0107, B:88:0x0121] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:86:0x0117 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:90:0x0124  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:84:0x0112 -> B:85:0x0115). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final double[] scanFieldDoubleArray(long r19) {
        /*
            Method dump skipped, instruction units count: 538
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.JSONLexer.scanFieldDoubleArray(long):double[]");
    }

    /* JADX WARN: Code duplicated, block: B:85:0x0126 A[PHI: r6
  0x0126: PHI (r6v28 int) = (r6v27 int), (r6v32 int) binds: [B:84:0x0124, B:91:0x013e] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:89:0x0134 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:93:0x0141  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:87:0x012f -> B:88:0x0132). Please report as a decompilation issue!!! */
    /*  JADX ERROR: JadxOverflowException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxOverflowException: Regions stack size limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        */
    public final double[][] scanFieldDoubleArray2(long r21) {
        /*
            Method dump skipped, instruction units count: 678
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.JSONLexer.scanFieldDoubleArray2(long):double[][]");
    }

    public long scanFieldSymbol(long j) {
        this.matchStat = 0;
        int iMatchFieldHash = matchFieldHash(j);
        if (iMatchFieldHash == 0) {
            return 0L;
        }
        int i = iMatchFieldHash + 1;
        int i2 = this.bp + iMatchFieldHash;
        int i3 = this.len;
        char cCharAt = EOI;
        if ((i2 >= i3 ? (char) 26 : this.text.charAt(i2)) != '\"') {
            this.matchStat = -1;
            return 0L;
        }
        long j2 = -3750763034362895579L;
        int i4 = this.bp;
        while (true) {
            int i5 = i + 1;
            int i6 = this.bp + i;
            char cCharAt2 = i6 >= this.len ? (char) 26 : this.text.charAt(i6);
            if (cCharAt2 == '\"') {
                int i7 = i5 + 1;
                int i8 = this.bp + i5;
                char cCharAt3 = i8 >= this.len ? (char) 26 : this.text.charAt(i8);
                if (cCharAt3 == ',') {
                    this.bp += i7 - 1;
                    int i9 = this.bp + 1;
                    this.bp = i9;
                    if (i9 < this.len) {
                        cCharAt = this.text.charAt(i9);
                    }
                    this.ch = cCharAt;
                    this.matchStat = 3;
                    return j2;
                }
                if (cCharAt3 == '}') {
                    int i10 = i7 + 1;
                    int i11 = this.bp + i7;
                    char cCharAt4 = i11 >= this.len ? (char) 26 : this.text.charAt(i11);
                    if (cCharAt4 == ',') {
                        this.token = 16;
                        this.bp += i10 - 1;
                        next();
                    } else if (cCharAt4 == ']') {
                        this.token = 15;
                        this.bp += i10 - 1;
                        next();
                    } else if (cCharAt4 == '}') {
                        this.token = 13;
                        this.bp += i10 - 1;
                        next();
                    } else if (cCharAt4 == 26) {
                        this.token = 20;
                        this.bp += i10 - 1;
                        this.ch = EOI;
                    } else {
                        this.matchStat = -1;
                        return 0L;
                    }
                    this.matchStat = 4;
                    return j2;
                }
                this.matchStat = -1;
                return 0L;
            }
            j2 = (j2 ^ ((long) cCharAt2)) * 1099511628211L;
            if (cCharAt2 == '\\') {
                this.matchStat = -1;
                return 0L;
            }
            i = i5;
        }
    }

    public boolean scanISO8601DateIfMatch(boolean z) {
        return scanISO8601DateIfMatch(z, this.len - this.bp);
    }

    /* JADX WARN: Code duplicated, block: B:122:0x0225 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:123:0x0226  */
    /* JADX WARN: Code duplicated, block: B:168:0x035b A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:169:0x035c  */
    /* JADX WARN: Code duplicated, block: B:171:0x037b  */
    /* JADX WARN: Code duplicated, block: B:185:0x03a9  */
    /* JADX WARN: Code duplicated, block: B:218:0x043d  */
    /* JADX WARN: Code duplicated, block: B:225:0x0460 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:226:0x0462  */
    /* JADX WARN: Code duplicated, block: B:228:0x0471 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:229:0x0472  */
    /* JADX WARN: Code duplicated, block: B:230:0x0475  */
    /* JADX WARN: Code duplicated, block: B:240:0x04a2  */
    /* JADX WARN: Code duplicated, block: B:246:0x04cc  */
    public boolean scanISO8601DateIfMatch(boolean z, int i) {
        char cCharAt;
        char c;
        char c2;
        char c3;
        int i2;
        int i3;
        int i4;
        char c4;
        char cCharAt2;
        int i5;
        char cCharAt3;
        int i6;
        char cCharAt4;
        char cCharAt5;
        char cCharAt6;
        char cCharAt7;
        char cCharAt8;
        char cCharAt9;
        char cCharAt10;
        String[] availableIDs;
        int i7;
        char cCharAt11;
        int i8;
        int i9;
        char cCharAt12;
        char cCharAt13;
        char cCharAt14;
        char cCharAt15;
        int i10;
        char cCharAt16;
        char cCharAt17;
        char cCharAt18;
        char cCharAt19;
        if (!z && i > 13) {
            char cCharAt20 = charAt(this.bp);
            char cCharAt21 = charAt(this.bp + 1);
            char cCharAt22 = charAt(this.bp + 2);
            char cCharAt23 = charAt(this.bp + 3);
            char cCharAt24 = charAt(this.bp + 4);
            char cCharAt25 = charAt(this.bp + 5);
            char cCharAt26 = charAt((this.bp + i) - 1);
            char cCharAt27 = charAt((this.bp + i) - 2);
            if (cCharAt20 == '/' && cCharAt21 == 'D' && cCharAt22 == 'a' && cCharAt23 == 't' && cCharAt24 == 'e' && cCharAt25 == '(' && cCharAt26 == '/' && cCharAt27 == ')') {
                int i11 = -1;
                for (int i12 = 6; i12 < i; i12++) {
                    char cCharAt28 = charAt(this.bp + i12);
                    if (cCharAt28 != '+') {
                        if (cCharAt28 < '0' || cCharAt28 > '9') {
                            break;
                        }
                    } else {
                        i11 = i12;
                    }
                }
                if (i11 == -1) {
                    return false;
                }
                int i13 = this.bp + 6;
                long j = Long.parseLong(subString(i13, i11 - i13));
                this.calendar = Calendar.getInstance(this.timeZone, this.locale);
                this.calendar.setTimeInMillis(j);
                this.token = 5;
                return true;
            }
        }
        if (i == 8 || i == 14 || ((i == 16 && ((cCharAt19 = charAt(this.bp + 10)) == 'T' || cCharAt19 == ' ')) || (i == 17 && charAt(this.bp + 6) != '-'))) {
            int i14 = 0;
            if (z) {
                return false;
            }
            char cCharAt29 = charAt(this.bp);
            char cCharAt30 = charAt(this.bp + 1);
            char cCharAt31 = charAt(this.bp + 2);
            char cCharAt32 = charAt(this.bp + 3);
            char cCharAt33 = charAt(this.bp + 4);
            char cCharAt34 = charAt(this.bp + 5);
            char cCharAt35 = charAt(this.bp + 6);
            char cCharAt36 = charAt(this.bp + 7);
            char cCharAt37 = charAt(this.bp + 8);
            boolean z2 = cCharAt33 == '-' && cCharAt36 == '-';
            boolean z3 = z2 && i == 16;
            boolean z4 = z2 && i == 17;
            if (z4 || z3) {
                cCharAt = charAt(this.bp + 9);
                c = cCharAt34;
                c2 = cCharAt35;
                c3 = cCharAt37;
            } else {
                c = cCharAt33;
                c2 = cCharAt34;
                c3 = cCharAt35;
                cCharAt = cCharAt36;
            }
            if (!checkDate(cCharAt29, cCharAt30, cCharAt31, cCharAt32, c, c2, c3, cCharAt)) {
                return false;
            }
            setCalendar(cCharAt29, cCharAt30, cCharAt31, cCharAt32, c, c2, c3, cCharAt);
            if (i != 8) {
                char cCharAt38 = charAt(this.bp + 9);
                char cCharAt39 = charAt(this.bp + 10);
                char cCharAt40 = charAt(this.bp + 11);
                char cCharAt41 = charAt(this.bp + 12);
                char cCharAt42 = charAt(this.bp + 13);
                if ((z4 && cCharAt39 == 'T' && cCharAt42 == ':' && charAt(this.bp + 16) == 'Z') || (z3 && ((cCharAt39 == ' ' || cCharAt39 == 'T') && cCharAt42 == ':'))) {
                    cCharAt39 = charAt(this.bp + 14);
                    cCharAt2 = charAt(this.bp + 15);
                    cCharAt38 = cCharAt41;
                    c4 = '0';
                    cCharAt41 = '0';
                } else {
                    c4 = cCharAt42;
                    cCharAt2 = cCharAt40;
                    cCharAt40 = cCharAt37;
                }
                if (!checkTime(cCharAt40, cCharAt38, cCharAt39, cCharAt2, cCharAt41, c4)) {
                    return false;
                }
                if (i != 17 || z4) {
                    i4 = 0;
                } else {
                    char cCharAt43 = charAt(this.bp + 14);
                    char cCharAt44 = charAt(this.bp + 15);
                    char cCharAt45 = charAt(this.bp + 16);
                    if (cCharAt43 < '0' || cCharAt43 > '9' || cCharAt44 < '0' || cCharAt44 > '9' || cCharAt45 < '0' || cCharAt45 > '9') {
                        return false;
                    }
                    i4 = ((cCharAt43 - '0') * 100) + ((cCharAt44 - '0') * 10) + (cCharAt45 - '0');
                }
                int i15 = (cCharAt38 - '0') + ((cCharAt40 - '0') * 10);
                i2 = ((cCharAt39 - '0') * 10) + (cCharAt2 - '0');
                i3 = ((cCharAt41 - '0') * 10) + (c4 - '0');
                i14 = i15;
            } else {
                i2 = 0;
                i3 = 0;
                i4 = 0;
            }
            this.calendar.set(11, i14);
            this.calendar.set(12, i2);
            this.calendar.set(13, i3);
            this.calendar.set(14, i4);
            this.token = 5;
            return true;
        }
        if (i < 9) {
            return false;
        }
        char cCharAt46 = charAt(this.bp);
        char cCharAt47 = charAt(this.bp + 1);
        cCharAt47 = charAt(this.bp + 2);
        cCharAt47 = charAt(this.bp + 3);
        char cCharAt48 = charAt(this.bp + 4);
        cCharAt46 = charAt(this.bp + 5);
        cCharAt46 = charAt(this.bp + 6);
        cCharAt47 = charAt(this.bp + 7);
        cCharAt47 = charAt(this.bp + 8);
        cCharAt47 = charAt(this.bp + 9);
        if ((cCharAt48 != '-' || cCharAt47 != '-') && (cCharAt48 != '/' || cCharAt47 != '/')) {
            if (cCharAt48 == '-' && cCharAt46 == '-') {
                if (cCharAt47 == ' ') {
                    cCharAt46 = '0';
                    cCharAt47 = '0';
                    i5 = 8;
                    cCharAt47 = cCharAt47;
                } else {
                    cCharAt46 = '0';
                    i5 = 9;
                    cCharAt47 = cCharAt47;
                }
            } else if ((cCharAt47 == '.' && cCharAt46 == '.') || (cCharAt47 == '-' && cCharAt46 == '-')) {
                cCharAt47 = cCharAt46;
                cCharAt47 = cCharAt47;
                cCharAt46 = cCharAt47;
                cCharAt46 = cCharAt48;
                i5 = 10;
            } else {
                if (cCharAt48 != 24180 && cCharAt48 != 45380) {
                    return false;
                }
                if (cCharAt47 != 26376 && cCharAt47 != 50900) {
                    if (cCharAt46 != 26376 && cCharAt46 != 50900) {
                        return false;
                    }
                    if (cCharAt47 == 26085 || cCharAt47 == 51068) {
                        i5 = 10;
                        cCharAt46 = '0';
                        cCharAt47 = '0';
                        cCharAt47 = cCharAt47;
                    } else {
                        if (cCharAt47 != 26085 && cCharAt47 != 51068) {
                            return false;
                        }
                        i5 = 10;
                        cCharAt46 = '0';
                    }
                } else if (cCharAt47 == 26085 || cCharAt47 == 51068) {
                    cCharAt47 = cCharAt47;
                    cCharAt46 = cCharAt46;
                    cCharAt47 = cCharAt47;
                    i5 = 10;
                    cCharAt47 = '0';
                    cCharAt46 = cCharAt46;
                } else {
                    if (charAt(this.bp + 10) != 26085 && charAt(this.bp + 10) != 51068) {
                        return false;
                    }
                    i5 = 11;
                }
                cCharAt47 = cCharAt47;
            }
            if (!checkDate(cCharAt46, cCharAt47, cCharAt47, cCharAt47, cCharAt46, cCharAt46, cCharAt47, cCharAt47)) {
                return false;
            }
            setCalendar(cCharAt46, cCharAt47, cCharAt47, cCharAt47, cCharAt46, cCharAt46, cCharAt47, cCharAt47);
            cCharAt3 = charAt(this.bp + i5);
            if (cCharAt3 == 'T' && (cCharAt3 != ' ' || z)) {
                if (cCharAt3 == '\"' || cCharAt3 == 26 || cCharAt3 == 26085 || cCharAt3 == 51068) {
                    this.calendar.set(11, 0);
                    this.calendar.set(12, 0);
                    this.calendar.set(13, 0);
                    this.calendar.set(14, 0);
                    int i16 = this.bp + i5;
                    this.bp = i16;
                    this.ch = charAt(i16);
                    this.token = 5;
                    return true;
                }
                if ((cCharAt3 != '+' && cCharAt3 != '-') || this.len != i5 + 6 || charAt(this.bp + i5 + 3) != ':' || charAt(this.bp + i5 + 4) != '0' || charAt(this.bp + i5 + 5) != '0') {
                    return false;
                }
                setTime('0', '0', '0', '0', '0', '0');
                this.calendar.set(14, 0);
                setTimeZone(cCharAt3, charAt(this.bp + i5 + 1), charAt(this.bp + i5 + 2));
                return true;
            }
            i6 = i5 + 9;
            if (i >= i6 || charAt(this.bp + i5 + 3) != ':' || charAt(this.bp + i5 + 6) != ':') {
                return false;
            }
            cCharAt4 = charAt(this.bp + i5 + 1);
            cCharAt5 = charAt(this.bp + i5 + 2);
            cCharAt6 = charAt(this.bp + i5 + 4);
            cCharAt7 = charAt(this.bp + i5 + 5);
            cCharAt8 = charAt(this.bp + i5 + 7);
            cCharAt9 = charAt(this.bp + i5 + 8);
            if (!checkTime(cCharAt4, cCharAt5, cCharAt6, cCharAt7, cCharAt8, cCharAt9)) {
                return false;
            }
            setTime(cCharAt4, cCharAt5, cCharAt6, cCharAt7, cCharAt8, cCharAt9);
            cCharAt10 = charAt(this.bp + i5 + 9);
            if (cCharAt10 == '.') {
                this.calendar.set(14, 0);
                int i17 = this.bp + i6;
                this.bp = i17;
                this.ch = charAt(i17);
                this.token = 5;
                if (cCharAt10 == 'Z' && this.calendar.getTimeZone().getRawOffset() != 0) {
                    availableIDs = TimeZone.getAvailableIDs(0);
                    if (availableIDs.length > 0) {
                        this.calendar.setTimeZone(TimeZone.getTimeZone(availableIDs[0]));
                    }
                }
                return true;
            }
            i7 = i5 + 11;
            if (i < i7 && (cCharAt11 = charAt(this.bp + i5 + 10)) >= '0' && cCharAt11 <= '9') {
                i8 = cCharAt11 - '0';
                if (i > i7 || (cCharAt18 = charAt(this.bp + i5 + 11)) < '0' || cCharAt18 > '9') {
                    i9 = 1;
                } else {
                    i8 = (i8 * 10) + (cCharAt18 - '0');
                    i9 = 2;
                }
                if (i9 == 2 && (cCharAt17 = charAt(this.bp + i5 + 12)) >= '0' && cCharAt17 <= '9') {
                    i8 = (i8 * 10) + (cCharAt17 - '0');
                    i9 = 3;
                }
                this.calendar.set(14, i8);
                cCharAt12 = charAt(this.bp + i5 + 10 + i9);
                if (cCharAt12 != '+' || cCharAt12 == '-') {
                    cCharAt13 = charAt(this.bp + i5 + 10 + i9 + 1);
                    if (cCharAt13 >= '0' && cCharAt13 <= '1' && (cCharAt14 = charAt(this.bp + i5 + 10 + i9 + 2)) >= '0' && cCharAt14 <= '9') {
                        cCharAt15 = charAt(this.bp + i5 + 10 + i9 + 3);
                        if (cCharAt15 == ':') {
                            if (charAt(this.bp + i5 + 10 + i9 + 4) == '0' || charAt(this.bp + i5 + 10 + i9 + 5) != '0') {
                                return false;
                            }
                            i10 = 6;
                        } else if (cCharAt15 == '0') {
                            i10 = 3;
                        } else {
                            if (charAt(this.bp + i5 + 10 + i9 + 4) != '0') {
                                return false;
                            }
                            i10 = 5;
                        }
                        setTimeZone(cCharAt12, cCharAt13, cCharAt14);
                    }
                } else if (cCharAt12 == 'Z') {
                    if (this.calendar.getTimeZone().getRawOffset() != 0) {
                        String[] availableIDs2 = TimeZone.getAvailableIDs(0);
                        if (availableIDs2.length > 0) {
                            this.calendar.setTimeZone(TimeZone.getTimeZone(availableIDs2[0]));
                        }
                    }
                    i10 = 1;
                } else {
                    i10 = 0;
                }
                int i18 = i5 + 10 + i9 + i10;
                cCharAt16 = charAt(this.bp + i18);
                if (cCharAt16 == 26 && cCharAt16 != '\"') {
                    return false;
                }
                int i19 = this.bp + i18;
                this.bp = i19;
                this.ch = charAt(i19);
                this.token = 5;
                return true;
            }
            return false;
        }
        i5 = 10;
        cCharAt46 = cCharAt46;
        cCharAt47 = cCharAt47;
        cCharAt47 = cCharAt47;
        if (!checkDate(cCharAt46, cCharAt47, cCharAt47, cCharAt47, cCharAt46, cCharAt46, cCharAt47, cCharAt47)) {
            return false;
        }
        setCalendar(cCharAt46, cCharAt47, cCharAt47, cCharAt47, cCharAt46, cCharAt46, cCharAt47, cCharAt47);
        cCharAt3 = charAt(this.bp + i5);
        if (cCharAt3 == 'T') {
        }
        i6 = i5 + 9;
        if (i >= i6) {
            return false;
        }
        cCharAt4 = charAt(this.bp + i5 + 1);
        cCharAt5 = charAt(this.bp + i5 + 2);
        cCharAt6 = charAt(this.bp + i5 + 4);
        cCharAt7 = charAt(this.bp + i5 + 5);
        cCharAt8 = charAt(this.bp + i5 + 7);
        cCharAt9 = charAt(this.bp + i5 + 8);
        if (!checkTime(cCharAt4, cCharAt5, cCharAt6, cCharAt7, cCharAt8, cCharAt9)) {
            return false;
        }
        setTime(cCharAt4, cCharAt5, cCharAt6, cCharAt7, cCharAt8, cCharAt9);
        cCharAt10 = charAt(this.bp + i5 + 9);
        if (cCharAt10 == '.') {
            this.calendar.set(14, 0);
            int i110 = this.bp + i6;
            this.bp = i110;
            this.ch = charAt(i110);
            this.token = 5;
            if (cCharAt10 == 'Z') {
                availableIDs = TimeZone.getAvailableIDs(0);
                if (availableIDs.length > 0) {
                    this.calendar.setTimeZone(TimeZone.getTimeZone(availableIDs[0]));
                }
            }
            return true;
        }
        i7 = i5 + 11;
        if (i < i7) {
            return false;
        }
        i8 = cCharAt11 - '0';
        if (i > i7) {
            i9 = 1;
        } else {
            i9 = 1;
        }
        if (i9 == 2) {
            i8 = (i8 * 10) + (cCharAt17 - '0');
            i9 = 3;
        }
        this.calendar.set(14, i8);
        cCharAt12 = charAt(this.bp + i5 + 10 + i9);
        if (cCharAt12 != '+') {
        }
        cCharAt13 = charAt(this.bp + i5 + 10 + i9 + 1);
        if (cCharAt13 >= '0') {
            cCharAt15 = charAt(this.bp + i5 + 10 + i9 + 3);
            if (cCharAt15 == ':') {
                if (charAt(this.bp + i5 + 10 + i9 + 4) == '0') {
                    return false;
                }
                i10 = 6;
            } else if (cCharAt15 == '0') {
                i10 = 3;
            } else {
                if (charAt(this.bp + i5 + 10 + i9 + 4) != '0') {
                    return false;
                }
                i10 = 5;
            }
            setTimeZone(cCharAt12, cCharAt13, cCharAt14);
            int i111 = i5 + 10 + i9 + i10;
            cCharAt16 = charAt(this.bp + i111);
            if (cCharAt16 == 26) {
            }
            int i112 = this.bp + i111;
            this.bp = i112;
            this.ch = charAt(i112);
            this.token = 5;
            return true;
        }
        return false;
    }

    protected void setTime(char c, char c2, char c3, char c4, char c5, char c6) {
        this.calendar.set(11, ((c - '0') * 10) + (c2 - '0'));
        this.calendar.set(12, ((c3 - '0') * 10) + (c4 - '0'));
        this.calendar.set(13, ((c5 - '0') * 10) + (c6 - '0'));
    }

    protected void setTimeZone(char c, char c2, char c3) {
        int i = (((c2 - '0') * 10) + (c3 - '0')) * StringUtil.SECONDS_PER_HOUR * 1000;
        if (c == '-') {
            i = -i;
        }
        if (this.calendar.getTimeZone().getRawOffset() != i) {
            String[] availableIDs = TimeZone.getAvailableIDs(i);
            if (availableIDs.length > 0) {
                this.calendar.setTimeZone(TimeZone.getTimeZone(availableIDs[0]));
            }
        }
    }

    private void setCalendar(char c, char c2, char c3, char c4, char c5, char c6, char c7, char c8) {
        this.calendar = Calendar.getInstance(this.timeZone, this.locale);
        this.calendar.set(1, ((c - '0') * 1000) + ((c2 - '0') * 100) + ((c3 - '0') * 10) + (c4 - '0'));
        this.calendar.set(2, (((c5 - '0') * 10) + (c6 - '0')) - 1);
        this.calendar.set(5, ((c7 - '0') * 10) + (c8 - '0'));
    }

    public static final byte[] decodeFast(String str, int i, int i2) {
        int i3;
        int i4;
        int i5 = 0;
        if (i2 == 0) {
            return new byte[0];
        }
        int i6 = (i + i2) - 1;
        while (i < i6 && IA[str.charAt(i)] < 0) {
            i++;
        }
        while (i6 > 0 && IA[str.charAt(i6)] < 0) {
            i6--;
        }
        if (str.charAt(i6) == '=') {
            i3 = str.charAt(i6 + (-1)) == '=' ? 2 : 1;
        } else {
            i3 = 0;
        }
        int i7 = (i6 - i) + 1;
        if (i2 > 76) {
            i4 = (str.charAt(76) == '\r' ? i7 / 78 : 0) << 1;
        } else {
            i4 = 0;
        }
        int i8 = (((i7 - i4) * 6) >> 3) - i3;
        byte[] bArr = new byte[i8];
        int i9 = (i8 / 3) * 3;
        int i10 = i;
        int i11 = 0;
        int i12 = 0;
        while (i11 < i9) {
            int i13 = i10 + 1;
            int i14 = i13 + 1;
            int i15 = (IA[str.charAt(i10)] << 18) | (IA[str.charAt(i13)] << 12);
            int i16 = i14 + 1;
            int i17 = i15 | (IA[str.charAt(i14)] << 6);
            int i18 = i16 + 1;
            int i19 = i17 | IA[str.charAt(i16)];
            int i20 = i11 + 1;
            bArr[i11] = (byte) (i19 >> 16);
            int i21 = i20 + 1;
            bArr[i20] = (byte) (i19 >> 8);
            int i22 = i21 + 1;
            bArr[i21] = (byte) i19;
            if (i4 > 0 && (i12 = i12 + 1) == 19) {
                i18 += 2;
                i12 = 0;
            }
            i10 = i18;
            i11 = i22;
        }
        if (i11 < i8) {
            int i23 = 0;
            while (i10 <= i6 - i3) {
                i5 |= IA[str.charAt(i10)] << (18 - (i23 * 6));
                i23++;
                i10++;
            }
            int i24 = 16;
            while (i11 < i8) {
                bArr[i11] = (byte) (i5 >> i24);
                i24 -= 8;
                i11++;
            }
        }
        return bArr;
    }
}
