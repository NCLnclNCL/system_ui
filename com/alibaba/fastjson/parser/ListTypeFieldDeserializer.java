package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.parser.deserializer.FieldDeserializer;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.util.FieldInfo;
import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.alibaba.fastjson.util.TypeUtils;
import java.lang.reflect.Array;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
class ListTypeFieldDeserializer extends FieldDeserializer {
    private final boolean array;
    private ObjectDeserializer deserializer;
    private final Type itemType;

    public ListTypeFieldDeserializer(ParserConfig parserConfig, Class<?> cls, FieldInfo fieldInfo) {
        super(cls, fieldInfo, 14);
        Type type = fieldInfo.fieldType;
        Class<?> cls2 = fieldInfo.fieldClass;
        if (cls2.isArray()) {
            this.itemType = cls2.getComponentType();
            this.array = true;
        } else {
            this.itemType = TypeUtils.getCollectionItemType(type);
            this.array = false;
        }
    }

    @Override // com.alibaba.fastjson.parser.deserializer.FieldDeserializer
    public void parseField(DefaultJSONParser defaultJSONParser, Object obj, Type type, Map<String, Object> map) {
        List arrayList;
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        int i = jSONLexer.token();
        JSONArray jSONArray = null;
        if (i == 8 || (i == 4 && jSONLexer.stringVal().length() == 0)) {
            setValue(obj, (Object) null);
            defaultJSONParser.lexer.nextToken();
            return;
        }
        if (this.array) {
            JSONArray jSONArray2 = new JSONArray();
            jSONArray2.setComponentType(this.itemType);
            arrayList = jSONArray2;
            jSONArray = jSONArray2;
        } else {
            arrayList = new ArrayList();
        }
        ParseContext parseContext = defaultJSONParser.contex;
        defaultJSONParser.setContext(parseContext, obj, this.fieldInfo.name);
        parseArray(defaultJSONParser, type, arrayList);
        defaultJSONParser.setContext(parseContext);
        Object obj2 = arrayList;
        if (this.array) {
            Object array = arrayList.toArray((Object[]) Array.newInstance((Class<?>) this.itemType, arrayList.size()));
            jSONArray.setRelatedArray(array);
            obj2 = array;
        }
        if (obj == null) {
            map.put(this.fieldInfo.name, obj2);
        } else {
            setValue(obj, obj2);
        }
    }

