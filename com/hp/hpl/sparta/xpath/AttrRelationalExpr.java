package com.hp.hpl.sparta.xpath;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes.dex */
public abstract class AttrRelationalExpr extends AttrExpr {
    private final int attrValue_;

    AttrRelationalExpr(String str, int i) {
        super(str);
        this.attrValue_ = i;
    }

    public double getAttrValue() {
        return this.attrValue_;
    }

    protected String toString(String str) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(NavigationBarInflaterView.SIZE_MOD_START);
        stringBuffer.append(super.toString());
        stringBuffer.append(str);
        stringBuffer.append("'");
        stringBuffer.append(this.attrValue_);
        stringBuffer.append("']");
        return stringBuffer.toString();
    }
}
