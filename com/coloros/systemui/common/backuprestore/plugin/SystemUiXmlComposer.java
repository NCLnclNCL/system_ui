package com.coloros.systemui.common.backuprestore.plugin;

import android.util.Xml;
import com.coloros.backup.sdk.v2.compat.LocalTransport;
import com.coloros.common.util.LogUtil;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUiXmlComposer {
    public static final String CONTROL_CENTER_TAG = "CONTROL_CENTER_TAG";
    public static final String FOLDER = LocalTransport.ModulePath.FOLDER_SETTING + File.separator + "Systemui";
    public static final String SPLIT = ":";
    private static final String SYSTEMUI_RECORD = "SYSTEMUI_RECORD";
    private static final String TAG = "SystemUiXmlComposer";
    public static final String XML_FILE = "Systemui.xml";
    private XmlSerializer mSerializer;
    private StringWriter mStringWriter;

    public boolean startCompose() {
        this.mSerializer = Xml.newSerializer();
        this.mStringWriter = new StringWriter();
        try {
            this.mSerializer.setOutput(this.mStringWriter);
            this.mSerializer.startDocument(null, false);
            this.mSerializer.startTag("", SYSTEMUI_RECORD);
            return true;
        } catch (IOException e) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
            return false;
        } catch (IllegalArgumentException e2) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e2);
            return false;
        } catch (IllegalStateException e3) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e3);
            return false;
        }
    }

    public boolean endCompose() {
        try {
            this.mSerializer.endTag("", SYSTEMUI_RECORD);
            this.mSerializer.endDocument();
            return true;
        } catch (IOException e) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
            return false;
        } catch (IllegalArgumentException e2) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e2);
            return false;
        } catch (IllegalStateException e3) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e3);
            return false;
        }
    }

    public boolean addRecord(String str, String str2) {
        try {
            this.mSerializer.startTag("", CONTROL_CENTER_TAG);
            this.mSerializer.attribute("", str, str2);
            this.mSerializer.endTag("", CONTROL_CENTER_TAG);
            return true;
        } catch (IOException e) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
            return false;
        } catch (IllegalArgumentException e2) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e2);
            return false;
        } catch (IllegalStateException e3) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e3);
            return false;
        }
    }

    public String getXmlInfo() {
        StringWriter stringWriter = this.mStringWriter;
        if (stringWriter != null) {
            return stringWriter.toString();
        }
        return null;
    }
}
