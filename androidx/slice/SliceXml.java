package androidx.slice;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Base64;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import com.android.settingslib.SliceBroadcastRelay;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
class SliceXml {
    private static final String ATTR_FORMAT = "format";
    private static final String ATTR_HINTS = "hints";
    private static final String ATTR_ICON_PACKAGE = "pkg";
    private static final String ATTR_ICON_RES_TYPE = "resType";
    private static final String ATTR_ICON_TYPE = "iconType";
    private static final String ATTR_SUBTYPE = "subtype";
    private static final String ATTR_URI = "uri";
    private static final String ICON_TYPE_DEFAULT = "def";
    private static final String ICON_TYPE_RES = "res";
    private static final String ICON_TYPE_URI = "uri";
    private static final String NAMESPACE = null;
    private static final String TAG_ACTION = "action";
    private static final String TAG_ITEM = "item";
    private static final String TAG_SLICE = "slice";

    public static Slice parseSlice(Context context, InputStream inputStream, String str, SliceUtils.SliceActionListener sliceActionListener) throws SliceUtils.SliceParseException, IOException {
        try {
            XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
            xmlPullParserNewPullParser.setInput(inputStream, str);
            int depth = xmlPullParserNewPullParser.getDepth();
            Slice slice = null;
            while (true) {
                int next = xmlPullParserNewPullParser.next();
                if (next == 1 || (next == 3 && xmlPullParserNewPullParser.getDepth() <= depth)) {
                    break;
                }
                if (next == 2) {
                    slice = parseSlice(context, xmlPullParserNewPullParser, sliceActionListener);
                }
            }
            return slice;
        } catch (XmlPullParserException e) {
            throw new IOException("Unable to init XML Serialization", e);
        }
    }

