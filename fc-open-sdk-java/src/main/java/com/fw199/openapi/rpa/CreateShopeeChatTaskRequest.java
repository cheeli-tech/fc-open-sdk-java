package com.fw199.openapi.rpa;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 创建 Shopee 买家消息任务。{@code appid}、{@code timestamp}、{@code sign} 不用填。
 * <p>
 * 不传 {@code region}：站点码以设备绑定表为准（绑定时写入）。
 * 对应店铺 ACTIVE 绑定无 region 时，服务端返回 {@code SHOP_REGION_MISSING}，需重新生成带 region 的绑定码并扫码。
 */
public final class CreateShopeeChatTaskRequest {

    private final String shopId;
    private final String orderSn;
    private final String buyerUsername;
    private final String message;
    private final String idempotencyKey;
    private String expiresAt;
    /** 图片附件 JSON 数组字符串，如 [{"name":"a.png","url":"https://..."}] */
    private String imageUrls;

    public CreateShopeeChatTaskRequest(
            String shopId,
            String orderSn,
            String buyerUsername,
            String message,
            String idempotencyKey) {
        this.shopId = shopId;
        this.orderSn = orderSn;
        this.buyerUsername = buyerUsername;
        this.message = message;
        this.idempotencyKey = idempotencyKey;
    }

    /**
     * 过期时间，如 RFC3339；不传则服务端默认约 2 小时。
     */
    public CreateShopeeChatTaskRequest expiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
        return this;
    }

    /**
     * 发货模板图片附件 JSON（原文件名 + OSS URL），可选。
     */
    public CreateShopeeChatTaskRequest imageUrls(String imageUrls) {
        this.imageUrls = imageUrls;
        return this;
    }

    public Map<String, String> toForm() {
        require(shopId, "shopId");
        require(orderSn, "orderSn");
        require(buyerUsername, "buyerUsername");
        require(message, "message");
        require(idempotencyKey, "idempotencyKey");
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("shopId", shopId.trim());
        form.put("orderSn", orderSn.trim());
        form.put("buyerUsername", buyerUsername.trim());
        form.put("message", message.trim());
        form.put("idempotencyKey", idempotencyKey.trim());
        if (expiresAt != null && !expiresAt.trim().isEmpty()) {
            form.put("expiresAt", expiresAt.trim());
        }
        if (imageUrls != null && !imageUrls.trim().isEmpty()) {
            form.put("imageUrls", imageUrls.trim());
        }
        return form;
    }

    private static void require(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }
}
