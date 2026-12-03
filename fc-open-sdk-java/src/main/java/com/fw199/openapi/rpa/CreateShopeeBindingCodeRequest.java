package com.fw199.openapi.rpa;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 创建 Shopee 店铺绑定码。{@code appid}、{@code timestamp}、{@code sign} 不用填。
 * <p>
 * {@code region} 必填（如 {@code ID}/{@code MY}/{@code TW}），写入绑定表后供 claim / 聊天任务拼卖家中心 URL。
 */
public final class CreateShopeeBindingCodeRequest {

    private final String shopId;
    private String shopName;
    private String region;
    private String platform = "shopee";

    public CreateShopeeBindingCodeRequest(String shopId) {
        this.shopId = shopId;
    }

    public CreateShopeeBindingCodeRequest shopName(String shopName) {
        this.shopName = shopName;
        return this;
    }

    /** Shopee 站点码，必填。 */
    public CreateShopeeBindingCodeRequest region(String region) {
        this.region = region;
        return this;
    }

    public CreateShopeeBindingCodeRequest platform(String platform) {
        this.platform = platform;
        return this;
    }

    public Map<String, String> toForm() {
        require(shopId, "shopId");
        require(region, "region");
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("platform", platform == null || platform.trim().isEmpty() ? "shopee" : platform.trim());
        form.put("shopId", shopId.trim());
        form.put("region", region.trim());
        if (shopName != null && !shopName.trim().isEmpty()) {
            form.put("shopName", shopName.trim());
        }
        return form;
    }

    private static void require(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }
}
