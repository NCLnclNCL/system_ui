package color.support.dialog;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import color.support.v7.app.AlertDialog;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes.dex */
public class ColorListDialog implements DialogInterface {
    private ListAdapter mAdapter;
    private AlertDialog.Builder mBuilder;
    private Context mContext;
    private int mCustomRes;
    private View mCustomView;
    private AlertDialog mDialog;
    private boolean mHasCustom;
    private CharSequence[] mItems;
    private CharSequence mMessage;
    private TextView mMessageView;
    private DialogInterface.OnClickListener mOnClickListener;
    private int[] mTextAppearances;

    public ColorListDialog(Context context) {
        this.mContext = context;
        this.mBuilder = new AlertDialog.Builder(context);
    }

    public ColorListDialog(Context context, int i) {
        this.mContext = context;
        this.mBuilder = new AlertDialog.Builder(context, i);
    }

    public ColorListDialog setItems(CharSequence[] charSequenceArr, int[] iArr, DialogInterface.OnClickListener onClickListener) {
        this.mItems = charSequenceArr;
        this.mTextAppearances = iArr;
        this.mOnClickListener = onClickListener;
        return this;
    }

    public ColorListDialog setTitle(CharSequence charSequence) {
        this.mBuilder.setTitle(charSequence);
        return this;
    }

    public ColorListDialog setMessage(CharSequence charSequence) {
        this.mMessage = charSequence;
        return this;
    }

    public ColorListDialog setCustomView(int i) {
        this.mCustomRes = i;
        this.mHasCustom = true;
        return this;
    }

    public ColorListDialog setCustomView(View view) {
        this.mCustomView = view;
        this.mHasCustom = true;
        return this;
    }

    public void show() {
        if (this.mDialog == null) {
            this.mDialog = create();
        }
        this.mDialog.show();
    }

    private AlertDialog create() {
        View viewInflate = LayoutInflater.from(this.mContext).inflate(R.layout.color_list_dialog, (ViewGroup) null);
        setupMessage(viewInflate);
        setupCustomPanel(viewInflate);
        if (this.mItems != null || this.mAdapter != null) {
            setupListPanel(viewInflate);
        }
        this.mBuilder.setView(viewInflate);
        return this.mBuilder.create();
    }

