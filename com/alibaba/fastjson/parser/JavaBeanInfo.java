package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.annotation.JSONType;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.util.FieldInfo;
import com.alibaba.fastjson.util.TypeUtils;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
class JavaBeanInfo {
    final Constructor<?> creatorConstructor;
    public final String[] creatorConstructorParameters;
    final Constructor<?> defaultConstructor;
    final int defaultConstructorParameterSize;
    final Method factoryMethod;
    final FieldInfo[] fields;
    final JSONType jsonType;
    boolean ordered = false;
    public final int parserFeatures;
    final FieldInfo[] sortedFields;
    final boolean supportBeanToArray;
    public final String typeKey;
    public final long typeKeyHashCode;
    public final String typeName;

    JavaBeanInfo(Class<?> cls, Constructor<?> constructor, Constructor<?> constructor2, Method method, FieldInfo[] fieldInfoArr, FieldInfo[] fieldInfoArr2, JSONType jSONType, String[] strArr) {
        int i;
        boolean z;
        int length = 0;
        this.defaultConstructor = constructor;
        this.creatorConstructor = constructor2;
        this.factoryMethod = method;
        this.fields = fieldInfoArr;
        this.jsonType = jSONType;
        if (strArr != null && strArr.length == fieldInfoArr.length) {
            this.creatorConstructorParameters = null;
        } else {
            this.creatorConstructorParameters = strArr;
        }
        if (jSONType != null) {
            String strTypeName = jSONType.typeName();
            this.typeName = strTypeName.length() <= 0 ? cls.getName() : strTypeName;
            String strTypeKey = jSONType.typeKey();
            this.typeKey = strTypeKey.length() <= 0 ? null : strTypeKey;
            i = 0;
            for (Feature feature : jSONType.parseFeatures()) {
                i |= feature.mask;
            }
        } else {
            this.typeName = cls.getName();
            this.typeKey = null;
            i = 0;
        }
        String str = this.typeKey;
        if (str == null) {
            this.typeKeyHashCode = 0L;
        } else {
            this.typeKeyHashCode = TypeUtils.fnv_64_lower(str);
        }
        this.parserFeatures = i;
        if (jSONType != null) {
            Feature[] features = jSONType.parseFeatures();
            z = false;
            for (Feature feature2 : features) {
                if (feature2 == Feature.SupportArrayToBean) {
                    z = true;
                }
            }
        } else {
            z = false;
        }
        this.supportBeanToArray = z;
        FieldInfo[] fieldInfoArrComputeSortedFields = computeSortedFields(fieldInfoArr, fieldInfoArr2);
        this.sortedFields = Arrays.equals(fieldInfoArr, fieldInfoArrComputeSortedFields) ? fieldInfoArr : fieldInfoArrComputeSortedFields;
        if (constructor != null) {
            length = constructor.getParameterTypes().length;
        } else if (method != null) {
            length = method.getParameterTypes().length;
        }
        this.defaultConstructorParameterSize = length;
    }

