package com.android.systemui.assist.ui;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.util.Log;
import android.util.Pair;
import androidx.core.math.MathUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PerimeterPathGuide {
    private static final String TAG = "PerimeterPathGuide";
    private final int mBottomCornerRadiusPx;
    private final CornerPathRenderer mCornerPathRenderer;
    private final int mDeviceHeightPx;
    private final int mDeviceWidthPx;
    private final int mEdgeInset;
    private final int mTopCornerRadiusPx;
    private final Path mScratchPath = new Path();
    private final PathMeasure mScratchPathMeasure = new PathMeasure(this.mScratchPath, false);
    private int mRotation = 0;
    private RegionAttributes[] mRegions = new RegionAttributes[8];

    public enum Region {
        BOTTOM,
        BOTTOM_RIGHT,
        RIGHT,
        TOP_RIGHT,
        TOP,
        TOP_LEFT,
        LEFT,
        BOTTOM_LEFT
    }

    public static float makeClockwise(float f) {
        return f - 1.0f;
    }

    private class RegionAttributes {
        public float absoluteLength;
        public float endCoordinate;
        public float normalizedLength;
        public Path path;

        private RegionAttributes() {
        }
    }

    public PerimeterPathGuide(Context context, CornerPathRenderer cornerPathRenderer, int i, int i2, int i3) {
        int i4 = 0;
        this.mCornerPathRenderer = cornerPathRenderer;
        this.mDeviceWidthPx = i2;
        this.mDeviceHeightPx = i3;
        this.mTopCornerRadiusPx = DisplayUtils.getCornerRadiusTop(context);
        this.mBottomCornerRadiusPx = DisplayUtils.getCornerRadiusBottom(context);
        this.mEdgeInset = i;
        while (true) {
            RegionAttributes[] regionAttributesArr = this.mRegions;
            if (i4 < regionAttributesArr.length) {
                regionAttributesArr[i4] = new RegionAttributes();
                i4++;
            } else {
                computeRegions();
                return;
            }
        }
    }

    public void setRotation(int i) {
        if (i != this.mRotation) {
            if (i == 0 || i == 1 || i == 2 || i == 3) {
                this.mRotation = i;
                computeRegions();
            } else {
                Log.e(TAG, "Invalid rotation provided: " + i);
            }
        }
    }

    public void strokeSegment(Path path, float f, float f2) {
        path.reset();
        float f3 = ((f % 1.0f) + 1.0f) % 1.0f;
        float f4 = ((f2 % 1.0f) + 1.0f) % 1.0f;
        if (f3 > f4) {
            strokeSegmentInternal(path, f3, 1.0f);
            f3 = 0.0f;
        }
        strokeSegmentInternal(path, f3, f4);
    }

    public float getPerimeterPx() {
        float f = 0.0f;
        for (RegionAttributes regionAttributes : this.mRegions) {
            f += regionAttributes.absoluteLength;
        }
        return f;
    }

    public float getBottomCornerRadiusPx() {
        return this.mBottomCornerRadiusPx;
    }

    public float getCoord(Region region, float f) {
        RegionAttributes regionAttributes = this.mRegions[region.ordinal()];
        return regionAttributes.endCoordinate - ((1.0f - MathUtils.clamp(f, 0.0f, 1.0f)) * regionAttributes.normalizedLength);
    }

    public float getRegionCenter(Region region) {
        return getCoord(region, 0.5f);
    }

    public float getRegionWidth(Region region) {
        return this.mRegions[region.ordinal()].normalizedLength;
    }

    private int getPhysicalCornerRadius(CornerPathRenderer.Corner corner) {
        if (corner == CornerPathRenderer.Corner.BOTTOM_LEFT || corner == CornerPathRenderer.Corner.BOTTOM_RIGHT) {
            return this.mBottomCornerRadiusPx;
        }
        return this.mTopCornerRadiusPx;
    }

    private void computeRegions() {
        int i;
        int i2 = this.mDeviceWidthPx;
        int i3 = this.mDeviceHeightPx;
        int i4 = this.mRotation;
        int i5 = 0;
        if (i4 == 1) {
            i = -90;
        } else if (i4 != 2) {
            i = i4 != 3 ? 0 : -270;
        } else {
            i = -180;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(i, this.mDeviceWidthPx / 2, this.mDeviceHeightPx / 2);
        int i6 = this.mRotation;
        if (i6 == 1 || i6 == 3) {
            i3 = this.mDeviceWidthPx;
            i2 = this.mDeviceHeightPx;
            matrix.postTranslate((i2 - i3) / 2, (i3 - i2) / 2);
        }
        CornerPathRenderer.Corner rotatedCorner = getRotatedCorner(CornerPathRenderer.Corner.BOTTOM_LEFT);
        CornerPathRenderer.Corner rotatedCorner2 = getRotatedCorner(CornerPathRenderer.Corner.BOTTOM_RIGHT);
        CornerPathRenderer.Corner rotatedCorner3 = getRotatedCorner(CornerPathRenderer.Corner.TOP_LEFT);
        CornerPathRenderer.Corner rotatedCorner4 = getRotatedCorner(CornerPathRenderer.Corner.TOP_RIGHT);
        this.mRegions[Region.BOTTOM_LEFT.ordinal()].path = this.mCornerPathRenderer.getInsetPath(rotatedCorner, this.mEdgeInset);
        this.mRegions[Region.BOTTOM_RIGHT.ordinal()].path = this.mCornerPathRenderer.getInsetPath(rotatedCorner2, this.mEdgeInset);
        this.mRegions[Region.TOP_RIGHT.ordinal()].path = this.mCornerPathRenderer.getInsetPath(rotatedCorner4, this.mEdgeInset);
        this.mRegions[Region.TOP_LEFT.ordinal()].path = this.mCornerPathRenderer.getInsetPath(rotatedCorner3, this.mEdgeInset);
        this.mRegions[Region.BOTTOM_LEFT.ordinal()].path.transform(matrix);
        this.mRegions[Region.BOTTOM_RIGHT.ordinal()].path.transform(matrix);
        this.mRegions[Region.TOP_RIGHT.ordinal()].path.transform(matrix);
        this.mRegions[Region.TOP_LEFT.ordinal()].path.transform(matrix);
        Path path = new Path();
        path.moveTo(getPhysicalCornerRadius(rotatedCorner), i3 - this.mEdgeInset);
        path.lineTo(i2 - getPhysicalCornerRadius(rotatedCorner2), i3 - this.mEdgeInset);
        this.mRegions[Region.BOTTOM.ordinal()].path = path;
        Path path2 = new Path();
        path2.moveTo(i2 - getPhysicalCornerRadius(rotatedCorner4), this.mEdgeInset);
        path2.lineTo(getPhysicalCornerRadius(rotatedCorner3), this.mEdgeInset);
        this.mRegions[Region.TOP.ordinal()].path = path2;
        Path path3 = new Path();
        path3.moveTo(i2 - this.mEdgeInset, i3 - getPhysicalCornerRadius(rotatedCorner2));
        path3.lineTo(i2 - this.mEdgeInset, getPhysicalCornerRadius(rotatedCorner4));
        this.mRegions[Region.RIGHT.ordinal()].path = path3;
        Path path4 = new Path();
        path4.moveTo(this.mEdgeInset, getPhysicalCornerRadius(rotatedCorner3));
        path4.lineTo(this.mEdgeInset, i3 - getPhysicalCornerRadius(rotatedCorner));
        this.mRegions[Region.LEFT.ordinal()].path = path4;
        PathMeasure pathMeasure = new PathMeasure();
        float f = 0.0f;
        float f2 = 0.0f;
        int i7 = 0;
        while (true) {
            RegionAttributes[] regionAttributesArr = this.mRegions;
            if (i7 >= regionAttributesArr.length) {
                break;
            }
            pathMeasure.setPath(regionAttributesArr[i7].path, false);
            this.mRegions[i7].absoluteLength = pathMeasure.getLength();
            f2 += this.mRegions[i7].absoluteLength;
            i7++;
        }
        while (true) {
            RegionAttributes[] regionAttributesArr2 = this.mRegions;
            if (i5 >= regionAttributesArr2.length) {
                return;
            }
            regionAttributesArr2[i5].normalizedLength = regionAttributesArr2[i5].absoluteLength / f2;
            f += this.mRegions[i5].normalizedLength;
            this.mRegions[i5].endCoordinate = f;
            i5++;
        }
    }

    private CornerPathRenderer.Corner getRotatedCorner(CornerPathRenderer.Corner corner) {
        int iOrdinal = corner.ordinal();
        int i = this.mRotation;
        if (i == 1) {
            iOrdinal += 3;
        } else if (i == 2) {
            iOrdinal += 2;
        } else if (i == 3) {
            iOrdinal++;
        }
        return CornerPathRenderer.Corner.values()[iOrdinal % 4];
    }

    private void strokeSegmentInternal(Path path, float f, float f2) {
        Pair<Region, Float> pairPlacePoint = placePoint(f);
        Pair<Region, Float> pairPlacePoint2 = placePoint(f2);
        if (((Region) pairPlacePoint.first).equals(pairPlacePoint2.first)) {
            strokeRegion(path, (Region) pairPlacePoint.first, ((Float) pairPlacePoint.second).floatValue(), ((Float) pairPlacePoint2.second).floatValue());
            return;
        }
        strokeRegion(path, (Region) pairPlacePoint.first, ((Float) pairPlacePoint.second).floatValue(), 1.0f);
        boolean z = false;
        for (Region region : Region.values()) {
            if (region.equals(pairPlacePoint.first)) {
                z = true;
            } else if (!z) {
                continue;
            } else if (!region.equals(pairPlacePoint2.first)) {
                strokeRegion(path, region, 0.0f, 1.0f);
            } else {
                strokeRegion(path, region, 0.0f, ((Float) pairPlacePoint2.second).floatValue());
                return;
            }
        }
    }

    private void strokeRegion(Path path, Region region, float f, float f2) {
        if (f == f2) {
            return;
        }
        this.mScratchPathMeasure.setPath(this.mRegions[region.ordinal()].path, false);
        PathMeasure pathMeasure = this.mScratchPathMeasure;
        pathMeasure.getSegment(f * pathMeasure.getLength(), f2 * this.mScratchPathMeasure.getLength(), path, true);
    }

    private Pair<Region, Float> placePoint(float f) {
        if (0.0f > f || f > 1.0f) {
            f = ((f % 1.0f) + 1.0f) % 1.0f;
        }
        Region regionForPoint = getRegionForPoint(f);
        if (regionForPoint.equals(Region.BOTTOM)) {
            return Pair.create(regionForPoint, Float.valueOf(f / this.mRegions[regionForPoint.ordinal()].normalizedLength));
        }
        return Pair.create(regionForPoint, Float.valueOf((f - this.mRegions[regionForPoint.ordinal() - 1].endCoordinate) / this.mRegions[regionForPoint.ordinal()].normalizedLength));
    }

    private Region getRegionForPoint(float f) {
        if (f < 0.0f || f > 1.0f) {
            f = ((f % 1.0f) + 1.0f) % 1.0f;
        }
        for (Region region : Region.values()) {
            if (f <= this.mRegions[region.ordinal()].endCoordinate) {
                return region;
            }
        }
        Log.e(TAG, "Fell out of getRegionForPoint");
        return Region.BOTTOM;
    }
}
