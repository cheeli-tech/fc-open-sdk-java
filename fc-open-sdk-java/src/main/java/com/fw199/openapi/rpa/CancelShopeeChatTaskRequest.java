package com.fw199.openapi.rpa;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 按店铺 + 订单号批量取消 Shopee 买家消息任务。{@code appid}、{@code timestamp}、{@code sign} 不用填。
 * <p>
 * 对应 {@code POST /gateway/rpa/shopee-chat-tasks/cancel}。
 * {@code SENT}/{@code SENDING} 不可取消；其余可取消。成功响应看 {@link CancelShopeeChatTasks#getResult()}。
 */
public final class CancelShopeeChatTaskRequest {

    private final String shopId;
    private final String orderSn;

    public CancelShopeeChatTaskRequest(String shopId, String orderSn) {
        this.shopId = shopId;
        this.orderSn = orderSn;
    }

    public Map<String, String> toForm() {
        require(shopId, "shopId");
        require(orderSn, "orderSn");
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("shopId", shopId.trim());
        form.put("orderSn", orderSn.trim());
        return form;
    }

    private static void require(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }
}
