package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.parser.deserializer.FieldDeserializer;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.util.TypeUtils;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class ThrowableDeserializer extends JavaBeanDeserializer {
    public ThrowableDeserializer(ParserConfig parserConfig, Class<?> cls) {
        super(parserConfig, cls, cls);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0035  */
    /* JADX WARN: Code duplicated, block: B:99:0x0182  */
    @Override // com.alibaba.fastjson.parser.JavaBeanDeserializer, com.alibaba.fastjson.parser.deserializer.ObjectDeserializer
    public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object obj) {
        Class<?> cls;
        String strStringVal;
        Throwable th;
        Object obj2;
        JavaBeanDeserializer javaBeanDeserializer;
        ThrowableDeserializer throwableDeserializer = this;
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        if (jSONLexer.token == 8) {
            jSONLexer.nextToken();
            return null;
        }
        if (defaultJSONParser.resolveStatus == 2) {
            defaultJSONParser.resolveStatus = 0;
        } else if (jSONLexer.token != 12) {
            throw new JSONException("syntax error");
        }
        if (type == null || !(type instanceof Class)) {
            cls = null;
        } else {
            cls = (Class) type;
            if (!Throwable.class.isAssignableFrom(cls)) {
                cls = null;
            }
        }
        Class<?> cls2 = cls;
        HashMap map = null;
        Throwable th2 = null;
        String str = null;
        StackTraceElement[] stackTraceElementArr = null;
        while (true) {
            String strScanSymbol = jSONLexer.scanSymbol(defaultJSONParser.symbolTable);
            if (strScanSymbol == null) {
                if (jSONLexer.token == 13) {
                    jSONLexer.nextToken(16);
                    break;
                }
                if (jSONLexer.token == 16) {
                    continue;
                }
            }
            jSONLexer.nextTokenWithChar(':');
            if (JSON.DEFAULT_TYPE_KEY.equals(strScanSymbol)) {
                if (jSONLexer.token == 4) {
                    Class<?> clsLoadClass = TypeUtils.loadClass(jSONLexer.stringVal(), defaultJSONParser.config.defaultClassLoader, false);
                    jSONLexer.nextToken(16);
                    cls2 = clsLoadClass;
                } else {
                    throw new JSONException("syntax error");
                }
            } else if ("message".equals(strScanSymbol)) {
                if (jSONLexer.token == 8) {
                    strStringVal = null;
                } else if (jSONLexer.token == 4) {
                    strStringVal = jSONLexer.stringVal();
                } else {
                    throw new JSONException("syntax error");
                }
                jSONLexer.nextToken();
                str = strStringVal;
            } else if ("cause".equals(strScanSymbol)) {
                th2 = (Throwable) throwableDeserializer.deserialze(defaultJSONParser, null, "cause");
            } else if ("stackTrace".equals(strScanSymbol)) {
                stackTraceElementArr = (StackTraceElement[]) defaultJSONParser.parseObject((Class) StackTraceElement[].class);
            } else {
                if (map == null) {
                    map = new HashMap();
                }
                map.put(strScanSymbol, defaultJSONParser.parse());
            }
            if (jSONLexer.token == 13) {
                jSONLexer.nextToken(16);
                break;
            }
        }
        if (cls2 == null) {
            obj2 = (T) new Exception(str, th2);
        } else {
            try {
                Constructor<?> constructor = null;
                Constructor<?> constructor2 = null;
                Constructor<?> constructor3 = null;
                for (Constructor<?> constructor4 : cls2.getConstructors()) {
                    if (constructor4.getParameterTypes().length == 0) {
                        constructor3 = constructor4;
                    } else if (constructor4.getParameterTypes().length == 1 && constructor4.getParameterTypes()[0] == String.class) {
                        constructor2 = constructor4;
                    } else if (constructor4.getParameterTypes().length == 2 && constructor4.getParameterTypes()[0] == String.class && constructor4.getParameterTypes()[1] == Throwable.class) {
                        constructor = constructor4;
                    }
                }
                if (constructor != null) {
                    th = (Throwable) constructor.newInstance(str, th2);
                } else if (constructor2 != null) {
                    th = (Throwable) constructor2.newInstance(str);
                } else {
                    th = constructor3 != null ? (Throwable) constructor3.newInstance(new Object[0]) : null;
                }
                obj2 = th == null ? (T) new Exception(str, th2) : (T) th;
            } catch (Exception e) {
                throw new JSONException("create instance error", e);
            }
        }
        if (stackTraceElementArr != null) {
            ((Throwable) obj2).setStackTrace(stackTraceElementArr);
        }
        if (map != null) {
            if (cls2 != null) {
                Class<?> cls3 = throwableDeserializer.clazz;
                javaBeanDeserializer = throwableDeserializer;
                if (cls2 != cls3) {
                    ObjectDeserializer deserializer = defaultJSONParser.config.getDeserializer(cls2);
                    if (deserializer instanceof JavaBeanDeserializer) {
                        javaBeanDeserializer = (JavaBeanDeserializer) deserializer;
                    } else {
                        javaBeanDeserializer = null;
                    }
                }
            } else {
                javaBeanDeserializer = null;
            }
            if (javaBeanDeserializer != null) {
                for (Map.Entry entry : map.entrySet()) {
                    String str2 = (String) entry.getKey();
                    Object value = entry.getValue();
                    FieldDeserializer fieldDeserializer = javaBeanDeserializer.getFieldDeserializer(str2);
                    if (fieldDeserializer != null) {
                        fieldDeserializer.setValue(obj2, value);
                    }
                }
            }
        }
        return (T) obj2;
    }
}