    private FieldInfo[] computeSortedFields(FieldInfo[] fieldInfoArr, FieldInfo[] fieldInfoArr2) {
        String[] strArrOrders;
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        JSONType jSONType = this.jsonType;
        if (jSONType != null && (strArrOrders = jSONType.orders()) != null && strArrOrders.length != 0) {
            int i = 0;
            while (true) {
                if (i >= strArrOrders.length) {
                    z = true;
                    break;
                }
                int i2 = 0;
                while (true) {
                    if (i2 >= fieldInfoArr2.length) {
                        z4 = false;
                        break;
                    }
                    if (fieldInfoArr2[i2].name.equals(strArrOrders[i])) {
                        z4 = true;
                        break;
                    }
                    i2++;
                }
                if (!z4) {
                    z = false;
                    break;
                }
                i++;
            }
            if (!z) {
                return fieldInfoArr2;
            }
            if (strArrOrders.length == fieldInfoArr.length) {
                int i3 = 0;
                while (true) {
                    if (i3 >= strArrOrders.length) {
                        z3 = true;
                        break;
                    }
                    if (!fieldInfoArr2[i3].name.equals(strArrOrders[i3])) {
                        z3 = false;
                        break;
                    }
                    i3++;
                }
                if (z3) {
                    return fieldInfoArr2;
                }
                FieldInfo[] fieldInfoArr3 = new FieldInfo[fieldInfoArr2.length];
                for (int i4 = 0; i4 < strArrOrders.length; i4++) {
                    for (int i5 = 0; i5 < fieldInfoArr2.length; i5++) {
                        if (fieldInfoArr2[i5].name.equals(strArrOrders[i4])) {
                            fieldInfoArr3[i4] = fieldInfoArr2[i5];
                            break;
                        }
                    }
                }
                this.ordered = true;
                return fieldInfoArr3;
            }
            FieldInfo[] fieldInfoArr4 = new FieldInfo[fieldInfoArr2.length];
            for (int i6 = 0; i6 < strArrOrders.length; i6++) {
                for (int i7 = 0; i7 < fieldInfoArr2.length; i7++) {
                    if (fieldInfoArr2[i7].name.equals(strArrOrders[i6])) {
                        fieldInfoArr4[i6] = fieldInfoArr2[i7];
                        break;
                    }
                }
            }
            int length = strArrOrders.length;
            for (int i8 = 0; i8 < fieldInfoArr2.length; i8++) {
                int i9 = 0;
                while (true) {
                    if (i9 >= fieldInfoArr4.length || i9 >= length) {
                        z2 = false;
                        break;
                    }
                    if (fieldInfoArr4[i8].equals(fieldInfoArr2[i9])) {
                        z2 = true;
                        break;
                    }
                    i9++;
                }
                if (!z2) {
                    fieldInfoArr4[length] = fieldInfoArr2[i8];
                    length++;
                }
            }
            this.ordered = true;
        }
        return fieldInfoArr2;
    }

