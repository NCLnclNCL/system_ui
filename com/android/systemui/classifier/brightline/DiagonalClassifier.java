package com.android.systemui.classifier.brightline;

import android.provider.DeviceConfig;

/* JADX INFO: loaded from: classes2.dex */
class DiagonalClassifier extends FalsingClassifier {
    private static final float DIAGONAL = 0.7853982f;
    private static final float HORIZONTAL_ANGLE_RANGE = 0.08726646f;
    private static final float NINETY_DEG = 1.5707964f;
    private static final float ONE_HUNDRED_EIGHTY_DEG = 3.1415927f;
    private static final float THREE_HUNDRED_SIXTY_DEG = 6.2831855f;
    private static final float VERTICAL_ANGLE_RANGE = 0.08726646f;
    private final float mHorizontalAngleRange;
    private final float mVerticalAngleRange;

    private float normalizeAngle(float f) {
        if (f < 0.0f) {
            return (f % THREE_HUNDRED_SIXTY_DEG) + THREE_HUNDRED_SIXTY_DEG;
        }
        return f > THREE_HUNDRED_SIXTY_DEG ? f % THREE_HUNDRED_SIXTY_DEG : f;
    }

    DiagonalClassifier(FalsingDataProvider falsingDataProvider) {
        super(falsingDataProvider);
        this.mHorizontalAngleRange = DeviceConfig.getFloat("systemui", "brightline_falsing_diagonal_horizontal_angle_range", 0.08726646f);
        this.mVerticalAngleRange = DeviceConfig.getFloat("systemui", "brightline_falsing_diagonal_horizontal_angle_range", 0.08726646f);
    }

    @Override // com.android.systemui.classifier.brightline.FalsingClassifier
    boolean isFalseTouch() {
        float angle = getAngle();
        if (angle == Float.MAX_VALUE || getInteractionType() == 5 || getInteractionType() == 6) {
            return false;
        }
        float f = this.mHorizontalAngleRange;
        float f2 = DIAGONAL - f;
        float f3 = f + DIAGONAL;
        if (isVertical()) {
            float f4 = this.mVerticalAngleRange;
            f2 = DIAGONAL - f4;
            f3 = f4 + DIAGONAL;
        }
        return angleBetween(angle, f2, f3) || angleBetween(angle, f2 + 1.5707964f, f3 + 1.5707964f) || angleBetween(angle, f2 - 1.5707964f, f3 - 1.5707964f) || angleBetween(angle, f2 + ONE_HUNDRED_EIGHTY_DEG, f3 + ONE_HUNDRED_EIGHTY_DEG);
    }

    private boolean angleBetween(float f, float f2, float f3) {
        float fNormalizeAngle = normalizeAngle(f2);
        float fNormalizeAngle2 = normalizeAngle(f3);
        if (fNormalizeAngle > fNormalizeAngle2) {
            return f >= fNormalizeAngle || f <= fNormalizeAngle2;
        }
        return f >= fNormalizeAngle && f <= fNormalizeAngle2;
    }
}
