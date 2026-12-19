package com.heytap.instant.upgrade.model;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class PhoneInfo {
    public static final String BRAND_UNKNOWN = "unknown";
    public String product_code = "";
    public String version_code = "";
    public String platform = "";
    public String system_type = "0";
    public String rom_version = "";
    public String mobile_name = "";
    public String brand = "unknown";
    public String openId = "";
    public String imei = "";
    public String region = "";

    public Map<String, String> toStatMap() {
        HashMap map = new HashMap();
        map.put("product_code", this.product_code);
        map.put("pre_version_code", this.version_code);
        map.put("platform", this.platform);
        map.put("system_type", this.system_type);
        map.put("rom_version", this.rom_version);
        map.put("mobile_name", this.mobile_name);
        map.put("brand", this.brand);
        map.put("region", this.region);
        return map;
    }

    public String toString() {
        return "PhoneInfo:{product_code:" + this.product_code + ", version_code:" + this.version_code + ", platform:" + this.platform + ", system_type:" + this.system_type + ", rom_version:" + this.rom_version + ", mobile_name:" + this.mobile_name + ", brand:" + this.brand + ", region:" + this.region + "}";
    }
}
