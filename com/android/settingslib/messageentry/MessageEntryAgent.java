package com.android.settingslib.messageentry;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.backup.sdk.v2.common.utils.ApplicationFileInfo;

/* JADX INFO: loaded from: classes.dex */
public class MessageEntryAgent {
    private static final Uri MESSAGE_ENTRY_URI = Uri.parse("content://com.android.settings.outward.provider/message_entries");

    public static Uri sendMessage(Context context, MessageEntry messageEntry) {
        return context.getContentResolver().insert(MESSAGE_ENTRY_URI, fromMessageEntry(messageEntry));
    }

    public static int deleteMessage(Context context, String str, String str2) {
        return context.getContentResolver().delete(MESSAGE_ENTRY_URI, "message_id = ? AND package_name = ?", new String[]{str, str2});
    }

    public static int deleteMessage(Context context, String str) {
        return context.getContentResolver().delete(MESSAGE_ENTRY_URI, "package_name = ?", new String[]{str});
    }

    public static Cursor queryMessage(Context context, String str) {
        return context.getContentResolver().query(Uri.withAppendedPath(MESSAGE_ENTRY_URI, str), null, null, null, null);
    }

    private static ContentValues fromMessageEntry(MessageEntry messageEntry) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("message_id", messageEntry.getMsgId());
        contentValues.put(ApplicationFileInfo.PACKAGE_NAME, messageEntry.getPkgName());
        contentValues.put(ColorSearchIndexablesContract.RawData.COLUMN_TITLE, messageEntry.getTitle());
        contentValues.put("title_res_name", messageEntry.getTitleResName());
        contentValues.put("display_order", Integer.valueOf(messageEntry.getDisplayOrder()));
        contentValues.put("target_action", messageEntry.getTargetAction());
        contentValues.put("target_package_name", messageEntry.getTargetPackageName());
        contentValues.put("entrance_path", messageEntry.getEntrancePath());
        return contentValues;
    }
}