    final void parseArray(DefaultJSONParser defaultJSONParser, Type type, Collection collection) {
        Class cls;
        int i;
        int i2;
        Type parameterizedTypeImpl = this.itemType;
        ObjectDeserializer deserializer = this.deserializer;
        if (type instanceof ParameterizedType) {
            if (parameterizedTypeImpl instanceof TypeVariable) {
                TypeVariable typeVariable = (TypeVariable) parameterizedTypeImpl;
                ParameterizedType parameterizedType = (ParameterizedType) type;
                cls = parameterizedType.getRawType() instanceof Class ? (Class) parameterizedType.getRawType() : null;
                if (cls == null) {
                    i2 = -1;
                    break;
                }
                int length = cls.getTypeParameters().length;
                i2 = 0;
                while (true) {
                    if (i2 >= length) {
                        i2 = -1;
                        break;
                    } else if (cls.getTypeParameters()[i2].getName().equals(typeVariable.getName())) {
                        break;
                    } else {
                        i2++;
                    }
                }
                if (i2 != -1) {
                    parameterizedTypeImpl = parameterizedType.getActualTypeArguments()[i2];
                    if (!parameterizedTypeImpl.equals(this.itemType)) {
                        deserializer = defaultJSONParser.config.getDeserializer(parameterizedTypeImpl);
                    }
                }
            } else if (parameterizedTypeImpl instanceof ParameterizedType) {
                ParameterizedType parameterizedType2 = (ParameterizedType) parameterizedTypeImpl;
                Type[] actualTypeArguments = parameterizedType2.getActualTypeArguments();
                if (actualTypeArguments.length == 1 && (actualTypeArguments[0] instanceof TypeVariable)) {
                    TypeVariable typeVariable2 = (TypeVariable) actualTypeArguments[0];
                    ParameterizedType parameterizedType3 = (ParameterizedType) type;
                    cls = parameterizedType3.getRawType() instanceof Class ? (Class) parameterizedType3.getRawType() : null;
                    if (cls == null) {
                        i = -1;
                        break;
                    }
                    int length2 = cls.getTypeParameters().length;
                    i = 0;
                    while (true) {
                        if (i >= length2) {
                            i = -1;
                            break;
                        } else if (cls.getTypeParameters()[i].getName().equals(typeVariable2.getName())) {
                            break;
                        } else {
                            i++;
                        }
                    }
                    if (i != -1) {
                        actualTypeArguments[0] = parameterizedType3.getActualTypeArguments()[i];
                        parameterizedTypeImpl = new ParameterizedTypeImpl(actualTypeArguments, parameterizedType2.getOwnerType(), parameterizedType2.getRawType());
                    }
                }
            }
        } else if ((parameterizedTypeImpl instanceof TypeVariable) && (type instanceof Class)) {
            Class cls2 = (Class) type;
            TypeVariable typeVariable3 = (TypeVariable) parameterizedTypeImpl;
            cls2.getTypeParameters();
            int length3 = cls2.getTypeParameters().length;
            for (int i3 = 0; i3 < length3; i3++) {
                TypeVariable typeVariable4 = cls2.getTypeParameters()[i3];
                if (typeVariable4.getName().equals(typeVariable3.getName())) {
                    Type[] bounds = typeVariable4.getBounds();
                    if (bounds.length != 1) {
                        break;
                    }
                    parameterizedTypeImpl = bounds[0];
                    break;
                }
            }
        }
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        if (deserializer == null) {
            deserializer = defaultJSONParser.config.getDeserializer(parameterizedTypeImpl);
            this.deserializer = deserializer;
        }
        if (jSONLexer.token != 14) {
            if (jSONLexer.token == 12) {
                collection.add(deserializer.deserialze(defaultJSONParser, parameterizedTypeImpl, 0));
                return;
            }
            String str = "exepct '[', but " + JSONToken.name(jSONLexer.token);
            if (type != null) {
                str = str + ", type : " + type;
            }
            throw new JSONException(str);
        }
        int i4 = 0;
        char c = jSONLexer.ch;
        char cCharAt = JSONLexer.EOI;
        if (c == '[') {
            int i5 = jSONLexer.bp + 1;
            jSONLexer.bp = i5;
            jSONLexer.ch = i5 >= jSONLexer.len ? (char) 26 : jSONLexer.text.charAt(i5);
            jSONLexer.token = 14;
        } else if (c == '{') {
            int i6 = jSONLexer.bp + 1;
            jSONLexer.bp = i6;
            jSONLexer.ch = i6 >= jSONLexer.len ? (char) 26 : jSONLexer.text.charAt(i6);
            jSONLexer.token = 12;
        } else if (c == '\"') {
            jSONLexer.scanString();
        } else if (c == ']') {
            int i7 = jSONLexer.bp + 1;
            jSONLexer.bp = i7;
            jSONLexer.ch = i7 >= jSONLexer.len ? (char) 26 : jSONLexer.text.charAt(i7);
            jSONLexer.token = 15;
        } else {
            jSONLexer.nextToken();
        }
        while (true) {
            if (jSONLexer.token == 16) {
                jSONLexer.nextToken();
            } else {
                if (jSONLexer.token == 15) {
                    break;
                }
                collection.add(deserializer.deserialze(defaultJSONParser, parameterizedTypeImpl, Integer.valueOf(i4)));
                if (defaultJSONParser.resolveStatus == 1) {
                    defaultJSONParser.checkListResolve(collection);
                }
                if (jSONLexer.token == 16) {
                    char c2 = jSONLexer.ch;
                    if (c2 == '[') {
                        int i8 = jSONLexer.bp + 1;
                        jSONLexer.bp = i8;
                        jSONLexer.ch = i8 >= jSONLexer.len ? (char) 26 : jSONLexer.text.charAt(i8);
                        jSONLexer.token = 14;
                    } else if (c2 == '{') {
                        int i9 = jSONLexer.bp + 1;
                        jSONLexer.bp = i9;
                        jSONLexer.ch = i9 >= jSONLexer.len ? (char) 26 : jSONLexer.text.charAt(i9);
                        jSONLexer.token = 12;
                    } else if (c2 == '\"') {
                        jSONLexer.scanString();
                    } else {
                        jSONLexer.nextToken();
                    }
                }
                i4++;
            }
        }
        if (jSONLexer.ch == ',') {
            int i10 = jSONLexer.bp + 1;
            jSONLexer.bp = i10;
            if (i10 < jSONLexer.len) {
                cCharAt = jSONLexer.text.charAt(i10);
            }
            jSONLexer.ch = cCharAt;
            jSONLexer.token = 16;
            return;
        }
        jSONLexer.nextToken();
    }
}