    @Override // android.content.DialogInterface
    public void cancel() {
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog != null) {
            alertDialog.cancel();
        }
    }

    @Override // android.content.DialogInterface
    public void dismiss() {
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    public AlertDialog getDialog() {
        if (this.mDialog == null) {
            this.mDialog = create();
        }
        return this.mDialog;
    }

    public boolean isShowing() {
        AlertDialog alertDialog = this.mDialog;
        return alertDialog != null && alertDialog.isShowing();
    }

    private void setupMessage(View view) {
        this.mMessageView = (TextView) view.findViewById(R.id.message_view);
        this.mMessageView.setText(this.mMessage);
        if (TextUtils.isEmpty(this.mMessage)) {
            this.mMessageView.setVisibility(8);
        } else {
            view.findViewById(R.id.list_divider).setVisibility(0);
            this.mMessageView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: color.support.dialog.ColorListDialog.1
                @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                public void onGlobalLayout() {
                    if (ColorListDialog.this.mMessageView.getLineCount() > 1) {
                        ColorListDialog.this.mMessageView.setTextAlignment(2);
                    } else {
                        ColorListDialog.this.mMessageView.setTextAlignment(4);
                    }
                    ColorListDialog.this.mMessageView.setText(ColorListDialog.this.mMessageView.getText());
                    ColorListDialog.this.mMessageView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            });
        }
    }

    private void setupCustomPanel(View view) {
        if (this.mHasCustom) {
            FrameLayout frameLayout = (FrameLayout) view.findViewById(R.id.custom_panel);
            View view2 = this.mCustomView;
            if (view2 != null) {
                frameLayout.addView(view2);
            } else {
                frameLayout.addView(LayoutInflater.from(this.mContext).inflate(this.mCustomRes, (ViewGroup) null));
            }
        }
    }

    private void setupListPanel(View view) {
        ListView listView = (ListView) view.findViewById(R.id.list_view);
        listView.setAdapter(getAdapter());
        if (this.mOnClickListener != null) {
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: color.support.dialog.ColorListDialog.2
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> adapterView, View view2, int i, long j) {
                    ColorListDialog.this.mOnClickListener.onClick(ColorListDialog.this.mDialog, i);
                }
            });
        }
    }

    private ListAdapter getAdapter() {
        ListAdapter listAdapter = this.mAdapter;
        return listAdapter == null ? new Adapter(this.mContext, this.mItems, this.mTextAppearances) : listAdapter;
    }

    public ColorListDialog setAdapter(ListAdapter listAdapter) {
        this.mAdapter = listAdapter;
        return this;
    }

    private static class Adapter extends BaseAdapter {
        private static final int LAYOUT = R.layout.color_list_dialog_item;
        private Context mContext;
        private CharSequence[] mItems;
        private int[] mTextAppearances;

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        Adapter(Context context, CharSequence[] charSequenceArr, int[] iArr) {
            this.mContext = context;
            this.mItems = charSequenceArr;
            this.mTextAppearances = iArr;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            CharSequence[] charSequenceArr = this.mItems;
            if (charSequenceArr == null) {
                return 0;
            }
            return charSequenceArr.length;
        }

        @Override // android.widget.Adapter
        public CharSequence getItem(int i) {
            CharSequence[] charSequenceArr = this.mItems;
            if (charSequenceArr == null) {
                return null;
            }
            return charSequenceArr[i];
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            View viewInternal = getViewInternal(i, view, viewGroup);
            resetPadding(i, viewInternal);
            return viewInternal;
        }

        private View getViewInternal(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            if (view == null) {
                view = LayoutInflater.from(this.mContext).inflate(LAYOUT, viewGroup, false);
                TextView textView = (TextView) view.findViewById(android.R.id.text1);
                viewHolder = new ViewHolder();
                viewHolder.mTextView = textView;
                view.setTag(viewHolder);
            } else {
                viewHolder = (ViewHolder) view.getTag();
            }
            viewHolder.mTextView.setText(getItem(i));
            int[] iArr = this.mTextAppearances;
            if (iArr != null) {
                int i2 = iArr[i];
                if (i2 > 0) {
                    viewHolder.mTextView.setTextAppearance(this.mContext, i2);
                } else {
                    viewHolder.mTextView.setTextAppearance(this.mContext, R.style.DefaultDialogItemTextStyle);
                }
            }
            return view;
        }

        private void resetPadding(int i, View view) {
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_item_padding_offset);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_list_item_padding_top);
            int dimensionPixelSize3 = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_list_item_padding_left);
            int dimensionPixelSize4 = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_list_item_padding_bottom);
            int dimensionPixelSize5 = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_list_item_padding_right);
            int dimensionPixelSize6 = this.mContext.getResources().getDimensionPixelSize(R.dimen.alert_dialog_list_item_min_height);
            if (getCount() > 1) {
                if (i == getCount() - 1) {
                    view.setPadding(dimensionPixelSize3, dimensionPixelSize2, dimensionPixelSize5, dimensionPixelSize4 + dimensionPixelSize);
                    view.setMinimumHeight(dimensionPixelSize6 + dimensionPixelSize);
                } else if (i == 0) {
                    view.setPadding(dimensionPixelSize3, dimensionPixelSize2 + dimensionPixelSize, dimensionPixelSize5, dimensionPixelSize4);
                    view.setMinimumHeight(dimensionPixelSize6 + dimensionPixelSize);
                } else {
                    view.setPadding(dimensionPixelSize3, dimensionPixelSize2, dimensionPixelSize5, dimensionPixelSize4);
                    view.setMinimumHeight(dimensionPixelSize6);
                }
            }
        }
    }

    private static class ViewHolder {
        TextView mTextView;

        private ViewHolder() {
        }
    }
}
