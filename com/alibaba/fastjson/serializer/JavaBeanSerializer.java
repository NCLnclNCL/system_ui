package com.alibaba.fastjson.serializer;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.annotation.JSONType;
import com.alibaba.fastjson.util.FieldInfo;
import com.alibaba.fastjson.util.TypeUtils;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class JavaBeanSerializer implements ObjectSerializer {
    protected int features;
    private final FieldSerializer[] getters;
    private final FieldSerializer[] sortedGetters;
    protected final String typeKey;
    protected final String typeName;
    private static final char[] true_chars = {'t', 'r', 'u', 'e'};
    private static final char[] false_chars = {'f', 'a', 'l', 's', 'e'};

    public JavaBeanSerializer(Class<?> cls) {
        this(cls, (PropertyNamingStrategy) null);
    }

    public JavaBeanSerializer(Class<?> cls, PropertyNamingStrategy propertyNamingStrategy) {
        this(cls, cls.getModifiers(), (Map) null, false, true, true, true, propertyNamingStrategy);
    }

    public JavaBeanSerializer(Class<?> cls, String... strArr) {
        this(cls, cls.getModifiers(), map(strArr), false, true, true, true, null);
    }

    private static Map<String, String> map(String... strArr) {
        HashMap map = new HashMap();
        for (String str : strArr) {
            map.put(str, str);
        }
        return map;
    }

    public JavaBeanSerializer(Class<?> cls, int i, Map<String, String> map, boolean z, boolean z2, boolean z3, boolean z4, PropertyNamingStrategy propertyNamingStrategy) {
        PropertyNamingStrategy propertyNamingStrategy2;
        String strTypeName;
        String strTypeKey;
        PropertyNamingStrategy propertyNamingStrategyNaming;
        this.features = 0;
        JSONType jSONType = z2 ? (JSONType) cls.getAnnotation(JSONType.class) : null;
        if (jSONType != null) {
            this.features = SerializerFeature.of(jSONType.serialzeFeatures());
            strTypeName = jSONType.typeName();
            if (strTypeName.length() == 0) {
                strTypeName = null;
                strTypeKey = null;
            } else {
                String strTypeKey2 = null;
                for (Class<? super Object> superclass = cls.getSuperclass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                    JSONType jSONType2 = (JSONType) superclass.getAnnotation(JSONType.class);
                    if (jSONType2 == null) {
                        break;
                    }
                    strTypeKey2 = jSONType2.typeKey();
                    if (strTypeKey2.length() != 0) {
                        break;
                    }
                }
                strTypeKey = strTypeKey2;
                for (Class<?> cls2 : cls.getInterfaces()) {
                    JSONType jSONType3 = (JSONType) cls2.getAnnotation(JSONType.class);
                    if (jSONType3 != null) {
                        strTypeKey = jSONType3.typeKey();
                        if (strTypeKey.length() != 0) {
                            break;
                        }
                    }
                }
                if (strTypeKey != null && strTypeKey.length() == 0) {
                    strTypeKey = null;
                }
            }
            propertyNamingStrategy2 = (propertyNamingStrategy != null || (propertyNamingStrategyNaming = jSONType.naming()) == PropertyNamingStrategy.CamelCase) ? propertyNamingStrategy : propertyNamingStrategyNaming;
        } else {
            propertyNamingStrategy2 = propertyNamingStrategy;
            strTypeName = null;
            strTypeKey = null;
        }
        this.typeName = strTypeName;
        this.typeKey = strTypeKey;
        List<FieldInfo> listComputeGetters = TypeUtils.computeGetters(cls, i, z, jSONType, map, false, z3, z4, propertyNamingStrategy2);
        ArrayList arrayList = new ArrayList();
        Iterator<FieldInfo> it = listComputeGetters.iterator();
        while (it.hasNext()) {
            arrayList.add(new FieldSerializer(it.next()));
        }
        this.getters = (FieldSerializer[]) arrayList.toArray(new FieldSerializer[arrayList.size()]);
        String[] strArrOrders = jSONType != null ? jSONType.orders() : null;
        if (strArrOrders != null && strArrOrders.length != 0) {
            List<FieldInfo> listComputeGetters2 = TypeUtils.computeGetters(cls, i, z, jSONType, map, true, z3, z4, propertyNamingStrategy2);
            ArrayList arrayList2 = new ArrayList();
            Iterator<FieldInfo> it2 = listComputeGetters2.iterator();
            while (it2.hasNext()) {
                arrayList2.add(new FieldSerializer(it2.next()));
            }
            this.sortedGetters = (FieldSerializer[]) arrayList2.toArray(new FieldSerializer[arrayList2.size()]);
            return;
        }
        FieldSerializer[] fieldSerializerArr = this.getters;
        FieldSerializer[] fieldSerializerArr2 = new FieldSerializer[fieldSerializerArr.length];
        System.arraycopy(fieldSerializerArr, 0, fieldSerializerArr2, 0, fieldSerializerArr.length);
        Arrays.sort(fieldSerializerArr2);
        if (Arrays.equals(fieldSerializerArr2, this.getters)) {
            this.sortedGetters = this.getters;
        } else {
            this.sortedGetters = fieldSerializerArr2;
        }
    }

    /* JADX WARN: Code duplicated, block: B:156:0x0223 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:157:0x0225 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:159:0x022b A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:161:0x0234 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:163:0x0238 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:164:0x023d A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:166:0x0241 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:167:0x0246  */
    /* JADX WARN: Code duplicated, block: B:172:0x0254 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:175:0x0268 A[LOOP:3: B:170:0x024e->B:175:0x0268, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:177:0x0270  */
    /* JADX WARN: Code duplicated, block: B:180:0x0277  */
    /* JADX WARN: Code duplicated, block: B:181:0x027d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:182:0x027f  */
    /* JADX WARN: Code duplicated, block: B:183:0x0281 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:194:0x02a0  */
    /* JADX WARN: Code duplicated, block: B:198:0x02af A[Catch: all -> 0x05d0, Exception -> 0x05d6, LOOP:4: B:196:0x02a9->B:198:0x02af, LOOP_END, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:200:0x02c3  */
    /* JADX WARN: Code duplicated, block: B:202:0x02c8  */
    /* JADX WARN: Code duplicated, block: B:203:0x02ca A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:206:0x02d0 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:208:0x02d7 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:210:0x02db A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:211:0x02e0 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:213:0x02e4 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:217:0x02f5 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TRY_LEAVE, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:220:0x030b  */
    /* JADX WARN: Code duplicated, block: B:223:0x0311 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:288:0x03de  */
    /* JADX WARN: Code duplicated, block: B:291:0x03e8 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:318:0x042a A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:320:0x0433 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:322:0x0437 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:323:0x043b A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:326:0x0452 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:327:0x0456  */
    /* JADX WARN: Code duplicated, block: B:329:0x045a A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:330:0x045c A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:333:0x0466 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:334:0x0468 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:335:0x046a A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:337:0x0471  */
    /* JADX WARN: Code duplicated, block: B:338:0x0473 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:339:0x0475 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:341:0x0480 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:343:0x0484 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:344:0x0488  */
    /* JADX WARN: Code duplicated, block: B:348:0x04a8  */
    /* JADX WARN: Code duplicated, block: B:350:0x04b5 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:352:0x04ba A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:385:0x0536 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:386:0x0538  */
    /* JADX WARN: Code duplicated, block: B:388:0x053c A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:390:0x0543 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:392:0x054c A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:396:0x0559 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:397:0x0560 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:399:0x0564 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:400:0x0569 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:401:0x0570 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:403:0x0576 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:404:0x0578 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:406:0x0581 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:408:0x0590  */
    /* JADX WARN: Code duplicated, block: B:409:0x0592  */
    /* JADX WARN: Code duplicated, block: B:411:0x0595 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:412:0x059a A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:413:0x059f A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:414:0x05aa A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:415:0x05af A[Catch: all -> 0x05d0, Exception -> 0x05d6, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:416:0x05b4 A[Catch: all -> 0x05d0, Exception -> 0x05d6, TRY_LEAVE, TryCatch #9 {Exception -> 0x05d6, all -> 0x05d0, blocks: (B:117:0x017d, B:119:0x0198, B:121:0x019c, B:124:0x01a1, B:126:0x01a5, B:130:0x01b0, B:131:0x01b4, B:133:0x01ba, B:139:0x01d5, B:141:0x01dc, B:143:0x01e0, B:157:0x0225, B:159:0x022b, B:169:0x024a, B:170:0x024e, B:172:0x0254, B:184:0x0283, B:186:0x0287, B:195:0x02a2, B:196:0x02a9, B:198:0x02af, B:204:0x02cc, B:206:0x02d0, B:208:0x02d7, B:210:0x02db, B:211:0x02e0, B:213:0x02e4, B:214:0x02e9, B:215:0x02ef, B:217:0x02f5, B:225:0x0315, B:227:0x0321, B:229:0x032e, B:231:0x0332, B:235:0x033d, B:237:0x0340, B:293:0x03ec, B:295:0x03f0, B:297:0x03f4, B:299:0x03f8, B:301:0x03fc, B:303:0x0400, B:310:0x0412, B:312:0x0416, B:314:0x041a, B:305:0x0404, B:307:0x0408, B:318:0x042a, B:320:0x0433, B:322:0x0437, B:323:0x043b, B:324:0x043f, B:326:0x0452, B:330:0x045c, B:331:0x0460, B:335:0x046a, B:336:0x046d, B:339:0x0475, B:341:0x0480, B:343:0x0484, B:345:0x048a, B:349:0x04ab, B:350:0x04b5, B:353:0x04bc, B:357:0x04c4, B:362:0x04d0, B:364:0x04d6, B:366:0x04da, B:367:0x04dc, B:369:0x04e4, B:371:0x04e8, B:372:0x04ec, B:375:0x04fc, B:376:0x0506, B:377:0x0509, B:379:0x050d, B:380:0x0516, B:383:0x051c, B:384:0x0529, B:388:0x053c, B:390:0x0543, B:392:0x054c, B:395:0x0554, B:396:0x0559, B:397:0x0560, B:399:0x0564, B:400:0x0569, B:401:0x0570, B:404:0x0578, B:406:0x0581, B:411:0x0595, B:412:0x059a, B:413:0x059f, B:414:0x05aa, B:415:0x05af, B:416:0x05b4, B:239:0x0345, B:242:0x0354, B:244:0x035f, B:246:0x0363, B:249:0x036a, B:251:0x036d, B:254:0x0376, B:256:0x037e, B:258:0x0389, B:260:0x038d, B:263:0x0394, B:265:0x0397, B:267:0x039c, B:268:0x03a2, B:270:0x03aa, B:272:0x03b5, B:274:0x03b9, B:277:0x03c0, B:279:0x03c3, B:281:0x03c8, B:283:0x03d1, B:285:0x03d5, B:188:0x028e, B:190:0x0292, B:191:0x0297, B:193:0x029b, B:161:0x0234, B:163:0x0238, B:164:0x023d, B:166:0x0241, B:146:0x01ee, B:148:0x01f2, B:149:0x01fd, B:151:0x0201, B:152:0x020e, B:153:0x0215, B:429:0x05ea, B:430:0x05f2, B:432:0x05f8, B:437:0x060a, B:439:0x0613, B:442:0x0623, B:444:0x0627, B:445:0x062b), top: B:471:0x017d }] */
    /* JADX WARN: Code duplicated, block: B:469:0x0651 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:485:0x026b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:486:0x0264 A[SYNTHETIC] */
    @Override // com.alibaba.fastjson.serializer.ObjectSerializer
    public void write(JSONSerializer jSONSerializer, Object obj, Object obj2, Type type) throws Throwable {
        FieldSerializer[] fieldSerializerArr;
        SerialContext serialContext;
        Exception exc;
        Throwable th;
        boolean z;
        boolean z2;
        Object propertyValue;
        boolean z3;
        int i;
        boolean z4;
        boolean z5;
        List<PropertyPreFilter> list;
        List<PropertyFilter> list2;
        boolean z6;
        String strProcess;
        Object obj3;
        String str;
        List<ValueFilter> list3;
        FieldInfo fieldInfo;
        Object obj4;
        String string;
        boolean z7;
        String str2;
        boolean z8;
        char[] cArr;
        int length;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        Iterator<ValueFilter> it;
        Object objProcess;
        Object objValueOf;
        Iterator<NameFilter> it2;
        Object obj5;
        Iterator<PropertyFilter> it3;
        Object objValueOf2;
        Object obj6 = obj;
        SerializeWriter serializeWriter = jSONSerializer.out;
        if (obj6 == null) {
            serializeWriter.writeNull();
            return;
        }
        if ((jSONSerializer.context == null || (jSONSerializer.context.features & SerializerFeature.DisableCircularReferenceDetect.mask) == 0) && jSONSerializer.references != null && jSONSerializer.references.containsKey(obj6)) {
            jSONSerializer.writeReference(obj);
            return;
        }
        if ((serializeWriter.features & SerializerFeature.SortField.mask) != 0) {
            fieldSerializerArr = this.sortedGetters;
        } else {
            fieldSerializerArr = this.getters;
        }
        SerialContext serialContext2 = jSONSerializer.context;
        if ((serializeWriter.features & SerializerFeature.DisableCircularReferenceDetect.mask) == 0) {
            jSONSerializer.context = new SerialContext(serialContext2, obj6, obj2, this.features);
            if (jSONSerializer.references == null) {
                jSONSerializer.references = new IdentityHashMap<>();
            }
            jSONSerializer.references.put(obj6, jSONSerializer.context);
        }
        boolean z9 = ((this.features & SerializerFeature.BeanToArray.mask) == 0 && (serializeWriter.features & SerializerFeature.BeanToArray.mask) == 0) ? false : true;
        char c = z9 ? '[' : '{';
        char c2 = z9 ? ']' : '}';
        try {
            int i7 = serializeWriter.count + 1;
            if (i7 > serializeWriter.buf.length) {
                try {
                    if (serializeWriter.writer == null) {
                        serializeWriter.expandCapacity(i7);
                    } else {
                        serializeWriter.flush();
                        i7 = 1;
                    }
                } catch (Exception e) {
                    exc = e;
                    serialContext = serialContext2;
                    if (obj2 != null) {
                        try {
                        } catch (Throwable th2) {
                            th = th2;
                            th = th;
                            jSONSerializer.context = serialContext;
                            throw th;
                        }
                    }
                    throw new JSONException(obj2 != null ? "write javaBean error, fastjson version 1.1.71, fieldName : " + obj2 : "write javaBean error, fastjson version 1.1.71", exc);
                } catch (Throwable th3) {
                    th = th3;
                    serialContext = serialContext2;
                    jSONSerializer.context = serialContext;
                    throw th;
                }
            }
            serializeWriter.buf[serializeWriter.count] = c;
            serializeWriter.count = i7;
            if (fieldSerializerArr.length > 0 && (serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                jSONSerializer.incrementIndent();
                jSONSerializer.println();
            }
            if (!(((this.features & SerializerFeature.WriteClassName.mask) == 0 && ((serializeWriter.features & SerializerFeature.WriteClassName.mask) == 0 || (type == null && (serializeWriter.features & SerializerFeature.NotWriteRootClassName.mask) != 0 && (jSONSerializer.context == null || jSONSerializer.context.parent == null)))) ? false : true) || obj.getClass() == type) {
                z = false;
            } else {
                serializeWriter.writeFieldName(this.typeKey != null ? this.typeKey : jSONSerializer.config.typeKey, false);
                String name = this.typeName;
                if (name == null) {
                    name = obj.getClass().getName();
                }
                jSONSerializer.write(name);
                z = true;
            }
            char cWriteBefore = z ? ',' : (char) 0;
            if (jSONSerializer.beforeFilters != null) {
                Iterator<BeforeFilter> it4 = jSONSerializer.beforeFilters.iterator();
                while (it4.hasNext()) {
                    cWriteBefore = it4.next().writeBefore(jSONSerializer, obj6, cWriteBefore);
                }
            }
            boolean z10 = cWriteBefore == ',';
            boolean z11 = (serializeWriter.features & SerializerFeature.QuoteFieldNames.mask) != 0 && (serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) == 0;
            boolean z12 = (serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0;
            boolean z13 = (SerializerFeature.NotWriteDefaultValue.mask & serializeWriter.features) != 0;
            List<PropertyFilter> list4 = jSONSerializer.propertyFilters;
            List<NameFilter> list5 = jSONSerializer.nameFilters;
            boolean z14 = z10;
            List<ValueFilter> list6 = jSONSerializer.valueFilters;
            List<PropertyPreFilter> list7 = jSONSerializer.propertyPreFilters;
            char c3 = c2;
            int i8 = 0;
            while (i8 < fieldSerializerArr.length) {
                try {
                    try {
                        FieldSerializer fieldSerializer = fieldSerializerArr[i8];
                        FieldSerializer[] fieldSerializerArr2 = fieldSerializerArr;
                        FieldInfo fieldInfo2 = fieldSerializer.fieldInfo;
                        int i9 = i8;
                        Class<?> cls = fieldInfo2.fieldClass;
                        boolean z15 = z12;
                        String str3 = fieldInfo2.name;
                        boolean z16 = z11;
                        boolean z17 = z13;
                        if (((SerializerFeature.SkipTransientField.mask & serializeWriter.features) == 0 || fieldInfo2.field == null || !fieldInfo2.fieldTransient) && (this.typeKey == null || !this.typeKey.equals(str3))) {
                            if (list7 == null) {
                                z2 = true;
                                break;
                            }
                            Iterator<PropertyPreFilter> it5 = list7.iterator();
                            while (true) {
                                if (it5.hasNext()) {
                                    if (!it5.next().apply(jSONSerializer, obj6, str3)) {
                                        z2 = false;
                                        break;
                                    }
                                } else {
                                    z2 = true;
                                    break;
                                }
                            }
                            if (z2) {
                                Object objEmptyList = null;
                                long j = 0;
                                if (fieldInfo2.fieldAccess) {
                                    if (cls == Integer.TYPE) {
                                        i = fieldInfo2.field.getInt(obj6);
                                        z3 = true;
                                    } else {
                                        if (cls == Long.TYPE) {
                                            j = fieldInfo2.field.getLong(obj6);
                                            z3 = true;
                                            i = 0;
                                        } else if (cls == Boolean.TYPE) {
                                            objEmptyList = null;
                                            z4 = fieldInfo2.field.getBoolean(obj6);
                                            z3 = true;
                                            i = 0;
                                        } else {
                                            propertyValue = fieldInfo2.field.get(obj6);
                                        }
                                        z5 = false;
                                        if (list4 != null) {
                                            if (z3) {
                                                list = list7;
                                                if (cls == Integer.TYPE) {
                                                    objValueOf2 = Integer.valueOf(i);
                                                } else if (cls == Long.TYPE) {
                                                    objValueOf2 = Long.valueOf(j);
                                                } else {
                                                    if (cls == Boolean.TYPE) {
                                                        objValueOf2 = Boolean.valueOf(z4);
                                                    }
                                                    it3 = list4.iterator();
                                                    while (true) {
                                                        if (it3.hasNext()) {
                                                            list2 = list4;
                                                            if (!it3.next().apply(obj6, str3, obj5)) {
                                                                objEmptyList = obj5;
                                                                z6 = false;
                                                                break;
                                                            }
                                                            list4 = list2;
                                                        } else {
                                                            list2 = list4;
                                                            objEmptyList = obj5;
                                                        }
                                                    }
                                                    if (z6) {
                                                        if (list5 != null) {
                                                            if (z3 || z5) {
                                                                objValueOf = objEmptyList;
                                                            } else {
                                                                if (cls == Integer.TYPE) {
                                                                    objValueOf = Integer.valueOf(i);
                                                                } else if (cls == Long.TYPE) {
                                                                    objValueOf = Long.valueOf(j);
                                                                } else if (cls == Boolean.TYPE) {
                                                                    objValueOf = Boolean.valueOf(z4);
                                                                } else {
                                                                    objValueOf = objEmptyList;
                                                                }
                                                                z5 = true;
                                                            }
                                                            strProcess = str3;
                                                            for (it2 = list5.iterator(); it2.hasNext(); it2 = it2) {
                                                                strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                            }
                                                            objEmptyList = objValueOf;
                                                        } else {
                                                            strProcess = str3;
                                                        }
                                                        if (list6 != null) {
                                                            if (z3 && !z5) {
                                                                if (cls == Integer.TYPE) {
                                                                    objEmptyList = Integer.valueOf(i);
                                                                } else if (cls == Long.TYPE) {
                                                                    objEmptyList = Long.valueOf(j);
                                                                } else if (cls == Boolean.TYPE) {
                                                                    objEmptyList = Boolean.valueOf(z4);
                                                                }
                                                                z5 = true;
                                                            }
                                                            it = list6.iterator();
                                                            objProcess = objEmptyList;
                                                            while (it.hasNext()) {
                                                                Iterator<ValueFilter> it6 = it;
                                                                objProcess = it.next().process(obj6, str3, objProcess);
                                                                it = it6;
                                                            }
                                                            obj3 = objEmptyList;
                                                            objEmptyList = objProcess;
                                                        } else {
                                                            obj3 = objEmptyList;
                                                        }
                                                        str = "";
                                                        if (z5 || objEmptyList != null) {
                                                            list3 = list6;
                                                            fieldInfo = fieldInfo2;
                                                            str = "";
                                                        } else {
                                                            list3 = list6;
                                                            int i10 = this.features | fieldInfo2.serialzeFeatures | serializeWriter.features;
                                                            if (cls == Boolean.class) {
                                                                int i11 = SerializerFeature.WriteNullBooleanAsFalse.mask;
                                                                fieldInfo = fieldInfo2;
                                                                int i12 = SerializerFeature.WriteMapNullValue.mask | i11;
                                                                if (!z9 && (i10 & i12) == 0) {
                                                                    if ((i12 & serializeWriter.features) == 0) {
                                                                    }
                                                                }
                                                                if ((i10 & i11) != 0 || (serializeWriter.features & i11) != 0) {
                                                                    objEmptyList = false;
                                                                }
                                                            } else {
                                                                fieldInfo = fieldInfo2;
                                                                str = "";
                                                                if (cls == String.class) {
                                                                    int i13 = SerializerFeature.WriteNullStringAsEmpty.mask;
                                                                    int i14 = SerializerFeature.WriteMapNullValue.mask | i13;
                                                                    if (z9 || (i10 & i14) != 0 || (i14 & serializeWriter.features) != 0) {
                                                                        if ((i10 & i13) != 0 || (serializeWriter.features & i13) != 0) {
                                                                            objEmptyList = str;
                                                                        }
                                                                    }
                                                                } else if (Number.class.isAssignableFrom(cls)) {
                                                                    int i15 = SerializerFeature.WriteNullNumberAsZero.mask;
                                                                    int i16 = SerializerFeature.WriteMapNullValue.mask | i15;
                                                                    if (z9 || (i10 & i16) != 0 || (i16 & serializeWriter.features) != 0) {
                                                                        if ((i10 & i15) != 0 || (serializeWriter.features & i15) != 0) {
                                                                            objEmptyList = 0;
                                                                        }
                                                                    }
                                                                } else if (Collection.class.isAssignableFrom(cls)) {
                                                                    int i17 = SerializerFeature.WriteNullListAsEmpty.mask;
                                                                    int i18 = SerializerFeature.WriteMapNullValue.mask | i17;
                                                                    if (z9 || (i10 & i18) != 0 || (i18 & serializeWriter.features) != 0) {
                                                                        if ((i10 & i17) != 0 || (serializeWriter.features & i17) != 0) {
                                                                            objEmptyList = Collections.emptyList();
                                                                        }
                                                                    }
                                                                } else if (z9 || fieldSerializer.writeNull || serializeWriter.isEnabled(SerializerFeature.WriteMapNullValue)) {
                                                                }
                                                            }
                                                        }
                                                        obj4 = objEmptyList;
                                                        if (z5 || obj4 == null || !z17 || (((cls != Byte.TYPE && cls != Short.TYPE && cls != Integer.TYPE && cls != Long.TYPE && cls != Float.TYPE && cls != Double.TYPE) || !(obj4 instanceof Number) || ((Number) obj4).byteValue() != 0) && (cls != Boolean.TYPE || !(obj4 instanceof Boolean) || ((Boolean) obj4).booleanValue()))) {
                                                            if (z14) {
                                                                i6 = serializeWriter.count + 1;
                                                                if (i6 > serializeWriter.buf.length) {
                                                                    if (serializeWriter.writer == null) {
                                                                        serializeWriter.expandCapacity(i6);
                                                                    } else {
                                                                        serializeWriter.flush();
                                                                        i6 = 1;
                                                                    }
                                                                }
                                                                serializeWriter.buf[serializeWriter.count] = ',';
                                                                serializeWriter.count = i6;
                                                                if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                                    jSONSerializer.println();
                                                                }
                                                            }
                                                            if (strProcess != str3) {
                                                                if (!z9) {
                                                                    serializeWriter.writeFieldName(strProcess, true);
                                                                }
                                                                jSONSerializer.write(obj4);
                                                            } else if (obj3 != obj4) {
                                                                if (!z9) {
                                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                                }
                                                                jSONSerializer.write(obj4);
                                                            } else {
                                                                if (!z9) {
                                                                    if (z16) {
                                                                        cArr = fieldSerializer.name_chars;
                                                                        length = cArr.length;
                                                                        i2 = serializeWriter.count + length;
                                                                        if (i2 <= serializeWriter.buf.length) {
                                                                            i3 = i2;
                                                                            i4 = length;
                                                                            i5 = 0;
                                                                        } else if (serializeWriter.writer == null) {
                                                                            serializeWriter.expandCapacity(i2);
                                                                            i3 = i2;
                                                                            i4 = length;
                                                                            i5 = 0;
                                                                        } else {
                                                                            i4 = length;
                                                                            i5 = 0;
                                                                            do {
                                                                                int length2 = serializeWriter.buf.length - serializeWriter.count;
                                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length2);
                                                                                serializeWriter.count = serializeWriter.buf.length;
                                                                                serializeWriter.flush();
                                                                                i4 -= length2;
                                                                                i5 += length2;
                                                                            } while (i4 > serializeWriter.buf.length);
                                                                            i3 = i4;
                                                                        }
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                        serializeWriter.count = i3;
                                                                    } else {
                                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                                    }
                                                                }
                                                                if (z3 || z5) {
                                                                    if (!z9) {
                                                                        if (cls == String.class) {
                                                                            int i19 = fieldSerializer.features | this.features;
                                                                            if (obj4 == null) {
                                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0 || (SerializerFeature.WriteNullStringAsEmpty.mask & i19) != 0) {
                                                                                    serializeWriter.writeString(str);
                                                                                } else {
                                                                                    serializeWriter.writeNull();
                                                                                }
                                                                            } else {
                                                                                str2 = (String) obj4;
                                                                                if (z15) {
                                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                                } else {
                                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                                }
                                                                            }
                                                                        } else if (!fieldInfo.isEnum) {
                                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                        } else if (obj4 != null) {
                                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                                string = ((Enum) obj4).toString();
                                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                                    z7 = true;
                                                                                } else {
                                                                                    z7 = false;
                                                                                }
                                                                                if (z7) {
                                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                                } else {
                                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                                }
                                                                            } else {
                                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                            }
                                                                        } else {
                                                                            serializeWriter.writeNull();
                                                                        }
                                                                    } else {
                                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                    }
                                                                    z14 = true;
                                                                } else if (cls == Integer.TYPE) {
                                                                    if (i == Integer.MIN_VALUE) {
                                                                        serializeWriter.write("-2147483648");
                                                                    } else {
                                                                        int i20 = 0;
                                                                        while ((i < 0 ? -i : i) > SerializeWriter.sizeTable[i20]) {
                                                                            i20++;
                                                                        }
                                                                        int i21 = i20 + 1;
                                                                        if (i < 0) {
                                                                            i21++;
                                                                        }
                                                                        int i22 = serializeWriter.count + i21;
                                                                        if (i22 <= serializeWriter.buf.length) {
                                                                            z8 = false;
                                                                        } else if (serializeWriter.writer == null) {
                                                                            serializeWriter.expandCapacity(i22);
                                                                            z8 = false;
                                                                        } else {
                                                                            char[] cArr2 = new char[i21];
                                                                            SerializeWriter.getChars(i, i21, cArr2);
                                                                            serializeWriter.write(cArr2, 0, cArr2.length);
                                                                            z8 = true;
                                                                        }
                                                                        if (!z8) {
                                                                            SerializeWriter.getChars(i, i22, serializeWriter.buf);
                                                                            serializeWriter.count = i22;
                                                                        }
                                                                    }
                                                                } else if (cls == Long.TYPE) {
                                                                    jSONSerializer.out.writeLong(j);
                                                                } else if (cls == Boolean.TYPE) {
                                                                    if (z4) {
                                                                        jSONSerializer.out.write(true_chars, 0, true_chars.length);
                                                                    } else {
                                                                        jSONSerializer.out.write(false_chars, 0, false_chars.length);
                                                                    }
                                                                }
                                                            }
                                                            z14 = true;
                                                        }
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    } else {
                                                        list3 = list6;
                                                        list5 = list5;
                                                    }
                                                }
                                                obj5 = objValueOf2;
                                                z5 = true;
                                                it3 = list4.iterator();
                                                while (true) {
                                                    if (it3.hasNext()) {
                                                        list2 = list4;
                                                        if (!it3.next().apply(obj6, str3, obj5)) {
                                                            objEmptyList = obj5;
                                                            z6 = false;
                                                            break;
                                                        }
                                                        list4 = list2;
                                                    } else {
                                                        list2 = list4;
                                                        objEmptyList = obj5;
                                                    }
                                                }
                                                if (z6) {
                                                    list3 = list6;
                                                    list5 = list5;
                                                } else {
                                                    if (list5 != null) {
                                                        if (z3) {
                                                            objValueOf = objEmptyList;
                                                        } else {
                                                            objValueOf = objEmptyList;
                                                        }
                                                        strProcess = str3;
                                                        while (it2.hasNext()) {
                                                            strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                        }
                                                        objEmptyList = objValueOf;
                                                    } else {
                                                        strProcess = str3;
                                                    }
                                                    if (list6 != null) {
                                                        if (z3) {
                                                            if (cls == Integer.TYPE) {
                                                                objEmptyList = Integer.valueOf(i);
                                                            } else if (cls == Long.TYPE) {
                                                                objEmptyList = Long.valueOf(j);
                                                            } else if (cls == Boolean.TYPE) {
                                                                objEmptyList = Boolean.valueOf(z4);
                                                            }
                                                            z5 = true;
                                                        }
                                                        it = list6.iterator();
                                                        objProcess = objEmptyList;
                                                        while (it.hasNext()) {
                                                            Iterator<ValueFilter> it7 = it;
                                                            objProcess = it.next().process(obj6, str3, objProcess);
                                                            it = it7;
                                                        }
                                                        obj3 = objEmptyList;
                                                        objEmptyList = objProcess;
                                                    } else {
                                                        obj3 = objEmptyList;
                                                    }
                                                    str = "";
                                                    if (z5) {
                                                        list3 = list6;
                                                        fieldInfo = fieldInfo2;
                                                        str = "";
                                                        obj4 = objEmptyList;
                                                        if (z5) {
                                                        }
                                                        if (z14) {
                                                            i6 = serializeWriter.count + 1;
                                                            if (i6 > serializeWriter.buf.length) {
                                                                if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i6);
                                                                } else {
                                                                    serializeWriter.flush();
                                                                    i6 = 1;
                                                                }
                                                            }
                                                            serializeWriter.buf[serializeWriter.count] = ',';
                                                            serializeWriter.count = i6;
                                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                                jSONSerializer.println();
                                                            }
                                                        }
                                                        if (strProcess != str3) {
                                                            if (!z9) {
                                                                serializeWriter.writeFieldName(strProcess, true);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else if (obj3 != obj4) {
                                                            if (!z9) {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else {
                                                            if (!z9) {
                                                                if (z16) {
                                                                    cArr = fieldSerializer.name_chars;
                                                                    length = cArr.length;
                                                                    i2 = serializeWriter.count + length;
                                                                    if (i2 <= serializeWriter.buf.length) {
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else if (serializeWriter.writer == null) {
                                                                        serializeWriter.expandCapacity(i2);
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else {
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                        do {
                                                                            int length3 = serializeWriter.buf.length - serializeWriter.count;
                                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length3);
                                                                            serializeWriter.count = serializeWriter.buf.length;
                                                                            serializeWriter.flush();
                                                                            i4 -= length3;
                                                                            i5 += length3;
                                                                        } while (i4 > serializeWriter.buf.length);
                                                                        i3 = i4;
                                                                    }
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                    serializeWriter.count = i3;
                                                                } else {
                                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                                }
                                                            }
                                                            if (z3) {
                                                                if (!z9) {
                                                                    if (cls == String.class) {
                                                                        int i110 = fieldSerializer.features | this.features;
                                                                        if (obj4 == null) {
                                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                                serializeWriter.writeString(str);
                                                                            } else {
                                                                                serializeWriter.writeString(str);
                                                                            }
                                                                        } else {
                                                                            str2 = (String) obj4;
                                                                            if (z15) {
                                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                            }
                                                                        }
                                                                    } else if (!fieldInfo.isEnum) {
                                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                    } else if (obj4 != null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                            string = ((Enum) obj4).toString();
                                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                                z7 = true;
                                                                            } else {
                                                                                z7 = false;
                                                                            }
                                                                            if (z7) {
                                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                            }
                                                                        } else {
                                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeNull();
                                                                    }
                                                                } else {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                }
                                                            } else if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i111 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                            z14 = true;
                                                            i8 = i9 + 1;
                                                            obj6 = obj;
                                                            fieldSerializerArr = fieldSerializerArr2;
                                                            z12 = z15;
                                                            z11 = z16;
                                                            z13 = z17;
                                                            list7 = list;
                                                            list5 = list5;
                                                            list4 = list2;
                                                            list6 = list3;
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    } else {
                                                        list3 = list6;
                                                        fieldInfo = fieldInfo2;
                                                        str = "";
                                                        obj4 = objEmptyList;
                                                        if (z5) {
                                                        }
                                                        if (z14) {
                                                            i6 = serializeWriter.count + 1;
                                                            if (i6 > serializeWriter.buf.length) {
                                                                if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i6);
                                                                } else {
                                                                    serializeWriter.flush();
                                                                    i6 = 1;
                                                                }
                                                            }
                                                            serializeWriter.buf[serializeWriter.count] = ',';
                                                            serializeWriter.count = i6;
                                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                                jSONSerializer.println();
                                                            }
                                                        }
                                                        if (strProcess != str3) {
                                                            if (!z9) {
                                                                serializeWriter.writeFieldName(strProcess, true);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else if (obj3 != obj4) {
                                                            if (!z9) {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else {
                                                            if (!z9) {
                                                                if (z16) {
                                                                    cArr = fieldSerializer.name_chars;
                                                                    length = cArr.length;
                                                                    i2 = serializeWriter.count + length;
                                                                    if (i2 <= serializeWriter.buf.length) {
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else if (serializeWriter.writer == null) {
                                                                        serializeWriter.expandCapacity(i2);
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else {
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                        do {
                                                                            int length4 = serializeWriter.buf.length - serializeWriter.count;
                                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length4);
                                                                            serializeWriter.count = serializeWriter.buf.length;
                                                                            serializeWriter.flush();
                                                                            i4 -= length4;
                                                                            i5 += length4;
                                                                        } while (i4 > serializeWriter.buf.length);
                                                                        i3 = i4;
                                                                    }
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                    serializeWriter.count = i3;
                                                                } else {
                                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                                }
                                                            }
                                                            if (z3) {
                                                                if (!z9) {
                                                                    if (cls == String.class) {
                                                                        int i112 = fieldSerializer.features | this.features;
                                                                        if (obj4 == null) {
                                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                                serializeWriter.writeString(str);
                                                                            } else {
                                                                                serializeWriter.writeString(str);
                                                                            }
                                                                        } else {
                                                                            str2 = (String) obj4;
                                                                            if (z15) {
                                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                            }
                                                                        }
                                                                    } else if (!fieldInfo.isEnum) {
                                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                    } else if (obj4 != null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                            string = ((Enum) obj4).toString();
                                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                                z7 = true;
                                                                            } else {
                                                                                z7 = false;
                                                                            }
                                                                            if (z7) {
                                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                            }
                                                                        } else {
                                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeNull();
                                                                    }
                                                                } else {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                }
                                                            } else if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i113 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                            z14 = true;
                                                            i8 = i9 + 1;
                                                            obj6 = obj;
                                                            fieldSerializerArr = fieldSerializerArr2;
                                                            z12 = z15;
                                                            z11 = z16;
                                                            z13 = z17;
                                                            list7 = list;
                                                            list5 = list5;
                                                            list4 = list2;
                                                            list6 = list3;
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                }
                                            } else {
                                                list = list7;
                                            }
                                            obj5 = objEmptyList;
                                            it3 = list4.iterator();
                                            while (true) {
                                                if (it3.hasNext()) {
                                                    list2 = list4;
                                                    if (!it3.next().apply(obj6, str3, obj5)) {
                                                        objEmptyList = obj5;
                                                        z6 = false;
                                                        break;
                                                    }
                                                    list4 = list2;
                                                } else {
                                                    list2 = list4;
                                                    objEmptyList = obj5;
                                                }
                                            }
                                            if (z6) {
                                                list3 = list6;
                                                list5 = list5;
                                            } else {
                                                if (list5 != null) {
                                                    if (z3) {
                                                        objValueOf = objEmptyList;
                                                    } else {
                                                        objValueOf = objEmptyList;
                                                    }
                                                    strProcess = str3;
                                                    while (it2.hasNext()) {
                                                        strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                    }
                                                    objEmptyList = objValueOf;
                                                } else {
                                                    strProcess = str3;
                                                }
                                                if (list6 != null) {
                                                    if (z3) {
                                                        if (cls == Integer.TYPE) {
                                                            objEmptyList = Integer.valueOf(i);
                                                        } else if (cls == Long.TYPE) {
                                                            objEmptyList = Long.valueOf(j);
                                                        } else if (cls == Boolean.TYPE) {
                                                            objEmptyList = Boolean.valueOf(z4);
                                                        }
                                                        z5 = true;
                                                    }
                                                    it = list6.iterator();
                                                    objProcess = objEmptyList;
                                                    while (it.hasNext()) {
                                                        Iterator<ValueFilter> it8 = it;
                                                        objProcess = it.next().process(obj6, str3, objProcess);
                                                        it = it8;
                                                    }
                                                    obj3 = objEmptyList;
                                                    objEmptyList = objProcess;
                                                } else {
                                                    obj3 = objEmptyList;
                                                }
                                                str = "";
                                                if (z5) {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length5 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length5);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length5;
                                                                        i5 += length5;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i114 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i115 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                } else {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length6 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length6);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length6;
                                                                        i5 += length6;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i116 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i117 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                            }
                                        } else {
                                            list = list7;
                                            list2 = list4;
                                        }
                                        z6 = true;
                                        if (z6) {
                                            list3 = list6;
                                            list5 = list5;
                                        } else {
                                            if (list5 != null) {
                                                if (z3) {
                                                    objValueOf = objEmptyList;
                                                } else {
                                                    objValueOf = objEmptyList;
                                                }
                                                strProcess = str3;
                                                while (it2.hasNext()) {
                                                    strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                }
                                                objEmptyList = objValueOf;
                                            } else {
                                                strProcess = str3;
                                            }
                                            if (list6 != null) {
                                                if (z3) {
                                                    if (cls == Integer.TYPE) {
                                                        objEmptyList = Integer.valueOf(i);
                                                    } else if (cls == Long.TYPE) {
                                                        objEmptyList = Long.valueOf(j);
                                                    } else if (cls == Boolean.TYPE) {
                                                        objEmptyList = Boolean.valueOf(z4);
                                                    }
                                                    z5 = true;
                                                }
                                                it = list6.iterator();
                                                objProcess = objEmptyList;
                                                while (it.hasNext()) {
                                                    Iterator<ValueFilter> it9 = it;
                                                    objProcess = it.next().process(obj6, str3, objProcess);
                                                    it = it9;
                                                }
                                                obj3 = objEmptyList;
                                                objEmptyList = objProcess;
                                            } else {
                                                obj3 = objEmptyList;
                                            }
                                            str = "";
                                            if (z5) {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length7 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length7);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length7;
                                                                    i5 += length7;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i118 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i119 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            } else {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length8 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length8);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length8;
                                                                    i5 += length8;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i1110 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i1111 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                        }
                                    }
                                    z4 = false;
                                    z5 = false;
                                    if (list4 != null) {
                                        if (z3) {
                                            list = list7;
                                            if (cls == Integer.TYPE) {
                                                objValueOf2 = Integer.valueOf(i);
                                            } else if (cls == Long.TYPE) {
                                                objValueOf2 = Long.valueOf(j);
                                            } else {
                                                if (cls == Boolean.TYPE) {
                                                    objValueOf2 = Boolean.valueOf(z4);
                                                }
                                                it3 = list4.iterator();
                                                while (true) {
                                                    if (it3.hasNext()) {
                                                        list2 = list4;
                                                        if (!it3.next().apply(obj6, str3, obj5)) {
                                                            objEmptyList = obj5;
                                                            z6 = false;
                                                            break;
                                                        }
                                                        list4 = list2;
                                                    } else {
                                                        list2 = list4;
                                                        objEmptyList = obj5;
                                                    }
                                                }
                                                if (z6) {
                                                    list3 = list6;
                                                    list5 = list5;
                                                } else {
                                                    if (list5 != null) {
                                                        if (z3) {
                                                            objValueOf = objEmptyList;
                                                        } else {
                                                            objValueOf = objEmptyList;
                                                        }
                                                        strProcess = str3;
                                                        while (it2.hasNext()) {
                                                            strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                        }
                                                        objEmptyList = objValueOf;
                                                    } else {
                                                        strProcess = str3;
                                                    }
                                                    if (list6 != null) {
                                                        if (z3) {
                                                            if (cls == Integer.TYPE) {
                                                                objEmptyList = Integer.valueOf(i);
                                                            } else if (cls == Long.TYPE) {
                                                                objEmptyList = Long.valueOf(j);
                                                            } else if (cls == Boolean.TYPE) {
                                                                objEmptyList = Boolean.valueOf(z4);
                                                            }
                                                            z5 = true;
                                                        }
                                                        it = list6.iterator();
                                                        objProcess = objEmptyList;
                                                        while (it.hasNext()) {
                                                            Iterator<ValueFilter> it10 = it;
                                                            objProcess = it.next().process(obj6, str3, objProcess);
                                                            it = it10;
                                                        }
                                                        obj3 = objEmptyList;
                                                        objEmptyList = objProcess;
                                                    } else {
                                                        obj3 = objEmptyList;
                                                    }
                                                    str = "";
                                                    if (z5) {
                                                        list3 = list6;
                                                        fieldInfo = fieldInfo2;
                                                        str = "";
                                                        obj4 = objEmptyList;
                                                        if (z5) {
                                                        }
                                                        if (z14) {
                                                            i6 = serializeWriter.count + 1;
                                                            if (i6 > serializeWriter.buf.length) {
                                                                if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i6);
                                                                } else {
                                                                    serializeWriter.flush();
                                                                    i6 = 1;
                                                                }
                                                            }
                                                            serializeWriter.buf[serializeWriter.count] = ',';
                                                            serializeWriter.count = i6;
                                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                                jSONSerializer.println();
                                                            }
                                                        }
                                                        if (strProcess != str3) {
                                                            if (!z9) {
                                                                serializeWriter.writeFieldName(strProcess, true);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else if (obj3 != obj4) {
                                                            if (!z9) {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else {
                                                            if (!z9) {
                                                                if (z16) {
                                                                    cArr = fieldSerializer.name_chars;
                                                                    length = cArr.length;
                                                                    i2 = serializeWriter.count + length;
                                                                    if (i2 <= serializeWriter.buf.length) {
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else if (serializeWriter.writer == null) {
                                                                        serializeWriter.expandCapacity(i2);
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else {
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                        do {
                                                                            int length9 = serializeWriter.buf.length - serializeWriter.count;
                                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length9);
                                                                            serializeWriter.count = serializeWriter.buf.length;
                                                                            serializeWriter.flush();
                                                                            i4 -= length9;
                                                                            i5 += length9;
                                                                        } while (i4 > serializeWriter.buf.length);
                                                                        i3 = i4;
                                                                    }
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                    serializeWriter.count = i3;
                                                                } else {
                                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                                }
                                                            }
                                                            if (z3) {
                                                                if (!z9) {
                                                                    if (cls == String.class) {
                                                                        int i1112 = fieldSerializer.features | this.features;
                                                                        if (obj4 == null) {
                                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                                serializeWriter.writeString(str);
                                                                            } else {
                                                                                serializeWriter.writeString(str);
                                                                            }
                                                                        } else {
                                                                            str2 = (String) obj4;
                                                                            if (z15) {
                                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                            }
                                                                        }
                                                                    } else if (!fieldInfo.isEnum) {
                                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                    } else if (obj4 != null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                            string = ((Enum) obj4).toString();
                                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                                z7 = true;
                                                                            } else {
                                                                                z7 = false;
                                                                            }
                                                                            if (z7) {
                                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                            }
                                                                        } else {
                                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeNull();
                                                                    }
                                                                } else {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                }
                                                            } else if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i1113 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                            z14 = true;
                                                            i8 = i9 + 1;
                                                            obj6 = obj;
                                                            fieldSerializerArr = fieldSerializerArr2;
                                                            z12 = z15;
                                                            z11 = z16;
                                                            z13 = z17;
                                                            list7 = list;
                                                            list5 = list5;
                                                            list4 = list2;
                                                            list6 = list3;
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    } else {
                                                        list3 = list6;
                                                        fieldInfo = fieldInfo2;
                                                        str = "";
                                                        obj4 = objEmptyList;
                                                        if (z5) {
                                                        }
                                                        if (z14) {
                                                            i6 = serializeWriter.count + 1;
                                                            if (i6 > serializeWriter.buf.length) {
                                                                if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i6);
                                                                } else {
                                                                    serializeWriter.flush();
                                                                    i6 = 1;
                                                                }
                                                            }
                                                            serializeWriter.buf[serializeWriter.count] = ',';
                                                            serializeWriter.count = i6;
                                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                                jSONSerializer.println();
                                                            }
                                                        }
                                                        if (strProcess != str3) {
                                                            if (!z9) {
                                                                serializeWriter.writeFieldName(strProcess, true);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else if (obj3 != obj4) {
                                                            if (!z9) {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                            jSONSerializer.write(obj4);
                                                        } else {
                                                            if (!z9) {
                                                                if (z16) {
                                                                    cArr = fieldSerializer.name_chars;
                                                                    length = cArr.length;
                                                                    i2 = serializeWriter.count + length;
                                                                    if (i2 <= serializeWriter.buf.length) {
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else if (serializeWriter.writer == null) {
                                                                        serializeWriter.expandCapacity(i2);
                                                                        i3 = i2;
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                    } else {
                                                                        i4 = length;
                                                                        i5 = 0;
                                                                        do {
                                                                            int length10 = serializeWriter.buf.length - serializeWriter.count;
                                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length10);
                                                                            serializeWriter.count = serializeWriter.buf.length;
                                                                            serializeWriter.flush();
                                                                            i4 -= length10;
                                                                            i5 += length10;
                                                                        } while (i4 > serializeWriter.buf.length);
                                                                        i3 = i4;
                                                                    }
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                    serializeWriter.count = i3;
                                                                } else {
                                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                                }
                                                            }
                                                            if (z3) {
                                                                if (!z9) {
                                                                    if (cls == String.class) {
                                                                        int i1114 = fieldSerializer.features | this.features;
                                                                        if (obj4 == null) {
                                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                                serializeWriter.writeString(str);
                                                                            } else {
                                                                                serializeWriter.writeString(str);
                                                                            }
                                                                        } else {
                                                                            str2 = (String) obj4;
                                                                            if (z15) {
                                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                            }
                                                                        }
                                                                    } else if (!fieldInfo.isEnum) {
                                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                    } else if (obj4 != null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                            string = ((Enum) obj4).toString();
                                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                                z7 = true;
                                                                            } else {
                                                                                z7 = false;
                                                                            }
                                                                            if (z7) {
                                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                                            } else {
                                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                            }
                                                                        } else {
                                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeNull();
                                                                    }
                                                                } else {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                }
                                                            } else if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i1115 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                            z14 = true;
                                                            i8 = i9 + 1;
                                                            obj6 = obj;
                                                            fieldSerializerArr = fieldSerializerArr2;
                                                            z12 = z15;
                                                            z11 = z16;
                                                            z13 = z17;
                                                            list7 = list;
                                                            list5 = list5;
                                                            list4 = list2;
                                                            list6 = list3;
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                }
                                            }
                                            obj5 = objValueOf2;
                                            z5 = true;
                                            it3 = list4.iterator();
                                            while (true) {
                                                if (it3.hasNext()) {
                                                    list2 = list4;
                                                    if (!it3.next().apply(obj6, str3, obj5)) {
                                                        objEmptyList = obj5;
                                                        z6 = false;
                                                        break;
                                                    }
                                                    list4 = list2;
                                                } else {
                                                    list2 = list4;
                                                    objEmptyList = obj5;
                                                }
                                            }
                                            if (z6) {
                                                list3 = list6;
                                                list5 = list5;
                                            } else {
                                                if (list5 != null) {
                                                    if (z3) {
                                                        objValueOf = objEmptyList;
                                                    } else {
                                                        objValueOf = objEmptyList;
                                                    }
                                                    strProcess = str3;
                                                    while (it2.hasNext()) {
                                                        strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                    }
                                                    objEmptyList = objValueOf;
                                                } else {
                                                    strProcess = str3;
                                                }
                                                if (list6 != null) {
                                                    if (z3) {
                                                        if (cls == Integer.TYPE) {
                                                            objEmptyList = Integer.valueOf(i);
                                                        } else if (cls == Long.TYPE) {
                                                            objEmptyList = Long.valueOf(j);
                                                        } else if (cls == Boolean.TYPE) {
                                                            objEmptyList = Boolean.valueOf(z4);
                                                        }
                                                        z5 = true;
                                                    }
                                                    it = list6.iterator();
                                                    objProcess = objEmptyList;
                                                    while (it.hasNext()) {
                                                        Iterator<ValueFilter> it11 = it;
                                                        objProcess = it.next().process(obj6, str3, objProcess);
                                                        it = it11;
                                                    }
                                                    obj3 = objEmptyList;
                                                    objEmptyList = objProcess;
                                                } else {
                                                    obj3 = objEmptyList;
                                                }
                                                str = "";
                                                if (z5) {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length11 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length11);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length11;
                                                                        i5 += length11;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i1116 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i1117 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                } else {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length12 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length12);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length12;
                                                                        i5 += length12;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i1118 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i1119 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                            }
                                        } else {
                                            list = list7;
                                        }
                                        obj5 = objEmptyList;
                                        it3 = list4.iterator();
                                        while (true) {
                                            if (it3.hasNext()) {
                                                list2 = list4;
                                                if (!it3.next().apply(obj6, str3, obj5)) {
                                                    objEmptyList = obj5;
                                                    z6 = false;
                                                    break;
                                                }
                                                list4 = list2;
                                            } else {
                                                list2 = list4;
                                                objEmptyList = obj5;
                                            }
                                        }
                                        if (z6) {
                                            list3 = list6;
                                            list5 = list5;
                                        } else {
                                            if (list5 != null) {
                                                if (z3) {
                                                    objValueOf = objEmptyList;
                                                } else {
                                                    objValueOf = objEmptyList;
                                                }
                                                strProcess = str3;
                                                while (it2.hasNext()) {
                                                    strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                }
                                                objEmptyList = objValueOf;
                                            } else {
                                                strProcess = str3;
                                            }
                                            if (list6 != null) {
                                                if (z3) {
                                                    if (cls == Integer.TYPE) {
                                                        objEmptyList = Integer.valueOf(i);
                                                    } else if (cls == Long.TYPE) {
                                                        objEmptyList = Long.valueOf(j);
                                                    } else if (cls == Boolean.TYPE) {
                                                        objEmptyList = Boolean.valueOf(z4);
                                                    }
                                                    z5 = true;
                                                }
                                                it = list6.iterator();
                                                objProcess = objEmptyList;
                                                while (it.hasNext()) {
                                                    Iterator<ValueFilter> it12 = it;
                                                    objProcess = it.next().process(obj6, str3, objProcess);
                                                    it = it12;
                                                }
                                                obj3 = objEmptyList;
                                                objEmptyList = objProcess;
                                            } else {
                                                obj3 = objEmptyList;
                                            }
                                            str = "";
                                            if (z5) {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length13 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length13);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length13;
                                                                    i5 += length13;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i11110 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i11111 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            } else {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length14 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length14);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length14;
                                                                    i5 += length14;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i11112 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i11113 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                        }
                                    } else {
                                        list = list7;
                                        list2 = list4;
                                    }
                                    z6 = true;
                                    if (z6) {
                                        list3 = list6;
                                        list5 = list5;
                                    } else {
                                        if (list5 != null) {
                                            if (z3) {
                                                objValueOf = objEmptyList;
                                            } else {
                                                objValueOf = objEmptyList;
                                            }
                                            strProcess = str3;
                                            while (it2.hasNext()) {
                                                strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                            }
                                            objEmptyList = objValueOf;
                                        } else {
                                            strProcess = str3;
                                        }
                                        if (list6 != null) {
                                            if (z3) {
                                                if (cls == Integer.TYPE) {
                                                    objEmptyList = Integer.valueOf(i);
                                                } else if (cls == Long.TYPE) {
                                                    objEmptyList = Long.valueOf(j);
                                                } else if (cls == Boolean.TYPE) {
                                                    objEmptyList = Boolean.valueOf(z4);
                                                }
                                                z5 = true;
                                            }
                                            it = list6.iterator();
                                            objProcess = objEmptyList;
                                            while (it.hasNext()) {
                                                Iterator<ValueFilter> it13 = it;
                                                objProcess = it.next().process(obj6, str3, objProcess);
                                                it = it13;
                                            }
                                            obj3 = objEmptyList;
                                            objEmptyList = objProcess;
                                        } else {
                                            obj3 = objEmptyList;
                                        }
                                        str = "";
                                        if (z5) {
                                            list3 = list6;
                                            fieldInfo = fieldInfo2;
                                            str = "";
                                            obj4 = objEmptyList;
                                            if (z5) {
                                            }
                                            if (z14) {
                                                i6 = serializeWriter.count + 1;
                                                if (i6 > serializeWriter.buf.length) {
                                                    if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i6);
                                                    } else {
                                                        serializeWriter.flush();
                                                        i6 = 1;
                                                    }
                                                }
                                                serializeWriter.buf[serializeWriter.count] = ',';
                                                serializeWriter.count = i6;
                                                if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                    jSONSerializer.println();
                                                }
                                            }
                                            if (strProcess != str3) {
                                                if (!z9) {
                                                    serializeWriter.writeFieldName(strProcess, true);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else if (obj3 != obj4) {
                                                if (!z9) {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else {
                                                if (!z9) {
                                                    if (z16) {
                                                        cArr = fieldSerializer.name_chars;
                                                        length = cArr.length;
                                                        i2 = serializeWriter.count + length;
                                                        if (i2 <= serializeWriter.buf.length) {
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i2);
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else {
                                                            i4 = length;
                                                            i5 = 0;
                                                            do {
                                                                int length15 = serializeWriter.buf.length - serializeWriter.count;
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length15);
                                                                serializeWriter.count = serializeWriter.buf.length;
                                                                serializeWriter.flush();
                                                                i4 -= length15;
                                                                i5 += length15;
                                                            } while (i4 > serializeWriter.buf.length);
                                                            i3 = i4;
                                                        }
                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                        serializeWriter.count = i3;
                                                    } else {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                }
                                                if (z3) {
                                                    if (!z9) {
                                                        if (cls == String.class) {
                                                            int i11114 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                } else if (!z9) {
                                                    if (cls == String.class) {
                                                        int i11115 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        } else {
                                            list3 = list6;
                                            fieldInfo = fieldInfo2;
                                            str = "";
                                            obj4 = objEmptyList;
                                            if (z5) {
                                            }
                                            if (z14) {
                                                i6 = serializeWriter.count + 1;
                                                if (i6 > serializeWriter.buf.length) {
                                                    if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i6);
                                                    } else {
                                                        serializeWriter.flush();
                                                        i6 = 1;
                                                    }
                                                }
                                                serializeWriter.buf[serializeWriter.count] = ',';
                                                serializeWriter.count = i6;
                                                if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                    jSONSerializer.println();
                                                }
                                            }
                                            if (strProcess != str3) {
                                                if (!z9) {
                                                    serializeWriter.writeFieldName(strProcess, true);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else if (obj3 != obj4) {
                                                if (!z9) {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else {
                                                if (!z9) {
                                                    if (z16) {
                                                        cArr = fieldSerializer.name_chars;
                                                        length = cArr.length;
                                                        i2 = serializeWriter.count + length;
                                                        if (i2 <= serializeWriter.buf.length) {
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i2);
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else {
                                                            i4 = length;
                                                            i5 = 0;
                                                            do {
                                                                int length16 = serializeWriter.buf.length - serializeWriter.count;
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length16);
                                                                serializeWriter.count = serializeWriter.buf.length;
                                                                serializeWriter.flush();
                                                                i4 -= length16;
                                                                i5 += length16;
                                                            } while (i4 > serializeWriter.buf.length);
                                                            i3 = i4;
                                                        }
                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                        serializeWriter.count = i3;
                                                    } else {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                }
                                                if (z3) {
                                                    if (!z9) {
                                                        if (cls == String.class) {
                                                            int i11116 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                } else if (!z9) {
                                                    if (cls == String.class) {
                                                        int i11117 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        }
                                    }
                                } else {
                                    propertyValue = fieldSerializer.getPropertyValue(obj6);
                                }
                                objEmptyList = propertyValue;
                                z3 = false;
                                i = 0;
                                z4 = false;
                                z5 = true;
                                if (list4 != null) {
                                    if (z3) {
                                        list = list7;
                                        if (cls == Integer.TYPE) {
                                            objValueOf2 = Integer.valueOf(i);
                                        } else if (cls == Long.TYPE) {
                                            objValueOf2 = Long.valueOf(j);
                                        } else {
                                            if (cls == Boolean.TYPE) {
                                                objValueOf2 = Boolean.valueOf(z4);
                                            }
                                            it3 = list4.iterator();
                                            while (true) {
                                                if (it3.hasNext()) {
                                                    list2 = list4;
                                                    if (!it3.next().apply(obj6, str3, obj5)) {
                                                        objEmptyList = obj5;
                                                        z6 = false;
                                                        break;
                                                    }
                                                    list4 = list2;
                                                } else {
                                                    list2 = list4;
                                                    objEmptyList = obj5;
                                                }
                                            }
                                            if (z6) {
                                                list3 = list6;
                                                list5 = list5;
                                            } else {
                                                if (list5 != null) {
                                                    if (z3) {
                                                        objValueOf = objEmptyList;
                                                    } else {
                                                        objValueOf = objEmptyList;
                                                    }
                                                    strProcess = str3;
                                                    while (it2.hasNext()) {
                                                        strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                    }
                                                    objEmptyList = objValueOf;
                                                } else {
                                                    strProcess = str3;
                                                }
                                                if (list6 != null) {
                                                    if (z3) {
                                                        if (cls == Integer.TYPE) {
                                                            objEmptyList = Integer.valueOf(i);
                                                        } else if (cls == Long.TYPE) {
                                                            objEmptyList = Long.valueOf(j);
                                                        } else if (cls == Boolean.TYPE) {
                                                            objEmptyList = Boolean.valueOf(z4);
                                                        }
                                                        z5 = true;
                                                    }
                                                    it = list6.iterator();
                                                    objProcess = objEmptyList;
                                                    while (it.hasNext()) {
                                                        Iterator<ValueFilter> it14 = it;
                                                        objProcess = it.next().process(obj6, str3, objProcess);
                                                        it = it14;
                                                    }
                                                    obj3 = objEmptyList;
                                                    objEmptyList = objProcess;
                                                } else {
                                                    obj3 = objEmptyList;
                                                }
                                                str = "";
                                                if (z5) {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length17 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length17);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length17;
                                                                        i5 += length17;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i11118 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i11119 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                } else {
                                                    list3 = list6;
                                                    fieldInfo = fieldInfo2;
                                                    str = "";
                                                    obj4 = objEmptyList;
                                                    if (z5) {
                                                    }
                                                    if (z14) {
                                                        i6 = serializeWriter.count + 1;
                                                        if (i6 > serializeWriter.buf.length) {
                                                            if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i6);
                                                            } else {
                                                                serializeWriter.flush();
                                                                i6 = 1;
                                                            }
                                                        }
                                                        serializeWriter.buf[serializeWriter.count] = ',';
                                                        serializeWriter.count = i6;
                                                        if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                            jSONSerializer.println();
                                                        }
                                                    }
                                                    if (strProcess != str3) {
                                                        if (!z9) {
                                                            serializeWriter.writeFieldName(strProcess, true);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else if (obj3 != obj4) {
                                                        if (!z9) {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                        jSONSerializer.write(obj4);
                                                    } else {
                                                        if (!z9) {
                                                            if (z16) {
                                                                cArr = fieldSerializer.name_chars;
                                                                length = cArr.length;
                                                                i2 = serializeWriter.count + length;
                                                                if (i2 <= serializeWriter.buf.length) {
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else if (serializeWriter.writer == null) {
                                                                    serializeWriter.expandCapacity(i2);
                                                                    i3 = i2;
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                } else {
                                                                    i4 = length;
                                                                    i5 = 0;
                                                                    do {
                                                                        int length18 = serializeWriter.buf.length - serializeWriter.count;
                                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length18);
                                                                        serializeWriter.count = serializeWriter.buf.length;
                                                                        serializeWriter.flush();
                                                                        i4 -= length18;
                                                                        i5 += length18;
                                                                    } while (i4 > serializeWriter.buf.length);
                                                                    i3 = i4;
                                                                }
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                                serializeWriter.count = i3;
                                                            } else {
                                                                fieldSerializer.writePrefix(jSONSerializer);
                                                            }
                                                        }
                                                        if (z3) {
                                                            if (!z9) {
                                                                if (cls == String.class) {
                                                                    int i111110 = fieldSerializer.features | this.features;
                                                                    if (obj4 == null) {
                                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                            serializeWriter.writeString(str);
                                                                        } else {
                                                                            serializeWriter.writeString(str);
                                                                        }
                                                                    } else {
                                                                        str2 = (String) obj4;
                                                                        if (z15) {
                                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                        }
                                                                    }
                                                                } else if (!fieldInfo.isEnum) {
                                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                                } else if (obj4 != null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                        string = ((Enum) obj4).toString();
                                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                            z7 = true;
                                                                        } else {
                                                                            z7 = false;
                                                                        }
                                                                        if (z7) {
                                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                                        } else {
                                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                        }
                                                                    } else {
                                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeNull();
                                                                }
                                                            } else {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            }
                                                        } else if (!z9) {
                                                            if (cls == String.class) {
                                                                int i111111 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                        z14 = true;
                                                        i8 = i9 + 1;
                                                        obj6 = obj;
                                                        fieldSerializerArr = fieldSerializerArr2;
                                                        z12 = z15;
                                                        z11 = z16;
                                                        z13 = z17;
                                                        list7 = list;
                                                        list5 = list5;
                                                        list4 = list2;
                                                        list6 = list3;
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                            }
                                        }
                                        obj5 = objValueOf2;
                                        z5 = true;
                                        it3 = list4.iterator();
                                        while (true) {
                                            if (it3.hasNext()) {
                                                list2 = list4;
                                                if (!it3.next().apply(obj6, str3, obj5)) {
                                                    objEmptyList = obj5;
                                                    z6 = false;
                                                    break;
                                                }
                                                list4 = list2;
                                            } else {
                                                list2 = list4;
                                                objEmptyList = obj5;
                                            }
                                        }
                                        if (z6) {
                                            list3 = list6;
                                            list5 = list5;
                                        } else {
                                            if (list5 != null) {
                                                if (z3) {
                                                    objValueOf = objEmptyList;
                                                } else {
                                                    objValueOf = objEmptyList;
                                                }
                                                strProcess = str3;
                                                while (it2.hasNext()) {
                                                    strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                                }
                                                objEmptyList = objValueOf;
                                            } else {
                                                strProcess = str3;
                                            }
                                            if (list6 != null) {
                                                if (z3) {
                                                    if (cls == Integer.TYPE) {
                                                        objEmptyList = Integer.valueOf(i);
                                                    } else if (cls == Long.TYPE) {
                                                        objEmptyList = Long.valueOf(j);
                                                    } else if (cls == Boolean.TYPE) {
                                                        objEmptyList = Boolean.valueOf(z4);
                                                    }
                                                    z5 = true;
                                                }
                                                it = list6.iterator();
                                                objProcess = objEmptyList;
                                                while (it.hasNext()) {
                                                    Iterator<ValueFilter> it15 = it;
                                                    objProcess = it.next().process(obj6, str3, objProcess);
                                                    it = it15;
                                                }
                                                obj3 = objEmptyList;
                                                objEmptyList = objProcess;
                                            } else {
                                                obj3 = objEmptyList;
                                            }
                                            str = "";
                                            if (z5) {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length19 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length19);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length19;
                                                                    i5 += length19;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i111112 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i111113 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            } else {
                                                list3 = list6;
                                                fieldInfo = fieldInfo2;
                                                str = "";
                                                obj4 = objEmptyList;
                                                if (z5) {
                                                }
                                                if (z14) {
                                                    i6 = serializeWriter.count + 1;
                                                    if (i6 > serializeWriter.buf.length) {
                                                        if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i6);
                                                        } else {
                                                            serializeWriter.flush();
                                                            i6 = 1;
                                                        }
                                                    }
                                                    serializeWriter.buf[serializeWriter.count] = ',';
                                                    serializeWriter.count = i6;
                                                    if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                        jSONSerializer.println();
                                                    }
                                                }
                                                if (strProcess != str3) {
                                                    if (!z9) {
                                                        serializeWriter.writeFieldName(strProcess, true);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else if (obj3 != obj4) {
                                                    if (!z9) {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                    jSONSerializer.write(obj4);
                                                } else {
                                                    if (!z9) {
                                                        if (z16) {
                                                            cArr = fieldSerializer.name_chars;
                                                            length = cArr.length;
                                                            i2 = serializeWriter.count + length;
                                                            if (i2 <= serializeWriter.buf.length) {
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else if (serializeWriter.writer == null) {
                                                                serializeWriter.expandCapacity(i2);
                                                                i3 = i2;
                                                                i4 = length;
                                                                i5 = 0;
                                                            } else {
                                                                i4 = length;
                                                                i5 = 0;
                                                                do {
                                                                    int length110 = serializeWriter.buf.length - serializeWriter.count;
                                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length110);
                                                                    serializeWriter.count = serializeWriter.buf.length;
                                                                    serializeWriter.flush();
                                                                    i4 -= length110;
                                                                    i5 += length110;
                                                                } while (i4 > serializeWriter.buf.length);
                                                                i3 = i4;
                                                            }
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                            serializeWriter.count = i3;
                                                        } else {
                                                            fieldSerializer.writePrefix(jSONSerializer);
                                                        }
                                                    }
                                                    if (z3) {
                                                        if (!z9) {
                                                            if (cls == String.class) {
                                                                int i111114 = fieldSerializer.features | this.features;
                                                                if (obj4 == null) {
                                                                    if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                        serializeWriter.writeString(str);
                                                                    } else {
                                                                        serializeWriter.writeString(str);
                                                                    }
                                                                } else {
                                                                    str2 = (String) obj4;
                                                                    if (z15) {
                                                                        serializeWriter.writeStringWithSingleQuote(str2);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                    }
                                                                }
                                                            } else if (!fieldInfo.isEnum) {
                                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                                            } else if (obj4 != null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                    string = ((Enum) obj4).toString();
                                                                    if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                        z7 = true;
                                                                    } else {
                                                                        z7 = false;
                                                                    }
                                                                    if (z7) {
                                                                        serializeWriter.writeStringWithSingleQuote(string);
                                                                    } else {
                                                                        serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                    }
                                                                } else {
                                                                    serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                                }
                                                            } else {
                                                                serializeWriter.writeNull();
                                                            }
                                                        } else {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        }
                                                    } else if (!z9) {
                                                        if (cls == String.class) {
                                                            int i111115 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                    z14 = true;
                                                    i8 = i9 + 1;
                                                    obj6 = obj;
                                                    fieldSerializerArr = fieldSerializerArr2;
                                                    z12 = z15;
                                                    z11 = z16;
                                                    z13 = z17;
                                                    list7 = list;
                                                    list5 = list5;
                                                    list4 = list2;
                                                    list6 = list3;
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                        }
                                    } else {
                                        list = list7;
                                    }
                                    obj5 = objEmptyList;
                                    it3 = list4.iterator();
                                    while (true) {
                                        if (it3.hasNext()) {
                                            list2 = list4;
                                            if (!it3.next().apply(obj6, str3, obj5)) {
                                                objEmptyList = obj5;
                                                z6 = false;
                                                break;
                                            }
                                            list4 = list2;
                                        } else {
                                            list2 = list4;
                                            objEmptyList = obj5;
                                        }
                                    }
                                    if (z6) {
                                        list3 = list6;
                                        list5 = list5;
                                    } else {
                                        if (list5 != null) {
                                            if (z3) {
                                                objValueOf = objEmptyList;
                                            } else {
                                                objValueOf = objEmptyList;
                                            }
                                            strProcess = str3;
                                            while (it2.hasNext()) {
                                                strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                            }
                                            objEmptyList = objValueOf;
                                        } else {
                                            strProcess = str3;
                                        }
                                        if (list6 != null) {
                                            if (z3) {
                                                if (cls == Integer.TYPE) {
                                                    objEmptyList = Integer.valueOf(i);
                                                } else if (cls == Long.TYPE) {
                                                    objEmptyList = Long.valueOf(j);
                                                } else if (cls == Boolean.TYPE) {
                                                    objEmptyList = Boolean.valueOf(z4);
                                                }
                                                z5 = true;
                                            }
                                            it = list6.iterator();
                                            objProcess = objEmptyList;
                                            while (it.hasNext()) {
                                                Iterator<ValueFilter> it16 = it;
                                                objProcess = it.next().process(obj6, str3, objProcess);
                                                it = it16;
                                            }
                                            obj3 = objEmptyList;
                                            objEmptyList = objProcess;
                                        } else {
                                            obj3 = objEmptyList;
                                        }
                                        str = "";
                                        if (z5) {
                                            list3 = list6;
                                            fieldInfo = fieldInfo2;
                                            str = "";
                                            obj4 = objEmptyList;
                                            if (z5) {
                                            }
                                            if (z14) {
                                                i6 = serializeWriter.count + 1;
                                                if (i6 > serializeWriter.buf.length) {
                                                    if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i6);
                                                    } else {
                                                        serializeWriter.flush();
                                                        i6 = 1;
                                                    }
                                                }
                                                serializeWriter.buf[serializeWriter.count] = ',';
                                                serializeWriter.count = i6;
                                                if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                    jSONSerializer.println();
                                                }
                                            }
                                            if (strProcess != str3) {
                                                if (!z9) {
                                                    serializeWriter.writeFieldName(strProcess, true);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else if (obj3 != obj4) {
                                                if (!z9) {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else {
                                                if (!z9) {
                                                    if (z16) {
                                                        cArr = fieldSerializer.name_chars;
                                                        length = cArr.length;
                                                        i2 = serializeWriter.count + length;
                                                        if (i2 <= serializeWriter.buf.length) {
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i2);
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else {
                                                            i4 = length;
                                                            i5 = 0;
                                                            do {
                                                                int length111 = serializeWriter.buf.length - serializeWriter.count;
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length111);
                                                                serializeWriter.count = serializeWriter.buf.length;
                                                                serializeWriter.flush();
                                                                i4 -= length111;
                                                                i5 += length111;
                                                            } while (i4 > serializeWriter.buf.length);
                                                            i3 = i4;
                                                        }
                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                        serializeWriter.count = i3;
                                                    } else {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                }
                                                if (z3) {
                                                    if (!z9) {
                                                        if (cls == String.class) {
                                                            int i111116 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                } else if (!z9) {
                                                    if (cls == String.class) {
                                                        int i111117 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        } else {
                                            list3 = list6;
                                            fieldInfo = fieldInfo2;
                                            str = "";
                                            obj4 = objEmptyList;
                                            if (z5) {
                                            }
                                            if (z14) {
                                                i6 = serializeWriter.count + 1;
                                                if (i6 > serializeWriter.buf.length) {
                                                    if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i6);
                                                    } else {
                                                        serializeWriter.flush();
                                                        i6 = 1;
                                                    }
                                                }
                                                serializeWriter.buf[serializeWriter.count] = ',';
                                                serializeWriter.count = i6;
                                                if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                    jSONSerializer.println();
                                                }
                                            }
                                            if (strProcess != str3) {
                                                if (!z9) {
                                                    serializeWriter.writeFieldName(strProcess, true);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else if (obj3 != obj4) {
                                                if (!z9) {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                                jSONSerializer.write(obj4);
                                            } else {
                                                if (!z9) {
                                                    if (z16) {
                                                        cArr = fieldSerializer.name_chars;
                                                        length = cArr.length;
                                                        i2 = serializeWriter.count + length;
                                                        if (i2 <= serializeWriter.buf.length) {
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else if (serializeWriter.writer == null) {
                                                            serializeWriter.expandCapacity(i2);
                                                            i3 = i2;
                                                            i4 = length;
                                                            i5 = 0;
                                                        } else {
                                                            i4 = length;
                                                            i5 = 0;
                                                            do {
                                                                int length112 = serializeWriter.buf.length - serializeWriter.count;
                                                                System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length112);
                                                                serializeWriter.count = serializeWriter.buf.length;
                                                                serializeWriter.flush();
                                                                i4 -= length112;
                                                                i5 += length112;
                                                            } while (i4 > serializeWriter.buf.length);
                                                            i3 = i4;
                                                        }
                                                        System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                        serializeWriter.count = i3;
                                                    } else {
                                                        fieldSerializer.writePrefix(jSONSerializer);
                                                    }
                                                }
                                                if (z3) {
                                                    if (!z9) {
                                                        if (cls == String.class) {
                                                            int i111118 = fieldSerializer.features | this.features;
                                                            if (obj4 == null) {
                                                                if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                    serializeWriter.writeString(str);
                                                                } else {
                                                                    serializeWriter.writeString(str);
                                                                }
                                                            } else {
                                                                str2 = (String) obj4;
                                                                if (z15) {
                                                                    serializeWriter.writeStringWithSingleQuote(str2);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                                }
                                                            }
                                                        } else if (!fieldInfo.isEnum) {
                                                            fieldSerializer.writeValue(jSONSerializer, obj4);
                                                        } else if (obj4 != null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                                string = ((Enum) obj4).toString();
                                                                if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                    z7 = true;
                                                                } else {
                                                                    z7 = false;
                                                                }
                                                                if (z7) {
                                                                    serializeWriter.writeStringWithSingleQuote(string);
                                                                } else {
                                                                    serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                                }
                                                            } else {
                                                                serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                            }
                                                        } else {
                                                            serializeWriter.writeNull();
                                                        }
                                                    } else {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    }
                                                } else if (!z9) {
                                                    if (cls == String.class) {
                                                        int i111119 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                                z14 = true;
                                                i8 = i9 + 1;
                                                obj6 = obj;
                                                fieldSerializerArr = fieldSerializerArr2;
                                                z12 = z15;
                                                z11 = z16;
                                                z13 = z17;
                                                list7 = list;
                                                list5 = list5;
                                                list4 = list2;
                                                list6 = list3;
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        }
                                    }
                                } else {
                                    list = list7;
                                    list2 = list4;
                                }
                                z6 = true;
                                if (z6) {
                                    list3 = list6;
                                    list5 = list5;
                                } else {
                                    if (list5 != null) {
                                        if (z3) {
                                            objValueOf = objEmptyList;
                                        } else {
                                            objValueOf = objEmptyList;
                                        }
                                        strProcess = str3;
                                        while (it2.hasNext()) {
                                            strProcess = it2.next().process(obj6, strProcess, objValueOf);
                                        }
                                        objEmptyList = objValueOf;
                                    } else {
                                        strProcess = str3;
                                    }
                                    if (list6 != null) {
                                        if (z3) {
                                            if (cls == Integer.TYPE) {
                                                objEmptyList = Integer.valueOf(i);
                                            } else if (cls == Long.TYPE) {
                                                objEmptyList = Long.valueOf(j);
                                            } else if (cls == Boolean.TYPE) {
                                                objEmptyList = Boolean.valueOf(z4);
                                            }
                                            z5 = true;
                                        }
                                        it = list6.iterator();
                                        objProcess = objEmptyList;
                                        while (it.hasNext()) {
                                            Iterator<ValueFilter> it17 = it;
                                            objProcess = it.next().process(obj6, str3, objProcess);
                                            it = it17;
                                        }
                                        obj3 = objEmptyList;
                                        objEmptyList = objProcess;
                                    } else {
                                        obj3 = objEmptyList;
                                    }
                                    str = "";
                                    if (z5) {
                                        list3 = list6;
                                        fieldInfo = fieldInfo2;
                                        str = "";
                                        obj4 = objEmptyList;
                                        if (z5) {
                                        }
                                        if (z14) {
                                            i6 = serializeWriter.count + 1;
                                            if (i6 > serializeWriter.buf.length) {
                                                if (serializeWriter.writer == null) {
                                                    serializeWriter.expandCapacity(i6);
                                                } else {
                                                    serializeWriter.flush();
                                                    i6 = 1;
                                                }
                                            }
                                            serializeWriter.buf[serializeWriter.count] = ',';
                                            serializeWriter.count = i6;
                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                jSONSerializer.println();
                                            }
                                        }
                                        if (strProcess != str3) {
                                            if (!z9) {
                                                serializeWriter.writeFieldName(strProcess, true);
                                            }
                                            jSONSerializer.write(obj4);
                                        } else if (obj3 != obj4) {
                                            if (!z9) {
                                                fieldSerializer.writePrefix(jSONSerializer);
                                            }
                                            jSONSerializer.write(obj4);
                                        } else {
                                            if (!z9) {
                                                if (z16) {
                                                    cArr = fieldSerializer.name_chars;
                                                    length = cArr.length;
                                                    i2 = serializeWriter.count + length;
                                                    if (i2 <= serializeWriter.buf.length) {
                                                        i3 = i2;
                                                        i4 = length;
                                                        i5 = 0;
                                                    } else if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i2);
                                                        i3 = i2;
                                                        i4 = length;
                                                        i5 = 0;
                                                    } else {
                                                        i4 = length;
                                                        i5 = 0;
                                                        do {
                                                            int length113 = serializeWriter.buf.length - serializeWriter.count;
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length113);
                                                            serializeWriter.count = serializeWriter.buf.length;
                                                            serializeWriter.flush();
                                                            i4 -= length113;
                                                            i5 += length113;
                                                        } while (i4 > serializeWriter.buf.length);
                                                        i3 = i4;
                                                    }
                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                    serializeWriter.count = i3;
                                                } else {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                            }
                                            if (z3) {
                                                if (!z9) {
                                                    if (cls == String.class) {
                                                        int i1111110 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                            } else if (!z9) {
                                                if (cls == String.class) {
                                                    int i1111111 = fieldSerializer.features | this.features;
                                                    if (obj4 == null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                            serializeWriter.writeString(str);
                                                        } else {
                                                            serializeWriter.writeString(str);
                                                        }
                                                    } else {
                                                        str2 = (String) obj4;
                                                        if (z15) {
                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                        } else {
                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                        }
                                                    }
                                                } else if (!fieldInfo.isEnum) {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                } else if (obj4 != null) {
                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                        string = ((Enum) obj4).toString();
                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                            z7 = true;
                                                        } else {
                                                            z7 = false;
                                                        }
                                                        if (z7) {
                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                        } else {
                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                        }
                                                    } else {
                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                    }
                                                } else {
                                                    serializeWriter.writeNull();
                                                }
                                            } else {
                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        }
                                        z14 = true;
                                        i8 = i9 + 1;
                                        obj6 = obj;
                                        fieldSerializerArr = fieldSerializerArr2;
                                        z12 = z15;
                                        z11 = z16;
                                        z13 = z17;
                                        list7 = list;
                                        list5 = list5;
                                        list4 = list2;
                                        list6 = list3;
                                    } else {
                                        list3 = list6;
                                        fieldInfo = fieldInfo2;
                                        str = "";
                                        obj4 = objEmptyList;
                                        if (z5) {
                                        }
                                        if (z14) {
                                            i6 = serializeWriter.count + 1;
                                            if (i6 > serializeWriter.buf.length) {
                                                if (serializeWriter.writer == null) {
                                                    serializeWriter.expandCapacity(i6);
                                                } else {
                                                    serializeWriter.flush();
                                                    i6 = 1;
                                                }
                                            }
                                            serializeWriter.buf[serializeWriter.count] = ',';
                                            serializeWriter.count = i6;
                                            if ((serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                                                jSONSerializer.println();
                                            }
                                        }
                                        if (strProcess != str3) {
                                            if (!z9) {
                                                serializeWriter.writeFieldName(strProcess, true);
                                            }
                                            jSONSerializer.write(obj4);
                                        } else if (obj3 != obj4) {
                                            if (!z9) {
                                                fieldSerializer.writePrefix(jSONSerializer);
                                            }
                                            jSONSerializer.write(obj4);
                                        } else {
                                            if (!z9) {
                                                if (z16) {
                                                    cArr = fieldSerializer.name_chars;
                                                    length = cArr.length;
                                                    i2 = serializeWriter.count + length;
                                                    if (i2 <= serializeWriter.buf.length) {
                                                        i3 = i2;
                                                        i4 = length;
                                                        i5 = 0;
                                                    } else if (serializeWriter.writer == null) {
                                                        serializeWriter.expandCapacity(i2);
                                                        i3 = i2;
                                                        i4 = length;
                                                        i5 = 0;
                                                    } else {
                                                        i4 = length;
                                                        i5 = 0;
                                                        do {
                                                            int length114 = serializeWriter.buf.length - serializeWriter.count;
                                                            System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, length114);
                                                            serializeWriter.count = serializeWriter.buf.length;
                                                            serializeWriter.flush();
                                                            i4 -= length114;
                                                            i5 += length114;
                                                        } while (i4 > serializeWriter.buf.length);
                                                        i3 = i4;
                                                    }
                                                    System.arraycopy(cArr, i5, serializeWriter.buf, serializeWriter.count, i4);
                                                    serializeWriter.count = i3;
                                                } else {
                                                    fieldSerializer.writePrefix(jSONSerializer);
                                                }
                                            }
                                            if (z3) {
                                                if (!z9) {
                                                    if (cls == String.class) {
                                                        int i1111112 = fieldSerializer.features | this.features;
                                                        if (obj4 == null) {
                                                            if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                                serializeWriter.writeString(str);
                                                            } else {
                                                                serializeWriter.writeString(str);
                                                            }
                                                        } else {
                                                            str2 = (String) obj4;
                                                            if (z15) {
                                                                serializeWriter.writeStringWithSingleQuote(str2);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                            }
                                                        }
                                                    } else if (!fieldInfo.isEnum) {
                                                        fieldSerializer.writeValue(jSONSerializer, obj4);
                                                    } else if (obj4 != null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                            string = ((Enum) obj4).toString();
                                                            if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                                z7 = true;
                                                            } else {
                                                                z7 = false;
                                                            }
                                                            if (z7) {
                                                                serializeWriter.writeStringWithSingleQuote(string);
                                                            } else {
                                                                serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                            }
                                                        } else {
                                                            serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                        }
                                                    } else {
                                                        serializeWriter.writeNull();
                                                    }
                                                } else {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                }
                                            } else if (!z9) {
                                                if (cls == String.class) {
                                                    int i1111113 = fieldSerializer.features | this.features;
                                                    if (obj4 == null) {
                                                        if ((serializeWriter.features & SerializerFeature.WriteNullStringAsEmpty.mask) == 0) {
                                                            serializeWriter.writeString(str);
                                                        } else {
                                                            serializeWriter.writeString(str);
                                                        }
                                                    } else {
                                                        str2 = (String) obj4;
                                                        if (z15) {
                                                            serializeWriter.writeStringWithSingleQuote(str2);
                                                        } else {
                                                            serializeWriter.writeStringWithDoubleQuote(str2, (char) 0, true);
                                                        }
                                                    }
                                                } else if (!fieldInfo.isEnum) {
                                                    fieldSerializer.writeValue(jSONSerializer, obj4);
                                                } else if (obj4 != null) {
                                                    if ((serializeWriter.features & SerializerFeature.WriteEnumUsingToString.mask) != 0) {
                                                        string = ((Enum) obj4).toString();
                                                        if ((serializeWriter.features & SerializerFeature.UseSingleQuotes.mask) != 0) {
                                                            z7 = true;
                                                        } else {
                                                            z7 = false;
                                                        }
                                                        if (z7) {
                                                            serializeWriter.writeStringWithSingleQuote(string);
                                                        } else {
                                                            serializeWriter.writeStringWithDoubleQuote(string, (char) 0, false);
                                                        }
                                                    } else {
                                                        serializeWriter.writeInt(((Enum) obj4).ordinal());
                                                    }
                                                } else {
                                                    serializeWriter.writeNull();
                                                }
                                            } else {
                                                fieldSerializer.writeValue(jSONSerializer, obj4);
                                            }
                                            z14 = true;
                                            i8 = i9 + 1;
                                            obj6 = obj;
                                            fieldSerializerArr = fieldSerializerArr2;
                                            z12 = z15;
                                            z11 = z16;
                                            z13 = z17;
                                            list7 = list;
                                            list5 = list5;
                                            list4 = list2;
                                            list6 = list3;
                                        }
                                        z14 = true;
                                        i8 = i9 + 1;
                                        obj6 = obj;
                                        fieldSerializerArr = fieldSerializerArr2;
                                        z12 = z15;
                                        z11 = z16;
                                        z13 = z17;
                                        list7 = list;
                                        list5 = list5;
                                        list4 = list2;
                                        list6 = list3;
                                    }
                                }
                            }
                            i8 = i9 + 1;
                            obj6 = obj;
                            fieldSerializerArr = fieldSerializerArr2;
                            z12 = z15;
                            z11 = z16;
                            z13 = z17;
                            list7 = list;
                            list5 = list5;
                            list4 = list2;
                            list6 = list3;
                        }
                        list = list7;
                        list3 = list6;
                        list5 = list5;
                        list2 = list4;
                        i8 = i9 + 1;
                        obj6 = obj;
                        fieldSerializerArr = fieldSerializerArr2;
                        z12 = z15;
                        z11 = z16;
                        z13 = z17;
                        list7 = list;
                        list5 = list5;
                        list4 = list2;
                        list6 = list3;
                    } catch (Exception e2) {
                        exc = e2;
                        serialContext = serialContext2;
                        throw new JSONException(obj2 != null ? "write javaBean error, fastjson version 1.1.71, fieldName : " + obj2 : "write javaBean error, fastjson version 1.1.71", exc);
                    } catch (Throwable th4) {
                        th = th4;
                        serialContext = serialContext2;
                        jSONSerializer.context = serialContext;
                        throw th;
                    }
                } catch (Exception e3) {
                    e = e3;
                    serialContext = serialContext2;
                    exc = e;
                    if (obj2 != null) {
                    }
                    throw new JSONException(obj2 != null ? "write javaBean error, fastjson version 1.1.71, fieldName : " + obj2 : "write javaBean error, fastjson version 1.1.71", exc);
                } catch (Throwable th5) {
                    th = th5;
                    serialContext = serialContext2;
                    th = th;
                    jSONSerializer.context = serialContext;
                    throw th;
                }
            }
            FieldSerializer[] fieldSerializerArr3 = fieldSerializerArr;
            if (jSONSerializer.afterFilters != null) {
                char c4 = z14 ? ',' : (char) 0;
                Iterator<AfterFilter> it18 = jSONSerializer.afterFilters.iterator();
                char cWriteAfter = c4;
                while (it18.hasNext()) {
                    cWriteAfter = it18.next().writeAfter(jSONSerializer, obj, cWriteAfter);
                }
            }
            if (fieldSerializerArr3.length > 0 && (serializeWriter.features & SerializerFeature.PrettyFormat.mask) != 0) {
                jSONSerializer.decrementIdent();
                jSONSerializer.println();
            }
            int i23 = serializeWriter.count + 1;
            if (i23 > serializeWriter.buf.length) {
                if (serializeWriter.writer == null) {
                    serializeWriter.expandCapacity(i23);
                } else {
                    serializeWriter.flush();
                    i23 = 1;
                }
            }
            serializeWriter.buf[serializeWriter.count] = c3;
            serializeWriter.count = i23;
            jSONSerializer.context = serialContext2;
        } catch (Exception e4) {
            e = e4;
            serialContext = serialContext2;
        } catch (Throwable th6) {
            th = th6;
            serialContext = serialContext2;
        }
    }

    public Map<String, Object> getFieldValuesMap(Object obj) throws Exception {
        LinkedHashMap linkedHashMap = new LinkedHashMap(this.sortedGetters.length);
        for (FieldSerializer fieldSerializer : this.sortedGetters) {
            linkedHashMap.put(fieldSerializer.fieldInfo.name, fieldSerializer.getPropertyValue(obj));
        }
        return linkedHashMap;
    }
}
