package com.coloros.backup.sdk.v2.host.listener;

import android.os.Bundle;
import com.coloros.backup.sdk.v2.host.BRPluginProxy;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public interface BRListener {
    void onAllEnd(Bundle bundle);

    void onError(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onPluginCreate(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onPluginEnd(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onPluginPrepare(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onPluginPreview(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onPluginStart(BRPluginProxy bRPluginProxy, Bundle bundle);

    void onProgressChanged(BRPluginProxy bRPluginProxy, Bundle bundle);

    public static final class ProgressConstants {
        public static final String ALL_REMAIN_TIME = "all_remain_time";
        public static final String BR_RESULT = "br_result";
        public static final String COMPLETED_COUNT = "completed_count";
        public static final String COMPLETED_FILE_PATHS = "completed_paths";
        public static final int INVALID_COUNT = Integer.MIN_VALUE;
        public static final String MAX_COUNT = "max_count";
        public static final String PREVIEW_DATA_SIZE = "preview_data_size";
        public static final String PREVIEW_LIST = "preview_list";
        public static final String PREVIEW_LIST_ITEM_CACHE_SIZE = "preview_list_item_cache_size";
        public static final String PREVIEW_LIST_ITEM_COUNT = "preview_list_item_count";
        public static final String PREVIEW_LIST_ITEM_DATA_SIZE = "preview_list_item_data_size";
        public static final String PREVIEW_LIST_ITEM_DEFAULT_SELECTED = "preview_list_item_default_selected";
        public static final String PREVIEW_LIST_ITEM_ICON = "preview_list_item_icon";
        public static final String PREVIEW_LIST_ITEM_PACKAGE = "preview_list_item_package";
        public static final String PREVIEW_LIST_ITEM_SUB_TITLE = "preview_list_item_sub_title";
        public static final String PREVIEW_LIST_ITEM_TITLE = "preview_list_item_title";
        public static final String PREVIEW_LIST_SHOW_PLUGIN_ITEM = "preview_list_show_plugin_item";
        public static final String PREVIEW_SELECTED_LIST = "preview_selected_list";
        public static final String UPDATE_REMAIN_TIME = "update_remain_time";

        public static class Helper {
            public static final int BR_RESULT_CANCEL = 3;
            public static final int BR_RESULT_FAILED = 2;
            public static final int BR_RESULT_SUCCESS = 1;

            public static void putMaxCount(Bundle bundle, int i) {
                if (bundle != null) {
                    bundle.putInt(ProgressConstants.MAX_COUNT, i);
                }
            }

            public static int getMaxCount(Bundle bundle) {
                return getMaxCount(bundle, 0);
            }

            public static int getMaxCount(Bundle bundle, int i) {
                return bundle != null ? bundle.getInt(ProgressConstants.MAX_COUNT, i) : i;
            }

            public static void putCompletedCount(Bundle bundle, int i) {
                if (bundle != null) {
                    bundle.putInt(ProgressConstants.COMPLETED_COUNT, i);
                }
            }

            public static void putBRResult(Bundle bundle, int i) {
                if (bundle != null) {
                    bundle.putInt(ProgressConstants.BR_RESULT, i);
                }
            }

            public static int getBRResult(Bundle bundle) {
                return getBRResult(bundle, 2);
            }

            public static int getBRResult(Bundle bundle, int i) {
                return bundle != null ? bundle.getInt(ProgressConstants.BR_RESULT, i) : i;
            }

            public static int getCompletedCount(Bundle bundle) {
                return getCompletedCount(bundle, 0);
            }

            public static int getCompletedCount(Bundle bundle, int i) {
                return bundle != null ? bundle.getInt(ProgressConstants.COMPLETED_COUNT, i) : i;
            }

            public static void putCompletedPaths(Bundle bundle, ArrayList<String> arrayList) {
                if (bundle != null) {
                    bundle.putStringArrayList(ProgressConstants.COMPLETED_FILE_PATHS, arrayList);
                }
            }

            public static ArrayList<String> getCompletedPaths(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getStringArrayList(ProgressConstants.COMPLETED_FILE_PATHS);
                }
                return null;
            }

            public static void putPreviewDataSize(Bundle bundle, long j) {
                if (bundle != null) {
                    bundle.putLong(ProgressConstants.PREVIEW_DATA_SIZE, j);
                }
            }

            public static long getPreviewDataSize(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getLong(ProgressConstants.PREVIEW_DATA_SIZE, 0L);
                }
                return 0L;
            }

            public static void putAllRemainTime(Bundle bundle, long j) {
                if (bundle != null) {
                    bundle.putLong(ProgressConstants.ALL_REMAIN_TIME, j);
                }
            }

            public static long getAllRemainTime(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getLong(ProgressConstants.ALL_REMAIN_TIME, 0L);
                }
                return 0L;
            }

            public static void putUpdateRemainTime(Bundle bundle, long j) {
                if (bundle != null) {
                    bundle.putLong(ProgressConstants.UPDATE_REMAIN_TIME, j);
                }
            }

            public static long getUpdateRemainTime(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getLong(ProgressConstants.UPDATE_REMAIN_TIME, 0L);
                }
                return 0L;
            }

            public static void putPreviewArrayList(Bundle bundle, ArrayList<Bundle> arrayList) {
                if (bundle != null) {
                    bundle.putParcelableArrayList(ProgressConstants.PREVIEW_LIST, arrayList);
                }
            }

            public static List<Bundle> getPreviewList(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getParcelableArrayList(ProgressConstants.PREVIEW_LIST);
                }
                return null;
            }

            public static void putPreviewSelectedArrayList(Bundle bundle, ArrayList<Bundle> arrayList) {
                if (bundle != null) {
                    bundle.putParcelableArrayList(ProgressConstants.PREVIEW_SELECTED_LIST, arrayList);
                }
            }

            public static List<Bundle> getPreviewSelectedList(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getParcelableArrayList(ProgressConstants.PREVIEW_SELECTED_LIST);
                }
                return null;
            }

            public static void putPreviewListItemIcon(Bundle bundle, int i) {
                if (bundle != null) {
                    bundle.putInt(ProgressConstants.PREVIEW_LIST_ITEM_ICON, i);
                }
            }

            public static int getPreviewListItemIcon(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getInt(ProgressConstants.PREVIEW_LIST_ITEM_ICON, 0);
                }
                return 0;
            }

            public static void putPreviewListItemTitle(Bundle bundle, String str) {
                if (bundle != null) {
                    bundle.putString(ProgressConstants.PREVIEW_LIST_ITEM_TITLE, str);
                }
            }

            public static String getPreviewListItemTitle(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getString(ProgressConstants.PREVIEW_LIST_ITEM_TITLE);
                }
                return null;
            }

            public static void putPreviewListItemSubTitle(Bundle bundle, String str) {
                if (bundle != null) {
                    bundle.putString(ProgressConstants.PREVIEW_LIST_ITEM_SUB_TITLE, str);
                }
            }

            public static String getPreviewListItemSubTitle(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getString(ProgressConstants.PREVIEW_LIST_ITEM_SUB_TITLE);
                }
                return null;
            }

            public static void putPreviewListItemSubDataSize(Bundle bundle, long j) {
                if (bundle != null) {
                    bundle.putLong(ProgressConstants.PREVIEW_LIST_ITEM_DATA_SIZE, j);
                }
            }

            public static long getPreviewListItemSubDataSize(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getLong(ProgressConstants.PREVIEW_LIST_ITEM_DATA_SIZE, 0L);
                }
                return 0L;
            }

            public static void putPreviewListItemSubCacheSize(Bundle bundle, long j) {
                if (bundle != null) {
                    bundle.putLong(ProgressConstants.PREVIEW_LIST_ITEM_CACHE_SIZE, j);
                }
            }

            public static long getPreviewListItemSubCacheSize(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getLong(ProgressConstants.PREVIEW_LIST_ITEM_CACHE_SIZE, 0L);
                }
                return 0L;
            }

            public static void putPreviewListItemCount(Bundle bundle, int i) {
                if (bundle != null) {
                    bundle.putInt(ProgressConstants.PREVIEW_LIST_ITEM_COUNT, i);
                }
            }

            public static int getPreviewListItemCount(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getInt(ProgressConstants.PREVIEW_LIST_ITEM_COUNT, 0);
                }
                return 0;
            }

            public static void putPreviewListItemDefaultSelected(Bundle bundle, boolean z) {
                if (bundle != null) {
                    bundle.putBoolean(ProgressConstants.PREVIEW_LIST_ITEM_DEFAULT_SELECTED, z);
                }
            }

            public static boolean getPreviewListItemDefaultSelected(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getBoolean(ProgressConstants.PREVIEW_LIST_ITEM_DEFAULT_SELECTED, false);
                }
                return false;
            }

            public static void putPreviewListItemPackage(Bundle bundle, String str) {
                if (bundle != null) {
                    bundle.putString(ProgressConstants.PREVIEW_LIST_ITEM_PACKAGE, str);
                }
            }

            public static String getPreviewListItemPackage(Bundle bundle) {
                if (bundle != null) {
                    return bundle.getString(ProgressConstants.PREVIEW_LIST_ITEM_PACKAGE);
                }
                return null;
            }
        }
    }

    public static final class ErrorHelper {
        public static final String ERROR_MESSAGE = "error_message";
        public static final int ERROR_SERVICE_CONNECTION_FAIL = 1;
        public static final String ERROR_TYPE = "error_type";

        public static Bundle buildErrorBundle(int i, String str) {
            Bundle bundle = new Bundle();
            bundle.putInt(ERROR_TYPE, i);
            bundle.putString(ERROR_MESSAGE, str);
            return bundle;
        }

        public static int getErrorType(Bundle bundle) {
            if (bundle != null) {
                return bundle.getInt(ERROR_TYPE);
            }
            return 0;
        }

        public static String getErrorMessage(Bundle bundle) {
            if (bundle != null) {
                return bundle.getString(ERROR_MESSAGE);
            }
            return null;
        }
    }
}
