package com.coloros.anim.parser;

import android.graphics.Path;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableGradientColorValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.animatable.AnimatablePointValue;
import com.coloros.anim.model.content.GradientFill;
import com.coloros.anim.model.content.GradientType;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class GradientFillParser {
    private GradientFillParser() {
    }

    /* JADX WARN: Code duplicated, block: B:72:0x010d  */
    /* JADX WARN: Failed to clean up code after switch over string restore
    jadx.core.utils.exceptions.JadxRuntimeException: Can't remove SSA var: r2v1 int, still in use, count: 5, list:
  (r2v1 int) from 0x001e: IF  (r2v1 int) == (101 int)  -> B:38:0x007d A[HIDDEN]
  (r2v1 int) from 0x0022: IF  (r2v1 int) == (103 int)  -> B:35:0x0073 A[HIDDEN]
  (r2v1 int) from 0x0026: IF  (r2v1 int) == (111 int)  -> B:32:0x0069 A[HIDDEN]
  (r2v1 int) from 0x002a: IF  (r2v1 int) == (3324 int)  -> B:29:0x005f A[HIDDEN]
  (r2v1 int) from 0x002e: IF  (r2v1 int) != (3519 int)  -> B:15:0x0030 A[HIDDEN]
    	at jadx.core.utils.InsnRemover.removeSsaVar(InsnRemover.java:164)
    	at jadx.core.utils.InsnRemover.unbindResult(InsnRemover.java:129)
    	at jadx.core.utils.InsnRemover.unbindInsn(InsnRemover.java:93)
    	at jadx.core.utils.InsnRemover.remove(InsnRemover.java:226)
    	at jadx.core.utils.InsnRemover.remove(InsnRemover.java:215)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.replaceWithMergedSwitch(SwitchOverStringVisitor.java:355)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:111)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:72)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:140)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterative(DepthRegionTraversal.java:47)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visit(SwitchOverStringVisitor.java:66)
     */
    static GradientFill parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        byte b;
        byte b2;
        Path.FillType fillType = Path.FillType.WINDING;
        boolean zNextBoolean = false;
        String strNextString = null;
        GradientType gradientType = null;
        AnimatableGradientColorValue gradientColor = null;
        AnimatableIntegerValue integer = null;
        AnimatablePointValue point = null;
        AnimatablePointValue point2 = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            if (iHashCode == 101) {
                b = strNextName.equals("e") ? (byte) 5 : (byte) -1;
            } else if (iHashCode == 103) {
                b = strNextName.equals("g") ? (byte) 1 : (byte) -1;
            } else if (iHashCode == 111) {
                b = strNextName.equals("o") ? (byte) 2 : (byte) -1;
            } else if (iHashCode == 3324) {
                b = strNextName.equals("hd") ? (byte) 7 : (byte) -1;
            } else if (iHashCode != 3519) {
                switch (strNextName) {
                    case "r":
                        b = 6;
                        break;
                    case "s":
                        b = 4;
                        break;
                    case "t":
                        b = 3;
                        break;
                    default:
                        b = -1;
                        break;
                }
            } else {
                b = strNextName.equals("nm") ? (byte) 0 : (byte) -1;
            }
            switch (b) {
                case 0:
                    strNextString = jsonReader.nextString();
                    break;
                case 1:
                    jsonReader.beginObject();
                    int iNextInt = -1;
                    while (jsonReader.hasNext()) {
                        String strNextName2 = jsonReader.nextName();
                        int iHashCode = strNextName2.hashCode();
                        if (iHashCode != 107) {
                            if (iHashCode == 112 && strNextName2.equals("p")) {
                                b2 = 0;
                            } else {
                                b2 = -1;
                            }
                        } else if (strNextName2.equals("k")) {
                            b2 = 1;
                        } else {
                            b2 = -1;
                        }
                        if (b2 == 0) {
                            iNextInt = jsonReader.nextInt();
                        } else if (b2 == 1) {
                            gradientColor = AnimatableValueParser.parseGradientColor(jsonReader, effectiveAnimationComposition, iNextInt);
                        } else {
                            jsonReader.skipValue();
                        }
                    }
                    jsonReader.endObject();
                    break;
                case 2:
                    integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
                    break;
                case 3:
                    gradientType = jsonReader.nextInt() == 1 ? GradientType.LINEAR : GradientType.RADIAL;
                    break;
                case 4:
                    point = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
                    break;
                case 5:
                    point2 = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
                    break;
                case 6:
                    fillType = jsonReader.nextInt() == 1 ? Path.FillType.WINDING : Path.FillType.EVEN_ODD;
                    break;
                case 7:
                    zNextBoolean = jsonReader.nextBoolean();
                    break;
                default:
                    jsonReader.skipValue();
                    break;
            }
        }
        return new GradientFill(strNextString, gradientType, fillType, gradientColor, integer, point, point2, null, null, zNextBoolean);
    }
}