    static boolean addField(List<FieldInfo> list, FieldInfo fieldInfo, boolean z) {
        if (!z) {
            int size = list.size();
            for (int i = 0; i < size; i++) {
                FieldInfo fieldInfo2 = list.get(i);
                if (fieldInfo2.name.equals(fieldInfo.name) && (!fieldInfo2.getOnly || fieldInfo.getOnly)) {
                    return false;
                }
            }
        }
        list.add(fieldInfo);
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:206:0x0417  */
    /* JADX WARN: Code duplicated, block: B:253:0x0571 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:254:0x0573  */
    /* JADX WARN: Code duplicated, block: B:255:0x057e  */
    /* JADX WARN: Code duplicated, block: B:257:0x0582  */
    /* JADX WARN: Code duplicated, block: B:259:0x0598  */
    /* JADX WARN: Code duplicated, block: B:260:0x05bd  */
    /* JADX WARN: Code duplicated, block: B:262:0x05c5  */
    /* JADX WARN: Code duplicated, block: B:263:0x05ce  */
    /* JADX WARN: Code duplicated, block: B:266:0x05de  */
    /* JADX WARN: Code duplicated, block: B:287:0x065c  */
    /* JADX WARN: Code duplicated, block: B:289:0x0664  */
    /* JADX WARN: Code duplicated, block: B:311:0x06a7  */
    /* JADX WARN: Code duplicated, block: B:313:0x06ab  */
    /* JADX WARN: Code duplicated, block: B:363:0x07a3  */
    /* JADX WARN: Code duplicated, block: B:365:0x07f2  */
    /* JADX WARN: Code duplicated, block: B:387:0x0667 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:394:0x06ae A[SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:363:0x07a3, please report this as an issue */
    public static JavaBeanInfo build(Class<?> cls, int i, Type type, boolean z, boolean z2, boolean z3, boolean z4, PropertyNamingStrategy propertyNamingStrategy) {
        Constructor<?> constructor;
        Method[] methodArr;
        Method method;
        int i2;
        Constructor<?> constructor2;
        Constructor<?> constructor3;
        Method[] methodArr2;
        Field[] fieldArr;
        HashMap map;
        int i3;
        JSONField jSONField;
        String str;
        int iOrdinal;
        int iOf;
        JSONField jSONField2;
        JSONField jSONField3;
        Constructor<?> constructor4;
        Method method2;
        Field[] fieldArr2;
        Method[] methodArr3;
        String strName;
        int i4;
        int i5;
        Class<?> returnType;
        int iOrdinal2;
        int iOf2;
        String strDecapitalize;
        Field field;
        Field field2;
        HashMap map2;
        Field[] fieldArr3;
        JSONField jSONField4;
        int i6;
        int i7;
        JSONField jSONField5;
        Constructor<?> declaredConstructor;
        ArrayList arrayList = new ArrayList();
        HashMap map3 = new HashMap();
        Constructor<?>[] declaredConstructors = cls.getDeclaredConstructors();
        boolean zIsKotlin = TypeUtils.isKotlin(cls);
        int i8 = i & 1024;
        int i9 = 0;
        if (i8 == 0 && (declaredConstructors.length == 1 || !zIsKotlin)) {
            try {
                declaredConstructor = cls.getDeclaredConstructor(new Class[0]);
            } catch (Exception unused) {
                declaredConstructor = null;
            }
            if (declaredConstructor != null || !cls.isMemberClass() || (i & 8) != 0) {
                constructor = declaredConstructor;
                break;
            }
            int length = declaredConstructors.length;
            int i10 = 0;
            while (true) {
                if (i10 >= length) {
                    constructor = declaredConstructor;
                    break;
                }
                Constructor<?> constructor5 = declaredConstructors[i10];
                Class<?>[] parameterTypes = constructor5.getParameterTypes();
                Constructor<?> constructor6 = declaredConstructor;
                if (parameterTypes.length == 1 && parameterTypes[0].equals(cls.getDeclaringClass())) {
                    constructor = constructor5;
                    break;
                }
                i10++;
                declaredConstructor = constructor6;
            }
        } else {
            constructor = null;
        }
        String[] strArr = null;
        if (z) {
            methodArr = null;
            method = null;
        } else {
            ArrayList arrayList2 = new ArrayList();
            Class<?> superclass = cls;
            Method method3 = null;
            while (superclass != null && superclass != Object.class) {
                Method[] declaredMethods = superclass.getDeclaredMethods();
                int length2 = declaredMethods.length;
                Method method4 = method3;
                int i11 = i9;
                while (i11 < length2) {
                    Method method5 = declaredMethods[i11];
                    Method[] methodArr4 = declaredMethods;
                    int modifiers = method5.getModifiers();
                    if ((modifiers & 8) == 0) {
                        if ((modifiers & 2) == 0) {
                            i2 = length2;
                            if ((modifiers & 256) == 0 && (modifiers & 4) == 0) {
                                arrayList2.add(method5);
                            }
                        }
                        i11++;
                        declaredMethods = methodArr4;
                        length2 = i2;
                    } else if (method5.isAnnotationPresent(JSONCreator.class)) {
                        if (method4 != null) {
                            throw new JSONException("multi-json creator");
                        }
                        method4 = method5;
                    }
                    i2 = length2;
                    i11++;
                    declaredMethods = methodArr4;
                    length2 = i2;
                }
                superclass = superclass.getSuperclass();
                method3 = method4;
                i9 = 0;
            }
            Method[] methodArr5 = new Method[arrayList2.size()];
            arrayList2.toArray(methodArr5);
            methodArr = methodArr5;
            method = method3;
        }
        Field[] declaredFields = cls.getDeclaredFields();
        boolean z5 = cls.isInterface() || i8 != 0;
        if (constructor == null || z5) {
            int length3 = declaredConstructors.length;
            int i12 = 0;
            while (true) {
                if (i12 >= length3) {
                    constructor2 = null;
                    break;
                }
                constructor2 = declaredConstructors[i12];
                int i13 = length3;
                if (((JSONCreator) constructor2.getAnnotation(JSONCreator.class)) != null) {
                    break;
                }
                i12++;
                length3 = i13;
            }
            String str2 = "illegal json creator";
            if (constructor2 != null) {
                TypeUtils.setAccessible(cls, constructor2, i);
                Class<?>[] parameterTypes2 = constructor2.getParameterTypes();
                Type[] genericParameterTypes = z4 ? constructor2.getGenericParameterTypes() : parameterTypes2;
                Annotation[][] parameterAnnotations = constructor2.getParameterAnnotations();
                int i14 = 0;
                while (i14 < parameterTypes2.length) {
                    Annotation[] annotationArr = parameterAnnotations[i14];
                    int length4 = annotationArr.length;
                    String str3 = str2;
                    int i15 = 0;
                    while (true) {
                        if (i15 >= length4) {
                            jSONField3 = null;
                            break;
                        }
                        int i16 = length4;
                        Annotation annotation = annotationArr[i15];
                        Annotation[] annotationArr2 = annotationArr;
                        if (annotation instanceof JSONField) {
                            jSONField3 = (JSONField) annotation;
                            break;
                        }
                        i15++;
                        length4 = i16;
                        annotationArr = annotationArr2;
                    }
                    if (jSONField3 == null) {
                        throw new JSONException(str3);
                    }
                    Class<?> cls2 = parameterTypes2[i14];
                    Type type2 = genericParameterTypes[i14];
                    Field field3 = TypeUtils.getField(cls, jSONField3.name(), declaredFields, map3);
                    if (field3 != null) {
                        TypeUtils.setAccessible(cls, field3, i);
                    }
                    addField(arrayList, new FieldInfo(jSONField3.name(), cls, cls2, type2, field3, jSONField3.ordinal(), SerializerFeature.of(jSONField3.serialzeFeatures())), z);
                    i14++;
                    str2 = str3;
                    declaredFields = declaredFields;
                    constructor2 = constructor2;
                    map3 = map3;
                    parameterTypes2 = parameterTypes2;
                    methodArr = methodArr;
                    constructor = constructor;
                }
                constructor3 = constructor2;
                Constructor<?> constructor7 = constructor;
                methodArr2 = methodArr;
                HashMap map4 = map3;
                fieldArr = declaredFields;
                FieldInfo[] fieldInfoArr = new FieldInfo[arrayList.size()];
                arrayList.toArray(fieldInfoArr);
                FieldInfo[] fieldInfoArr2 = new FieldInfo[fieldInfoArr.length];
                System.arraycopy(fieldInfoArr, 0, fieldInfoArr2, 0, fieldInfoArr.length);
                Arrays.sort(fieldInfoArr2);
                if (z2) {
                }
                String[] strArr2 = new String[fieldInfoArr.length];
                for (int i17 = 0; i17 < fieldInfoArr.length; i17++) {
                    strArr2[i17] = fieldInfoArr[i17].name;
                }
                strArr = strArr2;
                map = map4;
                constructor = constructor7;
                i3 = 0;
            } else {
                constructor3 = constructor2;
                Constructor<?> constructor8 = constructor;
                methodArr2 = methodArr;
                HashMap map5 = map3;
                fieldArr = declaredFields;
                if (method != null) {
                    TypeUtils.setAccessible(cls, method, i);
                    Class<?>[] parameterTypes3 = method.getParameterTypes();
                    if (parameterTypes3.length > 0) {
                        Type[] genericParameterTypes2 = z4 ? method.getGenericParameterTypes() : parameterTypes3;
                        Annotation[][] parameterAnnotations2 = method.getParameterAnnotations();
                        int i18 = 0;
                        while (i18 < parameterTypes3.length) {
                            Annotation[] annotationArr3 = parameterAnnotations2[i18];
                            int length5 = annotationArr3.length;
                            int i19 = 0;
                            while (true) {
                                if (i19 >= length5) {
                                    jSONField2 = null;
                                    break;
                                }
                                Annotation annotation2 = annotationArr3[i19];
                                if (annotation2 instanceof JSONField) {
                                    jSONField2 = (JSONField) annotation2;
                                    break;
                                }
                                i19++;
                            }
                            if (jSONField2 == null) {
                                throw new JSONException("illegal json creator");
                            }
                            HashMap map6 = map5;
                            addField(arrayList, new FieldInfo(jSONField2.name(), cls, parameterTypes3[i18], genericParameterTypes2[i18], TypeUtils.getField(cls, jSONField2.name(), fieldArr, map6), jSONField2.ordinal(), SerializerFeature.of(jSONField2.serialzeFeatures())), z);
                            i18++;
                            genericParameterTypes2 = genericParameterTypes2;
                            map5 = map6;
                            parameterTypes3 = parameterTypes3;
                        }
                        FieldInfo[] fieldInfoArr3 = new FieldInfo[arrayList.size()];
                        arrayList.toArray(fieldInfoArr3);
                        FieldInfo[] fieldInfoArr4 = new FieldInfo[fieldInfoArr3.length];
                        System.arraycopy(fieldInfoArr3, 0, fieldInfoArr4, 0, fieldInfoArr3.length);
                        Arrays.sort(fieldInfoArr4);
                        return new JavaBeanInfo(cls, null, null, method, fieldInfoArr3, Arrays.equals(fieldInfoArr3, fieldInfoArr4) ? fieldInfoArr3 : fieldInfoArr4, z2 ? (JSONType) cls.getAnnotation(JSONType.class) : null, null);
                    }
                    map = map5;
                } else {
                    map = map5;
                    if (!z5) {
                        if (zIsKotlin && declaredConstructors.length > 0) {
                            String[] koltinConstructorParameters = TypeUtils.getKoltinConstructorParameters(cls);
                            if (koltinConstructorParameters != null) {
                                Constructor<?> constructor9 = constructor3;
                                for (Constructor<?> constructor10 : declaredConstructors) {
                                    Class<?>[] parameterTypes4 = constructor10.getParameterTypes();
                                    if ((parameterTypes4.length <= 0 || !parameterTypes4[parameterTypes4.length - 1].getName().equals("kotlin.jvm.internal.DefaultConstructorMarker")) && (constructor9 == null || constructor9.getParameterTypes().length < parameterTypes4.length)) {
                                        constructor9 = constructor10;
                                    }
                                }
                                constructor9.setAccessible(true);
                                TypeUtils.setAccessible(cls, constructor9, i);
                                Class<?>[] parameterTypes5 = constructor9.getParameterTypes();
                                Type[] genericParameterTypes3 = z4 ? constructor9.getGenericParameterTypes() : parameterTypes5;
                                Annotation[][] parameterAnnotations3 = constructor9.getParameterAnnotations();
                                int i20 = 0;
                                while (i20 < parameterTypes5.length) {
                                    String str4 = koltinConstructorParameters[i20];
                                    Annotation[] annotationArr4 = parameterAnnotations3[i20];
                                    int length6 = annotationArr4.length;
                                    int i21 = 0;
                                    while (true) {
                                        if (i21 >= length6) {
                                            jSONField = null;
                                            break;
                                        }
                                        Annotation annotation3 = annotationArr4[i21];
                                        Annotation[] annotationArr5 = annotationArr4;
                                        if (annotation3 instanceof JSONField) {
                                            jSONField = (JSONField) annotation3;
                                            break;
                                        }
                                        i21++;
                                        annotationArr4 = annotationArr5;
                                    }
                                    Class<?> cls3 = parameterTypes5[i20];
                                    Type type3 = genericParameterTypes3[i20];
                                    Field field4 = TypeUtils.getField(cls, str4, fieldArr, map);
                                    if (field4 != null && jSONField == null) {
                                        jSONField = (JSONField) field4.getAnnotation(JSONField.class);
                                    }
                                    if (jSONField != null) {
                                        iOrdinal = jSONField.ordinal();
                                        iOf = SerializerFeature.of(jSONField.serialzeFeatures());
                                        String strName2 = jSONField.name();
                                        if (strName2.length() != 0) {
                                            str4 = strName2;
                                        }
                                        str = str4;
                                    } else {
                                        str = str4;
                                        iOrdinal = 0;
                                        iOf = 0;
                                    }
                                    addField(arrayList, new FieldInfo(str, cls, cls3, type3, field4, iOrdinal, iOf), z);
                                    i20++;
                                    constructor9 = constructor9;
                                    parameterTypes5 = parameterTypes5;
                                }
                                constructor3 = constructor9;
                                FieldInfo[] fieldInfoArr5 = new FieldInfo[arrayList.size()];
                                arrayList.toArray(fieldInfoArr5);
                                FieldInfo[] fieldInfoArr6 = new FieldInfo[fieldInfoArr5.length];
                                i3 = 0;
                                System.arraycopy(fieldInfoArr5, 0, fieldInfoArr6, 0, fieldInfoArr5.length);
                                Arrays.sort(fieldInfoArr6);
                                String[] strArr3 = new String[fieldInfoArr5.length];
                                for (int i22 = 0; i22 < fieldInfoArr5.length; i22++) {
                                    strArr3[i22] = fieldInfoArr5[i22].name;
                                }
                                strArr = strArr3;
                            } else {
                                throw new JSONException("default constructor not found. " + cls);
                            }
                        } else {
                            throw new JSONException("default constructor not found. " + cls);
                        }
                    }
                    constructor = constructor8;
                }
                i3 = 0;
                constructor = constructor8;
            }
        } else {
            methodArr2 = methodArr;
            map = map3;
            constructor3 = null;
            i3 = 0;
            fieldArr = declaredFields;
        }
        if (constructor != null) {
            TypeUtils.setAccessible(cls, constructor, i);
        }
        int i23 = 4;
        if (z) {
            constructor4 = constructor;
            method2 = method;
            fieldArr2 = fieldArr;
            methodArr3 = methodArr2;
        } else {
            Method[] methodArr6 = methodArr2;
            int length7 = methodArr6.length;
            int i24 = i3;
            while (i24 < length7) {
                Method method6 = methodArr6[i24];
                String name = method6.getName();
                if (name.length() >= i23 && ((returnType = method6.getReturnType()) == Void.TYPE || returnType == method6.getDeclaringClass())) {
                    if (method6.getParameterTypes().length == 1) {
                        JSONField supperMethodAnnotation = z3 ? (JSONField) method6.getAnnotation(JSONField.class) : null;
                        if (supperMethodAnnotation == null && z3) {
                            supperMethodAnnotation = TypeUtils.getSupperMethodAnnotation(cls, method6);
                        }
                        JSONField jSONField6 = supperMethodAnnotation;
                        if (jSONField6 == null) {
                            iOrdinal2 = 0;
                            iOf2 = 0;
                        } else if (jSONField6.deserialize()) {
                            iOrdinal2 = jSONField6.ordinal();
                            iOf2 = SerializerFeature.of(jSONField6.serialzeFeatures());
                            if (jSONField6.name().length() != 0) {
                                i24 = i24;
                                length7 = length7;
                                constructor = constructor;
                                methodArr6 = methodArr6;
                                method = method;
                                map = map;
                                fieldArr = fieldArr;
                                addField(arrayList, new FieldInfo(jSONField6.name(), method6, null, cls, type, iOrdinal2, iOf2, jSONField6, null, z4), z);
                                TypeUtils.setAccessible(cls, method6, i);
                            }
                            fieldArr3 = fieldArr;
                            map2 = map;
                        } else {
                            i24 = i24;
                            length7 = length7;
                            methodArr6 = methodArr6;
                            constructor = constructor;
                            method = method;
                            fieldArr3 = fieldArr;
                            map2 = map;
                        }
                        if (name.startsWith("set")) {
                            char cCharAt = name.charAt(3);
                            if (Character.isUpperCase(cCharAt)) {
                                if (TypeUtils.compatibleWithJavaBean) {
                                    strDecapitalize = TypeUtils.decapitalize(name.substring(3));
                                } else {
                                    strDecapitalize = Character.toLowerCase(name.charAt(3)) + name.substring(4);
                                }
                                field = TypeUtils.getField(cls, strDecapitalize, fieldArr, map);
                                if (field != null && method6.getParameterTypes()[0] == Boolean.TYPE) {
                                    StringBuilder sb = new StringBuilder();
                                    sb.append("is");
                                    sb.append(Character.toUpperCase(strDecapitalize.charAt(0)));
                                    z = true;
                                    sb.append(strDecapitalize.substring(1));
                                    field = TypeUtils.getField(cls, sb.toString(), fieldArr, map);
                                }
                                field2 = field;
                                if (field2 == null) {
                                    map2 = map;
                                    fieldArr3 = fieldArr;
                                    jSONField4 = jSONField6;
                                    i6 = iOrdinal2;
                                    i7 = iOf2;
                                    if (propertyNamingStrategy != 0) {
                                        strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                    }
                                    addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                    TypeUtils.setAccessible(cls, method6, i);
                                } else {
                                    if (z3) {
                                        jSONField5 = (JSONField) field2.getAnnotation(JSONField.class);
                                    } else {
                                        jSONField5 = null;
                                    }
                                    if (jSONField5 != null) {
                                        iOrdinal2 = jSONField5.ordinal();
                                        iOf2 = SerializerFeature.of(jSONField5.serialzeFeatures());
                                        if (jSONField5.name().length() != 0) {
                                            map2 = map;
                                            fieldArr3 = fieldArr;
                                            addField(arrayList, new FieldInfo(jSONField5.name(), method6, field2, cls, type, iOrdinal2, iOf2, jSONField6, jSONField5, z4), z);
                                        } else {
                                            map2 = map;
                                            fieldArr3 = fieldArr;
                                            if (jSONField6 == null) {
                                                i6 = iOrdinal2;
                                                i7 = iOf2;
                                                jSONField4 = jSONField5;
                                            }
                                            if (propertyNamingStrategy != 0) {
                                                strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                            }
                                            addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                            TypeUtils.setAccessible(cls, method6, i);
                                        }
                                    } else {
                                        map2 = map;
                                        fieldArr3 = fieldArr;
                                    }
                                    jSONField4 = jSONField6;
                                    i6 = iOrdinal2;
                                    i7 = iOf2;
                                    if (propertyNamingStrategy != 0) {
                                        strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                    }
                                    addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                    TypeUtils.setAccessible(cls, method6, i);
                                }
                            } else if (cCharAt == '_') {
                                strDecapitalize = name.substring(4);
                            } else if (cCharAt == 'f') {
                                strDecapitalize = name.substring(3);
                            } else if (name.length() >= 5 && Character.isUpperCase(name.charAt(4))) {
                                strDecapitalize = TypeUtils.decapitalize(name.substring(3));
                            }
                            field = TypeUtils.getField(cls, strDecapitalize, fieldArr, map);
                            boolean z6 = field != null ? true : true;
                            field2 = field;
                            if (field2 == null) {
                                map2 = map;
                                fieldArr3 = fieldArr;
                                jSONField4 = jSONField6;
                                i6 = iOrdinal2;
                                i7 = iOf2;
                                if (propertyNamingStrategy != 0) {
                                    strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                }
                                addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                TypeUtils.setAccessible(cls, method6, i);
                            } else {
                                if (z3) {
                                    jSONField5 = (JSONField) field2.getAnnotation(JSONField.class);
                                } else {
                                    jSONField5 = null;
                                }
                                if (jSONField5 != null) {
                                    iOrdinal2 = jSONField5.ordinal();
                                    iOf2 = SerializerFeature.of(jSONField5.serialzeFeatures());
                                    if (jSONField5.name().length() != 0) {
                                        map2 = map;
                                        fieldArr3 = fieldArr;
                                        addField(arrayList, new FieldInfo(jSONField5.name(), method6, field2, cls, type, iOrdinal2, iOf2, jSONField6, jSONField5, z4), z);
                                    } else {
                                        map2 = map;
                                        fieldArr3 = fieldArr;
                                        if (jSONField6 == null) {
                                            i6 = iOrdinal2;
                                            i7 = iOf2;
                                            jSONField4 = jSONField5;
                                        }
                                        if (propertyNamingStrategy != 0) {
                                            strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                        }
                                        addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                        TypeUtils.setAccessible(cls, method6, i);
                                    }
                                } else {
                                    map2 = map;
                                    fieldArr3 = fieldArr;
                                }
                                jSONField4 = jSONField6;
                                i6 = iOrdinal2;
                                i7 = iOf2;
                                if (propertyNamingStrategy != 0) {
                                    strDecapitalize = propertyNamingStrategy.translate(strDecapitalize);
                                }
                                addField(arrayList, new FieldInfo(strDecapitalize, method6, null, cls, type, i6, i7, jSONField4, null, z4), z);
                                TypeUtils.setAccessible(cls, method6, i);
                            }
                        }
                        fieldArr3 = fieldArr;
                        map2 = map;
                    } else {
                        i24 = i24;
                        length7 = length7;
                        methodArr6 = methodArr6;
                        constructor = constructor;
                        method = method;
                        fieldArr3 = fieldArr;
                        map2 = map;
                    }
                    i24++;
                    method = method;
                    constructor = constructor;
                    map = map2;
                    fieldArr = fieldArr3;
                    length7 = length7;
                    methodArr6 = methodArr6;
                    i23 = 4;
                } else {
                    i24 = i24;
                    length7 = length7;
                    methodArr6 = methodArr6;
                    constructor = constructor;
                    method = method;
                    fieldArr3 = fieldArr;
                    map2 = map;
                }
                i24++;
                method = method;
                constructor = constructor;
                map = map2;
                fieldArr = fieldArr3;
                length7 = length7;
                methodArr6 = methodArr6;
                i23 = 4;
            }
            methodArr3 = methodArr6;
            constructor4 = constructor;
            method2 = method;
            fieldArr2 = fieldArr;
        }
        Field[] fieldArr4 = fieldArr2;
        ArrayList<Field> arrayList3 = new ArrayList(fieldArr4.length);
        for (Field field5 : fieldArr4) {
            int modifiers2 = field5.getModifiers();
            if ((modifiers2 & 8) == 0) {
                if ((modifiers2 & 16) != 0) {
                    Class<?> type4 = field5.getType();
                    if (Map.class.isAssignableFrom(type4) || Collection.class.isAssignableFrom(type4)) {
                        if ((field5.getModifiers() & 1) != 0) {
                            arrayList3.add(field5);
                        }
                    }
                } else if ((field5.getModifiers() & 1) != 0) {
                    arrayList3.add(field5);
                }
            }
        }
        for (Class<? super Object> superclass2 = cls.getSuperclass(); superclass2 != null && superclass2 != Object.class; superclass2 = superclass2.getSuperclass()) {
            for (Field field6 : superclass2.getDeclaredFields()) {
                int modifiers3 = field6.getModifiers();
                if ((modifiers3 & 8) == 0) {
                    if ((modifiers3 & 16) != 0) {
                        Class<?> type5 = field6.getType();
                        if (Map.class.isAssignableFrom(type5) || Collection.class.isAssignableFrom(type5)) {
                            if ((modifiers3 & 1) != 0) {
                                arrayList3.add(field6);
                            }
                        }
                    } else if ((modifiers3 & 1) != 0) {
                        arrayList3.add(field6);
                    }
                }
            }
        }
        for (Field field7 : arrayList3) {
            String name2 = field7.getName();
            int size = arrayList.size();
            boolean z7 = false;
            for (int i25 = 0; i25 < size; i25++) {
                if (((FieldInfo) arrayList.get(i25)).name.equals(name2)) {
                    z7 = true;
                }
            }
            if (!z7) {
                JSONField jSONField7 = z3 ? (JSONField) field7.getAnnotation(JSONField.class) : null;
                if (jSONField7 != null) {
                    int iOrdinal3 = jSONField7.ordinal();
                    int iOf3 = SerializerFeature.of(jSONField7.serialzeFeatures());
                    if (jSONField7.name().length() != 0) {
                        name2 = jSONField7.name();
                    }
                    i4 = iOrdinal3;
                    i5 = iOf3;
                } else {
                    i4 = 0;
                    i5 = 0;
                }
                if (propertyNamingStrategy != 0) {
                    name2 = propertyNamingStrategy.translate(name2);
                }
                TypeUtils.setAccessible(cls, field7, i);
                addField(arrayList, new FieldInfo(name2, null, field7, cls, type, i4, i5, null, jSONField7, z4), z);
            }
        }
        if (!z) {
            Method[] methodArr7 = methodArr3;
            int i26 = 0;
            for (int length8 = methodArr7.length; i26 < length8; length8 = length8) {
                Method method7 = methodArr7[i26];
                String name3 = method7.getName();
                if (name3.length() >= 4 && name3.startsWith("get")) {
                    if (Character.isUpperCase(name3.charAt(3)) && method7.getParameterTypes().length == 0) {
                        Class<?> returnType2 = method7.getReturnType();
                        if (Collection.class.isAssignableFrom(returnType2) || Map.class.isAssignableFrom(returnType2)) {
                            JSONField jSONField8 = z3 ? (JSONField) method7.getAnnotation(JSONField.class) : null;
                            if (jSONField8 != null) {
                                strName = jSONField8.name();
                                if (strName.length() <= 0) {
                                    strName = Character.toLowerCase(name3.charAt(3)) + name3.substring(4);
                                }
                            } else {
                                strName = Character.toLowerCase(name3.charAt(3)) + name3.substring(4);
                            }
                            addField(arrayList, new FieldInfo(strName, method7, null, cls, type, 0, 0, jSONField8, null, z4), z);
                            TypeUtils.setAccessible(cls, method7, i);
                        }
                    }
                }
                i26++;
            }
        }
        FieldInfo[] fieldInfoArr7 = new FieldInfo[arrayList.size()];
        arrayList.toArray(fieldInfoArr7);
        FieldInfo[] fieldInfoArr8 = new FieldInfo[fieldInfoArr7.length];
        System.arraycopy(fieldInfoArr7, 0, fieldInfoArr8, 0, fieldInfoArr7.length);
        Arrays.sort(fieldInfoArr8);
        return new JavaBeanInfo(cls, constructor4, constructor3, method2, fieldInfoArr7, fieldInfoArr8, z2 ? (JSONType) cls.getAnnotation(JSONType.class) : null, strArr);
    }
}