    @SuppressLint({"WrongConstant"})
    private static Slice parseSlice(Context context, XmlPullParser xmlPullParser, SliceUtils.SliceActionListener sliceActionListener) throws XmlPullParserException, SliceUtils.SliceParseException, IOException {
        if (!"slice".equals(xmlPullParser.getName()) && !TAG_ACTION.equals(xmlPullParser.getName())) {
            throw new IOException("Unexpected tag " + xmlPullParser.getName());
        }
        int depth = xmlPullParser.getDepth();
        Slice.Builder builder = new Slice.Builder(Uri.parse(xmlPullParser.getAttributeValue(NAMESPACE, SliceBroadcastRelay.EXTRA_URI)));
        builder.addHints(hints(xmlPullParser.getAttributeValue(NAMESPACE, ATTR_HINTS)));
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next == 2 && TAG_ITEM.equals(xmlPullParser.getName())) {
                parseItem(context, builder, xmlPullParser, sliceActionListener);
            }
        }
        return builder.build();
    }

    /* JADX WARN: Code duplicated, block: B:56:0x010f  */
    @SuppressLint({"DefaultCharset"})
    private static void parseItem(Context context, Slice.Builder builder, XmlPullParser xmlPullParser, final SliceUtils.SliceActionListener sliceActionListener) throws XmlPullParserException, SliceUtils.SliceParseException, IOException {
        byte b;
        byte b2;
        int depth = xmlPullParser.getDepth();
        String attributeValue = xmlPullParser.getAttributeValue(NAMESPACE, ATTR_FORMAT);
        String attributeValue2 = xmlPullParser.getAttributeValue(NAMESPACE, ATTR_SUBTYPE);
        String attributeValue3 = xmlPullParser.getAttributeValue(NAMESPACE, ATTR_HINTS);
        String attributeValue4 = xmlPullParser.getAttributeValue(NAMESPACE, ATTR_ICON_TYPE);
        String attributeValue5 = xmlPullParser.getAttributeValue(NAMESPACE, "pkg");
        String attributeValue6 = xmlPullParser.getAttributeValue(NAMESPACE, ATTR_ICON_RES_TYPE);
        String[] strArrHints = hints(attributeValue3);
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                return;
            }
            if (next == 3 && xmlPullParser.getDepth() <= depth) {
                return;
            }
            if (next == 4) {
                switch (attributeValue) {
                    case "int":
                        b = 2;
                        break;
                    case "long":
                        b = 4;
                        break;
                    case "text":
                        b = 3;
                        break;
                    case "image":
                        b = 1;
                        break;
                    case "input":
                        b = 0;
                        break;
                    default:
                        b = -1;
                        break;
                }
                if (b == 0) {
                    continue;
                } else if (b == 1) {
                    int iHashCode = attributeValue4.hashCode();
                    if (iHashCode != 112800) {
                        if (iHashCode == 116076 && attributeValue4.equals(SliceBroadcastRelay.EXTRA_URI)) {
                            b2 = 1;
                        } else {
                            b2 = -1;
                        }
                    } else if (attributeValue4.equals(ICON_TYPE_RES)) {
                        b2 = 0;
                    } else {
                        b2 = -1;
                    }
                    if (b2 == 0) {
                        String text = xmlPullParser.getText();
                        try {
                            int identifier = context.getPackageManager().getResourcesForApplication(attributeValue5).getIdentifier(text, attributeValue6, attributeValue5);
                            if (identifier != 0) {
                                builder.addIcon(IconCompat.createWithResource(context.createPackageContext(attributeValue5, 0), identifier), attributeValue2, strArrHints);
                            } else {
                                throw new SliceUtils.SliceParseException("Cannot find resource " + attributeValue5 + ":" + attributeValue6 + "/" + text);
                            }
                        } catch (PackageManager.NameNotFoundException e) {
                            throw new SliceUtils.SliceParseException("Invalid icon package " + attributeValue5, e);
                        }
                    } else if (b2 == 1) {
                        builder.addIcon(IconCompat.createWithContentUri(xmlPullParser.getText()), attributeValue2, strArrHints);
                    } else {
                        byte[] bArrDecode = Base64.decode(xmlPullParser.getText(), 2);
                        builder.addIcon(IconCompat.createWithBitmap(BitmapFactory.decodeByteArray(bArrDecode, 0, bArrDecode.length)), attributeValue2, strArrHints);
                    }
                } else if (b == 2) {
                    builder.addInt(Integer.parseInt(xmlPullParser.getText()), attributeValue2, strArrHints);
                } else if (b == 3) {
                    String text2 = xmlPullParser.getText();
                    builder.addText(Html.fromHtml(Build.VERSION.SDK_INT < 22 ? new String(Base64.decode(text2, 2)) : text2), attributeValue2, strArrHints);
                } else if (b == 4) {
                    builder.addLong(Long.parseLong(xmlPullParser.getText()), attributeValue2, strArrHints);
                } else {
                    throw new IllegalArgumentException("Unrecognized format " + attributeValue);
                }
            } else if (next == 2 && "slice".equals(xmlPullParser.getName())) {
                builder.addSubSlice(parseSlice(context, xmlPullParser, sliceActionListener), attributeValue2);
            } else if (next == 2 && TAG_ACTION.equals(xmlPullParser.getName())) {
                builder.addAction(new SliceItem.ActionHandler() { // from class: androidx.slice.SliceXml.1
                    @Override // androidx.slice.SliceItem.ActionHandler
                    public void onAction(SliceItem sliceItem, Context context2, Intent intent) {
                        sliceActionListener.onSliceAction(sliceItem.getSlice().getUri(), context2, intent);
                    }
                }, parseSlice(context, xmlPullParser, sliceActionListener), attributeValue2);
            }
        }
    }

    private static String[] hints(String str) {
        return TextUtils.isEmpty(str) ? new String[0] : str.split(NavigationBarInflaterView.BUTTON_SEPARATOR);
    }

    public static void serializeSlice(Slice slice, Context context, OutputStream outputStream, String str, SliceUtils.SerializeOptions serializeOptions) throws IOException {
        try {
            XmlSerializer xmlSerializerNewSerializer = XmlPullParserFactory.newInstance().newSerializer();
            xmlSerializerNewSerializer.setOutput(outputStream, str);
            xmlSerializerNewSerializer.startDocument(str, null);
            serialize(slice, context, serializeOptions, xmlSerializerNewSerializer, false, null);
            xmlSerializerNewSerializer.endDocument();
            xmlSerializerNewSerializer.flush();
        } catch (XmlPullParserException e) {
            throw new IOException("Unable to init XML Serialization", e);
        }
    }

    private static void serialize(Slice slice, Context context, SliceUtils.SerializeOptions serializeOptions, XmlSerializer xmlSerializer, boolean z, String str) throws IOException {
        String str2 = NAMESPACE;
        String str3 = TAG_ACTION;
        xmlSerializer.startTag(str2, z ? TAG_ACTION : "slice");
        xmlSerializer.attribute(NAMESPACE, SliceBroadcastRelay.EXTRA_URI, slice.getUri().toString());
        if (str != null) {
            xmlSerializer.attribute(NAMESPACE, ATTR_SUBTYPE, str);
        }
        if (!slice.getHints().isEmpty()) {
            xmlSerializer.attribute(NAMESPACE, ATTR_HINTS, hintStr(slice.getHints()));
        }
        Iterator<SliceItem> it = slice.getItems().iterator();
        while (it.hasNext()) {
            serialize(it.next(), context, serializeOptions, xmlSerializer);
        }
        String str4 = NAMESPACE;
        if (!z) {
            str3 = "slice";
        }
        xmlSerializer.endTag(str4, str3);
    }

    private static void serialize(SliceItem sliceItem, Context context, SliceUtils.SerializeOptions serializeOptions, XmlSerializer xmlSerializer) throws IOException {
        String format = sliceItem.getFormat();
        serializeOptions.checkThrow(format);
        xmlSerializer.startTag(NAMESPACE, TAG_ITEM);
        xmlSerializer.attribute(NAMESPACE, ATTR_FORMAT, format);
        if (sliceItem.getSubType() != null) {
            xmlSerializer.attribute(NAMESPACE, ATTR_SUBTYPE, sliceItem.getSubType());
        }
        if (!sliceItem.getHints().isEmpty()) {
            xmlSerializer.attribute(NAMESPACE, ATTR_HINTS, hintStr(sliceItem.getHints()));
        }
        switch (format) {
            case "action":
                if (serializeOptions.getActionMode() == 2) {
                    serialize(sliceItem.getSlice(), context, serializeOptions, xmlSerializer, true, sliceItem.getSubType());
                    break;
                } else if (serializeOptions.getActionMode() == 0) {
                    throw new IllegalArgumentException("Slice contains an action " + sliceItem);
                }
                break;
            case "input":
                break;
            case "image":
                if (serializeOptions.getImageMode() == 2) {
                    IconCompat icon = sliceItem.getIcon();
                    int type = icon.getType();
                    if (type == 2) {
                        serializeResIcon(xmlSerializer, icon, context);
                    } else if (type == 4 && "file".equals(icon.getUri().getScheme())) {
                        serializeFileIcon(xmlSerializer, icon, context);
                    } else {
                        serializeIcon(xmlSerializer, icon, context, serializeOptions);
                    }
                    break;
                } else if (serializeOptions.getImageMode() == 0) {
                    throw new IllegalArgumentException("Slice contains an image " + sliceItem);
                }
                break;
            case "int":
                xmlSerializer.text(String.valueOf(sliceItem.getInt()));
                break;
            case "slice":
                serialize(sliceItem.getSlice(), context, serializeOptions, xmlSerializer, false, sliceItem.getSubType());
                break;
            case "text":
                if (sliceItem.getText() instanceof Spanned) {
                    String html = Html.toHtml((Spanned) sliceItem.getText());
                    if (Build.VERSION.SDK_INT < 22) {
                        html = Base64.encodeToString(html.getBytes(StandardCharsets.UTF_8), 2);
                    }
                    xmlSerializer.text(html);
                    break;
                } else {
                    String strValueOf = String.valueOf(sliceItem.getText());
                    if (Build.VERSION.SDK_INT < 22) {
                        strValueOf = Base64.encodeToString(strValueOf.getBytes(StandardCharsets.UTF_8), 2);
                    }
                    xmlSerializer.text(strValueOf);
                    break;
                }
                break;
            case "long":
                xmlSerializer.text(String.valueOf(sliceItem.getLong()));
                break;
            default:
                throw new IllegalArgumentException("Unrecognized format " + format);
        }
        xmlSerializer.endTag(NAMESPACE, TAG_ITEM);
    }

    private static void serializeResIcon(XmlSerializer xmlSerializer, IconCompat iconCompat, Context context) throws IOException {
        try {
            Resources resourcesForApplication = context.getPackageManager().getResourcesForApplication(iconCompat.getResPackage());
            int resId = iconCompat.getResId();
            xmlSerializer.attribute(NAMESPACE, ATTR_ICON_TYPE, ICON_TYPE_RES);
            xmlSerializer.attribute(NAMESPACE, "pkg", resourcesForApplication.getResourcePackageName(resId));
            xmlSerializer.attribute(NAMESPACE, ATTR_ICON_RES_TYPE, resourcesForApplication.getResourceTypeName(resId));
            xmlSerializer.text(resourcesForApplication.getResourceEntryName(resId));
        } catch (PackageManager.NameNotFoundException e) {
            throw new IllegalArgumentException("Slice contains invalid icon", e);
        }
    }

    private static void serializeFileIcon(XmlSerializer xmlSerializer, IconCompat iconCompat, Context context) throws IOException {
        xmlSerializer.attribute(NAMESPACE, ATTR_ICON_TYPE, SliceBroadcastRelay.EXTRA_URI);
        xmlSerializer.text(iconCompat.getUri().toString());
    }

    private static void serializeIcon(XmlSerializer xmlSerializer, IconCompat iconCompat, Context context, SliceUtils.SerializeOptions serializeOptions) throws IOException {
        byte[] bArrConvertToBytes = convertToBytes(iconCompat, context, serializeOptions);
        xmlSerializer.attribute(NAMESPACE, ATTR_ICON_TYPE, ICON_TYPE_DEFAULT);
        xmlSerializer.text(new String(Base64.encode(bArrConvertToBytes, 2), StandardCharsets.UTF_8));
    }

    public static byte[] convertToBytes(IconCompat iconCompat, Context context, SliceUtils.SerializeOptions serializeOptions) {
        Drawable drawableLoadDrawable = iconCompat.loadDrawable(context);
        int intrinsicWidth = drawableLoadDrawable.getIntrinsicWidth();
        int intrinsicHeight = drawableLoadDrawable.getIntrinsicHeight();
        if (intrinsicWidth > serializeOptions.getMaxWidth()) {
            intrinsicHeight = (int) (((double) (serializeOptions.getMaxWidth() * intrinsicHeight)) / ((double) intrinsicWidth));
            intrinsicWidth = serializeOptions.getMaxWidth();
        }
        if (intrinsicHeight > serializeOptions.getMaxHeight()) {
            intrinsicWidth = (int) (((double) (serializeOptions.getMaxHeight() * intrinsicWidth)) / ((double) intrinsicHeight));
            intrinsicHeight = serializeOptions.getMaxHeight();
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawableLoadDrawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawableLoadDrawable.draw(canvas);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmapCreateBitmap.compress(serializeOptions.getFormat(), serializeOptions.getQuality(), byteArrayOutputStream);
        bitmapCreateBitmap.recycle();
        return byteArrayOutputStream.toByteArray();
    }

    private static String hintStr(List<String> list) {
        return TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, list);
    }

    private SliceXml() {
    }
}
