package com.hp.hpl.sparta;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;

/* JADX INFO: loaded from: classes.dex */
class ParseByteStream implements ParseSource {
    private ParseCharStream parseSource_;

    public ParseByteStream(String str, InputStream inputStream, ParseLog parseLog, String str2, ParseHandler parseHandler) throws ParseException, IOException {
        ParseLog parseLog2 = parseLog == null ? ParseSource.DEFAULT_LOG : parseLog;
        if (!inputStream.markSupported()) {
            throw new Error("Precondition violation: the InputStream passed to ParseByteStream must support mark");
        }
        inputStream.mark(ParseSource.MAXLOOKAHEAD);
        byte[] bArr = new byte[4];
        String strGuessEncoding = str2 == null ? guessEncoding(str, bArr, inputStream.read(bArr), parseLog2) : str2;
        try {
            inputStream.reset();
            try {
                this.parseSource_ = new ParseCharStream(str, new InputStreamReader(inputStream, fixEncoding(strGuessEncoding)), parseLog2, strGuessEncoding, parseHandler);
            } catch (IOException unused) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Problem reading with assumed encoding of ");
                stringBuffer.append(strGuessEncoding);
                stringBuffer.append(" so restarting with ");
                stringBuffer.append("euc-jp");
                parseLog2.note(stringBuffer.toString(), str, 1);
                inputStream.reset();
                try {
                    this.parseSource_ = new ParseCharStream(str, new InputStreamReader(inputStream, fixEncoding("euc-jp")), parseLog2, (String) null, parseHandler);
                } catch (UnsupportedEncodingException unused2) {
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append("\"");
                    stringBuffer2.append("euc-jp");
                    stringBuffer2.append("\" is not a supported encoding");
                    throw new ParseException(parseLog2, str, 1, 0, "euc-jp", stringBuffer2.toString());
                }
            }
        } catch (EncodingMismatchException e) {
            String declaredEncoding = e.getDeclaredEncoding();
            StringBuffer stringBuffer3 = new StringBuffer();
            stringBuffer3.append("Encoding declaration of ");
            stringBuffer3.append(declaredEncoding);
            stringBuffer3.append(" is different that assumed ");
            stringBuffer3.append(strGuessEncoding);
            stringBuffer3.append(" so restarting the parsing with the new encoding");
            parseLog2.note(stringBuffer3.toString(), str, 1);
            inputStream.reset();
            try {
                this.parseSource_ = new ParseCharStream(str, new InputStreamReader(inputStream, fixEncoding(declaredEncoding)), parseLog2, (String) null, parseHandler);
            } catch (UnsupportedEncodingException unused3) {
                StringBuffer stringBuffer4 = new StringBuffer();
                stringBuffer4.append("\"");
                stringBuffer4.append(declaredEncoding);
                stringBuffer4.append("\" is not a supported encoding");
                throw new ParseException(parseLog2, str, 1, 0, declaredEncoding, stringBuffer4.toString());
            }
        }
    }

    private static boolean equals(byte[] bArr, int i) {
        return bArr[0] == ((byte) (i >>> 24)) && bArr[1] == ((byte) ((i >>> 16) & 255)) && bArr[2] == ((byte) ((i >>> 8) & 255)) && bArr[3] == ((byte) (i & 255));
    }

    private static boolean equals(byte[] bArr, short s) {
        return bArr[0] == ((byte) (s >>> 8)) && bArr[1] == ((byte) (s & 255));
    }

    private static String fixEncoding(String str) {
        return str.toLowerCase().equals("utf8") ? "UTF-8" : str;
    }

    /* JADX WARN: Code duplicated, block: B:46:0x00b8  */
    private static String guessEncoding(String str, byte[] bArr, int i, ParseLog parseLog) throws IOException {
        String str2;
        String string;
        if (i == 4) {
            if (equals(bArr, 65279) || equals(bArr, -131072) || equals(bArr, 65534) || equals(bArr, -16842752) || equals(bArr, 60) || equals(bArr, 1006632960) || equals(bArr, 15360) || equals(bArr, 3932160)) {
                str2 = "UCS-4";
            } else if (equals(bArr, 3932223)) {
                str2 = "UTF-16BE";
            } else if (equals(bArr, 1006649088)) {
                str2 = "UTF-16LE";
            } else if (!equals(bArr, 1010792557)) {
                if (equals(bArr, 1282385812)) {
                    str2 = "EBCDIC";
                } else if (equals(bArr, (short) -2) || equals(bArr, (short) -257)) {
                    str2 = "UTF-16";
                }
            }
            if (!str2.equals("UTF-8")) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("From start ");
                stringBuffer.append(hex(bArr[0]));
                stringBuffer.append(" ");
                stringBuffer.append(hex(bArr[1]));
                stringBuffer.append(" ");
                stringBuffer.append(hex(bArr[2]));
                stringBuffer.append(" ");
                stringBuffer.append(hex(bArr[3]));
                stringBuffer.append(" deduced encoding = ");
                stringBuffer.append(str2);
                parseLog.note(stringBuffer.toString(), str, 1);
            }
            return str2;
        }
        if (i <= 0) {
            string = "no characters in input";
        } else {
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("less than 4 characters in input: \"");
            stringBuffer2.append(new String(bArr, 0, i));
            stringBuffer2.append("\"");
            string = stringBuffer2.toString();
        }
        parseLog.error(string, str, 1);
        str2 = "UTF-8";
        if (!str2.equals("UTF-8")) {
            StringBuffer stringBuffer3 = new StringBuffer();
            stringBuffer3.append("From start ");
            stringBuffer3.append(hex(bArr[0]));
            stringBuffer3.append(" ");
            stringBuffer3.append(hex(bArr[1]));
            stringBuffer3.append(" ");
            stringBuffer3.append(hex(bArr[2]));
            stringBuffer3.append(" ");
            stringBuffer3.append(hex(bArr[3]));
            stringBuffer3.append(" deduced encoding = ");
            stringBuffer3.append(str2);
            parseLog.note(stringBuffer3.toString(), str, 1);
        }
        return str2;
    }

    private static String hex(byte b) {
        String hexString = Integer.toHexString(b);
        int length = hexString.length();
        if (length != 1) {
            return length != 2 ? hexString.substring(hexString.length() - 2) : hexString;
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("0");
        stringBuffer.append(hexString);
        return stringBuffer.toString();
    }

    @Override // com.hp.hpl.sparta.ParseSource
    public int getLineNumber() {
        return this.parseSource_.getLineNumber();
    }

    @Override // com.hp.hpl.sparta.ParseSource
    public String getSystemId() {
        return this.parseSource_.getSystemId();
    }

    @Override // com.hp.hpl.sparta.ParseSource
    public String toString() {
        return this.parseSource_.toString();
    }
}
